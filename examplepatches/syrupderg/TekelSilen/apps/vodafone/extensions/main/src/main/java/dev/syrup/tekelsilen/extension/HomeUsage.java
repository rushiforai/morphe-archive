package dev.syrup.tekelsilen.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.reseam.runtime.Export;

import com.vodafone.selfservis.core.model.general.DetailedPackageInfo;
import com.vodafone.selfservis.core.model.general.GetPackageListWithDetail;

import dev.syrup.tekelsilen.vodafone.settings.OtherSettings;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Shows the tariff and the add-on packages on the home screen, in place of the small usage card: the
 * tariff above the bill, the add-ons below it. Built from the usages that the home screen loads anyway.
 *
 * <p>Until the current usages have arrived, the last known ones are shown, faded. This way the layout
 * does not change while the app starts.
 */
@SuppressWarnings("unused")
public final class HomeUsage {
    private static final String TAG = "TekelSilen";
    private static final String USAGES_LINK = "vfss://app/PACKAGES";
    private static final String PREFERENCES = "tekel_silen_usage";
    private static final long TIMEOUT_MS = 15_000;
    private static final float OUTDATED_ALPHA = 0.5f;

    private static final int RED = 0xFFE60000;
    private static final int TRACK = 0xFFE9E9E9;
    private static final int TEXT = 0xFF333333;
    private static final int SECONDARY = 0xFF7E7E7E;

    /** The small usage card of the home screen. Shown again if the usages do not arrive. */
    private final View original;
    private final LinearLayout tariff;
    private final LinearLayout packages;
    private boolean loaded;

    private HomeUsage(View original) {
        this.original = original;
        this.tariff = card(original.getContext());
        this.packages = card(original.getContext());
    }

