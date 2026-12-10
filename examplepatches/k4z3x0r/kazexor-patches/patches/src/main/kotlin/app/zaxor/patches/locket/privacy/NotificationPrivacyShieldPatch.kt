/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/NotificationPrivacyShieldPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Push Notification Privacy Shield patch

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_NOTIFICATION_PRIVACY_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.smaliRegisterName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val NOTIFICATION_WORKER_CLASS = "Lcom/locket/Locket/NotificationWorker;"
private const val NOTIFICATION_HANDLER_CLASS = "Lcom/locket/Locket/NotificationHandler;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val MAP_TYPE = "Ljava/util/Map;"
private const val NOTIFICATION_TYPE = "Landroid/app/Notification;"
private const val NOTIFICATION_MANAGER_TYPE = "Landroid/app/NotificationManager;"
private const val STRING_TYPE = "Ljava/lang/String;"

private val ALLOWED_PRIVACY_MODES = setOf("lockscreen", "always")
private val ALLOWED_PRIVACY_TEXTS = setOf("generic", "minimal", "dots")

private val fcmDisplayNotificationFingerprint = Fingerprint(
    strings = listOf("Showing notification"),
    filters = listOf(
        methodCall(
            definingClass = NOTIFICATION_MANAGER_TYPE,
            name = "notify",
        ),
    ),
)

/**
 * Attachment:
 * - `Lcom/locket/Locket/NotificationWorker;` instance method `(Context, Map, Notification) -> String`
 *   calling `NotificationManager.notify(int, Notification)` (shared base for Moments, Group Chats,
 *   and Rollcall notifications).
 * - `Lcom/locket/Locket/NotificationHandler;` fallback notification method calling
 *   `NotificationManager.notify(int, Notification)`.
 * - Firebase Cloud Messaging's background/killed display helper (matched dynamically via
 *   `"Showing notification"` + `NotificationManager.notify`) so background FCM pushes are masked too.
 * Mechanism: Passes every outgoing `Notification` through `LocketNotificationPrivacy` to attach a
 * clean lockscreen `publicVersion` (`VISIBILITY_PRIVATE`) or replace the notification body/title
 * completely in Stealth mode while keeping `contentIntent`, grouping, and channel intact.
 * Constraint: Zero hardcoded R8 names; live toggleable in Zaxor Locket Settings (default OFF).
 */
