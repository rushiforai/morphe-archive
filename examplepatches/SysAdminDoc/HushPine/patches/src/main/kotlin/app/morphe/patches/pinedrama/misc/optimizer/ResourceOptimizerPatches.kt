/*
 * Adapted from kveld9/kveld-morphe-patches at
 * fcb1768620b8f98a6dd31e801074589ce9a63356 (GPL-3.0), released as v1.23.1. That commit was on GitHub, which no
 * longer has the repository. The project moved to Codeberg, where the tag is
 * https://codeberg.org/kveld9/kveld-morphe-patches/src/tag/v1.23.1
 */
package app.morphe.patches.pinedrama.misc.optimizer

import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.misc.diagnostics.BUILD_DETAILS_ASSET
import app.morphe.patches.pinedrama.misc.diagnostics.BuildChoice
import app.morphe.patches.pinedrama.misc.diagnostics.BuildDetails
import app.morphe.patches.pinedrama.misc.diagnostics.buildChoicePatch
import app.morphe.patches.pinedrama.misc.diagnostics.buildDetailsPatch
import java.util.Locale

@Suppress("unused")
val p2pRelayBlockerPatch = patch(
    name = "Block P2P video relay",
    description = "Removes the files PineDrama uses to pass videos on to other viewers through " +
        "your phone's internet connection. The app gets about 3.5 MB smaller. It's built in while " +
        "patching, so only patching again without it brings them back.",
    default = false,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.pineDrama())
    dependsOn(buildChoicePatch(BuildChoice.P2P))

    execute {
        val nativeFiles = listOf(
            "lib/arm64-v8a/libavmdlp2pv2.so",
            "lib/arm64-v8a/libp2plivevdp.so",
            "lib/armeabi-v7a/libavmdlp2pv2.so",
            "lib/armeabi-v7a/libp2plivevdp.so",
        )
        val result = stripVerifiedResources(
            resourceFile("."),
            "P2P Relay Blocker",
            emptyList(),
            nativeFiles,
            p2pRelayProfiles,
            resolveStandaloneFile = { path -> resourceFile(path) },
            versionName = packageMetadata.versionName,
        )
        BuildDetails.stripped(resourceFile(BUILD_DETAILS_ASSET), BuildChoice.P2P, result)
        result.report("P2P Relay Blocker")
    }
}

@Suppress("unused")
val languagePackPurgerPatch = patch(
    name = "Remove unused language packs",
    description = "Removes the app languages you don't list in this patch's options, saving " +
        "up to about 26 MB of storage. English is always kept. With no list it keeps them all. " +
        "Only patching again brings removed ones back.",
    default = false,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.pineDrama())
    dependsOn(buildChoicePatch(BuildChoice.LANGUAGES))
    val targetLocales by stringOption(
        key = "locales",
        title = "Languages to keep",
        description = "The languages to keep, as short codes separated by commas, like en, es, " +
            "pt, fr or de. Type all to keep every language. English is always kept.",
        // Keep native translations unless the user chooses which languages to remove (#67).
        default = "all",
        required = false,
    )

    execute {
        decode("assets/strings#lang_*")
        val result = stripVerifiedLanguagePacks(resourceFile("."), targetLocales, languageInventories)
        if (result.retainedLocales == null) {
            // Build details keep "unverified": nothing here was checked against a reviewed APK.
            println("[Language Pack Purger] Kept every language pack. This APK's set isn't a reviewed one, so none could be removed.")
        } else {
            BuildDetails.languages(resourceFile(BUILD_DETAILS_ASSET), result)
            if (result.missingLocales.isNotEmpty()) {
                println(
                    "[Language Pack Purger] This PineDrama has no pack for " +
                        "${result.missingLocales.sorted().joinToString()}, so there was nothing to keep for it.",
                )
            }
            if (result.files == 0) {
                println("[Language Pack Purger] Kept every reviewed language pack.")
            } else {
                result.report("Language Pack Purger")
            }
        }
    }
}

