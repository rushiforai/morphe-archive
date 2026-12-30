package tw.pamogug.manager

import tw.pamogug.core.SupportedMaps

/** The pages the app opens in a browser. */
object Pages {
    const val MICROG = "https://github.com/shuili1013/MicroG-RE/releases"
    const val SOURCE = "https://github.com/shuili1013/Pamogug"
    const val RELEASES = "$SOURCE/releases"

    /** APKMirror names its release pages after the version. */
    fun apkMirror(maps: SupportedMaps) =
        "https://www.apkmirror.com/apk/google-inc/maps/google-maps-${maps.versionName.replace('.', '-')}-release/"
}
