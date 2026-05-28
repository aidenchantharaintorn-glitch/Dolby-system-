package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

enum class MenuTab {
    DIAGNOSTICS,
    ATMOS_SOUNDSTAGE,
    VISION_THEATRE,
    GLYPH_SYNC
}

data class SpeakerChannel(
    val name: String,
    val abbreviation: String,
    val xIndex: Float, // relative layout position -1 to 1
    val yIndex: Float, // relative layout position -1 to 1
    val isOverhead: Boolean = false,
    val currentIntensity: Float = 0f
)

data class VideoScene(
    val title: String,
    val description: String,
    val defaultMaxCLL: Int,
    val defaultMaxFALL: Int,
    val primaryColorHex: Long
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _currentTab = MutableStateFlow(MenuTab.DIAGNOSTICS)
    val currentTab: StateFlow<MenuTab> = _currentTab.asStateFlow()

    // Diagnostics State
    private val _atmosStats = MutableStateFlow<AtmosStats?>(null)
    val atmosStats: StateFlow<AtmosStats?> = _atmosStats.asStateFlow()

    private val _visionStats = MutableStateFlow<VisionStats?>(null)
    val visionStats: StateFlow<VisionStats?> = _visionStats.asStateFlow()

    // 3D Atmos Soundstage State
    private val _spatialX = MutableStateFlow(0f) // -1.0 to 1.0
    val spatialX: StateFlow<Float> = _spatialX.asStateFlow()

    private val _spatialY = MutableStateFlow(0f) // -1.0 to 1.0
    val spatialY: StateFlow<Float> = _spatialY.asStateFlow()

    private val _isAudioPlaying = MutableStateFlow(false)
    val isAudioPlaying: StateFlow<Boolean> = _isAudioPlaying.asStateFlow()

    private val _speakers = MutableStateFlow<List<SpeakerChannel>>(emptyList())
    val speakers: StateFlow<List<SpeakerChannel>> = _speakers.asStateFlow()

    // Real-time Audio Spectrum bands (Sub-bass, Bass, Mid, Hi-Mid, Treble)
    private val _audioSpectrum = MutableStateFlow(listOf(0f, 0f, 0f, 0f, 0f))
    val audioSpectrum: StateFlow<List<Float>> = _audioSpectrum.asStateFlow()

    // Dolby Vision Theatre state
    private val _selectedSceneIndex = MutableStateFlow(0)
    val selectedSceneIndex: StateFlow<Int> = _selectedSceneIndex.asStateFlow()

    private val _visionContrastContrastEnhanced = MutableStateFlow(true)
    val visionContrastEnhanced: StateFlow<Boolean> = _visionContrastContrastEnhanced.asStateFlow()

    private val _visionDynamicLuminance = MutableStateFlow(0.7f) // Simulated real-time HDR display luminance
    val visionDynamicLuminance: StateFlow<Float> = _visionDynamicLuminance.asStateFlow()

    private val _liveMaxCLL = MutableStateFlow(1000)
    val liveMaxCLL: StateFlow<Int> = _liveMaxCLL.asStateFlow()

    private val _liveMaxFALL = MutableStateFlow(400)
    val liveMaxFALL: StateFlow<Int> = _liveMaxFALL.asStateFlow()

    // Nothing Glyph sync parameters
    private val _glyphSyncMode = MutableStateFlow("ATMOS_SYNC") // ATMOS_SYNC, VISION_SYNC, DOT_PULSE
    val glyphSyncMode: StateFlow<String> = _glyphSyncMode.asStateFlow()

    private val _glyphBrightness = MutableStateFlow(0.8f) // 0 to 1
    val glyphBrightness: StateFlow<Float> = _glyphBrightness.asStateFlow()

    private val _glyphStateArray = MutableStateFlow(List(11) { 0f }) // 11 LED indicator strips on Nothing Phone 3
    val glyphStateArray: StateFlow<List<Float>> = _glyphStateArray.asStateFlow()

    private var renderJob: Job? = null
    private var progressTime = 0f

    val scenes = listOf(
        VideoScene("Neon Tokyo Night", "Challenging ultra-high contrast dark scenes with pulsing neon highlights and high specular bloom.", 1450, 680, 0xFFFF007F),
        VideoScene("Deep Space Supernova", "Dynamic cosmic display testing deep absolute blacks of OLED together with explosive 1000 nits emission.", 1600, 520, 0xFF7F00FF),
        VideoScene("Abyssal Trench Reef", "Micro-contrast rendering of bioluminescent corals in absolute dark marine depths.", 800, 150, 0xFF00FFCC),
        VideoScene("Golden Solar Wind", "Extremely high average frame illumination (high MaxFALL) to stress test display heat and sustain performance.", 1200, 950, 0xFFFFCC00)
    )

    init {
        loadDiagnostics()
        setupSpeakerGrid()
        startSimulationEngine()
    }

    fun selectTab(tab: MenuTab) {
        _currentTab.value = tab
    }

    fun loadDiagnostics() {
        val context = getApplication<Application>().applicationContext
        _atmosStats.value = DolbyAtmosManager.checkAtmosSupport(context)
        _visionStats.value = DolbyVisionManager.checkVisionSupport(context)
    }

    private fun setupSpeakerGrid() {
        _speakers.value = listOf(
            // Floor/Bed channels
            SpeakerChannel("Left Front", "L", -0.7f, -0.8f),
            SpeakerChannel("Center", "C", 0f, -1.0f),
            SpeakerChannel("Right Front", "R", 0.7f, -0.8f),
            SpeakerChannel("Subwoofer", "LFE", -0.3f, -0.6f),
            SpeakerChannel("Left Surround", "Ls", -1.0f, 0.1f),
            SpeakerChannel("Right Surround", "Rs", 1.0f, 0.1f),
            SpeakerChannel("Left Back", "Lb", -0.7f, 0.9f),
            SpeakerChannel("Right Back", "Rb", 0.7f, 0.9f),
            
            // Overhead Height channels (represented with stars/dotted ring)
            SpeakerChannel("Top Front Left", "Tfl", -0.4f, -0.4f, isOverhead = true),
            SpeakerChannel("Top Front Right", "Tfr", 0.4f, -0.4f, isOverhead = true),
            SpeakerChannel("Top Back Left", "Tbl", -0.4f, 0.4f, isOverhead = true),
            SpeakerChannel("Top Back Right", "Tbr", 0.4f, 0.4f, isOverhead = true)
        )
    }

    fun updateSpatialTarget(x: Float, y: Float) {
        // Clamp x and y between -1.0 and 1.0
        val clampedX = x.coerceIn(-1f, 1f)
        val clampedY = y.coerceIn(-1f, 1f)
        _spatialX.value = clampedX
        _spatialY.value = clampedY
        recalculateSpeakerIntensities(clampedX, clampedY)
    }

    private fun recalculateSpeakerIntensities(tx: Float, ty: Float) {
        _speakers.value = _speakers.value.map { speaker ->
            // Inverse distance calculation for volume intensity mapping
            val dx = speaker.xIndex - tx
            val dy = speaker.yIndex - ty
            val distance = kotlin.math.sqrt(dx * dx + dy * dy)
            
            // Proximity gain mapping: closest to 0 distance has 1.0 gain, fading off
            val rawGain = (1.5f - distance).coerceIn(0f, 1.2f)
            val finalGain = if (speaker.abbreviation == "LFE") {
                // LFE / Subwoofer activates stronger based on overall proximity to center low-freq zone
                (1.0f - kotlin.math.abs(ty)).coerceIn(0.1f, 1.0f)
            } else {
                rawGain
            }
            speaker.copy(currentIntensity = finalGain)
        }
    }

    fun toggleAudioPlayback() {
        _isAudioPlaying.value = !_isAudioPlaying.value
    }

    fun selectScene(index: Int) {
        if (index in scenes.indices) {
            _selectedSceneIndex.value = index
            val scene = scenes[index]
            _liveMaxCLL.value = scene.defaultMaxCLL
            _liveMaxFALL.value = scene.defaultMaxFALL
        }
    }

    fun toggleContrastEnhancement() {
        _visionContrastContrastEnhanced.value = !_visionContrastContrastEnhanced.value
    }

    fun setGlyphSyncMode(mode: String) {
        _glyphSyncMode.value = mode
    }

    fun setGlyphBrightness(brightness: Float) {
        _glyphBrightness.value = brightness.coerceIn(0f, 1f)
    }

    private fun startSimulationEngine() {
        renderJob?.cancel()
        renderJob = viewModelScope.launch {
            while (true) {
                delay(33) // ~30 FPS UI Tick update
                progressTime += 0.05f

                if (_isAudioPlaying.value) {
                    // Update dynamic audio frequency bands simulating live audio rendering
                    val baseSub = 0.5f + 0.4f * sin(progressTime * 2.5f) + Random.nextFloat() * 0.1f
                    val baseBass = 0.4f + 0.5f * sin(progressTime * 3.8f + 1f) + Random.nextFloat() * 0.1f
                    val baseMid = 0.6f + 0.3f * sin(progressTime * 1.8f + 2f) + Random.nextFloat() * 0.08f
                    val baseHiMid = 0.3f + 0.4f * sin(progressTime * 4.2f + 3f) + Random.nextFloat() * 0.12f
                    val baseTreble = 0.5f + 0.3f * sin(progressTime * 5.1f + 0.5f) + Random.nextFloat() * 0.15f

                    _audioSpectrum.value = listOf(
                        baseSub.coerceIn(0.05f, 1f),
                        baseBass.coerceIn(0.05f, 1f),
                        baseMid.coerceIn(0.05f, 1f),
                        baseHiMid.coerceIn(0.05f, 1f),
                        baseTreble.coerceIn(0.05f, 1f)
                    )

                    // Refresh dynamic intensities minor fluctuation around spatial points
                    recalculateSpeakerIntensities(_spatialX.value, _spatialY.value)
                    
                    // Modulate speaker volume by audio peaks
                    val averagePeak = _audioSpectrum.value.average().toFloat()
                    _speakers.value = _speakers.value.map { speaker ->
                        val modulated = (speaker.currentIntensity * (0.7f + 0.3f * averagePeak)).coerceIn(0f, 1.2f)
                        speaker.copy(currentIntensity = modulated)
                    }

                } else {
                    // Decay audio spectrum to silence
                    _audioSpectrum.value = _audioSpectrum.value.map { (it * 0.85f).coerceIn(0f, 1f) }
                    // Keep quiet speaker intensities
                    _speakers.value = _speakers.value.map { speaker ->
                        speaker.copy(currentIntensity = (speaker.currentIntensity * 0.9f).coerceIn(0f, 1.2f))
                    }
                }

                // Update Dolby Vision Dynamic Luminance simulating live tone mapping
                if (currentTab.value == MenuTab.VISION_THEATRE) {
                    val scene = scenes[_selectedSceneIndex.value]
                    // Luminance wave
                    val targetLuminance = 0.15f * sin(progressTime * 1.5f) + 0.2f * sin(progressTime * 0.5f) + 0.61f
                    _visionDynamicLuminance.value = targetLuminance.coerceIn(0.1f, 1.0f)
                    
                    // Fluctuating HDR live metadata (real-time light values of frames!)
                    _liveMaxCLL.value = (scene.defaultMaxCLL + (sin(progressTime * 1.1f) * 150).toInt()).coerceIn(400, 2000)
                    _liveMaxFALL.value = (scene.defaultMaxFALL + (sin(progressTime * 0.8f) * 60).toInt()).coerceIn(100, 1000)
                }

                // Compute Glyph LED Sync states (Nothing Phone 3 back panel)
                computeGlyphLEDs()
            }
        }
    }

    private fun computeGlyphLEDs() {
        val currentBrightnessMultiplier = _glyphBrightness.value
        val syncMode = _glyphSyncMode.value
        
        val newGlyphState = MutableList(11) { 0f }

        when (syncMode) {
            "ATMOS_SYNC" -> {
                // Dolby Atmos maps discrete audio frequency sub-bands to specific Nothing Back LED strips!
                // Stripe 0: Camera Ring LED (Treble frequency)
                newGlyphState[0] = _audioSpectrum.value[4] * 0.9f
                newGlyphState[1] = _audioSpectrum.value[4] * 0.5f
                
                // Stripe 2, 3, 4: Central Glyph (Mid frequency)
                newGlyphState[2] = _audioSpectrum.value[2] * 0.8f
                newGlyphState[3] = _audioSpectrum.value[2] * 1.0f
                newGlyphState[4] = _audioSpectrum.value[3] * 0.7f

                // Stripe 5, 6, 7: Diagonal Ticks and Flash Ring (Bass frequency)
                newGlyphState[5] = _audioSpectrum.value[1] * 1.0f
                newGlyphState[6] = _audioSpectrum.value[1] * 0.6f
                newGlyphState[7] = _audioSpectrum.value[0] * 1.1f

                // Stripe 8, 9, 10: Charging / Spatial Focus indicator (reacts based on slider position!)
                // Left speaker volume lights up left-side indicators, right speaker lights up right-side indicators
                val xVal = _spatialX.value
                val yVal = _spatialY.value
                newGlyphState[8] = ((1f - xVal) * 0.5f + (1f + yVal) * 0.5f).coerceIn(0.1f, 1f) * if (_isAudioPlaying.value) 0.8f else 0.1f
                newGlyphState[9] = ((1f + xVal) * 0.5f + (1f + yVal) * 0.5f).coerceIn(0.1f, 1f) * if (_isAudioPlaying.value) 0.8f else 0.1f
                newGlyphState[10] = (kotlin.math.abs(xVal) * 0.7f + _audioSpectrum.value[0] * 0.3f).coerceIn(0.05f, 1f)
            }
            "VISION_SYNC" -> {
                // Dolby Vision maps physical display backlight and tone-mapped frame luminance to the back LEDs!
                val luminance = _visionDynamicLuminance.value
                val isEnhanced = _visionContrastContrastEnhanced.value
                
                // If vision is active, glyphs act as an ambient light system mirroring the display!
                val baseLit = if (isEnhanced) luminance * 1.1f else luminance * 0.8f
                
                for (i in 0..10) {
                    // Apply a running gradient wave across the Phone 3 glyph strips
                    val phase = i * 0.6f
                    newGlyphState[i] = (baseLit * (0.7f + 0.3f * sin(progressTime * 2.2f + phase))).coerceIn(0f, 1f)
                }
            }
            "DOT_PULSE" -> {
                // Classic Nothing Dot pulsing rhythm (using slow sine wave)
                val wave = (0.5f + 0.5f * sin(progressTime * 1.5f))
                for (i in 0..10) {
                    newGlyphState[i] = wave * 0.75f
                }
            }
        }

        // Apply final brightness multiplier
        _glyphStateArray.value = newGlyphState.map { (it * currentBrightnessMultiplier).coerceIn(0f, 1f) }
    }

    override fun onCleared() {
        super.onCleared()
        renderJob?.cancel()
    }
}
