package tw.pamogug.core

/** What the rider's motorcycle may use. Applies to two-wheeler navigation only; driving is never touched. */
enum class VehicleClass(val wire: String) {
    /** 普通重型機車. The safe default whenever a setting is missing, unreadable or unknown. */
    ORDINARY("ordinary"),
    /** 大型重型機車. */
    LARGE("large");

    companion object {
        fun of(wire: String?): VehicleClass = entries.firstOrNull { it.wire == wire } ?: ORDINARY
    }
}

/** How long the tone for being clearly over the limit at a camera or in an average speed zone sounds. */
enum class SpeedingSound(val wire: String) {
    OFF("off"),
    SECONDS_3("3"),
    SECONDS_5("5"),
    SECONDS_10("10"),
    UNTIL_SLOWER("until_slower");

    companion object {
        /** Also what Maps does with a value it does not know. */
        val DEFAULT = SECONDS_5

        fun of(wire: String?): SpeedingSound = entries.firstOrNull { it.wire == wire } ?: DEFAULT
    }
}

/**
 * How the patched Maps reads the settings kept in the manager, without being patched again.
 *
 * The manager exports a read-only ContentProvider. A query of [URI] returns one row per setting with
 * the columns [COLUMN_KEY] and [COLUMN_VALUE], both text. It holds nothing private: any app may read it,
 * and no app may write it. Maps keeps the last values it read, for when the manager is not installed.
 *
 * The Maps extension is plain Java and cannot depend on this module, so it repeats these constants.
 * They are a wire format: never change one, only add.
 */
object SettingsContract {
    const val MANAGER_PACKAGE = "tw.pamogug.manager"
    const val AUTHORITY = "tw.pamogug.manager.settings"
    const val URI = "content://$AUTHORITY/v1"
    const val COLUMN_KEY = "key"
    const val COLUMN_VALUE = "value"

    /** [VehicleClass.wire]; missing means ordinary. */
    const val KEY_VEHICLE_CLASS = "vehicle_class"
    /** "true" or "false"; missing means false. */
    const val KEY_SPEED_CAMERAS = "speed_cameras"
    /** 科技執法 (red light, yielding, lane and similar enforcement): "true" or "false"; missing means false. */
    const val KEY_TECH_ENFORCEMENT = "tech_enforcement"
    /** [SpeedingSound.wire], or any whole number of seconds up to 60; missing means 5. */
    const val KEY_SPEEDING_SOUND = "speeding_sound"
}

/**
 * How the patched Maps gets the enforcement points kept in the manager, by the provider of [SettingsContract] and under
 * the same rules: any app may read them, none may write, and nothing here is ever changed, only added to.
 *
 * A query of [URI] returns one row per layer with the columns below. It is cheap: whoever has a file with that
 * [COLUMN_HASH] is done. Opening [URI]/<layer> for reading gives the file itself, described at the end of
 * patch/tools/camera_points/FORMAT.md. Each point in it says by its status whether it is confirmed; Maps announces only
 * those it knows to be. A reader passes over layers, columns, fields, kinds and statuses it does not know, so that
 * points of the user's own or of others can be added later as layers and need nothing new here.
 */
object PointsContract {
    const val URI = "${SettingsContract.URI}/points"
    /** The published points of enforcement. Reserved for later: "mine". */
    const val LAYER_OFFICIAL = "official"
    /** The points users reported and somebody checked. A row and a file of their own; an older Maps passes over them. */
    const val LAYER_COMMUNITY = "community"

    const val COLUMN_LAYER = "layer"
    /** Whole number, the version of the file format. Another one than expected means a file that is not to be read. */
    const val COLUMN_VERSION = "version"
    /** When the file was made, as in "2026-12-27T01:02:03Z": of two, the one that sorts later is the newer. */
    const val COLUMN_MADE = "made"
    /** SHA-256 of the file in lower case hexadecimal. */
    const val COLUMN_HASH = "hash"
    const val COLUMN_BYTES = "bytes"
    /** How many points are announced. */
    const val COLUMN_COUNT = "count"

    /** Query parameter with the hash of the file the reader has, or empty. It is how the manager knows that Maps took it. */
    const val HAVE = "have"
    /** The same for the points users reported. An older Maps does not send it. */
    const val HAVE_COMMUNITY = "have_community"
}

object Packages {
    const val STOCK_MAPS = "com.google.android.apps.maps"
    const val PATCHED_MAPS = "org.ungoogled.android.apps.maps.microg"
    const val ANDROID_AUTO = "com.google.android.projection.gearhead"
    const val PLAY_STORE = "com.android.vending"
    const val GOOGLE_PACKAGE_INSTALLER = "com.google.android.packageinstaller"
}
