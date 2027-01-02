package tw.pamogug.manager.microg

import tw.pamogug.manager.install.AppRecord

/** One exact file. A newer MicroG comes with a newer manager, never by itself. */
data class Release(
    val url: String,
    val size: Long,
    val sha256: String,
    val packageName: String,
    val versionCode: Long,
    val versionName: String,
    /** SHA-256 of the signing certificate. */
    val signer: String,
) {
    val megabytes get() = megabytes(size)
}

/** The official MicroG-RE, for the only processor this app runs on. */
val MICROG = Release(
    url = "https://github.com/MorpheApp/MicroG-RE/releases/download/8.0.1/microg-8.0.1-icon-arm64-v8a.apk",
    size = 47358705,
    sha256 = "6135a5cafbe2d28c75cb5de07e42a507d71b944635d8929ab5d540ed5ad73e82",
    packageName = "app.morphe.android.gms",
    versionCode = 255070354,
    versionName = "8.0.1",
    signer = "0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7",
)

/** The package of MicroG-RE before version 8, and of the modified 7.3.0 that Pamogug installed until 2.0.3. */
const val MICROG_7 = "app.revanced.android.gms"

fun megabytes(bytes: Long): Int = ((bytes + 500_000) / 1_000_000).toInt()

/** The MicroG on this phone. The patched Maps takes the one under the older name as long as that is there and enabled. */
sealed interface Microg {
    data object Missing : Microg
    /** Only one of the older package, which works; the new one can be put beside it. */
    data class Older(val app: AppRecord) : Microg
    /** The new one is there, but Maps stays with [older] until that is gone. */
    data class Both(val app: AppRecord, val older: AppRecord) : Microg
    /** The official one, but older than the pinned release. */
    data class Outdated(val app: AppRecord) : Microg
    /** The official one, the pinned release or newer. */
    data class Current(val app: AppRecord) : Microg
    /** The same package signed by somebody else: Android will not put the official one over it. */
    data class Foreign(val app: AppRecord) : Microg
    data class Disabled(val app: AppRecord) : Microg
}

fun microgOf(older: AppRecord?, newer: AppRecord?, release: Release = MICROG): Microg {
    val used = older?.takeIf { it.enabled }
    return when {
        newer != null && newer.enabled -> when {
            newer.signers != setOf(release.signer) -> Microg.Foreign(newer)
            used != null -> Microg.Both(newer, used)
            newer.versionCode < release.versionCode -> Microg.Outdated(newer)
            else -> Microg.Current(newer)
        }
        used != null -> Microg.Older(used)
        newer != null -> Microg.Disabled(newer)
        older != null -> Microg.Disabled(older)
        else -> Microg.Missing
    }
}

/** Whether the pinned release can be installed as things are. */
val Microg.installable get() = needed || this is Microg.Older

/** Whether there is a reason to install it that everybody should be told. */
val Microg.needed get() = this is Microg.Missing || this is Microg.Outdated
