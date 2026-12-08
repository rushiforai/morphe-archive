package app.onlynazril.patches.tiktok.featureflags

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.findMutableMethodOf
import app.onlynazril.patches.shared.Constants.COMPATIBILITY_TIKTOK
import app.onlynazril.patches.tiktok.shared.freeRegistersUpTo
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Feature flags"
private const val FEATURE_FLAGS = "Lapp/onlynazril/extension/tiktok/flags/FeatureFlags;"

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val CLASS = "Ljava/lang/Class;"

/**
 * One getter of TikTok's AB class. The parameters and the key's position are what identify it; the
 * class name and the method names change every build.
 */
private data class Shape(val returnType: String, val params: List<String>, val keyIndex: Int)

private val BOOLEAN = Shape("Z", listOf("I", STRING, "Z", "Z"), 1)
private val INT = Shape("I", listOf("I", "I", STRING, "Z"), 2)
private val LONG = Shape("J", listOf("I", "J", STRING, "Z"), 2)
private val FLOAT = Shape("F", listOf("I", STRING, "Z", "F"), 1)
private val DOUBLE = Shape("D", listOf("D", "I", STRING, "Z"), 2)
private val STRING_GETTER = Shape(STRING, listOf("I", STRING, STRING, "Z"), 1)

/** All six typed getters together name the AB class; the raw getter is not needed for the hook. */
private val AB_SHAPES = listOf(BOOLEAN, INT, LONG, FLOAT, DOUBLE, STRING_GETTER)

/**
 * The helper that answers one return type, and how its result lands back in the method.
 *
 * A long or a double comes back in a register pair and needs `move-result-wide`; an object needs
 * `move-result-object`. Both are read off the descriptor rather than written down per call site.
 */
private class Hook(val method: String, private val descriptor: String) {
    val wide: Boolean get() = descriptor.endsWith("J") || descriptor.endsWith("D")
    val objectResult: Boolean get() = descriptor.endsWith(";")
    val target: String get() = "$FEATURE_FLAGS->$method$descriptor"
    val result: String
        get() = when {
            wide -> "move-result-wide"
            objectResult -> "move-result-object"
            else -> "move-result"
        }
}

private val HOOK_FOR = mapOf(
    "Z" to Hook("overrideBoolean", "(Ljava/lang/String;Z)Z"),
    "I" to Hook("overrideInt", "(Ljava/lang/String;I)I"),
    "J" to Hook("overrideLong", "(Ljava/lang/String;J)J"),
    "F" to Hook("overrideFloat", "(Ljava/lang/String;F)F"),
    "D" to Hook("overrideDouble", "(Ljava/lang/String;D)D"),
    STRING to Hook("overrideString", "($STRING$STRING)$STRING"),
    OBJECT to Hook("overrideObject", "($STRING$OBJECT)$OBJECT"),
)

/**
 * Two getters the general rule cannot reach: a default value before the key, and a key followed by
 * a default string. Both are still flags; only the key's position needs writing down.
 */
private val EXTRA_SHAPES = listOf(
    Shape(OBJECT, listOf(CLASS, OBJECT, STRING, "Z"), 2),
    Shape(STRING, listOf("I", "I", STRING, STRING, "Z"), 2),
)

/**
 * Whether a method is one more getter of the same class, and where its key is.
 *
 * Beside the six typed getters the class answers flags through other shapes: a string key with no
 * int, an extra boolean, and values returned as a parsed `Object`. The rule is one `String`
 * parameter that is not preceded by a stored value, plus a return type one of the helpers handles.
 * [EXTRA_SHAPES] lists the two that break the rule, which is why they are written down.
 *
 * A method that takes a value before the key is a setter returning the previous value; it is left
 * alone, because replacing that answer would confuse the store rather than override a flag.
 */
private fun extraShapeOf(method: Method): Shape? {
    if (AccessFlags.STATIC.isSet(method.accessFlags)) return null
    if (method.returnType !in HOOK_FOR) return null
    val params = method.parameterTypes.map(CharSequence::toString)
    if (params.count { it == STRING } != 1) return null
    val key = params.indexOf(STRING)
    if (params.take(key).any { it.startsWith("L") && it != CLASS }) return null
    if (params.count { it == CLASS } > 1) return null
    return Shape(method.returnType, params, key)
}

private val RETURNS = setOf(Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)

/**
 * Overrides TikTok's AB feature flags from the Tweaks screen and records every flag the app reads.
 *
 * The getters are hooked at their `return`, not at their entry: the app's own value is already in a
 * register there, so the override only replaces it and nothing has to be recomputed. A class is the
 * AB class when it carries one getter of every type; the names are never written down.
 *
 * Off by default. Without an override every getter returns the app's own answer.
 */
