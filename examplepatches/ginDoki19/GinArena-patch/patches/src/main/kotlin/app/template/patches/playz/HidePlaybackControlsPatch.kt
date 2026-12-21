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
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * 2.6 port of the original Hide-patch. Earlier versions edited `PlayerActivity.H()V` directly;
 * in 2.6 the whole PlayerActivity shell went native (`H` has no dex body), so the bytecode
 * half now lands on `H`'s only Java call site — the fullscreen button in `nc/p.onClick` —
 * and the resource half resolves layouts by resource KEY, because 2.6 is
 * AndResGuard-obfuscated (`res/layout/activity_player.xml` no longer exists).
 */

/** Resource half: `auto_show=false` on the main PlayerView, found by content, not file name. */
private val startupControllerPolicy = resourcePatch() {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)
    execute {
        check(packageMetadata.packageName == "com.playz.tv" &&
              packageMetadata.versionName == "2.6" && packageMetadata.versionCode == "10") {
            "Unsupported app/version for playback controls patch."
        }
        val appNs = "http://schemas.android.com/apk/res-auto"
        // Keys survive AndResGuard; file names and `@id/name` spellings do not.
        val playerViewId = Res.id(this, ResourceType.ID, "player_view")
        check(playerViewId == 0x7f0a026bL) { "Unexpected player_view id; refusing to patch." }
        val playerViewRefs = resRefs(playerViewId, "id", "player_view")
        val controllerRefs = resRefs(Res.id(this, ResourceType.LAYOUT, "player_controller"), "layout", "player_controller")
        // The controller layout is what separates the main player from any floating player
        // that shares the `player_view` id.
        val located = Res.findLayout(this, Res.layoutCandidates(this), "androidx.media3.ui.PlayerView", playerViewRefs) {
            matchesRef(it.getAttributeNS(appNs, "controller_layout_id"), controllerRefs)
        } ?: error("No main PlayerView layout; refusing to patch.")
        located.first.use {
            val view = located.second
            check(matchesRef(view.getAttributeNS(appNs, "controller_layout_id"), controllerRefs)) {
                "Unexpected main-player controller layout; refusing to patch."
            }
            // `auto_show` is this patch's own output, so "already false" is the re-patch
            // marker: a no-op rather than a refusal. Re-patching an output to add a different
            // patch is a supported workflow, and the bundle re-runs every default patch on it.
            if (view.getAttributeNS(appNs, "auto_show") != "true") return@use
            view.setAttributeNS(appNs, "app:auto_show", "false")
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

@Suppress("unused")
val hidePlaybackControlsPatch = bytecodePatch(
    name = "Hide playback controls at stream open",
    description = "Keeps playback controls hidden when a stream opens or the player switches between embedded and fullscreen. The controls remain available.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLAYZ_TV_26)
    dependsOn(startupControllerPolicy)
    execute {
        check(packageMetadata.packageName == "com.playz.tv" &&
              packageMetadata.versionName == "2.6" && packageMetadata.versionCode == "10") {
            "Unsupported app/version for fullscreen controls patch."
        }
        // 2.6 nativized PlayerActivity: H() is a native declaration with no dex body, which
        // is exactly why this patch hooks the call site instead of the method (the original design).
        check(FullscreenToggle.method.implementation == null) {
            "PlayerActivity.H unexpectedly has a Java body; refusing to guess."
        }
        // The hide implementation itself stayed Java: PlayerView.b → field D (l4/q) → g().
        val hide = MainPlayerHide.method.instructions.toList()
        val hideField = (hide.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
        val hideCall = (hide.getOrNull(2) as? ReferenceInstruction)?.reference as? MethodReference
        check(hide.size == 4 && hide[0].opcode == Opcode.IGET_OBJECT &&
            hideField?.definingClass == "Landroidx/media3/ui/PlayerView;" && hideField.name == "D" &&
            hideField.type == "Ll4/q;" && hide[1].opcode == Opcode.IF_EQZ &&
            hide[2].opcode == Opcode.INVOKE_VIRTUAL && hideCall?.definingClass == "Ll4/q;" &&
            hideCall.name == "g" && hideCall.returnType == "V" && hideCall.parameterTypes.isEmpty() &&
            hide[3].opcode == Opcode.RETURN_VOID) { "Unexpected PlayerView hide implementation; refusing to patch." }

        val toggle = FullscreenButton.method
        val insns = toggle.instructions.toList()
        // This patch is what puts the PlayerView.b() call in this method and stock has none, so
        // finding one means the work is already done. No-op rather than abort: re-patching an
        // output to add another patch is the normal workflow.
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
                r.definingClass == "Lcom/playz/tv/activities/PlayerActivity;" && r.name == "H" &&
                r.returnType == "V" && r.parameterTypes.isEmpty()
        }
        check(calls.size == 1) { "Expected exactly one PlayerActivity.H() call in the fullscreen button; found ${calls.size}." }
        val callIdx = insns.indexOf(calls.single())
        val invoke = calls.single() as? Instruction35c
            ?: error("Unexpected fullscreen toggle invocation form; refusing to patch.")
        check(invoke.registerCount == 1) { "Unexpected fullscreen toggle invocation; refusing to patch." }
        val outer = invoke.registerC
        // The temp for the PlayerView load must not be the receiver register itself.
        check(outer != 0) { "Fullscreen toggle receiver sits in v0; refusing to patch." }
        // On this path the toggle is the last call before return-void, so v0 is dead after it;
        // anything else between the call and the return means the shape changed.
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
            iget-object v0, v$outer, Lcom/playz/tv/activities/PlayerActivity;->e0:Landroidx/media3/ui/PlayerView;
            invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V
        """)
    }
}
