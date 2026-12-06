package app.rimixyz.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions

/**
 * Prepends `return-void` to the matched void method, neutralizing its body without modifying
 * the method signature.
 */
internal fun Fingerprint.noOpVoid() {
    method.addInstructions(0, "return-void")
}
