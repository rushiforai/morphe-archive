package app.sjshb57.patches.pixelstudio

import app.sjshb57.patches.shared.native.patchNativeInstructions

internal fun patchNativeInstruction(offsets: List<Long>, expected: ByteArray, replacement: ByteArray) =
    patchNativeInstructions("lib/arm64-v8a/libil2cpp.so", 38335912L, offsets, expected, replacement, allowAlreadyPatched = true)
