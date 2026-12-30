package com.brainwallet.ui.bentosections.buyreceive

import com.brainwallet.data.model.CurrencyEntity
import com.brainwallet.ui.bentosections.buyreceivebento.receive.ReceiveDialogState
import com.brainwallet.ui.bentosections.buyreceivebento.receive.getLtcAmountFormatted
import com.brainwallet.ui.bentosections.buyreceivebento.receive.getRatesUpdatedAtFormatted
import com.brainwallet.ui.bentosections.buyreceivebento.receive.getSelectedFiatCurrencyIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiveDialogStateTest {

    private val fakeCurrency = CurrencyEntity(
        code = "USD",
        name = "US Dollar",
        rate = 1.0f,
        symbol = "$"
    )

    @Test
    fun `getSelectedFiatCurrencyIndex returns correct index when currency exists`() {
        val gbp = CurrencyEntity("GBP", "British Pound", 0.79f, "£")
        val state = ReceiveDialogState(
            fiatCurrencies = listOf(fakeCurrency, gbp),
            selectedFiatCurrency = gbp
        )
        assertEquals(1, state.getSelectedFiatCurrencyIndex())
    }

    @Test
    fun `getSelectedFiatCurrencyIndex returns -1 when currency not in list`() {
        val state = ReceiveDialogState(
            fiatCurrencies = listOf(fakeCurrency),
            selectedFiatCurrency = CurrencyEntity("EUR", "Euro", 0.9f, "€")
        )
        assertEquals(-1, state.getSelectedFiatCurrencyIndex())
    }

    @Test
    fun `getSelectedFiatCurrencyIndex is case insensitive`() {
        val lower = CurrencyEntity("usd", "US Dollar", 1f, "$")
        val state = ReceiveDialogState(
            fiatCurrencies = listOf(fakeCurrency),
            selectedFiatCurrency = lower
        )
        assertEquals(0, state.getSelectedFiatCurrencyIndex())
    }

    @Test
    fun `getRatesUpdatedAtFormatted returns non-empty uppercase string`() {
        val state = ReceiveDialogState(ratesUpdatedAt = 0L)
        val result = state.getRatesUpdatedAtFormatted()
        assertTrue(result.isNotEmpty())
        assertEquals(result, result.uppercase())
    }

    @Test
    fun `getRatesUpdatedAtFormatted formats epoch correctly`() {
        val state = ReceiveDialogState(ratesUpdatedAt = 0L)
        val result = state.getRatesUpdatedAtFormatted()
        assertTrue(result.matches(Regex("""^\d{1,2} [A-Z]{3} \d{4} \d{2}:\d{2}:\d{2}$""")))
    }

    @Test
    fun `getLtcAmountFormatted returns placeholder when loading`() {
        val state = ReceiveDialogState(ltcAmount = 1.5f)
        assertEquals("x.xxx WW3", state.getLtcAmountFormatted(isLoading = true))
    }

    @Test
    fun `getLtcAmountFormatted returns placeholder when ltcAmount is negative`() {
        val state = ReceiveDialogState(ltcAmount = -1f)
        assertEquals("x.xxx WW3", state.getLtcAmountFormatted(isLoading = false))
    }

    @Test
    fun `getLtcAmountFormatted returns formatted value when not loading`() {
        val state = ReceiveDialogState(ltcAmount = 2.5f)
        assertEquals("2.500 WW3", state.getLtcAmountFormatted(isLoading = false))
    }

    @Test
    fun `getLtcAmountFormatted formats to 3 decimal places`() {
        val state = ReceiveDialogState(ltcAmount = 1.23456f)
        val result = state.getLtcAmountFormatted(isLoading = false)
        assertTrue(result.endsWith(" WW3"))
        assertEquals(3, result.substringBefore(" WW3").substringAfter(".").length)
    }
}
