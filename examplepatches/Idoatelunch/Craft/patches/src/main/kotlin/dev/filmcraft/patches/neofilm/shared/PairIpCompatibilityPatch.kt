/*
 * SPDX-License-Identifier: GPL-3.0-only
 * Adapted from Doom's Morphe Patches (rushiranpise), PairIp.kt, revision
 * 13b8a3d714ab048101da69a358f42ac7932c34e9. See NOTICE for source links.
 * Modified 2026-11-27 for NeoFilm and Morphe Patcher 2.5.0.
 */

package dev.filmcraft.patches.neofilm.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.util.MethodUtil
import dev.filmcraft.patches.shared.Constants

private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val LICENSE_STATE = "Lcom/pairip/licensecheck/LicenseClient\$LicenseCheckState;"

/**
 * Shared internal startup compatibility patch that disables PairIP license and
 * installer checks on re-signed NeoFilm installations across all targeted versions.
 */
internal val pairIpCompatibilityPatch = patch {
    execute {
        val target = packageMetadata
        if (target.packageName != Constants.NEOFILM_PACKAGE_NAME) {
            throw PatchException("PairIP compatibility requires NeoFilm (${Constants.NEOFILM_PACKAGE_NAME}).")
        }

        val licenseClient = mutableClassDefBy(LICENSE_CLIENT)
        val licenseState = classDefByOrNull(LICENSE_STATE)
        if (licenseClient.staticFields.none { it.name == "licenseCheckState" && it.type == LICENSE_STATE } ||
            licenseState?.staticFields?.none { it.name == "LOCAL_CHECK_OK" && it.type == LICENSE_STATE } != false
        ) {
            throw PatchException("Could not resolve PairIP's license initialization state in NeoFilm.")
        }
        val licenseInitializationPatched = licenseClient.replacePairIpMethod(
            "initializeLicenseCheck",
            "V",
            """
                sget-object v0, $LICENSE_STATE->LOCAL_CHECK_OK:$LICENSE_STATE
                sput-object v0, $LICENSE_CLIENT->licenseCheckState:$LICENSE_STATE
                return-void
            """.trimIndent(),
            localRegisters = 1,
        )
        if (!licenseInitializationPatched) {
            throw PatchException("Could not find PairIP's license initialization method in NeoFilm.")
        }

        val licenseCallbacks = listOf(
            "connectToLicensingService",
            "lambda\$retryOrThrow\$0",
            "onLicenseCheckTimeout",
            "processResponse",
            "startErrorDialogActivity",
            "startLicenseActivity",
            "startPaywallActivity",
            "validateResponse",
        )
        for (name in licenseCallbacks) {
            licenseClient.replacePairIpMethod(name, "V", "return-void")
        }
        licenseClient.replacePairIpMethod("performLocalInstallerCheck", "Z", "const/4 v0, 0x1\nreturn v0", 1)
        licenseClient.disableRepeatedChecks()

        mutableClassDefByOrNull("Lcom/pairip/licensecheck/LicenseResponseHelper;")
            ?.replacePairIpMethod("validateResponse", "V", "return-void")
        mutableClassDefByOrNull("Lcom/pairip/licensecheck/ResponseValidator;")
            ?.replacePairIpMethod("validateResponse", "V", "return-void")
        mutableClassDefByOrNull("Lcom/pairip/SignatureCheck;")?.apply {
            replacePairIpMethod("verifyIntegrity", "V", "return-void")
            replacePairIpMethod("verifySignatureMatches", "Z", "const/4 v0, 0x1\nreturn v0", 1)
        }
        mutableClassDefByOrNull("Lcom/pairip/VMRunner;")?.apply {
            replacePairIpMethod("<clinit>", "V", "return-void")
            replacePairIpMethod("invoke", "Ljava/lang/Object;", "const/4 v0, 0x0\nreturn-object v0", 1)
        }
        mutableClassDefByOrNull("Lcom/pairip/StartupLauncher;")
            ?.replacePairIpMethod("launch", "V", "return-void")
    }
}

private fun MutableClass.replacePairIpMethod(
    name: String,
    returnType: String,
    instructions: String,
    localRegisters: Int = 0,
): Boolean {
    val matches = methods.filter { it.name == name && it.returnType == returnType && it.implementation != null }
    if (matches.isEmpty()) return false
    val method = matches.singleOrNull() ?: throw PatchException("Ambiguous PairIP method: $type->$name")

    // Rebuild the implementation so old branches, debug entries, and try ranges are discarded.
    val replacement = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            method.numberOfParameterRegisters + localRegisters,
            emptyList(),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, instructions)

    // Patcher 2.5.0 has separate mutable method sets for DEX serialization.
    val dexMethods = if (MethodUtil.isDirect(method)) directMethods else virtualMethods
    dexMethods.remove(method)
    methods.remove(method)
    methods.add(replacement)
    dexMethods.add(replacement)
    return true
}

private fun MutableClass.disableRepeatedChecks() {
    if (staticFields.none { it.name == "repeatedCheckEnabled" && it.type == "Z" }) return
    val initializer = methods.singleOrNull { it.name == "<clinit>" && it.implementation != null }
        ?: throw PatchException("Could not find PairIP's repeated-check initializer.")
    val implementation = checkNotNull(initializer.implementation)
    val returns = implementation.instructions.mapIndexedNotNull { index, instruction ->
        index.takeIf { instruction.opcode == Opcode.RETURN_VOID }
    }
    if (returns.isEmpty() || implementation.registerCount == 0) {
        throw PatchException("Could not update PairIP's repeated-check initializer.")
    }
    // Write the flag after the original initialization, including returns reached by branches.
    for (index in returns.asReversed()) {
        initializer.addInstructionsAtControlFlowLabel(
            index,
            "const/4 v0, 0x0\nsput-boolean v0, $LICENSE_CLIENT->repeatedCheckEnabled:Z",
        )
    }
}
