package app.itu.patches.itukart

import app.itu.patches.shared.Constants.COMPATIBILITY_ITU_MOBIL
import app.itu.patches.shared.HbcBundleHelper
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

@Suppress("unused")
val ituKartTopUpPatch = rawResourcePatch(
    name = "ITU Kart Top-Up Shortcut",
    description = "Tapping the green Card Balance bar on Home or the balance on Profile opens Kampüs Kart in the in-app WebView.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ITU_MOBIL)

    execute {
        val bundleFile = get("assets/index.android.bundle")
        if (!bundleFile.exists()) {
            throw PatchException("assets/index.android.bundle not found in APK")
        }

        HbcBundleHelper.patchBundleInPlace(bundleFile) { bytes ->
            // 1. Expose navigationRef on globalThis in Function #959 (0x00201ce3, writeCache=1)
            val f959 = 0x00201CE3
            if (bytes[f959 + 0x21] != 0x93.toByte() || bytes[f959 + 0x23] != 0x4A.toByte()) {
                throw PatchException("Unexpected bytecode in Function #959")
            }
            System.arraycopy(bytes, f959 + 0x29, bytes, f959 + 0x21, 0x1F)
            val exportNav = byteArrayOf(
                0x3D, 0x03,                                     // GetGlobalObject r3
                0x4A, 0x03, 0x01, 0x00, 0x80.toByte(), 0x6E     // PutByIdLoose r3, r1, cache=0, 28288 ('navigationRef')
            )
            System.arraycopy(exportNav, 0, bytes, f959 + 0x40, exportNav.size)

            // 2. Repurpose unused ThemeDebugComponent (#6861 @ 0x002f26b2) as onPressBakiye()
            val f6861 = 0x002F26B2
            val onPressFn = byteArrayOf(
                0x3D, 0x00,                                     // GetGlobalObject r0
                0x45, 0x00, 0x00, 0x00, 0x80.toByte(), 0x6E,    // GetById r0, r0, 0, 28288 ('navigationRef')
                0xB4.toByte(), 0x31, 0x00,                      // JmpUndefined r0 -> +49 (0x39)
                0x45, 0x01, 0x00, 0x01, 0x66, 0x62,             // GetById r1, r0, 1, 25190 ('navigate')
                0x90.toByte(), 0x02, 0x33, 0x73,                // LoadConstString r2, 29491 ('WebViewScreen')
                0x04, 0x03,                                     // NewObject r3
                0x90.toByte(), 0x04, 0xC1.toByte(), 0x36,       // LoadConstString r4, 14017 ('https://www.itu.edu.tr/')
                0x90.toByte(), 0x05, 0x0F, 0x70,                // LoadConstString r5, 28687 ('profil_bakiye')
                0x1E, 0x04, 0x04, 0x05,                         // Add r4, r4, r5
                0x90.toByte(), 0x06, 0x1F, 0x4D,                // LoadConstString r6, 19743 ('url')
                0x60, 0x03, 0x06, 0x04,                         // PutByValLoose r3, r6, r4
                0x90.toByte(), 0x06, 0x91.toByte(), 0x6D,       // LoadConstString r6, 28049 ('pageTitle')
                0x60, 0x03, 0x06, 0x05,                         // PutByValLoose r3, r6, r5
                0x6F, 0x00, 0x01, 0x00, 0x02, 0x03,             // Call3 r0, r1, r0, r2, r3
                0x93.toByte(), 0x00, 0x76, 0x00                 // LoadConstUndefined r0; Ret r0
            )
            System.arraycopy(onPressFn, 0, bytes, f6861, onPressFn.size)

            // 3. Attach onPress = #6861 to the balance ITU_Text in ProfileScreen (#6899 @ 0x002f3ef0)
            val f6899 = 0x002F3EF0
            if (bytes[f6899 + 0x0505] != 0x52.toByte() || bytes[f6899 + 0x0568] != 0x52.toByte()) {
                throw PatchException("Unexpected bytecode in ProfileScreen (#6899)")
            }
            System.arraycopy(bytes, f6899 + 0x0509, bytes, f6899 + 0x050C, 0x4F)
            bytes[f6899 + 0x0509] = 0x10 // Mov r42, r39
            bytes[f6899 + 0x050A] = 42
            bytes[f6899 + 0x050B] = 39

            val profileTail = byteArrayOf(
                0x52, 36, 42, 1,                                // PutOwnBySlotIdx r36, r42, 1
                0x84.toByte(), 40, 15, 0xCD.toByte(), 0x1A,     // CreateClosure r40, r15, 6861
                0x90.toByte(), 41, 0xC2.toByte(), 0x00,         // LoadConstString r41, 194 ('onPress')
                0x60, 36, 41, 40                                // PutByValLoose r36, r41, r40
            )
            System.arraycopy(profileTail, 0, bytes, f6899 + 0x055B, profileTail.size)

            // 4. Patch ITU_Card_Balance_Row (#8601 @ 0x00339e0b):
            // Replace ITU_Row with ITU_TouchableOpacity, add flexDirection: 'row' to style (r5), and attach onPress=#6861 on props (r2).
            val f8601 = 0x00339E0B
            if (bytes[f8601 + 0x0058] != 0x5E.toByte() || bytes[f8601 + 0x01FC] != 0x44.toByte() || bytes[f8601 + 0x021B] != 0x6F.toByte()) {
                throw PatchException("Unexpected bytecode in ITU_Card_Balance_Row (#8601)")
            }

            val touchableHeader = byteArrayOf(
                0x8C.toByte(), 0x02, 0x3C, 0x04, 0x00, 0x00,    // LoadConstInt r2, 1084 (6)
                0x6E, 0x02, 0x07, 0x01, 0x02,                   // Call2 r2, r7, r1, r2 (5)
                0x45, 0x03, 0x02, 0x05, 0x28, 0x7C              // GetById r3, r2, 5, 31784 ('ITU_TouchableOpacity') (6)
            )
            val addFlexRow = byteArrayOf(
                0x90.toByte(), 15, 0x9D.toByte(), 0x6D,          // LoadConstString r15, 28061 ('flexDirection') (4)
                0x90.toByte(), 16, 0x2D, 0x4E,                  // LoadConstString r16, 20013 ('row') (4)
                0x60, 5, 15, 16                                 // PutByValLoose r5, r15, r16 (4)
            )
            val nopPad5 = byteArrayOf(0x7E, 0x7E, 0x7E, 0x7E, 0x7E)
            val rowTail = byteArrayOf(
                0x45, 10, 10, 14, 0xA9.toByte(), 0x5B,          // GetById r10, r10, 14, 23465 ('white') (6)
                0x52, 9, 10, 1,                                 // PutOwnBySlotIdx r9, r10, 1 (4)
                0x52, 6, 9, 3,                                  // PutOwnBySlotIdx r6, r9, 3 (4)
                0x84.toByte(), 15, 1, 0xCD.toByte(), 0x1A,      // CreateClosure r15, r1, 6861 (5)
                0x90.toByte(), 16, 0xC2.toByte(), 0x00,         // LoadConstString r16, 194 ('onPress') (4)
                0x60, 2, 16, 15,                                // PutByValLoose r2, r16, r15 (4)
                0x7E                                            // AsyncBreakCheck (1)
            )
            val seg1 = bytes.copyOfRange(f8601 + 0x0066, f8601 + 0x00E0) // 122
            val seg2 = bytes.copyOfRange(f8601 + 0x00E0, f8601 + 0x018C) // 172
            val seg3 = bytes.copyOfRange(f8601 + 0x019D, f8601 + 0x01FC) // 95

            val parts = listOf(touchableHeader, seg1, addFlexRow, seg2, nopPad5, seg3, rowTail)
            var pos = f8601 + 0x0058
            for (part in parts) {
                System.arraycopy(part, 0, bytes, pos, part.size)
                pos += part.size
            }
            if (pos != f8601 + 0x021B) {
                throw PatchException("ITU_Card_Balance_Row length mismatch: $pos != ${f8601 + 0x021B}")
            }
        }
    }
}
