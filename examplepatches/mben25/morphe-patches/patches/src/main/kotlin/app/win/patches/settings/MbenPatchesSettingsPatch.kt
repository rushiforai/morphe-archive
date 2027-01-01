package app.win.patches.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.win.patches.shared.Constants.COMPATIBILITY_WIN
import app.win.patches.shared.Constants.EXTENSION
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import org.w3c.dom.Element

// ── "Mben patches" section in WIN's Settings (3.2.1) ─────────────────────────
//
// AMOLED: WIN has no dark theme (AppTheme / Theme.Win extend AppCompat *Light*, values-night
// only recolors the Salesforce chat). With night mode on and `android:forceDarkAllowed`, HWUI
// force-dark inverts every light color (white to #1B1B1B) for Views and Compose alike; the
// surface colors get black night values for true black. GuestActivity forces MODE_NIGHT_NO, so every app call to setDefaultNightMode is routed
// through the extension, and Application.onCreate applies the mode at startup.
//
// System font: Views load fonts through ResourcesCompat's core `loadFont` (cache, file and
// family-xml paths, plus the async FontCallback); Compose loads them through one R8 API bridge
// that calls `Resources.getFont(I)`. Both are short-circuited by the extension when enabled.

private const val SETTINGS_ACTIVITY = "Lma/inwi/noor/ui/settings/SettingsActivity;"
private const val NIGHT_MODE = "Landroidx/appcompat/app/AppCompatDelegate;->setDefaultNightMode(I)V"
private val APP_THEMES = setOf("AppTheme", "Theme.Win")
private val AMOLED_COLORS = listOf(
    "white_four", "base_white", "white_three", "colorLightGray", "gray_50", "background_grey_light",
)

/** Manifest-declared, so R8 keeps the name. */
private object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lma/inwi/noor/AndroidApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

private object SettingsOnCreateFingerprint : Fingerprint(
    definingClass = SETTINGS_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Kept by name: the nav graph references the fragment class. */
private object MenuOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lma/inwi/noor/ui/menu/MenuFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

/** `ResourcesCompat.loadFont(Context, Resources, TypedValue, id, style, FontCallback, Handler, Z, Z)`. */
private object ResourcesCompatLoadFontFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf(
        "Landroid/content/Context;", "Landroid/content/res/Resources;", "Landroid/util/TypedValue;",
        "I", "I", "L", "Landroid/os/Handler;", "Z", "Z",
    ),
    strings = listOf("res/", "Failed to find font-family tag"),
)

/** R8 API-outline bridge Compose's AndroidResourceFontLoaderHelper uses for `Resources.getFont`. */
private object ComposeGetFontBridgeFingerprint : Fingerprint(
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf("Landroid/content/res/Resources;", "I"),
    filters = listOf(methodCall(smali = "Landroid/content/res/Resources;->getFont(I)Landroid/graphics/Typeface;")),
)

private val mbenPatchesSettingsResourcePatch = resourcePatch {
    execute {
        document("res/values/styles.xml").use { doc ->
            val styles = doc.getElementsByTagName("style")
            val patched = (0 until styles.length).map { styles.item(it) as Element }
                .filter { it.getAttribute("name") in APP_THEMES }
                .onEach { style ->
                    style.appendChild(
                        doc.createElement("item").apply {
                            setAttribute("name", "android:forceDarkAllowed")
                            textContent = "true"
                        },
                    )
                }
            if (patched.size != APP_THEMES.size) throw PatchException("App themes not found: $APP_THEMES")
        }

        // Force-dark maps lightness L to 110 - L, so white lands on #1B1B1B, not black. Night copies of
        // the app's surface whites set to black: force-dark keeps dark backgrounds and lightens dark
        // text, so `white_four` text on pink buttons stays white. Strokes/dividers (gray_100,
        // bg_complaint_cell2) keep their light value so force-dark leaves them visible.
        document("res/values-night/colors.xml").use { doc ->
            AMOLED_COLORS.forEach { name ->
                doc.documentElement.appendChild(
                    doc.createElement("color").apply {
                        setAttribute("name", name)
                        textContent = "#ff000000"
                    },
                )
            }
        }

        // Login v2's whole background is a mint→white radial gradient that force-dark leaves light;
        // a night variant gives it the AMOLED black the other screens get.
        get("res/drawable-night/login_background.xml").apply { parentFile.mkdirs() }.writeText(
            """
                <?xml version="1.0" encoding="utf-8"?>
                <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
                    <solid android:color="#000000" />
                </shape>
            """.trimIndent(),
        )

        // Empty column under the cache section; the extension fills it at runtime. Tagged rather
        // than given an id so no new resource id is needed (DataBinding ignores non-binding tags).
        // layout-ar is a separate copy Arabic users get, so it needs the placeholder too.
        listOf("res/layout/activity_settings.xml", "res/layout-ar/activity_settings.xml")
            .filter { get(it).exists() }
            .forEach { path -> document(path).use { it.appendPlaceholder("mben_patches_section", "@id/settingsCacheButton") } }

        // WIN 3.2.1 has no way into Settings, so the Menu tab gets a "Mben patches" card under its list.
        document("res/layout/fragment_menu.xml").use { doc ->
            val list = doc.getElementsByTagName("androidx.recyclerview.widget.RecyclerView").item(0) as? Element
                ?: throw PatchException("Menu list not found")
            doc.appendPlaceholder("mben_patches_menu", "@id/menu_list", list.parentNode as Element)
        }
    }
}

