package dev.syrup.tekelsilen.extension;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import app.reseam.runtime.Export;

import com.vodafone.selfservis.core.model.general.Amount;
import com.vodafone.selfservis.core.model.squad.payment.invoice.Invoice;
import com.vodafone.selfservis.core.model.squad.payment.invoices.invoicepayment.InvoiceItem;
import com.vodafone.selfservis.core.model.squad.payment.invoices.invoicepayment.InvoiceItemList;

import org.json.JSONArray;
import org.json.JSONException;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Currency;
import java.util.Locale;

/**
 * A home screen widget with the last bill: its amount, and whether it is paid or when it is due.
 *
 * <p>Like {@link UsageWidget}, it shows what the app loaded last. The days until the bill is due are counted
 * each time it is drawn, as the app does each time it shows the bill. What the bill is made up of is only loaded
 * when its page is opened in the app, so the widget has that once it was.
 */
@SuppressWarnings("unused")
public final class BillWidget extends AppWidgetProvider {
    private static final String TAG = "TekelSilen";
    private static final String PREFERENCES = "tekel_silen_bill";

    /** What the server sends for a bill that is paid, and for a line that is restricted because of one. */
    private static final String PAID = "Y";
    private static final String RESTRICTED = "B";
    private static final String AUTOMATIC_PAYMENT = "AUTOMATIC_PAYMENT";
    /** The app warns when a bill is due in as many days. */
    private static final int SOON_DAYS = 3;

    /** Colors of the status, as on the app's card, and lighter ones for the dark. */
    private static final int[] GREEN = {0xFF008A00, 0xFF5BC85B};
    private static final int[] BLUE = {0xFF005EA5, 0xFF7CC0F0};
    private static final int[] ORANGE = {0xFFB84C00, 0xFFFFA04D};
    private static final int[] RED = {0xFFB80000, 0xFFFF8A80};

    /** Below this width, in dp, only the amount and the status fit. */
    private static final int NARROW_WIDTH = 110;
    /** Below this height, a widget that is not narrow has its parts next to each other. */
    private static final int LOW_HEIGHT = 100;
    /** From this width on, there is room for the items next to the rest, or for larger ones below it. */
    private static final int WIDE_WIDTH = 230;

    /** The bill whose page is loading its items. */
    private static volatile Invoice requested;

    /** Called after the home screen has shown the bill. */
    @Export
    public static void onLoaded(Invoice bill) {
        Context context = App.context();
        if (context == null || bill == null || bill.getInvoiceAmount() == null) return;
        SharedPreferences saved = preferences(context);
        SharedPreferences.Editor editor = saved.edit();
        if (!isSaved(saved, bill)) editor.remove("items");
        editor.putString("amount", bill.getInvoiceAmount().getString())
                .putString("period", bill.getInvoicePeriod())
                .putString("due", bill.getDueDate())
                .putString("status", bill.getInvoiceStatus())
                .putString("message", bill.getStatusMsg())
                .putString("type", bill.getInvoiceTypeIdOutput())
                .putLong("saved", System.currentTimeMillis())
                .apply();
        refresh(context);
    }

    /** Called before the page of a bill loads its items. */
    @Export
    public static void onItemsRequested(Invoice bill) {
        requested = bill;
    }

    /** Called when it has them. */
    @Export
    public static void onItemsLoaded(InvoiceItemList items) {
        try {
            saveItems(items);
        } catch (Throwable e) {
            Log.e(TAG, "Could not save the items of the bill", e);
        }
    }

    private static void saveItems(InvoiceItemList items) {
        Context context = App.context();
        Invoice bill = requested;
        if (context == null || bill == null || items == null || items.invoiceItem == null) return;
        // The page can also show an older bill.
        SharedPreferences saved = preferences(context);
        if (!isSaved(saved, bill)) return;
        JSONArray rows = new JSONArray();
        for (InvoiceItem item : items.invoiceItem) {
            if (item == null || TextUtils.isEmpty(item.name) || item.invoiceAmount == null) continue;
            String amount = lira(item.invoiceAmount);
            if (!TextUtils.isEmpty(amount)) rows.put(new JSONArray().put(item.name).put(amount));
        }
        saved.edit().putString("items", rows.toString()).apply();
        refresh(context);
    }

