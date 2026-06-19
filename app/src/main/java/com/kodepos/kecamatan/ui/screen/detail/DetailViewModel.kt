package com.kodepos.kecamatan.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kodepos.kecamatan.ads.InterstitialAdManager
import com.kodepos.kecamatan.data.repository.FavoriteRepository
import com.kodepos.kecamatan.data.repository.PostalCodeRepository
import com.kodepos.kecamatan.domain.model.PostalCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val postalCode: PostalCode? = null,
    val related: List<PostalCode> = emptyList(),
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class DetailViewModel(
    id: Int,
    private val postalCodeRepository: PostalCodeRepository,
    private val favoriteRepository: FavoriteRepository,
    interstitialAdManager: InterstitialAdManager
) : ViewModel() {
    private val current = MutableStateFlow<PostalCode?>(null)

    val uiState: StateFlow<DetailUiState> = postalCodeRepository.observeById(id)
        .flatMapLatest { postalCode ->
            current.value = postalCode
            if (postalCode == null) {
                flowOf(
                    DetailUiState(
                        postalCode = null,
                        related = emptyList(),
                        isFavorite = false,
                        isLoading = false,
                        errorMessage = "Data tidak ditemukan."
                    )
                )
            } else {
                combine(
                    postalCodeRepository.observeRelated(postalCode),
                    favoriteRepository.observeIsFavorite(postalCode.id)
                ) { related, isFavorite ->
                    DetailUiState(
                        postalCode = postalCode,
                        related = related,
                        isFavorite = isFavorite,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    init {
        interstitialAdManager.trackDetailOpen()
        interstitialAdManager.loadInterstitial()
    }

    fun toggleFavorite() {
        val postalCode = current.value ?: return
        val favorite = uiState.value.isFavorite
        viewModelScope.launch {
            favoriteRepository.toggle(postalCode, favorite)
        }
    }
}
