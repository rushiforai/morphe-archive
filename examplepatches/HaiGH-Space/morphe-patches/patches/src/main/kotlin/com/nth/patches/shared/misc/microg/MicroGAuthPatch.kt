/*
 * Copyright (C) 2026 Morphe
 * Copyright © 2026 hxreborn (https://github.com/hxreborn/morphe-patches)
 * Copyright © 2026 HaiGH-Space (morphe-patches)
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * MicroG extension binding, startup provider declaration, and Maps integration
 * ported from hxreborn/morphe-patches (GmsCoreSupport.kt, GmsCoreNames.kt).
 */
package com.nth.patches.shared.misc.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val MICROG_EXTENSION_CLASS = "Lcom/nth/patches/extension/microg/MicroG;"
private const val MICROG_STARTUP_PROVIDER = "com.nth.patches.extension.microg.MicroGStartupProvider"

internal val microGExtensionPatch = patch {
    extendWith("extensions/microg.mpe")

    execute {
        val microG = selectedMicroG
        val methods = mutableClassDefBy(MICROG_EXTENSION_CLASS).methods
        mapOf(
            "accountType" to microG.vendorGroupId,
            "label" to microG.label,
            "packageName" to microG.packageName,
            "pushTokenStore" to microG.pushTokenStore,
            "otherAccountType" to microG.other.vendorGroupId,
            "missingNotice" to microG.missingNotice,
            "downloadUrl" to microG.downloadUrl,
        ).forEach { (name, value) -> methods.single { it.name == name }.returnEarly(value) }
    }
}

internal val microGStartupPatch = patch {
    dependsOn(microGExtensionPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
                ?: throw PatchException("MicroG patch: AndroidManifest.xml has no root element")
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("MicroG patch: AndroidManifest.xml has no <application> element")

            val authority = "${manifest.getAttribute("package")}.nth.microg"
            val alreadyRegistered = (0 until application.childNodes.length).any { index ->
                val node = application.childNodes.item(index)
                node is Element && node.tagName == "provider" &&
                    node.getAttributeNS(ANDROID_NS, "name") == MICROG_STARTUP_PROVIDER
            }
            if (!alreadyRegistered) {
                val provider = document.createElement("provider")
                provider.setAttributeNS(ANDROID_NS, "android:name", MICROG_STARTUP_PROVIDER)
                provider.setAttributeNS(ANDROID_NS, "android:authorities", authority)
                provider.setAttributeNS(ANDROID_NS, "android:exported", "false")
                provider.setAttributeNS(ANDROID_NS, "android:initOrder", Int.MAX_VALUE.toString())
                application.appendChild(provider)
            }

            val existingQueries = document.getElementsByTagName("queries")
            val queries = if (existingQueries.length > 0) {
                existingQueries.item(0) as Element
            } else {
                document.createElement("queries").also { manifest.insertBefore(it, application) }
            }

            (listOf("com.google.android.gms") + MicroG.entries.map { it.packageName }).forEach { packageName ->
                val alreadyDeclared = (0 until queries.childNodes.length).any { index ->
                    val node = queries.childNodes.item(index)
                    node is Element && node.tagName == "package" &&
                        node.getAttributeNS(ANDROID_NS, "name") == packageName
                }
                if (!alreadyDeclared) {
                    val entry = document.createElement("package")
                    entry.setAttributeNS(ANDROID_NS, "android:name", packageName)
                    queries.appendChild(entry)
                }
            }
        }
    }
}

internal val microGManifestSpoofPatch = patch {
    dependsOn(microGStartupPatch)

    execute {
        val microG = selectedMicroG
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
                ?: throw PatchException("MicroG patch: AndroidManifest.xml has no root element")
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("MicroG patch: AndroidManifest.xml has no <application> element")

            val originalPackage = manifest.getAttribute("package")
            val appConfig = MICROG_APP_CONFIGS[originalPackage]
                ?: throw PatchException("MicroG patch: Unsupported package '$originalPackage' for MicroG RE spoofing.")

            val present = (0 until application.childNodes.length).mapNotNull { index ->
                val node = application.childNodes.item(index)
                if (node is Element && node.tagName == "meta-data") {
                    node.getAttributeNS(ANDROID_NS, "name")
                } else {
                    null
                }
            }.toSet()

            mapOf(
                "${microG.packageName}.SPOOFED_PACKAGE_NAME" to originalPackage,
                "${microG.packageName}.SPOOFED_PACKAGE_SIGNATURE" to appConfig.signerSha1,
                USED_MICROG_META_DATA to microG.packageName,
            ).forEach { (name, value) ->
                if (name !in present) {
                    val entry = document.createElement("meta-data")
                    entry.setAttributeNS(ANDROID_NS, "android:name", name)
                    entry.setAttributeNS(ANDROID_NS, "android:value", value)
                    application.appendChild(entry)
                }
            }

            // Rewrite c2dm permissions and actions in manifest
            val elements = document.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val attributes = elements.item(i).attributes ?: continue
                for (j in 0 until attributes.length) {
                    val attribute = attributes.item(j)
                    val original = attribute.nodeValue ?: continue
                    val rewritten = original.replace("com.google.android.c2dm", microG.c2dm)
                    if (rewritten != original) attribute.nodeValue = rewritten
                }
            }
        }
    }
}

