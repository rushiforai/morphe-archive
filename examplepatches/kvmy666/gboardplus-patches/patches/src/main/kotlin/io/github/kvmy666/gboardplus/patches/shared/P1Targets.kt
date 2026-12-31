package io.github.kvmy666.gboardplus.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * P1 target resolution and ABI constants.
 *
 * This complements [GboardTarget] without changing it: the lifecycle patch needs a name-independent
 * IME resolver that tolerates the two overrides P0 already added, an application-`onCreate`
 * resolver, and instruction-index helpers shared by production and the shape test.
 *
 * All super signatures are written out in full so a mismatch names the exact call the patch
 * expected instead of an index.
 */
object P1Targets {
    const val INPUT_METHOD_SERVICE = "Landroid/inputmethodservice/InputMethodService;"
    const val APPLICATION = "Landroid/app/Application;"
    const val EDITOR_INFO = "Landroid/view/inputmethod/EditorInfo;"
    const val HILT_LATIN_APP = "Lcom/google/android/apps/inputmethod/latin/HiltLatinApp;"

    const val EXTENSION_HOOKS = "Lio/github/kvmy666/gboardplus/extension/ExtensionHooks;"

    const val ON_CREATE = "onCreate"
    const val ON_START_INPUT = "onStartInput"
    const val ON_UPDATE_SELECTION = "onUpdateSelection"
    const val ON_START_INPUT_VIEW = "onStartInputView"
    const val ON_FINISH_INPUT_VIEW = "onFinishInputView"

    // Super methods the insertions anchor on. The application super is resolved from the class
    // chain by [resolveApplicationOnCreate] (its immediate superclass is not Application).
    const val IMS_ON_START_INPUT =
        "$INPUT_METHOD_SERVICE->onStartInput($EDITOR_INFO" + "Z)V"
    const val IMS_ON_UPDATE_SELECTION =
        "$INPUT_METHOD_SERVICE->onUpdateSelection(IIIIII)V"
    const val IMS_ON_START_INPUT_VIEW =
        "$INPUT_METHOD_SERVICE->onStartInputView($EDITOR_INFO" + "Z)V"

    // ExtensionHooks ABI called by the insertions. The enter call runs at the first instruction,
    // while the parameter registers are still valid; the after call names no register.
    const val HOOK_ON_APP_ENTER =
        "$EXTENSION_HOOKS->onAppEnter($APPLICATION)V"
    const val HOOK_ON_APP_AFTER =
        "$EXTENSION_HOOKS->onAppAfter()V"
    const val HOOK_ON_START_INPUT_ENTER =
        "$EXTENSION_HOOKS->onStartInputEnter($INPUT_METHOD_SERVICE$EDITOR_INFO)V"
    const val HOOK_ON_START_INPUT_AFTER =
        "$EXTENSION_HOOKS->onStartInputAfter()V"
    const val HOOK_ON_UPDATE_SELECTION_ENTER =
        "$EXTENSION_HOOKS->onUpdateSelectionEnter($INPUT_METHOD_SERVICE)V"
    const val HOOK_ON_UPDATE_SELECTION_AFTER =
        "$EXTENSION_HOOKS->onUpdateSelectionAfter()V"
    const val HOOK_ON_START_INPUT_VIEW_ENTER =
        "$EXTENSION_HOOKS->onStartInputViewEnter($INPUT_METHOD_SERVICE$EDITOR_INFO)V"
    const val HOOK_ON_START_INPUT_VIEW_AFTER =
        "$EXTENSION_HOOKS->onStartInputViewAfter()V"
    const val HOOK_ON_FINISH_INPUT_VIEW_ENTER =
        "$EXTENSION_HOOKS->onFinishInputViewEnter($INPUT_METHOD_SERVICE)V"
    const val HOOK_ON_FINISH_INPUT_VIEW_AFTER =
        "$EXTENSION_HOOKS->onFinishInputViewAfter()V"

    /**
     * The single direct [INPUT_METHOD_SERVICE] subclass that declares the final
     * `onStartInputView(EditorInfo, boolean)V`, verified to sit directly below the manifest IME
     * class.
     *
     * Unlike [GboardTarget.resolveImeClass] this does not reject the two overrides P0 adds: by
     * name order the lifecycle patch runs after the IME overrides patch, so those methods must already be
     * present and are irrelevant to lifecycle insertion.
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
        var current = classDefBy(GboardTarget.LATIN_IME)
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

        return candidate
    }

    /** The mutable application `onCreate()V` and the super signature the insertion follows. */
    data class ApplicationOnCreateTarget(
        val classDef: MutableClass,
        val method: MutableMethod,
        val superSignature: String,
    )

