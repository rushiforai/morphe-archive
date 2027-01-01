package app.morphe.patches.chmate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val POSTER_HIGHLIGHT = "Lapp/morphe/extension/chmate/PosterHighlight;"

/** Wrap the exact response renderer, retaining its parameter/return types and native spans. */
internal fun BytecodePatchContext.patchPosterHighlight(version: String) {
    if(version=="0.8.10.226 dev"||version=="0.8.10.242 dev"){
        val menuOwner=mutableClassDefBy(if(version=="0.8.10.226 dev")"Lo/getImgAcceptedHeight;" else "Ljp/syoboi/a2chMate/ui/reslist/ResListFragmentViewModel;")
        val menu=menuOwner.methods.single{
            it.name==(if(version=="0.8.10.226 dev")"b" else "d")&&it.returnType=="V"&&
                it.parameterTypes.size==4&&it.parameterTypes[2]=="Ljp/syoboi/a2chMate/client/BoardID;"&&it.parameterTypes[3]=="Ljava/lang/String;"
        }
        check(menu.accessFlags and 8!=0){"ID menu must be static"}
        val delegate=MutableMethod(ImmutableMethod(menuOwner.type,"haiagaruNativeIdMenu",menu.parameters,menu.returnType,
            menu.accessFlags,menu.annotations,menu.hiddenApiRestrictions,menu.implementation))
        val wrapper=MutableMethod(ImmutableMethod(menuOwner.type,menu.name,menu.parameters,menu.returnType,
            menu.accessFlags,menu.annotations,menu.hiddenApiRestrictions,ImmutableMethodImplementation(4,emptyList(),emptyList(),emptyList())))
        wrapper.addInstructions(0,"""
            invoke-static/range {p0 .. p3}, $delegate
            invoke-static/range {p1 .. p3}, Lapp/morphe/extension/chmate/RedIdAutoNg;->appendIdSheet(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
            return-void
        """.trimIndent())
        menuOwner.methods.remove(menu);menuOwner.methods.add(delegate);menuOwner.methods.add(wrapper)
    }
    val (owner, name, model) = when(version) {
        "0.8.10.191 dev" -> Triple("Lo/m9ExternalSyntheticLambda1;", "SC_", "Lo/processAdDisplayErrorPostbackForUserError;")
        "0.8.10.226 dev" -> Triple("Lo/listener;", "c", "Lo/BouncyCastleSocketAdapterCompanion;")
        "0.8.10.242 dev" -> Triple("Lo/WorkSourceUtil;", "d", "Lo/KeJ11;")
        else -> return
    }
    val klass = mutableClassDefBy(owner)
    val original = klass.methods.single {
        it.name == name && it.returnType == "Landroid/text/Spanned;" && it.parameterTypes.getOrNull(2) == model
            && it.accessFlags and 8 == 0
    }
    val words = 1 + original.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val renamed = MutableMethod(ImmutableMethod(owner, "haiagaruRenderPoster", original.parameters,
        original.returnType, original.accessFlags, original.annotations, original.hiddenApiRestrictions, original.implementation))
    val wrapper = MutableMethod(ImmutableMethod(owner, name, original.parameters, original.returnType,
        original.accessFlags, original.annotations, original.hiddenApiRestrictions,
        ImmutableMethodImplementation(words + 3, emptyList(), emptyList(), emptyList())))
    val invoke = if(original.accessFlags and 2 != 0) "invoke-direct/range" else "invoke-virtual/range"
    val ownMark = if(version=="0.8.10.242 dev") """
        move/from16 v1, p12
        invoke-static {v0, v1}, Lapp/morphe/extension/chmate/MaterialYouAppearance;->markNativeOwn(Landroid/text/Spanned;I)Landroid/text/Spanned;
        move-result-object v0
    """.trimIndent() else ""
    wrapper.addInstructions(0, """
        $invoke {p0 .. p${words - 1}}, $renamed
        move-result-object v0
        move-object/from16 v1, p0
        move-object/from16 v2, p3
        invoke-static {v0, v1, v2}, $POSTER_HIGHLIGHT->decorate(Landroid/text/Spanned;Ljava/lang/Object;Ljava/lang/Object;)Landroid/text/Spanned;
        move-result-object v0
        $ownMark
        return-object v0
    """.trimIndent())
    klass.methods.remove(original)
    klass.methods.add(renamed)
    klass.methods.add(wrapper)

    if(version == "0.8.10.191 dev" || version == "0.8.10.242 dev") {
        val popupOwner=if(version=="0.8.10.191 dev")"Lo/qrExternalSyntheticLambda4;" else "Lo/zzbhn;"
        val popupView=if(version=="0.8.10.191 dev")"Lo/rb;" else "Lo/zzbhh;"
        val popup=mutableClassDefBy(popupOwner).methods.single {
            it.name=="e" && it.parameterTypes.map(CharSequence::toString)==listOf(popupView,"Z")
        }
        val instructions=popup.implementation!!.instructions.toList()
        val width=instructions.withIndex().single { (_,instruction) ->
            instruction.opcode==Opcode.MUL_INT_LIT8 && (instruction as NarrowLiteralInstruction).narrowLiteral==80
        }
        // The stock view measures only the content. Give short popup lists
        // some extra room before stock positioning and layout parameters run.
        val measure=instructions.withIndex().single { (_, instruction) ->
            (instruction as? ReferenceInstruction)?.reference.toString() == "Landroid/view/View;->measure(II)V"
        }
        val popupRegister=(measure.value as FiveRegisterInstruction).registerC
        val rectHeight=instructions.withIndex().last { (index, instruction) ->
            index < measure.index &&
                (instruction as? ReferenceInstruction)?.reference.toString() == "Landroid/graphics/Rect;->height()I"
        }.value as FiveRegisterInstruction
        val measuredHeight=instructions.withIndex().first { (index, instruction) ->
            index > measure.index &&
                (instruction as? ReferenceInstruction)?.reference.toString() == "Landroid/view/View;->getMeasuredHeight()I"
        }
        val heightRegister=(instructions[measuredHeight.index+1] as OneRegisterInstruction).registerA
        popup.addInstructions(measuredHeight.index+2, """
            invoke-static {v${popupRegister}, v${heightRegister}, v${rectHeight.registerC}}, Lapp/morphe/extension/chmate/MaterialYouAppearance;->responsePopupHeight(Landroid/view/View;ILandroid/graphics/Rect;)I
            move-result v${heightRegister}
        """.trimIndent())

        val registers=width.value as TwoRegisterInstruction
        check(instructions[width.index+1].opcode==Opcode.DIV_INT_LIT8 &&
            (instructions[width.index+1] as NarrowLiteralInstruction).narrowLiteral==100)
        popup.removeInstruction(width.index+1)
        popup.replaceInstruction(width.index,"invoke-static {v${registers.registerB}}, Lapp/morphe/extension/chmate/MaterialYouAppearance;->responsePopupWidth(I)I")
        popup.addInstructions(width.index+1,"move-result v${registers.registerA}")

        // ChMate compares the tap's absolute layout X coordinate against the
        // line's width. Right-aligned and indented text can start after that
        // coordinate. Use the laid-out edges for native span hit testing.
        val touchOwner = if (version == "0.8.10.191 dev") "Lo/ocd\$IconCompatParcelizer;"
            else "Lo/singleRefIterator\$IconCompatParcelizer\$write;"
        val touch = mutableClassDefBy(touchOwner).methods.single { method ->
            method.implementation?.instructions?.any {
                (it as? ReferenceInstruction)?.reference.toString() == "Landroid/text/Layout;->getOffsetForHorizontal(IF)I"
            } == true
        }
        val hit = touch.implementation!!.instructions.toList()
        val left = hit.withIndex().single { (_, instruction) ->
            (instruction as? ReferenceInstruction)?.reference.toString() == "Landroid/text/Layout;->getParagraphLeft(I)I"
        }
        val right = hit.withIndex().single { (_, instruction) ->
            (instruction as? ReferenceInstruction)?.reference.toString() == "Landroid/text/Layout;->getLineMax(I)F"
        }
        val leftCall = left.value as FiveRegisterInstruction
        touch.replaceInstruction(left.index,
            "invoke-static {v${leftCall.registerC}, v${leftCall.registerD}}, Lapp/morphe/extension/chmate/MaterialYouAppearance;->responseLinkLeft(Landroid/text/Layout;I)I")
        val rightCall = right.value as FiveRegisterInstruction
        touch.replaceInstruction(right.index,
            "invoke-virtual {v${rightCall.registerC}, v${rightCall.registerD}}, Landroid/text/Layout;->getLineRight(I)F")
    }

    if(version == "0.8.10.242 dev") {
        val compactBinder = mutableClassDefBy("Lo/zzacr;").methods.single {
            it.name == "e" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Lo/zzaV\$_init_lambda1;", "Lo/zzadi\$_init_lambda2;")
        }
        val compactInstructions = compactBinder.implementation!!.instructions.toList()
        val colorCall = compactInstructions.withIndex().single { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Lo/zzbhe;" && reference.name == "setObiColor"
        }
        val row = (colorCall.value as FiveRegisterInstruction).registerC
        val ownFlag = compactInstructions.withIndex().last { (index, instruction) ->
            index < colorCall.index && instruction.opcode == Opcode.AND_INT_LIT8 &&
                (instruction as NarrowLiteralInstruction).narrowLiteral == 1
        }
        val flags = (ownFlag.value as TwoRegisterInstruction).registerB
        compactBinder.addInstructions(ownFlag.index,
            "invoke-static {v$row, v$flags}, Lapp/morphe/extension/chmate/MaterialYouAppearance;->compactFlags(Landroid/view/View;I)V")

        val dialog = mutableClassDefBy("Ljp/syoboi/a2chMate/fragment/ResMenuDialogFragment;")
        val builder = dialog.methods.single {
            it.name == "g" && it.parameterTypes.isEmpty() && it.returnType == "Lo/TTPlayableLandingPageActivity10;"
        }
        val menuInstructions = builder.implementation!!.instructions.toList()
        val malformedTitleCalls = menuInstructions.withIndex().filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                reference?.definingClass == "Lo/TTPlayableLandingPageActivity10;" &&
                reference.name == "add" && reference.parameterTypes == listOf("I", "I", "I", "I")
        }
        check(malformedTitleCalls.size == 1) { "242 response menu native add binding changed" }
        val menuAdd = malformedTitleCalls.single()
        val addRegisters = menuAdd.value as FiveRegisterInstruction
        check(addRegisters.registerCount == 5) {
            "242 response menu add argument count changed: ${addRegisters.registerCount}"
        }
        val skipTarget = menuInstructions.withIndex().firstOrNull { (index, instruction) ->
            index > menuAdd.index && instruction.opcode == Opcode.GOTO
        }?.value ?: error("242 response menu loop continuation changed")
        // Native menu entries sometimes carry neither a title resource nor a fallback
        // title. Context.getString(0) throws; omit only that malformed entry.
        builder.addInstructionsWithLabels(
            menuAdd.index,
            "if-eqz v${addRegisters.registerG}, :haiagaru_skip_empty_native_menu_title",
            ExternalLabel("haiagaru_skip_empty_native_menu_title", skipTarget)
        )
        val delegate = MutableMethod(ImmutableMethod(dialog.type, "haiagaruPosterMenu", builder.parameters,
            builder.returnType, builder.accessFlags, builder.annotations, builder.hiddenApiRestrictions, builder.implementation))
        val entry = MutableMethod(ImmutableMethod(dialog.type, builder.name, builder.parameters, builder.returnType,
            builder.accessFlags, builder.annotations, builder.hiddenApiRestrictions,
            ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList())))
        val call = if(builder.accessFlags and 2 != 0) "invoke-direct" else "invoke-virtual"
        entry.addInstructions(0, """
            $call {p0}, $delegate
            move-result-object v0
            invoke-static {p0, v0}, Lapp/morphe/extension/chmate/ResponseArchive;->appendDialog242(Ljava/lang/Object;Ljava/lang/Object;)V
            invoke-static {v0}, Lapp/morphe/extension/chmate/ResponseMenuSettings;->finishResponseMenu(Ljava/lang/Object;)V
            return-object v0
        """.trimIndent())
        dialog.methods.remove(builder)
        dialog.methods.add(delegate)
        dialog.methods.add(entry)
    }
    println("Poster highlight: $version exact response renderer and menu bindings")
}
