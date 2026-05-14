package com.example.jatrenammapride.model

data class FairLocation(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val type: String = "other"
)