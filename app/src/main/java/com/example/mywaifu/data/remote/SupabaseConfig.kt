package com.example.mywaifu.data.remote

object SupabaseConfig {
    var url: String = "https://your-supabase-project.supabase.co"
    var anonKey: String = "your-anon-key"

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
