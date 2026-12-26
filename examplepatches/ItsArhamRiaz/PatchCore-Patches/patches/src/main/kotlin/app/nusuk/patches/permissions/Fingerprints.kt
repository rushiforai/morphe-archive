package app.nusuk.patches.permissions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object CanScheduleExactAlarmsCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Lcom/moh/nusukapp/activity/MainActivity;"),
    filters = listOf(
        string("alarm"),
        methodCall(
            definingClass = "Landroid/app/AlarmManager;",
            name = "canScheduleExactAlarms"
        )
    )
)

object AreNotificationsEnabledFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/NotificationManager;",
            name = "areNotificationsEnabled"
        )
    )
)

object PostNotificationsCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("android.permission.POST_NOTIFICATIONS")
    )
)

object AllowCalendarPermissionSheetFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        string("com.moh.features.common.presentation.allowcalendar.AllowCalendarPermissionBottomSheetKt"),
        string("AllowCalendarPermissionBottomSheet")
    )
)

object RememberPermissionStateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Lkotlin/jvm/functions/Function0;",
    filters = listOf(
        string("com.moh.core.presentation.permissions.rememberPermissionState (PermissionsState.kt:52)"),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue"
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately())
    )
)

object RememberMultiplePermissionsStateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Lkotlin/jvm/functions/Function0;",
    filters = listOf(
        string("com.moh.core.presentation.permissions.rememberMultiplePermissionsState (PermissionsState.kt:154)"),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "booleanValue"
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately())
    )
)
