package com.ndejje.myapp

import java.util.UUID

data class UpdateItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val category: String,
    val date: Long = System.currentTimeMillis()
)
