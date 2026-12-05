package dev.utaa.linimal.patches.util

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

import java.util.Optional
import java.util.WeakHashMap

private const val SKIP_TO_GROUP_END_MARKER = "No nodes can be emitted before calling skipAndEndGroup"
private const val CREATE_NODE_MARKER = "createNode() can only be called when inserting"
private const val RECOMPOSE_MARKER = "Compose:recompose"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"

/**
 * Compose の Composer 周辺（`Composer` / `ComposerImpl` / 各種メソッドと `Function0`・`Function2`）の
 * 最小セット。`ComposerImpl` 単体から解決でき、全 DEX 走査を必要としません。
 */
internal interface ComposeCoreRuntimeTypes {
    val composer: String
    val composerImpl: String
    val shouldExecuteMethod: String
    val skipToGroupEndMethod: String
    val endRestartGroupMethod: String
    val endRestartGroupResult: String
    val function0: String
    val function2: String
}

private data class ComposeCoreRuntimeTypesImpl(
    override val composer: String,
    override val composerImpl: String,
    override val shouldExecuteMethod: String,
    override val skipToGroupEndMethod: String,
    override val endRestartGroupMethod: String,
    override val endRestartGroupResult: String,
    override val function0: String,
    override val function2: String,
) : ComposeCoreRuntimeTypes

/**
 * 難読化された Jetpack Compose / Kotlin 関数型の拡張セット（最小セット + `Modifier`・`Function1`・`Function3`）。
 *
 * <p>LINE 26.16.0 以降では Compose と Kotlin 標準ライブラリも難読化されるため、
 * `Lj3/d1;` のような短い名前を各パッチへ直書きせず、不変な文字列と型構造から実行時に導出します。</p>
 */
internal data class ComposeRuntimeTypes(
    override val composer: String,
    override val composerImpl: String,
    override val shouldExecuteMethod: String,
    override val skipToGroupEndMethod: String,
    override val endRestartGroupMethod: String,
    override val endRestartGroupResult: String,
    val modifier: String,
    override val function0: String,
    val function1: String,
    override val function2: String,
    val function3: String,
) : ComposeCoreRuntimeTypes

/**
 * Kotlin coroutine の `@DebugMetadata` を、アノテーション型名（難読化される）に依存せず
 * 要素名 `c`（クラス名）・`f`（ファイル名）・`m`（メソッド名）で照合します。
 */
internal fun hasDebugMetadata(
    annotations: Iterable<Annotation>,
    sourceFile: String? = null,
    classNameEquals: String? = null,
    classNameContains: String? = null,
    classNameStartsWith: String? = null,
    methodName: String? = null,
): Boolean = annotations.any { annotation ->
    val declaringClass = annotation.stringElement("c") ?: return@any false
    val file = annotation.stringElement("f")
    val method = annotation.stringElement("m")
    // DebugMetadata には c に加えて f か m の文字列要素が揃います。
    if (file == null && method == null) {
        return@any false
    }
    (sourceFile == null || file == sourceFile) &&
        (classNameEquals == null || declaringClass == classNameEquals) &&
        (classNameContains == null || declaringClass.contains(classNameContains)) &&
        (classNameStartsWith == null || declaringClass.startsWith(classNameStartsWith)) &&
        (methodName == null || method == methodName)
}

internal fun hasDebugMetadata(
    classDef: ClassDef,
    sourceFile: String? = null,
    classNameEquals: String? = null,
    classNameContains: String? = null,
    classNameStartsWith: String? = null,
    methodName: String? = null,
): Boolean = hasDebugMetadata(
    annotations = classDef.annotations,
    sourceFile = sourceFile,
    classNameEquals = classNameEquals,
    classNameContains = classNameContains,
    classNameStartsWith = classNameStartsWith,
    methodName = methodName,
)

private fun Annotation.stringElement(name: String): String? =
    elements.firstOrNull { it.name == name }?.value.let { it as? StringEncodedValue }?.value

private val skipToGroupEndFingerprint = Fingerprint(
    returnType = VOID,
    parameters = emptyList(),
    strings = listOf(SKIP_TO_GROUP_END_MARKER),
)

private val composeCoreCache = WeakHashMap<BytecodePatchContext, Optional<ComposeCoreRuntimeTypes>>()
private val composeFullCache = WeakHashMap<BytecodePatchContext, Optional<ComposeRuntimeTypes>>()

