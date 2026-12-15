package app.mrcool.patches.smartlauncher.widgets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal object WidgetConfigurationFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/appWidget/AppWidgetEncapsulationActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetHost;",
            name = "startAppWidgetConfigureActivityForResult",
            opcode = Opcode.INVOKE_VIRTUAL_RANGE
        )
    )
)

internal object WidgetReconfigurationFingerprint : Fingerprint(
    definingClass = "Ly0d;",
    name = "a",
    parameters = listOf("La1d;", "Lg0d;"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetHost;",
            name = "startAppWidgetConfigureActivityForResult",
            opcode = Opcode.INVOKE_VIRTUAL_RANGE
        )
    )
)

internal object WidgetSizeUpdateFingerprint : Fingerprint(
    definingClass = "Ll2d;",
    name = "e",
    parameters = listOf("Landroid/content/Context;", "I", "Lf85;", "F", "F", "Z"),
    returnType = "V",
    strings = listOf("Cannot update widget size"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetManager;",
            name = "getAppWidgetOptions",
            opcode = Opcode.INVOKE_VIRTUAL
        )
    )
)

// Already-patched variants: patching an APK that this patch already ran on replaces the
// stock calls above with these extension calls, so the stock fingerprints no longer match.
internal object WidgetConfigurationPatchedFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/appWidget/AppWidgetEncapsulationActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lapp/mrcool/extension/smartlauncher/WidgetConfiguration;",
            name = "startConfiguration",
            opcode = Opcode.INVOKE_STATIC_RANGE
        )
    )
)

internal object WidgetReconfigurationPatchedFingerprint : Fingerprint(
    definingClass = "Ly0d;",
    name = "a",
    parameters = listOf("La1d;", "Lg0d;"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lapp/mrcool/extension/smartlauncher/WidgetConfiguration;",
            name = "startConfiguration",
            opcode = Opcode.INVOKE_STATIC_RANGE
        )
    )
)

internal object WidgetSizeInvalidationPatchedFingerprint : Fingerprint(
    definingClass = "Lbsb;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    strings = listOf("appWidgetSizes"),
    filters = listOf(
        methodCall(
            definingClass = "Lapp/mrcool/extension/smartlauncher/WidgetSizing;",
            name = "invalidateWidgetSize",
            opcode = Opcode.INVOKE_STATIC
        )
    )
)

internal object WidgetSizeInvalidationFingerprint : Fingerprint(
    definingClass = "Lbsb;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    strings = listOf("appWidgetSizes"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetManager;",
            name = "updateAppWidgetOptions",
            opcode = Opcode.INVOKE_VIRTUAL
        )
    )
)
