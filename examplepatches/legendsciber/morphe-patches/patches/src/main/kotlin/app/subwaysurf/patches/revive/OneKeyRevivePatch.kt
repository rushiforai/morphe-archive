package app.subwaysurf.patches.revive

import app.subwaysurf.patches.shared.Constants.COMPATIBILITY_SUBWAYSURF
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

// MainReviveSystem.GetReviveCost(float) computes the key cost for the next revive:
//   if (_reviveData.KeyCostChangeMode == Sequence) it advances through the
//   configured KeyCostSequence (2, 4, 8, 16, ...); otherwise it uses the base cost
//   multiplied/additively changed by KeyCostChange. The result is copied into
//   RunReviveStateInfo.KeyCost and is used both for the revive prompt and for the
//   key deduction in RunReviveScreen.ReviveWithKeys().
//
// Anchor on the pc-relative-free body after the class-init guard and patch the
// method entry (64 bytes earlier) to `mov w0, #1; ret`, so every revive costs 1 key.
private val GET_REVIVE_COST_ANCHOR = byteArrayOf(
    0x68, 0xA2.toByte(), 0x41, 0x39, // ldrb w8, [x19, #0x68]
    0x48, 0x02, 0x00, 0x35,         // cbnz w8, ...
    0x68, 0x22, 0x40, 0xF9.toByte(), // ldr x8, [x19, #0x40]
    0x08, 0x03, 0x00, 0xB4.toByte(), // cbz x8, ...
    0x00, 0x41, 0x40, 0xBD.toByte(), // ldr s0, [x8, #0x40]
)

private const val GET_REVIVE_COST_ENTRY_DELTA = 0x40

private val GET_REVIVE_COST_ENTRY_ORIGINAL = byteArrayOf(
    0xE8.toByte(), 0x0F, 0x1E, 0xFC.toByte(), // str d8, [sp, #-0x20]!
    0xFE.toByte(), 0x07, 0x00, 0xF9.toByte(), // str x30, [sp, #0x8]
)

private val RETURN_ONE = byteArrayOf(
    0x20, 0x00, 0x80.toByte(), 0x52, // mov w0, #1
    0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // ret
)

private fun indexOfUnique(bytes: ByteArray, site: ByteArray, label: String): Int {
    var count = 0
    var at = -1
    var i = 0
    while (i <= bytes.size - site.size) {
        var match = true
        var j = 0
        while (j < site.size) {
            if (bytes[i + j] != site[j]) {
                match = false
                break
            }
            j++
        }
        if (match) {
            count++
            at = i
            if (count > 1) break
        }
        i++
    }
    require(count == 1) { "$label site not unique: $count matches" }
    return at
}

@Suppress("unused")
val subwaySurfersOneKeyRevivePatch = rawResourcePatch(
    name = "Subway Surfers 1 Key Revive",
    description = "Every revive costs just 1 key instead of increasing after each revive (2, 4, 8, 16, ...). The revive prompt displays 1 key and the game deducts 1 key from your balance.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SUBWAYSURF)

    execute {
        val soFile = get("lib/arm64-v8a/libil2cpp.so", true)
        val bytes = soFile.readBytes()

        val anchor = indexOfUnique(bytes, GET_REVIVE_COST_ANCHOR, "MainReviveSystem.GetReviveCost")
        val methodStart = anchor - GET_REVIVE_COST_ENTRY_DELTA
        val methodEnd = methodStart + GET_REVIVE_COST_ENTRY_ORIGINAL.size
        if (methodStart < 0 || methodEnd > bytes.size) {
            throw PatchException("MainReviveSystem.GetReviveCost entry is out of bounds")
        }
        for (i in GET_REVIVE_COST_ENTRY_ORIGINAL.indices) {
            if (bytes[methodStart + i] != GET_REVIVE_COST_ENTRY_ORIGINAL[i]) {
                throw PatchException("Unexpected MainReviveSystem.GetReviveCost prologue")
            }
        }

        RETURN_ONE.copyInto(bytes, methodStart)
        soFile.writeBytes(bytes)
    }
}
