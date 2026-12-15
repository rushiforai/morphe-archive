package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.MethodParameter
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.HiddenApiRestriction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val TYPE_OBJECT = "Ljava/lang/Object;"
internal const val TYPE_OBJECT_ARRAY = "[Ljava/lang/Object;"
internal const val TYPE_STRING = "Ljava/lang/String;"
internal const val TYPE_CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
internal const val TYPE_CLASS = "Ljava/lang/Class;"
internal const val TYPE_ENUM = "Ljava/lang/Enum;"
internal const val TYPE_RUNNABLE = "Ljava/lang/Runnable;"
internal const val TYPE_CONTEXT = "Landroid/content/Context;"
internal const val TYPE_INTENT = "Landroid/content/Intent;"
internal const val TYPE_BUNDLE = "Landroid/os/Bundle;"
internal const val TYPE_VIEW = "Landroid/view/View;"
internal const val TYPE_CANVAS = "Landroid/graphics/Canvas;"
internal const val TYPE_MOTION_EVENT = "Landroid/view/MotionEvent;"
internal const val TYPE_EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
internal const val TYPE_SOFT_KEYBOARD_VIEW =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
internal const val TYPE_INPUT_VIEW =
    "Lcom/google/android/libraries/inputmethod/inputview/InputView;"

internal fun failPatch(message: String): Nothing = throw PatchException(message)

// --- Instruction & reference helpers ---

internal val Instruction.methodRefOrNull: MethodReference? get() = (this as? ReferenceInstruction)?.reference as? MethodReference
internal val Instruction.fieldRefOrNull: FieldReference? get() = (this as? ReferenceInstruction)?.reference as? FieldReference
internal val Instruction.stringRefOrNull: String? get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
internal val Instruction.typeRefOrNull: String? get() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

internal fun Instruction.isInvokeStatic(): Boolean = opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE
internal fun Instruction.isInvokeVirtual(): Boolean = opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE
internal fun Instruction.isInvokeDirect(): Boolean = opcode == Opcode.INVOKE_DIRECT || opcode == Opcode.INVOKE_DIRECT_RANGE
internal fun Instruction.isInvokeInterface(): Boolean = opcode == Opcode.INVOKE_INTERFACE || opcode == Opcode.INVOKE_INTERFACE_RANGE
internal fun Instruction.isInvokeSuper(): Boolean = opcode == Opcode.INVOKE_SUPER || opcode == Opcode.INVOKE_SUPER_RANGE
internal fun Instruction.isGoto(): Boolean = opcode == Opcode.GOTO || opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32

internal fun Instruction.literalIntValue(): Int? = (this as? NarrowLiteralInstruction)?.narrowLiteral
internal fun Instruction.literalLongValue(): Long? = when (this) {
    is WideLiteralInstruction -> wideLiteral
    is NarrowLiteralInstruction -> narrowLiteral.toLong()
    else -> null
}

internal fun Instruction.invokeRegisters(): List<Int>? = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> null
}

internal fun Instruction.invokeArgRegister(argIndex: Int): Int? = invokeRegisters()?.getOrNull(argIndex)

internal fun Instruction.writesRegister(reg: Int): Boolean =
    this is OneRegisterInstruction &&
        ((opcode.setsRegister() && registerA == reg) || (opcode.setsWideRegister() && registerA == reg - 1))

internal fun Instruction.isExactMethodRef(descriptor: String): Boolean = methodRefOrNull?.toString() == descriptor

internal fun Instruction.fieldRefIf(
    opcode: Opcode,
    owner: String? = null,
    type: String? = null,
    name: String? = null,
): FieldReference? = fieldRefOrNull?.takeIf {
    this.opcode == opcode &&
        (owner == null || it.definingClass == owner) &&
        (type == null || it.type == type) &&
        (name == null || it.name == name)
}

