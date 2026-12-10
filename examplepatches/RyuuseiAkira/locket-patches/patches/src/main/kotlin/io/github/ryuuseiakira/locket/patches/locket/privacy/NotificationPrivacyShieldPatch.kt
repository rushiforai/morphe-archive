// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/NotificationPrivacyShieldPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Push Notification Privacy Shield patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (NotificationWorker, NotificationHandler, and FCM notification masking hooks)

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_NOTIFICATION_PRIVACY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.findDeadLocalRegister
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeInstructionPreservingLabels
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

private const val NOTIFICATION_WORKER_CLASS = "Lcom/locket/Locket/NotificationWorker;"
private const val NOTIFICATION_HANDLER_CLASS = "Lcom/locket/Locket/NotificationHandler;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val MAP_TYPE = "Ljava/util/Map;"
private const val NOTIFICATION_TYPE = "Landroid/app/Notification;"
private const val NOTIFICATION_MANAGER_TYPE = "Landroid/app/NotificationManager;"
private const val NOTIFICATION_MANAGER_COMPAT_TYPE = "Landroidx/core/app/NotificationManagerCompat;"
private const val STRING_TYPE = "Ljava/lang/String;"

internal val ALLOWED_NOTIF_PRIVACY_MODES = setOf("lockscreen", "always")
internal val ALLOWED_NOTIF_PRIVACY_TEXTS = setOf("generic", "minimal", "dots")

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
 * Constraint: Zero hardcoded R8 names; live toggleable in Locket Patches Settings (default OFF).
 */
@Suppress("unused")
val notificationPrivacyShieldPatch = patch(
    name = "Notification privacy shield",
    description = "Masks sender names, DM text, captions, and preview thumbnails on incoming push notifications (Lockscreen-only or Always Stealth mode) while keeping notification taps working. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val privacyMode by stringOption(
        key = "privacyMode",
        default = "lockscreen",
        values = mapOf(
            "Lockscreen only (Default)" to "lockscreen",
            "Always Stealth" to "always",
        ),
        title = "Default privacy masking mode",
        description = "Hide previews only on the lockscreen or always mask notifications even when unlocked (live customizable in Akira Patches Settings).",
        required = false,
    ) { value -> value == null || value in ALLOWED_NOTIF_PRIVACY_MODES }

    val placeholderText by stringOption(
        key = "placeholderText",
        default = "generic",
        values = mapOf(
            "New Locket activity (Default)" to "generic",
            "New notification" to "minimal",
            "• • •" to "dots",
        ),
        title = "Default masked text",
        description = "Neutral text displayed in place of sender names and message content (live customizable in Akira Patches Settings).",
        required = false,
    ) { value -> value == null || value in ALLOWED_NOTIF_PRIVACY_TEXTS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.NOTIFICATION_PRIVACY_SHIELD)

        val resolvedMode = (privacyMode ?: "lockscreen")
            .takeIf { it in ALLOWED_NOTIF_PRIVACY_MODES } ?: "lockscreen"
        val resolvedText = (placeholderText ?: "generic")
            .takeIf { it in ALLOWED_NOTIF_PRIVACY_TEXTS } ?: "generic"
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

        // 2. Hook ALL NotificationManager / NotificationManagerCompat.notify call sites on NotificationHandler's fallback method.
        val handlerClass = mutableClassDefBy(NOTIFICATION_HANDLER_CLASS)
        val handlerNotifyMethod = handlerClass.methods.firstOrNull { method ->
            method.implementation != null &&
                !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                (
                    method.parameterTypes[0].toString() == NOTIFICATION_MANAGER_TYPE ||
                        method.parameterTypes[0].toString() == NOTIFICATION_MANAGER_COMPAT_TYPE
                    ) &&
                method.instructions.any { extractNotifRegFromNotifyCall(it) != null }
        } ?: throw PatchException(
            "Could not locate instance NotificationManager.notify method on $NOTIFICATION_HANDLER_CLASS.",
        )

        val p0Raw = handlerNotifyMethod.localRegisterCount()
        val handlerCallSites = handlerNotifyMethod.instructions.withIndex()
            .mapNotNull { (idx, insn) -> extractNotifRegFromNotifyCall(insn)?.let { idx to it } }
            .asReversed()
        for ((idx, notifReg) in handlerCallSites) {
            val notifRegName = handlerNotifyMethod.smaliRegisterName(notifReg)
            val hookSmali = if (p0Raw <= 15 && notifReg <= 15) {
                """
                    invoke-static {p0, $notifRegName}, $LOCKET_NOTIFICATION_PRIVACY_CLASS->sanitizeSimpleNotification($CONTEXT_TYPE$NOTIFICATION_TYPE)$NOTIFICATION_TYPE
                    move-result-object $notifRegName
                """.trimIndent()
            } else {
                val excluded = buildSet {
                    add(p0Raw)
                    add(notifReg)
                    when (val call = handlerNotifyMethod.instructions[idx]) {
                        is FiveRegisterInstruction -> {
                            val c = call.registerCount
                            if (c >= 1) add(call.registerC)
                            if (c >= 2) add(call.registerD)
                            if (c >= 3) add(call.registerE)
                            if (c >= 4) add(call.registerF)
                            if (c >= 5) add(call.registerG)
                        }
                        is RegisterRangeInstruction -> {
                            for (r in call.startRegister until (call.startRegister + call.registerCount)) {
                                add(r)
                            }
                        }
                    }
                }
                val tmpCtxReg = handlerNotifyMethod.findDeadLocalRegister(
                    startIndex = idx,
                    excludedRegs = excluded,
                    maxRegisterExclusive = 16,
                ) ?: throw PatchException(
                    "No verified-dead local register < 16 available for high-register notify hook at $idx in $NOTIFICATION_HANDLER_CLASS.",
                )
                val tmpNotifReg = handlerNotifyMethod.findDeadLocalRegister(
                    startIndex = idx,
                    excludedRegs = excluded + tmpCtxReg,
                    maxRegisterExclusive = 16,
                ) ?: throw PatchException(
                    "Need 2 verified-dead local registers < 16 for high-register notify hook at $idx in $NOTIFICATION_HANDLER_CLASS.",
                )
                val tmpCtxName = handlerNotifyMethod.smaliRegisterName(tmpCtxReg)
                val tmpNotifName = handlerNotifyMethod.smaliRegisterName(tmpNotifReg)
                val storeResult = storeSanitizedNotifResult(
                    method = handlerNotifyMethod,
                    hookIndex = idx,
                    notifReg = notifReg,
                    notifRegName = notifRegName,
                    knownLowScratchName = tmpNotifName,
                    excludedRegs = excluded,
                )
                """
                    move-object/from16 $tmpCtxName, p0
                    move-object/from16 $tmpNotifName, $notifRegName
                    invoke-static {$tmpCtxName, $tmpNotifName}, $LOCKET_NOTIFICATION_PRIVACY_CLASS->sanitizeSimpleNotification($CONTEXT_TYPE$NOTIFICATION_TYPE)$NOTIFICATION_TYPE
                    $storeResult
                """.trimIndent()
            }
            handlerNotifyMethod.hookBeforeInstructionPreservingLabels(idx, hookSmali)
        }

        // 3. Hook Firebase Messaging's background/killed notification display path dynamically.
        val fcmMethod = fcmDisplayNotificationFingerprint.method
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
            val storeResult = storeSanitizedNotifResult(
                method = fcmMethod,
                hookIndex = idx,
                notifReg = notifReg,
                notifRegName = notifRegName,
                excludedRegs = notifyCallOperands(fcmMethod.instructions[idx]) + notifReg,
            )
            fcmMethod.hookBeforeInstructionPreservingLabels(
                idx,
                """
                    $invokeLine
                    $storeResult
                """.trimIndent(),
            )
        }
    }
}

