// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/widget/WidgetControlPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget background refresh interval & manual-only control patch

package io.github.ryuuseiakira.locket.patches.locket.widget

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_WIDGET_CONTROLLER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.MAIN_ACTIVITY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.indexAfterSettingsInitOrSuper
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.mainActivityOnNewIntentFingerprint
import io.github.ryuuseiakira.locket.patches.shared.mainApplicationOnCreateFingerprint
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val ACTIVITY_TYPE = "Landroid/app/Activity;"
private const val BUNDLE_TYPE = "Landroid/os/Bundle;"
private const val INTENT_TYPE = "Landroid/content/Intent;"
private const val STOCK_ALARM_MS = 480_000L
private const val STOCK_WORK_MIN = 15L

private val widgetWorkManagerEnabledFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("android_widget_workmanager_enabled"),
)

private val widgetAlarmStartFingerprint = Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("Begin: Start Alarm", "ALARM_WIDGET_UPDATE"),
)

private val widgetWorkScheduleFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(CONTEXT_TYPE),
    strings = listOf("periodic", "widget_refresh_periodic"),
)

private val logOpenedFromWidgetFingerprint = Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("opened_from_widget", "Error setting badge_count in logOpenedFromWidget"),
)

private val cameraSplashOnCreateFingerprint = Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf(BUNDLE_TYPE),
    strings = listOf("CameraSplash", "Sending opened-from-widget-event"),
)

/**
 * Attachment: `com.locket.Locket.G->isWidgetWorkManagerEnabled()Z`, AlarmManager scheduler
 * (`Begin: Start Alarm` / `Begin: Stop Alarm`), and WorkManager periodic scheduler
 * (`widget_refresh_periodic`), all resolved dynamically with zero hardcoded R8 names.
 * Mechanism: Routes `< 15 min` to AlarmManager with custom ms interval, `>= 15 min` to WorkManager
 * with custom minute period, and `0 min` (Manual) to cancel both while keeping push updates intact.
 * Switching schedulers always cancels the opposing scheduler to prevent duplicate wakeups.
 * Constraint: Live toggleable and immediately rescheduled from `Locket Patches` Settings.
 */
