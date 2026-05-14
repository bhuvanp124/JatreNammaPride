package com.example.jatrenammapride.model

data class MarkerItem(
    val id: String = "",
    val title: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val type: MarkerType = MarkerType.TEMPLE
)

enum class MarkerType {
    TEMPLE,
    PARKING,
    FIRST_AID,
    FOOD_STALL
}