/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val DATA_SOURCE = "Landroid/media/MediaPlayer;->setDataSource(Landroid/content/Context;Landroid/net/Uri;)V"
private const val CHANNEL_SET_SOUND =
    "Landroid/app/NotificationChannel;->setSound(Landroid/net/Uri;Landroid/media/AudioAttributes;)V"
private const val MANAGER_CREATE_CHANNEL =
    "Landroid/app/NotificationManager;->createNotificationChannel(Landroid/app/NotificationChannel;)V"

private val soundProviderPatch = patch{
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0)
            val provider = document.createElement("provider")
            provider.setAttribute("android:name", SOUND_PROVIDER_CLASS)
            provider.setAttribute("android:authorities",
                document.documentElement.getAttribute("package") + ".zaxor.sounds")
            provider.setAttribute("android:exported", "false")
            provider.setAttribute("android:grantUriPermissions", "true")
            application.appendChild(provider)
        }
    }
}

private object NotificationChannelBuilderFingerprint : Fingerprint(
    returnType = "Landroid/app/Notification\$Builder;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    filters = listOf(methodCall(definingClass = "Landroid/app/Notification\$Builder;", name = "<init>")),
)

private object IncomingRingtoneFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/net/Uri;", name = "parse"),
        methodCall(definingClass = "Landroid/media/MediaPlayer;", name = "setDataSource"),
        methodCall(definingClass = "Landroid/media/MediaPlayer;", name = "setLooping"),
        methodCall(definingClass = "Landroid/media/MediaPlayer;", name = "prepareAsync"),
        string("startRingTone "),
        string("Ringer"),
    ),
)

private object OneShotNotificationFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        string("OneShotSoundFirer"),
        methodCall(definingClass = "Landroid/media/RingtoneManager;", name = "getDefaultUri"),
        methodCall(definingClass = "Landroid/media/MediaPlayer;", name = "setDataSource"),
        methodCall(definingClass = "Landroid/media/MediaPlayer;", name = "start"),
    ),
)

internal val customSoundsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, soundProviderPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CUSTOM_SOUNDS)
        check(IncomingRingtoneFingerprint.matchAll(1..1).size == 1)
        val method = IncomingRingtoneFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        val index = instructions.indices.single {
            instructions[it].opcode == Opcode.INVOKE_VIRTUAL &&
                (instructions[it] as? ReferenceInstruction)?.reference?.toString() == DATA_SOURCE
        }
        val call = instructions[index] as FiveRegisterInstruction
        check(call.registerCount == 3)
        method.replaceInstruction(index,
            "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, " +
                "$CUSTOM_SOUNDS->setRingtoneDataSource(Landroid/media/MediaPlayer;Landroid/content/Context;Landroid/net/Uri;)V")

        check(OneShotNotificationFingerprint.matchAll(1..1).size == 1)
        val oneShot = OneShotNotificationFingerprint.method
        val oneShotInstructions = oneShot.implementation!!.instructions.toList()
        val oneShotIndex = oneShotInstructions.indices.single {
            oneShotInstructions[it].opcode == Opcode.INVOKE_VIRTUAL &&
                (oneShotInstructions[it] as? ReferenceInstruction)?.reference?.toString() == DATA_SOURCE
        }
        val oneShotCall = oneShotInstructions[oneShotIndex] as FiveRegisterInstruction
        check(oneShotCall.registerCount == 3)
        oneShot.replaceInstruction(oneShotIndex,
            "invoke-static {v${oneShotCall.registerC}, v${oneShotCall.registerD}, v${oneShotCall.registerE}}, " +
                "$CUSTOM_SOUNDS->setNotificationDataSource(Landroid/media/MediaPlayer;Landroid/content/Context;Landroid/net/Uri;)V")

        check(NotificationChannelBuilderFingerprint.matchAll(1..1).size == 1)
        val builder = NotificationChannelBuilderFingerprint.method
        check(builder.implementation!!.registerCount == 3)
        builder.replaceInstruction(0,
            "invoke-static {p0, p1}, $CUSTOM_SOUNDS->notificationBuilder(Landroid/content/Context;Ljava/lang/String;)Landroid/app/Notification\$Builder;")
        builder.replaceInstruction(1, "move-result-object v0")

        // Guard Android 8+ NotificationChannel.setSound & NotificationManager.createNotificationChannel
        // synthetic bridges so Zalo cannot silently blank user-customized notification channel sounds.
        val soundGuardHooks = mutableListOf<MutableMethod>()
        var setSoundBridges = 0
        var createChannelBridges = 0
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (orig in cls.methods) {
                if (!AccessFlags.STATIC.isSet(orig.accessFlags) || orig.returnType != "V") continue
                val insns = orig.implementation?.instructions?.toList() ?: continue
                if (insns.size > 10) continue
                val setSoundIdx = insns.indexOfFirst { ins ->
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        (ins as? ReferenceInstruction)?.reference?.toString() == CHANNEL_SET_SOUND
                }
                if (setSoundIdx >= 0) {
                    val call = insns[setSoundIdx] as? FiveRegisterInstruction ?: continue
                    if (call.registerCount != 3) continue
                    val mut = mutableClassDefBy(cls).methods.single {
                        it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                    }
                    mut.replaceInstruction(
                        setSoundIdx,
                        "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, " +
                            "$NOTIFICATION_SOUND_GUARD->applyChannelSound(Landroid/app/NotificationChannel;Landroid/net/Uri;Landroid/media/AudioAttributes;)V",
                    )
                    soundGuardHooks.add(mut)
                    setSoundBridges++
                    continue
                }
                if (orig.parameterTypes.map(CharSequence::toString) == listOf(
                        "Landroid/app/NotificationManager;",
                        "Landroid/app/NotificationChannel;",
                    )
                ) {
                    val createIdx = insns.indexOfFirst { ins ->
                        ins.opcode == Opcode.INVOKE_VIRTUAL &&
                            (ins as? ReferenceInstruction)?.reference?.toString() == MANAGER_CREATE_CHANNEL
                    }
                    if (createIdx >= 0) {
                        val call = insns[createIdx] as? FiveRegisterInstruction ?: continue
                        if (call.registerCount != 2) continue
                        val mut = mutableClassDefBy(cls).methods.single {
                            it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                        }
                        mut.replaceInstruction(
                            createIdx,
                            "invoke-static {v${call.registerC}, v${call.registerD}}, " +
                                "$NOTIFICATION_SOUND_GUARD->createNotificationChannelGuarded(Landroid/app/NotificationManager;Landroid/app/NotificationChannel;)V",
                        )
                        soundGuardHooks.add(mut)
                        createChannelBridges++
                    }
                }
            }
        }
        check(setSoundBridges >= 2 && createChannelBridges >= 1) {
            "Expected NotificationChannel sound guard bridges (found setSound=$setSoundBridges, createChannel=$createChannelBridges)"
        }

        val allHooks = mutableListOf(method, oneShot, builder)
        allHooks.addAll(soundGuardHooks)
        registerHooks(PatchId.CUSTOM_SOUNDS, *allHooks.toTypedArray())
        attachZaxorSettings("attachCustomSounds")
    }
}