internal fun Instruction.methodRefIf(
    owner: String? = null,
    name: String? = null,
    params: List<String>? = null,
    returnType: String? = null,
): MethodReference? = methodRefOrNull?.takeIf {
    (owner == null || it.definingClass == owner) &&
        (name == null || it.name == name) &&
        (returnType == null || it.returnType == returnType) &&
        (params == null || it.parameterTypes.map { p -> p.toString() } == params)
}

internal fun List<Instruction>.buildCodeAddresses(): IntArray {
    var addr = 0
    return IntArray(size) { i -> addr.also { addr += this[i].codeUnits } }
}

internal fun List<Instruction>.resolveBranchTargetIndex(codeAddrs: IntArray, branchIdx: Int): Int? {
    val insn = this[branchIdx]
    val targetAddr = if (insn is BuilderOffsetInstruction) {
        insn.target.location.codeAddress
    } else {
        codeAddrs[branchIdx] + ((insn as? OffsetInstruction)?.codeOffset ?: return null)
    }
    return codeAddrs.indexOfFirst { it == targetAddr }.takeIf { it >= 0 }
}

internal fun List<Instruction>.findFieldReadName(
    owner: String,
    type: String,
    opcode: Opcode = Opcode.IGET_OBJECT,
    reversed: Boolean = false,
): String? = (if (reversed) asReversed() else this)
    .firstNotNullOfOrNull { it.fieldRefIf(opcode, owner, type)?.name }

// --- Method & ClassDef query helpers ---

internal val Method.isStatic: Boolean get() = AccessFlags.STATIC.isSet(accessFlags)
internal val Method.isPublic: Boolean get() = AccessFlags.PUBLIC.isSet(accessFlags)
internal val Method.isPrivate: Boolean get() = AccessFlags.PRIVATE.isSet(accessFlags)
internal val Method.isFinal: Boolean get() = AccessFlags.FINAL.isSet(accessFlags)
internal val Method.isAbstract: Boolean get() = AccessFlags.ABSTRACT.isSet(accessFlags)
internal val Method.isConcreteInstance: Boolean get() = !isStatic && !isAbstract
internal val Method.paramTypeList: List<String> get() = parameterTypes.map { it.toString() }
internal val Method.paramWordCount: Int get() = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
internal val Method.insns: List<Instruction> get() = implementation?.instructions?.toList().orEmpty()

internal fun Method.localRegisterCount(): Int =
    (implementation?.registerCount ?: return 0) - ((if (isStatic) 0 else 1) + paramWordCount)

internal fun Method.hasInstruction(predicate: (Instruction) -> Boolean): Boolean =
    implementation?.instructions?.any(predicate) == true

internal fun Method.containsString(needle: String): Boolean = hasInstruction { it.stringRefOrNull == needle }

internal fun Method.containsAllStrings(vararg needles: String): Boolean {
    val remaining = needles.toMutableSet()
    for (insn in implementation?.instructions ?: return false) {
        if (remaining.remove(insn.stringRefOrNull) && remaining.isEmpty()) return true
    }
    return false
}

internal fun Method.findStringIndex(needle: String, startInclusive: Int = 0, endExclusive: Int = Int.MAX_VALUE): Int? {
    val list = insns
    val end = minOf(endExclusive, list.size)
    return if (startInclusive < end) (startInclusive until end).firstOrNull { list[it].stringRefOrNull == needle } else null
}

internal fun Method.hasMethodCall(definingClass: String, methodName: String): Boolean =
    hasInstruction { it.methodRefIf(definingClass, methodName) != null }

internal fun Method.hasMethodDescriptor(descriptor: String): Boolean = hasInstruction { it.isExactMethodRef(descriptor) }

internal fun Method.hasMethodRefContaining(substring: String): Boolean =
    hasInstruction { (it as? ReferenceInstruction)?.reference?.toString()?.contains(substring) == true }

internal fun Method.matchesSig(
    name: String? = null,
    params: List<String>? = null,
    returnType: String? = null,
    static: Boolean? = null,
    public: Boolean? = null,
    abstract: Boolean? = null,
    final: Boolean? = null,
): Boolean =
    (name == null || this.name == name) &&
        (returnType == null || this.returnType == returnType) &&
        (static == null || isStatic == static) &&
        (public == null || isPublic == public) &&
        (abstract == null || isAbstract == abstract) &&
        (final == null || isFinal == final) &&
        (params == null || paramTypeList == params)

