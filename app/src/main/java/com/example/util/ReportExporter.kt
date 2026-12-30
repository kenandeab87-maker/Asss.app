package com.example.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.AccountingEngine
import com.example.data.model.ComputedLedger
import com.example.data.model.CurrencyCode
import com.example.data.model.TransactionType

object ReportExporter {

    fun buildPlainTextSummary(ledger: ComputedLedger): String = buildString {
        appendLine("تقرير اوتو ستايل (AS) — حارس رأس المال")
        appendLine("التاريخ: ${AccountingEngine.nowDisplayDate()}")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("الدولار الأمريكي (USD)")
        appendLine("• قيمة البضاعة المباعة: ${AccountingEngine.formatAmount(ledger.usd.goodsCost, CurrencyCode.USD)}")
        appendLine("• مشتريات بضاعة: ${AccountingEngine.formatAmount(ledger.usd.purchases, CurrencyCode.USD)}")
        appendLine("• الكاش المتبقي: ${AccountingEngine.formatAmount(ledger.usd.totalCash, CurrencyCode.USD)} (درج: ${AccountingEngine.formatCompact(ledger.usd.drawer, CurrencyCode.USD)} | شام كاش: ${AccountingEngine.formatCompact(ledger.usd.shamCash, CurrencyCode.USD)})")
        appendLine("• مصروف رأس مال: ${AccountingEngine.formatAmount(ledger.usd.expenseFromCapital, CurrencyCode.USD)}")
        appendLine("• عجز مستحق التعويض: ${AccountingEngine.formatAmount(ledger.usd.deficitOwed, CurrencyCode.USD)}")
        appendLine()
        appendLine("الليرة السورية الجديدة (SYP)")
        appendLine("• قيمة البضاعة المباعة: ${AccountingEngine.formatAmount(ledger.syp.goodsCost, CurrencyCode.SYP)}")
        appendLine("• مشتريات بضاعة: ${AccountingEngine.formatAmount(ledger.syp.purchases, CurrencyCode.SYP)}")
        appendLine("• الكاش المتبقي: ${AccountingEngine.formatAmount(ledger.syp.totalCash, CurrencyCode.SYP)} (درج: ${AccountingEngine.formatCompact(ledger.syp.drawer, CurrencyCode.SYP)} | شام كاش: ${AccountingEngine.formatCompact(ledger.syp.shamCash, CurrencyCode.SYP)})")
        appendLine("• مصروف رأس مال: ${AccountingEngine.formatAmount(ledger.syp.expenseFromCapital, CurrencyCode.SYP)}")
        appendLine("• عجز مستحق التعويض: ${AccountingEngine.formatAmount(ledger.syp.deficitOwed, CurrencyCode.SYP)}")
        appendLine("━━━━━━━━━━━━━━━━━━━━")
        appendLine("عدد الحركات: ${ledger.entriesNewestFirst.size}")
    }

