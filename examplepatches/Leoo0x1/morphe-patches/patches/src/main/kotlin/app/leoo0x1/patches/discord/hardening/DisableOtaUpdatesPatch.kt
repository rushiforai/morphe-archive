package app.leoo0x1.patches.discord.hardening

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.leoo0x1.patches.discord.shared.implementationOrThrow
import app.leoo0x1.patches.discord.shared.mutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The OTA bundle is the JavaScript that runs with full app privileges. Discord checks it
 * only with an MD5 hash that comes from the same manifest, so anyone who can present a
 * valid certificate for `discord.com` can replace it.
 *
 * `BASE_OTA_URI` is built in the static initialiser of `BundleUpdater` as
 * `Uri.Builder().scheme("https").authority("discord.com")`. Pointing it at a host that
 * cannot resolve makes every OTA request fail with a network error, which the updater
 * already handles, and the bundled `assets/index.android.bundle` stays in use.
 */
@Suppress("unused")
val disableOtaUpdatesPatch = patch(
    name = "Disable OTA bundle updates",
    description = "Stops Discord from downloading and applying a new JavaScript bundle at " +
        "runtime. The bundle is verified with an MD5 hash from the same server, so a " +
        "compromised certificate replaces the code that holds the login token."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        val clinit = mutableMethod("Lcom/discord/bundle_updater/BundleUpdater;", "<clinit>")
        val instructions = clinit.implementationOrThrow.instructions

        val hostIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? StringReference)?.string == "discord.com"
        }
        if (hostIndex < 0) throw PatchException("BundleUpdater does not build the OTA base URI.")

        val register = (instructions[hostIndex] as OneRegisterInstruction).registerA
        clinit.replaceInstruction(hostIndex, "const-string v$register, \"ota.invalid\"")
    }
}
