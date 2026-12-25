package app.template.patches.cricpk

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.resource.ResourceType
import app.template.patches.shared.Constants.COMPATIBILITY_CRICPK_BUILD8
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PLAYER_VIEW_TYPE = "Landroidx/media3/ui/PlayerView;"
private const val PLAYER_ACTIVITY_TYPE = "Lcom/pro/cricpk/activites/PlayerActivity;"
private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val APP_NS = "http://schemas.android.com/apk/res-auto"

/** Media3 startup policy: only the main PlayerView is changed, not the floating player. */
private val cricPkStartupControllerPolicy = resourcePatch {
    compatibleWith(COMPATIBILITY_CRICPK_BUILD8)
    execute {
        check(packageMetadata.packageName == "com.pro.cricpk" &&
              packageMetadata.versionName == "2.5" && packageMetadata.versionCode == "8") {
            "Unsupported app/version for playback controls patch."
        }
        val playerViewId = resourceIds.getOrNull(ResourceType.ID, "player_view")
            ?: error("Could not resolve id/player_view; refusing to patch.")
        val controllerId = resourceIds.getOrNull(ResourceType.LAYOUT, "player_controller")
            ?: error("Could not resolve layout/player_controller; refusing to patch.")
        val playerViewRefs = setOf("@id/player_view", "@0x" + java.lang.Long.toHexString(playerViewId),
            "@0x" + String.format("%08x", playerViewId))
        val controllerRefs = setOf("@layout/player_controller", "@0x" + java.lang.Long.toHexString(controllerId),
            "@0x" + String.format("%08x", controllerId))
        var found = false
        val playerViewTag = "androidx.media3.ui.PlayerView"
        for (path in listApkEntries("res/").filter { it.endsWith(".xml") }) {
            val doc = runCatching { document(path) }.getOrNull() ?: continue
            val nodes = doc.getElementsByTagName(playerViewTag)
            val matches = (0 until nodes.length).map { nodes.item(it) as org.w3c.dom.Element }
                .filter { element ->
                    val id = element.getAttributeNS(ANDROID_NS, "id")
                    val controller = element.getAttributeNS(APP_NS, "controller_layout_id")
                    playerViewRefs.any { it.equals(id, ignoreCase = true) } &&
                        controllerRefs.any { it.equals(controller, ignoreCase = true) }
                }
            if (matches.size == 1) {
                doc.use {
                    val view = matches.single()
                    val current = view.getAttributeNS(APP_NS, "auto_show")
                    check(current.isEmpty() || current == "true" || current == "false") {
                        "Unexpected PlayerView auto_show value: $current"
                    }
                    if (current != "false") view.setAttributeNS(APP_NS, "app:auto_show", "false")
                }
                found = true
                break
            }
            doc.close()
        }
        check(found) { "Could not locate CricPK's main Media3 PlayerView; refusing to patch." }
    }
}

private object CricPkFullscreenToggle : Fingerprint(
    definingClass = PLAYER_ACTIVITY_TYPE,
    name = "F",
    returnType = "V",
    parameters = emptyList(),
)

