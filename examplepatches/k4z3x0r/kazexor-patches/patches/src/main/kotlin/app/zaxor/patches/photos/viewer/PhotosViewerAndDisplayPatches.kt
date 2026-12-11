/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/viewer/PhotosViewerAndDisplayPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room AMOLED, Viewer Controls + MX Gestures + Live EXIF HUD & Video Playback/Autoplay Guard

package app.zaxor.patches.photos.viewer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PHOTOS_HOME_ACTIVITY_DESC
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_VIEWER
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosConstants.WINDOW_CONTROLLER_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosContainsString
import app.zaxor.patches.photos.shared.photosHasString
import com.android.tools.smali.dexlib2.AccessFlags
import java.io.File

private const val ANCHOR_PLAYBACK_PARAMS = "PlaybackParameters(speed=%.2f, pitch=%.2f)"
private const val ANCHOR_EXO_PLAYER_IMPL = "ExoPlayerImpl"

// ---------------------------------------------------------------------------
// 1. AMOLED pure black dark theme (Dynamic semantic + sRGB luminance classifier)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosAmoledDarkThemePatch = patch(
    name = "AMOLED pure black dark theme",
    description = "[1 Feature] • Dynamic Semantic-Luminance Pure #000000 Dark Surfaces, Bars & Gallery Backdrops while leaving Light Mode untouched",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        decode("res/values/colors.xml", "res/values-night*/colors.xml", "res/values-v*/colors.xml")
        val resDir = resourceFile("res")
        if (!resDir.isDirectory) {
            throw PatchException("Photos: Decoded res directory not found for AMOLED theme.")
        }
        var transformed = 0
        resDir.walkTopDown()
            .filter { f ->
                f.isFile && f.extension == "xml" &&
                    f.parentFile?.name?.startsWith("values") == true
            }
            .forEach { file: File ->
                if (!file.readText().contains("<color")) return@forEach
                val rel = "res/${file.relativeTo(resDir).invariantSeparatorsPath}"
                val isNight = file.parentFile?.name?.contains("-night") == true
                document(rel).use { doc ->
                    transformed += PhotosPatchKernel.applyAmoledColorTransform(doc, isNight)
                }
            }
        if (transformed == 0) {
            throw PatchException("Photos: Dynamic AMOLED color classifier matched 0 dark surface tokens.")
        }
        markPhotosFeatureApplied(PhotosFeatureId.AMOLED_DARK_THEME)
    }
}

// ---------------------------------------------------------------------------
// 2. Unified Viewer Controls, MX-Style Edge Swipe Gestures & Live EXIF HUD
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosViewerControlsPatch = patch(
    name = "Viewer controls, MX gestures & EXIF HUD",
    description = "[9 Features] • 120Hz High Refresh Rate (30s thermal/battery guard) • Keep Screen On • MX-Style Outer-Edge Vertical Brightness & Volume Swipes • Live EXIF/Camera Info HUD Chip • Double-Back Exit Guard (API 33+) • Viewer Brightness Boost • OLED Night Comfort Dimmer • Viewer Orientation Lock (Portrait/Landscape/Sensor) • Hardware Grayscale Monochrome Viewing Mode",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIGH_REFRESH_RATE)
        markPhotosFeatureApplied(PhotosFeatureId.KEEP_SCREEN_ON_VIEWER)
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_MAX_BRIGHTNESS)
        markPhotosFeatureApplied(PhotosFeatureId.OLED_NIGHT_DIMMER)
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_ULTRA_HDR_BOOST)
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_CONFIRM_CAST_BUTTON)
        markPhotosFeatureApplied(PhotosFeatureId.DOUBLE_BACK_EXIT)
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_SWIPE_GESTURES)
        markPhotosFeatureApplied(PhotosFeatureId.LIVE_EXIF_HUD)

        PhotosPatchKernel.bindActivityBackPressGuard(
            startActivityDesc = PHOTOS_HOME_ACTIVITY_DESC,
            guardClass = WINDOW_CONTROLLER_CLASS,
            guardMethod = "shouldInterceptBackPress",
            labelName = "zaxor_photos_allow_back",
        )
    }
}

// ---------------------------------------------------------------------------
// 3. Video Playback Speed (0.5x–2.0x), Hold-2x, Loop, Start Muted & Grid Autoplay Guard
// ---------------------------------------------------------------------------
private val photosDefaultVideoSpeedOption = stringOption(
    key = "defaultVideoSpeedX100",
    default = "100",
    values = mapOf(
        "0.5× (Slow)" to "50",
        "0.75×" to "75",
        "1.0× (Normal)" to "100",
        "1.25×" to "125",
        "1.5×" to "150",
        "2.0× (Fast)" to "200",
    ),
    title = "Default video playback speed",
    description = "Initial video playback speed inside Google Photos viewer (switchable live via the compact viewer pill).",
    required = true,
) { it in setOf("50", "75", "100", "125", "150", "200") }

