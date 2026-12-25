package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE

// TabImpl behält ihren Namen. Die Methode R0(int) übernimmt die theme-color der Seite
// (ruft zuerst j0() auf, TabImpl.()Z) und meldet sie den Beobachtern der Werkzeugleiste.
// 0 = keine Seitenfarbe, die Leiste bleibt in der Standardfarbe.
private object SetThemeColorFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/tab/TabImpl;",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        methodCall(definingClass = "Lorg/chromium/chrome/browser/tab/TabImpl;", returnType = "Z", parameters = listOf()),
    ),
)

@Suppress("unused")
val themeColorPatch = patch(
    name = "E-Ink: Ignore page colour",
    description = "The toolbar no longer takes the page's theme-color (no dark grey on GitHub).",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("theme"))

    extendWith("extensions/extension.mpe")

    execute {
        SetThemeColorFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, Lapp/template/extension/EinkFlags;->themeColor(I)I
                move-result p1
            """
        )
    }
}
