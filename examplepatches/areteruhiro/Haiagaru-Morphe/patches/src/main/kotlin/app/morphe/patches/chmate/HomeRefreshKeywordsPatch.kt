package app.morphe.patches.chmate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun BytecodePatchContext.patchHomeRefreshKeywords(version:String){
    if(version!="0.8.10.242 dev")return
    val choiceType="Ljp/syoboi/a2chMate/ui/home/HomeViewModel\$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ;"
    val choice=mutableClassDefBy(choiceType).methods.single { it.name=="invokeSuspend" }
    choice.addInstructions(0,"""
        iget v0, p0, $choiceType->${'$'}sortId:I
        iget v1, p0, $choiceType->${'$'}sortIndex:I
        invoke-static {v0, v1}, Lapp/morphe/extension/chmate/HomeTabSort;->modernChoice(II)V
    """.trimIndent())
    val method=mutableClassDefBy("Lo/ModuleInstallRequestBuilder;").methods.single {
        it.name=="d"&&it.parameterTypes==listOf("I","I","Lo/ApiApiOptionsHasAccountOptions;",
            "Lo/SI31;","Ljava/util/List;","Ljava/util/List;")&&it.returnType=="Lo/SafeParcelableClass;"
    }
    check(method.implementation!!.registerCount-method.parameterTypes.size-1>=3){"242 HOME sorter scratch registers changed"}
    method.addInstructions(0,"""
        move-object/from16 v0, p0
        move/from16 v1, p1
        move-object/from16 v2, p6
        invoke-static {v0, v1, v2}, Lapp/morphe/extension/chmate/HomeRefreshKeywords;->observe(Ljava/lang/Object;ILjava/util/List;)V
    """.trimIndent())
    // Preserve the native sort index for each HOME tab when another tab opens.
    // v0..v2 are locals at method entry; p0/p1/p2 are sorter, tab ID and index.
    method.addInstructions(0,"""
        move-object/from16 v0, p0
        move/from16 v1, p1
        move/from16 v2, p2
        invoke-static {v0, v1, v2}, Lapp/morphe/extension/chmate/HomeTabSort;->modern(Ljava/lang/Object;II)I
        move-result v0
        move/16 p2, v0
    """.trimIndent())
    // The settings flow carries the filtered keyword list, including null when
    // the user removes the last keyword. Record it even if sorting is skipped.
    val settings=mutableClassDefBy("Ljp/syoboi/a2chMate/ui/home/HomeViewModel\$5\$1;").methods.single {
        it.name=="emit"&&it.implementation!=null
    }
    val first=settings.implementation!!.instructions.first()
    check(first.opcode==Opcode.CHECK_CAST&&
        (first as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA==8)
    val ownerRead=settings.implementation!!.instructions[1] as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
    check(ownerRead?.opcode==Opcode.IGET_OBJECT&&ownerRead.registerA==9&&ownerRead.registerB==7)
    settings.addInstructions(2,"""
        invoke-static {v9}, Ljp/syoboi/a2chMate/ui/home/HomeViewModel;->f(Ljp/syoboi/a2chMate/ui/home/HomeViewModel;)Lo/ModuleInstallRequestBuilder;
        move-result-object v0
        iget v1, p1, Lo/setIntegerInternal;->c:I
        iget-object v2, p1, Lo/setIntegerInternal;->a:Ljava/util/List;
        invoke-static {v0, v1, v2}, Lapp/morphe/extension/chmate/HomeRefreshKeywords;->update(Ljava/lang/Object;ILjava/util/List;)V
    """.trimIndent())
    for(owner in listOf("Ljp/syoboi/a2chMate/ui/home/HomeViewModel\$1\$5;","Ljp/syoboi/a2chMate/ui/home/HomeViewModel\$4\$3;")){
        val emit=mutableClassDefBy(owner).methods.single{it.name=="emit"}
        val body=emit.implementation!!.instructions.toList()
        val calls=body.indices.filter{index->
            val ref=(body[index] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass==method.definingClass&&ref.name==method.name&&ref.parameterTypes==method.parameterTypes
        }
        check(calls.size==1){"242 HOME refresh call changed: $owner"}
        val index=calls.single();val call=body[index] as RegisterRangeInstruction
        check(call.registerCount==7&&call.startRegister==0)
        val last=call.startRegister+6;val constant=body[index-1]
        check(constant.opcode==Opcode.CONST_4&&(constant as NarrowLiteralInstruction).narrowLiteral==0&&
            (constant as OneRegisterInstruction).registerA==last){"242 HOME refresh null argument changed: $owner"}
        emit.replaceInstruction(index-1,"invoke-static {v0, v1}, Lapp/morphe/extension/chmate/HomeRefreshKeywords;->refresh(Ljava/lang/Object;I)Ljava/util/List;")
        emit.addInstructions(index,"move-result-object v$last")
    }
    println("242 HOME refresh: retain keywords per sort mode and record settings changes")
}
