// patches/src/main/kotlin/app/zaxor/patches/capcut/editor/CapCutWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 14 Original Policy-Clean Wave V First-Class Editor Patches for CapCut X0R

package app.zaxor.patches.capcut.editor

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.capcut.settings.capcutSettingsMenuPatch
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_AUDIO
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_DRAFTS
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_EDITOR
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_PREFIX
import app.zaxor.patches.capcut.shared.CapCutConstants.WAVE_V_ENGINE_CLASS
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.capcutInvokeArgs
import app.zaxor.patches.capcut.shared.capcutLocalRegisterCount
import app.zaxor.patches.capcut.shared.capcutMethodRef
import app.zaxor.patches.capcut.shared.isCapCutSubtypeOf
import app.zaxor.patches.capcut.shared.isPatchableBytecode
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied
import app.zaxor.patches.capcut.shared.resolveCapCutApplicationOnCreate
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import java.util.Locale
import java.util.WeakHashMap

private class CapCutWaveVHookState {
    var trimMemoryHooked = false
    var playbackParamsHooked = false
    var abLoopMediaHooked = false
    var editorKeyHooked = false
}

private val waveVStates = WeakHashMap<Any, CapCutWaveVHookState>()

private fun currentWaveVState(): CapCutWaveVHookState = synchronized(waveVStates) {
    waveVStates.getOrPut(packageMetadata) { CapCutWaveVHookState() }
}

private fun ensureCapCutTrimMemoryHooked() {
    val state = currentWaveVState()
    if (state.trimMemoryHooked) return
    val appOnCreate = resolveCapCutApplicationOnCreate()
    var cursor: String? = appOnCreate.definingClass
    while (cursor != null && cursor != "Landroid/app/Application;" && cursor != "Ljava/lang/Object;") {
        val def = classDefByOrNull(cursor) ?: break
        val hasTrim = def.methods.any {
            it.name == "onTrimMemory" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                it.returnType == "V" &&
                it.isPatchableBytecode()
        }
        if (hasTrim) {
            val mut = mutableClassDefBy(def.type).methods.first {
                it.name == "onTrimMemory" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                    it.returnType == "V" &&
                    it.isPatchableBytecode()
            }
            mut.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $WAVE_V_ENGINE_CLASS->onApplicationTrimMemory(Landroid/content/Context;I)V",
            )
            break
        }
        cursor = def.superclass
    }
    state.trimMemoryHooked = true
}

private fun ensureCapCutPlaybackParamsHooked() {
    val state = currentWaveVState()
    if (state.playbackParamsHooked) return
    val targets = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
        val hit = cls.methods.any { m ->
            m.isPatchableBytecode() && m.implementation?.instructions?.any { insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                val r = insn.capcutMethodRef() ?: return@any false
                r.definingClass == "Landroid/media/PlaybackParams;" &&
                    r.name == "setSpeed" &&
                    r.parameterTypes.map(CharSequence::toString) == listOf("F") &&
                    r.returnType == "Landroid/media/PlaybackParams;"
            } == true
        }
        if (hit) targets += cls.type
    }
    for (clsType in targets) {
        val mut = mutableClassDefBy(clsType)
        for (m in mut.methods) {
            if (!m.isPatchableBytecode()) continue
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val r = insn.capcutMethodRef() ?: continue
                if (r.definingClass != "Landroid/media/PlaybackParams;" ||
                    r.name != "setSpeed" ||
                    r.returnType != "Landroid/media/PlaybackParams;" ||
                    r.parameterTypes.map(CharSequence::toString) != listOf("F")
                ) continue
                val args = capcutInvokeArgs(insn) ?: continue
                val inv = if (insn is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
                m.replaceInstruction(
                    i,
                    "$inv $args, $WAVE_V_ENGINE_CLASS->setPlaybackParamsSpeed(Landroid/media/PlaybackParams;F)Landroid/media/PlaybackParams;",
                )
            }
        }
    }
    state.playbackParamsHooked = true
}

