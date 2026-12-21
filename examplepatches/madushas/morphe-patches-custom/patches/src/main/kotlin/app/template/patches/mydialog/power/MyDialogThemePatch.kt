package app.template.patches.mydialog.power

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.mydialog.settings.myDialogSettingsPatch
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

/**
 * Runtime theme colours: light surface tints and dark text tokens in the
 * compiled Hermes bundle are swapped from a preset (Light / Dark / AMOLED)
 * picked in Morphe settings → Appearance, so the app can run dark without
 * re-patching.
 *
 * MyDialog's React Native build exposes the bundle loaders as PUBLIC STATIC
 * methods on JSBundleLoader itself (no Companion — unlike Runna), so both entry
 * points are wrapped RENAME+WRAPPER there:
 *
 *   createAssetLoader(Context, String, boolean)   ← the app's bundle load
 *   createFileLoader(String)                      ← ReactHostImpl / OTA file
 *
 * Each wrapper asks the extension's MyDialogThemeRuntime to materialise a
 * themed cache copy of the bundle; a themed path is delegated to the RENAMED
 * FILE loader (never back through these wrappers, so the rewrite cannot
 * recurse), and a null result falls through to the stock loader untouched —
 * the same fail-open contract as every other runtime hook. The themed file
 * load also cannot recurse into itself: materialiseFile() refuses to rewrite
 * files inside the theme cache dir.
 *
 * The runtime theme rewrite is Hermes string-table aware: adjacent stored strings
 * share suffix/prefix bytes, so only positions where every covering entry agrees
 * are changed (a conflicting token is skipped instead of corrupting neighbours).
 */
@Suppress("unused")
val myDialogThemePatch = bytecodePatch(
    name = "Runtime theme colours (Morphe settings)",
    description = "Resolves the app's colour tokens from the theme preset chosen in " +
        "Morphe settings → Appearance (Light / Dark / AMOLED): light surface tints " +
        "become dark ones and dark text becomes light, keeping the brand purple. " +
        "Takes effect at the next app start. Unknown presets leave the stock " +
        "bundle untouched.",
    default = true,
) {
    category("Customisation")
    compatibleWith(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)
    dependsOn(myDialogSettingsPatch)

    execute {
        val loader = mutableClassDefBy("Lcom/facebook/react/bridge/JSBundleLoader;")

        val file = loader.methods.singleOrNull {
            it.name == "createFileLoader" &&
                it.parameterTypes == listOf("Ljava/lang/String;") &&
                AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException(
            "JSBundleLoader.createFileLoader(String) moved — re-audit the loader",
        )
        val asset = loader.methods.singleOrNull {
            it.name == "createAssetLoader" &&
                it.parameterTypes == listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z") &&
                AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException(
            "JSBundleLoader.createAssetLoader(Context, String, boolean) moved — " +
                "re-audit the loader",
        )

        // Raw-string smali templates cannot escape $, so the renamed names live here.
        val renamedFile = "createFileLoader" + "$" + "morphe"
        val renamedAsset = "createAssetLoader" + "$" + "morphe"

        // Rename the file loader first: the asset wrapper delegates to it directly.
        if (loader.methods.none { it.name == renamedFile }) {
            file.name = renamedFile
            // Frame: 3 registers → params sit at v2, locals v0/v1 free. v-named
            // smali on purpose: params land at the END of the frame, so p-names
            // would collide with the scratch register (verified in the shipped
            // dex: a p3 scratch alias hit the boolean parameter → VerifyError).
            val wrapper = ImmutableMethod(
                file.definingClass, "createFileLoader", file.parameters, file.returnType,
                file.accessFlags, emptySet(), emptySet(),
                ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            wrapper.addInstructions(
                0,
                """
                invoke-static { v2 }, $THEME_RUNTIME->materialiseFile(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :morphe_theme_file
                invoke-static { v0 }, $LOADER->$renamedFile(Ljava/lang/String;)$LOADER_TYPE
                move-result-object v0
                return-object v0
                :morphe_theme_file
                invoke-static { v2 }, $LOADER->$renamedFile(Ljava/lang/String;)$LOADER_TYPE
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )
            loader.methods.add(wrapper)
        }

        if (loader.methods.none { it.name == renamedAsset }) {
            asset.name = renamedAsset
            // Frame: 5 registers → params at v2(Context), v3(name), v4(flag),
            // scratch v0. Same p-name trap as the file wrapper.
            val wrapper = ImmutableMethod(
                asset.definingClass, "createAssetLoader", asset.parameters, asset.returnType,
                asset.accessFlags, emptySet(), emptySet(),
                ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            wrapper.addInstructions(
                0,
                """
                invoke-static { v2, v3 }, $THEME_RUNTIME->materialiseAsset(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :morphe_theme_asset
                invoke-static { v0 }, $LOADER->$renamedFile(Ljava/lang/String;)$LOADER_TYPE
                move-result-object v0
                return-object v0
                :morphe_theme_asset
                invoke-static { v2, v3, v4 }, $LOADER->$renamedAsset(Landroid/content/Context;Ljava/lang/String;Z)$LOADER_TYPE
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )
            loader.methods.add(wrapper)
        }
    }
}

private const val THEME_RUNTIME = "Lapp/template/extension/mydialog/MyDialogThemeRuntime;"
private const val LOADER = "Lcom/facebook/react/bridge/JSBundleLoader;"
private const val LOADER_TYPE = "Lcom/facebook/react/bridge/JSBundleLoader;"