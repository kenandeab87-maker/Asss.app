package com.example

import com.example.data.model.AccountingEngine
import com.example.data.model.CashChannel
import com.example.data.model.CurrencyCode
import com.example.data.model.LedgerEntry
import com.example.data.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AccountingEngineTest {

    @Test
    fun computeLedger_matchesOriginalHtmlAccountingRules() {
        val entries = listOf(
            // 1. Match sale: goods 100 USD, cash 80 USD -> deficit 20 USD
            LedgerEntry(
                id = "t1", createdAt = 1000L, displayDate = "2026/12/30 10:00",
                type = TransactionType.MATCH.key, currency = CurrencyCode.USD.code,
                goodsCost = 100.0, cashDelta = 80.0, channel = CashChannel.DRAWER.rawValue
            ),
            // 2. Purchase: 30 USD from drawer -> purchases += 30, drawer -= 30, deficit unchanged
            LedgerEntry(
                id = "t2", createdAt = 2000L, displayDate = "2026/12/30 11:00",
                type = TransactionType.PURCHASE.key, currency = CurrencyCode.USD.code,
                goodsCost = 30.0, cashDelta = -30.0, channel = CashChannel.DRAWER.rawValue
            ),
            // 3. Expense from capital: 15 USD from Sham Cash -> expense += 15, deficit += 15
            LedgerEntry(
                id = "t3", createdAt = 3000L, displayDate = "2026/12/30 12:00",
                type = TransactionType.EXPENSE.key, currency = CurrencyCode.USD.code,
                cashDelta = -15.0, deficitDelta = 15.0, channel = CashChannel.SHAM_CASH.rawValue
            ),
            // 4. Repay 50 USD into drawer -> deficit owed was 35, so applied = 35, remaining deficit = 0
            LedgerEntry(
                id = "t4", createdAt = 4000L, displayDate = "2026/12/30 13:00",
                type = TransactionType.REPAY.key, currency = CurrencyCode.USD.code,
                cashDelta = 50.0, channel = CashChannel.DRAWER.rawValue
            ),
            // 5. Convert 100 USD from drawer to SYP into Sham Cash at rate 115
            LedgerEntry(
                id = "t5", createdAt = 5000L, displayDate = "2026/12/30 14:00",
                type = TransactionType.CONVERT.key, currency = "USD→SYP",
                convertFromCur = "USD", convertFromCh = CashChannel.DRAWER.rawValue,
                convertToCh = CashChannel.SHAM_CASH.rawValue, convertAmount = 100.0, convertRate = 115.0
            )
        )

        val result = AccountingEngine.computeLedger(entries)

        assertEquals(100.0, result.usd.goodsCost, 0.001)
        assertEquals(30.0, result.usd.purchases, 0.001)
        assertEquals(15.0, result.usd.expenseFromCapital, 0.001)
        assertEquals(0.0, result.usd.deficitOwed, 0.001)
        // Drawer: +80 - 30 + 50 - 100 = 0
        assertEquals(0.0, result.usd.drawer, 0.001)
        // Sham Cash USD: -15
        assertEquals(-15.0, result.usd.shamCash, 0.001)
        // SYP Sham Cash: 100 * 115 = 11500
        assertEquals(11500.0, result.syp.shamCash, 0.001)
        assertEquals(0.0, result.syp.deficitOwed, 0.001)

        // Verify JSON export/import round-trip compatibility
        val json = AccountingEngine.exportToJson(result)
        val reimported = AccountingEngine.importFromJson(json)
        assertEquals(5, reimported.size)
        val recomputed = AccountingEngine.computeLedger(reimported)
        assertEquals(result.usd.goodsCost, recomputed.usd.goodsCost, 0.001)
        assertEquals(result.syp.shamCash, recomputed.syp.shamCash, 0.001)
        assertTrue(json.contains("autostyle") || json.contains("\"logs\""))
    }
}
