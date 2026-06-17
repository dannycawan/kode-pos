package com.kodepos.kecamatan.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kodepos.kecamatan.data.repository.FavoriteRepository
import com.kodepos.kecamatan.data.repository.PostalCodeRepository
import com.kodepos.kecamatan.data.repository.SearchHistoryRepository
import com.kodepos.kecamatan.domain.model.Favorite
import com.kodepos.kecamatan.domain.model.SearchHistory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val totalData: Int = 0,
    val recentFavorites: List<Favorite> = emptyList(),
    val recentHistory: List<SearchHistory> = emptyList()
)

class HomeViewModel(
    private val postalCodeRepository: PostalCodeRepository,
    favoriteRepository: FavoriteRepository,
    historyRepository: SearchHistoryRepository
) : ViewModel() {
    val favorites = favoriteRepository.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val histories = historyRepository.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _totalData = kotlinx.coroutines.flow.MutableStateFlow(0)
    val totalData: StateFlow<Int> = _totalData

    init {
        viewModelScope.launch {
            _totalData.value = postalCodeRepository.countTotal()
        }
    }
}
