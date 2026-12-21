package app.mrcool.patches.smartlauncher.widgets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal object StackSizeDispatchFingerprint : Fingerprint(
    definingClass = "Le9b;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        methodCall(definingClass = "Lq2d;", name = "e", opcode = Opcode.INVOKE_STATIC_RANGE)
    )
)

private const val HOST = "Lginlemon/flower/supergrid/widget/WidgetHostView;"

internal object HostSizeDispatchFingerprint : Fingerprint(
    definingClass = HOST,
    name = "l",
    parameters = listOf("Z"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/view/View;", name = "getWidth", opcode = Opcode.INVOKE_VIRTUAL)
    )
)

internal object HostRefreshFingerprint : Fingerprint(
    definingClass = HOST,
    name = "updateAppWidget",
    parameters = listOf("Landroid/widget/RemoteViews;"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Lz98;", name = "updateAppWidget", opcode = Opcode.INVOKE_SUPER)
    )
)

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
    definingClass = "Ld1d;",
    name = "a",
    parameters = listOf("Le1d;", "Lk0d;", "Landroid/view/View;"),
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
    definingClass = "Lq2d;",
    name = "e",
    parameters = listOf("Landroid/content/Context;", "I", "Lj95;", "F", "F", "Z"),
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
    definingClass = "Ld1d;",
    name = "a",
    parameters = listOf("Le1d;", "Lk0d;", "Landroid/view/View;"),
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
    definingClass = "Lbmb;",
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
    definingClass = "Lbmb;",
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
