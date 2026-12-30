package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountingEngine
import com.example.data.model.CashChannel
import com.example.data.model.CurrencyCode
import com.example.data.model.OperationTab
import com.example.ui.theme.AmberAction
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SapphireAction
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceInset
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun OperationEntryCard(
    activeTab: OperationTab,
    onSelectTab: (OperationTab) -> Unit,
    onAddMatch: (CurrencyCode, Double, Double, CashChannel, String) -> Unit,
    onAddPurchase: (CurrencyCode, Double, CashChannel, String) -> Unit,
    onAddConvert: (CurrencyCode, CashChannel, CashChannel, Double, Double) -> Unit,
    onAddExpense: (CurrencyCode, Double, CashChannel, String) -> Unit,
    onAddRepay: (CurrencyCode, Double, CashChannel, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OperationTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        label = {
                            Text(
                                text = tab.titleAr,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceInset,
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
                            .testTag("tab_${tab.type.key}")
                    )
                }
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = spring(stiffness = 500f)) togetherWith
                        fadeOut(animationSpec = spring(stiffness = 500f))
                },
                label = "operation_form_switch"
            ) { tab ->
                when (tab) {
                    OperationTab.MATCH -> MatchForm(onSubmit = onAddMatch)
                    OperationTab.PURCHASE -> PurchaseForm(onSubmit = onAddPurchase)
                    OperationTab.CONVERT -> ConvertForm(onSubmit = onAddConvert)
                    OperationTab.EXPENSE -> ExpenseForm(onSubmit = onAddExpense)
                    OperationTab.REPAY -> RepayForm(onSubmit = onAddRepay)
                }
            }
        }
    }
}

@Composable
private fun MatchForm(
    onSubmit: (CurrencyCode, Double, Double, CashChannel, String) -> Unit
) {
    var currency by remember { mutableStateOf(CurrencyCode.USD) }
    var costText by remember { mutableStateOf("") }
    var cashText by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf(CashChannel.DRAWER) }
    var note by remember { mutableStateOf("") }

    val cost = costText.toDoubleOrNull() ?: 0.0
    val cash = cashText.toDoubleOrNull() ?: 0.0
    val diff = cash - cost
    val canSubmit = costText.isNotBlank() && cashText.isNotBlank() && cost >= 0.0 && cash >= 0.0

    val (previewText, tone) = when {
        cost == 0.0 && cash == 0.0 -> "أدخل قيمة البضاعة والكاش الفعلي لمعاينة الفارق تلقائياً." to PreviewTone.OK
        diff < 0.0 -> "تنبيه: يوجد عجز بقيمة ${AccountingEngine.formatAmount(abs(diff), currency)} — سيتم إضافته إلى العجز الواجب تعويضه من الأرباح." to PreviewTone.DEFICIT
        else -> "مطابق (فائض ${AccountingEngine.formatAmount(diff, currency)}). رأس مال البضاعة محفوظ." to PreviewTone.OK
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CurrencyDropdown(
                selected = currency,
                onSelect = { currency = it },
                modifier = Modifier.weight(1f)
            )
            ChannelDropdown(
                label = "قناة التحصيل",
                selected = channel,
                onSelect = { channel = it },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DarkNumberField(
                value = costText,
                onValueChange = { costText = it },
                label = "قيمة البضاعة المباعة",
                placeholder = "100",
                modifier = Modifier
                    .weight(1f)
                    .testTag("match_cost_input")
            )
            DarkNumberField(
                value = cashText,
                onValueChange = { cashText = it },
                label = "الكاش الفعلي باليد",
                placeholder = "100",
                modifier = Modifier
                    .weight(1f)
                    .testTag("match_cash_input")
            )
        }
        DarkTextField(
            value = note,
            onValueChange = { note = it },
            label = "ملاحظة (اختياري)",
            placeholder = "شاشة / ليد / فاتورة...",
            modifier = Modifier.testTag("match_note_input")
        )
        PreviewBanner(text = previewText, tone = tone)
        ActionSubmitButton(
            text = "حفظ المطابقة",
            containerColor = CrimsonPrimary,
            enabled = canSubmit,
            testTag = "submit_match_button",
            onClick = {
                onSubmit(currency, cost, cash, channel, note)
                costText = ""
                cashText = ""
                note = ""
            }
        )
    }
}

