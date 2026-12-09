// patches/src/main/kotlin/app/zaxor/patches/discord/media/DiscordWaveOVoiceMediaPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 25 Wave O Voice, Media & Native Audio/PiP/FGS Patches
// Zero hardcoded R8 class names, 100% non-root, zero paid-Nitro bypasses (ZERO 1080p60 / ZERO soundboard bypass!).

package app.zaxor.patches.discord.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_PREFIX
import app.zaxor.patches.discord.shared.DiscordConstants.MAIN_ACTIVITY_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.MEDIA_VIEW_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.NATIVE_WAVE_O_CLASS
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.discordEl
import app.zaxor.patches.discord.shared.discordLocalRegisterCount
import app.zaxor.patches.discord.shared.discordMethodRef
import app.zaxor.patches.discord.shared.discordStringRef
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element

// 1. Bluetooth A2DP call clarity (Structural zero-R8-name AudioManager redirect)
@Suppress("unused")
val discordBluetoothA2dpClarityPatch = patch(
    name = "Bluetooth A2DP call clarity",
    description = "Preserves stereo A2DP Bluetooth music quality during voice calls by guarding AudioManager SCO/communication-mode switches while using your phone's mic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BLUETOOTH_A2DP_CLARITY, jsDefaultOn = true)
        val audioMgr = "Landroid/media/AudioManager;"
        val targets = setOf(
            "setMode(I)V",
            "startBluetoothSco()V",
            "setCommunicationDevice(Landroid/media/AudioDeviceInfo;)Z",
        )
        data class AudioSite(val cls: String, val name: String, val params: List<String>, val ret: String)
        val sites = mutableListOf<AudioSite>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) ||
                cls.type.startsWith("Landroid/") ||
                cls.type.startsWith("Landroidx/") ||
                cls.type.startsWith("Lcom/google/android/")
            ) {
                return@classDefForEach
            }
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                val hasHit = insns.any { ins ->
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val r = ins.discordMethodRef() ?: return@any false
                    r.definingClass == audioMgr && "${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}" in targets
                }
                if (hasHit) {
                    sites.add(AudioSite(cls.type, m.name, m.parameterTypes.map { it.toString() }, m.returnType))
                }
            }
        }
        var replaced = 0
        for (site in sites) {
            val mutM = mutableClassDefBy(site.cls).methods.firstOrNull { m ->
                m.name == site.name &&
                    m.returnType == site.ret &&
                    m.parameterTypes.map { it.toString() } == site.params &&
                    m.implementation != null
            } ?: continue
            val insns = mutM.implementation!!.instructions.toList()
            for ((idx, ins) in insns.withIndex()) {
                if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val r = ins.discordMethodRef() ?: continue
                if (r.definingClass != audioMgr) continue
                val proto = "${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}"
                if (proto !in targets) continue
                val newInsn = when (ins) {
                    is FiveRegisterInstruction -> {
                        val regs = listOf(ins.registerC, ins.registerD, ins.registerE).take(ins.registerCount)
                        val argStr = regs.joinToString(", ") { "v$it" }
                        when (proto) {
                            "setMode(I)V" ->
                                "invoke-static {$argStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothSetMode(Landroid/media/AudioManager;I)V"
                            "startBluetoothSco()V" ->
                                "invoke-static {$argStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothStartSco(Landroid/media/AudioManager;)V"
                            "setCommunicationDevice(Landroid/media/AudioDeviceInfo;)Z" ->
                                "invoke-static {$argStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothSetCommDevice(Landroid/media/AudioManager;Landroid/media/AudioDeviceInfo;)Z"
                            else -> continue
                        }
                    }
                    is RegisterRangeInstruction -> {
                        val endReg = ins.startRegister + ins.registerCount - 1
                        val rangeStr = "v${ins.startRegister} .. v$endReg"
                        when (proto) {
                            "setMode(I)V" ->
                                "invoke-static/range {$rangeStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothSetMode(Landroid/media/AudioManager;I)V"
                            "startBluetoothSco()V" ->
                                "invoke-static/range {$rangeStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothStartSco(Landroid/media/AudioManager;)V"
                            "setCommunicationDevice(Landroid/media/AudioDeviceInfo;)Z" ->
                                "invoke-static/range {$rangeStr}, $NATIVE_WAVE_O_CLASS->guardBluetoothSetCommDevice(Landroid/media/AudioManager;Landroid/media/AudioDeviceInfo;)Z"
                            else -> continue
                        }
                    }
                    else -> continue
                }
                mutM.replaceInstruction(idx, newInsn)
                replaced++
            }
        }
        if (replaced == 0) {
            throw PatchException("Discord: No AudioManager SCO/mode call sites found for bluetooth_a2dp_clarity.")
        }
    }
}

