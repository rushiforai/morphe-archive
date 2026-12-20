package app.ghostknow.patches.rummikub

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.resourceFile
import java.io.File

/**
 * Shared machinery for the Rummikub native patches.
 *
 * Rummikub is a Unity IL2CPP game, so its game logic is native ARM64 code
 * inside [LIB_IL2CPP] rather than DEX bytecode. The patches in this package
 * therefore edit the raw library bytes instead of smali.
 *
 * Every site is verified against the exact bytes of the 4.14.18
 * (versionCode 20261202) build before it is replaced, so patching a different
 * build fails fast with a clear error instead of silently corrupting the
 * library. The offsets are file offsets inside the stored library: the code
 * segment of the ELF maps VA 0x1611ec0 to file offset 0x160dec0, hence
 * file_offset = VA - 0x4000 for every site below.
 */
internal object Il2CppNativePatches {
    const val LIB_IL2CPP = "lib/arm64-v8a/libil2cpp.so"

    /**
     * One byte-level edit inside [LIB_IL2CPP].
     *
     * @param name Human-readable name of the patched method, used in errors.
     * @param offset File offset of the site inside the stored library.
     * @param verifyHex Original bytes at [offset]: the bytes being replaced
     *   plus trailing context, checked before anything is written.
     * @param replaceHex Replacement bytes, written over the first
     *   [replace.size] bytes of the site.
     */
    class Site(val name: String, val offset: Int, verifyHex: String, replaceHex: String) {
        val verify: ByteArray = verifyHex.hexBytes()
        val replace: ByteArray = replaceHex.hexBytes()
    }

    /**
     * The reward stub written over the three rewarded coroutine MoveNext
     * methods. It sets AdsMaster.RewardPending = true (and NoAdsAvailable =
     * false), marks the coroutine finished (state = -1) and returns false, so
     * MoveNext() completes immediately and the post-ad reward flow in
     * BaseFlowMaster.ShowAnyAdPreferRewarded still runs.
     *
     * ldr  x1, [x0, #0x20]   ; x1 = this.<>4__this (BaseAdsMaster)
     * mov  w2, #1
     * strb w2, [x1, #0x90]   ; AdsMaster.RewardPending = true
     * strb wzr, [x1, #0x91]  ; AdsMaster.NoAdsAvailable = false
     * mov  w8, #-1
     * str  w8, [x0, #0x10]   ; IEnumerator state = -1
     * mov  w0, #0
     * ret                    ; MoveNext() => false
     */
    private const val REWARD_STUB =
        "011040f922008052224002393f44023908008012081000b900008052c0035fd6"

    /**
     * The ad gates of BaseAdsMaster.
     *
     * Init and LoadAds become a bare ret, so the ad SDK, consent and dynamic
     * settings are never initialized and no ad is ever loaded. The delayed
     * loader and the interstitial coroutine end immediately (the interstitial
     * state machine reports false and its caller continues unchanged). The
     * three reward coroutines install [REWARD_STUB] instead, so they still
     * hand over to the reward flow.
     */
    val ADS_SITES = listOf(
        Site("BaseAdsMaster.Init", 0x1973054,
            "fe0f1df8f65701a9f44f02a9", "c0035fd6"),
        Site("BaseAdsMaster.LoadAds", 0x1974B68,
            "fe0f1df8f65701a9f44f02a9", "c0035fd6"),
        Site("BaseAdsMaster.<DelayedLoadAds>d__33.MoveNext", 0x1976588,
            "e80f1dfcfe5701a9f44f02a9b40f01d0", "00008052c0035fd6"),
        Site("BaseAdsMaster.<ShowInterstitialAd>d__36.MoveNext", 0x1976958,
            "fe0f1df8f65701a9f44f02a9b40f01d0", "00008052c0035fd6"),
        Site("BaseAdsMaster.<ShowAnyAd>d__40.MoveNext", 0x19766A0,
            "fe57bea9f44f01a9b40f01d0f30300aa88ca5039c800003760fc00f0008044f979f1f99728008052",
            REWARD_STUB),
        Site("BaseAdsMaster.<ShowRewardedAd>d__37.MoveNext", 0x1976C60,
            "fe0f1df8f65701a9f44f02a9b30f01d0f40300aa68d250398801003740fc00f000ec42f908f0f997",
            REWARD_STUB),
        Site("BaseAdsMaster.<ShowRewardedInterstitial>d__38.MoveNext", 0x1976FE8,
            "fe0f1df8f65701a9f44f02a9b30f01d0f40300aa68d650398801003740fc00d000ec42f926eff997",
            REWARD_STUB),
    )

    /**
     * The rewarded video coin reward.
     *
     * GetRewardedVideoAdReward normally reads the reward from the settings
     * table (100 coins) based on the player's coins and level. Its prologue
     * becomes mov w0, #10000; ret, so both the UI display and the actual
     * credit use 10000.
     */
    val REWARD_SITES = listOf(
        Site("BaseGameSettings.GetRewardedVideoAdReward", 0x19B254C,
            "fe4fbfa9088046398801003413cc40f9", "00e28452c0035fd6"),
    )

    /**
     * Verify every site of [sites] against the stored library and then write
     * all replacements in one pass.
     */
    fun applyToIl2Cpp(sites: List<Site>) {
        if (LIB_IL2CPP !in listApkEntries("lib/")) {
            throw PatchException(
                "Rummikub: $LIB_IL2CPP was not found in the app. " +
                    "These patches expect the arm64-v8a build of the game.",
            )
        }

        val file: File = resourceFile(LIB_IL2CPP)
        val bytes = file.readBytes()

        for (site in sites) {
            verifySite(bytes, site)
        }
        for (site in sites) {
            site.replace.indices.forEach { bytes[site.offset + it] = site.replace[it] }
        }

        file.writeBytes(bytes)
    }

    private fun verifySite(bytes: ByteArray, site: Site) {
        val end = site.offset + site.verify.size
        if (site.offset < 0 || end > bytes.size) {
            throw PatchException(
                "Rummikub native patch: site ${site.name} at offset " +
                    site.offset.toHexString() + " is outside the library.",
            )
        }
        for (i in site.verify.indices) {
            if (bytes[site.offset + i] != site.verify[i]) {
                throw PatchException(
                    "Rummikub native patch: unexpected bytes for ${site.name} at offset " +
                        site.offset.toHexString() + ": expected " + site.verify.hex() +
                        " but found " + bytes.sliceArray(site.offset until end).hex() +
                        ". These patches support Rummikub 4.14.18 (versionCode 20261202).",
                )
            }
        }
    }
}

private fun String.hexBytes(): ByteArray = chunked(2).map { it.toInt(16).toByte() }.toByteArray()

private fun ByteArray.hex(): String = joinToString("") { "%02x".format(it) }

private fun Int.toHexString(): String = "0x" + toString(16)