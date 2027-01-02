package app.template.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

// Compose apps create their theme colors in one static initializer. The standard Material
// error colors identify it, because no patch changes those.
internal object ThemeColorsFingerprint : Fingerprint(
    name = "<clinit>",
    custom = { method, _ ->
        val literals = method.implementation?.instructions
            ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }
            ?.toSet() ?: emptySet()
        0xFFBA1A1AL in literals && 0xFFFFB4ABL in literals
    }
)

/** Replaces color constants, keyed by their original ARGB value. */
internal fun replaceColors(colors: Map<Long, Long>, fingerprint: Fingerprint = ThemeColorsFingerprint) {
    val method = fingerprint.method
    method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
        val original = (instruction as? WideLiteralInstruction)?.wideLiteral ?: return@forEachIndexed
        val color = colors[original] ?: return@forEachIndexed
        val register = (instruction as OneRegisterInstruction).registerA
        method.replaceInstruction(index, "const-wide v$register, 0x%xL".format(color))
    }
}

/** Blends two colors; amount 0 gives [from], 1 gives [to]. */
internal fun mix(from: Long, to: Long, amount: Double): Long {
    var result = 0xFF000000L
    for (shift in intArrayOf(16, 8, 0)) {
        val a = (from shr shift) and 0xFF
        val b = (to shr shift) and 0xFF
        result = result or ((a + (b - a) * amount).toLong() shl shift)
    }
    return result
}

internal fun isBright(color: Long) =
    0.299 * ((color shr 16) and 0xFF) + 0.587 * ((color shr 8) and 0xFF) + 0.114 * (color and 0xFF) > 150