private object CricPkMainPlayerHide : Fingerprint(
    definingClass = PLAYER_VIEW_TYPE,
    name = "b",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Keeps Media3's controls from auto-appearing when a stream opens, and re-hides them after either
 * direction of CricPK's embedded/fullscreen transition. The controls themselves remain available.
 */
@Suppress("unused")
val cricPkHidePlaybackControlsPatch = bytecodePatch(
    name = "Hide playback controls at stream open",
    description = "Keeps playback controls hidden when a stream opens or switches between embedded and fullscreen. The controls remain available.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICPK_BUILD8)
    dependsOn(cricPkStartupControllerPolicy)

    execute {
        check(packageMetadata.packageName == "com.pro.cricpk" &&
              packageMetadata.versionName == "2.5" && packageMetadata.versionCode == "8") {
            "Unsupported app/version for playback controls patch."
        }

        // Read raw methods first; resolving Fingerprint.method marks a class mutable, so the
        // idempotency guard must run before any fingerprint is resolved.
        val hideInstructions = classDefByOrNull(PLAYER_VIEW_TYPE)
            ?.methods
            ?.firstOrNull { it.name == "b" && it.returnType == "V" && it.parameterTypes.isEmpty() }
            ?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not find PlayerView.b() to hide playback controls.")
        val hideCall = (hideInstructions.getOrNull(2) as? ReferenceInstruction)?.reference as? MethodReference
        val hideField = (hideInstructions.getOrNull(0) as? ReferenceInstruction)?.reference as? FieldReference
        check(hideInstructions.size == 4 && hideInstructions[0].opcode == Opcode.IGET_OBJECT &&
              hideField?.definingClass == PLAYER_VIEW_TYPE && hideField.type == "Lj4/r;" &&
              hideInstructions[1].opcode == Opcode.IF_EQZ && hideInstructions[2].opcode == Opcode.INVOKE_VIRTUAL &&
              hideCall?.definingClass == "Lj4/r;" && hideCall.name == "g" &&
              hideCall.returnType == "V" && hideCall.parameterTypes.isEmpty() &&
              hideInstructions[3].opcode == Opcode.RETURN_VOID) {
            "Unexpected PlayerView hide implementation; refusing to patch."
        }

        val rawToggle = classDefByOrNull(PLAYER_ACTIVITY_TYPE)
            ?.methods
            ?.firstOrNull { it.name == "F" && it.returnType == "V" && it.parameterTypes.isEmpty() }
            ?.implementation?.instructions?.toList()
            ?: throw PatchException("Could not find PlayerActivity.F() fullscreen toggle.")
        if (rawToggle.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == PLAYER_VIEW_TYPE && ref.name == "b" && ref.returnType == "V" &&
                    ref.parameterTypes.isEmpty()
            }) return@execute

        val toggle = CricPkFullscreenToggle.method
        val insns = toggle.instructions.toList()
        check(toggle.implementation?.registerCount == 5 && insns.size in 70..100) {
            "Unexpected CricPK fullscreen toggle method shape; refusing to patch."
        }
        val viewLoads = insns.filter { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET_OBJECT && ref?.definingClass == PLAYER_ACTIVITY_TYPE &&
                ref.name == "f0" && ref.type == PLAYER_VIEW_TYPE &&
                (instruction as? TwoRegisterInstruction)?.registerA == 0 &&
                (instruction as? TwoRegisterInstruction)?.registerB == 4
        }
        check(viewLoads.size == 2) { "Unexpected CricPK fullscreen player field; refusing to patch." }
        val refs = insns.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        check(refs.count { it.definingClass == "Landroid/app/Activity;" && it.name == "setRequestedOrientation" } == 2 &&
              refs.count { it.definingClass == PLAYER_VIEW_TYPE && it.name == "setResizeMode" } == 2 &&
              refs.count { it.definingClass == PLAYER_ACTIVITY_TYPE && it.name == "G" &&
                  it.parameterTypes == listOf("Landroid/widget/FrameLayout;") } == 2 &&
              refs.none { it.definingClass == PLAYER_VIEW_TYPE && it.name == "b" }) {
            "Unexpected CricPK fullscreen operations; refusing to patch."
        }
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
        check(returns.size == 2 && returns.all { index ->
            val prev = insns[index - 1]
            val ref = (prev as? ReferenceInstruction)?.reference as? FieldReference
            prev.opcode == Opcode.IPUT_BOOLEAN && (prev as? TwoRegisterInstruction)?.registerB == 4 &&
                ref?.definingClass == PLAYER_ACTIVITY_TYPE && ref.name == "r0" && ref.type == "Z"
        }) { "Unexpected CricPK fullscreen exit branches; refusing to patch." }

        val pcs = insns.runningFold(0) { pc, instruction -> pc + instruction.codeUnits }
        val stateRef = (insns[0] as? ReferenceInstruction)?.reference as? FieldReference
        val firstBranch = insns.getOrNull(3) as? OffsetInstruction
        check(insns[0].opcode == Opcode.IGET_BOOLEAN && stateRef?.definingClass == PLAYER_ACTIVITY_TYPE &&
              stateRef.name == "r0" && stateRef.type == "Z" &&
              (insns[0] as? TwoRegisterInstruction)?.registerA == 0 &&
              (insns[0] as? TwoRegisterInstruction)?.registerB == 4 &&
              insns[3].opcode == Opcode.IF_EQZ && firstBranch != null &&
              pcs[3] + firstBranch.codeOffset == pcs[returns.first() + 1]) {
            "Unexpected CricPK fullscreen branch structure; refusing to patch."
        }
        val returnPcs = returns.map { pcs[it] }.toSet()
        check(insns.indices.none { index ->
            val branch = insns[index] as? OffsetInstruction
            branch != null && pcs[index] + branch.codeOffset in returnPcs
        }) { "CricPK fullscreen return is branch-targeted; refusing to patch." }

        returns.asReversed().forEach { index ->
            toggle.addInstructions(index, """
                iget-object v0, p0, Lcom/pro/cricpk/activites/PlayerActivity;->f0:Landroidx/media3/ui/PlayerView;
                invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->b()V
            """)
        }
    }
}
