/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessengerWaveDPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave D 8 Flagship Patches (112 -> 119)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_TRACKING
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE10_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val x0rSendAnyFilePatch = bytecodePatch(
    name = "X0R Send any file attachment",
    description = "Unlocks Android's system document picker to attach and send arbitrary file formats (.zip, .pdf, .apk, .mp3, .docx) into Messenger chats. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SEND_ANY_FILE)
    }
}

@Suppress("unused")
val x0rQuickMacrosPatch = bytecodePatch(
    name = "X0R Quick macros & slash commands",
    description = "Expands custom slash triggers (/stk, /dc, /calc 250000*4) inline in the chat composer and adds a Liquid Glass quick-reply snippet sheet. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_QUICK_MACROS)

        // Structurally hook EditText-derived composer classes onAttachedToWindow() to attach the
        // lightweight slash-command TextWatcher (zero hardcoded LX/* symbols).
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val superCls = cls.superclass ?: return@classDefForEach
            if (!superCls.contains("EditText")) return@classDefForEach
            if (!cls.type.contains("composer", ignoreCase = true) && !cls.type.contains("Composer")) return@classDefForEach
            val mCls = mutableClassDefBy(cls.type)
            mCls.methods.firstOrNull {
                it.name == "onAttachedToWindow" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }?.addInstructions(
                0,
                "invoke-static {p0}, $WAVE10_CLASS->attachMacroWatcherToComposer(Landroid/widget/EditText;)V",
            )
        }
    }
}

@Suppress("unused")
val x0rVoiceSpeedStudioPatch = bytecodePatch(
    name = "X0R Free voice playback speed (0.75x-3.0x)",
    description = "Unlocks custom voice note playback speeds from 0.75x up to 3.0x via Android MediaPlayer PlaybackParams with a Liquid Glass speed picker. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_VOICE_SPEED_STUDIO)

        // Structurally intercept MediaPlayer.start() call sites inside Messenger audio/voice player classes
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val low = cls.type.lowercase()
            if (!low.contains("audio") && !low.contains("voice") && !low.contains("player") && !low.contains("clip")) return@classDefForEach
            val matchingSigs = cls.methods.filter { m ->
                m.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Landroid/media/MediaPlayer;" && ref.name == "start" && ref.parameterTypes.isEmpty()
                } == true
            }.map { it.name + it.parameterTypes.joinToString("") + it.returnType }
            if (matchingSigs.isEmpty()) return@classDefForEach

            val mCls = mutableClassDefBy(cls.type)
            for (m in mCls.methods) {
                val sig = m.name + m.parameterTypes.joinToString("") + m.returnType
                if (sig !in matchingSigs) continue
                val insns = m.implementation!!.instructions.toList()
                val callIndices = insns.indices.filter { idx ->
                    val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    ref?.definingClass == "Landroid/media/MediaPlayer;" && ref.name == "start" && ref.parameterTypes.isEmpty()
                }.sortedDescending()
                for (idx in callIndices) {
                    val callIns = insns[idx]
                    val mpReg = when (callIns) {
                        is FiveRegisterInstruction -> callIns.registerC
                        is RegisterRangeInstruction -> callIns.startRegister
                        else -> -1
                    }
                    if (mpReg >= 0) {
                        m.addInstructions(
                            idx,
                            "invoke-static/range {v$mpReg .. v$mpReg}, $WAVE10_CLASS->applyVoicePlaybackSpeed(Landroid/media/MediaPlayer;)V",
                        )
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val x0rPrivacyBlurModePatch = bytecodePatch(
    name = "X0R Privacy anti-peep blur mode",
    description = "Applies a 1-tap Liquid Glass privacy blur shield over Messenger in public places or screen recordings with a 5-second tap-to-peek toggle. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_PRIVACY_BLUR_MODE)

        mutableClassDefByOrNull(MAIN_ACTIVITY_CLASS)?.methods
            ?.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null }
            ?.addInstructions(
                0,
                "invoke-static {p0}, $WAVE10_CLASS->applyPrivacyBlurToActivity(Landroid/app/Activity;)V",
            )
    }
}

@Suppress("unused")
val x0rCustomWallpaperPatch = bytecodePatch(
    name = "X0R Per-chat custom wallpaper",
    description = "Applies a custom local gallery image as a per-conversation chat wallpaper with an automatic dark readability scrim. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CUSTOM_WALLPAPER)
    }
}

@Suppress("unused")
val x0rAvatarHdViewerPatch = bytecodePatch(
    name = "X0R Avatar HD zoom & saver",
    description = "Lets you view and download full-resolution profile avatars through the Liquid Glass quality downloader with real file-size probing. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_AVATAR_HD_VIEWER)
    }
}

@Suppress("unused")
val x0rDoubleTapActionPatch = bytecodePatch(
    name = "X0R Custom double-tap gesture",
    description = "Prevents accidental double-tap heart reactions while scrolling chat history or switches double-tap priority to copy/translate. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DOUBLE_TAP_ACTION)

        // Structurally guard GestureDetector.OnDoubleTapListener.onDoubleTap(MotionEvent)Z in message row handlers
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val low = cls.type.lowercase()
            if (!low.contains("reaction") && !low.contains("doubletap") && !low.contains("message")) return@classDefForEach
            val matching = cls.methods.filter { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name == "onDoubleTap" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/view/MotionEvent;") &&
                    m.returnType == "Z" &&
                    m.implementation != null
            }
            if (matching.isEmpty()) return@classDefForEach
            val mCls = mutableClassDefBy(cls.type)
            for (m in mCls.methods) {
                if (m.name == "onDoubleTap" && m.returnType == "Z" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/view/MotionEvent;") &&
                    m.implementation != null
                ) {
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $WAVE10_CLASS->shouldSuppressDoubleTapReaction()Z
                            move-result v0
                            if-eqz v0, :zaxor_allow_dt
                            const/4 v0, 0x1
                            return v0
                            :zaxor_allow_dt
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

@Suppress("unused")
val x0rSmartCacheCleanerPatch = bytecodePatch(
    name = "X0R 1-tap smart cache cleaner",
    description = "Measures Messenger's bloated image/video cache directories and reclaims storage in one tap via a Liquid Glass sheet while 100% preserving login and X0R Recalled Vault. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_TRACKING)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SMART_CACHE_CLEANER)
    }
}
