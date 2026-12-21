package app.swiftbackup.patches.cloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/** The single-app removal listener still has the actual removed app before constructing the list. */
object BlacklistRemoveFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Lorg/swiftapps/swiftbackup/blacklist/data/BlacklistApp;", "Ljava/util/ArrayList;")
)

/** Both manual settings import and cloud settings restore invoke the same native importer. */
object BlacklistImportFingerprint : Fingerprint(
    definingClass = "Lorg/swiftapps/swiftbackup/settings/SwiftBackupSettingsHelper\$SettingsData;",
    name = "restore",
    returnType = "V",
    parameters = listOf()
)

/**
 * The snapshot-to-app mapper used by CloudAppsRepo, where cloud backups are filtered against the
 * blacklist and system-app display rules. Identified by its calls to AppCloudBackups.fromSnapshot and
 * the app model's fromCloudBackups; both names survive R8.
 */
object CloudAppsFilterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    filters = listOf(
        methodCall(
            definingClass = "Lorg/swiftapps/swiftbackup/model/app/AppCloudBackups\$a;",
            name = "fromSnapshot"
        ),
        methodCall(name = "fromCloudBackups")
    )
)

/**
 * Pinned by return type WifiCloudDetails and string filters "wifi" and "WifiHelper".
 * The static Firebase lookup for cloud WiFi backup details.
 */
object WifiCloudDetailsLookupFingerprint : Fingerprint(
    returnType = "Lorg/swiftapps/swiftbackup/model/firebase/WifiCloudDetails;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(),
    filters = listOf(
        string("wifi"),
        string("WifiHelper")
    )
)


