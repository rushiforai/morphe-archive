package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.instanceOf
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION = "Lapp/template/extension/EinkFlags;"
private const val CONFIGURATION = "Landroid/content/res/Configuration;"

// Fehler in Brave: Beim Drehen ruft der Beobachter der Werkzeugleiste sofort die Methode auf, die über die untere
// Leiste entscheidet. Diese liest die Ausrichtung aus den Ressourcen der Activity, und die sind bis Android 13 zu
// diesem Zeitpunkt noch nicht aktualisiert. Ergebnis: Leiste im Querformat da, im Hochformat weg.
private object RotationCallbackFingerprint : Fingerprint(
    name = "onConfigurationChanged",
    returnType = "V",
    parameters = listOf(CONFIGURATION),
    filters = listOf(
        instanceOf("Lorg/chromium/chrome/browser/customtabs/FullScreenCustomTabActivity;"),
    ),
)

private object BottomBarVisibilityFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(fieldAccess(definingClass = CONFIGURATION, name = "orientation")),
    strings = listOf("brave_is_menu_from_bottom"),
)

@Suppress("unused")
val rotationPatch = patch(
    name = "Bottom toolbar after rotating",
    description = "Fixes a Brave bug: the bottom toolbar was missing in portrait after rotating to landscape and back.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("rotation"))

    extendWith("extensions/extension.mpe")

    execute {
        RotationCallbackFingerprint.method.addInstructions(
            0, "invoke-static {p1}, $EXTENSION->sawOrientation($CONFIGURATION)V"
        )
        val match = BottomBarVisibilityFingerprint.instructionMatches[0]
        val register = match.getInstruction<TwoRegisterInstruction>().registerA
        BottomBarVisibilityFingerprint.method.addInstructions(
            match.index + 1,
            """
                invoke-static {v$register}, $EXTENSION->orientation(I)I
                move-result v$register
            """
        )
    }
}
