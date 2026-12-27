package app.morphe.patches.chmate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal fun BytecodePatchContext.patchThreadArchiveOrder(version: String) {
    val extension="Lapp/morphe/extension/chmate/ThreadArchiveOrder;"
    val type=when(version){
        "0.8.10.191 dev"->"Lo/r8lambdaYrwts3V6791pyBc7u3YcjNqd0NI;"
        "0.8.10.226 dev"->"Lo/AndroidLogHandler;"
        "0.8.10.242 dev"->"Lo/setAdCreativeClickListener;"
        else->return
    }
    val owner=mutableClassDefBy(type)
    val ctor=owner.methods.single{it.name=="<init>" && it.parameterTypes==listOf("Landroid/content/Context;","Ljava/io/File;")}
    ctor.implementation!!.instructions.withIndex().filter{it.value.opcode==Opcode.RETURN_VOID}.map{it.index}.asReversed().forEach{
        ctor.addInstruction(it,"invoke-static/range {p0 .. p0}, $extension->sort(Ljava/lang/Object;)V")
    }
    if(version!="0.8.10.226 dev"){
        val comparator=if(version=="0.8.10.191 dev")mutableClassDefBy("Lo/m6d\$2;") else owner
        val compare=if(version=="0.8.10.191 dev")comparator.methods.single{it.name=="compare"}
            else owner.methods.single{it.name=="b" && it.returnType=="I" && it.parameterTypes.size==2}
        val native=MutableMethod(ImmutableMethod(comparator.type,"haiagaruNativeArchiveCompare",compare.parameters,compare.returnType,
            compare.accessFlags,compare.annotations,compare.hiddenApiRestrictions,compare.implementation))
        val wrapper=MutableMethod(ImmutableMethod(comparator.type,compare.name,compare.parameters,compare.returnType,
            compare.accessFlags,compare.annotations,compare.hiddenApiRestrictions,
            ImmutableMethodImplementation(if(version=="0.8.10.191 dev")4 else 3,emptyList(),emptyList(),emptyList())))
        val params=if(version=="0.8.10.191 dev")"p1, p2" else "p0, p1"
        val originalCall=if(version=="0.8.10.191 dev")"invoke-virtual {p0, p1, p2}, $native" else "invoke-static {p0, p1}, $native"
        wrapper.addInstructions(0,"""
            invoke-static {}, $extension->enabled()Z
            move-result v0
            if-eqz v0, :native_order
            invoke-static {$params}, $extension->compare(Ljava/lang/Object;Ljava/lang/Object;)I
            move-result v0
            return v0
            :native_order
            $originalCall
            move-result v0
            return v0
        """.trimIndent())
        comparator.methods.remove(compare);comparator.methods.add(native);comparator.methods.add(wrapper)
    }
    if(version!="0.8.10.191 dev") {
        val search=mutableClassDefBy(if(version=="0.8.10.226 dev")"Lo/getDynamicShowType\$IconCompatParcelizer;" else "Ljp/syoboi/a2chMate/feature/archive/ArchiveListViewModel\$read;")
            .methods.single { it.name=="invokeSuspend" }
        val ins=search.implementation!!.instructions.toList()
        val start=ins.indexOfFirst { ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference)?.let { ref -> ref.definingClass==(if(version=="0.8.10.226 dev")"Lo/cBI;" else "Lo/zzbuy;") && ref.name==(if(version=="0.8.10.226 dev")"a" else "b") } == true }
        check(start>0)
        search.addInstructions(start,"""
            invoke-static {v1, v2, v3}, Lapp/morphe/extension/chmate/ArchiveRecursiveSearch;->expand(Ljava/lang/Object;Ljava/lang/String;Z)Ljava/lang/Object;
            move-result-object v1
            check-cast v1, $type
        """.trimIndent())
    }
    if(version!="0.8.10.191 dev") {
        val ui=mutableClassDefBy(if(version=="0.8.10.226 dev")"Lo/onResourceUpdated;" else "Lo/QWA4;")
        val render=ui.methods.single { it.name=="invoke" && it.parameterTypes.size==3 }
        val instructions=render.implementation!!.instructions.toList()
        val index=instructions.indexOfFirst { op ->
            val ref=(op as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass==(if(version=="0.8.10.226 dev")"Lo/findViewHolderForItemId;" else "Lo/isNestedScrollingEnabled;") && ref.parameterTypes.size==13
        }
        check(index>=0)
        val call=instructions[index] as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
        val stateRegister=call.startRegister+1
        // This call supplies null/default lazy state. Bind it to the existing
        // ViewModel instead, so recreated content retains the user's scroll.
        val model=ui.fields.single { it.type==(if(version=="0.8.10.226 dev")"Lo/getDynamicShowType;" else "Ljp/syoboi/a2chMate/feature/archive/ArchiveListViewModel;") }
        val stateType=if(version=="0.8.10.226 dev")"Lo/isAccessibilityEnabled;" else "Lo/saveOldPositions;"
        render.addInstructions(index,"""
            move-object/from16 v$stateRegister, p0
            iget-object v$stateRegister, v$stateRegister, ${ui.type}->${model.name}:${model.type}
            invoke-static {v$stateRegister}, Lapp/morphe/extension/chmate/ArchiveScrollState;->get(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$stateRegister
            check-cast v$stateRegister, $stateType
            if-eqz v$stateRegister, :archive_native_default_state
            and-int/lit8 v${call.startRegister+12}, v${call.startRegister+12}, -0x3
            :archive_native_default_state
        """.trimIndent())
    }
    if(version in listOf("0.8.10.191 dev", "0.8.10.226 dev", "0.8.10.242 dev")) {
        val cookieType = when(version) {
            "0.8.10.191 dev" -> "Lo/MaxSegmentCollectionImplBuilderImpl;"
            "0.8.10.226 dev" -> null
            else -> "Lo/getScoreBar;"
        }
        val cookie = cookieType?.let { mutableClassDefBy(it) }
        cookie?.methods?.forEach { method ->
            val calls=method.implementation?.instructions?.toList() ?: return@forEach
            calls.withIndex().filter { (_,op) ->
                val ref=(op as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                ref?.definingClass=="Landroid/webkit/CookieManager;" && ref.name=="getInstance"
            }.asReversed().forEach { (index,_) ->
                method.replaceInstruction(index,"invoke-static {}, Lapp/morphe/extension/chmate/WebCookieAccess;->get()Landroid/webkit/CookieManager;")
            }
        }
    }
    if(version=="0.8.10.242 dev") {
        // The cookie getter shares a monitor with native downloads. Publish the
        // initialized jar so UI reads never wait for an unrelated network request.
        val cookie=mutableClassDefBy("Lo/getBackImage;").methods.single {
            it.name=="d" && it.parameterTypes.isEmpty() && it.returnType=="Lcom/franmontiel/persistentcookiejar/PersistentCookieJar;"
        }
        val cookieCode=cookie.implementation!!.instructions.toList()
        val exit=cookieCode.withIndex().single { it.value.opcode==Opcode.RETURN_OBJECT }
        val result=(exit.value as OneRegisterInstruction).registerA
        check(result==0 && cookieCode.first().opcode==Opcode.MONITOR_ENTER)
        cookie.replaceInstruction(exit.index,"invoke-static {v0}, Lapp/morphe/extension/chmate/NativeCookieJarAccess;->publish(Ljava/lang/Object;)V")
        cookie.addInstructions(exit.index+1,"return-object v0")
        cookie.addInstructionsWithLabels(0,"""
            invoke-static {}, Lapp/morphe/extension/chmate/NativeCookieJarAccess;->get()Ljava/lang/Object;
            move-result-object v0
            if-eqz v0, :native_cookie_init
            check-cast v0, Lcom/franmontiel/persistentcookiejar/PersistentCookieJar;
            return-object v0
        """.trimIndent(), ExternalLabel("native_cookie_init",cookie.implementation!!.instructions.first()))
        // Kotlin Regex stores only immutable Pattern; preserve exact flags and exceptions.
        val regex=mutableClassDefBy("Lo/zzchn;")
        regex.methods.filter { it.name=="<init>" }.forEach { method ->
            val code=method.implementation?.instructions?.toList() ?: return@forEach
            code.withIndex().filter { (_,insn) ->
                val ref=(insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
                ref?.definingClass=="Ljava/util/regex/Pattern;" && ref.name=="compile"
            }.asReversed().forEach { (index,insn) ->
                val call=insn as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
                val ref=(insn as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.MethodReference
                val args=if(call.registerCount==1) "{v${call.registerC}}" else "{v${call.registerC}, v${call.registerD}}"
                val parameters=ref.parameterTypes.joinToString("")
                method.replaceInstruction(index,"invoke-static $args, Lapp/morphe/extension/chmate/NativeRegexCache;->compile($parameters)Ljava/util/regex/Pattern;")
            }
        }
        // Async diff must own snapshots; native producers can clear their live lists.
        val diff=mutableClassDefBy("Lo/isMultiplexedokhttp\$2;")
        val constructor=diff.methods.single { it.name=="<init>" }
        for(parameter in listOf(2,3)) constructor.addInstructions(0,"""
            invoke-static/range {p$parameter .. p$parameter}, Lapp/morphe/extension/chmate/NativeListSnapshot;->copy(Ljava/util/List;)Ljava/util/List;
            move-result-object p$parameter
        """.trimIndent())
        val listFragment=mutableClassDefBy("Ljp/syoboi/a2chMate/fragment/RoidonListFragment;")
        val active=listFragment.methods.single { it.name=="b" && it.parameterTypes==listOf("Z") && it.returnType=="V" }
        val original=active.implementation!!.instructions.first()
        // First original instruction defines v0, so its incoming value is dead.
        active.addInstructionsWithLabels(0,"""
            invoke-virtual {p0}, Landroidx/fragment/app/Fragment;->isAdded()Z
            move-result v0
            if-nez v0, :haiagaru_attached_list
            return-void
        """.trimIndent(),ExternalLabel("haiagaru_attached_list",original))
        // Match the non-null columns asserted by the selectHomeThreads mapper.
        // bookmark_order is optional; keep such rows and leave the database untouched.
        val homeQuery = mutableClassDefBy("Ljp/syoboi/a2chMate/ui/home/HomeViewModel\$3;")
            .methods.single { it.name == "invokeSuspend" }
        val homeSql = "SELECT _id, title, name, created, res_count, server_res_count, " +
            "read_count, access, bookmark_order, flag, state, posted\nFROM bookmarks"
        val sql = homeQuery.implementation!!.instructions.withIndex().single { (_, instruction) ->
            (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference.let { it as? com.android.tools.smali.dexlib2.iface.reference.StringReference }
                ?.string == homeSql
        }
        val sqlRegister = (sql.value as OneRegisterInstruction).registerA
        check(sql.value.opcode == Opcode.CONST_STRING || sql.value.opcode == Opcode.CONST_STRING_JUMBO)
        val requiredHomeColumns = listOf("_id", "title", "name", "created", "res_count",
            "server_res_count", "read_count", "access", "flag", "state", "posted")
        val condition = requiredHomeColumns.joinToString(" AND ") { "$it IS NOT NULL" }
        homeQuery.replaceInstruction(sql.index,
            "const-string/jumbo v$sqlRegister, \"${homeSql.replace("\n", "\\n")} WHERE $condition\"")

        // A decoded image can finish after the viewer clears its view binding.
        val imageCallback=mutableClassDefBy("Lo/VN10\$IconCompatParcelizer;")
        val complete=imageCallback.methods.single { it.name=="b" && it.parameterTypes==listOf("Lo/zzbfo;","Z") }
        val completeCode=complete.implementation!!.instructions.toList()
        val bind=completeCode.indexOfFirst { insn ->
            val ref=(insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass=="Lo/VN10;" && ref.name=="f" && ref.returnType=="Lo/getStarFillDrawable;"
        }
        check(bind >= 0 && completeCode[bind + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val viewer = mutableClassDefBy("Lo/VN10;")
        val bindingField = viewer.fields.single { it.name == "d" && it.type == "Lo/getStarFillDrawable;" }
        val accessor = MutableMethod(ImmutableMethod(
            viewer.type, "haiagaruBindingOrNull",
            listOf(ImmutableMethodParameter(viewer.type, emptySet(), null)),
            bindingField.type, AccessFlags.STATIC.value, emptySet(), emptySet(),
            ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList())
        ))
        // DEX private field access belongs to the declaring class, even for nested callbacks.
        accessor.addInstructions(0, """
            iget-object v0, p0, ${viewer.type}->${bindingField.name}:${bindingField.type}
            return-object v0
        """.trimIndent())
        viewer.methods.add(accessor)
        val viewerRegister = (completeCode[bind] as FiveRegisterInstruction).registerC
        val bindingRegister = (completeCode[bind + 1] as OneRegisterInstruction).registerA
        complete.replaceInstruction(bind,
            "invoke-static {v$viewerRegister}, ${viewer.type}->haiagaruBindingOrNull(${viewer.type})${bindingField.type}")
        complete.addInstructionsWithLabels(bind + 2, """
            if-nez v$bindingRegister, :haiagaru_viewer_binding_alive
            return-void
        """.trimIndent(), ExternalLabel("haiagaru_viewer_binding_alive", completeCode[bind + 2]))
        val coroutine=mutableClassDefBy("Ljp/syoboi/a2chMate/ui/reslist/ResListFragment\$accessensureViewModelStore;")
        val resume=coroutine.methods.single { it.name=="invokeSuspend" }
        val code=resume.implementation!!.instructions.toList()
        val at=code.indexOfFirst { insn ->
            val ref=(insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            ref?.definingClass=="Landroidx/fragment/app/Fragment;" && ref.name=="getViewLifecycleOwner"
        }
        check(at>=0)
        val receiver=(code[at] as com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction).registerC
        // The original move-result overwrites this receiver immediately after the call.
        resume.addInstructionsWithLabels(at,"""
            invoke-virtual {v$receiver}, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
            move-result-object v1
            if-nez v1, :haiagaru_reader_view_alive
            sget-object v1, Lo/zzbwq;->INSTANCE:Lo/zzbwq;
            return-object v1
        """.trimIndent(),ExternalLabel("haiagaru_reader_view_alive",code[at]))
    }
    println("Thread archive chronological sorting: $version")
}
