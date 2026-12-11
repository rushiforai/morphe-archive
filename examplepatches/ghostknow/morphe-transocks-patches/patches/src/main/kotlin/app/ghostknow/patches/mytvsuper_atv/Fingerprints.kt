package app.ghostknow.patches.mytvsuper_atv

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * RemoteConfigAdManager.Companion.isAdFreeUser() — the ad-free flag reader.
 *
 * A nullable Boolean companion field set from the Boss API profile response
 * (BossUserAccount.adFree). Its value flows into needCallAd():
 *
 *   isAdFreeUser() == false → needCallAd = true  → load and show ad
 *   isAdFreeUser() == true  → check VasAdConfig  → all ad types skipped:
 *                                                   preroll, midroll, postroll,
 *                                                   VOD instream, liveroll,
 *                                                   L-shape, GIS, keyup, offroll
 *   isAdFreeUser() == null  → check VasAdConfig (same path as true)
 *
 * Class and method names are not obfuscated (Kotlin companion object).
 *
 * Original body:
 *     invoke-static {}, RemoteConfigAdManager;->access$isAdFreeUser$cp()Ljava/lang/Boolean;
 *     move-result-object v0
 *     return-object v0
 */
internal object IsAdFreeUserFingerprint : Fingerprint(
    definingClass = "Lcom/tvb/mytvsuper/atv/player/RemoteConfigAdManager\$Companion;",
    name = "isAdFreeUser",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(),
)
