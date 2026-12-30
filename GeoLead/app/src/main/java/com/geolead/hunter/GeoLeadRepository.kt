package com.geolead.hunter

import android.content.Context
import android.content.SharedPreferences
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.Authenticator
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.PasswordAuthentication
import java.net.Proxy
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object GeoLeadRepository {

    private fun openConn(urlStr: String, proxyConfig: ProxyConfig? = null, useProxy: Boolean = false): HttpURLConnection {
        val url = URL(urlStr)
        if (useProxy && proxyConfig != null && proxyConfig.isConfigured) {
            val portNum = proxyConfig.port.toIntOrNull() ?: 8080
            if (proxyConfig.username.isNotBlank()) {
                Authenticator.setDefault(object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication {
                        return PasswordAuthentication(proxyConfig.username, proxyConfig.password.toCharArray())
                    }
                })
            }
            val proxy = Proxy(Proxy.Type.HTTP, InetSocketAddress(proxyConfig.host.trim(), portNum))
            return url.openConnection(proxy) as HttpURLConnection
        }
        return url.openConnection() as HttpURLConnection
    }

    private fun httpGet(urlStr: String, timeoutMs: Int = 12000, proxyConfig: ProxyConfig? = null, useProxy: Boolean = false): Pair<Int, String> {
        val conn = openConn(urlStr, proxyConfig, useProxy).apply {
            requestMethod = "GET"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "GeoLead/2.3 (Android)")
            setRequestProperty("Accept", "application/json,text/html,*/*")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..399) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() } ?: ""
            code to body
        } finally {
            conn.disconnect()
        }
    }

    private fun httpPostForm(urlStr: String, formBody: String, timeoutMs: Int = 20000, proxyConfig: ProxyConfig? = null, useProxy: Boolean = false): Pair<Int, String> {
        val conn = openConn(urlStr, proxyConfig, useProxy).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("User-Agent", "GeoLead/2.3 (Android)")
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
        }
        return try {
            conn.outputStream.use { it.write(formBody.toByteArray(StandardCharsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..399) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(StandardCharsets.UTF_8)?.use { it.readText() } ?: ""
            code to body
        } finally {
            conn.disconnect()
        }
    }

    suspend fun geocodeCity(city: String): CityPreset? = withContext(Dispatchers.IO) {
        val q = URLEncoder.encode(city.trim(), "UTF-8")
        try {
            val (code, body) = httpGet("https://geocoding-api.open-meteo.com/v1/search?name=$q&count=1&language=ru&format=json")
            if (code == 200) {
                val results = JSONObject(body).optJSONArray("results")
                if (results != null && results.length() > 0) {
                    val item = results.getJSONObject(0)
                    return@withContext CityPreset(
                        name = item.optString("name", city),
                        lat = item.getDouble("latitude"),
                        lon = item.getDouble("longitude")
                    )
                }
            }
        } catch (_: Exception) {
        }
        try {
            val (code, body) = httpGet("https://photon.komoot.io/api/?q=$q&limit=1")
            if (code == 200) {
                val features = JSONObject(body).optJSONArray("features")
                if (features != null && features.length() > 0) {
                    val coords = features.getJSONObject(0).getJSONObject("geometry").getJSONArray("coordinates")
                    return@withContext CityPreset(city, coords.getDouble(1), coords.getDouble(0))
                }
            }
        } catch (_: Exception) {
        }
        null
    }

    suspend fun fetchCompanies(
        niche: NicheConfig,
        city: String,
        lat: Double,
        lon: Double,
        radiusMeters: Int,
        limit: Int,
        keyword: String,
        proxyConfig: ProxyConfig? = null
    ): List<LeadItem> = withContext(Dispatchers.IO) {
        val tagBlocks = niche.osmTags.joinToString("\n") { tag ->
            val parts = tag.split("=")
            val k = parts[0]
            val v = parts[1]
            """
            node["$k"="$v"](around:$radiusMeters,$lat,$lon);
            way["$k"="$v"](around:$radiusMeters,$lat,$lon);
            """.trimIndent()
        }
        val ql = """
            [out:json][timeout:25];
            (
              $tagBlocks
            );
            out center $limit;
        """.trimIndent()

        val mirrors = listOf(
            "https://overpass-api.de/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter"
        )

        val leads = mutableListOf<LeadItem>()
        val seenNames = HashSet<String>()
        val kwLower = keyword.trim().lowercase()

        for (mirror in mirrors) {
            try {
                val (code, body) = httpPostForm(
                    mirror,
                    "data=" + URLEncoder.encode(ql, "UTF-8"),
                    25000,
                    proxyConfig,
                    proxyConfig?.useForSearch == true
                )
                if (code == 200 && body.startsWith("{")) {
                    val elements = JSONObject(body).optJSONArray("elements") ?: JSONArray()
                    for (i in 0 until elements.length()) {
                        val el = elements.getJSONObject(i)
                        val tags = el.optJSONObject("tags") ?: continue
                        val name = tags.optString("name").ifBlank { tags.optString("brand") }.trim()
                        if (name.isBlank()) continue
                        if (kwLower.isNotEmpty() && !name.lowercase().contains(kwLower)) continue
                        val key = name.lowercase()
                        if (!seenNames.add(key)) continue

                        val elLat = if (el.has("lat")) el.getDouble("lat")
                        else el.optJSONObject("center")?.optDouble("lat") ?: lat
                        val elLon = if (el.has("lon")) el.getDouble("lon")
                        else el.optJSONObject("center")?.optDouble("lon") ?: lon

                        val street = tags.optString("addr:street")
                        val house = tags.optString("addr:housenumber")
                        val address = listOf(street, house).filter { it.isNotBlank() }.joinToString(", ")
                            .ifBlank { tags.optString("addr:full", "$city (координаты ${"%.4f".format(elLat)}, ${"%.4f".format(elLon)})") }

                        val phone = tags.optString("contact:phone")
                            .ifBlank { tags.optString("phone") }
                            .split(";").firstOrNull()?.trim() ?: ""
                        val email = tags.optString("contact:email").ifBlank { tags.optString("email") }.trim()
                        val rawWeb = tags.optString("contact:website")
                            .ifBlank { tags.optString("website") }
                            .ifBlank { tags.optString("url") }.trim()
                        val tg = tags.optString("contact:telegram").trim()
                        val vk = tags.optString("contact:vk").trim()
                        val wa = tags.optString("contact:whatsapp").trim()
                        val hours = tags.optString("opening_hours").trim()

                        val initial = evaluateInitial(rawWeb, phone, email, tg, vk, wa)
                        leads.add(
                            LeadItem(
                                id = "${el.optString("type", "n")}_${el.optLong("id", i.toLong())}",
                                name = name,
                                category = niche.label,
                                city = city,
                                address = address,
                                lat = elLat,
                                lon = elLon,
                                phone = phone,
                                email = email,
                                website = initial.first,
                                telegram = tg,
                                vk = vk,
                                whatsapp = wa,
                                openingHours = hours,
                                siteScore = initial.second,
                                siteGrade = initial.third,
                                siteStatus = initial.fourth,
                                leadPriority = if (initial.second < 68) "hot" else "normal",
                                issues = initial.fifth,
                                pitch = initial.sixth
                            )
                        )
                        if (leads.size >= limit) break
                    }
                    if (leads.isNotEmpty()) break
                }
            } catch (_: Exception) {
            }
        }
        leads
    }

    private data class InitialEval(
        val first: String,
        val second: Int,
        val third: String,
        val fourth: String,
        val fifth: List<String>,
        val sixth: String
    )

    private fun evaluateInitial(
        rawWeb: String,
        phone: String,
        email: String,
        tg: String,
        vk: String,
        wa: String
    ): InitialEval {
        if (rawWeb.isBlank()) {
            val hasSoc = tg.isNotBlank() || vk.isNotBlank() || wa.isNotBlank()
            return if (hasSoc) {
                InitialEval(
                    "", 25, "D (Только соцсеть)", "social_only",
                    listOf("У компании нет сайта, указана только соцсеть"),
                    "Горячий лид! Есть соцсети, но нет полноценного сайта — предложить лендинг с записью."
                )
            } else {
                InitialEval(
                    "", 0, "F (Нет сайта)", "no_site",
                    listOf("Отсутствует собственный сайт на карте"),
                    "Горячий лид на разработку сайта под ключ + упаковка карточки на картах."
                )
            }
        }

        val normalized = if (rawWeb.startsWith("http", ignoreCase = true)) rawWeb else "https://$rawWeb"
        val isSocialUrl = Regex("(vk\\.com|t\\.me|instagram\\.com|taplink\\.cc|wa\\.me)", RegexOption.IGNORE_CASE).containsMatchIn(normalized)
        if (isSocialUrl) {
            return InitialEval(
                normalized, 30, "D (Соцсеть)", "social_only",
                listOf("Вместо сайта указана ссылка на соцсеть/таплинк"),
                "Горячий лид! Вместо сайта используется соцсеть — предложить сайт с SEO и формами."
            )
        }
        val baseScore = if (phone.isNotBlank() && email.isNotBlank()) 65 else 55
        return InitialEval(
            normalized, baseScore, "C (Проверка...)", "has_site",
            listOf("Ожидает аудита"),
            "Требуется проверка сайта и скорости загрузки."
        )
    }

    suspend fun auditLeadWebsite(lead: LeadItem, timeoutMs: Int = 6000, proxyConfig: ProxyConfig? = null): LeadItem = withContext(Dispatchers.IO) {
        if (lead.website.isBlank() || lead.siteStatus == "no_site" || lead.siteStatus == "social_only") {
            return@withContext lead
        }

        val trustAll = arrayOf<TrustManager>(object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            override fun checkClientTrusted(certs: Array<X509Certificate>, authType: String) {}
            override fun checkServerTrusted(certs: Array<X509Certificate>, authType: String) {}
        })
        try {
            val sc = SSLContext.getInstance("TLS")
            sc.init(null, trustAll, SecureRandom())
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.socketFactory)
            HttpsURLConnection.setDefaultHostnameVerifier { _, _ -> true }
        } catch (_: Exception) {
        }

        fun tryFetch(targetUrl: String): Triple<Boolean, String, Pair<String, Int>> {
            val t0 = System.currentTimeMillis()
            return try {
                val conn = openConn(targetUrl, proxyConfig, proxyConfig?.useForAudit == true).apply {
                    requestMethod = "GET"
                    connectTimeout = timeoutMs
                    readTimeout = timeoutMs
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124.0")
                    setRequestProperty("Accept", "text/html,application/xhtml+xml,*/*")
                    setRequestProperty("Accept-Language", "ru-RU,ru;q=0.9")
                }
                val code = conn.responseCode
                val finalU = conn.url.toString()
                val ok = code in 200..499
                val body = if (ok) {
                    conn.inputStream.bufferedReader(StandardCharsets.UTF_8).use {
                        val buf = CharArray(180_000)
                        val read = it.read(buf)
                        if (read > 0) String(buf, 0, read) else ""
                    }
                } else ""
                conn.disconnect()
                Triple(ok && body.length > 80, finalU, body to (System.currentTimeMillis() - t0).toInt().coerceAtLeast(1))
            } catch (_: Exception) {
                Triple(false, targetUrl, "" to (System.currentTimeMillis() - t0).toInt().coerceAtLeast(1))
            }
        }

        val httpsCandidate = lead.website.replace(Regex("^http://", RegexOption.IGNORE_CASE), "https://")
        val httpCandidate = lead.website.replace(Regex("^https://", RegexOption.IGNORE_CASE), "http://")

        var res = tryFetch(httpsCandidate)
        if (!res.first) {
            res = tryFetch(httpCandidate)
        }

        val reachable = res.first
        val finalUrl = res.second
        val html = res.third.first
        val elapsedMs = res.third.second

        if (!reachable) {
            return@withContext lead.copy(
                siteStatus = "dead_site",
                siteScore = 10,
                siteGrade = "F (Не работает)",
                leadPriority = "hot",
                issues = listOf("Сайт не отвечает или домен не оплачен (ошибка соединения / пустая страница)"),
                pitch = "Горячий лид! Сайт в карточке не открывается — предложить срочное восстановление или новый сайт.",
                auditDetails = AuditDetails(reachable = false, cms = "Offline", responseTimeMs = elapsedMs)
            )
        }

        // Detect hosting parking/stub pages or redirects to social/aggregators
        val htmlLower = html.lowercase()
        val isParkingStub = listOf(
            "домен припаркован", "срок регистрации домена истёк", "срок регистрации домена истек",
            "domain is parked", "this domain is for sale", "купить этот домен", "site is under construction",
            "аккаунт заблокирован", "hosting-russia", "timeweb.ru/parking"
        ).any { htmlLower.contains(it) }
        if (isParkingStub) {
            return@withContext lead.copy(
                siteStatus = "dead_site",
                siteScore = 12,
                siteGrade = "F (Заглушка)",
                leadPriority = "hot",
                issues = listOf("На домене стоит заглушка хостинга / домен не продлён"),
                pitch = "Горячий лид! На сайте заглушка хостинга — предложить быстрый запуск рабочего сайта.",
                auditDetails = AuditDetails(reachable = true, cms = "Заглушка хостинга", responseTimeMs = elapsedMs)
            )
        }

        val redirectedToSocial = Regex("(vk\\.com|t\\.me|taplink\\.cc|2gis\\.ru|yandex\\.ru/maps)", RegexOption.IGNORE_CASE).containsMatchIn(finalUrl)
        if (redirectedToSocial) {
            return@withContext lead.copy(
                siteStatus = "social_only",
                siteScore = 28,
                siteGrade = "D (Редирект)",
                leadPriority = "hot",
                issues = listOf("Сайт перенаправляет на соцсеть или карту ($finalUrl)"),
                pitch = "Горячий лид! Вместо сайта редирект на соцсеть/карты — предложить полноценный лендинг.",
                auditDetails = AuditDetails(reachable = true, https = finalUrl.startsWith("https"), cms = "Редирект", responseTimeMs = elapsedMs)
            )
        }

        val isHttps = finalUrl.startsWith("https://", ignoreCase = true)
        val hasViewport = Regex("name=[\"']viewport[\"']", RegexOption.IGNORE_CASE).containsMatchIn(html)
        val titleMatch = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)).find(html)
        val titleText = titleMatch?.groupValues?.getOrNull(1)?.replace(Regex("\\s+"), " ")?.trim() ?: ""
        val hasTitle = titleText.length >= 4
        val hasDesc = Regex("name=[\"']description[\"'][^>]*content=[\"'][^\"']{8,}", RegexOption.IGNORE_CASE).containsMatchIn(html) ||
            Regex("content=[\"'][^\"']{8,}[\"'][^>]*name=[\"']description[\"']", RegexOption.IGNORE_CASE).containsMatchIn(html)
        val hasH1 = Regex("<h1[\\s>]", RegexOption.IGNORE_CASE).containsMatchIn(html)
        val hasOg = Regex("property=[\"']og:title[\"']", RegexOption.IGNORE_CASE).containsMatchIn(html)
        val hasAnalytics = Regex("(mc\\.yandex\\.ru|metrika|googletagmanager|gtag\\(|google-analytics|vk\\.com/rtrg)", RegexOption.IGNORE_CASE).containsMatchIn(html)
        val hasForms = Regex("(<form|tel:|type=[\"']tel[\"']|t\\.me/|wa\\.me/)", RegexOption.IGNORE_CASE).containsMatchIn(html)

        // Extract email & phone from HTML if missing on map
        var enrichedEmail = lead.email
        if (enrichedEmail.isBlank()) {
            val mailMatch = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}").find(html)
            val candidate = mailMatch?.value ?: ""
            if (candidate.isNotBlank() && !candidate.endsWith(".png") && !candidate.endsWith(".jpg") && !candidate.contains("example.")) {
                enrichedEmail = candidate
            }
        }
        var enrichedPhone = lead.phone
        if (enrichedPhone.isBlank()) {
            val telMatch = Regex("href=[\"']tel:([^\"']+)[\"']", RegexOption.IGNORE_CASE).find(html)
            if (telMatch != null) enrichedPhone = telMatch.groupValues[1].trim()
        }
        var enrichedTg = lead.telegram
        if (enrichedTg.isBlank()) {
            val tgMatch = Regex("https?://(?:t\\.me|telegram\\.me)/([a-zA-Z0-9_]{4,})", RegexOption.IGNORE_CASE).find(html)
            if (tgMatch != null) enrichedTg = tgMatch.value
        }
        var enrichedWa = lead.whatsapp
        if (enrichedWa.isBlank()) {
            val waMatch = Regex("https?://(?:wa\\.me|api\\.whatsapp\\.com/send[^\"'\\s>]*)", RegexOption.IGNORE_CASE).find(html)
            if (waMatch != null) enrichedWa = waMatch.value
        }
        var enrichedVk = lead.vk
        if (enrichedVk.isBlank()) {
            val vkMatch = Regex("https?://vk\\.com/([a-zA-Z0-9_.]{3,})", RegexOption.IGNORE_CASE).find(html)
            if (vkMatch != null) enrichedVk = vkMatch.value
        }

        val cms = when {
            html.contains("tilda", ignoreCase = true) || html.contains("tildacdn", ignoreCase = true) -> "Tilda"
            html.contains("wp-content", ignoreCase = true) || html.contains("wp-includes", ignoreCase = true) -> "WordPress"
            html.contains("bitrix", ignoreCase = true) -> "1С-Битрикс"
            html.contains("opencart", ignoreCase = true) || html.contains("catalog/view/theme", ignoreCase = true) -> "OpenCart"
            html.contains("cdn.shopify.com", ignoreCase = true) -> "Shopify"
            html.contains("webflow", ignoreCase = true) -> "Webflow"
            html.contains("_next/static", ignoreCase = true) -> "Next.js"
            html.contains("readymag", ignoreCase = true) -> "Readymag"
            html.contains("flexbe", ignoreCase = true) -> "Flexbe"
            html.contains("wixstatic", ignoreCase = true) -> "Wix"
            html.contains("joomla", ignoreCase = true) -> "Joomla"
            else -> "Custom / HTML"
        }

        var score = 18
        val issues = mutableListOf<String>()
        if (isHttps) score += 18 else issues.add("Нет рабочего HTTPS (SSL)")
        if (hasViewport) score += 16 else issues.add("Нет мобильной адаптации (viewport)")
        if (hasTitle) score += 10 else issues.add("Отсутствует или пустой <title>")
        if (hasDesc) score += 10 else issues.add("Нет meta description для SEO")
        if (hasH1) score += 6 else issues.add("Нет заголовка H1")
        if (hasOg) score += 4
        if (hasAnalytics) score += 9 else issues.add("Не найдены счётчики (Метрика / GA)")
        if (hasForms) score += 9 else issues.add("Нет форм заявки и кликабельного tel:")
        if (elapsedMs > 2800) {
            score = (score - 12).coerceAtLeast(15)
            issues.add("Медленная загрузка (${elapsedMs} мс)")
        } else if (elapsedMs > 1500) {
            score = (score - 5).coerceAtLeast(15)
        }
        score = score.coerceIn(10, 100)

        val grade = when {
            score >= 85 -> "A (Отличный)"
            score >= 70 -> "B (Хороший)"
            score >= 50 -> "C (Средний)"
            else -> "D (Слабый)"
        }
        val pitch = when {
            score < 50 -> "Горячий лид на редизайн! Сайт $score/100: ${issues.take(2).joinToString(", ")}."
            score < 70 -> "Лид на доработку ($score/100, $cms): ${issues.take(2).joinToString("; ")}."
            else -> "Хороший сайт ($score/100, $cms, ${elapsedMs} мс). ${if (issues.isNotEmpty()) "Можно доработать: ${issues[0]}." else "Предложить рекламу и SEO."}"
        }

        lead.copy(
            email = enrichedEmail,
            phone = enrichedPhone,
            telegram = enrichedTg,
            whatsapp = enrichedWa,
            vk = enrichedVk,
            siteScore = score,
            siteGrade = grade,
            siteStatus = "has_site",
            leadPriority = if (score < 68) "hot" else "normal",
            issues = if (issues.isEmpty()) listOf("Технических ошибок не обнаружено") else issues,
            pitch = pitch,
            auditDetails = AuditDetails(
                https = isHttps,
                reachable = true,
                mobileViewport = hasViewport,
                hasTitle = hasTitle,
                hasDescription = hasDesc,
                hasH1 = hasH1,
                cms = cms,
                responseTimeMs = elapsedMs,
                hasAnalytics = hasAnalytics,
                hasForms = hasForms
            )
        )
    }

    suspend fun sendTelegramMessage(token: String, chatId: String, htmlText: String, proxyConfig: ProxyConfig? = null): Boolean = withContext(Dispatchers.IO) {
        if (token.isBlank() || chatId.isBlank()) return@withContext false
        try {
            val payload = "chat_id=${URLEncoder.encode(chatId, "UTF-8")}&parse_mode=HTML&disable_web_page_preview=true&text=${URLEncoder.encode(htmlText, "UTF-8")}"
            val (code, body) = httpPostForm(
                "https://api.telegram.org/bot$token/sendMessage",
                payload,
                15000,
                proxyConfig,
                proxyConfig?.useForTelegram == true
            )
            code == 200 && JSONObject(body).optBoolean("ok", false)
        } catch (_: Exception) {
            false
        }
    }

    fun formatLeadTg(lead: LeadItem): String {
        val badge = if (lead.siteStatus == "no_site" || lead.siteStatus == "social_only") "🔥 ГОРЯЧИЙ ЛИД" else "📊 Аудит: ${lead.siteScore}/100"
        return buildString {
            appendLine("<b>$badge — ${lead.name}</b>")
            appendLine("📍 ${lead.city}, ${lead.address}")
            if (lead.phone.isNotBlank()) appendLine("📞 ${lead.phone}")
            if (lead.website.isNotBlank()) appendLine("🌐 ${lead.website}") else appendLine("❌ Сайта нет")
            appendLine("💡 <i>${lead.pitch}</i>")
        }
    }

    fun saveCsvToDownloads(context: Context, city: String, leads: List<LeadItem>): String? {
        return try {
            val headers = listOf("Название", "Категория", "Город", "Адрес", "Телефон", "Email", "Сайт", "Оценка", "Грейд", "Проблемы", "Оффер")
            val sb = StringBuilder("\uFEFF")
            sb.appendLine(headers.joinToString(";") { "\"$it\"" })
            for (l in leads) {
                val cols = listOf(
                    l.name, l.category, l.city, l.address, l.phone, l.email,
                    l.website.ifBlank { "Нет сайта" }, l.siteScore.toString(), l.siteGrade,
                    l.issues.joinToString("; "), l.pitch
                )
                sb.appendLine(cols.joinToString(";") { "\"${it.replace("\"", "\"\"")}\"" })
            }
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val file = File(dir, "geoleads_${city}.csv")
            FileOutputStream(file).use { it.write(sb.toString().toByteArray(StandardCharsets.UTF_8)) }
            file.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun saveLeads(prefs: SharedPreferences, leads: List<LeadItem>) {
        try {
            val arr = JSONArray()
            for (l in leads) {
                val d = l.auditDetails
                val dObj = JSONObject()
                    .put("https", d.https)
                    .put("reachable", d.reachable)
                    .put("mobileViewport", d.mobileViewport)
                    .put("hasTitle", d.hasTitle)
                    .put("hasDescription", d.hasDescription)
                    .put("hasH1", d.hasH1)
                    .put("cms", d.cms)
                    .put("responseTimeMs", d.responseTimeMs)
                    .put("hasAnalytics", d.hasAnalytics)
                    .put("hasForms", d.hasForms)
                val obj = JSONObject()
                    .put("id", l.id)
                    .put("name", l.name)
                    .put("category", l.category)
                    .put("city", l.city)
                    .put("address", l.address)
                    .put("lat", l.lat)
                    .put("lon", l.lon)
                    .put("phone", l.phone)
                    .put("email", l.email)
                    .put("website", l.website)
                    .put("telegram", l.telegram)
                    .put("vk", l.vk)
                    .put("whatsapp", l.whatsapp)
                    .put("openingHours", l.openingHours)
                    .put("siteScore", l.siteScore)
                    .put("siteGrade", l.siteGrade)
                    .put("siteStatus", l.siteStatus)
                    .put("leadPriority", l.leadPriority)
                    .put("issues", JSONArray(l.issues))
                    .put("pitch", l.pitch)
                    .put("sentToTg", l.sentToTg)
                    .put("crmStatus", l.crmStatus)
                    .put("note", l.note)
                    .put("auditDetails", dObj)
                arr.put(obj)
            }
            prefs.edit().putString("saved_leads_json", arr.toString()).apply()
        } catch (_: Exception) {
        }
    }

    fun loadLeads(prefs: SharedPreferences): List<LeadItem> {
        val raw = prefs.getString("saved_leads_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<LeadItem>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val dObj = o.optJSONObject("auditDetails") ?: JSONObject()
                val issArr = o.optJSONArray("issues") ?: JSONArray()
                val issues = (0 until issArr.length()).map { issArr.getString(it) }
                list.add(
                    LeadItem(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        category = o.optString("category"),
                        city = o.optString("city"),
                        address = o.optString("address"),
                        lat = o.optDouble("lat"),
                        lon = o.optDouble("lon"),
                        phone = o.optString("phone"),
                        email = o.optString("email"),
                        website = o.optString("website"),
                        telegram = o.optString("telegram"),
                        vk = o.optString("vk"),
                        whatsapp = o.optString("whatsapp"),
                        openingHours = o.optString("openingHours"),
                        siteScore = o.optInt("siteScore"),
                        siteGrade = o.optString("siteGrade"),
                        siteStatus = o.optString("siteStatus"),
                        leadPriority = o.optString("leadPriority"),
                        issues = issues,
                        pitch = o.optString("pitch"),
                        sentToTg = o.optBoolean("sentToTg"),
                        crmStatus = o.optString("crmStatus", "Новый"),
                        note = o.optString("note", ""),
                        auditDetails = AuditDetails(
                            https = dObj.optBoolean("https"),
                            reachable = dObj.optBoolean("reachable"),
                            mobileViewport = dObj.optBoolean("mobileViewport"),
                            hasTitle = dObj.optBoolean("hasTitle"),
                            hasDescription = dObj.optBoolean("hasDescription"),
                            hasH1 = dObj.optBoolean("hasH1"),
                            cms = dObj.optString("cms", "Не определена"),
                            responseTimeMs = dObj.optInt("responseTimeMs"),
                            hasAnalytics = dObj.optBoolean("hasAnalytics"),
                            hasForms = dObj.optBoolean("hasForms")
                        )
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun buildClientPitchMessage(lead: LeadItem): String {
        val problem = when (lead.siteStatus) {
            "no_site" -> "у компании пока нет собственного сайта (только точка на карте)"
            "social_only" -> "сейчас вместо полноценного сайта используется ссылка на соцсеть"
            "dead_site" -> "сайт из карточки на карте сейчас не открывается"
            else -> lead.issues.take(2).joinToString(", ").ifBlank { "есть точки роста по конверсии и SEO" }
        }
        return "Здравствуйте! Нашли «${lead.name}» на карте (${lead.address}). Заметили, что $problem. Можем помочь исправить это и настроить поток заявок. Удобно обсудить?"
    }

    fun formatSummaryDigestTg(leads: List<LeadItem>): String {
        val total = leads.size
        val hot = leads.count { it.leadPriority == "hot" }
        val withSite = leads.filter { it.siteStatus == "has_site" }
        val avgScore = if (withSite.isNotEmpty()) withSite.sumOf { it.siteScore } / withSite.size else 0
        val topWeak = leads.filter { it.leadPriority == "hot" }.take(3)
        return buildString {
            appendLine("📊 <b>Итоги поиска GeoLead</b>")
            appendLine("Всего найдено: <b>$total</b> · Горячих: <b>$hot</b>")
            if (withSite.isNotEmpty()) appendLine("Средняя оценка сайтов: <b>$avgScore/100</b>")
            if (topWeak.isNotEmpty()) {
                appendLine()
                appendLine("🔥 <b>Топ-3 приоритетных лида:</b>")
                topWeak.forEachIndexed { idx, l ->
                    appendLine("${idx + 1}. <b>${l.name}</b> — ${l.siteScore}/100 ${if (l.phone.isNotBlank()) "(${l.phone})" else ""}")
                }
            }
        }
    }

    fun saveBlacklist(prefs: SharedPreferences, ids: Set<String>) {
        prefs.edit().putStringSet("blacklist_ids", ids).apply()
    }

    fun loadBlacklist(prefs: SharedPreferences): Set<String> {
        return prefs.getStringSet("blacklist_ids", emptySet()) ?: emptySet()
    }

    fun saveSearchHistory(prefs: SharedPreferences, history: List<SearchHistoryEntry>) {
        try {
            val arr = JSONArray()
            history.take(10).forEach { h ->
                arr.put(
                    JSONObject()
                        .put("id", h.id)
                        .put("lat", h.lat)
                        .put("lon", h.lon)
                        .put("radiusMeters", h.radiusMeters)
                        .put("nicheKey", h.nicheKey)
                        .put("nicheLabel", h.nicheLabel)
                        .put("foundCount", h.foundCount)
                        .put("timestamp", h.timestamp)
                )
            }
            prefs.edit().putString("search_history_json", arr.toString()).apply()
        } catch (_: Exception) {
        }
    }

    fun loadSearchHistory(prefs: SharedPreferences): List<SearchHistoryEntry> {
        val raw = prefs.getString("search_history_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SearchHistoryEntry(
                    id = o.optString("id"),
                    lat = o.optDouble("lat"),
                    lon = o.optDouble("lon"),
                    radiusMeters = o.optInt("radiusMeters", 3000),
                    nicheKey = o.optString("nicheKey", "dentist"),
                    nicheLabel = o.optString("nicheLabel", "Стоматологии и клиники"),
                    foundCount = o.optInt("foundCount", 0),
                    timestamp = o.optString("timestamp", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
