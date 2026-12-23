package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import dev.syrup.tekelsilen.extension.bindings.BillWidget

private const val NAME = "tekel_silen_bill"

private val IDS = listOf(NAME, "${NAME}_title", "${NAME}_amount", "${NAME}_status", "${NAME}_date", "${NAME}_updated",
    "${NAME}_items", "${NAME}_item", "${NAME}_item_amount", "${NAME}_hint")

/** Texts of the widget picker and the widget, which Android shows in the phone's language. */
private val STRINGS = mapOf(
    "${NAME}_label" to ("Bill" to "Fatura"),
    "${NAME}_description" to ("Your last bill, when it is due and what it is made up of" to
        "Son faturan, son ödeme tarihi ve ayrıntıları"),
    "${NAME}_none" to ("Open the app to load your bill." to "Faturanı yüklemek için uygulamayı aç."),
    "${NAME}_open" to ("Open this bill in the app once to see its details here." to
        "Ayrıntılarını burada görmek için bu faturayı uygulamada bir kez aç."),
)

// Colors and texts in the layouts are for the picker's preview, which is only shown from Android 12 on, so they can
// come from the wallpaper there. The extension replaces them, and hides what does not fit.

/** The colors of a layout: its texts, its less important texts, and what makes its background. */
private class Look(val text: String, val secondary: String, val background: String)

