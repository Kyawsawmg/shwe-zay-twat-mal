package com.shwezay.calculator.model

import org.junit.Assert.assertEquals
import org.junit.Test

class GoldCalculatorTest {

    @Test
    fun videoExample_oldToNew_matchesExactNumbers() {
        val result = GoldCalculator.compareOneKyatPrice(
            knownSystem = GoldSystem.OLD,
            knownPriceKyat = 9_800_000L
        )
        assertEquals(9_800_000L, result.oldSystemPriceKyat)
        assertEquals(9_636_529L, result.newSystemPriceKyat)
        assertEquals(163_471L, result.priceDiffKyat)
        assertEquals(0.277, result.weightDiffGrams, 0.0001)
    }

    @Test
    fun newToOld_reversesCleanly() {
        val result = GoldCalculator.compareOneKyatPrice(
            knownSystem = GoldSystem.NEW,
            knownPriceKyat = 9_636_529L
        )
        assertEquals(9_800_000L, result.oldSystemPriceKyat)
        assertEquals(9_636_529L, result.newSystemPriceKyat)
        assertEquals(163_471L, result.priceDiffKyat)
    }

    @Test
    fun weightCalculation_halfKyat_calculatesBothSystems() {
        val result = GoldCalculator.calculateByKyatPaeYway(
            kyat = 0.0,
            pae = 8.0, // 5 moo = 0.5 kyat
            yway = 0.0,
            quotedSystem = GoldSystem.OLD,
            marketPricePerKyat = 9_800_000L,
            purityFactor = GoldPurity.PAE_16.factor,
            extraFeeKyat = 50_000L
        )
        assertEquals(0.5, result.totalKyatUnits, 0.0001)
        assertEquals(8.303, result.oldGrams, 0.0001)
        assertEquals(8.1645, result.newGrams, 0.0001)
        assertEquals(4_900_000L, result.oldGoldValueKyat)
        assertEquals(4_950_000L, result.oldTotalKyat)
        assertEquals(4_818_265L, result.newGoldValueKyat)
        assertEquals(4_868_265L, result.newTotalKyat)
    }

    @Test
    fun gramConversion_exactNewKyat_givesOneKyatInNewSystem() {
        val result = GoldCalculator.calculateByGrams(
            grams = 16.329,
            quotedSystem = GoldSystem.OLD,
            marketPricePerKyat = 9_800_000L,
            purityFactor = 1.0,
            extraFeeKyat = 0L
        )
        assertEquals(1, result.newWeight.kyat)
        assertEquals(0, result.newWeight.pae)
        assertEquals(0.0, result.newWeight.yway, 0.01)
        assertEquals(9_636_529L, result.goldValueKyat)
    }

    @Test
    fun myanmarLakhSummary_formatsCorrectly() {
        assertEquals("၉၈ သိန်း ကျပ်", GoldFormatters.formatMyanmarLakhSummary(9_800_000L))
        assertEquals("၉၆ သိန်း ၃၆,၅၂၉ ကျပ်", GoldFormatters.formatMyanmarLakhSummary(9_636_529L))
        assertEquals("၁ သိန်း ၆၃,၄၇၁ ကျပ်", GoldFormatters.formatMyanmarLakhSummary(163_471L))
    }
}
