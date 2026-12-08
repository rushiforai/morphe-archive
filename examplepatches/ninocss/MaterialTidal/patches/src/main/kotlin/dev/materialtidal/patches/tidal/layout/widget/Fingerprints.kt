package dev.materialtidal.patches.tidal.layout.widget

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val PLAYER_WIDGET_VIEW_TYPE = "Lcom/aspiro/wamp/widget/player/PlayerWidgetView;"

internal object WidgetBaseProviderOnReceiveFingerprint : Fingerprint(
    name = "onReceive",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/appwidget/AppWidgetManager;",
            name = "getAppWidgetIds",
        ),
    ),
    custom = { _, classDef ->
        classDef.superclass == "Landroid/appwidget/AppWidgetProvider;" &&
            !classDef.type.startsWith("Ldev/materialtidal/")
    },
)

internal object WidgetBroadcastDispatcherClinitFingerprint : Fingerprint(
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
    strings = listOf(
        ".widget.action.FAVORITE_BUTTON_CLICKED",
        ".player.action.STATE_UPDATED",
    ),
)

internal object PlayerWidgetViewCtorFingerprint : Fingerprint(
    definingClass = PLAYER_WIDGET_VIEW_TYPE,
    name = "<init>",
    parameters = listOf("I", "I", "Ljava/lang/Class;"),
    returnType = "V",
)

internal object PlayerWidgetViewBuildIntentFingerprint : Fingerprint(
    definingClass = PLAYER_WIDGET_VIEW_TYPE,
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Landroid/app/PendingIntent;",
)

internal object WidgetPresenterInitFingerprint : Fingerprint(
    name = "<init>",
    parameters = listOf(PLAYER_WIDGET_VIEW_TYPE),
    returnType = "V",
)
