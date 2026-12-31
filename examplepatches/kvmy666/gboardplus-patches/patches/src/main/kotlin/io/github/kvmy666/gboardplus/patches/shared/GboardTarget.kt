package io.github.kvmy666.gboardplus.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Resolves the Gboard bytecode targets by shape, not by obfuscated name.
 *
 * Everything here is evaluated while the APK is patched, so it uses the patcher's global class
 * accessors. A resolver fails with a [PatchException] that names the counts it found instead of
 * silently picking one of several matches.
 */
object GboardTarget {
    const val INPUT_METHOD_SERVICE = "Landroid/inputmethodservice/InputMethodService;"
    const val LATIN_IME = "Lcom/android/inputmethod/latin/LatinIME;"
    const val EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
    const val VIEW = "Landroid/view/View;"
    const val INPUT_CONNECTION = "Landroid/view/inputmethod/InputConnection;"
    const val CONTEXT = "Landroid/content/Context;"
    const val STRING = "Ljava/lang/String;"
    const val ARRAYS_EQUALS = "Ljava/util/Arrays;->equals([B[B)Z"
    const val SHA_256 = "SHA-256"

    const val ON_START_INPUT_VIEW = "onStartInputView"
    const val SET_INPUT_VIEW = "setInputView"
    const val GET_CURRENT_INPUT_CONNECTION = "getCurrentInputConnection"
    const val CONSUMER_STRING = "APK is signed by unrecognized certificates: "

    /** A signature gate class and its `(Context, String)Z` gate method. */
    data class SignatureGateTarget(val classDef: ClassDef, val method: Method)