/**
 * `ComposerImpl` 単体から解決できる最小セットを導出し、`BytecodePatchContext` 単位でメモ化します。
 * `Modifier` や `Function3` の変化に影響されません。
 */
internal fun BytecodePatchContext.resolveComposeCoreRuntimeTypes(): ComposeCoreRuntimeTypes? {
    synchronized(composeCoreCache) {
        composeCoreCache[this]?.let { return it.orElse(null) }
    }
    val resolved = computeComposeCoreRuntimeTypes()
    synchronized(composeCoreCache) {
        composeCoreCache[this] = Optional.ofNullable(resolved)
    }
    return resolved
}

private fun BytecodePatchContext.computeComposeCoreRuntimeTypes(): ComposeCoreRuntimeTypes? {
    val skipMatch = skipToGroupEndFingerprint.matchAllOrNull().orEmpty().singleOrNull() ?: return null
    val composerImplClass = skipMatch.originalClassDef
    val composerImpl = composerImplClass.type
    val skipToGroupEndMethod = skipMatch.originalMethod.name

    val composer = resolveComposerInterface(composerImplClass) { classDefByOrNull(it) } ?: return null
    val shouldExecuteMethod = resolveShouldExecuteMethod(composerImplClass) ?: return null
    val endRestartGroup = resolveEndRestartGroupMethod(composerImplClass) ?: return null
    val function0 = resolveFunction0(composerImplClass) ?: return null
    val function2 = resolveFunction2(composerImplClass) ?: return null

    return ComposeCoreRuntimeTypesImpl(
        composer = composer,
        composerImpl = composerImpl,
        shouldExecuteMethod = shouldExecuteMethod,
        skipToGroupEndMethod = skipToGroupEndMethod,
        endRestartGroupMethod = endRestartGroup.first,
        endRestartGroupResult = endRestartGroup.second,
        function0 = function0,
        function2 = function2,
    )
}

/**
 * 対象 DEX から Compose / Kotlin 関数型の難読化名を一意に導出し、`BytecodePatchContext` 単位でメモ化します。
 * 1 つでも一意に定まらない場合は null を返し、呼び出し側のパッチは何も変更しません。
 */
internal fun BytecodePatchContext.resolveComposeRuntimeTypes(): ComposeRuntimeTypes? {
    synchronized(composeFullCache) {
        composeFullCache[this]?.let { return it.orElse(null) }
    }
    val resolved = computeComposeRuntimeTypes()
    synchronized(composeFullCache) {
        composeFullCache[this] = Optional.ofNullable(resolved)
    }
    return resolved
}

private fun BytecodePatchContext.computeComposeRuntimeTypes(): ComposeRuntimeTypes? {
    val core = resolveComposeCoreRuntimeTypes() ?: return null
    val kotlinFunctionBase = classDefByOrNull(core.function0)?.interfaces?.singleOrNull() ?: return null

    val modifierCandidates = mutableListOf<Pair<String, String>>()
    val function3Candidates = mutableListOf<String>()
    classDefForEach { classDef ->
        if (!AccessFlags.INTERFACE.isSet(classDef.accessFlags)) return@classDefForEach
        matchModifierInterface(classDef, core.function2)?.let { function1 ->
            modifierCandidates += classDef.type to function1
        }
        if (isFunctionInterface(classDef, kotlinFunctionBase, arity = 3)) {
            function3Candidates += classDef.type
        }
    }
    val (modifier, function1) = modifierCandidates.singleOrNull() ?: return null
    val function3 = function3Candidates.singleOrNull() ?: return null

    return ComposeRuntimeTypes(
        composer = core.composer,
        composerImpl = core.composerImpl,
        shouldExecuteMethod = core.shouldExecuteMethod,
        skipToGroupEndMethod = core.skipToGroupEndMethod,
        endRestartGroupMethod = core.endRestartGroupMethod,
        endRestartGroupResult = core.endRestartGroupResult,
        modifier = modifier,
        function0 = core.function0,
        function1 = function1,
        function2 = core.function2,
        function3 = function3,
    )
}

