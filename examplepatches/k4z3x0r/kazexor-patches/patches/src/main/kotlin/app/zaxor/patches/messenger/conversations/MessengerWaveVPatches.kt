// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessengerWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Wave V Non-Root Original & Hardening Patches (+8)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.appearance.enableChatHeadsAndSplitScreenPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.FB_USER_SESSION
import app.zaxor.patches.messenger.shared.MessengerConstants.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.MEDIA_TRANSCODER
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE_V_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// ── 1. Mini Chat Rotation & Detach Bounds Guard ─────────────────────────────

@Suppress("unused")
val miniChatBoundsRotationGuardPatch = bytecodePatch(
    name = "Mini Chat rotation & detach guard",
    description = "Clamps floating Chat Head / Mini Chat coordinates inside current screen bounds after portrait-landscape rotation or foldable resize, and automatically clears saved overlay state on window detach. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch, enableChatHeadsAndSplitScreenPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.MINICHAT_BOUNDS_ROTATION_GUARD)
    }
}

// ── 2. Pre-Send Photo GPS & EXIF Scrubber ───────────────────────────────────

@Suppress("unused")
val preSendExifScrubberPatch = bytecodePatch(
    name = "Strip photo GPS & EXIF before send",
    description = "Losslessly strips GPS coordinates, camera make/model, serial number, timestamps, IPTC, and XMP metadata from JPEG photos before sending while preserving image pixels and orientation. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.PRE_SEND_EXIF_SCRUBBER)

        // Hook DefaultMediaTranscoder.transcodeImage return-object so even stock-transcoded JPEGs are scrubbed.
        val transcoder = mutableClassDefByOrNull(MEDIA_TRANSCODER)
            ?: throw PatchException("Messenger preSendExifScrubber: Missing $MEDIA_TRANSCODER")
        var hooked = 0
        for (method in transcoder.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) || method.implementation == null) continue
            if (method.name == "transcodeImage" && method.returnType == "[B") {
                val code = method.implementation!!.instructions.toList()
                val rets = code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }
                for (retIdx in rets.sortedDescending()) {
                    val reg = (code[retIdx] as OneRegisterInstruction).registerA
                    method.replaceInstruction(
                        retIdx,
                        "invoke-static/range {v$reg .. v$reg}, $WAVE_V_CLASS->scrubJpegBytesIfEnabled([B)[B",
                    )
                    method.addInstructions(
                        retIdx + 1,
                        """
                            move-result-object v$reg
                            return-object v$reg
                        """.trimIndent(),
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("Messenger preSendExifScrubber: Could not find transcodeImage([B) return sites")
        }
    }
}

// ── 3. Voice Message Playback Speed Memory ──────────────────────────────────

