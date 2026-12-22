package dev.syrup.tekelsilen.extension;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import app.reseam.runtime.Export;

import com.vodafone.selfservis.core.model.general.DetailedPackageInfo;
import com.vodafone.selfservis.core.model.general.GetPackageListWithDetail;

import dev.syrup.tekelsilen.vodafone.settings.WidgetSettings;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * A home screen widget with what is left of the tariff and the add-on packages.
 *
 * <p>It comes in four sizes, which all follow the widget settings and change layout as they are resized.
 * The widget cannot sign in by itself, so it shows the usages that the app loaded last, with the time
 * they arrived. They are saved whenever the app's home screen loads them, and tapping the widget opens it.
 * The patch adds the layouts and texts named below.
 */
@SuppressWarnings("unused")
public class UsageWidget extends AppWidgetProvider {
    private static final String TAG = "TekelSilen";

    /** Fixed colors, for Android before 12, which has no colors of the wallpaper. */
    private static final int TEXT = 0xFF1F1F1F;
    private static final int SECONDARY = 0xFF5F6368;
    private static final int DARK_TEXT = 0xFFF1F3F4;
    private static final int DARK_SECONDARY = 0xFFBDC1C6;
    /** Below this share of the package left, the bar turns red. */
    private static final double LOW_SHARE = 0.2;

    /** The height a row takes, and the header, to fit as many rows as the widget is high. */
    private static final int ROW_DP = 44;
    private static final int HEADER_DP = 60;
    private static final int MOST_ROWS = 8;

    /** The small widget, 1×1: the first usage it shows, in large type. */
    public static final class Small extends UsageWidget {}

    /** The medium widget, 2×2. */
    public static final class Medium extends UsageWidget {}

    /** The large widget, 4×4, with room for every usage. */
    public static final class Large extends UsageWidget {}

    private static final Class<?>[] SIZES = {UsageWidget.class, Small.class, Medium.class, Large.class};

    /** Below these sizes, in dp, a widget shows one usage in large type. */
    private static final int COMPACT_WIDTH = 110;
    private static final int COMPACT_HEIGHT = 100;
    /** Below this width, the rows leave out the size of the package. */
    private static final int NARROW_WIDTH = 230;

    /** Called after the home screen has loaded the usages. */
    @Export
    public static void onLoaded(View card, GetPackageListWithDetail usages) {
        if (card == null || usages == null || usages.detailedPackageList == null) return;
        List<DetailedPackageInfo> all = usages.detailedPackageList.detailedPackageInfo;
        if (all == null || all.isEmpty()) return;
        Context context = card.getContext().getApplicationContext();
        HomeUsage.save(context, usages);
        refresh(context);
    }

    /** Called after one of the widget settings changed. */
    @Export
    public static void onSettingChanged(Context context) {
        refresh(context.getApplicationContext());
    }

