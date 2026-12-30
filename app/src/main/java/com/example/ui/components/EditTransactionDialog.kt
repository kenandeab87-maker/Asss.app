package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CashChannel
import com.example.data.model.CurrencyCode
import com.example.data.model.LedgerEntry
import com.example.data.model.TransactionType
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun EditTransactionDialog(
    entry: LedgerEntry,
    onDismiss: () -> Unit,
    onSave: (LedgerEntry) -> Unit
) {
    val type = TransactionType.fromKey(entry.type)

    var currency by remember(entry.id) { mutableStateOf(CurrencyCode.fromRaw(entry.currency)) }
    var channel by remember(entry.id) { mutableStateOf(CashChannel.fromRaw(entry.channel)) }
    var goodsCostText by remember(entry.id) { mutableStateOf(cleanNum(entry.goodsCost)) }
    var amountText by remember(entry.id) {
        val initial = when (type) {
            TransactionType.MATCH -> entry.cashDelta
            TransactionType.PURCHASE -> abs(if (entry.cashDelta != 0.0) entry.cashDelta else entry.goodsCost)
            TransactionType.EXPENSE -> abs(if (entry.cashDelta != 0.0) entry.cashDelta else entry.deficitDelta)
            TransactionType.REPAY -> abs(entry.cashDelta)
            TransactionType.CONVERT -> entry.convertAmount ?: 0.0
        }
        mutableStateOf(cleanNum(initial))
    }
    var fromCur by remember(entry.id) { mutableStateOf(CurrencyCode.fromRaw(entry.convertFromCur ?: entry.currency)) }
    var fromCh by remember(entry.id) { mutableStateOf(CashChannel.fromRaw(entry.convertFromCh)) }
    var toCh by remember(entry.id) { mutableStateOf(CashChannel.fromRaw(entry.convertToCh)) }
    var rateText by remember(entry.id) { mutableStateOf(cleanNum(entry.convertRate ?: 1.0)) }
    var note by remember(entry.id) { mutableStateOf(entry.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "${stringResource(R.string.edit_title)} — ${type.labelAr}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (type == TransactionType.CONVERT) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CurrencyDropdown(
                            label = "من عملة",
                            selected = fromCur,
                            onSelect = { fromCur = it },
                            modifier = Modifier.weight(1f)
                        )
                        ChannelDropdown(
                            label = "من صندوق",
                            selected = fromCh,
                            onSelect = { fromCh = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DarkNumberField(
                            value = amountText,
                            onValueChange = { amountText = it },
                            label = "المبلغ المحوّل",
                            modifier = Modifier.weight(1f)
                        )
                        DarkNumberField(
                            value = rateText,
                            onValueChange = { rateText = it },
                            label = "سعر الصرف",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ChannelDropdown(
                        label = "إلى صندوق",
                        selected = toCh,
                        onSelect = { toCh = it }
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CurrencyDropdown(
                            selected = currency,
                            onSelect = { currency = it },
                            modifier = Modifier.weight(1f)
                        )
                        ChannelDropdown(
                            label = "القناة",
                            selected = channel,
                            onSelect = { channel = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (type == TransactionType.MATCH) {
                        DarkNumberField(
                            value = goodsCostText,
                            onValueChange = { goodsCostText = it },
                            label = "قيمة البضاعة المباعة"
                        )
                    }
                    DarkNumberField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = if (type == TransactionType.MATCH) "الكاش الفعلي" else "المبلغ"
                    )
                }
                DarkTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "ملاحظة"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val updated = when (type) {
                        TransactionType.MATCH -> {
                            val cost = goodsCostText.toDoubleOrNull() ?: 0.0
                            entry.copy(
                                currency = currency.code,
                                channel = channel.rawValue,
                                goodsCost = cost,
                                cashDelta = amt,
                                deficitDelta = if (amt - cost < 0) abs(amt - cost) else 0.0,
                                note = note.trim()
                            )
                        }
                        TransactionType.PURCHASE -> entry.copy(
                            currency = currency.code,
                            channel = channel.rawValue,
                            goodsCost = abs(amt),
                            cashDelta = -abs(amt),
                            deficitDelta = 0.0,
                            note = note.trim()
                        )
                        TransactionType.EXPENSE -> entry.copy(
                            currency = currency.code,
                            channel = channel.rawValue,
                            cashDelta = -abs(amt),
                            deficitDelta = abs(amt),
                            note = note.trim()
                        )
                        TransactionType.REPAY -> entry.copy(
                            currency = currency.code,
                            channel = channel.rawValue,
                            cashDelta = abs(amt),
                            note = note.trim()
                        )
                        TransactionType.CONVERT -> {
                            val rate = (rateText.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.0001)
                            entry.copy(
                                convertFromCur = fromCur.code,
                                convertFromCh = fromCh.rawValue,
                                convertToCh = toCh.rawValue,
                                convertAmount = abs(amt),
                                convertRate = rate
                            )
                        }
                    }
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_edit_button")
            ) {
                Text(stringResource(R.string.save_edit))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(R.string.cancel), color = TextSecondary)
            }
        }
    )
}

private fun cleanNum(value: Double): String {
    return if (value == 0.0) ""
    else if (value % 1.0 == 0.0) value.toLong().toString()
    else value.toString()
}
