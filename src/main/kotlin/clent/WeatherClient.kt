package clent

import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.api.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

fun log(message: String) {
    System.err.println("[weather-client] $message")
    System.err.flush()
}

fun createWeatherClient(): HttpClient {
    // Create an HTTP client with a default request configuration and JSON content negotiation
    val baseUrl = "https://api.openweathermap.org/data/2.5/"
    val client = HttpClient {
        defaultRequest {
            url(baseUrl)
            headers {
                append("Accept", "application/json")
                append("User-Agent", "WeatherApiClient/1.0")
            }
            contentType(ContentType.Application.Json)
        }
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                },
            )
        }
        install(createClientPlugin("RequestLogger") {
            onRequest { request, _ ->
                log("Request: ${request.method.value} ${request.url.buildString()}")
            }
            onResponse { response ->
                log("Response: ${response.status} from ${response.request.url}")
            }
        })
    }
    return client
}