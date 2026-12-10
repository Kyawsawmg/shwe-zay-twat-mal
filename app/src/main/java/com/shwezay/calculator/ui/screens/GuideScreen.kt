package com.shwezay.calculator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shwezay.calculator.model.GoldConstants
import com.shwezay.calculator.model.GoldFormatters
import com.shwezay.calculator.ui.components.SectionCard

private data class WeightRowData(
    val unitName: String,
    val kyatFraction: Double
)

@Composable
fun GuideScreen() {
    val weightRows = remember {
        listOf(
            WeightRowData("၁ ကျပ်သား (16 ပဲ)", 1.0),
            WeightRowData("၅ မူးသား (8 ပဲ)", 0.5),
            WeightRowData("၁ မတ်သား (4 ပဲ)", 0.25),
            WeightRowData("၁ မူးသား (2 ပဲ)", 0.125),
            WeightRowData("၁ ပဲသား (8 ရွေး)", 1.0 / 16.0),
            WeightRowData("၁ ရွေးသား", 1.0 / 128.0)
        )
    }

    val checklistItems = remember {
        listOf(
            "ဆိုင်မှာ စနစ်ဟောင်း (16.606 g) နဲ့ ဝယ်/ရောင်းတာလား၊ စနစ်သစ် (16.329 g) နဲ့လား ကြိုမေးပါ။",
            "ပေါက်ဈေးနဲ့ အလေးချိန်စနစ် ကိုက်ညီမှု ရှိမရှိ 'နှိုင်းယှဉ်' Tab မှာ တိုက်စစ်ပါ။",
            "ပြန်သွင်း / ပြန်ရောင်းတဲ့အခါ ဘယ်စနစ်နဲ့ ပြန်ဖြတ်မလဲ မေးမြန်းထားပါ။",
            "ဘောက်ချာပေါ်မှာ စနစ် (အဟောင်း/အသစ်)၊ ဂရမ်အလေးချိန်နဲ့ ရွှေရည်ကို တိတိကျကျ ရေးခိုင်းပါ။"
        )
    }
    val checkedStates = remember { mutableStateListOf(false, false, false, false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Overview Card
        SectionCard(
            containerColor = MaterialTheme.colorScheme.secondary,
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer
                )
                Text(
                    text = "စနစ်ဟောင်း နဲ့ စနစ်သစ် ကွာခြားချက်",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "• စနစ်ဟောင်း ၁ ကျပ်သား = 16.606 gram\n" +
                    "• စနစ်သစ် ၁ ကျပ်သား = 16.329 gram\n" +
                    "• ၁ ကျပ်သားမှာ အလေးချိန် 0.277 gram ကွာခြားပါတယ်။\n\n" +
                    "ဥပမာ - စနစ်ဟောင်း 9,800,000 ကျပ် ဆိုရင် စနစ်သစ်ဈေးမှာ (16.329 ÷ 16.606) × 9,800,000 = 9,636,529 ကျပ် ဖြစ်ပြီး ငွေ 163,471 ကျပ် ကွာခြားပါတယ်။",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.92f)
            )
        }

        // Reference Table Card
        SectionCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.TableChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "အလေးချိန် နှိုင်းယှဉ်ဇယား (Gram)",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "အလေးချိန်",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1.3f)
                        )
                        Text(
                            text = "ဟောင်း (g)",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "သစ် (g)",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "ကွာ (g)",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f)
                        )
                    }

                    weightRows.forEachIndexed { idx, row ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        val oldG = row.kyatFraction * GoldConstants.OLD_KYAT_GRAMS
                        val newG = row.kyatFraction * GoldConstants.NEW_KYAT_GRAMS
                        val diffG = oldG - newG
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.unitName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1.3f)
                            )
                            Text(
                                text = GoldFormatters.formatDecimal(oldG, 3),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = GoldFormatters.formatDecimal(newG, 3),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = GoldFormatters.formatDecimal(diffG, 3),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Interactive Checklist Card
        SectionCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "ရွှေဝယ်/ရောင်းသူ စစ်ဆေးရန် Checklist",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "ရွှေဆိုင်ရောက်ရင် မမေ့အောင် နှိပ်ပြီး အမှန်ခြစ်ထားနိုင်ပါတယ်",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            checklistItems.forEachIndexed { index, item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { checkedStates[index] = !checkedStates[index] },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checkedStates[index],
                            onCheckedChange = { checkedStates[index] = it }
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