    /**
     * Resolve the application class that declares the final `onCreate()V` whose super call is its
     * own superclass's `onCreate()V`, starting at the manifest-fixed Hilt application class.
     *
     * The returned method is mutable, so the caller inserts the hook call after the super. The
     * super signature is derived from the chain, never hardcoded to the obfuscated name.
     */
    fun resolveApplicationOnCreate(): ApplicationOnCreateTarget {
        var current = classDefBy(HILT_LATIN_APP)
        val visited = mutableSetOf<String>()

        while (true) {
            if (!visited.add(current.type)) {
                throw PatchException("Superclass cycle while walking the application hierarchy at ${current.type}")
            }
            val superclass = current.superclass
                ?: throw PatchException("${current.type} has no superclass")
            val expectedSuper = "$superclass->onCreate()V"

            val onCreate = current.methods.firstOrNull { method ->
                method.name == ON_CREATE &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V" &&
                    !AccessFlags.STATIC.isSet(method.accessFlags) &&
                    AccessFlags.FINAL.isSet(method.accessFlags) &&
                    GboardTarget.containsMethodReference(method, expectedSuper)
            }
            if (onCreate != null) {
                val mutable = mutableClassDefBy(current)
                val mutableOnCreate = mutable.methods.firstOrNull { method ->
                    method.name == onCreate.name &&
                        method.parameterTypes.map { it.toString() } ==
                        onCreate.parameterTypes.map { it.toString() } &&
                        method.returnType == onCreate.returnType
                } ?: throw PatchException(
                    "Could not find ${current.type}->$ON_CREATE()V after making it mutable"
                )
                return ApplicationOnCreateTarget(mutable, mutableOnCreate, expectedSuper)
            }

            current = classDefByOrNull(superclass)
                ?: throw PatchException("Could not resolve superclass $superclass of ${current.type}")
        }
    }

    /** The 0-based instruction index of the call to [expectedSignature]. Fails on none or many. */
    fun superCallIndex(method: Method, expectedSignature: String): Int =
        superCallIndex(method.implementation?.instructions ?: emptyList(), expectedSignature)

    fun superCallIndex(instructions: Iterable<Instruction>, expectedSignature: String): Int {
        var found = -1
        var index = 0
        for (instruction in instructions) {
            val reference = (instruction as? ReferenceInstruction)?.reference
            if (reference is MethodReference &&
                GboardTarget.methodSignature(reference) == expectedSignature
            ) {
                if (found >= 0) {
                    throw PatchException(
                        "Found more than one call to $expectedSignature at $found and $index"
                    )
                }
                found = index
            }
            index++
        }
        if (found < 0) throw PatchException("Found no call to $expectedSignature")
        return found
    }

    /** The 0-based indices of every `return-void` in the method, in order. */
    fun returnVoidIndices(method: Method): List<Int> =
        returnVoidIndices(method.implementation?.instructions ?: emptyList())

    fun returnVoidIndices(instructions: Iterable<Instruction>): List<Int> {
        val indices = mutableListOf<Int>()
        var index = 0
        for (instruction in instructions) {
            if (instruction.opcode == Opcode.RETURN_VOID) indices += index
            index++
        }
        return indices
    }

    /**
     * The index a call should be inserted at so it runs immediately after [superIndex], skipping
     * a `move-result*` the super may produce.
     */
    fun afterResultIndex(method: Method, superIndex: Int): Int {
        val instructions = method.implementation?.instructions?.toList() ?: emptyList()
        var index = superIndex + 1
        if (index < instructions.size) {
            val opcode = instructions[index].opcode
            if (opcode == Opcode.MOVE_RESULT ||
                opcode == Opcode.MOVE_RESULT_WIDE ||
                opcode == Opcode.MOVE_RESULT_OBJECT
            ) {
                index++
            }
        }
        return index
    }

    private fun ClassDef.declaresImeOnStartInputView(): Boolean = methods.any { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.name == ON_START_INPUT_VIEW &&
            method.parameterTypes.map { it.toString() } == listOf(EDITOR_INFO, "Z") &&
            method.returnType == "V"
    }
}

