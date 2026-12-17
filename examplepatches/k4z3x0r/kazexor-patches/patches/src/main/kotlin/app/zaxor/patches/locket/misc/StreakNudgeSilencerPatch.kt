/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/misc/StreakNudgeSilencerPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Streak & nudge silencer + NotificationPreferencesSheet unlock patch

package app.zaxor.patches.locket.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_NUDGE_SILENCER_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.queueBundleMutations
import app.zaxor.patches.locket.shared.LocketPolicyKernel

private const val DAILY_REMINDER_MODULE_CLASS = "Lcom/locket/Locket/DailyReminder/DailyReminderModule;"
private const val DAILY_REMINDER_WORKER_CLASS = "Lcom/locket/Locket/DailyReminder/DailyReminderWorker;"
private const val NOTIFICATION_HANDLER_CLASS = "Lcom/locket/Locket/NotificationHandler;"
private const val WIDGET_PUSH_SERVICE_CLASS = "Lcom/locket/data/firebase/WidgetPushService;"
private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"
private const val MAP_TYPE = "Ljava/util/Map;"

/**
 * Attachment:
 * - DEX (LIVE): `DailyReminderModule.scheduleReminders`, `DailyReminderWorker.doWork` (`n()`),
 *   and `NotificationHandler.onMessageReceived(RemoteMessage)` (resolved without hardcoded R8 names).
 * - HBC (RESTART): `getAvailableNotificationSettings` (`fn#46749`) and `getStreakConfig` (`fn#16960`).
 * Mechanism: Unlocks Locket's hidden server-synced `NotificationPreferencesSheet` in Settings,
 * cancels/drops local daily streak reminders and `type="rollcall-prompt"` FCM nudges live while
 * never touching friends' `rollcall-post/-comment/-reaction/-comment-like`, moments, DMs, or
 * group chats, and optionally hides streak UI counters (`StatsFooter` / calendar flames).
 * Constraint: Master toggle and reminder/Rollcall prompt silencers are live; UI counter hiding and
 * sheet unlock read the startup `RNFBConfigModule` snapshot.
 */
