package app.template.patches.shazam.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

internal const val SETTINGS_FRAGMENT = "Lcom/shazam/android/fragment/settings/SettingsFragment;"
internal const val PREFERENCE = "Landroidx/preference/Preference;"
internal const val LIBRARY_DATABASE = "Lcom/shazam/android/database/ShazamLibraryDatabase;"

/** A tap on any settings row that has no listener of its own. */
internal object SettingsRowTapFingerprint : Fingerprint(
    definingClass = SETTINGS_FRAGMENT,
    name = "onPreferenceTreeClick",
    returnType = "Z",
    parameters = listOf(PREFERENCE),
)

/** Opens the library database by its file name (17.3.0: one case of the merged lambda jl8). */
internal object LibraryDatabaseFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = listOf(string("library.db")),
)

/** Creates the library's tables (Room's generated createAllTables). */
internal object LibraryTablesFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("CREATE TABLE IF NOT EXISTS `tag` (", StringComparisonType.STARTS_WITH),
        string("CREATE TABLE IF NOT EXISTS `track` (", StringComparisonType.STARTS_WITH),
    ),
)
