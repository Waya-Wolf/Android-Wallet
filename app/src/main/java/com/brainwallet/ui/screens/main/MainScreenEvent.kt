package com.brainwallet.ui.screens.main

import android.content.Context
import com.brainwallet.presenter.entities.TxItem

sealed class MainScreenEvent {
    data class OnLoad(val context: Context) : MainScreenEvent()
    data object OnToggleDarkMode : MainScreenEvent()
    data object OnToggleTransactionsDetail : MainScreenEvent()
    data object OnToggleTransactionsFilter : MainScreenEvent()
    data object OnExportTransactions : MainScreenEvent()
    data class OnCopyTransactions(val transactionItem: TxItem) : MainScreenEvent()
    data object OnToggleDrawer : MainScreenEvent()
    data class OnDrawerVisibilityChanged(val isOpen: Boolean) : MainScreenEvent()
    data object OnUserClearsEmojis : MainScreenEvent()
    data object OnUserChoosesEmojis : MainScreenEvent()
}
