package com.example.mywaifu.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Waifu(
    val id: String,
    val name: String,
    val reason: String,
    val imagePath: String, // Local path or Remote URL
    val createdAt: Long = System.currentTimeMillis()
)
