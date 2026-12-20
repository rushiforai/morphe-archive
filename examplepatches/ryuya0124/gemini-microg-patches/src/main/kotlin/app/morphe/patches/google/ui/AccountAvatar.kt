package app.morphe.patches.google.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.google.common.TargetSpec
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

/** Reuse the child fragment only within the same account. Never change the selected account. */
internal fun scopeAvatarFragments(methods: Collection<MutableMethod>, spec: TargetSpec) {
    val targets = methods.filter { it.toString() in spec.methodSignatures }
    check(targets.size == spec.expectedMatches)
    for (method in targets) {
        check(AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation!!.registerCount in 5..6)
        val code = method.instructions.toList()
        val i = code.indices.single {
            ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == spec.anchorStrings.single()
        }
        val lookup = code[i + 1] as FiveRegisterInstruction
        check((code[i] as OneRegisterInstruction).registerA == 1 &&
            lookup.opcode == Opcode.INVOKE_VIRTUAL && lookup.registerCount == 2 &&
            lookup.registerC == 0 && lookup.registerD == 1 &&
            code[i + 2].opcode == Opcode.MOVE_RESULT_OBJECT && code[i + 3].opcode == Opcode.INSTANCE_OF &&
            (code[i + 3] as OneRegisterInstruction).registerA == 2)
        // v2 is dead until the instance-of. p1 is the native local AccountId, never an address or token.
        method.addInstructions(i + 1, """
            invoke-virtual {p1}, Lcom/google/apps/tiktok/account/AccountId;->a()I
            move-result v2
            invoke-static {v2}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;
            move-result-object v2
            invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
        """)
    }
}

/** Prefer People for photos. MDI may fail with an IOException outside its built-in fallback. */
internal fun useAccountPhotoBackup(
    methods: MutableCollection<MutableMethod>, spec: TargetSpec,
    lookup: (String) -> ClassDef, edit: (ClassDef) -> Collection<MutableMethod>,
) {
    val photo = methods.single { it.toString() == spec.value("photoMethod") }
    val code = photo.instructions.toList()
    val read = code.first() as TwoRegisterInstruction
    val call = code[1] as FiveRegisterInstruction
    val backup = spec.value("backup")
    check(read.opcode == Opcode.IGET_OBJECT &&
        (read as ReferenceInstruction).reference.toString() == spec.value("primary") &&
        call.opcode == Opcode.INVOKE_INTERFACE && call.registerCount == 4 &&
        call.registerD == read.registerA && photo.parameterTypes.takeLast(2).map { it.toString() } ==
            listOf("Ljava/lang/String;", "I")) { "Account photo request changed" }
    val fallback = methods.single { method ->
        method.implementation != null && method.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
                ?.startsWith("MDI Profile Sync not available on device.") == true
        }
    }
    check(fallback.instructions.any {
        it.opcode == Opcode.IGET_OBJECT && (it as ReferenceInstruction).reference.toString() == backup
    }) { "Account photo fallback changed" }
    retryEmptyPhoto(methods, photo, spec, lookup, edit)
    photo.replaceInstruction(0, "iget-object v${read.registerA}, v${read.registerB}, $backup")
}

// People can report success with a null file descriptor. Keep its fast path, then
// try OneGoogle's own MDI loader once with the identical request, account and size.
// Nothing is cached here and no account selection or permission is changed.
private const val FUTURE = "Lcom/google/common/util/concurrent/ListenableFuture;"
private const val EXECUTOR = "Ljava/util/concurrent/Executor;"
private const val MDI_MISSING = "Lcom/google/android/libraries/onegoogle/owners/mdi/MdiNotAvailableException;"

private fun Method.calls() = implementation!!.instructions.mapNotNull {
    (it as? ReferenceInstruction)?.reference as? MethodReference
}

