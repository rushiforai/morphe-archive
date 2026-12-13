/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/ads/EsperantoGetAdsPatch.kt
// Kotlin / Morphe Patcher / Short-circuits the Esperanto "GetAds" suspend call with an empty response (live-toggleable).
// Own RE of 9.2.8.2987 (dexlib2 over the real APK): `p.a62` is a FINAL CLASS extending
// com.spotify.esperanto.esperanto.CoroutineClientBase with `a(GetAdsRequest, Continuation): Object`.
// GetAdsResponse has NO getDefaultInstance(); the client decodes the reply with the static byte[] parser.
// Experimental opt-in (default = false): does not claim to stop server-side audio ad streams.

package app.zaxor.patches.spotify.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_ADS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.HOOKS_CLASS
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

internal const val GET_ADS_REQUEST = "Lcom/spotify/ads/esperanto/proto/GetAdsRequest;"
internal const val GET_ADS_RESPONSE = "Lcom/spotify/ads/esperanto/proto/GetAdsResponse;"
internal const val COROUTINE_CLIENT_BASE = "Lcom/spotify/esperanto/esperanto/CoroutineClientBase;"

internal fun isGetAdsMethod(m: Method): Boolean =
    m.returnType == "Ljava/lang/Object;" && m.parameterTypes.size == 2 &&
        m.parameterTypes[0].toString() == GET_ADS_REQUEST &&
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.implementation != null

internal fun isGetAdsClient(cd: ClassDef): Boolean =
    !AccessFlags.INTERFACE.isSet(cd.accessFlags) && cd.superclass == COROUTINE_CLIENT_BASE &&
        cd.methods.any(::isGetAdsMethod)

internal fun isResponseParser(m: Method): Boolean =
    AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == GET_ADS_RESPONSE &&
        m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "[B"

internal fun freeLocals(m: Method): Int = (m.implementation?.registerCount ?: 0) - 3

@Suppress("unused")
val esperantoGetAdsPatch = patch(
    name = "Zero-wait Esperanto ad slot interceptor",
    description = "Answers Spotify's Esperanto GetAds request with an empty response when toggled on in Aurora Hub (experimental opt-in).",
    default = false,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.EMPTY_ESPERANTO_AD_QUEUE)
        var parser: String? = null
        classDefForEach { cd ->
            if (cd.type == GET_ADS_RESPONSE) {
                parser = cd.methods.firstOrNull(::isResponseParser)?.name
            }
        }
        val parseName = parser ?: throw PatchException("GetAdsResponse byte[] parser not found")

        var patched = 0
        classDefForEach { cd ->
            if (!isGetAdsClient(cd)) return@classDefForEach
            val target = cd.methods.first(::isGetAdsMethod)
            if (freeLocals(target) < 1) throw PatchException("No free register in ${cd.type}")
            val mut = mutableClassDefBy(cd).methods.first { it == target }
            val origEntry = mut.getInstruction(0)
            mut.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->isEmptyAdQueueEnabled()Z
                    move-result v0
                    if-eqz v0, :zx_ads_orig
                    const/4 v0, 0x0
                    new-array v0, v0, [B
                    invoke-static {v0}, $GET_ADS_RESPONSE->$parseName([B)$GET_ADS_RESPONSE
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("zx_ads_orig", origEntry),
            )
            patched++
        }
        if (patched == 0) throw PatchException("Esperanto GetAds client not found")
    }
}
