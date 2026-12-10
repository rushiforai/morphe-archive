package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object MetaAiFabInboxFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("MetaAiFabInbox"),
        string("ForUiThread"),
    ),
)

internal object M4TabNavBuildTabsFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;", "Ljava/util/Collection;"),
    filters = listOf(
        string("M4TabNavigationFragment"),
        string("Dropping tabs with no needed content plugin: %s"),
    ),
)

/** Ensures M4TabNavigationFragment tab-list filtering is hooked once (shared by Hide Meta AI & Hide Tabs). */
internal fun ensureTabFilterHooked() {
    check(M4TabNavBuildTabsFingerprint.matchAll(1..1).size == 1)
    val buildTabs = M4TabNavBuildTabsFingerprint.method
    val callSig = "$MESSENGER_CLEAN_UI->filterTabSet(Ljava/lang/Object;)Ljava/lang/Object;"
    if (buildTabs.implementation!!.instructions.any {
            (it as? ReferenceInstruction)?.reference?.toString() == callSig
        }
    ) return

    val insns = buildTabs.implementation!!.instructions.toList()
    val returnType = buildTabs.returnType
    // Locate the first invoke-virtual returning the tab-set type, followed by move-result-object.
    val fetchIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_VIRTUAL &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == returnType
    }
    check(fetchIdx >= 0 && fetchIdx + 1 < insns.size) { "Could not locate tab-set fetch in M4TabNavigationFragment" }
    val moveResult = insns[fetchIdx + 1]
    check(moveResult.opcode == Opcode.MOVE_RESULT_OBJECT)
    val tabSetReg = (moveResult as OneRegisterInstruction).registerA
    check(tabSetReg < 16)

    buildTabs.addInstructions(
        fetchIdx + 2,
        """
            invoke-static {v$tabSetReg}, $callSig
            move-result-object v$tabSetReg
            check-cast v$tabSetReg, $returnType
        """.trimIndent(),
    )
}

@Suppress("unused")
val messengerHideMetaAiPatch = patch(
    name = "Hide Meta AI",
    description = "Hide the floating Meta AI Inbox button and Meta AI bottom navigation tabs " +
        "(toggleable in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Hide floating Meta AI Inbox FAB by invoking Messenger's own hide helper and returning early.
        check(MetaAiFabInboxFingerprint.matchAll(1..1).size == 1)
        val fabMethod = MetaAiFabInboxFingerprint.method
        val insns = fabMethod.implementation!!.instructions.toList()
        // Pattern at [0..4]: move-object/from16 vX, p0; iget-object ...; if-eqz ...; invoke-static {vX}, hideHelper; return-void
        val hideCallIdx = insns.take(10).indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == fabMethod.definingClass &&
                        it.parameterTypes == listOf(fabMethod.definingClass) &&
                        it.returnType == "V"
                } == true
        }
        check(hideCallIdx >= 2) { "Could not locate Meta AI FAB hide helper" }
        val hideHelperRef = (insns[hideCallIdx] as ReferenceInstruction).reference as MethodReference

        // Insert right after [0] (when v7 already holds p0) or use p0 directly via invoke-static/range!
        // Using invoke-static/range {p0 .. p0} avoids any 4-bit register limit on p0 (v26)!
        fabMethod.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_CLEAN_UI->hideMetaAi()Z
                move-result v0
                if-eqz v0, :aqua_show_meta_ai
                invoke-static/range {p0 .. p0}, $hideHelperRef
                return-void
                :aqua_show_meta_ai
                nop
            """.trimIndent(),
        )

        // 2. Filter AI / MUSE / HOMEBASE tabs from M4TabNavigationFragment.
        ensureTabFilterHooked()

        attachMessengerSettings("attachHideMetaAi")
    }
}
