package com.example.katalogumkm.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.katalogumkm.data.model.Review
import com.example.katalogumkm.data.model.ReviewInsert
import com.example.katalogumkm.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class ReviewViewModel : ViewModel() {
    private val repo = ReviewRepository()
    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state.asStateFlow()

    fun load(productId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val list = repo.getReviews(productId)
                _state.update { it.copy(reviews = list, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun addReview(productId: String, rating: Int, komentar: String) {
        if (_state.value.isSending) return
        _state.update { it.copy(isSending = true, error = null, saved = false) }

        viewModelScope.launch {
            try {
                repo.addReview(ReviewInsert(productId, rating, komentar.trim()))
                _state.update { it.copy(isSending = false, saved = true) }
                load(productId)
            } catch (e: Exception) {
                _state.update { it.copy(isSending = false, error = e.message) }
            }
        }
    }

    fun resetSaved() {
        _state.update { it.copy(saved = false) }
    }
}