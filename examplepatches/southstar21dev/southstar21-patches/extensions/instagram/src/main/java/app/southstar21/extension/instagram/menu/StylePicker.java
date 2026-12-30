package app.southstar21.extension.instagram.menu;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.southstar21.extension.instagram.liquidglass.InstagramStyle;
import app.southstar21.extension.instagram.liquidglass.StyleChips;
import app.southstar21.extension.instagram.liquidglass.StylePicture;
import app.southstar21.extension.instagram.liquidglass.StyleStage;
import app.southstar21.extension.instagram.settings.MenuLanguage;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.instagram.ui.Restart;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.RestartSplash;
import app.southstar21.extension.shared.settings.Tr;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The first start's question: solid, Liquid Glass or Material 3 Expressive, with the same strip and
 * bars as the Style page. Back leaves everything as it came.
 */
final class StylePicker {
    private final Activity activity;
    private final Fluid.Palette palette;
    private final Runnable then;
    private final Runnable beforeRestart;
    private final Dialog dialog;
    private final Settings.Snapshot untouched;
    private final Map<Setting, Object> restartBefore;
    private int style = InstagramStyle.current();
    private StyleStage stage;
    private StyleChips chips;
    private TextView about, restartNote, go;
    private boolean finished;

    /**
     * @param then          runs once it's done, unless Instagram restarts for the pick
     * @param beforeRestart runs before it does
     */
    static void show(Activity activity, Runnable then, Runnable beforeRestart) {
        MenuLanguage.apply(activity);
        new StylePicker(activity, then, beforeRestart).open();
    }

    private StylePicker(Activity activity, Runnable then, Runnable beforeRestart) {
        this.activity = activity;
        this.then = then;
        this.beforeRestart = beforeRestart;
        palette = Fluid.Palette.of(activity);
        List<Setting> touched = new ArrayList<>(InstagramStyle.touched());
        untouched = new Settings.Snapshot(touched);
        restartBefore = MenuUndo.restartValues(touched);
        dialog = new Dialog(activity, palette.dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar) {
            @Override
            public void onBackPressed() {
                untouched.restore();
                finish();
            }
        };
    }

    private int dp(float v) {
        return Dims.dp(activity, v);
    }

    private void open() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), dp(28), dp(16), dp(20));
        TextView title = Fluid.title(activity, "Pick a style", palette);
        title.setGravity(Gravity.CENTER);
        list.addView(title, SettingsMenu.matchWrap());
        TextView lead = Fluid.text(activity, "You can change it any time under Style in the southstar21 settings.", 15,
                palette.sub, Typeface.DEFAULT);
        lead.setGravity(Gravity.CENTER);
        lead.setLineSpacing(0, 1.2f);
        lead.setPadding(dp(20), dp(10), dp(20), dp(20));
        list.addView(lead, SettingsMenu.matchWrap());

        stage = new StyleStage(activity, palette.dark);
        list.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(StyleStage.HEIGHT_DP)));
        chips = StyleChips.choice(activity, palette, this::pick);
        chips.setChosen(style, false);
        LinearLayout card = new LinearLayout(activity);
        card.setBackground(Fluid.card(activity, palette, Fluid.CARD_RADIUS));
        card.setPadding(dp(6), dp(8), dp(6), dp(10));
        card.addView(chips, SettingsMenu.matchWrap());
        LinearLayout.LayoutParams cardLp = SettingsMenu.matchWrap();
        cardLp.topMargin = dp(12);
        list.addView(card, cardLp);
        about = Fluid.text(activity, StylePages.ABOUT[style], 15, palette.sub, Typeface.DEFAULT);
        about.setGravity(Gravity.CENTER);
        about.setLineSpacing(0, 1.2f);
        about.setPadding(dp(16), dp(14), dp(16), 0);
        list.addView(about, SettingsMenu.matchWrap());

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.addView(list);
        LinearLayout page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(palette.bg);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        restartNote = Fluid.text(activity, "Instagram restarts once for this style.", 13, palette.sub, Typeface.DEFAULT);
        restartNote.setGravity(Gravity.CENTER);
        restartNote.setPadding(dp(16), dp(8), dp(16), 0);
        page.addView(restartNote, SettingsMenu.matchWrap());
        go = Fluid.button(activity, palette, "Continue", true, this::accept);
        LinearLayout.LayoutParams goLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        goLp.setMargins(dp(16), dp(10), dp(16), dp(16));
        page.addView(go, goLp);
        page.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets;
        });
        // The strip shows the settings as they are, so the ringed style is set from the start.
        InstagramStyle.pickStyle(style);
        sayRestart();

        Fluid.mirrorText(page);
        dialog.setContentView(Dims.inMenuDirection(page));
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setWindowAnimations(0);
        }
        BottomSheet.dismissWithActivity(activity, dialog);
        takePicture();
        dialog.show();
        page.requestApplyInsets();
        page.setAlpha(0f);
        page.setTranslationY(dp(28));
        page.animate().alpha(1f).translationY(0f).setDuration(460).setInterpolator(Motion.SPRING).start();
    }

    private void takePicture() {
        new StylePicture().get(picture -> {
            if (finished) return;
            stage.setPicture(picture);
            chips.setPicture(picture);
        });
    }

    private void pick(int picked) {
        if (picked == style) return;
        style = picked;
        // From how it came each time, not from the style tried before.
        untouched.restore();
        InstagramStyle.pickStyle(style);
        chips.setChosen(style, true);
        stage.changed();
        about.setText(Tr.t(StylePages.ABOUT[style]));
        sayRestart();
    }

    private void sayRestart() {
        restartNote.setVisibility(needsRestart() ? View.VISIBLE : View.INVISIBLE);
    }

    private boolean needsRestart() {
        for (Map.Entry<Setting, Object> e : restartBefore.entrySet()) {
            if (!java.util.Objects.equals(e.getValue(), SettingsMenu.currentValue(e.getKey()))) return true;
        }
        return false;
    }

    private void accept() {
        if (finished) return;
        if (!needsRestart()) {
            finish();
            return;
        }
        finished = true;
        go.setText(Tr.t("Restarting"));
        go.setEnabled(false);
        beforeRestart.run();
        go.postDelayed(() -> RestartSplash.restart(activity, Restart.SPLASH), 120);
    }

    private void finish() {
        if (finished) return;
        finished = true;
        dialog.dismiss();
        then.run();
    }
}
