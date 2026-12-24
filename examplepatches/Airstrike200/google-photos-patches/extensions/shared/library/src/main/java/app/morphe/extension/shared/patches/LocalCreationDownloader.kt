package app.morphe.extension.shared.patches

import android.content.Context
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.creations.AuthTokens
import app.morphe.extension.shared.patches.creations.BoundNames
import app.morphe.extension.shared.patches.creations.CreationBindings
import app.morphe.extension.shared.patches.creations.CreationContext
import app.morphe.extension.shared.patches.creations.CreationExporter
import app.morphe.extension.shared.patches.creations.CreationRegistry
import app.morphe.extension.shared.patches.creations.CreationStatus
import app.morphe.extension.shared.patches.creations.FlowMethods
import app.morphe.extension.shared.patches.creations.GlideFiles
import app.morphe.extension.shared.patches.creations.MediaUriResolver
import app.morphe.extension.shared.patches.creations.MfyCards
import app.morphe.extension.shared.patches.creations.StatusSymbol
import app.morphe.extension.shared.patches.creations.StorySaves
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings

/**
 * Saves memory collages and Made-For-You creations to Pictures/Google Photos instead of Google's
 * cloud, where Photos backs them up under the Pixel storage exemption, and keeps their Save buttons
 * hidden once saved. CreationDownloaderPatch and DCIMAndBackupControlPatch call these hooks.
 */
// Every function is a JVM entry point: patches and settings call them, and patches look up and
// rewrite the constant getBound*/is*Included bodies by name.
@Suppress("TooManyFunctions", "FunctionOnlyReturningConstant", "FunctionMaxLength")
object LocalCreationDownloader {
    // MediaStore bucket id of DCIM/Camera: the lower-cased path's String.hashCode().
    private const val CAMERA_BUCKET_ID = -1_739_773_001

    private val bindings =
        CreationBindings(
            statusInterfaceClasses =
                ToolkitBindings.candidates(
                    getBoundStatusInterfaceClass(),
                    "tac",
                    "ssf",
                    "slm",
                    "soc",
                ),
            savedStatus =
                StatusSymbol(
                    ToolkitBindings.candidates(
                        getBoundSavedStatusClass(),
                        "tab",
                        "sse",
                        "sob",
                        "sll",
                    ),
                    BoundNames.nameOr(getBoundSavedStatusField(), "a"),
                ),
            savingStatus =
                StatusSymbol(
                    ToolkitBindings.candidates(
                        getBoundSavingStatusClass(),
                        "taa",
                        "ssd",
                        "soa",
                        "slk",
                    ),
                    BoundNames.nameOr(getBoundSavingStatusField(), "a"),
                ),
            tileStatusField = getBoundTileStatusField(),
            tileCtorFields =
                BoundNames.fieldOrder(
                    getBoundTileCtorFields(),
                    listOf("a", "b", "c", "h", "d", "e", "f", "g"),
                ),
            stateWrapperCtorFields =
                BoundNames.fieldOrder(getBoundStateWrapperCtorFields(), listOf("d", "a", "b", "c")),
            mixinStateFlowField = getBoundMfyMixinStateFlowField(),
            mixinPendingMapField = getBoundMfyMixinPendingMapField(),
            stateFlow = FlowMethods(getBoundStateFlowGetMethod(), getBoundStateFlowSetMethod()),
            presenterStateFlowField = getBoundPresenterStateFlowField(),
            presenterRefreshMethod = getBoundPresenterRefreshMethod(),
            presenterPendingSetField = getBoundPresenterPendingSetField(),
            presenterSavedSetField = getBoundPresenterSavedSetField(),
            serviceLocatorClasses =
                ToolkitBindings.candidates(ToolkitBindings.getServiceLocatorClass()),
            serviceLocatorMethods =
                ToolkitBindings.candidates(
                    ToolkitBindings.getServiceLocatorMethod(),
                    "e",
                    "i",
                    "b",
                ),
            mediaUriProviderClasses = ToolkitBindings.candidates(getBoundMediaUriProviderClass()),
            qualityEnumClasses = ToolkitBindings.candidates(getBoundQualityEnumClass()),
            qualityOriginalField = BoundNames.nameOrAbsent(getBoundQualityOriginalField()),
            glideClasses =
                ToolkitBindings.candidates(
                    ToolkitBindings.getGlideSingletonClass(),
                    "mdm",
                    "com.bumptech.glide.Glide",
                ),
        )
    private val status = CreationStatus(bindings)
    private val exporter = CreationExporter(MediaUriResolver(bindings), GlideFiles(bindings))
    private val mfyCards = MfyCards(bindings, status, exporter)
    private val storySaves = StorySaves(exporter)

