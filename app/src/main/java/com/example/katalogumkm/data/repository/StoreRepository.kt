package com.example.katalogumkm.data.repository

import com.example.katalogumkm.data.SupabaseClient
import com.example.katalogumkm.data.model.Store
import com.example.katalogumkm.data.model.StoreInsert
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class StoreRepository {
    private val db = SupabaseClient.client

    suspend fun getStores(): List<Store> =
        db.from("stores").select {
            order("created_at", Order.DESCENDING)
        }.decodeList<Store>()

    suspend fun addStore(data: StoreInsert) {
        db.from("stores").insert(data)
    }
}