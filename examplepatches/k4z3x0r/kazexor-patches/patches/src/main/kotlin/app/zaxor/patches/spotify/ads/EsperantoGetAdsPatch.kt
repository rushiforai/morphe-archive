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
internal const val CREATE_SLOT_REQUEST = "Lcom/spotify/ads/esperanto/proto/CreateSlotRequest;"
internal const val CREATE_SLOT_RESPONSE = "Lcom/spotify/ads/esperanto/proto/CreateSlotResponse;"
internal const val PREPARE_SLOT_REQUEST = "Lcom/spotify/ads/esperanto/proto/PrepareSlotRequest;"
internal const val PREPARE_SLOT_RESPONSE = "Lcom/spotify/ads/esperanto/proto/PrepareSlotResponse;"
internal const val TRIGGER_SLOT_REQUEST = "Lcom/spotify/ads/esperanto/proto/TriggerSlotRequest;"
internal const val TRIGGER_SLOT_RESPONSE = "Lcom/spotify/ads/esperanto/proto/TriggerSlotResponse;"
internal const val COROUTINE_CLIENT_BASE = "Lcom/spotify/esperanto/esperanto/CoroutineClientBase;"

internal val ESPERANTO_AD_RPC_PAIRS = listOf(
    GET_ADS_REQUEST to GET_ADS_RESPONSE,
    CREATE_SLOT_REQUEST to CREATE_SLOT_RESPONSE,
    PREPARE_SLOT_REQUEST to PREPARE_SLOT_RESPONSE,
    TRIGGER_SLOT_REQUEST to TRIGGER_SLOT_RESPONSE,
)

internal fun isGetAdsMethod(m: Method): Boolean =
    m.returnType == "Ljava/lang/Object;" && m.parameterTypes.size == 2 &&
        m.parameterTypes[0].toString() == GET_ADS_REQUEST &&
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.implementation != null

internal fun isEsperantoAdRpcMethod(m: Method): String? {
    if (m.returnType != "Ljava/lang/Object;" || m.parameterTypes.size != 2 ||
        AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null
    ) return null
    val req = m.parameterTypes[0].toString()
    return ESPERANTO_AD_RPC_PAIRS.firstOrNull { it.first == req }?.second
}

internal fun isGetAdsClient(cd: ClassDef): Boolean =
    !AccessFlags.INTERFACE.isSet(cd.accessFlags) && cd.superclass == COROUTINE_CLIENT_BASE &&
        cd.methods.any(::isGetAdsMethod)

internal fun isResponseParserFor(m: Method, respType: String): Boolean =
    AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == respType &&
        m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "[B"

internal fun isResponseParser(m: Method): Boolean = isResponseParserFor(m, GET_ADS_RESPONSE)

internal fun freeLocals(m: Method): Int = (m.implementation?.registerCount ?: 0) - 3

@Suppress("unused")
val esperantoGetAdsPatch = patch(
    name = "Zero-wait Esperanto ad slot interceptor",
    description = "Intercepts all 4 Spotify Esperanto ad-slot RPCs (GetAds, CreateSlot, PrepareSlot, TriggerSlot) with clean empty responses (live-toggleable in Aurora Hub).",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.EMPTY_ESPERANTO_AD_QUEUE)
        val parsers = mutableMapOf<String, String>()
        val targetRespTypes = ESPERANTO_AD_RPC_PAIRS.map { it.second }.toSet()
        classDefForEach { cd ->
            if (cd.type in targetRespTypes) {
                cd.methods.firstOrNull { isResponseParserFor(it, cd.type) }?.name?.let { parsers[cd.type] = it }
            }
        }
        if (GET_ADS_RESPONSE !in parsers) throw PatchException("GetAdsResponse byte[] parser not found")

        var patched = 0
        classDefForEach { cd ->
            if (AccessFlags.INTERFACE.isSet(cd.accessFlags) || cd.superclass != COROUTINE_CLIENT_BASE) return@classDefForEach
            val targets = cd.methods.mapNotNull { m -> isEsperantoAdRpcMethod(m)?.let { m to it } }
            if (targets.isEmpty()) return@classDefForEach
            val mutCls = mutableClassDefBy(cd)
            for ((target, respType) in targets) {
                val parseName = parsers[respType] ?: continue
                if (freeLocals(target) < 1) continue
                val mut = mutCls.methods.first { it == target }
                val origEntry = mut.getInstruction(0)
                val lbl = "zx_ads_orig_$patched"
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isEmptyAdQueueEnabled()Z
                        move-result v0
                        if-eqz v0, :$lbl
                        const/4 v0, 0x0
                        new-array v0, v0, [B
                        invoke-static {v0}, $respType->$parseName([B)$respType
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel(lbl, origEntry),
                )
                patched++
            }
        }
        if (patched == 0) throw PatchException("Esperanto Ad RPC clients not found")
    }
}
