package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION = "Lapp/template/extension/EinkFlags;"

// org.chromium.base.CommandLine behält seinen Klassennamen (JNI), die Methoden sind umbenannt.
// Gesucht wird die statische init(String[]) an Klasse + Signatur.
internal object CommandLineInitFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/base/CommandLine;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("[Ljava/lang/String;"),
)

@Suppress("unused")
val scrollFlagsPatch = patch(
    name = "E-Ink: Scrolling and rendering switches",
    description = "Sets Chromium switches: no smooth scrolling, reduced motion, greyscale text.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("scroll"))

    extendWith("extensions/extension.mpe")

    execute {
        CommandLineInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $EXTENSION->withEinkFlags([Ljava/lang/String;)[Ljava/lang/String;
                move-result-object p0
            """
        )
    }
}
