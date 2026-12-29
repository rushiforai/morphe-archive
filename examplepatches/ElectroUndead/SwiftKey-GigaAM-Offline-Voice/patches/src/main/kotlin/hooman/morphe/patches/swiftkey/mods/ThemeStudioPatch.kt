package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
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

private object ActiveThemeFingerprint : Fingerprint(
    strings = listOf("No theme loaded", "pref_keyboard_theme_key"),
    custom = { method, _ -> method.parameterTypes.isEmpty() },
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
        runCatching { mutableClassDefBy("Lud0/l;") }.getOrNull()?.let { manager ->
            val activate = manager.methods.singleOrNull {
                it.name == "g" && it.parameterTypes.joinToString("") == "Lud0/d0;" && it.returnType == "Lkr/t;"
            }
            if (activate != null) {
                (manager.interfaces as MutableList<String>).add(
                    "Lapp/morphe/extension/swiftkey/mods/theme/ThemeStudioRuntime\$NativeThemePreview;"
                )
                manager.methods.add(MutableMethod(ImmutableMethod(manager.type, "patch_previewTheme",
                    listOf(com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                    "V", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, emptySet(), emptySet(),
                    ImmutableMethodImplementation(3, emptyList(), emptyList(), emptyList())
                )).apply { addInstructions(0, """
                    invoke-virtual {p0, p1}, Lud0/l;->f(Ljava/lang/String;)Lud0/d0;
                    move-result-object v0
                    invoke-virtual {p0, v0}, Lud0/l;->g(Lud0/d0;)Lkr/t;
                    return-void
                """.trimIndent()) })
                manager.methods.add(MutableMethod(ImmutableMethod(manager.type, "patch_selectTheme",
                    listOf(com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("Ljava/lang/String;", emptySet(), null)),
                    "V", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, emptySet(), emptySet(),
                    ImmutableMethodImplementation(6, emptyList(), emptyList(), emptyList())
                )).apply { addInstructions(0, """
                    const/4 v0, 0x1
                    const/4 v1, 0x0
                    invoke-virtual {p0, p1, v0, v1, v1}, Lud0/l;->e(Ljava/lang/String;ZLkr/k0;Ljava/util/concurrent/Executor;)Lkr/r0;
                    return-void
                """.trimIndent()) })
                activate.addInstructions(0, """
                    iget-object v0, p1, Lud0/d0;->a:Ljava/lang/String;
                    invoke-static {p0, v0}, $THEME_STUDIO_RUNTIME->rememberNativeTheme(Ljava/lang/Object;Ljava/lang/String;)V
                """.trimIndent())
                manager.methods.filter { it.name == "<init>" }.forEach { ctor ->
                    val retIdx = ctor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                    if (retIdx >= 0) {
                        ctor.addInstructions(
                            retIdx,
                            "invoke-static {p0}, $THEME_STUDIO_RUNTIME->rememberNativeThemeManager(Ljava/lang/Object;)V",
                        )
                    }
                }
            }
        }

        runCatching { mutableClassDefBy("Lud0/k;") }.getOrNull()?.let { callback ->
            callback.methods.singleOrNull {
                it.name == "b" && it.parameterTypes.joinToString("") == "Ljava/lang/Throwable;" && it.returnType == "V"
            }?.addInstructions(
                0,
                "invoke-static {p1}, $THEME_STUDIO_RUNTIME->logThemeLoadFailure(Ljava/lang/Throwable;)V",
            )
        }

        runCatching { mutableClassDefBy("Lob0/e0;") }.getOrNull()?.let { controller ->
            val handle = controller.methods.singleOrNull {
                it.name == "e" && it.parameterTypes.joinToString("") == "Lei0/b;I" && it.returnType == "V"
            }
            val constructor = controller.methods.singleOrNull {
                it.name == "<init>" && it.parameterTypes.joinToString("") == "Lob0/p1;"
            }
            if (handle != null && constructor != null) {
                (controller.interfaces as MutableList<String>).add(
                    "Lapp/morphe/extension/swiftkey/mods/theme/ThemeStudioRuntime\$NativePagePreview;"
                )
                controller.methods.add(MutableMethod(ImmutableMethod(controller.type, "patch_previewPage",
                    List(2) { com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter("I", emptySet(), null) },
                    "V", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, emptySet(), emptySet(),
                    ImmutableMethodImplementation(7, emptyList(), emptyList(), emptyList())
                )).apply { addInstructions(0, """
                    new-instance v0, Lei0/b;
                    invoke-direct {v0}, Lei0/b;-><init>()V
                    iget-object v1, p0, Lob0/e0;->a:Lob0/p1;
                    iget-object v1, v1, Lob0/p1;->d:Lob0/f0;
                    iget v2, v1, Lob0/f0;->W:I
                    iput p2, v1, Lob0/f0;->W:I
                    :try_start
                    invoke-virtual {p0, v0, p1}, Lob0/e0;->e(Lei0/b;I)V
                    :try_end
                    iput v2, v1, Lob0/f0;->W:I
                    return-void
                    :restore
                    move-exception v3
                    iput v2, v1, Lob0/f0;->W:I
                    throw v3
                    .catchall {:try_start .. :try_end} :restore
                """.trimIndent()) })
                constructor.addInstructions(constructor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID },
                    "invoke-static {p0}, $THEME_STUDIO_RUNTIME->rememberNativePage(Ljava/lang/Object;)V")
                handle.addInstructions(0,
                    "invoke-static {p2}, $THEME_STUDIO_RUNTIME->rememberNativePageAction(I)V")
            }
        }

        // SwiftKey wraps the top hint and bottom letter in a single drawable. Its draw()
        // visits them in that order; keep their original laid-out bounds.
        val content = mutableClassDefBy(HintContentToString.method.definingClass)
        val ctor = content.methods.flatMap { it.implementation?.instructions?.toList().orEmpty() }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .singleOrNull { it.name == "<init>" && it.parameterTypes.size == 5 &&
                it.parameterTypes[0] == it.parameterTypes[1] && it.parameterTypes.drop(2).joinToString("") == "FII" }
            ?: throw PatchException("Could not identify stacked SwiftKey labels")
        val stacked = mutableClassDefBy(ctor.definingClass)
        val parts = stacked.methods.single { it.name == "draw" }.instructions
            .filter { it.opcode == Opcode.IGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }.toList()
        if (parts.size != 2 || parts.any { it.type != ctor.parameterTypes[0] })
            throw PatchException("Unexpected stacked label fields")
        (stacked.interfaces as MutableList<String>).add("Lapp/morphe/extension/swiftkey/mods/visual/KeyDrawHook\$StackedLabels;")
        listOf("patch_hint", "patch_letter").forEachIndexed { index, name ->
            stacked.methods.add(MutableMethod(ImmutableMethod(stacked.type, name, emptyList(),
                "Landroid/graphics/drawable/Drawable;", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                emptySet(), emptySet(), ImmutableMethodImplementation(2, emptyList(), emptyList(), emptyList())
            )).apply { addInstructions(0, "iget-object v0, p0, ${parts[index]}\nreturn-object v0") })
        }

        // 1. Mark Theme Studio enabled so ModsSettingsScreen shows the entry button.
        mutableClassDefBy(THEME_STUDIO_RUNTIME)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find ThemeStudioRuntime.isPatchEnabled()")

        // 2. Ensure ThemeStudioRuntime initializes on KeyboardService.onCreate().
        mutableClassDefBy("Lcom/touchtype/KeyboardService;")
            .methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static { p0 }, $THEME_STUDIO_RUNTIME->ensureInitialized(Landroid/content/Context;)V")

        // Reuse the asynchronous loader called by the active-theme getter, not
        // the store selection action (which also writes preferences and analytics).
        val getter = runCatching { ActiveThemeFingerprint.method }.getOrNull()
        if (getter != null) {
            val reload = getter.instructions.mapNotNull { insn ->
                (insn as? ReferenceInstruction)?.reference as? MethodReference
            }.singleOrNull { ref ->
                ref.definingClass == getter.definingClass && ref.parameterTypes.size == 1 &&
                    ref.parameterTypes.first().startsWith("L") && ref.parameterTypes.first().toString() != "Ljava/lang/String;" &&
                    ref.returnType.startsWith("L")
            }
            val target = mutableClassDefBy(getter.definingClass).methods.singleOrNull { it.toString() == reload?.toString() }
            if (target != null && (target.implementation?.registerCount ?: 0) >= 3) {
                // v0 is a local, before the original first instruction.
                target.addInstructions(0, """
                    const-string v0, "${target.name}"
                    invoke-static { p0, p1, v0 }, $THEME_STUDIO_RUNTIME->rememberLoader(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
                """.trimIndent())
            }
        }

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
