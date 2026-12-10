package com.hutoto147.karam

import org.junit.Assert.assertEquals
import org.junit.Test

private fun quadrant(importance: String, urgency: String): String = when {
    importance == "UNSET" || urgency == "UNSET" -> "UNSET"
    importance == "IMPORTANT" && urgency == "URGENT" -> "Q1"
    importance == "IMPORTANT" && urgency == "NOT_URGENT" -> "Q2"
    importance == "NOT_IMPORTANT" && urgency == "URGENT" -> "Q3"
    else -> "Q4"
}

class QuadrantTest {
    @Test fun importantAndUrgentIsQ1() {
        assertEquals("Q1", quadrant("IMPORTANT", "URGENT"))
    }

    @Test fun importantAndNotUrgentIsQ2() {
        assertEquals("Q2", quadrant("IMPORTANT", "NOT_URGENT"))
    }

    @Test fun notImportantAndUrgentIsQ3() {
        assertEquals("Q3", quadrant("NOT_IMPORTANT", "URGENT"))
    }

    @Test fun notImportantAndNotUrgentIsQ4() {
        assertEquals("Q4", quadrant("NOT_IMPORTANT", "NOT_URGENT"))
    }

    @Test fun unsetHasNoQuadrant() {
        assertEquals("UNSET", quadrant("UNSET", "URGENT"))
    }
}
