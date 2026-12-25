package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION = "Lapp/template/extension/EinkFlags;"

// Die Zeichen-Klasse der Adressleisten-Fläche (in 1.101.67 "iua") hat eine Methode
// b(int color): GradientDrawable.setColor(color); invalidateSelf(). Gefunden an diesen beiden Aufrufen.
private object LocationBarColorFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/drawable/GradientDrawable;", name = "setColor"),
        methodCall(name = "invalidateSelf"),
    ),
)

@Suppress("unused")
val addressBarBorderPatch = patch(
    name = "E-Ink: Frame around the address bar",
    description = "Draws a black 1.5 dp frame around the address bar.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("border"))

    extendWith("extensions/extension.mpe")

    execute {
        val match = LocationBarColorFingerprint.instructionMatches[0]
        val register = match.getInstruction<FiveRegisterInstruction>().registerC
        LocationBarColorFingerprint.method.addInstructions(
            match.index + 1,
            "invoke-static {v$register}, $EXTENSION->addBorder(Landroid/graphics/drawable/GradientDrawable;)V"
        )
    }
}
