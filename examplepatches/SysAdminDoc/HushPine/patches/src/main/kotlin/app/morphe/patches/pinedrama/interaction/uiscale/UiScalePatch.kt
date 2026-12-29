/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.uiscale

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.isDeclaredBuildVersion
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.classesCalling
import app.morphe.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch

/** Where PineDrama keeps the text size mode, the slider position of its Text size page. */
internal const val TEXT_SIZE_MODE_KEY = "dynamic_font_mode"

/**
 * PineDrama's text size manager's loader, which reads [TEXT_SIZE_MODE_KEY] into the mode field at
 * startup. Its class also holds the factor methods and the startup density rewrite that calls
 * them (X.0XM3 on PineDrama 48.3.4: loader LJ(Context), factors LIZ()F and LIZJ()F, rewrite
 * LIZLLL(Context)). The Text size page's confirm lambda names the key too, but it isn't static.
 */
internal object TextSizeModeLoadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(TEXT_SIZE_MODE_KEY),
)

/**
 * UI scale (Hushfeed #477, ported from inxomnyaa's pull request there).
 *
 * PineDrama keeps TikTok's text size manager, which rewrites the app's display density from its
 * text size factor: at startup for the app's resources (X.0XM3's LIZLLL(Context) on 48.3.4, run
 * by TuxInitTask), on an activity's configuration change (X.0XM7), and in the wrapper every
 * activity's context goes through (a merged lambda that builds the activity's own configuration).
 * Each reads the factor from LIZ()F and divides the screen width in dp by it, so a smaller factor
 * gives a smaller density and layouts, icons and text all shrink together. UiScale scales the
 * factor right where each of them reads it.
 */
@Suppress("unused")
val uiScalePatch = bytecodePatch(
    name = "UI scale",
    description = "Makes PineDrama's whole interface smaller, text and buttons alike, so more " +
        "fits on screen. Starts at 100%, which changes nothing. Pick a size in HushPine settings " +
        "> App, then restart PineDrama.",
) {
    category("Interface")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // Every rewrite's read is found before any is scaled, so a build missing one is left as
        // it was. On a declared build that's a failed patch; a forced build goes without.
        // A read is a static call on the manager, so only the classes the patcher's index has
        // calling the manager are read, never every class of the app (Hushfeed #608).
        val manager = TextSizeModeLoadFingerprint.classDef
        val callers = classesCalling(listOf(manager.type)).sorted().mapNotNull { classDefByOrNull(it) }
        val reads = try {
            densityFactorReads(manager, callers.asSequence())
        } catch (problem: PatchException) {
            if (isDeclaredBuildVersion(packageMetadata.versionName)) throw problem
            return@execute
        }
        reads.scaleAll { mutableClassDefBy(it.definingClass).findMutableMethodOf(it) }
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableUiScale()V",
        )
    }
}