internal fun Method.referencesType(typeDescriptor: String): Boolean = hasInstruction { insn ->
    val ref = (insn as? ReferenceInstruction)?.reference
    (ref is TypeReference && ref.type == typeDescriptor) ||
        (ref is FieldReference && (ref.definingClass == typeDescriptor || ref.type == typeDescriptor)) ||
        (ref is MethodReference && ref.definingClass == typeDescriptor)
}

internal fun Method.returnVoidIndices(): List<Int> = insns.let { list ->
    list.indices.filter { list[it].opcode == Opcode.RETURN_VOID }
}

internal fun ClassDef.collectStrings(): Set<String> = buildSet {
    methods.forEach { m -> m.implementation?.instructions?.forEach { it.stringRefOrNull?.let(::add) } }
}

internal fun Set<String>.containsAllOf(vararg needles: String): Boolean = needles.all { it in this }

internal fun ClassDef.hasDumpableTag(tag: String): Boolean = methods.any {
    it.matchesSig("getDumpableTag", emptyList(), TYPE_STRING, static = false) && it.containsString(tag)
}

internal fun BytecodePatchContext.findFirstClass(predicate: (ClassDef) -> Boolean): ClassDef? {
    var found: ClassDef? = null
    classDefForEach { cls -> if (found == null && predicate(cls)) found = cls }
    return found
}

internal fun BytecodePatchContext.collectClasses(predicate: (ClassDef) -> Boolean): List<ClassDef> = buildList {
    classDefForEach { cls -> if (predicate(cls)) add(cls) }
}

internal fun BytecodePatchContext.findClassTypeByMethodStrings(vararg required: String): String? =
    findFirstClass { cls -> cls.methods.any { it.containsAllStrings(*required) } }?.type

internal fun BytecodePatchContext.findMethodWithStrings(vararg required: String): MutableMethod? =
    findClassTypeByMethodStrings(*required)?.let { type ->
        mutableClassDefBy(type).methods.firstOrNull { it.containsAllStrings(*required) }
    }

internal fun descriptorToJavaName(descriptor: String): String {
    require(descriptor.startsWith("L") && descriptor.endsWith(";")) { "Expected class descriptor, got $descriptor" }
    return descriptor.substring(1, descriptor.length - 1).replace('/', '.')
}

internal fun MutableMethod.requireImpl(label: String): MutableMethodImplementation =
    implementation ?: failPatch("$label has no implementation")

// --- Smali method wrapping & patch emission helpers ---

private fun MutableClass.createMutableMethod(
    name: String,
    params: List<MethodParameter>,
    returnType: String,
    accessFlags: Int,
    implementation: MethodImplementation?,
    annotations: Set<Annotation> = emptySet(),
    hiddenApiRestrictions: Set<HiddenApiRestriction> = emptySet(),
): MutableMethod = ImmutableMethod(
    type, name, params, returnType, accessFlags, annotations, hiddenApiRestrictions, implementation,
).toMutable()

private fun Method.plainParams(): List<ImmutableMethodParameter> =
    parameterTypes.map { ImmutableMethodParameter(it.toString(), emptySet(), null) }

internal fun MutableClass.renameToPrivateHelper(
    original: MutableMethod,
    helperName: String,
    accessFlags: Int = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
    copyMetadata: Boolean = false,
): MutableMethod {
    val renamed = createMutableMethod(
        name = helperName,
        params = if (copyMetadata) original.parameters else original.plainParams(),
        returnType = original.returnType,
        accessFlags = accessFlags,
        implementation = original.implementation,
        annotations = if (copyMetadata) original.annotations else emptySet(),
        hiddenApiRestrictions = if (copyMetadata) original.hiddenApiRestrictions else emptySet(),
    )
    methods.remove(original)
    methods.add(renamed)
    return renamed
}

