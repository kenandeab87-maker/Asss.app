package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class CurrencyCode(val code: String, val labelAr: String, val symbol: String) {
    USD("USD", "دولار أمريكي (USD)", "$"),
    SYP("SYP", "ليرة سورية جديدة (SYP)", "ل.س");

    companion object {
        fun fromRaw(raw: String?): CurrencyCode =
            if (raw?.uppercase()?.startsWith("SYP") == true) SYP else USD
    }
}

enum class CashChannel(val rawValue: String) {
    DRAWER("درج (كاش)"),
    SHAM_CASH("شام كاش");

    companion object {
        fun fromRaw(raw: String?): CashChannel =
            if (raw?.contains("شام") == true) SHAM_CASH else DRAWER
    }
}

enum class TransactionType(val key: String, val labelAr: String) {
    MATCH("match", "مطابقة مبيعات"),
    PURCHASE("purchase", "شراء بضاعة"),
    CONVERT("convert", "تحويل عملات"),
    EXPENSE("expense", "مصروف رأس مال"),
    REPAY("repay", "تعويض عجز");

    companion object {
        fun fromKey(key: String?): TransactionType =
            entries.firstOrNull { it.key == key } ?: MATCH
    }
}

enum class OperationTab(val type: TransactionType, val titleAr: String) {
    MATCH(TransactionType.MATCH, "1. مطابقة مبيعات"),
    PURCHASE(TransactionType.PURCHASE, "2. شراء بضاعة"),
    CONVERT(TransactionType.CONVERT, "3. تحويل عملات"),
    EXPENSE(TransactionType.EXPENSE, "4. مصروف رأس مال"),
    REPAY(TransactionType.REPAY, "5. تعويض عجز")
}

enum class LedgerFilter(val key: String, val labelAr: String) {
    ALL("all", "الكل"),
    MATCH("match", "مبيعات"),
    PURCHASE("purchase", "شراء بضاعة"),
    CONVERT("convert", "تحويلات"),
    EXPENSE("expense", "مصروفات"),
    REPAY("repay", "تعويض")
}

@Entity(tableName = "ledger_entries")
data class LedgerEntry(
    @PrimaryKey val id: String = "tx_${UUID.randomUUID().toString().replace("-", "").take(12)}",
    val createdAt: Long = System.currentTimeMillis(),
    val displayDate: String = "",
    val type: String = TransactionType.MATCH.key,
    val currency: String = CurrencyCode.USD.code,
    val goodsCost: Double = 0.0,
    val cashDelta: Double = 0.0,
    val deficitDelta: Double = 0.0,
    val channel: String = CashChannel.DRAWER.rawValue,
    val note: String = "",
    // Convert metadata (populated when type == "convert")
    val convertFromCur: String? = null,
    val convertFromCh: String? = null,
    val convertToCh: String? = null,
    val convertAmount: Double? = null,
    val convertRate: Double? = null
)

data class CurrencyTotals(
    val goodsCost: Double = 0.0,
    val purchases: Double = 0.0,
    val drawer: Double = 0.0,
    val shamCash: Double = 0.0,
    val expenseFromCapital: Double = 0.0,
    val deficitOwed: Double = 0.0
) {
    val totalCash: Double get() = drawer + shamCash
}

data class ComputedLedger(
    val usd: CurrencyTotals = CurrencyTotals(),
    val syp: CurrencyTotals = CurrencyTotals(),
    val entriesNewestFirst: List<LedgerEntry> = emptyList()
)
