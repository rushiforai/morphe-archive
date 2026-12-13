/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/privacy/SpotifyPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Zero Ad-ID Shield, PBKDF2 App Lock, Recents Privacy & Per-App Proxy

package app.zaxor.patches.spotify.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOOKS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val AD_ID_INFO_CLASS = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;"

@Suppress("unused")
val zeroAdIdPrivacyPatch = patch(
    name = "Zero Advertising ID & telemetry hygiene",
    description = "Returns a zeroed UUID and limit-ad-tracking=true from AdvertisingIdClient\$Info when toggled on in Aurora Hub.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.ZERO_AD_ID_PRIVACY)
        val infoCls = mutableClassDefByOrNull(AD_ID_INFO_CLASS)
            ?: throw PatchException("AdvertisingIdClient\$Info not found in Spotify APK")

        val getId = infoCls.methods.firstOrNull {
            it.name == "getId" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
        } ?: throw PatchException("AdvertisingIdClient\$Info.getId() not found")
        val idInsns = getId.instructions.toList()
        for (idx in idInsns.indices.reversed()) {
            if (idInsns[idx].opcode != Opcode.RETURN_OBJECT) continue
            val reg = (idInsns[idx] as OneRegisterInstruction).registerA
            getId.addInstructions(
                idx,
                """
                    invoke-static {v$reg}, $HOOKS_CLASS->filterAdId(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }

        val isLat = infoCls.methods.firstOrNull {
            it.name == "isLimitAdTrackingEnabled" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("AdvertisingIdClient\$Info.isLimitAdTrackingEnabled() not found")
        val latInsns = isLat.instructions.toList()
        for (idx in latInsns.indices.reversed()) {
            if (latInsns[idx].opcode != Opcode.RETURN) continue
            val reg = (latInsns[idx] as OneRegisterInstruction).registerA
            isLat.addInstructions(
                idx,
                """
                    invoke-static {v$reg}, $HOOKS_CLASS->filterLimitAdTracking(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }
    }
}

@Suppress("unused")
val biometricPinAppLockPatch = patch(
    name = "Spotify Biometric & PBKDF2 PIN lock",
    description = "Protects Spotify and your listening taste profile behind a PBKDF2-HMAC-SHA256 hashed PIN lock with configurable grace timeout.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.BIOMETRIC_PIN_APP_LOCK)
    }
}

@Suppress("unused")
val recentsPrivacyShieldPatch = patch(
    name = "Recents thumbnail privacy shield",
    description = "Applies FLAG_SECURE dynamically so the Android Recents switcher hides your active Spotify screen.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.RECENTS_PRIVACY_SHIELD)
    }
}

@Suppress("unused")
val perAppProxyRouterPatch = patch(
    name = "Per-app HTTP & SOCKS5 proxy router",
    description = "Routes Spotify's JVM network traffic through a user-configured HTTP or SOCKS5 proxy without a system-wide VPN.",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PER_APP_PROXY_ROUTER)
    }
}
