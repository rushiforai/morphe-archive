package app.variablenine.patches.preview

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.variablenine.patches.archive.EXTENSION
import app.variablenine.patches.archive.FEATURES
import app.variablenine.patches.archive.InSettings
import app.variablenine.patches.archive.addSwitchesToTheSettingsScreen
import app.variablenine.patches.archive.declareProvider
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import java.util.logging.Logger

private const val NAME = "Markdown preview"

private const val DESCRIPTION =
    "While you write a comment, draws it the way its markdown will come out: what stands " +
        "between the signs is shown bold, in italics, struck through, as code, as a heading, a " +
        "quote, a link, superscript or a spoiler, and the signs themselves are greyed out, as you " +
        "type. The text you post is not changed by a letter, and nothing is sent anywhere. It " +
        "is a likeness made on the phone: how a comment looks in the end is decided by Reddit. " +
        "Not selected by default, because it reaches into the way the app draws text. It can be " +
        "switched off in the Morphe settings inside Reddit, which are there if an official " +
        "Morphe patch for Reddit is applied as well."

/** The method of Features.java that says whether this patch was applied. */
private const val SWITCH = "previewPatch"

// This patch shares the extension of the archive patches and nothing else with them: it
// asks nobody anything, and none of their parts is switched on by it. What it changes in
// the app is described in EditorHook.kt. All of it is looked for before anything is
// changed, and an app in which it is not found as expected is left as it was.
@Suppress("unused")
val markdownPreviewPatch = patch(
    name = NAME,
    description = DESCRIPTION,
    default = false,
) {
    compatibleWith(Compatibility(name = "Reddit", packageName = "com.reddit.frontpage"))

    extendWith(EXTENSION)

    execute {
        val layouts = textLayouts()
        if (layouts.size != 1) {
            throw PatchException(
                "This version of Reddit makes its text ready to be drawn differently from the versions " +
                    "this patch was written for, so the patch was not applied. It needs an update. " +
                    "Places that fit: " + layouts.size + layouts.joinToString(", ", " (", ")") { it.classDef.type },
            )
        }
        val editors = editorPlaces()
        if (editors.isEmpty()) {
            throw PatchException(
                "The editor for comments in this version of Reddit is not built the way this patch " +
                    "was written for, so the patch was not applied. It needs an update.",
            )
        }
        val isSwitch = { method: com.android.tools.smali.dexlib2.iface.Method ->
            method.name == SWITCH && method.parameterTypes.isEmpty() && method.returnType == "Z"
        }
        val off = classDefByOrNull(FEATURES)?.methods?.firstOrNull(isSwitch)
            ?: throw PatchException("The extension of this patch has no switch named $SWITCH")

        // From here on the app is changed.
        layouts.single().hook()
        editors.forEach { it.hook() }

        // For the switch in the settings, which is read from a file: that takes a context.
        declareProvider()

        val on = (off.implementation?.instructions?.firstOrNull() as? NarrowLiteralInstruction)?.narrowLiteral == 1
        if (!on) {
            mutableClassDefBy(FEATURES).methods.first(isSwitch).addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }
    }

    // As for the archive patches: the settings screen of the official Morphe patches is in
    // the app by now if it ever will be. Without it the preview is simply on.
    finalize {
        when (addSwitchesToTheSettingsScreen()) {
            InSettings.UNKNOWN -> Logger.getLogger(NAME).warning(
                "The Morphe settings screen in this app is not built the way this patch was written " +
                    "for. The patch is applied without its switch on that screen: the preview is on.",
            )
            InSettings.NO_SCREEN -> Logger.getLogger(NAME).info(
                "This app has no Morphe settings screen (none of the official Morphe patches for Reddit " +
                    "was applied with this one), so this patch has no switch: the preview is on.",
            )
            else -> Unit
        }
    }
}
