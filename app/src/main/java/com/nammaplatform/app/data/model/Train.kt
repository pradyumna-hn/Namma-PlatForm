package com.nammaplatform.app.data.model

data class Train(
    val trainNumber: String = "",
    val trainName: String = "",
    val trainNameEn: String = "",
    val scheduledArrival: String = "",
    val platformNumber: Int = 0,
    val stationCode: String = "",
    val coachSequence: List<String> = emptyList(),
    val generalCoachPositions: List<Int> = emptyList(),
    val ladiesCoachPosition: Int = -1,
    val announcementKannada: String = ""
)
