package com.kodepos.kecamatan.ui.screen.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kodepos.kecamatan.data.repository.PostalCodeRepository
import com.kodepos.kecamatan.util.AppFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddressFormState(
    val name: String = "",
    val phone: String = "",
    val address: String = "",
    val village: String = "",
    val district: String = "",
    val city: String = "",
    val province: String = "",
    val postalCode: String = "",
    val note: String = ""
) {
    fun formatted(): String = AppFormatter.shippingAddress(
        name = name,
        phone = phone,
        address = address,
        village = village,
        district = district,
        city = city,
        province = province,
        postalCode = postalCode,
        note = note
    )
}

class AddressFormatViewModel(
    id: Int?,
    private val postalCodeRepository: PostalCodeRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AddressFormState())
    val state: StateFlow<AddressFormState> = _state

    init {
        if (id != null) {
            viewModelScope.launch {
                postalCodeRepository.getById(id)?.let { data ->
                    _state.update {
                        it.copy(
                            village = data.village,
                            district = data.district,
                            city = data.city,
                            province = data.province,
                            postalCode = data.postalCode
                        )
                    }
                }
            }
        }
    }

    fun update(transform: (AddressFormState) -> AddressFormState) {
        _state.update(transform)
    }

    fun reset() {
        _state.value = AddressFormState()
    }
}
