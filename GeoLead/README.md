# GeoLead (Android)

Нативное Android-приложение на **Kotlin** и **Jetpack Compose** для поиска B2B-лидов по карте и аудита их сайтов.

## Структура
- `app/src/main/java/com/geolead/hunter/MainActivity.kt` — UI (iOS Liquid Glass, вкладки *Поиск*, *Карта*, *Лиды*, *Опции*, мини-CRM)
- `app/src/main/java/com/geolead/hunter/NativeMapScreen.kt` — интерактивная карта и мультизональное сканирование
- `app/src/main/java/com/geolead/hunter/GeoLeadRepository.kt` — Overpass API, аудит сайтов, экспорт CSV, Telegram Bot API, локальное хранение
- `app/src/main/java/com/geolead/hunter/GeoLeadModels.kt` — модели данных, фильтр сетей

## Сборка
Откройте папку `GeoLead` в **Android Studio** или соберите из терминала:
```bash
gradle assembleDebug
```
Готовый APK появится в `app/build/outputs/apk/debug/app-debug.apk`.
