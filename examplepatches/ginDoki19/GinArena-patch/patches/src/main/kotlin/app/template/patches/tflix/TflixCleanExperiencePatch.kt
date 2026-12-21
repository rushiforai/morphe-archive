package app.template.patches.tflix

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_TFLIX
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private object CleanMarkerAnchor : Fingerprint(
    definingClass = "Lw1/V0;", name = "b", returnType = "J", parameters = listOf("Lorg/json/JSONObject;"),
)
private object UpdateDialog : Fingerprint(
    definingClass = "Lw1/V0;", name = "c", returnType = "V", parameters = emptyList(),
    filters = listOf(string("Minimum build  ")),
)
private object FeedApply : Fingerprint(
    definingClass = "LF/X;", name = "run", returnType = "V", parameters = emptyList(),
    filters = listOf(string("app_data_cache"), string("TflixFeed")),
)
private object MainCreate : Fingerprint(
    definingClass = "Lcom/tflix/rebuilt/MainActivity;", name = "onCreate", returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"), filters = listOf(string("eventBannerUrl")),
)
/** Replace the field write itself so branches to it execute the clearing instruction too. */
private fun clearWrittenField(method: MutableMethod, name: String) {
    val hits = method.instructions.withIndex().filter { (_, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
        insn.opcode == Opcode.IPUT_OBJECT && ref?.definingClass == "Lcom/tflix/rebuilt/MainActivity;" &&
            ref.name == name && ref.type == "Ljava/lang/String;"
    }
    check(hits.size == 1) { "Expected one $name write, found ${hits.size}" }
    val index = hits.single().index
    val original = hits.single().value as Instruction22c
    val value = original.registerA
    val receiver = original.registerB
    method.replaceInstruction(index, "const-string v$value, \"\"")
    method.addInstructions(index + 1, "iput-object v$value, v$receiver, Lcom/tflix/rebuilt/MainActivity;->$name:Ljava/lang/String;")
}

internal fun BytecodePatchContext.applyTflixClean(hideMarquee: Boolean, bypassPrompt: Boolean) {
    val markerName = "ginTflixCleanOptions" + listOf(hideMarquee, bypassPrompt).joinToString("") { if (it) "1" else "0" }
    val owner = CleanMarkerAnchor.classDef
    val existing = owner.methods.filter { it.name.startsWith("ginTflixCleanOptions") }
    if (existing.isNotEmpty()) {
        check(existing.size == 1 && existing[0].name == markerName) {
            "Existing promo/update options differ; patch the stock APK to change them"
        }
        return
    }
    if (hideMarquee) {
        val feed = FeedApply.method
        val create = MainCreate.method
        clearWrittenField(feed, "s0")
        clearWrittenField(feed, "t0")
        clearWrittenField(create, "s0")
    }
    if (bypassPrompt) {
        val dialog = UpdateDialog.method
        dialog.replaceWithCleanBody(owner = UpdateDialog.classDef, registerCount = dialog.implementation!!.registerCount, smaliBody = "return-void")
    }
    val marker = ImmutableMethod(owner.type, markerName, emptyList(), "V", 0x9, emptySet(), emptySet(), MutableMethodImplementation(0)).toMutable()
    marker.addInstructions(0, "return-void")
    check(owner.methods.add(marker))
}
