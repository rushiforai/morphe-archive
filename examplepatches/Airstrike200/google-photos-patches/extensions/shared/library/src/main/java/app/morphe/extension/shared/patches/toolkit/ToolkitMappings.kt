package app.morphe.extension.shared.patches.toolkit

/** Obfuscated Photos class names from past builds, tried in order; the first that loads is used. */
object ToolkitMappings {
    const val SERVICE_LOCATOR_METHOD = "e"

    @JvmField val SERVICE_LOCATOR_CLASSES = listOf("cehd", "cdhf", "cbyf", "bzoq", "bxoe")

    @JvmField
    val TASK_RUNNER_CLASSES = listOf("bcpr", "bsyv", "bztw", "cbsq", "cagl", "cant", "bxue")

    /** `(factoryClass, factoryMethod)`. */
    @JvmField
    val KEYS_COLLECTION_FACTORIES =
        listOf("qhs" to "f", "pti" to "f", "pyk" to "f", "pvv" to "f", "pzv" to "f", "num" to "f")

    @JvmField val KEYS_COLLECTION_BUILDERS = listOf("qhr", "pth", "pyj", "pvu", "pzu", "nul")

    @JvmField val CORE_MEDIA_LOADER_CLASSES = listOf("zgu", "yrq", "yul", "yxq", "zap", "wrl")

    @JvmField val FEATURES_REQUEST_CLASSES = listOf("zex", "yqf", "ytc", "yyr", "wqb", "yvp")

    /**
     * Photos' move-to-trash provider (`AllMoveToTrash`), whose public static `a` is the features
     * request its trash call needs loaded on every media item.
     */
    @JvmField val TRASH_PROVIDER_CLASSES = listOf("pte")

    @JvmField val MOVE_TO_TRASH_ACTION_CLASSES = listOf("bmpy", "bglr", "bfsn", "bfjt", "bjir")

    @JvmField
    val TRASH_SOURCE_HELPER_CLASSES = listOf("udm", "ttk", "trf", "two", "rom", "tpk", "trn")

    @JvmField val LOCAL_ID_CLASSES = listOf("ajzv", "ajxa", "akch", "ahnr")

    @JvmField val MEDIA_ID_CLASSES = listOf("ahnj", "ahed", "ahdy")

    @JvmField val MEDIA_ID_COLLECTION_CLASSES = listOf("pfr", "pda", "pgw", "nbw")

    @JvmField
    val GLIDE_SINGLETON_CLASSES = arrayOf("mpa", "mez", "mdm", "mil", "khc", "mgg", "mkp", "kjo")

    const val UNDO_TASK = "com.google.android.apps.photos.undoaction.MediaUndoActionTask"
    const val ARCHIVE_TASK = "com.google.android.apps.photos.archive.ArchiveTask"
    const val FAVORITES_TASK = "com.google.android.apps.photos.favorites.FavoritesTask"
    const val ADD_TO_ALBUM_TASK = "com.google.android.apps.photos.album.tasks.AddMediaToAlbumTask"

    @JvmField val ARCHIVE_UNDO_ACTION_CLASSES = listOf("shn", "rxq", "rvh", "rzl", "ptf")

    @JvmField val ARCHIVE_SERVICE_CLASSES = listOf("shd", "scm", "rvd", "rsr", "psu")

    @JvmField
    val ADD_MEDIA_TO_ALBUM_BUILDER_CLASSES = listOf("pdd", "orw", "otz", "orn", "ovo", "mtl", "mqw")
}
