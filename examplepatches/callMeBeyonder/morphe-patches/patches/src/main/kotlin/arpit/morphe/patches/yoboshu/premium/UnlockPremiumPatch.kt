package arpit.morphe.patches.yoboshu.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.yoboshu.shared.Constants.COMPATIBILITY_YOBOSHU

/**
 * Only arm64-v8a is shipped by 5.7.4 and only its snapshot layout is verified.
 * Any other ABI snapshot fails the build-id guard below.
 */
private const val SUPPORTED_ABI = "arm64-v8a"

/** Library entry suffix inside the split container. */
private const val LIBAPP_SUFFIX = "/libapp.so"

/** Shorebird OTA config in the base APK. */
private const val SHOREBIRD_YAML_PATH = "assets/flutter_assets/shorebird.yaml"

/**
 * ELF `.note.gnu.build-id` starts at `0x1c8`; the 16-byte build-id descriptor
 * (`b8d0fd1bed36520e85c11f5695bfbfe2`) is at `0x1d8`.
 */
private const val BUILD_ID_OFFSET = 0x1d8
private val EXPECTED_BUILD_ID = hexBytes("b8d0fd1bed36520e85c11f5695bfbfe2")

/**
 * The four verified writers of the `PaymentStatus` field (`+0x2f` on the payment
 * notifier state) and the five words redirected from the stock pool slots
 * (`noSubscriptionOrder` `0x478` / `initial` `0xdf8`) to the `onGoingPlan` slot
 * (`0xc4c0`). All offsets are file offsets (`libapp.so` `.text` is mapped 1:1).
 */
private val WORD_REPLACEMENTS = listOf(
    // Site A — setter `0xb5ccc8` (called only by event handler `0xb5c76c`):
    // `mov x3,x1` -> `add x2,x27,#0xc,lsl #12`.
    WordReplacement(0xb5ccd4, hexBytes("e30301aa"), hexBytes("62334091")),
    // Site A — `mov x0,x2` -> `ldr x2,[x2,#0x4c0]`.
    WordReplacement(0xb5ccd8, hexBytes("e00302aa"), hexBytes("426042f9")),
    // Site B — bootstrap hydration no-payment fallback `0x17efd78`:
    // `ldr x0,[x0,#0x478]` (noSubscriptionOrder) -> `ldr x0,[x0,#0x4c0]` (onGoingPlan).
    WordReplacement(0x17efd78, hexBytes("003c42f9"), hexBytes("006042f9")),
    // Site C — PaymentNotifier state factory constructor `0xc1bd9c`:
    // `ldr x0,[x0,#0xdf8]` (initial) -> `ldr x0,[x0,#0x4c0]` (onGoingPlan).
    WordReplacement(0xc1bdc0, hexBytes("00fc46f9"), hexBytes("006042f9")),
    // Site D — deeplink state initializer `0x136e4b0`:
    // `ldr x3,[x3,#0xdf8]` (initial) -> `ldr x3,[x3,#0x4c0]` (onGoingPlan).
    WordReplacement(0x136e4bc, hexBytes("63fc46f9"), hexBytes("636042f9")),
)

/** Exact stock contents of `shorebird.yaml` (44 bytes, no trailing newline). */
private const val SHOREBIRD_APP_ID_LINE = "app_id: 2ffafae2-7604-41fb-87e2-1fb52757b1fc"

/** Engine key/value that stops Shorebird from checking for/downloading updates. */
private const val SHOREBIRD_AUTO_UPDATE_LINE = "auto_update: false"

