package app.template.patches.playz

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.template.patches.playz.Res
import app.template.patches.playz.matchesRef
import app.template.patches.playz.resRefs
import app.template.patches.shared.Constants.COMPATIBILITY_PLAYZ_TV_26
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * PlayZ 2.6's XML starts the main PlayerView with auto-show disabled, but its stream setup
 * (`uc/b.F`) explicitly turns auto-show back on after attaching the player. That runtime override
 * is why controls could pop up again on fullscreen/embedded transitions. Keep the layout policy,
 * disable the runtime override, and re-hide after both fullscreen branches (or after the native
 * fullscreen call site in builds where `PlayerActivity.H` has no DEX body).
 */
private val startupControllerPolicy = resourcePatch() {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)
    execute {
        check(packageMetadata.packageName == "com.playz.tv" &&
              packageMetadata.versionName == "2.6" && packageMetadata.versionCode == "10") {
            "Unsupported app/version for playback controls patch."
        }
        val appNs = "http://schemas.android.com/apk/res-auto"
        val playerViewId = Res.id(this, ResourceType.ID, "player_view")
        check(playerViewId == 0x7f0a026bL) { "Unexpected player_view id; refusing to patch." }
        val playerViewRefs = resRefs(playerViewId, "id", "player_view")
        val controllerRefs = resRefs(
            Res.id(this, ResourceType.LAYOUT, "player_controller"), "layout", "player_controller",
        )
        val located = Res.findLayout(
            this, Res.layoutCandidates(this), "androidx.media3.ui.PlayerView", playerViewRefs,
        ) { matchesRef(it.getAttributeNS(appNs, "controller_layout_id"), controllerRefs) }
            ?: error("No main PlayerView layout; refusing to patch.")
        located.first.use {
            val view = located.second
            check(matchesRef(view.getAttributeNS(appNs, "controller_layout_id"), controllerRefs)) {
                "Unexpected main-player controller layout; refusing to patch."
            }
            if (view.getAttributeNS(appNs, "auto_show") != "false") {
                view.setAttributeNS(appNs, "app:auto_show", "false")
            }
        }
    }
}

private object FullscreenToggle : Fingerprint(
    definingClass = "Lcom/playz/tv/activities/PlayerActivity;", name = "H", returnType = "V", parameters = emptyList(),
)
private object MainPlayerHide : Fingerprint(
    definingClass = "Landroidx/media3/ui/PlayerView;", name = "b", returnType = "V", parameters = emptyList(),
)
private object FullscreenButton : Fingerprint(
    definingClass = "Lnc/p;", name = "onClick", returnType = "V", parameters = listOf("Landroid/view/View;"),
)
private object StreamControllerSetup : Fingerprint(
    definingClass = "Luc/b;", name = "F", returnType = "V", parameters = emptyList(),
)
private object PictureInPictureControllerPolicy : Fingerprint(
    definingClass = "Lcom/playz/tv/activities/PlayerActivity;",
    name = "onPictureInPictureModeChanged", returnType = "V",
    parameters = listOf("Z", "Landroid/content/res/Configuration;"),
)

private fun MethodReference.isPlayerViewAutoShow() =
    definingClass == "Landroidx/media3/ui/PlayerView;" && name == "setControllerAutoShow" &&
        returnType == "V" && parameterTypes == listOf("Z")

private fun MethodReference.isPlayerViewHide() =
    definingClass == "Landroidx/media3/ui/PlayerView;" && name == "b" &&
        returnType == "V" && parameterTypes.isEmpty()

private fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>.hasZeroConstFor(
    index: Int, register: Int,
): Boolean {
    val instruction = getOrNull(index) ?: return false
    val reg = instruction as? OneRegisterInstruction ?: return false
    val literal = instruction as? NarrowLiteralInstruction ?: return false
    return instruction.opcode == Opcode.CONST_4 && reg.registerA == register && literal.narrowLiteral == 0
}

