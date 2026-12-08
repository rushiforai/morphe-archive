package id.karisma.morphepatches.patches.pr13

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object ConfigureFlutterEngineFingerprint : Fingerprint(
    definingClass = "Lcom/every_bits/pr_13/MainActivity;",
    name = "configureFlutterEngine",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Lio/flutter/embedding/engine/FlutterEngine;"),
    filters = listOf(
        string("com.every_bits.pr_13/widget_instances"),
        methodCall(
            definingClass = "Lio/flutter/embedding/engine/FlutterEngine;",
            name = "getDartExecutor"
        )
    )
)
