package app.archivetune.patches.brand

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE
import app.archivetune.patches.shared.archiveTuneExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS = "Lapp/archivetune/microg/extension/BrandAccounts;"

@Suppress("unused")
val showAllBrandAccountsPatch = patch(
    name = "Show all brand accounts",
    description = "ArchiveTune's account switcher hides every account that YouTube reports as having no " +
        "YouTube channel. Music-only brand accounts usually have none, so they never show up under " +
        "\"YouTube channels\" in the account menu. This makes them show up.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE)
    dependsOn(archiveTuneExtensionPatch)

    execute {
        // accounts_list entries carry "hasChannel": false for brand accounts without a channel, and
        // ArchiveTune drops them via `booleanValue("hasChannel") ?: true`. The hook swaps that one key for a
        // key that never exists, so the lookup returns null and the app's own default (true) applies.
        //
        // It only overwrites the key parameter, so it needs no spare register (16.1.0 compiles booleanValue with
        // none), and it keeps working however R8 allocates registers in future builds.
        JsonBooleanValueFingerprint.method.let { method ->
            if (!AccessFlags.STATIC.isSet(method.accessFlags)) {
                throw PatchException("booleanValue is not static anymore; the hook needs updating.")
            }

            // Static method (JsonObject, String): p0 is the JSON object, p1 is the key.
            method.addInstructions(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_CLASS->mapKey(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """,
            )
        }
    }
}
