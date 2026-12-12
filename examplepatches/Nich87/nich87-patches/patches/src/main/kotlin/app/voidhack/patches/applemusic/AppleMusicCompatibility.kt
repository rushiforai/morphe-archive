package app.voidhack.patches.applemusic

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private const val APPLE_MUSIC_701 = "7.0.1"
private const val APPLE_MUSIC_702 = "7.0.2"
private const val APPLE_MUSIC_703 = "7.0.3"

internal const val APPLE_MUSIC_710_BETA = "7.1.0-beta"

internal fun uses701LibraryBindings(versionName: String?) =
    versionName == APPLE_MUSIC_701 || versionName == APPLE_MUSIC_702 || versionName == APPLE_MUSIC_703

internal fun uses702ComposeComposer(versionName: String?) =
    versionName == APPLE_MUSIC_702 || versionName == APPLE_MUSIC_703

internal val appleMusicCompatibility = Compatibility(
    name = "Apple Music",
    packageName = "com.apple.android.music",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFA243C,
    targets = listOf(
        AppTarget(version = "7.0.0", versionCode = 1614),
        AppTarget(version = APPLE_MUSIC_701, versionCode = 1622),
        AppTarget(version = APPLE_MUSIC_702, versionCode = 1624),
        AppTarget(version = APPLE_MUSIC_703, versionCode = 1626),
        AppTarget(version = APPLE_MUSIC_710_BETA, versionCode = 1629),
    ),
)

private object LibraryBinding : Fingerprint(
    definingClass = "Lapp/voidhack/extension/applemusic/library/MusicReflection;",
    name = "binding",
    parameters = List(3) { "Ljava/lang/String;" },
    returnType = "Ljava/lang/String;",
)

internal val appleMusicLibraryBindings = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        val version = packageMetadata.versionName
        when {
            version == APPLE_MUSIC_710_BETA -> LibraryBinding.method.replaceInstruction(0, "return-object p2")
            uses701LibraryBindings(version) -> LibraryBinding.method.replaceInstruction(0, "return-object p1")
        }
    }
}
