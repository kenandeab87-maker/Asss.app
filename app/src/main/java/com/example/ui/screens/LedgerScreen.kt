package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AccountingEngine
import com.example.data.model.LedgerEntry
import com.example.data.model.LedgerFilter
import com.example.data.model.TransactionType
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.LtrText
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberText
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.CrimsonText
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldText
import com.example.ui.theme.NumericCompactStyle
import com.example.ui.theme.SapphireSoft
import com.example.ui.theme.SapphireText
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceInset
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LedgerScreen(
    entries: List<LedgerEntry>,
    activeFilter: LedgerFilter,
    onSelectFilter: (LedgerFilter) -> Unit,
    onEditEntry: (LedgerEntry) -> Unit,
    onDeleteEntry: (LedgerEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "سجل الحركات",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            StatusPill(
                text = "${entries.size} حركة",
                containerColor = SurfaceInset,
                contentColor = TextSecondary
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LedgerFilter.entries.forEach { filter ->
                val selected = filter == activeFilter
                FilterChip(
                    selected = selected,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(filter.labelAr, maxLines = 1) },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SurfaceCard,
                        labelColor = TextPrimary,
                        selectedContainerColor = CrimsonPrimary,
                        selectedLabelColor = Color.White
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = BorderHairline,
                        selectedBorderColor = CrimsonPrimary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("filter_${filter.key}")
                )
            }
        }

        if (entries.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                EmptyLedgerState()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = entries, key = { it.id }) { row ->
                    TransactionRowCard(
                        entry = row,
                        onEdit = { onEditEntry(row) },
                        onDelete = { onDeleteEntry(row) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionRowCard(
    entry: LedgerEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val type = TransactionType.fromKey(entry.type)
    val (pillBg, pillFg) = when (type) {
        TransactionType.MATCH -> EmeraldSoft to EmeraldText
        TransactionType.PURCHASE -> SapphireSoft to SapphireText
        TransactionType.CONVERT -> SapphireSoft to SapphireText
        TransactionType.EXPENSE -> AmberSoft to AmberText
        TransactionType.REPAY -> EmeraldSoft to EmeraldText
    }

    val goodsText = if (entry.goodsCost > 0.0) {
        AccountingEngine.formatAmount(entry.goodsCost, entry.currency)
    } else "—"

    val cashText = if (entry.cashDelta != 0.0) {
        val sign = if (entry.cashDelta > 0) "+" else ""
        "$sign${AccountingEngine.formatAmount(entry.cashDelta, entry.currency)}"
    } else "0"

    val cashColor = when {
        entry.cashDelta > 0 -> EmeraldText
        entry.cashDelta < 0 -> CrimsonText
        else -> TextSecondary
    }

    val deficitText = if (entry.deficitDelta != 0.0) {
        val sign = if (entry.deficitDelta > 0) "+" else ""
        "$sign${AccountingEngine.formatAmount(entry.deficitDelta, entry.currency)}"
    } else "0"

    val deficitColor = when {
        entry.deficitDelta > 0 -> CrimsonText
        entry.deficitDelta < 0 -> EmeraldText
        else -> TextSecondary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_card_${entry.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    StatusPill(
                        text = type.labelAr,
                        containerColor = pillBg,
                        contentColor = pillFg
                    )
                    LtrText(
                        text = entry.currency,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Touch-target safe 48dp IconButtons
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_tx_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit_tx),
                            tint = SapphireText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_tx_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_tx),
                            tint = CrimsonText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCol("البضاعة", goodsText, TextPrimary, Modifier.weight(1f))
                MetricCol("الكاش", cashText, cashColor, Modifier.weight(1f))
                MetricCol("العجز", deficitText, deficitColor, Modifier.weight(1f))
            }

            HorizontalDivider(color = BorderHairline, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.channel,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.size(8.dp))
                LtrText(
                    text = entry.displayDate,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }

            if (entry.note.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceInset,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCol(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        LtrText(
            text = value,
            style = NumericCompactStyle.copy(color = color)
        )
    }
}
