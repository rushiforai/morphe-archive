package app.template.patches.cricfy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_CRICFY_TV
import app.template.patches.shared.patching.alreadyPatched
import app.template.patches.shared.patching.receiverRegisterOf
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val PINS = "app/template/extension/playfy/Pins"
private const val CRICFY_PROFILE_ID = 4

private fun ReferenceInstruction.methodRef() = reference as? MethodReference

private object CricFyAppCreateFingerprint : Fingerprint(
    definingClass = "Lcom/android/vending/App;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

private object CricFySubmitFunnelFingerprint : Fingerprint(
    definingClass = "Ly82;",
    name = "S",
    returnType = "V",
    parameters = listOf(
        "Landroidx/recyclerview/widget/RecyclerView;",
        "Lhi1;",
        "Ljava/util/List;",
    ),
)

private object CricFyBindRowFingerprint : Fingerprint(
    definingClass = "Lkr;",
    name = "k",
    returnType = "V",
    parameters = listOf("Lcq2;", "I"),
)

private object CricFyDifferCommitFingerprint : Fingerprint(
    definingClass = "Lsd;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/Runnable;"),
)

private object CricFyAdapterBaseFingerprint : Fingerprint(
    definingClass = "Lhi1;",
    name = "t",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)

private object CricFyLinearLayoutManagerFingerprint : Fingerprint(
    definingClass = "Landroidx/recyclerview/widget/LinearLayoutManager;",
    name = "h0",
    returnType = "Landroid/os/Parcelable;",
    parameters = emptyList(),
)

private object CricFyLayoutParamsFingerprint : Fingerprint(
    definingClass = "Lpp2;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("I", "I"),
)

