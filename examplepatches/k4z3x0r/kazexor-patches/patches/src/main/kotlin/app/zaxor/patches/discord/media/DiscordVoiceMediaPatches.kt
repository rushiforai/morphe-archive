// patches/src/main/kotlin/app/zaxor/patches/discord/media/DiscordVoiceMediaPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 9 Voice, Media & Performance Patches

package app.zaxor.patches.discord.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.AUDIO_PLAYER_MODULE_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_VOICE_MEDIA
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_PREFIX
import app.zaxor.patches.discord.shared.DiscordConstants.FAST_IMAGE_MANAGER_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.GIF_PAUSE_CLASS
import app.zaxor.patches.discord.shared.DiscordConstants.HOOKS_CLASS
import app.zaxor.patches.discord.shared.DiscordConstants.READABLE_ARRAY_DESC
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.discordLocalRegisterCount
import app.zaxor.patches.discord.shared.discordMethodRef
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

// 1. Pause GIFs in the GIF picker (Version-resilient Android View bridge overloads — zero R8 ReactImageView dependency!)
@Suppress("unused")
val discordPauseGifPickerPatch = patch(
    name = "Pause GIFs in the GIF picker",
    description = "Pauses GIF animations in picker grids (search, categories, favorites) to save battery and keep scrolling silky smooth while allowing long-press previews to animate.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.PAUSE_GIF_PICKER, jsDefaultOn = true)
        val manager = classDefByOrNull(FAST_IMAGE_MANAGER_DESC)
            ?: throw PatchException("Discord: FastImageViewManager ($FAST_IMAGE_MANAGER_DESC) not found.")
        val mut = mutableClassDefBy(manager.type)

        // Hook unobfuscated View bridge overloads (immune to R8 renaming of ReactImageView across versions!).
        val setSource = mut.methods.firstOrNull { m ->
            m.name == "setSource" &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.implementation != null &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "Landroid/view/View;" &&
                m.parameterTypes[1].toString() == READABLE_ARRAY_DESC
        } ?: mut.methods.firstOrNull { m ->
            m.name == "setSource" &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.implementation != null &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[1].toString() == READABLE_ARRAY_DESC
        } ?: throw PatchException("Discord: FastImageViewManager.setSource(_, ReadableArray) not found.")

        setSource.addInstruction(
            0,
            "invoke-static/range { p1 .. p2 }, $GIF_PAUSE_CLASS->onSetSource(Landroid/view/View;Ljava/lang/Object;)V",
        )

        val onAfterUpdate = mut.methods.firstOrNull { m ->
            m.name == "onAfterUpdateTransaction" &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.implementation != null &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/view/View;"
        } ?: mut.methods.firstOrNull { m ->
            m.name == "onAfterUpdateTransaction" &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.implementation != null &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString().startsWith("L")
        } ?: throw PatchException("Discord: FastImageViewManager.onAfterUpdateTransaction(_) not found.")

        val onAfterInsns = onAfterUpdate.implementation!!.instructions.toList()
        val hasReturnVoid = onAfterInsns.any { it.opcode == Opcode.RETURN_VOID }
        if (!hasReturnVoid || isParamRegisterClobbered(onAfterUpdate, 0, 1)) {
            onAfterUpdate.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $GIF_PAUSE_CLASS->onTransactionDeferred(Ljava/lang/Object;Landroid/view/View;)V",
            )
        } else {
            insertSafeReturnVoidHook(
                onAfterUpdate,
                "invoke-static/range { p0 .. p1 }, $GIF_PAUSE_CLASS->onTransaction(Ljava/lang/Object;Landroid/view/View;)V",
                "DiscordGifGridPause",
                0,
                1,
            )
        }
    }
}

