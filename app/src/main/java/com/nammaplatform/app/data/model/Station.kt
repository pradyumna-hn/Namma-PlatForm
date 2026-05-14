package com.nammaplatform.app.data.model

data class Station(
    val stationCode: String = "",
    val stationName: String = "",
    val stationNameEn: String = "",
    val platforms: Int = 0,
    val isSmallStation: Boolean = true
) {
    fun displayName(): String = "$stationName ($stationCode)"
}
