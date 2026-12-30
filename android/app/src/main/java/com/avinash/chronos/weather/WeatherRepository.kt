package com.avinash.chronos.weather

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale

data class DailyWeatherForecast(
    val date: String,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val precipitationChance: Int?
)

data class WeatherResult(
    val city: String,
    val temperatureC: Int,
    val windKmh: Int,
    val condition: String,
    val humidity: Int?,
    val forecast: List<DailyWeatherForecast>,
    val fromCache: Boolean = false,
    val isStale: Boolean = false
)

/**
 * Open-Meteo current conditions and seven-day forecast.
 * Cache is local to the device: fresh for 30 minutes and available offline for up to 24 hours.
 * No API key, account, location permission or background location collection is used.
 */
object WeatherRepository {
    private const val PREFS = "chronos_weather_cache"
    private const val FRESH_CACHE_MS = 30L * 60L * 1000L
    private const val STALE_CACHE_MS = 24L * 60L * 60L * 1000L

    fun currentForCity(
        context: Context,
        query: String,
        nowMs: Long = System.currentTimeMillis()
    ): WeatherResult {
        val cityQuery = query.trim()
        require(cityQuery.length >= 2) { "Enter a city name." }

        val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = cacheKey(cityQuery)
        val cached = preferences.getString(key, null)
            ?.let { runCatching { JSONObject(it) }.getOrNull() }
        val fetchedAt = cached?.optLong("fetchedAtMs", 0L) ?: 0L

        if (cached != null && isCacheFresh(fetchedAt, nowMs)) {
            return decode(cached, fromCache = true, isStale = false)
        }

        return try {
            val fresh = fetch(cityQuery).put("fetchedAtMs", nowMs)
            preferences.edit().putString(key, fresh.toString()).apply()
            decode(fresh, fromCache = false, isStale = false)
        } catch (error: Exception) {
            if (cached != null && isCacheUsableOffline(fetchedAt, nowMs)) {
                decode(cached, fromCache = true, isStale = true)
            } else {
                throw error
            }
        }
    }

    /** Returns a previously fetched value for widgets without starting network work. */
    fun cachedForCity(
        context: Context,
        query: String,
        nowMs: Long = System.currentTimeMillis()
    ): WeatherResult? {
        val cached = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(cacheKey(query.trim()), null)
            ?.let { runCatching { JSONObject(it) }.getOrNull() }
            ?: return null
        val fetchedAt = cached.optLong("fetchedAtMs", 0L)
        if (!isCacheUsableOffline(fetchedAt, nowMs)) return null
        return decode(
            cached,
            fromCache = true,
            isStale = !isCacheFresh(fetchedAt, nowMs)
        )
    }

    internal fun isCacheFresh(fetchedAtMs: Long, nowMs: Long): Boolean =
        fetchedAtMs > 0L && nowMs >= fetchedAtMs && nowMs - fetchedAtMs <= FRESH_CACHE_MS

    internal fun isCacheUsableOffline(fetchedAtMs: Long, nowMs: Long): Boolean =
        fetchedAtMs > 0L && nowMs >= fetchedAtMs && nowMs - fetchedAtMs <= STALE_CACHE_MS

    internal fun describeCode(code: Int): String = when (code) {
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

    private fun cacheKey(query: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(query.lowercase(Locale.ROOT).toByteArray(StandardCharsets.UTF_8))
        return "city_" + digest.take(10).joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private fun fetch(query: String): JSONObject {
        val safe = URLEncoder.encode(query, StandardCharsets.UTF_8.name())
        val geo = getJson(
            "https://geocoding-api.open-meteo.com/v1/search?name=$safe&count=1&language=en&format=json"
        )
        val place = geo.optJSONArray("results")?.optJSONObject(0)
            ?: error("City not found. Check the spelling.")
        val latitude = place.getDouble("latitude")
        val longitude = place.getDouble("longitude")
        val name = place.optString("name", query)
        val country = place.optString("country", "")

        val forecast = getJson(
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max" +
                "&forecast_days=7&timezone=auto"
        )
        val current = forecast.optJSONObject("current") ?: error("Weather response is incomplete.")
        val daily = forecast.optJSONObject("daily") ?: JSONObject()
        val dates = daily.optJSONArray("time") ?: JSONArray()
        val codes = daily.optJSONArray("weather_code") ?: JSONArray()
        val highs = daily.optJSONArray("temperature_2m_max") ?: JSONArray()
        val lows = daily.optJSONArray("temperature_2m_min") ?: JSONArray()
        val rain = daily.optJSONArray("precipitation_probability_max") ?: JSONArray()
        val days = JSONArray()

        for (index in 0 until dates.length()) {
            val date = dates.optString(index)
            if (date.isBlank()) continue
            val code = codes.optInt(index, -1)
            val item = JSONObject()
                .put("date", date)
                .put("condition", describeCode(code))
                .put("highC", highs.optDouble(index, Double.NaN).takeIf(Double::isFinite)?.toInt() ?: 0)
                .put("lowC", lows.optDouble(index, Double.NaN).takeIf(Double::isFinite)?.toInt() ?: 0)
            if (index < rain.length() && !rain.isNull(index)) {
                item.put("precipitationChance", rain.optInt(index))
            }
            days.put(item)
        }

        return JSONObject()
            .put("city", listOf(name, country).filter(String::isNotBlank).joinToString(", "))
            .put("temperatureC", current.getDouble("temperature_2m").toInt())
            .put("windKmh", current.getDouble("wind_speed_10m").toInt())
            .put("condition", describeCode(current.optInt("weather_code", -1)))
            .put("humidity", if (current.has("relative_humidity_2m") && !current.isNull("relative_humidity_2m")) {
                current.optInt("relative_humidity_2m")
            } else JSONObject.NULL)
            .put("forecast", days)
    }

    private fun decode(json: JSONObject, fromCache: Boolean, isStale: Boolean): WeatherResult {
        val forecastJson = json.optJSONArray("forecast") ?: JSONArray()
        val forecast = (0 until forecastJson.length()).mapNotNull { index ->
            val item = forecastJson.optJSONObject(index) ?: return@mapNotNull null
            val rain = if (item.has("precipitationChance") && !item.isNull("precipitationChance")) {
                item.optInt("precipitationChance")
            } else null
            DailyWeatherForecast(
                date = item.optString("date"),
                condition = item.optString("condition", "Weather unavailable"),
                highC = item.optInt("highC"),
                lowC = item.optInt("lowC"),
                precipitationChance = rain
            )
        }
        val humidity = if (json.has("humidity") && !json.isNull("humidity")) json.optInt("humidity") else null
        return WeatherResult(
            city = json.optString("city", "Unknown city"),
            temperatureC = json.optInt("temperatureC"),
            windKmh = json.optInt("windKmh"),
            condition = json.optString("condition", "Weather unavailable"),
            humidity = humidity,
            forecast = forecast,
            fromCache = fromCache,
            isStale = isStale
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
            val stream = if (code in 200..299) connection.inputStream
                else connection.errorStream ?: error("Weather service returned HTTP $code")
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) error("Weather service returned HTTP $code")
            JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }
}
