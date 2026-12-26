package io.github.ayushtnm.microg.core

import java.util.EnumMap
import kotlin.reflect.KProperty

/** The official microG Services releases these patches support, oldest first. Every other release is refused. */
internal enum class Version(
    val versionName: String,
    val code: Int,
    /** SHA-256 of the release APK. */
    val sha256: String,
) {
    V0_3_18("0.3.18.252432", 252432036, "1094fa60ace2367ac52bd08d1bd4f33fa8144ba930e355121b28234b8ebbf382"),
    V0_3_19("0.3.19.252432", 252432038, "9538d04e2a9dec0d4bc6bf1fdc6f10fa1d538633b5c2bef828f4225ab3fe2390"),
}

/** The release being patched. [checkInput] sets it before any other stage reads the expected values. */
@Volatile
internal var version = Version.entries.last()
    private set

/** Selects the supported release with this name. An unknown name selects nothing and fails the version check. */
internal fun selectVersion(name: String) {
    version = Version.entries.find { it.versionName == name } ?: return
    Release.checkTables()
}

/** An expected value that differs between releases: built once per release, for the [version] in force. */
internal class PerVersion<T : Any>(
    private val build: () -> T,
) {
    private val values = EnumMap<Version, T>(Version::class.java)

    operator fun getValue(
        owner: Any?,
        property: KProperty<*>,
    ): T = synchronized(values) { values.getOrPut(version, build) }
}

/** The value before and from 0.3.19. */
internal fun <T> since19(
    before: T,
    after: T,
): T = if (version >= Version.V0_3_19) after else before

/** Rows that 0.3.19 added. */
internal inline fun <reified T> added19(vararg rows: T): Array<out T> = if (version >= Version.V0_3_19) rows else emptyArray()

/** Rows that 0.3.19 removed. */
internal inline fun <reified T> removed19(vararg rows: T): Array<out T> = if (version >= Version.V0_3_19) emptyArray() else rows
