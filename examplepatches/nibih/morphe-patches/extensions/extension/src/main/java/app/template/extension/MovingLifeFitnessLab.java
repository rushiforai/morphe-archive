package app.template.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * First-party Material 3 Body Composition Companion embedded cleanly inside MovingLife's HomeActivity:
 * - Today (Hero Body Score & Weight ring, 7-day Fat vs. Lean change, tappable Metric Detail sheets, 30d trend, + Weigh in FAB)
 * - Trends (7D/30D/90D/All, 6 metrics, touch-scrubbable EMA chart, 4-col summary strip, Check-In History, CSV/JSON export)
 * - Body (4-Compartment bar, 8-electrode Segmental Muscle Map, 6 Biological Ages, US Navy Tape Cross-Check, Cardio & Hydration)
 * - Goals (Goal Progress bar, calendar-day EMA ETA, Macro Split Coach, Benchmarks, Health Connect live permission checklist)
 * - Top-right Google-style Profile Avatar sheet (Profiles, Scale & MovingLife Companion, Appearance, Body-Comp Engine, Export)
 */
@SuppressWarnings("unused")
public class MovingLifeFitnessLab {

    private static final String TAG_RETURN_PILL = "ml_lab_return_pill";
    private static final int TAG_CONTROLLER_KEY = 0x5F4D4C02;
    private static final DateTimeFormatter TODAY_DATE = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US);
    private static final DateTimeFormatter ROW_DATE = DateTimeFormatter.ofPattern("MMM d · HH:mm", Locale.US);

    public static void attachToHome(final Activity activity) {
        if (activity == null) return;
        try {
            MovingLifeWidgetBridge.init(activity);
            final View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            final FrameLayout host = (FrameLayout) content;
            host.post(new Runnable() {
                @Override
                public void run() {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    if (host.findViewWithTag(MovingLifeThemeEngine.TAG_FITNESS_LAB) != null) return;
                    LabController ctrl = new LabController(activity, host);
                    host.setTag(TAG_CONTROLLER_KEY, ctrl);
                    ctrl.mount("true".equals(MovingLifeThemeEngine.readStartInLab()));
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static void refreshIfAttached(Activity activity) {
        if (activity == null) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            Object obj = content.getTag(TAG_CONTROLLER_KEY);
            if (obj instanceof LabController) {
                ((LabController) obj).refreshForced();
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class LabController {
        private final Activity act;
        private final FrameLayout host;
        private MovingLifeThemeEngine.LabPalette p;

        private FrameLayout labRoot;
        private LinearLayout topBar;
        private TextView pageTitleView;
        private TextView pageSubView;
        private FrameLayout avatarTouch;
        private TextView avatarCircle;
        private ScrollView bodyScroll;
        private LinearLayout bodyContainer;
        private LinearLayout bottomBar;
        private LinearLayout weighFab;
        private MovingLifeLabCanvas.NavIconView fabIcon;
        private TextView fabLabel;
        private TextView returnPill;

        private final LinearLayout[] navItems = new LinearLayout[4];
        private final FrameLayout[] navPills = new FrameLayout[4];
        private final MovingLifeLabCanvas.NavIconView[] navIcons = new MovingLifeLabCanvas.NavIconView[4];
        private final TextView[] navLabels = new TextView[4];

        private int activeTab = 0; // 0=Today, 1=Trends, 2=Body, 3=Goals
        private int trendDays = 30;
        private int trendMetric = 0;
        private int insetTopPx = 0;
        private int insetBottomPx = 0;
        private boolean startInCompanion = true;

        LabController(Activity act, FrameLayout host) {
            this.act = act;
            this.host = host;
            this.p = MovingLifeThemeEngine.palette(act);
            this.insetTopPx = getStatusBarHeight();
            this.trendMetric = MovingLifePrefs.getTrendMetric(act);
            this.trendDays = MovingLifePrefs.getTrendDays(act);
        }

        void mount(boolean showInitially) {
            this.startInCompanion = showInitially;

            labRoot = new FrameLayout(act);
            labRoot.setTag(MovingLifeThemeEngine.TAG_FITNESS_LAB);
            labRoot.setClickable(true);
            labRoot.setFocusable(true);
            labRoot.setElevation(dp(8));

            LinearLayout shell = new LinearLayout(act);
            shell.setOrientation(LinearLayout.VERTICAL);

            // Calm Material 3 Top App Bar (2 elements: Title+Date on left, Profile Avatar on right)
            topBar = new LinearLayout(act);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout titleCol = new LinearLayout(act);
            titleCol.setOrientation(LinearLayout.VERTICAL);

            pageTitleView = new TextView(act);
            pageTitleView.setText("Today");
            pageTitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
            pageTitleView.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            titleCol.addView(pageTitleView);

            pageSubView = new TextView(act);
            pageSubView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            pageSubView.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            titleCol.addView(pageSubView);
            topBar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            avatarTouch = new FrameLayout(act);
            avatarTouch.setContentDescription("Account, profiles, and companion settings");
            avatarTouch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showAccountCompanionSheet();
                }
            });
            avatarCircle = new TextView(act);
            avatarCircle.setGravity(Gravity.CENTER);
            avatarCircle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            avatarCircle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            avatarTouch.addView(avatarCircle, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER));
            topBar.addView(avatarTouch, new LinearLayout.LayoutParams(dp(48), dp(48)));

            shell.addView(topBar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            bodyScroll = new ScrollView(act);
            bodyScroll.setFillViewport(true);
            bodyContainer = new LinearLayout(act);
            bodyContainer.setOrientation(LinearLayout.VERTICAL);
            bodyScroll.addView(bodyContainer, new ScrollView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            shell.addView(bodyScroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // Material 3 Navigation Bar with drawn vector icons + tonal active pill
            bottomBar = new LinearLayout(act);
            bottomBar.setOrientation(LinearLayout.HORIZONTAL);
            bottomBar.setGravity(Gravity.CENTER_VERTICAL);
            bottomBar.setElevation(dp(4));

            String[] labels = {"Today", "Trends", "Body", "Goals"};
            int[] iconTypes = {
                    MovingLifeLabCanvas.ICON_TODAY,
                    MovingLifeLabCanvas.ICON_TRENDS,
                    MovingLifeLabCanvas.ICON_BODY,
                    MovingLifeLabCanvas.ICON_GOALS
            };
            for (int i = 0; i < 4; i++) {
                final int idx = i;
                LinearLayout item = new LinearLayout(act);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setGravity(Gravity.CENTER);
                item.setMinimumHeight(dp(56));
                item.setPadding(dp(2), dp(8), dp(2), dp(6));
                item.setContentDescription(labels[i] + " tab");
                item.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (activeTab != idx) {
                            activeTab = idx;
                            refresh();
                            bodyScroll.scrollTo(0, 0);
                        }
                    }
                });

                FrameLayout pill = new FrameLayout(act);
                MovingLifeLabCanvas.NavIconView ico = new MovingLifeLabCanvas.NavIconView(act, iconTypes[i], p.textMuted);
                pill.addView(ico, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
                item.addView(pill, new LinearLayout.LayoutParams(dp(58), dp(30)));

                TextView lbl = new TextView(act);
                lbl.setText(labels[i]);
                lbl.setGravity(Gravity.CENTER);
                lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lLp.topMargin = dp(3);
                item.addView(lbl, lLp);

                navItems[i] = item;
                navPills[i] = pill;
                navIcons[i] = ico;
                navLabels[i] = lbl;
                bottomBar.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            shell.addView(bottomBar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            labRoot.addView(shell, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Material 3 Extended FAB ("+ Weigh in") in bottom-right thumb zone on Today
            weighFab = new LinearLayout(act);
            weighFab.setOrientation(LinearLayout.HORIZONTAL);
            weighFab.setGravity(Gravity.CENTER_VERTICAL);
            weighFab.setPadding(dp(18), dp(15), dp(20), dp(15));
            weighFab.setElevation(dp(6));
            weighFab.setContentDescription("Start scale weigh in");
            weighFab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    launchActivity("com.moving.movinglife.ui.weight.WeightMeasureActivity");
                }
            });
            fabIcon = new MovingLifeLabCanvas.NavIconView(act, MovingLifeLabCanvas.ICON_PLUS, p.onPrimaryContainer);
            weighFab.addView(fabIcon, new LinearLayout.LayoutParams(dp(20), dp(20)));
            fabLabel = new TextView(act);
            fabLabel.setText("Weigh in");
            fabLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            fabLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            LinearLayout.LayoutParams flLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flLp.leftMargin = dp(8);
            weighFab.addView(fabLabel, flLp);
            labRoot.addView(weighFab, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.END));

            // Dynamic Android 15/16 edge-to-edge system bar insets
            labRoot.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    insetTopPx = Math.max(getStatusBarHeight(), insets.getSystemWindowInsetTop());
                    insetBottomPx = Math.max(0, insets.getSystemWindowInsetBottom());
                    applyInsetPadding();
                    return insets;
                }
            });
            applyInsetPadding();

            host.addView(labRoot, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Floating pill to return when user opened MovingLife's native view
            returnPill = new TextView(act);
            returnPill.setTag(TAG_RETURN_PILL);
            returnPill.setText("Body Companion");
            returnPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            returnPill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            returnPill.setPadding(dp(16), dp(11), dp(16), dp(11));
            returnPill.setElevation(dp(6));
            returnPill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setLabVisible(true);
                    refresh();
                }
            });
            FrameLayout.LayoutParams rLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.END);
            rLp.rightMargin = dp(16);
            rLp.bottomMargin = dp(82);
            host.addView(returnPill, rLp);

            installBackInterceptor();
            setLabVisible(showInitially);
            rethemeAndRefresh();
            labRoot.requestApplyInsets();
        }

        private void applyInsetPadding() {
            topBar.setPadding(dp(18), insetTopPx + dp(10), dp(12), dp(8));
            bottomBar.setPadding(dp(8), dp(2), dp(8), insetBottomPx + dp(8));
            FrameLayout.LayoutParams fLp = (FrameLayout.LayoutParams) weighFab.getLayoutParams();
            if (fLp != null) {
                fLp.rightMargin = dp(16);
                fLp.bottomMargin = dp(76) + insetBottomPx;
                weighFab.setLayoutParams(fLp);
            }
        }

        private void installBackInterceptor() {
            try {
                Window w = act.getWindow();
                if (w == null) return;
                Window.Callback orig = w.getCallback();
                if (orig == null || orig instanceof BackWindowCallback) return;
                w.setCallback(new BackWindowCallback(orig, this));
            } catch (Throwable ignored) {
            }
        }

        boolean shouldConsumeBack() {
            if (labRoot == null) return false;
            boolean vis = labRoot.getVisibility() == View.VISIBLE;
            if (vis && activeTab != 0) return true;
            return !vis && startInCompanion;
        }

        boolean handleBackPressed() {
            if (labRoot == null) return false;
            boolean vis = labRoot.getVisibility() == View.VISIBLE;
            if (vis && activeTab != 0) {
                activeTab = 0;
                refresh();
                bodyScroll.scrollTo(0, 0);
                return true;
            }
            if (!vis && startInCompanion) {
                setLabVisible(true);
                refresh();
                return true;
            }
            return false;
        }

        void setLabVisible(boolean show) {
            labRoot.setVisibility(show ? View.VISIBLE : View.GONE);
            returnPill.setVisibility(show ? View.GONE : View.VISIBLE);
        }

        void rethemeAndRefresh() {
            this.p = MovingLifeThemeEngine.palette(act);
            MovingLifeThemeEngine.applySystemBars(act, p);
            labRoot.setBackgroundColor(p.bg);
            bottomBar.setBackgroundColor(p.surface);
            pageTitleView.setTextColor(p.textPrimary);
            pageSubView.setTextColor(p.textMuted);
            avatarCircle.setBackground(MovingLifeThemeEngine.roundedCard(p.primaryContainer, 0, dp(20), 0));
            avatarCircle.setTextColor(p.onPrimaryContainer);
            weighFab.setBackground(MovingLifeThemeEngine.roundedCard(p.primaryContainer, 0, dp(16), 0));
            fabIcon.setIconStyle(p.onPrimaryContainer, false);
            fabLabel.setTextColor(p.onPrimaryContainer);
            returnPill.setBackground(MovingLifeThemeEngine.roundedCard(p.primaryContainer, 0, dp(22), 0));
            returnPill.setTextColor(p.onPrimaryContainer);
            refresh();
        }

        void refresh() {
            MovingLifeWidgetBridge.bootstrapAsync(act, false, new Runnable() {
                @Override
                public void run() {
                    if (!act.isFinishing() && !act.isDestroyed()) renderNow();
                }
            });
        }

        void refreshForced() {
            MovingLifeWidgetBridge.bootstrapAsync(act, true, new Runnable() {
                @Override
                public void run() {
                    if (!act.isFinishing() && !act.isDestroyed()) {
                        renderNow();
                        MovingLifeWidgetBridge.refreshAllWidgets(act);
                    }
                }
            });
        }

        private void renderNow() {
            this.p = MovingLifeThemeEngine.palette(act);

            String[] titles = {"Today", "Trends", "Body", "Goals"};
            pageTitleView.setText(titles[activeTab]);

            MovingLifeWidgetBridge.UserProfile prof = MovingLifeWidgetBridge.getActiveProfile();
            String dateStr = LocalDate.now().format(TODAY_DATE);
            if (prof != null && prof.name != null && !prof.name.isEmpty()) {
                avatarCircle.setText(prof.name.substring(0, 1).toUpperCase(Locale.US));
                pageSubView.setText(activeTab == 0 ? (dateStr + " · " + prof.name) : prof.name);
            } else {
                avatarCircle.setText("M");
                pageSubView.setText(dateStr);
            }

            for (int i = 0; i < 4; i++) {
                boolean sel = (i == activeTab);
                navPills[i].setBackground(sel
                        ? MovingLifeThemeEngine.roundedCard(p.primaryContainer, 0, dp(15), 0)
                        : null);
                navIcons[i].setIconStyle(sel ? p.onPrimaryContainer : p.textMuted, sel);
                navLabels[i].setTextColor(sel ? p.textPrimary : p.textMuted);
                navLabels[i].setTypeface(Typeface.create("sans-serif-medium", sel ? Typeface.BOLD : Typeface.NORMAL));
            }

            MovingLifeWidgetBridge.InsightsSnapshot ins = MovingLifeWidgetBridge.readInsightsSnapshot(act);
            MovingLifeWidgetBridge.SegmentSnapshot seg = MovingLifeWidgetBridge.readSegmentSnapshot(act);
            MovingLifeWidgetBridge.Snapshot wSnap = MovingLifeWidgetBridge.computeSnapshot(act);
            boolean imp = MovingLifePrefs.isImperial(act);

            boolean showFab = (activeTab == 0 && ins.weightKg > 5f);
            weighFab.setVisibility(showFab ? View.VISIBLE : View.GONE);
            bodyContainer.setPadding(dp(16), dp(4), dp(16), showFab ? dp(88) : dp(20));

            bodyContainer.removeAllViews();
            if (activeTab == 0) {
                renderTodayTab(ins, wSnap, imp);
            } else if (activeTab == 1) {
                renderTrendsTab(ins, imp);
            } else if (activeTab == 2) {
                renderBodyTab(ins, seg, imp);
            } else {
                renderGoalsTab(ins, imp);
            }
        }

        // ==================== TAB 0: TODAY ====================

        private void renderTodayTab(final MovingLifeWidgetBridge.InsightsSnapshot s,
                                    MovingLifeWidgetBridge.Snapshot wSnap, final boolean imp) {
            int unclaimed = MovingLifeWidgetBridge.getUnclaimedCount();
            if (unclaimed > 0) {
                LinearLayout banner = makeTonalCard();
                banner.setBackground(MovingLifeThemeEngine.roundedCard(
                        p.isDark ? 0x26FFB74D : 0x1EC27200, 0, dp(18), 0));
                LinearLayout row = new LinearLayout(act);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                TextView bt = new TextView(act);
                bt.setText(String.format(Locale.US, "%d scale reading%s waiting to be assigned",
                        unclaimed, unclaimed == 1 ? "" : "s"));
                bt.setTextColor(p.amber);
                bt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                bt.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                row.addView(bt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(makeChevron(p.amber));
                banner.addView(row);
                banner.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        launchActivity("com.moving.movinglife.ui.weight.WeightUnclaimActivity");
                    }
                });
                bodyContainer.addView(banner);
            }

            if (s.weightKg <= 5f) {
                renderEmptyWelcomeCard();
                return;
            }

            // Hero Weight & Body Composition Summary Card
            LinearLayout heroCard = makeTonalCard();
            heroCard.setGravity(Gravity.CENTER_HORIZONTAL);
            MovingLifeLabCanvas.HeroScoreRingView ring = new MovingLifeLabCanvas.HeroScoreRingView(act, p);
            ring.setData(s, wSnap.deltaText, imp);
            heroCard.addView(ring, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(202)));

            String arch = classifyArchetype(s.fatPct, s.normFfmi, s.sex);
            int hr = MovingLifeWidgetBridge.getLatestHeartRate();
            String hrPart = hr > 30 ? String.format(Locale.US, " · %d bpm", hr) : "";
            TextView pill = new TextView(act);
            pill.setText(String.format(Locale.US, "%s · Top %d%% peers%s", arch, s.bodyFatPercentile, hrPart));
            pill.setTextColor(p.onPrimaryContainer);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            pill.setPadding(dp(14), dp(6), dp(14), dp(6));
            pill.setBackground(MovingLifeThemeEngine.roundedCard(p.primaryContainer, 0, dp(16), 0));
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pLp.topMargin = dp(2);
            heroCard.addView(pill, pLp);

            // Integrated 7-Day Fat vs. Lean Mass Change strip inside Hero Card
            List<MovingLifeWidgetBridge.WeighInEntry> rich = MovingLifeWidgetBridge.getRichHistory();
            if (rich.size() >= 2) {
                addSevenDayStrip(heroCard, rich, imp);
            }
            bodyContainer.addView(heroCard);

            // 2x2 Tappable Composition Tiles (tap any for Healthy Range Explainer!)
            final int tdee = s.amr > 0 ? s.amr : Math.round(s.bmr * 1.375f);
            final int overallAge = s.bodyAge > 0 ? s.bodyAge : s.metabolicAge;
            int fatCol = bodyFatStatusColor(s.fatPct, s.sex);
            String fatStatus = bodyFatStatusLabel(s.fatPct, s.sex);

            addTappableMetricRow(
                    "Body Fat", String.format(Locale.US, "%.1f%%", s.fatPct), fatStatus, fatCol,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            float optLo = s.sex == 1 ? 10f : 18f;
                            float optHi = s.sex == 1 ? 20f : 28f;
                            showMetricDetailSheet("Body Fat", String.format(Locale.US, "%.1f%%", s.fatPct),
                                    s.fatPct, 5f, optLo, optHi, 45f, "Lean", "Healthy", "High",
                                    "Percentage of your total body weight stored as fat tissue.",
                                    String.format(Locale.US, "Leaner than %d%% of peers in your age group. Healthy adult range: %.0f–%.0f%%.",
                                            100 - s.bodyFatPercentile, optLo, optHi));
                        }
                    },
                    "Lean Mass", MovingLifePrefs.formatWeight(s.ffmKg, imp),
                    String.format(Locale.US, "FFMI %.1f · Top %d%%", s.normFfmi, s.ffmiPercentile), p.emerald,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            float optLo = s.sex == 1 ? 18f : 14.5f;
                            float optHi = s.sex == 1 ? 23f : 19f;
                            showMetricDetailSheet("Lean Mass & FFMI", MovingLifePrefs.formatWeight(s.ffmKg, imp),
                                    s.normFfmi, 12f, optLo, optHi, 26f, "Low", "Strong", "Athletic",
                                    "Everything in your body that is not fat: muscle, water, organs, and bone. Normalized FFMI adjusts lean mass for height.",
                                    String.format(Locale.US, "Your Normalized FFMI is %.1f (Top %d%%). Higher lean mass supports higher metabolism and long-term strength.",
                                            s.normFfmi, s.ffmiPercentile));
                        }
                    }
            );

            int ageDiff = overallAge - s.chronoAge;
            String ageSub = ageDiff < 0 ? ((-ageDiff) + " yrs younger") : (ageDiff > 0 ? ("+" + ageDiff + " yrs") : "Matches actual age");
            int ageCol = ageDiff <= 0 ? p.emerald : (ageDiff <= 3 ? p.amber : p.coral);

            addTappableMetricRow(
                    "Daily Energy", tdee + " kcal", "BMR " + s.bmr + " kcal", p.accent,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            showMetricDetailSheet("Daily Energy (TDEE)", tdee + " kcal",
                                    tdee, 1200f, 1800f, 2800f, 3600f, "Low", "Balanced", "High",
                                    "Total calories your body burns in a full day based on your lean mass (BMR " + s.bmr + " kcal) and activity level.",
                                    "Eat roughly 350–500 kcal below this for steady fat loss, or 200–300 kcal above for lean muscle gain.");
                        }
                    },
                    "Body Age", overallAge + " yrs", ageSub, ageCol,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            showMetricDetailSheet("Biological Body Age", overallAge + " yrs",
                                    overallAge, Math.max(16, s.chronoAge - 12), Math.max(16, s.chronoAge - 8),
                                    s.chronoAge, Math.min(85, s.chronoAge + 12), "Younger", "Optimal", "Older",
                                    "Composite estimate combining your metabolic rate, muscle density, body fat, and visceral fat relative to your chronological age (" + s.chronoAge + "y).",
                                    "Open the Body tab to inspect all 6 individual biological ages.");
                        }
                    }
            );

            // 30-Day Weight Trend Card
            LinearLayout chartCard = makeTonalCard();
            chartCard.addView(makeCardHeading("30-day weight trend"));
            List<MovingLifeWidgetBridge.WeighInEntry> slice30 = filterByDays(rich, 30);
            MovingLifeLabCanvas.TrendAreaChartView chart = new MovingLifeLabCanvas.TrendAreaChartView(act, p);
            if (slice30.size() >= 2) {
                List<Long> tsList = new ArrayList<>();
                List<Float> valList = new ArrayList<>();
                for (MovingLifeWidgetBridge.WeighInEntry e : slice30) {
                    tsList.add(e.tsSec);
                    valList.add(MovingLifePrefs.displayWeight(e.weightKg, imp));
                }
                float goalDisp = s.planWeightTarget > 10f ? MovingLifePrefs.displayWeight(s.planWeightTarget, imp) : 0f;
                chart.setRichData(tsList, valList, MovingLifePrefs.weightUnit(imp), goalDisp, true);
            } else {
                chart.setData(s.history, s.planWeightTarget);
            }
            LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(178));
            chLp.topMargin = dp(8);
            chartCard.addView(chart, chLp);
            bodyContainer.addView(chartCard);
        }

        private void renderEmptyWelcomeCard() {
            LinearLayout card = makeTonalCard();
            card.setPadding(dp(20), dp(24), dp(20), dp(24));
            TextView heading = new TextView(act);
            heading.setText("Step on your scale to get started");
            heading.setTextColor(p.textPrimary);
            heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            heading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            card.addView(heading);

            TextView desc = new TextView(act);
            desc.setText("Your weight, body fat, lean mass, 8-electrode muscle balance, and biological ages will appear here automatically after your first weigh-in.");
            desc.setTextColor(p.textSecondary);
            desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            desc.setLineSpacing(dp(4), 1f);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dLp.topMargin = dp(10);
            card.addView(desc, dLp);

            TextView primaryBtn = makePrimaryButton("Start first weigh-in", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    launchActivity("com.moving.movinglife.ui.weight.WeightMeasureActivity");
                }
            });
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pLp.topMargin = dp(18);
            card.addView(primaryBtn, pLp);

            TextView secBtn = makeTonalButton("Pair Bluetooth / Wi-Fi scale", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    launchActivity("com.moving.movinglife.ui.device.DeviceListActivity");
                }
            });
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sLp.topMargin = dp(8);
            card.addView(secBtn, sLp);

            bodyContainer.addView(card);
        }

        private void addSevenDayStrip(LinearLayout parent, List<MovingLifeWidgetBridge.WeighInEntry> rich, boolean imp) {
            MovingLifeWidgetBridge.WeighInEntry latest = rich.get(rich.size() - 1);
            long cutoff = latest.tsSec - (7L * 86400L);
            MovingLifeWidgetBridge.WeighInEntry base = rich.get(Math.max(0, rich.size() - 2));
            for (int i = 0; i < rich.size() - 1; i++) {
                if (rich.get(i).tsSec >= cutoff) {
                    base = rich.get(i);
                    break;
                }
            }
            float dW = latest.weightKg - base.weightKg;
            float latestFatKg = latest.fatPct > 1f ? (latest.weightKg * latest.fatPct / 100f) : 0f;
            float baseFatKg = base.fatPct > 1f ? (base.weightKg * base.fatPct / 100f) : 0f;
            float dFat = (latestFatKg > 0f && baseFatKg > 0f) ? (latestFatKg - baseFatKg) : 0f;
            float dLean = (latest.leanKg > 5f && base.leanKg > 5f) ? (latest.leanKg - base.leanKg) : 0f;

            String verdict;
            if (dFat < -0.15f && dLean >= -0.1f) verdict = "Quality fat loss · muscle preserved";
            else if (dLean > 0.15f && dFat <= 0.15f) verdict = "Lean tissue gain";
            else if (Math.abs(dW) < 0.25f) verdict = "Body composition holding steady";
            else verdict = "7-day shift · watch the smoothed average";

            View div = new View(act);
            div.setBackgroundColor(p.divider);
            LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            divLp.topMargin = dp(14);
            divLp.bottomMargin = dp(12);
            parent.addView(div, divLp);

            LinearLayout cols = new LinearLayout(act);
            cols.setOrientation(LinearLayout.HORIZONTAL);
            cols.addView(makeCompactStat("7d Weight", MovingLifePrefs.formatWeightDelta(dW, imp),
                    dW <= 0.05f ? p.emerald : p.amber));
            cols.addView(makeCompactStat("7d Fat", MovingLifePrefs.formatWeightDelta(dFat, imp),
                    dFat <= 0.05f ? p.emerald : p.amber));
            cols.addView(makeCompactStat("7d Lean", MovingLifePrefs.formatWeightDelta(dLean, imp),
                    dLean >= -0.05f ? p.emerald : p.amber));
            parent.addView(cols, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView vTv = new TextView(act);
            vTv.setText(verdict);
            vTv.setTextColor(p.textMuted);
            vTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            vTv.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vLp.topMargin = dp(8);
            parent.addView(vTv, vLp);
        }

        // ==================== TAB 1: TRENDS ====================

        private void renderTrendsTab(MovingLifeWidgetBridge.InsightsSnapshot s, final boolean imp) {
            final int[] daysChoices = {7, 30, 90, 0};
            final String[] daysLabels = {"7D", "30D", "90D", "All"};
            LinearLayout tfRow = new LinearLayout(act);
            tfRow.setOrientation(LinearLayout.HORIZONTAL);
            tfRow.setPadding(dp(4), dp(4), dp(4), dp(4));
            tfRow.setBackground(MovingLifeThemeEngine.roundedCard(p.surfaceElevated, 0, dp(16), 0));
            LinearLayout.LayoutParams tfLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tfLp.bottomMargin = dp(10);
            for (int i = 0; i < daysChoices.length; i++) {
                final int d = daysChoices[i];
                boolean sel = (trendDays == d);
                TextView pill = new TextView(act);
                pill.setText(daysLabels[i]);
                pill.setGravity(Gravity.CENTER);
                pill.setMinimumHeight(dp(40));
                pill.setTextColor(sel ? p.onPrimaryContainer : p.textSecondary);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                pill.setTypeface(Typeface.create("sans-serif-medium", sel ? Typeface.BOLD : Typeface.NORMAL));
                pill.setBackground(sel ? MovingLifeThemeEngine.roundedCard(p.primaryContainer, 0, dp(12), 0) : null);
                pill.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        trendDays = d;
                        MovingLifePrefs.setTrendDays(act, d);
                        refresh();
                    }
                });
                tfRow.addView(pill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            bodyContainer.addView(tfRow, tfLp);

            final String[] mLabels = {"Weight", "Body Fat", "Lean Mass", "BMI", "BMR", "Hydration"};
            HorizontalScrollView mScroll = new HorizontalScrollView(act);
            mScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout mRow = new LinearLayout(act);
            mRow.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = 0; i < mLabels.length; i++) {
                final int idx = i;
                boolean sel = (trendMetric == idx);
                TextView chip = new TextView(act);
                chip.setText(mLabels[i]);
                chip.setGravity(Gravity.CENTER);
                chip.setMinimumHeight(dp(40));
                chip.setPadding(dp(16), dp(8), dp(16), dp(8));
                chip.setTextColor(sel ? p.onPrimaryContainer : p.textSecondary);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(Typeface.create("sans-serif-medium", sel ? Typeface.BOLD : Typeface.NORMAL));
                chip.setBackground(MovingLifeThemeEngine.roundedCard(
                        sel ? p.primaryContainer : p.surface, 0, dp(20), 0));
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        trendMetric = idx;
                        MovingLifePrefs.setTrendMetric(act, idx);
                        refresh();
                    }
                });
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) mlp.leftMargin = dp(8);
                mRow.addView(chip, mlp);
            }
            mScroll.addView(mRow);
            LinearLayout.LayoutParams msLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            msLp.bottomMargin = dp(12);
            bodyContainer.addView(mScroll, msLp);

            List<MovingLifeWidgetBridge.WeighInEntry> filtered = filterByDays(MovingLifeWidgetBridge.getRichHistory(), trendDays);
            List<Long> tsList = new ArrayList<>();
            List<Float> vals = new ArrayList<>();
            String unit = metricUnit(trendMetric, imp);
            boolean lowerBetter = (trendMetric == 0 || trendMetric == 1 || trendMetric == 3);
            float goalVal = 0f;
            if (trendMetric == 0 && s.planWeightTarget > 10f) {
                goalVal = MovingLifePrefs.displayWeight(s.planWeightTarget, imp);
            } else if (trendMetric == 1 && s.planFatTarget > 3f) {
                goalVal = s.planFatTarget;
            }
            for (MovingLifeWidgetBridge.WeighInEntry e : filtered) {
                float v = extractMetric(e, trendMetric, imp);
                if (v > 0f) {
                    tsList.add(e.tsSec);
                    vals.add(v);
                }
            }

            LinearLayout chartCard = makeTonalCard();
            chartCard.addView(makeCardHeading(mLabels[trendMetric] + " trend"));
            MovingLifeLabCanvas.TrendAreaChartView chart = new MovingLifeLabCanvas.TrendAreaChartView(act, p);
            chart.setRichData(tsList, vals, unit, goalVal, lowerBetter);
            LinearLayout.LayoutParams chLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(210));
            chLp.topMargin = dp(8);
            chartCard.addView(chart, chLp);

            if (vals.size() >= 2) {
                float first = vals.get(0);
                float last = vals.get(vals.size() - 1);
                double ema = first;
                double alpha = 2.0 / 8.0;
                for (int i = 1; i < vals.size(); i++) ema = alpha * vals.get(i) + (1.0 - alpha) * ema;
                double spanDays = Math.max(1.0, (tsList.get(tsList.size() - 1) - tsList.get(0)) / 86400.0);
                double perWeek = ((last - first) / spanDays) * 7.0;
                String fmt = "kcal".equals(unit) ? "%.0f" : "%.1f";
                String fmtS = "kcal".equals(unit) ? "%+.0f" : "%+.1f";

                View div = new View(act);
                div.setBackgroundColor(p.divider);
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                divLp.topMargin = dp(12);
                divLp.bottomMargin = dp(12);
                chartCard.addView(div, divLp);

                LinearLayout strip = new LinearLayout(act);
                strip.setOrientation(LinearLayout.HORIZONTAL);
                strip.addView(makeCompactStat("Start", String.format(Locale.US, fmt, first), p.textSecondary));
                strip.addView(makeCompactStat("Now", String.format(Locale.US, fmt, last), p.textPrimary));
                boolean wkGood = lowerBetter ? (perWeek <= 0.05) : (perWeek >= -0.05);
                strip.addView(makeCompactStat("Weekly", String.format(Locale.US, fmtS, perWeek), wkGood ? p.emerald : p.amber));
                strip.addView(makeCompactStat("7d Avg", String.format(Locale.US, fmt, ema), p.accent));
                chartCard.addView(strip);
            }
            bodyContainer.addView(chartCard);

            // Check-In History Card with explicit header row & neutral/semantic Fat % coloring
            LinearLayout logCard = makeTonalCard();
            logCard.addView(makeCardHeading("Check-in history"));
            if (filtered.isEmpty()) {
                logCard.addView(makeSubtleCaption("No readings in this period yet."));
            } else {
                LinearLayout hdr = new LinearLayout(act);
                hdr.setOrientation(LinearLayout.HORIZONTAL);
                hdr.setPadding(dp(4), dp(10), dp(4), dp(6));
                hdr.addView(makeColHeader("Date", Gravity.START), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f));
                hdr.addView(makeColHeader("Weight", Gravity.END), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f));
                hdr.addView(makeColHeader("Fat", Gravity.END), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.65f));
                hdr.addView(makeColHeader("Lean", Gravity.END), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f));
                logCard.addView(hdr);

                int start = Math.max(0, filtered.size() - 25);
                for (int i = filtered.size() - 1; i >= start; i--) {
                    final MovingLifeWidgetBridge.WeighInEntry e = filtered.get(i);
                    final MovingLifeWidgetBridge.WeighInEntry prev = i > 0 ? filtered.get(i - 1) : null;
                    View div = new View(act);
                    div.setBackgroundColor(p.divider);
                    logCard.addView(div, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));

                    LinearLayout row = new LinearLayout(act);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setMinimumHeight(dp(48));
                    row.setPadding(dp(4), dp(8), dp(4), dp(8));

                    TextView dateTv = new TextView(act);
                    String ds = e.tsSec > 0L
                            ? Instant.ofEpochSecond(e.tsSec).atZone(ZoneId.systemDefault()).format(ROW_DATE)
                            : "Reading";
                    dateTv.setText(ds);
                    dateTv.setTextColor(p.textSecondary);
                    dateTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    row.addView(dateTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f));

                    TextView wTv = new TextView(act);
                    wTv.setText(MovingLifePrefs.formatWeight(e.weightKg, imp));
                    wTv.setTextColor(p.textPrimary);
                    wTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    wTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    wTv.setGravity(Gravity.END);
                    row.addView(wTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.85f));

                    TextView fTv = new TextView(act);
                    fTv.setText(e.fatPct > 0f ? String.format(Locale.US, "%.1f%%", e.fatPct) : "--");
                    fTv.setTextColor(e.fatPct > 0f ? bodyFatStatusColor(e.fatPct, s.sex) : p.textMuted);
                    fTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    fTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                    fTv.setGravity(Gravity.END);
                    row.addView(fTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.65f));

                    TextView lTv = new TextView(act);
                    lTv.setText(e.leanKg > 5f ? MovingLifePrefs.formatWeight(e.leanKg, imp) : "--");
                    lTv.setTextColor(p.textSecondary);
                    lTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    lTv.setGravity(Gravity.END);
                    row.addView(lTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.8f));

                    row.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View v) { showWeighInDetailDialog(e, prev, imp); }
                    });
                    logCard.addView(row);
                }
            }
            bodyContainer.addView(logCard);

            // Export Row
            LinearLayout expRow = new LinearLayout(act);
            expRow.setOrientation(LinearLayout.HORIZONTAL);
            expRow.addView(makeTonalButton("Export CSV", new View.OnClickListener() {
                @Override public void onClick(View v) { MovingLifeExporter.shareExport(act, false); }
            }), makeHalfLp(true));
            expRow.addView(makeTonalButton("Export JSON", new View.OnClickListener() {
                @Override public void onClick(View v) { MovingLifeExporter.shareExport(act, true); }
            }), makeHalfLp(false));
            bodyContainer.addView(expRow);
        }

        // ==================== TAB 2: BODY ====================

        private void renderBodyTab(final MovingLifeWidgetBridge.InsightsSnapshot s,
                                   MovingLifeWidgetBridge.SegmentSnapshot seg, final boolean imp) {
            // 4-Compartment Body Composition Card
            LinearLayout compCard = makeTonalCard();
            compCard.addView(makeCardHeading("Body composition"));
            if (s.weightKg > 5f) {
                MovingLifeLabCanvas.FourCompartmentBarView compBar = new MovingLifeLabCanvas.FourCompartmentBarView(act, p);
                compBar.setData(s.waterPct, s.proteinPct, s.fatPct, s.bonePct);
                LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
                cLp.topMargin = dp(10);
                compCard.addView(compBar, cLp);

                float fatKg = s.weightKg * (s.fatPct / 100f);
                addKvDividerRow(compCard, "Lean body mass", MovingLifePrefs.formatWeight(s.ffmKg, imp), p.textPrimary, null);
                addKvDividerRow(compCard, "Fat mass", MovingLifePrefs.formatWeight(fatKg, imp), p.textPrimary, null);
            } else {
                compCard.addView(makeSubtleCaption("Complete a weigh-in to see your 4-compartment breakdown."));
            }
            bodyContainer.addView(compCard);

            // 8-Electrode Segmental Muscle Map Card
            LinearLayout segCard = makeTonalCard();
            segCard.addView(makeCardHeading("Segmental muscle balance"));
            MovingLifeLabCanvas.SegmentalHeatmapView heat = new MovingLifeLabCanvas.SegmentalHeatmapView(act, p);
            heat.setData(seg, s, imp);
            LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(212));
            hLp.topMargin = dp(6);
            segCard.addView(heat, hLp);

            if (s.armSymPct > 0f && s.legSymPct > 0f) {
                addKvDividerRow(segCard, "Arm symmetry", String.format(Locale.US, "%.1f%%", s.armSymPct),
                        s.armSymPct >= 94f ? p.emerald : p.amber, null);
                addKvDividerRow(segCard, "Leg symmetry", String.format(Locale.US, "%.1f%%", s.legSymPct),
                        s.legSymPct >= 94f ? p.emerald : p.amber, null);
            }
            if (s.smi > 0f) {
                addKvDividerRow(segCard, "Muscle index (SMI)", String.format(Locale.US, "%.2f kg/m\u00B2", s.smi),
                        p.textPrimary, new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                float lo = s.sex == 1 ? 7.0f : 5.7f;
                                float hi = s.sex == 1 ? 10.5f : 8.5f;
                                showMetricDetailSheet("Skeletal Muscle Index (SMI)", String.format(Locale.US, "%.2f kg/m\u00B2", s.smi),
                                        s.smi, 4.0f, lo, hi, 12.5f, "Low", "Healthy", "High",
                                        "Appendicular lean mass divided by height squared — the clinical marker used to screen muscle reserve.",
                                        String.format(Locale.US, "Values above %.1f kg/m\u00B2 indicate healthy limb muscle mass.", lo));
                            }
                        });
            }
            bodyContainer.addView(segCard);

            // Biological Age Profile Card
            LinearLayout ageCard = makeTonalCard();
            ageCard.addView(makeCardHeading("Biological age profile"));
            if (s.chronoAge > 0) {
                int overall = s.bodyAge > 0 ? s.bodyAge : s.metabolicAge;
                int diff = overall - s.chronoAge;
                String headline = diff < 0
                        ? ("Your body measures " + (-diff) + " year" + (-diff == 1 ? "" : "s") + " younger than your actual age")
                        : (diff > 0 ? ("Your body measures " + diff + " year" + (diff == 1 ? "" : "s") + " older than your actual age")
                        : "Your biological age matches your actual age");
                ageCard.addView(makeSubtleCaption(headline));
                MovingLifeLabCanvas.AgesComparisonView ageView = new MovingLifeLabCanvas.AgesComparisonView(act, p);
                ageView.setData(s);
                LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(176));
                aLp.topMargin = dp(8);
                ageCard.addView(ageView, aLp);
            } else {
                ageCard.addView(makeSubtleCaption("Complete a weigh-in to see your 6 biological ages."));
            }
            bodyContainer.addView(ageCard);

            // Body Measurements (Tape & US Navy Cross-Check) Card
            renderTapeCard(s, imp);

            // Cardio, Visceral Fat & Hydration Card (Tappable rows!)
            if (s.weightKg > 5f) {
                LinearLayout bioCard = makeTonalCard();
                bioCard.addView(makeCardHeading("Cardio & hydration"));
                final int vfal = MovingLifeWidgetBridge.getLatestVfal();
                if (vfal > 0) {
                    int vCol = vfal <= 9 ? p.emerald : (vfal <= 14 ? p.amber : p.coral);
                    addKvDividerRow(bioCard, "Visceral fat level", vfal + (vfal <= 9 ? " · Healthy" : " · Elevated"),
                            vCol, new View.OnClickListener() {
                                @Override public void onClick(View v) {
                                    showMetricDetailSheet("Visceral Fat Level", String.valueOf(vfal),
                                            vfal, 1f, 1f, 9f, 22f, "Optimal", "Healthy", "High",
                                            "Fat stored deep around internal organs. Lower levels correlate strongly with metabolic and cardiovascular health.",
                                            "Aim to keep visceral fat between 1 and 9.");
                                }
                            });
                }
                int hr = MovingLifeWidgetBridge.getLatestHeartRate();
                if (hr > 30) {
                    addKvDividerRow(bioCard, "Standing heart rate", hr + " bpm", p.textPrimary, null);
                }
                addKvDividerRow(bioCard, "Cardiac index", String.format(Locale.US, "%.2f L/min/m\u00B2", s.cardiacIndex),
                        p.textPrimary, new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                showMetricDetailSheet("Cardiac Index", String.format(Locale.US, "%.2f L/min/m\u00B2", s.cardiacIndex),
                                        s.cardiacIndex, 2.0f, 2.5f, 4.0f, 4.8f, "Low", "Normal", "High",
                                        "Estimated cardiac output normalized by Mosteller body surface area (" + String.format(Locale.US, "%.2f m\u00B2", s.bsa) + ").",
                                        "Normal resting adult range is 2.5–4.0 L/min/m\u00B2.");
                            }
                        });
                addKvDividerRow(bioCard, "Fat-burn HR (Zone 2)", s.hrLow + "–" + s.hrHigh + " bpm", p.textPrimary, null);
                final String bloat = s.ecwTbwRatio <= 0.375f ? "Lean / dry"
                        : (s.ecwTbwRatio <= 0.392f ? "Balanced" : "Extra water");
                addKvDividerRow(bioCard, "Hydration balance", String.format(Locale.US, "%.3f · %s", s.ecwTbwRatio, bloat),
                        s.ecwTbwRatio <= 0.392f ? p.emerald : p.amber, new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                showMetricDetailSheet("Hydration Balance (ECW/TBW)", String.format(Locale.US, "%.3f", s.ecwTbwRatio),
                                        s.ecwTbwRatio, 0.34f, 0.36f, 0.39f, 0.43f, "Dry", "Optimal", "Retaining",
                                        "Ratio of extracellular water to total body water. Spikes often reflect sodium intake, travel, or workout inflammation rather than fat gain.",
                                        "Optimal range is 0.360–0.390.");
                            }
                        });
                addKvDividerRow(bioCard, "Daily water goal", String.format(Locale.US, "%.1f L/day", s.waterTargetL), p.textPrimary, null);
                bodyContainer.addView(bioCard);
            }
        }

        private void renderTapeCard(final MovingLifeWidgetBridge.InsightsSnapshot s, final boolean imp) {
            LinearLayout card = makeTonalCard();
            card.addView(makeCardHeading("Tape & US Navy cross-check"));
            MovingLifeWidgetBridge.TapeSnapshot tape = MovingLifeWidgetBridge.getTapeSnapshot(act);
            float heightCm = MovingLifeWidgetBridge.getLatestHeightCm();
            if (tape != null && tape.hasAny) {
                final float navyBf = MovingLifeAccuracyBridge.computeUsNavyBodyFat(s.sex, heightCm, tape.neck, tape.waist, tape.hip);
                final float whtr = MovingLifeAccuracyBridge.computeWhtr(tape.waist, heightCm);
                String whtrCat = MovingLifeAccuracyBridge.whtrCategory(whtr);
                if (navyBf > 0f) {
                    float fused = s.fatPct > 1f ? ((navyBf + s.fatPct) / 2f) : navyBf;
                    addKvDividerRow(card, "US Navy body fat", String.format(Locale.US, "%.1f%% (scale %.1f%%)", navyBf, s.fatPct), p.textPrimary, null);
                    addKvDividerRow(card, "Blended estimate", String.format(Locale.US, "%.1f%%", fused), p.accent, null);
                }
                if (whtr > 0f) {
                    int wCol = whtr < 0.50f ? p.emerald : (whtr < 0.60f ? p.amber : p.coral);
                    addKvDividerRow(card, "Waist-to-height ratio", String.format(Locale.US, "%.2f · %s", whtr, whtrCat),
                            wCol, new View.OnClickListener() {
                                @Override public void onClick(View v) {
                                    showMetricDetailSheet("Waist-to-Height Ratio (WHtR)", String.format(Locale.US, "%.2f", whtr),
                                            whtr, 0.32f, 0.40f, 0.50f, 0.68f, "Lean", "Optimal", "Elevated",
                                            "Simple clinical screen for central fat: keep your waist circumference below half your height (< 0.50).",
                                            "WHtR tracks abdominal fat changes accurately even when BIA water fluctuates.");
                                }
                            });
                }
                StringBuilder summary = new StringBuilder();
                if (tape.neck > 0f) summary.append("Neck ").append(MovingLifePrefs.formatLength(tape.neck, imp));
                if (tape.waist > 0f) {
                    if (summary.length() > 0) summary.append(" · ");
                    summary.append("Waist ").append(MovingLifePrefs.formatLength(tape.waist, imp));
                }
                if (tape.hip > 0f) {
                    if (summary.length() > 0) summary.append(" · ");
                    summary.append("Hip ").append(MovingLifePrefs.formatLength(tape.hip, imp));
                }
                if (summary.length() > 0) card.addView(makeSubtleCaption(summary.toString()));
            } else {
                card.addView(makeSubtleCaption("Log neck & waist measurements to cross-check your scale against the US Navy method and Waist-to-Height ratio."));
            }

            TextView logBtn = makeTonalButton("Log measurements", new View.OnClickListener() {
                @Override public void onClick(View v) { showTapeLoggerDialog(s.sex, imp); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(12);
            card.addView(logBtn, lp);
            bodyContainer.addView(card);
        }

        // ==================== TAB 3: GOALS ====================

        private void renderGoalsTab(final MovingLifeWidgetBridge.InsightsSnapshot s, final boolean imp) {
            boolean has = s.weightKg > 5f;
            int tdee = s.amr > 0 ? s.amr : Math.round(s.bmr * 1.375f);
            int targetKcal = Math.max(1200, tdee);
            String macroMode = "maint";

            // Active Body-Composition Goal Card
            LinearLayout goalCard = makeTonalCard();
            goalCard.addView(makeCardHeading("Body composition goal"));
            if (!has) {
                goalCard.addView(makeSubtleCaption("Complete one weigh-in to unlock personalized calorie, macro, and ETA coaching."));
            } else if (s.goalIsFat && s.planFatTarget > 3f && s.planEndSec > 0L) {
                long nowSec = System.currentTimeMillis() / 1000L;
                double daysLeft = Math.max(1.0, (s.planEndSec - nowSec) / 86400.0);
                double fatDelta = s.planFatTarget - s.fatPct;
                double ppPerWeek = (fatDelta / daysLeft) * 7.0;
                String mode;
                if (Math.abs(fatDelta) < 0.5) {
                    mode = "Body recomposition";
                    macroMode = "maint";
                } else if (fatDelta < 0.0) {
                    mode = "Fat loss cut";
                    macroMode = "cut";
                } else {
                    mode = "Lean mass gain";
                    macroMode = "bulk";
                }
                boolean sustainable = Math.abs(ppPerWeek) <= 0.75;
                double estKgDelta = s.weightKg > 5f ? s.weightKg * (fatDelta / 100.0) : 0.0;
                int dailyDelta = (int) Math.round((estKgDelta * 7700.0) / daysLeft);
                targetKcal = Math.max(Math.max(1200, s.bmr), Math.min(5000, tdee + dailyDelta));

                TextView sub = new TextView(act);
                sub.setText(String.format(Locale.US, "%s · %+.2f pp/wk (%s)",
                        mode, ppPerWeek, sustainable ? "Sustainable" : "Aggressive"));
                sub.setTextColor(sustainable ? p.emerald : p.amber);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                sub.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                sLp.topMargin = dp(6);
                goalCard.addView(sub, sLp);

                float startFat = s.planFatStart > 1f ? s.planFatStart : s.fatPct;
                float frac = Math.abs(startFat - s.planFatTarget) >= 0.2f
                        ? (startFat - s.fatPct) / (startFat - s.planFatTarget) : 1f;
                MovingLifeLabCanvas.GoalProgressView prog = new MovingLifeLabCanvas.GoalProgressView(act, p);
                prog.setProgress(frac,
                        String.format(Locale.US, "Start %.1f%%", startFat),
                        String.format(Locale.US, "Target %.1f%%", s.planFatTarget));
                LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
                prLp.topMargin = dp(12);
                goalCard.addView(prog, prLp);

                String etaLine = MovingLifeAccuracyBridge.formatFatEmaEtaLine(
                        MovingLifeWidgetBridge.getRichHistory(), s.fatPct, s.planFatTarget, s.planEndSec);
                addKvDividerRow(goalCard, "Projection", etaLine, p.textPrimary, null);
                if (s.planWeightTarget > 10f) {
                    addKvDividerRow(goalCard, "Reference weight", MovingLifePrefs.formatWeight(s.planWeightTarget, imp), p.textSecondary, null);
                }
            } else if (s.planWeightTarget > 10f && s.planEndSec > 0L) {
                long nowSec = System.currentTimeMillis() / 1000L;
                double daysLeft = Math.max(1.0, (s.planEndSec - nowSec) / 86400.0);
                double kgDelta = s.planWeightTarget - s.weightKg;
                double kgPerWeek = (kgDelta / daysLeft) * 7.0;
                String mode;
                if (Math.abs(kgDelta) < 0.8) {
                    mode = "Body recomposition";
                    macroMode = "maint";
                } else if (kgDelta < 0) {
                    mode = "Fat loss cut";
                    macroMode = "cut";
                } else {
                    mode = "Lean muscle gain";
                    macroMode = "bulk";
                }
                boolean sustainable = Math.abs(kgPerWeek) <= 0.75;
                int dailyDelta = (int) Math.round((kgDelta * 7700.0) / daysLeft);
                targetKcal = Math.max(Math.max(1200, s.bmr), Math.min(5000, tdee + dailyDelta));

                TextView sub = new TextView(act);
                sub.setText(String.format(Locale.US, "%s · %s/wk (%s)",
                        mode, MovingLifePrefs.formatWeightDelta((float) kgPerWeek, imp),
                        sustainable ? "Sustainable" : "Aggressive"));
                sub.setTextColor(sustainable ? p.emerald : p.amber);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                sub.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                sLp.topMargin = dp(6);
                goalCard.addView(sub, sLp);

                float startW = s.planWeightStart > 10f ? s.planWeightStart : s.weightKg;
                float frac = Math.abs(startW - s.planWeightTarget) >= 0.2f
                        ? (startW - s.weightKg) / (startW - s.planWeightTarget) : 1f;
                MovingLifeLabCanvas.GoalProgressView prog = new MovingLifeLabCanvas.GoalProgressView(act, p);
                prog.setProgress(frac,
                        "Start " + MovingLifePrefs.formatWeight(startW, imp),
                        "Target " + MovingLifePrefs.formatWeight(s.planWeightTarget, imp));
                LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
                prLp.topMargin = dp(12);
                goalCard.addView(prog, prLp);

                String etaLine = MovingLifeAccuracyBridge.formatEmaEtaLine(
                        MovingLifeWidgetBridge.getRichHistory(), s.weightKg, s.planWeightTarget, s.planEndSec);
                addKvDividerRow(goalCard, "Projection", etaLine, p.textPrimary, null);
                if (s.planFatTarget > 3f) {
                    addKvDividerRow(goalCard, "Target body fat", String.format(Locale.US, "%.1f%%", s.planFatTarget), p.textPrimary, null);
                }
            } else {
                addKvDividerRow(goalCard, "Maintenance", tdee + " kcal/day", p.textPrimary, null);
                addKvDividerRow(goalCard, "Steady cut (-0.4 kg/wk)", Math.max(Math.max(1200, s.bmr), tdee - 440) + " kcal/day", p.textSecondary, null);
                addKvDividerRow(goalCard, "Lean gain (+0.25 kg/wk)", (tdee + 275) + " kcal/day", p.textSecondary, null);
            }

            TextView editBtn = makeTonalButton("Set or edit goal", new View.OnClickListener() {
                @Override public void onClick(View v) { showGoalEditorDialog(s, imp); }
            });
            LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            eLp.topMargin = dp(12);
            goalCard.addView(editBtn, eLp);
            bodyContainer.addView(goalCard);

            // Daily Nutrition & Macro Split Card
            if (has) {
                LinearLayout nutCard = makeTonalCard();
                nutCard.addView(makeCardHeading("Daily nutrition target"));
                nutCard.addView(makeSubtleCaption(String.format(Locale.US, "%d kcal/day · TDEE %d kcal", targetKcal, tdee)));
                int[] macros = MovingLifeAccuracyBridge.computeDailyMacros(targetKcal, s.ffmKg, macroMode);
                MovingLifeLabCanvas.MacroSplitBarView mBar = new MovingLifeLabCanvas.MacroSplitBarView(act, p);
                mBar.setData(macros[0], macros[1], macros[2]);
                LinearLayout.LayoutParams mbLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
                mbLp.topMargin = dp(10);
                nutCard.addView(mBar, mbLp);
                bodyContainer.addView(nutCard);

                // Composition Benchmarks Card
                LinearLayout benchCard = makeTonalCard();
                benchCard.addView(makeCardHeading("Benchmarks"));
                float ffmiCeil = s.sex == 1 ? 25.0f : 21.0f;
                int ceilPct = Math.max(10, Math.min(100, Math.round((s.normFfmi / ffmiCeil) * 100f)));
                addKvDividerRow(benchCard, "Body fat peer rank", "Top " + s.bodyFatPercentile + "%", p.textPrimary, null);
                addKvDividerRow(benchCard, "Natural muscle potential", ceilPct + "% of FFMI ceiling", p.textPrimary, null);
                addKvDividerRow(benchCard, "Muscle-to-fat ratio", String.format(Locale.US, "%.2fx", s.muscleToFatRatio), p.textPrimary, null);
                addKvDividerRow(benchCard, "Daily burn equivalent", String.format(Locale.US, "%.1f hrs brisk walk", tdee / 280f), p.textSecondary, null);
                bodyContainer.addView(benchCard);
            }

            // Health Connect Live Body-Composition Sync Card
            LinearLayout hcCard = makeTonalCard();
            hcCard.addView(makeCardHeading("Health Connect body-comp sync"));
            boolean[] perms = MovingLifeHealthConnectBridge.getGrantedSyncPermissions(act);
            String[] pNames = {"Lean body mass", "Bone mass", "Body water", "Basal metabolic rate"};
            int grantedCount = 0;
            for (boolean b : perms) if (b) grantedCount++;
            hcCard.addView(makeSubtleCaption(grantedCount == 4
                    ? "All 4 extended body-composition records sync automatically on weigh-in."
                    : (grantedCount + " of 4 extended write permissions granted.")));
            for (int i = 0; i < pNames.length; i++) {
                addKvDividerRow(hcCard, pNames[i], perms[i] ? "Granted" : "Off", perms[i] ? p.emerald : p.textMuted, null);
            }
            TextView hcBtn = makeTonalButton("Manage Health Connect permissions", new View.OnClickListener() {
                @Override public void onClick(View v) { openHealthConnectPermissions(); }
            });
            LinearLayout.LayoutParams hcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hcLp.topMargin = dp(12);
            hcCard.addView(hcBtn, hcLp);
            bodyContainer.addView(hcCard);
        }

        // ==================== GOOGLE-STYLE ACCOUNT & COMPANION SHEET ====================

        private void showAccountCompanionSheet() {
            final String[] themeKeys = {"auto", "light", "dark", "amoled"};
            final String[] themeLabels = {"Auto (System)", "Light", "Material Dark", "AMOLED Black"};
            final String[] accentKeys = {"teal", "emerald", "blue", "coral", "violet"};
            final int[] accentSwatches = {
                    p.isDark ? 0xFF4FD8D5 : 0xFF006A6A,
                    p.isDark ? 0xFF4EE09A : 0xFF157A4C,
                    p.isDark ? 0xFF7BB4FF : 0xFF1A65C2,
                    p.isDark ? 0xFFFF8A7A : 0xFFC44536,
                    p.isDark ? 0xFFC4B0FF : 0xFF644BC2
            };
            final String[] bmrKeys = {"katch_mcardle", "mifflin", "cunningham", "vendor"};
            final String[] bmrLabels = {"Katch-McArdle", "Mifflin-St Jeor", "Cunningham", "Scale default"};
            final String[] actKeys = {"auto", "sedentary", "light", "moderate", "athlete"};
            final String[] actLabels = {"App profile", "Sedentary", "Light", "Moderate", "Athlete"};

            final String[] selTheme = {MovingLifePrefs.getThemeStyle(act)};
            final String[] selAccent = {MovingLifePrefs.getAccent(act)};
            final String[] selUnit = {MovingLifePrefs.isImperial(act) ? "imperial" : "metric"};
            final String[] selBmr = {MovingLifePrefs.getBmrFormula(act)};
            final String[] selAct = {MovingLifePrefs.getActivityLevel(act)};
            final float[] selOffset = {MovingLifePrefs.getFatOffsetPct(act)};

            ScrollView sv = new ScrollView(act);
            final LinearLayout box = makeModalContainer("Account & Companion");
            sv.addView(box);
            final AlertDialog dlg = createStyledDialog(sv);

            // Header Close Button
            LinearLayout topRow = (LinearLayout) box.getChildAt(0);
            FrameLayout closeWrap = new FrameLayout(act);
            closeWrap.setContentDescription("Close");
            closeWrap.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dlg.dismiss(); }
            });
            closeWrap.addView(new MovingLifeLabCanvas.NavIconView(act, MovingLifeLabCanvas.ICON_CLOSE, p.textSecondary),
                    new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
            topRow.addView(closeWrap, new LinearLayout.LayoutParams(dp(44), dp(44)));

            // 1. Household Profiles
            List<MovingLifeWidgetBridge.UserProfile> profs = MovingLifeWidgetBridge.getProfiles();
            MovingLifeWidgetBridge.UserProfile curProf = MovingLifeWidgetBridge.getActiveProfile();
            boolean imp = MovingLifePrefs.isImperial(act);
            if (!profs.isEmpty()) {
                box.addView(makeModalSection("Household profiles"));
                for (int i = 0; i < profs.size(); i++) {
                    final MovingLifeWidgetBridge.UserProfile u = profs.get(i);
                    boolean isCur = curProf != null && curProf.userId.equals(u.userId);
                    String detail = u.name + " · " + u.age + "y · " + MovingLifePrefs.formatHeight(u.heightCm, imp);
                    TextView pBtn = makeChoiceChip(detail, isCur, new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            MovingLifePrefs.setSelectedUserId(act, u.userId);
                            MovingLifeWidgetBridge.refreshAllWidgets(act);
                            dlg.dismiss();
                            refreshForced();
                        }
                    });
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.topMargin = dp(6);
                    box.addView(pBtn, lp);
                }
            }

            // 2. Scale & MovingLife Companion
            box.addView(makeModalSection("Scale & MovingLife companion"));
            addSheetActionRow(box, "Pair or manage scale", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dlg.dismiss();
                    launchActivity("com.moving.movinglife.ui.device.DeviceListActivity");
                }
            });
            addSheetActionRow(box, "Unclaimed scale readings", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dlg.dismiss();
                    launchActivity("com.moving.movinglife.ui.weight.WeightUnclaimActivity");
                }
            });
            addSheetActionRow(box, "Widget style defaults", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dlg.dismiss();
                    Intent i = new Intent(act, MovingLifeWidgetConfigActivity.class);
                    i.putExtra("ml_global_defaults", true);
                    act.startActivity(i);
                }
            });
            addSheetActionRow(box, "Open MovingLife native view", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dlg.dismiss();
                    setLabVisible(false);
                }
            });

            // 3. Appearance & Units
            box.addView(makeModalSection("Appearance"));
            addTwoColSelector(box, themeKeys, themeLabels, selTheme);

            box.addView(makeModalSection("Accent color"));
            final LinearLayout swatchRow = new LinearLayout(act);
            swatchRow.setOrientation(LinearLayout.HORIZONTAL);
            swatchRow.setGravity(Gravity.CENTER_VERTICAL);
            final View[] swViews = new View[accentKeys.length];
            for (int i = 0; i < accentKeys.length; i++) {
                final int idx = i;
                FrameLayout wrap = new FrameLayout(act);
                wrap.setContentDescription("Accent " + accentKeys[i]);
                final View dot = new View(act);
                swViews[i] = dot;
                boolean sel = accentKeys[i].equals(selAccent[0]);
                dot.setBackground(MovingLifeThemeEngine.roundedCard(
                        accentSwatches[i], sel ? p.textPrimary : 0, dp(16), sel ? dp(2) : 0));
                wrap.addView(dot, new FrameLayout.LayoutParams(dp(32), dp(32), Gravity.CENTER));
                wrap.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        selAccent[0] = accentKeys[idx];
                        for (int j = 0; j < swViews.length; j++) {
                            boolean s2 = (j == idx);
                            swViews[j].setBackground(MovingLifeThemeEngine.roundedCard(
                                    accentSwatches[j], s2 ? p.textPrimary : 0, dp(16), s2 ? dp(2) : 0));
                        }
                    }
                });
                swatchRow.addView(wrap, new LinearLayout.LayoutParams(0, dp(48), 1f));
            }
            box.addView(swatchRow);

            box.addView(makeModalSection("Units"));
            addTwoColSelector(box, new String[]{"metric", "imperial"},
                    new String[]{"Metric (kg, cm)", "Imperial (lb, in)"}, selUnit);

            // 4. Body-Composition Engine
            box.addView(makeModalSection("BMR equation"));
            addTwoColSelector(box, bmrKeys, bmrLabels, selBmr);

            box.addView(makeModalSection("Activity level"));
            addTwoColSelector(box, actKeys, actLabels, selAct);

            final TextView offLbl = makeModalSection(String.format(Locale.US,
                    "DEXA body fat calibration: %+.1f%%", selOffset[0]));
            box.addView(offLbl);
            box.addView(makeSubtleCaption("Example: if DEXA measured 16% and your scale reads 18%, set -2.0%."));
            SeekBar sb = new SeekBar(act);
            sb.setMax(20);
            sb.setProgress(Math.max(0, Math.min(20, Math.round((selOffset[0] + 5.0f) * 2.0f))));
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    selOffset[0] = (progress / 2.0f) - 5.0f;
                    offLbl.setText(String.format(Locale.US, "DEXA body fat calibration: %+.1f%%", selOffset[0]));
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
            LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sbLp.topMargin = dp(6);
            box.addView(sb, sbLp);

            // Explicit Cancel + Apply footer
            LinearLayout footer = new LinearLayout(act);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            fLp.topMargin = dp(16);
            footer.addView(makeTonalButton("Cancel", new View.OnClickListener() {
                @Override public void onClick(View v) { dlg.dismiss(); }
            }), makeHalfLp(true));
            footer.addView(makePrimaryButton("Apply", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    MovingLifePrefs.setThemeStyle(act, selTheme[0]);
                    MovingLifePrefs.setAccent(act, selAccent[0]);
                    MovingLifePrefs.setImperial(act, "imperial".equals(selUnit[0]));
                    MovingLifePrefs.setBmrFormula(act, selBmr[0]);
                    MovingLifePrefs.setActivityLevel(act, selAct[0]);
                    MovingLifePrefs.setFatOffsetPct(act, selOffset[0]);
                    MovingLifeWidgetBridge.refreshAllWidgets(act);
                    dlg.dismiss();
                    rethemeAndRefresh();
                }
            }), makeHalfLp(false));
            box.addView(footer, fLp);

            dlg.show();
        }

        private void addTwoColSelector(LinearLayout parent, final String[] keys, String[] labels, final String[] target) {
            final TextView[] views = new TextView[keys.length];
            for (int i = 0; i < keys.length; i += 2) {
                LinearLayout row = new LinearLayout(act);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rLp.topMargin = dp(6);
                for (int c = 0; c < 2 && (i + c) < keys.length; c++) {
                    final int idx = i + c;
                    TextView tv = makeChoiceChip(labels[idx], keys[idx].equals(target[0]), new View.OnClickListener() {
                        @Override public void onClick(View v) {
                            target[0] = keys[idx];
                            for (int j = 0; j < views.length; j++) {
                                boolean sel = (j == idx);
                                views[j].setTextColor(sel ? p.onPrimaryContainer : p.textSecondary);
                                views[j].setBackground(MovingLifeThemeEngine.roundedCard(
                                        sel ? p.primaryContainer : p.surfaceElevated, 0, dp(12), 0));
                                views[j].setTypeface(Typeface.create("sans-serif-medium", sel ? Typeface.BOLD : Typeface.NORMAL));
                            }
                        }
                    });
                    views[idx] = tv;
                    row.addView(tv, makeHalfLp(c == 0));
                }
                if (i + 1 >= keys.length) {
                    row.addView(new View(act), makeHalfLp(false));
                }
                parent.addView(row, rLp);
            }
        }

        private void showMetricDetailSheet(
                String title, String valueStr,
                float val, float min, float optLo, float optHi, float max,
                String lowLbl, String optLbl, String highLbl,
                String explanation, String guidance
        ) {
            LinearLayout box = makeModalContainer(title);
            final AlertDialog dlg = createStyledDialog(box);

            TextView valTv = new TextView(act);
            valTv.setText(valueStr);
            valTv.setTextColor(p.accent);
            valTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
            valTv.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vLp.topMargin = dp(6);
            box.addView(valTv, vLp);

            MovingLifeLabCanvas.RangeMeterView meter = new MovingLifeLabCanvas.RangeMeterView(act, p);
            meter.setRange(val, min, optLo, optHi, max, lowLbl, optLbl, highLbl);
            LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            mLp.topMargin = dp(6);
            box.addView(meter, mLp);

            TextView expTv = new TextView(act);
            expTv.setText(explanation + "\n\n" + guidance);
            expTv.setTextColor(p.textSecondary);
            expTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            expTv.setLineSpacing(dp(4), 1f);
            LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            eLp.topMargin = dp(10);
            box.addView(expTv, eLp);

            TextView closeBtn = makePrimaryButton("Got it", new View.OnClickListener() {
                @Override public void onClick(View v) { dlg.dismiss(); }
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.topMargin = dp(16);
            box.addView(closeBtn, cLp);
            dlg.show();
        }

        private void showTapeLoggerDialog(int sex, final boolean imp) {
            MovingLifeWidgetBridge.TapeSnapshot cur = MovingLifeWidgetBridge.getTapeSnapshot(act);
            String u = MovingLifePrefs.lengthUnit(imp);
            ScrollView sv = new ScrollView(act);
            LinearLayout box = makeModalContainer("Body measurements (" + u + ")");
            sv.addView(box);
            final AlertDialog dlg = createStyledDialog(sv);

            final EditText etNeck = addNumberField(box, "Neck (" + u + ")",
                    cur != null && cur.neck > 0f ? MovingLifePrefs.displayLength(cur.neck, imp) : 0f);
            final EditText etWaist = addNumberField(box, "Waist at navel (" + u + ")",
                    cur != null && cur.waist > 0f ? MovingLifePrefs.displayLength(cur.waist, imp) : 0f);
            final EditText etHip = (sex == 0)
                    ? addNumberField(box, "Hip (" + u + ", required for female US Navy)",
                    cur != null && cur.hip > 0f ? MovingLifePrefs.displayLength(cur.hip, imp) : 0f)
                    : null;

            final LinearLayout optGroup = new LinearLayout(act);
            optGroup.setOrientation(LinearLayout.VERTICAL);
            optGroup.setVisibility(View.GONE);
            final EditText etHipOpt = (sex != 0)
                    ? addNumberField(optGroup, "Hip (" + u + ", optional)",
                    cur != null && cur.hip > 0f ? MovingLifePrefs.displayLength(cur.hip, imp) : 0f)
                    : null;
            final EditText etChest = addNumberField(optGroup, "Chest (" + u + ", optional)",
                    cur != null && cur.chest > 0f ? MovingLifePrefs.displayLength(cur.chest, imp) : 0f);
            final EditText etArm = addNumberField(optGroup, "Arm / Bicep (" + u + ", optional)",
                    cur != null && cur.leftArm > 0f ? MovingLifePrefs.displayLength(cur.leftArm, imp) : 0f);
            final EditText etThigh = addNumberField(optGroup, "Thigh (" + u + ", optional)",
                    cur != null && cur.leftThigh > 0f ? MovingLifePrefs.displayLength(cur.leftThigh, imp) : 0f);

            final TextView toggleOpt = new TextView(act);
            toggleOpt.setText("+ Optional limb measurements");
            toggleOpt.setTextColor(p.accent);
            toggleOpt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            toggleOpt.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            toggleOpt.setMinimumHeight(dp(44));
            toggleOpt.setGravity(Gravity.CENTER_VERTICAL);
            toggleOpt.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    boolean show = optGroup.getVisibility() != View.VISIBLE;
                    optGroup.setVisibility(show ? View.VISIBLE : View.GONE);
                    toggleOpt.setText(show ? "Hide optional measurements" : "+ Optional limb measurements");
                }
            });
            LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tLp.topMargin = dp(8);
            box.addView(toggleOpt, tLp);
            box.addView(optGroup);

            LinearLayout footer = new LinearLayout(act);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            fLp.topMargin = dp(14);
            footer.addView(makeTonalButton("Cancel", new View.OnClickListener() {
                @Override public void onClick(View v) { dlg.dismiss(); }
            }), makeHalfLp(true));
            footer.addView(makePrimaryButton("Save", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    float hipRaw = etHip != null ? parseEd(etHip) : parseEd(etHipOpt);
                    MovingLifePrefs.saveManualTape(act,
                            MovingLifePrefs.toCm(parseEd(etNeck), imp),
                            MovingLifePrefs.toCm(parseEd(etWaist), imp),
                            MovingLifePrefs.toCm(hipRaw, imp),
                            MovingLifePrefs.toCm(parseEd(etChest), imp),
                            MovingLifePrefs.toCm(parseEd(etArm), imp),
                            MovingLifePrefs.toCm(parseEd(etThigh), imp));
                    dlg.dismiss();
                    refresh();
                }
            }), makeHalfLp(false));
            box.addView(footer, fLp);
            dlg.show();
        }

        private void showGoalEditorDialog(final MovingLifeWidgetBridge.InsightsSnapshot s, final boolean imp) {
            ScrollView sv = new ScrollView(act);
            LinearLayout box = makeModalContainer("Body composition goal");
            sv.addView(box);
            final AlertDialog dlg = createStyledDialog(sv);

            final String[] selType = {MovingLifePrefs.getGoalType(act)};
            box.addView(makeModalSection("Goal focus"));
            addTwoColSelector(box, new String[]{"weight", "fat"},
                    new String[]{"Weight", "Body fat %"}, selType);

            String u = MovingLifePrefs.weightUnit(imp);
            float curTargetDisp;
            if ("fat".equals(selType[0]) && s.planFatTarget > 3f) {
                curTargetDisp = s.planWeightTarget > 10f ? MovingLifePrefs.displayWeight(s.planWeightTarget, imp)
                        : (s.weightKg > 5f ? MovingLifePrefs.displayWeight(s.weightKg, imp) : 0f);
            } else if (s.planWeightTarget > 10f) {
                curTargetDisp = MovingLifePrefs.displayWeight(s.planWeightTarget, imp);
            } else {
                curTargetDisp = s.weightKg > 5f ? MovingLifePrefs.displayWeight(s.weightKg, imp) : 0f;
            }
            final EditText etWeight = addNumberField(box, "Target weight (" + u + ")", curTargetDisp);
            float curFatDisp = s.planFatTarget > 3f ? s.planFatTarget : (s.fatPct > 1f ? s.fatPct : 0f);
            final EditText etFat = addNumberField(box, "Target body fat %", curFatDisp);
            box.addView(makeSubtleCaption("Weight is required for a weight goal; body fat is required for a body fat goal. The other value is optional."));
            long remWks = 12L;
            if (s.planEndSec > System.currentTimeMillis() / 1000L) {
                remWks = Math.max(2L, Math.min(52L, (s.planEndSec - System.currentTimeMillis() / 1000L) / (7L * 86400L)));
            }
            final EditText etWeeks = addNumberField(box, "Timeline (weeks, 2–52)", (float) remWks);

            final TextView errTv = new TextView(act);
            errTv.setTextColor(p.coral);
            errTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            errTv.setVisibility(View.GONE);
            LinearLayout.LayoutParams erLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            erLp.topMargin = dp(8);
            box.addView(errTv, erLp);

            LinearLayout footer = new LinearLayout(act);
            footer.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            fLp.topMargin = dp(14);
            footer.addView(makeTonalButton("Cancel", new View.OnClickListener() {
                @Override public void onClick(View v) { dlg.dismiss(); }
            }), makeHalfLp(true));
            footer.addView(makePrimaryButton("Save goal", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    boolean fatGoal = "fat".equals(selType[0]);
                    float rawW = parseEd(etWeight);
                    float targetKg = imp ? (rawW / 2.2046226f) : rawW;
                    float fatT = parseEd(etFat);
                    if (fatGoal) {
                        if (fatT < 3f || fatT > 65f) {
                            errTv.setText("Enter a target body fat between 3% and 65%.");
                            errTv.setVisibility(View.VISIBLE);
                            return;
                        }
                        if (rawW > 0.1f && (targetKg < 25f || targetKg > 280f)) {
                            errTv.setText("Reference weight must be between 25 and 280 kg, or left blank.");
                            errTv.setVisibility(View.VISIBLE);
                            return;
                        }
                    } else {
                        if (targetKg < 25f || targetKg > 280f) {
                            errTv.setText("Enter a valid target weight between 25 and 280 kg.");
                            errTv.setVisibility(View.VISIBLE);
                            return;
                        }
                        if (fatT > 0.1f && (fatT < 3f || fatT > 65f)) {
                            errTv.setText("Optional body fat must be between 3% and 65%, or left blank.");
                            errTv.setVisibility(View.VISIBLE);
                            return;
                        }
                    }
                    int wks = Math.max(2, Math.min(52, Math.round(parseEd(etWeeks))));
                    long endSec = (System.currentTimeMillis() / 1000L) + (wks * 7L * 86400L);
                    float startKg = s.weightKg > 5f ? s.weightKg : targetKg;
                    MovingLifePrefs.setGoalType(act, selType[0]);
                    MovingLifePrefs.saveCustomGoal(act, startKg, targetKg, s.fatPct, fatT, endSec);
                    MovingLifeWidgetBridge.refreshAllWidgets(act);
                    dlg.dismiss();
                    refresh();
                }
            }), makeHalfLp(false));
            box.addView(footer, fLp);

            if (MovingLifePrefs.getCustomGoalWeightKg(act) > 10f || MovingLifePrefs.getCustomGoalFatPct(act) > 3f) {
                TextView resetLink = new TextView(act);
                resetLink.setText("Clear custom goal");
                resetLink.setGravity(Gravity.CENTER);
                resetLink.setTextColor(p.coral);
                resetLink.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                resetLink.setMinimumHeight(dp(44));
                resetLink.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        new AlertDialog.Builder(act)
                                .setTitle("Clear custom goal?")
                                .setMessage("Your active custom goal will be removed.")
                                .setNegativeButton("Cancel", null)
                                .setPositiveButton("Clear", new android.content.DialogInterface.OnClickListener() {
                                    @Override public void onClick(android.content.DialogInterface d2, int which) {
                                        MovingLifePrefs.clearCustomGoal(act);
                                        MovingLifeWidgetBridge.refreshAllWidgets(act);
                                        dlg.dismiss();
                                        refresh();
                                    }
                                }).show();
                    }
                });
                LinearLayout.LayoutParams rlLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlLp.topMargin = dp(6);
                box.addView(resetLink, rlLp);
            }
            dlg.show();
        }

        private void showWeighInDetailDialog(MovingLifeWidgetBridge.WeighInEntry e,
                                             MovingLifeWidgetBridge.WeighInEntry prev, boolean imp) {
            String ds = e.tsSec > 0L
                    ? Instant.ofEpochSecond(e.tsSec).atZone(ZoneId.systemDefault()).format(ROW_DATE)
                    : "Check-in";
            LinearLayout box = makeModalContainer(ds);
            final AlertDialog dlg = createStyledDialog(box);

            float fatKg = e.fatPct > 1f ? (e.weightKg * e.fatPct / 100f) : 0f;
            String deltaStr = prev != null ? (" (" + MovingLifePrefs.formatWeightDelta(e.weightKg - prev.weightKg, imp) + ")") : "";
            addKvDividerRow(box, "Weight", MovingLifePrefs.formatWeight(e.weightKg, imp) + deltaStr, p.textPrimary, null);
            if (e.fatPct > 0f) {
                addKvDividerRow(box, "Body fat", String.format(Locale.US, "%.1f%% (%s)", e.fatPct, MovingLifePrefs.formatWeight(fatKg, imp)), p.textPrimary, null);
            }
            if (e.leanKg > 5f) addKvDividerRow(box, "Lean mass", MovingLifePrefs.formatWeight(e.leanKg, imp), p.textPrimary, null);
            if (e.musclePct > 0f) addKvDividerRow(box, "Muscle rate", String.format(Locale.US, "%.1f%%", e.musclePct), p.textSecondary, null);
            if (e.waterPct > 0f) addKvDividerRow(box, "Body water", String.format(Locale.US, "%.1f%%", e.waterPct), p.textSecondary, null);
            if (e.boneKg > 0.5f) addKvDividerRow(box, "Bone mass", MovingLifePrefs.formatWeight(e.boneKg, imp), p.textSecondary, null);
            if (e.bmi > 0f) addKvDividerRow(box, "BMI", String.format(Locale.US, "%.1f", e.bmi), p.textSecondary, null);
            if (e.bmr > 0) addKvDividerRow(box, "BMR", e.bmr + " kcal", p.textSecondary, null);
            if (e.heartRate > 30) addKvDividerRow(box, "Heart rate", e.heartRate + " bpm", p.textSecondary, null);

            TextView ok = makePrimaryButton("Close", new View.OnClickListener() {
                @Override public void onClick(View v) { dlg.dismiss(); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(14);
            box.addView(ok, lp);
            dlg.show();
        }

        private void openHealthConnectPermissions() {
            try {
                Class<?> pc = Class.forName("androidx.health.connect.client.PermissionController");
                Object companion = pc.getField("Companion").get(null);
                java.lang.reflect.Method create = companion.getClass()
                        .getMethod("createRequestPermissionResultContract");
                Object contract = create.invoke(companion);
                java.util.Set<String> perms = new java.util.HashSet<>();
                perms.add(MovingLifeHealthConnectBridge.PERM_LEAN);
                perms.add(MovingLifeHealthConnectBridge.PERM_BONE);
                perms.add(MovingLifeHealthConnectBridge.PERM_WATER);
                perms.add(MovingLifeHealthConnectBridge.PERM_BMR);
                java.lang.reflect.Method createIntent = contract.getClass()
                        .getMethod("createIntent", android.content.Context.class, Object.class);
                Object intent = createIntent.invoke(contract, act, perms);
                if (intent instanceof Intent) {
                    act.startActivity((Intent) intent);
                    return;
                }
            } catch (Throwable ignored) {
            }
            String[] actions = {
                    "android.health.connect.action.MANAGE_HEALTH_PERMISSIONS",
                    "androidx.health.ACTION_MANAGE_HEALTH_PERMISSIONS",
                    "androidx.health.ACTION_HEALTH_CONNECT_SETTINGS"
            };
            for (String action : actions) {
                try {
                    Intent i = new Intent(action);
                    i.putExtra(Intent.EXTRA_PACKAGE_NAME, act.getPackageName());
                    act.startActivity(i);
                    return;
                } catch (Throwable ignored) {
                }
            }
            Toast.makeText(act, "Open Android Settings → Health Connect → MovingLife", Toast.LENGTH_LONG).show();
        }

        // ==================== MATERIAL 3 UI PRIMITIVES ====================

        private LinearLayout makeTonalCard() {
            LinearLayout card = new LinearLayout(act);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(16), dp(16), dp(16), dp(16));
            card.setBackground(MovingLifeThemeEngine.roundedCard(p.surface, 0, dp(22), 0));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(12);
            card.setLayoutParams(lp);
            return card;
        }

        private TextView makeCardHeading(String text) {
            TextView tv = new TextView(act);
            tv.setText(text);
            tv.setTextColor(p.textPrimary);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            return tv;
        }

        private TextView makeSubtleCaption(String text) {
            TextView tv = new TextView(act);
            tv.setText(text);
            tv.setTextColor(p.textMuted);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setLineSpacing(dp(3), 1f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(6);
            tv.setLayoutParams(lp);
            return tv;
        }

        private void addTappableMetricRow(
                String l1, String v1, String s1, int c1, View.OnClickListener click1,
                String l2, String v2, String s2, int c2, View.OnClickListener click2
        ) {
            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(makeMetricTile(l1, v1, s1, c1, click1), makeHalfLp(true));
            row.addView(makeMetricTile(l2, v2, s2, c2, click2), makeHalfLp(false));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(12);
            bodyContainer.addView(row, lp);
        }

        private LinearLayout makeMetricTile(String label, String value, String sub, int statusCol, View.OnClickListener click) {
            LinearLayout tile = new LinearLayout(act);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setPadding(dp(16), dp(14), dp(14), dp(14));
            tile.setBackground(MovingLifeThemeEngine.roundedCard(p.surface, 0, dp(20), 0));
            tile.setOnClickListener(click);

            LinearLayout top = new LinearLayout(act);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            TextView tvL = new TextView(act);
            tvL.setText(label);
            tvL.setTextColor(p.textMuted);
            tvL.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tvL.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            top.addView(tvL, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            top.addView(makeChevron(p.textMuted));
            tile.addView(top);

            TextView tvV = new TextView(act);
            tvV.setText(value);
            tvV.setTextColor(p.textPrimary);
            tvV.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
            tvV.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vLp.topMargin = dp(6);
            tile.addView(tvV, vLp);

            LinearLayout subRow = new LinearLayout(act);
            subRow.setOrientation(LinearLayout.HORIZONTAL);
            subRow.setGravity(Gravity.CENTER_VERTICAL);
            View dot = new View(act);
            dot.setBackground(MovingLifeThemeEngine.roundedCard(statusCol, 0, dp(4), 0));
            subRow.addView(dot, new LinearLayout.LayoutParams(dp(7), dp(7)));

            TextView tvS = new TextView(act);
            tvS.setText(sub);
            tvS.setTextColor(p.textSecondary);
            tvS.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            tvS.setMaxLines(1);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sLp.leftMargin = dp(6);
            subRow.addView(tvS, sLp);

            LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            srLp.topMargin = dp(4);
            tile.addView(subRow, srLp);
            return tile;
        }

        private LinearLayout makeCompactStat(String label, String val, int valCol) {
            LinearLayout box = new LinearLayout(act);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER_HORIZONTAL);
            box.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView l = new TextView(act);
            l.setText(label);
            l.setTextColor(p.textMuted);
            l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            box.addView(l);
            TextView v = new TextView(act);
            v.setText(val);
            v.setTextColor(valCol);
            v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            v.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(2);
            box.addView(v, lp);
            return box;
        }

        private void addKvDividerRow(LinearLayout parent, String label, String value, int valCol, View.OnClickListener click) {
            View div = new View(act);
            div.setBackgroundColor(p.divider);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            dlp.topMargin = dp(8);
            parent.addView(div, dlp);

            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(44));
            row.setPadding(0, dp(8), 0, dp(4));

            TextView lTv = new TextView(act);
            lTv.setText(label);
            lTv.setTextColor(p.textSecondary);
            lTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            row.addView(lTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView vTv = new TextView(act);
            vTv.setText(value);
            vTv.setTextColor(valCol);
            vTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            vTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            row.addView(vTv);

            if (click != null) {
                View ch = makeChevron(p.textMuted);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(16), dp(16));
                clp.leftMargin = dp(6);
                row.addView(ch, clp);
                row.setOnClickListener(click);
            }
            parent.addView(row);
        }

        private void addSheetActionRow(LinearLayout parent, String label, View.OnClickListener click) {
            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(48));
            row.setPadding(dp(14), dp(10), dp(12), dp(10));
            row.setBackground(MovingLifeThemeEngine.roundedCard(p.surfaceElevated, 0, dp(14), 0));
            row.setOnClickListener(click);

            TextView tv = new TextView(act);
            tv.setText(label);
            tv.setTextColor(p.textPrimary);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(makeChevron(p.textMuted));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(6);
            parent.addView(row, lp);
        }

        private View makeChevron(int color) {
            MovingLifeLabCanvas.NavIconView ch = new MovingLifeLabCanvas.NavIconView(act, MovingLifeLabCanvas.ICON_CHEVRON, color);
            ch.setLayoutParams(new LinearLayout.LayoutParams(dp(16), dp(16)));
            return ch;
        }

        private TextView makeColHeader(String text, int gravity) {
            TextView tv = new TextView(act);
            tv.setText(text);
            tv.setGravity(gravity);
            tv.setTextColor(p.textMuted);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            return tv;
        }

        private LinearLayout makeModalContainer(String title) {
            LinearLayout box = new LinearLayout(act);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(20), dp(18), dp(20), dp(20));
            box.setBackground(MovingLifeThemeEngine.roundedCard(p.surface, 0, dp(26), 0));

            LinearLayout header = new LinearLayout(act);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            TextView t = new TextView(act);
            t.setText(title);
            t.setTextColor(p.textPrimary);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            header.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            box.addView(header);
            return box;
        }

        private AlertDialog createStyledDialog(View content) {
            AlertDialog dlg = new AlertDialog.Builder(act).setView(content).create();
            Window w = dlg.getWindow();
            if (w != null) w.setBackgroundDrawable(new ColorDrawable(0x00000000));
            return dlg;
        }

        private TextView makeModalSection(String text) {
            TextView tv = new TextView(act);
            tv.setText(text);
            tv.setTextColor(p.textSecondary);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(16);
            tv.setLayoutParams(lp);
            return tv;
        }

        private EditText addNumberField(LinearLayout parent, String label, float initialVal) {
            parent.addView(makeModalSection(label));
            EditText et = new EditText(act);
            et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            et.setTextColor(p.textPrimary);
            et.setHintTextColor(p.textMuted);
            et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            et.setMinimumHeight(dp(48));
            et.setPadding(dp(14), dp(10), dp(14), dp(10));
            et.setBackground(MovingLifeThemeEngine.roundedCard(p.surfaceElevated, 0, dp(14), 0));
            if (initialVal > 0.1f) et.setText(String.format(Locale.US, "%.1f", initialVal));
            else et.setHint("0.0");
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(6);
            parent.addView(et, lp);
            return et;
        }

        private float parseEd(EditText et) {
            if (et == null) return 0f;
            try {
                String s = et.getText() != null ? et.getText().toString().trim() : "";
                return s.isEmpty() ? 0f : Float.parseFloat(s);
            } catch (Throwable ignored) {
                return 0f;
            }
        }

        private TextView makeChoiceChip(String label, boolean selected, View.OnClickListener click) {
            TextView tv = new TextView(act);
            tv.setText(label);
            tv.setGravity(Gravity.CENTER);
            tv.setMinimumHeight(dp(44));
            tv.setTextColor(selected ? p.onPrimaryContainer : p.textSecondary);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", selected ? Typeface.BOLD : Typeface.NORMAL));
            tv.setPadding(dp(10), dp(10), dp(10), dp(10));
            tv.setBackground(MovingLifeThemeEngine.roundedCard(
                    selected ? p.primaryContainer : p.surfaceElevated, 0, dp(12), 0));
            tv.setOnClickListener(click);
            return tv;
        }

        private TextView makePrimaryButton(String label, View.OnClickListener click) {
            TextView tv = new TextView(act);
            tv.setText(label);
            tv.setGravity(Gravity.CENTER);
            tv.setMinimumHeight(dp(48));
            tv.setTextColor(p.onAccent);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setPadding(dp(14), dp(12), dp(14), dp(12));
            tv.setBackground(MovingLifeThemeEngine.roundedCard(p.accent, 0, dp(14), 0));
            tv.setOnClickListener(click);
            return tv;
        }

        private TextView makeTonalButton(String label, View.OnClickListener click) {
            TextView tv = new TextView(act);
            tv.setText(label);
            tv.setGravity(Gravity.CENTER);
            tv.setMinimumHeight(dp(48));
            tv.setTextColor(p.textPrimary);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            tv.setPadding(dp(12), dp(12), dp(12), dp(12));
            tv.setBackground(MovingLifeThemeEngine.roundedCard(p.surfaceElevated, 0, dp(14), 0));
            tv.setOnClickListener(click);
            return tv;
        }

        private LinearLayout.LayoutParams makeHalfLp(boolean left) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (left) lp.rightMargin = dp(5);
            else lp.leftMargin = dp(5);
            return lp;
        }

        private int bodyFatStatusColor(float fatPct, int sex) {
            float optHi = sex == 1 ? 20.5f : 28.5f;
            float elevHi = sex == 1 ? 26.0f : 34.0f;
            if (fatPct <= optHi) return p.emerald;
            if (fatPct <= elevHi) return p.amber;
            return p.coral;
        }

        private String bodyFatStatusLabel(float fatPct, int sex) {
            float ath = sex == 1 ? 14.5f : 22.0f;
            float optHi = sex == 1 ? 20.5f : 28.5f;
            float elevHi = sex == 1 ? 26.0f : 34.0f;
            if (fatPct <= ath) return "Athletic";
            if (fatPct <= optHi) return "Healthy";
            if (fatPct <= elevHi) return "Above target";
            return "Elevated";
        }

        private void launchActivity(String className) {
            try {
                Intent i = new Intent();
                i.setClassName(act.getPackageName(), className);
                act.startActivity(i);
            } catch (Throwable ignored) {
            }
        }

        private int getStatusBarHeight() {
            int resId = act.getResources().getIdentifier("status_bar_height", "dimen", "android");
            return resId > 0 ? act.getResources().getDimensionPixelSize(resId) : dp(28);
        }

        private int dp(int v) {
            return Math.round(v * act.getResources().getDisplayMetrics().density);
        }
    }

    // ==================== NATIVE BACK INTERCEPTOR ====================

    private static final class BackWindowCallback implements Window.Callback {
        private final Window.Callback base;
        private final LabController ctrl;

        BackWindowCallback(Window.Callback base, LabController ctrl) {
            this.base = base;
            this.ctrl = ctrl;
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                if (event.getAction() == KeyEvent.ACTION_DOWN && ctrl.shouldConsumeBack()) {
                    return true;
                }
                if (event.getAction() == KeyEvent.ACTION_UP && ctrl.handleBackPressed()) {
                    return true;
                }
            }
            return base.dispatchKeyEvent(event);
        }

        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return base.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTouchEvent(MotionEvent event) { return base.dispatchTouchEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return base.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return base.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return base.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return base.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return base.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return base.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return base.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return base.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { base.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { base.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { base.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { base.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { base.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { base.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return base.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return base.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return base.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return base.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { base.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { base.onActionModeFinished(mode); }
    }

    private static List<MovingLifeWidgetBridge.WeighInEntry> filterByDays(
            List<MovingLifeWidgetBridge.WeighInEntry> all, int days) {
        if (all == null || all.isEmpty() || days <= 0) {
            return all != null ? all : new ArrayList<MovingLifeWidgetBridge.WeighInEntry>();
        }
        long latestTs = all.get(all.size() - 1).tsSec;
        long cutoff = latestTs - (days * 86400L);
        List<MovingLifeWidgetBridge.WeighInEntry> out = new ArrayList<>();
        for (MovingLifeWidgetBridge.WeighInEntry e : all) {
            if (e.tsSec >= cutoff) out.add(e);
        }
        return out.size() >= 2 ? out : all;
    }

    private static float extractMetric(MovingLifeWidgetBridge.WeighInEntry e, int metric, boolean imp) {
        switch (metric) {
            case 1: return e.fatPct;
            case 2: return e.leanKg > 5f ? MovingLifePrefs.displayWeight(e.leanKg, imp) : 0f;
            case 3: return e.bmi;
            case 4: return e.bmr;
            case 5: return e.waterPct;
            default: return MovingLifePrefs.displayWeight(e.weightKg, imp);
        }
    }

    private static String metricUnit(int metric, boolean imp) {
        switch (metric) {
            case 1:
            case 5: return "%";
            case 3: return "";
            case 4: return "kcal";
            default: return MovingLifePrefs.weightUnit(imp);
        }
    }

    private static String classifyArchetype(float fatPct, float normFfmi, int sex) {
        float leanCut = sex == 1 ? 15.0f : 23.0f;
        float modCut = sex == 1 ? 21.0f : 29.0f;
        float highMuscle = sex == 1 ? 20.0f : 16.8f;
        if (fatPct <= leanCut && normFfmi >= highMuscle) return "Lean athletic";
        if (fatPct <= leanCut) return "Lean endurance";
        if (normFfmi >= highMuscle && fatPct <= modCut) return "Muscular build";
        if (fatPct <= modCut) return "Balanced fit";
        return "Recomp focus";
    }
}
