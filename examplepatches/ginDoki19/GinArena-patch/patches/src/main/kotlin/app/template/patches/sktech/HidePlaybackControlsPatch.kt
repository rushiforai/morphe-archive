package app.template.patches.sktech

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.template.patches.shared.Constants.COMPATIBILITY_SK_TECH_TV
import org.w3c.dom.Element

/** Experimental: suppress Media3 automatic controller display in the main player only. */
private val startupControllerPolicy = resourcePatch() {
    compatibleWith(COMPATIBILITY_SK_TECH_TV)
    execute {
        check(packageMetadata.packageName == "com.live.sktechtv" &&
              packageMetadata.versionName == "2.8" && packageMetadata.versionCode == "18") {
            "Unsupported app/version for playback controls patch."
        }
        val appNs = "http://schemas.android.com/apk/res-auto"
        // 2.8 renamed every resource FILE (AndResGuard): `res/layout/activity_player.xml` no longer
        // exists and the player layout is `res/zQ.xml`, a name that changes with every build. The
        // resource KEYS are intact, so the ids come from the patcher's own table and the layout is
        // located by the view it must contain, not by its file name or its `@id/...` spelling.
        val playerViewRefs = resRefs(
            Res.id(this, ResourceType.ID, "player_view"), "id", "player_view",
        )
        val controllerLayoutRefs = resRefs(
            Res.id(this, ResourceType.LAYOUT, "player_controller"), "layout", "player_controller",
        )
        val found = Res.findLayout(
            this,
            Res.layoutCandidates(this),
            "androidx.media3.ui.PlayerView",
            playerViewRefs,
        ) { matchesRef(it.getAttributeNS(appNs, "controller_layout_id"), controllerLayoutRefs) }
            ?: throw IllegalStateException(
            "Could not locate the activity_player layout; refusing to patch.",
        )
        found.first.use {
            val view = found.second
            // `auto_show` is this patch's own output flag, so "already false" is the re-patch
            // marker: a no-op rather than a refusal. Re-patching an output to add a different
            // patch is a supported workflow, and the bundle re-runs every default patch on it.
            // Only the layout is a genuine invariant worth refusing over.
            check(matchesRef(view.getAttributeNS(appNs, "controller_layout_id"), controllerLayoutRefs)) {
                "Unexpected main-player controller layout; refusing to patch."
            }
            if (view.getAttributeNS(appNs, "auto_show") != "true") return@use
            view.setAttributeNS(appNs, "app:auto_show", "false")
        }
    }
}


private object FullscreenToggle : Fingerprint(
    definingClass = "Lcom/live/sktechtv/activities/PlayerActivity;", name = "F", returnType = "V", parameters = emptyList(),
)
private object MainPlayerHide : Fingerprint(
    definingClass = "Landroidx/media3/ui/PlayerView;", name = "b", returnType = "V", parameters = emptyList(),
)

/**
 * Read-only handle on [MainPlayerHide]'s class, for the re-patch guard.
 *
 * The guard must run before any `Fingerprint.method` resolution, because resolving one marks the
 * class mutable and the patcher then emits a fresh dex for it - the exact churn the guard exists to
 * prevent.
 */
private const val PLAYER_VIEW_TYPE = "Landroidx/media3/ui/PlayerView;"

/** Read-only handles on [FullscreenToggle]'s class, for the re-patch guard. */
private const val PLAYER_ACTIVITY_TYPE = "Lcom/live/sktechtv/activities/PlayerActivity;"
private const val TOGGLE_METHOD = "F"

