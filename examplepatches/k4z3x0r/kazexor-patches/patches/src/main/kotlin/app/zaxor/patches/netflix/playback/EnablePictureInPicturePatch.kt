/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/EnablePictureInPicturePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Picture-in-Picture always on (R8-resilient)
// Portions derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants
import app.zaxor.patches.netflix.shared.wrapBooleanReturn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val enablePictureInPicturePatch = bytecodePatch(
    name = "Picture-in-Picture always on",
    description = "Keeps Picture-in-Picture available even when Netflix disables it for your device via server config. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.ENABLE_PIP)

        // Locate DeviceConfigData (o.lar on 9.95.0) structurally by its un-obfuscated `shouldDisablePip` field.
        var configType: String? = null
        classDefForEach { cls ->
            if (cls.fields.any { it.name == "shouldDisablePip" && it.type == "Z" }) {
                configType = cls.type
            }
        }
        val targetConfigType = configType ?: throw PatchException("Netflix shouldDisablePip config class not found")

        // Hook every 0-arg boolean getter reading `shouldDisablePip` (e.g. o.kpp.an()Z or DeviceConfigData.getShouldDisablePip()Z)
        val readerOwners = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hits = cls.methods.any { m ->
                m.returnType == "Z" &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.IGET_BOOLEAN &&
                            ((ins as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                                f.definingClass == targetConfigType && f.name == "shouldDisablePip"
                            } == true
                    } == true
            }
            if (hits) readerOwners += cls.type
        }

        if (readerOwners.isEmpty()) {
            throw PatchException("Netflix shouldDisablePip reader method not found")
        }

        for (owner in readerOwners) {
            mutableClassDefBy(owner).methods.filter { m ->
                m.returnType == "Z" &&
                    m.parameterTypes.isEmpty() &&
                    m.implementation?.instructions?.any { ins ->
                        ins.opcode == Opcode.IGET_BOOLEAN &&
                            ((ins as ReferenceInstruction).reference as? FieldReference)?.let { f ->
                                f.definingClass == targetConfigType && f.name == "shouldDisablePip"
                            } == true
                    } == true
            }.forEach { it.wrapBooleanReturn("shouldDisablePip") }
        }

        // Also lift Netflix's AD_SUPPORTED plan PiP gate in pFX.e(Context, boolean)Z
        // (structurally anchored via "ui.allowpip" literal + (Context, boolean)Z signature).
        val pipGateOwners = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { m ->
                    m.returnType == "Z" &&
                        m.paramTypeStrings() == listOf("Landroid/content/Context;", "Z") &&
                        "ui.allowpip" in m.stringConstants()
                }
            ) {
                pipGateOwners += cls.type
            }
        }
        for (owner in pipGateOwners) {
            mutableClassDefBy(owner).methods.filter { m ->
                m.returnType == "Z" &&
                    m.paramTypeStrings() == listOf("Landroid/content/Context;", "Z") &&
                    "ui.allowpip" in m.stringConstants()
            }.forEach { m ->
                val flagReg = if (AccessFlags.STATIC.isSet(m.accessFlags)) "p1" else "p2"
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {$flagReg .. $flagReg}, $RUNTIME_CLASS->filterPipAdSupported(Z)Z
                        move-result $flagReg
                    """.trimIndent(),
                )
            }
        }
    }
}
