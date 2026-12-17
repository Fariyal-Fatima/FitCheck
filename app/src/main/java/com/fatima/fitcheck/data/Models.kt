package com.fatima.fitcheck.data

data class ClosetItem(
    val id: String,
    val name: String,
    val category: String,
    val color: String,
    val style: String
)

data class Outfit(
    val name: String,
    val itemIds: List<String>,
    val reason: String
)