// 2. Video PiP & media playback controls
@Suppress("unused")
val discordBackgroundMediaPipPatch = patch(
    name = "Video PiP & media playback controls",
    description = "Adds Android Picture-in-Picture support on MainActivity, preserves MediaView configuration across PiP transitions, and declares FOREGROUND_SERVICE_MEDIA_PLAYBACK.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BACKGROUND_MEDIA_PIP, jsDefaultOn = true)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val perms = manifest.getElementsByTagName("uses-permission")
            val fgsPerm = "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"
            val hasPerm = (0 until perms.length).any { idx ->
                (perms.item(idx) as? Element)?.getAttribute("android:name") == fgsPerm
            }
            if (!hasPerm) {
                val appEl = manifest.getElementsByTagName("application").item(0)
                val el = manifest.discordEl("uses-permission", "android:name" to fgsPerm)
                if (appEl != null) root.insertBefore(el, appEl) else root.appendChild(el)
            }
            val activities = manifest.getElementsByTagName("activity")
            for (ai in 0 until activities.length) {
                val act = activities.item(ai) as? Element ?: continue
                val actName = act.getAttribute("android:name")
                if (actName == "com.discord.main.MainActivity" || actName.endsWith(".MainActivity")) {
                    act.setAttribute("android:supportsPictureInPicture", "true")
                }
            }
        }

        classDefByOrNull(MAIN_ACTIVITY_DESC)?.let { mainCls ->
            val mutMain = mutableClassDefBy(mainCls.type)
            mutMain.methods.firstOrNull {
                it.name == "onUserLeaveHint" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }?.takeIf { it.discordLocalRegisterCount() >= 1 }?.let { m ->
                val superCall = m.implementation!!.instructions.firstOrNull { ins ->
                    (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        ins.discordMethodRef()?.name == "onUserLeaveHint"
                }?.discordMethodRef()
                if (superCall != null) {
                    val origFirst = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $NATIVE_WAVE_O_CLASS->onActivityUserLeaveHint(Landroid/app/Activity;)Z
                            move-result v0
                            if-eqz v0, :zaxor_pip_leave_orig
                            invoke-super/range { p0 .. p0 }, $superCall
                            return-void
                        """.trimIndent(),
                        ExternalLabel("zaxor_pip_leave_orig", origFirst),
                    )
                }
            }

            mutMain.methods.filter {
                it.name == "onPictureInPictureModeChanged" &&
                    it.returnType == "V" &&
                    it.parameterTypes.firstOrNull()?.toString() == "Z" &&
                    it.implementation != null
            }.forEach { m ->
                m.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p1 }, $NATIVE_WAVE_O_CLASS->onActivityPipChanged(Landroid/app/Activity;Z)V",
                )
            }
        }

        classDefByOrNull(MEDIA_VIEW_DESC)?.let { mvCls ->
            val mutMv = mutableClassDefBy(mvCls.type)
            mutMv.methods.firstOrNull {
                it.name == "onConfigurationChanged" &&
                    it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/res/Configuration;") &&
                    it.implementation != null
            }?.takeIf { it.discordLocalRegisterCount() >= 1 }?.let { m ->
                val superCall = m.implementation!!.instructions.firstOrNull { ins ->
                    (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
                        ins.discordMethodRef()?.name == "onConfigurationChanged"
                }?.discordMethodRef()
                if (superCall != null) {
                    val origFirst = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $NATIVE_WAVE_O_CLASS->shouldKeepVideoConfig(Landroid/view/View;)Z
                            move-result v0
                            if-eqz v0, :zaxor_mv_cfg_orig
                            invoke-super/range { p0 .. p1 }, $superCall
                            return-void
                        """.trimIndent(),
                        ExternalLabel("zaxor_mv_cfg_orig", origFirst),
                    )
                }
            }
        }
    }
}

// 3. Auto-compress large media uploads
@Suppress("unused")
val discordCompressLargeUploadsPatch = patch(
    name = "Auto-compress large media uploads",
    description = "Compresses oversized photos natively with EXIF upright correction and binary-search JPEG/WebP quality to fit cleanly under your real Discord upload limit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COMPRESS_LARGE_UPLOADS, jsDefaultOn = true) }
}

// 4. Send audio files as voice messages
@Suppress("unused")
val discordAudioToVoiceMessagePatch = patch(
    name = "Send audio files as voice messages",
    description = "Converts local audio files on Android 10+ into OGG/Opus with a 256-bin waveform via the native bridge so they send cleanly as voice messages.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.AUDIO_TO_VOICE_MESSAGE, jsDefaultOn = false) }
}