private fun org.w3c.dom.Document.appendPlaceholder(tag: String, below: String, parent: Element = documentElement) {
    parent.appendChild(
        createElement("LinearLayout").apply {
            setAttribute("android:tag", tag)
            setAttribute("android:orientation", "vertical")
            setAttribute("android:layout_width", "match_parent")
            setAttribute("android:layout_height", "wrap_content")
            setAttribute("app:layout_constraintStart_toStartOf", "parent")
            setAttribute("app:layout_constraintTop_toBottomOf", below)
        },
    )
}

@Suppress("unused")
val mbenPatchesSettingsPatch = bytecodePatch(
    name = "Mben Patches Settings",
    description = "Adds a \"Mben patches\" section to Settings with switches for a pure black " +
        "(AMOLED) theme and for using the system font instead of the app's fonts. Open it from the " +
        "\"Mben patches\" card at the bottom of the Menu tab or by long-pressing the app icon.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WIN)
    dependsOn(mbenPatchesSettingsResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Every app call to setDefaultNightMode (GuestActivity forces NO) gets the AMOLED override.
        fun nightModeCalls(method: Method) = method.implementation?.instructions?.withIndex()?.filter { (_, insn) ->
            insn.opcode == Opcode.INVOKE_STATIC &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.toString() == NIGHT_MODE
        }.orEmpty().map { it.index }

        // Collected first, patched afterwards: classDefForEach walks the immutable classes.
        val sites = buildList<Pair<ClassDef, Method>> {
            classDefForEach { classDef ->
                if (!classDef.type.startsWith("Lma/inwi/")) return@classDefForEach
                classDef.methods.forEach { if (nightModeCalls(it).isNotEmpty()) add(classDef to it) }
            }
        }
        if (sites.isEmpty()) throw PatchException("No setDefaultNightMode call found")
        sites.forEach { (classDef, method) ->
            val mutable = mutableClassDefBy(classDef).methods.first { MethodUtil.methodSignaturesMatch(it, method) }
            nightModeCalls(method).sortedDescending().forEach { index ->
                val register = (mutable.getInstruction(index) as FiveRegisterInstruction).registerC
                mutable.addInstructions(
                    index,
                    """
                        invoke-static {v$register}, $EXTENSION->nightMode(I)I
                        move-result v$register
                    """,
                )
            }
        }

        // Default is MODE_NIGHT_FOLLOW_SYSTEM (-1); the extension only overrides it when AMOLED is on.
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, -0x1
                invoke-static {v0}, $EXTENSION->nightMode(I)I
                move-result v0
                invoke-static {v0}, $NIGHT_MODE
                invoke-static {}, $EXTENSION->publishShortcut()V
            """,
        )

        // p1 is still the fragment's root view at index 0.
        MenuOnViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static {p1}, $EXTENSION->addMenuSection(Landroid/view/View;)V",
        )

        SettingsOnCreateFingerprint.method.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                .sortedDescending()
                .forEach { addInstruction(it, "invoke-static {p0}, $EXTENSION->addSettingsSection(Landroid/app/Activity;)V") }
        }

        // p3 = id, p5 = FontCallback, p6 = Handler; all above v15, hence the moves (.locals 13).
        ResourcesCompatLoadFontFingerprint.method.apply {
            val fontCallback = parameterTypes[5]
            addInstructionsWithLabels(
                0,
                """
                    move/from16 v1, p3
                    invoke-static {p1, v1}, $EXTENSION->systemFont(Landroid/content/res/Resources;I)Landroid/graphics/Typeface;
                    move-result-object v0
                    if-eqz v0, :original
                    move-object/from16 v1, p5
                    if-eqz v1, :done
                    move-object/from16 v2, p6
                    invoke-virtual {v1, v0, v2}, $fontCallback->callbackSuccessAsync(Landroid/graphics/Typeface;Landroid/os/Handler;)V
                    :done
                    return-object v0
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        ComposeGetFontBridgeFingerprint.let { fingerprint ->
            val index = fingerprint.instructionMatches.first().index
            val call = fingerprint.method.getInstruction(index) as FiveRegisterInstruction
            fingerprint.method.replaceInstruction(
                index,
                "invoke-static {v${call.registerC}, v${call.registerD}}, " +
                    "$EXTENSION->fontOr(Landroid/content/res/Resources;I)Landroid/graphics/Typeface;",
            )
        }
    }
}
