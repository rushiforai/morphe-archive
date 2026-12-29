package app.template.patches.mlbb.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/*
 * Game Unity activity resume lifecycle. The settings button is added after the
 * super onResume call, when the activity window is ready. The class and
 * lifecycle method names are not obfuscated.
 */
object MlbbActivityResumeFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/MobaGameUnityActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/unity3d/player/UnityPlayerActivity;",
            name = "onResume",
            returnType = "V",
        ),
    ),
)

object MlbbActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/MobaGameUnityActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

object MlbbActivityOnWindowFocusFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/MobaGameUnityActivity;",
    name = "onWindowFocusChanged",
    returnType = "V",
    parameters = listOf("Z"),
)
