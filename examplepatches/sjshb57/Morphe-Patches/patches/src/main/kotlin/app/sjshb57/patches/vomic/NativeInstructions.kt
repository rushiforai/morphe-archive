package app.sjshb57.patches.vomic

import app.sjshb57.patches.shared.native.patchNativeInstructions

internal fun patchNativeInstruction(offset: Long, expected: ByteArray, replacement: ByteArray) =
    patchNativeInstructions("lib/arm64-v8a/libapp.so", 16122760L, listOf(offset), expected, replacement)
