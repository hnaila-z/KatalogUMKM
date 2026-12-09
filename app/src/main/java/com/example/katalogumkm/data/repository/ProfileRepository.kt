package com.example.katalogumkm.data.repository

import com.example.katalogumkm.data.SupabaseClient
import com.example.katalogumkm.data.model.Profile
import com.example.katalogumkm.data.model.ProfileUpsert
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import java.util.UUID

class ProfileRepository {
    private val db = SupabaseClient.client

    private fun uid(): String =
        db.auth.currentUserOrNull()?.id ?: error("Belum login")

    suspend fun getMyProfile(): Profile? =
        db.from("profiles").select {
            filter { eq("id", uid()) }
        }.decodeSingleOrNull<Profile>()

    suspend fun saveProfile(nama: String, imageBytes: ByteArray?, oldUrl: String?) {
        val url = if (imageBytes != null) {
            val path = "${uid()}-${UUID.randomUUID()}.jpg"
            val bucket = db.storage.from("avatars")
            bucket.upload(path, imageBytes)
            bucket.publicUrl(path)
        } else oldUrl
        db.from("profiles").upsert(ProfileUpsert(uid(), nama, url))
    }
}