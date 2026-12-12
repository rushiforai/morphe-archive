package app.morphe.extension.shared.patches.creations

import java.lang.reflect.Field
import java.lang.reflect.Method

/** Reads the capture time and a stable key off Photos' obfuscated media items (_1846 / bwel). */
internal object MediaItemProbe {
    private const val MIN_DEDUP_LENGTH = 5
    private const val NO_ID = -1L
    private val TIMESTAMP_TYPES = setOf("bwol", "bwze")

    /** The source media's capture time; the current time when the item has none. */
    fun creationTime(mediaItem: Any): CreationTime {
        val now = System.currentTimeMillis()
        return fromTimestampGetter(mediaItem, now)
            ?: mediaItem.javaClass.methods
                .asSequence()
                .filter { it.parameterTypes.isEmpty() }
                .firstNotNullOfOrNull { method -> fromGetter(mediaItem, method, now) }
            ?: CreationTime(now, null)
    }

    fun itemKey(mediaItem: Any): String =
        idKey(mediaItem)
            ?: dedupKey(mediaItem)
            ?: runCatching { MediaText.itemKeyIn(mediaItem.toString()) }.getOrNull()
            ?: getterKey(mediaItem)
            ?: mediaItem.javaClass.declaredFields.asSequence().firstNotNullOfOrNull { field ->
                runCatching { fieldKey(mediaItem, field) }.getOrNull()
            }
            ?: MediaText.hashKey("item_", mediaItem.toString())

    // bwep.h() returns the bwol timestamp model in current builds.
    private fun fromTimestampGetter(mediaItem: Any, now: Long): CreationTime? =
        runCatching { mediaItem.javaClass.getMethod("h").invoke(mediaItem) }
            .getOrNull()
            ?.let { stamp -> fromTimestamp(stamp, now) }

    private fun fromGetter(mediaItem: Any, method: Method, now: Long): CreationTime? {
        val returned = method.returnType
        return when {
            isTimestampType(returned.simpleName) ->
                runCatching { method.invoke(mediaItem) }
                    .getOrNull()
                    ?.let { stamp -> fromTimestamp(stamp, now) }
            isLong(returned) && MediaText.isTimeName(method.name) ->
                runCatching { (method.invoke(mediaItem) as? Number)?.toLong() }
                    .getOrNull()
                    ?.takeIf { CreationNaming.isPlausible(it, now) }
                    ?.let { CreationTime(it, null) }
            else -> null
        }
    }

    // bwol: field e is the UTC time, field f the offset, a() the wall-clock time.
    private fun fromTimestamp(stamp: Any, now: Long): CreationTime? {
        val offset = longField(stamp, "f")?.takeIf { it != 0L }
        val utc = longField(stamp, "e") ?: 0L
        return if (CreationNaming.isPlausible(utc, now)) {
            CreationTime(utc, offset)
        } else {
            runCatching { (stamp.javaClass.getMethod("a").invoke(stamp) as? Number)?.toLong() }
                .getOrNull()
                ?.takeIf { CreationNaming.isPlausible(it, now) }
                ?.let { CreationTime(it, offset) }
        }
    }

    private fun longField(target: Any, name: String): Long? =
        runCatching {
                val field = target.javaClass.getDeclaredField(name)
                field.isAccessible = true
                field.getLong(target)
            }
            .getOrNull()

    private fun idKey(mediaItem: Any): String? =
        runCatching {
                val method = mediaItem.javaClass.getMethod("e")
                if (isLong(method.returnType)) {
                    (method.invoke(mediaItem) as? Number)
                        ?.toLong()
                        ?.takeIf { it != 0L && it != NO_ID }
                        ?.let { "id_$it" }
                } else {
                    null
                }
            }
            .getOrNull()

    // f() returns the DedupKey / BurstIdentifier model.
    private fun dedupKey(mediaItem: Any): String? =
        runCatching { mediaItem.javaClass.getMethod("f").invoke(mediaItem)?.toString() }
            .getOrNull()
            ?.takeIf { it.length > MIN_DEDUP_LENGTH }
            ?.let { "dedup_" + CreationNaming.sanitizeFileName(it) }

    private fun getterKey(mediaItem: Any): String? =
        mediaItem.javaClass.methods
            .asSequence()
            .filter { it.parameterTypes.isEmpty() && it.returnType == String::class.java }
            .filter { MediaText.isKeyName(it.name) || it.name.equals("i", ignoreCase = true) }
            .firstNotNullOfOrNull { method ->
                runCatching { method.invoke(mediaItem) as? String }
                    .getOrNull()
                    ?.takeIf(MediaText::isUsableKey)
            }

    private fun fieldKey(mediaItem: Any, field: Field): String? =
        when {
            field.type == String::class.java && MediaText.isKeyName(field.name) -> {
                field.isAccessible = true
                (field.get(mediaItem) as? String)?.takeIf(MediaText::isUsableKey)
            }
            field.type == Long::class.javaPrimitiveType -> {
                field.isAccessible = true
                field.getLong(mediaItem).takeIf { it > 0 }?.let { "id_$it" }
            }
            else -> {
                null
            }
        }

    // Photos' timestamp model, bwol or bwze in current builds.
    private fun isTimestampType(simpleName: String): Boolean =
        simpleName in TIMESTAMP_TYPES || simpleName.contains("Timestamp")

    private fun isLong(type: Class<*>): Boolean =
        type == Long::class.javaPrimitiveType || type == Long::class.javaObjectType
}
