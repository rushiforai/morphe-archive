package app.pilascat.patches.x.applock

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val APP_LOCK_CLASS = "Lapp/pilascat/extension/x/AppLock;"

internal object ApplicationOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_SUPER,
            name = "onCreate"
        )
    ),
    custom = { _, classDef -> classDef.superclass == "Landroid/app/Application;" }
)

internal object AppLockTimeoutMinutesFingerprint : Fingerprint(
    definingClass = APP_LOCK_CLASS,
    name = "timeoutMinutes",
    returnType = "I",
    parameters = listOf()
)
