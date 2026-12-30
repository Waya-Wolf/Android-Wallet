package com.brainwallet.data.repository

import com.brainwallet.data.model.CurrencyEntity
import com.brainwallet.data.model.Fee
import com.brainwallet.data.model.LtcStats
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface LtcRepository {

    val rates: SharedFlow<List<CurrencyEntity>>
    val ltcStats: StateFlow<LtcStats>

    suspend fun fetchRates(): List<CurrencyEntity>

    suspend fun fetchFeePerKb(): Fee

    suspend fun fetchLtcStats(): LtcStats

    suspend fun fetchUserIpAddress(): String

    companion object {
        const val PREF_KEY_NETWORK_FEE_PER_KB = "network_fee_per_kb"
        const val PREF_KEY_NETWORK_FEE_PER_KB_CACHED_AT = "${PREF_KEY_NETWORK_FEE_PER_KB}_cached_at"
    }
}
