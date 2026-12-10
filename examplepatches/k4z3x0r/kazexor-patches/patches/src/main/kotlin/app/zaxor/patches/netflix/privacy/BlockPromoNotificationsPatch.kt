/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/BlockPromoNotificationsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Block promo push notifications & permission nags

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.replaceVirtualWithStatic
import app.zaxor.patches.netflix.shared.stringConstants
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private val NOTIFY_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "notifyCompat",
    listOf("Landroid/app/NotificationManager;", "I", "Landroid/app/Notification;"),
    "V",
)

private val NOTIFY_TAGGED_TARGET = ImmutableMethodReference(
    RUNTIME_CLASS,
    "notifyTaggedCompat",
    listOf("Landroid/app/NotificationManager;", "Ljava/lang/String;", "I", "Landroid/app/Notification;"),
    "V",
)

@Suppress("unused")
val blockPromoNotificationsPatch = bytecodePatch(
    name = "Block promo notifications & permission nags",
    description = "Suppresses marketing/recommendation push notifications (messages & NGC channels) and \"Turn on Notifications\" nag dialogs while preserving playback and download notifications. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.BLOCK_PROMO_NOTIFICATIONS)

        var notifyRewritten = 0
        var nagHooked = 0

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // 1. Suppress Notification Permission Nag controller (o.oho)
            val strings = cls.methods.flatMap { it.stringConstants() }.toSet()
            if ("KEY_REMIND_ME_PROMPT_SHOWN_TIMESTAMP" in strings && "android.permission.POST_NOTIFICATIONS" in strings) {
                val mutCls = mutableClassDefBy(cls.type)
                for (m in mutCls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z" || m.implementation == null) continue
                    val params = m.paramTypeStrings()
                    if (params == listOf("Landroid/app/Activity;") || params == listOf("I")) {
                        m.wrapBooleanReturn("shouldSuppressNotificationPermissionNag")
                        nagHooked++
                    }
                }
            }

            // 2. Filter NotificationManager.notify(...) calls by channelId
            val hasNotify = cls.methods.any { m ->
                m.implementation?.instructions?.any { ins ->
                    (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                            ref.definingClass == "Landroid/app/NotificationManager;" && ref.name == "notify"
                        } == true
                } == true
            }
            if (!hasNotify) return@classDefForEach

            val mutCls = mutableClassDefBy(cls.type)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.INVOKE_VIRTUAL && ins.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.definingClass != "Landroid/app/NotificationManager;" || ref.name != "notify") continue
                    val params = ref.parameterTypes.map { it.toString() }
                    if (params == listOf("I", "Landroid/app/Notification;") && ref.returnType == "V") {
                        if (m.replaceVirtualWithStatic(i, ins, NOTIFY_TARGET)) notifyRewritten++
                    } else if (params == listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;") && ref.returnType == "V") {
                        if (m.replaceVirtualWithStatic(i, ins, NOTIFY_TAGGED_TARGET)) notifyRewritten++
                    }
                }
            }
        }

        if (notifyRewritten == 0 && nagHooked == 0) {
            throw PatchException("Netflix promo notification & permission nag hooks not found")
        }
    }
}