@Suppress("unused")
val widgetControlPatch = patch(
    name = "Widget refresh control",
    description = "Customize the home-screen widget background refresh interval (0 = Manual only, 1-14 min AlarmManager, 15-720 min WorkManager) with live rescheduling. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val refreshIntervalMinutes by intOption(
        key = "refreshIntervalMinutes",
        default = 15,
        title = "Widget refresh interval (minutes)",
        description = "0 = Manual only (push notifications still refresh the widget), 1-14 = AlarmManager (Doze may defer), 15-720 = WorkManager (live customizable in settings).",
        required = false,
    ) { value -> value == null || value in 0..720 }

    val stealthOpen by booleanOption(
        key = "stealthOpen",
        default = false,
        title = "Stealth widget open",
        description = "Open directly to the camera when tapping the home-screen widget without auto-launching Catch Up or logging opened_from_widget analytics (live toggleable in settings).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_CONTROL)

        val resolvedMinutes = (refreshIntervalMinutes ?: 15).coerceIn(0, 720)
        val resolvedStealthOpen = stealthOpen ?: false
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_REFRESH_MINUTES,
            resolvedMinutes.toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.WIDGET_STEALTH_OPEN,
            resolvedStealthOpen.toString(),
        )

        // 1. Resolve AlarmManager & WorkManager helper classes/methods dynamically.
        val alarmStartMethod = widgetAlarmStartFingerprint.method
        val alarmClassType = widgetAlarmStartFingerprint.classDef.type
        val alarmClass = mutableClassDefBy(alarmClassType)
        val alarmStopMethod = alarmClass.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.implementation != null &&
                method.instructions.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Begin: Stop Alarm"
                }
        } ?: throw PatchException("Could not locate Stop Alarm method on $alarmClassType.")
        val alarmContextField = alarmClass.fields.firstOrNull { field ->
            field.type == CONTEXT_TYPE
        } ?: throw PatchException("Could not locate Context field on $alarmClassType.")

        val workScheduleMethod = widgetWorkScheduleFingerprint.method
        val workClassType = widgetWorkScheduleFingerprint.classDef.type
        val workClass = mutableClassDefBy(workClassType)
        val workCancelMethod = workClass.methods.firstOrNull { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == CONTEXT_TYPE &&
                method.implementation != null &&
                method.name != workScheduleMethod.name &&
                method.instructions.any {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "widget_refresh_periodic"
                }
        } ?: throw PatchException("Could not locate cancel periodic work method on $workClassType.")

        // 2. Register fingerprinted class/method names in MainApplication.onCreate (1 local register `v0`).
        val onCreate = mainApplicationOnCreateFingerprint.method
        if (onCreate.localRegisterCount() < 1) {
            throw PatchException("MainApplication.onCreate has no spare local register for widget reflection config.")
        }
        val alarmJavaName = descriptorToJavaName(alarmClassType)
        val workJavaName = descriptorToJavaName(workClassType)
        val packedSpec = listOf(
            alarmJavaName,
            alarmStartMethod.name,
            alarmStopMethod.name,
            workJavaName,
            workScheduleMethod.name,
            workCancelMethod.name,
        ).joinToString("|")
        onCreate.addInstructions(
            onCreate.indexAfterSettingsInitOrSuper(),
            """
                const-string v0, "$packedSpec"
                invoke-static {v0}, $LOCKET_WIDGET_CONTROLLER_CLASS->configureReflectionPacked(Ljava/lang/String;)V
            """.trimIndent(),
        )

        // 3. Hook `G->j()Z` (`android_widget_workmanager_enabled`) so <15m forces AlarmManager and >=15m forces WorkManager.
        val wmEnabledMethod = widgetWorkManagerEnabledFingerprint.method
        if (wmEnabledMethod.localRegisterCount() < 1) {
            throw PatchException("${wmEnabledMethod.definingClass}->${wmEnabledMethod.name} needs >= 1 local register.")
        }
        wmEnabledMethod.addInstructions(
            0,
            """
                invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->shouldUseWorkManager()Ljava/lang/Boolean;
                move-result-object v0
                if-eqz v0, :cond_widget_wm_stock
                invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                return v0
                :cond_widget_wm_stock
            """.trimIndent(),
        )

        // 4. Hook AlarmManager start method (`c->a()V`):
        //    - Overwrite 480000 int and 480000L wide literals bottom-up.
        //    - Prepend mutual WorkManager cancellation + manual-only abort.
        if (alarmStartMethod.localRegisterCount() < 1) {
            throw PatchException("$alarmClassType->${alarmStartMethod.name} needs >= 1 local register.")
        }
        val alarmLiteralPatches = alarmStartMethod.instructions.withIndex().mapNotNull { (idx, insn) ->
            val lit = (insn as? WideLiteralInstruction)?.wideLiteral ?: return@mapNotNull null
            if (lit != STOCK_ALARM_MS) return@mapNotNull null
            val reg = (insn as? OneRegisterInstruction)?.registerA ?: return@mapNotNull null
            val isWide = insn.opcode == Opcode.CONST_WIDE_32 ||
                insn.opcode == Opcode.CONST_WIDE ||
                insn.opcode == Opcode.CONST_WIDE_16
            Triple(idx, alarmStartMethod.smaliRegisterName(reg), isWide)
        }.reversed()
        if (alarmLiteralPatches.isEmpty()) {
            throw PatchException("Could not find 480000 ms interval literal(s) in $alarmClassType->${alarmStartMethod.name}.")
        }
        for ((idx, regName, isWide) in alarmLiteralPatches) {
            if (isWide) {
                alarmStartMethod.addInstructions(
                    idx + 1,
                    """
                        invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->getAlarmIntervalMs()J
                        move-result-wide $regName
                    """.trimIndent(),
                )
            } else {
                alarmStartMethod.addInstructions(
                    idx + 1,
                    """
                        invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->getAlarmIntervalMsInt()I
                        move-result $regName
                    """.trimIndent(),
                )
            }
        }
        alarmStartMethod.addInstructions(
            0,
            """
                invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->isFeatureActive()Z
                move-result v0
                if-eqz v0, :cond_alarm_stock
                move-object/from16 v0, p0
                iget-object v0, v0, $alarmClassType->${alarmContextField.name}:$CONTEXT_TYPE
                invoke-static {v0}, $workClassType->${workCancelMethod.name}($CONTEXT_TYPE)V
                invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->isManualOnly()Z
                move-result v0
                if-eqz v0, :cond_alarm_stock
                invoke-virtual/range {p0 .. p0}, $alarmClassType->${alarmStopMethod.name}()V
                return-void
                :cond_alarm_stock
            """.trimIndent(),
        )

        // 5. Hook WorkManager periodic scheduler (`L->b(Context)V`):
        //    - Overwrite 15L period literal right after `const-wide/16 vX, 15`.
        //    - Prepend mutual AlarmManager stop + manual-only abort.
        if (workScheduleMethod.localRegisterCount() < 1) {
            throw PatchException("$workClassType->${workScheduleMethod.name} needs >= 1 local register.")
        }
        val workIntervalSite = workScheduleMethod.instructions.withIndex().firstOrNull { (_, insn) ->
            val lit = (insn as? WideLiteralInstruction)?.wideLiteral
            lit == STOCK_WORK_MIN && (
                insn.opcode == Opcode.CONST_WIDE_16 ||
                    insn.opcode == Opcode.CONST_WIDE_32 ||
                    insn.opcode == Opcode.CONST_WIDE
                )
        } ?: throw PatchException(
            "Could not locate 15L periodic interval literal in $workClassType->${workScheduleMethod.name}.",
        )
        val workIntervalReg = (workIntervalSite.value as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unable to inspect interval register in $workClassType->${workScheduleMethod.name}.")
        val workRegName = workScheduleMethod.smaliRegisterName(workIntervalReg)
        workScheduleMethod.addInstructions(
            workIntervalSite.index + 1,
            """
                invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->getWorkManagerIntervalMinutes()J
                move-result-wide $workRegName
            """.trimIndent(),
        )
        val alarmInitSmali = if (workScheduleMethod.localRegisterCount() >= 2) {
            """
                move-object/from16 v1, p0
                invoke-direct {v0, v1}, $alarmClassType-><init>($CONTEXT_TYPE)V
            """.trimIndent()
        } else {
            "invoke-direct {v0, p0}, $alarmClassType-><init>($CONTEXT_TYPE)V"
        }
        workScheduleMethod.addInstructions(
            0,
            """
                invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->isFeatureActive()Z
                move-result v0
                if-eqz v0, :cond_work_stock
                new-instance v0, $alarmClassType
                $alarmInitSmali
                invoke-virtual {v0}, $alarmClassType->${alarmStopMethod.name}()V
                invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->isManualOnly()Z
                move-result v0
                if-eqz v0, :cond_work_stock
                invoke-static/range {p0 .. p0}, $workClassType->${workCancelMethod.name}($CONTEXT_TYPE)V
                return-void
                :cond_work_stock
            """.trimIndent(),
        )

        // 6. Widget Stealth Open (100% LIVE): suppress opened_from_widget analytics & strip ?type=catchup on tap.
        val logWidgetOpenMethod = logOpenedFromWidgetFingerprint.method
        if (logWidgetOpenMethod.localRegisterCount() < 1) {
            throw PatchException("${logWidgetOpenMethod.definingClass}->${logWidgetOpenMethod.name} needs >= 1 local register.")
        }
        logWidgetOpenMethod.addInstructions(
            0,
            """
                invoke-static {}, $LOCKET_WIDGET_CONTROLLER_CLASS->isStealthOpenActive()Z
                move-result v0
                if-eqz v0, :cond_widget_log_stock
                return-void
                :cond_widget_log_stock
            """.trimIndent(),
        )

        val mainActivity = mutableClassDefBy(MAIN_ACTIVITY_CLASS)
        val mainOnCreate = mainActivity.methods.firstOrNull { method ->
            method.name == "onCreate" &&
                method.returnType == "V" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0].toString() == BUNDLE_TYPE &&
                method.implementation != null
        } ?: throw PatchException("Could not locate onCreate(Bundle)V on $MAIN_ACTIVITY_CLASS.")
        mainOnCreate.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $LOCKET_WIDGET_CONTROLLER_CLASS->sanitizeActivityWidgetIntent($ACTIVITY_TYPE)V",
        )

        mainActivityOnNewIntentFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, $LOCKET_WIDGET_CONTROLLER_CLASS->sanitizeWidgetIntent($INTENT_TYPE)V",
        )

        cameraSplashOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $LOCKET_WIDGET_CONTROLLER_CLASS->sanitizeActivityWidgetIntent($ACTIVITY_TYPE)V",
        )
    }
}

private fun descriptorToJavaName(descriptor: String): String {
    require(descriptor.startsWith("L") && descriptor.endsWith(";")) {
        "Invalid Dalvik class descriptor: $descriptor"
    }
    return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
}