private val photosLoopVideosOption = booleanOption(
    key = "loopVideos",
    default = false,
    title = "Auto-loop videos by default",
    description = "Automatically loops videos in full-screen viewer (toggleable live).",
    required = true,
)

private val photosStartMutedOption = booleanOption(
    key = "startVideosMuted",
    default = false,
    title = "Start videos muted",
    description = "Starts full-screen videos muted until unmuted.",
    required = true,
)

@Suppress("unused")
val photosVideoPlaybackControlsPatch = patch(
    name = "Video playback speed, loop & autoplay guard",
    description = "[7 Features] • Persistent Video Speed Presets (0.5x–2.0x) • Outer-Edge Long-Press 2x Boost • Auto-Loop Videos • Start Videos Muted • Disable Grid Video Autoplay (structural Media3/ExoPlayer + MediaPlayer hooks) • Headphone Disconnect Auto-Pause (API 33+ RECEIVER_NOT_EXPORTED) • Session-Local Video Loudness Normalizer (+0..+800 mB)",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosDefaultVideoSpeedOption()
    photosLoopVideosOption()
    photosStartMutedOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIDEO_PLAYBACK_CONTROLS)
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_GRID_VIDEO_AUTOPLAY)

        applyPhotosDefault("photos_video_speed_x100", photosDefaultVideoSpeedOption.value ?: "100")
        applyPhotosDefault("photos_video_loop", (photosLoopVideosOption.value == true).toString())
        applyPhotosDefault("photos_video_start_muted", (photosStartMutedOption.value == true).toString())

        // 3a. Universal zero-scratch Android SDK MediaPlayer.start() bridge
        PhotosPatchKernel.redirectVirtualCallsToStatic(
            listOf(
                PhotosPatchKernel.VirtualCallRedirect(
                    superClass = "Landroid/media/MediaPlayer;",
                    methodName = "start",
                    parameterTypes = emptyList(),
                    returnType = "V",
                    staticBridge = "$HOOKS_CLASS->onMediaPlayerStart(Landroid/media/MediaPlayer;)V",
                ),
            ),
        )

        // 3b. Structural Media3 / ExoPlayer discovery (zero hardcoded R8 names)
        var playbackParamsDesc: String? = null
        val exoImplCandidates = mutableListOf<String>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (playbackParamsDesc == null &&
                cls.methods.any { it.name == "toString" && it.photosContainsString(ANCHOR_PLAYBACK_PARAMS) } &&
                cls.methods.any { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("F", "F") }
            ) {
                playbackParamsDesc = cls.type
            }
            if (cls.photosHasString(ANCHOR_EXO_PLAYER_IMPL) && cls.photosHasString("Init ")) {
                exoImplCandidates += cls.type
            }
        }

        val paramsDesc = playbackParamsDesc
        var bestParamsClassJava = ""
        var bestSetParamsName = ""
        var bestSetRepeatName = ""
        var bestSetVolumeName = ""

        if (paramsDesc != null) {
            bestParamsClassJava = paramsDesc.removePrefix("L").removeSuffix(";").replace('/', '.')
        }

        for (exoType in exoImplCandidates) {
            val mutCls = mutableClassDefBy(exoType)
            val setParams = if (paramsDesc != null) {
                mutCls.methods.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(paramsDesc)
                }
            } else {
                null
            }
            if (setParams != null && bestSetParamsName.isEmpty()) {
                bestSetParamsName = setParams.name
            }

            // Locate setPlayWhenReady(Z)V (preferring explicit name or single public (Z)V delegating play state)
            val setPlayWhenReady = mutCls.methods.firstOrNull {
                !AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.name == "setPlayWhenReady" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                    it.implementation != null
            }
            if (setPlayWhenReady != null) {
                setPlayWhenReady.addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $HOOKS_CLASS->onExoSetPlayWhenReady(Ljava/lang/Object;Z)Z
                        move-result p1
                    """.trimIndent(),
                )
            }

            if (bestSetRepeatName.isEmpty()) {
                mutCls.methods.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.name == "setRepeatMode" &&
                        it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("I")
                }?.let { bestSetRepeatName = it.name }
            }
            if (bestSetVolumeName.isEmpty()) {
                mutCls.methods.firstOrNull {
                    !AccessFlags.STATIC.isSet(it.accessFlags) &&
                        it.name == "setVolume" &&
                        it.returnType == "V" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("F")
                }?.let { bestSetVolumeName = it.name }
            }
        }

        if (bestParamsClassJava.isNotEmpty() || bestSetRepeatName.isNotEmpty() || bestSetVolumeName.isNotEmpty()) {
            applyPhotosDefault(
                "photos_exo_bridge",
                "$bestParamsClassJava|$bestSetParamsName|$bestSetRepeatName|$bestSetVolumeName",
            )
        }
    }
}
