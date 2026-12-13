package com.hutoto.karam
import org.junit.Test
import org.junit.Assert.*
import java.util.Calendar
class QuickDateTest {
    private val now = Calendar.getInstance().apply { clear(); set(2026,11,13,12,0) }.timeInMillis
    @Test fun persianDigitsAndAfternoon() {
        val result = Calendar.getInstance().apply { timeInMillis = parseQuickDate("فردا ساعت ۵ عصر",now)!! }
        assertEquals(14,result.get(Calendar.DAY_OF_MONTH)); assertEquals(17,result.get(Calendar.HOUR_OF_DAY))
    }
    @Test fun invalidAndMissingDate() {
        assertNull(parseQuickDate("فردا ساعت ۹۹",now)); assertNull(parseQuickDate("خرید شیر",now))
    }
}
