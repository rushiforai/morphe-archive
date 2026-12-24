package app.lupus.wearos.patches.fingergun

import app.morphe.patcher.patch.PatchException

/**
 * Minimal ARM32 (little-endian, ARM mode) patcher for IL2CPP's `libil2cpp.so`.
 *
 * `libil2cpp.so` is native code, so fingerprints cannot be used. Instead of hardcoding a file
 * offset that silently corrupts a different app version, each function is located by a unique
 * byte signature taken from the compiled ARM32 body. If the signature is missing or ambiguous,
 * the patch fails loudly instead of writing to the wrong place.
 */
internal object NativePatcher {
    /**
     * Replaces the entry of the function matching [signature] with:
     *
     * ```
     * mov r0, #returnValue
     * bx  lr
     * ```
     *
     * Both the signature and the overwritten instructions are ARM mode, 4-byte aligned.
     */
    fun patchFunctionReturn(
        library: ByteArray,
        signature: String,
        returnValue: Int,
        functionName: String,
    ) {
        require(returnValue in 0..255) { "returnValue must fit in an ARM immediate: $returnValue" }

        val pattern = hexToBytes(signature)
        val offset = findUniqueOffset(library, pattern, functionName)

        // ARM32 little endian:
        //   mov r0, #imm8  -> 0xE3A00000 | imm8
        //   bx  lr         -> 0xE12FFF1E
        library[offset] = returnValue.toByte()
        library[offset + 1] = 0x00
        library[offset + 2] = 0xA0.toByte()
        library[offset + 3] = 0xE3.toByte()
        library[offset + 4] = 0x1E
        library[offset + 5] = 0xFF.toByte()
        library[offset + 6] = 0x2F
        library[offset + 7] = 0xE1.toByte()
    }

    private fun findUniqueOffset(library: ByteArray, pattern: ByteArray, functionName: String): Int {
        var match = -1
        var index = 0
        val lastStart = library.size - pattern.size

        while (index <= lastStart) {
            if (matchesAt(library, index, pattern)) {
                if (match != -1) {
                    throw PatchException(
                        "Cannot patch $functionName: its byte signature matched more than once. " +
                            "The patch needs to be updated for this app version."
                    )
                }
                match = index
            }
            index++
        }

        if (match == -1) {
            throw PatchException(
                "Cannot patch $functionName: its byte signature was not found in libil2cpp.so. " +
                    "This app version is not supported yet."
            )
        }

        return match
    }

    private fun matchesAt(data: ByteArray, offset: Int, pattern: ByteArray): Boolean {
        for (i in pattern.indices) {
            if (data[offset + i] != pattern[i]) return false
        }
        return true
    }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.filterNot { it.isWhitespace() }
        require(clean.length % 2 == 0) { "Invalid hex signature length" }
        return ByteArray(clean.length / 2) { i ->
            clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }
}
