package app.morphe.patches.punchhero

import java.security.MessageDigest

internal object PunchHeroNativeEditor {
    const val ARM64 = "lib/arm64-v8a/libil2cpp.so"
    private const val ORIGINAL_SHA =
        "9d555d1689eb3fe5ab61c1251fcfafe6b0719a28061602f3ae8edc1ab1af61c7"
    private const val EXPECTED_SIZE = 27_542_768

    private val RET_ZERO = byteArrayOf(
        0x00, 0x00, 0x80.toByte(), 0x52, // MOV W0, #0
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // RET
    )

    private val RET_ONE = byteArrayOf(
        0x20, 0x00, 0x80.toByte(), 0x52, // MOV W0, #1
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // RET
    )

    private val ZERO_COST_PATCHES: List<Pair<Int, ByteArray>> = listOf(
        0x00C45C1C to RET_ZERO, // ShopItemInfo.get_coin() -> 0
    )

    private val UNLOCK_COSTUMES_PATCHES: List<Pair<Int, ByteArray>> = listOf(
        0x00C45C0C to RET_ZERO, // ShopItemInfo.get_hide() -> false
        0x00C462C4 to RET_ONE,  // ShopItemInfo.get_purchased() -> true
        0x00C40710 to RET_ONE,  // SetItemInfo.get_purchased() -> true
        0x00C37BA8 to RET_ONE,  // SaveData.IsItemPurchased(int) -> true
    )

    private val UNLOCK_BOXERS_PATCHES: List<Pair<Int, ByteArray>> = listOf(
        0x00B590F4 to RET_ONE, // BoxerData.get_unlocked() -> true
    )

    fun zeroCostShop(bytes: ByteArray): ByteArray = applyPatches(bytes, ZERO_COST_PATCHES)

    fun unlockAllCostumes(bytes: ByteArray): ByteArray = applyPatches(bytes, UNLOCK_COSTUMES_PATCHES)

    fun unlockAllBoxers(bytes: ByteArray): ByteArray = applyPatches(bytes, UNLOCK_BOXERS_PATCHES)

    private fun applyPatches(bytes: ByteArray, edits: List<Pair<Int, ByteArray>>): ByteArray {
        require(bytes.size == EXPECTED_SIZE) {
            "Unexpected libil2cpp.so size: ${bytes.size} (expected $EXPECTED_SIZE)"
        }
        val out = bytes.copyOf()
        for ((offset, patch) in edits) {
            require(offset >= 0 && offset + patch.size <= out.size) {
                "Out of bounds patch offset: 0x${offset.toString(16)}"
            }
            System.arraycopy(patch, 0, out, offset, patch.size)
        }
        return out
    }

    @Suppress("unused")
    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
