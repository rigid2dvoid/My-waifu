package com.example.mywaifu.data.remote

object SupabaseConfig {
    // Supabase Project Base URL
    var rawUrl: String = "https://yqorbgqpyybroualvmbq.supabase.co"
    var anonKey: String = "sb_publishable_NxOLmEPx1LgjYOzsZFuUBQ_rsGH_vel"

    val url: String
        get() {
            var trimmed = rawUrl.trim()
            if (trimmed.endsWith("/")) {
                trimmed = trimmed.dropLast(1)
            }
            if (trimmed.endsWith("/rest/v1")) {
                trimmed = trimmed.removeSuffix("/rest/v1")
            }
            return trimmed
        }

    var accessToken: String? = null
    var userId: String? = null
    var userEmail: String? = null

    val isConfigured: Boolean
        get() = url.startsWith("https://") &&
                !url.contains("your-supabase-project") &&
                anonKey.isNotBlank() &&
                !anonKey.contains("your-anon-key")

    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank()
}
