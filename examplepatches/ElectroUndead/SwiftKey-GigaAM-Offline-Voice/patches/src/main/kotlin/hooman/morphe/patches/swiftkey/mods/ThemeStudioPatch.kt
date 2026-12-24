package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

private const val THEME_STUDIO_RUNTIME =
    "Lapp/morphe/extension/swiftkey/mods/theme/ThemeStudioRuntime;"

// Unique theme loader method in SwiftKey that opens "style.json" via the theme Asset/File source,
// reads it to a UTF-8 String, and parses it into the internal JSON AST.
private object ThemeStyleLoaderFingerprint : Fingerprint(
    strings = listOf("style.json"),
    returnType = "Ljava/lang/Object;",
    custom = { method, _ -> method.parameterTypes.size == 2 },
)

// Theme asset reader opening "themes/<id>/<relativePath>" via AssetManager.open().
// Allows imported .zip themes to override .png / .9.png textures alongside style.json.
private object ThemeAssetLoaderFingerprint : Fingerprint(
    strings = listOf("themes/", "Couldn't read file"),
    returnType = "Ljava/io/BufferedInputStream;",
    parameters = listOf("Ljava/lang/String;"),
)

@Suppress("unused")
val themeStudioPatch = bytecodePatch(
    name = "Theme Studio (live style.json editor)",
    description = "Author: ElectroUndead · source: https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice\n\nAdds Theme Studio inside Mod settings to edit SwiftKey themes on the fly without rebuilding the APK: font size and weight, key spacing, palette colors, secondary character alignment/visibility, plus style.json/.zip import and export.",
    default = true,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(modsSettingsScreenPatch, keyDrawHookPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        // 1. Mark Theme Studio enabled so ModsSettingsScreen shows the entry button.
        mutableClassDefBy(THEME_STUDIO_RUNTIME)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find ThemeStudioRuntime.isPatchEnabled()")

        // 2. Ensure ThemeStudioRuntime initializes on KeyboardService.onCreate().
        mutableClassDefBy("Lcom/touchtype/KeyboardService;")
            .methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static { p0 }, $THEME_STUDIO_RUNTIME->ensureInitialized(Landroid/content/Context;)V")

        // 3. Hook the style.json UTF-8 reader right before JSON parsing.
        val loaderMethod = ThemeStyleLoaderFingerprint.method
        val loaderClass = mutableClassDefBy(loaderMethod.definingClass)
        val method = loaderClass.methods.single { it.toString() == loaderMethod.toString() }
        val insns = method.instructions.toList()

        // Find the static call converting (InputStream, Charset) -> String right after "style.json".
        val styleStrIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "style.json"
        }
        if (styleStrIdx < 0) {
            throw PatchException("Could not find \"style.json\" constant in $method")
        }

        val readCallIdx = (styleStrIdx until insns.size).firstOrNull { idx ->
            val insn = insns[idx]
            if (insn.opcode != Opcode.INVOKE_STATIC) return@firstOrNull false
            val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
            mr.returnType == "Ljava/lang/String;" &&
                mr.parameterTypes.map(CharSequence::toString) == listOf("Ljava/io/InputStream;", "Ljava/nio/charset/Charset;")
        } ?: throw PatchException("Could not find InputStream->UTF-8 String call after style.json in $method")

        val moveResultIdx = readCallIdx + 1
        val moveResultInsn = insns.getOrNull(moveResultIdx) as? OneRegisterInstruction
            ?: throw PatchException("Expected move-result-object after stream read in $method")
        if (insns[moveResultIdx].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Expected move-result-object at $moveResultIdx in $method, got ${insns[moveResultIdx].opcode}")
        }
        val jsonReg = moveResultInsn.registerA

        method.addInstructions(
            moveResultIdx + 1,
            """
                invoke-static { v$jsonReg }, $THEME_STUDIO_RUNTIME->transformStyleJson(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$jsonReg
            """.trimIndent(),
        )

        // 4. Hook the theme asset loader (AssetManager.open("themes/<id>/<relPath>"))
        // so .png / .9.png files imported from a .zip theme override bundled textures.
        val assetLoaderMethod = ThemeAssetLoaderFingerprint.method
        val assetLoaderClass = mutableClassDefBy(assetLoaderMethod.definingClass)
        val assetMethod = assetLoaderClass.methods.single { it.toString() == assetLoaderMethod.toString() }
        val firstAssetInsn = assetMethod.instructions.first()
        assetMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static { p1 }, $THEME_STUDIO_RUNTIME->openCustomThemeAsset(Ljava/lang/String;)Ljava/io/BufferedInputStream;
                move-result-object v0
                if-eqz v0, :stock_theme_asset
                return-object v0
            """.trimIndent(),
            ExternalLabel("stock_theme_asset", firstAssetInsn),
        )
    }
}
