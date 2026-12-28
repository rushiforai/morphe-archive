package app.morphe.patches.chmate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val HISTORY = "Lapp/morphe/extension/chmate/BrowsingHistory;"
private const val POST_DELETE = "Lapp/morphe/extension/chmate/PostedHistoryDeletion;"

internal fun BytecodePatchContext.patchGroupedBrowsingHistory(version: String) {
    // Decorate only the stock history popup before its content is measured.
    val popupOwner=when(version){
        "0.8.10.191 dev"->"Lo/r8lambdaXGaXuWPLiVQXXQ4i5OruQyr7jtc;"
        "0.8.10.226 dev"->"Lo/TTWebsiteActivity;"
        "0.8.10.242 dev"->"Lo/mapOfKeyValueArrays\$read;"
        else->return
    }
    val popup=mutableClassDefBy(popupOwner).methods.single { method ->
        method.implementation?.instructions?.any { instruction ->
            val ref=(instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass=="Landroid/widget/PopupWindow;"&&ref.name=="showAsDropDown"
        }==true
    }
    val content=popup.implementation!!.instructions.withIndex().last { (_,instruction) ->
        val ref=(instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        ref?.definingClass=="Landroid/widget/PopupWindow;"&&ref.name=="getContentView"
    }
    val popupRegister=(content.value as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
    popup.addInstructions(content.index,"invoke-static {v$popupRegister}, Lapp/morphe/extension/chmate/RefreshTargetHistory;->attach(Landroid/widget/PopupWindow;)V")
    patchPostedHistoryDeletion(version)

    if (version == "0.8.10.242 dev") {
        // Home AdapterData, not initRenderFinish's recent-thread popup.
        val ctor = mutableClassDefBy("Lo/SafeParcelableClass;").methods.single {
            it.name == "<init>" && it.parameterTypes == listOf("Ljava/util/List;", "I", "Z",
                "Lo/ApiApiOptionsHasAccountOptions;", "I", "I")
        }
        check(ctor.implementation!!.registerCount <= 16)
        // p2 is the layout type. p5, stored as AdapterData.b, is the HOME sort ID:
        // 100 = browsing history on 191/226; 103 = history on 242; 101 = unread, 104 = posted.
        ctor.addInstructions(0, """
            invoke-static {p1, p5}, $HISTORY->transform(Ljava/util/List;I)Ljava/util/List;
            move-result-object p1
        """.trimIndent())

        patchBoardTitleFromSubject()

        // HOME submits to the differ directly, bypassing ListAdapter's public bridge.
        val differ = mutableClassDefBy("Lo/isMultiplexedokhttp;")
        val submit = differ.methods.single {
            it.name == "d" && it.parameterTypes == listOf("Ljava/util/List;", "Ljava/lang/Runnable;")
                && it.returnType == "V"
        }
        submit.addInstructions(0, """
            invoke-static/range {p0 .. p1}, $HISTORY->modernSubmitted(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
            move-result-object p1
        """.trimIndent())
    } else {
        val (owner, name) = when(version) {
            "0.8.10.191 dev" -> "Lo/r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk;" to "a"
            "0.8.10.226 dev" -> "Ljp/syoboi/a2chMate/fragment/HomeFragment;" to "b"
            else -> return
        }
        val klass = mutableClassDefBy(owner)
        // The legacy tab click increments the shared index itself before
        // calling the sort method. Suppress only the unread tab's cycle; other
        // native callers can still request an explicit sort change.
        val click=klass.methods.single {
            it.name=="a" && it.parameterTypes==listOf("I") && it.returnType=="V"
        }
        val clickCode=click.implementation!!.instructions.toList()
        val increment=clickCode.withIndex().single { it.value.opcode==Opcode.ADD_INT_2ADDR }
        val add=increment.value as TwoRegisterInstruction
        val sortCall=clickCode.withIndex().single { (_,instruction) ->
            val ref=(instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass==owner && ref.name==name && ref.parameterTypes==listOf("I","Z")
        }
        val sortRegisters=sortCall.value as FiveRegisterInstruction
        val flag=sortRegisters.registerE
        val mode=sortRegisters.registerD
        check(flag<16 && mode<16 && add.registerA<16 && add.registerB<16)
        click.addInstructions(sortCall.index,"""
            invoke-static {v$mode, v$flag}, Lapp/morphe/extension/chmate/HomeTabSort;->legacyTabToggle(IZ)Z
            move-result v$flag
        """.trimIndent())
        click.replaceInstruction(increment.index,
            "invoke-static {p0, v${add.registerA}, v${add.registerB}}, Lapp/morphe/extension/chmate/HomeTabSort;->legacyTabIncrement(Ljava/lang/Object;II)I")
        click.addInstructions(increment.index+1,"move-result v${add.registerA}")
        click.addInstructions(0,"invoke-static {p0, p1}, Lapp/morphe/extension/chmate/HomeTabSort;->legacyTabClick(Ljava/lang/Object;I)V")
        val original = klass.methods.single {
            it.name == name && it.parameterTypes == listOf("I", "Z") && it.returnType == "V"
        }
        check(original.accessFlags and 8 == 0)
        val renamed = MutableMethod(ImmutableMethod(owner, "haiagaruNativeHistorySort", original.parameters,
            original.returnType, original.accessFlags, original.annotations, original.hiddenApiRestrictions, original.implementation))
        val wrapper = MutableMethod(ImmutableMethod(owner, name, original.parameters, original.returnType,
            original.accessFlags, original.annotations, original.hiddenApiRestrictions,
            ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList())))
        val invoke = if(original.accessFlags and 2 != 0) "invoke-direct/range" else "invoke-virtual/range"
        wrapper.addInstructions(0, """
            invoke-static {p0, p1, p2}, Lapp/morphe/extension/chmate/HomeTabSort;->legacyEnter(Ljava/lang/Object;IZ)Z
            move-result p2
            invoke-static/range {p0 .. p1}, $HISTORY->prepareLegacy(Ljava/lang/Object;I)V
            $invoke {p0 .. p2}, $renamed
            invoke-static/range {p0 .. p1}, Lapp/morphe/extension/chmate/HomeTabSort;->legacyExit(Ljava/lang/Object;I)V
            invoke-static/range {p0 .. p1}, $HISTORY->applyLegacy(Ljava/lang/Object;I)V
            return-void
        """.trimIndent())
        klass.methods.remove(original)
        klass.methods.add(renamed)
        klass.methods.add(wrapper)
        val adapter = if(version == "0.8.10.191 dev") "Lo/r8lambdaXZREaGE4vvLAA2ZOtsKBd3knAPA;" else "Lo/bea1;"
        val adapterClass = mutableClassDefBy(adapter)
        for (notify in listOf("notifyDataSetChanged", "notifyDataSetInvalidated")) {
            check(adapterClass.methods.none { it.name == notify && it.parameterTypes.isEmpty() })
            val hook = MutableMethod(ImmutableMethod(adapter, notify, emptyList(), "V", 1,
                emptySet(), emptySet(), ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList())))
            hook.addInstructions(0, """
                invoke-static {p0}, $HISTORY->beforeLegacyNotify(Ljava/lang/Object;)V
                invoke-super {p0}, Landroid/widget/BaseAdapter;->$notify()V
                return-void
            """.trimIndent())
            adapterClass.methods.add(hook)
        }
        if(version=="0.8.10.191 dev"){
            // ChMate's swipe callback removes the row from its display wrapper.
            // Keep Haiagaru's retained pre-sort source copy in sync afterwards,
            // or the next notifyDataSetChanged can restore the deleted row.
            val removal=klass.methods.single {
                it.name=="a"&&it.parameterTypes==listOf("I","J")&&it.returnType=="Z"
            }
            val delegateName="haiagaruNativeHistoryDelete"
            val delegate=MutableMethod(ImmutableMethod(owner,delegateName,removal.parameters,
                removal.returnType,removal.accessFlags,removal.annotations,removal.hiddenApiRestrictions,removal.implementation))
            val wrapper=MutableMethod(ImmutableMethod(owner,"a",removal.parameters,removal.returnType,
                removal.accessFlags,removal.annotations,removal.hiddenApiRestrictions,
                ImmutableMethodImplementation(5,emptyList(),emptyList(),emptyList())))
            val call=if(removal.accessFlags and 2!=0)"invoke-direct/range" else "invoke-virtual/range"
            wrapper.addInstructions(0,"""
                invoke-static {p0, p1, p2, p3}, $HISTORY->nativeHistoryDeleteStart(Ljava/lang/Object;IJ)V
                $call {p0 .. p3}, $owner->$delegateName(IJ)Z
                move-result v0
                invoke-static {p0, p1, p2, p3, v0}, $HISTORY->nativeHistoryDeleteResult(Ljava/lang/Object;IJZ)V
                return v0
            """.trimIndent())
            klass.methods.remove(removal)
            klass.methods.add(delegate)
            klass.methods.add(wrapper)
        }
    }
    println("Board-grouped normal browsing history: $version (refresh target popup entry added)")
    if(version=="0.8.10.191 dev"){
        // Patrol completion is not a request to jump to the start of HOME.
        // Keep native sorting, button state, refresh dispatch and explicit n_ actions.
        val owner="Lo/r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk;"
        val completion=mutableClassDefBy(owner).methods.single{it.name=="e"&&it.parameterTypes==listOf("Lo/me;")&&it.returnType=="V"}
        val code=completion.implementation!!.instructions.toList()
        check(completion.implementation!!.registerCount==7&&code.size==38)
        val top=code.withIndex().single{(_,instruction)->
            val ref=(instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass==owner&&ref.name=="n_"&&ref.parameterTypes.isEmpty()&&ref.returnType=="V"
        }
        check(top.index==36&&top.value.opcode==com.android.tools.smali.dexlib2.Opcode.INVOKE_VIRTUAL)
        val call=top.value as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
        check(call.registerCount==1&&call.registerC==5)
        completion.replaceInstruction(top.index,"nop")
    }
}

private fun BytecodePatchContext.patchPostedHistoryDeletion(version: String) {
    if (version != "0.8.10.242 dev") {
        val old = version == "0.8.10.191 dev"
        val home = if (old) "Lo/r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk;"
            else "Ljp/syoboi/a2chMate/fragment/HomeFragment;"
        val callback = mutableClassDefBy(home).methods.single {
            it.name == (if (old) "e" else "d") && it.parameterTypes == listOf("I", "Ljava/lang/Object;")
        }
        val board = if (old) "Ljp/syoboi/a2chMate/client/BBSUrlInfo\$BoardID;"
            else "Ljp/syoboi/a2chMate/client/BoardID;"
        val table = if (old) "Lo/r8lambdaEBvvDaQDWIaS7WUoordU_4sxR3Y;->e" else "Lo/TrustRootIndex;->b"
        val delete = "$table(${board}J)V"
        guardPostedDeletion(callback, delete, if (old) 1 else 12, if (old) 9 else 5)
        patchLegacyPostedThreadDialog(home, old, delete)
        return
    }

    // Only the HOME launch carries its source. Save it in the dialog arguments
    // so changing tabs or Android recreating the dialog cannot change its scope.
    val home = "Ljp/syoboi/a2chMate/ui/home/HomeFragment;"
    val helper = mutableClassDefBy("Lo/zzbbs;")
    val show = helper.methods.single {
        it.name == "e" && it.parameterTypes.size == 6 && it.parameterTypes.first() == "Landroidx/fragment/app/FragmentManager;"
    }
    val launch = mutableClassDefBy(home).methods.single {
        it.parameterTypes == listOf(home, "I", "Lo/getAvailabilityStatus;") &&
            it.implementation?.instructions?.any { ins ->
                (ins as? ReferenceInstruction)?.reference.toString() == show.toString()
            } == true
    }
    val original = show.implementation!!
    check(original.registerCount == 15 && launch.implementation!!.registerCount == 12) { "HOME thread property launch registers changed" }
    val fromHome = MutableMethod(ImmutableMethod(helper.type, "haiagaruShowHomeThreadProperty",
        show.parameters + ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null),
        show.returnType, show.accessFlags, show.annotations, show.hiddenApiRestrictions,
        ImmutableMethodImplementation(16, original.instructions, original.tryBlocks, original.debugItems)))
    val bundleWrite = fromHome.implementation!!.instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference.toString() ==
            "Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V"
    }
    check(bundleWrite >= 0)
    fromHome.addInstructions(bundleWrite + 1,
        "invoke-static {v1, p6}, $POST_DELETE->markDialog(Landroid/os/Bundle;Ljava/lang/Object;)V")
    helper.methods.add(fromHome)
    val code = launch.implementation!!.instructions.toList()
    val showIndex = code.indices.single { (code[it] as? ReferenceInstruction)?.reference.toString() == show.toString() }
    val activityIndex = showIndex - 3
    check((code[activityIndex] as ReferenceInstruction).reference.toString() ==
        "Landroidx/fragment/app/Fragment;->getActivity()Landroidx/fragment/app/FragmentActivity;")
    launch.replaceInstruction(showIndex, "invoke-static/range {v3 .. v9}, $fromHome")
    launch.addInstructions(showIndex, "move-object v9, v0")
    launch.addInstructions(activityIndex, "move-object v0, v9")

    val modelType = "Ljp/syoboi/a2chMate/ui/threadproperty/ThreadPropertyDialogViewModel;"
    val model = mutableClassDefBy(modelType)
    val init = model.methods.single { it.name == "<init>" && it.parameterTypes.contains("Lo/isUserConsentSet;") }
    val base = init.implementation!!.instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference.toString() == "Lo/getAdPlacer;-><init>(Landroid/app/Application;)V"
    }
    check(base >= 0 && init.implementation!!.registerCount == 24)
    init.addInstructions(base + 1, "invoke-static {v0, v1}, $POST_DELETE->bindDialog(Ljava/lang/Object;Ljava/lang/Object;)V")
    val delete = "Lo/initView;->a(Ljp/syoboi/a2chMate/client/BoardID;J)V"
    val confirmed = mutableClassDefBy("Lo/zzbah;").methods.single {
        it.name == "invoke" && it.implementation!!.instructions.any { ins ->
            (ins as? ReferenceInstruction)?.reference.toString() == delete
        }
    }
    guardPostedDeletion(confirmed, delete, 0, 0)
    val batch = model.methods.single { it.name == "b" && it.parameterTypes.isEmpty() && it.returnType == "I" }
    guardPostedDeletion(batch, delete, 7, 3)

    // Keep ChMate's bound row ID and native query invalidation, with a distinct
    // statement ID because the driver caches SQL by this ID.
    val queries = mutableClassDefBy("Lo/initRenderFinish;")
    val remove = queries.methods.single {
        it.name == "b" && it.parameterTypes == listOf("J") && it.returnType == "Lo/encodeStringdefault;"
    }
    val clear = MutableMethod(ImmutableMethod(queries.type, "haiagaruClearPostedTimestamp", remove.parameters,
        remove.returnType, remove.accessFlags, remove.annotations, remove.hiddenApiRestrictions, remove.implementation))
    val sql = clear.implementation!!.instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith("DELETE FROM bookmarks") == true
    }
    check(sql >= 0 && clear.implementation!!.registerCount == 7)
    clear.replaceInstruction(sql, "const-string v5, \"UPDATE bookmarks SET posted=0 WHERE _id=? AND posted>0\"")
    clear.replaceInstruction(1, "const v1, 0x48475044")
    queries.methods.add(clear)
}

