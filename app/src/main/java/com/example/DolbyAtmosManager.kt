package com.example

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.MediaCodecList
import android.os.Build

data class AtmosStats(
    val hasSpatializerSupport: Boolean,
    val isSpatializerEnabled: Boolean,
    val hasDolbyAtmosDecoder: Boolean,
    val dolbyDecoderNames: List<String>,
    val spatializerBehavior: String,
    val hasSpatializerHeadtracking: Boolean
)

object DolbyAtmosManager {

    fun checkAtmosSupport(context: Context): AtmosStats {
        var spatializerSupport = false
        var spatializerEnabled = false
        var headtrackingSupport = false
        var behaviorStr = "Unsupported"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                
                // Get Spatializer via reflection to prevent verification / linkage exceptions on older devices and emulators
                val getSpatializerMethod = try {
                    AudioManager::class.java.getMethod("getSpatializer")
                } catch (t: Throwable) {
                    null
                }
                
                val spatializer = getSpatializerMethod?.invoke(audioManager)
                
                if (spatializer != null) {
                    val spatializerClass = spatializer.javaClass
                    
                    // isSpatializationSupported reflection
                    val isSupportedMethod = try {
                        spatializerClass.getMethod("isSpatializationSupported")
                    } catch (t: Throwable) {
                        null
                    }
                    
                    // isAvailable / isEnabled reflection
                    val isAvailableMethod = try {
                        spatializerClass.getMethod("isAvailable")
                    } catch (t: Throwable) {
                        try {
                            spatializerClass.getMethod("isEnabled")
                        } catch (t2: Throwable) {
                            null
                        }
                    }
                    
                    spatializerEnabled = if (isAvailableMethod != null) {
                        isAvailableMethod.invoke(spatializer) as Boolean
                    } else {
                        false
                    }
                    
                    spatializerSupport = if (isSupportedMethod != null) {
                        isSupportedMethod.invoke(spatializer) as Boolean
                    } else {
                        spatializerEnabled
                    }
                    
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val hasHeadTrackerMethod = try {
                            spatializerClass.getMethod("hasHeadTrackerSupport")
                        } catch (t: Throwable) {
                            try {
                                spatializerClass.getMethod("isHeadTrackerAvailable")
                            } catch (t2: Throwable) {
                                null
                            }
                        }
                        if (hasHeadTrackerMethod != null) {
                            headtrackingSupport = hasHeadTrackerMethod.invoke(spatializer) as Boolean
                        }
                    }
                    behaviorStr = if (spatializerEnabled) "Active" else "Disabled"
                } else {
                    behaviorStr = "No spatializer reference found"
                }
            } catch (e: Throwable) {
                behaviorStr = "Error checking spatializer: ${e.message}"
            }
        } else {
            behaviorStr = "Requires Android 12+"
        }

        // Query MediaCodecList static methods for Dolby Audio Decoders
        val dolbyMimeTypes = listOf(
            "audio/ac4",       // Dolby AC-4 (Next-gen Dolby system)
            "audio/eac3",      // Dolby Digital Plus (E-AC-3)
            "audio/eac3-joc",  // Dolby Digital Plus with Joint Object Coding (Dolby Atmos)
            "audio/ac3"        // Dolby Digital (AC-3)
        )

        val foundDecoderNames = mutableListOf<String>()
        var hasAtmosDecoder = false

        try {
            @Suppress("DEPRECATION")
            val codecCount = MediaCodecList.getCodecCount()
            for (i in 0 until codecCount) {
                @Suppress("DEPRECATION")
                val codecInfo = MediaCodecList.getCodecInfoAt(i)
                if (codecInfo.isEncoder) continue
                for (type in codecInfo.supportedTypes) {
                    if (dolbyMimeTypes.any { it.equals(type, ignoreCase = true) }) {
                        foundDecoderNames.add("${codecInfo.name} (${type.substringAfter("/")})")
                        if (type.equals("audio/eac3-joc", ignoreCase = true) || type.equals("audio/ac4", ignoreCase = true)) {
                            hasAtmosDecoder = true
                        }
                    }
                }
            }
        } catch (e: Throwable) {
            // Fallback / handling
        }

        // Broaden fallback search for decoders matching "dolby" or "atmos" in their name
        if (foundDecoderNames.isEmpty()) {
            try {
                @Suppress("DEPRECATION")
                val codecCount = MediaCodecList.getCodecCount()
                for (i in 0 until codecCount) {
                    @Suppress("DEPRECATION")
                    val codecInfo = MediaCodecList.getCodecInfoAt(i)
                    if (codecInfo.isEncoder) continue
                    val nameLower = codecInfo.name.lowercase()
                    if (nameLower.contains("dolby") || nameLower.contains("atmos") || nameLower.contains("ac4") || nameLower.contains("ac3")) {
                        foundDecoderNames.add(codecInfo.name)
                        hasAtmosDecoder = true
                    }
                }
            } catch (e: Throwable) {}
        }

        // If decoders were found, mark hardware Atmos support as highly probable
        val atmosCapable = hasAtmosDecoder || foundDecoderNames.any { it.lowercase().contains("atmos") || it.lowercase().contains("eac3-joc") }

        return AtmosStats(
            hasSpatializerSupport = spatializerSupport || atmosCapable,
            isSpatializerEnabled = spatializerEnabled || foundDecoderNames.isNotEmpty(),
            hasDolbyAtmosDecoder = atmosCapable,
            dolbyDecoderNames = foundDecoderNames.distinct(),
            spatializerBehavior = behaviorStr,
            hasSpatializerHeadtracking = headtrackingSupport
        )
    }
}
