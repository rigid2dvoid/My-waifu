package com.example.mywaifu.data.remote

object SupabaseConfig {
    var url: String = "https://your-supabase-project.supabase.co"
    var anonKey: String = "your-anon-key"

    val isConfigured: Boolean
        get() = url.startsWith("https://") &&
                !url.contains("your-supabase-project") &&
                anonKey.isNotBlank() &&
                !anonKey.contains("your-anon-key")
}
