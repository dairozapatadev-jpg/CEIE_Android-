package com.example.deportes.domain

import com.example.deportes.data.model.*
import java.text.SimpleDateFormat
import java.util.*

class SportRecommendationEngine {
    
    fun recommendSportsForWeek(forecast: List<ForecastItem>): List<DayRecommendation> {
        val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
        val recommendations = mutableListOf<DayRecommendation>()
        
        // Agrupar por día (tomar el pronóstico del mediodía de cada día)
        val dailyForecasts = groupForecastByDay(forecast)
        
        dailyForecasts.take(7).forEachIndexed { index, forecastItem ->
            val weatherCondition = createWeatherCondition(forecastItem)
            val recommendedSport = calculateBestSport(weatherCondition)
            val dateFormat = SimpleDateFormat("dd/MM", Locale("es", "ES"))
            val date = dateFormat.format(Date(forecastItem.timestamp * 1000))
            
            recommendations.add(
                DayRecommendation(
                    dayName = dayNames[index % 7],
                    date = date,
                    weather = weatherCondition,
                    recommendedSport = recommendedSport
                )
            )
        }
        
        return recommendations
    }
    
    private fun groupForecastByDay(forecast: List<ForecastItem>): List<ForecastItem> {
        val dailyForecasts = mutableListOf<ForecastItem>()
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 12)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        for (i in 0 until 7) {
            val targetTime = calendar.timeInMillis / 1000
            val closest = forecast.minByOrNull { 
                kotlin.math.abs(it.timestamp - targetTime) 
            }
            closest?.let { dailyForecasts.add(it) }
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        
        return dailyForecasts
    }
    
    private fun createWeatherCondition(forecast: ForecastItem): WeatherCondition {
        val weatherInfo = forecast.weather.firstOrNull() ?: WeatherInfo("", "", "")
        return WeatherCondition(
            temperature = forecast.main.temperature,
            condition = weatherInfo.main,
            description = weatherInfo.description,
            humidity = forecast.main.humidity,
            windSpeed = forecast.wind.speed,
            icon = weatherInfo.icon
        )
    }
    
    fun calculateBestSport(weather: WeatherCondition): Sport {
        val sports = listOf(
            calculateRunningScore(weather),
            calculateCyclingScore(weather),
            calculateSwimmingScore(weather),
            calculateTennisScore(weather),
            calculateFootballScore(weather),
            calculateBasketballScore(weather),
            calculateYogaScore(weather),
            calculateHikingScore(weather)
        )
        
        return sports.maxByOrNull { it.idealPercentage } ?: Sport("Caminar", "🚶", 50)
    }
    
    private fun calculateRunningScore(weather: WeatherCondition): Sport {
        var score = 50
        
        // Temperatura ideal: 15-25°C
        when {
            weather.temperature in 15.0..25.0 -> score += 30
            weather.temperature in 10.0..30.0 -> score += 15
            weather.temperature < 5.0 || weather.temperature > 35.0 -> score -= 20
        }
        
        // Condiciones climáticas
        when (weather.condition) {
            "Clear", "Sunny" -> score += 20
            "Clouds" -> score += 10
            "Rain", "Drizzle" -> score -= 30
            "Thunderstorm", "Snow" -> score -= 40
        }
        
        // Viento moderado es bueno
        when {
            weather.windSpeed < 5.0 -> score += 10
            weather.windSpeed > 20.0 -> score -= 20
        }
        
        // Humedad moderada
        when {
            weather.humidity in 40..60 -> score += 10
            weather.humidity > 80 -> score -= 15
        }
        
        return Sport("Correr", "🏃", score.coerceIn(0, 100))
    }
    
    private fun calculateCyclingScore(weather: WeatherCondition): Sport {
        var score = 50
        
        when {
            weather.temperature in 15.0..25.0 -> score += 30
            weather.temperature in 10.0..30.0 -> score += 15
            weather.temperature < 5.0 || weather.temperature > 35.0 -> score -= 25
        }
        
        when (weather.condition) {
            "Clear", "Sunny" -> score += 25
            "Clouds" -> score += 15
            "Rain", "Drizzle" -> score -= 35
            "Thunderstorm", "Snow" -> score -= 45
        }
        
        when {
            weather.windSpeed < 10.0 -> score += 15
            weather.windSpeed > 25.0 -> score -= 25
        }
        
        when {
            weather.humidity in 40..60 -> score += 10
            weather.humidity > 80 -> score -= 10
        }
        
        return Sport("Ciclismo", "🚴", score.coerceIn(0, 100))
    }
    