@Suppress("unused")
val voiceSpeedMemoryPatch = bytecodePatch(
    name = "Remember voice message playback speed",
    description = "Remembers your preferred voice note playback speed (1.25x, 1.5x, 2.0x) across Messenger voice messages instead of resetting to 1.0x every time. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.VOICE_SPEED_MEMORY)

        // 1) Arm voice-note playback context strictly from Messenger voice/audio-clip entrypoints
        //    and disarm on voice stop/release or non-voice video/Reels/Stories playback starts
        //    so normal videos are NEVER accidentally accelerated.
        val voiceArmTargets = mutableListOf<Pair<String, String>>()
        val voiceDisarmTargets = mutableListOf<Pair<String, String>>()
        val videoDisarmCtorTargets = mutableListOf<Pair<String, String>>()
        val videoDisarmTargets = mutableListOf<Pair<String, String>>()
        val seenHookKeys = mutableSetOf<String>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val typeLower = cls.type.lowercase()

            // a) Structural 'Download audio' voice-note URI resolver (mirrors SaveVoiceMessagesPatch)
            for (m in cls.methods) {
                if (m.implementation == null) continue
                if (AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "Landroid/net/Uri;" &&
                    m.parameterTypes.size == 3 &&
                    m.parameterTypes[0].toString() == FB_USER_SESSION &&
                    m.parameterTypes[1].toString() == cls.type &&
                    "Download audio" in m.stringConstants()
                ) {
                    val key = "${cls.type}->${m.hookId()}"
                    if (seenHookKeys.add(key)) {
                        voiceArmTargets.add(cls.type to m.hookId())
                    }
                }
            }

            // b) Messaging voice-note / audio-clip player classes (zero hardcoded obfuscated names)
            val isVoiceClipClass = (cls.type.startsWith("Lcom/facebook/messaging/") ||
                cls.type.startsWith("Lcom/facebook/xapp/messaging/")) &&
                (typeLower.contains("/audio/") ||
                    typeLower.contains("audioclip") ||
                    typeLower.contains("voiceclip") ||
                    typeLower.contains("voicenote") ||
                    typeLower.contains("audiomessage"))
            if (isVoiceClipClass) {
                for (m in cls.methods) {
                    if (m.implementation == null || m.name == "<init>" || m.name == "<clinit>") continue
                    if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                    val mName = m.name
                    val key = "${cls.type}->${m.hookId()}"
                    if (voiceArmTargets.size < 10 &&
                        (mName == "play" || mName == "start" || mName == "playAudio" ||
                            mName == "onPlay" || mName == "setPlaybackSpeed" || mName == "setSpeed")
                    ) {
                        if (seenHookKeys.add(key)) voiceArmTargets.add(cls.type to m.hookId())
                    } else if (voiceDisarmTargets.size < 10 &&
                        (mName == "stop" || mName == "release" || mName == "reset" ||
                            mName == "onCompletion" || mName == "onPlaybackComplete")
                    ) {
                        if (seenHookKeys.add(key)) voiceDisarmTargets.add(cls.type to m.hookId())
                    }
                }
            }

            // c) Non-voice video / Reels / Stories player entrypoints explicitly clear voice context
            if (cls.type == "Lcom/facebook/video/engine/api/VideoPlayerParams;") {
                for (m in cls.methods) {
                    if (m.name == "<init>" && m.implementation != null && videoDisarmCtorTargets.size < 4) {
                        val key = "${cls.type}->${m.hookId()}"
                        if (seenHookKeys.add(key)) videoDisarmCtorTargets.add(cls.type to m.hookId())
                    }
                }
            } else if (videoDisarmTargets.size < 8 &&
                (cls.type.startsWith("Lcom/facebook/video/heroplayer/") ||
                    cls.type.contains("VideoPlaybackController") ||
                    cls.type.contains("ReelsVideoPlayer") ||
                    cls.type.contains("StoryVideoPlayer"))
            ) {
                for (m in cls.methods) {
                    if (m.implementation == null || m.name == "<init>" || m.name == "<clinit>") continue
                    if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.NATIVE.isSet(m.accessFlags)) continue
                    if (videoDisarmTargets.size < 8 && (m.name == "play" || m.name == "prepare")) {
                        val key = "${cls.type}->${m.hookId()}"
                        if (seenHookKeys.add(key)) videoDisarmTargets.add(cls.type to m.hookId())
                    }
                }
            }
        }

        for ((clsType, methodId) in voiceArmTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.addInstruction(0, "invoke-static {}, $WAVE_V_CLASS->markVoiceNotePlaybackActive()V")
        }
        for ((clsType, methodId) in voiceDisarmTargets + videoDisarmTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            m.addInstruction(0, "invoke-static {}, $WAVE_V_CLASS->clearVoiceNotePlaybackActive()V")
        }
        for ((clsType, methodId) in videoDisarmCtorTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val superIdx = code.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT &&
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
            }
            if (superIdx >= 0) {
                m.addInstruction(superIdx + 1, "invoke-static {}, $WAVE_V_CLASS->clearVoiceNotePlaybackActive()V")
            }
        }

        // 2) Structurally locate ExoPlayer/HeroPlayer PlaybackParameters(float speed, float pitch) constructor
        //    (zero obfuscated class names: matches known android/exoplayer PlaybackParameters types).
        //    resolvePlaybackSpeed strictly checks active voice-note playback context before altering speed.
        val targets = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.type.endsWith("/PlaybackParameters;")) return@classDefForEach
            for (m in cls.methods) {
                if (m.name == "<init>" && m.parameterTypes.map { it.toString() } == listOf("F", "F") && m.implementation != null) {
                    targets.add(cls.type to m.hookId())
                }
            }
        }
        for ((clsType, methodId) in targets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val superIdx = code.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT &&
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
            }
            if (superIdx >= 0) {
                m.addInstructions(
                    superIdx + 1,
                    """
                        invoke-static/range {p1 .. p1}, $WAVE_V_CLASS->resolvePlaybackSpeed(F)F
                        move-result p1
                    """.trimIndent(),
                )
            }
        }
    }
}

