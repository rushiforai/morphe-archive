// ToolkitBindingsPatch finds these getters by name and replaces each body with the symbol it
// resolves in the patched APK, so the names and constant bodies are the contract.
@file:Suppress("FunctionOnlyReturningConstant", "TooManyFunctions", "FunctionMaxLength")

package app.morphe.extension.shared.patches.toolkit

/**
 * Photos' obfuscated symbols for the toolkit, resolved at patch time against the exact APK. Each
 * getter returns "" until the patch binds it; callers then fall back to [ToolkitMappings].
 */
object ToolkitBindings {
    @JvmStatic fun isPatchIncluded(): Boolean = false

    @JvmStatic fun getServiceLocatorClass(): String = ""

    @JvmStatic fun getServiceLocatorMethod(): String = ""

    @JvmStatic fun getTaskRunnerClass(): String = ""

    @JvmStatic fun getActionInterfaceClass(): String = ""

    @JvmStatic fun getCoreMediaLoaderClass(): String = ""

    @JvmStatic fun getFeaturesRequestClass(): String = ""

    /**
     * The classes that hold a ready-made features request in a static field, found in Photos' trash
     * code: `class:field` pairs, most likely first, joined by commas.
     */
    @JvmStatic fun getTrashFeaturesProviders(): String = ""

    @JvmStatic fun getKeysCollectionClass(): String = ""

    @JvmStatic fun getKeysCollectionMethod(): String = ""

    @JvmStatic fun getKeysCollectionBuilder(): String = ""

    @JvmStatic fun getLocalIdClass(): String = ""

    @JvmStatic fun getMoveToTrashSourceHelperClass(): String = ""

    @JvmStatic fun getMoveToTrashSourceHelperMethod(): String = ""

    @JvmStatic fun getMoveToTrashActionClass(): String = ""

    @JvmStatic fun getMoveToTrashActionMethod(): String = ""

    @JvmStatic fun getArchiveUndoActionClass(): String = ""

    @JvmStatic fun getArchiveServiceClass(): String = ""

    @JvmStatic fun getArchiveServiceMethod(): String = ""

    @JvmStatic fun getAddMediaToAlbumBuilderClass(): String = ""

    @JvmStatic fun getGlideSingletonClass(): String = ""

    @JvmStatic fun getManualBackupSchedulerClass(): String = ""

    @JvmStatic fun getManualBackupStartMethod(): String = ""

    @JvmStatic fun getManualBackupCancelMethod(): String = ""

    @JvmStatic fun getManualBackupOptionsClass(): String = ""

    @JvmStatic fun getManualBackupPriorityClass(): String = ""

    @JvmStatic fun getManualBackupCancellationClass(): String = ""

    @JvmStatic fun getDedupKeyClass(): String = ""

    @JvmStatic fun getDedupKeyFactoryMethod(): String = ""

    /** [bound] first when the patch bound it, then the fallbacks; blanks and repeats dropped. */
    @JvmStatic
    fun candidates(bound: String?, vararg fallbacks: String?): List<String> =
        candidates(bound, fallbacks.toList())

    @JvmStatic
    fun candidates(bound: String?, fallbacks: List<String?>): List<String> =
        (listOf(bound) + fallbacks).mapNotNull { it?.ifEmpty { null } }.distinct()

    /**
     * The `(class, field)` pairs of a bound `class:field,class:field` list, in order, then the
     * fallbacks. Blank or malformed entries and repeats are dropped.
     */
    @JvmStatic
    fun providerCandidates(
        bound: String,
        fallbacks: List<Pair<String, String>>,
    ): List<Pair<String, String>> {
        val parsed =
            bound.split(',').mapNotNull { entry ->
                val parts = entry.trim().split(':')
                if (parts.size == 2 && parts[0].isNotEmpty() && parts[1].isNotEmpty()) {
                    parts[0] to parts[1]
                } else {
                    null
                }
            }
        return (parsed + fallbacks).distinct()
    }

    /** The bound `(class, member)` pair first when both halves are bound, then the fallbacks. */
    @JvmStatic
    fun pairCandidates(
        boundClass: String,
        boundMember: String,
        fallbacks: List<Pair<String, String>>,
    ): List<Pair<String, String>> {
        val bound =
            (boundClass to boundMember).takeIf {
                boundClass.isNotEmpty() && boundMember.isNotEmpty()
            }
        return (listOfNotNull(bound) + fallbacks).distinct()
    }
}
