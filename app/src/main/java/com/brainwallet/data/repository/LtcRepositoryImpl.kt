package com.brainwallet.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.brainwallet.constants.BWConstants
import com.brainwallet.data.model.CurrencyEntity
import com.brainwallet.data.model.Fee
import com.brainwallet.data.model.LtcStats
import com.brainwallet.data.source.PeerManagerSource
import com.brainwallet.data.source.RemoteApiSource
import com.brainwallet.data.source.RemoteConfigSource
import com.brainwallet.di.AppModule.json
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.tools.manager.FeeManager
import com.brainwallet.tools.sqlite.CurrencyDataSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.koin.core.annotation.Single
import timber.log.Timber

@Single(binds = [LtcRepository::class])
class LtcRepositoryImpl(
    private val context: Context,
    private val remoteApiSource: RemoteApiSource,
    private val remoteConfigSource: RemoteConfigSource,
    private val currencyDataSource: CurrencyDataSource,
    private val peerManagerSource: PeerManagerSource,
    private val repositoryScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val sharedPreferences: SharedPreferences,
    private val okHttpClient: OkHttpClient,
) : LtcRepository {

    private val _rates = MutableSharedFlow<List<CurrencyEntity>>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply {
        tryEmit(currencyDataSource.getAllCurrencies(true))
    }
    override val rates: SharedFlow<List<CurrencyEntity>> = _rates.asSharedFlow()
    private val _ltcStats = MutableStateFlow(LtcStats(0, 0, 0, 0))

    private var syncingDelay = 60_000L
    private var nonSyncingDelay = 4_000L

    @Serializable
    private data class SyncPoolerContentWrapper(
        @SerialName("sync_delay") val syncDelayValue: Long = 60_000L,
        @SerialName("non_sync_delay") val nonSyncDelayValue: Long = 4_000L
    )

    override val ltcStats: StateFlow<LtcStats> = _ltcStats.asStateFlow()

    init {
        repositoryScope.launch {
            runCatching { remoteConfigSource.fetchAndActivate() }
                .onFailure { Timber.d(it, "RemoteConfig skipped") }

            val rawJson = remoteConfigSource.getString(RemoteConfigSource.KEY_SYNC_POLLER)
            runCatching {
                val config = json.decodeFromString<SyncPoolerContentWrapper>(rawJson)
                syncingDelay = config.syncDelayValue
                nonSyncingDelay = config.nonSyncDelayValue
            }.onFailure { Timber.d(it, "RemoteConfig poller parse skipped") }

            while (isActive) {
                runCatching { fetchRates() }
                    .onFailure { Timber.e(it, "fetchRates failed") }

                val delayMs = if (peerManagerSource.blockInfo.value.syncProgress <= 0.95f) {
                    syncingDelay
                } else {
                    nonSyncingDelay
                }
                delay(delayMs)
            }
        }
    }

    override suspend fun fetchRates(): List<CurrencyEntity> {
        return runCatching {
            FeeManager.updateFeePerKb(context)
            val wwc3PriceUsd = fetchWwc3UsdPrice()
            val fxRatesVsUsd = fetchUsdFiatRates()
            val baseList = currencyDataSource.getAllCurrencies(false).ifEmpty {
                listOf(
                    CurrencyEntity(code = "USD", name = "US Dollar", rate = 1f, symbol = "$"),
                    CurrencyEntity(code = "EUR", name = "Euro", rate = 0.92f, symbol = "€"),
                    CurrencyEntity(code = "RON", name = "Romanian Leu", rate = 4.60f, symbol = "lei"),
                    CurrencyEntity(code = "GBP", name = "British Pound", rate = 0.79f, symbol = "£"),
                )
            }

            val selectedISO = BRSharedPrefs.getIsoSymbol(context)
            val scaledRates = baseList.mapIndexed { index, entity ->
                if (entity.code.equals(selectedISO, ignoreCase = true)) {
                    BRSharedPrefs.putIso(context, entity.code)
                    BRSharedPrefs.putCurrencyListPosition(context, index - 1)
                }
                val fxFactor = fxRatesVsUsd[entity.code.uppercase()] ?: when (entity.code.uppercase()) {
                    "USD" -> 1.0
                    "EUR" -> 0.92
                    "RON" -> 4.60
                    "GBP" -> 0.79
                    else -> 0.0
                }
                val adjustedRate = if (wwc3PriceUsd > 0.0 && fxFactor > 0.0) {
                    (wwc3PriceUsd * fxFactor).toFloat()
                } else {
                    0f
                }
                entity.copy(rate = adjustedRate)
            }

            val liveStats = fetchWwc3SummaryStats()
            _ltcStats.value = liveStats
            currencyDataSource.putCurrencies(scaledRates)
            scaledRates
        }.getOrElse {
            currencyDataSource.getAllCurrencies(true).ifEmpty {
                val usdRate = fetchWwc3UsdPrice().toFloat()
                listOf(
                    CurrencyEntity(code = "USD", name = "US Dollar", rate = usdRate, symbol = "$"),
                    CurrencyEntity(code = "EUR", name = "Euro", rate = usdRate * 0.92f, symbol = "€"),
                    CurrencyEntity(code = "RON", name = "Romanian Leu", rate = usdRate * 4.60f, symbol = "lei"),
                    CurrencyEntity(code = "GBP", name = "British Pound", rate = usdRate * 0.79f, symbol = "£"),
                ).also { defaults -> currencyDataSource.putCurrencies(defaults) }
            }
        }.also { result ->
            _rates.emit(result)
        }
    }

    override suspend fun fetchFeePerKb(): Fee {
        return Fee(
            luxury = 200000L,
            regular = 100000L,
            economy = 10000L,
            timestamp = System.currentTimeMillis()
        )
    }

    override suspend fun fetchLtcStats(): LtcStats {
        return fetchWwc3SummaryStats()
            .also { _ltcStats.value = it }
    }

    private suspend fun fetchUsdFiatRates(): Map<String, Double> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(BWConstants.EXCHANGE_RATES_USD_URL)
                .build()
            okHttpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful || body.isBlank()) return@runCatching emptyMap()
                val ratesObj = JSONObject(body).optJSONObject("rates") ?: return@runCatching emptyMap()
                val map = HashMap<String, Double>()
                val keys = ratesObj.keys()
                while (keys.hasNext()) {
                    val code = keys.next()
                    val v = ratesObj.optDouble(code, 0.0)
                    if (v > 0.0) map[code.uppercase()] = v
                }
                map
            }
        }.getOrDefault(emptyMap())
    }

    private suspend fun fetchWwc3SummaryStats(): LtcStats = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${BWConstants.WWC3_EXPLORER_ROOT_URL}ext/getsummary")
                .build()
            okHttpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful && body.isNotBlank()) {
                    val jsonObj = JSONObject(body)
                    LtcStats(
                        currentBlockHeight = jsonObj.optInt("blockcount", 0),
                        mempoolTransactions = jsonObj.optInt("connections", 0),
                        mempoolSize = 0,
                        transactionsOver24H = 0
                    )
                } else {
                    _ltcStats.value
                }
            }
        }.onFailure {
            Timber.w(it, "fetchWwc3SummaryStats failed")
        }.getOrElse {
            _ltcStats.value
        }
    }

    private suspend fun fetchWwc3UsdPrice(): Double = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${BWConstants.WWC3_EXPLORER_ROOT_URL}ext/getcurrentprice")
                .build()
            okHttpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful && body.isNotBlank()) {
                    JSONObject(body).optDouble("last_price_usd", 0.0)
                } else {
                    0.0
                }
            }
        }.getOrDefault(0.0)
    }

    override suspend fun fetchUserIpAddress(): String = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(BWConstants.IPIFY_API_HOST)
                .build()
            okHttpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    response.body?.string()?.trim().orEmpty()
                } else {
                    ""
                }
            }
        }.onFailure {
            Timber.e(it, "fetchUserIpAddress failed")
        }.getOrDefault("")
    }
}
