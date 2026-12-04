package me.toidicakhia.patches.locket.extra

import app.morphe.patcher.patch.PatchException
import java.security.MessageDigest
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.readUInt32
import me.toidicakhia.patches.util.writeUInt16
import me.toidicakhia.patches.util.writeUInt32

/**
 * Bytecode of the extra settings row. It is a copy of the beta-features Cell
 * block that runs right after it, with two changes:
 *
 * - the title is the raw string id [EXTRA_ROW_TITLE_STRING_ID], which the entry
 *   patch replaces with "Locket Extra";
 * - the press handler is built inline as `Linking.openURL.bind(Linking, url)`,
 *   with the URL stored in the raw string id [EXTRA_ROW_URL_STRING_ID];
 * - the icon uses the existing `ic_settings` vector instead of `ic_gift`.
 *
 * The block ends by replacing the Support section's beta-row child with
 * `[betaRow, extraRow]`. React flattens the nested array, so both rows render
 * and the original beta row keeps its own label and URL.
 */
private val EXTRA_ROW_BLOCK = (
    "2e3e0135363d3e49a82e3b012f373c3b692e75033b733f45293f3b3fb736403e49a82e" +
        "3e0114363f3e5b13033e7441332401003f3e41d62e4101373741417e94973f3e41e754" +
        "3e40163f3e3f3b3e932e3e0104373f3e19e77637403f2b757a7341b539373e40554a00" +
        "54303e403f413f3b30c054043d163c3b073b0200443b3200443b04014a03053b08323b"
    ).hexToByteArray()

/** `AccountManagementSheet` in the untouched Locket 1.247.3 bundle. */
private const val ACCOUNT_MANAGEMENT_OFFSET = 8_592_319
private const val ACCOUNT_MANAGEMENT_SIZE = 14_835

/**
 * SHA-256 of the original 14,835-byte function. The row block only makes sense
 * on top of this exact body; fail loudly instead of producing a broken bundle.
 */
private const val ACCOUNT_MANAGEMENT_SHA256 =
    "25fde4c9ffb884285ea93e6f456c358a95369b13e8227525c8ce2ad98c34e620"

/** String-id operand offsets inside [EXTRA_ROW_BLOCK]. */
private const val EXTRA_ROW_TITLE_ID_OFFSET = 23
private const val EXTRA_ROW_URL_ID_OFFSET = 97

/** Offset of `LoadConstUInt8 r12, 163`, immediately after the beta row. */
private const val EXTRA_ROW_INSERT_OFFSET = 8_257

/** `JmpLong` at 8118 that skips the beta row when its memo cache is reused. */
private const val EXTRA_ROW_JUMP_OFFSET = 8_119
private const val EXTRA_ROW_JUMP_ORIGINAL = 139

/**
 * String table id of an unused icon name repurposed as the raw title. It has
 * its own storage range, is exactly as long as the title, and has no bytecode
 * references, so rewriting it cannot damage a neighbouring string (Hermes
 * packs strings with shared bytes).
 */
internal const val EXTRA_ROW_TITLE_STRING_ID = 63498
internal const val EXTRA_ROW_TITLE_SOURCE = "logo-trapeze"
internal const val EXTRA_ROW_TITLE = "Locket Extra"

/**
 * String table id of another unused icon name repurposed as the row's deep
 * link. It also owns its storage range, is exactly 28 characters, and its id
 * fits the two-byte operand in the precompiled row block.
 */
internal const val EXTRA_ROW_URL_STRING_ID = 58806
internal const val EXTRA_ROW_URL_SOURCE = "credit-card-wireless-outline"
internal const val EXTRA_ROW_URL = "com.locket.locket://x/extras"

/**
 * Appends a second copy of `AccountManagementSheet` with the extra row and
 * points its function header at the copy.
 *
 * <p>The Gold badge patch already established that Locket executes functions
 * stored after [HERMES_BUNDLE_PATH]'s debug section, so the new body is written
 * over the current footer and a fresh footer is added at the end. Nothing else
 * in the file moves, and the original function body stays in place as dead
 * code.
 */
