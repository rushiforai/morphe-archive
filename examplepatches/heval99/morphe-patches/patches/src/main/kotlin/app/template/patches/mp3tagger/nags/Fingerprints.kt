package app.template.patches.mp3tagger.nags

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// The in-app review request (Activity, source): at most once every 90 days it stores the
// "review_last_request" time, logs a "review_request" event and starts the Play review flow.
internal object ReviewRequestFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;"),
    strings = listOf("review_last_request", "review_request"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)
