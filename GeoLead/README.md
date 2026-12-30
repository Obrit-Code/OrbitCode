
# OrbitCode — Portfolio

Personal portfolio & showcase of my software projects: native Android apps (**Kotlin**, **Jetpack Compose**), custom UI systems, and automation tools.

---

## Featured Project

### [GeoLead](./GeoLead) — B2B Lead Hunter & Site Auditor (Android)

[![Download GeoLead APK](https://img.shields.io/badge/Download-GeoLead_APK_(v2.1)-FA243C?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Obrit-Code/OrbitCode/releases/latest)
[![Source Code](https://img.shields.io/badge/Source-GeoLead-18181B?style=for-the-badge&logo=kotlin&logoColor=white)](./GeoLead)

Нативное Android-приложение для поиска локальных компаний по карте, автоматического технического аудита их сайтов и быстрого старта продаж. Интерфейс выполнен в стиле **iOS 26 Liquid Glass** с эффектами преломления и размытия.

#### Скриншоты
| Поиск | Карта | Лиды | Опции |
| :---: | :---: | :---: | :---: |
| <img width="1080" height="2354" alt="Screenshot_2026_12_31_01_47_48_82_0a436d2d89d9565bf196685e451a2ffb" src="https://github.com/user-attachments/assets/508335d6-1ff0-4863-b486-e89321a2a7c7" />
| <img width="1080" height="2354" alt="Screenshot_2026_12_31_01_47_55_09_0a436d2d89d9565bf196685e451a2ffb" src="https://github.com/user-attachments/assets/58358e24-df61-4c28-b9e8-aeddd241853d" />
 | <img width="1080" height="2354" alt="Screenshot_2026_12_31_01_47_56_91_0a436d2d89d9565bf196685e451a2ffb" src="https://github.com/user-attachments/assets/8558b886-7183-4c94-9338-3d5f9b2cca43" />
 | <img width="1080" height="2354" alt="Screenshot_2026_12_31_01_48_02_66_0a436d2d89d9565bf196685e451a2ffb" src="https://github.com/user-attachments/assets/9e34c51e-84ed-4414-8519-c37a7fc475f5" />
 |

#### Основные возможности
- **Поиск по карте и мультизональность:** выбор точки и радиуса на интерактивной карте (до 150 км) и сканирование до 3 дополнительных зон за один запуск через **Overpass API (OpenStreetMap)**.
- **Автоматический аудит сайтов:** проверка доступности, HTTPS/SSL, скорости отклика, мобильной адаптации, базового SEO, систем аналитики и определение CMS. Выявление парковочных заглушек хостинга и редиректов на соцсети (`vk.com`, `t.me`).
- **Мини-CRM в карточке лида:** статусы (`Новый`, `Написали`, `В работе`, `Отказ`), текстовые заметки, свайп влево для удаления, чёрный список и фильтр крупных сетей.
- **Быстрый старт переписки:** генерация персонального КП и мгновенный переход в **WhatsApp** или **Telegram** с готовым текстом.
- **Telegram-бот и прокси:** потоковая отправка горячих лидов, итоговый дайджест после прогона и раздельная настройка прокси для поиска, аудита и Telegram.
- **История и экспорт:** журнал последних 10 поисков с быстрым восстановлением параметров и экспорт базы в CSV.

#### Стек
`Kotlin` · `Jetpack Compose` · `Material 3` · `iOS Liquid Glass (backdrop)` · `Overpass API` · `OpenStreetMap` · `Telegram Bot API`
