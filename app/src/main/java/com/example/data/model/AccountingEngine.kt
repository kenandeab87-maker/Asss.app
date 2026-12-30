package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object AccountingEngine {

    private val dateFormatter = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)

    fun nowDisplayDate(epochMillis: Long = System.currentTimeMillis()): String =
        dateFormatter.format(Date(epochMillis))

    fun formatAmount(amount: Double, currencyCode: String): String {
        val code = if (currencyCode.equals("SYP", ignoreCase = true)) CurrencyCode.SYP else CurrencyCode.USD
        return formatAmount(amount, code)
    }

    fun formatAmount(amount: Double, currency: CurrencyCode): String {
        return if (currency == CurrencyCode.USD) {
            val nf = NumberFormat.getNumberInstance(Locale.US).apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }
            "${nf.format(amount)} $"
        } else {
            val nf = NumberFormat.getNumberInstance(Locale.US).apply {
                minimumFractionDigits = 0
                maximumFractionDigits = 0
            }
            "${nf.format(amount)} ل.س"
        }
    }

    fun formatCompact(amount: Double, currency: CurrencyCode): String {
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = if (currency == CurrencyCode.USD) 2 else 0
        }
        return nf.format(amount)
    }

    /**
     * Exact chronological recomputation matching autostyle_cash_guard_v4 recomputeTotals().
     */
    fun computeLedger(rawEntries: List<LedgerEntry>): ComputedLedger {
        val chronological = rawEntries.sortedBy { it.createdAt }

        var usdGoods = 0.0
        var usdPurchases = 0.0
        var usdDrawer = 0.0
        var usdSham = 0.0
        var usdExpense = 0.0
        var usdDeficit = 0.0

        var sypGoods = 0.0
        var sypPurchases = 0.0
        var sypDrawer = 0.0
        var sypSham = 0.0
        var sypExpense = 0.0
        var sypDeficit = 0.0

        fun addCash(cur: CurrencyCode, channel: String, delta: Double) {
            val isSham = channel == CashChannel.SHAM_CASH.rawValue || channel.contains("شام")
            if (cur == CurrencyCode.USD) {
                if (isSham) usdSham += delta else usdDrawer += delta
            } else {
                if (isSham) sypSham += delta else sypDrawer += delta
            }
        }

        val recomputedChrono = chronological.map { row ->
            when (TransactionType.fromKey(row.type)) {
                TransactionType.MATCH -> {
                    val cur = CurrencyCode.fromRaw(row.currency)
                    val cost = row.goodsCost
                    val cash = row.cashDelta
                    val diff = cash - cost
                    val deficit = if (diff < 0.0) abs(diff) else 0.0
                    if (cur == CurrencyCode.USD) {
                        usdGoods += cost
                        usdDeficit += deficit
                    } else {
                        sypGoods += cost
                        sypDeficit += deficit
                    }
                    addCash(cur, row.channel, cash)
                    row.copy(deficitDelta = deficit)
                }

                TransactionType.PURCHASE -> {
                    val cur = CurrencyCode.fromRaw(row.currency)
                    val amt = abs(if (row.cashDelta != 0.0) row.cashDelta else row.goodsCost)
                    if (cur == CurrencyCode.USD) usdPurchases += amt else sypPurchases += amt
                    addCash(cur, row.channel, -amt)
                    row.copy(goodsCost = amt, cashDelta = -amt, deficitDelta = 0.0)
                }

                TransactionType.EXPENSE -> {
                    val cur = CurrencyCode.fromRaw(row.currency)
                    val amt = abs(if (row.cashDelta != 0.0) row.cashDelta else row.deficitDelta)
                    if (cur == CurrencyCode.USD) {
                        usdExpense += amt
                        usdDeficit += amt
                    } else {
                        sypExpense += amt
                        sypDeficit += amt
                    }
                    addCash(cur, row.channel, -amt)
                    row.copy(cashDelta = -amt, deficitDelta = amt)
                }

                TransactionType.REPAY -> {
                    val cur = CurrencyCode.fromRaw(row.currency)
                    val amt = abs(row.cashDelta)
                    val owed = if (cur == CurrencyCode.USD) usdDeficit else sypDeficit
                    val applied = min(amt, owed)
                    if (cur == CurrencyCode.USD) {
                        usdDeficit = max(0.0, owed - applied)
                    } else {
                        sypDeficit = max(0.0, owed - applied)
                    }
                    addCash(cur, row.channel, amt)
                    row.copy(cashDelta = amt, deficitDelta = -applied)
                }

                TransactionType.CONVERT -> {
                    val fromCur = CurrencyCode.fromRaw(row.convertFromCur ?: row.currency)
                    val toCur = if (fromCur == CurrencyCode.SYP) CurrencyCode.USD else CurrencyCode.SYP
                    val fromCh = row.convertFromCh ?: CashChannel.DRAWER.rawValue
                    val toCh = row.convertToCh ?: CashChannel.DRAWER.rawValue
                    val amt = row.convertAmount ?: 0.0
                    val rate = (row.convertRate ?: 0.0).let { if (it <= 0.0) 1.0 else it }
                    val converted = if (fromCur == CurrencyCode.SYP) amt / rate else amt * rate
                    addCash(fromCur, fromCh, -amt)
                    addCash(toCur, toCh, converted)
                    row.copy(
                        currency = "${fromCur.code}→${toCur.code}",
                        channel = "$fromCh → $toCh",
                        cashDelta = 0.0,
                        deficitDelta = 0.0,
                        note = "خصم ${formatAmount(amt, fromCur)} وإضافة ${formatAmount(converted, toCur)} (سعر $rate)"
                    )
                }
            }
        }

        return ComputedLedger(
            usd = CurrencyTotals(
                goodsCost = usdGoods,
                purchases = usdPurchases,
                drawer = usdDrawer,
                shamCash = usdSham,
                expenseFromCapital = usdExpense,
                deficitOwed = usdDeficit
            ),
            syp = CurrencyTotals(
                goodsCost = sypGoods,
                purchases = sypPurchases,
                drawer = sypDrawer,
                shamCash = sypSham,
                expenseFromCapital = sypExpense,
                deficitOwed = sypDeficit
            ),
            entriesNewestFirst = recomputedChrono.reversed()
        )
    }

    /**
     * Exports JSON strictly compatible with autostyle_cash_guard_v4 format.
     */
    fun exportToJson(computed: ComputedLedger): String {
        val root = JSONObject()
        val totals = JSONObject()

        fun totalsJson(t: CurrencyTotals) = JSONObject().apply {
            put("goodsCost", t.goodsCost)
            put("purchases", t.purchases)
            put("drawer", t.drawer)
            put("shamCash", t.shamCash)
            put("expenseFromCapital", t.expenseFromCapital)
            put("deficitOwed", t.deficitOwed)
        }

        totals.put("USD", totalsJson(computed.usd))
        totals.put("SYP", totalsJson(computed.syp))
        root.put("totals", totals)

        val logsArr = JSONArray()
        for (row in computed.entriesNewestFirst) {
            val obj = JSONObject().apply {
                put("id", row.id)
                put("createdAt", row.createdAt)
                put("date", row.displayDate.ifBlank { nowDisplayDate(row.createdAt) })
                put("type", row.type)
                put("currency", row.currency)
                put("goodsCost", row.goodsCost)
                put("cashDelta", row.cashDelta)
                put("deficitDelta", row.deficitDelta)
                put("channel", row.channel)
                put("note", row.note)
                if (row.type == TransactionType.CONVERT.key) {
                    val meta = JSONObject().apply {
                        put("fromCur", row.convertFromCur ?: "SYP")
                        put("fromCh", row.convertFromCh ?: CashChannel.DRAWER.rawValue)
                        put("toCh", row.convertToCh ?: CashChannel.DRAWER.rawValue)
                        put("amount", row.convertAmount ?: 0.0)
                        put("rate", row.convertRate ?: 1.0)
                    }
                    put("meta", meta)
                }
            }
            logsArr.put(obj)
        }
        root.put("logs", logsArr)
        return root.toString(2)
    }

    /**
     * Imports JSON from either autostyle_cash_guard_v4 web export or Android export.
     */
    fun importFromJson(jsonString: String): List<LedgerEntry> {
        val root = JSONObject(jsonString)
        val logsArr = root.optJSONArray("logs") ?: throw IllegalArgumentException("ملف JSON لا يحتوي على قائمة logs.")
        val baseTime = System.currentTimeMillis()
        val result = mutableListOf<LedgerEntry>()

        for (i in 0 until logsArr.length()) {
            val obj = logsArr.getJSONObject(i)
            val id = obj.optString("id").ifBlank { "tx_imp_${baseTime}_$i" }
            val createdAt = if (obj.has("createdAt")) {
                obj.optLong("createdAt", baseTime - (i * 1000L))
            } else {
                // Web exports store logs newest-first, so preserve order chronologically
                baseTime - (i * 1000L)
            }
            val displayDate = obj.optString("date").ifBlank { nowDisplayDate(createdAt) }
            val meta = obj.optJSONObject("meta")
            result.add(
                LedgerEntry(
                    id = id,
                    createdAt = createdAt,
                    displayDate = displayDate,
                    type = obj.optString("type", TransactionType.MATCH.key),
                    currency = obj.optString("currency", "USD"),
                    goodsCost = obj.optDouble("goodsCost", 0.0),
                    cashDelta = obj.optDouble("cashDelta", 0.0),
                    deficitDelta = obj.optDouble("deficitDelta", 0.0),
                    channel = obj.optString("channel", CashChannel.DRAWER.rawValue),
                    note = obj.optString("note", ""),
                    convertFromCur = meta?.optString("fromCur"),
                    convertFromCh = meta?.optString("fromCh"),
                    convertToCh = meta?.optString("toCh"),
                    convertAmount = if (meta != null) meta.optDouble("amount", 0.0) else null,
                    convertRate = if (meta != null) meta.optDouble("rate", 1.0) else null
                )
            )
        }
        return result
    }
}
