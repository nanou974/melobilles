package fr.nanou974.melobilles.core

import kotlin.test.Test
import kotlin.test.assertEquals

class CompactNumberTest {
    @Test
    fun smallNumbersAreShownAsIs() {
        assertEquals("0", CompactNumber.format(0.0))
        assertEquals("7", CompactNumber.format(7.0))
        assertEquals("999", CompactNumber.format(999.0))
    }

    @Test
    fun thousandsMillionsAndMore() {
        assertEquals("1k", CompactNumber.format(1000.0))
        assertEquals("1.23k", CompactNumber.format(1234.0))
        assertEquals("12.3k", CompactNumber.format(12345.0))
        assertEquals("123k", CompactNumber.format(123456.0))
        assertEquals("5.6M", CompactNumber.format(5_600_000.0))
        assertEquals("2B", CompactNumber.format(2e9))
        assertEquals("1T", CompactNumber.format(1e12))
    }

    @Test
    fun roundingNeverShowsAThousandOfATier() {
        assertEquals("1k", CompactNumber.format(999.6))
        assertEquals("1M", CompactNumber.format(999_600.0))
    }

    @Test
    fun hugeNumbersSwitchToScientificNotation() {
        assertEquals("1.23e60", CompactNumber.format(1.234e60))
    }
}