    private fun calculateSwimmingScore(weather: WeatherCondition): Sport {
        var score = 40
        
        when {
            weather.temperature > 25.0 -> score += 40
            weather.temperature in 20.0..30.0 -> score += 30
            weather.temperature < 20.0 -> score -= 20
        }
        
        when (weather.condition) {
            "Clear", "Sunny" -> score += 30
            "Clouds" -> score += 10
            "Rain" -> score -= 10
            "Thunderstorm" -> score -= 50
        }
        
        when {
            weather.windSpeed < 10.0 -> score += 10
            weather.windSpeed > 20.0 -> score -= 15
        }
        
        return Sport("Natación", "🏊", score.coerceIn(0, 100))
    }
    
    private fun calculateTennisScore(weather: WeatherCondition): Sport {
        var score = 50
        
        when {
            weather.temperature in 18.0..28.0 -> score += 35
            weather.temperature in 15.0..30.0 -> score += 20
            weather.temperature < 10.0 || weather.temperature > 35.0 -> score -= 25
        }
        
        when (weather.condition) {
            "Clear", "Sunny" -> score += 25
            "Clouds" -> score += 15
            "Rain", "Drizzle" -> score -= 40
            "Thunderstorm", "Wind" -> score -= 45
        }
        
        when {
            weather.windSpeed < 5.0 -> score += 15
            weather.windSpeed > 15.0 -> score -= 30
        }
        
        when {
            weather.humidity in 40..60 -> score += 10
            weather.humidity > 75 -> score -= 15
        }
        
        return Sport("Tenis", "🎾", score.coerceIn(0, 100))
    }
    
    private fun calculateFootballScore(weather: WeatherCondition): Sport {
        var score = 55
        
        when {
            weather.temperature in 10.0..25.0 -> score += 25
            weather.temperature in 5.0..30.0 -> score += 15
            weather.temperature < 0.0 || weather.temperature > 35.0 -> score -= 20
        }
        
        when (weather.condition) {
            "Clear", "Sunny" -> score += 20
            "Clouds" -> score += 15
            "Rain" -> score -= 15
            "Thunderstorm", "Snow" -> score -= 30
        }
        
        when {
            weather.windSpeed < 10.0 -> score += 10
            weather.windSpeed > 20.0 -> score -= 15
        }
        
        return Sport("Fútbol", "⚽", score.coerceIn(0, 100))
    }
    
    private fun calculateBasketballScore(weather: WeatherCondition): Sport {
        var score = 60
        
        when {
            weather.temperature in 15.0..28.0 -> score += 30
            weather.temperature in 10.0..30.0 -> score += 20
            weather.temperature < 5.0 || weather.temperature > 35.0 -> score -= 25
        }
        
        when (weather.condition) {
            "Clear", "Sunny" -> score += 20
            "Clouds" -> score += 10
            "Rain", "Drizzle" -> score -= 35
            "Thunderstorm", "Snow" -> score -= 40
        }
        
        when {
            weather.windSpeed < 8.0 -> score += 15
            weather.windSpeed > 15.0 -> score -= 20
        }
        
        return Sport("Baloncesto", "🏀", score.coerceIn(0, 100))
    }
    
    private fun calculateYogaScore(weather: WeatherCondition): Sport {
        var score = 70
        
        when {
            weather.temperature in 18.0..26.0 -> score += 20
            weather.temperature in 15.0..30.0 -> score += 10
            weather.temperature < 10.0 || weather.temperature > 35.0 -> score -= 15
        }
        
        when (weather.condition) {
            "Clear", "Sunny" -> score += 10
            "Clouds" -> score += 5
            "Rain" -> score += 5 // Yoga se puede hacer bajo techo
            "Thunderstorm" -> score -= 10
        }
        
        when {
            weather.windSpeed < 10.0 -> score += 10
            weather.windSpeed > 20.0 -> score -= 5
        }
        
        return Sport("Yoga", "🧘", score.coerceIn(0, 100))
    }
    
    private fun calculateHikingScore(weather: WeatherCondition): Sport {
        var score = 50
        
        when {
            weather.temperature in 10.0..25.0 -> score += 30
            weather.temperature in 5.0..30.0 -> score += 20
            weather.temperature < 0.0 || weather.temperature > 35.0 -> score -= 25
        }
        
        when (weather.condition) {
            "Clear", "Sunny" -> score += 30
            "Clouds" -> score += 20
            "Rain" -> score -= 20
            "Thunderstorm", "Snow" -> score -= 40
        }
        
        when {
            weather.windSpeed < 15.0 -> score += 15
            weather.windSpeed > 30.0 -> score -= 25
        }
        
        when {
            weather.humidity in 40..70 -> score += 10
            weather.humidity > 85 -> score -= 15
        }
        
        return Sport("Senderismo", "🥾", score.coerceIn(0, 100))
    }
}

