package app.morphe.patches.chmate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HISTORY = "Lapp/morphe/extension/chmate/NativeUploadHistory;"

internal fun BytecodePatchContext.patchNativeUploadHistory(version: String) {
    if (version == "0.8.10.191 dev") {
        val fragment = mutableClassDefBy("Lo/onRewardedInterstitialAdHidden;")
        val create = fragment.methods.single { it.name == "Ww_" && it.parameterTypes.size == 2 }
        val returns = create.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        returns.reversed().forEach { (index, _) ->
            create.addInstruction(index, "invoke-static/range {p0 .. p1}, $HISTORY->addMenu(Ljava/lang/Object;Landroid/view/Menu;)V")
        }
        val select = fragment.methods.single { it.name == "VQ_" && it.parameterTypes == listOf("Landroid/view/MenuItem;") }
        check(select.implementation!!.registerCount >= 3)
        select.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p1}, $HISTORY->handle(Ljava/lang/Object;Landroid/view/MenuItem;)Z
            move-result v0
            if-eqz v0, :native
            return v0
        """.trimIndent(), ExternalLabel("native", select.implementation!!.instructions.first()))
        val longPress = mutableClassDefBy("Lo/onRewardedInterstitialAdHidden${'$'}4;")
            .methods.single { it.name == "onItemLongClick" }
        val menuInflate = longPress.implementation!!.instructions.withIndex().single {
            val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/view/MenuInflater;" && ref.name == "inflate"
        }
        check((menuInflate.value as FiveRegisterInstruction).registerE == 2)
        longPress.addInstruction(menuInflate.index + 1,
            "invoke-static/range {p1 .. p1}, $HISTORY->addImageMenu(Landroid/view/Menu;)V")
        val contextSelect = fragment.methods.single { it.name == "onContextItemSelected" }
        contextSelect.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p1}, $HISTORY->viewImage(Ljava/lang/Object;Landroid/view/MenuItem;)Z
            move-result v0
            if-eqz v0, :native_context
            return v0
        """.trimIndent(), ExternalLabel("native_context", contextSelect.implementation!!.instructions.first()))
        val adapter = mutableClassDefBy("Lo/onRewardedInterstitialAdClicked;")
        val bind = adapter.methods.single { it.name == "getView" }
        val binding = bind.implementation!!.instructions.withIndex().single {
            val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lo/k1c;" && ref.name == "b" && ref.parameterTypes == listOf("Lo/onRewardedInterstitialAdDisplayed;")
        }
        val bound = binding.value as FiveRegisterInstruction
        bind.addInstruction(binding.index + 1,
            "invoke-static {p0, v${bound.registerC}, v${bound.registerD}}, $HISTORY->bindLegacyRow(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V")
        val notify = adapter.methods.single { it.name == "notifyDataSetChanged" }
        val notifySuper = notify.implementation!!.instructions.withIndex().single {
            val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Landroid/widget/BaseAdapter;" && ref.name == "notifyDataSetChanged"
        }
        // Publish the sorted copy before notifying ListView's observers.
        val notifyReturns = notify.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        notifyReturns.reversed().forEach { (i, _) ->
            notify.addInstructionsWithLabels(i, """
                invoke-static/range {p0 .. p0}, $HISTORY->sortAdapter(Ljava/lang/Object;)V
                invoke-super {p0}, Landroid/widget/BaseAdapter;->notifyDataSetChanged()V
            """.trimIndent())
        }
        notify.removeInstruction(notifySuper.index)
    } else if (version == "0.8.10.226 dev" || version == "0.8.10.242 dev") {
        val v242 = version == "0.8.10.242 dev"
        val row = mutableClassDefBy(if (v242) "Lo/zzbkk;" else "Lo/RFEndCardBackUpLayout;").methods.single { it.name == "invoke" }
        val thumbnailOwner = if (v242) "Lo/getMethodInvocationMethodKeyDisallowlist;" else "Lo/cQ;"
        val modifier = if (v242) "Lo/jExternalSyntheticLambda0;" else "Lo/setAdVideoPlaybackListener;"
        val image = row.implementation!!.instructions.withIndex().single {
            val ref = (it.value as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == thumbnailOwner && ref.name == (if (v242) "a" else "c") &&
                    ref.parameterTypes.firstOrNull() == modifier
        }
        check((image.value as RegisterRangeInstruction).startRegister == 7)
        val thumbnailHook = if (v242) "composeThumbnail242" else "composeThumbnail226"
        // Reuse the expand icon's native gallery callback on the thumbnail itself.
        row.addInstructionsWithLabels(image.index, """
            invoke-static {v7, v3, v4, v5}, $HISTORY->$thumbnailHook(Ljava/lang/Object;Landroid/content/Context;Ljava/util/List;I)Ljava/lang/Object;
            move-result-object v7
            check-cast v7, $modifier
        """.trimIndent())
        val popup = mutableClassDefBy(if (v242) "Lo/zzble;" else "Lo/bindIconData;")
            .methods.single { it.name == "invoke" }
        val body = popup.implementation!!.instructions.toList()
        val rendererOwner = if (v242) "Lo/getWrapperDetectionLastPing;" else "Lo/convertBooleanToFlag;"
        val renderIndices = body.indices.filter {
            val ref = (body[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == rendererOwner && ref.name == "d" && ref.parameterTypes.size == 12
        }
        check(renderIndices.size == 3) { "$version native upload overflow changed" }
        // Both verified native lambdas retain model in v1 and composer in v15 here.
        popup.addInstruction(renderIndices.last() + 1,
            "invoke-static {v1, v15}, $HISTORY->composeMenu(Ljava/lang/Object;Ljava/lang/Object;)V")

        val titleOwner = mutableClassDefBy(if (v242) "Lo/zzbjz;" else "Lo/kUGNk;")
        val title = titleOwner.methods.single { it.name == (if (v242) "e" else "b") && it.parameterTypes.size == 2 }
        val titleBody = title.implementation!!.instructions.toList()
        val lookups = titleBody.indices.filter {
            val ref = (titleBody[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.returnType == "Ljava/lang/String;" && ref.parameterTypes.firstOrNull() == "I"
        }
        check(lookups.size == 1) { "$version native upload title changed" }
        val result = titleBody[lookups.single() + 1] as OneRegisterInstruction
        title.addInstruction(lookups.single() + 2,
            "invoke-static/range {v${result.registerA} .. v${result.registerA}}, $HISTORY->title(Ljava/lang/String;)Ljava/lang/String;")
        title.addInstruction(lookups.single() + 3, "move-result-object v${result.registerA}")

        val load = mutableClassDefBy(if (v242)
            "Ljp/syoboi/chmate2/feature/screen/uploadlist/UploadListViewModel\$read;"
            else "Lo/RFEndCardBackUpLayout2\$write;").methods.single { it.name == "invokeSuspend" }
        val loadBody = load.implementation!!.instructions.toList()
        val clone = loadBody.indices.single {
            val ref = (loadBody[it] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Ljava/util/ArrayList;" && ref.name == "<init>"
                && ref.parameterTypes == listOf("Ljava/util/Collection;")
        }
        val listRegister = when (val inst = loadBody[clone]) {
            is FiveRegisterInstruction -> inst.registerC
            is RegisterRangeInstruction -> inst.startRegister
            else -> error("Unexpected upload display copy")
        }
        load.addInstruction(clone + 1,
            "invoke-static/range {v$listRegister .. v$listRegister}, $HISTORY->sort(Ljava/util/List;)V")
    } else return
    println("Native upload history overflow/sort/bulk delete: $version")
}
