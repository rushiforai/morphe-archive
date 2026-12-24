package app.template.patches.esewa.root

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/*
 * DeviceStatusImpl.a(Activity)Z is the single boolean root gate of the shell.
 * It reads SystemStatusChecker's RootToolsState, compares its enum field to
 * FOUND and branches. The method name is obfuscated, so the fingerprint uses
 * the class, the descriptor and the non-obfuscated status/enum chain instead.
 */
object RootDetectionFingerprint : Fingerprint(
    definingClass = "Lcom/esewa/security/devicestatus/internal/DeviceStatusImpl;",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/esewa/security/devicestatus/internal/system/SystemStatusChecker;",
            name = "a",
            parameters = listOf("Landroid/content/Context;"),
            returnType = "Lcom/esewa/security/devicestatus/api/Status\$RootToolsState;",
        ),
        fieldAccess(
            definingClass = "Lcom/esewa/security/devicestatus/api/Status\$RootToolsState;",
            name = "c",
            type = "Lcom/esewa/security/devicestatus/api/enums/RootToolsStateEnum;",
        ),
        fieldAccess(
            definingClass = "Lcom/esewa/security/devicestatus/api/enums/RootToolsStateEnum;",
            name = "FOUND",
            type = "Lcom/esewa/security/devicestatus/api/enums/RootToolsStateEnum;",
            opcode = Opcode.SGET_OBJECT,
        ),
        opcode(Opcode.IF_NE),
    ),
)
