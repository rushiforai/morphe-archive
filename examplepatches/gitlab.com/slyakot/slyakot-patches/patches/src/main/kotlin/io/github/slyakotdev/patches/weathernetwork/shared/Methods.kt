package io.github.slyakotdev.patches.weathernetwork.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

internal const val WEATHER_EXTENSION = "Lio/github/slyakotdev/extension/weathernetwork/"

internal fun isWeatherNetwork8(): Boolean =
    mutableClassDefByOrNull("Lcom/pelmorex/gap/MainApplication;") != null

internal fun MutableMethod.prepend(smali: String) = addInstructions(0, smali)

internal fun MutableMethod.prependWithLabels(smali: String) = addInstructionsWithLabels(0, smali)

internal fun MutableMethod.returnVoid() = prepend("return-void")

internal fun MutableMethod.returnBoolean(value: Boolean) = prepend(
    """
        const/4 t0, ${if (value) "0x1" else "0x0"}
        return t0
    """.trimIndent(),
)

internal fun MutableMethod.returnNull() = prepend(
    """
        const/4 t0, 0x0
        return-object t0
    """.trimIndent(),
)

internal fun MutableMethod.returnBoxedFalse() = prepend(
    """
        sget-object t0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
        return-object t0
    """.trimIndent(),
)

internal fun MutableMethod.returnUnit() = prepend(
    """
        sget-object t0, Lz80/n0;->a:Lz80/n0;
        return-object t0
    """.trimIndent(),
)

internal fun MutableMethod.returnEmptyString() = prepend(
    """
        const-string t0, ""
        return-object t0
    """.trimIndent(),
)

/** Finds a method by name, parameter types and optionally return type. */
internal fun MutableMethod.matches(
    name: String,
    parameterTypes: List<String> = emptyList(),
    returnType: String? = null,
): Boolean = this.name == name &&
    this.parameterTypes.map { it.toString() } == parameterTypes &&
    (returnType == null || this.returnType == returnType)

internal fun methodIn(
    className: String,
    name: String,
    parameterTypes: List<String> = emptyList(),
    returnType: String? = null,
): MutableMethod {
    val classDef = mutableClassDefBy(className)
    val candidates = classDef.methods.filter { it.matches(name, parameterTypes, returnType) }
    check(candidates.size == 1) {
        "Expected one $className->$name(${parameterTypes.joinToString()})" +
            (returnType?.let { ":$it" } ?: "") + ", found ${candidates.size}"
    }
    return candidates.single()
}

internal fun methodInOrNull(
    className: String,
    name: String,
    parameterTypes: List<String> = emptyList(),
    returnType: String? = null,
): MutableMethod? {
    val classDef = mutableClassDefByOrNull(className) ?: return null
    val candidates = classDef.methods.filter { it.matches(name, parameterTypes, returnType) }
    return candidates.singleOrNull()
}

internal fun patchMethod(
    className: String,
    name: String,
    parameterTypes: List<String> = emptyList(),
    returnType: String? = null,
    smali: String,
) {
    methodIn(className, name, parameterTypes, returnType).prepend(smali)
}

/** Resolves the Promise argument of a React Native method with null. */
internal fun MutableMethod.resolvePromiseNull() {
    val promiseRegister = promiseParameterRegister() ?: error(
        "No Promise parameter in $definingClass->$name",
    )
    prepend(
        """
            invoke-static {p$promiseRegister}, ${WEATHER_EXTENSION}PatchUi;->resolveNull(Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
}

internal fun MutableMethod.resolvePromiseFalse() {
    val promiseRegister = promiseParameterRegister() ?: error(
        "No Promise parameter in $definingClass->$name",
    )
    prepend(
        """
            invoke-static {p$promiseRegister}, ${WEATHER_EXTENSION}PatchUi;->resolveFalse(Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
}

internal fun MutableMethod.resolvePromiseEmptyString() {
    val promiseRegister = promiseParameterRegister() ?: error(
        "No Promise parameter in $definingClass->$name",
    )
    prepend(
        """
            invoke-static {p$promiseRegister}, ${WEATHER_EXTENSION}PatchUi;->resolveEmptyString(Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
}

internal fun MutableMethod.resolvePromiseZero() {
    val promiseRegister = promiseParameterRegister() ?: error(
        "No Promise parameter in $definingClass->$name",
    )
    prepend(
        """
            invoke-static {p$promiseRegister}, ${WEATHER_EXTENSION}PatchUi;->resolveZero(Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
}

internal fun MutableMethod.resolvePromiseEmptyMap() {
    val promiseRegister = promiseParameterRegister() ?: error(
        "No Promise parameter in $definingClass->$name",
    )
    prepend(
        """
            invoke-static {p$promiseRegister}, ${WEATHER_EXTENSION}PatchUi;->resolveEmptyMap(Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
}

internal fun MutableMethod.resolvePromiseNotPresented() {
    val promiseRegister = promiseParameterRegister() ?: error(
        "No Promise parameter in $definingClass->$name",
    )
    prepend(
        """
            invoke-static {p$promiseRegister}, ${WEATHER_EXTENSION}PatchUi;->resolveNotPresented(Ljava/lang/Object;)V
            return-void
        """.trimIndent(),
    )
}

/** Parameter register (pN) holding the last `Promise` argument. */
internal fun MutableMethod.promiseParameterRegister(): Int? {
    var register = 1 // p0 is `this`
    for (type in parameterTypes) {
        val descriptor = type.toString()
        if (descriptor == "Lcom/facebook/react/bridge/Promise;") {
            return register
        }
        register += if (descriptor == "J" || descriptor == "D") 2 else 1
    }
    return null
}