internal val streakNudgeSilencerPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val silenceDailyReminders by booleanOption(
        key = "silenceDailyReminders",
        default = true,
        title = "Silence daily streak reminders",
        description = "Cancels and drops local daily streak reminder notifications live.",
        required = false,
    )

    val silenceRollcallPrompts by booleanOption(
        key = "silenceRollcallPrompts",
        default = true,
        title = "Silence weekly Rollcall prompts",
        description = "Drops weekly Rollcall prompt nudges live while preserving friends' Rollcall posts, comments, and reactions.",
        required = false,
    )

    val hideStreakCountersUi by booleanOption(
        key = "hideStreakCountersUi",
        default = false,
        title = "Hide streak counters in UI",
        description = "Hides streak flame counters on the calendar and stats footer (requires app restart).",
        required = false,
    )

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.STREAK_NUDGE_SILENCER)

        val resolvedDaily = silenceDailyReminders ?: true
        val resolvedRollcall = silenceRollcallPrompts ?: true
        val resolvedHideUi = hideStreakCountersUi ?: false
        applyPatchDefaultInMainApplication(PatchOptionId.SILENCE_DAILY_STREAK_REMINDERS, resolvedDaily.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.SILENCE_ROLLCALL_PROMPTS, resolvedRollcall.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.HIDE_STREAK_COUNTERS_UI, resolvedHideUi.toString())

        // 1. Hermes: unlock NotificationPreferencesSheet + optional Hide Streak Counters UI.
        queueBundleMutations(
            "Mute daily streak & nudge prompts",
            HermesMutation.StreakNudgeSilencer(
                configKey = "streak_count",
                hideStreakCountersDefault = resolvedHideUi,
                hideStreakCountersValueKey = "enableStreakRecord",
            ),
        )

        // 1b. Native 2.2.3+ CoroutineWorker DailyReminderWorker.doWork() short-circuit.
        runCatching { mutableClassDefBy("Lcom/locket/data/notifications/reminder/DailyReminderWorker;") }.getOrNull()
            ?.methods
            ?.firstOrNull { method ->
                method.name == "doWork" &&
                    method.parameterTypes.size == 1 &&
                    method.returnType == "Ljava/lang/Object;" &&
                    method.implementation != null &&
                    method.localRegisterCount() >= 1
            }
            ?.addInstructions(
                0,
                """
                    invoke-static {}, $LOCKET_NUDGE_SILENCER_CLASS->shouldSilenceDailyReminders()Z
                    move-result v0
                    if-eqz v0, :cond_native_daily_stock
                    invoke-static {}, Landroidx/work/ListenableWorker${'$'}Result;->success()Landroidx/work/ListenableWorker${'$'}Result;
                    move-result-object v0
                    return-object v0
                    :cond_native_daily_stock
                """.trimIndent(),
            )

        // 2. DEX: DailyReminderModule.scheduleReminders — cancel queued reminders & resolve Promise(null) live (RN builds).
        val reminderModule = runCatching { mutableClassDefBy(DAILY_REMINDER_MODULE_CLASS) }.getOrNull()
        if (reminderModule != null) {
            val removeAllMethod = reminderModule.methods.firstOrNull { method ->
                method.name == "removeAllReminders" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == REACT_PROMISE_TYPE &&
                    method.implementation != null
            } ?: throw PatchException("Could not locate removeAllReminders(Promise)V on $DAILY_REMINDER_MODULE_CLASS.")

            val schedulerFieldRef = removeAllMethod.instructions.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.IGET_OBJECT) {
                    (insn as? ReferenceInstruction)?.reference as? FieldReference
                } else {
                    null
                }
            } ?: throw PatchException("Could not locate scheduler field in $DAILY_REMINDER_MODULE_CLASS->removeAllReminders.")

            val cancelAllRef = removeAllMethod.instructions.firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && ref.definingClass == schedulerFieldRef.type && ref.parameterTypes.isEmpty() && ref.returnType == "V") {
                        ref
                    } else {
                        null
                    }
                } else {
                    null
                }
            } ?: throw PatchException("Could not locate cancelAll()V method on ${schedulerFieldRef.type}.")

            val scheduleMethod = reminderModule.methods.firstOrNull { method ->
                method.name == "scheduleReminders" &&
                    method.parameterTypes.size == 3 &&
                    method.parameterTypes[2].toString() == REACT_PROMISE_TYPE &&
                    method.implementation != null
            } ?: throw PatchException("Could not locate scheduleReminders(String, Z, Promise)V on $DAILY_REMINDER_MODULE_CLASS.")
            val scheduleLocals = scheduleMethod.localRegisterCount()
            if (scheduleLocals < 1 || scheduleLocals + 3 > 15) {
                throw PatchException(
                    "$DAILY_REMINDER_MODULE_CLASS->scheduleReminders locals=$scheduleLocals incompatible with 4-bit invoke/iget.",
                )
            }
            scheduleMethod.addInstructions(
                0,
                """
                    invoke-static {}, $LOCKET_NUDGE_SILENCER_CLASS->shouldSilenceDailyReminders()Z
                    move-result v0
                    if-eqz v0, :cond_daily_schedule_stock
                    iget-object v0, p0, ${schedulerFieldRef.definingClass}->${schedulerFieldRef.name}:${schedulerFieldRef.type}
                    invoke-virtual {v0}, ${cancelAllRef.definingClass}->${cancelAllRef.name}()V
                    const/4 v0, 0x0
                    invoke-interface {p3, v0}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
                    return-void
                    :cond_daily_schedule_stock
                """.trimIndent(),
            )

            // 3. DEX: DailyReminderWorker.doWork() — return Result.success() live without posting notification.
            val reminderWorker = mutableClassDefBy(DAILY_REMINDER_WORKER_CLASS)
            val doWorkMethod = reminderWorker.methods.firstOrNull { method ->
                method.parameterTypes.isEmpty() &&
                    method.returnType != "V" &&
                    method.implementation != null &&
                    method.instructions.any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            "Notifications disabled; dropping daily reminder"
                    }
            } ?: throw PatchException("Could not locate doWork() method on $DAILY_REMINDER_WORKER_CLASS.")
            if (doWorkMethod.localRegisterCount() < 1) {
                throw PatchException("$DAILY_REMINDER_WORKER_CLASS->${doWorkMethod.name} needs >= 1 local register.")
            }

            val workerInsns = doWorkMethod.instructions
            val dropStrIdx = workerInsns.indexOfFirst { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                    "Notifications disabled; dropping daily reminder"
            }
            val successResultRef = workerInsns.drop(dropStrIdx + 1).firstNotNullOfOrNull { insn ->
                if (insn.opcode == Opcode.INVOKE_STATIC) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref != null && ref.parameterTypes.isEmpty() && ref.returnType == doWorkMethod.returnType) {
                        ref
                    } else {
                        null
                    }
                } else {
                    null
                }
            } ?: throw PatchException("Could not resolve ListenableWorker.Result.success() from $DAILY_REMINDER_WORKER_CLASS.")

            doWorkMethod.addInstructions(
                0,
                """
                    invoke-static {}, $LOCKET_NUDGE_SILENCER_CLASS->shouldSilenceDailyReminders()Z
                    move-result v0
                    if-eqz v0, :cond_daily_worker_stock
                    invoke-static {}, ${successResultRef.definingClass}->${successResultRef.name}()${successResultRef.returnType}
                    move-result-object v0
                    return-object v0
                    :cond_daily_worker_stock
                """.trimIndent(),
            )
        }

        // 4. DEX: NotificationHandler / WidgetPushService.onMessageReceived — drop ONLY rollcall-prompt / daily-reminder FCM nudges.
        val notificationHandler = runCatching { mutableClassDefBy(NOTIFICATION_HANDLER_CLASS) }.getOrNull()
            ?: runCatching { mutableClassDefBy(WIDGET_PUSH_SERVICE_CLASS) }.getOrNull()
            ?: return@execute
        val handlerType = notificationHandler.type
        val onMessageReceived = notificationHandler.methods.firstOrNull { method ->
            method.name == "onMessageReceived" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.implementation != null
        } ?: throw PatchException("Could not locate onMessageReceived(RemoteMessage)V on $handlerType.")
        val onMsgLocals = onMessageReceived.localRegisterCount()
        if (onMsgLocals < 1) {
            throw PatchException("$handlerType->onMessageReceived needs >= 1 local register.")
        }

        val remoteMessageType = onMessageReceived.parameterTypes[0].toString()
        val remoteMessageClass = runCatching { mutableClassDefBy(remoteMessageType) }.getOrNull()
        val getDataName = onMessageReceived.instructions.firstNotNullOfOrNull { insn ->
            if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null &&
                    ref.definingClass == remoteMessageType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == MAP_TYPE
                ) {
                    ref.name
                } else {
                    null
                }
            } else {
                null
            }
        } ?: remoteMessageClass?.methods?.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.isEmpty() &&
                m.returnType == MAP_TYPE
        }?.name ?: throw PatchException("Could not locate getData()Map on $remoteMessageType from $handlerType.")

        val innerPrefix = remoteMessageType.removeSuffix(";") + "$"
        val notifGetters = remoteMessageClass?.methods?.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.isEmpty() &&
                method.returnType.startsWith(innerPrefix) &&
                method.returnType.endsWith(";")
        }.orEmpty()
        val getNotifMethod = notifGetters.singleOrNull()

        if (getNotifMethod != null && onMessageReceived.localRegisterCount() >= 2) {
            onMessageReceived.addInstructions(
                0,
                """
                    invoke-virtual/range { p1 .. p1 }, $remoteMessageType->$getDataName()$MAP_TYPE
                    move-result-object v0
                    invoke-virtual/range { p1 .. p1 }, $remoteMessageType->${getNotifMethod.name}()${getNotifMethod.returnType}
                    move-result-object v1
                    if-eqz v1, :cond_fcm_no_notif
                    const/4 v1, 0x1
                    goto :cond_fcm_check
                    :cond_fcm_no_notif
                    const/4 v1, 0x0
                    :cond_fcm_check
                    invoke-static {v0, v1}, $LOCKET_NUDGE_SILENCER_CLASS->shouldSuppressRemoteMessage(${MAP_TYPE}Z)Z
                    move-result v0
                    if-eqz v0, :cond_fcm_nudge_stock
                    return-void
                    :cond_fcm_nudge_stock
                """.trimIndent(),
            )
        } else {
            onMessageReceived.addInstructions(
                0,
                """
                    invoke-virtual/range { p1 .. p1 }, $remoteMessageType->$getDataName()$MAP_TYPE
                    move-result-object v0
                    invoke-static {v0}, $LOCKET_NUDGE_SILENCER_CLASS->shouldSuppressRemoteMessage($MAP_TYPE)Z
                    move-result v0
                    if-eqz v0, :cond_fcm_nudge_stock
                    return-void
                    :cond_fcm_nudge_stock
                """.trimIndent(),
            )
        }
    }
}
