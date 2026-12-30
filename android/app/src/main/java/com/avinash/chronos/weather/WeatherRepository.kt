package com.avinash.chronos.weather

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import java.nio.charset.StandardCharsets

/** Open-Meteo public forecast + geocoding API. No API key is required. */
data class WeatherResult(
    val city: String,
    val temperatureC: Int,
    val windKmh: Int,
    val condition: String,
    val humidity: Int?
)

object WeatherRepository {
    fun currentForCity(query: String): WeatherResult {
        require(query.trim().length >= 2) { "Enter a city name." }
        val safe = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name())
        val geo = getJson("https://geocoding-api.open-meteo.com/v1/search?name=$safe&count=1&language=en&format=json")
        val place = geo.optJSONArray("results")?.optJSONObject(0) ?: error("City not found. Check the spelling.")
        val latitude = place.getDouble("latitude")
        val longitude = place.getDouble("longitude")
        val name = place.optString("name", query)
        val country = place.optString("country", "")
        val forecast = getJson("https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto")
        val current = forecast.getJSONObject("current")
        return WeatherResult(
            city = listOf(name, country).filter { it.isNotBlank() }.joinToString(", "),
            temperatureC = current.getDouble("temperature_2m").toInt(),
            windKmh = current.getDouble("wind_speed_10m").toInt(),
            condition = describeCode(current.optInt("weather_code")),
            humidity = current.optInt("relative_humidity_2m").takeIf { current.has("relative_humidity_2m") }
        )
    }

    private fun getJson(address: String): JSONObject {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.requestMethod = "GET"
        connection.setRequestProperty("User-Agent", "Chronos-Android/1.0")
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) error("Weather service returned HTTP $code")
            JSONObject(body)
        } finally { connection.disconnect() }
    }

    private fun describeCode(code: Int): String = when (code) {
        0 -> "Clear sky"
        1 -> "Mainly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Rain showers"
        85, 86 -> "Snow showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Weather unavailable"
    }
}