// 5. Android 14-17 screenshare FGS fix (STRICTLY OS crash fix — ZERO 1080p60 Nitro quality bypass!)
@Suppress("unused")
val discordScreenshareFgsCompatFixPatch = patch(
    name = "Android 14-17 screenshare FGS fix",
    description = "Fixes Android 14-17 ForegroundService permission crashes during standard screensharing by removing the redundant RECORD_AUDIO pre-gate next to FOREGROUND_SERVICE_MEDIA_PROJECTION.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.SCREENSHARE_FGS_COMPAT_FIX, jsDefaultOn = true)
        val permMic = "android.permission.FOREGROUND_SERVICE_MICROPHONE"
        val permMp = "android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION"
        val permRec = "android.permission.RECORD_AUDIO"

        data class FgsSite(val cls: String, val name: String, val params: List<String>, val ret: String)
        val candidates = mutableListOf<FgsSite>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                var hasMic = false
                var hasMp = false
                var hasRec = false
                for (ins in insns) {
                    when (ins.discordStringRef()) {
                        permMic -> hasMic = true
                        permMp -> hasMp = true
                        permRec -> hasRec = true
                    }
                }
                if (hasMic && hasMp && hasRec) {
                    candidates.add(FgsSite(cls.type, m.name, m.parameterTypes.map { it.toString() }, m.returnType))
                }
            }
        }
        var fixed = 0
        for (site in candidates) {
            val mutM = mutableClassDefBy(site.cls).methods.firstOrNull { m ->
                m.name == site.name &&
                    m.returnType == site.ret &&
                    m.parameterTypes.map { it.toString() } == site.params &&
                    m.implementation != null
            } ?: continue
            val insns = mutM.implementation!!.instructions.toList()
            val mpIdx = insns.indexOfFirst {
                (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                    it.discordStringRef() == permMp
            }
            if (mpIdx < 0) continue
            val recIdx = (mpIdx + 1 until minOf(mpIdx + 8, insns.size)).firstOrNull { idx ->
                val ins = insns[idx]
                (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ins.discordStringRef() == permRec
            } ?: continue
            val reg = (insns[recIdx] as OneRegisterInstruction).registerA
            mutM.replaceInstruction(recIdx, "const-string v$reg, \"$permMp\"")
            fixed++
        }
        if (fixed == 0) {
            throw PatchException("Discord: Structural screenshare ForegroundService permission check not found.")
        }
    }
}

// 6. Reanimated 4 & navigation animation engine
@Suppress("unused")
val discordReanimatedSmoothEnginePatch = patch(
    name = "Reanimated 4 & navigation animation engine",
    description = "Dynamically scales Reanimated timing/spring presets, BaseAnimationBuilder, bottom sheets, and React Navigation transitions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.REANIMATED_SMOOTH_ENGINE, jsDefaultOn = false) }
}

// 7. Save message attachments
@Suppress("unused")
val discordSaveMessageAttachmentsPatch = patch(
    name = "Save message attachments",
    description = "Adds sequential 1-tap attachment saving to Downloads via Discord's NativeMediaManagerModule.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SAVE_MESSAGE_ATTACHMENTS, jsDefaultOn = true) }
}

// 8. Download voice messages button
@Suppress("unused")
val discordDownloadVoiceMessagesPatch = patch(
    name = "Download voice messages button",
    description = "Adds a download CTA button under voice messages (flags & 8192) to save the original lossless .ogg Opus file.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.DOWNLOAD_VOICE_MESSAGES, jsDefaultOn = true) }
}

// 9. Save avatars, banners & server icons
@Suppress("unused")
val discordSaveProfileServerMediaPatch = patch(
    name = "Save avatars, banners & server icons",
    description = "Provides 1-tap full-resolution download and CDN link copying for user avatars, server avatars, banners, and guild icons.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.SAVE_PROFILE_SERVER_MEDIA, jsDefaultOn = true) }
}

// 10. Browse & save server emojis & stickers
@Suppress("unused")
val discordBrowseSaveExpressionsPatch = patch(
    name = "Browse & save server emojis & stickers",
    description = "Adds a searchable server emoji and sticker browser with CDN link copy and local gallery saving (zero Nitro bypass).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.BROWSE_SAVE_EXPRESSIONS, jsDefaultOn = true) }
}

// 11. Reverse image search
@Suppress("unused")
val discordReverseImageSearchPatch = patch(
    name = "Reverse image search",
    description = "Launches Google Lens, SauceNAO, TinEye, IQDB, or Yandex reverse search from message images, stickers, avatars, and server icons.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.REVERSE_IMAGE_SEARCH, jsDefaultOn = false) }
}

// 12. Favourite any image or video
@Suppress("unused")
val discordFavouriteAnyMediaPatch = patch(
    name = "Favourite any image or video",
    description = "Enables starring static images and videos in the media viewer into your GIF favourites grid with clean JPEG thumbnails.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FAVOURITE_ANY_MEDIA, jsDefaultOn = true) }
}

