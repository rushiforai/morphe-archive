// patches/src/main/kotlin/app/w3s/patches/w3schools/shared/BytecodeExtensions.kt
package app.w3s.patches.w3schools.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException

internal fun Fingerprint.stubVoid(): Boolean {
    val target = methodOrNull ?: return false
    target.addInstructions(0, "return-void")
    return true
}

internal fun Fingerprint.stubReturnBoolean(value: Boolean): Boolean {
    val target = methodOrNull ?: return false
    val lit = if (value) "0x1" else "0x0"
    target.addInstructions(
        0,
        """
            const/4 v0, $lit
            return v0
        """,
    )
    return true
}

internal fun Fingerprint.stubReturnInt(value: Int): Boolean {
    val target = methodOrNull ?: return false
    val op = when (value) {
        in -8..7 -> "const/4"
        in Short.MIN_VALUE..Short.MAX_VALUE -> "const/16"
        else -> "const"
    }
    val lit = if (value >= 0) {
        "0x${value.toString(16)}"
    } else {
        "-0x${(-value.toLong()).toString(16)}"
    }
    target.addInstructions(
        0,
        """
            $op v0, $lit
            return v0
        """,
    )
    return true
}

internal fun Fingerprint.stubReturnNull(): Boolean {
    val target = methodOrNull ?: return false
    target.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return-object v0
        """,
    )
    return true
}

internal fun requireMinMatches(groupName: String, matched: Int, minRequired: Int = 1) {
    if (matched < minRequired) {
        throw PatchException(
            "Bytecode group '$groupName' matched $matched fingerprint(s) (expected at least $minRequired).",
        )
    }
}
