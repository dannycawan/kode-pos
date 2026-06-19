package com.kodepos.kecamatan.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kodepos.kecamatan.data.repository.FavoriteRepository
import com.kodepos.kecamatan.data.repository.PostalCodeRepository
import com.kodepos.kecamatan.data.repository.SearchHistoryRepository
import com.kodepos.kecamatan.domain.model.Favorite
import com.kodepos.kecamatan.domain.model.SearchHistory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val totalData: Int = 0,
    val recentFavorites: List<Favorite> = emptyList(),
    val recentHistory: List<SearchHistory> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val postalCodeRepository: PostalCodeRepository,
    favoriteRepository: FavoriteRepository,
    historyRepository: SearchHistoryRepository
) : ViewModel() {
    val favorites = favoriteRepository.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val histories = historyRepository.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        viewModelScope.launch {
            runCatching { postalCodeRepository.countTotal() }
                .onSuccess { total ->
                    _uiState.value = HomeUiState(
                        totalData = total,
                        isLoading = false
                    )
                }
                .onFailure {
                    _uiState.value = HomeUiState(
                        totalData = 0,
                        isLoading = false,
                        errorMessage = "Database belum siap dibuka. Coba tutup lalu buka aplikasi lagi."
                    )
                }
        }
    }
}
