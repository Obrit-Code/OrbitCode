package com.geolead.hunter

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private object MapTileCache {
    val memory = object : LruCache<String, Bitmap>(220) {}
    val darkInvertFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                -0.88f, 0f, 0f, 0f, 235f,
                0f, -0.88f, 0f, 0f, 235f,
                0f, 0f, -0.84f, 0f, 240f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
}

fun Modifier.jellyGlassPress(onClick: () -> Unit): Modifier = composed {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val pullX = remember { Animatable(0f) }
    val pullY = remember { Animatable(0f) }
    var isPulled by remember { mutableStateOf(false) }

    val sX by animateFloatAsState(
        targetValue = if (isPulled) (1.08f + (kotlin.math.abs(pullX.value) / 220f).coerceAtMost(0.14f)) else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "jellyX"
    )
    val sY by animateFloatAsState(
        targetValue = if (isPulled) (1.08f + (kotlin.math.abs(pullY.value) / 220f).coerceAtMost(0.14f)) else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "jellyY"
    )

    this
        .graphicsLayer {
            translationX = pullX.value * 0.22f
            translationY = pullY.value * 0.22f
            scaleX = sX
            scaleY = sY
        }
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
                onDragStart = { isPulled = true },
                onDrag = { change, dragAmount ->
                    change.consume()
                    scope.launch {
                        pullX.snapTo((pullX.value + dragAmount.x).coerceIn(-50f, 50f))
                        pullY.snapTo((pullY.value + dragAmount.y).coerceIn(-50f, 50f))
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
        }
}

@Composable
fun NativeInteractiveMapScreen(
    backdrop: LayerBackdrop,
    centerLat: Double,
    centerLon: Double,
    extraZones: List<Pair<Double, Double>>,
    radiusMeters: Int,
    leads: List<LeadItem>,
    isParsing: Boolean,
    onCenterChanged: (Double, Double) -> Unit,
    onAddExtraZone: (Double, Double) -> Unit,
    onClearExtraZones: () -> Unit,
    onRadiusChanged: (Int) -> Unit,
    onOpenLead: (LeadItem) -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val mapBackdrop = rememberLayerBackdrop()

    var viewLat by remember { mutableDoubleStateOf(centerLat) }
    var viewLon by remember { mutableDoubleStateOf(centerLon) }
    val zoomAnim = remember { Animatable(12f) }
    val zoomFloat = zoomAnim.value
    val zInt = floor(zoomFloat).toInt().coerceIn(3, 18)

    var mapStyle by remember { mutableStateOf("dark") } // dark | light | sat
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var showCustomRadiusDialog by remember { mutableStateOf(false) }
    var selectedMapLead by remember { mutableStateOf<LeadItem?>(null) }

    LaunchedEffect(centerLat, centerLon) {
        viewLat = centerLat
        viewLon = centerLon
    }

    val loadedTiles = remember { mutableStateMapOf<String, Bitmap>() }
    val tileSizePx = 256.0

    fun lonToWorldX(lon: Double, z: Double): Double = ((lon + 180.0) / 360.0) * 2.0.pow(z) * tileSizePx
    fun latToWorldY(lat: Double, z: Double): Double {
        val rad = Math.toRadians(lat.coerceIn(-85.05, 85.05))
        return (1.0 - asinh(tan(rad)) / PI) / 2.0 * 2.0.pow(z) * tileSizePx
    }
    fun worldXToLon(wx: Double, z: Double): Double = (wx / (2.0.pow(z) * tileSizePx)) * 360.0 - 180.0
    fun worldYToLat(wy: Double, z: Double): Double {
        val n = PI - 2.0 * PI * wy / (2.0.pow(z) * tileSizePx)
        return Math.toDegrees(atan(sinh(n)))
    }

    val centerWorldXInt = lonToWorldX(viewLon, zInt.toDouble())
    val centerWorldYInt = latToWorldY(viewLat, zInt.toDouble())
    val minTx = ((centerWorldXInt - canvasSize.width / 2.0) / tileSizePx).toInt() - 1
    val maxTx = ((centerWorldXInt + canvasSize.width / 2.0) / tileSizePx).toInt() + 1
    val minTy = ((centerWorldYInt - canvasSize.height / 2.0) / tileSizePx).toInt() - 1
    val maxTy = ((centerWorldYInt + canvasSize.height / 2.0) / tileSizePx).toInt() + 1
    val maxTileIdx = (1 shl zInt) - 1

    LaunchedEffect(mapStyle, zInt, minTx, maxTx, minTy, maxTy) {
        for (tx in minTx..maxTx) {
            for (ty in minTy..maxTy) {
                if (ty < 0 || ty > maxTileIdx) continue
                val wrappedTx = ((tx % (maxTileIdx + 1)) + (maxTileIdx + 1)) % (maxTileIdx + 1)
                val key = "${mapStyle}_${zInt}_${wrappedTx}_${ty}"
                if (loadedTiles.containsKey(key)) continue
                val cached = MapTileCache.memory.get(key)
                if (cached != null) {
                    loadedTiles[key] = cached
                    continue
                }
                scope.launch(Dispatchers.IO) {
                    val bmp = fetchTileBitmap(zInt, wrappedTx, ty, mapStyle)
                    if (bmp != null) {
                        MapTileCache.memory.put(key, bmp)
                        withContext(Dispatchers.Main) {
                            loadedTiles[key] = bmp
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090B10))
    ) {
        // 1. Smooth Native Slippy Map Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(mapBackdrop)
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val curZ = zoomAnim.value.toDouble()
                        val curWx = lonToWorldX(viewLon, curZ) - dragAmount.x
                        val curWy = latToWorldY(viewLat, curZ) - dragAmount.y
                        viewLon = worldXToLon(curWx, curZ).coerceIn(-179.9, 179.9)
                        viewLat = worldYToLat(curWy, curZ).coerceIn(-85.0, 85.0)
                    }
                }
                .pointerInput(canvasSize, leads) {
                    detectTapGestures { tapOffset ->
                        val curZ = zoomAnim.value.toDouble()
                        val cWx = lonToWorldX(viewLon, curZ)
                        val cWy = latToWorldY(viewLat, curZ)
                        val w = canvasSize.width.toDouble()
                        val h = canvasSize.height.toDouble()

                        val hitLead = leads.minByOrNull { lead ->
                            val lx = (lonToWorldX(lead.lon, curZ) - cWx + w / 2.0).toFloat()
                            val ly = (latToWorldY(lead.lat, curZ) - cWy + h / 2.0).toFloat()
                            hypot(tapOffset.x - lx, tapOffset.y - ly)
                        }?.takeIf { lead ->
                            val lx = (lonToWorldX(lead.lon, curZ) - cWx + w / 2.0).toFloat()
                            val ly = (latToWorldY(lead.lat, curZ) - cWy + h / 2.0).toFloat()
                            hypot(tapOffset.x - lx, tapOffset.y - ly) <= 38f
                        }

                        if (hitLead != null) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedMapLead = hitLead
                        } else {
                            selectedMapLead = null
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val tapWx = cWx - w / 2.0 + tapOffset.x
                            val tapWy = cWy - h / 2.0 + tapOffset.y
                            val newLat = worldYToLat(tapWy, curZ).coerceIn(-85.0, 85.0)
                            val newLon = worldXToLon(tapWx, curZ).coerceIn(-179.9, 179.9)
                            onCenterChanged(newLat, newLon)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val curZ = zoomFloat.toDouble()
            val cWx = lonToWorldX(viewLon, curZ)
            val cWy = latToWorldY(viewLat, curZ)
            val fracScale = 2.0.pow(curZ - zInt)
            val scaledTile = tileSizePx * fracScale
            val cWxInt = lonToWorldX(viewLon, zInt.toDouble())
            val cWyInt = latToWorldY(viewLat, zInt.toDouble())

            val gridStep = 64f
            var gx = 0f
            while (gx < w) {
                drawLine(Color.White.copy(alpha = 0.04f), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += gridStep
            }
            var gy = 0f
            while (gy < h) {
                drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, gy), Offset(w, gy), 1f)
                gy += gridStep
            }

            val tileFilter = if (mapStyle == "dark") MapTileCache.darkInvertFilter else null
            for (tx in minTx..maxTx) {
                for (ty in minTy..maxTy) {
                    if (ty < 0 || ty > maxTileIdx) continue
                    val wrappedTx = ((tx % (maxTileIdx + 1)) + (maxTileIdx + 1)) % (maxTileIdx + 1)
                    val key = "${mapStyle}_${zInt}_${wrappedTx}_${ty}"
                    val bmp = loadedTiles[key] ?: continue
                    val screenX = ((tx * tileSizePx - cWxInt) * fracScale + w / 2.0).roundToInt()
                    val screenY = ((ty * tileSizePx - cWyInt) * fracScale + h / 2.0).roundToInt()
                    val sz = scaledTile.roundToInt() + 2
                    drawImage(
                        image = bmp.asImageBitmap(),
                        dstOffset = IntOffset(screenX, screenY),
                        dstSize = IntSize(sz, sz),
                        colorFilter = tileFilter
                    )
                }
            }

            val selWx = lonToWorldX(centerLon, curZ)
            val selWy = latToWorldY(centerLat, curZ)
            val selX = (selWx - cWx + w / 2.0).toFloat()
            val selY = (selWy - cWy + h / 2.0).toFloat()
            val metersPerPx = 156543.03392 * cos(Math.toRadians(centerLat)) / (2.0.pow(curZ))
            val radiusPx = (radiusMeters / metersPerPx).toFloat().coerceAtLeast(14f)

            drawCircle(
                color = Color(0xFFFA243C).copy(alpha = 0.14f),
                radius = radiusPx,
                center = Offset(selX, selY)
            )
            drawCircle(
                color = Color(0xFFFA243C).copy(alpha = 0.85f),
                radius = radiusPx,
                center = Offset(selX, selY),
                style = Stroke(width = 3f)
            )

            // Draw Extra Zones
            extraZones.forEach { (ezLat, ezLon) ->
                val ex = (lonToWorldX(ezLon, curZ) - cWx + w / 2.0).toFloat()
                val ey = (latToWorldY(ezLat, curZ) - cWy + h / 2.0).toFloat()
                drawCircle(color = Color(0xFF0A84FF).copy(alpha = 0.14f), radius = radiusPx, center = Offset(ex, ey))
                drawCircle(color = Color(0xFF0A84FF).copy(alpha = 0.85f), radius = radiusPx, center = Offset(ex, ey), style = Stroke(width = 2.5f))
                drawCircle(Color.White, radius = 10f, center = Offset(ex, ey))
                drawCircle(Color(0xFF0A84FF), radius = 7f, center = Offset(ex, ey))
            }

            leads.forEach { lead ->
                val lx = (lonToWorldX(lead.lon, curZ) - cWx + w / 2.0).toFloat()
                val ly = (latToWorldY(lead.lat, curZ) - cWy + h / 2.0).toFloat()
                val isSelected = selectedMapLead?.id == lead.id
                val pinColor = if (lead.leadPriority == "hot") Color(0xFFFA243C) else Color(0xFF10B981)
                drawCircle(Color.White, radius = if (isSelected) 15f else 10f, center = Offset(lx, ly))
                drawCircle(pinColor, radius = if (isSelected) 11f else 7.5f, center = Offset(lx, ly))
            }

            drawCircle(Color.White, radius = 13f, center = Offset(selX, selY))
            drawCircle(Color(0xFFFA243C), radius = 9f, center = Offset(selX, selY))
        }

        // 2. Smooth iOS Top Blur Header (Radius + Map Styles)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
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
                                0.68f to Color.Black,
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
                    .drawBackdrop(
                        backdrop = mapBackdrop,
                        shape = { RectangleShape },
                        effects = {
                            vibrancy()
                            blur(with(density) { 24.dp.toPx() })
                        }
                    )
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xBD06070B),
                            0.68f to Color(0x7706070B),
                            1.0f to Color.Transparent
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Территория поиска", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${"%.3f".format(centerLat)}, ${"%.3f".format(centerLon)}",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Radius Pills + "+" Custom
                val standardRadii = listOf(1500 to "1.5 км", 3000 to "3 км", 5000 to "5 км", 10000 to "10 км")
                val isCustom = standardRadii.none { it.first == radiusMeters }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    standardRadii.forEach { (r, lbl) ->
                        val active = radiusMeters == r
                        Box(
                            modifier = Modifier
                                .jellyGlassPress { onRadiusChanged(r) }
                                .drawBackdrop(
                                    backdrop = mapBackdrop,
                                    shape = { CircleShape },
                                    effects = {
                                        vibrancy()
                                        blur(with(density) { 4.dp.toPx() })
                                        lens(
                                            refractionHeight = with(density) { 10.dp.toPx() },
                                            refractionAmount = with(density) { 20.dp.toPx() }
                                        )
                                    },
                                    highlight = { Highlight.Default },
                                    shadow = null
                                )
                                .background(if (active) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.06f), CircleShape)
                                .padding(horizontal = 13.dp, vertical = 6.dp)
                        ) {
                            Text(
                                lbl,
                                color = if (active) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .jellyGlassPress { showCustomRadiusDialog = true }
                            .drawBackdrop(
                                backdrop = mapBackdrop,
                                shape = { CircleShape },
                                effects = {
                                    vibrancy()
                                    blur(with(density) { 4.dp.toPx() })
                                    lens(
                                        refractionHeight = with(density) { 10.dp.toPx() },
                                        refractionAmount = with(density) { 20.dp.toPx() }
                                    )
                                },
                                highlight = { Highlight.Default },
                                shadow = null
                            )
                            .background(if (isCustom) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.06f), CircleShape)
                            .padding(horizontal = 13.dp, vertical = 6.dp)
                    ) {
                        Text(
                            if (isCustom) "${"%.1f".format(radiusMeters / 1000.0)} км" else "+",
                            color = if (isCustom) Color.Black else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Map Style Selector Pills + Multi-Zone (+ Зона)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("dark" to "Тёмная", "light" to "Светлая", "sat" to "Спутник").forEach { (key, lbl) ->
                        val active = mapStyle == key
                        Box(
                            modifier = Modifier
                                .jellyGlassPress { mapStyle = key }
                                .drawBackdrop(
                                    backdrop = mapBackdrop,
                                    shape = { CircleShape },
                                    effects = {
                                        vibrancy()
                                        blur(with(density) { 4.dp.toPx() })
                                        lens(
                                            refractionHeight = with(density) { 8.dp.toPx() },
                                            refractionAmount = with(density) { 16.dp.toPx() }
                                        )
                                    },
                                    highlight = { Highlight.Default },
                                    shadow = null
                                )
                                .background(if (active) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.06f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                lbl,
                                color = if (active) Color.Black else Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Add current view center as an extra search zone (up to 3)
                    Box(
                        modifier = Modifier
                            .jellyGlassPress { onAddExtraZone(viewLat, viewLon) }
                            .drawBackdrop(
                                backdrop = mapBackdrop,
                                shape = { CircleShape },
                                effects = {
                                    vibrancy()
                                    blur(with(density) { 4.dp.toPx() })
                                    lens(
                                        refractionHeight = with(density) { 8.dp.toPx() },
                                        refractionAmount = with(density) { 16.dp.toPx() }
                                    )
                                },
                                highlight = { Highlight.Default },
                                shadow = null
                            )
                            .background(Color(0xFF0A84FF).copy(alpha = 0.28f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            if (extraZones.isEmpty()) "+ Зона" else "+ Зона (${extraZones.size + 1})",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (extraZones.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .jellyGlassPress { onClearExtraZones() }
                                .drawBackdrop(
                                    backdrop = mapBackdrop,
                                    shape = { CircleShape },
                                    effects = {
                                        vibrancy()
                                        blur(with(density) { 4.dp.toPx() })
                                    },
                                    highlight = { Highlight.Default },
                                    shadow = null
                                )
                                .background(Color(0xFFF43F5E).copy(alpha = 0.28f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("Сброс", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 3. Right Liquid Glass Zoom Controls (+ / -) — jelly ONLY on the outer glass container!
        val zoomScope = rememberCoroutineScope()
        val zoomPullX = remember { Animatable(0f) }
        val zoomPullY = remember { Animatable(0f) }
        var zoomPulled by remember { mutableStateOf(false) }
        val zScaleX by animateFloatAsState(
            targetValue = if (zoomPulled) 1.08f else 1f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
            label = "zJellyX"
        )
        val zScaleY by animateFloatAsState(
            targetValue = if (zoomPulled) 1.08f else 1f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
            label = "zJellyY"
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 104.dp)
                .graphicsLayer {
                    translationX = zoomPullX.value * 0.2f
                    translationY = zoomPullY.value * 0.2f
                    scaleX = zScaleX
                    scaleY = zScaleY
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { zoomPulled = true },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            zoomScope.launch {
                                zoomPullX.snapTo((zoomPullX.value + dragAmount.x).coerceIn(-40f, 40f))
                                zoomPullY.snapTo((zoomPullY.value + dragAmount.y).coerceIn(-40f, 40f))
                            }
                        },
                        onDragEnd = {
                            zoomPulled = false
                            zoomScope.launch {
                                launch { zoomPullX.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)) }
                                launch { zoomPullY.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)) }
                            }
                        },
                        onDragCancel = {
                            zoomPulled = false
                            zoomScope.launch {
                                launch { zoomPullX.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)) }
                                launch { zoomPullY.animateTo(0f, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow)) }
                            }
                        }
                    )
                }
                .drawBackdrop(
                    backdrop = mapBackdrop,
                    shape = { RoundedCornerShape(18.dp) },
                    effects = {
                        vibrancy()
                        blur(with(density) { 4.dp.toPx() })
                        lens(
                            refractionHeight = with(density) { 14.dp.toPx() },
                            refractionAmount = with(density) { 28.dp.toPx() }
                        )
                    },
                    highlight = { Highlight.Default },
                    shadow = { Shadow.Default }
                )
                .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(18.dp))
        ) {
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch {
                        val target = (zoomAnim.targetValue + 1f).coerceAtMost(18f)
                        zoomAnim.animateTo(target, tween(280, easing = FastOutSlowInEasing))
                    }
                },
                modifier = Modifier.size(42.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Приблизить", tint = Color.White)
            }
            Box(Modifier.width(42.dp).height(1.dp).background(Color.White.copy(alpha = 0.16f)))
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch {
                        val target = (zoomAnim.targetValue - 1f).coerceAtLeast(3f)
                        zoomAnim.animateTo(target, tween(280, easing = FastOutSlowInEasing))
                    }
                },
                modifier = Modifier.size(42.dp)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Отдалить", tint = Color.White)
            }
        }

        // 4. Tapped Lead Summary Liquid Glass Card above bottom dock
        AnimatedVisibility(
            visible = selectedMapLead != null,
            enter = fadeIn(tween(220)) + slideInVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it / 2 }
            ),
            exit = fadeOut(tween(160)) + slideOutVertically(targetOffsetY = { it / 2 }),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, end = 66.dp, bottom = 104.dp)
        ) {
            val lead = selectedMapLead
            if (lead != null) {
                val shape = RoundedCornerShape(20.dp)
                val badgeText = when (lead.siteStatus) {
                    "dead_site" -> "Сайт не работает"
                    "social_only" -> "Только соцсеть"
                    "no_site" -> "Нет сайта"
                    else -> "${lead.siteScore}/100"
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .jellyGlassPress { onOpenLead(lead) }
                        .drawBackdrop(
                            backdrop = mapBackdrop,
                            shape = { shape },
                            effects = {
                                vibrancy()
                                blur(with(density) { 14.dp.toPx() })
                                lens(
                                    refractionHeight = with(density) { 12.dp.toPx() },
                                    refractionAmount = with(density) { 24.dp.toPx() }
                                )
                            },
                            highlight = { Highlight.Default },
                            shadow = { Shadow.Default }
                        )
                        .background(Color(0x990A0C12), shape)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            lead.name,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            badgeText,
                            color = if (lead.leadPriority == "hot") Color(0xFFF43F5E) else Color(0xFF30D158),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        "${lead.category} · ${lead.address}",
                        color = Color(0xFFA1A1AA),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            lead.phone.ifBlank { lead.website.ifBlank { "Открыть карточку" } },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("В лидах", color = Color(0xFFFA243C), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFFFA243C), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // 5. Liquid Glass Custom Radius Dialog (up to 150 km)
        AnimatedVisibility(
            visible = showCustomRadiusDialog,
            enter = fadeIn(tween(200)) + slideInVertically(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it / 4 }
            ),
            exit = fadeOut(tween(160)) + slideOutVertically(targetOffsetY = { it / 4 })
        ) {
            CustomRadiusGlassDialog(
                backdrop = mapBackdrop,
                currentKm = (radiusMeters / 1000.0),
                onApply = { km ->
                    onRadiusChanged((km * 1000.0).roundToInt().coerceIn(200, 150_000))
                    showCustomRadiusDialog = false
                },
                onDismiss = { showCustomRadiusDialog = false }
            )
        }
    }
}

