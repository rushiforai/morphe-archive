package mightymich.morphe.patches.com.whatsapp

/** SharedPreferences file and keys for in-app mod toggles (English UI). */
object ModPrefs {
    const val PREFS_NAME = "mightymich_wa"

    const val KEEP_DELETED = "keep_deleted_messages"
    const val HIGHLIGHT_DELETED = "highlight_deleted_messages"
    const val VIEW_ONCE_UNLOCK = "view_once_unlock"
    const val DISABLE_READ_RECEIPTS = "disable_read_receipts"
    const val HIDE_TYPING = "hide_typing"
    const val DISABLE_TELEMETRY = "disable_telemetry"

    /** Snapshot location (experimental). User must follow local law and ethics. */
    const val SPOOF_LOCATION_ENABLED = "spoof_shared_location"
    const val SPOOF_LATITUDE = "spoof_latitude"
    const val SPOOF_LONGITUDE = "spoof_longitude"

    /** Linked companion devices client-side limit (experimental). */
    const val MAX_LINKED_DEVICES = "max_linked_devices"

    const val HD_MEDIA = "hd_media"
    const val FORCE_ORIGINAL_MEDIA = "force_original_media"
    const val FREEZE_LAST_SEEN = "freeze_last_seen"
}