/**
 * How an after call is placed.
 *
 * [SUPER] inserts immediately after the measured `invoke-super`; [RETURNS] inserts before every
 * `return-void` (Gboard's `onFinishInputView` has no super call).
 */
enum class P1AfterKind { SUPER, RETURNS }

/** Which class declares the hook method. */
enum class P1TargetKind { IME, APPLICATION }

/** One lifecycle hook: the method it belongs to and the two ExtensionHooks calls it inserts. */
data class P1PlanRow(
    val target: P1TargetKind,
    val methodName: String,
    val parameterTypes: List<String>,
    val returnType: String,
    val expectedSuper: String?,
    val entryCall: String,
    val afterCall: String,
    val afterKind: P1AfterKind,
    val entryRegisters: String,
)

/**
 * The five P1 lifecycle insertions. Production (`P1LifecyclePatch`) and the tests read this same
 * list, so a new hook cannot be added to one side only.
 *
 * Every entry call uses `invoke-static/range` over parameter registers at instruction 0; every
 * after call is `invoke-static {}` with no operands. H5 has two `return-void` sites, so the list
 * expands to six after calls in the artifact.
 */
val P1_PLAN: List<P1PlanRow> = listOf(
    P1PlanRow(
        target = P1TargetKind.APPLICATION,
        methodName = P1Targets.ON_CREATE,
        parameterTypes = emptyList(),
        returnType = "V",
        // Resolved from the application class chain, not the Application framework class.
        expectedSuper = null,
        entryCall = P1Targets.HOOK_ON_APP_ENTER,
        afterCall = P1Targets.HOOK_ON_APP_AFTER,
        afterKind = P1AfterKind.SUPER,
        entryRegisters = "{p0 .. p0}",
    ),
    P1PlanRow(
        target = P1TargetKind.IME,
        methodName = P1Targets.ON_START_INPUT,
        parameterTypes = listOf(P1Targets.EDITOR_INFO, "Z"),
        returnType = "V",
        expectedSuper = P1Targets.IMS_ON_START_INPUT,
        entryCall = P1Targets.HOOK_ON_START_INPUT_ENTER,
        afterCall = P1Targets.HOOK_ON_START_INPUT_AFTER,
        afterKind = P1AfterKind.SUPER,
        entryRegisters = "{p0 .. p1}",
    ),
    P1PlanRow(
        target = P1TargetKind.IME,
        methodName = P1Targets.ON_UPDATE_SELECTION,
        parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
        returnType = "V",
        expectedSuper = P1Targets.IMS_ON_UPDATE_SELECTION,
        entryCall = P1Targets.HOOK_ON_UPDATE_SELECTION_ENTER,
        afterCall = P1Targets.HOOK_ON_UPDATE_SELECTION_AFTER,
        afterKind = P1AfterKind.SUPER,
        entryRegisters = "{p0 .. p0}",
    ),
    P1PlanRow(
        target = P1TargetKind.IME,
        methodName = P1Targets.ON_START_INPUT_VIEW,
        parameterTypes = listOf(P1Targets.EDITOR_INFO, "Z"),
        returnType = "V",
        expectedSuper = P1Targets.IMS_ON_START_INPUT_VIEW,
        entryCall = P1Targets.HOOK_ON_START_INPUT_VIEW_ENTER,
        afterCall = P1Targets.HOOK_ON_START_INPUT_VIEW_AFTER,
        afterKind = P1AfterKind.SUPER,
        entryRegisters = "{p0 .. p1}",
    ),
    P1PlanRow(
        target = P1TargetKind.IME,
        methodName = P1Targets.ON_FINISH_INPUT_VIEW,
        parameterTypes = listOf("Z"),
        returnType = "V",
        expectedSuper = null,
        entryCall = P1Targets.HOOK_ON_FINISH_INPUT_VIEW_ENTER,
        afterCall = P1Targets.HOOK_ON_FINISH_INPUT_VIEW_AFTER,
        afterKind = P1AfterKind.RETURNS,
        entryRegisters = "{p0 .. p0}",
    ),
)

/** The two smali insertion shapes; the only place the register syntax is written. */
object P1Insertions {
    /** Entry call over the still-valid parameter registers, as smali text. */
    fun entry(call: String, registers: String): String = "invoke-static/range $registers, $call"

    /** No-argument after call; names no register so it cannot read a clobbered parameter. */
    fun after(call: String): String = "invoke-static {}, $call"
}