@Suppress("unused")
val voiceToolsDebloatPatch = patch(
    name = "Remove voice tools",
    description = "Removes PineDrama's speech recognition files, saving about 1.5 MB of storage. " +
        "The catch: any in-app page that turns your voice into text stops doing it. " +
        "Only patching again without it brings them back.",
    default = false,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.pineDrama())
    // The guard keeps PineDrama's speech engine from loading the emptied libraries the first time
    // anything asks for it.
    dependsOn(buildDetailsPatch, speechEngineGuardPatch)

    execute {
        // The two libraries need only each other, and nothing else in the APK names them in its
        // DT_NEEDED list. PineDrama 48.3.4 ships neither of TikTok's other two (speechepg, speechspg).
        val nativeFiles = listOf(
            "lib/arm64-v8a/libspeechengine.so",
            "lib/arm64-v8a/libspeechsdk.so",
            "lib/armeabi-v7a/libspeechengine.so",
            "lib/armeabi-v7a/libspeechsdk.so",
        )
        val result = stripVerifiedResources(
            resourceFile("."),
            "Voice Tools De-bloat",
            emptyList(),
            nativeFiles,
            voiceToolsProfiles,
            resolveStandaloneFile = { path -> resourceFile(path) },
            versionName = packageMetadata.versionName,
        )
        result.report("Voice Tools De-bloat")
        BuildDetails.applied(resourceFile(BUILD_DETAILS_ASSET), "voiceToolsDebloat")
    }
}

private fun StripSummary.report(patchName: String) {
    if (files == 0) {
        println("[$patchName] This build ships none of the reviewed files, so there was nothing to empty.")
    } else if (alreadyStripped) {
        println("[$patchName] The reviewed target set was already empty.")
    } else {
        val mebibytes = String.format(Locale.US, "%.2f", bytes.toDouble() / (1024.0 * 1024.0))
        println("[$patchName] Emptied $files reviewed files ($mebibytes MiB unpacked).")
    }
}

internal val p2pRelayProfiles = listOf(
    // PineDrama 48.3.4 (APKMirror's bundle, read on 2026-12-23) ships no relay library in its base
    // or any ABI split, as 47.5.3 to 48.3.3 didn't, so the strip has nothing to empty. Only on 48.3.4:
    // another build without these files has renamed or moved them, and the strip must refuse it.
    ResourceProfile("PineDrama 48.3.4", emptyList(), onlyVersion = "48.3.4"),
)

internal val voiceToolsProfiles = listOf(
    // PineDrama 48.3.4 (APKMirror's bundle, read on 2026-12-23): both libraries come from the ABI
    // splits, byte for byte the ones TikTok 48.2.3 ships. No version pin, since the digests
    // already hold the strip to these exact files.
    ResourceProfile(
        "PineDrama 48.3.4",
        listOf(
            ResourceFileContract("lib/arm64-v8a/libspeechengine.so", "66cdc8ec913a42e2e1c63531daff727a8bb09daf2a26f73dc6c1fd78c4c97a5e"),
            ResourceFileContract("lib/arm64-v8a/libspeechsdk.so", "6077aa66c8ae0f05f7dd9cdd231c7b5b37173a8820033aa488483ab74c4a8839"),
            ResourceFileContract("lib/armeabi-v7a/libspeechengine.so", "99c8941df82c357fd7560aa3ef26013b6186b1d708a56387dd59820d4404cc85"),
            ResourceFileContract("lib/armeabi-v7a/libspeechsdk.so", "6bc593dd38bfc985202edefa1b161a071378ca6da754a3058f1e6056b2e2a248"),
        ),
    ),
)

internal val languageInventories = listOf(
    // The split bundle: 25 language splits and 102 files.
    LanguageInventoryContract(
        directories = setOf(
            "ar", "de", "en", "es", "et", "fi", "fr", "hi", "hu", "id", "in", "it", "ja", "ko", "ms", "nl",
            "pl", "pt", "ru", "sv", "th", "tr", "uk", "vi", "zh",
        ),
        pathManifestSha256 = "33aad0753feebf540e226b415eecfc59323d40f7b52dfc70a06bd278e7acc9a6",
        contentManifestSha256 = setOf(
            // 48.2.3 (read 2026-12-12): the same 25 directories and 102 paths as 48.0.4 and 48.1.5,
            // with new string content.
            "172292cb8169302b2a2aa51917c8c6c6d773105d81cca1b8c2177dee0e53f666",
            // 48.3.3 (read 2026-12-19): the same 25 directories and 102 paths, with new string content.
            // 48.3.4 (read 2026-12-23) ships the same files byte for byte.
            "7a6fe9d4bee44dc19b9cd052a7252ab6f8da181bd4217b3fc95d1aa47be0e652",
        ),
    ),
)