    /** Draws every widget again. */
    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        for (Class<?> size : SIZES) {
            for (int id : manager.getAppWidgetIds(new ComponentName(context, size))) draw(context, manager, id);
        }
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
            Log.e(TAG, "Could not draw the usage widget", e);
        }
    }

    private static RemoteViews views(Context context, Bundle options) {
        // In portrait a widget is as wide as its smallest width and as high as its largest height.
        int width = options == null ? 0 : options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
        int height = options == null ? 0 : options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        boolean compact = width > 0 && height > 0 && (width < COMPACT_WIDTH || height < COMPACT_HEIGHT);
        Colors colors = new Colors(context);
        List<DetailedPackageInfo> items = items(HomeUsage.load(context));

        RemoteViews views = new RemoteViews(context.getPackageName(),
                resource(context, "layout", compact ? "tekel_silen_widget_small" : "tekel_silen_widget"));
        int root = resource(context, "id", "tekel_silen_widget");
        colors.background(views, root);
        Intent open = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (open != null) {
            views.setOnClickPendingIntent(root, PendingIntent.getActivity(context, 0, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }

        if (compact) fillSmall(context, views, items, colors);
        else fillList(context, views, items, colors, width > 0 && width < NARROW_WIDTH, height);
        return views;
    }

    /** One usage: its name, what is left, and the bar. */
    private static void fillSmall(Context context, RemoteViews views, List<DetailedPackageInfo> items, Colors colors) {
        int name = resource(context, "id", "tekel_silen_widget_name");
        int amount = resource(context, "id", "tekel_silen_widget_amount");
        int bar = resource(context, "id", "tekel_silen_widget_bar");
        colors.secondary(views, name);
        colors.text(views, amount);
        if (items.isEmpty()) {
            views.setTextViewText(name, context.getString(resource(context, "string", "tekel_silen_widget_title")));
            views.setTextViewText(amount, "–");
            views.setProgressBar(bar, 1000, 0, false);
            colors.bar(views, bar, false);
            return;
        }
        DetailedPackageInfo info = items.get(0);
        views.setTextViewText(name, HomeUsage.label(info));
        views.setTextViewText(amount, amount(info, true));
        setBar(context, views, info, colors);
    }

    /** A header with the time of the usages, then as many rows as fit. */
    private static void fillList(Context context, RemoteViews views, List<DetailedPackageInfo> items,
            Colors colors, boolean narrow, int height) {
        int rows = resource(context, "id", "tekel_silen_widget_rows");
        int title = resource(context, "id", "tekel_silen_widget_title");
        int updated = resource(context, "id", "tekel_silen_widget_updated");
        int empty = resource(context, "id", "tekel_silen_widget_empty");
        colors.text(views, title);
        colors.secondary(views, updated);
        colors.secondary(views, empty);
        views.setImageViewResource(resource(context, "id", "tekel_silen_widget_icon"),
                context.getApplicationInfo().icon);

        views.removeAllViews(rows);
        views.setViewVisibility(empty, items.isEmpty() ? View.VISIBLE : View.GONE);
        // A narrow widget leaves out the time, so that the title fits.
        views.setViewVisibility(updated, items.isEmpty() || narrow ? View.GONE : View.VISIBLE);
        if (items.isEmpty()) return;

        views.setTextViewText(updated, updatedText(context, HomeUsage.savedAt(context)));
        int fits = height <= 0 ? 3 : Math.max(1, (height - HEADER_DP) / ROW_DP);
        int row = resource(context, "layout", "tekel_silen_widget_row");
        int name = resource(context, "id", "tekel_silen_widget_name");
        int amount = resource(context, "id", "tekel_silen_widget_amount");
        for (DetailedPackageInfo info : items.subList(0, Math.min(Math.min(fits, MOST_ROWS), items.size()))) {
            RemoteViews line = new RemoteViews(context.getPackageName(), row);
            line.setTextViewText(name, name(info));
            colors.text(line, name);
            line.setTextViewText(amount, amount(info, narrow));
            colors.secondary(line, amount);
            setBar(context, line, info, colors);
            views.addView(rows, line);
        }
    }

    /**
     * Shows the bar of a usage: the usual one, or the red one when little is left. Both are in the layout,
     * as widgets cannot change a bar's picture before Android 12.
     */
    private static void setBar(Context context, RemoteViews views, DetailedPackageInfo info, Colors colors) {
        int bar = resource(context, "id", "tekel_silen_widget_bar");
        int low = resource(context, "id", "tekel_silen_widget_bar_low");
        double left = info.isUnlimited() ? 1 : HomeUsage.remainingRatio(info);
        boolean byUsage = colors.wallpaper && UsageColors.enabled();
        boolean isLow = !byUsage && left < LOW_SHARE;
        int shown = isLow ? low : bar;
        views.setViewVisibility(bar, isLow ? View.GONE : View.VISIBLE);
        views.setViewVisibility(low, isLow ? View.VISIBLE : View.GONE);
        views.setProgressBar(shown, 1000, progress(info), false);
        colors.bar(views, shown, isLow);
        if (byUsage) views.setColorStateList(shown, "setProgressTintList", ColorStateList.valueOf(UsageColors.of(left)));
    }

    /**
     * The colors of the phone's theme, which the home screen follows, not the app's. From Android 12 on they
     * are the patch's color resources, from the wallpaper, which the home screen looks up itself, so they
     * follow the theme and the wallpaper at once. Before, they are fixed, for the theme of the moment.
     */
    private static final class Colors {
        final Context context;
        final boolean wallpaper = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        final boolean dark = (Resources.getSystem().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        Colors(Context context) {
            this.context = context;
        }

        void background(RemoteViews views, int root) {
            boolean darkPicture = dark && !wallpaper;
            views.setInt(root, "setBackgroundResource",
                    resource(context, "xml", darkPicture ? "tekel_silen_widget_dark" : "tekel_silen_widget_light"));
            if (wallpaper) views.setColorStateList(root, "setBackgroundTintList", color("background"));
        }

        void text(RemoteViews views, int id) {
            if (wallpaper) views.setColor(id, "setTextColor", color("text"));
            else views.setTextColor(id, dark ? DARK_TEXT : TEXT);
        }

        void secondary(RemoteViews views, int id) {
            if (wallpaper) views.setColor(id, "setTextColor", color("secondary"));
            else views.setTextColor(id, dark ? DARK_SECONDARY : SECONDARY);
        }

        /** The red bar keeps its color; only its track follows the wallpaper. */
        void bar(RemoteViews views, int id, boolean low) {
            if (!wallpaper) return;
            if (!low) views.setColorStateList(id, "setProgressTintList", color("bar"));
            views.setColorStateList(id, "setProgressBackgroundTintList", color("track"));
        }

        private int color(String name) {
            return resource(context, "color", "tekel_silen_widget_" + name);
        }
    }

    /** The tariff's packages first, as the app lists them, then the add-ons, as the settings choose. */
    private static List<DetailedPackageInfo> items(GetPackageListWithDetail usages) {
        List<DetailedPackageInfo> tariff = new ArrayList<>();
        List<DetailedPackageInfo> addOns = new ArrayList<>();
        if (usages == null || usages.detailedPackageList == null) return tariff;
        List<DetailedPackageInfo> all = usages.detailedPackageList.detailedPackageInfo;
        if (all == null) return tariff;
        for (DetailedPackageInfo info : all) {
            if (info == null || !isShown(info.getTrafficType())) continue;
            if (DetailedPackageInfo.PACKAGE_TYPE_PACKAGE.equals(info.getPackageType())) tariff.add(info);
            else if (WidgetSettings.widgetAddOns.getValue()) addOns.add(info);
        }
        tariff.addAll(addOns);
        return tariff;
    }

    private static boolean isShown(String type) {
        if (DetailedPackageInfo.TRAFFIC_TYPE_DATA.equals(type)) return WidgetSettings.widgetInternet.getValue();
        if (DetailedPackageInfo.TRAFFIC_TYPE_VOICE.equals(type)) return WidgetSettings.widgetMinutes.getValue();
        if (DetailedPackageInfo.TRAFFIC_TYPE_SMS.equals(type)) return WidgetSettings.widgetSms.getValue();
        return true;
    }

    private static int progress(DetailedPackageInfo info) {
        return info.isUnlimited() ? 1000 : (int) Math.round(1000 * HomeUsage.remainingRatio(info));
    }

    private static String name(DetailedPackageInfo info) {
        String label = HomeUsage.label(info);
        if (DetailedPackageInfo.PACKAGE_TYPE_PACKAGE.equals(info.getPackageType())) return label;
        String description = info.getDescription();
        return TextUtils.isEmpty(description) || description.equals(label) ? label : label + " - " + description;
    }

    /** For example "2.9 GB / 60 GB", or "2.9 GB" when short. */
    private static String amount(DetailedPackageInfo info, boolean shortly) {
        if (info.isUnlimited()) return App.string("unlimited", "Unlimited");
        String left = UsedAmount.left(info);
        String total = UsedAmount.total(info);
        if (left == null) return total == null ? "" : total;
        return total == null || shortly ? left : left + " / " + total;
    }

    /** The time of the usages, and the day if it was not today. */
    private static String updatedText(Context context, long saved) {
        if (saved <= 0) return "";
        return DateUtils.isToday(saved)
                ? DateFormat.getTimeInstance(DateFormat.SHORT).format(saved)
                : DateUtils.formatDateTime(context, saved,
                        DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_MONTH);
    }

    private static int resource(Context context, String type, String name) {
        int id = context.getResources().getIdentifier(name, type, context.getPackageName());
        if (id == 0) throw new IllegalStateException("No " + type + " " + name);
        return id;
    }
}
