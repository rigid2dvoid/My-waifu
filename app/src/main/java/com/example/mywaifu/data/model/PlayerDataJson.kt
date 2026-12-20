package com.example.mywaifu.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerDataJson(
    @SerialName("player_name")
    val playerName: String,
    @SerialName("waifu_count")
    val waifuCount: Int,
    val tier: String,
    @SerialName("hallucination_score")
    val hallucinationScore: Int,
    @SerialName("per_waifu")
    val perWaifu: List<PerWaifuJson>
)

@Serializable
data class PerWaifuJson(
    @SerialName("waifu_id")
    val waifuId: String,
    @SerialName("unique_word_count")
    val uniqueWordCount: Int,
    val score: Int
)
