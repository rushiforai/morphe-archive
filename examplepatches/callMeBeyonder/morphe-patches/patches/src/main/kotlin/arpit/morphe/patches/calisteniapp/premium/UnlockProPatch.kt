package arpit.morphe.patches.calisteniapp.premium

import app.morphe.patcher.patch.rawResourcePatch
import arpit.morphe.patches.calisteniapp.shared.Constants.COMPATIBILITY_CALISTENIAPP

/**
 * Only arm64-v8a is verified. The armeabi-v7a snapshot of 26.11.1 has a different
 * pool layout and is deliberately rejected.
 */
private const val SUPPORTED_ABI = "arm64-v8a"

/** Library entry suffix inside the APK. */
private const val LIBAPP_SUFFIX = "/libapp.so"

/**
 * First instruction of the Pro gate:
 * `add x1, x27, #0xb, lsl #12` (pool address = x27 + 0xb000) is rewritten to
 * `add x1, x27, #0x12, lsl #12` (x27 + 0x12000).
 */
private const val FIRST_OFFSET = 0x987f30
private val FIRST_STOCK = byteArrayOf(0x61, 0x2f, 0x40, 0x91.toByte())
private val FIRST_PATCHED = byteArrayOf(0x61, 0x4b, 0x40, 0x91.toByte())

/**
 * Second instruction:
 * `ldr x1, [x1, #0xec8]` (load the "locked" pool object) is rewritten to
 * `ldr x1, [x1, #0xbe8]` (load the "unlocked" one).
 */
private const val SECOND_OFFSET = 0x987f34
private val SECOND_STOCK = byteArrayOf(0x21, 0x64, 0x47, 0xf9.toByte())
private val SECOND_PATCHED = byteArrayOf(0x21, 0xf4.toByte(), 0x45, 0xf9.toByte())

/**
 * Unlocks Calisteniapp Pro.
 *
 * Calisteniapp is a Flutter app and its Pro status is a client-side constant in
 * the Dart AOT snapshot (`libapp.so`): neither RevenueCat nor the server decides
 * it, so the DEX is irrelevant and this patch edits the snapshot directly.
 *
 * The Pro gate builds a 5-field record. Each field is written as
 * `stur w?,[x0,#7/#0xb/#0xf/#0x13/#0x17]`, where the stored value comes from a
 * pool object resolved by an `add x?,x27,#imm` + `ldr x?,[x?,#imm]` pair right
 * before each store. The boolean at `#0x17` is what the app reads as Pro. This
 * patch redirects that pair from the "locked" pool object to the "unlocked" one
 * (the same object the app uses when the Pro entitlement is present), so the
 * record is built with the Pro boolean set. Two words change:
 *
 * - `0x987f30`: `add x1, x27, #0xb, lsl #12` -> `#0x12, lsl #12`
 * - `0x987f34`: `ldr x1, [x1, #0xec8]` -> `[x1, #0xbe8]`
 *
 * The stock words are verified before writing. A different build fails the
 * patch instead of shipping a corrupt snapshot.
 *
 * Re-deriving for a new version: scan the snapshot for the five consecutive
 * `stur w?,[x0,#7/#0xb/#0xf/#0x13/#0x17]` stores, each preceded by its
 * `add x?,x27` + `ldr x?` pair. The Pro gate is the block whose `#0x17` store is
 * followed directly by `mov x15,x29; ldp x29,x30,[x15],#0x10; ret`. From that
 * pair, pick the pool offset of the record field that differs between a free
 * and a Pro account (the "unlocked" object is the one loaded when Pro is
 * active), and update the offsets and stock words above.
 */
@Suppress("unused")
val unlockProPatch = rawResourcePatch(
    name = "Unlock Calisteniapp Pro",
    description = "Unlocks Calisteniapp Pro by redirecting the Pro flag of the Dart AOT " +
        "snapshot (libapp.so) from the locked pool object to the unlocked one. " +
        "arm64-v8a only; the stock snapshot words are verified before patching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CALISTENIAPP)

    execute {
        val libraries = listApkEntries("lib/")
            .filter { it.contains(SUPPORTED_ABI) && it.endsWith(LIBAPP_SUFFIX) }
        check(libraries.isNotEmpty()) {
            "No $SUPPORTED_ABI$LIBAPP_SUFFIX entry in this APK. The armeabi-v7a snapshot " +
                "(26.11.1) is not supported by this patch."
        }

        for (entry in libraries) {
            val file = get(entry)
            val bytes = file.readBytes()

            fun patchWord(offset: Int, stock: ByteArray, patched: ByteArray) {
                check(offset + stock.size <= bytes.size) {
                    "$entry is too small for the patched offset 0x${offset.toString(16)}."
                }
                val current = bytes.copyOfRange(offset, offset + stock.size)
                check(current.contentEquals(stock)) {
                    "unsupported libapp.so for this build: expected " +
                        stock.toHex() + " at 0x${offset.toString(16)}, found " +
                        current.toHex() + " in $entry."
                }
                patched.copyInto(bytes, offset)
            }

            patchWord(FIRST_OFFSET, FIRST_STOCK, FIRST_PATCHED)
            patchWord(SECOND_OFFSET, SECOND_STOCK, SECOND_PATCHED)

            file.writeBytes(bytes)
        }
    }
}

private fun ByteArray.toHex(): String = joinToString(" ") { "%02x".format(it) }