/**
 * Unlocks Health Tick Premium.
 *
 * Health Tick is a Flutter app: the premium gate lives in the Dart AOT snapshot
 * (`lib/arm64-v8a/libapp.so`) and the DEX only holds the Flutter shell and SDKs.
 * The `PaymentStatus` enum has six canonical objects in snapshot cluster `ci=1116`;
 * the notifier state stores the status at heap offset `+0x2f`, and consumers take
 * the expired path when it equals `planExpired` (`pool[0xc4a0]`) or `trialExpired`
 * (`pool[0xc4e0]`). This patch forces all four verified writers of `+0x2f` to store
 * the `onGoingPlan` pool object (`pool[0xc4c0]`, object id 288257):
 *
 * - Site A, setter `0xb5ccc8` (payment event handler `0xb5c76c`,
 *   `payment_notifier.dart`): rewrites the two-word prologue so `x2` is loaded from
 *   `pool[0xc4c0]` before it is spilled to `[x29,#-0x10]` and later stored at `+0x2f`.
 *   `x3` is dead after `0xb5ccd4` and `x0` is overwritten by the log call before use.
 * - Site B, bootstrap hydration fallback `0x17efd78` (`0x17efb94`, log
 *   `📦 Hydrating payment state from backend bootstrap`): redirects the
 *   `noSubscriptionOrder` slot (`0x478`) load to `onGoingPlan` (`0x4c0`).
 * - Site C, state factory constructor `0xc1bd9c` at `0xc1bdc0`: redirects the
 *   `initial` slot (`0xdf8`) load to `onGoingPlan` (`0x4c0`).
 * - Site D, deeplink state initializer `0x136e4b0`
 *   (`[PAYMENTS REDIR] GOING TO APP NAV 2`) at `0x136e4bc`: redirects the
 *   `initial` slot (`0xdf8`) load to `onGoingPlan` (`0x4c0`).
 *
 * The ELF GNU build-id at `0x1d8` (`b8d0fd1bed36520e85c11f5695bfbfe2`) and all five
 * stock words are verified before a single byte is rewritten, so a different build
 * or ABI fails the patch instead of corrupting the snapshot.
 *
 * Shorebird code push is enabled (`shorebird.yaml`, app_id
 * `2ffafae2-7604-41fb-87e2-1fb52757b1fc`), so a downloaded OTA patch could replace
 * the patched snapshot. The same patch therefore adds `auto_update: false` to
 * `assets/flutter_assets/shorebird.yaml` (engine log string: `Shorebird auto_update
 * disabled, not checking for updates.`). The stock file is checked byte-for-byte
 * (allowing a trailing newline), the edit is idempotent, and the original line
 * ending/trailing newline is preserved.
 *
 * Re-deriving for a new version: locate the six `PaymentStatus` enum objects and the
 * pool slots that reference them, find the `stur w?,[x?,#0x2f]` status writes
 * preceded by an `add x?,x27,#page` + `ldr x?,[x?,#slot]` pair (or the setter stack
 * spill), and redirect those slots from `noSubscriptionOrder`/`initial` to
 * `onGoingPlan`. Runtime full-unlock behaviour and server-side enforcement are
 * unverified; gates that also inspect `PaymentDetailModel` fields (`+0x33`
 * `programDays`, `+0x27` flags) may still take the locked path.
 */
@Suppress("unused")
val unlockPremiumPatch = rawResourcePatch(
    name = "Unlock Health Tick Premium",
    description = "Unlocks Health Tick Premium by forcing the Dart AOT payment status " +
        "(libapp.so) to onGoingPlan at every verified status write site. Also disables " +
        "Shorebird OTA auto-updates in shorebird.yaml so an update cannot replace the " +
        "patched snapshot. arm64-v8a only; build-id and stock words are verified before " +
        "patching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOBOSHU)

    execute {
        val libraries = listApkEntries("lib/")
            .filter { it.contains(SUPPORTED_ABI) && it.endsWith(LIBAPP_SUFFIX) }
        if (libraries.isEmpty()) {
            throw PatchException(
                "No $SUPPORTED_ABI$LIBAPP_SUFFIX entry in this APK. Health Tick 5.7.4 " +
                    "ships arm64-v8a only; no supported snapshot was found."
            )
        }

        // Verify and prepare every edit before writing so a stock mismatch cannot
        // leave one file patched and another untouched.
        val patchedLibraries = libraries.map { entry ->
            val file = get(entry)
            val bytes = file.readBytes()
            patchLibapp(entry, bytes)
            file to bytes
        }

        val shorebirdFile = get(SHOREBIRD_YAML_PATH)
        if (!shorebirdFile.exists()) {
            throw PatchException(
                "No $SHOREBIRD_YAML_PATH entry in this APK. The Shorebird config is " +
                    "required to disable OTA updates alongside the native patch."
            )
        }
        val shorebirdText = shorebirdFile.readText(Charsets.UTF_8)
        val patchedShorebird = patchShorebirdYaml(shorebirdText)

        for ((file, bytes) in patchedLibraries) {
            file.writeBytes(bytes)
        }
        if (patchedShorebird != shorebirdText) {
            shorebirdFile.writeBytes(patchedShorebird.toByteArray(Charsets.UTF_8))
        }
    }
}

