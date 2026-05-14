package com.example.jatrenammapride.model

data class Jatre(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val location: String = "",
    val district: String = "",
    val howToReach: String = "",
    val importantNotice: String = "",
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val imageUrl: String = ""
)