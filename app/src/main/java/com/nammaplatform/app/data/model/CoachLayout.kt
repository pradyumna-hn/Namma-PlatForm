package com.nammaplatform.app.data.model

data class CoachItem(
    val coachLabel: String,
    val coachType: CoachType,
    val position: Int
)

enum class CoachType {
    ENGINE,
    GENERAL,
    LADIES,
    SLEEPER,
    AC,
    PANTRY
}
