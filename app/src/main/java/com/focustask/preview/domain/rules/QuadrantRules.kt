package com.focustask.preview.domain.rules

enum class Importance { IMPORTANT, NOT_IMPORTANT, UNSET }
enum class Urgency { URGENT, NOT_URGENT, UNSET }
enum class Quadrant { Q1, Q2, Q3, Q4, NONE }
fun quadrant(importance: Importance, urgency: Urgency): Quadrant = when {
    importance == Importance.UNSET || urgency == Urgency.UNSET -> Quadrant.NONE
    importance == Importance.IMPORTANT && urgency == Urgency.URGENT -> Quadrant.Q1
    importance == Importance.IMPORTANT -> Quadrant.Q2
    urgency == Urgency.URGENT -> Quadrant.Q3
    else -> Quadrant.Q4
}
