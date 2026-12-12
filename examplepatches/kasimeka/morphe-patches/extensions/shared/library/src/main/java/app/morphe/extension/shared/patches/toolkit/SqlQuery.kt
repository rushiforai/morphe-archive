package app.morphe.extension.shared.patches.toolkit

internal const val REMOTE_MEDIA = "remote_media"
internal const val MEDIA = "media"
internal const val SHARED_MEDIA = "shared_media"
internal const val COLLECTIONS = "collections"
internal const val ENVELOPES = "envelopes"
internal const val REMOTE_LOCKED_MEDIA = "remote_locked_media"
internal const val LOCAL_LOCKED_MEDIA = "account_local_locked_media"
internal const val LOCAL_MEDIA = "local_media"

internal const val REMOTE_MEDIA_KEY = "remote_media_key"

/** A row's server key: `remote_media_key` when set, else `media_key`. */
internal const val SERVER_KEY = "COALESCE(NULLIF(remote_media_key, ''), media_key)"

internal data class SqlQuery(val sql: String, val args: List<String>)

internal fun placeholders(count: Int): String = List(count) { "?" }.joinToString(",")