private fun retryEmptyPhoto(
    methods: MutableCollection<MutableMethod>, photo: MutableMethod, spec: TargetSpec,
    lookup: (String) -> ClassDef, edit: (ClassDef) -> Collection<MutableMethod>,
) {
    val code = photo.instructions.toList()
    fun ref(i: Int) = (code[i] as ReferenceInstruction).reference
    val dispatch = ref(1) as MethodReference
    val callback = lookup((ref(3) as TypeReference).type)
    val catcher = ref(9) as MethodReference
    val function = catcher.parameterTypes[2].toString()
    check(photo.implementation!!.registerCount == 6 && code.size == 12 &&
        code[3].opcode == Opcode.NEW_INSTANCE && (code[3] as OneRegisterInstruction).registerA == 1 &&
        code[5].opcode == Opcode.SGET_OBJECT && (code[5] as OneRegisterInstruction).registerA == 2 &&
        code[8].opcode == Opcode.CONST_CLASS && ref(8).toString() == MDI_MISSING &&
        (code[8] as OneRegisterInstruction).registerA == 4 && function in callback.interfaces &&
        (code[2] as OneRegisterInstruction).registerA == 0 && (code[9] as FiveRegisterInstruction).registerC == 0
    ) { "OneGoogle photo chain changed" }

    // Resolve the app's own transformAsync and immediateFuture, whose class names vary by APK.
    val calls = lookup(spec.value("backup").substringAfter(':')).methods
        .filter { it.implementation != null }.flatMap { it.calls() }
    val transform = calls.single { it.parameterTypes.map { p -> p.toString() } == listOf(function, EXECUTOR) &&
        it.returnType == it.definingClass }
    val wrap = calls.single { it.definingClass == transform.definingClass &&
        it.parameterTypes.map { p -> p.toString() } == listOf(FUTURE) && it.returnType == transform.definingClass }
    val futures = lookup(catcher.definingClass).methods.single { it.toString() == catcher.toString() }
        .calls().single { it.returnType == EXECUTOR }.definingClass
    val immediate = lookup(futures).methods.single {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.map { p -> p.toString() } ==
            listOf("Ljava/lang/Object;") && it.returnType.startsWith("L") && FUTURE in lookup(it.returnType).interfaces
    }

    // The primary field is private. Expose only a package-local getter on the photo owner.
    val primary = spec.value("primary")
    val getter = MutableMethod(ImmutableMethod(
        photo.definingClass, "morphePhotoSource", emptyList(), primary.substringAfter(':'),
        AccessFlags.FINAL.value, emptySet(), emptySet(), ImmutableMethodImplementation(1, emptyList(), emptyList(), emptyList())
    ))
    getter.addInstructions(0, """
        iget-object v0, p0, $primary
        return-object v0
    """)
    check(methods.add(getter))

    val apply = edit(callback).single { it.name == "apply" && it.returnType == FUTURE }
    val old = apply.instructions.toList()
    val fields = old.filter {
        it.opcode == Opcode.IGET_OBJECT || it.opcode == Opcode.IGET || it.opcode == Opcode.IGET_SHORT
    }
        .map { (it as ReferenceInstruction).reference as FieldReference }
    // The captured size is a short on 17.80.19.ve and an int on other builds.
    val sizeRead = when (fields.last().type) {
        "S" -> "iget-short"
        "I" -> "iget"
        else -> error("Unexpected account photo size type")
    }
    check(fields.size == 5 && fields.dropLast(1).map { it.type } == listOf(photo.definingClass, dispatch.definingClass,
        spec.value("backup").substringAfter(':'), "Ljava/lang/String;") &&
        apply.implementation!!.registerCount == 4 && apply.calls().any { it.toString() == dispatch.toString() }
    ) { "OneGoogle photo callback changed" }
    // Reuse only this photo-specific callback. A successful null result tries MDI,
    // a bitmap passes through unchanged, and an unavailable loader leaves the monogram.
    val body = requireNotNull(apply.implementation)
    check(body.tryBlocks.isEmpty() && old.size == 10 && old.last().opcode == Opcode.RETURN_OBJECT)
    repeat(old.size) { body.removeInstruction(0) }
    apply.addInstructionsWithLabels(0, """
        if-eqz p1, :empty
        instance-of v0, p1, Ljava/lang/Exception;
        if-eqz v0, :done
        instance-of v0, p1, $MDI_MISSING
        if-nez v0, :unavailable
        instance-of v0, p1, Ljava/io/IOException;
        if-nez v0, :unavailable
        check-cast p1, Ljava/lang/Exception;
        throw p1
        :unavailable
        const/4 p1, 0x0
        :done
        invoke-static {p1}, $immediate
        move-result-object v0
        return-object v0
        :empty
        iget-object v0, p0, ${fields[0]}
        invoke-virtual {v0}, $getter
        move-result-object v0
        iget-object p1, p0, ${fields[1]}
        iget-object v1, p0, ${fields[3]}
        $sizeRead p0, p0, ${fields[4]}
        invoke-interface {p1, v0, v1, p0}, $dispatch
        move-result-object v0
        return-object v0
    """)
    photo.replaceInstruction(8, "const-class v4, Ljava/lang/Exception;")
    photo.addInstructions(6, """
        invoke-static {v0}, $wrap
        move-result-object v0
        invoke-virtual {v0, v1, v2}, $transform
        move-result-object v0
    """)
}
