package app.template.patches.onedm

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.template.patches.shared.Constants.COMPATIBILITY_ONEDM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object BrowserOnCreate21 : Fingerprint(definingClass=BROWSER_ACTIVITY, name="onCreate", returnType="V", parameters=listOf("Landroid/os/Bundle;"))
private object ShortcutRunnable21 : Fingerprint(definingClass="Li/z04;", name="run", returnType="V", parameters=emptyList())

@Suppress("unused")
val suppressBrowserSetupPromptsPatch = bytecodePatch(
    name="Suppress browser setup prompts",
    description="Suppresses browser setup prompts and add-to-home suggestions without changing saved settings.",
    default=false
) {
    compatibleWith(COMPATIBILITY_ONEDM)
    dependsOn(idmSessionPatch)
    execute {
        val marker = onedmOptionGuard("Prompts") ?: return@execute
        val match = BrowserOnCreate21.matchAll(1..1).single()
        val ins = match.originalMethod.instructions.toList()
        val edits = mutableListOf<Pair<Int,String>>()
        val flagNames = setOf("ۦ۟ۖ", "ۦ۟ۛ", "ۦ۟ۥ")
        for (name in flagNames) {
            val hits=ins.withIndex().filter { (_,i) -> i.opcode==Opcode.IGET_BOOLEAN && i.getReference<FieldReference>()?.let { it.definingClass=="Li/y63;" && it.name==name && it.type=="Z" } == true }
            if(hits.size!=1) throw PatchException("Expected one prompt flag $name, got ${hits.size}")
            val ix=hits.single().index
            val reg=(ins[ix] as OneRegisterInstruction).registerA
            edits.add((ix+1) to "const/4 v$reg, 0x1")
        }
        fun suppressCallResult(name:String, owner:String) {
            val hits=ins.withIndex().filter { (_,i) -> i.getReference<MethodReference>()?.let { it.definingClass==owner && it.name==name } == true }
            if(hits.size!=1) throw PatchException("Expected one prompt gate $name, got ${hits.size}")
            val ix=hits.single().index+1
            if(ins[ix].opcode !in setOf(Opcode.MOVE_RESULT,Opcode.MOVE_RESULT_OBJECT)) throw PatchException("No result for prompt gate $name")
            val reg=(ins[ix] as OneRegisterInstruction).registerA
            edits.add((ix+1) to "const/4 v$reg, 0x0")
        }
        suppressCallResult("getDefaultBrowserSettingsIntent",BROWSER_ACTIVITY)
        suppressCallResult("ۦ۠ۨ","Li/y63;")
        edits.sortedByDescending { it.first }.forEach { (index,code) -> match.method.addInstructionsAtControlFlowLabel(index,code) }
        val shortcut=ShortcutRunnable21.matchAll(1..1).single()
        shortcut.method.addInstructions(0,"""
            iget v0, p0, Li/z04;->ۦۗۧ:I
            const/4 v1, 0x1
            if-ne v0, v1, :idm_continue
            return-void
            :idm_continue
        """)
        onedmAddOptionMarker(marker)
    }
}
