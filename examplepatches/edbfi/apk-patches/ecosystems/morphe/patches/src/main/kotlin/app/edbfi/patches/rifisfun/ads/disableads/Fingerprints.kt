// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.rifisfun.ads.disableads

import app.edbfi.patches.shared.hasFlags
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// R8 kept the names of the app's ads package, classes and methods both.
private const val ADS = "Lcom/andrewshu/android/reddit/ads"
private const val NATIVE_AD_THING = "Lcom/andrewshu/android/reddit/things/objects/NativeAdThreadThing;"
private const val THEME = "Lcom/andrewshu/android/reddit/theme"
private const val THEME_MANIFEST = "$THEME/manifest/ThemeManifest;"
private const val MAIN_ACTIVITY = "Lcom/andrewshu/android/reddit/MainActivity;"

/**
 * Starts the AppLovin SDK, then hands its configuration to a listener: the consent form's, or the one that revokes
 * consent from the settings. Feed and album ads load only once the consent form's listener has run.
 */
internal object InitAdsSdkFingerprint : Fingerprint(
    definingClass = "$ADS/AdsGdprHelper;",
    name = "initAdsSdkWithListener",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lcom/applovin/sdk/AppLovinSdk\$SdkInitializationListener;"),
)

/**
 * MainActivity's static initializer. It only sets three static fields, in a `try` that ignores a failure: the classes of
 * the feed and album ad helpers, which each activity makes its own from, and a banner helper, which it only uses to
 * remove a banner. Every reader checks for null, except where the thread list makes and fills a feed ad row's view.
 */
internal object AdHelpersFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY,
    name = "<clinit>",
    custom = { method, _ ->
        val code = method.implementation?.instructions?.toList().orEmpty()
        code.map { it.opcode } == listOf(
            Opcode.CONST_CLASS, Opcode.SPUT_OBJECT,
            Opcode.CONST_CLASS, Opcode.SPUT_OBJECT,
            Opcode.CONST_CLASS, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.SPUT_OBJECT,
            Opcode.RETURN_VOID,
        ) && code.filter { it.opcode == Opcode.CONST_CLASS }.map { it.getReference<TypeReference>()?.type } ==
            listOf("AdViewHelper", "ImageAlbumAdViewHelper", "BannerAdViewHelper").map { "$ADS/$it;" }
    },
)

/**
 * Whether the thread list loader adds a placeholder row for a feed ad: ads on, unless hidden for a Reddit Premium
 * account or placed at the bottom by the theme. R8 renamed the loader and the method.
 */
internal object FeedAdCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "$THEME/BaseThemedActivity;", parameters = listOf(), returnType = THEME_MANIFEST),
        methodCall(definingClass = THEME_MANIFEST, parameters = listOf(), returnType = "Z"),
    ),
)

/**
 * Reads a feed ad row back from the thread list the app saved to files, whose rows it makes again by their class's name
 * after its process ended. R8 renamed the method.
 */
internal object SavedAdRowFingerprint : Fingerprint(
    definingClass = NATIVE_AD_THING,
    returnType = "V",
    custom = { method, _ ->
        val input = method.parameterTypes.singleOrNull()?.toString()
        method.hasFlags(AccessFlags.PUBLIC) &&
            method.implementation?.instructions?.any {
                val reference = it.getReference<MethodReference>()
                reference != null && reference.definingClass == input && reference.returnType == "I"
            } == true
    },
)

/**
 * The banner's check: ads on, and a pane layout with room for it. It is a method of the enum of MainActivity's pane
 * transitions, which keeps the banner helper in a static field; the enum's two other `(MainActivity)Z` methods call it.
 * R8 renamed the enum and its methods.
 */
internal object BannerCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(MAIN_ACTIVITY),
    custom = { method, owner ->
        method.hasFlags(AccessFlags.PRIVATE) &&
            AccessFlags.ENUM.isSet(owner.accessFlags) &&
            owner.staticFields.any { it.type == "$ADS/IBannerAdViewHelper;" } &&
            method.implementation?.instructions?.none { it.getReference<MethodReference>()?.definingClass == method.definingClass } == true
    },
)