private fun Method.safeInstructions(): List<Instruction> = try {
    implementation?.instructions?.toList().orEmpty()
} catch (t: Throwable) {
    emptyList()
}

private fun gmsStringReplacements(microG: MicroG): Map<String, String> = buildMap {
    put("com.google", microG.vendorGroupId)
    put("com.google.android.gms", microG.packageName)
    (MicroGRoutes.PERMISSIONS + MicroGRoutes.ACTIONS + MicroGRoutes.AUTHORITIES).forEach { name ->
        put(name, name.replaceFirst("com.google", microG.vendorGroupId))
    }
    put(FIREBASE_TOKEN_STORE, microG.pushTokenStore)
}

private fun contentUriReplacement(value: String, microG: MicroG): String? {
    if (!value.startsWith("content://")) return null
    for (authority in MicroGRoutes.AUTHORITIES) {
        val prefix = "content://$authority"
        if (value.startsWith(prefix)) {
            return "content://" + authority.replaceFirst("com.google", microG.vendorGroupId) + value.substring(prefix.length)
        }
    }
    return null
}

private fun replacementFor(
    instruction: Instruction,
    replacements: Map<String, String>,
    microG: MicroG,
): String? {
    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
        return null
    }
    val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string ?: return null
    return replacements[value] ?: contentUriReplacement(value, microG)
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
val microGAuthPatch = patch(
    name = "MicroG Auth & Play Services Bypass",
    description = "Bypasses Google Play Services availability checks and routes GMS calls to MicroG RE (v8+ and v7) for Google Sign-In.",
    default = false
) {
    dependsOn(microGManifestSpoofPatch)

    execute {
        val microG = selectedMicroG
        val originalPackage = document("AndroidManifest.xml").use { it.documentElement.getAttribute("package") }
        val appConfig = MICROG_APP_CONFIGS[originalPackage]
            ?: throw PatchException("MicroG patch: Unsupported package '$originalPackage' for MicroG RE spoofing.")

        // 1. Rewrite GMS strings across DEX classes
        val replacements = gmsStringReplacements(microG)
        val targets = mutableListOf<ClassDef>()
        var skippedCorrupt = 0

        classDefForEach { classDef ->
            val hit = classDef.methods.any { method ->
                method.safeInstructions().any { replacementFor(it, replacements, microG) != null }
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
                    val replacement = replacementFor(instruction, replacements, microG) ?: return@forEachIndexed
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
                                ?.string?.contains(microG.vendorGroupId) == true
                        }
                    }
                }
            }

            if (alreadyApplied) {
                println("MicroG: Google Play services strings are already rewritten for ${microG.label}. Skipping.")
            } else {
                throw PatchException(
                    "MicroG patch: no Google Play services string was rewritten and ${microG.vendorGroupId} is not present."
                )
            }
        } else {
            println("MicroG: rewrote $edits Google Play services string(s) for ${microG.label} in ${targets.size} class(es).")
        }

        // 2. Force availability check methods to return ConnectionResult.SUCCESS (0) if present
        val availabilityMethods = appConfig.availabilityFingerprints.mapNotNull { it.methodOrNull }

        if (availabilityMethods.isEmpty()) {
            println("MicroG: no Google Play Services availability check method found. Skipping availability bypass.")
        }

        for (method in availabilityMethods.distinct()) {
            val owner = mutableClassDefBy(method.definingClass)
            val targetMethod = owner.methods.firstOrNull {
                it.name == method.name && it.returnType == method.returnType && it.parameterTypes == method.parameterTypes
            }
            if (targetMethod != null) {
                owner.forceBody(
                    targetMethod,
                    "const/4 v0, 0x0\nreturn v0",
                    method.name
                )
            }
        }

        appConfig.ensureFingerprint?.methodOrNull?.let { ensureMethod ->
            val owner = mutableClassDefBy(ensureMethod.definingClass)
            val targetMethod = owner.methods.firstOrNull {
                it.name == ensureMethod.name && it.returnType == "V" && it.parameterTypes == ensureMethod.parameterTypes
            }
            if (targetMethod != null) {
                owner.forceBody(
                    targetMethod,
                    "return-void",
                    ensureMethod.name
                )
            }
        }

        // 3. Require the selected MicroG package for Google Maps if the SDK is present
        requireGmsCoreForMaps()
    }
}

/**
 * Helper factory function to create an app-specific MicroG Support patch.
 */
fun microGSupportPatch(
    compatibility: Compatibility,
    name: String = "MicroG Support",
    description: String = MICROG_SIGN_IN_DESCRIPTION
): Patch = patch(
    name = name,
    description = description,
    default = true
) {
    compatibleWith(compatibility)
    microGVersionOption()
    dependsOn(microGAuthPatch)
}