internal fun resolveComposerInterface(
    composerImplClass: ClassDef,
    classLookup: (String) -> ClassDef?,
): String? {
    val direct = composerImplClass.interfaces.singleOrNull()
    val candidate = direct ?: composerImplClass.superclass?.let(classLookup)?.interfaces?.singleOrNull() ?: return null
    val candidateDef = classLookup(candidate) ?: return null
    return candidate.takeIf { AccessFlags.INTERFACE.isSet(candidateDef.accessFlags) }
}

internal fun resolveShouldExecuteMethod(composerImplClass: ClassDef): String? =
    composerImplClass.methods
        .filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == BOOLEAN &&
                method.parameterTypes.map(CharSequence::toString) == listOf(INT, BOOLEAN)
        }
        .singleOrNull()
        ?.name

internal fun resolveEndRestartGroupMethod(composerImplClass: ClassDef): Pair<String, String>? {
    val candidates = composerImplClass.methods.filter { method ->
        if (
            AccessFlags.STATIC.isSet(method.accessFlags) ||
            method.parameterTypes.isNotEmpty() ||
            !method.returnType.startsWith("L") ||
            method.returnType.startsWith("Ljava/")
        ) {
            return@filter false
        }
        val instructions = method.implementation?.instructions?.toList().orEmpty()
        val callsArrayListIsEmpty = instructions.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == ARRAY_LIST &&
                ref.name == "isEmpty" &&
                ref.parameterTypes.isEmpty() &&
                ref.returnType == BOOLEAN
        }
        val writesResultIntField = instructions.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IPUT &&
                ref?.definingClass == method.returnType &&
                ref.type == INT
        }
        callsArrayListIsEmpty && writesResultIntField
    }
    return candidates.singleOrNull()?.let { it.name to it.returnType }
}

internal fun resolveFunction0(composerImplClass: ClassDef): String? =
    composerImplClass.methods
        .filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == VOID &&
                method.parameterTypes.size == 1 &&
                method.hasStringConstant(CREATE_NODE_MARKER)
        }
        .singleOrNull()
        ?.parameterTypes
        ?.single()
        ?.toString()

internal fun resolveFunction2(composerImplClass: ClassDef): String? =
    composerImplClass.methods
        .filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.returnType == VOID &&
                method.parameterTypes.size == 2 &&
                method.hasStringConstant(RECOMPOSE_MARKER)
        }
        .singleOrNull()
        ?.parameterTypes
        ?.get(1)
        ?.toString()

/**
 * `androidx.compose.ui.Modifier` の 3 メソッド構成 `(Self)Self`, `(Object, Function2)Object`
 * （R8 の引数並替えで `(Function2, Object)Object` になる場合を含む）, `(Function1)Z`
 * に一致するか判定し、一致すれば `Function1` の型名を返します。
 */
internal fun matchModifierInterface(classDef: ClassDef, function2Type: String): String? {
    if (!AccessFlags.INTERFACE.isSet(classDef.accessFlags) || classDef.type.startsWith("Ljava/")) {
        return null
    }
    val methods = classDef.virtualMethods.toList()
    if (methods.size != 3) return null
    val hasThen = methods.count { method ->
        method.returnType == classDef.type &&
            method.parameterTypes.map(CharSequence::toString) == listOf(classDef.type)
    } == 1
    val hasFoldIn = methods.count { method ->
        val params = method.parameterTypes.map(CharSequence::toString)
        method.returnType == OBJECT &&
            (params == listOf(OBJECT, function2Type) || params == listOf(function2Type, OBJECT))
    } == 1
    val anyMethod = methods.singleOrNull { method ->
        method.returnType == BOOLEAN &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString().startsWith("L") &&
            !method.parameterTypes[0].toString().startsWith("Ljava/")
    }
    if (!hasThen || !hasFoldIn || anyMethod == null) return null
    return anyMethod.parameterTypes[0].toString()
}

internal fun isFunctionInterface(classDef: ClassDef, kotlinFunctionBase: String, arity: Int): Boolean {
    if (
        !AccessFlags.INTERFACE.isSet(classDef.accessFlags) ||
        kotlinFunctionBase !in classDef.interfaces
    ) {
        return false
    }
    val method = classDef.virtualMethods.singleOrNull() ?: return false
    return method.returnType == OBJECT &&
        method.parameterTypes.size == arity &&
        method.parameterTypes.all { it.toString() == OBJECT }
}

private fun Method.hasStringConstant(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true
