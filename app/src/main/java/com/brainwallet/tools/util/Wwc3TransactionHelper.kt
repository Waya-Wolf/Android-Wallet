package com.brainwallet.tools.util

import com.brainwallet.presenter.entities.TxItem

/**
 * Shared helpers for classifying and formatting WW3 / WWC3 transactions across
 * Home, History, Stake, and Detail screens.
 */
object Wwc3TransactionHelper {

    /**
     * Returns true when a spending transaction only pays back to addresses owned by this wallet
     * (for example, Stake UTXO split/consolidation or an internal self-transfer).
     */
    fun isSelfTransfer(txItem: TxItem?): Boolean {
        if (txItem == null) return false
        if (txItem.sent <= 0L || txItem.received <= 0L) return false
        val delta = txItem.sent - txItem.received
        val fee = txItem.fee
        return delta >= 0L && fee >= 0L && delta <= fee
    }

    /**
     * Picks the best non-blank display address for a transaction, avoiding null/empty
     * input slots and Brainwallet service fee addresses.
     */
    fun resolveDisplayAddress(
        txItem: TxItem?,
        opsSet: Set<String> = emptySet()
    ): String? {
        if (txItem == null) return null
        val toValid = txItem.to
            ?.firstOrNull { !it.isNullOrBlank() && it !in opsSet }
            ?.trim()
        val fromValid = txItem.from
            ?.firstOrNull { !it.isNullOrBlank() && it !in opsSet }
            ?.trim()
        val wasSent = (txItem.received - txItem.sent) < 0L
        return if (wasSent) (toValid ?: fromValid) else (fromValid ?: toValid)
    }

    fun isStakeComment(txItem: TxItem?): Boolean {
        val comment = txItem?.metaData?.comment.orEmpty()
        return comment.contains("stake", ignoreCase = true)
    }
}
