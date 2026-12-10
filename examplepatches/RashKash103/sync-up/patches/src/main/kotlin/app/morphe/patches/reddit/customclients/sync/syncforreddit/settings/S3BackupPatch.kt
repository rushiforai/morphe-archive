package app.morphe.patches.reddit.customclients.sync.syncforreddit.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.help.helpPatch
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.AccessFlags

private const val S3_BACKUP =
    "Lapp/morphe/extension/syncforreddit/settings/S3Backup;"

private const val S3_SETTINGS =
    "Lapp/morphe/extension/syncforreddit/settings/S3Settings;"

private const val SETTLE_METHOD = "settle(Lpa/d;)V"

/** Every screen of the settings is one of these, and this is where its rows come to exist. */
private const val SETTINGS_SCREEN = "Lpa/d;"

/** How Sync shows one of its sheets, which is how its own restore ends. */
private const val SHEETS = "Ls9/g;"

/** Sync's own *Settings restored* sheet, which a restore from the bucket ends on too. */
private const val RESTORED_SHEET = "Lt9/l;"

/**
 * The warning every option holding a secret carries. Somebody choosing patches in the manager
 * reads this and nothing else, so it says plainly where the value ends up.
 */
private const val IN_THE_BUILD = " Anything given here is written into the patched app, where " +
    "anyone with the APK file can read it, and into the options file used to patch it. Use a " +
    "key that can only read, write, list, and delete in this one bucket, and do not share the " +
    "APK."

/**
 * Sends Sync's backup to a bucket in S3-compatible storage, and restores from there.
 *
 * <p><b>Applied with nothing set, it does nothing until somebody sets it up in the app.</b> The
 * rows are there and the actions are greyed out, and nothing is asked of any network.
 *
 * <p><b>Anything set here is answered straight out of the build</b>, through the
 * `baked*` statics, and never copied into a file: so nothing given while patching can be read
 * back out of the app's storage or off its screen. The sensitive ones are only ever described
 * as set. The APK itself still holds them, which is what the warning on each option is about.
 */
