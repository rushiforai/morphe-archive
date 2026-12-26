package app.morphe.patches.youtubetv.nativehooks

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtubetv.core.ShellInitFromNativeTabContentsFingerprint
import app.morphe.patches.youtubetv.core.TV_PREFS_DESCRIPTOR
import app.morphe.patches.youtubetv.core.TV_RUNTIME_DESCRIPTOR
import app.morphe.patches.youtubetv.core.patchLabTvCorePatch
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.requireLocalRegisters
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object TvBgPlaybackGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isBgPlaybackPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TvSkipSplashGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isSkipSplashPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TvPerfGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isPerfPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TvTelemetryGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isTelemetryPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TvScreenshotsGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isScreenshotsPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TvCodecGateFingerprint : Fingerprint(
    definingClass = TV_PREFS_DESCRIPTOR,
    name = "isCodecPatched",
    returnType = "Z",
    parameters = emptyList(),
)

internal object HtmlMediaElementCanPlayTypeFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/coat/javabridge/HTMLMediaElementExtension;",
    name = "canPlayType",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

internal object CobaltShouldFreezeOnBgFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/coat/CobaltActivity;",
    name = "shouldFreezeOnBackground\$ar\$ds",
    returnType = "Z",
    parameters = emptyList(),
)

internal object CobaltOnPauseFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/coat/CobaltActivity;",
    name = "onPause",
    returnType = "V",
    parameters = emptyList(),
)

internal object ShellOnActivityVisibleFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/shell/Shell;",
    name = "onActivityVisible",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object MainActivityGetJavaSwitchesFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/tv/activity/MainActivity;",
    name = "getJavaSwitches",
    returnType = "Ljava/util/Map;",
    parameters = emptyList(),
)

internal object CobaltAdvertisingIdRefreshFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/coat/AdvertisingId;",
    name = "refresh",
    returnType = "V",
    parameters = emptyList(),
)

internal object CobaltCrashAnnotatorFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/browser/crashannotator/CrashAnnotatorImplFirstParty;",
    returnType = "V",
    filters = listOf(
        app.morphe.patcher.methodCall(
            definingClass = "Lorg/jni_zero/GEN_JNI;",
            name = "dev_cobalt_browser_crashannotator_CrashAnnotatorImplFirstParty_setAnnotation",
        ),
    ),
)

internal object VideoSurfaceViewInitFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/media/VideoSurfaceView;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val TV_AD_TELEMETRY_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
)

private val TV_BACKGROUND_TELEMETRY_COMPONENTS = setOf(
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
    "com.google.android.libraries.phenotype.client.stable.PhenotypeUpdateBackgroundBroadcastReceiver",
)

private const val TV_MAIN_ACTIVITY = "com.google.android.apps.youtube.tv.activity.MainActivity"
private const val TV_STANDALONE_PLAYER_ACTIVITY = "com.google.android.apps.youtube.tv.activity.StandalonePlayerActivity"
private const val COBALT_ENABLE_FEATURES_META = "cobalt.ENABLE_FEATURES"

// All 14 flags verified present in libchrobalt.so (YouTube TV 8.08.300).
private val VERIFIED_COBALT_PERF_FEATURES = listOf(
    "CobaltEnableQuic",
    "CobaltMmapFontCache",
    "CobaltDeferAfterStartupTasks",
    "CobaltCodeCacheOptimization",
    "CobaltGpuShaderDiskCache",
    "CobaltSkipHiddenMediaControlsCreation",
    "CobaltSkipMediaProgressLayoutUpdate",
    "CobaltSkipSyncGpuChannelWhenHidden",
    "CobaltV8FlushCodeOnCriticalMemoryPressure",
    "CobaltV8MemorySaverOnMemoryPressure",
    "CobaltLocalStorageReuseLogsAndSkipEmptyCommits",
    "CobaltSimpleCacheIndexBound",
    "CobaltDecoderBufferDecommitOnMemoryPressure",
    "CobaltEnableModerateMemoryPressure",
)