private val PLAIN = Look("#1F1F1F", "#5F6368", "")
private val PREVIEW = Look("@color/${WIDGET_NAME}_text", "@color/${WIDGET_NAME}_secondary",
    """android:backgroundTint="@color/${WIDGET_NAME}_background"""")

private fun root(look: Look, attributes: String, content: String) = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:id="@id/$NAME"
    android:layout_width="match_parent" android:layout_height="match_parent" android:padding="12dp"
    android:background="@xml/${WIDGET_NAME}_light" ${look.background} $attributes>
$content
</LinearLayout>
"""

/** A line of text. In a row, [weight] shares its width. */
private fun line(name: String, color: String, size: Int = 12, weight: Int = 0, attributes: String = "", text: String = "") =
    """<TextView android:id="@id/${NAME}_$name"
        android:layout_width="${if (weight > 0) "0dp" else "match_parent"}" android:layout_height="wrap_content"
        android:layout_weight="$weight" android:text="$text" android:textColor="$color" android:textSize="${size}sp"
        android:maxLines="1" android:ellipsize="end" $attributes />"""

private fun title(look: Look, weight: Int = 0) =
    line("title", look.secondary, weight = weight, text = "@string/${NAME}_label")

private fun amount(look: Look, height: Int, size: Int) = """<TextView android:id="@id/${NAME}_amount"
        android:layout_width="match_parent" android:layout_height="${height}dp" android:gravity="center_vertical"
        android:text="₺500" android:textColor="${look.text}" android:textStyle="bold" android:maxLines="1"
        android:autoSizeTextType="uniform" android:autoSizeMinTextSize="10sp" android:autoSizeMaxTextSize="${size}sp" />"""

private fun status(look: Look, attributes: String = "") =
    line("status", "#005EA5", attributes = """android:textStyle="bold" $attributes""",
        text = "@string/last_invoice_automatic_payment") + "\n" + line("date", look.secondary, attributes = attributes)

/** What the bill is made up of, as rows that share the space that is left. */
private fun items(width: String, height: String, margin: String) = """<LinearLayout android:id="@id/${NAME}_items"
        android:layout_width="$width" android:layout_height="$height" android:layout_weight="1" $margin
        android:orientation="vertical" />"""

private fun hint(look: Look) = """<TextView android:id="@id/${NAME}_hint"
        android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="8dp"
        android:textColor="${look.secondary}" android:textSize="11sp" android:maxLines="3" android:ellipsize="end" />"""

/** From the smallest size, with everything below each other. */
private fun column(look: Look) = root(look, """android:orientation="vertical" android:gravity="center_vertical"""",
    listOf(title(look), amount(look, 32, 24), status(look),
        items("match_parent", "0dp", """android:layout_marginTop="6dp""""), hint(look),
        line("updated", look.secondary, 11, attributes = """android:layout_marginTop="6dp"""")).joinToString("\n"))

/** For widgets that are wide but low: the amount, the status and the items next to each other. */
private val STRIP = root(PLAIN, """android:orientation="horizontal" android:gravity="center_vertical"""", """
    <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
        android:orientation="vertical">
        ${title(PLAIN)}
        ${amount(PLAIN, 32, 24)}
    </LinearLayout>
    <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
        android:layout_marginStart="8dp" android:orientation="vertical">
        ${status(PLAIN)}
    </LinearLayout>
    ${items("60dp", "match_parent", """android:layout_marginStart="8dp"""")}""")

/** For large widgets: the status next to the amount, and larger items below. */
private val LARGE = root(PLAIN, """android:orientation="vertical" android:gravity="center_vertical"""", """
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content"
        android:orientation="horizontal">
        ${title(PLAIN, weight = 1)}
        <TextView android:id="@id/${NAME}_updated"
            android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginStart="8dp"
            android:textColor="${PLAIN.secondary}" android:textSize="11sp" android:maxLines="1" />
    </LinearLayout>
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content"
        android:orientation="horizontal" android:gravity="center_vertical">
        <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1">
            ${amount(PLAIN, 44, 34)}
        </LinearLayout>
        <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
            android:orientation="vertical">
            ${status(PLAIN, """android:gravity="end"""")}
        </LinearLayout>
    </LinearLayout>
    ${items("match_parent", "0dp", """android:layout_marginTop="6dp"""")}
    ${hint(PLAIN)}""")

private val ITEM = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout $ANDROID
    android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:orientation="horizontal" android:gravity="center_vertical">
    ${line("item", PLAIN.secondary, weight = 1)}
    <TextView android:id="@id/${NAME}_item_amount"
        android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginStart="8dp"
        android:textColor="${PLAIN.text}" android:textSize="12sp" android:textStyle="bold" android:maxLines="1" />
</LinearLayout>
"""

private val INFO = """<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider $ANDROID
    android:minWidth="110dp" android:minHeight="110dp"
    android:minResizeWidth="40dp" android:minResizeHeight="40dp"
    android:targetCellWidth="2" android:targetCellHeight="2"
    android:resizeMode="horizontal|vertical" android:widgetCategory="home_screen"
    android:updatePeriodMillis="1800000"
    android:initialLayout="@layout/$NAME" android:previewLayout="@layout/${NAME}_preview"
    android:description="@string/${NAME}_description" />
"""

val billWidget = patch(PatchStrings.billWidget) {
    description(PatchStrings.billWidgetDescription)
    compatibleWith(VODAFONE)
    dependsOn(appContext, widgetResources)

    execute {
        IDS.forEach { resources.addId(it) }
        addTexts(STRINGS)
        val layouts = mapOf(
            NAME to column(PLAIN), "${NAME}_preview" to column(PREVIEW),
            "${NAME}_strip" to STRIP, "${NAME}_large" to LARGE, "${NAME}_row" to ITEM,
        )
        addXml("layout", layouts)
        addXml("xml", mapOf("${NAME}_info" to INFO))
        manifest.edit { addWidget(BillWidget.xmlName(), "${NAME}_info", label = "${NAME}_label") }
        log.info("Bill widget: ${BillWidget.xmlName()} is a 2×2 home screen widget.")

        // The method is static, so the card is a parameter too, but the extension needs no screen.
        showBill.after { BillWidget.onLoaded(paramOfType(INVOICE)) }
        log.info("Bill widget: ${showBill.descriptor} saves the bill for the widget and redraws it.")

        // The items do not tell which bill they are of, so the extension remembers the bill they are loaded for.
        loadBillItems.before {
            BillWidget.onItemsRequested(call(toInvoice, thisObject.fieldOfType(billPage.descriptor)))
        }
        billItems.after { BillWidget.onItemsLoaded(result) }
        log.info("Bill widget: ${billItems.descriptor} saves the items of the bill that ${loadBillItems.descriptor} loads.")
    }
}
