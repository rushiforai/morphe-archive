package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.patchReadingPosition(version: String) {
    if(version=="0.8.10.191 dev"){
        val adapter=mutableClassDefBy("Lo/m9ExternalSyntheticLambda1;")
        adapter.methods.single{it.name=="c"&&it.parameterTypes==listOf("Z")&&it.returnType=="V"}
            .addInstructions(0,"invoke-static/range {p0 .. p0}, Lapp/morphe/extension/chmate/ReadingPosition;->beforeLegacyRebuild(Ljava/lang/Object;)V")
        val displayOrder=mutableClassDefBy("Lo/pa;").methods.single{it.name=="b"&&it.parameterTypes==listOf("I")&&it.returnType=="V"}
        displayOrder.addInstructions(0,
            "invoke-static/range {p0 .. p1}, Lapp/morphe/extension/chmate/LegacyResponseOrderPosition;->before191(Ljava/lang/Object;I)V")
        val orderReturns=displayOrder.implementation!!.instructions.withIndex()
            .filter{it.value.opcode==Opcode.RETURN_VOID}.toList()
        check(orderReturns.size==1){"191 response-order exit count changed (${orderReturns.size})"}
        displayOrder.addInstructions(orderReturns.single().index,
            "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/chmate/LegacyResponseOrderPosition;->after191(Ljava/lang/Object;)V")
    }
    val owner = mutableClassDefBy(if (version == "0.8.10.191 dev") "Lo/pa;"
        else "Ljp/syoboi/a2chMate/ui/reslist/ResListFragment;")
    val longClick=owner.methods.single { it.name=="onLongClick" && it.parameterTypes==listOf("Landroid/view/View;") }
    check(longClick.implementation!!.registerCount-2>=1) { "Stock posting long press needs a local register" }
    val nativeEntry=longClick.implementation!!.instructions.first()
    longClick.addInstructionsWithLabels(0,"""
        invoke-static/range {p0 .. p1}, Lapp/morphe/extension/chmate/StockChmatePosting;->longClick(Ljava/lang/Object;Landroid/view/View;)Z
        move-result v0
        if-eqz v0, :native_stock_write_long_click
        return v0
    """.trimIndent(),ExternalLabel("native_stock_write_long_click",nativeEntry))
    val bind = owner.methods.single { it.name == "onViewCreated" && it.parameterTypes.size == 2 }
    bind.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        .asReversed().forEach { (index, _) -> bind.addInstructions(index,
            "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/chmate/ReadingPosition;->register(Ljava/lang/Object;)V") }
    owner.methods.single { it.name == "onPause" && it.parameterTypes.isEmpty() }.addInstructions(0,
        "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/chmate/ReadingPosition;->save(Ljava/lang/Object;)V")
    // The fragment can be resumed without recreating the response list.
    owner.methods.filter { it.name == "onResume" && it.parameterTypes.isEmpty() }.forEach { resume ->
        resume.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .asReversed().forEach { (index, _) -> resume.addInstructions(index,
                "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/chmate/ThreadDisplayInheritance;->resume(Ljava/lang/Object;)V\n" +
                "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/chmate/ThreadWatchNavigation;->onResume(Ljava/lang/Object;)V\n" +
                    "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/chmate/ReadingPosition;->onResume(Ljava/lang/Object;)V") }
    }
}
