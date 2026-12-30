package com.brainwallet.tools.util

import com.brainwallet.presenter.entities.TxItem
import com.platform.entities.TxMetaData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Wwc3TransactionHelperTest {

    private fun makeTx(
        sent: Long,
        received: Long,
        fee: Long,
        to: Array<String?>? = null,
        from: Array<String?>? = null,
        comment: String? = null
    ): TxItem {
        @Suppress("UNCHECKED_CAST")
        val item = TxItem(
            1_798_200_000L,
            805_000,
            byteArrayOf(0x01, 0x02),
            "deadbeef0123456789",
            sent,
            received,
            fee,
            to as Array<String>?,
            from as Array<String>?,
            received,
            250,
            longArrayOf(received),
            true
        )
        if (comment != null) {
            item.metaData = TxMetaData().apply { this.comment = comment }
        }
        return item
    }

    @Test
    fun `isSelfTransfer identifies stake split and internal consolidations accurately`() {
        val split = makeTx(
            sent = 1_000_054_900L,
            received = 1_000_000_000L,
            fee = 54_900L,
            comment = "WW3 Stake UTXO (4)"
        )
        val exactSelf = makeTx(
            sent = 1_000_054_900L,
            received = 1_000_000_000L,
            fee = 54_900L
        )
        val externalSend = makeTx(
            sent = 1_000_054_900L,
            received = 800_000_000L,
            fee = 54_900L
        )
        val pureReceive = makeTx(
            sent = 0L,
            received = 955_859_376_3L / 10L,
            fee = 0L
        )

        assertTrue(Wwc3TransactionHelper.isSelfTransfer(exactSelf))
        assertTrue(Wwc3TransactionHelper.isStakeComment(split))
        assertFalse(Wwc3TransactionHelper.isSelfTransfer(externalSend))
        assertFalse(Wwc3TransactionHelper.isSelfTransfer(pureReceive))
    }

    @Test
    fun `resolveDisplayAddress skips blank and null slots and falls back to to on receive`() {
        val receivedEmptyFrom = makeTx(
            sent = 0L,
            received = 95_585_937_630L,
            fee = 0L,
            to = arrayOf("WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu", null),
            from = arrayOf("", null)
        )
        assertEquals(
            "WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu",
            Wwc3TransactionHelper.resolveDisplayAddress(receivedEmptyFrom)
        )

        val selfWithNullToAndValidSecond = makeTx(
            sent = 1_000_054_900L,
            received = 1_000_000_000L,
            fee = 54_900L,
            to = arrayOf("WopsAddr", "WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu"),
            from = arrayOf("WfromAddr")
        )
        assertEquals(
            "WbmU6QWrZhB5J79p6kbPZ9GowaVWHMJ8Uu",
            Wwc3TransactionHelper.resolveDisplayAddress(selfWithNullToAndValidSecond, setOf("WopsAddr"))
        )

        val emptyBoth = makeTx(
            sent = 100_000L,
            received = 0L,
            fee = 10_000L,
            to = arrayOf(null, ""),
            from = arrayOf("")
        )
        assertNull(Wwc3TransactionHelper.resolveDisplayAddress(emptyBoth))
    }
}
