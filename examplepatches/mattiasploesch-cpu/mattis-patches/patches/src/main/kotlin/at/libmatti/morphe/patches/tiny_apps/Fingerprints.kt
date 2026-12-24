package at.libmatti.morphe.patches.tiny_apps

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object PreferencesIsProUserFingerprint : Fingerprint(
    //definingClass = "Lcom/ragingtools/airapps/Preferences/APP;",
    //accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    //returnType = "B",
    name = "isProUser",
    // parameters = listOf("Landroid/content/Context;"),
)