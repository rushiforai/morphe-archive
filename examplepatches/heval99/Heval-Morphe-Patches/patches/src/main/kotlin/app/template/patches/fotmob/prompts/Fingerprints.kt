package app.template.patches.fotmob.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// MainActivity's prompt queue observer (242: yw7.onChanged, case 1): a LiveData observer
// (Object)V that logs "Prompt observed %s" and then calls the queued prompt's show method
// (prompt.d(host), an interface call that returns the enum "has taken turn" / "has not taken turn").
internal object PromptQueueObserverFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf(string("Prompt observed", StringComparisonType.STARTS_WITH)),
)

// The notification permission prompt in that queue (242: bg9.d(host)): when POST_NOTIFICATIONS is
// granted it answers the "has not taken turn" constant, else it requests the permission (the
// static (Context, Activity)V request helper) and answers "has taken turn". The first static
// (Context)Z call is the permission check; the patch verifies that it reads POST_NOTIFICATIONS. Other
// users of the request helper (settings toggle, match menu, dialog dismiss) are not queue prompts and
// do not match: they are not (host)Enum methods that check and then request.
internal object NotificationPermissionPromptFingerprint : Fingerprint(
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("Landroid/content/Context;"), returnType = "Z"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Landroid/content/Context;", "Landroid/app/Activity;"),
            returnType = "V",
        ),
    ),
    custom = { method, _ ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.size == 1 &&
            method.returnType.startsWith("L") && !method.returnType.startsWith("Ljava/") &&
            method.returnType != method.parameterTypes[0].toString()
    },
)
