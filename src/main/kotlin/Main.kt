import server.runMcpServer
import java.io.File
import java.util.Properties

fun log(message: String) {
    System.err.println("[weather-server] $message")
    System.err.flush()
}

fun main() {
    log("Starting weather server...")

    // Main function to run the MCP server
    runMcpServer(apiKey = loadApiKey())

    log("Stdin closed, exiting...")
}

private fun loadApiKey(): String {
    // Priority 1: local.properties file
    val localPropertiesFile = File("local.properties")
    if (localPropertiesFile.exists()) {
        val properties = Properties()
        localPropertiesFile.inputStream().use { properties.load(it) }
        properties.getProperty("OPEN_WEATHER_MAP_API_KEY")?.let { return it }
    }

    // Priority 2: environment variable
    System.getenv("OPEN_WEATHER_MAP_API_KEY")?.let { return it }

    error("API key not found. Set OPEN_WEATHER_MAP_API_KEY in local.properties or environment variable.")
}
