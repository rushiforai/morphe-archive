package app.swiftbackup.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * Stable anchors for the obfuscated code AppBridge calls. Each one is a log string or an unobfuscated
 * type that has stayed put across Swift Backup releases; everything else is derived from their bodies.
 */

internal const val BLACKLIST_DATA = "Lorg/swiftapps/swiftbackup/blacklist/data/BlacklistData;"
internal const val GENERIC_DELETE_LOG = "deleteTaggedBackups: Deleting folder="
internal const val WIFI_DETAILS = "Lorg/swiftapps/swiftbackup/model/firebase/WifiCloudDetails;"

/** Cloud manager: whether a cloud account is authorized (static, reads a preference). */
internal object CloudAuthorizedFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("_cloud_authorized"))
)

/** Cloud manager: id of the app's main folder in the connected cloud. */
internal object CloudFolderIdFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("_cloud_main_folder_id"))
)

/** Cloud clients: deleting tagged backups. Match it against the generic file cloud (SMB, WebDAV, ...) client. */
internal object GenericCloudDeleteFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string(GENERIC_DELETE_LOG))
)

/** Cloud id file writer: uploads a byte array through the generic file interface. */
internal object CloudIdUploadFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    filters = listOf(string("uploadIdFile: Error when uploading id file to path: "))
)

/** Google Drive client: lists folder children through the Drive REST API. */
internal object DriveClientFingerprint : Fingerprint(
    filters = listOf(string(" in parents and trashed = false"))
)

/** Google Drive REST client: authorizes a request with the current token. */
internal object DriveTokenFingerprint : Fingerprint(
    filters = listOf(string("Google Drive access token unavailable"))
)

/** Google Drive REST client: refreshes the token after a 401. */
internal object DriveRefreshFingerprint : Fingerprint(
    filters = listOf(string("Google Drive access token refresh failed"))
)

/** Wi-Fi screen: lists Wi-Fi backup files in the connected cloud when the metadata has no size. */
internal object WifiCloudListFingerprint : Fingerprint(
    filters = listOf(string("getCloudBackup: FileList is EMPTY"))
)

/** Native settings exporter (Gson toJson). */
internal object SettingsExportFingerprint : Fingerprint(
    filters = listOf(string("Exporting settings to "))
)

/** Native settings importer (Gson fromJson). */
internal object SettingsImportFingerprint : Fingerprint(
    filters = listOf(string("Importing settings from "))
)

/** Firebase Repo.updateInfo(key, value): node conversion, sync tree overwrite and event posting. */
internal object RepoUpdateInfoFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("Failed to parse info update"))
)

/** Firebase PersistentConnection.interrupt(reason). */
internal object ConnectionInterruptFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("Connection interrupted for: "))
)

/** Firebase Repo.deferredInitialization (shared R8 runnable): creates the connection and both sync trees. */
object RepoDeferredInitFingerprint : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("Write ids were not in order."))
)

/** The blacklist repository loads the list on demand during onboarding. */
object BlacklistFetchFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("Fetching on demand"), string("blacklistApps"))
)

/** The blacklist repository setter: normalizes, stores locally and (when the flag is set) writes to Firebase. */
object BlacklistSaveFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(BLACKLIST_DATA, "Z"),
    filters = listOf(string("blacklistApps"))
)

/** Settings screen setup: shows or hides export_settings and import_settings. */
object SettingsTransferVisibilityFingerprint : Fingerprint(
    parameters = listOf(),
    returnType = "V",
    filters = listOf(string("export_settings"), string("import_settings"))
)

/** Settings screen click handler: opens the export or import file picker. */
object SettingsTransferClickFingerprint : Fingerprint(
    parameters = listOf("Landroidx/preference/Preference;"),
    returnType = "Z",
    filters = listOf(string("export_settings"))
)
