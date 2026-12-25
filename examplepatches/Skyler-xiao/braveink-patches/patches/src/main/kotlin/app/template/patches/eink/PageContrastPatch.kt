package app.template.patches.eink

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE

private const val EXTENSION = "Lapp/template/extension/EinkFlags;"
private const val PROXY = "Lorg/chromium/content/browser/webcontents/WebContentsObserverProxy;"
private const val WEB_CONTENTS = "Lorg/chromium/content_public/browser/WebContents;"

// Ladeereignisse der Seite, JNI-Namen bleiben stabil:
// Dokument angelegt (vor dem ersten Bild), HTML vollständig, alles geladen.
private object DocumentStartFingerprint : Fingerprint(
    definingClass = PROXY, name = "primaryMainDocumentElementAvailable", returnType = "V",
)
private object DocumentReadyFingerprint : Fingerprint(
    definingClass = PROXY, name = "documentLoadedInPrimaryMainFrame", returnType = "V",
)
private object DidStopLoadingFingerprint : Fingerprint(
    definingClass = PROXY, name = "didStopLoading", returnType = "V",
)
private object VisibilityFingerprint : Fingerprint(
    definingClass = PROXY, name = "onVisibilityChanged", returnType = "V", parameters = listOf("I"),
)

// Beobachter-Basisklasse: d(WebContents) legt beim ersten Anhängen den Proxy an (new WebContentsObserverProxy()).
// Hier lernen wir jede WebContents kennen.
private object ObserverAttachFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(WEB_CONTENTS),
    filters = listOf(newInstance(PROXY)),
)

// Gemeinsamer Unterbau der Seiten-Patches (ohne Namen, also nicht einzeln wählbar; wird automatisch mitgezogen).
private val pageHooksPatch = patch {
    compatibleWith(COMPATIBILITY_BRAVE)

    extendWith("extensions/extension.mpe")

    execute {
        ObserverAttachFingerprint.method.addInstructions(
            0, "invoke-static {p1}, $EXTENSION->register(Ljava/lang/Object;)V"
        )
        VisibilityFingerprint.method.addInstructions(
            0, "invoke-static/range {p0 .. p1}, $EXTENSION->onVisibility(Ljava/lang/Object;I)V"
        )
        mapOf(
            DocumentStartFingerprint to "onDocumentStart",
            DocumentReadyFingerprint to "onDocumentReady",
            DidStopLoadingFingerprint to "onPageLoaded",
        ).forEach { (fingerprint, helper) ->
            // p0/range: documentLoaded... hat viele Register
            fingerprint.method.addInstructions(
                0, "invoke-static/range {p0 .. p0}, $EXTENSION->$helper(Ljava/lang/Object;)V"
            )
        }
    }
}

private fun pagePatch(id: String, title: String, text: String, install: String) = patch(
    name = "E-Ink: $title",
    description = text,
    default = true
) {
    compatibleWith(COMPATIBILITY_BRAVE)

    dependsOn(pageHooksPatch, menuEntry(id))

    execute {
        CommandLineInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $EXTENSION->$install([Ljava/lang/String;)[Ljava/lang/String;
                move-result-object p0
            """
        )
    }
}

@Suppress("unused")
val pageContrastPatch = pagePatch(
    "contrast",
    "Contrast on every page",
    "Greyscale, contrast, dark pages shown light, from the first frame on. " +
        "Toggle: hold volume up.",
    "installContrast"
)

@Suppress("unused")
val stillPagesPatch = pagePatch(
    "still",
    "Still web pages",
    "GIFs stand still, CSS animations jump to their end, muted autoplay videos do not start by themselves.",
    "installStillPages"
)
