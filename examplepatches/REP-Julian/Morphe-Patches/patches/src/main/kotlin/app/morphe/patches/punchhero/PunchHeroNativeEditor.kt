package app.morphe.patches.punchhero

import java.security.MessageDigest

internal object PunchHeroNativeEditor {
    const val ARM64 = "lib/arm64-v8a/libil2cpp.so"
    private const val SIZE_V1 = 27_542_768
    private const val SIZE_V2 = 27_542_784

    private val RET_ZERO = byteArrayOf(
        0x00, 0x00, 0x80.toByte(), 0x52, // MOV W0, #0
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // RET
    )

    private val RET_ONE = byteArrayOf(
        0x20, 0x00, 0x80.toByte(), 0x52, // MOV W0, #1
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // RET
    )

    private data class OffsetProfile(
        val zeroCost: List<Pair<Int, ByteArray>>,
        val unlockCostumes: List<Pair<Int, ByteArray>>,
        val unlockBoxers: List<Pair<Int, ByteArray>>,
    )

    private val PROFILE_V1 = OffsetProfile(
        zeroCost = listOf(
            0x00C41C1C to RET_ZERO, // ShopItemInfo.get_coin() -> 0
        ),
        unlockCostumes = listOf(
            0x00C41C0C to RET_ZERO, // ShopItemInfo.get_hide() -> false
            0x00C422C4 to RET_ONE,  // ShopItemInfo.get_purchased() -> true
            0x00C3C710 to RET_ONE,  // SetItemInfo.get_purchased() -> true
            0x00C33BA8 to RET_ONE,  // SaveData.IsItemPurchased(int) -> true
        ),
        unlockBoxers = listOf(
            0x00B550F4 to RET_ONE,  // BoxerData.get_unlocked() -> true
        ),
    )

    private val PROFILE_V2 = OffsetProfile(
        zeroCost = listOf(
            0x00C3FDB8 to RET_ZERO, // ShopItemInfo.get_coin() -> 0
        ),
        unlockCostumes = listOf(
            0x00C3FDA8 to RET_ZERO, // ShopItemInfo.get_hide() -> false
            0x00C40460 to RET_ONE,  // ShopItemInfo.get_purchased() -> true
            0x00C3A8AC to RET_ONE,  // SetItemInfo.get_purchased() -> true
            0x00C31B90 to RET_ONE,  // SaveData.IsItemPurchased(int) -> true
        ),
        unlockBoxers = listOf(
            0x00B550A4 to RET_ONE,  // BoxerData.get_unlocked() -> true
        ),
    )

    fun zeroCostShop(bytes: ByteArray): ByteArray = applyPatches(bytes, profileFor(bytes).zeroCost)

    fun unlockAllCostumes(bytes: ByteArray): ByteArray = applyPatches(bytes, profileFor(bytes).unlockCostumes)

    fun unlockAllBoxers(bytes: ByteArray): ByteArray = applyPatches(bytes, profileFor(bytes).unlockBoxers)

    private fun profileFor(bytes: ByteArray): OffsetProfile = when (bytes.size) {
        SIZE_V1 -> PROFILE_V1
        SIZE_V2 -> PROFILE_V2
        else -> error("Unexpected libil2cpp.so size: ${bytes.size} (expected $SIZE_V1 or $SIZE_V2)")
    }

    private fun applyPatches(bytes: ByteArray, edits: List<Pair<Int, ByteArray>>): ByteArray {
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
