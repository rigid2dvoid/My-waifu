package com.example.mywaifu.data.remote

import com.example.mywaifu.data.model.Waifu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

object SupabaseClient {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun uploadWaifuImage(filename: String, imageBytes: ByteArray): String? = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext null
        try {
            val endpoint = "${SupabaseConfig.url}/storage/v1/object/waifu-images/$filename"
            val url = URL(endpoint)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("apikey", SupabaseConfig.anonKey)
            connection.setRequestProperty("Authorization", "Bearer ${SupabaseConfig.anonKey}")
            connection.setRequestProperty("Content-Type", "image/jpeg")

            connection.outputStream.use { os: OutputStream ->
                os.write(imageBytes)
                os.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                "${SupabaseConfig.url}/storage/v1/object/public/waifu-images/$filename"
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun postWaifuToDb(waifu: Waifu): Boolean = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext false
        try {
            val endpoint = "${SupabaseConfig.url}/rest/v1/waifus"
            val url = URL(endpoint)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("apikey", SupabaseConfig.anonKey)
            connection.setRequestProperty("Authorization", "Bearer ${SupabaseConfig.anonKey}")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Prefer", "return=minimal")

            val payload = json.encodeToString(waifu)
            connection.outputStream.use { os: OutputStream ->
                os.write(payload.toByteArray(Charsets.UTF_8))
                os.flush()
            }

            val responseCode = connection.responseCode
            responseCode in 200..299
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
