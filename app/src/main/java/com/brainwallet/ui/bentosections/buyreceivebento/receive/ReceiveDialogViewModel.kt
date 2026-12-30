package com.brainwallet.ui.bentosections.buyreceivebento.receive

import androidx.lifecycle.viewModelScope
import com.brainwallet.data.model.AppSetting
import com.brainwallet.data.repository.SettingRepository
import com.brainwallet.tools.manager.BRClipboardManager
import com.brainwallet.tools.manager.BRSharedPrefs
import com.brainwallet.tools.qrcode.QRUtils
import com.brainwallet.tools.sqlite.CurrencyDataSource
import com.brainwallet.ui.BrainwalletViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class ReceiveDialogViewModel(
    private val settingRepository: SettingRepository,
) : BrainwalletViewModel<ReceiveDialogEvent>() {

    private val _state = MutableStateFlow(ReceiveDialogState())
    val state: StateFlow<ReceiveDialogState> = _state.asStateFlow()

    val appSetting = settingRepository.settings
        .distinctUntilChanged()
        .onEach { setting ->
            onEvent(ReceiveDialogEvent.OnFiatCurrencyChange(setting.currency))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            AppSetting()
        )

    override fun onEvent(event: ReceiveDialogEvent) {
        when (event) {
            is ReceiveDialogEvent.OnLoad -> _state.update {
                val address = BRSharedPrefs.getReceiveAddress(event.context)
                it.copy(
                    address = address,
                    qrBitmap = QRUtils.generateQR(event.context, "wayawolfcoin:$address"),
                    fiatCurrencies = CurrencyDataSource.getInstance(event.context)
                        .getCurrenciesForBuy(),
                )
            }

            is ReceiveDialogEvent.OnCopyClick -> BRClipboardManager.putClipboard(
                event.context,
                state.value.address
            )

            is ReceiveDialogEvent.OnFiatCurrencyChange -> _state.update {
                it.copy(selectedFiatCurrency = event.fiatCurrency)
            }
        }
    }
}
