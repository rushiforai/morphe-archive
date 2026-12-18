package app.morphe.patches.instants

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val QUICK_SNAP_API = "Lcom/instagram/quicksnap/data/api/QuickSnapApi;"
private const val GRAPHQL_EXECUTOR = "Lcom/instagram/graphql/IgGraphQLQueryExecutorExtensionsKt;"
private const val SETTINGS_SCREEN_CONTENT = "LX/0QdV;"
private const val SETTINGS_TOOLBAR = "LX/0JPO;"
private const val SETTINGS_ROW = "LX/0MRZ;"

/**
 * The 457 seen-state mutation. The fingerprint includes both stable operation identifiers and
 * the exact owner/signature found in classes14.dex of 457.0.0.56.73.
 */
private object QuickSnapSeenMutation457Fingerprint : Fingerprint(
    definingClass = QUICK_SNAP_API,
    name = "A0H",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/util/List;", "LX/07nn;"),
    strings = listOf("IGQuickSnapUpdateSeenStateMutation", "xdt_mark_quick_snap_seen"),
)

/**
 * Content of the "Content preferences" settings screen (a branch of the switch in LX/0QdV.invoke):
 * a toolbar (LX/0JPO.A00, back arrow + title) followed by the "Muted accounts" row, drawn by
 * LX/0MRZ.A0O(composer, modifier, icon, label, color). The Mod Settings row is a second call of that
 * same row composable placed right after the first one, so it looks and behaves like a native row.
 */
private object QuickSnapSettingsContent457Fingerprint : Fingerprint(
    definingClass = SETTINGS_SCREEN_CONTENT,
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { method, _ ->
        val calls = method.implementation?.instructions?.mapNotNull { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            if (instruction.opcode == Opcode.INVOKE_STATIC_RANGE && reference != null) reference else null
        }.orEmpty()
        calls.any { it.definingClass == SETTINGS_TOOLBAR && it.name == "A00" } &&
            calls.any { it.definingClass == SETTINGS_ROW && it.name == "A0O" }
    },
)

/**
 * First 457-only migration increment: adds the Wagg13 settings row in Settings > About Settings
 * and adds an opt-in gate immediately before the QuickSnap seen-state GraphQL executor.
 *
 * The legacy camera/gallery/viewer patches are deliberately not advertised as 457-compatible yet;
 * their 451 fingerprints still need separate porting and runtime verification.
 */
