package dev.jason.gboardpatches.patches.gboard.features.clipboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

private const val KEYBOARD = CLIPBOARD_KEYBOARD_CLASS
private const val ADAPTER = CLIPBOARD_ADAPTER_CLASS
private const val ADAPTER_BASE = "Ljt;"
private const val CLIP = "Lfpk;"
private const val KEYBOARD_BASE = "Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;"
private const val HEADER = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
private const val RECYCLER = "Landroid/support/v7/widget/RecyclerView;"
private const val PANEL_KIND = "Lqcl;"

internal val gboardClipboardSelectAllPatch = bytecodePatch(description = "Adds the optional Select All control to clipboard edit mode.") {
    dependsOn(gboardClipboardColumnCountPatch)
    execute {
        validateSelectAllBindings()
        GboardVersionBindings.clipboardLayoutBuilt.resolve(this).installSelectAllOpenHooks()
        wrapClipboardSelectAll(GboardVersionBindings.clipboardSelectAllClose, "Close", before = call(RuntimeCallId.CLIPBOARD_SELECT_ALL_BEFORE_OPEN_OR_CLOSE, "p0 .. p0"))
        wrapClipboardSelectAll(GboardVersionBindings.clipboardSelectAllState, "State", after = call(RuntimeCallId.CLIPBOARD_SELECT_ALL_AFTER_STATE, "p0 .. p1"))
        wrapClipboardSelectAll(GboardVersionBindings.clipboardSelectAllData, "Data", after = call(RuntimeCallId.CLIPBOARD_SELECT_ALL_AFTER_DATA, "p0 .. p0"))
        wrapClipboardSelectAll(
            GboardVersionBindings.clipboardSelectAllTouch, "Touch",
            before = "${call(RuntimeCallId.CLIPBOARD_SELECT_ALL_INTERCEPT_TOUCH, "p0 .. p1")}\nmove-result v0\nif-eqz v0, :stock\nreturn v0\n:stock",
        )
    }
}

/** Keeps the layout callback and select-all lifecycle in the same wrapper. */
internal fun MutableMethod.installSelectAllOpenHooks() {
    val insns = checkNotNull(implementation).instructions
    val afterLayout = RuntimeAbiCatalog.abi(RuntimeCallId.CLIPBOARD_RUNTIME_AFTER_LAYOUT).reference
    check(insns.size == 3 && insns[1].isMethodReference(afterLayout) && insns[2].isOpcode("RETURN_VOID")) { "Unexpected Clipboard layout wrapper" }
    addInstructions(2, call(RuntimeCallId.CLIPBOARD_SELECT_ALL_AFTER_OPEN, "p0 .. p0"))
    addInstructions(0, call(RuntimeCallId.CLIPBOARD_SELECT_ALL_BEFORE_OPEN_OR_CLOSE, "p0 .. p0"))
}

private fun BytecodePatchContext.validateSelectAllBindings() {
    listOf(KEYBOARD to KEYBOARD_BASE, ADAPTER to ADAPTER_BASE, RECYCLER to "Landroid/view/ViewGroup;", HEADER to "Landroid/widget/FrameLayout;")
        .forEach { (owner, expected) -> requireClipboardSuperclass(owner, expected) }
    listOf(
        Triple(KEYBOARD, "c", ADAPTER), Triple(KEYBOARD, "o", "Z"), Triple(ADAPTER, "j", RECYCLER), Triple(ADAPTER, "w", KEYBOARD),
        Triple(ADAPTER, "n", "Ljava/util/List;"), Triple(ADAPTER, "g", "Landroid/util/SparseArray;"), Triple(ADAPTER, "f", "Z"),
        Triple(ADAPTER, "h", "I"), Triple(RECYCLER, "k", ADAPTER_BASE),
    ).forEach { (o, n, t) -> requireClipboardField(o, n, t) }
    listOf("a", "b").forEach { requireClipboardField(PANEL_KIND, it, PANEL_KIND, isStatic = true) }
    listOf(
        Triple(KEYBOARD_BASE, "eN", listOf(PANEL_KIND) to "Landroid/view/View;"), Triple(KEYBOARD, "K", emptyList<String>() to "V"),
        Triple(ADAPTER_BASE, "gC", emptyList<String>() to "V"), Triple(CLIP, "g", emptyList<String>() to "I"),
        Triple(CLIP, "n", emptyList<String>() to "Z"), Triple(CLIP, "o", emptyList<String>() to "Z"),
    ).forEach { (o, n, sig) -> findMutableMethodOrThrow(o, n, sig.second, sig.first).requireInstanceImplementation() }
    val reset = GboardVersionBindings.clipboardSelectAllReset.resolve(this).requireInstanceImplementation().instructions
    val writes = mapOf("$ADAPTER->f:Z" to "IPUT_BOOLEAN", "$ADAPTER->h:I" to "IPUT", "$ADAPTER->v:Lwpa;" to "IPUT_OBJECT", "$ADAPTER->g:Landroid/util/SparseArray;" to "IGET_OBJECT")
    check(writes.all { (f, op) -> reset.any { it.isOpcode(op) && it.isFieldReference(f) } } && reset.any { it.isMethodReference("Landroid/util/SparseArray;->clear()V") }) {
        "Clipboard selection reset must clear edit state, pinned count, selection, and pending indices."
    }
}

private fun BytecodePatchContext.requireClipboardSuperclass(owner: String, expected: String) {
    var parent = mutableClass(owner).superclass; val seen = mutableSetOf(owner)
    while (parent != expected && parent != null && parent != "Ljava/lang/Object;" && seen.add(parent)) parent = mutableClass(parent).superclass
    check(parent == expected) { "Clipboard edit binding $owner no longer inherits from $expected" }
}

private fun BytecodePatchContext.requireClipboardField(owner: String, name: String, type: String, isStatic: Boolean = false) =
    check(mutableClass(owner).fields.any { it.name == name && it.type == type && AccessFlags.STATIC.isSet(it.accessFlags) == isStatic }) {
        "Missing Clipboard edit binding $owner->$name:$type"
    }

private fun MutableMethod.requireInstanceImplementation() =
    checkNotNull(implementation).also { check(!AccessFlags.STATIC.isSet(accessFlags)) { "Expected instance method $this" } }

private fun BytecodePatchContext.wrapClipboardSelectAll(binding: GboardMethodTarget, label: String, before: String = "", after: String = "") {
    val clazz = binding.ownerClass(this); val target = binding.resolve(clazz); val stock = target.requireInstanceImplementation()
    val owner = binding.ownerDescriptor; val parameters = binding.parameterTypes; val returnType = binding.returnType
    val helper = "jasondevClipboardStock$label"
    check(clazz.methods.none { it.name == helper }) { "Clipboard edit method collision: $helper" }
    clazz.methods.add(ImmutableMethod(owner, helper, target.parameters, returnType, AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, target.annotations, target.hiddenApiRestrictions, stock).toMutable())
    clazz.methods.remove(target)
    val finish = if (returnType == "Z") "move-result v0\nreturn v0" else "return-void"
    clazz.addHelperMethodIfMissing(
        binding.name, parameters, returnType, target.accessFlags, parameters.size + 1 + if (returnType == "Z") 1 else 0,
        "$before\ninvoke-direct/range {p0 .. p${parameters.size}}, $owner->$helper${binding.descriptor}\n$after\n$finish",
    )
}

private fun call(id: RuntimeCallId, registers: String) = RuntimeCallEmitter.invoke(id, registers)
