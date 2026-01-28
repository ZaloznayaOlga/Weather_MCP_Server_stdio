package clent

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*

suspend fun HttpClient.getCurrentWeather(apiKey: String, city: String, units: String = "metric"): List<String> {
    val weather = this.get("weather") {
        parameter("q", city)
        parameter("appid", apiKey)
        parameter("units", units)
    }.body<WeatherResponse>()

    val speedUnit = if (units == "imperial") "mph" else "m/s"
    val text = buildString {
        appendLine("Weather in ${weather.name}, ${weather.sys.country ?: ""}:")
        appendLine("  Temperature: ${weather.main.temp}${getUnitSymbol(units)} (feels like ${weather.main.feelsLike}${getUnitSymbol(units)})")
        appendLine("  Conditions: ${weather.weather.firstOrNull()?.description ?: "N/A"}")
        appendLine("  Humidity: ${weather.main.humidity}%")
        appendLine("  Wind: ${weather.wind.speed} $speedUnit")
        appendLine("  Pressure: ${weather.main.pressure} hPa")
    }

    return listOf(text)
}

suspend fun HttpClient.getWeatherForecast(apiKey: String, city: String, days: Int = 5, units: String = "metric"): List<String> {
    val forecast: ForecastResponse = this.get("forecast") {
        parameter("q", city)
        parameter("appid", apiKey)
        parameter("units", units)
        parameter("cnt", days * 8) // API returns 3-hour intervals, 8 per day
    }.body()

    val text = buildString {
        appendLine("Weather forecast for ${forecast.city.name}, ${forecast.city.country}:")
        appendLine()

        // Group by date and show one entry per day (noon if available)
        val dailyForecasts = forecast.list
            .groupBy { it.dateTime.substringBefore(" ") }
            .entries
            .take(days)

        for ((date, items) in dailyForecasts) {
            val midday = items.find { "12:00" in it.dateTime } ?: items.first()
            appendLine("$date:")
            appendLine("  Temperature: ${midday.main.temp}${getUnitSymbol(units)} (feels like ${midday.main.feelsLike}${getUnitSymbol(units)})")
            appendLine("  Conditions: ${midday.weather.firstOrNull()?.description ?: "N/A"}")
            appendLine("  Humidity: ${midday.main.humidity}%")
            appendLine()
        }
    }
    return listOf(text)
}

private fun getUnitSymbol(units: String): String =
    when (units) {
        "imperial" -> "°F"
        "standard" -> "K"
        else -> "°C"
    }