package app.itu.patches.kepler

import app.itu.patches.shared.Constants.COMPATIBILITY_ITU_MOBIL
import app.itu.patches.shared.HbcBundleHelper
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val keplerAutoSemesterPatch = rawResourcePatch(
    name = "Kepler Auto Select Latest Semester",
    description = "Automatically selects the latest semester in Kepler grade and course screens.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ITU_MOBIL)

    execute {
        val bundleFile = get("assets/index.android.bundle")
        if (!bundleFile.exists()) {
            throw PatchException("assets/index.android.bundle not found in APK")
        }

        // Known offsets for the identical 544-byte onGetSemesterList async generators in v4.2.1:
        // #19054 DonemSonuNotlariScreen (selectedSemester env slot = 6)
        // #19046 DonemIciNotlariScreen  (selectedSemester env slot = 5)
        // #19039 SiniflarimScreen       (selectedSemester env slot = 6)
        // #19064 FinalTakvimiScreen     (selectedSemester env slot = 8)
        // #19070 YoklamaScreen          (selectedSemester env slot = 6)
        val targets = listOf(
            0x00460953 to 6.toByte(),
            0x0045ffe3 to 5.toByte(),
            0x0045f7ec to 6.toByte(),
            0x004611c0 to 8.toByte(),
            0x004618fe to 6.toByte()
        )

        val expectedCall2 = byteArrayOf(0x6E, 0x0D, 0x0E, 0x0F, 0x0D)

        HbcBundleHelper.patchBundleInPlace(bundleFile) { bytes ->
            for ((funcOff, slot) in targets) {
                for (i in expectedCall2.indices) {
                    if (bytes[funcOff + 0x98 + i] != expectedCall2[i]) {
                        throw PatchException("Unexpected bytecode at 0x${(funcOff + 0x98).toString(16)}")
                    }
                }

                // Move StoreNPToEnvironment (4 bytes at 0xdf..0xe3) to 0xd0..0xd4 and jump to 0x114
                System.arraycopy(bytes, funcOff + 0xDF, bytes, funcOff + 0xD0, 4)
                bytes[funcOff + 0xD4] = 0xAE.toByte() // Jmp
                bytes[funcOff + 0xD5] = 0x40          // +0x40 -> 0x0114

                // Jump from 0x98 to cave at 0xd6
                bytes[funcOff + 0x98] = 0xAE.toByte() // Jmp
                bytes[funcOff + 0x99] = 0x3E          // +0x3E -> 0x00d6

                val cave = byteArrayOf(
                    0x6E, 0x0D, 0x0E, 0x0F, 0x0D,                         // Call2 13, 14, 15, 13 (original setValue)
                    0x45, 0x0D, 0x10, 0x00, 0x30, 0x6E,                   // GetById 13, 16, cache=0, 28208 ('ogrenciDonemListesi')
                    0x44, 0x0E, 0x0D, 0x01, 0xAC.toByte(),                // GetByIdShort 14, 13, cache=1, 172 ('length')
                    0x2F, 0x0E, 0x0E,                                     // Dec 14, 14
                    0x5D, 0x0D, 0x0D, 0x0E,                               // GetByVal 13, 13, 14
                    0xB4.toByte(), 0x17, 0x0D,                            // JmpUndefined 13 -> 0x0104 (+0x17)
                    0x45, 0x0D, 0x0D, 0x02, 0x0E, 0x51,                   // GetById 13, 13, cache=2, 20750 ('akademikDonemId')
                    0x3B, 0x0E, 0x09, slot,                               // LoadFromEnvironment 14, 9, slot
                    0x44, 0x0F, 0x0E, 0x03, 0xDD.toByte(),                // GetByIdShort 15, 14, cache=3, 221 ('setValue')
                    0x6E, 0x0D, 0x0F, 0x0E, 0x0D,                         // Call2 13, 15, 14, 13
                    0xAF.toByte(), 0x99.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte() // JmpLong -103 -> 0x009d
                )
                System.arraycopy(cave, 0, bytes, funcOff + 0xD6, cave.size)
            }
        }
    }
}
