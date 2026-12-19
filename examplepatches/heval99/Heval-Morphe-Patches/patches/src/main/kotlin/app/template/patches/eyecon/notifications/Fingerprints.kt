package app.template.patches.eyecon.notifications

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// Eyecon's startForeground wrapper (Service, id, Notification): logs when notifications are denied,
// then calls Service.startForeground. Only the two caller ID services call it.
internal object StartForegroundFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Service;", "I", "Landroid/app/Notification;"),
    strings = listOf("startForeground with notification permission denied (notification stays hidden by the OS) - channel id = %s"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)
