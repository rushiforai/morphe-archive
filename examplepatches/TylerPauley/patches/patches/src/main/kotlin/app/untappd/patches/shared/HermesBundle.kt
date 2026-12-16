package app.untappd.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile

/**
 * Byte-level edits of the Hermes bytecode bundle shipped in assets/index.android.bundle
 * for Untappd 5.0.3 (Hermes bytecode v96).
 *
 * Every edit is guarded by a unique byte anchor, so a different bundle fails loudly
 * instead of being silently mis-patched.
 */
internal object HermesBundle {
    private const val USE_CURRENT_USER_PATTERN =
        "5495150901083701041088ed0f08010637010411d0e60f0b"
    private const val USE_CURRENT_USER_PATCH_OFFSET = 12
    private const val STRICT_EQ = 0x0F
    private const val STRICT_NEQ = 0x11

    private const val DEV_SETTINGS_GATE_PATTERN =
        "04080237040205fbb09006040804007a0249000302be1800"
    private const val DEV_SETTINGS_GATE_PATCH_OFFSET = 12
    private const val MOV = 0x08
    private const val LOAD_CONST_UINT8 = 0x6E

    private const val HOT_UPDATER_URL = "https://hot-updater-v1.untappd.workers.dev"
    private const val HOT_UPDATER_URL_DISABLED = "https://hot-updater-v0.untappd.workers.dev"

    /**
     * In `useCurrentUser`, flip `user.is_supporter === 1` to `!== 1` for the derived
     * `isSupporter` flag. Normal accounts (is_supporter = 0) become Insiders in the
     * client-side UI; server-validated checks are untouched.
     */
    fun unlockInsiderUi(bytes: ByteArray) {
        patchByte(
            bytes = bytes,
            anchor = USE_CURRENT_USER_PATTERN,
            relativeOffset = USE_CURRENT_USER_PATCH_OFFSET,
            expected = STRICT_EQ,
            replacement = STRICT_NEQ,
            label = "useCurrentUser is_supporter comparison",
        )
    }

    /**
     * In `DevSettingsGate`, replace `r4 = isSuperAdmin` with `r4 = true`, so the gate is
     * always open even when IS_BETA is false and the user is not an admin.
     */
    fun alwaysShowDevSettings(bytes: ByteArray) {
        val anchor = hex(DEV_SETTINGS_GATE_PATTERN)
        val offset = uniqueIndex(bytes, anchor, "DevSettingsGate")
        val patchOffset = offset + DEV_SETTINGS_GATE_PATCH_OFFSET
        if (bytes[patchOffset] != MOV.toByte()) {
            throw PatchException("DevSettingsGate anchor changed: mov opcode not found")
        }
        bytes[patchOffset] = LOAD_CONST_UINT8.toByte()
        bytes[patchOffset + 1] = 0x04 // r4
        bytes[patchOffset + 2] = 0x01 // true
    }

    /**
     * Both JS bytecode patches need the built-in bundle to stay in place. Point the
     * hot-updater base URL at a non-existent worker so OTA updates never replace it.
     */
    fun disableOtaUpdates(bytes: ByteArray) {
        val text = bytes.toString(Charsets.ISO_8859_1)
        when {
            text.contains(HOT_UPDATER_URL_DISABLED) -> return
            text.contains(HOT_UPDATER_URL) -> {
                val offset = text.indexOf(HOT_UPDATER_URL)
                if (text.indexOf(HOT_UPDATER_URL, offset + 1) >= 0) {
                    throw PatchException("hot-updater URL is not unique")
                }
                val replacement = HOT_UPDATER_URL_DISABLED.toByteArray(Charsets.US_ASCII)
                replacement.copyInto(bytes, offset)
            }
            else -> throw PatchException("hot-updater URL was not found in the bundle")
        }
    }

    fun editBundle(transform: (ByteArray) -> Unit) {
        val file = resourceFile(Constants.BUNDLE_ENTRY)
        val bytes = file.readBytes()
        if (bytes.size != Constants.BUNDLE_SIZE) {
            throw PatchException(
                "Unexpected ${Constants.BUNDLE_ENTRY} size ${bytes.size}; expected ${Constants.BUNDLE_SIZE}",
            )
        }
        transform(bytes)
        refreshSha1Trailer(bytes)
        file.writeBytes(bytes)
        println("Untappd patches: updated ${Constants.BUNDLE_ENTRY}")
    }

    /**
     * Hermes bytecode files end with a SHA-1 of every preceding byte. HBCReader and the
     * runtime bytecode loader may validate it, so recompute it after edits.
     */
    private fun refreshSha1Trailer(bytes: ByteArray) {
        val digest = java.security.MessageDigest.getInstance("SHA-1")
            .digest(bytes.copyOfRange(0, bytes.size - 20))
        digest.copyInto(bytes, bytes.size - 20)
    }

    private fun patchByte(
        bytes: ByteArray,
        anchor: String,
        relativeOffset: Int,
        expected: Int,
        replacement: Int,
        label: String,
    ) {
        val offset = uniqueIndex(bytes, hex(anchor), label)
        val patchOffset = offset + relativeOffset
        val current = bytes[patchOffset].toInt() and 0xFF
        if (current == replacement) return
        if (current != expected) {
            throw PatchException("$label anchor changed: found opcode 0x${current.toString(16)}")
        }
        bytes[patchOffset] = replacement.toByte()
    }

    private fun uniqueIndex(bytes: ByteArray, needle: ByteArray, label: String): Int {
        var found = -1
        var index = 0
        while (index <= bytes.size - needle.size) {
            if (matches(bytes, index, needle)) {
                if (found >= 0) throw PatchException("$label anchor is not unique")
                found = index
            }
            index++
        }
        if (found < 0) throw PatchException("$label anchor was not found in the bundle")
        return found
    }

    private fun matches(bytes: ByteArray, offset: Int, needle: ByteArray): Boolean {
        for (i in needle.indices) {
            if (bytes[offset + i] != needle[i]) return false
        }
        return true
    }

    private fun hex(value: String): ByteArray =
        ByteArray(value.length / 2) { i ->
            value.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
}
