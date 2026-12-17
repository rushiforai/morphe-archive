package com.nth.patches.shared.misc.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.nth.patches.chineseskill.shared.ChineseSkillConstants.COMPATIBILITY_CHINESE_SKILL
import com.nth.patches.mapswithme.shared.MapsWithMeConstants.COMPATIBILITY_MAPS_WITH_ME
import com.nth.patches.pitchtrainer.shared.PitchTrainerConstants.COMPATIBILITY_PITCH_TRAINER
import com.nth.patches.simplypiano.shared.SimplyPianoConstants.COMPATIBILITY_SIMPLY_PIANO
import com.nth.patches.videoconverter.shared.VideoConverterConstants.COMPATIBILITY_VIDEO_CONVERTER
import com.nth.patches.chesspatterns.shared.ChessPatternsConstants.COMPATIBILITY_CHESS_PATTERNS
import com.nth.patches.wps.shared.WpsConstants.COMPATIBILITY_WPS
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

private fun Method.safeInstructions(): List<Instruction> = try {
    implementation?.instructions?.toList().orEmpty()
} catch (t: Throwable) {
    emptyList()
}

private fun gmsStringReplacements(): Map<String, String> = buildMap {
    put("com.google", MICROG_VENDOR)
    put("com.google.android.gms", MICROG_PACKAGE)
    (MicroGRoutes.PERMISSIONS + MicroGRoutes.ACTIONS + MicroGRoutes.AUTHORITIES).forEach { name ->
        put(name, name.replace("com.google", MICROG_VENDOR))
    }
}

private fun contentUriReplacement(value: String): String? {
    if (!value.startsWith("content://")) return null
    for (authority in MicroGRoutes.AUTHORITIES) {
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
val microGAuthPatch = patch(
    name = "MicroG Auth & Play Services Bypass",
    description = "Bypasses Google Play Services availability checks and routes GMS calls to MicroG RE for Google Sign-In.",
    default = true
) {
    compatibleWith(
        COMPATIBILITY_CHINESE_SKILL,
        COMPATIBILITY_MAPS_WITH_ME,
        COMPATIBILITY_PITCH_TRAINER,
        COMPATIBILITY_SIMPLY_PIANO,
        COMPATIBILITY_VIDEO_CONVERTER,
        COMPATIBILITY_CHESS_PATTERNS,
        COMPATIBILITY_WPS
    )

    execute {
        lateinit var appConfig: MicroGAppConfig

        // 1. Prepare AndroidManifest.xml for MicroG RE spoofing
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
                ?: throw PatchException("MicroG patch: AndroidManifest.xml has no root element")
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("MicroG patch: AndroidManifest.xml has no <application> element")

            val originalPackage = manifest.getAttribute("package")
            appConfig = MICROG_APP_CONFIGS[originalPackage]
                ?: throw PatchException("MicroG patch: Unsupported package '$originalPackage' for MicroG RE spoofing.")

            // Inject spoofed package name & signature metadata for MicroG RE
            val existing = application.childNodes
            val present = (0 until existing.length).mapNotNull { index ->
                val node = existing.item(index)
                if (node is Element && node.tagName == "meta-data") {
                    node.getAttributeNS(ANDROID_NS, "name")
                } else {
                    null
                }
            }.toSet()

            mapOf(
                "$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME" to originalPackage,
                "$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE" to appConfig.signerSha1,
                "$MICROG_VENDOR.MICROG_PACKAGE_NAME" to MICROG_PACKAGE
            ).forEach { (name, value) ->
                if (name !in present) {
                    val entry = document.createElement("meta-data")
                    entry.setAttributeNS(ANDROID_NS, "android:name", name)
                    entry.setAttributeNS(ANDROID_NS, "android:value", value)
                    application.appendChild(entry)
                }
            }

            // Add queries for Google Play Services & MicroG packages
            val existingQueries = document.getElementsByTagName("queries")
            val queries = if (existingQueries.length > 0) {
                existingQueries.item(0) as Element
            } else {
                document.createElement("queries").also { manifest.insertBefore(it, application) }
            }

            PLAY_SERVICES_PACKAGES.forEach { packageName ->
                val alreadyDeclared = (0 until queries.childNodes.length).any { index ->
                    val node = queries.childNodes.item(index)
                    node is Element && node.tagName == "package" && node.getAttributeNS(ANDROID_NS, "name") == packageName
                }
                if (!alreadyDeclared) {
                    val entry = document.createElement("package")
                    entry.setAttributeNS(ANDROID_NS, "android:name", packageName)
                    queries.appendChild(entry)
                }
            }

            // Rewrite c2dm permissions and actions in manifest
            val transformations = mapOf("com.google.android.c2dm" to MICROG_C2DM)
            val elements = document.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val attributes = elements.item(i).attributes ?: continue
                for (j in 0 until attributes.length) {
                    val attribute = attributes.item(j)
                    val original = attribute.nodeValue ?: continue
                    val rewritten = transformations.entries.fold(original) { acc, (from, to) ->
                        acc.replace(from, to)
                    }
                    if (rewritten != original) attribute.nodeValue = rewritten
                }
            }
        }

        // 2. Rewrite GMS strings across DEX classes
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
                    "MicroG patch: no Google Play services string was rewritten and $MICROG_VENDOR is not present."
                )
            }
        } else {
            println("MicroG: rewrote $edits Google Play services string(s) in ${targets.size} class(es).")
        }

        // 3. Force availability check methods to return ConnectionResult.SUCCESS (0) if present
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
    }
}
