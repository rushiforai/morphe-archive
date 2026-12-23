/*
 * Adapts Morphe's spoofSignaturePatch and changePackageInstallerPatch behavior
 * for Imou Life 10.10.0.
 *
 * Upstream references:
 * - https://github.com/MorpheApp/morphe-patches-library/blob/main/patch-library/src/main/kotlin/app/morphe/patches/all/misc/fix/spoofsignature/SpoofSignaturePatch.kt
 * - https://github.com/MorpheApp/morphe-patches-library/blob/main/patch-library/src/main/kotlin/app/morphe/patches/all/misc/fix/changepackageinstaller/ChangePackageInstallerPatch.kt
 *
 * Copyright 2026 Morphe.
 * See the included NOTICE file for §7(c) terms that apply to this code.
 */
package app.v1b3harshal.patches.imou.integrity

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.v1b3harshal.patches.imou.shared.Constants.COMPATIBILITY_IMOU
import app.v1b3harshal.patches.imou.shared.mutableImouMethod
import app.v1b3harshal.patches.imou.shared.replaceImouBody
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import java.util.logging.Logger

/** SHA-1 of Imou's original Google Play signing certificate in colon form. */
private const val ORIGINAL_CERT_SHA1_COLON =
    "10:9A:1C:07:66:8D:09:68:7E:B6:CB:AE:69:3D:81:1C:AE:4B:D0:3B"

/** Matches Morphe's ChangePackageInstallerPatch default ("app store" source). */
private const val SPOOFED_INSTALLER_PACKAGE = "com.android.vending"
private const val PACKAGE_INSTALLER_PACKAGE_SOURCE_STORE = 2

private val INSTALLER_SOURCE_METHODS = mapOf(
    "Landroid/content/pm/PackageManager;->getInstallerPackageName(Ljava/lang/String;)Ljava/lang/String;" to false,
    "Landroid/content/pm/InstallSourceInfo;->getInstallingPackageName()Ljava/lang/String;" to false,
    "Landroid/content/pm/InstallSourceInfo;->getInitiatingPackageName()Ljava/lang/String;" to false,
    "Landroid/content/pm/InstallSourceInfo;->getPackageSource()I" to true,
)

/**
 * Bypasses Imou's startup signature gate. SplashActivity.ol() constructs LYf/f
 * with the original certificate's colon-form SHA-1 and checks LYf/f.b(), which
 * hashes the installed APK's signing certificate through LYf/f.c(). Returning
 * the original SHA-1 from c() makes b() pass on independently re-signed APKs,
 * avoiding the "Please download the official version of the Imou Life App"
 * toast and the delayed System.exit(0).
 */
@Suppress("unused")
val imouSignatureSpoofPatch = bytecodePatch(
    name = "Spoof signature verification",
    description = "Reports Imou's original signing certificate hash to the startup " +
        "signature check so independently patched and re-signed APKs do not show " +
        "\"Please download the official version of the Imou Life App\" and exit.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)

    execute {
        mutableImouMethod(
            "LYf/f;",
            "c",
            "",
            "Ljava/lang/String;",
        ).replaceImouBody(
            """
                const-string v0, "$ORIGINAL_CERT_SHA1_COLON"
                return-object v0
            """.trimIndent(),
        )
    }
}

/**
 * Mirrors Morphe's changePackageInstallerPatch: every read of the installer
 * package/source reports Google Play so the app behaves as a Play Store install
 * after sideloading a patched APK.
 */
@Suppress("unused")
val imouInstallerSourceSpoofPatch = bytecodePatch(
    name = "Spoof installer source",
    description = "Reports com.android.vending (Google Play Store, source 2) from " +
        "GetInstallerPackageName and InstallSourceInfo lookups in Imou Life 10.10.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IMOU)

    execute {
        val targetClasses = linkedSetOf<String>()
        classDefForEach { classDef ->
            val hasTargetCall = classDef.methods.any { method ->
                method.implementation?.instructions?.any { instruction ->
                    instruction.installerSourceReturnIsInt() != null
                } == true
            }
            if (hasTargetCall) targetClasses += classDef.type
        }

        var changesMade = false
        for (descriptor in targetClasses) {
            val mutableClass = mutableClassDefBy(descriptor)
            for (method in mutableClass.methods) {
                val implementation = method.implementation ?: continue
                val instructions = implementation.instructions
                val replacements = mutableListOf<Pair<Int, BuilderInstruction>>()
                instructions.forEachIndexed { index, instruction ->
                    val isIntReturn = instruction.installerSourceReturnIsInt() ?: return@forEachIndexed
                    val next = instructions.getOrNull(index + 1) ?: return@forEachIndexed
                    val expectedOpcode = if (isIntReturn) Opcode.MOVE_RESULT else Opcode.MOVE_RESULT_OBJECT
                    if (next.opcode != expectedOpcode) return@forEachIndexed

                    val register = (next as OneRegisterInstruction).registerA
                    val replacement = if (isIntReturn) {
                        BuilderInstruction11n(
                            Opcode.CONST_4,
                            register,
                            PACKAGE_INSTALLER_PACKAGE_SOURCE_STORE,
                        )
                    } else {
                        BuilderInstruction21c(
                            Opcode.CONST_STRING,
                            register,
                            ImmutableStringReference(SPOOFED_INSTALLER_PACKAGE),
                        )
                    }
                    replacements += (index + 1) to replacement
                }
                replacements.forEach { (index, replacement) ->
                    method.replaceInstruction(index, replacement)
                    changesMade = true
                }
            }
        }

        if (!changesMade) {
            Logger.getLogger("ImouInstallerSourceSpoof").info(
                "No installer source checks found, no changes applied",
            )
        }
    }
}

/**
 * Returns whether the instruction invokes an installer source getter, mapped to
 * whether its return type is int (and therefore expects MOVE_RESULT).
 */
private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.installerSourceReturnIsInt(): Boolean? {
    if (this !is ReferenceInstruction) return null
    val method = reference as? MethodReference ?: return null
    val descriptor = "${method.definingClass}->${method.name}(" +
        method.parameterTypes.joinToString("") { it.toString() } +
        ")${method.returnType}"
    return INSTALLER_SOURCE_METHODS[descriptor]
}