// 13. Bring back Tenor GIFs
@Suppress("unused")
val discordBringBackTenorGifsPatch = patch(
    name = "Bring back Tenor GIFs",
    description = "Restores Tenor GIF search and trending results using tinywebp tiles with a 10-minute cache and 6-second timeout.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.BRING_BACK_TENOR_GIFS, jsDefaultOn = false) }
}

// 14. Show file sizes when attaching
@Suppress("unused")
val discordPickerFileSizesPatch = patch(
    name = "Show file sizes when attaching",
    description = "Overlays formatted file sizes on media picker tiles before attaching photos or videos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PICKER_FILE_SIZES, jsDefaultOn = true) }
}

// 15. Copy Spotify track & 640px cover art
@Suppress("unused")
val discordCopySpotifyTrackArtPatch = patch(
    name = "Copy Spotify track & 640px cover art",
    description = "Reads PresenceStore Spotify listening activity to copy song/artist/URL, open in Spotify, or download 640px cover art.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.COPY_SPOTIFY_TRACK_ART, jsDefaultOn = true) }
}

// 16. Voice volume boost (up to 400%)
@Suppress("unused")
val discordVoiceVolumeBoostPatch = patch(
    name = "Voice volume boost (up to 400%)",
    description = "Raises local WebRTC per-user and stream volume slider ceilings above 200% up to 400% for quiet microphones.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_VOLUME_BOOST, jsDefaultOn = true) }
}

// 17. Voice channel options (volume/output/sounds)
@Suppress("unused")
val discordVoiceChannelOptionsPatch = patch(
    name = "Voice channel options (volume/output/sounds)",
    description = "Applies preferred call volume, preferred audio output device, and muted join/leave sound cues on voice connect (zero paid soundboard bypass).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_CHANNEL_OPTIONS, jsDefaultOn = false) }
}

// 18. Prevent voice note cancel
@Suppress("unused")
val discordPreventVoiceNoteCancelPatch = patch(
    name = "Prevent voice note cancel",
    description = "Guards VoiceMessagesUIStore and VoiceMessageUtils.endAudioRecording against accidental gesture slips discarding recordings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PREVENT_VOICE_NOTE_CANCEL, jsDefaultOn = true) }
}

// 19. Voice call sleep timer
@Suppress("unused")
val discordVoiceSleepTimerPatch = patch(
    name = "Voice call sleep timer",
    description = "Local 15-120 minute countdown timer displaying a 1-minute warning before cleanly disconnecting from voice.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_SLEEP_TIMER, jsDefaultOn = false) }
}

// 20. Call connect & join haptic vibration
@Suppress("unused")
val discordCallHapticVibrationPatch = patch(
    name = "Call connect & join haptic vibration",
    description = "Triggers crisp haptic feedback on default-context voice connect, disconnect, and first participant joining an empty call.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.CALL_HAPTIC_VIBRATION, jsDefaultOn = false) }
}

// 21. Voice channel join & leave alerts
@Suppress("unused")
val discordVoiceJoinLeaveAlertsPatch = patch(
    name = "Voice channel join & leave alerts",
    description = "Displays subtle join and leave toasts for your active voice channel and maintains a local chronological session log.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_JOIN_LEAVE_ALERTS, jsDefaultOn = false) }
}

// 22. Voice call wellness suite
@Suppress("unused")
val discordVoiceCallWellnessPatch = patch(
    name = "Voice call wellness suite",
    description = "Unified voice companion with post-call duration summary, alone alert, muted-join reminder, join count, late-night notice, and session total.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_CALL_WELLNESS, jsDefaultOn = false) }
}

// 23. Force Krisp fullband noise cancellation
@Suppress("unused")
val discordForceKrispFullbandPatch = patch(
    name = "Force Krisp fullband noise cancellation",
    description = "Enables on-device Krisp fullband voice noise cancellation locally on Android devices (standard local DSP feature).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FORCE_KRISP_FULLBAND, jsDefaultOn = false) }
}

// 24. Voice channel status editor
@Suppress("unused")
val discordVoiceChannelStatusEditorPatch = patch(
    name = "Voice channel status editor",
    description = "Adds voice channel status editing to voice channel hold menus (enforced by Discord server permissions).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_CHANNEL_STATUS_EDITOR, jsDefaultOn = false) }
}

// 25. Live voice call timer badge
@Suppress("unused")
val discordLiveVoiceCallTimerPatch = patch(
    name = "Live voice call timer badge",
    description = "Displays a live tabular-nums MM:SS / H:MM:SS elapsed call duration badge directly in voice headers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.LIVE_VOICE_CALL_TIMER, jsDefaultOn = true) }
}