// 2. Keep media & voice playing in background
@Suppress("unused")
val discordKeepMediaPlayingPatch = patch(
    name = "Keep media & voice playing in background",
    description = "Prevents AudioPlayerModule.pauseCurrentPlayer(remember=true) from stopping voice messages and audio files when Discord goes to the background.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.KEEP_MEDIA_PLAYING, jsDefaultOn = true)
        val audioCls = classDefByOrNull(AUDIO_PLAYER_MODULE_DESC)
            ?: throw PatchException("Discord: AudioPlayerModule ($AUDIO_PLAYER_MODULE_DESC) not found.")
        val pauseMethod = mutableClassDefBy(audioCls.type).methods.firstOrNull { m ->
            m.name == "pauseCurrentPlayer" &&
                m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Z")
        } ?: throw PatchException("Discord: AudioPlayerModule.pauseCurrentPlayer(Z)V not found.")

        if (pauseMethod.discordLocalRegisterCount() < 1) {
            throw PatchException("Discord: pauseCurrentPlayer lacks 1 scratch register.")
        }
        val argReg = if (AccessFlags.STATIC.isSet(pauseMethod.accessFlags)) "p0" else "p1"
        val origFirst = pauseMethod.getInstruction(0)
        pauseMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { $argReg .. $argReg }, $HOOKS_CLASS->shouldKeepBackgroundAudio(Z)Z
                move-result v0
                if-eqz v0, :zaxor_keep_audio_orig
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_keep_audio_orig", origFirst),
        )
    }
}

// 3. Full-resolution image loading
@Suppress("unused")
val discordFullResImagesPatch = patch(
    name = "Full-resolution image loading",
    description = "Strips lossy CDN ?width=&height=&format=webp downscaling query parameters from Discord image URLs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.FULL_RES_IMAGES, jsDefaultOn = true) }
}

// 4. Auto-mute / deafen on voice join
@Suppress("unused")
val discordAutoMuteVoiceJoinPatch = patch(
    name = "Auto-mute / deafen on voice join",
    description = "Automatically mutes your microphone when joining a voice channel to prevent accidental hot-mic noise.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.AUTO_MUTE_VOICE_JOIN, jsDefaultOn = false) }
}

// 5. Voice call timer & alone alert
@Suppress("unused")
val discordVoiceCallTimerAlertPatch = patch(
    name = "Voice call timer & alone alert",
    description = "Tracks active voice session duration and alerts when everyone else leaves the voice channel.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.VOICE_CALL_TIMER_ALERT, jsDefaultOn = true) }
}

// 6. Prevent AFK voice disconnect
@Suppress("unused")
val discordPreventAfkDisconnectPatch = patch(
    name = "Prevent AFK voice disconnect",
    description = "Suppresses the local 3-minute solo voice channel auto-disconnect idle timer.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.PREVENT_AFK_DISCONNECT, jsDefaultOn = false) }
}

