/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import io.github.fantalab.patches.analytics.FacebookAppEventsLoggerFingerprint
import io.github.fantalab.patches.analytics.disableAnalyticsPatch
import io.github.fantalab.patches.codepush.CodePushDeploymentKeyFingerprint
import io.github.fantalab.patches.codepush.FantalabJsBundleFileFingerprint
import io.github.fantalab.patches.codepush.disableCodePushPatch
import io.github.fantalab.patches.home.cleanHomePatch
import io.github.fantalab.patches.nav.hideManagerButtonPatch
import io.github.fantalab.patches.popups.blockPromoPopupsPatch
import io.github.fantalab.patches.premium.unlockPremiumPatch
import io.github.fantalab.patches.rename.changePackageNamePatch
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.io.path.createTempDirectory

/**
 * Applies the patches to a stock base APK, resolves the native fingerprints, runs the Hermes
 * patcher and optionally writes an unsigned APK.
 *
 * Usage: `ValidatePatchesKt <stock-apk> [unsigned-output-apk] [new-package-name]`
 */
fun main(arguments: Array<String>) {
    require(arguments.isNotEmpty()) {
        "Usage: ValidatePatchesKt <stock-apk> [unsigned-output-apk] [new-package-name]"
    }

    val input = File(arguments[0]).canonicalFile
    require(input.isFile) { "Stock APK does not exist: $input" }

    val output = arguments.getOrNull(1)?.let(::File)?.canonicalFile
    val newPackageName = arguments.getOrNull(2)?.takeIf { it.isNotBlank() }
    val workspace = createTempDirectory("fantalab-patches").toFile()

    val fingerprints = listOf(
        FantalabJsBundleFileFingerprint,
        CodePushDeploymentKeyFingerprint,
        FacebookAppEventsLoggerFingerprint,
    )

    val renamePatch = newPackageName?.let { name ->
        changePackageNamePatch.also { patch ->
            patch.options["packageName"] = name
        }
    }

    val selected = buildSet {
        add(unlockPremiumPatch)
        add(blockPromoPopupsPatch)
        add(disableCodePushPatch)
        add(hideManagerButtonPatch)
        add(disableAnalyticsPatch)
        add(cleanHomePatch)
        if (renamePatch != null) add(renamePatch)
    }

    Patcher(PatcherConfig(apkFile = input, temporaryFilesPath = workspace, validate = true)).use { patcher ->
        patcher += selected

        runBlocking {
            patcher().collect { result ->
                result.exception?.let { throw it }
                println("Applied: ${result.patch.name}")
            }
        }

        if (newPackageName != null) {
            println()
            println("Package name renamed to $newPackageName")
        }

        println()
        println("Fingerprints resolved against ${input.name}:")
        fingerprints.forEach { fingerprint ->
            val method = runCatching { fingerprint.method }.getOrElse { error ->
                throw IllegalStateException("Unresolved fingerprint $fingerprint", error)
            }
            println("  ${method.definingClass}->${method.name}${method.parameterTypes.joinToString(",", "(", ")")}${method.returnType}")
        }

        println()
        println("Patched bytecode:")
        listOf(
            "getJSBundleFile" to FantalabJsBundleFileFingerprint,
            "CodePush deployment key" to CodePushDeploymentKeyFingerprint,
            "Facebook App Events logger" to FacebookAppEventsLoggerFingerprint,
        ).forEach { (label, fingerprint) ->
            val method = fingerprint.method
            println("  [$label] ${method.definingClass}->${method.name}")
            method.implementation?.instructions?.forEach { instruction ->
                println("      ${instruction.describe()}")
            }
        }

        if (output != null) {
            patcher.writeApk(output)
            println()
            println("Patched APK written to $output")
        }
    }
}

/**
 * A compact smali-like rendering of an instruction, enough to review the patches.
 */
internal fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.describe(): String {
    val instruction = this
    val builder = StringBuilder(instruction.opcode.name.lowercase().replace('_', '-'))

    fun registers(): String = when (instruction) {
        is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction ->
            buildList {
                repeat(instruction.registerCount) { index ->
                    add(
                        when (index) {
                            0 -> instruction.registerC
                            1 -> instruction.registerD
                            2 -> instruction.registerE
                            3 -> instruction.registerF
                            else -> instruction.registerG
                        }
                    )
                }
            }.joinToString(", ") { "v$it" }

        is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction ->
            "v${instruction.startRegister} .. v${instruction.startRegister + instruction.registerCount - 1}"

        is com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction ->
            "v${instruction.registerA}, v${instruction.registerB}, v${instruction.registerC}"

        is com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction ->
            "v${instruction.registerA}, v${instruction.registerB}"

        is com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction ->
            "v${instruction.registerA}"

        else -> ""
    }

    val registers = registers()
    if (registers.isNotEmpty()) builder.append(" { ").append(registers).append(" }")

    when (instruction) {
        is com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction -> {
            val reference = instruction.reference
            if (reference is com.android.tools.smali.dexlib2.iface.reference.StringReference) {
                builder.append(" \"").append(reference.string.replace("\n", "\\n")).append('"')
            } else {
                builder.append(" ").append(reference.toString())
            }
        }

        is com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction ->
            builder.append(", #").append(instruction.narrowLiteral)

        is com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction ->
            builder.append(", #").append(instruction.wideLiteral)

        else -> Unit
    }

    return builder.toString()
}
