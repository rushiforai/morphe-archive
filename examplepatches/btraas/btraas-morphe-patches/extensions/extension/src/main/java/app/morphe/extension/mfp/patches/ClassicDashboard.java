package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.mfp.patches.ClassicDashboardViews.Arc;
import app.morphe.extension.mfp.patches.ClassicDashboardViews.Bar;
import app.morphe.extension.mfp.patches.ClassicDashboardViews.BarChart;
import app.morphe.extension.mfp.patches.ClassicDashboardViews.Dots;
import app.morphe.extension.mfp.patches.ClassicDashboardViews.LineChart;
import app.morphe.extension.mfp.patches.ClassicDashboardViews.Pager;
import app.morphe.extension.mfp.patches.ClassicDashboardViews.Ring;
import app.morphe.extension.mfp.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Classic dashboard (MyFitnessPal before April 2026) shown over the Today tab.
 * <p>
 * Layout and sizes follow the 26.14 dashboard: a header with avatar, logo and messages,
 * "Today" with Edit, the logging progress card, a pager of nutrient cards (Calories, Macros,
 * Heart Healthy, Low Carb), Steps and Exercise cards, optional nutrient goal cards,
 * a pager with the Weight and Steps charts, and Discover.
 * Premium-only cards are shown with their data.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class ClassicDashboard {

    // region Colors (MFP light and dark theme tokens)

    private final boolean dark;
    private final int brandPrimary;
    private final int brandSecondary = 0xFF2583FF;
    private final int brandSecondaryBg;
    private final int brandTertiary = 0xFF36C682;
    private final int brandQuaternary = 0xFFEB3762;
    private final int carbColor = 0xFF2BB9B0;
    private final int fatColor;
    private final int exerciseColor = 0xFFFA9B31;
    private final int textPrimary;
    private final int textSecondary;
    private final int neutralsQuaternary;
    private final int trackColor;
    private final int background;
    private final int cardColor;
    private final int midground1;

    // endregion

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    public static boolean enabled() {
        try {
            return isPatchIncluded() && Settings.CLASSIC_DASHBOARD.get();
        } catch (Exception ex) {
            return false;
        }
    }

    private static final int TAG_KEY = 0x7E0FDA5B;
    /** How often the tab and the shown values are checked while the main screen is in the foreground. */
    private static final long REFRESH_MILLIS = 500;

    /** Adds the classic dashboard to the main screen. Called when the main screen starts. */
    public static void attach(Activity activity) {
        if (!enabled()) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor.getTag(TAG_KEY) != null) return;
            ClassicDashboardData.relabelTodayTab(activity);
            ClassicDashboard dashboard = new ClassicDashboard(activity);
            decor.setTag(TAG_KEY, dashboard);
            dashboard.install();
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDashboard attach failure", ex);
        }
    }

    private final Activity activity;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ClassicDashboardData data;
    private FrameLayout root;
    private LinearLayout list;
    private ScrollView scroll;
    private LinearLayout header;
    private TextView logo;
    private View premiumPill;
    private boolean editMode;
    private String lastRendered;
    private int nutrientPage;
    private int progressPage;

    private ClassicDashboard(Activity activity) {
        this.activity = activity;
        this.data = new ClassicDashboardData(activity);
        int night = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        dark = night == Configuration.UI_MODE_NIGHT_YES;
        // The app's own theme colors, so light and dark mode match the rest of the app.
        brandPrimary = themeColor("colorBrandPrimary", dark ? 0xFF4C94FF : 0xFF0066EE);
        brandSecondaryBg = themeColor("colorBrandSecondaryBG", dark ? 0xFF1C2F4D : 0xFFC9E0FF);
        fatColor = dark ? 0xFFB15CD0 : 0xFF6C0C8E;
        textPrimary = themeColor("colorNeutralsPrimary", dark ? 0xFFFFFFFF : 0xFF000000);
        textSecondary = themeColor("colorNeutralsSecondary", dark ? 0xFFAEAEB2 : 0xFF6C6C70);
        neutralsQuaternary = themeColor("colorNeutralsQuaternary", dark ? 0xFF48484A : 0xFFBCBCC0);
        trackColor = themeColor("colorNeutralsBackground", dark ? 0xFF2C2C2E : 0xFFEBEBF0);
        background = themeColor("colorNeutralsInverse", dark ? 0xFF000000 : 0xFFFFFFFF);
        cardColor = themeColor("colorNeutralsMidground2", dark ? 0xFF1C1C1E : 0xFFFFFFFF);
        midground1 = themeColor("colorNeutralsMidground1", dark ? 0xFF0E0E10 : 0xFFF6F6F8);
    }

    private int themeColor(String attr, int fallback) {
        try {
            int anyId = ResourceUtils.getDrawableIdentifier("ic_avatar_placeholder");
            String pkg = activity.getResources().getResourcePackageName(anyId);
            int id = activity.getResources().getIdentifier(attr, "attr", pkg);
            if (id == 0) return fallback;
            TypedValue value = new TypedValue();
            if (!activity.getTheme().resolveAttribute(id, value, true)) return fallback;
            if (value.resourceId != 0) return activity.getColor(value.resourceId);
            return value.data;
        } catch (Exception ex) {
            return fallback;
        }
    }

    // region Attach and visibility

    private void install() {
        // The decor view, so the dashboard also paints behind the status bar.
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout content = (FrameLayout) decor;

        root = new FrameLayout(activity);
        root.setBackgroundColor(background);
        root.setClickable(true); // The Today screen below must not get touches.
        root.setVisibility(View.GONE);

        scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        header = buildHeader();
        root.addView(header, new FrameLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT));

        content.addView(root, new FrameLayout.LayoutParams(-1, -1));
        scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> onScrolled(y));

        root.getViewTreeObserver().addOnGlobalLayoutListener(this::fitBetweenBars);
        // Reload when the screen comes back: food and exercise are logged on other screens.
        new ScreenLoop(activity, REFRESH_MILLIS, this::refresh, data::invalidate).start();
    }

    /** Below the status bar, above the tab bar, and only while the Today tab is selected. */
    private void fitBetweenBars() {
        WindowInsets insets = root.getRootWindowInsets();
        int statusBar = insets == null ? 0 : insets.getInsets(WindowInsets.Type.statusBars()).top;
        int[] origin = new int[2];
        root.getLocationOnScreen(origin);
        int top = Math.max(0, statusBar - origin[1]);
        if (header.getPaddingTop() != top) {
            header.setPadding(header.getPaddingLeft(), top, header.getPaddingRight(), header.getPaddingBottom());
        }
        // The tab bar container; the tab bar view itself is taller, with room for the add button.
        int containerId = ResourceUtils.getIdIdentifier("bottomContainer");
        View tabBar = containerId == 0 ? null : root.getRootView().findViewById(containerId);
        if (tabBar == null) tabBar = TabBarView.find(root.getRootView());
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) root.getLayoutParams();
        if (tabBar != null && tabBar.isShown() && tabBar.getHeight() > 0 && root.getHeight() > 0) {
            // End the dashboard where the tab bar starts.
            int[] bar = new int[2];
            int[] own = new int[2];
            tabBar.getLocationOnScreen(bar);
            root.getLocationOnScreen(own);
            int overlap = own[1] + root.getHeight() - bar[1];
            if (overlap != 0) {
                params.bottomMargin = Math.max(0, params.bottomMargin + overlap);
                root.setLayoutParams(params);
            }
        }
        int listTop = header.getHeight();
        if (list.getPaddingTop() != listTop) list.setPadding(0, listTop, 0, list.getPaddingBottom());
    }

    private Integer appStatusBarColor;

    /**
     * Gives the status bar the dashboard's background while it shows, so the header is flush
     * with it. Where the app draws edge to edge the dashboard already paints behind it.
     */
    @SuppressWarnings("deprecation")
    private void paintStatusBar(boolean show) {
        android.view.Window window = activity.getWindow();
        if (show) {
            int current = window.getStatusBarColor();
            if (current == background) return;
            appStatusBarColor = current;
            window.setStatusBarColor(background);
        } else if (appStatusBarColor != null) {
            window.setStatusBarColor(appStatusBarColor);
            appStatusBarColor = null;
        }
    }

    private void refresh() {
        try {
            boolean show = enabled() && data.isTodayTabSelected();
            if (show != (root.getVisibility() == View.VISIBLE)) {
                root.setVisibility(show ? View.VISIBLE : View.GONE);
                if (show) {
                    lastRendered = null;
                    data.invalidate();
                }
            }
            // The app sets its own color again when the tab changes.
            paintStatusBar(show);
            if (show && activity.hasWindowFocus()) {
                data.update();
                String snapshot = data.snapshot() + editMode;
                if (!snapshot.equals(lastRendered)) {
                    lastRendered = snapshot;
                    render();
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "ClassicDashboard refresh failure", ex);
        }
    }

    // endregion

    // region Header

    private LinearLayout buildHeader() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(background);
        box.setClickable(true);

        FrameLayout row = new FrameLayout(activity);
        row.setPadding(dp(16), dp(8), dp(16), dp(8));

        ImageView avatar = new ImageView(activity);
        avatar.setImageDrawable(drawable("ic_avatar_placeholder"));
        avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
        avatar.setOnClickListener(v -> data.openProfile());
        // A fixed size, like the bell. A share of the screen width is too large on wide screens.
        int avatarSize = dp(40);
        row.addView(avatar, new FrameLayout.LayoutParams(avatarSize, avatarSize, Gravity.START | Gravity.CENTER_VERTICAL));

        LinearLayout middle = new LinearLayout(activity);
        middle.setOrientation(LinearLayout.VERTICAL);
        middle.setGravity(Gravity.CENTER_HORIZONTAL);
        logo = text("myfitnesspal", 30, brandPrimary, true);
        logo.setGravity(Gravity.CENTER);
        logo.setIncludeFontPadding(false);
        middle.addView(logo);
        if (!HidePremiumPromotionsPatch.hideGoPremiumButton()) {
            TextView pill = text("Go Premium", 15, 0xFF000000, true);
            pill.setGravity(Gravity.CENTER);
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{0xFFFDC14A, 0xFFFBDE8A});
            bg.setCornerRadius(dp(100));
            pill.setBackground(bg);
            pill.setOnClickListener(v -> data.openUpsell());
            int width = Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.62f);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, dp(33));
            params.topMargin = dp(10);
            middle.addView(pill, params);
            premiumPill = pill;
        }
        row.addView(middle, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));

        ImageView bell = new ImageView(activity);
        bell.setTag("bell");
        bell.setScaleType(ImageView.ScaleType.CENTER);
        bell.setImageDrawable(drawable("morphe_classic_ic_bell_no_notifications"));
        bell.setBackground(ripple(true));
        bell.setOnClickListener(v -> data.openMessages());
        row.addView(bell, new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));

        box.addView(row);
        return box;
    }

    /**
     * The logo fades and the Go Premium pill moves up into its place as in the classic header.
     * Without the pill the logo stays, so the header is never blank.
     */
    private void onScrolled(int y) {
        float fraction = Math.min(1f, y / (float) dp(60));
        if (logo != null && premiumPill != null) logo.setAlpha(1 - fraction);
        if (premiumPill != null) premiumPill.setTranslationY(-fraction * (logo.getHeight()));
        if (logo != null && premiumPill != null) {
            logo.setTranslationY(-fraction * dp(10));
        }
        header.setElevation(fraction * dp(4));
    }

    // endregion

    // region Render

    private void render() {
        int scrollY = scroll.getScrollY();
        list.removeAllViews();

        if (!editMode) list.addView(todayRow());
        if (editMode || Settings.CLASSIC_DASHBOARD_LOGGING_CARD.get()) {
            list.addView(loggingProgressCard());
        }
        list.addView(nutrientPager());
        list.addView(goalCards());
        list.addView(progressPager());
        if (!editMode) list.addView(discover());
        updateEditChrome();
        scroll.post(() -> scroll.scrollTo(0, scrollY));
    }

    private View todayRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(8), dp(20), dp(8));
        TextView title = text(editMode ? "Edit Dashboard" : "Today", editMode ? 20 : 34, textPrimary, true);
        row.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        if (!editMode) {
            TextView edit = text("Edit", 16, brandPrimary, true);
            edit.setGravity(Gravity.CENTER);
            edit.setPadding(dp(20), dp(6), dp(20), dp(6));
            edit.setBackground(rounded(dark ? 0xFF1C2F4D : 0xFFE5F0FF, dp(100)));
            edit.setOnClickListener(v -> setEditMode(true));
            row.addView(edit);
        } else {
            title.setGravity(Gravity.CENTER);
        }
        return row;
    }

    private void setEditMode(boolean on) {
        editMode = on;
        lastRendered = null;
        if (on) scroll.scrollTo(0, 0);
        handler.post(() -> {
            lastRendered = data.snapshot() + editMode;
            render();
        });
    }

    private View doneButton;
    private View editTitle;

    /** Edit mode: the header shows only "Edit Dashboard", and Done Editing floats at the bottom. */
    private void updateEditChrome() {
        if (editTitle == null) {
            TextView title = text("Edit Dashboard", 18, textPrimary, true);
            title.setGravity(Gravity.CENTER);
            title.setPadding(0, dp(16), 0, dp(16));
            header.addView(title, new LinearLayout.LayoutParams(-1, -2));
            editTitle = title;

            TextView done = text("Done Editing", 17, 0xFFFFFFFF, true);
            done.setGravity(Gravity.CENTER);
            done.setBackground(rounded(brandPrimary, dp(100)));
            done.setElevation(dp(4));
            done.setOnClickListener(v -> setEditMode(false));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, dp(48), Gravity.BOTTOM);
            params.setMargins(dp(20), 0, dp(20), dp(16));
            root.addView(done, params);
            doneButton = done;
        }
        header.getChildAt(0).setVisibility(editMode ? View.GONE : View.VISIBLE);
        editTitle.setVisibility(editMode ? View.VISIBLE : View.GONE);
        doneButton.setVisibility(editMode ? View.VISIBLE : View.GONE);
        list.setPadding(0, list.getPaddingTop(), 0, editMode ? dp(88) : 0);
    }

    // endregion

    // region Logging progress

    private View loggingProgressCard() {
        LinearLayout card = card();
        card.setPadding(dp(20), dp(16), dp(20), dp(20));

        FrameLayout top = new FrameLayout(activity);
        LinearLayout titles = new LinearLayout(activity);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setGravity(Gravity.CENTER_HORIZONTAL);
        titles.addView(text("Logging Progress", 16, textPrimary, false), centered());
        titles.addView(text(data.loggingTitle(), 24, textPrimary, true), centered());
        top.addView(titles, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_HORIZONTAL));
        if (!editMode) top.addView(addButton(v -> data.openFoodSearch()), new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.END));
        card.addView(top);

        Arc arc = new Arc(activity, trackColor, 0xFF8F7CF8, 0xFF5D5FEF);
        arc.set(data.loggingFraction());
        LinearLayout.LayoutParams arcParams = new LinearLayout.LayoutParams(-1, dp(56));
        arcParams.topMargin = dp(8);
        card.addView(arc, arcParams);

        LinearLayout descRow = new LinearLayout(activity);
        descRow.setGravity(Gravity.CENTER_VERTICAL);
        descRow.setPadding(0, dp(20), 0, 0);
        descRow.addView(text(data.loggingDescription(), 16, textSecondary, false), new LinearLayout.LayoutParams(0, -2, 1));
        descRow.addView(icon("morphe_classic_ic_system_chevron_right", textPrimary));
        card.addView(descRow);
        if (!editMode) card.setOnClickListener(v -> data.openFoodSearch());

        View result = !editMode ? card : editOverlay(card, "Show on dashboard",
                Settings.CLASSIC_DASHBOARD_LOGGING_CARD.get(), () -> {
                    Settings.CLASSIC_DASHBOARD_LOGGING_CARD.save(!Settings.CLASSIC_DASHBOARD_LOGGING_CARD.get());
                    lastRendered = null;
                });
        return wrapCard(result, dp(20), dp(12), dp(20), dp(20));
    }

    // endregion

    // region Nutrient pager

    private static final String CARD_CALORIES = "energy_breakdown";
    private static final String CARD_MACROS = "macros_remaining";
    private static final String CARD_HEART = "heart_healthy_remaining";
    private static final String CARD_LOW_CARB = "low_carb_remaining";

    private List<String> nutrientCardOrder() {
        List<String> order = new ArrayList<>(Arrays.asList(CARD_CALORIES, CARD_MACROS, CARD_HEART, CARD_LOW_CARB));
        if (data.nutrientDashboardLocked && HidePremiumPromotionsPatch.hidePremiumFeatures()) {
            order.remove(CARD_HEART);
            order.remove(CARD_LOW_CARB);
        }
        String top = Settings.CLASSIC_DASHBOARD_TOP_CARD.get();
        if (order.remove(top)) order.add(0, top);
        return order;
    }

    private View nutrientPager() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        Pager pager = new Pager(activity, 20, 33, 12);
        pager.setPadding(0, dp(5), 0, dp(16));
        int cardWidth = pager.pageWidth();
        int cardHeight = Math.round(cardWidth * 25f / 41f);
        for (String key : nutrientCardOrder()) {
            View content;
            switch (key) {
                case CARD_MACROS: content = macrosCard(); break;
                case CARD_HEART: content = heartCard(); break;
                case CARD_LOW_CARB: content = lowCarbCard(); break;
                default: content = caloriesCard(); break;
            }
            if (editMode) {
                boolean isDefault = key.equals(nutrientCardOrder().get(0));
                content = editOverlay(content, "Set as default", isDefault, () -> {
                    Settings.CLASSIC_DASHBOARD_TOP_CARD.save(key);
                    nutrientPage = 0;
                    lastRendered = null;
                });
            }
            FrameLayout holder = new FrameLayout(activity);
            holder.setPadding(0, dp(4), 0, dp(8));
            holder.setClipToPadding(false);
            holder.addView(content, new FrameLayout.LayoutParams(-1, cardHeight));
            pager.addPage(holder);
        }
        Dots dots = new Dots(activity, brandPrimary, neutralsQuaternary);
        dots.set(pager.pageCount(), Math.min(nutrientPage, pager.pageCount() - 1));
        pager.setListener(page -> {
            nutrientPage = page;
            dots.set(pager.pageCount(), page);
        });
        int start = Math.min(nutrientPage, pager.pageCount() - 1);
        pager.post(() -> {
            pager.scrollTo(start * (pager.pageWidth() + dp(12)), 0);
            pager.snapTo(start);
        });
        box.addView(pager, new LinearLayout.LayoutParams(-1, cardHeight + dp(5 + 16 + 12)));
        box.addView(dots, new LinearLayout.LayoutParams(-1, dp(12)));
        LinearLayout.LayoutParams spacer = new LinearLayout.LayoutParams(-1, dp(16));
        box.addView(new View(activity), spacer);
        return box;
    }

    private LinearLayout nutrientCardShell(String title, View.OnClickListener tap) {
        LinearLayout card = card();
        card.setPadding(dp(16), dp(12), dp(16), dp(10));
        FrameLayout top = new FrameLayout(activity);
        TextView titleView = text(title, 22, textPrimary, true);
        top.addView(titleView, new FrameLayout.LayoutParams(-2, -2, Gravity.START | Gravity.CENTER_VERTICAL));
        card.addView(top);
        if (!editMode) card.setOnClickListener(tap);
        return card;
    }

    private View caloriesCard() {
        ClassicDashboardData d = data;
        LinearLayout card = nutrientCardShell(d.energyLabel(), v -> d.openNutrition(0));
        card.addView(text(d.exerciseCounted ? "Remaining = Goal - Food + Exercise" : "Remaining = Goal - Food",
                14, textSecondary, false));

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setGravity(Gravity.CENTER_VERTICAL);

        float exercise = d.exerciseCounted ? d.exerciseCalories : 0;
        // From the rounded numbers shown next to it, so the sum adds up.
        float remaining = Math.round(d.calorieGoal) - Math.round(d.foodCalories) + Math.round(exercise);
        float total = d.calorieGoal + exercise;
        FrameLayout ringBox = new FrameLayout(activity);
        Ring ring = new Ring(activity, 10, trackColor, brandSecondary, dark ? 0xFF8FB8FF : 0xFF0052CC);
        float food = total <= 0 ? (d.foodCalories > 0 ? 1 : 0) : d.foodCalories / total;
        ring.set(food, 0);
        ringBox.addView(ring, new FrameLayout.LayoutParams(dp(131), dp(131), Gravity.CENTER));
        LinearLayout center = new LinearLayout(activity);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        center.addView(text(number(Math.abs(remaining)), 30, remaining < 0 ? 0xFFE53935 : textPrimary, true), centered());
        center.addView(text(remaining < 0 ? "Over" : "Remaining", 14, textPrimary, false), centered());
        ringBox.addView(center, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        body.addView(ringBox, new LinearLayout.LayoutParams(0, -1, 1.1f));

        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setGravity(Gravity.CENTER_VERTICAL);
        rows.addView(calorieRow("morphe_classic_ic_calories_base_goal", textSecondary, "Base Goal", d.calorieGoal));
        rows.addView(calorieRow("morphe_classic_ic_calories_food", brandSecondary, "Food", d.foodCalories));
        rows.addView(calorieRow("morphe_classic_ic_calories_burned", exerciseColor, "Exercise", d.exerciseCalories));
        body.addView(rows, new LinearLayout.LayoutParams(0, -1, 1));
        card.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        return card;
    }

    private View calorieRow(String iconName, int tint, String label, float value) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(4), 0, dp(4));
        ImageView icon = icon(iconName, 0);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(26), dp(26));
        iconParams.rightMargin = dp(14);
        row.addView(icon, iconParams);
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView labelView = text(label, 13, textPrimary, false);
        labelView.setIncludeFontPadding(false);
        texts.addView(labelView);
        TextView valueView = text(number(value), 16, textPrimary, true);
        valueView.setIncludeFontPadding(false);
        texts.addView(valueView);
        row.addView(texts);
        return row;
    }

    private View macrosCard() {
        ClassicDashboardData d = data;
        LinearLayout card = nutrientCardShell("Macros", v -> d.openNutrition(2));
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(8), 0, 0);
        row.addView(macroColumn(d.netCarbs ? "Net Carbs" : "Carbohydrates", carbColor,
                d.netCarbs ? d.netCarbsConsumed : d.carbs, d.netCarbs ? d.netCarbsGoal : d.carbsGoal),
                new LinearLayout.LayoutParams(0, -1, 1));
        row.addView(macroColumn("Fat", fatColor, d.fat, d.fatGoal), new LinearLayout.LayoutParams(0, -1, 1));
        row.addView(macroColumn("Protein", 0xFFC27400 | (dark ? 0x00303030 : 0), d.protein, d.proteinGoal),
                new LinearLayout.LayoutParams(0, -1, 1));
        card.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        return card;
    }

    private View macroColumn(String title, int color, float consumed, float goal) {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView name = text(title, 15, color, false);
        name.setGravity(Gravity.CENTER);
        name.setSingleLine(true);
        column.addView(name);

        FrameLayout ringBox = new FrameLayout(activity);
        Ring ring = new Ring(activity, 7, trackColor, color, color);
        ring.set(goal <= 0 ? (consumed > 0 ? 1 : 0) : consumed / goal, 0);
        ringBox.addView(ring, new FrameLayout.LayoutParams(dp(75), dp(75), Gravity.CENTER));
        LinearLayout center = new LinearLayout(activity);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);
        center.addView(text(number(consumed), 18, textPrimary, true), centered());
        center.addView(text("/" + number(goal) + "g", 13, textSecondary, false), centered());
        ringBox.addView(center, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        LinearLayout.LayoutParams ringParams = new LinearLayout.LayoutParams(-1, dp(83));
        ringParams.topMargin = dp(8);
        column.addView(ringBox, ringParams);

        float left = goal - consumed;
        TextView remaining = text(left >= 0 ? number(left) + "g left" : number(-left) + "g over", 14, textSecondary, false);
        remaining.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(-2, -2);
        leftParams.topMargin = dp(10);
        column.addView(remaining, leftParams);
        return column;
    }

    private View heartCard() {
        ClassicDashboardData d = data;
        if (lockNutrientCards()) {
            return lockedNutrientCard("Heart Healthy",
                    nutrientBarRow("Fat", d.fat, d.fatGoal, "g", brandTertiary),
                    nutrientBarRow("Sodium", d.sodium, d.sodiumGoal, "mg", brandTertiary),
                    nutrientBarRow("Cholesterol", d.cholesterol, d.cholesterolGoal, "mg", brandTertiary));
        }
        LinearLayout card = nutrientCardShell("Heart Healthy", v -> d.openNutrition(1));
        card.addView(nutrientBarRow("Fat", d.fat, d.fatGoal, "g", brandTertiary), barRowParams());
        card.addView(nutrientBarRow("Sodium", d.sodium, d.sodiumGoal, "mg", brandTertiary), barRowParams());
        card.addView(nutrientBarRow("Cholesterol", d.cholesterol, d.cholesterolGoal, "mg", brandTertiary), barRowParams());
        return card;
    }

    private View lowCarbCard() {
        ClassicDashboardData d = data;
        if (lockNutrientCards()) {
            return lockedNutrientCard("Low Carb",
                    nutrientBarRow("Net Carbs", d.netCarbsConsumed, d.netCarbsGoal, "g", brandSecondary),
                    nutrientBarRow("Sugar", d.sugar, d.sugarGoal, "g", brandSecondary),
                    nutrientBarRow("Fiber", d.fiber, d.fiberGoal, "g", brandSecondary));
        }
        LinearLayout card = nutrientCardShell("Low Carb", v -> d.openNutrition(1));
        card.addView(nutrientBarRow(d.netCarbs ? "Net Carbs" : "Carbohydrates",
                d.netCarbs ? d.netCarbsConsumed : d.carbs, d.netCarbs ? d.netCarbsGoal : d.carbsGoal, "g", brandSecondary), barRowParams());
        card.addView(nutrientBarRow("Sugar", d.sugar, d.sugarGoal, "g", brandSecondary), barRowParams());
        card.addView(nutrientBarRow("Fiber", d.fiber, d.fiberGoal, "g", brandSecondary), barRowParams());
        return card;
    }

    /**
     * Heart Healthy and Low Carb are Premium cards (the nutrient dashboard). Without Premium they
     * are shown locked, or left out when premium features are hidden.
     */
    private boolean lockNutrientCards() {
        return data.nutrientDashboardLocked;
    }

    /**
     * A Premium card without Premium, as in the classic app: its rows are frosted so nothing
     * can be read, with Go Premium over them. Tapping it opens the Premium offer.
     */
    private View lockedNutrientCard(String title, View... rowViews) {
        ClassicDashboardData d = data;
        LinearLayout card = nutrientCardShell(title, v -> d.openUpsell());
        FrameLayout body = new FrameLayout(activity);
        LinearLayout rows = new LinearLayout(activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        for (View row : rowViews) rows.addView(row, barRowParams());
        float radius = dp(10);
        rows.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                radius, radius, android.graphics.Shader.TileMode.DECAL));
        rows.setAlpha(0.5f);
        body.addView(rows, new FrameLayout.LayoutParams(-1, -1));

        TextView pill = text("Go Premium", 17, 0xFF000000, true);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(22), dp(10), dp(22), dp(10));
        GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFFFDC14A, 0xFFFBDE8A});
        background.setCornerRadius(dp(100));
        pill.setBackground(background);
        if (!editMode) pill.setOnClickListener(v -> d.openUpsell());
        body.addView(pill, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));

        card.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        return card;
    }

    private LinearLayout.LayoutParams barRowParams() {
        return new LinearLayout.LayoutParams(-1, 0, 1);
    }

    private View nutrientBarRow(String label, float consumed, float goal, String unit, int color) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout texts = new LinearLayout(activity);
        texts.setGravity(Gravity.CENTER_VERTICAL);
        texts.addView(text(label, 15, textPrimary, false), new LinearLayout.LayoutParams(0, -2, 1));
        texts.addView(text(number(consumed) + "/" + number(goal) + unit, 15, textPrimary, true));
        row.addView(texts);
        Bar bar = new Bar(activity, withAlpha(color, 0.2f), color);
        bar.set(goal <= 0 ? 0 : consumed / goal);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(10));
        params.topMargin = dp(6);
        row.addView(bar, params);
        return row;
    }

    // endregion

    // region Goal cards (Steps, Exercise, nutrient goals)

    private View goalCards() {
        List<View> cards = new ArrayList<>();
        cards.add(stepsCard());
        cards.add(exerciseCard());
        for (String nutrient : selectedGoalNutrients()) cards.add(nutrientGoalCard(nutrient));
        if (editMode) {
            while (cards.size() < 4) cards.add(addGoalCard());
        }
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), 0, dp(20), dp(8));
        int width = (activity.getResources().getDisplayMetrics().widthPixels - dp(52)) / 2;
        int height = Math.round(width * 0.75f);
        for (int i = 0; i < cards.size(); i += 2) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(cards.size(), i + 2); j++) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, height, 1);
                if (j % 2 == 1) params.leftMargin = dp(12);
                params.bottomMargin = dp(16);
                row.addView(cards.get(j), params);
            }
            if (cards.size() - i == 1) {
                LinearLayout.LayoutParams spacer = new LinearLayout.LayoutParams(0, height, 1);
                spacer.leftMargin = dp(12);
                row.addView(new View(activity), spacer);
            }
            box.addView(row);
        }
        return box;
    }

    private View stepsCard() {
        ClassicDashboardData d = data;
        LinearLayout card = smallCard("Steps");
        if (!d.hasStepSource) {
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(2), 0, 0);
            ImageView shoe = icon("morphe_classic_ic_user_steps", 0);
            row.addView(shoe, new LinearLayout.LayoutParams(dp(30), dp(30)));
            TextView text = text("Connect to track steps.", 16, textPrimary, false);
            text.setIncludeFontPadding(false);
            text.setPadding(dp(12), 0, dp(4), 0);
            row.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
            row.addView(icon("morphe_classic_ic_system_chevron_right", textPrimary));
            card.addView(row);
            if (!editMode) card.setOnClickListener(v -> d.openStepsSettings());
        } else {
            boolean achieved = d.stepGoal > 0 && d.steps >= d.stepGoal;
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(8), 0, 0);
            row.addView(icon(achieved ? "morphe_classic_ic_user_steps_goal_achieved" : "morphe_classic_ic_user_steps", 0),
                    new LinearLayout.LayoutParams(dp(30), dp(30)));
            TextView count = text(number(d.steps), 20, textPrimary, true);
            count.setPadding(dp(12), 0, 0, 0);
            row.addView(count);
            card.addView(row);
            card.addView(text("Goal: " + number(d.stepGoal) + " steps", 13, textSecondary, false));
            Bar bar = new Bar(activity, withAlpha(brandQuaternary, 0.2f), brandQuaternary);
            bar.set(d.stepGoal <= 0 ? 0 : d.steps / (float) d.stepGoal);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(8));
            params.topMargin = dp(8);
            card.addView(bar, params);
            if (!editMode) card.setOnClickListener(v -> d.openStepsProgress());
        }
        if (editMode) return editGoalOverlay(card, () -> d.openStepsSettings());
        return card;
    }

    private View exerciseCard() {
        ClassicDashboardData d = data;
        LinearLayout card = smallCard("Exercise");
        if (!editMode) {
            View add = addButton(v -> d.openAddExercise());
            ((FrameLayout) card.getChildAt(0)).addView(add, new FrameLayout.LayoutParams(dp(32), dp(32), Gravity.END | Gravity.CENTER_VERTICAL));
        }
        card.addView(exerciseRow("morphe_classic_ic_exercise_burned", number(d.exerciseCalories) + " cal"));
        card.addView(exerciseRow("morphe_classic_ic_exercise_time", d.exerciseTimeText()));
        if (!editMode) card.setOnClickListener(v -> d.openDiary());
        if (editMode) return editGoalOverlay(card, () -> d.openGoals());
        return card;
    }

    private View exerciseRow(String iconName, String value) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, 0);
        row.addView(icon(iconName, exerciseColor), new LinearLayout.LayoutParams(dp(30), dp(30)));
        TextView text = text(value, 20, textSecondary, true);
        text.setPadding(dp(12), 0, 0, 0);
        row.addView(text);
        return row;
    }

    private LinearLayout smallCard(String title) {
        LinearLayout card = card();
        card.setPadding(dp(16), dp(12), dp(16), dp(10));
        FrameLayout top = new FrameLayout(activity);
        top.addView(text(title, 16, textPrimary, true), new FrameLayout.LayoutParams(-2, -2, Gravity.START | Gravity.CENTER_VERTICAL));
        card.addView(top, new LinearLayout.LayoutParams(-1, dp(26)));
        return card;
    }

    /** Nutrient goal cards the user added (Edit, Add Goal Card), by nutrient key. */
    private List<String> selectedGoalNutrients() {
        List<String> result = new ArrayList<>();
        for (String key : Settings.CLASSIC_DASHBOARD_GOAL_CARDS.get().split(",")) {
            if (ClassicDashboardData.NUTRIENTS.containsKey(key) && !result.contains(key)) result.add(key);
        }
        return result.size() > 2 ? result.subList(0, 2) : result;
    }

    private View nutrientGoalCard(String key) {
        ClassicDashboardData d = data;
        String[] info = ClassicDashboardData.NUTRIENTS.get(key);
        float consumed = d.nutrient(key);
        float goal = d.nutrientGoal(key);
        LinearLayout card = smallCard(info[0]);
        TextView value = text(number(consumed) + " " + info[1], 20, textPrimary, true);
        value.setPadding(0, dp(8), 0, 0);
        card.addView(value);
        card.addView(text("Goal: " + number(goal) + " " + info[1], 13, textSecondary, false));
        Bar bar = new Bar(activity, withAlpha(brandPrimary, 0.2f), brandPrimary);
        bar.set(goal <= 0 ? 0 : consumed / goal);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(8));
        params.topMargin = dp(8);
        card.addView(bar, params);
        if (!editMode) {
            card.setOnClickListener(v -> d.openNutrition(1));
            return card;
        }
        // Edit: remove the card.
        FrameLayout frame = new FrameLayout(activity);
        blurForEdit(card);
        frame.addView(card, new FrameLayout.LayoutParams(-1, -1));
        TextView remove = outlinedButton("Remove");
        remove.setOnClickListener(v -> {
            List<String> keys = new ArrayList<>(selectedGoalNutrients());
            keys.remove(key);
            Settings.CLASSIC_DASHBOARD_GOAL_CARDS.save(String.join(",", keys));
            lastRendered = null;
        });
        // Above the card, which has a shadow and so draws over lower views.
        remove.setTranslationZ(dp(8));
        frame.addView(remove, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        return frame;
    }

    private View addGoalCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        GradientDrawable dashed = new GradientDrawable();
        dashed.setCornerRadius(dp(10));
        dashed.setStroke(dp(2), brandPrimary, dp(14), dp(8));
        card.setBackground(dashed);
        TextView plus = text("+", 30, brandPrimary, false);
        plus.setGravity(Gravity.CENTER);
        card.addView(plus, centered());
        card.addView(text("Add Goal Card", 15, brandPrimary, true), centered());
        card.setOnClickListener(v -> showAddGoalSheet());
        return card;
    }

    private void showAddGoalSheet() {
        List<String> keys = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (java.util.Map.Entry<String, String[]> entry : ClassicDashboardData.NUTRIENTS.entrySet()) {
            if (selectedGoalNutrients().contains(entry.getKey())) continue;
            keys.add(entry.getKey());
            names.add(entry.getValue()[0]);
        }
        new android.app.AlertDialog.Builder(activity)
                .setTitle("Track today's progress…")
                .setItems(names.toArray(new String[0]), (dialog, which) -> {
                    List<String> selected = new ArrayList<>(selectedGoalNutrients());
                    selected.add(keys.get(which));
                    Settings.CLASSIC_DASHBOARD_GOAL_CARDS.save(String.join(",", selected));
                    lastRendered = null;
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    // endregion

    // region Progress pager (Weight, Steps)

    private View progressPager() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        Pager pager = new Pager(activity, 20, 33, 12);
        pager.setPadding(0, dp(5), 0, dp(16));
        int width = pager.pageWidth();
        int height = Math.round(width * 0.87f);
        for (View page : new View[]{weightCard(), stepsChartCard()}) {
            FrameLayout holder = new FrameLayout(activity);
            holder.setPadding(0, dp(4), 0, dp(8));
            holder.setClipToPadding(false);
            holder.addView(page, new FrameLayout.LayoutParams(-1, height));
            pager.addPage(holder);
        }
        Dots dots = new Dots(activity, brandPrimary, neutralsQuaternary);
        dots.set(pager.pageCount(), progressPage);
        pager.setListener(page -> {
            progressPage = page;
            dots.set(pager.pageCount(), page);
        });
        int start = progressPage;
        pager.post(() -> {
            pager.scrollTo(start * (pager.pageWidth() + dp(12)), 0);
            pager.snapTo(start);
        });
        box.addView(pager, new LinearLayout.LayoutParams(-1, height + dp(5 + 16 + 12)));
        box.addView(dots, new LinearLayout.LayoutParams(-1, dp(12)));
        box.addView(new View(activity), new LinearLayout.LayoutParams(-1, dp(24)));
        return box;
    }

    /**
     * Time ranges of the weight card: days (0 for all entries), label, and the app's matching
     * GraphPeriod, so the progress screen opens on the same range.
     */
    private static final Object[][] WEIGHT_RANGES = {
            {7, "Last 7 days", "OneWeek"},
            {14, "Last 2 weeks", "OneMonth"},
            {21, "Last 3 weeks", "OneMonth"},
            {28, "Last 4 weeks", "OneMonth"},
            {30, "Last 30 days", "OneMonth"},
            {90, "Last 90 days", "ThreeMonths"},
            {180, "Last 6 months", "SixMonths"},
            {365, "Last year", "OneYear"},
            {0, "All time", "AllTime"},
    };

    private Object[] weightRange() {
        String saved = Settings.CLASSIC_DASHBOARD_WEIGHT_RANGE.get();
        for (Object[] range : WEIGHT_RANGES) {
            if (String.valueOf(range[0]).equals(saved)) return range;
        }
        return WEIGHT_RANGES[2];
    }

    private View weightCard() {
        ClassicDashboardData d = data;
        Object[] range = weightRange();
        int rangeDays = (int) range[0];
        LinearLayout card = card();
        card.setPadding(dp(24), dp(24), dp(24), dp(16));
        FrameLayout top = new FrameLayout(activity);
        top.addView(text("Weight", 22, textPrimary, true), new FrameLayout.LayoutParams(-2, -2, Gravity.START | Gravity.CENTER_VERTICAL));
        if (!editMode) {
            ImageView add = icon("morphe_classic_ic_union", textPrimary);
            add.setScaleType(ImageView.ScaleType.CENTER);
            add.setBackground(ripple(true));
            add.setOnClickListener(v -> d.openAddWeight());
            top.addView(add, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.END));
        }
        card.addView(top);
        // The time range of the chart and of the weekly change (tap to choose another), and
        // the weekly change.
        FrameLayout subtitle = new FrameLayout(activity);
        TextView rangeText = text(range[1] + " \u25BE", 14, textSecondary, false);
        if (!editMode) rangeText.setOnClickListener(this::chooseWeightRange);
        subtitle.addView(rangeText, new FrameLayout.LayoutParams(-2, -2, Gravity.START));
        card.addView(subtitle);

        if (d.weights.isEmpty()) {
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            ImageView image = icon("morphe_classic_ic_weight_default", 0);
            LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(-1, 0, 1);
            imageParams.topMargin = dp(12);
            card.addView(image, imageParams);
            TextView message = text("Have a weight goal? See your latest progress here.", 16, textPrimary, false);
            message.setGravity(Gravity.CENTER);
            card.addView(message);
            card.addView(primaryButton("Update Your Weight", v -> d.openAddWeight()));
        } else {
            LineChart chart = new LineChart(activity, trackColor, brandTertiary, textSecondary, cardColor);
            // As the Progress tab draws it: one value per day (the day's last entry), from the
            // first entry of the time range to today. Without one, the latest earlier entry.
            LocalDate today = LocalDate.now();
            LocalDate windowStart = rangeDays == 0 ? d.weights.get(0).date : today.minusDays(rangeDays - 1);
            java.util.TreeMap<LocalDate, Float> byDay = new java.util.TreeMap<>();
            ClassicDashboardData.WeightPoint before = null;
            for (ClassicDashboardData.WeightPoint point : d.weights) {
                if (point.date.isBefore(windowStart)) before = point;
                else if (!point.date.isAfter(today)) byDay.put(point.date, point.value);
            }
            // The weekly change from the entries in the time range only.
            List<double[]> samples = new ArrayList<>();
            for (java.util.Map.Entry<LocalDate, Float> entry : byDay.entrySet()) {
                samples.add(new double[]{entry.getKey().toEpochDay() * 86_400_000d, entry.getValue()});
            }
            double perWeek = WeightTrend.weeklyRate(samples);
            if (!Double.isNaN(perWeek)) {
                TextView rate = text(WeightTrend.rateText(perWeek, d.kilograms), 14, textSecondary, true);
                Integer color = WeightTrend.rateColor(byDay.lastEntry().getValue(), perWeek, d.goalWeight);
                if (color != null) rate.setTextColor(color);
                subtitle.addView(rate, new FrameLayout.LayoutParams(-2, -2, Gravity.END));
            }

            if (byDay.isEmpty() && before != null) byDay.put(windowStart, before.value);
            LocalDate start = byDay.isEmpty() ? today : byDay.firstKey();
            // At least a week across, so a single entry is not drawn against the edge.
            if (start.isAfter(today.minusDays(6))) start = today.minusDays(6);
            int days = (int) java.time.temporal.ChronoUnit.DAYS.between(start, today);
            List<float[]> points = new ArrayList<>();
            for (java.util.Map.Entry<LocalDate, Float> entry : byDay.entrySet()) {
                points.add(new float[]{java.time.temporal.ChronoUnit.DAYS.between(start, entry.getKey()), entry.getValue()});
            }
            String[] labels = new String[4];
            DateTimeFormatter format = DateTimeFormatter.ofPattern(days > 365 ? "M/yy" : "M/d", Locale.getDefault());
            for (int i = 0; i < 4; i++) labels[i] = start.plusDays(Math.round(days * i / 3f)).format(format);
            chart.set(points, days, labels);
            LinearLayout.LayoutParams chartParams = new LinearLayout.LayoutParams(-1, 0, 1);
            chartParams.topMargin = dp(16);
            card.addView(chart, chartParams);
        }
        if (!editMode) card.setOnClickListener(v -> {
            // The progress screen shows a range in weeks as the app's month, limited to the weeks.
            WeightRanges.setWeeksDays("OneMonth".equals(range[2]) && rangeDays != 30 ? rangeDays : 0);
            d.openWeightProgress((String) range[2]);
        });
        if (editMode) return editGoalOverlay(card, () -> d.openGoals());
        return card;
    }

    private void chooseWeightRange(View anchor) {
        android.widget.PopupMenu menu = new android.widget.PopupMenu(activity, anchor);
        for (int i = 0; i < WEIGHT_RANGES.length; i++) {
            menu.getMenu().add(0, i, i, (String) WEIGHT_RANGES[i][1]);
        }
        menu.setOnMenuItemClickListener(item -> {
            Settings.CLASSIC_DASHBOARD_WEIGHT_RANGE.save(String.valueOf(WEIGHT_RANGES[item.getItemId()][0]));
            render();
            return true;
        });
        menu.show();
    }

    private View stepsChartCard() {
        ClassicDashboardData d = data;
        LinearLayout card = card();
        card.setPadding(dp(24), dp(24), dp(24), dp(16));
        card.addView(text("Steps", 22, textPrimary, true));
        if (!d.hasStepSource) {
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            ImageView preview = icon("morphe_classic_steps_chart_preview", 0);
            preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(-1, 0, 1);
            previewParams.setMargins(dp(24), dp(12), dp(24), dp(12));
            card.addView(preview, previewParams);
            TextView message = text("Connect a device to track your daily step goal.", 18, textPrimary, false);
            message.setGravity(Gravity.CENTER);
            card.addView(message);
            card.addView(primaryButton("Track Your Steps", v -> d.openStepsSettings()));
        } else {
            card.addView(text("Last 30 days", 14, textSecondary, false));
            BarChart chart = new BarChart(activity, brandQuaternary, trackColor, textSecondary);
            String[] labels = new String[d.stepsHistory.length];
            DateTimeFormatter format = DateTimeFormatter.ofPattern("MM/dd", Locale.getDefault());
            for (int i = 0; i < labels.length; i += 7) {
                labels[i] = LocalDate.now().minusDays(labels.length - 1 - i).format(format);
            }
            chart.set(d.stepsHistory, d.stepGoal, labels);
            LinearLayout.LayoutParams chartParams = new LinearLayout.LayoutParams(-1, 0, 1);
            chartParams.topMargin = dp(16);
            card.addView(chart, chartParams);
            if (!editMode) card.setOnClickListener(v -> d.openStepsProgress());
        }
        return card;
    }

    // endregion

    // region Discover

    private View discover() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(24), dp(16), dp(24));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(midground1);
        bg.setCornerRadii(new float[]{dp(16), dp(16), dp(16), dp(16), 0, 0, 0, 0});
        box.setBackground(bg);
        TextView title = text("Discover", 24, textPrimary, true);
        title.setPadding(0, 0, 0, dp(12));
        box.addView(title);

        Object[][] tiles = {
                {"morphe_classic_ic_sleep", "Sleep", "Eat right, sleep tight", (Runnable) data::openSleep},
                {"morphe_classic_ic_recipes", "Recipes", "Cook, eat, log, repeat", (Runnable) data::openRecipes},
                {"morphe_classic_ic_workouts", "Workouts", "Sweating is self-care", (Runnable) data::openWorkouts},
                {"morphe_classic_ic_apps", "Sync up", "Link apps & devices", (Runnable) data::openAppGallery},
                {"morphe_classic_ic_friends", "Friends", "Your support squad", (Runnable) data::openFriends},
                {null, "Community", "Food & fitness inspo", (Runnable) data::openCommunity},
        };
        for (int i = 0; i < tiles.length; i += 2) {
            LinearLayout row = new LinearLayout(activity);
            for (int j = i; j < i + 2; j++) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
                params.setMargins(j % 2 == 0 ? 0 : dp(8), 0, j % 2 == 0 ? dp(8) : 0, dp(16));
                Object[] tile = tiles[j];
                row.addView(discoverTile((String) tile[0], (String) tile[1], (String) tile[2], (Runnable) tile[3]), params);
            }
            box.addView(row);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(8);
        box.setLayoutParams(params);
        return box;
    }

    private View discoverTile(String iconName, String title, String subtitle, Runnable action) {
        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(8), dp(16), dp(8), dp(16));
        FrameLayout circle = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(brandSecondaryBg);
        circle.setBackground(bg);
        ImageView icon = iconName == null ? communityIcon() : icon(iconName, 0);
        circle.addView(icon, new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
        card.addView(circle, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView titleView = text(title, 18, textPrimary, true);
        titleView.setPadding(0, dp(10), 0, 0);
        card.addView(titleView, centered());
        TextView sub = text(subtitle, 13, textSecondary, false);
        sub.setGravity(Gravity.CENTER);
        sub.setSingleLine(true);
        card.addView(sub, centered());
        card.setOnClickListener(v -> action.run());
        return card;
    }

    private ImageView communityIcon() {
        ImageView icon = icon("ic_community", 0);
        if (icon.getDrawable() == null) icon = icon("morphe_classic_ic_friends", 0);
        icon.setColorFilter(brandPrimary);
        return icon;
    }

    // endregion

    // region Edit mode overlays

    /**
     * As in the classic edit mode: the card's title stays sharp and the rest is blurred
     * under the edit controls. Before Android 12, which cannot blur views, it is dimmed.
     */
    private void blurForEdit(View card) {
        if (!(card instanceof ViewGroup) || ((ViewGroup) card).getChildCount() < 2) {
            card.setAlpha(0.35f);
            return;
        }
        ViewGroup group = (ViewGroup) card;
        for (int i = 1; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            float radius = dp(8);
            child.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(
                    radius, radius, android.graphics.Shader.TileMode.DECAL));
            child.setAlpha(0.6f);
        }
    }

    /** Card with a pill toggle on top (Show on dashboard, Set as default). */
    private View editOverlay(View card, String label, boolean checked, Runnable toggle) {
        FrameLayout frame = new FrameLayout(activity);
        blurForEdit(card);
        frame.addView(card, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout pill = new LinearLayout(activity);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(16), dp(6), dp(10), dp(6));
        pill.setBackground(rounded(cardColor, dp(100)));
        pill.setElevation(dp(2));
        pill.addView(text(label, 15, textPrimary, false));
        ImageView check = new ImageView(activity);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        if (checked) {
            circle.setColor(brandPrimary);
            check.setImageDrawable(drawable("ic_check"));
            check.setColorFilter(0xFFFFFFFF);
        } else {
            circle.setStroke(dp(2), neutralsQuaternary);
        }
        check.setBackground(circle);
        check.setPadding(dp(3), dp(3), dp(3), dp(3));
        LinearLayout.LayoutParams checkParams = new LinearLayout.LayoutParams(dp(22), dp(22));
        checkParams.leftMargin = dp(10);
        pill.addView(check, checkParams);
        pill.setOnClickListener(v -> toggle.run());
        FrameLayout.LayoutParams pillParams = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        // Above the card, which has a shadow and so draws over lower views.
        pill.setTranslationZ(dp(8));
        frame.addView(pill, pillParams);
        return frame;
    }

    private View editGoalOverlay(View card, Runnable action) {
        FrameLayout frame = new FrameLayout(activity);
        blurForEdit(card);
        frame.addView(card, new FrameLayout.LayoutParams(-1, -1));
        TextView button = outlinedButton("Edit Goal");
        button.setOnClickListener(v -> action.run());
        // Above the card, which has a shadow and so draws over lower views.
        button.setTranslationZ(dp(8));
        frame.addView(button, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        return frame;
    }

    private TextView outlinedButton(String label) {
        TextView button = text(label, 15, brandPrimary, true);
        button.setPadding(dp(16), dp(6), dp(16), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardColor);
        bg.setCornerRadius(dp(100));
        bg.setStroke(dp(1), brandPrimary);
        button.setBackground(bg);
        return button;
    }

    // endregion

    // region View helpers

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardColor);
        bg.setCornerRadius(dp(10));
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(textPrimary, 0.08f)), bg, bg));
        card.setElevation(dp(6));
        card.setOutlineAmbientShadowColor(0x33000000);
        card.setOutlineSpotShadowColor(0x55000000);
        return card;
    }

    private static LinearLayout.LayoutParams centered() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        return params;
    }

    private View wrapCard(View card, int left, int top, int right, int bottom) {
        FrameLayout frame = new FrameLayout(activity);
        frame.setPadding(left, top, right, bottom);
        frame.setClipToPadding(false);
        frame.addView(card, new FrameLayout.LayoutParams(-1, -2));
        return frame;
    }

    private View addButton(View.OnClickListener listener) {
        ImageView plus = icon("morphe_classic_ic_union", textPrimary);
        plus.setScaleType(ImageView.ScaleType.CENTER);
        plus.setBackground(ripple(true));
        plus.setOnClickListener(listener);
        return plus;
    }

    private TextView primaryButton(String label, View.OnClickListener listener) {
        TextView button = text(label, 16, 0xFFFFFFFF, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(24), dp(12), dp(24), dp(12));
        button.setBackground(rounded(brandPrimary, dp(100)));
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = dp(16);
        params.bottomMargin = dp(16);
        button.setLayoutParams(params);
        return button;
    }

    private TextView text(String value, float sp, int color, boolean bold) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return view;
    }

    /** An icon from the app or the patch resources. The caller's layout params set its size. */
    private ImageView icon(String name, int tint) {
        ImageView view = new ImageView(activity);
        view.setImageDrawable(drawable(name));
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (tint != 0) view.setColorFilter(tint);
        return view;
    }

    private Drawable drawable(String name) {
        try {
            int id = ResourceUtils.getDrawableIdentifier(name);
            return id == 0 ? null : activity.getDrawable(id);
        } catch (Exception ex) {
            return null;
        }
    }

    private GradientDrawable rounded(int color, float radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(radius);
        return bg;
    }

    private RippleDrawable ripple(boolean round) {
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(round ? GradientDrawable.OVAL : GradientDrawable.RECTANGLE);
        mask.setColor(0xFFFFFFFF);
        return new RippleDrawable(ColorStateList.valueOf(withAlpha(textPrimary, 0.12f)), null, mask);
    }

    private static int withAlpha(int color, float alpha) {
        return (Math.round(alpha * 255) << 24) | (color & 0x00FFFFFF);
    }

    private int dp(float value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    static String number(float value) {
        return NumberFormat.getIntegerInstance(Locale.getDefault()).format(Math.round(value));
    }

    // endregion
}