internal fun MutableClass.wrapMethodWithHelper(
    original: MutableMethod,
    helperName: String,
    wrapperRegisters: Int,
    helperAccessFlags: Int = AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
    wrapperAccessFlags: Int = original.accessFlags,
    copyWrapperMetadata: Boolean = true,
    copyHelperMetadata: Boolean = false,
    withLabels: Boolean = false,
    body: String,
): Boolean {
    if (methods.any { it.name == helperName } || original.implementation == null) return false
    val origName = original.name
    val origReturn = original.returnType
    val origParams = if (copyWrapperMetadata) original.parameters.toList() else original.plainParams()
    val origAnnotations = if (copyWrapperMetadata) original.annotations.toSet() else emptySet()
    val origHidden = if (copyWrapperMetadata) original.hiddenApiRestrictions.toSet() else emptySet()

    renameToPrivateHelper(original, helperName, helperAccessFlags, copyMetadata = copyHelperMetadata)

    val wrapper = createMutableMethod(
        origName, origParams, origReturn, wrapperAccessFlags,
        MutableMethodImplementation(wrapperRegisters), origAnnotations, origHidden,
    )
    val trimmed = body.trimIndent()
    if (withLabels) wrapper.addInstructionsWithLabels(0, trimmed) else wrapper.addInstructions(0, trimmed)
    methods.add(wrapper)
    return true
}

internal fun MutableClass.replaceMethodBody(
    original: MutableMethod,
    registers: Int,
    accessFlags: Int = original.accessFlags,
    withLabels: Boolean = true,
    body: String,
) {
    val replaced = createMutableMethod(
        original.name, original.plainParams(), original.returnType, accessFlags,
        MutableMethodImplementation(registers),
    )
    methods.remove(original)
    val trimmed = body.trimIndent()
    if (withLabels) replaced.addInstructionsWithLabels(0, trimmed) else replaced.addInstructions(0, trimmed)
    methods.add(replaced)
}

internal fun MutableMethod.replaceReturnVoidsWithHook(hookSmali: String, errorMessage: String) {
    val returnIndices = returnVoidIndices()
    if (returnIndices.isEmpty()) failPatch(errorMessage)
    for (retIdx in returnIndices.asReversed()) {
        replaceInstruction(retIdx, hookSmali)
        addInstructions(retIdx + 1, "return-void")
    }
}

internal fun MutableMethod.prependGuardedHook(
    methodLabel: String,
    branchLabel: String,
    smali: String,
) {
    val firstInsn = requireImpl(methodLabel).instructions.firstOrNull()
        ?: failPatch("$methodLabel has no instructions")
    addInstructionsWithLabels(0, smali.trimIndent(), ExternalLabel(branchLabel, firstInsn))
}

internal fun invokeStaticSingle(regExpr: String, regIndex: Int, descriptor: String): String =
    if (regIndex <= 15) "invoke-static {$regExpr}, $descriptor"
    else "invoke-static/range {$regExpr .. $regExpr}, $descriptor"

internal fun ramblerFeaturePatch(
    name: String,
    description: String,
    feature: RamblerFeature,
    vararg extraDeps: Patch,
) = bytecodePatch(name = name, description = description, default = true) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(ramblerSharedExtensionPatch, ramblerSharedSettingsResourcePatch, *extraDeps)
    execute { RamblerPatchStateStore.state(this).selectedFeatures.add(feature) }
}

// --- XML DOM builder helpers ---

internal fun Document.element(
    tag: String,
    vararg androidAttrs: Pair<String, String>,
    block: Element.() -> Unit = {},
): Element = createElement(tag).apply {
    for ((k, v) in androidAttrs) setAndroidAttr(k, v)
    block()
}

internal fun Element.appendElement(
    tag: String,
    vararg androidAttrs: Pair<String, String>,
    block: Element.() -> Unit = {},
): Element = ownerDocument.element(tag, *androidAttrs, block = block).also(::appendChild)
