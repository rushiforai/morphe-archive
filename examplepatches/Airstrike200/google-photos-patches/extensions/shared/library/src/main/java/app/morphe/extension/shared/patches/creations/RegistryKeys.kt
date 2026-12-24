package app.morphe.extension.shared.patches.creations

/**
 * Evidence that a creation was saved: [key] is set in the registry and [fileName] still exists in
 * Pictures/Google Photos. [prefAliases] are other spellings of [key] accepted from preferences.
 */
internal data class SavedProof(val key: String, val prefAliases: List<String>, val fileName: String)

/** An export as the saved-creations registry records it. */
internal data class SavedExport(val itemKey: String, val uriKey: String?, val fileName: String)

/**
 * Keys of the saved-creations registry (SharedPreferences "morphe_saved_creations", boolean true
 * per key). Story/memory saves store the item key, "<key>_saved", the URI key and "file_<name>";
 * Made-For-You cards store "card_<id>" and the bare id.
 */
internal object RegistryKeys {
    const val PREFS_NAME = "morphe_saved_creations"
    private const val CARD_PREFIX = "card_"
    private const val FILE_PREFIX = "file_"
    private const val SAVED_SUFFIX = "_saved"
    private const val ITEM_PREFIX = "itm:"

    fun file(fileName: String): String = FILE_PREFIX + fileName

    fun cardKeys(cardId: String): List<String> = listOf(CARD_PREFIX + cardId, cardId)

    fun isCard(key: String): Boolean = key.startsWith(CARD_PREFIX)

    fun exportMemoryKeys(export: SavedExport): List<String> =
        listOfNotNull(export.itemKey, export.uriKey, file(export.fileName))

    fun exportPrefKeys(export: SavedExport): List<String> =
        listOfNotNull(
            export.itemKey,
            savedFlag(export.itemKey),
            export.uriKey,
            export.uriKey?.let(::savedFlag),
            file(export.fileName),
        )

    /** Keys that mark a creation as still being exported, so it must not show as saved. */
    fun savingKeys(itemKey: String, collage: String, animation: String): List<String> =
        listOf(itemKey, file(collage), file(animation))

    fun savedProofs(itemKey: String, collage: String, animation: String): List<SavedProof> =
        listOf(
            SavedProof(file(collage), emptyList(), collage),
            SavedProof(file(animation), emptyList(), animation),
            SavedProof(itemKey, listOf(savedFlag(itemKey)), collage),
        )

    /** Ids to mark SAVED in the Made-For-You mixin's state map, from the saved registry keys. */
    fun mfyStateIds(prefKeys: Collection<String>): List<String> = prefKeys.mapNotNull { key ->
        when {
            isCard(key) -> key.removePrefix(CARD_PREFIX)
            key.startsWith(ITEM_PREFIX) -> key
            else -> null
        }
    }

    /**
     * Registry keys a Made-For-You reset forgets: card keys, their bare ids, and known card ids.
     */
    fun mfyKeysToForget(prefKeys: Collection<String>, cardIds: Set<String>): Set<String> {
        val cards = prefKeys.filter(::isCard)
        return (cards +
                cards.map { it.removePrefix(CARD_PREFIX) } +
                prefKeys.filter(cardIds::contains))
            .toSet()
    }

    fun isStoryKey(key: String, cardIds: Set<String>): Boolean = !isCard(key) && key !in cardIds

    private fun savedFlag(key: String): String = key + SAVED_SUFFIX
}
