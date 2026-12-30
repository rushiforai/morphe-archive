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
 * The backing reader implements MobileConfigUnsafeContext directly. Its BDV/BDc funnel into
 * BDd and its CSy/CSz/CTH into CTG, and direct unsafe-context callers (for example the
 * message-peek gates) never pass through the delegating readers above, so those two entry
 * points need the same override check. BDd/CTG never consult the override store, so anchor
 * on their config-key extractor call (LX/02ih;->A00(J)I). No register check on that anchor:
 * CTG copies the specifier into a local right away, so it no longer sits in its parameter
 * registers there (the entry hook reads the parameter registers directly, which the
 * defining-class + signature fingerprint already pins down for this IG version).
 */
private fun hookBackingReader(
    name: String,
    parameters: List<String>,
    returnType: String,
    handler: String,
    onOverride: String,
) {
    val reader = Fingerprint(
        definingClass = "LX/02lp;",
        name = name,
        parameters = parameters,
        returnType = returnType,
        filters = listOf(
            methodCall(name = "A00", parameters = listOf("J"), returnType = "I", opcode = Opcode.INVOKE_DIRECT),
        ),
    ).matchAll(1..1).single()
    insertFlagOverride(reader.method, 2, handler, onOverride)
}

@Suppress("unused")
val hookFlagsPatch =
    patch(
        description = "Hooks flag check to override default flag value",
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        execute {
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
            hookBackingReader(
                name = "BBj",
                parameters = listOf("L", "J", "Z"),
                returnType = "Z",
                handler = "handleBoolFlags(J)Ljava/lang/Boolean;",
                onOverride = """
                    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                    move-result v0
                    return v0
                """.trimIndent(),
            )
            hookBackingReader(
                name = "CPy",
                parameters = listOf("L", "J", "J"),
                returnType = "J",
                handler = "handleLongFlags(J)Ljava/lang/Long;",
                onOverride = """
                    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J
                    move-result-wide v0
                    return-wide v0
                """.trimIndent(),
            )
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
    val benefitEnumTypes = Fingerprint(
        strings = listOf("STORY_2X_PLAYBACK", "STORY_CUSTOM_LISTS", "DIRECT_MESSAGE_PEEK"),
        custom = { method, classDef ->
            method.name == "<clinit>" && classDef.superclass == "Ljava/lang/Enum;"
        },
    ).matchAll(0..10).map { it.classDef.type }.distinct()
    val match = benefitEnumTypes.flatMap { enumType ->
        Fingerprint(
            parameters = listOf(enumType, "Lcom/instagram/common/session/UserSession;"),
            returnType = "Z",
            custom = { method, _ ->
                AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                    AccessFlags.STATIC.isSet(method.accessFlags) &&
                    (method.implementation?.instructions?.count() ?: 0) in 5..20
            },
        ).matchAll(0..2)
    }.singleOrNull() ?: Fingerprint(
        definingClass = "LX/06nV;",
        name = "A00",
        parameters = listOf("LX/07xr;", "Lcom/instagram/common/session/UserSession;"),
        returnType = "Z",
    ).matchAll(0..1).firstOrNull() ?: return
    val method = match.method
    val implementation = method.implementation ?: return
    val parameters0 = method.parameters.size + if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    if (implementation.registerCount - parameters0 < 1) return // no spare local register to test in
    val register = 0
    method.addInstructions(
        0,
        """
        invoke-static {}, $HOOK_FLAGS_DESCRIPTOR->localPlusEnabled()Z
        move-result v$register
        if-eqz v$register, :original
        const/4 v$register, 0x1
        return v$register
        """.trimIndent(),
        ExternalLabel("original", method.getInstruction(0)),
    )
}
