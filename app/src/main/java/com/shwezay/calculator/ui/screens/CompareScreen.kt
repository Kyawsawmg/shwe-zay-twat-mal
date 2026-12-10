package com.shwezay.calculator.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shwezay.calculator.model.GoldCalculator
import com.shwezay.calculator.model.GoldConstants
import com.shwezay.calculator.model.GoldFormatters
import com.shwezay.calculator.model.GoldSystem
import com.shwezay.calculator.ui.components.ActionButtonsRow
import com.shwezay.calculator.ui.components.SectionCard
import com.shwezay.calculator.ui.components.SystemBadge
import com.shwezay.calculator.ui.components.ThousandSeparatorVisualTransformation
import com.shwezay.calculator.ui.theme.DarkEmeraldSoft
import com.shwezay.calculator.ui.theme.DarkEmeraldText
import com.shwezay.calculator.ui.theme.EmeraldGreen
import com.shwezay.calculator.ui.theme.EmeraldSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompareScreen(
    priceText: String,
    onPriceTextChange: (String) -> Unit,
    knownSystem: GoldSystem,
    onKnownSystemChange: (GoldSystem) -> Unit,
    isDarkTheme: Boolean,
    onCopySummary: (String) -> Unit,
    onShareSummary: (String) -> Unit,
    onSaveHistory: (String, String) -> Unit
) {
    var showFormula by remember { mutableStateOf(true) }
    val priceLong = priceText.toLongOrNull() ?: 0L
    val result = remember(knownSystem, priceLong) {
        GoldCalculator.compareOneKyatPrice(knownSystem, priceLong)
    }

    val summaryText = remember(result) {
        buildString {
            appendLine("ရွှေဈေးတွက်မယ် — စနစ်ဟောင်း / စနစ်သစ် နှိုင်းယှဉ်ချက်")
            appendLine("• စနစ်ဟောင်း (16.606 g): ${GoldFormatters.formatKyat(result.oldSystemPriceKyat)}")
            appendLine("• စနစ်သစ် (16.329 g): ${GoldFormatters.formatKyat(result.newSystemPriceKyat)}")
            appendLine("• ငွေကွာဟချက်: ${GoldFormatters.formatKyat(result.priceDiffKyat)}")
            append("• ၁ ကျပ်သား အလေးချိန်ကွာ: ${GoldFormatters.formatGrams(result.weightDiffGrams)}")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Direction Selector Card
        SectionCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.SwapHoriz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "တွက်ချက်မည့် စနစ်ရွေးချယ်ရန်",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DirectionOptionChip(
                    selected = knownSystem == GoldSystem.OLD,
                    title = "စနစ်ဟောင်း → စနစ်သစ်",
                    subtitle = "16.606 g ဈေးမှ ပြောင်း",
                    onClick = { onKnownSystemChange(GoldSystem.OLD) },
                    modifier = Modifier.weight(1f)
                )
                DirectionOptionChip(
                    selected = knownSystem == GoldSystem.NEW,
                    title = "စနစ်သစ် → စနစ်ဟောင်း",
                    subtitle = "16.329 g ဈေးမှ ပြောင်း",
                    onClick = { onKnownSystemChange(GoldSystem.NEW) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "${knownSystem.titleMm} တစ်ကျပ်သား ပေါက်ဈေး (${GoldFormatters.formatGrams(knownSystem.gramsPerKyat)})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = priceText,
                onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() }.take(11)
                    onPriceTextChange(filtered)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("ဥပမာ - 9,800,000") },
                suffix = { Text("ကျပ်", fontWeight = FontWeight.SemiBold) },
                visualTransformation = ThousandSeparatorVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp)
            )

            if (priceLong > 0L) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = GoldFormatters.formatMyanmarLakhSummary(priceLong),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AssistChip(
                    onClick = { onPriceTextChange("9800000") },
                    label = { Text("9,800,000 နမူနာ") }
                )
                AssistChip(
                    onClick = {
                        val next = (priceLong + 100_000L).coerceAtMost(99_999_999_999L)
                        onPriceTextChange(next.toString())
                    },
                    label = { Text("+1 သိန်း") }
                )
                AssistChip(
                    onClick = {
                        val next = (priceLong - 100_000L).coerceAtLeast(0L)
                        onPriceTextChange(if (next == 0L) "" else next.toString())
                    },
                    label = { Text("-1 သိန်း") }
                )
                AssistChip(
                    onClick = { onPriceTextChange("") },
                    label = { Text("ရှင်းမည်") }
                )
            }
        }

        // Primary Target Result Card
        SectionCard(
            containerColor = MaterialTheme.colorScheme.secondary,
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${result.targetSystem.titleMm} တစ်ကျပ်သားဈေး",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondary
                )
                SystemBadge(
                    label = result.targetSystem.titleMm,
                    gramsPerKyat = GoldFormatters.formatGrams(result.targetSystem.gramsPerKyat),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = GoldFormatters.formatKyat(result.targetPriceKyat),
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp),
                color = MaterialTheme.colorScheme.onSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = GoldFormatters.formatMyanmarLakhSummary(result.targetPriceKyat),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.9f)
            )
        }

        // Side-by-side comparison + Difference Card
        val diffBg = if (isDarkTheme) DarkEmeraldSoft else EmeraldSoft
        val diffFg = if (isDarkTheme) DarkEmeraldText else EmeraldGreen

        SectionCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "နှစ်စနစ် နှိုင်းယှဉ်ချက် & ကွာခြားချက်",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SystemPriceBox(
                    title = "စနစ်ဟောင်း",
                    grams = "16.606 g",
                    price = GoldFormatters.formatKyat(result.oldSystemPriceKyat),
                    subPrice = GoldFormatters.formatMyanmarLakhSummary(result.oldSystemPriceKyat),
                    highlighted = knownSystem == GoldSystem.OLD,
                    modifier = Modifier.weight(1f)
                )
                SystemPriceBox(
                    title = "စနစ်သစ်",
                    grams = "16.329 g",
                    price = GoldFormatters.formatKyat(result.newSystemPriceKyat),
                    subPrice = GoldFormatters.formatMyanmarLakhSummary(result.newSystemPriceKyat),
                    highlighted = knownSystem == GoldSystem.NEW,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = diffBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ငွေအမောင့် ကွာခြားချက်",
                            style = MaterialTheme.typography.labelMedium,
                            color = diffFg
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = GoldFormatters.formatKyat(result.priceDiffKyat),
                            style = MaterialTheme.typography.titleLarge,
                            color = diffFg
                        )
                        Text(
                            text = GoldFormatters.formatMyanmarLakhSummary(result.priceDiffKyat),
                            style = MaterialTheme.typography.labelMedium,
                            color = diffFg.copy(alpha = 0.85f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(48.dp)
                            .background(diffFg.copy(alpha = 0.25f))
                    )

                    Column(
                        modifier = Modifier
                            .weight(0.8f)
                            .padding(start = 12.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "ရွှေအလေးချိန်ကွာ",
                            style = MaterialTheme.typography.labelMedium,
                            color = diffFg
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = GoldFormatters.formatGrams(GoldConstants.WEIGHT_DIFF_PER_KYAT),
                            style = MaterialTheme.typography.titleLarge,
                            color = diffFg
                        )
                        Text(
                            text = "၁ ကျပ်သားလျှင်",
                            style = MaterialTheme.typography.labelMedium,
                            color = diffFg.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            ActionButtonsRow(
                onCopy = { onCopySummary(summaryText) },
                onShare = { onShareSummary(summaryText) },
                onSaveHistory = {
                    onSaveHistory(
                        "နှိုင်းယှဉ်: ${GoldFormatters.formatKyat(result.sourcePriceKyat)} (${result.sourceSystem.titleMm})",
                        "စနစ်ဟောင်း: ${GoldFormatters.formatKyat(result.oldSystemPriceKyat)} | စနစ်သစ်: ${GoldFormatters.formatKyat(result.newSystemPriceKyat)} | ကွာ: ${GoldFormatters.formatKyat(result.priceDiffKyat)}"
                    )
                }
            )
        }

        // Formula Steps Card (Faithful to reference video)
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "တွက်ချက်ပုံ Formula အဆင့်ဆင့်",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = { showFormula = !showFormula }) {
                    Text(if (showFormula) "ဝှက်မည်" else "ကြည့်မည်")
                    Icon(
                        imageVector = if (showFormula) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showFormula) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "• စနစ်ဟောင်း ၁ ကျပ်သား = 16.606 g\n• စနစ်သစ် ၁ ကျပ်သား = 16.329 g\n• အလေးချိန်ကွာခြားချက် = 0.277 g",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${result.targetSystem.titleMm} (${GoldFormatters.formatDecimal(result.targetSystem.gramsPerKyat, 3)})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier
                                            .width(150.dp)
                                            .padding(vertical = 4.dp),
                                        thickness = 1.5.dp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${result.sourceSystem.titleMm} (${GoldFormatters.formatDecimal(result.sourceSystem.gramsPerKyat, 3)})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = "×  ${GoldFormatters.formatNumber(result.sourcePriceKyat)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "= ${GoldFormatters.formatKyat(result.targetPriceKyat)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "ငွေကွာဟချက် = ${GoldFormatters.formatKyat(result.priceDiffKyat)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DirectionOptionChip(
    selected: Boolean,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        label = {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    )
}

@Composable
private fun SystemPriceBox(
    title: String,
    grams: String,
    price: String,
    subPrice: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = grams,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = price,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subPrice,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
