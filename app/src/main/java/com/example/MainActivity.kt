package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: MainViewModel = viewModel()) {
    val currentTab by viewModel.currentTab.collectAsState()
    
    // Pulse animation for Nothing OS red indicators
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_anim")
    val redPulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "red_dot"
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NothingBottomBar(
                currentTab = currentTab,
                onTabSelected = { viewModel.selectTab(it) },
                pulseAlpha = redPulseAlpha
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header panel in signature Nothing style
            NothingHeader(pulseAlpha = redPulseAlpha)

            // Dynamic screens
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (currentTab) {
                    MenuTab.DIAGNOSTICS -> DiagnosticsScreen(viewModel = viewModel)
                    MenuTab.ATMOS_SOUNDSTAGE -> AtmosSoundstageScreen(viewModel = viewModel)
                    MenuTab.VISION_THEATRE -> VisionTheatreScreen(viewModel = viewModel)
                    MenuTab.GLYPH_SYNC -> GlyphSyncScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun NothingHeader(pulseAlpha: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .drawBehind {
                // Bottom dotted line border
                val pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 8f), 0f)
                drawLine(
                    color = Color(0xFF2E2E2E),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2f,
                    pathEffect = pathEffect
                )
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Nothing Phone dot-matrix simulation style header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "GLYPH DOLBY",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    modifier = Modifier.testTag("app_header_title")
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Red glowing indicator dot
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = pulseAlpha))
                )
            }

            Box(
                modifier = Modifier
                    .border(1.dp, Color(0xFF3E3E3E), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "LAB SEC. // 03",
                    color = Color(0xFFA0A0A0),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "ATMOS SOUNDSTAGE & VISION CALIBRATION SYSTEM",
            color = Color(0xFF707070),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun NothingBottomBar(
    currentTab: MenuTab,
    onTabSelected: (MenuTab) -> Unit,
    pulseAlpha: Float
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF070707))
            .drawBehind {
                // Top dotted border
                val pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 8f), 0f)
                drawLine(
                    color = Color(0xFF2E2E2E),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2f,
                    pathEffect = pathEffect
                )
            }
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                Triple(MenuTab.DIAGNOSTICS, Icons.Default.Info, "INFO"),
                Triple(MenuTab.ATMOS_SOUNDSTAGE, Icons.Default.Settings, "ATMOS"),
                Triple(MenuTab.VISION_THEATRE, Icons.Default.PlayArrow, "VISION"),
                Triple(MenuTab.GLYPH_SYNC, Icons.Default.Favorite, "GLYPH")
            )

            tabs.forEach { (tab, icon, label) ->
                val isSelected = currentTab == tab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("tab_${label.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF555555),
                            modifier = Modifier.size(24.dp)
                        )
                        if (isSelected) {
                            // Small red indicator dot hovering near icon
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-4).dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = pulseAlpha))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF555555),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// --------------------------------------------------------------------------
// SCREEN 1: DIAGNOSTICS SCREEN
// --------------------------------------------------------------------------
@Composable
fun DiagnosticsScreen(viewModel: MainViewModel) {
    val atmosStats by viewModel.atmosStats.collectAsState()
    val visionStats by viewModel.visionStats.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick summary tag
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InfoCard(
                title = "ATMOS SYSTEM",
                status = if (atmosStats?.hasDolbyAtmosDecoder == true) "READY" else "SIMULATED",
                statusColor = if (atmosStats?.hasDolbyAtmosDecoder == true) MaterialTheme.colorScheme.secondary else Color(0xFFFFCC00),
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                title = "VISION ENGINE",
                status = if (visionStats?.hasDolbyVisionHardwareSupport == true) "AVAILABLE" else "EMULATED",
                statusColor = if (visionStats?.hasDolbyVisionHardwareSupport == true) MaterialTheme.colorScheme.secondary else Color(0xFFFFCC00),
                modifier = Modifier.weight(1f)
            )
        }

        // Atmos details
        SectionContainer(title = "DOLBY ATMOS ENHANCEMENT") {
            DiagnosticsRow(name = "Hardware Decoder Found", value = if (atmosStats?.hasDolbyAtmosDecoder == true) "YES" else "NO (SIMULATOR FALLBACK)", isHighlighted = atmosStats?.hasDolbyAtmosDecoder == true)
            DiagnosticsRow(name = "System Spatialization Support", value = if (atmosStats?.hasSpatializerSupport == true) "READY" else "NOT DETECTED")
            DiagnosticsRow(name = "Spatializer State", value = atmosStats?.spatializerBehavior ?: "UNKNOWN")
            DiagnosticsRow(name = "Dolby Headtracking Support", value = if (atmosStats?.hasSpatializerHeadtracking == true) "READY" else "NOT COMPATIBLE")
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "REGISTERED HARDWARE AUDIO DECODERS:",
                color = Color(0xFF707070),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (atmosStats?.dolbyDecoderNames.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF151515))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "• No dedicated system audio codecs returned. Initializing generic AI Studio stereo output mixer.",
                        color = Color(0xFFA0A0A0),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                atmosStats?.dolbyDecoderNames?.forEach { decoder ->
                    Text(
                        text = "• $decoder",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }

        // Vision details
        SectionContainer(title = "DOLBY VISION HDR CALIBRATION") {
            DiagnosticsRow(name = "Hardware Vision Processor", value = if (visionStats?.hasDolbyVisionHardwareSupport == true) "CERTIFIED" else "SIMULATED", isHighlighted = visionStats?.hasDolbyVisionHardwareSupport == true)
            DiagnosticsRow(
                name = "Supported Display HDR Modes", 
                value = visionStats?.supportedHdrTypes?.joinToString(", ") ?: "SDR"
            )
            DiagnosticsRow(name = "Peak Display Brightness", value = "${visionStats?.maxLuminanceNits?.toInt()} Nits")
            DiagnosticsRow(name = "Display Noise Floor", value = "${visionStats?.minLuminanceNits} Nits")
            DiagnosticsRow(name = "Sustained Peak Light Level", value = "${visionStats?.averageLuminanceNits?.toInt()} Nits")
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "REGISTERED HARDWARE VISION DECODERS:",
                color = Color(0xFF707070),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (visionStats?.dolbyVisionDecoders.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF151515))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "• No dedicated video codec returned. Enforcing software luma mapping rendering.",
                        color = Color(0xFFA0A0A0),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                visionStats?.dolbyVisionDecoders?.forEach { decoder ->
                    Text(
                        text = "• $decoder",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "SUPPORTED TONE-MAPPING PROFILES:",
                color = Color(0xFF707070),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            visionStats?.profilesSupported?.forEach { profile ->
                Text(
                    text = "• $profile",
                    color = Color(0xFFA0A0A0),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
            }
        }
    }
}

// --------------------------------------------------------------------------
// SCREEN 2: ATMOS 3D SOUNDSTAGE SCREEN
// --------------------------------------------------------------------------
@Composable
fun AtmosSoundstageScreen(viewModel: MainViewModel) {
    val x by viewModel.spatialX.collectAsState()
    val y by viewModel.spatialY.collectAsState()
    val isPlaying by viewModel.isAudioPlaying.collectAsState()
    val speakers by viewModel.speakers.collectAsState()
    val spectrum by viewModel.audioSpectrum.collectAsState()

    var stageSize by remember { mutableStateOf(IntSize.Zero) }
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top soundstage grid card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF0F0F0F), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF222222), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header of panel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "3D SOUNDSTAGE CONTROL",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "ACTIVE CHANNELS: 11.1",
                        color = secondaryColor,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                // The Soundstage Grid Canvas where elements are rendered
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFF070707), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                        .onSizeChanged { stageSize = it }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                // Coordinate mapping from offset back to -1..1 relative coordinates
                                if (stageSize.width > 0 && stageSize.height > 0) {
                                    val newRelativeX =
                                        ((change.position.x - stageSize.width / 2f) / (stageSize.width / 2f)).coerceIn(
                                            -1f,
                                            1f
                                        )
                                    val newRelativeY =
                                        ((change.position.y - stageSize.height / 2f) / (stageSize.height / 2f)).coerceIn(
                                            -1f,
                                            1f
                                        )
                                    viewModel.updateSpatialTarget(newRelativeX, newRelativeY)
                                }
                            }
                        }
                ) {
                    val containerWidth = maxWidth
                    val containerHeight = maxHeight

                    // Canvas for static rings, crosshairs, grid dots, and speaker glows/dots
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw dot matrix grid background on soundstage
                        val cols = 8
                        val rows = 8
                        for (c in 1 until cols) {
                            for (r in 1 until rows) {
                                drawCircle(
                                    color = Color(0xFF1D1D1D),
                                    radius = 1.5f,
                                    center = Offset(size.width / cols * c, size.height / rows * r)
                                )
                            }
                        }

                        // Draw central dynamic speaker dispersion rings
                        drawCircle(
                            color = Color(0xFF222222),
                            radius = size.width * 0.25f,
                            center = Offset(size.width / 2, size.height / 2),
                            style = Stroke(
                                width = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f)
                            )
                        )
                        drawCircle(
                            color = Color(0xFF222222),
                            radius = size.width * 0.4f,
                            center = Offset(size.width / 2, size.height / 2),
                            style = Stroke(
                                width = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f)
                            )
                        )

                        // Crosshair intersection
                        drawLine(
                            color = Color(0xFF1A1A1A),
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = Color(0xFF1A1A1A),
                            start = Offset(0f, size.height / 2),
                            end = Offset(size.width, size.height / 2),
                            strokeWidth = 1f
                        )

                        // Render speaker glows & physical dots
                        speakers.forEach { speaker ->
                            val leftPercent = (speaker.xIndex + 1f) / 2f
                            val topPercent = (speaker.yIndex + 1f) / 2f

                            val isOverhead = speaker.isOverhead
                            val glowingColor = if (isOverhead) Color(0xFF00FFCC) else secondaryColor
                            val scaleGlow = speaker.currentIntensity

                            val px = size.width * leftPercent
                            val py = size.height * topPercent

                            // Glow radiating background based on channel audio presence
                            if (scaleGlow > 0.02f) {
                                drawCircle(
                                    color = glowingColor.copy(alpha = scaleGlow * 0.25f),
                                    radius = 14.dp.toPx() + scaleGlow * 15.dp.toPx(),
                                    center = Offset(px, py)
                                )
                            }

                            // Draw physical speaker dots
                            drawCircle(
                                color = if (scaleGlow > 0.1f) glowingColor else Color(0xFF3A3A3A),
                                radius = if (isOverhead) 4.dp.toPx() else 6.dp.toPx(),
                                center = Offset(px, py)
                            )
                        }

                        // Panning Cursor (Glowing Red Dot)
                        val cursorLeft = (x + 1f) / 2f
                        val cursorTop = (y + 1f) / 2f
                        val cx = size.width * cursorLeft
                        val cy = size.height * cursorTop

                        // Outer cross rings
                        drawCircle(
                            color = secondaryColor.copy(alpha = 0.15f),
                            radius = 24.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = secondaryColor.copy(alpha = 0.5f),
                            radius = 10.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx())
                        )
                        // Core dot
                        drawCircle(
                            color = secondaryColor,
                            radius = 4.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }

                    // Centered Listener Avatar
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E1E1E))
                            .border(1.dp, Color(0xFF444444), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Spatialized Listener",
                            tint = Color.LightGray,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    // Render tiny speaker abbreviation labels using Modifier.offset safely
                    speakers.forEach { speaker ->
                        val leftPercent = (speaker.xIndex + 1f) / 2f
                        val topPercent = (speaker.yIndex + 1f) / 2f

                        val textXOffset = containerWidth * leftPercent - 10.dp
                        val textYOffset = containerHeight * topPercent - 20.dp

                        Text(
                            text = speaker.abbreviation,
                            color = if (speaker.currentIntensity > 0.1f) Color.White else Color(0xFF6B6B6B),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .offset(
                                    x = textXOffset,
                                    y = textYOffset
                                )
                        )
                    }
                }
            }
        }

        // Bottom playback and frequency spectrum block
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F0F0F), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF222222), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Playback bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isPlaying) "ATMOS FIELD: RENDERING" else "ATMOS FIELD: IDLE",
                            color = if (isPlaying) secondaryColor else Color(0xFFA0A0A0),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "3D Coordinate: (${String.format("%.2f", x)}, ${String.format("%.2f", y)})",
                            color = Color(0xFF606060),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Main play/pause trigger with fully accessible 48dp touch target and custom design Pause (no unresolved Pause icon!)
                    IconButton(
                        onClick = { viewModel.toggleAudioPlayback() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("playback_button")
                            .clip(CircleShape)
                            .background(if (isPlaying) Color.White else Color(0xFF222222))
                    ) {
                        if (isPlaying) {
                            // Custom rendered pause columns that avoids compiling external extended icons!
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.width(3.dp).height(14.dp).background(Color.Black))
                                Box(modifier = Modifier.width(3.dp).height(14.dp).background(Color.Black))
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play demo track",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Dot-matrix visualizer bands
                val barSecondaryColor = secondaryColor
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(Color(0xFF070707), RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val bandNames = listOf("SUB", "BASS", "MID", "HIMID", "TREBLE")
                    
                    bandNames.forEachIndexed { index, name ->
                        val amp = spectrum.getOrElse(index) { 0f }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                name, 
                                color = Color(0xFF606060), 
                                fontSize = 8.sp, 
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            
                            // Dot grid block indicating volume level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(14.dp)
                                    .drawBehind {
                                        val dotsCount = 5
                                        val dotW = size.width / dotsCount
                                        val activeLimit = (amp * dotsCount).toInt()

                                        for (i in 0 until dotsCount) {
                                            val isActive = i <= activeLimit
                                            drawRect(
                                                color = if (isActive) barSecondaryColor else Color(0xFF1E1E1E),
                                                topLeft = Offset(i * dotW + 1.dp.toPx(), 2.dp.toPx()),
                                                size = androidx.compose.ui.geometry.Size((dotW - 3.dp.toPx()).coerceAtLeast(1.dp.toPx()), size.height - 4.dp.toPx())
                                            )
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------------
// SCREEN 3: VISION INTEGRATED CALIBRATION & THEATRE
// --------------------------------------------------------------------------
@Composable
fun VisionTheatreScreen(viewModel: MainViewModel) {
    val selectedIndex by viewModel.selectedSceneIndex.collectAsState()
    val contrastBy by viewModel.visionContrastEnhanced.collectAsState()
    val dynamicLuminance by viewModel.visionDynamicLuminance.collectAsState()
    val maxCll by viewModel.liveMaxCLL.collectAsState()
    val maxFall by viewModel.liveMaxFALL.collectAsState()

    val currentScene = viewModel.scenes.getOrNull(selectedIndex) ?: viewModel.scenes.first()
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // Virtual Dolby Vision display surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color(0xFF070707), RoundedCornerShape(16.dp))
                .border(2.dp, Color(0xFF222222), RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
        ) {
            // Simulated video canvas drawing
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Drawing high contrast glowing cosmic background
                        val primaryColor = Color(currentScene.primaryColorHex)
                        
                        // Radiating glow simulation representing HDR bright spot
                        val brush = Brush.radialGradient(
                            colors = if (contrastBy) {
                                // Full ultra wide dynamicrange mapping
                                listOf(
                                    primaryColor.copy(alpha = dynamicLuminance * 1.0f),
                                    primaryColor.copy(alpha = dynamicLuminance * 0.45f),
                                    Color.Black
                                )
                            } else {
                                // Flat compressed non-HDR SDR mapping
                                listOf(
                                    primaryColor.copy(alpha = 0.4f),
                                    primaryColor.copy(alpha = 0.15f),
                                    Color(0xFF1A1A1A)
                                )
                            },
                            center = Offset(size.width / 2f + sin(dynamicLuminance * 5) * 60f, size.height / 2f),
                            radius = if (contrastBy) {
                                size.width * (0.15f + 0.35f * dynamicLuminance)
                            } else {
                                size.width * 0.3f
                            }
                        )
                        drawRect(brush = brush)

                        // If dynamic contrast is active, draw a brilliant horizon bloom
                        if (contrastBy) {
                            drawCircle(
                                color = Color.White.copy(alpha = dynamicLuminance * 0.9f),
                                radius = size.height * 0.1f * dynamicLuminance,
                                center = Offset(size.width / 2f + sin(dynamicLuminance * 5) * 60f, size.height / 2f)
                            )
                        }

                        // Outline overlay showing SDR vs Dolby Vision side-by-side dividing wire
                        drawLine(
                            color = Color(0xFF3E3E3E),
                            start = Offset(size.width / 2, 0f),
                            end = Offset(size.width / 2, size.height),
                            strokeWidth = 1.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 10f), 0f)
                        )
                    }
            )

            // Side-by-Side Label Overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "SDR PREVIEW (8-bit)",
                    color = Color.LightGray.copy(alpha = 0.6f),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )

                Text(
                    "DOLBY VISION MASTER (12-bit)",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(secondaryColor.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // Real-time Metadata Box Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(6.dp))
                    .border(1.dp, Color(0xFF222222), RoundedCornerShape(6.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = "DVB METADATA (PROFILE 5):",
                    color = secondaryColor,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "MaxCLL:  $maxCll nits",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "MaxFALL: $maxFall nits",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Selected scene settings
        SectionContainer(title = "CURRENT FILM SCENE DECK") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                viewModel.scenes.forEachIndexed { idx, sc ->
                    val isSceneSelected = idx == selectedIndex
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSceneSelected) Color.White else Color(0xFF151515),
                                RoundedCornerShape(8.dp)
                            )
                            .border(1.dp, Color(0xFF2E2E2E), RoundedCornerShape(8.dp))
                            .clickable { viewModel.selectScene(idx) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = sc.title,
                            color = if (isSceneSelected) Color.Black else Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = currentScene.description,
                color = Color(0xFFA0A0A0),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 15.sp
            )
        }

        // Tuning parameters
        SectionContainer(title = "HARDWARE ENGINE PROCESSORS") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Dolby Vision Luma Mapping",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Applies local micro-contrast enhancement curves.",
                        color = Color(0xFF707070),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Switch(
                    checked = contrastBy,
                    onCheckedChange = { viewModel.toggleContrastEnhancement() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = secondaryColor,
                        uncheckedThumbColor = Color.DarkGray,
                        uncheckedTrackColor = Color(0xFF1A1A1A)
                    ),
                    modifier = Modifier.testTag("luma_switch")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Brightness bar info
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Render Contrast Ratio",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        if (contrastBy) "1,000,000:1 (HDR)" else "1,000:1 (SDR Standard)",
                        color = if (contrastBy) secondaryColor else Color.LightGray,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { if (contrastBy) dynamicLuminance else 0.4f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (contrastBy) secondaryColor else Color.DarkGray,
                    trackColor = Color(0xFF1A1A1A)
                )
            }
        }
    }
}

// --------------------------------------------------------------------------
// SCREEN 4: NOTHING PHONE 3 GLYPH SYNCHRONIZER
// --------------------------------------------------------------------------
@Composable
fun GlyphSyncScreen(viewModel: MainViewModel) {
    val syncMode by viewModel.glyphSyncMode.collectAsState()
    val brightness by viewModel.glyphBrightness.collectAsState()
    val glyphStates by viewModel.glyphStateArray.collectAsState()
    val isPlayingText by viewModel.isAudioPlaying.collectAsState()

    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // Glyphs back simulator panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(Color(0xFF0F0F0F), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF222222), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left instruction panel
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "NOTHING PHONE D-3",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "GLYPH SYNC MATRIX",
                        color = secondaryColor,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Text(
                        text = "The integrated system syncs Phone 3's backend Glyphs with high frequency Atmos sound waves and live Vision luminance.",
                        color = Color(0xFFA0A0A0),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 14.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF1D1D1D), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "STATUS: " + if (isPlayingText || syncMode == "VISION_SYNC" || syncMode == "DOT_PULSE") "STREAMS ENGAGED" else "AWAITING SOURCE",
                            color = if (isPlayingText || syncMode == "VISION_SYNC" || syncMode == "DOT_PULSE") Color(0xFF00FFCC) else Color(0xFFFFCC00),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Right panel rendering Nothing Phone back with canvas Glyph indicators
                val glyphSecondaryColor = secondaryColor
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                        .background(Color(0xFF050505), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF1F1F1F), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val w = size.width
                        val h = size.height

                        // Draw Phone physical silhouette outline
                        val phonePath = androidx.compose.ui.graphics.Path().apply {
                            moveTo(15.0f.dp.toPx(), 0f)
                            lineTo(w - 15.0f.dp.toPx(), 0f)
                            quadraticTo(w, 0f, w, 15.0f.dp.toPx())
                            lineTo(w, h - 15.0f.dp.toPx())
                            quadraticTo(w, h, w - 15.0f.dp.toPx(), h)
                            lineTo(15.0f.dp.toPx(), h)
                            quadraticTo(0f, h, 0f, h - 15.0f.dp.toPx())
                            lineTo(0f, 15.0f.dp.toPx())
                            quadraticTo(0f, 0f, 15.0f.dp.toPx(), 0f)
                            close()
                        }
                        drawPath(
                            path = phonePath,
                            color = Color(0xFF222222),
                            style = Stroke(width = 2.0f.dp.toPx())
                        )

                        // 11 Physical Glyph LED Strips simulated on drawing:
                        // Strip 0,1: Dual camera rings
                        val ringActiveVal0 = glyphStates.getOrElse(0) { 0f }
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f + ringActiveVal0 * 0.88f),
                            radius = 11.0f.dp.toPx(),
                            center = Offset(24.0f.dp.toPx(), 26.0f.dp.toPx()),
                            style = Stroke(width = if (ringActiveVal0 > 0.05f) 3.5f.dp.toPx() else 1.8f.dp.toPx())
                        )

                        val ringActiveVal1 = glyphStates.getOrElse(1) { 0f }
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f + ringActiveVal1 * 0.88f),
                            radius = 11.0f.dp.toPx(),
                            center = Offset(24.0f.dp.toPx(), 54.0f.dp.toPx()),
                            style = Stroke(width = if (ringActiveVal1 > 0.05f) 3.5f.dp.toPx() else 1.8f.dp.toPx())
                        )

                        // Strip 2,3,4: Central diagonal spiral ticks
                        val cActiveVal2 = glyphStates.getOrElse(2) { 0f }
                        drawLine(
                            color = Color.White.copy(alpha = 0.1f + cActiveVal2 * 0.9f),
                            start = Offset(cx - 8.0f.dp.toPx(), cy - 25.0f.dp.toPx()),
                            end = Offset(cx + 8.0f.dp.toPx(), cy - 25.0f.dp.toPx()),
                            strokeWidth = if (cActiveVal2 > 0.1f) 3.5f.dp.toPx() else 1.5f.dp.toPx()
                        )

                        val cActiveVal3 = glyphStates.getOrElse(3) { 0f }
                        val arcRadius = 18.0f.dp.toPx()
                        drawArc(
                            color = Color.White.copy(alpha = 0.1f + cActiveVal3 * 0.9f),
                            startAngle = 180f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(cx - arcRadius, cy - arcRadius),
                            size = androidx.compose.ui.geometry.Size(arcRadius * 2f, arcRadius * 2f),
                            style = Stroke(width = if (cActiveVal3 > 0.1f) 3.5f.dp.toPx() else 1.5f.dp.toPx())
                        )

                        // Strip 4: Central lower tick
                        val cActiveVal4 = glyphStates.getOrElse(4) { 0f }
                        drawLine(
                            color = Color.White.copy(alpha = 0.1f + cActiveVal4 * 0.9f),
                            start = Offset(cx - 10.0f.dp.toPx(), cy + 15.0f.dp.toPx()),
                            end = Offset(cx + 10.0f.dp.toPx(), cy + 20.0f.dp.toPx()),
                            strokeWidth = if (cActiveVal4 > 0.1f) 3.5f.dp.toPx() else 1.5f.dp.toPx()
                        )

                        // Strip 5,6,7: Corner diagonal ticks
                        val activeVal5 = glyphStates.getOrElse(5) { 0f }
                        drawLine(
                            color = Color.White.copy(alpha = 0.1f + activeVal5 * 0.9f),
                            start = Offset(w - 18.0f.dp.toPx(), 22.0f.dp.toPx()),
                            end = Offset(w - 6.0f.dp.toPx(), 34.0f.dp.toPx()),
                            strokeWidth = if (activeVal5 > 0.1f) 3.5f.dp.toPx() else 1.5f.dp.toPx()
                        )

                        val activeVal6 = glyphStates.getOrElse(6) { 0f }
                        drawLine(
                            color = Color.White.copy(alpha = 0.1f + activeVal6 * 0.9f),
                            start = Offset(6.0f.dp.toPx(), h - 45.0f.dp.toPx()),
                            end = Offset(18.0f.dp.toPx(), h - 45.0f.dp.toPx()),
                            strokeWidth = if (activeVal6 > 0.1f) 3.5f.dp.toPx() else 1.5f.dp.toPx()
                        )

                        // Strip 7: Camera flash tick
                        val activeVal7 = glyphStates.getOrElse(7) { 0f }
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f + activeVal7 * 0.88f),
                            radius = 3.0f.dp.toPx(),
                            center = Offset(w - 12.0f.dp.toPx(), 14.0f.dp.toPx())
                        )

                        // Strip 8,9: Bottom charging meter LED bar (segmented bar line indicator)
                        val activeVal8 = glyphStates.getOrElse(8) { 0f }
                        drawLine(
                            color = Color.White.copy(alpha = 0.1f + activeVal8 * 0.9f),
                            start = Offset(cx - 14.0f.dp.toPx(), h - 14.0f.dp.toPx()),
                            end = Offset(cx - 3.0f.dp.toPx(), h - 14.0f.dp.toPx()),
                            strokeWidth = if (activeVal8 > 0.1f) 3.0f.dp.toPx() else 1.5f.dp.toPx()
                        )

                        val activeVal9 = glyphStates.getOrElse(9) { 0f }
                        drawLine(
                            color = Color.White.copy(alpha = 0.1f + activeVal9 * 0.9f),
                            start = Offset(cx + 3.0f.dp.toPx(), h - 14.0f.dp.toPx()),
                            end = Offset(cx + 14.0f.dp.toPx(), h - 14.0f.dp.toPx()),
                            strokeWidth = if (activeVal9 > 0.1f) 3.0f.dp.toPx() else 1.5f.dp.toPx()
                        )

                        // Strip 10: Nothing indicator Red LED point
                        val activeVal10 = glyphStates.getOrElse(10) { 0f }
                        drawCircle(
                            color = glyphSecondaryColor.copy(alpha = 0.15f + activeVal10 * 0.85f),
                            radius = 2.0f.dp.toPx(),
                            center = Offset(w - 12.0f.dp.toPx(), h - 28.0f.dp.toPx())
                        )
                    }
                }
            }
        }

        // Configuration tuning card
        SectionContainer(title = "GLYPH SYNC SECTOR CONTROLS") {
            Text(
                "SELECT INPUT LINK STAGE:",
                color = Color(0xFF707070),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modes = listOf(
                    "ATMOS_SYNC" to "Atmos Waves",
                    "VISION_SYNC" to "Vision Luma",
                    "DOT_PULSE" to "Phone Pulse"
                )

                modes.forEach { (modeCode, modeLabel) ->
                    val isModeSelected = syncMode == modeCode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isModeSelected) secondaryColor else Color(0xFF151515),
                                RoundedCornerShape(8.dp)
                            )
                            .border(1.dp, Color(0xFF282828), RoundedCornerShape(8.dp))
                            .clickable { viewModel.setGlyphSyncMode(modeCode) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = modeLabel,
                            color = if (isModeSelected) MaterialTheme.colorScheme.onSecondary else Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Brightness slider with accessible layout padding
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "LED Master Intensity",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        "${(brightness * 100).toInt()}%",
                        color = secondaryColor,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Slider(
                    value = brightness,
                    onValueChange = { viewModel.setGlyphBrightness(it) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = secondaryColor,
                        inactiveTrackColor = Color(0xFF1E1E1E)
                    ),
                    modifier = Modifier.testTag("brightness_slider")
                )
            }
        }
    }
}

// --------------------------------------------------------------------------
// DIAGNOSTIC CORE HELPER COMPONENTS (NOTHING STYLE)
// --------------------------------------------------------------------------

@Composable
fun SectionContainer(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)),
        border = BorderStroke(1.dp, Color(0xFF222222)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            HorizontalDivider(color = Color(0xFF222222), thickness = 1.dp)
            content()
        }
    }
}

@Composable
fun DiagnosticsRow(
    name: String,
    value: String,
    isHighlighted: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            color = Color(0xFFA0A0A0),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = if (isHighlighted) MaterialTheme.colorScheme.secondary else Color.White,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    status: String,
    statusColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F0F)),
        border = BorderStroke(1.dp, Color(0xFF222222)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = title,
                color = Color(0xFF707070),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = status,
                color = statusColor,
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