@Suppress("unused")
val tiktokFeatureFlagsPatch = bytecodePatch(
    name = "Feature flags",
    description = "Override TikTok's AB flags from the Tweaks screen and list every flag the app " +
        "reads. Off by default; a flag without an override keeps the app's own value.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)

    extendWith("extensions/tiktok.mpe")

    execute {
        var classes = 0
        classDefForEach { classDef ->
            val present = classDef.methods
                .filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
                .flatMap { method -> AB_SHAPES.filter { method.matches(it) } }
                .toSet()
            if (!present.containsAll(AB_SHAPES)) return@classDefForEach

            val mutableClass = mutableClassDefBy(classDef.type)
            AB_SHAPES.forEach { shape ->
                val method = classDef.methods.singleOrNull { it.matches(shape) }
                    ?: throw PatchException(
                        "$PATCH: expected one ${shape.returnType} getter on ${classDef.type}.",
                    )
                hookReturns(
                    mutableClass.findMutableMethodOf(method),
                    method,
                    shape,
                    HOOK_FOR.getValue(shape.returnType),
                )
            }

            // Every remaining getter of the class, whatever its shape, as long as a helper can
            // answer its type. The named extras come first: their bodies are what the general rule
            // cannot describe.
            classDef.methods.forEach { method ->
                if (AB_SHAPES.any { method.matches(it) }) return@forEach
                val shape = EXTRA_SHAPES.firstOrNull { method.matches(it) }
                    ?: extraShapeOf(method)
                    ?: return@forEach
                val hook = HOOK_FOR[method.returnType] ?: return@forEach
                hookReturns(mutableClass.findMutableMethodOf(method), method, shape, hook)
            }
            classes++
        }
        if (classes == 0) {
            throw PatchException("$PATCH: TikTok's AB class was not found.")
        }
    }
}

private fun Method.matches(shape: Shape): Boolean =
    !AccessFlags.STATIC.isSet(accessFlags) &&
        returnType == shape.returnType &&
        parameterTypes.map(CharSequence::toString) == shape.params

private fun hookReturns(mutable: MutableMethod, method: Method, shape: Shape, hook: Hook) {
    val implementation = method.implementation
        ?: throw PatchException("$PATCH: ${method.name} has no body.")
    val key = keyRegister(method, shape)
    val returns = implementation.instructions
        .withIndex()
        .filter { (_, instruction) -> instruction.opcode in RETURNS }
        .toList()
    if (returns.isEmpty()) {
        throw PatchException("$PATCH: ${method.name} has no return.")
    }
    // From the end, so an earlier index stays valid.
    returns.asReversed().forEach { (index, instruction) ->
        val value = (instruction as OneRegisterInstruction).registerA
        mutable.addInstructions(index, mutable.replaceValue(index, key, value, hook))
    }
}

/**
 * The instructions that hand one return value through the override, inserted at [index].
 *
 * When the key and the value already fit a four-bit invoke this is that plain call and nothing
 * else. Otherwise both are copied into spare registers first. A return is terminal, so every local
 * is dead there and the copies cannot lose anything the host still needs; the registers still come
 * from the free-register search rather than from a number, and a wide value is placed on an
 * even-aligned pair because dex requires one.
 */
private fun MutableMethod.replaceValue(index: Int, key: Int, value: Int, hook: Hook): String {
    val width = if (hook.wide) 2 else 1
    if (key <= 15 && value + width - 1 <= 15) {
        // A wide value occupies two registers, and a four-bit invoke has to name both of them:
        // listing only its first names one argument where the method takes two, which the verifier
        // rejects for the whole class (the `ls4/m` VerifyError).
        val args = if (hook.wide) "v$key, v$value, v${value + 1}" else "v$key, v$value"
        return "invoke-static {$args}, ${hook.target}\n${hook.result} v$value"
    }

    val busy = (listOf(key) + (0 until width).map { value + it }).toIntArray()
    val spare = freeRegistersUpTo(PATCH, index, 8, *busy)
    if (hook.wide) {
        val pair = spare.firstOrNull { candidate ->
            candidate % 2 == 0 && (candidate + 1) in spare
        } ?: throw PatchException(
            "$PATCH: ${name} has no free even-aligned register pair for ${hook.method}.",
        )
        val keyScratch = spare.firstOrNull { it <= 15 && it != pair && it != pair + 1 }
            ?: throw PatchException("$PATCH: ${name} has no free low register for ${hook.method}.")
        return """
            move/from16 v$keyScratch, v$key
            move-wide/from16 v$pair, v$value
            invoke-static {v$keyScratch, v$pair, v${pair + 1}}, ${hook.target}
            ${hook.result} v$pair
            move-wide/from16 v$value, v$pair
        """.trimIndent()
    }

    // v0 carries the key into the four-bit invoke, so it cannot also hold the saved value.
    val scratch = spare.firstOrNull { it in 1..15 && it != key }
        ?: throw PatchException("$PATCH: ${name} has no free low register for ${hook.method}.")
    // A reference is moved with the opcode that tells the runtime it is one.
    val move = if (hook.objectResult) "move-object/from16" else "move/from16"
    return """
        $move v$scratch, v$value
        move/from16 v0, v$key
        invoke-static {v0, v$scratch}, ${hook.target}
        ${hook.result} v$scratch
        $move v$value, v$scratch
    """.trimIndent()
}

/** The key's register: the first parameter sits at registerCount - parameter registers. */
private fun keyRegister(method: Method, shape: Shape): Int {
    fun width(type: String) = if (type == "J" || type == "D") 2 else 1
    val paramRegisters = shape.params.sumOf(::width)
    val firstParam = method.implementation!!.registerCount - paramRegisters
    val offset = shape.params.take(shape.keyIndex).sumOf(::width)
    return firstParam + offset
}