// ── 4. Metered Cellular Media Preload Guard ─────────────────────────────────

@Suppress("unused")
val meteredMediaPreloadGuardPatch = bytecodePatch(
    name = "Pause heavy media preload on cellular",
    description = "Pauses background video and rich media pre-fetching when connected to a metered cellular network while allowing explicit user taps to play immediately. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.METERED_MEDIA_PRELOAD_GUARD)

        // Structurally locate HeroPlayer prefetch eligibility helpers containing prefetch string markers
        // returning Z with zero parameters or a single session parameter.
        var hooked = 0
        classDefForEach { cls ->
            if (hooked >= 4 || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (!cls.type.contains("video/heroplayer") && !cls.type.contains("prefetch", ignoreCase = true)) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                if (hooked >= 4 || m.implementation == null) continue
                if (m.returnType == "Z" &&
                    (m.name.equals("shouldPrefetch", ignoreCase = true) ||
                        m.name.equals("isPrefetchEnabled", ignoreCase = true) ||
                        m.name.equals("canPrefetch", ignoreCase = true))
                ) {
                    val mm = mutableClassDefBy(cls.type).methods.first { it.hookId() == m.hookId() }
                    val code = mm.implementation!!.instructions.toList()
                    val rets = code.indices.filter { code[it].opcode == Opcode.RETURN }
                    for (retIdx in rets.sortedDescending()) {
                        val reg = (code[retIdx] as OneRegisterInstruction).registerA
                        mm.replaceInstruction(
                            retIdx,
                            "invoke-static/range {v$reg .. v$reg}, $WAVE_V_CLASS->overridePrefetchAllowed(Z)Z",
                        )
                        mm.addInstructions(
                            retIdx + 1,
                            """
                                move-result v$reg
                                return v$reg
                            """.trimIndent(),
                        )
                    }
                    if (rets.isNotEmpty()) hooked++
                }
            }
        }
    }
}

// ── 5. Compact Quoted Reply Previews ────────────────────────────────────────

@Suppress("unused")
val compactReplyQuotePreviewPatch = bytecodePatch(
    name = "Compact quoted reply previews",
    description = "Clamps oversized quoted-reply snippet previews cleanly to 2 lines with ellipsis so more conversation stays visible on screen (instantly reversible). [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.COMPACT_REPLY_QUOTE_PREVIEW)
    }
}

// ── 6. High-Contrast Chat Timestamps ────────────────────────────────────────

@Suppress("unused")
val highContrastChatTimestampsPatch = bytecodePatch(
    name = "High-contrast chat timestamps",
    description = "Boosts chat timestamp and date divider legibility to WCAG AA contrast in both AMOLED dark and light themes (instantly reversible). [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIGH_CONTRAST_CHAT_TIMESTAMPS)
    }
}

// ── 7. Double-Back Exit Guard ───────────────────────────────────────────────

@Suppress("unused")
val doubleBackExitGuardPatch = bytecodePatch(
    name = "Confirm double-back to exit",
    description = "Requires pressing Back twice within 2 seconds on Messenger's home screen to prevent accidental exits with Android gesture navigation. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.DOUBLE_BACK_EXIT_GUARD)

        val mainCls = classDefByOrNull(MAIN_ACTIVITY_CLASS)
        val backMethod = mainCls?.methods?.firstOrNull {
            it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
        }
        if (backMethod != null && backMethod.localRegisterCount() >= 1) {
            val m = mutableClassDefBy(MAIN_ACTIVITY_CLASS).methods.first { it.hookId() == backMethod.hookId() }
            val orig = m.getInstruction(0)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p0 .. p0}, $WAVE_V_CLASS->shouldInterceptMainBackPress(Landroid/app/Activity;)Z
                    move-result v0
                    if-eqz v0, :zaxor_back_orig
                    return-void
                """.trimIndent(),
                ExternalLabel("zaxor_back_orig", orig),
            )
        }
    }
}

// ── 8. Adaptive Thermal & Battery Scroll Governor ───────────────────────────

@Suppress("unused")
val thermalScrollGovernorPatch = bytecodePatch(
    name = "Adaptive thermal & battery scroll governor",
    description = "Connects AuroraPerformanceGovernor to Messenger's foreground lifecycle to softly cap decorative refresh rate and animations under thermal throttling or Battery Saver without mutating saved preferences. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.THERMAL_SCROLL_GOVERNOR)
    }
}