    @JvmStatic fun isPatchIncluded(): Boolean = false

    @JvmStatic fun isDcimControlIncluded(): Boolean = false

    /** SaveCreationMixin (akxr) save hook; false lets Photos save to the cloud as usual. */
    @JvmStatic
    fun onSaveRequested(saveCreationMixin: Any?, mediaList: Any?): Boolean {
        if (saveCreationMixin == null || mediaList == null) {
            return false
        }
        return runCatching { storySaves.onSaveRequested(saveCreationMixin, mediaList) }
            .onFailure { Logger.printException({ "Error during onSaveRequested" }, it) }
            .getOrDefault(false)
    }

    /** SaveCreationMixin "is saved" hook: true hides the story's Save button. */
    @JvmStatic
    fun isCreationSaved(mediaItem: Any?): Boolean =
        mediaItem != null && CreationRegistry.isCreationSaved(mediaItem)

    /** MFYCreationMixin (qkq) save hook; true means the save was handled here. */
    @JvmStatic
    fun onMfySaveRequested(mfyMixin: Any?, mediaItem: Any?, id: String?): Boolean {
        if (mfyMixin == null || mediaItem == null) {
            return false
        }
        return runCatching { mfyCards.onSaveRequested(mfyMixin, mediaItem, id) }
            .onFailure { Logger.printException({ "Error during onMfySaveRequested" }, it) }
            .getOrDefault(false)
    }

    @JvmStatic
    fun onMfyMixinBound(mfyMixin: Any?) {
        mfyMixin?.let(mfyCards::onMixinBound)
    }

    /** MFYSectionDelegate (snn) card hook: true drops an already saved card from the carousel. */
    @JvmStatic
    fun shouldFilterMfyCard(presenter: Any?, cardId: String?, mediaItem: Any?): Boolean =
        mfyCards.shouldFilter(presenter, cardId, mediaItem)

    /** Create-tab status update guard; see [CreationStatus.safeStatus]. */
    @JvmStatic fun safeSlm(candidate: Any?, skm: Any?): Any? = status.safeStatus(candidate, skm)

    @JvmStatic fun resolveBucketId(bucketId: Int?): Int? = bucketId ?: CAMERA_BUCKET_ID

    @JvmStatic fun resolveBucketIdInt(bucketId: Int?): Int = bucketId ?: CAMERA_BUCKET_ID

    @JvmStatic
    fun getAuthToken(context: Context?, preferredAccountName: String?): String? =
        AuthTokens.get(context, preferredAccountName)

    @JvmStatic
    fun invalidateAuthToken(context: Context?, token: String?) {
        AuthTokens.invalidate(context, token)
    }

    @JvmStatic
    @Synchronized
    fun clearMfySavedRegistry(context: Context?) {
        mfyCards.clear(applicationContext(context))
    }

    @JvmStatic
    @Synchronized
    fun clearStorySavedRegistry(context: Context?) {
        CreationRegistry.clearStory(applicationContext(context))
        Logger.printInfo { "Cleared Story saved creations registry" }
    }

    private fun applicationContext(context: Context?): Context? =
        context?.applicationContext ?: CreationContext.application()

    // Rewritten by CreationDownloaderPatch via returnEarly; the defaults are current builds' names.
    @JvmStatic private fun getBoundStatusInterfaceClass(): String = ""

    @JvmStatic private fun getBoundSavedStatusClass(): String = ""

    @JvmStatic private fun getBoundSavedStatusField(): String = "a"

    @JvmStatic private fun getBoundSavingStatusClass(): String = ""

    @JvmStatic private fun getBoundSavingStatusField(): String = "a"

    @JvmStatic private fun getBoundTileStatusField(): String = "f"

    @JvmStatic private fun getBoundTileCtorFields(): String = ""

    @JvmStatic private fun getBoundStateWrapperCtorFields(): String = ""

    @JvmStatic private fun getBoundMfyMixinStateFlowField(): String = "b"

    @JvmStatic private fun getBoundMfyMixinPendingMapField(): String = "d"

    @JvmStatic private fun getBoundStateFlowGetMethod(): String = "e"

    @JvmStatic private fun getBoundStateFlowSetMethod(): String = "f"

    @JvmStatic private fun getBoundPresenterStateFlowField(): String = "m"

    @JvmStatic private fun getBoundPresenterRefreshMethod(): String = "l"

    @JvmStatic private fun getBoundPresenterPendingSetField(): String = "E"

    @JvmStatic private fun getBoundPresenterSavedSetField(): String = "j"

    @JvmStatic private fun getBoundMediaUriProviderClass(): String = ""

    @JvmStatic private fun getBoundQualityEnumClass(): String = ""

    @JvmStatic private fun getBoundQualityOriginalField(): String = "d"
}
