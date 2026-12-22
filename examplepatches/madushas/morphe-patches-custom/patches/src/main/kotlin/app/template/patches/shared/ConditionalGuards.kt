package app.template.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/**
 * Prepends a runtime gate that returns early when the hook returns true, falling through to
 * the original body otherwise. The gate result lives in a register proven free by liveness
 * analysis; when no free register exists the whole body is cleared (a void no-op) instead of
 * risking an ART VerifyError — the same policy Grok's telemetry guard established.
 */
fun MutableMethod.conditionalReturnVoid(hooksClass: String, disabledHook: String) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrElse {
        clearBody()
        addInstructions(0, "return-void")
        return
    }
    addInstructions(
        0,
        """
        invoke-static {}, $hooksClass->$disabledHook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_telemetry
        return-void
        :morphe_original_telemetry
        """.trimIndent(),
    )
}

/**
 * Prepends a runtime gate that returns TRUE early when the hook returns true, falling
 * through to the original body otherwise (the feature-on direction). Used for
 * feature-flag predicates: when no free register can be proven the body is left
 * untouched — the feature simply does not apply, which is the safe direction
 * (rule: feature gates fail closed, telemetry gates fail open).
 */
fun MutableMethod.conditionalReturnTrue(hooksClass: String, hook: String) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrNull() ?: return // cannot prove a register: leave the original body untouched
    addInstructions(
        0,
        """
        invoke-static {}, $hooksClass->$hook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_$hook
        const/4 v$resultRegister, 0x1
        return v$resultRegister
        :morphe_original_$hook
        """.trimIndent(),
    )
}

/**
 * Prepends a runtime gate that returns FALSE early when the hook returns true, falling
 * through to the original body otherwise (the feature-off direction). Used when a
 * selected feature patch conditionally overrides a host boolean back to false.
 */
fun MutableMethod.conditionalReturnFalse(hooksClass: String, hook: String) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrNull() ?: return
    addInstructions(
        0,
        """
        invoke-static {}, $hooksClass->$hook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_$hook
        const/4 v$resultRegister, 0x0
        return v$resultRegister
        :morphe_original_$hook
        """.trimIndent(),
    )
}

/**
 * Gate for Object-returning methods whose result the caller discards: an early
 * null return suppresses the feature (e.g. a startup initializer whose object
 * the framework ignores). The fallback clears the body to return null, which is
 * only valid for callers that ignore the result — verify the caller first.
 */
fun MutableMethod.conditionalReturnObjectNull(hooksClass: String, disabledHook: String) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrElse {
        clearBody()
        addInstructions(
            0,
            """
            const/4 v0, 0x0
            return-object v0
            """.trimIndent(),
        )
        return
    }
    addInstructions(
        0,
        """
        invoke-static {}, $hooksClass->$disabledHook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_telemetry
        const/4 v$resultRegister, 0x0
        return-object v$resultRegister
        :morphe_original_telemetry
        """.trimIndent(),
    )
}

/**
 * Resolves the static singleton field of `Lkotlin/Unit;` in this patch context. Apps whose
 * Kotlin runtime was R8-shrunk often rename the field (`a`, ...), and some apps omit the
 * class entirely and get the extension dex's `INSTANCE`; hardcoding either name crashes the
 * host at runtime with `NoSuchFieldError`, so resolve the field actually present per build.
 */
fun kotlinUnitInstanceField(): String {
    val unitClass = classDefByOrNull { it.type == "Lkotlin/Unit;" }
    val field = unitClass?.fields?.firstOrNull {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lkotlin/Unit;"
    }
    return "Lkotlin/Unit;->${field?.name ?: "INSTANCE"}:Lkotlin/Unit;"
}

/** Same gate for methods returning kotlin.Unit (suspend-style continuations). */
fun MutableMethod.conditionalReturnUnit(
    hooksClass: String,
    disabledHook: String,
    unitField: String,
) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrElse {
        clearBody()
        addInstructions(
            0,
            """
            sget-object v0, $unitField
            return-object v0
            """.trimIndent(),
        )
        return
    }
    addInstructions(
        0,
        """
        invoke-static {}, $hooksClass->$disabledHook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_telemetry
        sget-object v$resultRegister, $unitField
        return-object v$resultRegister
        :morphe_original_telemetry
        """.trimIndent(),
    )
}

/**
 * Prepends a runtime gate that returns a fresh instance of [className] when the hook
 * returns true, falling through to the original body otherwise. Used for telemetry
 * entry points that return a task object the caller attaches listeners to: a fresh,
 * never-completing task is a silent no-op while remaining type-correct. An ambiguous
 * or missing free register leaves the original body untouched (fail open for telemetry).
 */
fun MutableMethod.conditionalReturnNewInstance(
    hooksClass: String,
    disabledHook: String,
    className: String,
) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrNull() ?: return
    addInstructions(
        0,
        """
        invoke-static {}, $hooksClass->$disabledHook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_$disabledHook
        new-instance v$resultRegister, L$className;
        invoke-direct {v$resultRegister}, L$className;-><init>()V
        return-object v$resultRegister
        :morphe_original_$disabledHook
        """.trimIndent(),
    )
}

/**
 * Prepends a runtime gate that returns the value of `noopFuture()` (an Object cast to
 * [castType]) when the hook returns true, falling through to the original body otherwise.
 * Used for telemetry entry points that return a framework/typed task object the caller
 * attaches listeners to (e.g. Primes Clearcut transmitter -> Ljpo;). On register analysis
 * failure the original body stays untouched (fail open for telemetry).
 */
fun MutableMethod.conditionalReturnHookObject(
    hooksClass: String,
    disabledHook: String,
    castType: String,
) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrNull() ?: return
    addInstructions(
        0,
        """
        invoke-static {}, $hooksClass->$disabledHook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_object_$disabledHook
        invoke-static {}, $hooksClass->noopFuture()Ljava/lang/Object;
        move-result-object v$resultRegister
        check-cast v$resultRegister, $castType
        return-object v$resultRegister
        :morphe_original_object_$disabledHook
        """.trimIndent(),
    )
}


/**
 * Prepends a runtime override for Object-returning methods: calls a hook that returns
 * either a replacement object (cast to [castType]) or null to fall through to the
 * original body. Used for typed task/configuration objects whose replacement must be
 * built by the extension (e.g. a resolved device-feature future or a fallback Bundle).
 */
fun MutableMethod.conditionalUseHookObject(
    hooksClass: String,
    hook: String,
    castType: String,
) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrNull() ?: return
    addInstructions(
        0,
        """
        invoke-static {}, $hooksClass->$hook()Ljava/lang/Object;
        move-result-object v$resultRegister
        if-eqz v$resultRegister, :morphe_original_override_$hook
        check-cast v$resultRegister, $castType
        return-object v$resultRegister
        :morphe_original_override_$hook
        """.trimIndent(),
    )
}

/**
 * Prepends a runtime boolean override for a two-argument Object hook (typically an
 * Android callback/instance plus its second Object parameter). Returning true from the
 * hook makes the method return true; false falls through to the original body.
 */
fun MutableMethod.conditionalReturnTrueFromHookWithTwoObjects(
    hooksClass: String,
    hook: String,
) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrNull() ?: return
    addInstructions(
        0,
        """
        invoke-static/range {p0 .. p1}, $hooksClass->$hook(Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_hook_$hook
        const/4 v$resultRegister, 0x1
        return v$resultRegister
        :morphe_original_hook_$hook
        """.trimIndent(),
    )
}
