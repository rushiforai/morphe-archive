package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val PACKS_CLASS = "Lapp/template/extension/waze/ThemePacks;"
private const val BUTTON_CLASS = "Lapp/template/extension/waze/ThemePackStoreButton;"
private const val ACTIVITY = "app.template.extension.waze.ThemePacksActivity"

private const val WEB_VIEW = "Lcom/waze/sharedui/web/WazeWebView;"
private const val VIEW_MODEL = "Lcom/waze/copilot/presentation/CopilotMarketplaceViewModel;"

/**
 * Asks the server to describe a car, a mood and a voice. The server refuses if the items are not
 * available in the user's country. The last parameter is Kotlin's Continuation.
 */
internal object DescribeItemsFingerprint : Fingerprint(
    isStatic = false,
    returnType = OBJECT,
    parameters = listOf(STRING, STRING, STRING, "L"),
    strings = listOf("failed to get copilot assets: error="),
)

/** Kotlin's Continuation, which every suspend function has as its last parameter. */
private fun continuation() = DescribeItemsFingerprint.originalMethod.typeList.last()

/** The class that downloads the items. */
private object DownloaderFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("downloader", "resolutionSuffixProvider"),
)

/**
 * Downloads the ZIP file of an item from the first parameter to the second one.
 */
internal object DownloadItemFingerprint : Fingerprint(
    definingClass = { DownloaderFingerprint.originalClassDef.type },
    isStatic = false,
    returnType = OBJECT,
    parameters = listOf(STRING, STRING, "L"),
    custom = { method, _ -> method.typeList.last() == continuation() },
)

/** The screen with the theme pages. */
private object ThemeFragmentFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(),
    strings = listOf("CopilotMarketplaceFragment"),
)

/**
 * Creates the view of the theme pages.
 */
internal object CreateThemeWebViewFingerprint : Fingerprint(
    definingClass = { ThemeFragmentFingerprint.originalClassDef.type },
    isStatic = true,
    returnType = WEB_VIEW,
    parameters = listOf("L", STRING, "Landroid/content/Context;"),
)

/** Uses the repository of the items. */
private object RepositoryUserFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("copilotRepository", "downloadCopilotMetadataAndAssetsUseCase"),
)

/** Downloads items and uses them. */
private object SelectItemsFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf(
        "downloadCopilotMetadataAndAssetsUseCase",
        "resetToDefaultCopilotAssetsUseCase",
    ),
    custom = { _, classDef ->
        classDef.methods.any {
            it.returnType == OBJECT && it.typeList == listOf(LIST, STRING, continuation())
        }
    },
)

/** Tells which items are in use. */
private object ItemsInUseFingerprint : Fingerprint(
    returnType = { dataClass("CopilotUserSelections", "carId").type },
    parameters = listOf("Z"),
)

/** The names that the extension needs to save and restore themes. */
internal fun themeNames(): Map<String, String> {
    val continuation = continuation()
    val result = classWithStrings("Success(") { type ->
        type.methods.any { it.isStatic && it.returnType == "Ljava/lang/Throwable;" }
    }
    val failure = classWithStrings("Failure(") { type ->
        type.type != result.type && type.fields.any { it.type == "Ljava/lang/Throwable;" }
    }
    val suspended = classWithStrings("COROUTINE_SUSPENDED", "UNDECIDED", "RESUMED")
    val repository = classDefBy(
        RepositoryUserFingerprint.originalMethod.typeOfParameter("copilotRepository")
    )
    val select = SelectItemsFingerprint.originalClassDef
    val selection = dataClass("CopilotSelection", "type")
    val voice = dataClass("VoiceAsset", "id")
    val viewModel = classDefBy(VIEW_MODEL)

    return mapOf(
        "Continuation" to continuation.className,
        "Suspended" to suspended.type.className,
        "Suspended.INSTANCE" to suspended.enumConstant("COROUTINE_SUSPENDED").name,
        "Result" to result.type.className,
        "Result.box" to result.method(result.type, OBJECT, isStatic = true).name,
        "Result.unbox" to result.method(OBJECT).name,
        "Result.failure" to result.method("Ljava/lang/Throwable;", OBJECT, isStatic = true).name,
        "Failure" to failure.type.className,
        "Source.describe" to DescribeItemsFingerprint.originalMethod.name,
        "Repository" to repository.type.className,
        "Repository.describe" to repository.method(OBJECT, STRING, STRING, STRING, continuation).name,
        "SelectionType" to selection.field("type").type.className,
        "SelectionOperation" to selection.field("operation").type.className,
        "SelectItems" to select.type.className,
        "SelectItems.run" to select.method(OBJECT, LIST, STRING, continuation).name,
        "ItemsInUse" to ItemsInUseFingerprint.originalClassDef.type.className,
        "ItemsInUse.get" to ItemsInUseFingerprint.originalMethod.name,
        "VoiceType" to voice.field("voiceType").type.className,
        "ThemeFragment.viewModel" to ThemeFragmentFingerprint.originalClassDef.method(VIEW_MODEL).name,
        "ThemeViewModel.state" to viewModel.method(stateFlow()).name,
    ) +
        selection.namesToConstruct("type", "operation", "assetId") +
        voice.namesToConstruct(
            "id", "version", "name", "description", "lang", "locale", "downloadable", "preview",
            "voiceType", "isFallback"
        ) +
        dataClass("CarAsset", "id").namesToConstruct("id", "name", "car3DInfo", "downloadable", "preview") +
        dataClass("MapCar3DInfo", "hasNormalTexture").namesToConstruct(
            "hasNormalTexture", "hasTaxiTexture", "hasShareTexture", "scale", "lighting"
        ) +
        dataClass("MapCar3DLighting", "ambientIntensity")
            .namesToConstruct("ambientIntensity", "diffuseIntensity") +
        dataClass("MoodAsset", "id")
            .namesToConstruct("id", "name", "downloadable", "preview", "isHidden", "isAds") +
        dataClass("AssetDownloadable", "lastChangedTimeStampSec")
            .namesToConstruct("lastChangedTimeStampSec", "assetZipUrl") +
        dataClass("AssetPreview", "previewImageUrl").namesToConstruct("previewImageUrl") +
        dataClass("CopilotAssetsMetaData", "carResult")
            .namesToConstruct("carResult", "moodResult", "voiceResult") +
        dataClass("CopilotUserSelections", "carId").names("carId", "moodId", "voiceId") +
        dataClass("MarketplaceUiState", "headerState").names("headerState") +
        dataClass("CopilotHeaderState", "title").names("title")
}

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
        addNames(themeNames())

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
