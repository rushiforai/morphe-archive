/*
 * Patches for VidHub.
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.vidhub.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.vidhub.patches.shared.VidhubConstants.VIDHUB
import app.vidhub.patches.shared.VidhubConstants.VIDHUB_MOBILE

/** The visible dex contains only the NetEase NIS shell; its classes have stable names. */
private const val SHELL_APPLICATION = "Lcom/netease/nis/wrapper/MyApplication;"
private const val SHELL_DIALOG = "Lcom/netease/nis/wrapper/NEDialog;"

/** The injected extension: seeds the licence state and arms the native exit guard. */
private const val EXTENSION = "Lapp/daremote/vidhub/VidhubPremium;"

/**
 * Unlocks VidHub premium and stops the NIS risk engine from killing the app.
 *
 * The real application is decrypted at runtime, so its licence methods are not in the APK that
 * Morphe patches. The patch uses the same extension the working ReSeam patch uses: it is added as
 * a dex by [vidhubNativePatch] and called from the shell application. It seeds every preference
 * file the licence code reads, injects a permanent licence once the real classes are loaded, and
 * arms `libvipfucker.so`, whose seccomp trap turns the NIS `exit_group(28)` tamper verdict into a
 * signal the app survives. This is the native half of the fix: `libnesec.so` is a self-decrypting
 * packer whose bytes cannot be edited safely.
 */
@Suppress("unused")
val vidhubPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks VidHub local premium on all versions, both the TV app " +
            "(com.oumi.utility.media.hub) and the mobile app (com.mac.utility.media.hub): " +
            "seeds the VIP licence state, removes the playback quota, disables the NIS " +
            "install-source risk dialog and traps the shell's native tamper exit.",
    default = true,
) {
    compatibleWith(VIDHUB, VIDHUB_MOBILE)

    execute {
        disarmRiskDialog()
        callExtension()
    }
}

/**
 * Stops the shell from acting on the native engine's risk verdict.
 *
 * `showProbation` calls `showRiskMessage` during `attachBaseContext`; `exitApp` kills the process.
 * The methods are left in place so callers keep their control flow, but the warning and exit no
 * longer happen.
 */
private fun BytecodePatchContext.disarmRiskDialog() {
    val dialog = classDefByOrNull(SHELL_DIALOG)
        ?: throw PatchException("Could not find the NIS shell class $SHELL_DIALOG")

    val mutable = mutableClassDefBy(dialog.type)

    for (name in listOf("showRiskMessage", "showDialog", "showProbation", "showToast")) {
        val method = mutable.methods.firstOrNull { it.name == name }
            ?: throw PatchException("Could not find $SHELL_DIALOG->$name")
        method.returnEarly()
        println("[vidhub] neutralised $SHELL_DIALOG->$name")
    }

    val exit = mutable.methods.firstOrNull { it.name == "exitApp" }
        ?: throw PatchException("Could not find $SHELL_DIALOG->exitApp")
    exit.returnEarly(false)
    println("[vidhub] $SHELL_DIALOG->exitApp now returns false")
}

/**
 * Calls the extension at the same points the ReSeam patch uses.
 *
 * `markOfficial` runs before the original `attachBaseContext` so the exit guard is armed before
 * the NIS shell initialises. `init` runs after the original `onCreate`, by which time the real
 * classes have been unpacked, so reflection can reach `LicensesHelper`.
 */
private fun BytecodePatchContext.callExtension() {
    val app = classDefByOrNull(SHELL_APPLICATION)
        ?: throw PatchException("Could not find the NIS shell application $SHELL_APPLICATION")
    val mutable = mutableClassDefBy(app.type)

    val attach = mutable.methods.firstOrNull { it.name == "attachBaseContext" }
        ?: throw PatchException("Could not find $SHELL_APPLICATION->attachBaseContext")
    attach.addInstructions(0, "invoke-static { p1 }, $EXTENSION->markOfficial(Landroid/content/Context;)V")

    val onCreate = mutable.methods.firstOrNull { it.name == "onCreate" }
        ?: throw PatchException("Could not find $SHELL_APPLICATION->onCreate")
    val end = onCreate.implementation!!.instructions.size - 1
    onCreate.addInstructions(end, "invoke-static { p0 }, $EXTENSION->init(Landroid/content/Context;)V")

    println("[vidhub] extension armed at ${PREFERENCE_NAMES.size} preference files")
}

/** Preference files the extension seeds; kept for the startup message. */
private val PREFERENCE_NAMES = listOf(
    "VHLicensePrefs",
    "licenses",
    "sharedPref",
    "config",
    "com.mac.utility.media.hub_preferences",
    "com.oumi.utility.media.hub_preferences",
)