@Suppress("unused")
val pinCategoriesPatch = bytecodePatch(
    name = "Pin favourite categories to the top",
    description = "Long-press categories to pin, reorder or unpin them. Your order is saved.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRICFY_TV)
    extendWith("extensions/playfy.mpe")

    execute {
        check(
            packageMetadata.packageName == "com.cricfytv.sports" &&
                packageMetadata.versionName == "7.6" &&
                packageMetadata.versionCode == "56"
        ) { "Unsupported CRICFy TV build for the category pinning patch." }

        if (alreadyPatched(CricFyAppCreateFingerprint.method, PINS)) return@execute

        val adapterBaseClass = CricFyAdapterBaseFingerprint.originalClassDef
        check(adapterBaseClass.fields.any { it.name == "d" && it.type == "Lsd;" }) {
            "Lhi1;->d:Lsd; missing; refusing to enable CRICFy differ anchor."
        }
        val differCommit = CricFyDifferCommitFingerprint.method
        val differClass = classDefBy("Lsd;")
        check(differClass.fields.any { it.name == "d" && it.type == "Ljava/util/concurrent/CopyOnWriteArrayList;" }) {
            "Lsd;->d:CopyOnWriteArrayList missing; refusing to patch."
        }
        check(differClass.fields.any { it.name == "e" && it.type == "Ljava/util/List;" }) {
            "Lsd;->e:List missing; refusing to patch."
        }
        check(differClass.fields.any { it.name == "f" && it.type == "Ljava/util/List;" }) {
            "Lsd;->f:List missing; refusing to patch."
        }
        check(differClass.fields.any { it.name == "g" && it.type == "I" }) {
            "Lsd;->g:I missing; refusing to patch."
        }
        check(
            differClass.methods.any {
                it.name == "b" && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/util/List;", "Lj5;")
            }
        ) { "Lsd;->b(List, Lj5) missing; refusing to patch." }
        val lmClass = CricFyLinearLayoutManagerFingerprint.originalClassDef
        check(lmClass.fields.any { it.name == "x" && it.type == "I" }) {
            "LinearLayoutManager;->x:I missing; refusing to patch."
        }
        check(lmClass.fields.any { it.name == "y" && it.type == "I" }) {
            "LinearLayoutManager;->y:I missing; refusing to patch."
        }
        check(lmClass.fields.any { it.name == "z" && it.type == "Lai1;" }) {
            "LinearLayoutManager;->z:Lai1; missing; refusing to patch."
        }
        val gridLmClass = classDefBy("Landroidx/recyclerview/widget/GridLayoutManager;")
        check(gridLmClass.fields.any { it.name == "F" && it.type == "I" }) {
            "GridLayoutManager;->F:I missing; refusing to patch."
        }
        val rvClass = classDefBy("Landroidx/recyclerview/widget/RecyclerView;")
        check(rvClass.methods.any { it.name == "Q" && it.returnType == "V" && it.parameterTypes.isEmpty() }) {
            "RecyclerView;->Q()V (markItemDecorInsetsDirty) missing; refusing to patch."
        }
        val rvLmBaseClass = classDefBy("Lop2;")
        check(rvLmBaseClass.fields.any { it.name == "h" && it.type == "Z" }) {
            "Lop2;->h:Z (mMeasurementCacheEnabled) missing; refusing to patch."
        }
        val lpClass = CricFyLayoutParamsFingerprint.originalClassDef
        check(lpClass.fields.any { it.name == "b" && it.type == "Landroid/graphics/Rect;" }) {
            "Lpp2;->b:Rect missing; refusing to patch."
        }
        check(differCommit.implementation?.registerCount == 3) {
            "Lsd;->a(Runnable) registerCount != 3 (${differCommit.implementation?.registerCount}); refusing to patch."
        }

        val modelClass = classDefBy("Lhr;")
        check(modelClass.fields.any { it.name == "a" && it.type == "I" } &&
            modelClass.fields.any { it.name == "b" && it.type == "Ljava/lang/String;" }) { "Category model fields changed" }
        check(classDefBy("Lir;").fields.any { it.name == "u" && it.type == "Lcom/cricfytv/sports/databinding/CatItemBinding;" }) { "Category holder binding changed" }
        check(classDefBy("Lgi1;").fields.any { it.name == "a" && it.type == "Lhi1;" }) { "Differ listener changed" }
        val beforeCommit = differCommit.instructions.toList()
        val commitOps = listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
            Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_INTERFACE,
            Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.GOTO,
            Opcode.IF_EQZ, Opcode.INVOKE_INTERFACE, Opcode.RETURN_VOID)
        check(beforeCommit.map { it.opcode } == commitOps && differCommit.implementation!!.tryBlocks.isEmpty() &&
            (beforeCommit[0] as? ReferenceInstruction)?.reference.toString() == "Lsd;->d:Ljava/util/concurrent/CopyOnWriteArrayList;" &&
            (beforeCommit[8] as? ReferenceInstruction)?.reference.toString() == "Lgi1;" &&
            (beforeCommit[9] as? ReferenceInstruction)?.reference.toString() == "Lgi1;->a:Lhi1;") { "Differ commit body changed" }
        val appCreate = CricFyAppCreateFingerprint.method
        val appInstructions = appCreate.instructions.toList()
        check(appCreate.implementation?.registerCount == 6 && appInstructions.size > 2 &&
            appInstructions[0].opcode == Opcode.INVOKE_STATIC &&
            appInstructions[1].opcode == Opcode.INVOKE_SUPER &&
            appInstructions[2].opcode == Opcode.IGET_OBJECT &&
            (appInstructions[2] as? OneRegisterInstruction)?.registerA == 0) { "App init register lifetime changed" }

        // The 7.6 layout manager marks this cache flag final. The extension needs to
        // disable it after reordering; keep its initial value but allow runtime updates.
        val cacheField = mutableClassDefBy("Lop2;").fields.single { it.name == "h" && it.type == "Z" }
        check(AccessFlags.FINAL.isSet(cacheField.accessFlags)) { "Unexpected layout cache field flags" }
        cacheField.accessFlags = cacheField.accessFlags and AccessFlags.FINAL.value.inv()

        // t0 is allocated by Morphe at this insertion point. This avoids assuming that
        // v0 is dead merely because it looks unused in one particular disassembly.
        appCreate.addInstructions(
            0,
            """
                invoke-static {p0}, L$PINS;->init(Landroid/content/Context;)V
                const/4 t0, 0x${CRICFY_PROFILE_ID.toString(16)}
                invoke-static {t0}, L$PINS;->useProfile(I)V
                invoke-static {}, L$PINS;->enableCricfyDifferAnchor()V
            """.trimIndent(),
        )

        val funnel = CricFySubmitFunnelFingerprint.method
        val funnelInsns = funnel.instructions.toList()
        check(funnelInsns.size > 8) {
            "Ly82;->S is shorter than the body this patch was written against (${funnelInsns.size} " +
                "instructions); refusing to patch a build this patch has not been verified against."
        }

        // Derive the entry registers from the actual method frame. Ly82.S is static, so these
        // are the RecyclerView, adapter and list parameters respectively—not hard-coded v3/v4/v5.
        val recyclerReg = funnel.parameterRegister(0)
        val adapterReg = funnel.parameterRegister(1)
        val listReg = funnel.parameterRegister(2)
        check(listOf(recyclerReg, adapterReg, listReg).all { it in 0 until 16 }) {
            "The submit parameters do not fit the low-register hook: $recyclerReg/$adapterReg/$listReg"
        }
        check(recyclerReg != adapterReg && adapterReg != listReg && recyclerReg != listReg) {
            "Unexpected aliasing in the submit parameter frame"
        }

        val layoutManagerIdx = funnelInsns.indices.singleOrNull { idx ->
            val call = funnelInsns[idx]
            val ref = (call as? ReferenceInstruction)?.methodRef()
            call.opcode == Opcode.INVOKE_VIRTUAL && ref?.name == "getLayoutManager" &&
                receiverRegisterOf(call) == recyclerReg
        } ?: error("Could not verify the RecyclerView parameter in Ly82.S")
        val iterableCastIdx = funnelInsns.indices.singleOrNull { idx ->
            val call = funnelInsns[idx]
            call.opcode == Opcode.CHECK_CAST &&
                (call as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/Iterable;" &&
                (call as? OneRegisterInstruction)?.registerA == listReg
        } ?: error("Could not verify the List parameter in Ly82.S")
        val adapterFieldIdx = funnelInsns.indices.singleOrNull { idx ->
            val call = funnelInsns[idx]
            val ref = (call as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.FieldReference
            call.opcode == Opcode.IGET_OBJECT && ref?.definingClass == "Lhi1;" && ref.name == "d" &&
                ref.type == "Lsd;" && (call as? TwoRegisterInstruction)?.registerB == adapterReg
        } ?: error("Could not verify the adapter parameter in Ly82.S")
        val submit = funnelInsns.withIndex().singleOrNull { (_, call) ->
            val ref = (call as? ReferenceInstruction)?.methodRef()
            ref != null && ref.name == "b" && ref.definingClass == "Lsd;" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/util/List;", "Lj5;")
        } ?: error("Ly82.S no longer has the verified differ submit call")
        val submitIdx = submit.index
        check(layoutManagerIdx < submitIdx && iterableCastIdx < submitIdx && adapterFieldIdx < submitIdx) {
            "The verified submit call is not downstream of the parameter anchors"
        }
        funnel.addInstructions(
            0,
            """
                invoke-static {v$recyclerReg, v$adapterReg}, L$PINS;->seeAdapterRecycler(Ljava/lang/Object;Ljava/lang/Object;)V
                invoke-static {v$adapterReg, v$listReg}, L$PINS;->onSubmitList(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object v$listReg
            """.trimIndent(),
        )

        insertDifferCommitHook(differCommit)

        val bind = CricFyBindRowFingerprint.method
        val row = bind.instructions.toList()

        val modelIdx = row.indexOfFirst { i ->
            i.opcode == Opcode.CHECK_CAST &&
                (i as? ReferenceInstruction)?.reference?.toString() == "Lhr;"
        }
        check(modelIdx >= 0) {
            "The category model cast (Lhr) was not found in Lkr;->k; refusing to patch."
        }
        val holderIdx = row.indexOfFirst { i ->
            i.opcode == Opcode.CHECK_CAST &&
                (i as? ReferenceInstruction)?.reference?.toString() == "Lir;"
        }
        check(holderIdx >= 0) {
            "The holder cast (Lir) was not found in Lkr;->k; refusing to patch."
        }

        val holderReg = (row[holderIdx] as? OneRegisterInstruction)?.registerA
            ?: error("The category holder cast has no register")
        val modelReg = (row[modelIdx] as? OneRegisterInstruction)?.registerA
            ?: error("The category model cast has no register")
        check(holderIdx < modelIdx && holderReg != modelReg &&
            listOf(holderReg, modelReg).all { it in 0 until 16 } &&
            (row[modelIdx - 1].opcode == Opcode.MOVE_RESULT_OBJECT) &&
            (row[modelIdx - 1] as? OneRegisterInstruction)?.registerA == modelReg &&
            modelIdx + 1 < row.size) {
            "Category row register lifetime changed; refusing to guess the hook registers"
        }
        // The holder is the first explicit parameter; the model is the adapter result cast above.
        check(holderReg == bind.parameterRegister(0)) {
            "The category holder is not the expected bind parameter"
        }

        val titleIdx = row.indices.firstOrNull { i ->
            if (i <= modelIdx) return@firstOrNull false
            val m = (row[i] as? ReferenceInstruction)?.methodRef()
            m != null && m.definingClass == "Lcom/cricfytv/sports/Utf8SafeTextView;" &&
                m.name == "setSafeText" &&
                m.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;")
        }
        check(titleIdx != null) {
            "Could not find the category title setSafeText in Lkr;->k; refusing to patch."
        }
        val titleRegNo = receiverRegisterOf(row[titleIdx!!])
            ?: error("The title setSafeText is not a five-register invoke; refusing to guess a view.")
        check(titleRegNo <= 15) {
            "The title setSafeText reads register v$titleRegNo; this hook stays in the low range " +
                "on purpose. Refusing to patch rather than widen a register frame."
        }
        val titleReg = "v$titleRegNo"

        val bindRowIdx = modelIdx + 1
        val decorateIdx = titleIdx + 1
        check(bindRowIdx < decorateIdx) { "Unexpected category hook ordering" }
        // Insert the later hook first so the earlier index remains valid. The argument order is
        // holder, model: this is the extension's Pins.bindRow contract.
        bind.addInstructions(
            decorateIdx,
            "invoke-static {$titleReg}, L$PINS;->decorate(Landroid/view/View;)V",
        )
        bind.addInstructions(
            bindRowIdx,
            "invoke-static {v$holderReg, v$modelReg}, L$PINS;->bindRow(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}

/** Add the completion hook without rebuilding or truncating the differ's original body. */
private fun insertDifferCommitHook(method: MutableMethod) {
    val implementation = method.implementation ?: error("Differ commit method has no implementation")
    val original = implementation.instructions.toList()
    check(original.isNotEmpty() && original.last().opcode == Opcode.RETURN_VOID &&
        original.count { it.opcode == Opcode.RETURN_VOID } == 1) {
        "Expected one final differ return; refusing to rewrite its control flow"
    }
    check(implementation.tryBlocks.isEmpty()) {
        "Differ commit has try/catch regions; refusing an unverified insertion"
    }

    // sd.a reuses p0 for its iterator. Keep the original receiver in a newly allocated local;
    // asking for two temporaries at entry forces Morphe to add one register when v0 is the only
    // free local. The explicit post-checks below make that allocation contract fail closed.
    val oldRegisterCount = implementation.registerCount
    val oldReceiver = method.receiverRegister()
    check(oldRegisterCount == 3 && oldReceiver == 1) {
        "Unexpected differ frame: registers=$oldRegisterCount receiver=$oldReceiver"
    }
    method.addInstructions(
        0,
        """
            move-object t0, p0
            move-object t1, p0
        """.trimIndent(),
    )
    check(implementation.registerCount == oldRegisterCount + 1) {
        "Expected exactly one new differ register, got ${implementation.registerCount - oldRegisterCount}"
    }
    val afterEntry = implementation.instructions.toList()
    check(afterEntry.size == original.size + 2) {
        "Unexpected instruction count after saving the differ receiver"
    }
    val currentReceiver = method.receiverRegister()
    val savedReceiver = oldReceiver
    check(savedReceiver in 0 until 16 && currentReceiver != savedReceiver) {
        "Invalid saved/current differ registers: $savedReceiver/$currentReceiver"
    }
    val entryMoves = afterEntry.take(2)
    check(entryMoves.all {
        it.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
    }) { "The differ receiver prologue was not emitted as two object moves" }
    val savedWrites = entryMoves.filter {
        val move = it as? TwoRegisterInstruction
        move != null && move.registerA == savedReceiver && move.registerB == currentReceiver
    }
    check(savedWrites.size == 1) {
        "Could not verify the preserved differ receiver in v$savedReceiver"
    }
    // The original body must not read or write the new local. All original parameter registers
    // were shifted by Morphe when the local was added.
    check(afterEntry.drop(2).none { savedReceiver in it.registers() }) {
        "The preserved differ register is used by the original body"
    }

    val returnIdx = afterEntry.lastIndex
    check(afterEntry[returnIdx].opcode == Opcode.RETURN_VOID &&
        afterEntry.count { it.opcode == Opcode.RETURN_VOID } == 1) {
        "Differ return shape changed after adding the receiver prologue"
    }
    val branchesToReturn = afterEntry.indices.filter { implementation.branchTargetIndex(it) == returnIdx }
    method.addInstructions(
        returnIdx,
        "invoke-static {v$savedReceiver}, L$PINS;->onDifferCommitted(Ljava/lang/Object;)V",
    )
    val patched = implementation.instructions.toList()
    check(patched.size == afterEntry.size + 1 && patched[returnIdx + 1].opcode == Opcode.RETURN_VOID) {
        "Unexpected instruction count after inserting the differ hook"
    }
    val hook = patched[returnIdx] as? ReferenceInstruction
        ?: error("The differ completion hook is missing")
    check(hook.methodRef()?.name == "onDifferCommitted" && savedReceiver in hook.registers()) {
        "The differ completion hook or its saved receiver is missing"
    }
    // A branch to the old return would otherwise skip the new hook. Point those branches at the
    // inserted call; the non-null callback path falls through to it naturally.
    branchesToReturn.forEach { implementation.retargetBranch(it, returnIdx) }
}
