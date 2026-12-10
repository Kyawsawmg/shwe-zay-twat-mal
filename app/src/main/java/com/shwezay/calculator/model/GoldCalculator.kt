package com.shwezay.calculator.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class GoldSystem(
    val titleMm: String,
    val gramsPerKyat: Double
) {
    OLD(titleMm = "စနစ်ဟောင်း", gramsPerKyat = GoldConstants.OLD_KYAT_GRAMS),
    NEW(titleMm = "စနစ်သစ်", gramsPerKyat = GoldConstants.NEW_KYAT_GRAMS);

    fun opposite(): GoldSystem = if (this == OLD) NEW else OLD
}

enum class GoldPurity(
    val labelMm: String,
    val shortLabelMm: String,
    val factor: Double
) {
    PAE_16("၁၆ ပဲရည် (အခေါက်ရွှေ 100%)", "၁၆ ပဲရည်", 1.0),
    PAE_15("၁၅ ပဲရည် (93.75%)", "၁၅ ပဲရည်", 15.0 / 16.0),
    PAE_14_YWAY_2("၁၄ ပဲ ၂ ရွေး (89.06%)", "၁၄ ပဲ ၂ ရွေး", 14.25 / 16.0),
    PAE_14("၁၄ ပဲရည် (87.5%)", "၁၄ ပဲရည်", 14.0 / 16.0)
}

data class KyatPaeYway(
    val kyat: Int,
    val pae: Int,
    val yway: Double
) {
    fun formatMm(): String {
        val ywayStr = if (abs(yway - yway.roundToInt()) < 0.01) {
            yway.roundToInt().toString()
        } else {
            GoldFormatters.formatDecimal(yway, 2)
        }
        return "$kyat ကျပ် $pae ပဲ $ywayStr ရွေး"
    }
}

data class PriceComparisonResult(
    val sourceSystem: GoldSystem,
    val targetSystem: GoldSystem,
    val sourcePriceKyat: Long,
    val targetPriceKyat: Long,
    val oldSystemPriceKyat: Long,
    val newSystemPriceKyat: Long,
    val priceDiffKyat: Long,
    val weightDiffGrams: Double
)

data class WeightCalculationResult(
    val totalKyatUnits: Double,
    val oldGrams: Double,
    val newGrams: Double,
    val weightDiffGrams: Double,
    val oldGoldValueKyat: Long,
    val newGoldValueKyat: Long,
    val oldTotalKyat: Long,
    val newTotalKyat: Long,
    val priceDiffKyat: Long
)

data class GramConversionResult(
    val inputGrams: Double,
    val oldWeight: KyatPaeYway,
    val newWeight: KyatPaeYway,
    val oldKyatDecimal: Double,
    val newKyatDecimal: Double,
    val goldValueKyat: Long,
    val totalWithExtraKyat: Long
)

data class HistoryEntry(
    val id: Long,
    val title: String,
    val detail: String,
    val timestampLabel: String
)

object GoldConstants {
    const val OLD_KYAT_GRAMS = 16.606
    const val NEW_KYAT_GRAMS = 16.329
    const val WEIGHT_DIFF_PER_KYAT = 0.277 // 16.606 - 16.329
    const val PAE_PER_KYAT = 16.0
    const val YWAY_PER_PAE = 8.0
    const val YWAY_PER_KYAT = 128.0
}

object GoldCalculator {

    /**
     * Converts 1 kyat-thar market price between Old System (16.606 g) and New System (16.329 g).
     */
    fun compareOneKyatPrice(
        knownSystem: GoldSystem,
        knownPriceKyat: Long
    ): PriceComparisonResult {
        val safePrice = knownPriceKyat.coerceAtLeast(0L)
        val targetSystem = knownSystem.opposite()
        val targetPrice = if (safePrice == 0L) {
            0L
        } else {
            (safePrice.toDouble() * targetSystem.gramsPerKyat / knownSystem.gramsPerKyat).roundToLong()
        }

        val oldPrice = if (knownSystem == GoldSystem.OLD) safePrice else targetPrice
        val newPrice = if (knownSystem == GoldSystem.NEW) safePrice else targetPrice

        return PriceComparisonResult(
            sourceSystem = knownSystem,
            targetSystem = targetSystem,
            sourcePriceKyat = safePrice,
            targetPriceKyat = targetPrice,
            oldSystemPriceKyat = oldPrice,
            newSystemPriceKyat = newPrice,
            priceDiffKyat = abs(oldPrice - newPrice),
            weightDiffGrams = GoldConstants.WEIGHT_DIFF_PER_KYAT
        )
    }

    /**
     * Converts Kyat / Pae / Yway into total decimal Kyat units.
     */
    fun toKyatUnits(kyat: Double, pae: Double, yway: Double): Double {
        return (kyat.coerceAtLeast(0.0)) +
            (pae.coerceAtLeast(0.0) / GoldConstants.PAE_PER_KYAT) +
            (yway.coerceAtLeast(0.0) / GoldConstants.YWAY_PER_KYAT)
    }

    /**
     * Converts decimal Kyat units into Kyat / Pae / Yway with carry handling.
     */
    fun fromKyatUnits(totalKyat: Double): KyatPaeYway {
        val safe = totalKyat.coerceAtLeast(0.0)
        var kyat = floor(safe).toInt()
        val remPae = (safe - kyat) * GoldConstants.PAE_PER_KYAT
        var pae = floor(remPae).toInt()
        var yway = ((remPae - pae) * GoldConstants.YWAY_PER_PAE * 100.0).roundToInt() / 100.0

        if (yway >= GoldConstants.YWAY_PER_PAE) {
            yway -= GoldConstants.YWAY_PER_PAE
            pae += 1
        }
        if (pae >= GoldConstants.PAE_PER_KYAT.toInt()) {
            pae -= GoldConstants.PAE_PER_KYAT.toInt()
            kyat += 1
        }
        return KyatPaeYway(kyat = kyat, pae = pae, yway = yway)
    }

