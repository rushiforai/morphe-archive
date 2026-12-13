package me.toidicakhia.patches.locket.widget

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketWidgetAlarmScheduleFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

private const val STOCK_INTERVAL_MS = 0x75300

/**
 * The widget-refresh alarm scheduler (`h37.invokeSuspend`) stores the stock
 * eight-minute interval as a wide literal three times: once before the
 * branch dispatch (the first-trigger offset shared by both scheduling
 * branches) and once per branch (the repeat interval passed to
 * `AlarmManager.setRepeating`). Each literal is overwritten with the
 * interval chosen in Locket Extra right after it loads, so the polling rate
 * can be changed without re-patching. Applies after restart, when the alarm
 * is rescheduled.
 */
@Suppress("unused")
val locketWidgetRefreshPatch = bytecodePatch(
    name = "Widget refresh interval",
    description = "Changes how often the home-screen widget polls for new Lockets. " +
        "Choose the interval in Locket Extra. Applies after restart.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.WIDGET)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markWidgetRefreshPatchApplied()V")
        }

        val method = LocketWidgetAlarmScheduleFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Widget alarm scheduler has no mutable implementation.")
        val body = method.instructions.toList()
        val sites = body.indices.filter { index ->
            val instruction = body[index]
            instruction is BuilderInstruction31i &&
                instruction.opcode == Opcode.CONST_WIDE_32 &&
                instruction.wideLiteral == STOCK_INTERVAL_MS.toLong()
        }
        if (sites.size != 3) {
            throw PatchException(
                "Expected 3 widget alarm interval literals, found ${sites.size}."
            )
        }
        val intervalReference = ImmutableMethodReference(
            SETTINGS,
            "getWidgetRefreshIntervalMs",
            emptyList(),
            "J"
        )
        // Insert from the last site so earlier indices stay valid. Builder
        // instructions are used because the wide register pairs can sit
        // above v15, which the inline smali text forms reject.
        for (index in sites.sortedDescending()) {
            val register = (body[index] as OneRegisterInstruction).registerA
            implementation.addInstruction(
                index + 1,
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0,
                    intervalReference
                )
            )
            implementation.addInstruction(
                index + 2,
                BuilderInstruction11x(Opcode.MOVE_RESULT_WIDE, register)
            )
        }
    }
}
