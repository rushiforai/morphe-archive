package app.template.patches.runna.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.runna.RunnaKeys
import app.template.patches.runna.settings.markRunnaStatus
import app.template.patches.runna.settings.runnaSettingsPatch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val LOADER_COMPANION = "Lcom/facebook/react/bridge/JSBundleLoader\$Companion;"
private const val THEME_RUNTIME = "Lapp/template/extension/runna/RunnaThemeRuntime;"
private const val LOADER_TYPE = "Lcom/facebook/react/bridge/JSBundleLoader;"
// Raw-string smali templates cannot escape $, so the renamed names live here.
private const val RENAMED_FILE = "createFileLoader\$morphe"
private const val RENAMED_ASSET = "createAssetLoader\$morphe"

/**
 * Runtime theme colours: the palette lives as literal hex strings in the compiled
 * Hermes bundle, so the colour table is applied by rewriting a cache copy of the
 * bundle at load time instead of baking hex values in at patch time.
 *
 * Both bundle-loader entry points are wrapped (RENAME+WRAPPER, the proven gate
 * pattern) so every RN path — the bridgeless ReactHost asset load and any
 * expo-updates downloaded file — funnels through the extension's
 * RunnaThemeRuntime, which returns a themed cache path or null for stock:
 *
 *   createAssetLoader(Context, String, boolean)   ← Zi/h$a (asset bundle)
 *   createFileLoader(String)                      ← ReactHostImpl / OTA file
 *
 * The wrappers keep the original access flags (public final → invoke-virtual/range),
 * own their register frame (1 scratch local above the parameters), and delegate with
 * move-result-object + return-object (a bare return-object is invalid smali). The
 * asset wrapper routes a themed result through the RENAMED file loader — never back
 * through this wrapper — so the rewrite cannot recurse.
 *
 * Colours are picked at runtime in Morphe settings → Appearance (presets or custom
 * hex per slot) and apply on the next app start. Every failure inside the runtime
 * helper is fail-open: null → the stock loader runs untouched.
 */
@Suppress("unused")
val runnaRuntimeThemePatch = patch(
    name = "Runtime theme colours (Morphe settings)",
    description = "Resolves the app's colour tokens from a Morphe settings table at " +
        "every start: pick a preset (AMOLED, Nord, Rose, Neon, Ocean) or custom hex " +
        "colours in Morphe settings → Appearance. Changes apply after an app restart.",
    default = true,
) {
    category("Customisation")
    compatibleWith(COMPATIBILITY_RUNNA)
    dependsOn(runnaSettingsPatch)

    execute {
        val companion = mutableClassDefBy(LOADER_COMPANION)

        val file = companion.methods.singleOrNull {
            it.name == "createFileLoader" && it.parameterTypes == listOf("Ljava/lang/String;")
        } ?: throw PatchException(
            "JSBundleLoader\$Companion.createFileLoader(String) moved — re-audit the loader",
        )
        val asset = companion.methods.singleOrNull {
            it.name == "createAssetLoader" &&
                it.parameterTypes == listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z")
        } ?: throw PatchException(
            "JSBundleLoader\$Companion.createAssetLoader(Context, String, boolean) moved — re-audit the loader",
        )

        // Rename the file loader first: the asset wrapper delegates to it directly.
        if (companion.methods.none { it.name == RENAMED_FILE }) {
            file.name = RENAMED_FILE
            // Frame: p0 receiver, p1 path, v0 scratch → 3 registers.
            val wrapper = ImmutableMethod(
                file.definingClass, "createFileLoader", file.parameters, file.returnType,
                file.accessFlags, emptySet(), emptySet(),
                ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            wrapper.addInstructions(
                0,
                """
                invoke-static { p1 }, $THEME_RUNTIME->materialiseFile(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :morphe_theme_file
                move-object p1, v0
                invoke-virtual/range { p0 .. p1 }, $LOADER_COMPANION->$RENAMED_FILE(Ljava/lang/String;)$LOADER_TYPE
                move-result-object v0
                return-object v0
                :morphe_theme_file
                invoke-virtual/range { p0 .. p1 }, $LOADER_COMPANION->$RENAMED_FILE(Ljava/lang/String;)$LOADER_TYPE
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )
            companion.methods.add(wrapper)
        }

        if (companion.methods.none { it.name == RENAMED_ASSET }) {
            asset.name = RENAMED_ASSET
            // Frame: p0 receiver, p1 context, p2 asset name, p3 flag, v0 scratch → 5 registers.
            val wrapper = ImmutableMethod(
                asset.definingClass, "createAssetLoader", asset.parameters, asset.returnType,
                asset.accessFlags, emptySet(), emptySet(),
                ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList()),
            ).toMutable()
            wrapper.addInstructions(
                0,
                """
                invoke-static { p1, p2 }, $THEME_RUNTIME->materialiseAsset(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :morphe_theme_asset
                move-object p1, v0
                invoke-virtual/range { p0 .. p1 }, $LOADER_COMPANION->$RENAMED_FILE(Ljava/lang/String;)$LOADER_TYPE
                move-result-object v0
                return-object v0
                :morphe_theme_asset
                invoke-virtual/range { p0 .. p3 }, $LOADER_COMPANION->$RENAMED_ASSET(Landroid/content/Context;Ljava/lang/String;Z)$LOADER_TYPE
                move-result-object v0
                return-object v0
                """.trimIndent(),
            )
            companion.methods.add(wrapper)
        }

        markRunnaStatus(RunnaKeys.THEME_COLORS)
    }
}