@Suppress("unused")
val s3BackupPatch = bytecodePatch(
    name = "Back up settings to S3",
    description = "Sends your settings backup to a bucket in S3-compatible storage, such as " +
        "Amazon S3, Cloudflare R2, Backblaze B2, or Garage, and restores from there. Set it up " +
        "under Settings, Backup, or here while patching. Setup guide: " +
        "https://github.com/RashKash103/sync-up/blob/main/docs/help/s3-backups.md",
    default = true,
) {
    category("8. Advanced")

    dependsOn(
        sharedExtensionPatch,
        privateSettingsPatch,
        autoBackupPatch,
        settingsAlertsPatch,
        s3BackupSettingsPatch,
        helpPatch,
    )

    compatibleWith(*SyncForRedditCompatible)

    val endpoint = stringOption(
        "s3-endpoint",
        null,
        null,
        "S3 endpoint",
        "The address of the storage, such as https://s3.us-east-1.amazonaws.com or the " +
            "address of a Garage server. Left empty, it can be set in the app.",
        false,
    )
    val region = stringOption(
        "s3-region",
        null,
        null,
        "S3 region",
        "The region the bucket is in. Left empty, us-east-1 is used. Garage needs the " +
            "s3_region from its garage.toml.",
        false,
    )
    val bucket = stringOption(
        "s3-bucket",
        null,
        null,
        "S3 bucket",
        "The bucket backups are written into.",
        false,
    )
    val folder = stringOption(
        "s3-folder",
        null,
        null,
        "Folder in the bucket",
        "The prefix backups are written under in the bucket, such as sync-up. Each " +
            "account's go under a name of their own inside it. Left empty, sync-up is used.",
        false,
    )
    val pathStyle = booleanOption(
        "s3-path-style",
        false,
        null,
        "Path-style addressing",
        "Names the bucket in the path rather than in the host name. Garage and most " +
            "self-hosted storage need this on; Amazon S3 does not.",
    )
    val accessKey = stringOption(
        "s3-access-key",
        null,
        null,
        "S3 access key ID",
        "The access key ID backups are written with. It is never shown in the app." +
            IN_THE_BUILD,
        false,
    )
    val secretKey = stringOption(
        "s3-secret-key",
        null,
        null,
        "S3 secret access key",
        "The secret that goes with the access key ID. It is never shown in the app." +
            IN_THE_BUILD,
        false,
    )
    val passphrase = stringOption(
        "s3-passphrase",
        null,
        null,
        "Encryption passphrase",
        "Encrypts each backup before it is sent, so the storage only ever holds what nobody " +
            "can read without this. A backup cannot be restored without it. Left empty, backups " +
            "are sent unencrypted." + IN_THE_BUILD,
        false,
    )
    val lock = booleanOption(
        "s3-lock",
        false,
        null,
        "Lock the S3 settings",
        "Stops the S3 settings being changed in the app, so whoever patches the app for a " +
            "group chooses the storage and nobody else can point it elsewhere. Only takes " +
            "effect where an endpoint, a bucket, and both keys are given above.",
    )
    val perAccount = booleanOption(
        "s3-per-account",
        false,
        null,
        "Restore only your own account's backups",
        "Offers each account only the backups that account made when restoring. Off, any " +
            "account can restore any backup in the bucket. Everyone shares the one key, so " +
            "this keeps accounts apart in the app, not in the bucket.",
    )

    execute {
        requireExtensionMethods("$S3_BACKUP->$SETTLE_METHOD")

        // How the restore ends, which is Sync's own sheet shown by Sync's own helper. Both are
        // reached from the extension's package, so both have to be public, and the sheet has to
        // be the one that says the settings were restored rather than something it moved to.
        Fingerprint(
            definingClass = SHEETS,
            name = "f",
            parameters = listOf("Ljava/lang/Class;", "Landroidx/fragment/app/FragmentManager;"),
            returnType = "V",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        ).method
        Fingerprint(
            definingClass = RESTORED_SHEET,
            name = "getTitle",
            returnType = "Ljava/lang/String;",
            strings = listOf("Settings restored"),
        ).method

        fun bake(named: String, value: String) = Fingerprint(
            definingClass = S3_SETTINGS,
            name = named,
        ).method.returnEarly(value)

        fun bake(named: String, value: Boolean) = Fingerprint(
            definingClass = S3_SETTINGS,
            name = named,
        ).method.returnEarly(value)

        bake("bakedEndpoint", endpoint.value?.trim() ?: "")
        bake("bakedRegion", region.value?.trim() ?: "")
        bake("bakedBucket", bucket.value?.trim() ?: "")
        bake("bakedFolder", folder.value?.trim() ?: "")
        // Written only where it was turned on, so that a build saying nothing leaves the app
        // free to choose without a default standing behind it.
        bake("bakedPathStyle", if (pathStyle.value == true) "true" else "")
        bake("bakedAccessKey", accessKey.value?.trim() ?: "")
        bake("bakedSecretKey", secretKey.value?.trim() ?: "")
        // Not trimmed: a passphrase is exactly what was typed.
        bake("bakedPassphrase", passphrase.value ?: "")
        bake("bakedLock", lock.value == true)
        bake("perAccount", perAccount.value == true)

        Fingerprint(
            definingClass = S3_BACKUP,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // The rows are worded as a screen finishes loading them. A screen that does not hold
        // them is left alone, and that includes every screen but Backup and the gathered one.
        Fingerprint(
            definingClass = SETTINGS_SCREEN,
            name = "t3",
            parameters = listOf("I"),
            returnType = "V",
        ).method.apply {
            addInstructions(
                instructions.count() - 1,
                "invoke-static { p0 }, $S3_BACKUP->$SETTLE_METHOD",
            )
        }
    }
}