/**
 * One verified 4-byte word replacement inside `libapp.so`.
 */
private class WordReplacement(
    val offset: Int,
    val stock: ByteArray,
    val patched: ByteArray,
)

/**
 * Verifies the snapshot identity and every stock word, then applies all
 * replacements to [bytes] in place.
 */
private fun patchLibapp(entry: String, bytes: ByteArray) {
    if (BUILD_ID_OFFSET + EXPECTED_BUILD_ID.size > bytes.size) {
        throw PatchException(
            "$entry is too small (${bytes.size} bytes) for the ELF build-id at " +
                "0x${BUILD_ID_OFFSET.toString(16)}."
        )
    }
    val buildId = bytes.copyOfRange(
        BUILD_ID_OFFSET,
        BUILD_ID_OFFSET + EXPECTED_BUILD_ID.size,
    )
    if (!buildId.contentEquals(EXPECTED_BUILD_ID)) {
        throw PatchException(
            "Unsupported libapp.so in $entry: expected ELF build-id " +
                "${EXPECTED_BUILD_ID.toHex()} at 0x${BUILD_ID_OFFSET.toString(16)}, " +
                "found ${buildId.toHex()}."
        )
    }

    // Verify all stock words before applying any replacement.
    for (replacement in WORD_REPLACEMENTS) {
        if (replacement.offset + replacement.stock.size > bytes.size) {
            throw PatchException(
                "$entry is too small for the patched offset " +
                    "0x${replacement.offset.toString(16)}."
            )
        }
        val current = bytes.copyOfRange(
            replacement.offset,
            replacement.offset + replacement.stock.size,
        )
        if (!current.contentEquals(replacement.stock)) {
            throw PatchException(
                "Unsupported libapp.so in $entry: expected " +
                    "${replacement.stock.toHex()} at 0x${replacement.offset.toString(16)}, " +
                    "found ${current.toHex()}."
            )
        }
    }

    for (replacement in WORD_REPLACEMENTS) {
        replacement.patched.copyInto(bytes, replacement.offset)
    }
}

/**
 * Adds `auto_update: false` to the stock Shorebird config.
 *
 * The stock file is exactly [SHOREBIRD_APP_ID_LINE] (44 bytes, no trailing newline).
 * Any other content fails closed; an already-patched file is accepted unchanged so
 * the edit is idempotent, and the original LF/CRLF line ending and trailing newline
 * position are preserved.
 */
private fun patchShorebirdYaml(text: String): String {
    val lineEnding = if (text.contains("\r\n")) "\r\n" else "\n"
    val hadTrailingNewline = text.endsWith("\n")
    val normalized = text.replace("\r\n", "\n").trimEnd('\n')

    val stock = SHOREBIRD_APP_ID_LINE
    val patched = "$SHOREBIRD_APP_ID_LINE\n$SHOREBIRD_AUTO_UPDATE_LINE"
    val body = when (normalized) {
        stock -> patched
        patched -> patched
        else -> throw PatchException(
            "Unsupported $SHOREBIRD_YAML_PATH content: expected \"$stock\" " +
                "(optionally with a trailing newline), found \"$normalized\"."
        )
    }

    val withLineEndings = body.replace("\n", lineEnding)
    return if (hadTrailingNewline) withLineEndings + lineEnding else withLineEndings
}

private fun hexBytes(hex: String): ByteArray {
    require(hex.length % 2 == 0) { "Odd-length hex string: $hex" }
    return ByteArray(hex.length / 2) { index ->
        hex.substring(index * 2, index * 2 + 2).toInt(16).toByte()
    }
}

private fun ByteArray.toHex(): String = joinToString(" ") { "%02x".format(it) }