@Composable
private fun PurchaseForm(
    onSubmit: (CurrencyCode, Double, CashChannel, String) -> Unit
) {
    var currency by remember { mutableStateOf(CurrencyCode.USD) }
    var amountText by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf(CashChannel.DRAWER) }
    var note by remember { mutableStateOf("") }

    val amount = amountText.toDoubleOrNull() ?: 0.0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CurrencyDropdown(
                selected = currency,
                onSelect = { currency = it },
                modifier = Modifier.weight(1f)
            )
            ChannelDropdown(
                label = "الدفع من أي صندوق؟",
                selected = channel,
                onSelect = { channel = it },
                modifier = Modifier.weight(1f)
            )
        }
        DarkNumberField(
            value = amountText,
            onValueChange = { amountText = it },
            label = "قيمة البضاعة المشتراة",
            placeholder = "250",
            modifier = Modifier.testTag("purchase_amount_input")
        )
        DarkTextField(
            value = note,
            onValueChange = { note = it },
            label = "ملاحظة / مورد (اختياري)",
            placeholder = "شراء كاميرات / شاشات / دفعة مورد..."
        )
        PreviewBanner(
            text = "يُخصم المبلغ من الصندوق المختار ويُضاف إلى مشتريات البضاعة لمطابقة الكاش — بدون تسجيله كمصروف أو عجز.",
            tone = PreviewTone.OK
        )
        ActionSubmitButton(
            text = "تسجيل شراء بضاعة (بدون عجز)",
            containerColor = EmeraldAction,
            enabled = amount > 0.0,
            testTag = "submit_purchase_button",
            onClick = {
                onSubmit(currency, amount, channel, note)
                amountText = ""
                note = ""
            }
        )
    }
}

@Composable
private fun ConvertForm(
    onSubmit: (CurrencyCode, CashChannel, CashChannel, Double, Double) -> Unit
) {
    var fromCur by remember { mutableStateOf(CurrencyCode.SYP) }
    var fromChannel by remember { mutableStateOf(CashChannel.DRAWER) }
    var toChannel by remember { mutableStateOf(CashChannel.DRAWER) }
    var amountText by remember { mutableStateOf("") }
    var rateText by remember { mutableStateOf("") }

    val toCur = if (fromCur == CurrencyCode.SYP) CurrencyCode.USD else CurrencyCode.SYP
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val rate = rateText.toDoubleOrNull() ?: 0.0
    val converted = if (amount > 0.0 && rate > 0.0) {
        if (fromCur == CurrencyCode.SYP) amount / rate else amount * rate
    } else 0.0

    val previewText = if (amount > 0.0 && rate > 0.0) {
        "سيُخصم ${AccountingEngine.formatAmount(amount, fromCur)} ويُضاف ${AccountingEngine.formatAmount(converted, toCur)} إلى الصندوق الهدف — العجز: 0."
    } else {
        "تحويل مباشر بين الصناديق — بدون أي تأثير على العجز."
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CurrencyDropdown(
                label = "من عملة",
                selected = fromCur,
                onSelect = { fromCur = it },
                modifier = Modifier.weight(1f)
            )
            ChannelDropdown(
                label = "من صندوق",
                selected = fromChannel,
                onSelect = { fromChannel = it },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DarkNumberField(
                value = amountText,
                onValueChange = { amountText = it },
                label = "المبلغ المحوّل",
                placeholder = if (fromCur == CurrencyCode.SYP) "100000" else "100",
                modifier = Modifier
                    .weight(1f)
                    .testTag("convert_amount_input")
            )
            DarkNumberField(
                value = rateText,
                onValueChange = { rateText = it },
                label = "سعر الصرف (ل.س / 1$)",
                placeholder = "115",
                modifier = Modifier
                    .weight(1f)
                    .testTag("convert_rate_input")
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SurfaceInset,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("إلى عملة", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(toCur.labelAr, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1)
                }
            }
            ChannelDropdown(
                label = "إلى صندوق",
                selected = toChannel,
                onSelect = { toChannel = it },
                modifier = Modifier.weight(1f)
            )
        }
        PreviewBanner(text = previewText, tone = PreviewTone.INFO)
        ActionSubmitButton(
            text = "تنفيذ التحويل بين الصناديق",
            containerColor = SapphireAction,
            enabled = amount > 0.0 && rate > 0.0,
            testTag = "submit_convert_button",
            onClick = {
                onSubmit(fromCur, fromChannel, toChannel, amount, rate)
                amountText = ""
            }
        )
    }
}

