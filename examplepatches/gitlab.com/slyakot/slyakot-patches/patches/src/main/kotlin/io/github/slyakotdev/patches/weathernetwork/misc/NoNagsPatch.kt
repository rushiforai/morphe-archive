package io.github.slyakotdev.patches.weathernetwork.misc

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.weathernetwork.shared.Constants.COMPATIBILITY_WEATHERNETWORK
import io.github.slyakotdev.patches.weathernetwork.shared.editHermesBundle8
import io.github.slyakotdev.patches.weathernetwork.shared.isWeatherNetwork8
import io.github.slyakotdev.patches.weathernetwork.shared.methodIn
import io.github.slyakotdev.patches.weathernetwork.shared.readIntLe
import io.github.slyakotdev.patches.weathernetwork.shared.returnBoolean
import io.github.slyakotdev.patches.weathernetwork.shared.returnVoid
import io.github.slyakotdev.patches.weathernetwork.shared.writeIntLe

private data class HermesPatch(
    val functionId: Int,
    val offset: Int,
    val size: Int,
    val prefix: String,
    val replacement: ByteArray,
)

private val HERMES_PATCHES_8 = listOf(
    // isRatePromptEligible -> false
    HermesPatch(42625, 12683232, 90, "6c000137", byteArrayOf(0x79, 0x00, 0x5c, 0x00)),
    // RateTheAppPrompt -> null
    HermesPatch(47004, 13682650, 603, "32006c01", byteArrayOf(0x77, 0x00, 0x5c, 0x00)),
    // useWhatsNewTrigger -> undefined (no-op hook)
    HermesPatch(49420, 14293821, 169, "32046c02", byteArrayOf(0x76, 0x00, 0x5c, 0x00)),
    // findSurveyBlocker -> true (blocked). useSurveyTrigger calls it directly, not isSurveyEligible.
    HermesPatch(49473, 14298003, 146, "6c020136", byteArrayOf(0x78, 0x00, 0x5c, 0x00)),
    // isFavouritesPrimerEligible -> false
    HermesPatch(43366, 12831136, 101, "6c010137", byteArrayOf(0x79, 0x00, 0x5c, 0x00)),
)

@Suppress("unused")
val noNagsPatch = patch(
    name = "No nags",
    description = "Never shows The Weather Network's in-app review/rate prompt, survey prompt, favourites primer, " +
        "What's New sheet or Google Play update snackbar. In 8.0 the Rate the App, What's New, survey and " +
        "favourites-primer hooks are patched directly in the Hermes bundle; marketing in-app messages are " +
        "additionally disabled by \"Disable telemetry & tracking\".",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERNETWORK)

    dependsOn(pairIpStripPatch)

    execute {
        if (isWeatherNetwork8()) {
            patchHermesNoNags8()
        } else {
            patchNoNags7()
        }
    }
}

private fun patchNoNags7() {
    // In-app review flow.
    methodIn("Llq/c;", "j", listOf("Z", "Z"), "Z").returnBoolean(false)
    methodIn("Llq/c;", "e", listOf("Landroid/app/Activity;", "Ln90/a;"), "V").returnVoid()

    // Review primer/feedback dialog.
    methodIn("Lmq/h;", "h", listOf("Landroid/app/Activity;"), "V").returnVoid()
    methodIn("Lmq/h;", "v", listOf("Landroid/app/Activity;"), "Z").returnBoolean(false)

    // What's New sheet.
    methodIn("Lvn/a;", "a", emptyList(), "V").returnVoid()
    methodIn("Lvn/a;", "d", emptyList(), "Z").returnBoolean(false)

    // Google Play Services update snackbar.
    methodIn(
        "Lcom/pelmorex/android/features/home/view/HubActivityScreen;",
        "D3",
        listOf("I"),
        "V",
    ).returnVoid()
}

private fun patchHermesNoNags8() = editHermesBundle8 { bytes ->
    for (patch in HERMES_PATCHES_8) {
        val prefix = bytes.copyOfRange(patch.offset, patch.offset + patch.prefix.length / 2)
            .joinToString("") { "%02x".format(it) }
        check(prefix == patch.prefix) {
            "Unexpected bytecode at Hermes function ${patch.functionId}: $prefix"
        }
        val headerWordOffset = 128 + patch.functionId * 16 + 4
        val word = readIntLe(bytes, headerWordOffset)
        check((word and 0x7fff) == patch.size) {
            "Unexpected Hermes function ${patch.functionId} size: ${word and 0x7fff}"
        }
        for (i in patch.replacement.indices) {
            bytes[patch.offset + i] = patch.replacement[i]
        }
        writeIntLe(
            bytes,
            headerWordOffset,
            (word and 0xffff8000.toInt()) or patch.replacement.size,
        )
    }
}