    /**
     * The single class directly extending InputMethodService that declares the final
     * `onStartInputView(EditorInfo, boolean)` override, after checking it sits directly below the
     * manifest IME class in the hierarchy and does not already declare the new overrides.
     */
    fun resolveImeClass(): ClassDef {
        val candidates = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.superclass == INPUT_METHOD_SERVICE && classDef.declaresImeOnStartInputView()) {
                candidates += classDef
            }
        }

        if (candidates.size != 1) {
            throw PatchException(
                "Expected 1 direct $INPUT_METHOD_SERVICE subclass declaring " +
                    "onStartInputView($EDITOR_INFO Z)V, found ${candidates.size}: " +
                    candidates.map { it.type }
            )
        }

        val candidate = candidates.single()

        // The manifest IME is LatinIME -> ... -> candidate -> InputMethodService.
        var current = classDefBy(LATIN_IME)
        val visited = mutableSetOf<String>()
        while (true) {
            if (!visited.add(current.type)) {
                throw PatchException("Superclass cycle while walking the IME hierarchy at ${current.type}")
            }
            val superclass = current.superclass
                ?: throw PatchException("${current.type} has no superclass")
            if (superclass == INPUT_METHOD_SERVICE) break

            current = classDefByOrNull(superclass)
                ?: throw PatchException("Could not resolve superclass $superclass of ${current.type}")
        }

        if (current.type != candidate.type) {
            throw PatchException(
                "Expected the IME class directly below $INPUT_METHOD_SERVICE to be ${candidate.type}, " +
                    "found ${current.type}"
            )
        }

        if (declaresMethod(candidate, SET_INPUT_VIEW, listOf(VIEW), "V")) {
            throw PatchException("${candidate.type} already declares $SET_INPUT_VIEW($VIEW)V")
        }
        if (declaresMethod(candidate, GET_CURRENT_INPUT_CONNECTION, emptyList(), INPUT_CONNECTION)) {
            throw PatchException(
                "${candidate.type} already declares $GET_CURRENT_INPUT_CONNECTION()$INPUT_CONNECTION"
            )
        }

        return candidate
    }

    /**
     * The single signature gate class: it has a static `(Context, String)Z` method calling
     * `Arrays.equals([B[B)Z`, a static `(Context, String)[B` digest method containing `SHA-256`,
     * and the class itself contains the `SHA-256` literal.
     */
    fun resolveSignatureGate(): SignatureGateTarget {
        val classes = mutableListOf<ClassDef>()
        val gateMethodsByClass = mutableMapOf<ClassDef, List<Method>>()

        classDefForEach { classDef ->
            if (!hasDigestMethod(classDef) || !containsStringLiteral(classDef, SHA_256)) return@classDefForEach

            val gateMethods = classDef.methods.filter { method ->
                method.isGateMethod()
            }
            if (gateMethods.isNotEmpty()) {
                classes += classDef
                gateMethodsByClass[classDef] = gateMethods
            }
        }

        if (classes.size != 1) {
            throw PatchException(
                "Expected 1 signature gate class, found ${classes.size}: " +
                    classes.map { it.type }
            )
        }

        val classDef = classes.single()
        val gateMethods = gateMethodsByClass.getValue(classDef)
        if (gateMethods.size != 1) {
            throw PatchException(
                "Expected 1 gate method ($CONTEXT $STRING)Z in ${classDef.type}, " +
                    "found ${gateMethods.size}: ${gateMethods.map { it.name }}"
            )
        }

        return SignatureGateTarget(classDef, gateMethods.single())
    }

    /**
     * If [classDef] declares [name] with exactly these parameter descriptors and this return type.
     * The access flags are not part of the descriptor.
     */
    fun declaresMethod(
        classDef: ClassDef,
        name: String,
        parameterTypes: List<String>,
        returnType: String,
    ): Boolean = classDef.methods.any { method ->
        method.name == name &&
            method.parameterTypes.map { it.toString() } == parameterTypes &&
            method.returnType == returnType
    }

    /** The JVM descriptor of [method], such as `name(I)V`. */
    fun methodSignature(method: Method): String =
        "${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"

    /** The JVM descriptor of a method reference instruction. */
    fun methodSignature(reference: MethodReference): String =
        "${reference.definingClass}->${reference.name}(" +
            "${reference.parameterTypes.joinToString("")})${reference.returnType}"

    /** If [method] calls the method named by the full smali [signature]. */
    fun containsMethodReference(method: Method, signature: String): Boolean =
        instructionsOf(method).any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference && methodSignature(reference) == signature
        }

    /** If [method] has a `const-string` instruction with exactly [value]. */
    fun containsStringLiteral(method: Method, value: String): Boolean =
        instructionsOf(method).any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is StringReference && reference.string == value
        }

    /** If any method of [classDef] has a `const-string` instruction with exactly [value]. */
    fun containsStringLiteral(classDef: ClassDef, value: String): Boolean =
        classDef.methods.any { method -> containsStringLiteral(method, value) }

    /**
     * If [classDef] has a static `(Context, String)[B` digest method containing the `SHA-256` literal.
     */
    fun hasDigestMethod(
        classDef: ClassDef,
        sha256Literal: String = SHA_256,
    ): Boolean =
        classDef.methods.any { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.parameterTypes.map { it.toString() } == listOf(CONTEXT, STRING) &&
                method.returnType == "[B" &&
                containsStringLiteral(method, sha256Literal)
        }

    private fun ClassDef.declaresImeOnStartInputView(): Boolean = methods.any { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.name == ON_START_INPUT_VIEW &&
            method.parameterTypes.map { it.toString() } == listOf(EDITOR_INFO, "Z") &&
            method.returnType == "V"
    }

    private fun Method.isGateMethod(): Boolean =
        AccessFlags.STATIC.isSet(accessFlags) &&
            parameterTypes.map { it.toString() } == listOf(CONTEXT, STRING) &&
            returnType == "Z" &&
            containsMethodReference(this, ARRAYS_EQUALS)

    private fun instructionsOf(method: Method): Iterable<Instruction> =
        method.implementation?.instructions ?: emptyList()
}
