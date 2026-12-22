package me.toidicakhia.patches.tdtu

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * FlutterFragmentActivity.onCreate(Bundle) in the Flutter embedding base class.
 * Matched via the NormalTheme metadata key string rather than an obfuscated class name.
 */
internal object FlutterFragmentActivityOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    strings = listOf("io.flutter.embedding.android.NormalTheme"),
)

/**
 * shared_preferences_android plugin getAll(String prefix, List allowList) -> HashMap.
 */
internal object SharedPreferencesGetAllFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "Ljava/util/HashMap;",
    strings = listOf(
        "VGhpcyBpcyB0aGUgcHJlZml4IGZvciBhIGxpc3Qu",
        "VGhpcyBpcyB0aGUgcHJlZml4IGZvciBCaWdJbnRlZ2Vy",
        "VGhpcyBpcyB0aGUgcHJlZml4IGZvciBEb3VibGUu",
    ),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getAll"),
    ),
)

/**
 * shared_preferences_android plugin setString(String key, String value) -> Boolean.
 */
internal object SharedPreferencesSetStringFingerprint : Fingerprint(
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "Ljava/lang/Boolean;",
    strings = listOf(
        "StorageError: This string cannot be stored as it clashes with special identifier prefixes",
    ),
)

/**
 * flutter_local_notifications FlutterLocalNotificationsPlugin.setupNotificationChannel.
 */
internal object FlutterLocalNotificationsSetupChannelFingerprint : Fingerprint(
    definingClass = "Lcom/dexterous/flutterlocalnotifications/FlutterLocalNotificationsPlugin;",
    name = "setupNotificationChannel",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/dexterous/flutterlocalnotifications/models/NotificationChannelDetails;",
    ),
    returnType = "V",
)

/**
 * Flutter GeneratedPluginRegistrant.registerWith(FlutterEngine).
 */
internal object GeneratedPluginRegistrantRegisterWithFingerprint : Fingerprint(
    definingClass = "Lio/flutter/plugins/GeneratedPluginRegistrant;",
    name = "registerWith",
    returnType = "V",
)

/**
 * Flutter PlatformPlugin.setSystemChromeSystemUIOverlayStyle(SystemChromeStyle).
 * Matched via stable Android Activity/Window SDK calls rather than R8-obfuscated class/method names.
 */
internal object PlatformPluginSetSystemChromeStyleFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/app/Activity;", name = "getWindow"),
        methodCall(definingClass = "Landroid/view/Window;", name = "setStatusBarColor"),
        methodCall(definingClass = "Landroid/view/Window;", name = "setNavigationBarColor"),
    ),
    custom = { method, _ ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.size == 1
    },
)
