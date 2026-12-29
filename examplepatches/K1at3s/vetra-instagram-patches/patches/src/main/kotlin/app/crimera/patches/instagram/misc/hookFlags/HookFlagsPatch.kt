/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.hookFlags

import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.HOOK_FLAGS_DESCRIPTOR
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

internal fun hookFlagChecks(
    overrideCheck: String,
    parameters: List<String>,
    returnType: String,
    specifier: Int,
    handler: String,
    onOverride: String,
) {
    // Both the delegating reader and the backing reader check overrides. The delegating
    // reader only reaches its private __fbt_null__ helper after finding a native override.
    val readers = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
        parameters = parameters,
        returnType = returnType,
        filters = listOf(
            methodCall(name = overrideCheck, parameters = listOf("J"), returnType = "Z", opcode = Opcode.INVOKE_INTERFACE),
        ),
    ).matchAll(2..2)
    if (readers[0].originalClassDef.type == readers[1].originalClassDef.type) {
        throw PatchException("Expected two MobileConfig readers for $overrideCheck")
    }
    for (reader in readers) {
        val method = reader.method
        val registers = reader.instructionMatches.single().instruction.registersUsed
        val low = method.p0Register + specifier
        if (method.p0Register < 2 || registers.size != 3 || registers[1] != low || registers[2] != low + 1) {
            throw PatchException("Unexpected MobileConfig specifier registers in $method")
        }
        insertFlagOverride(method, specifier, handler, onOverride)
    }
}

private fun insertFlagOverride(method: MutableMethod, specifier: Int, handler: String, onOverride: String) {
    method.addInstructions(
        0,
        """
        invoke-static/range {p$specifier .. p${specifier + 1}}, $HOOK_FLAGS_DESCRIPTOR->$handler
        move-result-object v0
        if-eqz v0, :original
        $onOverride
        """.trimIndent(),
        ExternalLabel("original", method.getInstruction(0)),
    )
}

/**
 * The backing reader implements MobileConfigUnsafeContext directly. Its raw bool and long reads
 * funnel into one method each, and direct unsafe-context callers (for example the message-peek
 * gates) never pass through the delegating readers above, so those two need the same override
 * check. They never consult the override store, so anchor on their config-key extractor call.
 * No register check on that anchor: the long reader copies the specifier into a local right away
 * (the entry hook reads the parameter registers directly, which the signature pins down).
 * The class is found by the change listeners it implements: its name changes with every
 * Instagram version (LX/02ih; on 458, LX/02lp; on 459).
 */
private fun hookBackingReader(
    parameters: List<String>,
    returnType: String,
    handler: String,
    onOverride: String,
) {
    // Lenient: a version that restructured the reader skips this extra hook instead of
    // failing the whole patch.
    val reader = Fingerprint(
        parameters = parameters,
        returnType = returnType,
        filters = listOf(
            methodCall(parameters = listOf("J"), returnType = "I", opcode = Opcode.INVOKE_DIRECT),
        ),
        custom = { _, classDef -> classDef.interfaces.containsAll(BACKING_READER_INTERFACES) },
    ).matchAll(0..1).firstOrNull() ?: return
    insertFlagOverride(reader.method, 2, handler, onOverride)
}

private val BACKING_READER_INTERFACES = listOf(
    "Lcom/facebook/mobileconfig/MobileConfigCxxChangeListener;",
    "Lcom/facebook/mobileconfig/MobileConfigEmergencyPushChangeListener;",
)

@Suppress("unused")
val hookFlagsPatch =
    patch(
        description = "Hooks flag check to override default flag value",
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        execute {
            // Lenient per group: IG 459 moved several of these internal reader classes, and one
            // missing group must not abort patching the whole app.
            runCatching {
                hookFlagChecks(
                    overrideCheck = "hasBoolOverrideForParam",
                    parameters = listOf("L", "J", "Z"),
                    returnType = "Z",
                    specifier = 2,
                    handler = "handleBoolFlags(J)Ljava/lang/Boolean;",
                    onOverride = """
                        invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                        move-result v0
                        return v0
                    """.trimIndent(),
                )
            }
            runCatching {
                hookFlagChecks(
                    overrideCheck = "hasIntOverrideForParam",
                    parameters = listOf("L", "J", "J"),
                    returnType = "J",
                    specifier = 2,
                    handler = "handleLongFlags(J)Ljava/lang/Long;",
                    onOverride = """
                        invoke-virtual {v0}, Ljava/lang/Long;->longValue()J
                        move-result-wide v0
                        return-wide v0
                    """.trimIndent(),
                )
            }
            runCatching {
                hookBackingReader(
                    parameters = listOf("L", "J", "Z"),
                    returnType = "Z",
                    handler = "handleBoolFlags(J)Ljava/lang/Boolean;",
                    onOverride = """
                        invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                        move-result v0
                        return v0
                    """.trimIndent(),
                )
            }
            runCatching {
                hookBackingReader(
                    parameters = listOf("L", "J", "J"),
                    returnType = "J",
                    handler = "handleLongFlags(J)Ljava/lang/Long;",
                    onOverride = """
                        invoke-virtual {v0}, Ljava/lang/Long;->longValue()J
                        move-result-wide v0
                        return-wide v0
                    """.trimIndent(),
                )
            }
            forceEntrypointGate()
        }
    }

/**
 * The Aura entrypoint allowlist check that sits between the flags and the peek itself. Forcing
 * it makes the feature reachable; the nux/quota gates around it stay stock, because forcing
 * those made Instagram offer the freemium "tap to preview" flow instead of the Plus hold.
 * Lenient: a version that moved the class just skips this.
 */
private fun forceEntrypointGate() {
    val match = Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
        parameters = listOf("L", "Lcom/instagram/common/session/UserSession;"),
        returnType = "Z",
        custom = { method, _ ->
            method.implementation?.instructions?.map { it.opcode } == ENTRYPOINT_GATE_OPCODES
        },
    ).matchAll(0..1).firstOrNull() ?: return
    val method = match.method
    val localCount = method.p0Register
    if (localCount < 1) return // no spare local register to test in
    method.addInstructions(
        0,
        """
        invoke-static/range { p0 .. p0 }, $HOOK_FLAGS_DESCRIPTOR->auraGate(Ljava/lang/Object;)I
        move-result v0
        if-eqz v0, :original
        if-gtz v0, :open
        const/4 v0, 0x0
        return v0
        :open
        const/4 v0, 0x1
        return v0
        """.trimIndent(),
        ExternalLabel("original", method.getInstruction(0)),
    )
}

/** The gate's whole body: null checks, fetch the allowlist store, ask it for the entrypoint id. */
private val ENTRYPOINT_GATE_OPCODES = listOf(
    Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.CONST_4, Opcode.INVOKE_STATIC,
    Opcode.CONST_16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST,
    Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN,
)
