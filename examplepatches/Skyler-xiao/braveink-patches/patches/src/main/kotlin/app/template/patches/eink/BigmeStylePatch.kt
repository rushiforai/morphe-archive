package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION = "Lapp/template/extension/EinkUi;"

// Chromiums Kartengestaltung (ContainmentViewStyler, verschleiert). Erkennbar an der Hilfsmethode, die aus
// Farbe und Eckenradien einen RippleDrawable baut. Die drei Methoden (View, Stil) setzen Hintergrund, Abstände, Polster.
private object CardStylerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/graphics/drawable/RippleDrawable;",
    parameters = listOf("Landroid/content/Context;", "[F", "I"),
)

// Die Umgestaltung läuft in der App (EinkUi.java) an den fertigen Fenstern; hier wird sie nur eingeschaltet.
private fun stylePatch(id: String, title: String, text: String, install: String, extra: () -> Unit = {}) = patch(
    name = "E-Ink: $title",
    description = text,
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry(id))

    extendWith("extensions/extension.mpe")

    execute {
        CommandLineInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $EXTENSION->$install([Ljava/lang/String;)[Ljava/lang/String;
                move-result-object p0
            """
        )
        extra()
    }
}

@Suppress("unused")
val settingsStylePatch = stylePatch(
    "settings",
    "Bigme-style settings",
    "Settings and subpages: centred title, black dividers, larger text, check boxes instead of switches.",
    "installSettings"
) {
    val stylers = CardStylerFingerprint.classDef.methods.filter {
        it.returnType == "V" && it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == "Landroid/view/View;" &&
            it.parameterTypes[1].toString() != "Ljava/util/ArrayList;"
    }
    check(stylers.size == 3) { "Kartengestaltung: 3 Methoden erwartet, ${stylers.size} gefunden" }
    stylers.forEach {
        it.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $EXTENSION->ownsRow(Landroid/view/View;)Z
                move-result v0
                if-eqz v0, :original
                return-void
                :original
                nop
            """
        )
    }
}

@Suppress("unused")
val popupStylePatch = stylePatch(
    "popups",
    "Bigme-style menus and dialogs",
    "Menus and dialogs: black frames and lines instead of shadows; the tab view is unchanged.",
    "installPopups"
)