    /**
     * Calculates total grams and prices under both Old and New systems for a given Kyat/Pae/Yway weight.
     */
    fun calculateByKyatPaeYway(
        kyat: Double,
        pae: Double,
        yway: Double,
        quotedSystem: GoldSystem,
        marketPricePerKyat: Long,
        purityFactor: Double,
        extraFeeKyat: Long
    ): WeightCalculationResult {
        val units = toKyatUnits(kyat, pae, yway)
        val comparison = compareOneKyatPrice(quotedSystem, marketPricePerKyat)
        val safeFactor = purityFactor.coerceIn(0.0, 1.0)
        val safeExtra = extraFeeKyat.coerceAtLeast(0L)

        val oldGrams = units * GoldConstants.OLD_KYAT_GRAMS
        val newGrams = units * GoldConstants.NEW_KYAT_GRAMS
        val diffGrams = abs(oldGrams - newGrams)

        val oldGoldValue = (units * comparison.oldSystemPriceKyat * safeFactor).roundToLong()
        val newGoldValue = (units * comparison.newSystemPriceKyat * safeFactor).roundToLong()

        val oldTotal = if (units > 0.0 && comparison.oldSystemPriceKyat > 0L) oldGoldValue + safeExtra else 0L
        val newTotal = if (units > 0.0 && comparison.newSystemPriceKyat > 0L) newGoldValue + safeExtra else 0L

        return WeightCalculationResult(
            totalKyatUnits = units,
            oldGrams = oldGrams,
            newGrams = newGrams,
            weightDiffGrams = diffGrams,
            oldGoldValueKyat = oldGoldValue,
            newGoldValueKyat = newGoldValue,
            oldTotalKyat = oldTotal,
            newTotalKyat = newTotal,
            priceDiffKyat = abs(oldGoldValue - newGoldValue)
        )
    }

    /**
     * Converts physical gram weight into both Old and New system Kyat/Pae/Yway and calculates intrinsic gold value.
     */
    fun calculateByGrams(
        grams: Double,
        quotedSystem: GoldSystem,
        marketPricePerKyat: Long,
        purityFactor: Double,
        extraFeeKyat: Long
    ): GramConversionResult {
        val safeGrams = grams.coerceAtLeast(0.0)
        val oldKyatDec = safeGrams / GoldConstants.OLD_KYAT_GRAMS
        val newKyatDec = safeGrams / GoldConstants.NEW_KYAT_GRAMS

        val pricePerGram = if (marketPricePerKyat > 0L) {
            marketPricePerKyat.toDouble() / quotedSystem.gramsPerKyat
        } else {
            0.0
        }
        val safeFactor = purityFactor.coerceIn(0.0, 1.0)
        val safeExtra = extraFeeKyat.coerceAtLeast(0L)
        val goldValue = (safeGrams * pricePerGram * safeFactor).roundToLong()
        val total = if (safeGrams > 0.0 && marketPricePerKyat > 0L) goldValue + safeExtra else 0L

        return GramConversionResult(
            inputGrams = safeGrams,
            oldWeight = fromKyatUnits(oldKyatDec),
            newWeight = fromKyatUnits(newKyatDec),
            oldKyatDecimal = oldKyatDec,
            newKyatDecimal = newKyatDec,
            goldValueKyat = goldValue,
            totalWithExtraKyat = total
        )
    }
}

object GoldFormatters {
    private val symbols = DecimalFormatSymbols(Locale.US)
    private val intFormat = DecimalFormat("#,##0", symbols)

    private val myanmarDigits = charArrayOf('၀', '၁', '၂', '၃', '၄', '၅', '၆', '၇', '၈', '၉')

    fun formatKyat(amount: Long): String = "${intFormat.format(amount)} ကျပ်"

    fun formatNumber(amount: Long): String = intFormat.format(amount)

    fun formatDecimal(value: Double, decimals: Int = 3): String {
        val pattern = if (decimals <= 0) "#,##0" else "#,##0.${"#".repeat(decimals)}"
        val df = DecimalFormat(pattern, symbols)
        return df.format(value)
    }

    fun formatGrams(grams: Double, decimals: Int = 3): String {
        val df = DecimalFormat("#,##0.${"0".repeat(decimals)}", symbols)
        return "${df.format(grams)} g"
    }

    fun toMyanmarDigits(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(myanmarDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Human-friendly Myanmar lakh summary (e.g. 9,800,000 -> "၉၈ သိန်း ကျပ်", 9,636,529 -> "၉၆ သိန်း ၃၆,၅၂၉ ကျပ်").
     */
    fun formatMyanmarLakhSummary(amount: Long): String {
        if (amount <= 0L) return "၀ ကျပ်"
        val lakhs = amount / 100_000L
        val remainder = amount % 100_000L
        return when {
            lakhs == 0L -> "${toMyanmarDigits(intFormat.format(remainder))} ကျပ်"
            remainder == 0L -> "${toMyanmarDigits(intFormat.format(lakhs))} သိန်း ကျပ်"
            else -> "${toMyanmarDigits(intFormat.format(lakhs))} သိန်း ${toMyanmarDigits(intFormat.format(remainder))} ကျပ်"
        }
    }
}
