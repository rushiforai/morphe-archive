package app.template.patches.livxow

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_LIVXOW
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PINS = "Lapp/template/extension/playfy/Pins;"
private object LivXowApp : Fingerprint(definingClass="Lcom/livxow/tv/app/App;", name="onCreate", returnType="V", parameters=emptyList())
private object LivXowList : Fingerprint(definingClass="Lec/b;", name="j", returnType="V", parameters=listOf("Ljava/util/List;"))
private object LivXowRow : Fingerprint(definingClass="Lec/d;", name="d", returnType="V", parameters=listOf("Lo4/b1;", "I"))

@Suppress("unused")
val pinCategoriesPatch = bytecodePatch(
    name="Pin favourite categories to the top",
    description="Long-press categories to pin, reorder or unpin them. Your order is saved.",
    default=true,
) {
    compatibleWith(COMPATIBILITY_LIVXOW)
    extendWith("extensions/playfy.mpe")
    execute {
        check(packageMetadata.packageName=="com.livxow.tv" && packageMetadata.versionName=="2.5" && packageMetadata.versionCode=="7")
        fun calls(cls:String, name:String, call:String):Int = classDefByOrNull(cls)?.methods?.firstOrNull { it.name==name }?.implementation?.instructions?.count {
            val r=(it as? ReferenceInstruction)?.reference as? MethodReference; r?.definingClass==PINS && r.name==call
        } ?: 0
        val a=calls("Lcom/livxow/tv/app/App;", "onCreate", "init")
        val l=calls("Lec/b;", "j", "onCricZSubmit")
        val r=calls("Lec/d;", "d", "bindRow")
        if(a==1 && l==1 && r==1) return@execute
        check(a==0 && l==0 && r==0) { "Partial category hooks; repatch the stock APK." }
        val am=LivXowApp.method; val lm=LivXowList.method; val rm=LivXowRow.method
        check(lm.implementation?.registerCount==3 && lm.instructions.size==21) { "Unexpected category setter" }
        check(rm.implementation?.registerCount==5 && rm.instructions.size==35) { "Unexpected category row" }
        val row=rm.instructions.toList()
        check(row[7].opcode==Opcode.CHECK_CAST && (row[7] as ReferenceInstruction).reference.toString()=="Lec/c;")
        check(row[12].opcode==Opcode.CHECK_CAST && (row[12] as ReferenceInstruction).reference.toString()=="Lmc/b;")
        check((row[14] as? ReferenceInstruction)?.reference.toString().contains("Landroid/widget/TextView;->setText"))
        rm.addInstructions(15, "invoke-static {v0}, $PINS->decorate(Landroid/view/View;)V")
        rm.addInstructions(13, "invoke-static {v3, v4}, $PINS->bindRow(Ljava/lang/Object;Ljava/lang/Object;)V")
        // onCricZSubmit gates on the adapter's runtime class being `ec.d` - LivXow's category
        // adapter is the same class, and the active profile (6) supplies the model names, so the
        // shared hook serves both apps unchanged.
        lm.addInstructionsWithLabels(0, """
            instance-of v0, p0, Lec/d;
            if-eqz v0, :done
            invoke-static {p0, p1}, $PINS->onCricZSubmit(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object p1
            :done
            nop
        """.trimIndent())
        am.addInstructions(0, """
            invoke-static {p0}, $PINS->init(Landroid/content/Context;)V
            const/4 v0, 0x6
            invoke-static {v0}, $PINS->useProfile(I)V
        """.trimIndent())
    }
}
