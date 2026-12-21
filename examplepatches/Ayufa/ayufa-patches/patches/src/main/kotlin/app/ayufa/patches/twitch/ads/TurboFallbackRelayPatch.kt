package app.ayufa.patches.twitch.ads

import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n

@Suppress("unused")
val turboFallbackRelayPatch = bytecodePatch(
    name = "Auto fallback relay",
    description = "Adds the built-in on-device fallback relay and ad guard for the Turbo playlist proxy. When the primary proxy is unreachable or loses Turbo, live playlists are relayed automatically and playback returns to the primary once it recovers. If the primary playlist is about to serve an ad (ad marker or ad segment), playback switches to the alternate proxy path and the ad is swapped out on-device so it is never shown.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(turboAdBlockPatch)

    execute {
        // TwitchSettings.isAutoFallbackEnabled() is gated by fallbackRelayPatched();
        // flip the stub from false to true so the relay is only active when this patch is applied.
        val method = FallbackRelayStubFingerprint.method
        val implementation = method.implementation
        val first = implementation?.instructions?.firstOrNull()
        if (implementation == null || first?.opcode != Opcode.CONST_4 || implementation.registerCount != 1) {
            throw PatchException("Twitch: unexpected fallback relay stub")
        }
        method.replaceInstruction(0, BuilderInstruction11n(Opcode.CONST_4, 0, 1))
    }
}
