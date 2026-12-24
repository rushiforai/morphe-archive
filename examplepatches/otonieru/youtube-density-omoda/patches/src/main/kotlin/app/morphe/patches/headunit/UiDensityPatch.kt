package app.morphe.patches.headunit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

/*
 * UI density for YouTube, YouTube Music and Spotify on head units, chosen in MyLauncher (Settings › Apps › Display size):
 * System, 200, 213 or 240 dpi, while the head unit itself stays at its own density (160 dpi on Chery/Omoda).
 * Applied together with Morphe's own YouTube / YouTube Music patches (a second patch source).
 *
 * How: the app's Application and every activity get the chosen density in attachBaseContext
 * (UiDensity.java, extensions/headunit). The hooks go into the app's classes that extend the framework's
 * Application and Activity classes directly (AndroidX's ComponentActivity and the like), so every activity of the
 * app is covered and the hook runs after the app's and AndroidX's own context wrappers. Version independent: no
 * fingerprints of YouTube's own code.
 */

private const val EXTENSION = "Lapp/morphe/extension/headunit/UiDensity;"
private const val CONTEXT = "Landroid/content/Context;"
private val logger = Logger.getLogger("app.morphe.patches.headunit.UiDensityPatch")

// Framework classes an app's activity or application can extend directly.
private val FRAMEWORK_ACTIVITIES = setOf(
    "Landroid/app/Activity;", "Landroid/app/ListActivity;", "Landroid/app/ExpandableListActivity;",
    "Landroid/app/ActivityGroup;", "Landroid/app/TabActivity;", "Landroid/app/AliasActivity;",
    "Landroid/app/LauncherActivity;", "Landroid/app/NativeActivity;", "Landroid/preference/PreferenceActivity;",
    "Landroid/accounts/AccountAuthenticatorActivity;",
)
private const val FRAMEWORK_APPLICATION = "Landroid/app/Application;"

internal val youtube = Compatibility(
    name = "YouTube",
    packageName = "com.google.android.youtube",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0033,
    signatures = setOf(
        "5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6",
        "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a",
    ),
    targets = listOf(AppTarget(version = "21.35.448", minSdk = 26)),
)

internal val youtubeMusic = Compatibility(
    name = "YouTube Music",
    packageName = "com.google.android.apps.youtube.music",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0000,
    signatures = setOf(
        "6a2f65ec694a6a632acdcb5080912a565f903d4b8d83f0eb8e44fbdf2660d8e1",
        "a2a1ad7ba7f41dfca4514e2afeb90691719af6d0fdbed4b09bbf0ed897701ceb",
    ),
    targets = listOf(AppTarget(version = "9.35.54", minSdk = 26)),
)

// Spotify: density only (no other changes). Signature left open: the patched app is re-signed anyway.
private val spotify = Compatibility(
    name = "Spotify",
    packageName = "com.spotify.music",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x1DB954,
    targets = listOf(AppTarget(version = "9.2.0.2053", minSdk = 24)),
)

private const val NAME = "UI density from MyLauncher"
private const val DESCRIPTION = "Lets MyLauncher (Settings › Apps › Display size) choose this app's screen density " +
    "(System, 200, 213 or 240 dpi) while the rest of the head unit keeps its own. Without MyLauncher the app keeps " +
    "the system's density."

@Suppress("unused")
val youtubeUiDensityPatch = bytecodePatch(name = NAME, description = DESCRIPTION, default = true) {
    compatibleWith(youtube)
    extendWith("extensions/headunit.mpe")
    execute { hookDensity() }
}

@Suppress("unused")
val youtubeMusicUiDensityPatch = bytecodePatch(name = NAME, description = DESCRIPTION, default = true) {
    compatibleWith(youtubeMusic)
    extendWith("extensions/headunit.mpe")
    execute { hookDensity() }
}

@Suppress("unused")
val spotifyUiDensityPatch = bytecodePatch(name = NAME, description = DESCRIPTION, default = true) {
    compatibleWith(spotify)
    extendWith("extensions/headunit.mpe")
    execute { hookDensity() }
}

private fun BytecodePatchContext.hookDensity() {
    val roots = mutableListOf<Pair<String, String>>()       // class, entry
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        if (AccessFlags.INTERFACE.isSet(classDef.accessFlags)) return@classDefForEach
        when (classDef.superclass) {
            in FRAMEWORK_ACTIVITIES -> roots += classDef.type to "wrapActivity"
            FRAMEWORK_APPLICATION -> roots += classDef.type to "wrap"
        }
    }
    if (roots.none { it.second == "wrap" }) throw PatchException("No Application class found")
    if (roots.none { it.second == "wrapActivity" }) throw PatchException("No Activity classes found")

    var added = 0
    roots.forEach { (type, entry) ->
        val mutable = mutableClassDefBy(type)
        val existing = mutable.methods.filter {
            it.name == "attachBaseContext" && it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf(CONTEXT) &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }
        when {
            existing.size > 1 -> throw PatchException("Several attachBaseContext in $type")
            existing.size == 1 -> {
                val method = existing.single()
                if (method.implementation == null) throw PatchException("Abstract attachBaseContext in $type")
                method.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $EXTENSION->$entry($CONTEXT)$CONTEXT
                        move-result-object p1
                    """.trimIndent(),
                )
            }
            else -> {
                // No override yet: add attachBaseContext(Context) { super.attachBaseContext(wrap(context)) }.
                val superType = mutable.superclass!!
                mutable.methods.add(
                    ImmutableMethod(
                        type,
                        "attachBaseContext",
                        listOf(ImmutableMethodParameter(CONTEXT, null, null)),
                        "V",
                        AccessFlags.PROTECTED.value,
                        null,
                        null,
                        MutableMethodImplementation(2),
                    ).toMutable().apply {
                        addInstructions(
                            0,
                            """
                                invoke-static { p1 }, $EXTENSION->$entry($CONTEXT)$CONTEXT
                                move-result-object p1
                                invoke-super { p0, p1 }, $superType->attachBaseContext($CONTEXT)V
                                return-void
                            """.trimIndent(),
                        )
                    },
                )
                added++
            }
        }
    }
    logger.info(
        "UI density: ${roots.count { it.second == "wrapActivity" }} activity roots, " +
            "${roots.count { it.second == "wrap" }} application roots ($added attachBaseContext added)",
    )
}