private fun ensureCapCutAbLoopMediaHooked() {
    val state = currentWaveVState()
    if (state.abLoopMediaHooked) return
    val targets = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
        val hit = cls.methods.any { m ->
            m.isPatchableBytecode() && m.implementation?.instructions?.any { insn ->
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                val r = insn.capcutMethodRef() ?: return@any false
                r.definingClass == "Landroid/media/MediaPlayer;" && (
                    (r.name == "seekTo" && r.parameterTypes.map(CharSequence::toString) == listOf("I") && r.returnType == "V") ||
                    (r.name == "getCurrentPosition" && r.parameterTypes.isEmpty() && r.returnType == "I")
                )
            } == true
        }
        if (hit) targets += cls.type
    }
    for (clsType in targets) {
        val mut = mutableClassDefBy(clsType)
        for (m in mut.methods) {
            if (!m.isPatchableBytecode()) continue
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val r = insn.capcutMethodRef() ?: continue
                if (r.definingClass != "Landroid/media/MediaPlayer;") continue
                val args = capcutInvokeArgs(insn) ?: continue
                val inv = if (insn is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
                if (r.name == "seekTo" && r.parameterTypes.map(CharSequence::toString) == listOf("I") && r.returnType == "V") {
                    m.replaceInstruction(
                        i,
                        "$inv $args, $WAVE_V_ENGINE_CLASS->onMediaPlayerSeekTo(Landroid/media/MediaPlayer;I)V",
                    )
                } else if (r.name == "getCurrentPosition" && r.parameterTypes.isEmpty() && r.returnType == "I") {
                    m.replaceInstruction(
                        i,
                        "$inv $args, $WAVE_V_ENGINE_CLASS->onMediaPlayerGetCurrentPosition(Landroid/media/MediaPlayer;)I",
                    )
                }
            }
        }
    }
    state.abLoopMediaHooked = true
}

private fun ensureCapCutEditorKeyHooked() {
    val state = currentWaveVState()
    if (state.editorKeyHooked) return
    val targets = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
        val lower = cls.type.lowercase(Locale.ROOT)
        val looksLikeEditor = lower.contains("editactivity") || lower.contains("/edit/") ||
            lower.contains("cutsame") || lower.contains("preview")
        if (!looksLikeEditor || !isCapCutSubtypeOf(cls.type, "Landroid/app/Activity;")) return@classDefForEach
        val hasDispatch = cls.methods.any { m ->
            m.name == "dispatchKeyEvent" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/KeyEvent;") &&
                m.returnType == "Z" &&
                m.isPatchableBytecode()
        }
        if (hasDispatch) targets += cls.type
    }
    for (clsType in targets) {
        val mut = mutableClassDefBy(clsType)
        for (m in mut.methods) {
            if (m.name != "dispatchKeyEvent" ||
                m.parameterTypes.map(CharSequence::toString) != listOf("Landroid/view/KeyEvent;") ||
                m.returnType != "Z" ||
                !m.isPatchableBytecode() ||
                m.capcutLocalRegisterCount() < 1
            ) continue
            val first = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p1 }, $WAVE_V_ENGINE_CLASS->onEditorKeyEvent(Landroid/app/Activity;Landroid/view/KeyEvent;)Z
                    move-result v0
                    if-eqz v0, :capcut_wavev_key_pass
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("capcut_wavev_key_pass", first),
            )
        }
    }
    state.editorKeyHooked = true
}

@Suppress("unused")
val capcutTimelinePrecisionScrubPatch = patch(
    name = "Timeline precision scrub multiplier",
    description = "Applies a configurable fine-scrubbing horizontal touch scale (0.25x-0.75x) across the Editor timeline area for frame-accurate playhead alignment.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.TIMELINE_PRECISION_SCRUB) }
}

@Suppress("unused")
val capcutCompactMultitrackDensityPatch = patch(
    name = "Compact multi-track timeline density",
    description = "Tightens vertical padding on Editor timeline containers to view more tracks simultaneously and restores original padding cleanly when toggled off.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.COMPACT_MULTITRACK_DENSITY) }
}

@Suppress("unused")
val capcutPreviewSpeedPresetsPatch = patch(
    name = "Preview playback speed quick presets (0.25x-4x)",
    description = "Persists and cycles local preview playback speed presets (0.25x, 0.5x, 1.0x, 1.5x, 2.0x, 4.0x) inside Editor via interactive corner pill and PlaybackParams bridge.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.PREVIEW_SPEED_PRESETS)
        ensureCapCutPlaybackParamsHooked()
    }
}

