package com.example.jatrenammapride.model

data class LostItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val contactNumber: String = "",
    val isResolved: Boolean = false,
    val timestamp: Long = 0L
)