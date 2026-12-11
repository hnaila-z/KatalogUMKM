package com.example.katalogumkm.data.repository

import com.example.katalogumkm.data.SupabaseClient
import com.example.katalogumkm.data.model.Product
import com.example.katalogumkm.data.model.ProductInsert
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import java.util.UUID

class ProductRepository {
    private val db = SupabaseClient.client

    suspend fun getProducts(): List<Product> =
        db.from("products").select {
            order("created_at", Order.DESCENDING)
        }.decodeList<Product>()

    suspend fun addProduct(data: ProductInsert) {
        db.from("products").insert(data)
    }

    suspend fun uploadImage(bytes: ByteArray): String {
        val path = "produk/${UUID.randomUUID()}.jpg"
        val bucket = db.storage.from("katalog-bucket")
        bucket.upload(path, bytes)
        return bucket.publicUrl(path)
    }
    suspend fun updateProduct(id: String, data: ProductInsert) {
        db.from("products").update(data) {
            filter { eq("id", id) }
        }
    }

    suspend fun deleteProduct(id: String) {
        db.from("products").delete {
            filter { eq("id", id) }
        }
    }
}