@Suppress("unused")
val wagg13Settings457Patch = bytecodePatch(
    name = "Mod Settings",
    description = "Adds a Mod Settings screen to the Instants settings with toggles for the mod features and privacy options.",
) {
    compatibleWith(INSTANTS_457_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Store the Moonshot Activity for the native settings dialog.
        MoonshotOnCreateFingerprint.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, $WAGG13_SETTINGS_HELPER->setActivity(Landroid/app/Activity;)V
            """.trimIndent(),
        )

        // Insert the Mod Settings row right after the native "Muted accounts" row.
        val screen = QuickSnapSettingsContent457Fingerprint.method
        val screenInstructions = screen.implementation!!.instructions
        val toolbarIndex = screenInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                reference?.definingClass == SETTINGS_TOOLBAR && reference.name == "A00"
        }
        check(toolbarIndex >= 0) { "Instants 457: settings toolbar call not found" }
        val rowIndex = screenInstructions.withIndex().indexOfFirst { (index, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            index > toolbarIndex && instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                reference?.definingClass == SETTINGS_ROW && reference.name == "A0O" &&
                reference.parameterTypes.map { it.toString() } ==
                listOf("LX/14az;", "LX/0R3s;", "LX/0SdN;", "Ljava/lang/String;", "J")
        }
        check(rowIndex >= 0) { "Instants 457: settings row call not found" }
        val rowCall = screenInstructions[rowIndex] as RegisterRangeInstruction
        // Registers of the native call: composer, modifier, icon, label, color (wide).
        val composer = rowCall.startRegister
        val modifier = composer + 1
        val label = composer + 3
        check(rowCall.registerCount == 6 && composer == 6 && composer + 5 < 16) {
            "Instants 457: unexpected settings row registers"
        }
        // The native modifier is LX/036R.A0O(Modifier.Companion, null, null, onClick, true). All the
        // other registers of the row call (composer, icon, color) are still intact after it returns;
        // the scratch ones below (v$modifier, v$label and the two before the composer) are dead.
        // v1 and v4 are dead after the native call; v3 (compose context) and v5 (== true) are read
        // later by the code that follows, so they are left untouched.
        val scratchA = 1
        val scratchB = 4
        screen.addInstructions(
            rowIndex + 1,
            """
            invoke-static {}, $WAGG13_SETTINGS_HELPER->onClick()Ljava/lang/Object;
            move-result-object v$scratchA
            check-cast v$scratchA, Lkotlin/jvm/functions/Function0;
            sget-object v$modifier, LX/0R3s;->A00:LX/0Rvq;
            const/4 v$scratchB, 0x0
            const/4 v$label, 0x1
            invoke-static {v$modifier, v$scratchB, v$scratchB, v$scratchA, v$label}, LX/036R;->A0O(LX/0R3s;LX/0S15;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Z)LX/0R3s;
            move-result-object v$modifier
            const-string v$label, "Mod Settings"
            invoke-static/range {v$composer .. v${composer + 5}}, $SETTINGS_ROW->A0O(LX/14az;LX/0R3s;LX/0SdN;Ljava/lang/String;J)V
            """.trimIndent(),
        )

        // IgGraphQLQueryExecutorExtensionsKt.A02 is a static Kotlin extension (invoke-static in
        // QuickSnapApi.A0H of 457.0.0.56.73; args v0, v2, v6, result moved to v3). Matching
        // invoke-virtual, as before, never found it.
        // Suppress only the network executor for xdt_mark_quick_snap_seen. This is deliberately
        // placed after the coroutine state-machine's resume dispatch and immediately before the
        // executor call: a resumed coroutine does not re-enter this instruction.
        val seenMutation = QuickSnapSeenMutation457Fingerprint.method
        val mutationInstructions = seenMutation.implementation!!.instructions
        val executorCalls = mutationInstructions.withIndex().filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC && reference != null &&
                reference.definingClass == GRAPHQL_EXECUTOR && reference.name == "A02" &&
                reference.parameterTypes.map { it.toString() } == listOf(
                    "LX/06gu;",
                    "LX/06eA;",
                    "LX/07nn;",
                ) && reference.returnType == "Ljava/lang/Object;"
        }
        check(executorCalls.size == 1) {
            "Instants 457: expected one QuickSnap GraphQL executor call, found ${executorCalls.size}"
        }
        val executorIndex = executorCalls.single().index
        val executorInstruction = mutationInstructions[executorIndex]
        // The scratch register must not clobber an argument of the executor call (the fall-through
        // path still needs them). The register of the following move-result-object is dead until the
        // call writes it, so it is the safe choice; fail closed if it is also an argument.
        val executorArgs = (executorInstruction as FiveRegisterInstruction).let {
            listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
        }
        val resultInstruction = mutationInstructions[executorIndex + 1]
        check(resultInstruction.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Instants 457: executor call is not followed by move-result-object"
        }
        val scratch = (resultInstruction as OneRegisterInstruction).registerA
        check(scratch !in executorArgs) {
            "Instants 457: no free scratch register before the GraphQL executor call"
        }
        seenMutation.addInstructionsWithLabels(
            executorIndex,
            """
            invoke-static {}, $WAGG13_SETTINGS_HELPER->shouldBlockSeenUpdate()Z
            move-result v$scratch
            if-eqz v$scratch, :wagg13_send_quicksnap_seen_457
            const/16 v$scratch, 0x0
            return-object v$scratch
            """.trimIndent(),
            ExternalLabel("wagg13_send_quicksnap_seen_457", executorInstruction),
        )
    }
}
