package app.template.patches.strava.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.template.patches.strava.shared.*

/**
 * Shared Strava preference gates.
 *
 * All gates read `morphe.hide.*` prefs from `com.strava_preferences` and fall
 * through to the original method when hidden behavior is disabled.
 *
 * The helpers intentionally use only framework calls so the patched dex does
 * not depend on any extension class at runtime.
 */

/** The gates use v0, v1 and v2 as scratch registers. */
internal const val GATE_SCRATCH_REGISTER_COUNT = 3

/**
 * Smali type of `SharedPreferences$Editor`.
 *
 * Raw-string templates cannot hold `$` (Kotlin interpolates it), so the name is
 * assembled outside the template and passed in as a value.
 */
private val PREFS_EDITOR_TYPE = "Landroid/content/SharedPreferences" + '$' + "Editor;"

/**
 * Fails the patch when the target method has no room for the gate's scratch
 * registers.
 *
 * dex counts locals and parameters in one frame, so a method with exactly as
 * many registers as parameters has no locals at all and its v0 *is* the
 * receiver: the gate would then overwrite the receiver and the arguments.
 * That is a runtime VerifyError, not a compile error, so the check has to
 * happen where the gate is injected.
 *
 * The scratch registers are safe to clobber otherwise: the original body
 * always writes a local before reading it (dex forbids the other order), and
 * the gate runs before the body does.
 */
private fun MutableMethod.requireGateScratchRegisters(site: String) {
    val impl = implementation ?: return
    val isStatic = accessFlags and AccessFlags.STATIC.value != 0
    val parameterCount = parameters.size + if (isStatic) 0 else 1
    val localCount = impl.registerCount - parameterCount
    if (localCount < GATE_SCRATCH_REGISTER_COUNT) {
        throw PatchException(
            "$site has $localCount local registers but the gate needs " +
                "$GATE_SCRATCH_REGISTER_COUNT: it would overwrite the receiver " +
                "or an argument",
        )
    }
}

internal fun MutableMethod.addNullReturnPrefGate(
    prefKey: String,
    defaultHide: Boolean = true,
) {
    requireGateScratchRegisters("the null-return gate for $prefKey")
    addInstructionsWithLabels(
        0,
        """
        invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
        move-result-object v0
        if-eqz v0, :morphe_show
        const-string v1, "com.strava_preferences"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        const-string v1, "$prefKey"
        const/4 v2, ${if (defaultHide) "0x1" else "0x0"}
        invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;I)Z
        move-result v0
        if-eqz v0, :morphe_show
        const/4 v0, 0x0
        return-object v0
        """.trimIndent(),
        ExternalLabel("morphe_show", getInstruction(0)),
    )
}

internal fun MutableMethod.addVoidReturnPrefGate(
    prefKey: String,
    defaultHide: Boolean = true,
) {
    requireGateScratchRegisters("the void-return gate for $prefKey")
    addInstructionsWithLabels(
        0,
        """
        invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
        move-result-object v0
        if-eqz v0, :morphe_show
        const-string v1, "com.strava_preferences"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        const-string v1, "$prefKey"
        const/4 v2, ${if (defaultHide) "0x1" else "0x0"}
        invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;I)Z
        move-result v0
        if-eqz v0, :morphe_show
        return-void
        """.trimIndent(),
        ExternalLabel("morphe_show", getInstruction(0)),
    )
}

internal fun MutableMethod.addActivityFinishPrefGateAfterSuper(
    prefKey: String,
    defaultHide: Boolean = true,
) {
    val impl = implementation ?: return
    val superIdx = impl.instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.INVOKE_SUPER &&
            (instruction.reference as? MethodReference)?.name == "onCreate"
    }
    if (superIdx < 0) {
        throw PatchException("onCreate super call not found for $prefKey gate.")
    }

    requireGateScratchRegisters("the activity-finish gate for $prefKey")
    addInstructionsWithLabels(
        superIdx + 1,
        """
        invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
        move-result-object v0
        if-eqz v0, :morphe_go
        const-string v1, "com.strava_preferences"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        const-string v1, "$prefKey"
        const/4 v2, ${if (defaultHide) "0x1" else "0x0"}
        invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;I)Z
        move-result v0
        if-eqz v0, :morphe_go
        invoke-virtual {p0}, Landroid/app/Activity;->finish()V
        return-void
        """.trimIndent(),
        ExternalLabel("morphe_go", getInstruction(superIdx + 1)),
    )
}

/**
 * Copy one boolean out of the app's own preferences into another key at method
 * entry, framework calls only.
 *
 * This is how a value the Morphe side owns reaches the place the app reads it:
 * the startup injection mirrors the user's switch (kept under the morphe.*
 * namespace so no other code can clobber it) into the key the app itself
 * consults. Because the target key is read through a Morphe wrapper — see the
 * feature-switch read wrapper — Strava's own server sync cannot overwrite it.
 *
 * The source is read with a fallback so the first launch (switch never touched)
 * keeps the product's own default.
 */
internal fun MutableMethod.addAppPrefMirror(
    sourceKey: String,
    targetKey: String,
    fallback: Boolean,
) {
    requireGateScratchRegisters("the pref mirror for $targetKey")
    addInstructionsWithLabels(
        0,
        """
        invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
        move-result-object v0
        if-eqz v0, :morphe_mirrored
        const-string v1, "com.strava_preferences"
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v0
        const-string v1, "$sourceKey"
        const/4 v2, ${if (fallback) "0x1" else "0x0"}
        invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
        move-result v0
        invoke-static {}, Landroid/app/ActivityThread;->currentApplication()Landroid/app/Application;
        move-result-object v1
        if-eqz v1, :morphe_mirrored
        const-string v2, "com.strava_preferences"
        const/4 v3, 0x0
        invoke-virtual {v1, v2, v3}, Landroid/app/Application;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
        move-result-object v1
        invoke-interface {v1}, Landroid/content/SharedPreferences;->edit()$PREFS_EDITOR_TYPE
        move-result-object v1
        const-string v2, "$targetKey"
        invoke-interface {v1, v2, v0}, $PREFS_EDITOR_TYPE->putBoolean(Ljava/lang/String;Z)$PREFS_EDITOR_TYPE
        move-result-object v1
        invoke-interface {v1}, $PREFS_EDITOR_TYPE->apply()V
        """.trimIndent(),
        ExternalLabel("morphe_mirrored", getInstruction(0)),
    )
}
