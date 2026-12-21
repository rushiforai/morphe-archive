package app.template.patches.ak47

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.template.patches.playz.Res
import app.template.patches.playz.matchesRef
import app.template.patches.playz.resRefs
import app.template.patches.shared.Constants.COMPATIBILITY_AK47
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * AK47Sports (app.aksports.live, 1.7/8) port of the Hide-patch.
 *
 * Same two halves as the family recipe:
 *  - resource: `auto_show=false` on the main PlayerView, found by content (the APK is
 *    AndResGuard-obfuscated: res/layout file names are gone, keys survive);
 *  - bytecode: hide via `PlayerView.b()` after the fullscreen toggle. Unlike PlayZ 2.6,
 *    ak47's PlayerActivity kept a Java body for the toggle (`F()V`), so the original
 *    design applies directly — no call-site workaround needed.
 */

/** Resource half: `auto_show=false` on the main PlayerView, found by content, not file name. */
private val startupControllerPolicy = resourcePatch() {
    compatibleWith(COMPATIBILITY_AK47)
    execute {
        check(packageMetadata.packageName == "app.aksports.live" &&
              packageMetadata.versionName == "1.7" && packageMetadata.versionCode == "8") {
            "Unsupported app/version for playback controls patch."
        }
        val appNs = "http://schemas.android.com/apk/res-auto"
        val playerViewId = Res.id(this, ResourceType.ID, "player_view")
        check(playerViewId == 0x7f0a02fdL) { "Unexpected player_view id; refusing to patch." }
        val playerViewRefs = resRefs(playerViewId, "id", "player_view")
        val controllerRefs = resRefs(Res.id(this, ResourceType.LAYOUT, "player_controller"), "layout", "player_controller")
        val located = Res.findLayout(this, Res.layoutCandidates(this), "androidx.media3.ui.PlayerView", playerViewRefs) {
            matchesRef(it.getAttributeNS(appNs, "controller_layout_id"), controllerRefs)
        } ?: error("No main PlayerView layout; refusing to patch.")
        located.first.use {
            val view = located.second
            check(matchesRef(view.getAttributeNS(appNs, "controller_layout_id"), controllerRefs)) {
                "Unexpected main-player controller layout; refusing to patch."
            }
            if (view.getAttributeNS(appNs, "auto_show") != "true") return@use
            view.setAttributeNS(appNs, "app:auto_show", "false")
        }
    }
}

private object FullscreenToggle : Fingerprint(
    definingClass = "Lapp/aksports/live/activities/PlayerActivity;", name = "F", returnType = "V", parameters = emptyList(),
)
private object MainPlayerHide : Fingerprint(
    definingClass = "Landroidx/media3/ui/PlayerView;", name = "b", returnType = "V", parameters = emptyList(),
)
private object FullscreenButton : Fingerprint(
    definingClass = "Lo5/n;", name = "onClick", returnType = "V", parameters = listOf("Landroid/view/View;"),
)

@Suppress("unused")
val hidePlaybackControlsPatch = bytecodePatch(
    name = "Hide playback controls at stream open",
    description = "Keeps playback controls hidden when a stream opens or the player switches between embedded and fullscreen. The controls remain available.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AK47)
    dependsOn(startupControllerPolicy)
    execute {
        check(packageMetadata.packageName == "app.aksports.live" &&
              packageMetadata.versionName == "1.7" && packageMetadata.versionCode == "8") {
            "Unsupported app/version for fullscreen controls patch."
        }
        // ak47's toggle stayed Java (PlayZ 2.6 nativized it) — the original design applies.
        check(FullscreenToggle.method.implementation != null) {
            "PlayerActivity.F has no Java body; refusing to guess."
        }
        // The hide implementation: PlayerView.b → field j (m4/p) → g(). Same shape as the
        // family, different obfuscated letters.
        val hide = MainPlayerHide.method.instructions.toList()
        val hideField = (hide.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
        val hideCall = (hide.getOrNull(2) as? ReferenceInstruction)?.reference as? MethodReference
        check(hide.size == 4 && hide[0].opcode == Opcode.IGET_OBJECT &&
            hideField?.definingClass == "Landroidx/media3/ui/PlayerView;" && hideField.name == "j" &&
            hideField.type == "Lm4/p;" && hide[1].opcode == Opcode.IF_EQZ &&
            hide[2].opcode == Opcode.INVOKE_VIRTUAL && hideCall?.definingClass == "Lm4/p;" &&
            hideCall.name == "g" && hideCall.returnType == "V" && hideCall.parameterTypes.isEmpty() &&
            hide[3].opcode == Opcode.RETURN_VOID) { "Unexpected PlayerView hide implementation; refusing to patch." }

        val toggle = FullscreenButton.method
        val insns = toggle.instructions.toList()
        // Re-patch marker: our own PlayerView.b() call in this method means the work is done.
        if (insns.any { insn ->
            val r = (insn as? ReferenceInstruction)?.reference
            r is MethodReference && r.definingClass == "Landroidx/media3/ui/PlayerView;" && r.name == "b"
        }) return@execute
        val invokeOpcodes = setOf(
            Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_SUPER, Opcode.INVOKE_STATIC,
            Opcode.INVOKE_DIRECT, Opcode.INVOKE_INTERFACE,
        )
        val calls = insns.filter { insn ->
            val r = (insn as? ReferenceInstruction)?.reference
            insn.opcode in invokeOpcodes && r is MethodReference &&
                r.definingClass == "Lapp/aksports/live/activities/PlayerActivity;" && r.name == "F" &&
                r.returnType == "V" && r.parameterTypes.isEmpty()
        }
        check(calls.size == 1) { "Expected exactly one PlayerActivity.F() call in the fullscreen button; found ${calls.size}." }
        val callIdx = insns.indexOf(calls.single())
        val invoke = calls.single() as? Instruction35c
            ?: error("Unexpected fullscreen toggle invocation form; refusing to patch.")
        check(invoke.registerCount == 1) { "Unexpected fullscreen toggle invocation; refusing to patch." }
        val outer = invoke.registerC
        check(outer != 0) { "Fullscreen toggle receiver sits in v0; refusing to patch." }
        check(insns.getOrNull(callIdx + 1)?.opcode == Opcode.RETURN_VOID) {
            "Unexpected code after the fullscreen toggle; refusing to patch."
        }
        // No branch may land on that return, or the hide would be skipped on that path.
        val pcs = insns.runningFold(0) { pc, insn -> pc + insn.codeUnits }
        val returnPc = pcs[callIdx + 1]
        check(insns.indices.none { i ->
            val branch = insns[i] as? OffsetInstruction
            branch != null && pcs[i] + branch.codeOffset == returnPc
        }) { "Fullscreen return is branch-targeted; refusing to patch." }
        toggle.addInstructions(callIdx + 1, """
            iget-object v0, v$outer, Lapp/aksports/live/activities/PlayerActivity;->L:Landroidx/media3/ui/PlayerView;
            invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V
        """)
    }
}
