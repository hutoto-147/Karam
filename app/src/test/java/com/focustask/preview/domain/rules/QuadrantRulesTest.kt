package com.focustask.preview.domain.rules
import org.junit.Assert.assertEquals
import org.junit.Test
class QuadrantRulesTest {
    @Test fun allNineCombinations() {
        val expected = listOf(Quadrant.Q1, Quadrant.Q2, Quadrant.NONE, Quadrant.Q3, Quadrant.Q4, Quadrant.NONE, Quadrant.NONE, Quadrant.NONE, Quadrant.NONE)
        val actual = Importance.entries.flatMap { importance -> Urgency.entries.map { quadrant(importance, it) } }
        assertEquals(expected, actual)
    }
}
