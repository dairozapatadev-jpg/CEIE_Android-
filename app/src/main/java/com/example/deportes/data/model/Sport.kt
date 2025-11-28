package com.example.deportes.data.model

data class Sport(
    val name: String,
    val icon: String,
    val idealPercentage: Int
)

data class DayRecommendation(
    val dayName: String,
    val date: String,
    val weather: WeatherCondition,
    val recommendedSport: Sport
)

data class WeatherCondition(
    val temperature: Double,
    val condition: String,
    val description: String,
    val humidity: Int,
    val windSpeed: Double,
    val icon: String
)