@Suppress("unused")
val tvBackgroundPlaybackPatch = patch(
    name = "Background playback",
    description = "[Experimental] Prevents Chrobalt from freezing WebContents and dispatching background " +
        "blur/hidden events when switching apps or turning off the screen, keeping audio playback alive " +
        "(toggleable in PatchLab TV Settings).",
    default = true,
) {
    category("Playback")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvBgPlaybackGateFingerprint.method.returnEarly(true)

        // 1. Prevent freeze-on-background when background playback is enabled.
        CobaltShouldFreezeOnBgFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $TV_RUNTIME_DESCRIPTOR->shouldAllowBackgroundPlayback()Z
                    move-result v0
                    if-eqz v0, :patchlab_tv_bg_freeze_continue
                    const/4 v0, 0x0
                    return v0
                    :patchlab_tv_bg_freeze_continue
                    nop
                """.trimIndent(),
            )
        }

        // 2. Skip dispatchBlur / handleBlurEvent in CobaltActivity.onPause (still calling super.onPause()).
        CobaltOnPauseFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $TV_RUNTIME_DESCRIPTOR->shouldAllowBackgroundPlayback()Z
                    move-result v0
                    if-eqz v0, :patchlab_tv_pause_continue
                    invoke-super { p0 }, Ldev/cobalt/coat/BaseCobaltActivity;->onPause()V
                    return-void
                    :patchlab_tv_pause_continue
                    nop
                """.trimIndent(),
            )
        }

        // 3. Keep WebContents visible (prevent visibility=HIDDEN) when Activity becomes hidden.
        // Shell.onActivityVisible has 0 local registers, so reuse p1 (known 0 on this branch)
        // and restore p1=0 before falling through when background playback is disabled.
        ShellOnActivityVisibleFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    if-nez p1, :patchlab_tv_vis_continue
                    invoke-static { }, $TV_RUNTIME_DESCRIPTOR->shouldAllowBackgroundPlayback()Z
                    move-result p1
                    if-eqz p1, :patchlab_tv_vis_restore
                    return-void
                    :patchlab_tv_vis_restore
                    const/4 p1, 0x0
                    :patchlab_tv_vis_continue
                    nop
                """.trimIndent(),
            )
        }
    }
}

@Suppress("unused")
val skipTvSplashScreenPatch = patch(
    name = "Skip startup splash screen",
    description = "[Experimental] Skips Cobalt's startup splash screen WebContents, sets " +
        "cobalt.ENABLE_SPLASH_SCREEN=false, and merges DisableSplashScreen into cobalt.ENABLE_FEATURES " +
        "for faster YouTube for Android TV launch.",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvSkipSplashGateFingerprint.method.returnEarly(true)

        // Neutralize GEN_JNI.dev_cobalt_shell_Shell_loadSplashScreenWebContents(J)V in Shell.initFromNativeTabContents.
        ShellInitFromNativeTabContentsFingerprint.method.apply {
            val splashIdx = indexOfFirstInstructionOrThrow {
                val ref = getReference<MethodReference>()
                ref?.definingClass == "Lorg/jni_zero/GEN_JNI;" &&
                    ref.name == "dev_cobalt_shell_Shell_loadSplashScreenWebContents"
            }
            replaceInstruction(splashIdx, "nop")
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("meta-data").forEach { meta ->
                if (meta.attribute("android:name") == "cobalt.ENABLE_SPLASH_SCREEN") {
                    meta.setAttribute("android:value", "false")
                }
            }
            manifest.elements("activity").forEach { activity ->
                if (activity.attribute("android:name") == TV_MAIN_ACTIVITY) {
                    val existingMeta = activity.children("meta-data")
                        .firstOrNull { it.attribute("android:name") == COBALT_ENABLE_FEATURES_META }
                    val merged = LinkedHashSet<String>()
                    existingMeta?.attribute("android:value")
                        ?.split(',')
                        ?.map { it.trim() }
                        ?.filter { it.isNotEmpty() }
                        ?.let { merged.addAll(it) }
                    merged.add("DisableSplashScreen")
                    val value = merged.joinToString(",")
                    if (existingMeta != null) {
                        existingMeta.setAttribute("android:value", value)
                    } else {
                        activity.appendChild("meta-data") {
                            setAttribute("android:name", COBALT_ENABLE_FEATURES_META)
                            setAttribute("android:value", value)
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val optimizeTvPerformancePatch = patch(
    name = "Optimize performance and memory",
    description = "[Experimental] Tunes YouTube for Android TV (Chrobalt) with verified cobalt.ENABLE_FEATURES " +
        "(QUIC, mmap font cache, deferred startup tasks, GPU shader & V8 code cache, V8/decoder memory eviction, " +
        "hidden media-control skipping) and adaptive Low-RAM vs Standard Java switches (32 MB / 64 MB HTTP cache).",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvPerfGateFingerprint.method.returnEarly(true)

        MainActivityGetJavaSwitchesFingerprint.method.apply {
            // Capture `this` at method entry before R8 reuses p0 for string constants.
            addInstructions(
                0,
                """
                    invoke-static { p0 }, $TV_RUNTIME_DESCRIPTOR->rememberActivity(Landroid/app/Activity;)V
                """.trimIndent(),
            )
            val insns = instructions.toList()
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (retIdx < 0) throw PatchException("No return-object found in MainActivity.getJavaSwitches")
            val retReg = (insns[retIdx] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unexpected return-object format in MainActivity.getJavaSwitches")
            // Replace return-object in place so branches jumping to :cond_1e also execute applyJavaSwitches().
            replaceInstruction(
                retIdx,
                "invoke-static { v$retReg }, $TV_RUNTIME_DESCRIPTOR->applyJavaSwitches(Ljava/util/Map;)Ljava/util/Map;",
            )
            addInstructions(
                retIdx + 1,
                """
                    move-result-object v$retReg
                    return-object v$retReg
                """.trimIndent(),
            )
        }

        val targetActivities = setOf(TV_MAIN_ACTIVITY, TV_STANDALONE_PLAYER_ACTIVITY)
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("activity").forEach { activity ->
                if (activity.attribute("android:name") in targetActivities) {
                    val existingMeta = activity.children("meta-data")
                        .firstOrNull { it.attribute("android:name") == COBALT_ENABLE_FEATURES_META }
                    val merged = LinkedHashSet<String>()
                    existingMeta?.attribute("android:value")
                        ?.split(',')
                        ?.map { it.trim() }
                        ?.filter { it.isNotEmpty() }
                        ?.let { merged.addAll(it) }
                    merged.addAll(VERIFIED_COBALT_PERF_FEATURES)
                    val value = merged.joinToString(",")
                    if (existingMeta != null) {
                        existingMeta.setAttribute("android:value", value)
                    } else {
                        activity.appendChild("meta-data") {
                            setAttribute("android:name", COBALT_ENABLE_FEATURES_META)
                            setAttribute("android:value", value)
                        }
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val disableTvAnalyticsPatch = patch(
    name = "Disable analytics and telemetry",
    description = "[Experimental] Blocks Cobalt AdvertisingId collection, suppresses first-party crash " +
        "annotations, strips the AD_ID permission, disables Cronet/HTTP telemetry metadata, and disables Primes " +
        "Lifeboat and Phenotype background broadcast receivers.",
    default = true,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvTelemetryGateFingerprint.method.returnEarly(true)

        // 1. Block AdvertisingId.refresh().
        CobaltAdvertisingIdRefreshFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $TV_RUNTIME_DESCRIPTOR->shouldBlockTelemetry()Z
                    move-result v0
                    if-eqz v0, :patchlab_tv_adid_continue
                    return-void
                    :patchlab_tv_adid_continue
                    nop
                """.trimIndent(),
            )
        }

        // 2. Skip CrashAnnotatorImplFirstParty native annotation upload when telemetry is disabled.
        CobaltCrashAnnotatorFingerprint.methodOrNull?.apply {
            val nativeCallIdx = indexOfFirstInstructionOrThrow {
                val ref = getReference<MethodReference>()
                ref?.definingClass == "Lorg/jni_zero/GEN_JNI;" &&
                    ref.name == "dev_cobalt_browser_crashannotator_CrashAnnotatorImplFirstParty_setAnnotation"
            }
            replaceInstruction(nativeCallIdx, "nop")
        }

        // 3. Manifest hardening: strip AD_ID permissions, disable HTTP telemetry, disable background telemetry receivers.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission").toList().forEach { elem ->
                if (elem.attribute("android:name") in TV_AD_TELEMETRY_PERMISSIONS) {
                    elem.remove()
                }
            }
            manifest.elements("meta-data").forEach { meta ->
                if (meta.attribute("android:name") == "android.net.http.EnableTelemetry") {
                    meta.setAttribute("android:value", "false")
                }
            }
            manifest.elements("receiver").forEach { recv ->
                if (recv.attribute("android:name") in TV_BACKGROUND_TELEMETRY_COMPONENTS) {
                    recv.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}

@Suppress("unused")
val allowTvScreenshotsPatch = patch(
    name = "Allow screenshots and screen recording",
    description = "[Experimental] Forces VideoSurfaceView secure mode off when enabled in PatchLab TV Settings " +
        "so screenshots and screen recordings work on non-DRM streams.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvScreenshotsGateFingerprint.method.returnEarly(true)

        VideoSurfaceViewInitFingerprint.method.apply {
            val insns = instructions.toList()
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            if (retIdx < 0) throw PatchException("No return-void found in VideoSurfaceView.<init>")
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                retIdx,
                """
                    invoke-static { }, $TV_RUNTIME_DESCRIPTOR->shouldAllowScreenshots()Z
                    move-result v0
                    if-eqz v0, :patchlab_tv_ss_continue
                    const/4 v0, 0x0
                    invoke-virtual { p0, v0 }, Landroid/view/SurfaceView;->setSecure(Z)V
                    :patchlab_tv_ss_continue
                    nop
                """.trimIndent(),
            )
        }
    }
}

@Suppress("unused")
val tvCodecAndHdrPatch = patch(
    name = "Video codec & HDR override",
    description = "[Experimental] Hooks Chrobalt's HTMLMediaElementExtension.canPlayType to let you prefer VP9 " +
        "(disable software AV1), prefer H.264/AVC, or disable HDR (SDR-only) directly from PatchLab TV Settings.",
    default = true,
) {
    category("Video")
    compatibleWith(*AppCompatibilities.youtubeTv())
    dependsOn(patchLabTvCorePatch)

    execute {
        TvCodecGateFingerprint.method.returnEarly(true)

        HtmlMediaElementCanPlayTypeFingerprint.method.apply {
            val insns = instructions.toList()
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (retIdx < 0) throw PatchException("No return-object found in HTMLMediaElementExtension.canPlayType")
            val retReg = (insns[retIdx] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unexpected return-object in HTMLMediaElementExtension.canPlayType")
            addInstructions(
                retIdx,
                """
                    invoke-static { p1, p2, v$retReg }, $TV_RUNTIME_DESCRIPTOR->filterCanPlayType(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$retReg
                """.trimIndent(),
            )
        }
    }
}
