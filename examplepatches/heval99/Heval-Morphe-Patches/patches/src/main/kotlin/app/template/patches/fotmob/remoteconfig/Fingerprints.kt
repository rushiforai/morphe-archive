package app.template.patches.fotmob.remoteconfig

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// FotMob's Remote Config boolean getter: public static (String key, boolean default)boolean
// (242: f0h.A, 24 callers). It reads the value from the Remote Config instance and, on an
// exception, logs the two strings below and answers the default. The String getter holds the same
// two strings but has a different shape, so the parameter list tells them apart.
internal object RemoteConfigBooleanFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Z"),
    filters = listOf(
        string("Got exception while trying to get value for key ["),
        string("]. Returning default value ["),
    ),
)

// The app update object read (242: static f0h.D, its only caller MainActivity.onCreate; 243 inlined it):
// MainActivity.onCreate (framework override, class name kept) reads the "app_update_android" value
// through the typed Remote Config reader, casts it to com.fotmob.models.AppUpdate (kept name) and
// treats null as "no app update object, not checking for updates".
internal object AppUpdateConfigFingerprint : Fingerprint(
    definingClass = "Lcom/fotmob/android/ui/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(string("app_update_android")),
)
