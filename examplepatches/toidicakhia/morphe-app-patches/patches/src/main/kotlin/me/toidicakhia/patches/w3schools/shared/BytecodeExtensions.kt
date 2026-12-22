// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/shared/BytecodeExtensions.kt
package me.toidicakhia.patches.w3schools.shared

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException

internal fun Int.toSmaliHex(): String = if (this >= 0) {
    "0x${toString(16)}"
} else {
    "-0x${(-toLong()).toString(16)}"
}

internal fun requireMinMatches(groupName: String, matched: Int, minRequired: Int = 1) {
    if (matched < minRequired) {
        throw PatchException(
            "Bytecode group '$groupName' matched $matched fingerprint(s) (expected at least $minRequired).",
        )
    }
}
