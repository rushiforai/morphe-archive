package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private object MainTabConfigFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("ENABLE_GROUP_TAB"),
        string("ENABLE_TIMELINE_TAB"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "DISCOVERY"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "TIMELINE"),
    ),
)

private object ZVideoTimelineTabFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("RESTRICT_ZVIDEO_TIMELINE_TAB_"),
    ),
)

@Suppress("unused")
val hideBottomTabsPatch = patch(
    name = "Hide extra tabs",
    description = "Hide unwanted tabs such as Discovery, Zalo Video, or Timeline from Zalo's navigation, " +
        "individually configurable in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Filter Discovery and Timeline bottom tabs inside Zalo's tab manager config builder.
        check(MainTabConfigFingerprint.matchAll(1..1).size == 1)
        val tabConfig = MainTabConfigFingerprint.method
        val insns = tabConfig.implementation!!.instructions.toList()

        fun findFlagWrite(enumFieldName: String): Triple<Int, TwoRegisterInstruction, FieldReference> {
            val enumUseIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as ReferenceInstruction).reference as? FieldReference)?.name == enumFieldName
            }
            check(enumUseIdx >= 2) { "Could not locate $enumFieldName tab check in ${tabConfig.definingClass}" }
            val flagRead = insns[enumUseIdx - 2]
            check(flagRead.opcode == Opcode.IGET_BOOLEAN) {
                "Expected iget-boolean before $enumFieldName check, got ${flagRead.opcode}"
            }
            val flagField = (flagRead as ReferenceInstruction).reference as FieldReference
            val writeIdx = insns.indexOfFirst { insn ->
                insn.opcode == Opcode.IPUT_BOOLEAN &&
                    (insn as ReferenceInstruction).reference == flagField
            }
            check(writeIdx >= 0) { "Could not locate write to $flagField" }
            val writeInsn = insns[writeIdx] as TwoRegisterInstruction
            check(writeInsn.registerA < 16 && writeInsn.registerB < 16)
            return Triple(writeIdx, writeInsn, flagField)
        }

        val (discoveryIdx, discoveryWrite, discoveryField) = findFlagWrite("DISCOVERY")
        val (timelineIdx, timelineWrite, timelineField) = findFlagWrite("TIMELINE")

        // Insert right AFTER each iput-boolean so any branch jumping directly to the store
        // (e.g. Timeline's true-branch goto) still runs the filter.
        val edits = listOf(
            (discoveryIdx + 1) to """
                invoke-static {v${discoveryWrite.registerA}}, $NAV_TABS->filterDiscoveryTab(Z)Z
                move-result v${discoveryWrite.registerA}
                iput-boolean v${discoveryWrite.registerA}, v${discoveryWrite.registerB}, $discoveryField
            """.trimIndent(),
            (timelineIdx + 1) to """
                invoke-static {v${timelineWrite.registerA}}, $NAV_TABS->filterTimelineTab(Z)Z
                move-result v${timelineWrite.registerA}
                iput-boolean v${timelineWrite.registerA}, v${timelineWrite.registerB}, $timelineField
            """.trimIndent(),
        ).sortedByDescending { it.first }

        for ((index, smali) in edits) {
            tabConfig.addInstructions(index, smali)
        }

        // 2. Hide Zalo Video sub-tab inside Timeline when enabled.
        val videoTabMatches = ZVideoTimelineTabFingerprint.matchAll(1..4)
        for (match in videoTabMatches) {
            match.method.addInstructions(
                0,
                """
                    invoke-static {}, $NAV_TABS->isVideoTabHidden()Z
                    move-result v0
                    if-eqz v0, :allow_video_tab
                    const/4 v0, 0x0
                    return v0
                    :allow_video_tab
                    nop
                """.trimIndent(),
            )
        }

        attachAquaSettings("attachHideTabs")
    }
}
