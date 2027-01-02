package app.ch4s3r.patches.myrecipebox

import com.android.tools.smali.dexlib2.Opcode

/** My Recipe Box (`fr.recettetek`), a RevenueCat-gated recipe manager. */
const val MY_RECIPE_BOX_APPLICATION = "Lfr/recettetek/MyApplication;"

/** The premium state holder nested beside the Application; the app keeps this name unminified. */
const val PREMIUM_STATE_HOLDER = "Lfr/recettetek/MyApplication\$a;"

/** Log line only emitted by the premium state setter, right below its `true` write. */
const val PREMIUM_SETTER_MARKER = "isPremium false ignored until purchase sync"

const val STATE_FLOW_FIELD_TYPE = "Lkotlinx/coroutines/flow/StateFlowImpl;"

const val FORCE_PREMIUM_PARAMETER_INSTRUCTION = "const/4 p1, 0x1"

const val FORCE_PREMIUM_INITIAL_VALUE_TEMPLATE = "sget-object v%s, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"

/**
 * A minimal view of a Dalvik instruction for the clinit scan: just what the scan looks at,
 * so the matching logic can be unit-tested without building dexlib2 instruction instances.
 */
data class ScannedInstruction(
    val opcode: Opcode,
    val registerA: Int,
    val reference: String?,
)

/** The type part of a `owner->name:type` field reference. */
fun fieldTypeOf(reference: String): String = reference.substringAfterLast(':')

/** The owner class part of a `owner->name:type` field reference. */
fun fieldOwnerOf(reference: String): String = reference.substringBefore("->")

/**
 * The premium state setter is the static `void (String, boolean)` on the state holder —
 * every premium update (RevenueCat refresh, purchase sync, debug simulation) flows through it.
 */
fun isPremiumStateSetter(parameterTypes: List<CharSequence>): Boolean =
    parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Z")

/**
 * Finds the index of the `const/4` feeding the premium StateFlow's initial value in the
 * Application's `<clinit>`. The class initializes two StateFlow fields; the premium one is
 * the first, seeded with a literal `0`, the other with `Boolean.FALSE` — so anchoring on the
 * literal-const shape picks the premium flow without depending on field or factory names.
 *
 * Expected shape: `const/4 vX, 0` → `invoke-static` → `move-result-object vX` → `sput-object vX`
 * into a `StateFlowImpl` field.
 */
fun findPremiumInitialStateConstIndex(instructions: List<ScannedInstruction>): Int? {
    instructions.forEachIndexed { index, instruction ->
        if (instruction.opcode != Opcode.SPUT_OBJECT) return@forEachIndexed
        val reference = instruction.reference ?: return@forEachIndexed
        if (fieldOwnerOf(reference) != MY_RECIPE_BOX_APPLICATION) return@forEachIndexed
        if (fieldTypeOf(reference) != STATE_FLOW_FIELD_TYPE) return@forEachIndexed

        val result = instructions.getOrNull(index - 1)
        val factory = instructions.getOrNull(index - 2)
        val initial = instructions.getOrNull(index - 3)
        if (result == null || factory == null || initial == null) return@forEachIndexed

        if (result.opcode == Opcode.MOVE_RESULT_OBJECT && result.registerA == instruction.registerA &&
            (factory.opcode == Opcode.INVOKE_STATIC || factory.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            initial.opcode == Opcode.CONST_4 && initial.registerA == instruction.registerA &&
            initial.reference == null
        ) {
            return index - 3
        }
    }
    return null
}