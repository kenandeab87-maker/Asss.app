package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AccountingEngine
import com.example.data.model.CurrencyCode
import com.example.data.model.CurrencyTotals
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberText
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CrimsonContainerText
import com.example.ui.theme.CrimsonGlowDark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.CrimsonText
import com.example.ui.theme.EmeraldContainerText
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldText
import com.example.ui.theme.NumericCompactStyle
import com.example.ui.theme.NumericKpiStyle
import com.example.ui.theme.SapphireAction
import com.example.ui.theme.SapphireContainerText
import com.example.ui.theme.SapphireSoft
import com.example.ui.theme.SapphireText
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceInset
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutoStyleHeaderCard(
    onPrint: () -> Unit,
    onShare: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderHairline),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(SurfaceCard, CrimsonGlowDark)
                    )
                )
                .border(
                    width = 0.dp,
                    color = Color.Transparent
                )
        ) {
            // Signature right-edge crimson accent bar (start side in RTL)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(5.dp)
                    .height(132.dp)
                    .background(CrimsonPrimary)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CrimsonPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.brand_code),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.brand_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.brand_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeaderActionChip(
                        label = stringResource(R.string.action_print),
                        icon = Icons.Outlined.Print,
                        containerColor = SapphireAction,
                        contentColor = Color.White,
                        borderColor = SapphireAction,
                        testTag = "print_report_button",
                        onClick = onPrint
                    )
                    HeaderActionChip(
                        label = stringResource(R.string.action_share),
                        icon = Icons.Outlined.Share,
                        testTag = "share_report_button",
                        onClick = onShare
                    )
                    HeaderActionChip(
                        label = stringResource(R.string.action_export),
                        icon = Icons.Outlined.Upload,
                        testTag = "export_json_button",
                        onClick = onExportJson
                    )
                    HeaderActionChip(
                        label = stringResource(R.string.action_import),
                        icon = Icons.Outlined.Download,
                        testTag = "import_json_button",
                        onClick = onImportJson
                    )
                    HeaderActionChip(
                        label = stringResource(R.string.action_clear),
                        icon = Icons.Outlined.DeleteSweep,
                        containerColor = CrimsonSoft,
                        contentColor = CrimsonText,
                        borderColor = CrimsonPrimary.copy(alpha = 0.65f),
                        testTag = "clear_all_button",
                        onClick = onClearAll
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderActionChip(
    label: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    containerColor: Color = SurfaceInset,
    contentColor: Color = TextPrimary,
    borderColor: Color = BorderHairline
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1
        )
    }
}

@Composable
fun CurrencyKpiCard(
    currency: CurrencyCode,
    totals: CurrencyTotals,
    modifier: Modifier = Modifier
) {
    val title = if (currency == CurrencyCode.USD) {
        stringResource(R.string.usd_title)
    } else {
        stringResource(R.string.syp_title)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                StatusPill(
                    text = stringResource(R.string.badge_capital),
                    containerColor = AmberSoft,
                    contentColor = AmberText
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiMiniTile(
                    label = stringResource(R.string.kpi_goods_cost),
                    value = AccountingEngine.formatAmount(totals.goodsCost, currency),
                    valueColor = TextPrimary,
                    subtitle = "مشتريات بضاعة: ${AccountingEngine.formatAmount(totals.purchases, currency)}",
                    modifier = Modifier.weight(1f)
                )
                KpiMiniTile(
                    label = stringResource(R.string.kpi_cash_remaining),
                    value = AccountingEngine.formatAmount(totals.totalCash, currency),
                    valueColor = if (totals.totalCash >= 0) EmeraldText else CrimsonText,
                    subtitle = "درج: ${AccountingEngine.formatCompact(totals.drawer, currency)} | شام: ${AccountingEngine.formatCompact(totals.shamCash, currency)}",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiMiniTile(
                    label = stringResource(R.string.kpi_expense_capital),
                    value = AccountingEngine.formatAmount(totals.expenseFromCapital, currency),
                    valueColor = AmberText,
                    subtitle = null,
                    modifier = Modifier.weight(1f)
                )
                KpiMiniTile(
                    label = stringResource(R.string.kpi_deficit_owed),
                    value = AccountingEngine.formatAmount(totals.deficitOwed, currency),
                    valueColor = if (totals.deficitOwed > 0) CrimsonText else EmeraldText,
                    subtitle = null,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun KpiMiniTile(
    label: String,
    value: String,
    valueColor: Color,
    subtitle: String?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceInset,
        border = BorderStroke(1.dp, BorderHairline)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            LtrText(
                text = value,
                style = NumericKpiStyle.copy(fontSize = 15.sp, color = valueColor)
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LtrText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

enum class PreviewTone { OK, DEFICIT, INFO }

@Composable
fun PreviewBanner(
    text: String,
    tone: PreviewTone,
    modifier: Modifier = Modifier
) {
    val bg = when (tone) {
        PreviewTone.OK -> EmeraldSoft
        PreviewTone.DEFICIT -> CrimsonSoft
        PreviewTone.INFO -> SapphireSoft
    }
    val border = when (tone) {
        PreviewTone.OK -> EmeraldText.copy(alpha = 0.55f)
        PreviewTone.DEFICIT -> CrimsonPrimary.copy(alpha = 0.7f)
        PreviewTone.INFO -> SapphireText.copy(alpha = 0.55f)
    }
    val fg = when (tone) {
        PreviewTone.OK -> EmeraldContainerText
        PreviewTone.DEFICIT -> CrimsonContainerText
        PreviewTone.INFO -> SapphireContainerText
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun EmptyLedgerState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(SurfaceInset)
                .border(1.dp, BorderHairline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Inbox,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(30.dp)
            )
        }
        Text(
            text = stringResource(R.string.empty_ledger_title),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = stringResource(R.string.empty_ledger_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}
