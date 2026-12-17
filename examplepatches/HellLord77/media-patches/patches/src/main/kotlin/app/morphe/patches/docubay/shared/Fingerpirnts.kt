package app.morphe.patches.docubay.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import app.morphe.patches.shared.morphe.com.android.content.Context
import app.morphe.patches.shared.morphe.java.lang.Integer
import com.android.tools.smali.dexlib2.AccessFlags

object XposedBridgeFingerprint :
    Fingerprint(
        accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
        returnType = Integer.toString(),
        parameters = listOf(Context.toString()),
        filters = listOf(string("/system/framework/XposedBridge.jar")),
    )
