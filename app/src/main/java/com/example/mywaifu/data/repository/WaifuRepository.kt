package com.example.mywaifu.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.mywaifu.data.model.PerWaifuJson
import com.example.mywaifu.data.model.PlayerDataJson
import com.example.mywaifu.data.model.Waifu
import com.example.mywaifu.data.remote.AuthResult
import com.example.mywaifu.data.remote.SupabaseClient
import com.example.mywaifu.data.remote.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

class WaifuRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val prefs = context.getSharedPreferences("mywaifu_prefs", Context.MODE_PRIVATE)

    init {
        restoreSession()
    }

    private fun restoreSession() {
        val token = prefs.getString("access_token", null)
        val uId = prefs.getString("user_id", null)
        val uEmail = prefs.getString("user_email", null)

        SupabaseConfig.accessToken = token
        SupabaseConfig.userId = uId
        SupabaseConfig.userEmail = uEmail
    }

    fun isAuthenticated(): Boolean {
        return !SupabaseConfig.accessToken.isNullOrBlank()
    }

    suspend fun signUp(email: String, password: String): AuthResult {
        val result = SupabaseClient.signUp(email, password)
        if (result is AuthResult.Success) {
            saveSession(result.token, result.userId, result.email)
        }
        return result
    }

    suspend fun signIn(email: String, password: String): AuthResult {
        val result = SupabaseClient.signIn(email, password)
        if (result is AuthResult.Success) {
            saveSession(result.token, result.userId, result.email)
        }
        return result
    }

    fun signOut() {
        prefs.edit()
            .remove("access_token")
            .remove("user_id")
            .remove("user_email")
            .apply()

        SupabaseConfig.accessToken = null
        SupabaseConfig.userId = null
        SupabaseConfig.userEmail = null
    }

    private fun saveSession(token: String, userId: String, email: String) {
        prefs.edit()
            .putString("access_token", token)
            .putString("user_id", userId)
            .putString("user_email", email)
            .apply()

        SupabaseConfig.accessToken = token
        SupabaseConfig.userId = userId
        SupabaseConfig.userEmail = email
    }

    fun getPlayerName(): String {
        val emailName = SupabaseConfig.userEmail?.substringBefore("@")
        return prefs.getString("player_name", emailName ?: "Player") ?: "Player"
    }

    fun setPlayerName(name: String) {
        prefs.edit().putString("player_name", name).apply()
    }

    fun getWaifus(): List<Waifu> {
        val rawJson = prefs.getString("waifus_list", "[]") ?: "[]"
        return try {
            json.decodeFromString<List<Waifu>>(rawJson)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveWaifus(list: List<Waifu>) {
        val rawJson = json.encodeToString(list)
        prefs.edit().putString("waifus_list", rawJson).apply()
    }

    suspend fun syncLocalWaifusToSupabase(): Boolean = withContext(Dispatchers.IO) {
        val token = SupabaseConfig.accessToken ?: return@withContext false
        if (!SupabaseConfig.isConfigured) return@withContext false

        val currentWaifus = getWaifus()
        if (currentWaifus.isEmpty()) return@withContext true

        var updatedAny = false
        val updatedList = currentWaifus.map { waifu ->
            if (!waifu.imagePath.startsWith("http://") && !waifu.imagePath.startsWith("https://")) {
                val localFile = File(waifu.imagePath)
                if (localFile.exists()) {
                    val imageBytes = localFile.readBytes()
                    val remoteUrl = SupabaseClient.uploadWaifuImage("${waifu.id}.jpg", imageBytes, token)
                    if (remoteUrl != null) {
                        val syncedWaifu = waifu.copy(imagePath = remoteUrl)
                        SupabaseClient.postWaifuToDb(syncedWaifu, token)
                        updatedAny = true
                        syncedWaifu
                    } else {
                        waifu
                    }
                } else {
                    waifu
                }
            } else {
                SupabaseClient.postWaifuToDb(waifu, token)
                waifu
            }
        }

        if (updatedAny) {
            saveWaifus(updatedList)
        }
        true
    }

    suspend fun addWaifu(name: String, reason: String, imageUri: Uri): Boolean = withContext(Dispatchers.IO) {
        val currentList = getWaifus()
        if (currentList.size >= 30) return@withContext false

        val id = UUID.randomUUID().toString()
        val localPathAndBytes = compressAndSaveImage(context, imageUri, id) ?: return@withContext false
        val localPath = localPathAndBytes.first
        val imageBytes = localPathAndBytes.second

        val token = SupabaseConfig.accessToken
        val remoteUrl = SupabaseClient.uploadWaifuImage("$id.jpg", imageBytes, token)
        val finalImagePath = remoteUrl ?: localPath

        val newWaifu = Waifu(
            id = id,
            name = name,
            reason = reason,
            imagePath = finalImagePath
        )

        SupabaseClient.postWaifuToDb(newWaifu, token)

        val updatedList = currentList + newWaifu
        saveWaifus(updatedList)
        true
    }

    suspend fun deleteWaifu(id: String) = withContext(Dispatchers.IO) {
        val token = SupabaseConfig.accessToken
        SupabaseClient.deleteWaifuFromDb(id, token)
        SupabaseClient.deleteStorageImage("$id.jpg", token)

        val currentList = getWaifus()
        val updatedList = currentList.filterNot { it.id == id }
        saveWaifus(updatedList)
    }

    fun getTier(count: Int): String {
        return when {
            count <= 0 -> "bebas halu"
            count == 1 -> "setia"
            count == 2 -> "wibu"
            count in 3..5 -> "raja harem"
            count in 6..10 -> "karbit pemula"
            count in 11..15 -> "karbit asli"
            count in 16..20 -> "sesepuh karbit"
            else -> "dewa anime"
        }
    }

    fun calculateUniqueWordCount(text: String): Int {
        if (text.isBlank()) return 0
        val cleaned = text.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isEmpty()) return 0
        val words = cleaned.split(" ").filter { it.isNotBlank() }
        return words.toSet().size
    }

    fun calculateScorePerWaifu(uniqueWords: Int): Int {
        return uniqueWords * 10
    }

    fun generatePlayerDataJson(): PlayerDataJson {
        val waifus = getWaifus()
        val playerName = getPlayerName()
        val perWaifuList = waifus.map { waifu ->
            val uniqueWords = calculateUniqueWordCount(waifu.reason)
            PerWaifuJson(
                waifuId = waifu.id,
                uniqueWordCount = uniqueWords,
                score = calculateScorePerWaifu(uniqueWords)
            )
        }
        val totalScore = perWaifuList.sumOf { it.score }
        val tier = getTier(waifus.size)

        return PlayerDataJson(
            playerName = playerName,
            waifuCount = waifus.size,
            tier = tier,
            hallucinationScore = totalScore,
            perWaifu = perWaifuList
        )
    }

    private fun compressAndSaveImage(context: Context, uri: Uri, id: String): Pair<String, ByteArray>? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val originalBytes = inputStream.readBytes()
            inputStream.close()

            val maxBytes = 1 * 1024 * 1024

            val finalBytes = if (originalBytes.size <= maxBytes) {
                originalBytes
            } else {
                val bitmap = BitmapFactory.decodeByteArray(originalBytes, 0, originalBytes.size)
                    ?: return null
                var quality = 90
                val baos = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)

                while (baos.size() > maxBytes && quality > 10) {
                    baos.reset()
                    quality -= 10
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                }

                var compressed = baos.toByteArray()
                if (compressed.size > maxBytes) {
                    var width = bitmap.width
                    var height = bitmap.height
                    var resizedBitmap = bitmap
                    while (compressed.size > maxBytes && width > 100 && height > 100) {
                        width = (width * 0.8).toInt()
                        height = (height * 0.8).toInt()
                        resizedBitmap = Bitmap.createScaledBitmap(resizedBitmap, width, height, true)
                        val os = ByteArrayOutputStream()
                        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, os)
                        compressed = os.toByteArray()
                    }
                }
                compressed
            }

            val dir = File(context.filesDir, "waifu_images")
            if (!dir.exists()) dir.mkdirs()
            val imageFile = File(dir, "$id.jpg")
            imageFile.writeBytes(finalBytes)

            Pair(imageFile.absolutePath, finalBytes)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
