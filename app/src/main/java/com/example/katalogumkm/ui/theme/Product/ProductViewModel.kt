package com.example.katalogumkm.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.katalogumkm.data.model.Product
import com.example.katalogumkm.data.model.ProductInsert
import com.example.katalogumkm.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class ProductViewModel : ViewModel() {
    private val repo = ProductRepository()
    private val _state = MutableStateFlow(ProductUiState())
    val state: StateFlow<ProductUiState> = _state.asStateFlow()

    init { loadProducts() }

    fun loadProducts() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val list = repo.getProducts()
                _state.update { it.copy(products = list, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun addProduct(nama: String, harga: Int, deskripsi: String, imageBytes: ByteArray?) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, saved = false) }
            try {
                val url = imageBytes?.let { repo.uploadImage(it) }
                repo.addProduct(ProductInsert(nama, harga, deskripsi, url))
                _state.update { it.copy(saved = true) }
                loadProducts()
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun resetSaved() = _state.update { it.copy(saved = false) }
    fun updateProduct(
        id: String, nama: String, harga: Int, deskripsi: String,
        imageBytes: ByteArray?, oldUrl: String?
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, saved = false) }
            try {
                val url = if (imageBytes != null) repo.uploadImage(imageBytes) else oldUrl
                repo.updateProduct(id, ProductInsert(nama, harga, deskripsi, url))
                _state.update { it.copy(saved = true) }
                loadProducts()
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            try {
                repo.deleteProduct(id)
                loadProducts()
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }
}