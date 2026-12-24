/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * The ad system's startup: it loads the saved ad config, starts the splash, interstitial, banner and native ad
 * managers, registers the config listener, then creates the TopOn ad plugin's service by class name, whose package is
 * `topon` in some releases and `topon2` in others. It ends by setting the flag that says whether the plugin is needed.
 */
private val adsStartupFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("adConfig"), string(".TopOnService", StringComparisonType.ENDS_WITH)),
)

private val adSystemPatch = patch {
    execute {
        val startup = adsStartupFingerprint.method
        // The flag starts as true, and the app downloads and starts the plugin on its own while it is. When it is false,
        // the plugin loader goes straight to its callback, which starts the login plugin.
        val flag = startup.instructions.filter { it.opcode == Opcode.SPUT_BOOLEAN }
            .map { (it as ReferenceInstruction).reference as FieldReference }.distinct().singleOrNull()
            ?: throw PatchException("APKPure: TopOn plugin flag not found.")
        val holder = mutableClassDefBy(flag.definingClass)
        // R8 writes the initial value either on the field or in the static initializer.
        holder.staticFields.single { it.name == flag.name }.initialValue = null
        holder.methods.single { it.name == "<clinit>" }.apply {
            instructions.toList().forEachIndexed { index, instruction ->
                if ((instruction as? ReferenceInstruction)?.reference == flag) replaceInstruction(index, "nop")
            }
        }
        startup.addInstructions(0, "return-void")
    }
}

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes the splash ad, the sponsored banner on app pages, the sponsored apps marked \"AD\" and every other ad slot.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Ads")
    dependsOn(adSystemPatch, skipSplashAdPatch, hideAppDetailAdsPatch, hideSponsoredRowsPatch)
}
