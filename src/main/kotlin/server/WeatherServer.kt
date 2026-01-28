package server

import clent.createWeatherClient
import clent.getCurrentWeather
import clent.getWeatherForecast
import io.modelcontextprotocol.kotlin.sdk.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.Implementation
import io.modelcontextprotocol.kotlin.sdk.ServerCapabilities
import io.modelcontextprotocol.kotlin.sdk.TextContent
import io.modelcontextprotocol.kotlin.sdk.Tool
import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

fun createWeatherServer(apiKey: String): Server {

    // Create an HTTP client
    val httpClient = createWeatherClient()
    // Create the MCP Server instance with a basic implementation
    val server = Server(
        Implementation(
            name = "weather", // Tool name is "weather"
            version = "1.0.0" // Version of the implementation
        ),
        ServerOptions(
            capabilities = ServerCapabilities(tools = ServerCapabilities.Tools(listChanged = true))
        )
    )

    server.addTool(
        name = "get_current_weather",
        description = """
            Get current weather conditions for a city
        """.trimIndent(),
        inputSchema = Tool.Input(
            properties = buildJsonObject {
                putJsonObject("city") {
                    put("type", "string")
                    put("description", "City name (e.g., 'London' or 'London,UK')")
                }
                putJsonObject("units") {
                    put("type", "string")
                    put("description", "Temperature units: 'metric' (Celsius), 'imperial' (Fahrenheit), or 'standard' (Kelvin)")
                    put("default", "metric")
                }
            },
            required = listOf("city"),
        ),
    ) { request ->
        val city = request.arguments["city"]?.jsonPrimitive?.content ?:
        return@addTool CallToolResult(
            content = listOf(TextContent("The 'city' and 'units' parameters are required."))
        )
        val units = request.arguments["units"]?.jsonPrimitive?.content ?: "metric"

        val currentWeather = httpClient.getCurrentWeather(apiKey, city, units)
        CallToolResult(content = currentWeather.map { TextContent(it) })
    }

    server.addTool(
        name = "get_weather_forecast",
        description = """
            Get a multi-day weather forecast for a city
        """.trimIndent(),
        inputSchema = Tool.Input(
            properties = buildJsonObject {
                putJsonObject("city") {
                    put("type", "string")
                    put("description", "City name (e.g., 'London' or 'London,UK')")
                }
                putJsonObject("days") {
                    put("type", "integer")
                    put("description", "Number of days for forecast (1-5)")
                    put("default", 3)
                }
                putJsonObject("units") {
                    put("type", "string")
                    put("description", "Temperature units: 'metric' (Celsius), 'imperial' (Fahrenheit), or 'standard' (Kelvin)")
                    put("default", "metric")
                }
            },
            required = listOf("city"),
        ),
    ) { request ->
        val city = request.arguments["city"]?.jsonPrimitive?.content ?:
            return@addTool CallToolResult(
                content = listOf(TextContent("The 'city' and 'units' parameters are required."))
            )
        val days = request.arguments["days"]?.jsonPrimitive?.intOrNull ?: 3
        val units = request.arguments["units"]?.jsonPrimitive?.content ?: "metric"

        val forecast = httpClient.getWeatherForecast(apiKey, city, days, units)
        CallToolResult(content = forecast.map { TextContent(it) })
    }

    return server
}
