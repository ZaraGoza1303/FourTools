package com.example.fourtools.supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.SupabaseClient

object SupabaseClient {
    const val SUPABASE_URL = "https://csynydrezoocsnffsejc.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNzeW55ZHJlem9vY3NuZmZzZWpjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzM2NTUyOTcsImV4cCI6MjA4OTIzMTI5N30.iUElPlJxk-I1WdX7AgsNZbvb0g_1kyLZBnzdzWj8FbY"

    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        install(Postgrest) {
            defaultSchema = "fourtools"
        }
        install(Storage)
    }
    
    const val URL: String = SUPABASE_URL
    const val ANON_KEY: String = SUPABASE_ANON_KEY
}