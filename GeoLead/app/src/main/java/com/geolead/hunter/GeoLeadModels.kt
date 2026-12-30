package com.geolead.hunter

data class AuditDetails(
    val https: Boolean = false,
    val reachable: Boolean = false,
    val mobileViewport: Boolean = false,
    val hasTitle: Boolean = false,
    val hasDescription: Boolean = false,
    val hasH1: Boolean = false,
    val cms: String = "Не определена",
    val responseTimeMs: Int = 0,
    val hasAnalytics: Boolean = false,
    val hasForms: Boolean = false
)

data class LeadItem(
    val id: String,
    val name: String,
    val category: String,
    val city: String,
    val address: String,
    val lat: Double,
    val lon: Double,
    val phone: String = "",
    val email: String = "",
    val website: String = "",
    val telegram: String = "",
    val vk: String = "",
    val whatsapp: String = "",
    val openingHours: String = "",
    val siteScore: Int = 0,
    val siteGrade: String = "F",
    val siteStatus: String = "no_site", // no_site | social_only | has_site | dead_site
    val leadPriority: String = "hot",    // hot | normal
    val issues: List<String> = emptyList(),
    val pitch: String = "",
    val sentToTg: Boolean = false,
    val crmStatus: String = "Новый", // Новый | Написали | В работе | Отказ
    val note: String = "",
    val auditDetails: AuditDetails = AuditDetails()
)

data class SearchHistoryEntry(
    val id: String,
    val lat: Double,
    val lon: Double,
    val radiusMeters: Int,
    val nicheKey: String,
    val nicheLabel: String,
    val foundCount: Int,
    val timestamp: String
)

data class CityPreset(
    val name: String,
    val lat: Double,
    val lon: Double
)

data class NicheConfig(
    val key: String,
    val label: String,
    val osmTags: List<String>,
    val searchWords: List<String>
)

data class LogEntry(
    val time: String,
    val message: String,
    val level: String = "info" // info | success | warn | error
)

data class ProxyConfig(
    val host: String = "",
    val port: String = "",
    val username: String = "",
    val password: String = "",
    val useForTelegram: Boolean = false,
    val useForSearch: Boolean = false,
    val useForAudit: Boolean = false
) {
    val isConfigured: Boolean get() = host.isNotBlank() && (port.toIntOrNull() ?: 0) in 1..65535
}

object ChainBlacklist {
    val keywords = listOf(
        "пятёрочка", "пятерочка", "магнит", "дикси", "перекрёсток", "перекресток",
        "вкусвилл", "ашан", "лента", "светофор", "красное&белое", "красное и белое",
        "kfc", "rostic", "вкусно — и точка", "бургер кинг", "burger king", "додо пицца",
        "сбербанк", "втб", "тинькофф", "т-банк", "альфа-банк", "почта россии",
        "ozon", "wildberries", "яндекс маркет", "м.видео", "эльдорадо", "dns",
        "спортмастер", "детский мир", "фикс прайс", "fix price", "рив гош", "лэтуаль"
    )

    fun isChainGiant(name: String): Boolean {
        val low = name.lowercase()
        return keywords.any { low.contains(it) }
    }
}

object AppPresets {
    val cities = listOf(
        CityPreset("Москва", 55.7558, 37.6173),
        CityPreset("Санкт-Петербург", 59.9343, 30.3351),
        CityPreset("Казань", 55.7961, 49.1064),
        CityPreset("Екатеринбург", 56.8389, 60.6057),
        CityPreset("Тула", 54.1931, 37.6173)
    )

    val niches = listOf(
        NicheConfig("dentist", "Стоматологии и клиники", listOf("amenity=dentist", "amenity=clinic", "healthcare=dentist"), listOf("стоматология", "клиника")),
        NicheConfig("beauty", "Салоны красоты и барбершопы", listOf("shop=beauty", "shop=hairdresser", "shop=cosmetics"), listOf("салон красоты", "парикмахерская")),
        NicheConfig("car_repair", "Автосервисы, детейлинг, СТО", listOf("shop=car_repair", "amenity=car_wash", "shop=tyres"), listOf("автосервис", "автомойка")),
        NicheConfig("restaurant", "Рестораны, кафе, кофейни", listOf("amenity=restaurant", "amenity=cafe", "amenity=fast_food"), listOf("ресторан", "кафе")),
        NicheConfig("fitness", "Фитнес-клубы и спортзалы", listOf("leisure=fitness_centre", "leisure=sports_centre"), listOf("фитнес", "спортзал")),
        NicheConfig("lawyer", "Юристы, нотариусы, консалтинг", listOf("office=lawyer", "office=notary", "office=accountant"), listOf("юрист", "адвокат")),
        NicheConfig("realestate", "Недвижимость и строительство", listOf("office=estate_agent", "office=construction_company"), listOf("недвижимость", "застройщик")),
        NicheConfig("furniture", "Мебель, кухни, ремонт, окна", listOf("shop=furniture", "shop=interior_decoration", "shop=kitchen"), listOf("мебель", "окна")),
        NicheConfig("hotel", "Отели, гостиницы, хостелы", listOf("tourism=hotel", "tourism=hostel", "tourism=guest_house"), listOf("отель", "гостиница")),
        NicheConfig("veterinary", "Ветклиники и зоомагазины", listOf("amenity=veterinary", "shop=pet"), listOf("ветклиника", "зоомагазин")),
        NicheConfig("florist", "Цветочные магазины", listOf("shop=florist", "shop=gift"), listOf("цветы", "цветочный")),
        NicheConfig("education", "Автошколы и учебные центры", listOf("amenity=driving_school", "amenity=language_school"), listOf("автошкола", "учебный центр")),
        NicheConfig("medical", "Медцентры, оптика, аптеки", listOf("amenity=pharmacy", "shop=optician", "amenity=clinic"), listOf("оптика", "медцентр")),
        NicheConfig("all_business", "Весь локальный бизнес", listOf("amenity=dentist", "shop=beauty", "shop=car_repair", "office=company", "shop=furniture"), listOf("компания", "сервис"))
    )
}
