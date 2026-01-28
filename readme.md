# Weather MCP Server

MCP-сервер для получения данных о погоде через [OpenWeatherMap API](https://openweathermap.org/api).

Работает через stdin/stdout по протоколу [Model Context Protocol](https://modelcontextprotocol.io/).

## Требования

- JDK 21+
- API ключ OpenWeatherMap

## Установка

1. Клонируйте репозиторий
2. Настройте API ключ одним из способов:

   **Способ 1: файл local.properties** (приоритетный)

   Создайте файл `local.properties` в корне проекта:
   ```properties
   OPEN_WEATHER_MAP_API_KEY=ваш_api_ключ
   ```

   **Способ 2: переменная окружения**

   ```bash
   # Linux/macOS
   export OPEN_WEATHER_MAP_API_KEY=ваш_api_ключ

   # Windows (CMD)
   set OPEN_WEATHER_MAP_API_KEY=ваш_api_ключ

   # Windows (PowerShell)
   $env:OPEN_WEATHER_MAP_API_KEY="ваш_api_ключ"
   ```

3. Соберите проект:
   ```bash
   ./gradlew build
   ```

## Запуск

### Как standalone приложение
```bash
./gradlew run
```

### Через JAR-файл
```bash
java -jar build/libs/ExampleWeatherMCP-1.0-SNAPSHOT-all.jar
```

## Интеграция с Claude Code

Добавьте в конфигурацию MCP-серверов:

```json
{
  "mcpServers": {
    "weather": {
      "command": "java",
      "args": ["-jar", "/absolute/path/to/ExampleWeatherMCP-1.0-SNAPSHOT-all.jar"],
      "env": {
        "OPEN_WEATHER_MAP_API_KEY": "ваш_api_ключ"
      }
    }
  }
}
```

## Доступные инструменты

### get_current_weather

Получение текущей погоды для города.

**Параметры:**
| Параметр | Тип | Обязательный | Описание |
|----------|-----|--------------|----------|
| city | string | да | Название города (например, "Moscow" или "London, UK") |
| units | string | нет | Единицы измерения: `metric` (°C), `imperial` (°F), `standard` (K). По умолчанию: `metric` |

**Пример ответа:**
```
Weather in Moscow, RU:
  Temperature: -10.9°C (feels like -16.3°C)
  Conditions: snow
  Humidity: 73%
  Wind: 2.7 m/s
  Pressure: 1008 hPa
```

### get_weather_forecast

Получение прогноза погоды на несколько дней.

**Параметры:**
| Параметр | Тип | Обязательный | Описание |
|----------|-----|--------------|----------|
| city | string | да | Название города |
| days | integer | нет | Количество дней (1-5). По умолчанию: 3 |
| units | string | нет | Единицы измерения. По умолчанию: `metric` |

**Пример ответа:**
```
Weather forecast for Moscow, RU:

2026-01-28:
  Temperature: -10.1°C (feels like -15.2°C)
  Conditions: light snow
  Humidity: 85%

2026-01-29:
  Temperature: -9.7°C (feels like -14.8°C)
  Conditions: light snow
  Humidity: 80%
```

## Структура проекта

```
src/main/kotlin/
├── Main.kt                    # Точка входа
├── clent/
│   ├── Models.kt              # Модели данных OpenWeatherMap API
│   ├── WeatherAPI.kt          # Функции для запросов к API
│   └── WeatherClient.kt       # HTTP-клиент Ktor
└── server/
    ├── McpServer.kt           # Запуск MCP-сервера через stdio
    └── WeatherServer.kt       # Определение MCP-инструментов
```

## Технологии

- **Kotlin** — язык программирования
- **Ktor** — HTTP-клиент
- **MCP Kotlin SDK** — реализация Model Context Protocol
- **Kotlinx Serialization** — сериализация JSON
- **Gradle** — система сборки

## Автор

Ольга Залозная

## Лицензия

Проект создан для образовательных целей.