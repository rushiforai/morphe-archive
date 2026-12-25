package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE

private const val EXTENSION = "Lapp/template/extension/EinkFlags;"

// Die Methode, die "chrome-native://newtab/" in die tatsächliche Adresse umwandelt (Klasse
// heißt in 1.101.67 "eml", Methode "a"). Gefunden wird sie an ihren Texten, nicht an den Namen.
private object NewTabUrlFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("chrome://newtab/", "chrome://history/", "chrome://bookmarks/"),
)

// Gemeinsamer Eingriff beider Patches; was eingesetzt wird, entscheidet EinkFlags.homepageForNewTab.
private val newTabHookPatch = patch {
    compatibleWith(COMPATIBILITY_BRAVE)

    extendWith("extensions/extension.mpe")

    execute {
        // p1 ist der String-Parameter (p0 = this). Danach läuft die Originallogik mit der neuen Adresse.
        NewTabUrlFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $EXTENSION->homepageForNewTab(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """
        )
    }
}

@Suppress("unused")
val newTabHomepagePatch = patch(
    name = "New tabs open the homepage",
    description = "New tabs show your homepage instead of the colourful new tab screen.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("newtab"), newTabHookPatch)
}

@Suppress("unused")
val braveSearchHomepagePatch = patch(
    name = "Brave Search as homepage",
    description = "New tabs and home open search.brave.com unless you set your own homepage in Brave.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(menuEntry("search"), newTabHookPatch)
}
