package app.template.patches.fotmob.misc.articles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val HTML_WRAPPER_ACTIVITY_TYPE = "Lcom/fotmob/android/feature/media/ui/htmlwrapper/HtmlWrapperActivity;"

// The static helper that opens FotMob's in-app article viewer (242: ko4.C): it builds an Intent for
// HtmlWrapperActivity (kept name) with the extras url, shareurl, title, fullscreen, newsDetailsTitle,
// imageUrl and registerWebviewWithGoogleAds, then calls Context.startActivity once. The extras'
// strings also sit in an <init> of another class, so the static shape (Context, four Strings, two
// booleans and the Kotlin default-mask int) pins this method; the HtmlWrapperActivity read is checked
// by the patch itself.
internal object HtmlWrapperLauncherFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Z", "Z", "I",
    ),
    filters = listOf(
        string("registerWebviewWithGoogleAds"),
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "startActivity",
            parameters = listOf("Landroid/content/Intent;"),
            returnType = "V",
        ),
    ),
)
