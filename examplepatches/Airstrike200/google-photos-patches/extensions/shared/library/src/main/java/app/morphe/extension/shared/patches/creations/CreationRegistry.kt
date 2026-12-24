package app.morphe.extension.shared.patches.creations

import android.content.Context
import android.content.SharedPreferences
import app.morphe.extension.shared.Logger
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

/**
 * Which creations were saved locally. Preferences make it permanent, so the Save button stays
 * hidden after the local file is backed up and deleted; memory caches what was read.
 */
internal object CreationRegistry {
    private val savedKeys: MutableSet<String> = Collections.synchronizedSet(HashSet())
    private val savingKeys: MutableSet<String> = Collections.synchronizedSet(HashSet())
    private val cardMedia = ConcurrentHashMap<String, Any>()

    fun rememberCardMedia(cardId: String, mediaItem: Any) {
        cardMedia[cardId] = mediaItem
    }

    fun markSaving(keys: Set<String>) {
        savingKeys.addAll(keys)
    }

    fun finishSaving(keys: Set<String>) {
        savingKeys.removeAll(keys)
    }

    fun isCreationSaved(mediaItem: Any): Boolean =
        runCatching { isSaved(mediaItem) }
            .onFailure { Logger.printInfo { "Error in isCreationSaved: $it" } }
            .getOrDefault(false)

    fun isCardSaved(cardId: String): Boolean {
        val keys = RegistryKeys.cardKeys(cardId)
        if (keys.any(savedKeys::contains)) {
            return true
        }
        val prefs = CreationContext.application()?.let(::prefs)
        val saved = prefs != null && keys.any { prefs.getBoolean(it, false) }
        if (saved) {
            savedKeys.addAll(keys)
        }
        return saved
    }

    fun recordCardSaved(cardId: String) {
        val keys = RegistryKeys.cardKeys(cardId)
        savedKeys.addAll(keys)
        CreationContext.application()?.let { context -> runCatching { putAll(context, keys) } }
    }

    fun recordExport(context: Context, export: SavedExport) {
        savedKeys.addAll(RegistryKeys.exportMemoryKeys(export))
        runCatching { putAll(context.applicationContext, RegistryKeys.exportPrefKeys(export)) }
    }

    fun savedPrefKeys(context: Context): Set<String> = prefs(context).all.keys

    fun clearMfy(context: Context?) {
        val cardIds = cardMedia.keys.toSet()
        val prefs = context?.let(::prefs)
        val forget = RegistryKeys.mfyKeysToForget(prefs?.all?.keys.orEmpty(), cardIds)
        prefs?.let { removeAll(it, forget) }
        savedKeys.removeAll(forget + cardIds)
        savedKeys.removeIf(RegistryKeys::isCard)
        cardMedia.clear()
    }

    fun clearStory(context: Context?) {
        val cardIds = cardMedia.keys.toSet()
        context?.let(::prefs)?.let { prefs ->
            removeAll(prefs, prefs.all.keys.filter { RegistryKeys.isStoryKey(it, cardIds) })
        }
        savedKeys.removeIf { RegistryKeys.isStoryKey(it, cardIds) }
    }

    private fun isSaved(mediaItem: Any): Boolean {
        val itemKey = MediaItemProbe.itemKey(mediaItem)
        val time = MediaItemProbe.creationTime(mediaItem)
        val collage = CreationNaming.fileName(time, CreationKind.COLLAGE)
        val animation = CreationNaming.fileName(time, CreationKind.ANIMATION)
        val proofs = RegistryKeys.savedProofs(itemKey, collage, animation)
        return RegistryKeys.savingKeys(itemKey, collage, animation).none(savingKeys::contains) &&
            (provenInMemory(proofs) || provenInPrefs(proofs))
    }

    private fun provenInMemory(proofs: List<SavedProof>): Boolean = proofs.any {
        it.key in savedKeys && PhotosFolder.file(it.fileName).exists()
    }

    private fun provenInPrefs(proofs: List<SavedProof>): Boolean {
        val prefs = CreationContext.application()?.let(::prefs) ?: return false
        val proof = proofs.firstOrNull { candidate ->
            (listOf(candidate.key) + candidate.prefAliases).any { prefs.getBoolean(it, false) } &&
                PhotosFolder.file(candidate.fileName).exists()
        }
        proof?.let { savedKeys.add(it.key) }
        return proof != null
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(RegistryKeys.PREFS_NAME, Context.MODE_PRIVATE)

    private fun putAll(context: Context, keys: List<String>) {
        val editor = prefs(context).edit()
        keys.forEach { editor.putBoolean(it, true) }
        editor.commit()
    }

    private fun removeAll(prefs: SharedPreferences, keys: Collection<String>) {
        val editor = prefs.edit()
        keys.forEach { editor.remove(it) }
        editor.commit()
    }
}
