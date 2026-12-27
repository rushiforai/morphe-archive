package app.jumpjump.patches.ui

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP_365
import app.jumpjump.patches.shared.hexToBytes
import app.jumpjump.patches.shared.patchBytesChecked
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile

// const SizedBox.shrink() (PP[0x25890]) returned from helper build methods
private const val SHRINK_STUB_HEX = "60974091004844f9c0035fd6"

@Suppress("unused")
val cleanUiPatch = patch(
    name = "Clean Home & Settings UI",
    description = "Remove Mail from Home and Security from Settings. Keep Languages and Versions under App.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP_365)

    execute {
        val soFile = resourceFile("lib/arm64-v8a/libapp.so")
        val data = soFile.readBytes()

        val shrinkStub = hexToBytes(SHRINK_STUB_HEX)
        val shrinkTargets = listOf(
            Triple(0x803DC4, "fd79bfa9fd030faaef2100d1", "HomeScreen Mail button"),
            Triple(0x813458, "fd79bfa9fd030faaef2101d1", "Settings SECURITY section"),
        )
        for ((offset, origHex, label) in shrinkTargets) {
            patchBytesChecked(data, offset, hexToBytes(origHex), shrinkStub, "libapp.so $label")
        }

        // Settings APP section list (0x7f5878..0x7f58e8): keep only Languages (-0x30) and Versions (-0x60)
        patchBytesChecked(
            data,
            0x7F5878,
            hexToBytes("020280d2"), // mov x2, #0x10
            hexToBytes("820080d2"), // mov x2, #4
            "libapp.so APP list length",
        )
        val appTailOrig = hexToBytes(
            "a0835df8403001b8a0835cf8407001b8a0035cf840b001b8" +
                "a0835bf840f001b8a0035ff8403002b8a0035af8407002b8a0835af840b002b8"
        )
        val appTailNew = hexToBytes("a0035af8403001b8" + "1f2003d5".repeat(12))
        patchBytesChecked(data, 0x7F5890, appTailOrig, appTailNew, "libapp.so APP list entries")
        patchBytesChecked(
            data,
            0x7F58E4,
            hexToBytes("000280d2"), // mov x0, #0x10
            hexToBytes("800080d2"), // mov x0, #4
            "libapp.so APP growable length",
        )

        soFile.writeBytes(data)
        recordFeature("clean")
    }
}

@Suppress("unused")
val hideAccountSectionPatch = patch(
    name = "Hide Account section",
    description = "Hide the Account section in Settings. Leave this off to keep sign-in and registration.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP_365)

    execute {
        val soFile = resourceFile("lib/arm64-v8a/libapp.so")
        val data = soFile.readBytes()

        patchBytesChecked(
            data,
            0x8110D8,
            hexToBytes("fd79bfa9fd030faaef6100d1"), // Settings ACCOUNT section
            hexToBytes(SHRINK_STUB_HEX),
            "libapp.so Settings ACCOUNT section",
        )

        soFile.writeBytes(data)
        recordFeature("account")
    }
}
