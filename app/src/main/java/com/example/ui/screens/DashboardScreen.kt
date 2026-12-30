package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.CashChannel
import com.example.data.model.ComputedLedger
import com.example.data.model.CurrencyCode
import com.example.data.model.OperationTab
import com.example.ui.components.AutoStyleHeaderCard
import com.example.ui.components.CurrencyKpiCard
import com.example.ui.components.OperationEntryCard

@Composable
fun DashboardScreen(
    ledger: ComputedLedger,
    activeTab: OperationTab,
    onSelectTab: (OperationTab) -> Unit,
    onAddMatch: (CurrencyCode, Double, Double, CashChannel, String) -> Unit,
    onAddPurchase: (CurrencyCode, Double, CashChannel, String) -> Unit,
    onAddConvert: (CurrencyCode, CashChannel, CashChannel, Double, Double) -> Unit,
    onAddExpense: (CurrencyCode, Double, CashChannel, String) -> Unit,
    onAddRepay: (CurrencyCode, Double, CashChannel, String) -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                AutoStyleHeaderCard(
                    onPrint = onPrint,
                    onShare = onShare,
                    onExportJson = onExportJson,
                    onImportJson = onImportJson,
                    onClearAll = onClearAll
                )
            }

            item(key = "kpis") {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CurrencyKpiCard(
                            currency = CurrencyCode.USD,
                            totals = ledger.usd,
                            modifier = Modifier.weight(1f)
                        )
                        CurrencyKpiCard(
                            currency = CurrencyCode.SYP,
                            totals = ledger.syp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    androidx.compose.foundation.layout.Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CurrencyKpiCard(currency = CurrencyCode.USD, totals = ledger.usd)
                        CurrencyKpiCard(currency = CurrencyCode.SYP, totals = ledger.syp)
                    }
                }
            }

            item(key = "entry_form") {
                OperationEntryCard(
                    activeTab = activeTab,
                    onSelectTab = onSelectTab,
                    onAddMatch = onAddMatch,
                    onAddPurchase = onAddPurchase,
                    onAddConvert = onAddConvert,
                    onAddExpense = onAddExpense,
                    onAddRepay = onAddRepay
                )
            }
        }
    }
}
