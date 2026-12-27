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

val MICROG = Release(
    url = "https://github.com/shuili1013/MicroG-RE/releases/download/v7.3.0-maps-fix/microg-re-maps-fix-7.3.0.apk",
    size = 127352171,
    sha256 = "1f6827782220649f27e66977334ed09b5e5f59a243bc9c2a6c67635d8aeacc8b",
    packageName = "app.revanced.android.gms",
    versionCode = 255070304,
    versionName = "7.3.0",
    signer = "38cb1aadfec6a3957cdc217c888985be60d6931148a04421779a56b6365400fc",
)

/** The package MicroG-RE uses since version 8. */
const val MICROG_8 = "app.morphe.android.gms"

fun megabytes(bytes: Long): Int = ((bytes + 500_000) / 1_000_000).toInt()

/** The MicroG the patched Maps finds: under the older name if that one is installed and enabled, else the newer. */
sealed interface Microg {
    /** [Release.packageName] or [MICROG_8] is there but disabled, and nothing else is. */
    data class Disabled(val app: AppRecord) : Microg
    data object Missing : Microg
    /** Ours, but older than the pinned release. */
    data class Outdated(val app: AppRecord) : Microg
    /** Ours, the pinned release or newer. */
    data class Current(val app: AppRecord) : Microg
    /** The same package signed by somebody else: Android will not put ours over it. */
    data class Foreign(val app: AppRecord) : Microg
    data class Version8(val app: AppRecord) : Microg
}

fun microgOf(older: AppRecord?, newer: AppRecord?, release: Release = MICROG): Microg = when {
    older != null && older.enabled -> when {
        older.signers != setOf(release.signer) -> Microg.Foreign(older)
        older.versionCode < release.versionCode -> Microg.Outdated(older)
        else -> Microg.Current(older)
    }
    newer != null && newer.enabled -> Microg.Version8(newer)
    older != null -> Microg.Disabled(older)
    newer != null -> Microg.Disabled(newer)
    else -> Microg.Missing
}

/** Whether the pinned release can be installed as things are. */
val Microg.installable get() = this is Microg.Missing || this is Microg.Outdated
