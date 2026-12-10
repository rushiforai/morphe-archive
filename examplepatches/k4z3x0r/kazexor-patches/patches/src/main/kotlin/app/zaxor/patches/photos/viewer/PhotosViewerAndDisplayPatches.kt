/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/viewer/PhotosViewerAndDisplayPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Viewer, AMOLED & Display Comfort patches

package app.zaxor.patches.photos.viewer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_VIEWER
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.isPhotosSubtypeOf
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import app.zaxor.patches.photos.shared.photosLocalRegisterCount
import app.zaxor.patches.photos.shared.photosMethodRef
import app.zaxor.patches.photos.shared.photosMethodsUsing
import app.zaxor.patches.photos.shared.photosMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File

private const val AMOLED_BLACK = "#ff000000"

private val PHOTOS_AMOLED_ANY_COLORS = setOf(
    "background_floating_material_dark",
    "background_material_dark",
    "cardview_dark_background",
    "color_surface_elevation_plus_two_dark",
    "design_dark_default_color_background",
    "design_dark_default_color_surface",
    "gm3_legacy_sys_color_dark_background",
    "gm3_sys_color_dark_background",
    "gm3_sys_color_dark_surface",
    "gm3_sys_color_dark_surface_bright",
    "gm3_sys_color_dark_surface_container",
    "gm3_sys_color_dark_surface_container_high",
    "gm3_sys_color_dark_surface_container_highest",
    "gm3_sys_color_dark_surface_container_low",
    "gm3_sys_color_dark_surface_container_lowest",
    "gm3_sys_color_dark_surface_dim",
    "gm_sys_color_dark_background",
    "gm_sys_color_dark_surface",
    "google_dark_default_color_background",
    "google_dark_default_color_surface",
    "google_dark_default_color_surface_variant",
    "m3_sys_color_dark_background",
    "m3_sys_color_dark_surface",
    "m3_sys_color_dark_surface_bright",
    "m3_sys_color_dark_surface_container",
    "m3_sys_color_dark_surface_container_high",
    "m3_sys_color_dark_surface_container_highest",
    "m3_sys_color_dark_surface_container_low",
    "m3_sys_color_dark_surface_container_lowest",
    "m3_sys_color_dark_surface_dim",
)

private val PHOTOS_AMOLED_NIGHT_COLORS = setOf(
    "photos_daynight_white",
    "photos_daynight_white_elevation_1dp",
    "photos_daynight_white_elevation_3dp",
    "photos_daynight_white_elevation_8dp",
    "photos_daynight_white_elevation_12dp",
    "photos_pager_background_daynight_white",
    "photos_photoeditor_background_daynight_white",
    "photos_printingskus_editing_background",
)

private fun Document.blackenPhotosAmoledColors(isNightFile: Boolean): Int {
    var changed = 0
    val colors = getElementsByTagName("color")
    for (i in 0 until colors.length) {
        val el = colors.item(i) as? Element ?: continue
        val name = el.getAttribute("name").lowercase()
        val match = name in PHOTOS_AMOLED_ANY_COLORS || (isNightFile && name in PHOTOS_AMOLED_NIGHT_COLORS)
        if (!match || el.textContent == AMOLED_BLACK) continue
        el.textContent = AMOLED_BLACK
        changed++
    }
    return changed
}

private fun photosInvokeRegs(insn: Instruction): String? = when (insn) {
    is FiveRegisterInstruction -> {
        val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount)
        "{ ${regs.joinToString(", ") { "v$it" }} }"
    }
    is RegisterRangeInstruction -> {
        val start = insn.startRegister
        val end = start + insn.registerCount - 1
        "{ v$start .. v$end }"
    }
    else -> null
}

// ---------------------------------------------------------------------------
// 1. AMOLED pure black dark theme (Resource dark tokens + live Window surface)
// ---------------------------------------------------------------------------
private val photosAmoledColorsResourcePatch = resourcePatch {
    execute {
        decode("res/values/colors.xml", "res/values-night*/colors.xml", "res/values-v*/colors.xml")
        val resDir = get("res")
        if (!resDir.isDirectory) {
            throw PatchException("Photos: Decoded res directory not found for AMOLED theme.")
        }
        var changed = 0
        resDir.walkTopDown()
            .filter { f ->
                f.isFile && f.extension == "xml" &&
                    f.parentFile?.name?.startsWith("values") == true
            }
            .forEach { file: File ->
                val text = file.readText()
                if (!text.contains("<color")) return@forEach
                val rel = "res/${file.relativeTo(resDir).invariantSeparatorsPath}"
                val isNight = file.parentFile?.name?.contains("-night") == true
                document(rel).use { doc ->
                    changed += doc.blackenPhotosAmoledColors(isNight)
                }
            }
        if (changed == 0) {
            throw PatchException("Photos: AMOLED dark theme matched 0 dark color resources.")
        }
    }
}