@Suppress("unused")
val hidePlaybackControlsPatch = bytecodePatch(
    name = "Hide playback controls at stream open",
    description = "Controls stay hidden when a stream opens or the player switches to fullscreen. " +
        "Still reachable by remote. Experimental: works, but untested on a device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SK_TECH_TV)
    dependsOn(startupControllerPolicy)
    execute {
        check(packageMetadata.packageName == "com.live.sktechtv" && packageMetadata.versionName == "2.8" &&
              packageMetadata.versionCode == "18") { "Unsupported app/version for fullscreen controls patch." }
        // Read both methods by name before resolving anything: `Fingerprint.method` marks the class
        // mutable, so the "already done" guard below would repackage dex on every rerun even when it
        // answers yes. Only raw instructions are read here.
        val hideMethod = classDefByOrNull(PLAYER_VIEW_TYPE)
            ?.methods
            ?.firstOrNull { it.name == "b" && it.returnType == "V" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("Could not find PlayerView.b() to hide playback controls.")
        val hide: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction> =
            hideMethod.implementation?.instructions?.toList()
                ?: throw PatchException("PlayerView.b() has no body; refusing to patch.")
        val hideCall = (hide.getOrNull(2) as? ReferenceInstruction)?.reference as? MethodReference
        check(hide.size == 4 && hide[0].opcode == Opcode.IGET_OBJECT && hide[1].opcode == Opcode.IF_EQZ &&
              hide[2].opcode == Opcode.INVOKE_VIRTUAL && hideCall?.definingClass == "Lg4/r;" &&
              hideCall.name == "g" && hideCall.returnType == "V" && hideCall.parameterTypes.isEmpty() &&
              hide[3].opcode == Opcode.RETURN_VOID) { "Unexpected PlayerView hide implementation; refusing to patch." }
        val toggleMethod = classDefByOrNull(PLAYER_ACTIVITY_TYPE)
            ?.methods
            ?.firstOrNull { it.name == TOGGLE_METHOD && it.returnType == "V" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("Could not find PlayerActivity.$TOGGLE_METHOD to patch.")
        val insns = toggleMethod.implementation?.instructions?.toList() ?: emptyList()
        // This patch is what puts PlayerView.b() calls in this method and stock has none, so finding
        // one means the work is already done. No-op rather than abort: re-patching an output to add
        // another patch is the normal workflow, and the bundle re-enables every default patch.
        if (insns.any { (it as? ReferenceInstruction)?.reference.let { r ->
                r is MethodReference && r.definingClass == "Landroidx/media3/ui/PlayerView;" && r.name == "b" } }) return@execute
        // Guard passed: only now is it safe to resolve the Fingerprint, which marks the class mutable.
        // On a rerun the guard above has already returned, so nothing gets bound.
        val toggle = FullscreenToggle.method
        // 2.8 added one `invoke-static` per branch (`sc.b.A` / `sc.b.p`, the TV/phone orientation
        // bookkeeping), which is why this method is 74 instructions now and was 72 in 2.7. The
        // structure below is what the patch actually depends on, so it is checked explicitly
        // instead of by counting instructions: a `== 72` guard would reject 2.8 for a change that
        // does not affect the edit at all.
        check(toggle.implementation?.registerCount == 5 && insns.size in 60..90) {
            "Unexpected fullscreen toggle."
        }
        val viewLoads = insns.filter { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET_OBJECT && ref?.definingClass == "Lcom/live/sktechtv/activities/PlayerActivity;" &&
                ref.name == "d0" && ref.type == "Landroidx/media3/ui/PlayerView;" &&
                (instruction as? TwoRegisterInstruction)?.registerA == 0 &&
                (instruction as? TwoRegisterInstruction)?.registerB == 4
        }
        check(viewLoads.size == 2) { "Unexpected fullscreen player field; refusing to patch." }
        val refs = insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        check(refs.count { it.definingClass == "Landroid/app/Activity;" && it.name == "setRequestedOrientation" } == 2 &&
              refs.count { it.definingClass == "Landroidx/media3/ui/PlayerView;" && it.name == "setResizeMode" } == 2 &&
              refs.none { it.definingClass == "Landroidx/media3/ui/PlayerView;" && it.name == "b" }) {
            "Unexpected fullscreen operations; refusing to patch."
        }
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
        check(returns.size == 2 && returns.all { index ->
            val prev = insns[index - 1]
            val ref = (prev as? ReferenceInstruction)?.reference as? FieldReference
            prev.opcode == Opcode.IPUT_BOOLEAN && (prev as? TwoRegisterInstruction)?.registerB == 4 &&
                ref?.definingClass == "Lcom/live/sktechtv/activities/PlayerActivity;" && ref.name == "p0" && ref.type == "Z"
        }) { "Unexpected fullscreen exit branches; refusing to patch." }
        // Insertion before a branch-targeted return could otherwise be skipped.
        val pcs = insns.runningFold(0) { pc, instruction -> pc + instruction.codeUnits }
        val stateRef = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference
        check(insns[0].opcode == Opcode.IGET_BOOLEAN && stateRef?.definingClass == "Lcom/live/sktechtv/activities/PlayerActivity;" &&
              stateRef.name == "p0" && stateRef.type == "Z" &&
              (insns[0] as? TwoRegisterInstruction)?.registerA == 0 &&
              (insns[0] as? TwoRegisterInstruction)?.registerB == 4 &&
              insns[3].opcode == Opcode.IF_EQZ &&
              (insns[3] as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA == 0 &&
              pcs[3] + ((insns[3] as? OffsetInstruction)?.codeOffset ?: Int.MIN_VALUE) == pcs[returns.first() + 1]) {
            "Unexpected fullscreen branch structure; refusing to patch."
        }
        val returnPcs = returns.map { pcs[it] }.toSet()
        check(insns.indices.none { i ->
            val branch = insns[i] as? OffsetInstruction
            branch != null && pcs[i] + branch.codeOffset in returnPcs
        }) { "Fullscreen return is branch-targeted; refusing to patch." }
        returns.asReversed().forEach { index ->
            toggle.addInstructions(index, """
                iget-object v0, p0, Lcom/live/sktechtv/activities/PlayerActivity;->d0:Landroidx/media3/ui/PlayerView;
                invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V
            """)
        }
    }
}
