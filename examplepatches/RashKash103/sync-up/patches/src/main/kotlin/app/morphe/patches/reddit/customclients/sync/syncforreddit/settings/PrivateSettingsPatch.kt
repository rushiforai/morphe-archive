package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.swipe.applicationStartsFingerprint
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PRIVATE_SETTINGS =
    "Lapp/morphe/extension/syncforreddit/settings/PrivateSettings;"

private const val SWEEP_METHOD = "sweep(Landroid/content/Context;)V"

private const val WITHOUT_PRIVATE_METHOD = "withoutPrivate(Ljava/util/Map;)Ljava/util/Map;"

/**
 * Keeps this bundle's secrets out of Sync's settings files, and out of every backup.
 *
 * <p>**Any patch that stores a secret depends on this**, and registers the key in
 * `PrivateSettings`. Sync's own *Backup now* writes out every key in the settings file, so a
 * secret kept there is handed to anyone the reader shares a backup with — which is exactly what
 * happened to the translation keys.
 *
 * <p>Two things are done. As the app starts, a secret an older build left in any of Sync's files
 * is moved into a file of our own. And Sync's own backup is handed its settings without any
 * registered key in them, whether or not `Back up every setting` is applied.
 *
 * <p>Has no name, and so is not offered on its own.
 */
internal val privateSettingsPatch = bytecodePatch(
    description = "Keeps the secrets this bundle stores out of Sync's settings and its backups.",
) {
    // What a restore could not bring is said at the top of the settings.
    dependsOn(sharedExtensionPatch, settingsAlertsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$PRIVATE_SETTINGS->$SWEEP_METHOD",
            "$PRIVATE_SETTINGS->$WITHOUT_PRIVATE_METHOD",
        )

        applicationStartsFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $PRIVATE_SETTINGS->$SWEEP_METHOD",
        )

        // Sync's own *Backup now*, which reads the settings with one `getAll` and walks the
        // result. `Back up every setting` adds the defaults at the same place; whichever of the
        // two goes in last runs first, and either order leaves no secret in what is written.
        Fingerprint(
            definingClass = "Lpa/q;",
            name = "i4",
            parameters = emptyList(),
            returnType = "V",
        ).method.apply {
            val reads = instructions.indexOfFirst {
                val called = it.getReference<MethodReference>()
                called?.definingClass == "Landroid/content/SharedPreferences;" &&
                        called.name == "getAll"
            }
            val result = instructions.elementAtOrNull(reads + 1)
            if (reads < 0 || result?.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("the backup does not read the settings where expected")
            }
            val map = (result as OneRegisterInstruction).registerA

            addInstructions(
                reads + 2,
                """
                invoke-static       { v$map }, $PRIVATE_SETTINGS->$WITHOUT_PRIVATE_METHOD
                move-result-object  v$map
                """,
            )
        }
    }
}
