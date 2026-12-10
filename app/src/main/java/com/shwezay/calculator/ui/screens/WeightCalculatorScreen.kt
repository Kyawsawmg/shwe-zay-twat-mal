package com.shwezay.calculator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shwezay.calculator.model.GoldCalculator
import com.shwezay.calculator.model.GoldFormatters
import com.shwezay.calculator.model.GoldPurity
import com.shwezay.calculator.model.GoldSystem
import com.shwezay.calculator.ui.components.ActionButtonsRow
import com.shwezay.calculator.ui.components.SectionCard
import com.shwezay.calculator.ui.components.ThousandSeparatorVisualTransformation
import com.shwezay.calculator.ui.theme.DarkEmeraldSoft
import com.shwezay.calculator.ui.theme.DarkEmeraldText
import com.shwezay.calculator.ui.theme.EmeraldGreen
import com.shwezay.calculator.ui.theme.EmeraldSoft

private enum class WeightInputMode(val labelMm: String) {
    KYAT_PAE_YWAY("ကျပ် / ပဲ / ရွေး ဖြင့်"),
    GRAMS("ဂရမ် (Gram) ဖြင့်")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeightCalculatorScreen(
    priceText: String,
    onPriceTextChange: (String) -> Unit,
    quotedSystem: GoldSystem,
    onQuotedSystemChange: (GoldSystem) -> Unit,
    isDarkTheme: Boolean,
    onCopySummary: (String) -> Unit,
    onShareSummary: (String) -> Unit,
    onSaveHistory: (String, String) -> Unit
) {
    var inputMode by remember { mutableStateOf(WeightInputMode.KYAT_PAE_YWAY) }
    var selectedPurity by remember { mutableStateOf(GoldPurity.PAE_16) }

    var kyatText by remember { mutableStateOf("0") }
    var paeText by remember { mutableStateOf("8") }
    var ywayText by remember { mutableStateOf("0") }
    var gramsText by remember { mutableStateOf("16.329") }
    var extraFeeText by remember { mutableStateOf("") }

    val marketPrice = priceText.toLongOrNull() ?: 0L
    val extraFee = extraFeeText.toLongOrNull() ?: 0L

    val kyatVal = kyatText.toDoubleOrNull() ?: 0.0
    val paeVal = paeText.toDoubleOrNull() ?: 0.0
    val ywayVal = ywayText.toDoubleOrNull() ?: 0.0
    val gramsVal = gramsText.toDoubleOrNull() ?: 0.0

    val weightResult = remember(
        kyatVal, paeVal, ywayVal, quotedSystem, marketPrice, selectedPurity, extraFee
    ) {
        GoldCalculator.calculateByKyatPaeYway(
            kyat = kyatVal,
            pae = paeVal,
            yway = ywayVal,
            quotedSystem = quotedSystem,
            marketPricePerKyat = marketPrice,
            purityFactor = selectedPurity.factor,
            extraFeeKyat = extraFee
        )
    }

    val gramResult = remember(
        gramsVal, quotedSystem, marketPrice, selectedPurity, extraFee
    ) {
        GoldCalculator.calculateByGrams(
            grams = gramsVal,
            quotedSystem = quotedSystem,
            marketPricePerKyat = marketPrice,
            purityFactor = selectedPurity.factor,
            extraFeeKyat = extraFee
        )
    }

    val diffBg = if (isDarkTheme) DarkEmeraldSoft else EmeraldSoft
    val diffFg = if (isDarkTheme) DarkEmeraldText else EmeraldGreen

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Mode & Purity & Market Price Card
        SectionCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Scale,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "တွက်ချက်မှု ပုံစံ",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeightInputMode.entries.forEach { mode ->
                    FilterChip(
                        selected = inputMode == mode,
                        onClick = { inputMode = mode },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        label = {
                            Text(
                                text = mode.labelMm,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ပေါက်ဈေးသတ်မှတ်ချက် (${quotedSystem.titleMm} ၁ ကျပ်သားဈေး)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoldSystem.entries.forEach { sys ->
                    FilterChip(
                        selected = quotedSystem == sys,
                        onClick = { onQuotedSystemChange(sys) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        label = {
                            Text(
                                text = "${sys.titleMm} (${GoldFormatters.formatDecimal(sys.gramsPerKyat, 3)} g)",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = priceText,
                onValueChange = { onPriceTextChange(it.filter { ch -> ch.isDigit() }.take(11)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("၁ ကျပ်သား ပေါက်ဈေး (၁၆ ပဲရည်)") },
                suffix = { Text("ကျပ်", fontWeight = FontWeight.SemiBold) },
                visualTransformation = ThousandSeparatorVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ရွှေအရည်အသွေး",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GoldPurity.entries.forEach { purity ->
                    FilterChip(
                        selected = selectedPurity == purity,
                        onClick = { selectedPurity = purity },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        label = { Text(purity.shortLabelMm) }
                    )
                }
            }
        }

        // Weight Input Card
        SectionCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Balance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (inputMode == WeightInputMode.KYAT_PAE_YWAY) {
                        "ရွှေအလေးချိန် ထည့်သွင်းရန်"
                    } else {
                        "ဂရမ် (Gram) အလေးချိန် ထည့်သွင်းရန်"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (inputMode == WeightInputMode.KYAT_PAE_YWAY) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = kyatText,
                        onValueChange = { kyatText = it.filter { ch -> ch.isDigit() }.take(4) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("ကျပ်") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = paeText,
                        onValueChange = { paeText = it.filter { ch -> ch.isDigit() }.take(2) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("ပဲ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = ywayText,
                        onValueChange = { ywayText = filterDecimalInput(it, 2, 5) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("ရွေး") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AssistChip(
                        onClick = { kyatText = "0"; paeText = "2"; ywayText = "0" },
                        label = { Text("၁ မူး (၂ ပဲ)") }
                    )
                    AssistChip(
                        onClick = { kyatText = "0"; paeText = "4"; ywayText = "0" },
                        label = { Text("၁ မတ် (၄ ပဲ)") }
                    )
                    AssistChip(
                        onClick = { kyatText = "0"; paeText = "8"; ywayText = "0" },
                        label = { Text("၅ မူး (၈ ပဲ)") }
                    )
                    AssistChip(
                        onClick = { kyatText = "1"; paeText = "0"; ywayText = "0" },
                        label = { Text("၁ ကျပ်") }
                    )
                }
            } else {
                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { gramsText = filterDecimalInput(it, 3, 9) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("အလေးချိန် (Gram)") },
                    suffix = { Text("g", fontWeight = FontWeight.SemiBold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AssistChip(
                        onClick = { gramsText = "16.606" },
                        label = { Text("16.606 g (ဟောင်း)") }
                    )
                    AssistChip(
                        onClick = { gramsText = "16.329" },
                        label = { Text("16.329 g (သစ်)") }
                    )
                    AssistChip(
                        onClick = { gramsText = "8.165" },
                        label = { Text("8.165 g (၅ မူးသစ်)") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = extraFeeText,
                onValueChange = { extraFeeText = it.filter { ch -> ch.isDigit() }.take(9) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("အလျော့တွက် / လက်ခ (မထည့်လည်းရ)") },
                placeholder = { Text("ဥပမာ - 50,000") },
                suffix = { Text("ကျပ်", fontWeight = FontWeight.SemiBold) },
                visualTransformation = ThousandSeparatorVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Result Section
        if (inputMode == WeightInputMode.KYAT_PAE_YWAY) {
            val weightSummaryText = remember(weightResult, kyatText, paeText, ywayText, selectedPurity, extraFee) {
                buildString {
                    appendLine("ရွှေဈေးတွက်မယ် — အလေးချိန်အလိုက် နှိုင်းယှဉ်ချက်")
                    appendLine("• အလေးချိန်: ${kyatText.ifEmpty { "0" }} ကျပ် ${paeText.ifEmpty { "0" }} ပဲ ${ywayText.ifEmpty { "0" }} ရွေး (${selectedPurity.shortLabelMm})")
                    appendLine("• စနစ်ဟောင်း (${GoldFormatters.formatGrams(weightResult.oldGrams)}): ${GoldFormatters.formatKyat(weightResult.oldTotalKyat)}")
                    appendLine("• စနစ်သစ် (${GoldFormatters.formatGrams(weightResult.newGrams)}): ${GoldFormatters.formatKyat(weightResult.newTotalKyat)}")
                    append("• ကွာခြားချက်: ${GoldFormatters.formatGrams(weightResult.weightDiffGrams)} / ${GoldFormatters.formatKyat(weightResult.priceDiffKyat)}")
                }
            }

            SectionCard {
                Text(
                    text = "ရလဒ် နှိုင်းယှဉ်ချက် (${selectedPurity.shortLabelMm})",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "စုစုပေါင်း ${GoldFormatters.formatDecimal(weightResult.totalKyatUnits, 4)} ကျပ်သား",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SystemWeightCard(
                        title = "စနစ်ဟောင်း",
                        gramsText = GoldFormatters.formatGrams(weightResult.oldGrams),
                        goldValueText = GoldFormatters.formatKyat(weightResult.oldGoldValueKyat),
                        totalText = GoldFormatters.formatKyat(weightResult.oldTotalKyat),
                        subText = GoldFormatters.formatMyanmarLakhSummary(weightResult.oldTotalKyat),
                        hasExtra = extraFee > 0L,
                        modifier = Modifier.weight(1f)
                    )
                    SystemWeightCard(
                        title = "စနစ်သစ်",
                        gramsText = GoldFormatters.formatGrams(weightResult.newGrams),
                        goldValueText = GoldFormatters.formatKyat(weightResult.newGoldValueKyat),
                        totalText = GoldFormatters.formatKyat(weightResult.newTotalKyat),
                        subText = GoldFormatters.formatMyanmarLakhSummary(weightResult.newTotalKyat),
                        hasExtra = extraFee > 0L,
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
                        Column {
                            Text(
                                text = "ဈေးနှုန်း ကွာခြားချက်",
                                style = MaterialTheme.typography.labelMedium,
                                color = diffFg
                            )
                            Text(
                                text = GoldFormatters.formatKyat(weightResult.priceDiffKyat),
                                style = MaterialTheme.typography.titleLarge,
                                color = diffFg
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "ဂရမ် ကွာခြားချက်",
                                style = MaterialTheme.typography.labelMedium,
                                color = diffFg
                            )
                            Text(
                                text = GoldFormatters.formatGrams(weightResult.weightDiffGrams),
                                style = MaterialTheme.typography.titleLarge,
                                color = diffFg
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                ActionButtonsRow(
                    onCopy = { onCopySummary(weightSummaryText) },
                    onShare = { onShareSummary(weightSummaryText) },
                    onSaveHistory = {
                        onSaveHistory(
                            "အလေးချိန်: ${kyatText.ifEmpty { "0" }}ကျပ် ${paeText.ifEmpty { "0" }}ပဲ ${ywayText.ifEmpty { "0" }}ရွေး",
                            "ဟောင်း: ${GoldFormatters.formatKyat(weightResult.oldTotalKyat)} (${GoldFormatters.formatGrams(weightResult.oldGrams)}) | သစ်: ${GoldFormatters.formatKyat(weightResult.newTotalKyat)} (${GoldFormatters.formatGrams(weightResult.newGrams)})"
                        )
                    }
                )
            }
        } else {
            val gramSummaryText = remember(gramResult, selectedPurity, extraFee) {
                buildString {
                    appendLine("ရွှေဈေးတွက်မယ် — ဂရမ်မှ ကျပ်/ပဲ/ရွေး ပြောင်းတွက်ချက်")
                    appendLine("• အလေးချိန်: ${GoldFormatters.formatGrams(gramResult.inputGrams)} (${selectedPurity.shortLabelMm})")
                    appendLine("• စနစ်ဟောင်းအရ: ${gramResult.oldWeight.formatMm()}")
                    appendLine("• စနစ်သစ်အရ: ${gramResult.newWeight.formatMm()}")
                    append("• ခန့်မှန်းတန်ဖိုး: ${GoldFormatters.formatKyat(gramResult.totalWithExtraKyat)}")
                }
            }

            SectionCard {
                Text(
                    text = "ဂရမ်မှ ကျပ် / ပဲ / ရွေး ပြောင်းလဲချက်",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${GoldFormatters.formatGrams(gramResult.inputGrams)} ရွှေတန်ဖိုး (${selectedPurity.shortLabelMm})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = GoldFormatters.formatKyat(gramResult.totalWithExtraKyat),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        Text(
                            text = GoldFormatters.formatMyanmarLakhSummary(gramResult.totalWithExtraKyat),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.9f)
                        )
                        if (extraFee > 0L) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "(ရွှေတန်ဖိုး ${GoldFormatters.formatKyat(gramResult.goldValueKyat)} + အပို ${GoldFormatters.formatKyat(extraFee)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GramConvertedBox(
                        title = "စနစ်ဟောင်းအရ",
                        subtitle = "16.606 g/ကျပ်",
                        kpy = gramResult.oldWeight.formatMm(),
                        decimalKyat = "${GoldFormatters.formatDecimal(gramResult.oldKyatDecimal, 4)} ကျပ်သား",
                        modifier = Modifier.weight(1f)
                    )
                    GramConvertedBox(
                        title = "စနစ်သစ်အရ",
                        subtitle = "16.329 g/ကျပ်",
                        kpy = gramResult.newWeight.formatMm(),
                        decimalKyat = "${GoldFormatters.formatDecimal(gramResult.newKyatDecimal, 4)} ကျပ်သား",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                ActionButtonsRow(
                    onCopy = { onCopySummary(gramSummaryText) },
                    onShare = { onShareSummary(gramSummaryText) },
                    onSaveHistory = {
                        onSaveHistory(
                            "ဂရမ်: ${GoldFormatters.formatGrams(gramResult.inputGrams)}",
                            "ဟောင်း: ${gramResult.oldWeight.formatMm()} | သစ်: ${gramResult.newWeight.formatMm()} | တန်ဖိုး: ${GoldFormatters.formatKyat(gramResult.totalWithExtraKyat)}"
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SystemWeightCard(
    title: String,
    gramsText: String,
    goldValueText: String,
    totalText: String,
    subText: String,
    hasExtra: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = gramsText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(6.dp))
            if (hasExtra) {
                Text(
                    text = "ရွှေဖိုး: $goldValueText",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = totalText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GramConvertedBox(
    title: String,
    subtitle: String,
    kpy: String,
    decimalKyat: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = kpy,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = decimalKyat,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun filterDecimalInput(input: String, maxDecimals: Int, maxLength: Int): String {
    val sb = StringBuilder()
    var hasDot = false
    var decimals = 0
    for (ch in input) {
        if (sb.length >= maxLength) break
        if (ch.isDigit()) {
            if (!hasDot || decimals < maxDecimals) {
                sb.append(ch)
                if (hasDot) decimals++
            }
        } else if (ch == '.' && !hasDot) {
            if (sb.isEmpty()) sb.append('0')
            sb.append('.')
            hasDot = true
        }
    }
    return sb.toString()
}
