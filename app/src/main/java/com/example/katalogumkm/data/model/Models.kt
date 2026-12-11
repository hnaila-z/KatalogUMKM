package com.example.katalogumkm.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    @SerialName("owner_id") val ownerId: String? = null,
    val nama: String,
    val harga: Int,
    val deskripsi: String? = null,
    @SerialName("image_url") val imageUrl: String? = null
)

@Serializable
data class Favorite(
    val id: String,
    @SerialName("product_id") val productId: String
)

@Serializable
data class FavoriteInsert(
    @SerialName("product_id") val productId: String
)

@Serializable
data class ProductInsert(
    val nama: String,
    val harga: Int,
    val deskripsi: String?,
    @SerialName("image_url") val imageUrl: String?
)

@Serializable
data class Store(
    val id: String,
    val nama: String,
    val alamat: String? = null,
    val deskripsi: String? = null
)

@Serializable
data class StoreInsert(
    val nama: String,
    val alamat: String?,
    val deskripsi: String?
)

@Serializable
data class Review(
    val id: String,
    @SerialName("product_id") val productId: String,
    val rating: Int,
    val komentar: String? = null
)

@Serializable
data class ReviewInsert(
    @SerialName("product_id") val productId: String,
    val rating: Int,
    val komentar: String?
)

@Serializable
data class Profile(
    val id: String,
    val nama: String? = null,
    @SerialName("foto_url") val fotoUrl: String? = null
)

@Serializable
data class ProfileUpsert(
    val id: String,
    val nama: String?,
    @SerialName("foto_url") val fotoUrl: String?
)