package app.smartlife.extension;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.window.OnBackInvokedDispatcher;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A self-contained, full-screen "SmartLife Patches" settings screen, built programmatically so it
 * needs no bundled resources. Shown from the two injected entry points (long-press the settings
 * button in the profile tab, and long-press the toolbar of the in-app Settings screen).
 *
 * <p>The layout follows the settings screens of Morphe and recent Android versions: a top bar with
 * a back arrow, a large title, category headers in the accent color, rows grouped on rounded
 * cards, switches on the right and sliders inline. It follows the app's light or dark mode, with a
 * black background in dark mode like the app itself.
 */
@SuppressWarnings("unused")
public final class SmartLifeSettingsScreen {

    private interface BooleanCallback {
        void onChanged(boolean value);
    }

    private SmartLifeSettingsScreen() {}

    private static boolean isJapanese() {
        return "ja".equals(Locale.getDefault().getLanguage());
    }

    private static String text(String ja, String en) {
        return isJapanese() ? ja : en;
    }

    /**
     * Attach a long-press handler to a view (the profile-tab settings button, or the Settings
     * screen toolbar) that opens the SmartLife Patches screen. Called from patched app code.
     */
    public static void attachSettingsLongPress(final View view) {
        if (view == null) return;
        try {
            view.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    show(v.getContext());
                    return true;
                }
            });
        } catch (Throwable ignored) {
        }
    }

    /** Entry point called from patched app code with an Activity context. */
    public static void show(Context context) {
        if (context == null) return;
        try {
            // Fallback in case the early capture did not run.
            SmartLifeSettings.init(context);
            new Screen(context).show();
        } catch (Throwable t) {
            Log.w(SmartLifeSettings.LOG_TAG, "Failed to show the settings screen", t);
        }
    }

    /** One opened settings screen. */
    private static final class Screen {
        private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);

        /** The Activity context the screen was opened from; dialogs and links start from it. */
        private final Context context;
        private final SettingsPalette p;
        private final Dialog dialog;
        /** The dialog's themed context, used for every view of the screen. */
        private final Context ui;
        private final ChangeTracker tracker;

        private FrameLayout root;
        private LinearLayout list;
        private View restartBar;
        private int bottomInset;
        private boolean closing;
        /** "Later" was chosen in the restart prompt: closing no longer asks. */
        private boolean restartDeclined;
        private Dialog restartPrompt;
        private boolean restartBarShown;
        private Application.ActivityLifecycleCallbacks activityWatcher;

        Screen(Context context) {
            this.context = context;
            p = SettingsPalette.from(context);
            dialog = new Dialog(context, p.dark
                    ? android.R.style.Theme_Material_NoActionBar
                    : android.R.style.Theme_Material_Light_NoActionBar) {
                // Back before Android 13; the callback below takes over from there, which
                // also covers back gestures on Android 16 and later.
                @SuppressLint("GestureBackNavigation")
                @Override
                public void onBackPressed() {
                    close();
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                dialog.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                        OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::close);
            }
            ui = dialog.getContext();
            tracker = new ChangeTracker(this::updateRestartBar);
        }

        void show() {
            root = new FrameLayout(ui);
            root.setBackgroundColor(p.background);

            LinearLayout column = new LinearLayout(ui);
            column.setOrientation(LinearLayout.VERTICAL);
            root.addView(column, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            final TextView barTitle = new TextView(ui);
            column.addView(topBar(barTitle));
            final View barDivider = new View(ui);
            barDivider.setBackgroundColor(p.divider);
            barDivider.setAlpha(0f);
            column.addView(barDivider, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, hairline()));

            ScrollView scroll = new ScrollView(ui);
            scroll.setFillViewport(true);
            scroll.setVerticalScrollBarEnabled(false);
            list = new LinearLayout(ui);
            list.setOrientation(LinearLayout.VERTICAL);
            list.setPadding(p.dp(16), 0, p.dp(16), p.dp(24));
            scroll.addView(list, new ScrollView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            column.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // The small title in the top bar appears once the large title scrolls away.
            final int fadeStart = p.dp(16);
            final int fadeLength = p.dp(32);
            scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> {
                float f = Math.max(0f, Math.min(1f, (y - fadeStart) / (float) fadeLength));
                barTitle.setAlpha(f);
                barDivider.setAlpha(y > 0 ? 1f : 0f);
            });

            addHeader();
            addSettings();
            addAbout();

            restartBar = restartBar();
            restartBar.setVisibility(View.GONE);
            root.addView(restartBar, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM));

            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int left, top, right, bottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets bars = insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    left = bars.left;
                    top = bars.top;
                    right = bars.right;
                    bottom = bars.bottom;
                } else {
                    left = insets.getSystemWindowInsetLeft();
                    top = insets.getSystemWindowInsetTop();
                    right = insets.getSystemWindowInsetRight();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                column.setPadding(left, top, right, 0);
                bottomInset = bottom;
                FrameLayout.LayoutParams params =
                        (FrameLayout.LayoutParams) restartBar.getLayoutParams();
                params.setMargins(p.dp(16) + left, 0, p.dp(16) + right, p.dp(16) + bottom);
                restartBar.setLayoutParams(params);
                updateListPadding();
                return insets;
            });

            dialog.setContentView(root);
            setUpWindow(dialog.getWindow());
            dialog.setOnDismissListener(d -> unwatchActivity());
            dialog.show();
            watchActivity();

            root.setAlpha(0f);
            root.setTranslationY(p.dp(32));
            root.animate().alpha(1f).translationY(0f).setDuration(220)
                    .setInterpolator(new DecelerateInterpolator(1.5f)).start();
        }

        /** Full screen, drawn behind transparent system bars whose icons match the mode. */
        private void setUpWindow(Window window) {
            if (window == null) return;
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            // Transparent, so the whole screen fades in over the app.
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setFormat(PixelFormat.TRANSLUCENT);
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND
                    | WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                    | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
            // Android 7 has no dark navigation bar icons; keep them readable on a light screen.
            boolean lightNavigationIcons = !p.dark && Build.VERSION.SDK_INT >= 26;
            window.setNavigationBarColor(!p.dark && !lightNavigationIcons
                    ? 0x99000000 : Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= 29) window.setNavigationBarContrastEnforced(false);

            View decor = window.getDecorView();
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (!p.dark) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (lightNavigationIcons) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            decor.setSystemUiVisibility(flags);
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(p.dark ? 0 : mask, mask);
                }
            }
        }

        /**
         * Back arrow and back key. With a change still waiting for a restart, the screen stays
         * open and asks first; it closes once "Later" or "Restart" is chosen.
         */
        private void close() {
            if (closing) return;
            if (!restartDeclined && tracker.changed()) {
                if (restartPrompt != null && restartPrompt.isShowing()) return;
                // Never trap the user on the screen if the prompt cannot be shown.
                if (showRestartDialog()) return;
            }
            closing = true;
            try {
                root.animate().alpha(0f).translationY(p.dp(24)).setDuration(160)
                        .withEndAction(this::dismiss).start();
            } catch (Throwable t) {
                dismiss();
            }
        }

        private void dismiss() {
            try {
                if (dialog.isShowing()) dialog.dismiss();
            } catch (Throwable ignored) {
            }
        }

        /**
         * The screen is a dialog of the Activity it was opened from, so it cannot outlive it.
         * When that Activity is destroyed (for example recreated by a dark-mode or rotation
         * change), the screen and the restart prompt are dismissed before the window would
         * leak, and a pending change is mentioned in a toast, since the prompt is gone.
         */
        private void watchActivity() {
            final Activity activity = SettingsPalette.findActivity(context);
            if (activity == null) return;
            activityWatcher = new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityDestroyed(Activity destroyed) {
                    if (destroyed != activity) return;
                    boolean pending = !restartDeclined && tracker.changed();
                    unwatchActivity();
                    try {
                        if (restartPrompt != null && restartPrompt.isShowing()) {
                            restartPrompt.dismiss();
                        }
                    } catch (Throwable ignored) {
                    }
                    dismiss();
                    if (pending) {
                        try {
                            Toast.makeText(activity.getApplicationContext(),
                                    text("設定の変更はアプリの再起動後に反映されます",
                                            "The setting changes apply after the app restarts"),
                                    Toast.LENGTH_LONG).show();
                        } catch (Throwable ignored) {
                        }
                    }
                }

                @Override public void onActivityCreated(Activity a, Bundle state) {}
                @Override public void onActivityStarted(Activity a) {}
                @Override public void onActivityResumed(Activity a) {}
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle state) {}
            };
            activity.getApplication().registerActivityLifecycleCallbacks(activityWatcher);
        }

        private void unwatchActivity() {
            if (activityWatcher == null) return;
            Activity activity = SettingsPalette.findActivity(context);
            if (activity != null) {
                activity.getApplication().unregisterActivityLifecycleCallbacks(activityWatcher);
            }
            activityWatcher = null;
        }

        // ---------------------------------------------------------------- top of the screen

        private View topBar(TextView title) {
            LinearLayout bar = new LinearLayout(ui);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setMinimumHeight(p.dp(64));
            bar.setPadding(p.dp(4), 0, p.dp(16), 0);

            ImageView back = new ImageView(ui);
            back.setImageDrawable(new LineIcon(LineIcon.BACK, p.text, p.dp(24)));
            back.setScaleType(ImageView.ScaleType.CENTER);
            back.setContentDescription(text("戻る", "Navigate up"));
            setRipple(back, android.R.attr.selectableItemBackgroundBorderless);
            back.setOnClickListener(v -> close());
            bar.addView(back, new LinearLayout.LayoutParams(p.dp(48), p.dp(48)));

            title.setText("SmartLife Patches");
            title.setTextColor(p.text);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            title.setTypeface(MEDIUM);
            title.setSingleLine(true);
            title.setAlpha(0f);
            // The large title below already reads the name out.
            title.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            params.setMarginStart(p.dp(12));
            bar.addView(title, params);
            return bar;
        }

        private void addHeader() {
            TextView title = new TextView(ui);
            title.setText("SmartLife Patches");
            title.setTextColor(p.text);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
            title.setTypeface(MEDIUM);
            title.setPadding(p.dp(4), p.dp(4), p.dp(4), 0);
            list.addView(title);

            TextView summary = new TextView(ui);
            summary.setText(text("適用したパッチの動作をアプリ内で切り替えます。",
                    "Change how the applied patches behave in the app."));
            summary.setTextColor(p.textSecondary);
            summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            summary.setPadding(p.dp(4), p.dp(6), p.dp(4), p.dp(4));
            list.addView(summary);
        }

        // ---------------------------------------------------------------- settings

        private void addSettings() {
            boolean hasAnySection = false;

            List<View> aiRows = new ArrayList<>();
            boolean hideAiApplied = SmartLifeSettings.isPatchApplied(SmartLifeSettings.PATCH_HIDE_AI);
            // The app shows the Plus badge only with the AI assistant, so its row is greyed out
            // while the AI assistant is hidden.
            final List<View> plusRows = new ArrayList<>();
            if (hideAiApplied) {
                aiRows.add(toggleRow(
                        text("AIアシスタントを非表示", "Hide AI assistant"),
                        text("Hey Tuya の AI バー・AI タブ・フローティングボール・ショートカットを隠します。",
                                "Hide the Hey Tuya AI bar, AI tab, floating ball and shortcut."),
                        SmartLifeSettings.KEY_HIDE_AI, true,
                        hidden -> setRowsEnabled(plusRows, !hidden)));
            }
            if (SmartLifeSettings.isPatchApplied(SmartLifeSettings.PATCH_HIDE_AI_PLUS_BADGE)) {
                plusRows.add(toggleRow(
                        text("AI Plus バッジを非表示", "Hide AI Plus badge"),
                        text("ホーム右上の「+」ボタン横の「Plus」(AI サブスクの体験版案内) を隠します。"
                                        + "AI アシスタントを非表示にしている間は常に隠れます。",
                                "Hide the \"Plus\" badge (AI subscription trial) next to the home "
                                        + "\"+\" button. Always hidden while the AI assistant is hidden."),
                        SmartLifeSettings.KEY_HIDE_AI_PLUS_BADGE, true, null));
                if (hideAiApplied) {
                    setRowsEnabled(plusRows,
                            !SmartLifeSettings.getBoolean(SmartLifeSettings.KEY_HIDE_AI, true));
                }
                aiRows.addAll(plusRows);
            }
            hasAnySection |= addSection(text("AI", "AI"), aiRows);

            List<View> homeRows = new ArrayList<>();
            if (SmartLifeSettings.isPatchApplied(SmartLifeSettings.PATCH_HIDE_HOME_RECOMMENDATIONS)) {
                homeRows.add(toggleRow(
                        text("ホームのおすすめを非表示", "Hide home recommendations"),
                        text("ホーム画面の「おすすめ」カードを表示しません。",
                                "Hide the \"Recommended\" cards on the home screen."),
                        SmartLifeSettings.KEY_HIDE_HOME_RECOMMENDATIONS, true, null));
            }
            hasAnySection |= addSection(text("ホーム", "Home"), homeRows);

            List<View> smartRows = new ArrayList<>();
            if (SmartLifeSettings.isPatchApplied(SmartLifeSettings.PATCH_HIDE_SMART_APP_TAB)) {
                smartRows.add(toggleRow(
                        text("Smart App タブを非表示", "Hide Smart App tab"),
                        text("スマートタブ上部の「Smart App」タブ (AI アプリ作成) を表示しません。",
                                "Hide the \"Smart App\" (AI app builder) tab on the smart tab."),
                        SmartLifeSettings.KEY_HIDE_SMART_APP_TAB, true, null));
            }
            if (SmartLifeSettings.isPatchApplied(SmartLifeSettings.PATCH_HIDE_SCENE_RECOMMENDATIONS)) {
                smartRows.add(toggleRow(
                        text("シーンのおすすめを非表示", "Hide scene recommendations"),
                        text("自動化・ワンクリック実行の一覧の下に出る「おすすめ」を表示しません。",
                                "Hide the recommended scenes under the automation and tap-to-run lists."),
                        SmartLifeSettings.KEY_HIDE_SCENE_RECOMMENDATIONS, true, null));
            }
            hasAnySection |= addSection(text("スマート", "Smart"), smartRows);

            // Liquid Glass and its own settings on one card, the tab toggles on another.
            List<View> glassRows = new ArrayList<>();
            if (SmartLifeSettings.isPatchApplied(SmartLifeSettings.PATCH_LIQUID_GLASS)) {
                final List<View> glassChildren = new ArrayList<>();
                glassRows.add(toggleRow(
                        text("Liquid Glass", "Liquid glass"),
                        text("下部バーを、背後の画面を屈折させる浮いたガラスのカプセルにします"
                                        + "（屈折は Android 13 以降）。",
                                "Show the bottom bar as a floating glass capsule that refracts the "
                                        + "screen behind it (refraction needs Android 13 or newer)."),
                        SmartLifeSettings.KEY_LIQUID_GLASS_NAV, true,
                        enabled -> setRowsEnabled(glassChildren, enabled)));

                glassChildren.add(toggleRow(
                        text("屈折エフェクト", "Refraction"),
                        text("背後の画面をガラス越しに屈折させます（Android 13 以降）。"
                                        + "オフにすると半透明のガラスになり、動作が軽くなります。",
                                "Refract the screen behind the glass (Android 13 or newer). Off "
                                        + "uses a translucent glass, which is lighter."),
                        SmartLifeSettings.KEY_LIQUID_GLASS_REFRACTION, true, null));
                glassChildren.add(toggleRow(
                        text("タブのラベルを表示", "Show tab labels"),
                        text("オフにするとアイコンだけになります。",
                                "Turn off to show only the icons."),
                        SmartLifeSettings.KEY_LIQUID_GLASS_LABELS, true, null));
                glassChildren.add(sliderRow(
                        text("バーの下の余白", "Bar bottom gap"),
                        SmartLifeSettings.KEY_LIQUID_GLASS_BOTTOM,
                        SmartLifeSettings.LIQUID_GLASS_BOTTOM_RANGE, "dp"));
                glassChildren.add(sliderRow(
                        text("バーの左右の余白", "Bar side gap"),
                        SmartLifeSettings.KEY_LIQUID_GLASS_SIDE,
                        SmartLifeSettings.LIQUID_GLASS_SIDE_RANGE, "dp"));

                setRowsEnabled(glassChildren, SmartLifeSettings.getBoolean(
                        SmartLifeSettings.KEY_LIQUID_GLASS_NAV, true));
                glassRows.addAll(glassChildren);
            }

            List<View> tabRows = new ArrayList<>();
            if (SmartLifeSettings.isPatchApplied(SmartLifeSettings.PATCH_HIDE_NAVIGATION_TABS)) {
                tabRows.add(toggleRow(
                        text("Explore（発見）タブを非表示", "Hide Explore tab"),
                        text("下部バーから Explore（発見）タブを取り除きます。",
                                "Remove the Explore tab from the bottom bar."),
                        SmartLifeSettings.KEY_HIDE_NAV_EXPLORE, false, null));
                tabRows.add(toggleRow(
                        text("スマートタブを非表示", "Hide Smart tab"),
                        text("下部バーからスマートタブを取り除きます。シーン・自動化の画面に入れなくなります。",
                                "Remove the Smart tab from the bottom bar. Scenes and automations "
                                        + "can no longer be opened."),
                        SmartLifeSettings.KEY_HIDE_NAV_SMART, false, null));
                tabRows.add(toggleRow(
                        text("Mall タブを非表示", "Hide Mall tab"),
                        text("下部バーから Mall（ショップ）タブを取り除きます（表示される地域のみ）。",
                                "Remove the Mall (shop) tab from the bottom bar, where it is shown."),
                        SmartLifeSettings.KEY_HIDE_NAV_MALL, false, null));
            }
            hasAnySection |= addSection(text("ナビゲーションバー", "Navigation bar"),
                    glassRows, tabRows);

            if (!hasAnySection) {
                LinearLayout card = card();
                TextView empty = new TextView(ui);
                empty.setText(text(
                        "アプリ内で切り替えられるパッチは適用されていません。",
                        "No runtime-configurable patches are applied."));
                empty.setTextColor(p.textSecondary);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(p.dp(24), p.dp(28), p.dp(24), p.dp(28));
                card.addView(empty);
                LinearLayout.LayoutParams params = cardParams();
                params.topMargin = p.dp(24);
                list.addView(card, params);
            }

            TextView note = new TextView(ui);
            note.setText(text(
                    "変更はアプリの再起動後に反映されます。"
                            + "広告とテレメトリはパッチ適用時に除去済みのため、ここでは切り替えません。",
                    "Changes take effect after the app restarts. Ads and telemetry are removed "
                            + "at patch time and are not toggled here."));
            note.setTextColor(p.textSecondary);
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            note.setLineSpacing(p.dp(2), 1f);
            note.setPadding(p.dp(16), p.dp(12), p.dp(16), 0);
            list.addView(note);
        }

        /** Version and repository link, at the bottom of the screen. Values come from Gradle. */
        private void addAbout() {
            List<View> rows = new ArrayList<>();
            rows.add(infoRow("SmartLife Patches",
                    "v" + BuildConfig.PATCHES_VERSION + "  ·  by " + BuildConfig.PATCHES_AUTHOR
                            + "  ·  " + BuildConfig.PATCHES_LICENSE, null, false));
            rows.add(infoRow("GitHub", BuildConfig.PATCHES_REPOSITORY,
                    "https://github.com/" + BuildConfig.PATCHES_REPOSITORY, true));
            addSection(text("このパッチについて", "About"), rows);
        }

        // ---------------------------------------------------------------- building blocks

        /**
         * Adds a category header followed by one card per non-empty row list. Adds nothing and
         * returns false when every list is empty.
         */
        @SafeVarargs
        private final boolean addSection(String title, List<View>... cards) {
            boolean any = false;
            for (List<View> rows : cards) any |= !rows.isEmpty();
            if (!any) return false;

            TextView header = new TextView(ui);
            header.setText(title);
            header.setTextColor(p.accent);
            header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            header.setTypeface(MEDIUM);
            header.setPadding(p.dp(16), p.dp(28), p.dp(16), p.dp(10));
            if (Build.VERSION.SDK_INT >= 28) header.setAccessibilityHeading(true);
            list.addView(header);

            boolean first = true;
            for (List<View> rows : cards) {
                if (rows.isEmpty()) continue;
                LinearLayout card = card();
                for (int i = 0; i < rows.size(); i++) {
                    if (i > 0) card.addView(rowDivider());
                    card.addView(rows.get(i));
                }
                LinearLayout.LayoutParams params = cardParams();
                if (!first) params.topMargin = p.dp(12);
                list.addView(card, params);
                first = false;
            }
            return true;
        }

        private LinearLayout card() {
            LinearLayout card = new LinearLayout(ui);
            card.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(p.surface);
            shape.setCornerRadius(p.dp(20));
            card.setBackground(shape);
            // Clips the rows' ripples to the rounded corners.
            card.setClipToOutline(true);
            return card;
        }

        private LinearLayout.LayoutParams cardParams() {
            return new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        private View rowDivider() {
            View line = new View(ui);
            line.setBackgroundColor(p.divider);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, hairline());
            params.setMarginStart(p.dp(16));
            params.setMarginEnd(p.dp(16));
            line.setLayoutParams(params);
            return line;
        }

        private int hairline() {
            return Math.max(1, Math.round(p.density * 0.75f));
        }

        /** A title and a summary, stacked, taking the free width of a row. */
        private LinearLayout texts(String title, String summary) {
            LinearLayout texts = new LinearLayout(ui);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView t = new TextView(ui);
            t.setText(title);
            t.setTextColor(p.text);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            texts.addView(t);

            if (summary != null) {
                TextView s = new TextView(ui);
                s.setText(summary);
                s.setTextColor(p.textSecondary);
                s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                s.setLineSpacing(p.dp(1.5f), 1f);
                s.setPadding(0, p.dp(3), 0, 0);
                texts.addView(s);
            }
            return texts;
        }

        private LinearLayout row() {
            LinearLayout row = new LinearLayout(ui);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(p.dp(64));
            row.setPadding(p.dp(16), p.dp(14), p.dp(16), p.dp(14));
            return row;
        }

        private View toggleRow(String title, String summary, final String key,
                               boolean defaultValue, final BooleanCallback onToggled) {
            LinearLayout row = row();
            row.addView(texts(title, summary));

            final ModernSwitch sw = new ModernSwitch(ui, p);
            boolean initial = SmartLifeSettings.getBoolean(key, defaultValue);
            sw.setChecked(initial);
            // The whole row is the control: it takes the taps and is read out as a switch.
            sw.setClickable(false);
            sw.setFocusable(false);
            sw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            switchParams.setMarginStart(p.dp(16));
            row.addView(sw, switchParams);

            tracker.track(key, initial);
            final boolean[] reverting = {false};
            sw.setOnCheckedChangeListener((button, isChecked) -> {
                if (reverting[0]) return;
                if (!SmartLifeSettings.setBoolean(key, isChecked)) {
                    // Never silently drop a change: tell the user and revert the switch.
                    toast(text("設定を保存できませんでした", "Could not save the setting"));
                    reverting[0] = true;
                    button.setChecked(!isChecked);
                    reverting[0] = false;
                    return;
                }
                tracker.update(key, isChecked);
                if (onToggled != null) onToggled.onChanged(isChecked);
            });

            setRipple(row, android.R.attr.selectableItemBackground);
            // Focusable for keyboards and D-pads; only automatic from Android 8.
            row.setFocusable(true);
            row.setOnClickListener(v -> {
                if (v.isEnabled()) sw.toggle();
            });
            row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host,
                                                              AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(Switch.class.getName());
                    info.setCheckable(true);
                    info.setChecked(sw.isChecked());
                }

                // The click event carries the new state, so TalkBack reads it after a toggle
                // (performClick sends it after the listener has switched).
                @Override
                public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                    super.onInitializeAccessibilityEvent(host, event);
                    event.setClassName(Switch.class.getName());
                    event.setChecked(sw.isChecked());
                }
            });
            return row;
        }

        /**
         * A setting with an inline slider: the title and current value on top, the slider and
         * its range below, and "Reset" while the value differs from the default. The value is
         * saved when the slider is let go. {@code range} is {min, max, step, default}.
         */
        private View sliderRow(String title, final String key, final int[] range,
                               final String unit) {
            final int min = range[0];
            final int step = range[2];
            final int defaultValue = range[3];
            final int[] saved = {SmartLifeSettings.rangedInt(key, range)};
            tracker.track(key, saved[0]);

            LinearLayout row = new LinearLayout(ui);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(p.dp(16), p.dp(14), p.dp(16), p.dp(10));

            LinearLayout top = new LinearLayout(ui);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(texts(title, null));

            final TextView reset = new TextView(ui);
            reset.setText(text("リセット", "Reset"));
            reset.setTextColor(p.accent);
            reset.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            reset.setTypeface(MEDIUM);
            reset.setPadding(p.dp(10), p.dp(6), p.dp(10), p.dp(6));
            setRipple(reset, android.R.attr.selectableItemBackgroundBorderless);
            top.addView(reset);

            final TextView value = new TextView(ui);
            value.setTextColor(p.accent);
            value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            value.setTypeface(MEDIUM);
            value.setGravity(Gravity.CENTER);
            value.setMinWidth(p.dp(56));
            value.setPadding(p.dp(10), p.dp(4), p.dp(10), p.dp(4));
            GradientDrawable chip = new GradientDrawable();
            chip.setColor(SettingsPalette.withAlpha(p.accent, 0.16f));
            chip.setCornerRadius(p.dp(12));
            value.setBackground(chip);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valueParams.setMarginStart(p.dp(4));
            top.addView(value, valueParams);
            row.addView(top);

            final SeekBar seekBar = new SeekBar(ui);
            seekBar.setMax((range[1] - min) / step);
            seekBar.setProgressTintList(ColorStateList.valueOf(p.accent));
            seekBar.setThumbTintList(ColorStateList.valueOf(p.accent));
            seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(p.trackOff));
            seekBar.setPadding(p.dp(16), p.dp(12), p.dp(16), p.dp(12));
            seekBar.setContentDescription(title);
            // The slider's own padding keeps room for the thumb; pull it out so the track lines
            // up with the texts.
            LinearLayout.LayoutParams seekParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            seekParams.setMarginStart(-p.dp(16));
            seekParams.setMarginEnd(-p.dp(16));
            seekParams.topMargin = p.dp(4);
            row.addView(seekBar, seekParams);

            LinearLayout ends = new LinearLayout(ui);
            ends.setOrientation(LinearLayout.HORIZONTAL);
            TextView minLabel = rangeLabel(range[0] + unit);
            ends.addView(minLabel, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            ends.addView(rangeLabel(range[1] + unit));
            row.addView(ends);

            final Runnable refresh = () -> {
                int current = min + seekBar.getProgress() * step;
                value.setText(current + unit);
                reset.setVisibility(current == defaultValue ? View.INVISIBLE : View.VISIBLE);
            };
            final Runnable commit = () -> {
                int current = min + seekBar.getProgress() * step;
                if (current == saved[0]) return;
                if (SmartLifeSettings.setInt(key, current)) {
                    saved[0] = current;
                    tracker.update(key, current);
                } else {
                    toast(text("設定を保存できませんでした", "Could not save the setting"));
                    seekBar.setProgress((saved[0] - min) / step);
                }
            };
            final boolean[] tracking = {false};
            seekBar.setProgress((saved[0] - min) / step);
            refresh.run();
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    refresh.run();
                    // Keyboard and accessibility changes come without a touch to end.
                    if (fromUser && !tracking[0]) commit.run();
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) {
                    tracking[0] = true;
                }

                @Override
                public void onStopTrackingTouch(SeekBar bar) {
                    tracking[0] = false;
                    commit.run();
                }
            });
            reset.setOnClickListener(v -> {
                if (!v.isEnabled()) return;
                seekBar.setProgress((defaultValue - min) / step);
                commit.run();
            });
            return row;
        }

        private TextView rangeLabel(String label) {
            TextView view = new TextView(ui);
            view.setText(label);
            view.setTextColor(p.textSecondary);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            return view;
        }

        /**
         * A row with a title and a summary. With a {@code url} it opens that link when tapped;
         * {@code gitHubIcon} shows the GitHub mark in front of the texts.
         */
        private View infoRow(String title, String summary, final String url,
                             boolean gitHubIcon) {
            LinearLayout row = row();
            if (gitHubIcon) {
                int size = p.dp(24);
                ImageView image = new ImageView(ui);
                image.setImageDrawable(new GitHubIcon(p.text, size));
                // Decorative: the row's texts already say "GitHub" to screen readers.
                image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
                params.setMarginEnd(p.dp(16));
                row.addView(image, params);
            }
            row.addView(texts(title, summary));

            if (url != null) {
                int size = p.dp(20);
                ImageView open = new ImageView(ui);
                open.setImageDrawable(new LineIcon(LineIcon.OPEN_EXTERNAL, p.textSecondary, size));
                open.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
                params.setMarginStart(p.dp(16));
                row.addView(open, params);

                setRipple(row, android.R.attr.selectableItemBackground);
                row.setFocusable(true);
                row.setOnClickListener(v -> openUrl(context, url));
            }
            return row;
        }

        /** The floating bar offering a restart while a change waits for one. */
        private View restartBar() {
            LinearLayout bar = new LinearLayout(ui);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(p.dp(20), p.dp(10), p.dp(10), p.dp(10));
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(p.inverseSurface);
            shape.setCornerRadius(p.dp(18));
            bar.setBackground(shape);
            bar.setElevation(p.dp(6));
            // Taps on the bar must not reach the rows behind it.
            bar.setClickable(true);

            TextView message = new TextView(ui);
            message.setText(text("再起動すると変更が反映されます", "Restart to apply the changes"));
            message.setTextColor(p.inverseText);
            message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            bar.addView(message, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView button = button(ui, text("再起動", "Restart"), true);
            button.setOnClickListener(v -> restartApp(context));
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            buttonParams.setMarginStart(p.dp(12));
            bar.addView(button, buttonParams);
            return bar;
        }

        /**
         * A pill-shaped button: {@code filled} with the accent for the main action, otherwise
         * accent text only, as in Material 3 dialogs.
         */
        private TextView button(Context themed, String label, boolean filled) {
            TextView button = new TextView(themed);
            button.setText(label);
            button.setTextColor(filled ? p.onAccent : p.accent);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            button.setTypeface(MEDIUM);
            button.setGravity(Gravity.CENTER);
            button.setMinHeight(p.dp(40));
            button.setMinWidth(p.dp(64));
            button.setPadding(p.dp(20), p.dp(8), p.dp(20), p.dp(8));
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(filled ? p.accent : Color.TRANSPARENT);
            pill.setCornerRadius(p.dp(20));
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(p.dp(20));
            int rippleColor = filled
                    ? SettingsPalette.withAlpha(p.onAccent, 0.24f)
                    : SettingsPalette.withAlpha(p.accent, 0.16f);
            button.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(rippleColor), pill, mask));
            return button;
        }

        /**
         * Asked over the screen when it is closed with a change still waiting for a restart
         * (every setting is read once per process). "Later" closes the screen without
         * restarting; back dismisses only the prompt, so the screen cannot be left without a
         * choice. Drawn like the screen: a rounded card in the same colors, "Later" as a text
         * button and "Restart" filled with the accent. Returns false if it could not be shown.
         */
        private boolean showRestartDialog() {
            try {
                final Dialog prompt = new Dialog(context, p.dark
                        ? android.R.style.Theme_Material_Dialog_NoActionBar
                        : android.R.style.Theme_Material_Light_Dialog_NoActionBar);
                prompt.setCanceledOnTouchOutside(false);
                Context themed = prompt.getContext();

                LinearLayout card = new LinearLayout(themed);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(p.dp(24), p.dp(24), p.dp(16), p.dp(16));
                GradientDrawable shape = new GradientDrawable();
                // A step lighter than the cards in dark mode, so it stands out from the screen.
                shape.setColor(p.dark ? SettingsPalette.blend(p.surface, Color.WHITE, 0.06f)
                        : p.surface);
                shape.setCornerRadius(p.dp(28));
                card.setBackground(shape);

                TextView title = new TextView(themed);
                title.setText(text("再起動が必要です", "Restart required"));
                title.setTextColor(p.text);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
                title.setPadding(0, 0, p.dp(8), 0);
                card.addView(title);

                TextView message = new TextView(themed);
                message.setText(text("変更を反映するにはアプリを再起動してください。",
                        "Restart the app to apply the changes."));
                message.setTextColor(p.textSecondary);
                message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                message.setLineSpacing(p.dp(2), 1f);
                message.setPadding(0, p.dp(14), p.dp(8), 0);
                card.addView(message);

                LinearLayout buttons = new LinearLayout(themed);
                buttons.setOrientation(LinearLayout.HORIZONTAL);
                buttons.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
                TextView later = button(themed, text("後で", "Later"), false);
                later.setOnClickListener(v -> {
                    restartDeclined = true;
                    prompt.dismiss();
                    close();
                });
                buttons.addView(later);
                TextView restart = button(themed, text("再起動", "Restart"), true);
                restart.setOnClickListener(v -> {
                    restartApp(context);
                    // Only reached when the restart failed (a toast says so): let it close.
                    restartDeclined = true;
                    prompt.dismiss();
                });
                LinearLayout.LayoutParams restartParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                restartParams.setMarginStart(p.dp(8));
                buttons.addView(restart, restartParams);
                LinearLayout.LayoutParams buttonsParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                buttonsParams.topMargin = p.dp(24);
                card.addView(buttons, buttonsParams);

                prompt.setContentView(card);
                Window window = prompt.getWindow();
                // The card draws its own rounded background.
                if (window != null) {
                    window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                }
                prompt.show();
                restartPrompt = prompt;
                // Set after show(), which would otherwise apply the theme's width.
                if (window != null) {
                    int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
                    window.setLayout(Math.min(screenWidth - p.dp(48), p.dp(400)),
                            ViewGroup.LayoutParams.WRAP_CONTENT);
                }
                return true;
            } catch (Throwable t) {
                Log.w(SmartLifeSettings.LOG_TAG, "Failed to show the restart prompt", t);
                return false;
            }
        }

        private void updateRestartBar() {
            if (restartBar == null) return;
            boolean show = tracker.changed();
            if (show == restartBarShown) return;
            restartBarShown = show;
            // Starting a new animation cancels the running one, and a cancelled animation
            // skips its end action, so a quick hide-then-show leaves the bar visible.
            if (show) {
                if (restartBar.getVisibility() != View.VISIBLE) {
                    restartBar.setVisibility(View.VISIBLE);
                    restartBar.setAlpha(0f);
                    restartBar.setTranslationY(p.dp(24));
                }
                restartBar.animate().alpha(1f).translationY(0f).setDuration(200)
                        .setInterpolator(new DecelerateInterpolator()).start();
            } else {
                restartBar.animate().alpha(0f).translationY(p.dp(24)).setDuration(150)
                        .withEndAction(() -> restartBar.setVisibility(View.GONE)).start();
            }
            updateListPadding();
        }

        /** Keeps the last rows scrollable above the system bar and the restart bar. */
        private void updateListPadding() {
            int extra = tracker.changed() ? p.dp(88) : 0;
            list.setPadding(list.getPaddingLeft(), list.getPaddingTop(),
                    list.getPaddingRight(), p.dp(24) + bottomInset + extra);
        }

        private void setRipple(View view, int attribute) {
            TypedValue ripple = new TypedValue();
            if (ui.getTheme().resolveAttribute(attribute, ripple, true)
                    && ripple.resourceId != 0) {
                view.setBackgroundResource(ripple.resourceId);
            }
        }

        private void toast(String message) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }

    private static void setRowsEnabled(List<View> rows, boolean enabled) {
        for (View row : rows) {
            setViewTreeEnabled(row, enabled);
            row.setAlpha(enabled ? 1f : 0.38f);
        }
    }

    private static void setViewTreeEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                setViewTreeEnabled(group.getChildAt(i), enabled);
            }
        }
    }

    private static void openUrl(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            // The view's context is often a ContextThemeWrapper around the Activity; start from
            // the Activity so the browser opens on top of the app instead of as a new task.
            Activity activity = SettingsPalette.findActivity(context);
            if (activity != null) {
                activity.startActivity(intent);
            } else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        } catch (Throwable e) {
            Toast.makeText(context, text("リンクを開けませんでした", "Could not open the link"),
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * The values shown when the screen opened and the values saved since, so closing it asks
     * for a restart only when something really changed (switching a toggle back does not count).
     */
    private static final class ChangeTracker {
        private final Map<String, Object> initial = new HashMap<>();
        private final Map<String, Object> current = new HashMap<>();
        private final Runnable onChange;

        ChangeTracker(Runnable onChange) {
            this.onChange = onChange;
        }

        void track(String key, Object value) {
            initial.put(key, value);
            current.put(key, value);
        }

        void update(String key, Object value) {
            current.put(key, value);
            if (onChange != null) onChange.run();
        }

        boolean changed() {
            return !initial.equals(current);
        }
    }

    /**
     * Relaunches the app from its launcher activity in a new task and ends this process, as
     * Morphe's Utils.restartApp does. The settings are already committed to disk.
     */
    private static void restartApp(Context context) {
        try {
            String packageName = context.getPackageName();
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launch == null || launch.getComponent() == null) {
                throw new IllegalStateException("No launch intent");
            }
            Intent restart = Intent.makeRestartActivityTask(launch.getComponent());
            // Android 14 and later require an explicit package on this intent.
            restart.setPackage(packageName);
            context.startActivity(restart);
            System.exit(0);
        } catch (Throwable t) {
            Log.w(SmartLifeSettings.LOG_TAG, "Failed to restart app", t);
            try {
                Toast.makeText(context, text("アプリを手動で再起動してください",
                        "Please restart the app manually"), Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        }
    }
}
