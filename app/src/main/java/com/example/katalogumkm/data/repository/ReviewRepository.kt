package com.example.katalogumkm.data.repository

import com.example.katalogumkm.data.SupabaseClient
import com.example.katalogumkm.data.model.Review
import com.example.katalogumkm.data.model.ReviewInsert
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class ReviewRepository {
    private val db = SupabaseClient.client

    suspend fun getReviews(productId: String): List<Review> =
        db.from("reviews").select {
            filter { eq("product_id", productId) }
            order("created_at", Order.DESCENDING)
        }.decodeList<Review>()

    suspend fun addReview(data: ReviewInsert) {
        db.from("reviews").insert(data)
    }
}