    /** Called when the usage card is created. It is placed once it is on the screen. */
    @Export
    public static void onCreated(View original) {
        original.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                view.removeOnAttachStateChangeListener(this);
                of(view);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
            }
        });
    }

    /** Called each time the usage card has received usages, so also after a refresh. */
    @Export
    public static void onLoaded(View original, GetPackageListWithDetail usages) {
        if (usages == null) return;
        original.post(() -> {
            HomeUsage usage = of(original);
            if (usage != null) usage.show(usages, false);
        });
    }

    /** The usages shown for this card, placed on first use, or null where they do not fit. */
    private static HomeUsage of(View original) {
        Object tag = original.getTag();
        if (tag instanceof HomeUsage) return (HomeUsage) tag;
        try {
            return place(original);
        } catch (Throwable e) {
            Log.e(TAG, "Could not add usages to the home screen", e);
            return null;
        }
    }

    private static HomeUsage place(View original) {
        // The card is also used in lists, where there is no bill to put the packages below.
        if (!(original.getParent() instanceof LinearLayout)) return null;
        LinearLayout top = (LinearLayout) original.getParent();
        if (top.getId() != id(original, "offerBoxJoinedContainer")) return null;
        if (!(top.getParent() instanceof LinearLayout)) return null;
        LinearLayout home = (LinearLayout) top.getParent();
        View bill = home.findViewById(id(original, "lastInvoiceCardComponent"));
        View billRow = childOf(home, bill);
        if (billRow == null) return null;

        HomeUsage usage = new HomeUsage(original);
        original.setTag(usage);
        top.addView(usage.tariff, top.indexOfChild(original) + 1, margins(original, 8));
        home.addView(usage.packages, home.indexOfChild(billRow) + 1, margins(original, 16));
        usage.tariff.setVisibility(View.GONE);
        usage.packages.setVisibility(View.GONE);

        GetPackageListWithDetail saved = load(original.getContext());
        if (saved != null) usage.show(saved, true);
        original.postDelayed(usage::onTimeout, TIMEOUT_MS);
        return usage;
    }

    /** The child of the parent that holds the view, or null. */
    private static View childOf(ViewGroup parent, View view) {
        while (view != null) {
            ViewParent next = view.getParent();
            if (next == parent) return view;
            view = next instanceof View ? (View) next : null;
        }
        return null;
    }

    private void show(GetPackageListWithDetail usages, boolean outdated) {
        if (outdated && loaded) return;
        List<DetailedPackageInfo> all = usages.detailedPackageList == null
                ? null
                : usages.detailedPackageList.detailedPackageInfo;
        if (all == null || all.isEmpty()) return;
        List<DetailedPackageInfo> tariffPackages = new ArrayList<>();
        List<DetailedPackageInfo> addOns = new ArrayList<>();
        for (DetailedPackageInfo info : all) {
            if (info == null) continue;
            (DetailedPackageInfo.PACKAGE_TYPE_PACKAGE.equals(info.getPackageType()) ? tariffPackages : addOns).add(info);
        }

        fillTariff(tariffPackages, usages.tariffRenewalDateMsg);
        fillPackages(addOns);
        original.setVisibility(View.GONE);
        float alpha = outdated ? OUTDATED_ALPHA : 1;
        for (View view : new View[] {tariff, packages}) view.animate().alpha(alpha).setDuration(200);
        if (outdated) return;
        loaded = true;
        save(original.getContext(), usages);
    }

    /** Shows the small card again, which has its own data and can also show an error. */
    private void onTimeout() {
        if (loaded) return;
        original.setVisibility(View.VISIBLE);
        tariff.setVisibility(View.GONE);
        packages.setVisibility(View.GONE);
    }

    private void fillTariff(List<DetailedPackageInfo> items, String renewal) {
        tariff.removeAllViews();
        tariff.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
        if (items.isEmpty()) return;
        Context context = tariff.getContext();

        LinearLayout header = row(context);
        TextView title = text(context, App.string("remaining_tariff_label", "Tariff"), 16, TEXT, true);
        header.addView(title, weighted());
        TextView all = text(context, App.string("postpaid_remaining_usage_all_usages", "All usages"), 14, RED, false);
        header.addView(all);
        tariff.addView(header);
        tariff.setOnClickListener(view -> Links.open(USAGES_LINK, view.getContext()));
        if (!TextUtils.isEmpty(renewal)) tariff.addView(text(context, renewal, 12, SECONDARY, false));

        for (DetailedPackageInfo info : items) {
            space(tariff, 12);
            tariff.addView(usageView(context, info, label(info)));
        }
    }

    private void fillPackages(List<DetailedPackageInfo> items) {
        packages.removeAllViews();
        packages.setVisibility(items.isEmpty() ? View.GONE : View.VISIBLE);
        if (items.isEmpty()) return;
        Context context = packages.getContext();

        packages.addView(text(context, App.string("tariff_add_on_packs", "Add-on packages"), 16, TEXT, true));
        packages.setOnClickListener(view -> Links.open(USAGES_LINK, view.getContext()));
        for (DetailedPackageInfo info : items) {
            space(packages, 12);
            String name = info.getDescription();
            String label = label(info);
            packages.addView(usageView(context, info, TextUtils.isEmpty(name) ? label : label + " - " + name));
            String end = endDate(info.getEndDate());
            if (end != null) packages.addView(text(context, end, 12, SECONDARY, false));
        }
    }

    /** A name, the size, a bar of what is left, and what is left and used below it. */
    private static View usageView(Context context, DetailedPackageInfo info, String name) {
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);

        boolean unlimited = info.isUnlimited();
        String total = unlimited ? App.string("unlimited", "Unlimited") : UsedAmount.total(info);
        LinearLayout top = row(context);
        TextView title = text(context, name, 14, TEXT, true);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        top.addView(title, weighted());
        if (total != null) top.addView(text(context, total, 14, TEXT, true));
        view.addView(top);

        double share = unlimited ? 1 : remainingRatio(info);
        int color = UsageColors.enabled() ? UsageColors.of(share) : RED;
        UsageBar bar = new UsageBar(context, color, TRACK, share, unlimited);
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UsageBar.height(context));
        // The glow takes 1dp above and below the bar.
        barParams.topMargin = dp(context, 5);
        barParams.bottomMargin = dp(context, 3);
        view.addView(bar, barParams);

        if (unlimited) return view;
        LinearLayout bottom = row(context);
        String left = UsedAmount.left(info);
        bottom.addView(text(context, left == null ? "" : UsedAmount.leftText(left), 12, TEXT, false), weighted());
        String used = OtherSettings.usedAmounts.getValue() ? UsedAmount.of(info) : null;
        if (used != null) bottom.addView(text(context, UsedAmount.usedText(used), 12, SECONDARY, false));
        view.addView(bottom);
        return view;
    }

    static double remainingRatio(DetailedPackageInfo info) {
        if (info.getCredit() == null || info.getInitialCredit() == null) return 0;
        float total = info.getInitialCredit().getValue();
        if (total <= 0) return 0;
        String unit = info.getCredit().unit;
        String totalUnit = info.getInitialCredit().unit;
        double left = info.getCredit().getValue() * unitScale(unit) / unitScale(totalUnit);
        return Math.max(0, Math.min(1, left / total));
    }

    private static double unitScale(String unit) {
        if (unit == null) return 1;
        switch (unit.toUpperCase()) {
            case "KB": return 1024;
            case "MB": return 1024 * 1024;
            case "GB": return 1024 * 1024 * 1024;
            default: return 1;
        }
    }

    /** For example "End date: 22 Aralık, 00:00", as the app shows it, or null. */
    private static String endDate(String date) {
        if (TextUtils.isEmpty(date)) return null;
        try {
            String shown = OffsetDateTime.parse(date)
                    .format(DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale.getDefault()));
            return App.string("remaining_end_date_template", "End date: %s").replace("%s", shown);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** What the package is for, in the words of the app. */
    static String label(DetailedPackageInfo info) {
        String type = info.getTrafficType();
        if (DetailedPackageInfo.TRAFFIC_TYPE_DATA.equals(type)) return App.string("remaining_internet_label", "Internet");
        if (DetailedPackageInfo.TRAFFIC_TYPE_VOICE.equals(type)) return App.string("remaining_minutes_label", "Minutes");
        if (DetailedPackageInfo.TRAFFIC_TYPE_SMS.equals(type)) return App.string("remaining_sms_short_label", "SMS");
        String name = info.getDescription();
        return name == null ? "" : name;
    }

    private static LinearLayout card(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(context, 16);
        card.setPadding(padding, padding, padding, padding);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(context, 8));
        card.setBackground(background);
        card.setElevation(dp(context, 2));
        return card;
    }

    private static LinearLayout row(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private static TextView text(Context context, String value, int sizeSp, int color, boolean bold) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        text.setTextColor(color);
        if (bold) text.setTypeface(text.getTypeface(), Typeface.BOLD);
        return text;
    }

    private static LinearLayout.LayoutParams weighted() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
    }

    private static void space(LinearLayout parent, int heightDp) {
        parent.addView(new View(parent.getContext()),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(parent.getContext(), heightDp)));
    }

    private static LinearLayout.LayoutParams margins(View view, int bottomDp) {
        Context context = view.getContext();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(context, 16), dp(context, 8), dp(context, 16), dp(context, bottomDp));
        return params;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }

    // The last usages, so that the home screen does not change its layout while they load.

    static GetPackageListWithDetail load(Context context) {
        try {
            String json = preferences(context).getString("usages", null);
            return json == null ? null : GetPackageListWithDetail.loadFromJson(json);
        } catch (Throwable e) {
            Log.e(TAG, "Could not load the saved usages", e);
            return null;
        }
    }

    static void save(Context context, GetPackageListWithDetail usages) {
        try {
            preferences(context).edit()
                    .putString("usages", usages.toJson())
                    .putLong("saved", System.currentTimeMillis())
                    .apply();
        } catch (Throwable e) {
            Log.e(TAG, "Could not save the usages", e);
        }
    }

    /** When the saved usages arrived, or 0. */
    static long savedAt(Context context) {
        return preferences(context).getLong("saved", 0);
    }

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