private fun BytecodePatchContext.patchLegacyPostedThreadDialog(home: String, old: Boolean, delete: String) {
    val dialogOwner = if (old) "Lo/q1aExternalSyntheticLambda2;" else "Lo/getDislikeManager\$RemoteActionCompatParcelizer;"
    val factory = mutableClassDefBy(dialogOwner).methods.single {
        it.name == (if (old) "c" else "b") && it.parameterTypes ==
            listOf("Landroidx/fragment/app/FragmentManager;", "Ljp/syoboi/a2chMate/client/BBSUrlInfo;",
                "Ljava/lang/String;", "J")
    }
    val launch = mutableClassDefBy(home).methods.single { method ->
        method.parameterTypes == listOf(home, "I") && method.implementation?.instructions?.any {
            (it as? ReferenceInstruction)?.reference.toString() == factory.toString()
        } == true
    }
    val code = launch.implementation!!.instructions.toList()
    val show = code.indices.single { (code[it] as? ReferenceInstruction)?.reference.toString() == factory.toString() }
    val parent = (0 until show).last {
        (code[it] as? ReferenceInstruction)?.reference.toString() ==
            "Landroidx/fragment/app/Fragment;->getParentFragmentManager()Landroidx/fragment/app/FragmentManager;"
    }
    val manager = code[parent] as FiveRegisterInstruction
    val info = code[show] as FiveRegisterInstruction
    launch.addInstructions(parent,
        "invoke-static {v${manager.registerC}, v${info.registerD}}, $POST_DELETE->captureLegacyOrigin(Ljava/lang/Object;Ljava/lang/Object;)V")
    val arguments = factory.implementation!!.instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference.toString() ==
            "Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V"
    }
    check(arguments >= 0 && factory.implementation!!.registerCount == 7)
    factory.addInstructions(arguments + 1,
        "invoke-static {v0, p1}, $POST_DELETE->markLegacyDialog(Landroid/os/Bundle;Ljava/lang/Object;)V")
    if (old) {
        val button = mutableClassDefBy("Lo/q2;").methods.single {
            it.name == "c" && it.parameterTypes == listOf("Ljava/lang/Object;")
        }
        val showConfirmation = button.implementation!!.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() ==
                "Lo/isNot;->show(Landroidx/fragment/app/FragmentManager;Ljava/lang/String;)V"
        }
        // Use the properties fragment before v0 is replaced with its FragmentManager.
        check(showConfirmation >= 3 && button.implementation!!.registerCount == 7)
        val managerLookup = button.implementation!!.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() ==
                "Landroidx/fragment/app/Fragment;->getChildFragmentManager()Landroidx/fragment/app/FragmentManager;"
        }
        check(managerLookup >= 0)
        button.addInstructions(managerLookup,
            "invoke-static {v6, v0}, $POST_DELETE->inheritLegacyDialog(Ljava/lang/Object;Ljava/lang/Object;)V")
        val confirm = mutableClassDefBy("Lo/r8lambdaBzit5t9eqfA6lP9x96YlsSo49TU;").methods.single {
            it.name == "a" && it.parameterTypes == listOf("I")
        }
        // v5 is the clicked button ID and is still needed by the dialog superclass.
        // This callback returns through that superclass, so put the guard into a helper
        // with its own locals while keeping the exact native deletion and close logic.
        val codeConfirm = confirm.implementation!!.instructions.toList()
        val index = codeConfirm.indices.single { (codeConfirm[it] as? ReferenceInstruction)?.reference.toString() == delete }
        val table = delete.substringBefore("->")
        val board = "Ljp/syoboi/a2chMate/client/BBSUrlInfo\$BoardID;"
        val relay = MutableMethod(ImmutableMethod(confirm.definingClass, "haiagaruConfirmHistoryDelete",
            listOf(table, board, "J").map { ImmutableMethodParameter(it, emptySet(), null) },
            "V", 2, emptySet(), emptySet(), ImmutableMethodImplementation(6, emptyList(), emptyList(), emptyList())))
        relay.addInstructionsWithLabels(0, """
            invoke-static {p0, p1, p2, p3, p4}, $POST_DELETE->remove(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;J)Z
            move-result v0
            if-nez v0, :done
            invoke-virtual {p1, p2, p3, p4}, $delete
            :done
            return-void
        """.trimIndent())
        mutableClassDefBy(confirm.definingClass).methods.add(relay)
        confirm.replaceInstruction(index, "invoke-direct {v4, v0, v1, v2, v3}, $relay")
    } else {
        val model = mutableClassDefBy("Lo/TTInterstitialActivity;")
        val init = model.methods.single { it.name == "<init>" && it.parameterTypes.contains("Lo/rExternalSyntheticLambda2;") }
        val base = init.implementation!!.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() == "Lo/access2800;-><init>(Landroid/app/Application;)V"
        }
        check(base >= 0 && init.implementation!!.registerCount == 20)
        init.addInstructions(base + 1, "invoke-static {v0, v2}, $POST_DELETE->bindLegacyDialog(Ljava/lang/Object;Ljava/lang/Object;)V")
        val confirm = mutableClassDefBy("Lo/TTFullScreenVideoActivity3;").methods.single {
            it.name == "invoke" && it.implementation!!.instructions.any { ins ->
                (ins as? ReferenceInstruction)?.reference.toString() == delete
            }
        }
        guardPostedDeletion(confirm, delete, 0, 0)
    }
}

private fun guardPostedDeletion(method: MutableMethod, target: String, source: Int, result: Int) {
    val code = method.implementation!!.instructions.toList()
    val index = code.indices.single {
        ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == target
    }
    val call = code[index] as FiveRegisterInstruction
    check(call.registerCount == 4 && result !in listOf(call.registerC, call.registerD, call.registerE, call.registerF))
    method.addInstructionsWithLabels(index, """
        invoke-static {v$source, v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}}, $POST_DELETE->remove(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;J)Z
        move-result v$result
        if-nez v$result, :posted_only
    """.trimIndent(), ExternalLabel("posted_only", code[index + 1]))
}
