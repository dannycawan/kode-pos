package com.kodepos.kecamatan.ui.screen.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kodepos.kecamatan.data.repository.FavoriteRepository
import com.kodepos.kecamatan.domain.model.Favorite
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoriteViewModel(private val repository: FavoriteRepository) : ViewModel() {
    val favorites: StateFlow<List<Favorite>> =
        repository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun delete(postalCodeId: Int) {
        viewModelScope.launch {
            repository.delete(postalCodeId)
        }
    }
}
