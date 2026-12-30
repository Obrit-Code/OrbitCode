package com.geolead.hunter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color.Black,
                    surface = Color(0xFF111114),
                    primary = Color(0xFFFA243C)
                )
            ) {
                GeoLeadNativeApp()
            }
        }
    }

    @Composable
    private fun GeoLeadNativeApp() {
        val scope = rememberCoroutineScope()
        val backdrop = rememberLayerBackdrop()

        var selectedTab by remember { mutableIntStateOf(0) } // 0 = Поиск, 1 = Карта, 2 = Лиды
        var showSettingsSheet by remember { mutableStateOf(false) }
        var showNichePicker by remember { mutableStateOf(false) }
        var showLogSheet by remember { mutableStateOf(false) }
        var showHistorySheet by remember { mutableStateOf(false) }

        // Form State
        var cityInput by remember { mutableStateOf("Москва") }
        var currentLat by remember { mutableDoubleStateOf(55.7558) }
        var currentLon by remember { mutableDoubleStateOf(37.6173) }
        var extraZones by remember { mutableStateOf<List<Pair<Double, Double>>>(emptyList()) }
        var selectedNiche by remember { mutableStateOf(AppPresets.niches.first()) }
        var radiusMeters by remember { mutableIntStateOf(3000) }
        var limitCount by remember { mutableIntStateOf(40) }
        var keywordFilter by remember { mutableStateOf("") }
        var autoAudit by remember { mutableStateOf(true) }
        var streamTg by remember { mutableStateOf(true) }

        val prefs = remember { getSharedPreferences("geolead_prefs", Context.MODE_PRIVATE) }
        var hideChains by remember { mutableStateOf(prefs.getBoolean("hide_chains", true)) }

        // Telegram Config (stored per user in SharedPreferences, no hardcoded personal data!)
        var botToken by remember { mutableStateOf(prefs.getString("bot_token", "") ?: "") }
        var adminChatId by remember { mutableStateOf(prefs.getString("admin_chat_id", "") ?: "") }
        var proxyConfig by remember {
            mutableStateOf(
                ProxyConfig(
                    host = prefs.getString("proxy_host", "") ?: "",
                    port = prefs.getString("proxy_port", "") ?: "",
                    username = prefs.getString("proxy_user", "") ?: "",
                    password = prefs.getString("proxy_pass", "") ?: "",
                    useForTelegram = prefs.getBoolean("proxy_tg", false),
                    useForSearch = prefs.getBoolean("proxy_search", false),
                    useForAudit = prefs.getBoolean("proxy_audit", false)
                )
            )
        }
        var showProxyDialog by remember { mutableStateOf(false) }

        // Runtime State (persists leads, blacklist, history across restarts!)
        var leads by remember { mutableStateOf(GeoLeadRepository.loadLeads(prefs)) }
        LaunchedEffect(leads) {
            GeoLeadRepository.saveLeads(prefs, leads)
        }
        var blacklistIds by remember { mutableStateOf(GeoLeadRepository.loadBlacklist(prefs)) }
        LaunchedEffect(blacklistIds) {
            GeoLeadRepository.saveBlacklist(prefs, blacklistIds)
        }
        var searchHistory by remember { mutableStateOf(GeoLeadRepository.loadSearchHistory(prefs)) }
        LaunchedEffect(searchHistory) {
            GeoLeadRepository.saveSearchHistory(prefs, searchHistory)
        }
        var isParsing by remember { mutableStateOf(false) }
        var progressLabel by remember { mutableStateOf("") }
        var progressPercent by remember { mutableIntStateOf(0) }
        var sentTgCount by remember { mutableIntStateOf(0) }
        var logs by remember { mutableStateOf<List<LogEntry>>(emptyList()) }
        var parsingJob by remember { mutableStateOf<Job?>(null) }

        // App Settings State
        var auditTimeoutSec by remember { mutableIntStateOf(6) }
        var onlyWithPhone by remember { mutableStateOf(false) }
        var sortMode by remember { mutableStateOf("default") } // default | hot | score

        // Leads Filter State
        var activeFilter by remember { mutableStateOf("all") }
        var leadSearchQuery by remember { mutableStateOf("") }
        var highlightedLeadId by remember { mutableStateOf<String?>(null) }

        // Map WebView Ref
        var mapWebView by remember { mutableStateOf<WebView?>(null) }

        fun addLog(msg: String, level: String = "info") {
            val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            logs = (logs + LogEntry(time, msg, level)).takeLast(80)
        }

        fun syncMap() {
            val arr = JSONArray()
            leads.forEach { l ->
                arr.put(
                    JSONObject()
                        .put("name", l.name)
                        .put("lat", l.lat)
                        .put("lon", l.lon)
                        .put("hot", l.leadPriority == "hot")
                        .put("score", l.siteScore)
                )
            }
            val js = "if(window.updateNativeMap) window.updateNativeMap($currentLat, $currentLon, $radiusMeters, ${JSONObject.quote(arr.toString())});"
            mapWebView?.evaluateJavascript(js, null)
        }

        fun startParsingRun() {
            if (isParsing) return
            parsingJob = scope.launch {
                isParsing = true
                progressPercent = 10
                val zones = listOf(currentLat to currentLon) + extraZones
                progressLabel = if (zones.size > 1) "Запрос по ${zones.size} зонам (Overpass API)..." else "Запрос компаний с карты (Overpass API)..."
                addLog("Старт парсинга (${zones.size} зон): ${"%.3f".format(currentLat)}, ${"%.3f".format(currentLon)} · ${selectedNiche.label}", "info")

                val allFound = LinkedHashMap<String, LeadItem>()
                zones.forEachIndexed { zIdx, (zLat, zLon) ->
                    if (!isParsing) return@forEachIndexed
                    if (zones.size > 1) {
                        progressLabel = "Зона ${zIdx + 1}/${zones.size} (Overpass API)..."
                    }
                    val zoneFound = GeoLeadRepository.fetchCompanies(
                        niche = selectedNiche,
                        city = cityInput,
                        lat = zLat,
                        lon = zLon,
                        radiusMeters = radiusMeters,
                        limit = limitCount,
                        keyword = keywordFilter,
                        proxyConfig = proxyConfig
                    )
                    zoneFound.forEach { item ->
                        if (item.id in blacklistIds) return@forEach
                        if (hideChains && ChainBlacklist.isChainGiant(item.name)) return@forEach
                        if (!allFound.containsKey(item.id) && allFound.size < limitCount) {
                            allFound[item.id] = item
                        }
                    }
                }
                val found = allFound.values.toList()

                val historyEntry = SearchHistoryEntry(
                    id = "${System.currentTimeMillis()}",
                    lat = currentLat,
                    lon = currentLon,
                    radiusMeters = radiusMeters,
                    nicheKey = selectedNiche.key,
                    nicheLabel = selectedNiche.label,
                    foundCount = found.size,
                    timestamp = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date())
                )
                searchHistory = (listOf(historyEntry) + searchHistory).take(10)

                if (found.isEmpty()) {
                    addLog("Компании не найдены (или скрыты фильтром/ЧС). Попробуйте увеличить радиус.", "warn")
                    isParsing = false
                    progressPercent = 0
                    return@launch
                }

                addLog("Найдено ${found.size} компаний. Обработка...", "success")
                leads = found
                syncMap()

                val updated = found.toMutableList()
                for (idx in updated.indices) {
                    if (!isParsing) break
                    var item = updated[idx]
                    progressPercent = 20 + ((idx + 1) * 80 / updated.size)
                    progressLabel = "Аудит ${idx + 1}/${updated.size}: ${item.name}"

                    if (autoAudit && item.website.isNotBlank() && item.siteStatus == "has_site") {
                        item = GeoLeadRepository.auditLeadWebsite(item, auditTimeoutSec * 1000, proxyConfig)
                        addLog("[AUDIT] ${item.name} — ${item.siteScore}/100 (${item.auditDetails.cms})", if (item.siteScore < 68) "warn" else "info")
                    }

                    if (streamTg && item.leadPriority == "hot") {
                        val ok = GeoLeadRepository.sendTelegramMessage(botToken, adminChatId, GeoLeadRepository.formatLeadTg(item), proxyConfig)
                        if (ok) {
                            item = item.copy(sentToTg = true)
                            sentTgCount++
                            addLog("[TG] Отправлен горячий лид: ${item.name}", "success")
                        }
                    }

                    updated[idx] = item
                    leads = updated.toList()
                }

                if (streamTg && updated.isNotEmpty()) {
                    val digestOk = GeoLeadRepository.sendTelegramMessage(
                        botToken,
                        adminChatId,
                        GeoLeadRepository.formatSummaryDigestTg(updated),
                        proxyConfig
                    )
                    if (digestOk) {
                        addLog("[TG] Отправлен итоговый дайджест по ${updated.size} лидам", "success")
                    }
                }

                syncMap()
                addLog("Парсинг завершён! Всего: ${leads.size}", "success")
                isParsing = false
                progressPercent = 100
            }
        }

        BackHandler {
            when {
                showProxyDialog -> showProxyDialog = false
                showHistorySheet -> showHistorySheet = false
                showLogSheet -> showLogSheet = false
                showSettingsSheet -> showSettingsSheet = false
                showNichePicker -> showNichePicker = false
                selectedTab != 0 -> selectedTab = 0
                else -> finish()
            }
        }

        val isMapTab = selectedTab == 1

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // 1. All 3 Native Compose Screens wrapped in LayerBackdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(Color.Black)
            ) {
                when (selectedTab) {
                    0 -> SearchScreen(
                        currentLat = currentLat,
                        currentLon = currentLon,
                        extraZonesCount = extraZones.size,
                        radiusMeters = radiusMeters,
                        onOpenMapPicker = { selectedTab = 1 },
                        selectedNiche = selectedNiche,
                        onOpenNichePicker = { showNichePicker = true },
                        limitCount = limitCount,
                        onLimitChange = { limitCount = it },
                        auditTimeoutSec = auditTimeoutSec,
                        onAuditTimeoutChange = { auditTimeoutSec = it },
                        keywordFilter = keywordFilter,
                        onKeywordChange = { keywordFilter = it },
                        autoAudit = autoAudit,
                        onAutoAuditChange = { autoAudit = it },
                        streamTg = streamTg,
                        onStreamTgChange = { streamTg = it },
                        hideChains = hideChains,
                        onHideChainsChange = {
                            hideChains = it
                            prefs.edit().putBoolean("hide_chains", it).apply()
                        },
                        historyCount = searchHistory.size,
                        onOpenHistory = { showHistorySheet = true },
                        isParsing = isParsing,
                        progressLabel = progressLabel,
                        progressPercent = progressPercent,
                        logs = logs,
                        onOpenLogSheet = { showLogSheet = true },
                        onStartClick = { startParsingRun() },
                        onStopClick = {
                            parsingJob?.cancel()
                            isParsing = false
                            addLog("Парсинг остановлен пользователем", "warn")
                        }
                    )
                    1 -> NativeInteractiveMapScreen(
                        backdrop = backdrop,
                        centerLat = currentLat,
                        centerLon = currentLon,
                        extraZones = extraZones,
                        radiusMeters = radiusMeters,
                        leads = leads,
                        isParsing = isParsing,
                        onCenterChanged = { newLat, newLon ->
                            currentLat = newLat
                            currentLon = newLon
                            cityInput = "Точка (${"%.3f".format(newLat)}, ${"%.3f".format(newLon)})"
                            addLog("Территория выбрана: ${"%.4f".format(newLat)}, ${"%.4f".format(newLon)}", "info")
                        },
                        onAddExtraZone = { zLat, zLon ->
                            if (extraZones.size < 3) {
                                extraZones = extraZones + (zLat to zLon)
                                addLog("Добавлена доп. зона (${extraZones.size}/3): ${"%.3f".format(zLat)}, ${"%.3f".format(zLon)}", "info")
                            }
                        },
                        onClearExtraZones = {
                            extraZones = emptyList()
                            addLog("Дополнительные зоны сброшены", "info")
                        },
                        onRadiusChanged = { r -> radiusMeters = r },
                        onOpenLead = { lead ->
                            highlightedLeadId = lead.id
                            activeFilter = "all"
                            leadSearchQuery = ""
                            onlyWithPhone = false
                            selectedTab = 2
                        }
                    )
                    else -> LeadsScreen(
                        leads = leads,
                        activeFilter = activeFilter,
                        onFilterChange = { activeFilter = it },
                        searchQuery = leadSearchQuery,
                        onSearchQueryChange = { leadSearchQuery = it },
                        onlyWithPhone = onlyWithPhone,
                        onOnlyWithPhoneChange = { onlyWithPhone = it },
                        sortMode = sortMode,
                        onSortModeChange = { sortMode = it },
                        highlightedLeadId = highlightedLeadId,
                        onClearHighlight = { highlightedLeadId = null },
                        onGoToSearch = { selectedTab = 0 },
                        onReauditLead = { lead ->
                            scope.launch {
                                Toast.makeText(this@MainActivity, "Проверяю ${lead.name}...", Toast.LENGTH_SHORT).show()
                                val updated = GeoLeadRepository.auditLeadWebsite(lead, auditTimeoutSec * 1000, proxyConfig)
                                leads = leads.map { if (it.id == lead.id) updated else it }
                                addLog("[RE-AUDIT] ${updated.name} — ${updated.siteScore}/100", "info")
                            }
                        },
                        onUpdateLead = { updatedLead ->
                            leads = leads.map { if (it.id == updatedLead.id) updatedLead else it }
                        },
                        onDeleteLead = { lead ->
                            blacklistIds = blacklistIds + lead.id
                            leads = leads.filterNot { it.id == lead.id }
                        },
                        onSendLeadTg = { lead ->
                            scope.launch {
                                val ok = GeoLeadRepository.sendTelegramMessage(botToken, adminChatId, GeoLeadRepository.formatLeadTg(lead), proxyConfig)
                                if (ok) {
                                    sentTgCount++
                                    leads = leads.map { if (it.id == lead.id) it.copy(sentToTg = true) else it }
                                    Toast.makeText(this@MainActivity, "Отправлено в Telegram", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(this@MainActivity, "Укажите токен и Chat ID в Опциях", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onSendBulkTg = {
                            scope.launch {
                                val hots = leads.filter { it.leadPriority == "hot" }.take(15)
                                var cnt = 0
                                hots.forEach {
                                    if (GeoLeadRepository.sendTelegramMessage(botToken, adminChatId, GeoLeadRepository.formatLeadTg(it), proxyConfig)) cnt++
                                }
                                sentTgCount += cnt
                                Toast.makeText(this@MainActivity, "Отправлено $cnt горячих лидов", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onExportCsv = {
                            val path = GeoLeadRepository.saveCsvToDownloads(this@MainActivity, cityInput, leads)
                            Toast.makeText(
                                this@MainActivity,
                                if (path != null) "CSV: $path" else "Нет данных для CSV",
                                Toast.LENGTH_LONG
                            ).show()
                        },
                        onFocusMap = { lat, lon ->
                            currentLat = lat
                            currentLon = lon
                            selectedTab = 1
                        }
                    )
                }
            }

            // 2. Pinned Centered iOS Blur Top Header for Поиск (0) and Лиды (2)
            if (selectedTab == 0 || selectedTab == 2) {
                IosPinnedBlurHeader(
                    backdrop = backdrop,
                    title = if (selectedTab == 0) "Поиск" else "Лиды",
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            // 3. REAL iOS 26 Liquid Glass Bottom Dock + Draggable Swelling Droplet + Bottom-Right Settings
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassDraggableDock(
                    backdrop = backdrop,
                    useRealBackdrop = true,
                    selectedTab = selectedTab,
                    leadsCount = leads.size,
                    onTabSelected = { idx -> selectedTab = idx },
                    modifier = Modifier.weight(1f)
                )

                LiquidGlassSettingsFab(
                    backdrop = backdrop,
                    useRealBackdrop = true,
                    onClick = { showSettingsSheet = true }
                )
            }

            // 4. Niche Picker Modal (Smooth Spring Animation)
            AnimatedVisibility(
                visible = showNichePicker,
                enter = fadeIn(tween(220)) + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { it / 2 }
                ),
                exit = fadeOut(tween(180)) + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                NichePickerOverlay(
                    backdrop = backdrop,
                    selected = selectedNiche,
                    onSelect = {
                        selectedNiche = it
                        showNichePicker = false
                    },
                    onDismiss = { showNichePicker = false }
                )
            }

            // 4b. Live Log Overlay Sheet
            AnimatedVisibility(
                visible = showLogSheet,
                enter = fadeIn(tween(220)) + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { it / 2 }
                ),
                exit = fadeOut(tween(180)) + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                LiveLogOverlaySheet(
                    backdrop = backdrop,
                    logs = logs,
                    onDismiss = { showLogSheet = false }
                )
            }

            // 4c. Search History Overlay Sheet
            AnimatedVisibility(
                visible = showHistorySheet,
                enter = fadeIn(tween(220)) + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { it / 2 }
                ),
                exit = fadeOut(tween(180)) + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                SearchHistoryOverlaySheet(
                    backdrop = backdrop,
                    history = searchHistory,
                    onSelect = { entry ->
                        currentLat = entry.lat
                        currentLon = entry.lon
                        radiusMeters = entry.radiusMeters
                        AppPresets.niches.find { it.key == entry.nicheKey }?.let { selectedNiche = it }
                        showHistorySheet = false
                        Toast.makeText(this@MainActivity, "Восстановлено: ${entry.nicheLabel}", Toast.LENGTH_SHORT).show()
                    },
                    onClearHistory = {
                        searchHistory = emptyList()
                        showHistorySheet = false
                    },
                    onDismiss = { showHistorySheet = false }
                )
            }

            // 5. Native Telegram Settings Bottom Sheet
            AnimatedVisibility(visible = showSettingsSheet, enter = fadeIn(), exit = fadeOut()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showSettingsSheet = false }
                )
            }

            AnimatedVisibility(
                visible = showSettingsSheet,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                LiquidGlassSettingsSheet(
                    backdrop = backdrop,
                    useRealBackdrop = true,
                    token = botToken,
                    chatId = adminChatId,
                    proxyConfig = proxyConfig,
                    onTokenChange = { botToken = it },
                    onChatIdChange = { adminChatId = it },
                    onOpenProxyDialog = { showProxyDialog = true },
                    onExportCsv = {
                        val path = GeoLeadRepository.saveCsvToDownloads(this@MainActivity, cityInput, leads)
                        Toast.makeText(this@MainActivity, if (path != null) "CSV: $path" else "Нет данных", Toast.LENGTH_LONG).show()
                    },
                    onClearLogs = {
                        logs = emptyList()
                        Toast.makeText(this@MainActivity, "Журнал очищен", Toast.LENGTH_SHORT).show()
                    },
                    onClearLeads = {
                        leads = emptyList()
                        sentTgCount = 0
                        Toast.makeText(this@MainActivity, "Список лидов очищен", Toast.LENGTH_SHORT).show()
                    },
                    blacklistCount = blacklistIds.size,
                    onClearBlacklist = {
                        blacklistIds = emptySet()
                        Toast.makeText(this@MainActivity, "Чёрный список очищен", Toast.LENGTH_SHORT).show()
                    },
                    onTestClick = {
                        scope.launch {
                            val ok = GeoLeadRepository.sendTelegramMessage(botToken, adminChatId, "✅ <b>GeoLead</b>: связь с приложением работает!", proxyConfig)
                            Toast.makeText(
                                this@MainActivity,
                                if (ok) "Тест успешен! Сообщение отправлено." else "Проверьте токен, Chat ID или прокси",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onSaveClick = {
                        prefs.edit()
                            .putString("bot_token", botToken.trim())
                            .putString("admin_chat_id", adminChatId.trim())
                            .apply()
                        showSettingsSheet = false
                        Toast.makeText(this@MainActivity, "Настройки сохранены", Toast.LENGTH_SHORT).show()
                    },
                    onDismiss = { showSettingsSheet = false }
                )
            }

            AnimatedVisibility(
                visible = showProxyDialog,
                enter = fadeIn(tween(220)) + slideInVertically(
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { it / 4 }
                ),
                exit = fadeOut(tween(160)) + slideOutVertically(targetOffsetY = { it / 4 })
            ) {
                ProxyConfigDialog(
                    backdrop = backdrop,
                    initial = proxyConfig,
                    onSave = { updated ->
                        proxyConfig = updated
                        prefs.edit()
                            .putString("proxy_host", updated.host)
                            .putString("proxy_port", updated.port)
                            .putString("proxy_user", updated.username)
                            .putString("proxy_pass", updated.password)
                            .putBoolean("proxy_tg", updated.useForTelegram)
                            .putBoolean("proxy_search", updated.useForSearch)
                            .putBoolean("proxy_audit", updated.useForAudit)
                            .apply()
                        showProxyDialog = false
                        Toast.makeText(this@MainActivity, if (updated.isConfigured) "Прокси сохранён" else "Прокси отключён", Toast.LENGTH_SHORT).show()
                    },
                    onDismiss = { showProxyDialog = false }
                )
            }
        }
    }

    // =========================================================================
    // LIQUID GLASS DOCK WITH REAL REFRACTION & EXPANDING DROPLET
    // =========================================================================
    private data class DockTab(val label: String, val icon: ImageVector)

    @Composable
    private fun LiquidGlassDraggableDock(
        backdrop: LayerBackdrop,
        useRealBackdrop: Boolean,
        selectedTab: Int,
        leadsCount: Int,
        onTabSelected: (Int) -> Unit,
        modifier: Modifier = Modifier
    ) {
        val tabs = remember {
            listOf(
                DockTab("Поиск", Icons.Rounded.Search),
                DockTab("Карта", Icons.Rounded.Map),
                DockTab("Лиды", Icons.Rounded.Layers)
            )
        }
        val scope = rememberCoroutineScope()
        val density = LocalDensity.current
        val haptic = LocalHapticFeedback.current

        val dropletProgress = remember { Animatable(selectedTab.toFloat()) }
        var isDragging by remember { mutableStateOf(false) }
        var lastHapticTab by remember { mutableIntStateOf(selectedTab) }

        // Bubble swells tall & wide above/below the bar (just like iOS 26 Liquid Glass ref)
        val dropletScaleX by animateFloatAsState(
            targetValue = if (isDragging) 1.24f else 1.06f,
            animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow),
            label = "dropletScaleX"
        )
        val dropletScaleY by animateFloatAsState(
            targetValue = if (isDragging) 1.40f else 1.14f,
            animationSpec = spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow),
            label = "dropletScaleY"
        )

        LaunchedEffect(selectedTab) {
            if (!isDragging) {
                dropletProgress.animateTo(
                    targetValue = selectedTab.toFloat(),
                    animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
                )
            }
        }

        val outerGlassMod = if (useRealBackdrop) {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(with(density) { 8.dp.toPx() })
                    lens(
                        refractionHeight = with(density) { 12.dp.toPx() },
                        refractionAmount = with(density) { 26.dp.toPx() }
                    )
                },
                highlight = { Highlight.Default },
                shadow = { Shadow.Default }
            )
        } else {
            Modifier
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.04f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
        }

        BoxWithConstraints(
            modifier = modifier
                .height(62.dp)
        ) {
            val innerWidthDp = maxWidth - 8.dp
            val innerWidthPx = with(density) { innerWidthDp.toPx() }
            val tabCount = tabs.size
            val tabWidthPx = (innerWidthPx / tabCount).coerceAtLeast(1f)
            val tabWidthDp = innerWidthDp / tabCount

            // Near-zero darkening Liquid Glass pill bar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(outerGlassMod)
                    .background(Color.White.copy(alpha = 0.02f), CircleShape)
            )

            // Interactive layer (unclipped so the swelling bubble pops above/below the bar!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .pointerInput(tabCount, tabWidthPx) {
                        detectTapGestures { offset ->
                            val tapped = (offset.x / tabWidthPx).toInt().coerceIn(0, tabCount - 1)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTabSelected(tapped)
                        }
                    }
                    .pointerInput(tabCount, tabWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val startP = (startOffset.x / tabWidthPx - 0.5f).coerceIn(0f, (tabCount - 1).toFloat())
                                scope.launch { dropletProgress.snapTo(startP) }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val next = (dropletProgress.value + dragAmount / tabWidthPx).coerceIn(0f, (tabCount - 1).toFloat())
                                val hovered = next.roundToInt().coerceIn(0, tabCount - 1)
                                if (hovered != lastHapticTab) {
                                    lastHapticTab = hovered
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                scope.launch { dropletProgress.snapTo(next) }
                            },
                            onDragEnd = {
                                isDragging = false
                                val snapped = dropletProgress.value.roundToInt().coerceIn(0, tabCount - 1)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTabSelected(snapped)
                                scope.launch {
                                    dropletProgress.animateTo(
                                        targetValue = snapped.toFloat(),
                                        animationSpec = spring(dampingRatio = 0.54f, stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            },
                            onDragCancel = {
                                isDragging = false
                                val snapped = dropletProgress.value.roundToInt().coerceIn(0, tabCount - 1)
                                scope.launch { dropletProgress.animateTo(snapped.toFloat()) }
                            }
                        )
                    }
            ) {
                val bubbleShape = RoundedCornerShape(24.dp)
                // Apple Music 7.0 frosted active capsule + refracting bubble
                val dropletGlassMod = if (useRealBackdrop) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { bubbleShape },
                        effects = {
                            vibrancy()
                            blur(with(density) { 6.dp.toPx() })
                            lens(
                                refractionHeight = with(density) { 16.dp.toPx() },
                                refractionAmount = with(density) { 32.dp.toPx() }
                            )
                        },
                        highlight = { Highlight.Default },
                        shadow = { Shadow.Default }
                    )
                } else {
                    Modifier
                        .clip(bubbleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), bubbleShape)
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(x = (dropletProgress.value * tabWidthPx).roundToInt(), y = 0) }
                        .width(tabWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = dropletScaleX
                            scaleY = dropletScaleY
                        }
                        .then(dropletGlassMod)
                        .background(Color.White.copy(alpha = if (isDragging) 0.16f else 0.11f), bubbleShape)
                )

                // Tab Icons & Labels (Active = Apple Music Red #FA243C)
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val activeFraction = (1f - abs(dropletProgress.value - index)).coerceIn(0f, 1f)
                        val isCurrent = activeFraction > 0.5f
                        val tint = if (isCurrent) Color(0xFFFA243C) else Color.White.copy(alpha = 0.72f)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = tab.label,
                                    color = tint,
                                    fontSize = 10.sp,
                                    fontWeight = if (activeFraction > 0.5f) FontWeight.SemiBold else FontWeight.Medium
                                )
                            }

                            if (index == 2) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = leadsCount > 0,
                                    enter = fadeIn(tween(260)) + scaleIn(
                                        initialScale = 0.65f,
                                        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
                                    ),
                                    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.65f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 5.dp, end = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color(0xFFF43F5E))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        AnimatedContent(
                                            targetState = leadsCount,
                                            transitionSpec = {
                                                (slideInVertically(tween(260)) { -it } + fadeIn(tween(260)) + scaleIn(initialScale = 0.85f)) togetherWith
                                                    (slideOutVertically(tween(200)) { it } + fadeOut(tween(200)) + scaleOut(targetScale = 0.85f))
                                            },
                                            label = "leadsCountRoll"
                                        ) { cnt ->
                                            Text(
                                                text = if (cnt > 99) "99+" else cnt.toString(),
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun LiquidGlassSettingsFab(
        backdrop: LayerBackdrop,
        useRealBackdrop: Boolean,
        onClick: () -> Unit
    ) {
        val density = LocalDensity.current
        val haptic = LocalHapticFeedback.current
        val scope = rememberCoroutineScope()
        val pullX = remember { Animatable(0f) }
        val pullY = remember { Animatable(0f) }
        var isPulled by remember { mutableStateOf(false) }

        val jellyScaleX by animateFloatAsState(
            targetValue = if (isPulled) (1.10f + (abs(pullX.value) / 220f).coerceAtMost(0.14f)) else 1.0f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
            label = "fabJellyX"
        )
        val jellyScaleY by animateFloatAsState(
            targetValue = if (isPulled) (1.10f + (abs(pullY.value) / 220f).coerceAtMost(0.14f)) else 1.0f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
            label = "fabJellyY"
        )

        val fabMod = if (useRealBackdrop) {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    vibrancy()
                    blur(with(density) { 8.dp.toPx() })
                    lens(
                        refractionHeight = with(density) { 12.dp.toPx() },
                        refractionAmount = with(density) { 26.dp.toPx() }
                    )
                },
                highlight = { Highlight.Default },
                shadow = { Shadow.Default }
            )
        } else {
            Modifier
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.04f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
        }

        Box(
            modifier = Modifier
                .size(62.dp)
                .graphicsLayer {
                    translationX = pullX.value * 0.25f
                    translationY = pullY.value * 0.25f
                    scaleX = jellyScaleX
                    scaleY = jellyScaleY
                }
                .then(fabMod)
                .background(Color.White.copy(alpha = if (isPulled) 0.08f else 0.02f), CircleShape)
                .clip(CircleShape)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPulled = true
                            tryAwaitRelease()
                            isPulled = false
                        },
                        onTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            isPulled = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                pullX.snapTo((pullX.value + dragAmount.x).coerceIn(-60f, 60f))
                                pullY.snapTo((pullY.value + dragAmount.y).coerceIn(-60f, 60f))
                            }
                        },
                        onDragEnd = {
                            isPulled = false
                            scope.launch {
                                launch { pullX.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)) }
                                launch { pullY.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)) }
                            }
                        },
                        onDragCancel = {
                            isPulled = false
                            scope.launch {
                                launch { pullX.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)) }
                                launch { pullY.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)) }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = "Опции", tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.height(1.dp))
                Text("Опции", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    // =========================================================================
    // PINNED CENTERED iOS BLUR HEADER (ПОИСК / ЛИДЫ)
    // =========================================================================
    @Composable
    private fun IosPinnedBlurHeader(
        backdrop: LayerBackdrop,
        title: String,
        modifier: Modifier = Modifier
    ) {
        val density = LocalDensity.current
        Box(
            modifier = modifier
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Black,
                                0.65f to Color.Black,
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { RectangleShape },
                        effects = {
                            vibrancy()
                            blur(with(density) { 24.dp.toPx() })
                        }
                    )
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xCC000000),
                            0.65f to Color(0x88000000),
                            1.0f to Color.Transparent
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 12.dp, bottom = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp
                )
            }
        }
    }

    // =========================================================================
    // NATIVE COMPOSE SCREENS (SEARCH, LEADS, MAP, SETTINGS)
    // =========================================================================
    @Composable
    private fun SearchScreen(
        currentLat: Double,
        currentLon: Double,
        extraZonesCount: Int,
        radiusMeters: Int,
        onOpenMapPicker: () -> Unit,
        selectedNiche: NicheConfig,
        onOpenNichePicker: () -> Unit,
        limitCount: Int,
        onLimitChange: (Int) -> Unit,
        auditTimeoutSec: Int,
        onAuditTimeoutChange: (Int) -> Unit,
        keywordFilter: String,
        onKeywordChange: (String) -> Unit,
        autoAudit: Boolean,
        onAutoAuditChange: (Boolean) -> Unit,
        streamTg: Boolean,
        onStreamTgChange: (Boolean) -> Unit,
        hideChains: Boolean,
        onHideChainsChange: (Boolean) -> Unit,
        historyCount: Int,
        onOpenHistory: () -> Unit,
        isParsing: Boolean,
        progressLabel: String,
        progressPercent: Int,
        logs: List<LogEntry>,
        onOpenLogSheet: () -> Unit,
        onStartClick: () -> Unit,
        onStopClick: () -> Unit
    ) {
        val haptic = LocalHapticFeedback.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 66.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // iOS Grouped Section 1: Территория и Ниша
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF141417))
            ) {
                // Row: Выбрать место на карте
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMapPicker() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.LocationOn, null, tint = Color(0xFFFA243C), modifier = Modifier.size(20.dp))
                        Column {
                            Text("Место на карте", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            val zonesSuffix = if (extraZonesCount > 0) " (+$extraZonesCount зон)" else ""
                            Text(
                                "${"%.3f".format(currentLat)}, ${"%.3f".format(currentLon)} · ${"%.1f".format(radiusMeters / 1000.0)} км$zonesSuffix",
                                color = Color(0xFF8E8E93),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Карта", color = Color(0xFF8E8E93), fontSize = 14.sp)
                        Spacer(Modifier.width(2.dp))
                        Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF636366), modifier = Modifier.size(18.dp))
                    }
                }

                Box(Modifier.fillMaxWidth().padding(start = 48.dp).height(0.5.dp).background(Color.White.copy(alpha = 0.08f)))

                // Row: Ниша бизнеса
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenNichePicker() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ниша бизнеса", color = Color(0xFF8E8E93), fontSize = 12.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(selectedNiche.label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF636366), modifier = Modifier.size(18.dp))
                }
            }

            // iOS Grouped Section 2: Параметры парсинга
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF141417))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // Limit Chips + Custom "..."
                var showCustomLimit by remember { mutableStateOf(false) }
                var customLimitText by remember { mutableStateOf("") }
                val standardLimits = listOf(20, 40, 80, 120)
                val isCustomLimit = !standardLimits.contains(limitCount)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Лимит компаний", color = Color(0xFFA1A1AA), fontSize = 12.sp)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        standardLimits.forEach { lim ->
                            val active = limitCount == lim && !showCustomLimit
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) Color.White else Color(0xFF141418))
                                    .border(1.dp, if (active) Color.White else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        showCustomLimit = false
                                        onLimitChange(lim)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text("$lim", color = if (active) Color.Black else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (showCustomLimit || isCustomLimit) Color.White else Color(0xFF141418))
                                .border(1.dp, if (showCustomLimit || isCustomLimit) Color.White else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .clickable { showCustomLimit = !showCustomLimit }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                if (isCustomLimit) "$limitCount" else "...",
                                color = if (showCustomLimit || isCustomLimit) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    if (showCustomLimit) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = customLimitText,
                                onValueChange = { customLimitText = it.filter { ch -> ch.isDigit() } },
                                placeholder = { Text("Свой лимит (напр. 250)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                            Button(
                                onClick = {
                                    val num = customLimitText.toIntOrNull()
                                    if (num != null && num > 0) {
                                        onLimitChange(num.coerceIn(1, 1000))
                                        showCustomLimit = false
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                            ) {
                                Text("ОК", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Audit Timeout Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Таймаут аудита сайта", color = Color(0xFFA1A1AA), fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3 to "3 сек", 6 to "6 сек", 10 to "10 сек").forEach { (sec, lbl) ->
                            val active = auditTimeoutSec == sec
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) Color.White else Color(0xFF141418))
                                    .border(1.dp, if (active) Color.White else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                    .clickable { onAuditTimeoutChange(sec) }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(lbl, color = if (active) Color.Black else Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = keywordFilter,
                    onValueChange = onKeywordChange,
                    label = { Text("Фильтр (необязательно)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFFFFF),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.10f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                // Liquid Glass Toggles
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF050507).copy(alpha = 0.75f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Оценивать сайт сразу", color = Color(0xFFE4E4E7), fontSize = 13.sp)
                        LiquidGlassSwitch(
                            checked = autoAudit,
                            onCheckedChange = onAutoAuditChange
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Стримить лиды в Telegram", color = Color(0xFFE4E4E7), fontSize = 13.sp)
                        LiquidGlassSwitch(
                            checked = streamTg,
                            onCheckedChange = onStreamTgChange
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Скрывать крупные сети", color = Color(0xFFE4E4E7), fontSize = 13.sp)
                        LiquidGlassSwitch(
                            checked = hideChains,
                            onCheckedChange = onHideChainsChange
                        )
                    }
                }

                // CTA Button (Apple Music Crimson #FA243C)
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (isParsing) onStopClick() else onStartClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isParsing) Color(0xFFF43F5E).copy(alpha = 0.22f) else Color(0xFFFA243C),
                        contentColor = if (isParsing) Color(0xFFFF453A) else Color.White
                    )
                ) {
                    Icon(if (isParsing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isParsing) "Остановить парсинг ($progressPercent%)" else "Запустить парсинг",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isParsing) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(progressLabel, color = Color(0xFFFFFFFF), fontSize = 11.sp)
                        LinearProgressIndicator(
                            progress = { progressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = Color(0xFFFFFFFF),
                            trackColor = Color(0xFF141418)
                        )
                    }
                }
            }

            // Compact Search History Trigger
            if (historyCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF141417))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenHistory()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Search, null, tint = Color(0xFFFA243C), modifier = Modifier.size(18.dp))
                        Text("История поисков", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("$historyCount", color = Color(0xFF8E8E93), fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                        Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF636366), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Compact Live Log Trigger (opens blurred overlay sheet when logs exist)
            if (logs.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF141417))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenLogSheet()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF30D158)))
                        Text("Live-журнал", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${logs.size}", color = Color(0xFF8E8E93), fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                        Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF636366), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Extra bottom spacer so content scrolls cleanly behind Liquid Glass dock
            Spacer(modifier = Modifier.height(100.dp))
        }
    }

    @Composable
    private fun LeadsScreen(
        leads: List<LeadItem>,
        activeFilter: String,
        onFilterChange: (String) -> Unit,
        searchQuery: String,
        onSearchQueryChange: (String) -> Unit,
        onlyWithPhone: Boolean,
        onOnlyWithPhoneChange: (Boolean) -> Unit,
        sortMode: String,
        onSortModeChange: (String) -> Unit,
        highlightedLeadId: String?,
        onClearHighlight: () -> Unit,
        onGoToSearch: () -> Unit,
        onReauditLead: (LeadItem) -> Unit,
        onUpdateLead: (LeadItem) -> Unit,
        onDeleteLead: (LeadItem) -> Unit,
        onSendLeadTg: (LeadItem) -> Unit,
        onSendBulkTg: () -> Unit,
        onExportCsv: () -> Unit,
        onFocusMap: (Double, Double) -> Unit
    ) {
        val clipboard = LocalClipboardManager.current
        val hotCount = leads.count { it.leadPriority == "hot" }
        val hasSiteCount = leads.count { it.siteStatus == "has_site" }
        val noSiteCount = leads.count { it.siteStatus == "no_site" || it.siteStatus == "social_only" }
        val hasPhoneCount = leads.count { it.phone.isNotBlank() }

        val baseFiltered = leads.filter { l ->
            val okPhone = !onlyWithPhone || l.phone.isNotBlank()
            val okFilter = when (activeFilter) {
                "hot" -> l.leadPriority == "hot"
                "has_site" -> l.siteStatus == "has_site"
                "no_site" -> l.siteStatus == "no_site" || l.siteStatus == "social_only"
                "has_phone" -> l.phone.isNotBlank()
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val okQuery = q.isEmpty() || "${l.name} ${l.address} ${l.phone} ${l.website}".lowercase().contains(q)
            okPhone && okFilter && okQuery
        }

        val filtered = when (sortMode) {
            "hot" -> baseFiltered.sortedByDescending { if (it.leadPriority == "hot") 1 else 0 }
            "has_site" -> baseFiltered.sortedByDescending { if (it.siteStatus == "has_site" && it.website.isNotBlank()) 1 else 0 }
            "no_site" -> baseFiltered.sortedByDescending { if (it.siteStatus == "no_site" || it.siteStatus == "social_only" || it.siteStatus == "dead_site") 1 else 0 }
            "score" -> baseFiltered.sortedBy { it.siteScore }
            "best_site" -> baseFiltered.sortedByDescending { if (it.siteStatus == "has_site") it.siteScore else -1 }
            "has_phone" -> baseFiltered.sortedByDescending { if (it.phone.isNotBlank()) 1 else 0 }
            "crm" -> baseFiltered.sortedByDescending {
                when (it.crmStatus) {
                    "В работе" -> 3
                    "Написали" -> 2
                    "Новый" -> 1
                    else -> 0
                }
            }
            else -> baseFiltered
        }

        val listState = rememberLazyListState()

        LaunchedEffect(highlightedLeadId, filtered) {
            if (highlightedLeadId != null) {
                val idx = filtered.indexOfFirst { it.id == highlightedLeadId }
                if (idx >= 0) {
                    listState.animateScrollToItem(idx + 3)
                    kotlinx.coroutines.delay(1300L)
                }
                onClearHighlight()
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 66.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // iOS Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Поиск", color = Color(0xFF8E8E93)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color(0xFF8E8E93), modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1C1C1E)),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }

            // Clean iOS Filter Pills
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "all" to "Все (${leads.size})",
                        "hot" to "Горячие ($hotCount)",
                        "has_site" to "С сайтом ($hasSiteCount)",
                        "no_site" to "Без сайта ($noSiteCount)",
                        "has_phone" to "Телефон ($hasPhoneCount)"
                    ).forEach { (key, label) ->
                        val active = activeFilter == key
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color(0xFF1C1C1E))
                                .clickable { onFilterChange(key) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(label, color = if (active) Color.Black else Color(0xFFD1D1D6), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Sort & Phone Filter Row
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        "default" to "По порядку",
                        "hot" to "Сначала горячие",
                        "has_site" to "Сначала с сайтом",
                        "no_site" to "Сначала без сайта",
                        "score" to "Худший сайт",
                        "best_site" to "Лучший сайт",
                        "has_phone" to "Сначала с телефоном",
                        "crm" to "В работе / Написали"
                    ).forEach { (m, lbl) ->
                        val active = sortMode == m
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color(0xFF141417))
                                .clickable { onSortModeChange(m) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(lbl, color = if (active) Color.Black else Color(0xFF8E8E93), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (onlyWithPhone) Color.White else Color(0xFF141417))
                            .clickable { onOnlyWithPhoneChange(!onlyWithPhone) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text("Только с телефоном", color = if (onlyWithPhone) Color.Black else Color(0xFF8E8E93), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            if (leads.isNotEmpty()) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSendBulkTg,
                            modifier = Modifier.weight(1f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                        ) {
                            Icon(Icons.Rounded.Send, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Горячие в TG", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onExportCsv,
                            modifier = Modifier.height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1C1E), contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.Download, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("CSV", fontSize = 12.sp)
                        }
                    }
                }
            }

            if (leads.isEmpty()) {
                item {
                    // Clean native iOS minimal empty state (no subtitle, button close to title)
                    val emptyHaptic = LocalHapticFeedback.current
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 72.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = Color(0xFF48484A),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            "Лидов пока нет",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF1C1C1E))
                                .clickable {
                                    emptyHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onGoToSearch()
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text(
                                "Перейти к поиску",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { lead ->
                    LeadCard(
                        lead = lead,
                        isHighlighted = (lead.id == highlightedLeadId),
                        onCopy = { value, label ->
                            clipboard.setText(AnnotatedString(value))
                            Toast.makeText(this@MainActivity, "$label скопирован", Toast.LENGTH_SHORT).show()
                        },
                        onCall = { phone ->
                            try {
                                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                            } catch (_: Exception) {}
                        },
                        onOpenSite = { url ->
                            try {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) {}
                        },
                        onFocusMap = { onFocusMap(lead.lat, lead.lon) },
                        onReaudit = { onReauditLead(lead) },
                        onUpdateLead = onUpdateLead,
                        onOpenWhatsApp = {
                            val pitchText = GeoLeadRepository.buildClientPitchMessage(lead)
                            val rawDigits = lead.phone.filter { it.isDigit() }
                            val waPhone = if (rawDigits.length == 11 && rawDigits.startsWith("8")) "7" + rawDigits.drop(1) else rawDigits
                            val url = when {
                                lead.whatsapp.isNotBlank() -> {
                                    val base = if (lead.whatsapp.startsWith("http")) lead.whatsapp else "https://${lead.whatsapp}"
                                    val sep = if ("?" in base) "&" else "?"
                                    "$base${sep}text=${Uri.encode(pitchText)}"
                                }
                                waPhone.length >= 10 -> "https://wa.me/$waPhone?text=${Uri.encode(pitchText)}"
                                else -> "https://wa.me/?text=${Uri.encode(pitchText)}"
                            }
                            try {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) {
                                clipboard.setText(AnnotatedString(pitchText))
                                Toast.makeText(this@MainActivity, "Текст КП скопирован", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onOpenTelegramPitch = {
                            val pitchText = GeoLeadRepository.buildClientPitchMessage(lead)
                            clipboard.setText(AnnotatedString(pitchText))
                            val url = if (lead.telegram.isNotBlank()) {
                                if (lead.telegram.startsWith("http")) lead.telegram else "https://${lead.telegram}"
                            } else {
                                "https://t.me/share/url?url=&text=${Uri.encode(pitchText)}"
                            }
                            try {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                Toast.makeText(this@MainActivity, "Текст КП скопирован", Toast.LENGTH_SHORT).show()
                            } catch (_: Exception) {
                                Toast.makeText(this@MainActivity, "Текст КП скопирован", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onSendTg = { onSendLeadTg(lead) },
                        onDelete = { onDeleteLead(lead) }
                    )
                }
            }
        }
    }

    @Composable
    private fun LiquidGlassSwitch(
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit
    ) {
        val density = LocalDensity.current
        val haptic = LocalHapticFeedback.current
        val thumbProgress by animateFloatAsState(
            targetValue = if (checked) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
            label = "switchThumb"
        )
        val thumbScale by animateFloatAsState(
            targetValue = if (checked) 1.08f else 1.0f,
            animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
            label = "switchScale"
        )

        val trackBg = if (checked) {
            Brush.horizontalGradient(listOf(Color(0xFFFA243C).copy(alpha = 0.85f), Color(0xFFFF375F).copy(alpha = 0.65f)))
        } else {
            Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.05f)))
        }

        Box(
            modifier = Modifier
                .width(56.dp)
                .height(32.dp)
                .clip(CircleShape)
                .background(trackBg)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (checked) 0.55f else 0.28f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(!checked)
                }
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            val travelPx = with(density) { 24.dp.toPx() }
            Box(
                modifier = Modifier
                    .offset { IntOffset((thumbProgress * travelPx).roundToInt(), 0) }
                    .size(26.dp)
                    .graphicsLayer {
                        scaleX = thumbScale
                        scaleY = thumbScale
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.65f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, Color.White.copy(alpha = 0.25f))
                        ),
                        shape = CircleShape
                    )
            )
        }
    }

    @Composable
    private fun KpiGradientTile(title: String, value: String, startColor: Color, endColor: Color, modifier: Modifier = Modifier) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(startColor.copy(alpha = 0.88f), endColor.copy(alpha = 0.92f))))
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Text(title, color = Color.White.copy(alpha = 0.88f), fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(value, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
        }
    }

    @Composable
    private fun KpiCard(title: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x850A0E18))
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f), Color.White.copy(alpha = 0.08f))),
                    RoundedCornerShape(14.dp)
                )
                .padding(12.dp)
        ) {
            Text(title, color = Color(0xFFA1A1AA), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(value, color = valueColor, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }

    @Composable
    private fun LeadCard(
        lead: LeadItem,
        isHighlighted: Boolean = false,
        onCopy: (String, String) -> Unit,
        onCall: (String) -> Unit,
        onOpenSite: (String) -> Unit,
        onFocusMap: () -> Unit,
        onReaudit: () -> Unit,
        onUpdateLead: (LeadItem) -> Unit,
        onOpenWhatsApp: () -> Unit,
        onOpenTelegramPitch: () -> Unit,
        onSendTg: () -> Unit,
        onDelete: () -> Unit
    ) {
        val haptic = LocalHapticFeedback.current
        var expandedAudit by remember { mutableStateOf(false) }
        var showNoteEditor by remember { mutableStateOf(false) }
        var noteText by remember(lead.id, lead.note) { mutableStateOf(lead.note) }
        var swipeOffsetX by remember { mutableStateOf(0f) }
        val animatedSwipeX by animateFloatAsState(
            targetValue = swipeOffsetX,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
            label = "leadSwipeX"
        )
        val isNoSite = lead.siteStatus == "no_site" || lead.siteStatus == "social_only" || lead.siteStatus == "dead_site"
        val baseBorder = if (isNoSite) Color(0xFFF43F5E).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.09f)
        val highlightAlpha by animateFloatAsState(
            targetValue = if (isHighlighted) 1f else 0f,
            animationSpec = tween(320),
            label = "leadHighlight"
        )
        val borderColor = if (isHighlighted) Color.White else baseBorder

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
        ) {
            if (animatedSwipeX < -8f) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color(0xFFF43F5E).copy(alpha = ((-animatedSwipeX) / 260f).coerceIn(0.15f, 0.85f)))
                        .padding(end = 22.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Удалить", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(animatedSwipeX.roundToInt(), 0) }
                    .pointerInput(lead.id) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                val next = (swipeOffsetX + dragAmount).coerceIn(-320f, 0f)
                                if (swipeOffsetX > -180f && next <= -180f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                swipeOffsetX = next
                            },
                            onDragEnd = {
                                if (swipeOffsetX <= -180f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDelete()
                                } else {
                                    swipeOffsetX = 0f
                                }
                            },
                            onDragCancel = { swipeOffsetX = 0f }
                        )
                    }
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x8C101420),
                                if (highlightAlpha > 0.01f) Color(0xFF1F2230).copy(alpha = 0.7f + 0.3f * highlightAlpha) else Color(0x9E0A0D16)
                            )
                        )
                    )
                    .border(
                        if (isHighlighted) 2.dp else 1.dp,
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f + 0.70f * highlightAlpha), borderColor)),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        lead.name,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onFocusMap() }
                    )
                    Text("${lead.category} · ${lead.address}", color = Color(0xFFA1A1AA), fontSize = 11.sp)
                }
                Spacer(Modifier.width(8.dp))
                val badgeBg = when {
                    isNoSite -> Color(0xFFF43F5E).copy(alpha = 0.14f)
                    lead.siteScore < 68 -> Color(0xFFF59E0B).copy(alpha = 0.14f)
                    else -> Color(0xFF10B981).copy(alpha = 0.14f)
                }
                val badgeTextColor = when {
                    isNoSite -> Color(0xFFF43F5E)
                    lead.siteScore < 68 -> Color(0xFFF59E0B)
                    else -> Color(0xFF10B981)
                }
                val badgeLabel = when (lead.siteStatus) {
                    "dead_site" -> "Сайт не работает"
                    "social_only" -> "Только соцсеть"
                    "no_site" -> "Нет сайта"
                    else -> "${lead.siteScore}/100"
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .border(1.dp, badgeTextColor.copy(alpha = 0.4f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isNoSite) Icon(Icons.Rounded.LocalFireDepartment, null, tint = badgeTextColor, modifier = Modifier.size(13.dp))
                    Text(
                        badgeLabel,
                        color = badgeTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Contact Pills
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (lead.phone.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF141418))
                            .clickable { onCopy(lead.phone, "Телефон") }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Phone, null, tint = Color(0xFF10B981), modifier = Modifier.size(13.dp))
                        Text(lead.phone, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Icon(Icons.Rounded.ContentCopy, null, tint = Color(0xFF71717A), modifier = Modifier.size(11.dp))
                    }
                }
                if (lead.email.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF141418))
                            .clickable { onCopy(lead.email, "Email") }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(lead.email, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Icon(Icons.Rounded.ContentCopy, null, tint = Color(0xFF71717A), modifier = Modifier.size(11.dp))
                    }
                }
                if (lead.website.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF141418))
                            .clickable { onOpenSite(lead.website) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Public, null, tint = Color(0xFFFFFFFF), modifier = Modifier.size(13.dp))
                        Text(
                            lead.website.removePrefix("https://").removePrefix("http://"),
                            color = Color.White,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (lead.telegram.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF141418))
                            .clickable { onCopy(lead.telegram, "Telegram") }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(lead.telegram.removePrefix("https://"), color = Color(0xFF64D2FF), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (lead.vk.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF141418))
                            .clickable { onCopy(lead.vk, "VK") }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(lead.vk.removePrefix("https://"), color = Color(0xFFE4E4E7), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Expandable 6-item Audit Accordion
            if (!isNoSite) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF050507))
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                        .clickable { expandedAudit = !expandedAudit }
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Подробнее об аудите (${lead.auditDetails.cms})", color = Color(0xFFFFFFFF), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.Rounded.ExpandMore, null, tint = Color(0xFFFFFFFF), modifier = Modifier.size(16.dp))
                    }
                    if (expandedAudit) {
                        Spacer(Modifier.height(8.dp))
                        val d = lead.auditDetails
                        Text(
                            "SSL: ${if (d.https) "OK" else "Нет"} · Отклик: ${d.responseTimeMs} мс · Моб: ${if (d.mobileViewport) "Да" else "Нет"} · SEO: ${if (d.hasDescription) "OK" else "Слабое"} · Аналитика: ${if (d.hasAnalytics) "Да" else "Нет"}",
                            color = Color(0xFFD4D4D8),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Offer Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isNoSite) Color(0xFFF59E0B).copy(alpha = 0.08f) else Color(0xFFFFFFFF).copy(alpha = 0.08f))
                    .border(
                        1.dp,
                        if (isNoSite) Color(0xFFF59E0B).copy(alpha = 0.30f) else Color(0xFFFFFFFF).copy(alpha = 0.25f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "ЧТО ПРЕДЛОЖИТЬ КЛИЕНТУ",
                    color = if (isNoSite) Color(0xFFF59E0B) else Color(0xFFFFFFFF),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(lead.pitch, color = Color(0xFFE4E4E7), fontSize = 12.sp)
            }

            // Mini-CRM Status Pills & Note
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Новый", "Написали", "В работе", "Отказ").forEach { status ->
                        val active = lead.crmStatus == status
                        val pillColor = when {
                            active && status == "В работе" -> Color(0xFF30D158)
                            active && status == "Написали" -> Color(0xFF0A84FF)
                            active && status == "Отказ" -> Color(0xFFF43F5E)
                            active -> Color.White
                            else -> Color(0xFF141418)
                        }
                        val textColor = if (active && status == "Новый") Color.Black else if (active) Color.White else Color(0xFF8E8E93)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(pillColor)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateLead(lead.copy(crmStatus = status))
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(status, color = textColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (showNoteEditor || lead.note.isNotBlank()) Color.White.copy(alpha = 0.14f) else Color(0xFF141418))
                            .clickable { showNoteEditor = !showNoteEditor }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(if (lead.note.isNotBlank()) "Заметка ✓" else "+ Заметка", color = Color(0xFFD4D4D8), fontSize = 10.sp)
                    }
                }
                if (showNoteEditor) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("Комментарий по лиду...", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Button(
                            onClick = {
                                onUpdateLead(lead.copy(note = noteText.trim()))
                                showNoteEditor = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text("ОК", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (lead.note.isNotBlank()) {
                    Text("📝 ${lead.note}", color = Color(0xFFA1A1AA), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }

            // Quick Pitch Row (WhatsApp / Telegram Chat)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenWhatsApp()
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981).copy(alpha = 0.16f), contentColor = Color(0xFF30D158))
                ) {
                    Text("WhatsApp КП", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenTelegramPitch()
                    },
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(11.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A84FF).copy(alpha = 0.16f), contentColor = Color(0xFF64D2FF))
                ) {
                    Text("Написать в TG", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }

            // Action Buttons (Removed Позвонить & Скопировать)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (lead.website.isNotBlank()) {
                    Button(
                        onClick = onReaudit,
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF141418), contentColor = Color.White)
                    ) {
                        Text("Аудит", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Button(
                    onClick = onSendTg,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                ) {
                    Icon(Icons.Rounded.Send, null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (lead.sentToTg) "Ещё раз в TG" else "В TG", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF43F5E).copy(alpha = 0.14f))
                        .border(1.dp, Color(0xFFF43F5E).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .clickable { onDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Удалить лид",
                        tint = Color(0xFFF43F5E),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Composable
    private fun MapWebViewScreen(
        lat: Double,
        lon: Double,
        radiusMeters: Int,
        leads: List<LeadItem>,
        onWebViewReady: (WebView) -> Unit
    ) {
        val mapHtml = remember {
            """
            <!DOCTYPE html>
            <html><head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>
              html, body { margin:0; padding:0; width:100vw; height:100vh; overflow:hidden; background:#09090d; }
              #map { width:100vw; height:100vh; background:#09090d; }
              .leaflet-tile-pane { filter: invert(100%) hue-rotate(180deg) brightness(92%) contrast(90%) saturate(0.75); }
              .leaflet-bottom.leaflet-right { margin-bottom: 96px; margin-right: 8px; }
            </style>
            </head><body>
            <div id="map"></div>
            <script>
              var map = L.map('map', { zoomControl: false }).setView([$lat, $lon], 12);
              L.control.zoom({ position: 'bottomright' }).addTo(map);
              var arcgis = L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/{z}/{y}/{x}', { maxZoom: 19 });
              var osm = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 });
              var err = 0;
              arcgis.on('tileerror', function() { err++; if (err === 3 && !map.hasLayer(osm)) osm.addTo(map); });
              arcgis.addTo(map);
              var circle = L.circle([$lat, $lon], { radius: $radiusMeters, color: '#6366F1', fillColor: '#6366F1', fillOpacity: 0.16, weight: 2 }).addTo(map);
              var centerDot = L.circleMarker([$lat, $lon], { radius: 7, color: '#fff', weight: 2, fillColor: '#6366F1', fillOpacity: 1 }).addTo(map);
              var layer = L.layerGroup().addTo(map);
              setTimeout(function() { map.invalidateSize(); }, 250);
              window.updateNativeMap = function(lt, ln, r, jsonStr) {
                map.setView([lt, ln], 12);
                circle.setLatLng([lt, ln]).setRadius(r);
                centerDot.setLatLng([lt, ln]);
                layer.clearLayers();
                var arr = JSON.parse(jsonStr || '[]');
                arr.forEach(function(item) {
                  L.circleMarker([item.lat, item.lon], {
                    radius: 7,
                    color: '#fff',
                    weight: 1.5,
                    fillColor: item.hot ? '#F43F5E' : '#10B981',
                    fillOpacity: 0.9
                  }).bindPopup('<b>' + item.name + '</b><br>Оценка: ' + item.score + '/100').addTo(layer);
                });
              };
            </script></body></html>
            """.trimIndent()
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    setBackgroundColor(AndroidColor.parseColor("#09090D"))
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    settings.userAgentString = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            onWebViewReady(this@apply)
                        }
                    }
                    loadDataWithBaseURL("https://unpkg.com/", mapHtml, "text/html", "UTF-8", null)
                }
            }
        )
    }

    @Composable
    private fun NichePickerOverlay(
        backdrop: LayerBackdrop,
        selected: NicheConfig,
        onSelect: (NicheConfig) -> Unit,
        onDismiss: () -> Unit
    ) {
        val density = LocalDensity.current
        var dragY by remember { mutableStateOf(0f) }
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 64.dp)
                    .offset { IntOffset(0, dragY.roundToInt().coerceAtLeast(0)) }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { sheetShape },
                        effects = {
                            vibrancy()
                            blur(with(density) { 28.dp.toPx() })
                            lens(
                                refractionHeight = with(density) { 12.dp.toPx() },
                                refractionAmount = with(density) { 22.dp.toPx() }
                            )
                        },
                        highlight = { Highlight.Default },
                        shadow = { Shadow.Default }
                    )
                    .background(Color(0x990B0C10), sheetShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Swipe-down Handle
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { _, dy -> dragY = (dragY + dy).coerceAtLeast(0f) },
                                onDragEnd = {
                                    if (dragY > 110f) onDismiss() else dragY = 0f
                                },
                                onDragCancel = { dragY = 0f }
                            )
                        }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.42f))
                    )
                    Text("Выберите нишу бизнеса", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }

                // Scrollable list BEHIND header with smooth top progressive fade-out
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.16f to Color.Black,
                                        0.93f to Color.Black,
                                        1.0f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                            .verticalScroll(rememberScrollState())
                            .padding(top = 8.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppPresets.niches.forEach { niche ->
                            val active = niche.key == selected.key
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) Color.White else Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, Color.White.copy(alpha = if (active) 0.95f else 0.14f), RoundedCornerShape(12.dp))
                                    .clickable { onSelect(niche) }
                                    .padding(horizontal = 14.dp, vertical = 13.dp)
                            ) {
                                Text(
                                    niche.label,
                                    color = if (active) Color.Black else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun LiveLogOverlaySheet(
        backdrop: LayerBackdrop,
        logs: List<LogEntry>,
        onDismiss: () -> Unit
    ) {
        val density = LocalDensity.current
        var dragY by remember { mutableStateOf(0f) }
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 64.dp)
                    .offset { IntOffset(0, dragY.roundToInt().coerceAtLeast(0)) }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { sheetShape },
                        effects = {
                            vibrancy()
                            blur(with(density) { 28.dp.toPx() })
                            lens(
                                refractionHeight = with(density) { 12.dp.toPx() },
                                refractionAmount = with(density) { 22.dp.toPx() }
                            )
                        },
                        highlight = { Highlight.Default },
                        shadow = { Shadow.Default }
                    )
                    .background(Color(0x990B0C10), sheetShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { _, dy -> dragY = (dragY + dy).coerceAtLeast(0f) },
                                onDragEnd = { if (dragY > 110f) onDismiss() else dragY = 0f },
                                onDragCancel = { dragY = 0f }
                            )
                        }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.42f))
                    )
                    Text("Live-журнал (${logs.size})", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.16f to Color.Black,
                                        0.93f to Color.Black,
                                        1.0f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                            .verticalScroll(rememberScrollState())
                            .padding(top = 8.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        logs.reversed().forEach { entry ->
                            val c = when (entry.level) {
                                "success" -> Color(0xFF30D158)
                                "warn" -> Color(0xFFF59E0B)
                                "error" -> Color(0xFFF43F5E)
                                else -> Color(0xFFE4E4E7)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(entry.time, color = Color(0xFF8E8E93), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                Text(entry.message, color = c, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun SearchHistoryOverlaySheet(
        backdrop: LayerBackdrop,
        history: List<SearchHistoryEntry>,
        onSelect: (SearchHistoryEntry) -> Unit,
        onClearHistory: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val density = LocalDensity.current
        var dragY by remember { mutableStateOf(0f) }
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 80.dp)
                    .offset { IntOffset(0, dragY.roundToInt().coerceAtLeast(0)) }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { sheetShape },
                        effects = {
                            vibrancy()
                            blur(with(density) { 28.dp.toPx() })
                            lens(
                                refractionHeight = with(density) { 12.dp.toPx() },
                                refractionAmount = with(density) { 22.dp.toPx() }
                            )
                        },
                        highlight = { Highlight.Default },
                        shadow = { Shadow.Default }
                    )
                    .background(Color(0x990B0C10), sheetShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { _, dy -> dragY = (dragY + dy).coerceAtLeast(0f) },
                                onDragEnd = { if (dragY > 110f) onDismiss() else dragY = 0f },
                                onDragCancel = { dragY = 0f }
                            )
                        }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.42f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("История поисков", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        if (history.isNotEmpty()) {
                            Text(
                                "Очистить",
                                color = Color(0xFFF43F5E),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.clickable { onClearHistory() }
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    history.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                                .clickable { onSelect(entry) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(entry.nicheLabel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${"%.3f".format(entry.lat)}, ${"%.3f".format(entry.lon)} · ${"%.1f".format(entry.radiusMeters / 1000.0)} км",
                                    color = Color(0xFF8E8E93),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Text(entry.timestamp, color = Color(0xFFA1A1AA), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun LiquidGlassSettingsSheet(
        backdrop: LayerBackdrop,
        useRealBackdrop: Boolean,
        token: String,
        chatId: String,
        proxyConfig: ProxyConfig,
        onTokenChange: (String) -> Unit,
        onChatIdChange: (String) -> Unit,
        onOpenProxyDialog: () -> Unit,
        onExportCsv: () -> Unit,
        onClearLogs: () -> Unit,
        onClearLeads: () -> Unit,
        blacklistCount: Int,
        onClearBlacklist: () -> Unit,
        onTestClick: () -> Unit,
        onSaveClick: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val density = LocalDensity.current
        var dragY by remember { mutableStateOf(0f) }
        val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        val sheetGlass = if (useRealBackdrop) {
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { sheetShape },
                effects = {
                    vibrancy()
                    blur(with(density) { 28.dp.toPx() })
                    lens(
                        refractionHeight = with(density) { 12.dp.toPx() },
                        refractionAmount = with(density) { 22.dp.toPx() }
                    )
                },
                highlight = { Highlight.Default },
                shadow = { Shadow.Default }
            )
        } else {
            Modifier
                .clip(sheetShape)
                .background(Color(0xEB0E0E12))
                .border(1.dp, Color.White.copy(alpha = 0.16f), sheetShape)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, dragY.roundToInt().coerceAtLeast(0)) }
                .then(sheetGlass)
                .background(Color(0x990B0C10), sheetShape)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Swipe-down Handle (no X button!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, dy -> dragY = (dragY + dy).coerceAtLeast(0f) },
                            onDragEnd = {
                                if (dragY > 110f) onDismiss() else dragY = 0f
                            },
                            onDragCancel = { dragY = 0f }
                        )
                    }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.42f))
                )
                Text("Настройки приложения", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            // Section 1: Telegram (Clean subtle status row, no neon AI-slop box!)
            val tgReady = token.isNotBlank() && chatId.isNotBlank()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TELEGRAM-БОТ", color = Color(0xFF8E8E93), fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (tgReady) Color(0xFF30D158) else Color(0xFF636366))
                    )
                    Text(
                        if (tgReady) "Настроен" else "Не настроен",
                        color = if (tgReady) Color(0xFF30D158) else Color(0xFF8E8E93),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            OutlinedTextField(
                value = token,
                onValueChange = onTokenChange,
                label = { Text("Bot Token") },
                placeholder = { Text("Введите токен вашего бота") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            OutlinedTextField(
                value = chatId,
                onValueChange = onChatIdChange,
                label = { Text("Admin Chat ID") },
                placeholder = { Text("Введите ваш Telegram ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            // Section 2: Proxy
            Text("СЕТЬ И ПРОКСИ", color = Color(0xFF8E8E93), fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                    .clickable { onOpenProxyDialog() }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Настройка прокси", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    val proxySummary = if (proxyConfig.isConfigured) {
                        val scopes = listOfNotNull(
                            if (proxyConfig.useForTelegram) "TG" else null,
                            if (proxyConfig.useForSearch) "Поиск" else null,
                            if (proxyConfig.useForAudit) "Аудит" else null
                        ).joinToString(", ").ifBlank { "не выбрано" }
                        "${proxyConfig.host}:${proxyConfig.port} ($scopes)"
                    } else {
                        "Выключен"
                    }
                    Text(proxySummary, color = Color(0xFF8E8E93), fontSize = 12.sp, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF8E8E93), modifier = Modifier.size(18.dp))
            }

            // Section 3: Data Management (Full text, no truncation!)
            Text("ДАННЫЕ И ЭКСПОРТ", color = Color(0xFF8E8E93), fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onClearLogs,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = Color.White)
                ) {
                    Text("Очистить логи", fontSize = 12.sp, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = onClearLeads,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = Color.White)
                ) {
                    Text("Сбросить лиды", fontSize = 12.sp, maxLines = 1, softWrap = false)
                }
            }
            Button(
                onClick = onExportCsv,
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = Color.White)
            ) {
                Text("Экспорт CSV", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            if (blacklistCount > 0) {
                Button(
                    onClick = onClearBlacklist,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E).copy(alpha = 0.14f), contentColor = Color(0xFFF43F5E))
                ) {
                    Text("Очистить ЧС ($blacklistCount)", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onTestClick,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.Bolt, null, tint = Color(0xFF30D158), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Тест связи", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onSaveClick,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                ) {
                    Text("Сохранить", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    private fun ProxyConfigDialog(
        backdrop: LayerBackdrop,
        initial: ProxyConfig,
        onSave: (ProxyConfig) -> Unit,
        onDismiss: () -> Unit
    ) {
        val density = LocalDensity.current
        var host by remember { mutableStateOf(initial.host) }
        var port by remember { mutableStateOf(initial.port) }
        var username by remember { mutableStateOf(initial.username) }
        var password by remember { mutableStateOf(initial.password) }
        var useTg by remember { mutableStateOf(initial.useForTelegram) }
        var useSearch by remember { mutableStateOf(initial.useForSearch) }
        var useAudit by remember { mutableStateOf(initial.useForAudit) }

        val shape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur(with(density) { 26.dp.toPx() })
                            lens(
                                refractionHeight = with(density) { 12.dp.toPx() },
                                refractionAmount = with(density) { 22.dp.toPx() }
                            )
                        },
                        highlight = { Highlight.Default },
                        shadow = { Shadow.Default }
                    )
                    .background(Color(0xB30B0C10), shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Настройка прокси (HTTP)", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it.trim() },
                        label = { Text("IP / Хост") },
                        singleLine = true,
                        modifier = Modifier.weight(1.7f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = port,
                        onValueChange = { port = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Порт") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Логин") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Пароль") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }

                Text("Использовать прокси для:", color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Medium)

                listOf(
                    Triple("Telegram-бота", useTg, { v: Boolean -> useTg = v }),
                    Triple("Поиска лидов (карта / Overpass)", useSearch, { v: Boolean -> useSearch = v }),
                    Triple("Оценки и аудита сайтов", useAudit, { v: Boolean -> useAudit = v })
                ).forEach { (label, checked, onToggle) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .clickable { onToggle(!checked) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (checked) Color.White else Color.Transparent)
                                .border(1.5.dp, Color.White.copy(alpha = if (checked) 1f else 0.4f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (checked) {
                                Text("✓", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(label, color = Color.White, fontSize = 13.sp)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onSave(ProxyConfig()) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White)
                    ) {
                        Text("Отключить", fontSize = 13.sp)
                    }
                    Button(
                        onClick = {
                            onSave(
                                ProxyConfig(
                                    host = host,
                                    port = port,
                                    username = username,
                                    password = password,
                                    useForTelegram = useTg,
                                    useForSearch = useSearch,
                                    useForAudit = useAudit
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                    ) {
                        Text("Сохранить", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
