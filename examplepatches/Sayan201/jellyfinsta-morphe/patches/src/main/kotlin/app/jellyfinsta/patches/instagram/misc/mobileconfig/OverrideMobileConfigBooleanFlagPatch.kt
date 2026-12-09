/*
 * Copyright (C) 2026 brosssh / Jellyfinsta <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.mobileconfig

import app.jellyfinsta.patches.instagram.misc.extension.sharedExtensionPatch
import app.jellyfinsta.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS_DESCRIPTOR =
    "$PATCHES_DESCRIPTOR/mobileconfig/OverrideMobileConfigBooleanFlagPatch;"

private object GetOverridesFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "<clinit>",
)

private object GetBoolValueForFlagFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf("__fbt_null__"),
        returnType = "Ljava/lang/String;",
    ),
    parameters = listOf("L", "J", "Z"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private object GetUniversalIdFingerprint : Fingerprint(
    parameters = listOf("J"),
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    filters = listOf(
        literal(0xffff),
        opcode(Opcode.NEW_ARRAY),
    ),
)

private val overrideMobileConfigBooleanFlagPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        val getUniversalIdMethod = GetUniversalIdFingerprint.method

        GetBoolValueForFlagFingerprint.method.addInstructions(
            0,
            """
            invoke-static/range {p2 .. p3}, ${getUniversalIdMethod.definingClass}->${getUniversalIdMethod.name}(J)I
            move-result v2
            move-wide/from16 v0, p2
            invoke-static/range {v0 .. v2}, $EXTENSION_CLASS_DESCRIPTOR->overrideBooleanFlag(JI)Ljava/lang/Boolean;
            move-result-object v0
            if-eqz v0, :jelly_continue
            invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
            move-result v0
            return v0
            :jelly_continue
            nop
            """.trimIndent(),
        )
    }
}

fun overrideMobileConfigBooleanFlag(override: Pair<String, Boolean>) = patch {
    dependsOn(overrideMobileConfigBooleanFlagPatch)

    execute {
        GetOverridesFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionOrThrow(Opcode.RETURN_VOID)

            addInstructions(
                returnIndex,
                """
                const-string v0, "${override.first}"
                const/4 v1, ${if (override.second) 0x1 else 0x0}
                invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v1
                sget-object v2, $EXTENSION_CLASS_DESCRIPTOR->OVERRIDES:Ljava/util/Map;
                invoke-interface {v2, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                """.trimIndent(),
            )
        }
    }
}