    fun shareSummary(context: Context, ledger: ComputedLedger) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "تقرير اوتو ستايل (AS)")
            putExtra(Intent.EXTRA_TEXT, buildPlainTextSummary(ledger))
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة تقرير اوتو ستايل"))
    }

    fun printHtmlReport(context: Context, ledger: ComputedLedger) {
        val html = buildPrintableHtml(ledger)
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = webView.createPrintDocumentAdapter("AutoStyle_Report")
                printManager.print(
                    "AutoStyle_Report",
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun buildPrintableHtml(ledger: ComputedLedger): String {
        val rowsHtml = ledger.entriesNewestFirst.joinToString("\n") { row ->
            val typeLabel = TransactionType.fromKey(row.type).labelAr
            val goods = if (row.goodsCost > 0.0) AccountingEngine.formatAmount(row.goodsCost, row.currency) else "—"
            val cash = if (row.cashDelta != 0.0) {
                val prefix = if (row.cashDelta > 0) "+" else ""
                "$prefix${AccountingEngine.formatAmount(row.cashDelta, row.currency)}"
            } else "0"
            val deficit = if (row.deficitDelta != 0.0) {
                val prefix = if (row.deficitDelta > 0) "+" else ""
                "$prefix${AccountingEngine.formatAmount(row.deficitDelta, row.currency)}"
            } else "0"
            """
            <tr>
              <td>${escapeHtml(row.displayDate)}</td>
              <td>${escapeHtml(typeLabel)}</td>
              <td dir="ltr">${escapeHtml(row.currency)}</td>
              <td dir="ltr">${escapeHtml(goods)}</td>
              <td dir="ltr">${escapeHtml(cash)}</td>
              <td dir="ltr">${escapeHtml(deficit)}</td>
              <td>${escapeHtml(row.channel)}</td>
              <td>${escapeHtml(row.note)}</td>
            </tr>
            """.trimIndent()
        }

        return """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
          <meta charset="UTF-8" />
          <style>
            body { font-family: sans-serif; color: #111; padding: 12px; }
            h1 { margin: 0 0 4px; font-size: 18px; }
            .meta { color: #555; font-size: 12px; margin-bottom: 14px; border-bottom: 2px solid #111; padding-bottom: 8px; }
            .grid { display: flex; gap: 12px; margin-bottom: 16px; }
            .box { flex: 1; border: 1px solid #cbd5e1; border-radius: 8px; padding: 10px; background: #f8fafc; font-size: 12px; }
            .box h2 { margin: 0 0 6px; font-size: 14px; }
            table { width: 100%; border-collapse: collapse; font-size: 11px; }
            th, td { border: 1px solid #cbd5e1; padding: 6px; text-align: right; }
            th { background: #e2e8f0; }
          </style>
        </head>
        <body>
          <h1>تقرير اوتو ستايل (AS) — مطابقة الصناديق ورأس المال</h1>
          <div class="meta">تاريخ الطباعة: ${AccountingEngine.nowDisplayDate()} • عدد الحركات: ${ledger.entriesNewestFirst.size}</div>
          <div class="grid">
            <div class="box">
              <h2>الدولار الأمريكي (USD)</h2>
              <div>البضاعة المباعة: <b dir="ltr">${AccountingEngine.formatAmount(ledger.usd.goodsCost, CurrencyCode.USD)}</b></div>
              <div>مشتريات البضاعة: <b dir="ltr">${AccountingEngine.formatAmount(ledger.usd.purchases, CurrencyCode.USD)}</b></div>
              <div>الكاش المتبقي: <b dir="ltr">${AccountingEngine.formatAmount(ledger.usd.totalCash, CurrencyCode.USD)}</b> (درج: ${AccountingEngine.formatCompact(ledger.usd.drawer, CurrencyCode.USD)} | شام: ${AccountingEngine.formatCompact(ledger.usd.shamCash, CurrencyCode.USD)})</div>
              <div>مصروف رأس مال: <b dir="ltr">${AccountingEngine.formatAmount(ledger.usd.expenseFromCapital, CurrencyCode.USD)}</b></div>
              <div>عجز مستحق: <b dir="ltr">${AccountingEngine.formatAmount(ledger.usd.deficitOwed, CurrencyCode.USD)}</b></div>
            </div>
            <div class="box">
              <h2>الليرة السورية الجديدة (SYP)</h2>
              <div>البضاعة المباعة: <b dir="ltr">${AccountingEngine.formatAmount(ledger.syp.goodsCost, CurrencyCode.SYP)}</b></div>
              <div>مشتريات البضاعة: <b dir="ltr">${AccountingEngine.formatAmount(ledger.syp.purchases, CurrencyCode.SYP)}</b></div>
              <div>الكاش المتبقي: <b dir="ltr">${AccountingEngine.formatAmount(ledger.syp.totalCash, CurrencyCode.SYP)}</b> (درج: ${AccountingEngine.formatCompact(ledger.syp.drawer, CurrencyCode.SYP)} | شام: ${AccountingEngine.formatCompact(ledger.syp.shamCash, CurrencyCode.SYP)})</div>
              <div>مصروف رأس مال: <b dir="ltr">${AccountingEngine.formatAmount(ledger.syp.expenseFromCapital, CurrencyCode.SYP)}</b></div>
              <div>عجز مستحق: <b dir="ltr">${AccountingEngine.formatAmount(ledger.syp.deficitOwed, CurrencyCode.SYP)}</b></div>
            </div>
          </div>
          <table>
            <thead>
              <tr>
                <th>التاريخ</th><th>النوع</th><th>العملة</th><th>قيمة البضاعة</th><th>تأثير الكاش</th><th>تأثير العجز</th><th>القناة</th><th>ملاحظة</th>
              </tr>
            </thead>
            <tbody>
              $rowsHtml
            </tbody>
          </table>
        </body>
        </html>
        """.trimIndent()
    }
}
