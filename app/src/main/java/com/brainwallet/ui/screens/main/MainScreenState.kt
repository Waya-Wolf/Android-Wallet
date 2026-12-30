package com.brainwallet.ui.screens.main

import com.brainwallet.data.model.CurrencyEntity
import com.brainwallet.data.model.LtcStats
import com.brainwallet.presenter.entities.TxItem
import com.brainwallet.ui.bentosections.transactionbento.TransactionFilterState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import java.math.BigDecimal

data class MainScreenState(
    val address: String = "",
    val fiatSymbol: String = "",
    val fiatiSOCode: String = "USD",
    val fiatRate: BigDecimal = BigDecimal(0),
    val versionLabel: String = "",
    val showTransactionDetail: Boolean = false,
    val shouldShowFiatValues: Boolean = false,
    val brainwalletIsSyncing: Boolean = false,
    val transactionItems: ImmutableList<TxItem> = persistentListOf(),
    val filterState: TransactionFilterState = TransactionFilterState.ALL,
    val allTransactionItems: ImmutableList<TxItem> = persistentListOf(),
    val ltcStats: LtcStats = LtcStats(
        0,
        0,
        0,
        0
    ),
    val ltcBalance: BigDecimal = BigDecimal(0),
    val litoshiBalance: BigDecimal = BigDecimal(0),
    val selectedCurrency: CurrencyEntity = CurrencyEntity(
        "USD",
        "US Dollar",
        0f,
        "$"
    ),
    val isDrawerOpen: Boolean = false,
    val isInternetReachable: Boolean = true,
    val formattedCurrency: String = ""
) {
    val fiatBalance: BigDecimal
        get() = litoshiBalance
            .multiply(BigDecimal(selectedCurrency.rate.toDouble()))

    val fiatBalanceFormatted: String
        get() = "%.2f".format(fiatBalance)
}
