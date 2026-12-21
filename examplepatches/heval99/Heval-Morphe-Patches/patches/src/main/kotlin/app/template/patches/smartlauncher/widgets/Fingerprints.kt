package app.template.patches.smartlauncher.widgets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

// The stock AppWidgetHost config launch, in AppWidgetEncapsulationActivity.onCreate (the path
// used when a widget is dropped on the home screen) and in the reconfiguration lambda.
internal object WidgetConfigurationFingerprint : Fingerprint(
    definingClass = "Lginlemon/flower/appWidget/AppWidgetEncapsulationActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetHost;",
            name = "startAppWidgetConfigureActivityForResult",
            opcode = Opcode.INVOKE_VIRTUAL_RANGE,
        ),
    ),
)

// The other caller (widget reconfiguration). Up to 6.6 build 030 it was a lambda's invoke()Object;
// build 031 moves the call into a plain R8-named method (Ly0d;->a(La1d;Lg0d;)V), so it is now found as
// the one app caller outside AppWidgetEncapsulationActivity (our extension's own call is skipped).
internal object WidgetReconfigurationFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.type != "Lginlemon/flower/appWidget/AppWidgetEncapsulationActivity;" &&
            !classDef.type.startsWith("Lapp/template/extension/")
    },
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetHost;",
            name = "startAppWidgetConfigureActivityForResult",
            opcode = Opcode.INVOKE_VIRTUAL_RANGE,
        ),
    ),
)

// AppWidgetManagerCompat.updateAppWidgetOptions(Context, id, config, width, height, ...): the
// method that publishes the host measurement to the provider.
// 2026-11-30 (6.6 build 029): no R8 names any more (026: Lhec;->e(.., Laz4;, ..); 029: Lvpc;->e(..,
// Lh15;, ..)); the string is unique to this method in 029 and the config is any object.
internal object WidgetSizeUpdateFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Context;", "I", "L", "F", "F", "Z"),
    returnType = "V",
    strings = listOf("Cannot update widget size"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetManager;",
            name = "getAppWidgetOptions",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

// The coroutine that clears appWidgetSizes while the home screen re-measures its widgets.
// 2026-11-30: matched without its R8 class (026 Laac;, 029 Le8c;); the size update above also has
// both anchors, the kept coroutine name invokeSuspend tells them apart.
internal object WidgetSizeInvalidationFingerprint : Fingerprint(
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    strings = listOf("appWidgetSizes"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetManager;",
            name = "updateAppWidgetOptions",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)
