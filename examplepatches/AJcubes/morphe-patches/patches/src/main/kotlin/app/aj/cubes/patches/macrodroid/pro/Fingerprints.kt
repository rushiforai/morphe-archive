package app.aj.cubes.patches.macrodroid.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

object AddDaysHelperGetterFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/freeversion/AddDaysActivity;",
    name = "t1",
    parameters = emptyList(),
)

object DashboardPremiumGetterFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/homescreen/dashboard/HomeDashboardFragment;",
    name = "p",
    parameters = emptyList(),
)

object ProStatusResolverFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/arlosoft/macrodroid/settings/c;",
            name = "v0",
        ),
        opcode(Opcode.SGET_OBJECT),
    ),
)

object TamperCheckFingerprint : Fingerprint(
    definingClass = "Lna9;",
    name = "c",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TamperFlagFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/arlosoft/macrodroid/settings/c;",
            name = "v0",
        ),
    ),
)

object HomeScreenOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/arlosoft/macrodroid/homescreen/NewHomeScreenActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

internal object LimitFreeUseFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("limited_free_use", "limitFreeUseEnabled"),
)
