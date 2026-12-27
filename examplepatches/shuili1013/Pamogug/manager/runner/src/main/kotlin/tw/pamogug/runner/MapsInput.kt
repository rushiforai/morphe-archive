package tw.pamogug.runner

import tw.pamogug.core.ApkInfo
import tw.pamogug.core.Packages
import tw.pamogug.core.SupportedMaps
import java.io.File
import java.io.IOException
import java.util.zip.ZipFile

/** Why a file cannot be patched. */
sealed interface InputProblem {
    /** Not an APK or split archive, or a damaged one. */
    data object Unreadable : InputProblem
    data class NotMaps(val packageName: String) : InputProblem
    /** Changed, re-signed or damaged after Google signed it. */
    data object NotGoogleSigned : InputProblem
    data class WrongVersion(val found: String, val supported: List<SupportedMaps>) : InputProblem
    /** No native code for the phone, as in a base APK taken out of its archive. */
    data class MissingParts(val abi: String) : InputProblem
}

/** Checks a file the user picked before anything is done with it. */
object MapsInput {
    /**
     * SHA-256 of the certificates Google signs Maps with. Google rotated the key: an APK carries both,
     * the first one consenting to the second.
     */
    val GOOGLE_CERTIFICATES = setOf(
        "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83",
        "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053",
    )

    private val ABIS = listOf("arm64-v8a", "armeabi-v7a", "armeabi", "x86_64", "x86")
    private val LIBRARY = Regex("lib/([^/]+)/[^/]+\\.so")

    /** The first problem of an APK, most basic one first, or null. An empty [supported] takes any version. */
    fun problemOf(info: ApkInfo, supported: List<SupportedMaps>): InputProblem? = when {
        info.packageName != Packages.STOCK_MAPS -> InputProblem.NotMaps(info.packageName)
        info.signerSha256.isEmpty() || !GOOGLE_CERTIFICATES.containsAll(info.signerSha256.map(String::lowercase)) ->
            InputProblem.NotGoogleSigned
        supported.isNotEmpty() && supported.none { info matches it } -> InputProblem.WrongVersion(info.versionName, supported)
        else -> null
    }

    /** A version code of 0 stands for any. */
    private infix fun ApkInfo.matches(maps: SupportedMaps) =
        versionName == maps.versionName && (maps.versionCode == 0L || versionCode == maps.versionCode)

    /**
     * The best of [deviceAbis] that [apk], a plain APK or a split archive, has native code for, or null.
     * Google Maps does not run without it.
     */
    @Throws(IOException::class)
    fun abiFor(apk: File, deviceAbis: List<String>): String? {
        val offered = ZipFile(apk).use { zip ->
            zip.entries().asSequence().flatMapTo(HashSet()) { entry ->
                val library = LIBRARY.matchEntire(entry.name)?.groupValues?.get(1)
                when {
                    library != null -> listOf(library)
                    entry.name.endsWith(".apk") -> ABIS.filter { entry.name.isSplitFor(it) }
                    else -> emptyList()
                }
            }
        }
        return deviceAbis.firstOrNull { it in offered }
    }

    // Such as split_config.arm64_v8a.apk, with x86 not taken for x86_64
    private fun String.isSplitFor(abi: String) = substringAfterLast('/').removeSuffix(".apk").split('.', '-').any { it == abi.replace('-', '_') }
}
