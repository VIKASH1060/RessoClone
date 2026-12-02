package com.ressoclone.app.ui.region

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * Region selection (feature 8): pick the content region; persisted locally
 * so it survives restarts (server-side personalization would read it from
 * the user profile in a production backend).
 */
@HiltViewModel
class RegionViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val prefs = context.getSharedPreferences("resso_settings", Context.MODE_PRIVATE)

    private val _regions = MutableStateFlow(
        listOf(
            Region("US", "United States", "🇺🇸"),
            Region("GB", "United Kingdom", "🇬🇧"),
            Region("IN", "India", "🇮🇳"),
            Region("ID", "Indonesia", "🇮🇩"),
            Region("BR", "Brazil", "🇧🇷"),
            Region("MX", "Mexico", "🇲🇽"),
            Region("JP", "Japan", "🇯🇵"),
            Region("KR", "South Korea", "🇰🇷"),
            Region("TR", "Turkey", "🇹🇷"),
            Region("RU", "Russia", "🇷🇺"),
            Region("ES", "Spain", "🇪🇸"),
            Region("FR", "France", "🇫🇷"),
            Region("DE", "Germany", "🇩🇪"),
            Region("PH", "Philippines", "🇵🇭"),
            Region("VN", "Vietnam", "🇻🇳"),
            Region("TH", "Thailand", "🇹🇭"),
            Region("AR", "Argentina", "🇦🇷"),
            Region("CO", "Colombia", "🇨🇴"),
            Region("EG", "Egypt", "🇪🇬"),
            Region("NG", "Nigeria", "🇳🇬")
        )
    )
    val regions: StateFlow<List<Region>> = _regions.asStateFlow()

    private val _selectedRegion = MutableStateFlow<Region?>(null)
    val selectedRegion: StateFlow<Region?> = _selectedRegion.asStateFlow()

    init {
        val savedCode = prefs.getString(KEY_REGION, null)
        if (savedCode != null) {
            _selectedRegion.value = _regions.value.find { it.code == savedCode }
        }
    }

    fun selectRegion(region: Region) {
        _selectedRegion.value = region
        prefs.edit().putString(KEY_REGION, region.code).apply()
    }

    companion object {
        private const val KEY_REGION = "selected_region"
    }
}