@Suppress("unused")
val capcutPreviewAbLoopRegionPatch = patch(
    name = "Preview A-B loop region controller",
    description = "Manages local In/Out (A-B) timecode loop range markers inside Editor for focused timing, beat-sync, and color grading review.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.PREVIEW_AB_LOOP_REGION)
        ensureCapCutAbLoopMediaHooked()
    }
}

@Suppress("unused")
val capcutColorblindWaveformPalettePatch = patch(
    name = "Color-blind safe waveform & marker palette",
    description = "Applies Okabe-Ito deuteranopia and protanopia-safe highlight tokens across Editor framing guides, overlays, and waveform/headroom markers.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.COLORBLIND_WAVEFORM_PALETTE) }
}

@Suppress("unused")
val capcutHighContrastTimelineA11yPatch = patch(
    name = "High-contrast timeline accessibility mode",
    description = "Boosts Editor playhead hairline, timeline border contrast, and overlay labels to WCAG AAA (>7:1) on bright displays.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.HIGH_CONTRAST_TIMELINE_A11Y) }
}

@Suppress("unused")
val capcutKeyboardStylusShortcutsPatch = patch(
    name = "Keyboard & stylus editing shortcuts bridge",
    description = "Maps hardware keyboard and stylus keys (Space, J, K, L, Left, Right) inside Editor windows while never intercepting text input fields.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_EDITOR)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.KEYBOARD_STYLUS_SHORTCUTS)
        ensureCapCutEditorKeyHooked()
    }
}

@Suppress("unused")
val capcutProjectFolderTagsPatch = patch(
    name = "Local project folder & tag organizer",
    description = "Provides a non-destructive local JSON folder and tag organizer for large draft libraries inside CapCut X0R with zero cloud mutation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PROJECT_FOLDER_TAGS) }
}

@Suppress("unused")
val capcutDuplicateClipDetectorPatch = patch(
    name = "Media bin duplicate-clip detector",
    description = "Scans local draft and media folders read-only by file size plus partial SHA-256 head/tail hash (symlink-safe) to flag duplicate imports safely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.DUPLICATE_CLIP_DETECTOR) }
}

@Suppress("unused")
val capcutThumbnailCacheBudgetPatch = patch(
    name = "Thumbnail cache budget & memory limiter",
    description = "Enforces a configurable MB cap on thumbnail caches and evicts oldest thumbnails on trim-memory while strictly protecting Projects/ drafts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.THUMBNAIL_CACHE_BUDGET)
        ensureCapCutTrimMemoryHooked()
    }
}

@Suppress("unused")
val capcutLowMemRenderOomShieldPatch = patch(
    name = "Low-memory render OOM shield",
    description = "Responds to Android onTrimMemory signals during active exports by flushing non-essential UI bitmap caches before GC stalls or OOM kills.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.LOW_MEM_RENDER_OOM_SHIELD)
        ensureCapCutTrimMemoryHooked()
    }
}

@Suppress("unused")
val capcutExportBitrateCalculatorPatch = patch(
    name = "On-device export bitrate & file-size estimator",
    description = "Computes target MP4 video/audio bitrate budgets and estimated file sizes for resolution, FPS, codec, and duration directly inside CapCut X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EXPORT_BITRATE_CALCULATOR) }
}

@Suppress("unused")
val capcutAudioPeakHeadroomMeterPatch = patch(
    name = "Preview audio peak & headroom warning pill",
    description = "Monitors active preview audio stream levels in Editor and surfaces a local headroom warning pill when clipping risk approaches 0 dBFS.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_AUDIO)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.AUDIO_PEAK_HEADROOM_METER) }
}

@Suppress("unused")
val capcutPreExportAutoCheckpointPatch = patch(
    name = "Auto draft metadata checkpoint before export",
    description = "Captures a fast local draft metadata JSON checkpoint in private app storage immediately before export starts to protect against mid-render crashes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_DRAFTS)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PRE_EXPORT_AUTO_CHECKPOINT) }
}
