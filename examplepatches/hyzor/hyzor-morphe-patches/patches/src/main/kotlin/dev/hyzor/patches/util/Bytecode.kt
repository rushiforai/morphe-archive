package dev.hyzor.patches.util

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/**
 * Replace the body of a boolean getter with `return value`.
 *
 * Emitted at index 0, so the original body stays behind the `return` and is simply
 * never reached. `const/4 v0` is valid even on a getter that declares no local
 * registers (`registers_size == ins_size`): register 0 is then `this`, which is
 * harmless to clobber because we return immediately.
 *
 * @throws IllegalArgumentException if the method does not return `Z`.
 */
fun MutableMethod.returnEarly(value: Boolean) {
    require(returnType == "Z") {
        "returnEarly(Boolean) requires a Z return type, was $returnType on $name"
    }

    addInstructions(
        0,
        """
            const/4 v0, ${if (value) "0x1" else "0x0"}
            return v0
        """.trimIndent(),
    )
}

/**
 * Replace the body of a void method with `return-void`.
 *
 * @throws IllegalArgumentException if the method does not return `V`.
 */
fun MutableMethod.returnEarlyVoid() {
    require(returnType == "V") {
        "returnEarlyVoid() requires a V return type, was $returnType on $name"
    }

    addInstructions(0, "return-void")
}

/**
 * Replace the body of a reference-returning method with `return null`.
 *
 * Leaves the rest of the original body unreachable, so the callers that already null-check
 * the result keep working.
 *
 * @throws IllegalArgumentException if the method does not return a reference type.
 */
fun MutableMethod.returnEarlyNull() {
    require(returnType.startsWith("L") || returnType.startsWith("[")) {
        "returnEarlyNull() requires a reference return type, was $returnType on $name"
    }

    addInstructions(
        0,
        """
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(),
    )
}

/**
 * Replace the body of a reference-returning method with `return Boolean.valueOf(value)`.
 *
 * Used for methods that return [Object] because they are Kotlin `suspend` functions: a
 * coroutine may return a finished value directly, so returning a boxed [Boolean] here is
 * indistinguishable to the caller from the body having run to completion.
 *
 * @throws IllegalArgumentException if the method returns neither [Boolean] nor [Object].
 */
fun MutableMethod.returnEarlyBoxedBoolean(value: Boolean) {
    require(returnType == "Ljava/lang/Boolean;" || returnType == "Ljava/lang/Object;") {
        "returnEarlyBoxedBoolean() requires a Boolean or Object return type, " +
            "was $returnType on $name"
    }

    val constant = if (value) "TRUE" else "FALSE"
    addInstructions(
        0,
        """
            sget-object v0, Ljava/lang/Boolean;->$constant:Ljava/lang/Boolean;
            return-object v0
        """.trimIndent(),
    )
}
