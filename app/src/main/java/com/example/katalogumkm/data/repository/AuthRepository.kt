package com.example.katalogumkm.data.repository

import com.example.katalogumkm.data.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

class AuthRepository {
    private val auth = SupabaseClient.client.auth

    suspend fun register(email: String, pass: String) {
        auth.signUpWith(Email) {
            this.email = email
            password = pass
        }
    }

    suspend fun login(email: String, pass: String) {
        auth.signInWith(Email) {
            this.email = email
            password = pass
        }
    }

    suspend fun logout() = auth.signOut()

    fun isLoggedIn(): Boolean = auth.currentSessionOrNull() != null
}
