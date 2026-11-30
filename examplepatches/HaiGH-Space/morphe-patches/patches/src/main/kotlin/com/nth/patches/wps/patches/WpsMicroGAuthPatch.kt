package com.nth.patches.wps.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.nth.patches.wps.fingerprints.WpsPlayServicesAvailabilityFingerprint
import com.nth.patches.wps.fingerprints.WpsPlayServicesEnsureFingerprint
import com.nth.patches.wps.shared.MICROG_PACKAGE
import com.nth.patches.wps.shared.MICROG_VENDOR
import com.nth.patches.wps.shared.WpsConstants.COMPATIBILITY_WPS
import com.nth.patches.wps.shared.WpsMicroGRoutes
import com.nth.patches.wps.shared.safeInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/*
 * Bytecode patch to rewrite Google Play Services calls to MicroG RE and bypass availability checks.
 *
 * Adapted from ginDoki19/GinArena-patch (GPLv3):
 * https://github.com/ginDoki19/GinArena-patch/tree/main/patches/src/main/kotlin/app/template/patches/wps
 */

private fun gmsStringReplacements(): Map<String, String> = buildMap {
    put("com.google", MICROG_VENDOR)
    put("com.google.android.gms", MICROG_PACKAGE)
    (WpsMicroGRoutes.PERMISSIONS + WpsMicroGRoutes.ACTIONS + WpsMicroGRoutes.AUTHORITIES).forEach { name ->
        put(name, name.replace("com.google", MICROG_VENDOR))
    }
}

private fun contentUriReplacement(value: String): String? {
    if (!value.startsWith("content://")) return null
    for (authority in WpsMicroGRoutes.AUTHORITIES) {
        val prefix = "content://$authority"
        if (value.startsWith(prefix)) {
            return "content://" + authority.replace("com.google", MICROG_VENDOR) + value.substring(prefix.length)
        }
    }
    return null
}

private fun replacementFor(instruction: Instruction, replacements: Map<String, String>): String? {
    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
        return null
    }
    val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ?: return null
    return replacements[value] ?: contentUriReplacement(value)
}

private fun MutableClass.forceBody(method: MutableMethod, body: String, label: String) {
    val existingRegisters = try {
        method.implementation?.registerCount
    } catch (t: Throwable) {
        null
    }
    val registerCount = existingRegisters ?: run {
        val isStatic = (method.accessFlags and 0x8) != 0
        method.parameterTypes.size + (if (isStatic) 0 else 1) + 8
    }

    val fresh = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        MutableMethodImplementation(registerCount),
    ).toMutable()

    fresh.addInstructions(0, body)
    methods.remove(method)
    methods.add(fresh)
}

@Suppress("unused")
val wpsMicroGAuthPatch = patch(
    name = "MicroG Auth & Play Services Bypass",
    description = "Bypasses Google Play Services availability checks and routes GMS calls to MicroG RE for Google Sign-In.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WPS)
    dependsOn(wpsMicroGManifestPatch)

    execute {
        val availability = WpsPlayServicesAvailabilityFingerprint.methodOrNull ?: throw PatchException(
            "WPS MicroG patch: GooglePlayServicesUtilLight.isGooglePlayServicesAvailable not found."
        )

        val ensureAvailable = WpsPlayServicesEnsureFingerprint.methodOrNull ?: throw PatchException(
            "WPS MicroG patch: GooglePlayServicesUtilLight.ensurePlayServicesAvailable not found."
        )

        // 1. Rewrite GMS strings across DEX classes
        val replacements = gmsStringReplacements()
        val targets = mutableListOf<ClassDef>()
        var skippedCorrupt = 0

        classDefForEach { classDef ->
            val hit = classDef.methods.any { method ->
                method.safeInstructions().any { replacementFor(it, replacements) != null }
            }
            if (hit) targets += classDef
        }

        var edits = 0
        for (classDef in targets) {
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                val instructions = method.safeInstructions()
                if (instructions.isEmpty()) {
                    skippedCorrupt++
                    continue
                }
                instructions.forEachIndexed { index, instruction ->
                    val replacement = replacementFor(instruction, replacements) ?: return@forEachIndexed
                    val register = (instruction as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-string v$register, \"$replacement\"")
                    edits++
                }
            }
        }

        if (edits == 0) {
            var alreadyApplied = false
            classDefForEach { classDef ->
                if (!alreadyApplied) {
                    alreadyApplied = classDef.methods.any { method ->
                        method.safeInstructions().any { instruction ->
                            ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                                ?.string?.contains(MICROG_VENDOR) == true
                        }
                    }
                }
            }

            if (alreadyApplied) {
                println("MicroG: Google Play services strings are already rewritten. Skipping.")
            } else {
                throw PatchException(
                    "WPS MicroG patch: no Google Play services string was rewritten and $MICROG_VENDOR is not present."
                )
            }
        } else {
            println("MicroG: rewrote $edits Google Play services string(s) in ${targets.size} class(es).")
        }

        // 2. Force availability check methods
        val availabilityOwner = mutableClassDefBy(availability.definingClass)
        availabilityOwner.forceBody(
            availabilityOwner.methods.single { it.name == availability.name && it.returnType == "I" && it.parameterTypes == availability.parameterTypes },
            "const/4 v0, 0x0\nreturn v0",
            "isGooglePlayServicesAvailable"
        )

        val ensureOwner = mutableClassDefBy(ensureAvailable.definingClass)
        ensureOwner.forceBody(
            ensureOwner.methods.single { it.name == ensureAvailable.name && it.returnType == "V" && it.parameterTypes == ensureAvailable.parameterTypes },
            "return-void",
            "ensurePlayServicesAvailable"
        )
    }
}
