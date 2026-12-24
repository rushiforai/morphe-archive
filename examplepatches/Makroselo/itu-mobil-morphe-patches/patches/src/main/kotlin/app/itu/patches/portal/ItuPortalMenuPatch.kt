package app.itu.patches.portal

import app.itu.patches.shared.Constants.COMPATIBILITY_ITU_MOBIL
import app.itu.patches.shared.HbcBundleHelper
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import java.nio.charset.StandardCharsets

@Suppress("unused")
val ituPortalMenuPatch = rawResourcePatch(
    name = "ITU Portal Menu Shortcut",
    description = "Replaces the İTÜ 250th Anniversary menu item with İTÜ Portal (https://portal.itu.edu.tr/).",
    default = true
) {
    compatibleWith(COMPATIBILITY_ITU_MOBIL)

    execute {
        val bundleFile = get("assets/index.android.bundle")
        if (!bundleFile.exists()) {
            throw PatchException("assets/index.android.bundle not found in APK")
        }

        val replacements = listOf(
            "https://250yil.itu.edu.tr/".toByteArray(StandardCharsets.US_ASCII) to
                "https://portal.itu.edu.tr/".toByteArray(StandardCharsets.US_ASCII),
            "İTÜ 250th Anniversary".toByteArray(StandardCharsets.UTF_16LE) to
                "İTÜ Portal           ".toByteArray(StandardCharsets.UTF_16LE),
            "İTÜ 250. Yıl".toByteArray(StandardCharsets.UTF_16LE) to
                "İTÜ Portal  ".toByteArray(StandardCharsets.UTF_16LE)
        )

        HbcBundleHelper.patchBundleInPlace(bundleFile) { bytes ->
            for ((src, dst) in replacements) {
                require(src.size == dst.size)
                val idx = HbcBundleHelper.indexOfBytes(bytes, src)
                if (idx < 0) {
                    throw PatchException("Could not find target string in index.android.bundle")
                }
                System.arraycopy(dst, 0, bytes, idx, dst.size)
            }

            // Also enable showOnShortCut=true and valid subtitle_scope ('mainmenu.shortcut.services') on
            // MenuItems.itu250_webpage in Function #1080 (@ 0x0020ab7b) so İTÜ Portal appears cleanly
            // in the Home "Add Shortcut" list without a missing-translation error.
            val f1080 = 0x0020AB7B
            if (bytes[f1080 + 0x005B] != 0x4A.toByte() || bytes[f1080 + 0x0258] != 0x52.toByte()) {
                throw PatchException("Unexpected bytecode in Function #1080")
            }
            System.arraycopy(bytes, f1080 + 0x006D, bytes, f1080 + 0x005B, 0x0258 - 0x006D)
            val patchShortcutProps = byteArrayOf(
                0x90.toByte(), 0x08, 0x58, 0x21, // LoadConstString r8, 8536 ('mainmenu.shortcut.services') (4)
                0x52, 0x03, 0x08, 0x02,          // PutOwnBySlotIdx r3, r8, 2 ('subtitle_scope') (4)
                0x95.toByte(), 0x08,             // LoadConstTrue r8 (2)
                0x52, 0x03, 0x08, 0x07,          // PutOwnBySlotIdx r3, r8, 7 ('showOnShortCut') (4)
                0x7E, 0x7E, 0x7E, 0x7E           // AsyncBreakCheck x4 (4)
            )
            System.arraycopy(patchShortcutProps, 0, bytes, f1080 + 0x0246, patchShortcutProps.size)
        }
    }
}
