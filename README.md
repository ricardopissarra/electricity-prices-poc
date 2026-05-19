# ⚡ Electricity Prices PoC

A Spring Boot application that fetches next-day electricity prices for Portugal/Spain, processes them, and sends a daily summary report to a Telegram chat.

---

## Overview

This app runs on a schedule, pulling hourly electricity price data from the [OMIE](https://www.omie.es) market operator, then analyzing and formatting the data before pushing a notification via a Telegram bot.

The report includes:
- A visual bar chart of hourly prices
- The longest consecutive "cheap" hour streak (best window to run high-consumption appliances)
- Daily average, max, and min prices in €/kWh

---

## How It Works

```
Scheduler (daily at 15:00)
    └─> ElectricityPricesService
            ├─> Fetches CSV from OMIE (tomorrow's prices)
            ├─> Parses 15-min quarter-hour entries → hourly averages
            └─> TelegramBotService
                    ├─> Finds longest cheap hour streak
                    ├─> Formats price chart (Unicode bar graph)
                    └─> Sends HTML message via Telegram Bot API
```

---

## Project Structure

```
src/main/java/com/rpissarra/electricitypricespoc/
│
├── ElectricityPricesPocApplication.java     # Entry point, enables scheduling
│
├── client/
│   ├── ElectricityPriceClient.java          # Fetches CSV from OMIE
│   └── TelegramApiClient.java               # Sends messages via Telegram Bot API
│
├── configuration/
│   ├── RestClientConfig.java                # Defines RestClient beans
│   └── TelegramBotConfig.java               # Binds bot.apiKey / bot.chatId from config
│
├── model/
│   ├── ElectricityPrice.java                # Record: quarter (1–96) + price (€/MWh)
│   ├── HourGroup.java                       # Record: hour range + avg price helpers
│   └── SendMessageRequest.java             # Telegram sendMessage payload
│
├── scheduling/
│   └── CheckElectricityPricesScheduler.java # @Scheduled trigger (default: 15:00 daily)
│
└── service/impl/
    ├── ElectricityPricesServiceImpl.java    # Fetches, parses, and orchestrates
    ├── ElectricityPriceConverterServiceImpl.java  # MWh → kWh, with/without VAT
    ├── ElectricityPriceGrouperServiceImpl.java    # Finds cheapest consecutive streak
    └── TelegramBotServiceImpl.java          # Formats and sends the Telegram report
```

---

## Configuration

Set the following properties (e.g. in `application.properties` or as environment variables):

```properties
bot.api-key=<your-telegram-bot-token>
bot.chat-id=<your-telegram-chat-id>
```

To get these values:
1. Create a bot via [@BotFather](https://t.me/BotFather) on Telegram → get the API key.
2. Get your chat ID by messaging your bot and calling `getUpdates` on the Telegram API.

---

## Scheduling

The scheduler is configured in `CheckElectricityPricesScheduler.java`.

| Mode | Config |
|---|---|
| Run once on startup (dev/test) | `@Scheduled(initialDelay = 0)` *(current default)* |
| Daily at 15:00 | `@Scheduled(cron = "0 0 15 * * *")` *(commented out)* |

---

## Price Processing

1. **Fetch**: Downloads a semicolon-delimited CSV from OMIE for tomorrow's date (Europe/Lisbon timezone).
2. **Parse**: Reads quarter-hour entries (columns: ..., quarter [1–96], price [€/MWh]).
3. **Aggregate**: Groups quarters into hours and averages the price per hour.
4. **Streak detection**: Scans hours sorted by time, grouping consecutive hours whose price stays within **5 €/MWh** of the running average. The longest such group with the lowest average wins.
5. **Format**: Builds a Unicode bar chart and summary, sent as an HTML Telegram message.

### VAT

A reduced VAT rate of **6%** is applied when displaying kWh prices (Portuguese electricity VAT rate).

---

## Example Telegram Output

```
⚡ Tomorrow - WEDNESDAY, JUNE 4

📊 Hourly Price Chart

▁▁▂▃▄▅▆▇█▇▆▅▄▃▂▁▁▁▂▃▄▅▄▃▂▁
────────────────────────────
01      06    12    18    24

────────────────────
🟢 Longest streak: 🕐01:00 → 07:00 (6 H with avg 0.0412 €/kWh)
────────────────────

Avg: 0.06  |  Max: 0.11  |  Min: 0.03
```

---

## Dependencies

- **Spring Boot** — application framework and scheduling
- **Spring Web** (`RestClient`) — HTTP client for OMIE and Telegram APIs
- **OpenCSV** — CSV parsing
- **Lombok** — `@Slf4j` logging

---

## Getting Started

```bash
# Clone and build
./mvnw clean package

# Run with your bot credentials
SPRING_APPLICATION_JSON='{"bot":{"api-key":"TOKEN","chat-id":"CHAT_ID"}}' \
  java -jar target/electricitypricespoc-*.jar
```