@Composable
private fun CustomRadiusGlassDialog(
    backdrop: LayerBackdrop,
    currentKm: Double,
    onApply: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    val density = LocalDensity.current
    var text by remember { mutableStateOf(if (currentKm >= 1.0) "${currentKm.toInt()}" else "$currentKm") }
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
                .fillMaxWidth(0.86f)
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Свой радиус поиска", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("Введите расстояние в километрах (до 150 км)", color = Color(0xFF8E8E93), fontSize = 12.sp)
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Километры (1 – 150)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White)
                ) {
                    Text("Отмена", fontSize = 13.sp)
                }
                Button(
                    onClick = {
                        val km = (text.toDoubleOrNull() ?: 3.0).coerceIn(0.2, 150.0)
                        onApply(km)
                    },
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                ) {
                    Text("Применить", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun fetchTileBitmap(z: Int, x: Int, y: Int, mapStyle: String): Bitmap? {
    val urls = when (mapStyle) {
        "sat" -> listOf(
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x"
        )
        else -> listOf(
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/$z/$y/$x",
            "https://tile.openstreetmap.org/$z/$x/$y.png"
        )
    }
    for (u in urls) {
        try {
            val conn = (URL(u).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "GeoLead/2.3 (Android)")
            }
            if (conn.responseCode == 200) {
                val bmp = conn.inputStream.use { BitmapFactory.decodeStream(it) }
                conn.disconnect()
                if (bmp != null) return bmp
            } else {
                conn.disconnect()
            }
        } catch (_: Exception) {
        }
    }
    return null
}
