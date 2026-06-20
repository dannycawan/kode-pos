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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResultUiState(
    val query: String = "",
    val normalizedQuery: String = "",
    val results: List<PostalCode> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ResultViewModel(
    initialQuery: String,
    private val postalCodeRepository: PostalCodeRepository,
    private val historyRepository: SearchHistoryRepository,
    private val interstitialAdManager: InterstitialAdManager
) : ViewModel() {
    private val query = MutableStateFlow(initialQuery)
    private val _uiState = MutableStateFlow(ResultUiState(query = initialQuery, isLoading = true))
    val uiState: StateFlow<ResultUiState> = _uiState
    private var searchJob: Job? = null

    init {
        searchJob = viewModelScope.launch {
            query
                .debounce(300)
                .distinctUntilChanged()
                .collect { raw ->
                    val normalized = SearchNormalizer.normalize(raw)
                    _uiState.update {
                        it.copy(
                            query = raw,
                            normalizedQuery = normalized,
                            isLoading = normalized.length >= 2,
                            errorMessage = null
                        )
                    }

                    if (normalized.length < 2) {
                        _uiState.update {
                            it.copy(
                                results = emptyList(),
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    } else {
                        runCatching {
                            postalCodeRepository.search(normalized, Constants.DEFAULT_SEARCH_LIMIT)
                        }.onSuccess { results ->
                            if (results.isNotEmpty()) {
                                historyRepository.save(normalized)
                                interstitialAdManager.trackSuccessfulSearch()
                                interstitialAdManager.loadInterstitial()
                            }
                            _uiState.update {
                                it.copy(
                                    results = results,
                                    isLoading = false,
                                    errorMessage = null
                                )
                            }
                        }.onFailure {
                            _uiState.update {
                                it.copy(
                                    results = emptyList(),
                                    isLoading = false,
                                    errorMessage = "Pencarian gagal dimuat. Coba lagi sebentar."
                                )
                            }
                        }
                    }
                }
        }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun submitSearch() {
        val normalized = SearchNormalizer.normalize(query.value)
        if (normalized.length >= 2) {
            viewModelScope.launch {
                historyRepository.save(normalized)
            }
        }
    }
}
