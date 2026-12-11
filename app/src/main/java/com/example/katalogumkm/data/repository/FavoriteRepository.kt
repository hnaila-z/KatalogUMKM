package com.example.katalogumkm.data.repository

import com.example.katalogumkm.data.SupabaseClient
import com.example.katalogumkm.data.model.Favorite
import com.example.katalogumkm.data.model.FavoriteInsert
import io.github.jan.supabase.postgrest.from

class FavoriteRepository {
    private val db = SupabaseClient.client

    suspend fun getFavorites(): List<Favorite> =
        db.from("favorites").select().decodeList<Favorite>()

    suspend fun add(productId: String) {
        db.from("favorites").insert(FavoriteInsert(productId))
    }

    suspend fun remove(productId: String) {
        db.from("favorites").delete {
            filter { eq("product_id", productId) }
        }
    }
}