internal fun ByteArray.withLocketExtraRow(): ByteArray {
    requireHermesFooter()

    val headerOffset = findHermesFunctionHeaderOffset(
        ACCOUNT_MANAGEMENT_OFFSET,
        ACCOUNT_MANAGEMENT_SIZE
    )
    val original = copyOfRange(
        ACCOUNT_MANAGEMENT_OFFSET,
        ACCOUNT_MANAGEMENT_OFFSET + ACCOUNT_MANAGEMENT_SIZE
    )
    val actualSha256 = MessageDigest.getInstance("SHA-256")
        .digest(original)
        .joinToString("") { "%02x".format(it) }
    if (actualSha256 != ACCOUNT_MANAGEMENT_SHA256) {
        throw PatchException(
            "AccountManagementSheet does not match Locket 1.247.3 " +
                "(sha256=$actualSha256)."
        )
    }

    val jump = original.readUInt32(EXTRA_ROW_JUMP_OFFSET)
    if (jump != EXTRA_ROW_JUMP_ORIGINAL) {
        throw PatchException(
            "Unexpected beta-row jump in AccountManagementSheet ($jump)."
        )
    }

    val rowBlock = EXTRA_ROW_BLOCK.copyOf()
    rowBlock.writeUInt16(EXTRA_ROW_TITLE_ID_OFFSET, EXTRA_ROW_TITLE_STRING_ID)
    rowBlock.writeUInt16(EXTRA_ROW_URL_ID_OFFSET, EXTRA_ROW_URL_STRING_ID)

    val newFunction = ByteArray(original.size + rowBlock.size)
    original.copyInto(newFunction, 0, 0, EXTRA_ROW_INSERT_OFFSET)
    rowBlock.copyInto(newFunction, EXTRA_ROW_INSERT_OFFSET)
    original.copyInto(
        newFunction,
        EXTRA_ROW_INSERT_OFFSET + rowBlock.size,
        EXTRA_ROW_INSERT_OFFSET,
        original.size
    )
    // The skip branch now has to jump over the inserted row as well.
    newFunction.writeUInt32(EXTRA_ROW_JUMP_OFFSET, jump + rowBlock.size)

    val footerOffset = size - HERMES_SHA1_SIZE
    val patched = copyOf(size + newFunction.size)
    newFunction.copyInto(patched, footerOffset)

    val word0 = patched.readUInt32(headerOffset)
    val word1 = patched.readUInt32(headerOffset + 4)
    if ((word0 and 0x01FFFFFF) != ACCOUNT_MANAGEMENT_OFFSET ||
        (word1 and 0x7FFF) != ACCOUNT_MANAGEMENT_SIZE
    ) {
        throw PatchException("Unexpected AccountManagementSheet function header.")
    }
    patched.writeUInt32(
        headerOffset,
        (word0 and 0x01FFFFFF.inv()) or footerOffset
    )
    patched.writeUInt32(
        headerOffset + 4,
        (word1 and 0x7FFF.inv()) or newFunction.size
    )
    patched.writeUInt32(32, patched.size)
    patched.rehashHermes()

    return patched
}

/** Fails when the bundle was not rehashed by an earlier patch. */
private fun ByteArray.requireHermesFooter() {
    if (size <= HERMES_SHA1_SIZE) {
        throw PatchException("Invalid Hermes bundle size in $HERMES_BUNDLE_PATH.")
    }
    val footerOffset = size - HERMES_SHA1_SIZE
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(this, 0, footerOffset)
    if (!copyOfRange(footerOffset, size).contentEquals(digest.digest())) {
        throw PatchException("The Hermes footer in $HERMES_BUNDLE_PATH is invalid.")
    }
}