@Suppress("unused")
val hidePlaybackControlsPatch = bytecodePatch(
    name = "Hide playback controls at stream open",
    description = "Prevents automatic controls from appearing when a stream opens or switches between fullscreen and embedded. Controls remain available on touch or remote input.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)
    dependsOn(startupControllerPolicy)
    execute {
        check(packageMetadata.packageName == "com.playz.tv" &&
              packageMetadata.versionName == "2.6" && packageMetadata.versionCode == "10") {
            "Unsupported app/version for playback controls patch."
        }

        val activityType = "Lcom/playz/tv/activities/PlayerActivity;"
        val playerViewType = "Landroidx/media3/ui/PlayerView;"
        val setupDef = classDefByOrNull("Luc/b;")?.methods?.firstOrNull {
            it.name == "F" && it.returnType == "V" && it.parameterTypes.isEmpty()
        } ?: error("Could not find PlayZ's stream controller setup method.")
        val pipDef = classDefByOrNull(activityType)?.methods?.firstOrNull {
            it.name == "onPictureInPictureModeChanged" && it.returnType == "V" &&
                it.parameterTypes == listOf("Z", "Landroid/content/res/Configuration;")
        } ?: error("Could not find PlayZ's player mode callback.")
        val toggleDef = classDefByOrNull(activityType)?.methods?.firstOrNull {
            it.name == "H" && it.returnType == "V" && it.parameterTypes.isEmpty()
        } ?: error("Could not find PlayZ's fullscreen toggle.")
        val buttonDef = classDefByOrNull("Lnc/p;")?.methods?.firstOrNull {
            it.name == "onClick" && it.returnType == "V" &&
                it.parameterTypes == listOf("Landroid/view/View;")
        } ?: error("Could not find PlayZ's fullscreen button callback.")

        fun raw(method: com.android.tools.smali.dexlib2.iface.Method) = method.implementation?.instructions?.toList()
            ?: emptyList()
        fun autoShowCalls(insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>) =
            insns.indices.filter { (insns[it] as? ReferenceInstruction)?.reference
                .let { it as? MethodReference }?.isPlayerViewAutoShow() == true }
        fun hideCalls(insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>) =
            insns.indices.filter { insns[it].opcode in setOf(
                Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_SUPER,
                Opcode.INVOKE_STATIC, Opcode.INVOKE_DIRECT,
            ) && ((insns[it] as? ReferenceInstruction)?.reference as? MethodReference)?.isPlayerViewHide() == true }

        val setupRaw = raw(setupDef)
        val setupCalls = autoShowCalls(setupRaw)
        check(setupCalls.size == 1) {
            "Expected exactly one PlayerView.setControllerAutoShow call in stream setup; found ${setupCalls.size}."
        }
        val setupInvoke = setupRaw[setupCalls.single()] as? Instruction35c
            ?: error("Unexpected stream auto-show invocation form.")
        check(setupInvoke.registerCount == 2) { "Unexpected stream auto-show invocation registers." }
        val setupAlreadyPatched = setupRaw.hasZeroConstFor(setupCalls.single() - 1, setupInvoke.registerD)

        val pipHasBody = pipDef.implementation != null
        val pipRaw = raw(pipDef)
        val pipCalls = autoShowCalls(pipRaw)
        val pipReturnCall = if (pipHasBody) {
            check(pipCalls.size == 2) {
                "Expected the two stock Picture-in-Picture auto-show calls; found ${pipCalls.size}."
            }
            pipRaw[pipCalls.last()] as? Instruction35c
                ?: error("Unexpected Picture-in-Picture auto-show invocation form.")
        } else {
            null // This callback is native in the pinned PlayZ 2.6 stock; no DEX policy to change.
        }
        if (pipReturnCall != null) {
            check(pipReturnCall.registerCount == 2 && pipReturnCall.registerC == 1 && pipReturnCall.registerD == 2) {
                "Unexpected Picture-in-Picture return auto-show registers."
            }
        }
        val pipAlreadyPatched = pipReturnCall == null ||
            pipRaw.hasZeroConstFor(pipCalls.last() - 1, pipReturnCall.registerD)

        val toggleRaw = raw(toggleDef)
        val buttonRaw = raw(buttonDef)
        val toggleHasBody = toggleDef.implementation != null
        val toggleAlreadyPatched = if (toggleHasBody) {
            hideCalls(toggleRaw).size == 2
        } else {
            hideCalls(buttonRaw).size == 1
        }
        if (setupAlreadyPatched && pipAlreadyPatched && toggleAlreadyPatched) return@execute
        check(!setupAlreadyPatched && (!pipHasBody || !pipAlreadyPatched) && !toggleAlreadyPatched) {
            "Playback-controls refinement is only partially present; apply it to a stock PlayZ 2.6 APK."
        }

        // The app turns auto-show back on after setPlayer() in Luc/b.F(). Override just that
        // argument at the call site; user-triggered controller interactions still work normally.
        val setup = StreamControllerSetup.method
        val setupInsns = setup.instructions.toList()
        val setupCallIndex = autoShowCalls(setupInsns).single()
        val setupCall = setupInsns[setupCallIndex] as? Instruction35c
            ?: error("Unexpected stream auto-show invocation form.")
        check(setupCall.registerCount == 2 && setupCall.registerC == setupInvoke.registerC &&
              setupCall.registerD == setupInvoke.registerD) { "Stream auto-show call changed during resolution." }
        check(setupInsns.take(setupCallIndex).any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL && ref?.definingClass == playerViewType &&
                ref.name == "setPlayer" && ref.parameterTypes == listOf("Ls1/b1;")
        }) { "Stream setup no longer attaches a player before the auto-show override." }
        setup.addInstructions(setupCallIndex, "const/4 v${setupCall.registerD}, 0x0")

        // Some 2.6 builds keep this callback in DEX and turn auto-show back on at PiP return;
        // counter that override there. On the pinned PlayZ stock it is native, so there is no DEX
        // policy to modify and the stream setup + fullscreen hook are the available safe anchors.
        if (pipHasBody) {
            val pip = PictureInPictureControllerPolicy.method
            val pipInsns = pip.instructions.toList()
            val pipCallIndex = autoShowCalls(pipInsns).last()
            val pipCall = pipInsns[pipCallIndex] as? Instruction35c
                ?: error("Unexpected Picture-in-Picture auto-show invocation form.")
            check(pipReturnCall != null && pipCall.registerCount == 2 &&
                  pipCall.registerC == pipReturnCall.registerC && pipCall.registerD == pipReturnCall.registerD) {
                "Picture-in-Picture callback changed during resolution."
            }
            val previousLiteral = pipInsns.getOrNull(pipCallIndex - 1) as? NarrowLiteralInstruction
            val previousRegister = pipInsns.getOrNull(pipCallIndex - 1) as? OneRegisterInstruction
            check(pipInsns[pipCallIndex - 1].opcode == Opcode.CONST_4 &&
                  previousLiteral?.narrowLiteral == 1 && previousRegister?.registerA == pipCall.registerD) {
                "Unexpected Picture-in-Picture return policy; refusing to patch."
            }
            pip.addInstructions(pipCallIndex, "const/4 p2, 0x0")
        }

        // Validate the library hide call before injecting it.
        val hide = MainPlayerHide.method.instructions.toList()
        val hideField = (hide.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
        val hideCall = (hide.getOrNull(2) as? ReferenceInstruction)?.reference as? MethodReference
        check(hide.size == 4 && hide[0].opcode == Opcode.IGET_OBJECT &&
            hideField?.definingClass == playerViewType && hideField.name == "D" &&
            hideField.type == "Ll4/q;" && hide[1].opcode == Opcode.IF_EQZ &&
            hide[2].opcode == Opcode.INVOKE_VIRTUAL && hideCall?.definingClass == "Ll4/q;" &&
            hideCall.name == "g" && hideCall.returnType == "V" && hideCall.parameterTypes.isEmpty() &&
            hide[3].opcode == Opcode.RETURN_VOID) { "Unexpected PlayerView hide implementation; refusing to patch." }

        if (toggleHasBody) {
            // On builds where H() remains in DEX, re-hide after both complete orientation/layout
            // paths. The same helper covers full -> embedded and embedded -> full transitions.
            val toggle = FullscreenToggle.method
            val insns = toggle.instructions.toList()
            val refs = insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
            check(toggle.implementation?.registerCount == 4 && returns.size == 2 &&
                  refs.count { it.definingClass == "Landroid/app/Activity;" && it.name == "setRequestedOrientation" &&
                      it.parameterTypes == listOf("I") } == 2 &&
                  refs.count { it.definingClass == playerViewType && it.name == "setResizeMode" &&
                      it.parameterTypes == listOf("I") } == 2 && hideCalls(insns).isEmpty()) {
                "Unexpected fullscreen layout-transition method; refusing to patch."
            }
            val pcs = insns.runningFold(0) { pc, instruction -> pc + instruction.codeUnits }
            val returnPcs = returns.map { pcs[it] }.toSet()
            check(insns.indices.none { index ->
                val branch = insns[index] as? OffsetInstruction
                branch != null && pcs[index] + branch.codeOffset in returnPcs
            }) { "A fullscreen branch targets a return directly; refusing to patch." }
            returns.asReversed().forEach { index ->
                toggle.addInstructions(index, """
                    iget-object v0, p0, $activityType->e0:$playerViewType
                    invoke-virtual {v0}, $playerViewType->b()V
                """.trimIndent())
            }
        } else {
            // Some 2.6 builds native-compile H(); in those, retain the verified Java button hook.
            check(toggleRaw.isEmpty()) { "PlayerActivity.H has an unexpected partial body; refusing to patch." }
            val button = FullscreenButton.method
            val insns = button.instructions.toList()
            val calls = insns.filter { instruction ->
                instruction.opcode in setOf(
                    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_SUPER, Opcode.INVOKE_STATIC,
                    Opcode.INVOKE_DIRECT, Opcode.INVOKE_INTERFACE,
                ) && ((instruction as? ReferenceInstruction)?.reference as? MethodReference).let {
                    it?.definingClass == activityType && it.name == "H" && it.returnType == "V" &&
                        it.parameterTypes.isEmpty()
                }
            }
            check(calls.size == 1) { "Expected exactly one PlayerActivity.H() in the fullscreen button." }
            val callIdx = insns.indexOf(calls.single())
            val invoke = calls.single() as? Instruction35c
                ?: error("Unexpected fullscreen toggle invocation form.")
            check(invoke.registerCount == 1 && invoke.registerC != 0 &&
                  insns.getOrNull(callIdx + 1)?.opcode == Opcode.RETURN_VOID) {
                "Unexpected fullscreen button flow; refusing to patch."
            }
            val pcs = insns.runningFold(0) { pc, insn -> pc + insn.codeUnits }
            val returnPc = pcs[callIdx + 1]
            check(insns.indices.none { i ->
                val branch = insns[i] as? OffsetInstruction
                branch != null && pcs[i] + branch.codeOffset == returnPc
            }) { "Fullscreen return is branch-targeted; refusing to patch." }
            button.addInstructions(callIdx + 1, """
                iget-object v0, v${invoke.registerC}, $activityType->e0:$playerViewType
                invoke-virtual {v0}, $playerViewType->b()V
            """.trimIndent())
        }
    }
}