@Composable
private fun ExpenseForm(
    onSubmit: (CurrencyCode, Double, CashChannel, String) -> Unit
) {
    var currency by remember { mutableStateOf(CurrencyCode.USD) }
    var amountText by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf(CashChannel.DRAWER) }
    var note by remember { mutableStateOf("") }

    val amount = amountText.toDoubleOrNull() ?: 0.0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CurrencyDropdown(
                selected = currency,
                onSelect = { currency = it },
                modifier = Modifier.weight(1f)
            )
            ChannelDropdown(
                label = "من أي قناة سحبت؟",
                selected = channel,
                onSelect = { channel = it },
                modifier = Modifier.weight(1f)
            )
        }
        DarkNumberField(
            value = amountText,
            onValueChange = { amountText = it },
            label = "المبلغ المصروف من رأس المال",
            placeholder = "كم سحبت من الكاش؟",
            modifier = Modifier.testTag("expense_amount_input")
        )
        DarkTextField(
            value = note,
            onValueChange = { note = it },
            label = "سبب الصرف (مطلوب)",
            placeholder = "شخصي / كهرباء / شحن / نقل...",
            modifier = Modifier.testTag("expense_note_input")
        )
        PreviewBanner(
            text = "هذا المبلغ سيُخصم فوراً من الكاش الفعلي ويُضاف تلقائياً إلى العجز المستحق تعويضه من الأرباح.",
            tone = PreviewTone.DEFICIT
        )
        ActionSubmitButton(
            text = "تسجيل المصروف وإضافته للعجز",
            containerColor = AmberAction,
            contentColor = Color(0xFF111111),
            enabled = amount > 0.0 && note.isNotBlank(),
            testTag = "submit_expense_button",
            onClick = {
                onSubmit(currency, amount, channel, note)
                amountText = ""
                note = ""
            }
        )
    }
}

@Composable
private fun RepayForm(
    onSubmit: (CurrencyCode, Double, CashChannel, String) -> Unit
) {
    var currency by remember { mutableStateOf(CurrencyCode.USD) }
    var amountText by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf(CashChannel.DRAWER) }
    var note by remember { mutableStateOf("") }

    val amount = amountText.toDoubleOrNull() ?: 0.0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CurrencyDropdown(
                selected = currency,
                onSelect = { currency = it },
                modifier = Modifier.weight(1f)
            )
            ChannelDropdown(
                label = "أين وضعت المبلغ؟",
                selected = channel,
                onSelect = { channel = it },
                modifier = Modifier.weight(1f)
            )
        }
        DarkNumberField(
            value = amountText,
            onValueChange = { amountText = it },
            label = "مبلغ التعويض من الأرباح",
            placeholder = "المبلغ الذي أرجعته",
            modifier = Modifier.testTag("repay_amount_input")
        )
        DarkTextField(
            value = note,
            onValueChange = { note = it },
            label = "ملاحظة (اختياري)",
            placeholder = "تعويض من ربح الأسبوع..."
        )
        PreviewBanner(
            text = "سيُضاف المبلغ للكاش الفعلي ويُخصم تلقائياً من العجز المستحق.",
            tone = PreviewTone.OK
        )
        ActionSubmitButton(
            text = "تسجيل تعويض العجز",
            containerColor = EmeraldAction,
            enabled = amount > 0.0,
            testTag = "submit_repay_button",
            onClick = {
                onSubmit(currency, amount, channel, note)
                amountText = ""
                note = ""
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyDropdown(
    selected: CurrencyCode,
    onSelect: (CurrencyCode) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "العملة"
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected.code,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = autoStyleFieldColors(),
            shape = RoundedCornerShape(10.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SurfaceInset
        ) {
            CurrencyCode.entries.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.labelAr, color = TextPrimary) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelDropdown(
    label: String,
    selected: CashChannel,
    onSelect: (CashChannel) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected.rawValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, maxLines = 1) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = autoStyleFieldColors(),
            shape = RoundedCornerShape(10.dp),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SurfaceInset
        ) {
            CashChannel.entries.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.rawValue, color = TextPrimary) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun DarkNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d*$"))) {
                onValueChange(next)
            }
        },
        label = { Text(label, maxLines = 1) },
        placeholder = { Text(placeholder, color = TextSecondary.copy(alpha = 0.6f)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = autoStyleFieldColors(),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun DarkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        placeholder = { Text(placeholder, color = TextSecondary.copy(alpha = 0.6f)) },
        singleLine = minLines == 1,
        minLines = minLines,
        shape = RoundedCornerShape(10.dp),
        colors = autoStyleFieldColors(),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun autoStyleFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CrimsonPrimary,
    unfocusedBorderColor = BorderHairline,
    focusedContainerColor = ObsidianBg,
    unfocusedContainerColor = ObsidianBg,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = TextSecondary,
    unfocusedLabelColor = TextSecondary,
    cursorColor = CrimsonPrimary,
    focusedTrailingIconColor = TextSecondary,
    unfocusedTrailingIconColor = TextSecondary
)

@Composable
private fun ActionSubmitButton(
    text: String,
    containerColor: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    contentColor: Color = Color.White
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = BorderStrong.copy(alpha = 0.5f),
            disabledContentColor = TextSecondary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
    }
    Spacer(modifier = Modifier.height(2.dp))
}