private fun storeSanitizedNotifResult(
    method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
    hookIndex: Int,
    notifReg: Int,
    notifRegName: String,
    knownLowScratchName: String? = null,
    excludedRegs: Set<Int> = emptySet(),
): String {
    if (notifReg <= 255) {
        return "move-result-object $notifRegName"
    }
    val spillName = knownLowScratchName ?: run {
        val spillReg = method.findDeadLocalRegister(
            startIndex = hookIndex,
            excludedRegs = excludedRegs + notifReg,
            maxRegisterExclusive = 16,
        ) ?: throw PatchException(
            "No verified-dead local register < 16 available for high-register ($notifRegName) notification result at $hookIndex in ${method.definingClass}->${method.name}.",
        )
        method.smaliRegisterName(spillReg)
    }
    return """
        move-result-object $spillName
        move-object/16 $notifRegName, $spillName
    """.trimIndent()
}

private fun notifyCallOperands(insn: Instruction): Set<Int> = when (insn) {
    is FiveRegisterInstruction -> buildSet {
        val c = insn.registerCount
        if (c >= 1) add(insn.registerC)
        if (c >= 2) add(insn.registerD)
        if (c >= 3) add(insn.registerE)
        if (c >= 4) add(insn.registerF)
        if (c >= 5) add(insn.registerG)
    }
    is RegisterRangeInstruction -> buildSet {
        for (r in insn.startRegister until (insn.startRegister + insn.registerCount)) {
            add(r)
        }
    }
    else -> emptySet()
}

private fun extractNotifRegFromNotifyCall(insn: Instruction): Int? {
    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    val isSupportedManager = ref.definingClass == NOTIFICATION_MANAGER_TYPE ||
        ref.definingClass == NOTIFICATION_MANAGER_COMPAT_TYPE
    if (!isSupportedManager || ref.name != "notify") return null
    val isTwoArg = ref.parameterTypes.size == 2 &&
        ref.parameterTypes[0].toString() == "I" &&
        ref.parameterTypes[1].toString() == NOTIFICATION_TYPE
    val isThreeArg = ref.parameterTypes.size == 3 &&
        ref.parameterTypes[0].toString() == STRING_TYPE &&
        ref.parameterTypes[1].toString() == "I" &&
        ref.parameterTypes[2].toString() == NOTIFICATION_TYPE
    if (!isTwoArg && !isThreeArg) return null
    return when (insn) {
        is FiveRegisterInstruction -> if (isTwoArg) insn.registerE else insn.registerF
        is RegisterRangeInstruction -> {
            val expectedCount = if (isTwoArg) 3 else 4
            if (insn.registerCount >= expectedCount) {
                insn.startRegister + (expectedCount - 1)
            } else {
                null
            }
        }
        else -> null
    }
}
