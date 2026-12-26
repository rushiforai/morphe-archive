package me.toidicakhia.patches.tdtu.ui

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.tdtu.TDTU_BIT_WIDGETS
import me.toidicakhia.patches.tdtu.hasDirectChildWithAndroidName
import me.toidicakhia.patches.tdtu.requireApplicationElement
import me.toidicakhia.patches.tdtu.setAndroidAttr
import me.toidicakhia.patches.tdtu.setTdtuAppliedPatchBit
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val WIDGET_PACKAGE = "me.toidicakhia.extension.tdtu.widget"
private const val WIDGET_PROVIDER_CLASS = "$WIDGET_PACKAGE.TdtuWidgetProvider"
private const val WIDGET_LIST_SERVICE_CLASS = "$WIDGET_PACKAGE.TdtuWidgetListService"
private const val WIDGET_CONFIG_ACTIVITY_CLASS = "$WIDGET_PACKAGE.TdtuWidgetConfigActivity"

private class WidgetText(val label: String, val description: String)

/** [className] is the nested TdtuWidgetProvider receiver; its lowercase form names the resources. */
private class HomeWidget(val className: String, val en: WidgetText, val vi: WidgetText) {
    val key = className.lowercase()
}

private val HOME_WIDGETS = listOf(
    HomeWidget(
        "Agenda",
        WidgetText("TDTU Agenda", "Your upcoming classes and exams in a list."),
        WidgetText("TDTU Lịch sắp tới", "Danh sách lịch học và lịch thi sắp tới."),
    ),
    HomeWidget(
        "Month",
        WidgetText("TDTU Month", "A month calendar with your classes and exams."),
        WidgetText("TDTU Lịch tháng", "Lịch tháng kèm lịch học và lịch thi."),
    ),
    HomeWidget(
        "Today",
        WidgetText("TDTU Today", "Classes and exams left today, then a look at tomorrow."),
        WidgetText("TDTU Hôm nay", "Lịch học và lịch thi còn lại hôm nay, kèm lịch ngày mai."),
    ),
    HomeWidget(
        "Week",
        WidgetText("TDTU Week strip", "This week at a glance, one tile per day."),
        WidgetText("TDTU Dải tuần", "Tổng quan tuần này, mỗi ngày một ô."),
    ),
    HomeWidget(
        "Countdown",
        WidgetText("TDTU Countdown", "Time left until your next class or exam."),
        WidgetText("TDTU Đếm ngược", "Thời gian còn lại đến buổi học hoặc thi kế tiếp."),
    ),
)

/** Files under `/tdtu/widgets` in this bundle, copied to the same path under `res/`. */
internal val HOME_WIDGET_RESOURCES: List<String> =
    listOf("bar", "bottom", "cell", "clip", "cookie", "dot", "middle", "pill", "root", "single", "top")
        .map { "drawable/tdtu_w_$it.xml" } +
        "drawable-v31/tdtu_w_root.xml" +
        listOf("cell", "countdown", "frame", "header", "label", "list", "row", "tile", "week", "weekday", "weekdays")
            .map { "layout/tdtu_w_$it.xml" } +
        HOME_WIDGETS.map { "drawable-nodpi/tdtu_w_preview_${it.key}.png" } +
        HOME_WIDGETS.map { "xml/tdtu_w_info_${it.key}.xml" }

// Resource marker to anchor classpath lookups in the patches bundle.
private object TdtuHomeWidgetsMarker

private fun Element.appendAndroidChild(tag: String, vararg attributes: Pair<String, String>): Element {
    val child = ownerDocument.createElement(tag)
    for ((name, value) in attributes) child.setAndroidAttr(name, value)
    appendChild(child)
    return child
}

private fun Element.appendIntentFilter(vararg actions: String) {
    val filter = appendAndroidChild("intent-filter")
    for (action in actions) filter.appendAndroidChild("action", "name" to action)
}

internal fun applyHomeWidgetsManifest(doc: Document) {
    val application = doc.requireApplicationElement()

    for (widget in HOME_WIDGETS) {
        val className = "$WIDGET_PROVIDER_CLASS$${widget.className}"
        if (application.hasDirectChildWithAndroidName("receiver", className)) continue
        val receiver = application.appendAndroidChild(
            "receiver",
            "name" to className,
            "label" to "@string/tdtu_w_${widget.key}_label",
            "exported" to "false",
        )
        receiver.appendIntentFilter("android.appwidget.action.APPWIDGET_UPDATE")
        // One receiver is enough to re-render every widget after a clock change.
        if (widget.className == "Agenda") receiver.appendIntentFilter("android.intent.action.TIME_SET")
        receiver.appendAndroidChild(
            "meta-data",
            "name" to "android.appwidget.provider",
            "resource" to "@xml/tdtu_w_info_${widget.key}",
        )
    }

    if (!application.hasDirectChildWithAndroidName("service", WIDGET_LIST_SERVICE_CLASS)) {
        application.appendAndroidChild(
            "service",
            "name" to WIDGET_LIST_SERVICE_CLASS,
            "permission" to "android.permission.BIND_REMOTEVIEWS",
            "exported" to "false",
        )
    }

    if (!application.hasDirectChildWithAndroidName("activity", WIDGET_CONFIG_ACTIVITY_CLASS)) {
        application.appendAndroidChild(
            "activity",
            "name" to WIDGET_CONFIG_ACTIVITY_CLASS,
            "theme" to "@android:style/Theme.DeviceDefault.Wallpaper.NoTitleBar",
            "excludeFromRecents" to "true",
            "exported" to "false",
        ).appendIntentFilter("android.appwidget.action.APPWIDGET_CONFIGURE")
    }
}

private fun copyWidgetResources() {
    for (path in HOME_WIDGET_RESOURCES) {
        val stream = TdtuHomeWidgetsMarker::class.java.getResourceAsStream("/tdtu/widgets/$path")
            ?: throw PatchException("Missing bundled resource: /tdtu/widgets/$path")
        val target = resourceFile("res/$path", copy = false)
        target.parentFile?.mkdirs()
        stream.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
    }
}

private fun addWidgetStrings(path: String, textOf: (HomeWidget) -> WidgetText) {
    resourceXml(path, copy = false).use { xml ->
        for (widget in HOME_WIDGETS) {
            val text = textOf(widget)
            for ((suffix, value) in listOf("label" to text.label, "desc" to text.description)) {
                xml.root.appendChild("string") {
                    setAttribute("name", "tdtu_w_${widget.key}_$suffix")
                    this.text = value
                }
            }
        }
    }
}

@Suppress("unused")
val tdtuHomeWidgetsPatch = patch(
    name = "Home screen schedule widgets",
    description = "Adds resizable Material 3 Expressive home screen widgets for TDTU classes and exams (Agenda, Month, Today, Week strip, Countdown), each with its own settings and live preview. Includes the Material 3 Expressive UI patch.",
    default = true,
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuMaterial3ExpressivePatch)

    execute {
        copyWidgetResources()
        addWidgetStrings("res/values/strings.xml", HomeWidget::en)
        addWidgetStrings("res/values-vi/strings.xml", HomeWidget::vi)
        document("AndroidManifest.xml").use(::applyHomeWidgetsManifest)
        setTdtuAppliedPatchBit(TDTU_BIT_WIDGETS)
    }
}
