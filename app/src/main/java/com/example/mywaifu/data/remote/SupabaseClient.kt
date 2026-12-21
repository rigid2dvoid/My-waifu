package com.example.mywaifu.data.remote

import com.example.mywaifu.data.model.Waifu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class AuthRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    val user: AuthUser? = null,
    val error: String? = null,
    @SerialName("error_description") val errorDescription: String? = null
)

@Serializable
data class AuthUser(
    val id: String,
    val email: String? = null
)

object SupabaseClient {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun signUp(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) {
            return@withContext AuthResult.Success(
                token = "offline_demo_token",
                userId = "user_demo",
                email = email
            )
        }
        try {
            val endpoint = "${SupabaseConfig.url}/auth/v1/signup"
            val url = URL(endpoint)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("apikey", SupabaseConfig.anonKey)
            connection.setRequestProperty("Content-Type", "application/json")

            val payload = json.encodeToString(AuthRequest(email, password))
            connection.outputStream.use { os ->
                os.write(payload.toByteArray(Charsets.UTF_8))
                os.flush()
            }

            val responseCode = connection.responseCode
            val responseStream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val rawJson = responseStream.bufferedReader().use { it.readText() }

            val response = json.decodeFromString<AuthResponse>(rawJson)
            val token = response.accessToken
            val userId = response.user?.id

            if (responseCode in 200..299 && !token.isNullOrBlank() && !userId.isNullOrBlank()) {
                AuthResult.Success(token, userId, email)
            } else {
                AuthResult.Error(response.errorDescription ?: response.error ?: "Sign up failed ($responseCode)")
            }
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Network error")
        }
    }

    suspend fun signIn(email: String, password: String): AuthResult = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) {
            return@withContext AuthResult.Success(
                token = "offline_demo_token",
                userId = "user_demo",
                email = email
            )
        }
        try {
            val endpoint = "${SupabaseConfig.url}/auth/v1/token?grant_type=password"
            val url = URL(endpoint)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("apikey", SupabaseConfig.anonKey)
            connection.setRequestProperty("Content-Type", "application/json")

            val payload = json.encodeToString(AuthRequest(email, password))
            connection.outputStream.use { os ->
                os.write(payload.toByteArray(Charsets.UTF_8))
                os.flush()
            }

            val responseCode = connection.responseCode
            val responseStream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
            val rawJson = responseStream.bufferedReader().use { it.readText() }

            val response = json.decodeFromString<AuthResponse>(rawJson)
            val token = response.accessToken
            val userId = response.user?.id

            if (responseCode in 200..299 && !token.isNullOrBlank() && !userId.isNullOrBlank()) {
                AuthResult.Success(token, userId, email)
            } else {
                AuthResult.Error(response.errorDescription ?: response.error ?: "Sign in failed ($responseCode)")
            }
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Network error")
        }
    }

    suspend fun uploadWaifuImage(filename: String, imageBytes: ByteArray, token: String?): String? = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext null
        try {
            val endpoint = "${SupabaseConfig.url}/storage/v1/object/waifu-images/$filename"
            val url = URL(endpoint)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("apikey", SupabaseConfig.anonKey)
            val authToken = token ?: SupabaseConfig.anonKey
            connection.setRequestProperty("Authorization", "Bearer $authToken")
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

    suspend fun postWaifuToDb(waifu: Waifu, token: String?): Boolean = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext false
        try {
            val endpoint = "${SupabaseConfig.url}/rest/v1/waifus"
            val url = URL(endpoint)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("apikey", SupabaseConfig.anonKey)
            val authToken = token ?: SupabaseConfig.anonKey
            connection.setRequestProperty("Authorization", "Bearer $authToken")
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

    suspend fun getWaifusFromDb(token: String?): List<Waifu>? = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext null
        try {
            val endpoint = "${SupabaseConfig.url}/rest/v1/waifus?select=*"
            val url = URL(endpoint)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("apikey", SupabaseConfig.anonKey)
            val authToken = token ?: SupabaseConfig.anonKey
            connection.setRequestProperty("Authorization", "Bearer $authToken")

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                val rawJson = connection.inputStream.bufferedReader().use { it.readText() }
                json.decodeFromString<List<Waifu>>(rawJson)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun deleteWaifuFromDb(id: String, token: String?): Boolean = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured) return@withContext false
        try {
            val endpoint = "${SupabaseConfig.url}/rest/v1/waifus?id=eq.$id"
            val url = URL(endpoint)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "DELETE"
            connection.setRequestProperty("apikey", SupabaseConfig.anonKey)
            val authToken = token ?: SupabaseConfig.anonKey
            connection.setRequestProperty("Authorization", "Bearer $authToken")

            val responseCode = connection.responseCode
            responseCode in 200..299
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

sealed class AuthResult {
    data class Success(val token: String, val userId: String, val email: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
