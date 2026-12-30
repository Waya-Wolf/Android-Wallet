package com.brainwallet.ui.bentosections.buyreceive

import android.content.Context
import com.brainwallet.data.model.AppSetting
import com.brainwallet.data.model.CurrencyEntity
import com.brainwallet.data.repository.SettingRepository
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.tools.qrcode.QRUtils
import com.brainwallet.tools.sqlite.CurrencyDataSource
import com.brainwallet.ui.bentosections.buyreceivebento.receive.ReceiveDialogEvent
import com.brainwallet.ui.bentosections.buyreceivebento.receive.ReceiveDialogViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class ReceiveDialogViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var settingRepository: SettingRepository
    private lateinit var context: Context
    private lateinit var viewModel: ReceiveDialogViewModel

    private val settingsFlow = MutableStateFlow(AppSetting())
    private val currentSettingsFlow = MutableStateFlow(AppSetting())
    private val fakeCurrencyEntity = CurrencyEntity(code = "USD", name = "US Dollar", rate = 1.0f, symbol = "USD")
    private val fakeFiatCurrencies = listOf(fakeCurrencyEntity)

    private lateinit var mockCurrencyDataSource: CurrencyDataSource

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        context = mockk(relaxed = true)
        every { context.getSystemService(any()) } returns mockk(relaxed = true)

        settingRepository = mockk(relaxed = true)

        mockkStatic(BRSharedPrefs::class)
        mockkStatic(CurrencyDataSource::class)
        mockkStatic(QRUtils::class)

        mockCurrencyDataSource = mockk(relaxed = true)
        every { CurrencyDataSource.getInstance(any()) } returns mockCurrencyDataSource
        every { mockCurrencyDataSource.getCurrenciesForBuy() } returns fakeFiatCurrencies
        every { BRSharedPrefs.getReceiveAddress(any()) } returns "WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu"
        every { QRUtils.generateQR(any(), any()) } returns null
        every { settingRepository.settings } returns settingsFlow
        every { settingRepository.currentSettings } returns currentSettingsFlow

        viewModel = ReceiveDialogViewModel(
            settingRepository = settingRepository,
        )
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has expected defaults`() = runTest {
        advanceUntilIdle()
        val state = viewModel.state.value
        assertEquals("", state.address)
        assertNull(state.qrBitmap)
    }

    @Test
    fun `OnLoad sets address from BRSharedPrefs`() = runTest {
        viewModel.onEvent(ReceiveDialogEvent.OnLoad(context))
        advanceUntilIdle()

        assertEquals("WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu", viewModel.state.value.address)
    }

    @Test
    fun `OnLoad sets fiat currencies from CurrencyDataSource`() = runTest {
        viewModel.onEvent(ReceiveDialogEvent.OnLoad(context))
        advanceUntilIdle()

        assertEquals(fakeFiatCurrencies, viewModel.state.value.fiatCurrencies)
    }

    @Test
    fun `OnLoad sets qrBitmap from QRUtils`() = runTest {
        every { QRUtils.generateQR(any(), any()) } returns mockk(relaxed = true)

        viewModel.onEvent(ReceiveDialogEvent.OnLoad(context))
        advanceUntilIdle()

        assertNotNull(viewModel.state.value.qrBitmap)
    }

    @Test
    fun `OnFiatCurrencyChange updates selectedFiatCurrency`() = runTest {
        viewModel.onEvent(ReceiveDialogEvent.OnFiatCurrencyChange(fakeCurrencyEntity))
        advanceUntilIdle()

        assertEquals(fakeCurrencyEntity, viewModel.state.value.selectedFiatCurrency)
    }

    @Test
    fun `settings emission triggers OnFiatCurrencyChange with new currency`() = runTest {
        val newCurrency = CurrencyEntity(code = "EUR", name = "Euro", rate = 0.9f, symbol = "€")
        settingsFlow.emit(AppSetting(currency = newCurrency))
        advanceUntilIdle()

        assertEquals(newCurrency, viewModel.state.value.selectedFiatCurrency)
    }
}