@Suppress("unused")
val notificationPrivacyShieldPatch = patch(
    name = "Notification privacy shield",
    description = "Masks sender names, DM text, captions, and preview thumbnails on incoming push notifications (Lockscreen-only or Always Stealth mode) while keeping notification taps working. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val privacyMode by stringOption(
        key = "privacyMode",
        default = "lockscreen",
        values = mapOf(
            "Lockscreen only (Default)" to "lockscreen",
            "Always hide preview (Stealth)" to "always",
        ),
        title = "Default privacy masking mode",
        description = "Hide previews only on the lockscreen or always mask notifications even when unlocked (live customizable).",
        required = false,
    ) { value -> value in ALLOWED_PRIVACY_MODES }

    val placeholderText by stringOption(
        key = "placeholderText",
        default = "generic",
        values = mapOf(
            "New Locket activity (Default)" to "generic",
            "New notification" to "minimal",
            "• • •" to "dots",
        ),
        title = "Default masked text",
        description = "Neutral text displayed in place of sender names and message content (live customizable).",
        required = false,
    ) { value -> value in ALLOWED_PRIVACY_TEXTS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.NOTIFICATION_PRIVACY_SHIELD)

        val resolvedMode = (privacyMode ?: "lockscreen").takeIf { it in ALLOWED_PRIVACY_MODES } ?: "lockscreen"
        val resolvedText = (placeholderText ?: "generic").takeIf { it in ALLOWED_PRIVACY_TEXTS } ?: "generic"
        applyPatchDefaultInMainApplication(PatchOptionId.NOTIF_PRIVACY_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(PatchOptionId.NOTIF_PRIVACY_TEXT, resolvedText)

        // 1. Hook NotificationWorker's shared notify helper `(Context, Map, Notification) -> String`.
        val workerClass = mutableClassDefBy(NOTIFICATION_WORKER_CLASS)
        val workerNotifyMethod = workerClass.methods.firstOrNull { method ->
            method.implementation != null &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == STRING_TYPE &&
                method.parameterTypes.size == 3 &&
                method.parameterTypes[0].toString() == CONTEXT_TYPE &&
                method.parameterTypes[1].toString() == MAP_TYPE &&
                method.parameterTypes[2].toString() == NOTIFICATION_TYPE &&
                method.instructions.any { extractNotifRegFromNotifyCall(it) != null }
        } ?: throw PatchException(
            "Could not locate instance notify(Context, Map, Notification)String on $NOTIFICATION_WORKER_CLASS.",
        )

        workerNotifyMethod.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p3}, $LOCKET_NOTIFICATION_PRIVACY_CLASS->sanitizeWorkerNotification($CONTEXT_TYPE$MAP_TYPE$NOTIFICATION_TYPE)$NOTIFICATION_TYPE
                move-result-object p3
            """.trimIndent(),
        )

        // 2. Hook ALL NotificationManager.notify call sites on NotificationHandler's fallback method.
        val handlerClass = mutableClassDefBy(NOTIFICATION_HANDLER_CLASS)
        val handlerNotifyMethod = handlerClass.methods.firstOrNull { method ->
            method.implementation != null &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[0].toString() == NOTIFICATION_MANAGER_TYPE &&
                method.instructions.any { extractNotifRegFromNotifyCall(it) != null }
        } ?: throw PatchException(
            "Could not locate instance NotificationManager.notify method on $NOTIFICATION_HANDLER_CLASS.",
        )

        if (handlerNotifyMethod.localRegisterCount() > 15) {
            throw PatchException("p0 exceeds 4-bit invoke limit in $NOTIFICATION_HANDLER_CLASS.")
        }
        val handlerCallSites = handlerNotifyMethod.instructions.withIndex()
            .mapNotNull { (idx, insn) -> extractNotifRegFromNotifyCall(insn)?.let { idx to it } }
            .asReversed()
        for ((idx, notifReg) in handlerCallSites) {
            if (notifReg > 15) {
                throw PatchException("Notification register $notifReg exceeds 4-bit invoke limit in $NOTIFICATION_HANDLER_CLASS.")
            }
            val notifRegName = handlerNotifyMethod.smaliRegisterName(notifReg)
            handlerNotifyMethod.addInstructions(
                idx,
                """
                    invoke-static {p0, $notifRegName}, $LOCKET_NOTIFICATION_PRIVACY_CLASS->sanitizeSimpleNotification($CONTEXT_TYPE$NOTIFICATION_TYPE)$NOTIFICATION_TYPE
                    move-result-object $notifRegName
                """.trimIndent(),
            )
        }

        // 3. Hook Firebase Messaging's background/killed notification display path dynamically.
        val fcmMethod = fcmDisplayNotificationFingerprint.methodOrNull
        if (fcmMethod == null) {
            java.util.logging.Logger.getLogger("LocketNotificationPrivacy")
                .warning("fcmDisplayNotificationFingerprint did not match; background FCM notifications rely on foreground handler only.")
        } else {
            val fcmCallSites = fcmMethod.instructions.withIndex()
                .mapNotNull { (idx, insn) -> extractNotifRegFromNotifyCall(insn)?.let { idx to it } }
                .asReversed()
            for ((idx, notifReg) in fcmCallSites) {
                val notifRegName = fcmMethod.smaliRegisterName(notifReg)
                val invokeLine = if (notifReg <= 15) {
                    "invoke-static {$notifRegName}, $LOCKET_NOTIFICATION_PRIVACY_CLASS->sanitizeNotificationWithAppContext($NOTIFICATION_TYPE)$NOTIFICATION_TYPE"
                } else {
                    "invoke-static/range {$notifRegName .. $notifRegName}, $LOCKET_NOTIFICATION_PRIVACY_CLASS->sanitizeNotificationWithAppContext($NOTIFICATION_TYPE)$NOTIFICATION_TYPE"
                }
                fcmMethod.addInstructions(
                    idx,
                    """
                        $invokeLine
                        move-result-object $notifRegName
                    """.trimIndent(),
                )
            }
        }
    }
}

private fun extractNotifRegFromNotifyCall(insn: Instruction): Int? {
    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref.definingClass != NOTIFICATION_MANAGER_TYPE || ref.name != "notify") return null
    val twoArg = ref.parameterTypes.size == 2 &&
        ref.parameterTypes[0].toString() == "I" &&
        ref.parameterTypes[1].toString() == NOTIFICATION_TYPE
    val threeArg = ref.parameterTypes.size == 3 &&
        ref.parameterTypes[0].toString() == STRING_TYPE &&
        ref.parameterTypes[1].toString() == "I" &&
        ref.parameterTypes[2].toString() == NOTIFICATION_TYPE
    if (!twoArg && !threeArg) return null
    return when (insn) {
        is FiveRegisterInstruction -> if (twoArg) insn.registerE else insn.registerF
        is RegisterRangeInstruction -> if (twoArg) insn.startRegister + 2 else insn.startRegister + 3
        else -> null
    }
}
