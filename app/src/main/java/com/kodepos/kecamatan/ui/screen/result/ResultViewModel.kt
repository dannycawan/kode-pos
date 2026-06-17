package com.kodepos.kecamatan.ui.screen.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kodepos.kecamatan.ads.InterstitialAdManager
import com.kodepos.kecamatan.data.repository.PostalCodeRepository
import com.kodepos.kecamatan.data.repository.SearchHistoryRepository
import com.kodepos.kecamatan.domain.model.PostalCode
import com.kodepos.kecamatan.util.Constants
import com.kodepos.kecamatan.util.SearchNormalizer
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ResultUiState(
    val query: String = "",
    val normalizedQuery: String = "",
    val results: List<PostalCode> = emptyList(),
    val isLoading: Boolean = false
)

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ResultViewModel(
    initialQuery: String,
    private val postalCodeRepository: PostalCodeRepository,
    private val historyRepository: SearchHistoryRepository,
    private val interstitialAdManager: InterstitialAdManager
) : ViewModel() {
    private val query = MutableStateFlow(initialQuery)

    val uiState: StateFlow<ResultUiState> = query
        .debounce(300)
        .distinctUntilChanged()
        .mapLatest { raw ->
            val normalized = SearchNormalizer.normalize(raw)
            val results = postalCodeRepository.search(normalized, Constants.DEFAULT_SEARCH_LIMIT)
            if (results.isNotEmpty()) {
                historyRepository.save(normalized)
                interstitialAdManager.trackSuccessfulSearch()
                interstitialAdManager.loadInterstitial()
            }
            ResultUiState(query = raw, normalizedQuery = normalized, results = results)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResultUiState(query = initialQuery, isLoading = true))

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun submitSearch() {
        viewModelScope.launch {
            historyRepository.save(query.value)
        }
    }
}