// 7. Native animation speed & smoothness (Reanimated 4 Reduced Motion + CSS DurationScale + FragmentAnim)
@Suppress("unused")
val discordAnimationSpeedBoostPatch = patch(
    name = "Native animation speed & smoothness",
    description = "Scales Reanimated 4 CSS transitions, Reduced Motion instant toggle, and Android Fragment/Screen animations live (clamped >= 1ms to prevent view leaks).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.ANIMATION_SPEED_BOOST, jsDefaultOn = false)
        var hooksApplied = 0

        // 1) Reanimated 4 NativeProxy.getIsReducedMotion()Z
        classDefByOrNull("Lcom/swmansion/reanimated/NativeProxy;")?.let { cls ->
            mutableClassDefBy(cls.type).methods.firstOrNull {
                it.name == "getIsReducedMotion" && it.parameterTypes.isEmpty() && it.returnType == "Z"
            }?.takeIf { it.discordLocalRegisterCount() >= 1 }?.let { m ->
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isAnimInstant()Z
                        move-result v0
                        if-eqz v0, :zaxor_reanim_rm_orig
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_reanim_rm_orig", orig),
                )
                hooksApplied++
            }
        }

        // 2) Reanimated 4 CSS DurationScale.effectiveScale(Context)F
        classDefByOrNull("Lcom/swmansion/reanimated/css/DurationScale;")?.let { cls ->
            mutableClassDefBy(cls.type).methods.firstOrNull {
                it.name == "effectiveScale" &&
                    it.returnType == "F" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/content/Context;")
            }?.takeIf { it.discordLocalRegisterCount() >= 1 }?.let { m ->
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isAnimSpeedActive()Z
                        move-result v0
                        if-eqz v0, :zaxor_css_scale_orig
                        invoke-static {}, $HOOKS_CLASS->getAnimScale()F
                        move-result v0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_css_scale_orig", orig),
                )
                hooksApplied++
            }
        }

        // 3) Structural FragmentAnim AnimationUtils.loadAnimation & AnimatorInflater.loadAnimator redirect
        val animLoadSig = "Landroid/view/animation/AnimationUtils;->loadAnimation(Landroid/content/Context;I)Landroid/view/animation/Animation;"
        val atorLoadSig = "Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;"
        data class FragAnimSig(val cls: String, val name: String, val params: List<String>, val ret: String)
        val fragmentAnimMethods = mutableListOf<FragAnimSig>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val insns = m.implementation?.instructions ?: continue
                var hasAnim = false
                var hasAtor = false
                for (ins in insns) {
                    val r = ins.discordMethodRef() ?: continue
                    val sig = "${r.definingClass}->${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}"
                    if (sig == animLoadSig) hasAnim = true
                    if (sig == atorLoadSig) hasAtor = true
                }
                if (hasAnim && hasAtor) {
                    fragmentAnimMethods.add(FragAnimSig(cls.type, m.name, m.parameterTypes.map { it.toString() }, m.returnType))
                }
            }
        }
        for (sigKey in fragmentAnimMethods) {
            val mutM = mutableClassDefBy(sigKey.cls).methods.firstOrNull {
                it.name == sigKey.name &&
                    it.returnType == sigKey.ret &&
                    it.parameterTypes.map { p -> p.toString() } == sigKey.params &&
                    it.implementation != null
            } ?: continue
            val insns = mutM.implementation!!.instructions.toList()
            for ((idx, ins) in insns.withIndex()) {
                if (ins.opcode != Opcode.INVOKE_STATIC && ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                val r = ins.discordMethodRef() ?: continue
                val sig = "${r.definingClass}->${r.name}(${r.parameterTypes.joinToString("")})${r.returnType}"
                val targetCall = when (sig) {
                    animLoadSig -> "$HOOKS_CLASS->loadAnimation(Landroid/content/Context;I)Landroid/view/animation/Animation;"
                    atorLoadSig -> "$HOOKS_CLASS->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;"
                    else -> continue
                }
                val newInsn = when (ins) {
                    is FiveRegisterInstruction -> "invoke-static {v${ins.registerC}, v${ins.registerD}}, $targetCall"
                    is RegisterRangeInstruction -> "invoke-static/range {v${ins.startRegister} .. v${ins.startRegister + 1}}, $targetCall"
                    else -> continue
                }
                mutM.replaceInstruction(idx, newInsn)
                hooksApplied++
            }
        }

        if (hooksApplied == 0) {
            throw PatchException("Discord: No native animation speed targets matched on this APK.")
        }
    }
}

// 8. 120Hz high refresh rate
@Suppress("unused")
val discordHighRefreshRatePatch = patch(
    name = "120Hz high refresh rate",
    description = "Requests the highest supported display refresh mode on Discord activities for smooth chat scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.HIGH_REFRESH_RATE, jsDefaultOn = true) }
}

// 9. Keep screen awake in calls & viewer
@Suppress("unused")
val discordKeepScreenAwakePatch = patch(
    name = "Keep screen awake in calls & viewer",
    description = "Maintains an extension-owned FLAG_KEEP_SCREEN_ON during active media viewing and voice sessions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_VOICE_MEDIA)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markDiscordFeatureApplied(DiscordFeatureId.KEEP_SCREEN_AWAKE, jsDefaultOn = true) }
}