@Suppress("unused")
val photosAmoledDarkThemePatch = patch(
    name = "AMOLED pure black dark theme",
    description = "Makes Google Photos dark theme surfaces, bars, and gallery viewer backdrops pure #000000 while keeping Light Mode untouched (adapted from rushiforai GPL-3.0).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch, photosAmoledColorsResourcePatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.AMOLED_DARK_THEME)
    }
}

// ---------------------------------------------------------------------------
// 2-5. Window & Viewer Studio Features (Brightness Boost, Keep Screen On, 120Hz, OLED Dimmer)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosViewerMaxBrightnessPatch = patch(
    name = "Viewer brightness boost",
    description = "Automatically boosts screen brightness (configurable 40-100%) inside Google Photos full-screen photo/video viewer and restores system brightness on exit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_MAX_BRIGHTNESS)
    }
}

@Suppress("unused")
val photosKeepScreenOnViewerPatch = patch(
    name = "Keep screen on in viewer",
    description = "Keeps the display awake with owned FLAG_KEEP_SCREEN_ON while inspecting full-screen photos and videos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.KEEP_SCREEN_ON_VIEWER)
    }
}

@Suppress("unused")
val photosHighRefreshRatePatch = patch(
    name = "120Hz high refresh rate",
    description = "Negotiates the highest supported display refresh mode (90Hz/120Hz/144Hz) on every Google Photos window for ultra-smooth gallery scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIGH_REFRESH_RATE)
    }
}

@Suppress("unused")
val photosOledNightDimmerPatch = patch(
    name = "OLED night comfort dimmer",
    description = "Adds an adjustable (0-65%) warm-amber or pure-dim touch-passthrough night filter with optional 20:00-06:00 dusk-to-dawn scheduling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.OLED_NIGHT_DIMMER)
    }
}