    /** For example "₺635,00", as the page of the bill shows it. The server sends a number, or already a text. */
    private static String lira(Amount amount) {
        String unit = amount.unit == null ? "" : amount.unit.trim();
        if (!unit.isEmpty() && !unit.equalsIgnoreCase("TL") && !unit.equalsIgnoreCase("TRY")) {
            return TextUtils.isEmpty(amount.value) ? amount.stringValue : amount.value + " " + unit;
        }
        try {
            NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("tr", "TR"));
            format.setCurrency(Currency.getInstance("TRY"));
            return format.format(new BigDecimal(amount.value.trim()));
        } catch (NullPointerException | NumberFormatException e) {
            return amount.stringValue;
        }
    }

    /** Whether this is the bill that the widget shows. */
    private static boolean isSaved(SharedPreferences saved, Invoice bill) {
        return bill.getInvoicePeriod() != null && bill.getInvoicePeriod().equals(saved.getString("period", null))
                && bill.getInvoiceAmount() != null
                && String.valueOf(bill.getInvoiceAmount().getString()).equals(saved.getString("amount", null));
    }

    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        for (int id : manager.getAppWidgetIds(new ComponentName(context, BillWidget.class))) draw(context, manager, id);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) draw(context, manager, id);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        draw(context, manager, id);
    }

    private static void draw(Context context, AppWidgetManager manager, int id) {
        try {
            manager.updateAppWidget(id, views(context, manager.getAppWidgetOptions(id)));
        } catch (Throwable e) {
            Log.e(TAG, "Could not draw the bill widget", e);
        }
    }

    private static RemoteViews views(Context context, Bundle options) {
        // In portrait a widget is as wide as its smallest width and as high as its largest height.
        int width = options == null ? 0 : options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
        int height = options == null ? 0 : options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        boolean narrow = width > 0 && width < NARROW_WIDTH;
        boolean strip = !narrow && height > 0 && height < LOW_HEIGHT;
        boolean large = !strip && width >= WIDE_WIDTH;

        UsageWidget.Colors colors = new UsageWidget.Colors(context);
        RemoteViews views = new RemoteViews(context.getPackageName(), UsageWidget.resource(context, "layout",
                strip ? "tekel_silen_bill_strip" : large ? "tekel_silen_bill_large" : "tekel_silen_bill"));
        int root = id(context, "tekel_silen_bill");
        colors.background(views, root);
        UsageWidget.openApp(context, views, root);

        SharedPreferences bill = preferences(context);
        String amount = bill.getString("amount", null);
        LocalDate due = date(bill.getString("due", null));
        int amountView = id(context, "tekel_silen_bill_amount");
        colors.text(views, amountView);
        views.setTextViewText(amountView, amount == null ? "–" : amount);

        // Without a bill, the title tells how to get one.
        show(context, views, colors, "title", amount == null ? text(context, "none") : title(bill.getString("period", null), strip),
                amount == null || !narrow);
        // A narrow widget can still be high enough for the date.
        show(context, views, colors, "date", due == null ? null : format(due, "d MMMM"), !narrow || height >= LOW_HEIGHT);

        int status = id(context, "tekel_silen_bill_status");
        views.setViewVisibility(status, amount == null ? View.GONE : View.VISIBLE);
        if (amount != null) showStatus(views, status, bill, due, colors);

        // The height that the rest of each layout takes, and that each item needs.
        int room = strip ? (width >= WIDE_WIDTH ? (height - 24) / 16 : 0)
                : narrow ? 0
                : large ? (height - 98) / 22
                : (height - 128) / 17;
        JSONArray items = items(bill);
        fillItems(context, views, colors, items, height <= 0 ? 0 : room, large ? 14 : 12);
        if (strip) return views;
        show(context, views, colors, "updated", UsageWidget.updatedText(context, bill.getLong("saved", 0)), !narrow);
        show(context, views, colors, "hint", text(context, "open"), amount != null && items.length() == 0 && room >= 3);
        return views;
    }

    /** As many items as there is room for. */
    private static void fillItems(Context context, RemoteViews views, UsageWidget.Colors colors, JSONArray items,
            int room, int textSize) {
        int list = id(context, "tekel_silen_bill_items");
        int name = id(context, "tekel_silen_bill_item");
        int amount = id(context, "tekel_silen_bill_item_amount");
        views.removeAllViews(list);
        int count = Math.min(room, items.length());
        views.setViewVisibility(list, count > 0 ? View.VISIBLE : View.GONE);
        for (int i = 0; i < count; i++) {
            JSONArray item = items.optJSONArray(i);
            if (item == null) continue;
            RemoteViews row = new RemoteViews(context.getPackageName(),
                    UsageWidget.resource(context, "layout", "tekel_silen_bill_row"));
            row.setTextViewText(name, item.optString(0));
            row.setTextViewText(amount, item.optString(1));
            row.setTextViewTextSize(name, TypedValue.COMPLEX_UNIT_SP, textSize);
            row.setTextViewTextSize(amount, TypedValue.COMPLEX_UNIT_SP, textSize);
            colors.secondary(row, name);
            colors.text(row, amount);
            views.addView(list, row);
        }
    }

    /** What the bill is made up of, as pairs of a name and an amount. */
    private static JSONArray items(SharedPreferences bill) {
        try {
            return new JSONArray(bill.getString("items", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private static String text(Context context, String name) {
        return context.getString(UsageWidget.resource(context, "string", "tekel_silen_bill_" + name));
    }

    private static void show(Context context, RemoteViews views, UsageWidget.Colors colors, String name, String text,
            boolean fits) {
        int view = id(context, "tekel_silen_bill_" + name);
        colors.secondary(views, view);
        views.setTextViewText(view, text);
        views.setViewVisibility(view, fits && !TextUtils.isEmpty(text) ? View.VISIBLE : View.GONE);
    }

    /** What the app's card says about a bill, in its order: the status first, then how it is paid, then the days. */
    private static void showStatus(RemoteViews views, int view, SharedPreferences bill, LocalDate due,
            UsageWidget.Colors colors) {
        String status = bill.getString("status", null);
        String message = bill.getString("message", null);
        long days = due == null ? Long.MAX_VALUE : ChronoUnit.DAYS.between(LocalDate.now(), due);
        String text;
        int[] color = null;
        if (RESTRICTED.equals(status)) {
            text = or(message, App.string("last_invoice_restricted_generic", "Your line has been restricted"));
            color = RED;
        } else if (PAID.equals(status)) {
            text = or(message, App.string("last_invoice_paid", "Paid"));
            color = GREEN;
        } else if (AUTOMATIC_PAYMENT.equals(bill.getString("type", null))) {
            text = App.string("last_invoice_automatic_payment", "Automatic payment");
            color = BLUE;
        } else if (days < 0) {
            text = App.quantity("last_invoice_overdue_days", (int) -days, "%d days overdue");
            color = RED;
        } else if (days == 0) {
            text = App.string("last_invoice_due_today", "Last day");
            color = ORANGE;
        } else if (days <= SOON_DAYS) {
            text = App.quantity("last_invoice_due_soon_days", (int) days, "Last %d days");
            color = ORANGE;
        } else {
            text = App.string("last_invoice_last_payment", "Due date");
        }
        views.setTextViewText(view, text);
        if (color == null) colors.secondary(views, view);
        else if (colors.wallpaper) views.setColorInt(view, "setTextColor", color[0], color[1]);
        else views.setTextColor(view, color[colors.dark ? 1 : 0]);
    }

    /** For example "2026 - Kasım faturası", or "Kasım" when short, from "202611" at the start of the period. */
    private static String title(String period, boolean shortly) {
        try {
            YearMonth month = YearMonth.of(Integer.parseInt(period.substring(0, 4)), Integer.parseInt(period.substring(4, 6)));
            String name = month.format(DateTimeFormatter.ofPattern("LLLL", Locale.getDefault()));
            return shortly ? name
                    : String.format(App.string("last_invoice_title_format", "%1$s - %2$s bill"), month.getYear(), name);
        } catch (RuntimeException e) {
            return App.string("last_invoices", "Last bill");
        }
    }

    private static LocalDate date(String date) {
        if (TextUtils.isEmpty(date)) return null;
        try {
            return OffsetDateTime.parse(date).toLocalDate();
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String format(LocalDate date, String pattern) {
        return date.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()));
    }

    private static String or(String text, String fallback) {
        return TextUtils.isEmpty(text) ? fallback : text;
    }

    private static int id(Context context, String name) {
        return UsageWidget.resource(context, "id", name);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
