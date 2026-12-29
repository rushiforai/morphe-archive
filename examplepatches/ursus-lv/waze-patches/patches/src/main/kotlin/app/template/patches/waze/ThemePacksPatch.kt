package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val PACKS_CLASS = "Lapp/template/extension/waze/ThemePacks;"
private const val BUTTON_CLASS = "Lapp/template/extension/waze/ThemePackStoreButton;"
private const val ACTIVITY = "app.template.extension.waze.ThemePacksActivity"

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"

/** Kotlin's Continuation. */
private const val CONTINUATION = "Lg/d/e;"

private const val WEB_VIEW = "Lcom/waze/sharedui/web/WazeWebView;"
private const val THEME_FRAGMENT = "Lcom/waze/copilot/presentation/n;"

private val COMPATIBILITY_WAZE = Compatibility(
    name = "Waze",
    packageName = "com.waze",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x34CCFF,
    // The class names used here are minified, so other versions need to be checked first.
    targets = listOf(AppTarget(version = "5.29.5.0"))
)

/**
 * Asks the server to describe a car, a mood and a voice. The server refuses if the items are not
 * available in the user's country.
 */
internal object DescribeItemsFingerprint : Fingerprint(
    definingClass = "Lcom/waze/copilot/data/a/f;",
    name = "a",
    returnType = OBJECT,
    parameters = listOf(STRING, STRING, STRING, CONTINUATION),
)

/**
 * Downloads the ZIP file of an item from the first parameter to the second one.
 */
internal object DownloadItemFingerprint : Fingerprint(
    definingClass = "Lcom/waze/copilot/data/x;",
    name = "k",
    returnType = OBJECT,
    parameters = listOf(STRING, STRING, CONTINUATION),
)

/**
 * Creates the view of the theme pages.
 */
internal object CreateThemeWebViewFingerprint : Fingerprint(
    definingClass = THEME_FRAGMENT,
    name = "i",
    returnType = WEB_VIEW,
    parameters = listOf(THEME_FRAGMENT, STRING, "Landroid/content/Context;"),
)

/**
 * Adds the page with the saved packs. It sets its own theme.
 */
private val themePacksManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                manifest.createElement("activity").apply {
                    setAttribute("android:name", ACTIVITY)
                    setAttribute("android:exported", "false")
                }
            )
        }
    }
}

@Suppress("unused")
val themePacksPatch = patch(
    name = "Save themes",
    description = "Needs \"Patch settings\", which is added automatically if it is not selected.\n\n" +
        "Adds a \"Store theme\" button to the theme pages, which saves every car, mood and " +
        "voice of a theme to a file. The \"Themes Customization\" page in \"Ursus patch settings\" restores them " +
        "without a check of the location.",
    default = true
) {
    category("Themes & map styles")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(patchSettingsPatch, themePacksManifestPatch)

    extendWith("extensions/extension.mpe")

    execute {
        DescribeItemsFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1, p2, p3, p4 }, $PACKS_CLASS->describe($OBJECT$STRING$STRING$STRING$OBJECT)$OBJECT
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                :original
                nop
            """
        )

        DownloadItemFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2, p3 }, $PACKS_CLASS->download($STRING$STRING$OBJECT)$OBJECT
                move-result-object v0
                if-eqz v0, :original
                return-object v0
                :original
                nop
            """
        )

        CreateThemeWebViewFingerprint.method.apply {
            val (index, instruction) = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .singleOrNull()
                ?: throw PatchException("Could not find where Waze creates the theme page")
            val view = (instruction as OneRegisterInstruction).registerA
            addInstruction(
                index,
                "invoke-static { v$view, p0 }, " +
                    "$BUTTON_CLASS->add(Landroid/widget/FrameLayout;$OBJECT)V"
            )
        }
    }
}