// ---------------------------------------------------------------------------
// 6. Disable Haptic Feedback (Zero-scratch call-site wrappers)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDisableHapticsPatch = patch(
    name = "Disable haptic feedback",
    description = "Suppresses View haptic taps and Vibrator pulses across Google Photos interactions. Toggleable live in Photos X0R.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_HAPTICS)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val r = insn.photosMethodRef() ?: return@any false
                    (r.name == "performHapticFeedback" && r.returnType == "Z" &&
                        isPhotosSubtypeOf(r.definingClass, "Landroid/view/View;")) ||
                        (r.name == "vibrate" && r.returnType == "V" &&
                            isPhotosSubtypeOf(r.definingClass, "Landroid/os/Vibrator;"))
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var sites = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val r = insn.photosMethodRef() ?: continue
                    val params = r.parameterTypes.map(CharSequence::toString)
                    val op = if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) "invoke-static/range" else "invoke-static"
                    val regs = photosInvokeRegs(insn) ?: continue

                    if (r.name == "performHapticFeedback" && r.returnType == "Z" &&
                        isPhotosSubtypeOf(r.definingClass, "Landroid/view/View;") &&
                        (params == listOf("I") || params == listOf("I", "I"))
                    ) {
                        val sig = "$HOOKS_CLASS->performHapticFeedback(Landroid/view/View;${params.joinToString("")})Z"
                        m.replaceInstruction(i, "$op $regs, $sig")
                        sites++
                    } else if (r.name == "vibrate" && r.returnType == "V" &&
                        isPhotosSubtypeOf(r.definingClass, "Landroid/os/Vibrator;")
                    ) {
                        val sig = when (params) {
                            listOf("J") -> "$HOOKS_CLASS->vibrate(Landroid/os/Vibrator;J)V"
                            listOf("Landroid/os/VibrationEffect;") ->
                                "$HOOKS_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"
                            listOf("Landroid/os/VibrationEffect;", "Landroid/os/VibrationAttributes;") ->
                                "$HOOKS_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/os/VibrationAttributes;)V"
                            else -> null
                        }
                        if (sig != null) {
                            m.replaceInstruction(i, "$op $regs, $sig")
                            sites++
                        }
                    }
                }
            }
        }
        if (sites == 0) {
            throw PatchException("Photos: Could not locate any View/Vibrator haptic call sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Floating tab bar (Stock / Compact / Minimal)
// ---------------------------------------------------------------------------
private val photosFloatingTabBarStyleOption = stringOption(
    key = "floatingBarStyle",
    default = "compact",
    values = mapOf(
        "Stock" to "stock",
        "Compact" to "compact",
        "Minimal (Icons Only)" to "minimal",
    ),
    title = "Floating tab bar style",
    description = "Initial Floating Menu Bar style (Stock / Compact / Minimal), also switchable live in Photos X0R.",
    required = true,
) { it in setOf("stock", "compact", "minimal") }

@Suppress("unused")
val photosFloatingTabBarPatch = patch(
    name = "Floating tab bar",
    description = "Enables Floating Menu Bar style switching (Stock / Compact / Minimal), adjustable both at patch time and inside Photos X0R.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosFloatingTabBarStyleOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FLOATING_TAB_BAR)
        applyPhotosDefault("photos_floating_tab_bar_style", photosFloatingTabBarStyleOption.value ?: "compact")
    }
}

// ---------------------------------------------------------------------------
// 8. Story fonts & Memory carousel
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosStoryFontsCarouselPatch = patch(
    name = "Story fonts & Memory carousel",
    description = "Preloads Google Sans story fonts for Skottie rendering and enables the organic scrapbook Memory carousel styling and typography.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.STORY_FONTS_MEMORY_CAROUSEL)

        val anchors = photosMethodsUsing(setOf("scrapbook", "skottie"))
        val fontOrCarousel = (anchors["scrapbook"].orEmpty() + anchors["skottie"].orEmpty())
            .filter { it.method.returnType == "Z" && it.method.parameterTypes.isEmpty() }
            .distinctBy { it.type to it.method.name }
        for (hit in fontOrCarousel.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val orig = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldEnableStoryFontsAndCarousel()Z
                    move-result v0
                    if-eqz v0, :zaxor_photos_stock_story_fonts
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_photos_stock_story_fonts", orig),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 9. Exynos video encoder compatibility (non-storage hardware codec fix)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosExynosVideoCompatPatch = patch(
    name = "Exynos video encoder compatibility",
    description = "Applies Exynos MediaCodec video encoder compatibility fixes for smoother playback and export without Google One storage spoofing.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.EXYNOS_VIDEO_COMPAT)

        val anchors = photosMethodsUsing(setOf("OMX.Exynos.", "c2.exynos."))
        val codecChecks = (anchors["OMX.Exynos."].orEmpty() + anchors["c2.exynos."].orEmpty())
            .filter { it.method.returnType == "Z" && it.method.parameterTypes.isEmpty() }
            .distinctBy { it.type to it.method.name }
        for (hit in codecChecks.take(4)) {
            val mut = photosMutable(hit)
            if (mut.photosLocalRegisterCount() < 1) continue
            val orig = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldApplyExynosVideoCompat()Z
                    move-result v0
                    if-eqz v0, :zaxor_photos_stock_exynos
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_photos_stock_exynos", orig),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 10-14. Wave P Viewer Comfort & Studio Patches (100% policy-clean, local)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosViewerDoubleBackGuardPatch = patch(
    name = "Viewer double-back exit guard",
    description = "Prevents accidental edge-swipe exits while inspecting full-screen photos and videos by requiring two back gestures within 2 seconds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_DOUBLE_BACK_GUARD)
    }
}

@Suppress("unused")
val photosExifHudInspectorPatch = patch(
    name = "Viewer EXIF & display HUD badge",
    description = "Shows a compact non-blocking corner HUD badge in full-screen viewer with display Hz, brightness level, and 1-tap access to EXIF Privacy Lab.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.EXIF_HUD_INSPECTOR)
    }
}

@Suppress("unused")
val photosVideoLoudnessNormalizerPatch = patch(
    name = "Video playback loudness normalizer",
    description = "Applies session-local LoudnessEnhancer (+0 to +800 mB) during full-screen video playback so quiet home clips stay audible without modifying source files.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIDEO_LOUDNESS_NORMALIZER)
    }
}

@Suppress("unused")
val photosViewingSessionTimerPatch = patch(
    name = "Viewing session eye-rest timer",
    description = "Tracks active gallery viewing time locally and surfaces a gentle eye-rest reminder after your chosen interval (15–180 min).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIEWING_SESSION_TIMER)
    }
}
