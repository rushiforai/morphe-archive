/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.misc.branding

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.registerForBuildDetails
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findInstructionIndicesReversedOrThrow
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION = "Lapp/morphe/extension/pinedrama/misc/BesideStoreApp;"
private const val JSON = "Lorg/json/JSONObject;"
private const val STRING = "Ljava/lang/String;"

internal const val JSON_PUT = "$JSON->put(Ljava/lang/String;Ljava/lang/Object;)$JSON"
internal const val GET_PACKAGE_NAME = "Landroid/content/Context;->getPackageName()Ljava/lang/String;"

/** The registration header field PineDrama's servers read the app's identity from. */
internal const val PACKAGE_KEY = "package"

/** How far before the write its key's `const-string` may sit (two on 48.2.3). */
private const val KEY_LOOKBACK = 3

/** How far before the write the running package may be read (seven on 48.2.3). */
private const val VALUE_LOOKBACK = 10

/**
 * AppLog's package header loader, the bd_tracker PackageLoader that fills the header every
 * `device_register` request and log upload carries: `package` (the running package, or a
 * configured override PineDrama never sets), `real_package_name` beside an override, then
 * `app_version`, `app_version_minor`, `version_code`, `update_version_code` and
 * `manifest_version_code`. X.0ScB.LIZ on 48.2.3, the only `(JSONObject)Z` loading all three
 * strings below.
 */
internal object RegistrationPackageHeaderFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(JSON),
    strings = listOf("real_package_name", "app_version_minor", "manifest_version_code"),
)

/**
 * The template fill of PineDrama's provider shell, the one manifest provider that hosts the
 * multiprocess settings, push, auth token and other providers under one roof: `${applicationId}`
 * becomes the running package, `${APP_ID}` PineDrama's app id and `${FACEBOOK_APP_ID}` its Facebook
 * app id. Every authority and permission of the providers it hosts comes back through here on
 * its way into a ProviderInfo, so this is where a renamed copy's names are put right.
 * X.0SQ5.LJIIIZ on 48.2.3.
 */
internal object ProviderNameTemplateFingerprint : Fingerprint(
    returnType = STRING,
    parameters = listOf(STRING),
    strings = listOf("\${applicationId}", "\${APP_ID}", "\${FACEBOOK_APP_ID}"),
)

/**
 * Where [method] writes the running package into the `package` field: the index of each
 * `JSONObject.put(String, Object)` on three registers whose key register was last set by a
 * `const-string` of [PACKAGE_KEY] just before, and whose value register was last set by the
 * `move-result-object` of a `Context.getPackageName()` a few instructions before. The write of
 * PineDrama's configured override, also under `package`, takes its value from a field and isn't
 * counted, so a reshaped loader leaves the patch without its site and it stops.
 */
internal fun registrationPackageWrites(method: Method): List<Int> {
    val instructions = method.implementation?.instructions?.toList() ?: return emptyList()
    return instructions.indices.filter { index ->
        val call = instructions[index]
        if (call.opcode != Opcode.INVOKE_VIRTUAL || call.getReference<MethodReference>()?.toString() != JSON_PUT) {
            return@filter false
        }
        val invoke = call as? FiveRegisterInstruction ?: return@filter false
        if (invoke.registerCount != 3) return@filter false

        val keyLoad = lastWriteOf(instructions, invoke.registerD, index, KEY_LOOKBACK)?.let { instructions[it] }
        val loadsKey = (keyLoad?.opcode == Opcode.CONST_STRING || keyLoad?.opcode == Opcode.CONST_STRING_JUMBO) &&
            keyLoad.getReference<StringReference>()?.string == PACKAGE_KEY

        val valueStored = lastWriteOf(instructions, invoke.registerE, index, VALUE_LOOKBACK)
        val readsRunningPackage = valueStored != null && valueStored > 0 &&
            instructions[valueStored].opcode == Opcode.MOVE_RESULT_OBJECT &&
            instructions[valueStored - 1].opcode == Opcode.INVOKE_VIRTUAL &&
            instructions[valueStored - 1].getReference<MethodReference>()?.toString() == GET_PACKAGE_NAME

        loadsKey && readsRunningPackage
    }
}

/** The index of the last instruction within [lookback] before [before] that writes [register]. */
private fun lastWriteOf(instructions: List<Instruction>, register: Int, before: Int, lookback: Int): Int? =
    (before - 1 downTo maxOf(0, before - lookback)).firstOrNull {
        instructions[it].opcode.setsRegister() && (instructions[it] as? OneRegisterInstruction)?.registerA == register
    }

/*
 * Hushfeed's patch also rewrites TikTok's live wallpaper provider authority and its three checks
 * for its own package. Neither has anything to put right on PineDrama 48.2.3: the wallpaper data
 * provider's code loads TikTok's authority (com.nc.tiktok.usmain.wallpapercaller) while PineDrama's
 * manifest declares its own, so that provider is unreachable before any rename, and the
 * own-package checks look for TikTok's and TikTok Asia's packages, never PineDrama's.
 */
@Suppress("unused")
val runBesideStoreAppPatch = bytecodePatch(
    name = "Run beside the store app",
    description = "Lets a renamed copy of PineDrama, made with Morphe's Clone app patch, sign in " +
        "while the regular PineDrama stays installed. It does nothing unless Clone app renamed the " +
        "package. If Google sign-in fails in the copy, use email or phone.",
    default = true,
) {
    category("Settings")
    dependsOn(sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // Everything is found and checked before the first write: a patch that fails part way
        // keeps what it already wrote.
        val loader = RegistrationPackageHeaderFingerprint.method
        val writes = registrationPackageWrites(loader)
        if (writes.size != 1) {
            throw PatchException(
                "Run beside the store app: ${loader.definingClass}->${loader.name} writes the running " +
                    "package into the registration header ${writes.size} times, not once.",
            )
        }
        val index = writes.single()
        val put = loader.implementation!!.instructions.elementAt(index) as FiveRegisterInstruction
        if (maxOf(put.registerC, put.registerD, put.registerE) > 15) {
            throw PatchException("Run beside the store app: the header write's registers don't fit a static call.")
        }
        val template = ProviderNameTemplateFingerprint.method
        val templateReturns = template.findInstructionIndicesReversedOrThrow(Opcode.RETURN_OBJECT)

        // Replaced in place with a static call on the same three registers: the header, the key
        // and the running package. Its result goes unread, as the original's did.
        loader.replaceInstruction(
            index,
            "invoke-static { v${put.registerC}, v${put.registerD}, v${put.registerE} }, " +
                "$EXTENSION->putPackage(${JSON}Ljava/lang/String;Ljava/lang/Object;)$JSON",
        )

        // The provider shell's template fill. Every authority and permission of the providers it
        // hosts comes back through here, the multiprocess settings one among them, and the
        // extension answers with the name the copy's manifest declares for it.
        templateReturns.forEach { at ->
            val register = template.getInstruction<OneRegisterInstruction>(at).registerA
            template.addInstructionsAtControlFlowLabel(
                at,
                """
                    invoke-static/range { v$register .. v$register }, $EXTENSION->declared($STRING)$STRING
                    move-result-object v$register
                """,
            )
        }
        registerForBuildDetails("enableRunBesideStoreApp")
    }
}
