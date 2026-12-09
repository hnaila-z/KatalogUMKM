package com.example.katalogumkm.ui.theme.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.katalogumkm.data.model.Store
import com.example.katalogumkm.data.model.StoreInsert
import com.example.katalogumkm.data.repository.StoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreUiState(
    val stores: List<Store> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class StoreViewModel : ViewModel() {
    private val repo = StoreRepository()
    private val _state = MutableStateFlow(StoreUiState())
    val state: StateFlow<StoreUiState> = _state.asStateFlow()

    init { loadStores() }

    fun loadStores() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val list = repo.getStores()
                _state.update { it.copy(stores = list, isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    fun addStore(nama: String, alamat: String, deskripsi: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, saved = false) }
            try {
                repo.addStore(StoreInsert(nama, alamat, deskripsi))
                _state.update { it.copy(saved = true) }
                loadStores()
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun resetSaved() = _state.update { it.copy(saved = false) }
}