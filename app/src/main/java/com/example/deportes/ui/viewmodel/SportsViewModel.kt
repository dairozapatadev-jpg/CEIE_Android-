package com.example.deportes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.deportes.data.api.ApiClient
import com.example.deportes.data.model.DayRecommendation
import com.example.deportes.domain.SportRecommendationEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SportsUiState(
    val recommendations: List<DayRecommendation> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val city: String = "Madrid"
)

class SportsViewModel : ViewModel() {
    private val recommendationEngine = SportRecommendationEngine()
    
    private val _uiState = MutableStateFlow(SportsUiState())
    val uiState: StateFlow<SportsUiState> = _uiState.asStateFlow()
    
    init {
        loadRecommendations()
        // Actualizar automáticamente cada hora
        startAutoRefresh()
    }
    
    private fun startAutoRefresh() {
        viewModelScope.launch {
            while (true) {
                delay(3600000) // 1 hora en milisegundos
                loadRecommendations()
            }
        }
    }
    
    fun loadRecommendations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                // Nota: Necesitarás obtener una API key gratuita de https://openweathermap.org/api
                // y reemplazar "YOUR_API_KEY_HERE" en ApiClient.kt
                val response = ApiClient.weatherService.getForecast(
                    city = _uiState.value.city,
                    apiKey = ApiClient.API_KEY
                )
                
                val recommendations = recommendationEngine.recommendSportsForWeek(response.forecast)
                
                _uiState.value = _uiState.value.copy(
                    recommendations = recommendations,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                // Si no hay API key o hay error, usar datos de ejemplo
                _uiState.value = _uiState.value.copy(
                    recommendations = generateSampleRecommendations(),
                    isLoading = false,
                    error = "Usando datos de ejemplo. Configura tu API key en ApiClient.kt para datos reales."
                )
            }
        }
    }
    
    fun refreshRecommendations() {
        loadRecommendations()
    }
    
    private fun generateSampleRecommendations(): List<DayRecommendation> {
        val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
        val sampleSports = listOf(
            "Correr" to "🏃",
            "Ciclismo" to "🚴",
            "Natación" to "🏊",
            "Tenis" to "🎾",
            "Fútbol" to "⚽",
            "Baloncesto" to "🏀",
            "Yoga" to "🧘"
        )
        
        return dayNames.mapIndexed { index, dayName ->
            val (sportName, icon) = sampleSports[index % sampleSports.size]
            DayRecommendation(
                dayName = dayName,
                date = "${15 + index}/12",
                weather = com.example.deportes.data.model.WeatherCondition(
                    temperature = 20.0 + (index * 2),
                    condition = if (index % 2 == 0) "Clear" else "Clouds",
                    description = if (index % 2 == 0) "Despejado" else "Nublado",
                    humidity = 50 + (index * 5),
                    windSpeed = 5.0 + index,
                    icon = "01d"
                ),
                recommendedSport = com.example.deportes.data.model.Sport(
                    name = sportName,
                    icon = icon,
                    idealPercentage = 60 + (index * 5)
                )
            )
        }
    }
}

