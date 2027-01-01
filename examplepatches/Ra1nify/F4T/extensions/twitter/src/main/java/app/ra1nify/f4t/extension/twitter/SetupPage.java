package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.InputStream;

/** First-launch setup wizard. */
final class SetupPage implements HarpyPage {

    interface Host {
        void onThemeSelected(int index);

        void onSetupAppearanceApplied(boolean compact, int fontDelta);

        void onSetupFinished();
    }

    private static final int STEP_WELCOME = 0;
    private static final int STEP_APPEARANCE = 1;
    private static final int STEP_FINISH = 2;
    private static final int[] FONT_DELTAS = {-4, -2, 0, 2, 4};

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;
    private boolean compactDraft;
    private int fontDeltaDraft;
    private boolean appearanceDirty;
    private int step = STEP_WELCOME;

    private ScrollView rootView;
    private LinearLayout content;
    private TextView fontDeltaView;

    SetupPage(Activity activity, Host host, HarpyTheme theme,
              boolean compact, int fontDelta, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.compactDraft = compact;
        this.fontDeltaDraft = fontDelta;
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(32));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        rootView = scroll;
        buildContent();
        return rootView;
    }

    private void buildContent() {
        fontDeltaView = null;
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        content.addView(buildHeader(), topMarginParams(8));

        TextView indicator = new TextView(activity);
        indicator.setText((step + 1) + " / 3");
        indicator.setTextSize(13);
        indicator.setTypeface(Fonts.comfortaa(activity, false));
        indicator.setTextColor(theme.subtext);
        indicator.setGravity(Gravity.CENTER);
        content.addView(indicator, topMarginParams(4));

        if (step == STEP_WELCOME) {
            buildWelcomeStep();
        } else if (step == STEP_APPEARANCE) {
            buildAppearanceStep();
        } else {
            buildFinishStep();
        }
    }

    private View buildHeader() {
        HarpyPageHeader.Parts parts = HarpyPageHeader.build(
                activity, theme,
                HarpyI18n.t("settings.setup_guide", "setup guide"),
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onBackPressed();
                    }
                });
        parts.setEndActionWidthDp(72);

        TextView skip = new TextView(activity);
        skip.setText(HarpyI18n.t("setup.skip", "skip"));
        skip.setTextSize(15);
        skip.setTypeface(Fonts.comfortaa(activity, false));
        skip.setTextColor(theme.accent);
        skip.setPadding(dp(10), dp(8), dp(8), dp(8));
        skip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishSetup();
            }
        });
        parts.endActions.addView(skip, new LinearLayout.LayoutParams(-2, -2));
        return parts.root;
    }

    private void buildWelcomeStep() {
        content.addView(spacer(32));
        content.addView(buildLogoView(96), centeredParams(0));

        TextView title = new TextView(activity);
        title.setText("Harpy");
        title.setTextSize(32);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        content.addView(title, topMarginParams(20));

        TextView subtitle = new TextView(activity);
        subtitle.setText(HarpyI18n.t("setup.subtitle", "Harpy inside X"));
        subtitle.setTextSize(18);
        subtitle.setTypeface(Fonts.comfortaa(activity, false));
        subtitle.setTextColor(theme.accent);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle, topMarginParams(8));

        TextView body = new TextView(activity);
        body.setText(HarpyI18n.t("setup.welcome_body",
                "A calm, customizable timeline shell powered by X's own data. "
                        + "Everything stays on your device inside the X app."));
        body.setTextSize(15);
        body.setTypeface(Fonts.openSans(activity, false));
        body.setTextColor(theme.subtext);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(0f, 1.25f);
        body.setPadding(dp(12), 0, dp(12), 0);
        content.addView(body, topMarginParams(16));

        content.addView(spacer(32));
        content.addView(buildPrimaryButton(HarpyI18n.t("setup.get_started", "get started"),
                new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToStep(STEP_APPEARANCE);
            }
        }), centeredParams(0));
    }

    private void buildAppearanceStep() {
        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("setup.appearance", "appearance"));
        title.setTextSize(24);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        content.addView(title, topMarginParams(16));

        TextView sub = new TextView(activity);
        sub.setText(HarpyI18n.t("setup.appearance_sub",
                "choose a theme and density — you can change these anytime in settings"));
        sub.setTextSize(13);
        sub.setTypeface(Fonts.openSans(activity, false));
        sub.setTextColor(theme.subtext);
        content.addView(sub, topMarginParams(6));

        content.addView(spacer(16));
        java.util.List<HarpyTheme> picker = HarpyTheme.pickerThemes(activity);
        for (int i = 0; i < picker.size(); i++) {
            content.addView(buildThemeRow(picker.get(i)),
                    i == 0 ? topMarginParams(0) : topMarginParams(12));
        }

        content.addView(buildCompactRow(), topMarginParams(16));
        content.addView(buildFontSizeRow(), topMarginParams(12));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = buildSecondaryButton(HarpyI18n.t("setup.back", "back"),
                new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToStep(STEP_WELCOME);
            }
        });
        actions.addView(back);
        actions.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
        actions.addView(buildPrimaryButton(HarpyI18n.t("setup.next", "next"),
                new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToStep(STEP_FINISH);
            }
        }));
        content.addView(actions, topMarginParams(24));
    }

    private void buildFinishStep() {
        content.addView(spacer(40));
        content.addView(buildLogoView(72), centeredParams(0));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("setup.all_set", "all set"));
        title.setTextSize(28);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        content.addView(title, topMarginParams(20));

        TextView body = new TextView(activity);
        body.setText(HarpyI18n.t("setup.all_set_body",
                "Your Harpy shell is ready. Open settings anytime to fine-tune "
                        + "themes, fonts, filters, and tabs."));
        body.setTextSize(15);
        body.setTypeface(Fonts.openSans(activity, false));
        body.setTextColor(theme.subtext);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(0f, 1.25f);
        body.setPadding(dp(12), 0, dp(12), 0);
        content.addView(body, topMarginParams(12));

        content.addView(spacer(32));
        content.addView(buildPrimaryButton(
                HarpyI18n.t("setup.start_using", "start using harpy"),
                new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishSetup();
            }
        }), centeredParams(0));

        content.addView(buildSecondaryButton(HarpyI18n.t("setup.back", "back"),
                new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToStep(STEP_APPEARANCE);
            }
        }), centeredParams(12));
    }

    private View buildLogoView(int sizeDp) {
        Bitmap logo = loadLogoBitmap();
        if (logo != null) {
            ImageView image = new ImageView(activity);
            image.setImageBitmap(logo);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
            return image;
        }
        TextView fallback = new TextView(activity);
        fallback.setText("H");
        fallback.setTextSize(sizeDp * 0.42f);
        fallback.setTypeface(Fonts.comfortaaLight(activity));
        fallback.setTextColor(theme.onPrimary);
        fallback.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.accent);
        fallback.setBackground(bg);
        fallback.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return fallback;
    }

    private Bitmap loadLogoBitmap() {
        return HarpyLogo.bitmap(activity);
    }

    private View buildThemeRow(final HarpyTheme preset) {
        final int index = preset.index;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable rowBg = new GradientDrawable();
        rowBg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
        rowBg.setColors(preset.backgroundColors.length > 1
                ? preset.backgroundColors.clone()
                : new int[]{preset.backgroundColors[0], preset.backgroundColors[0]});
        rowBg.setCornerRadius(dp(12));
        row.setBackground(rowBg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onThemeSelected(index);
            }
        });

        TextView name = new TextView(activity);
        name.setText(preset.name);
        name.setTextSize(16);
        name.setTypeface(Fonts.comfortaa(activity, false));
        name.setTextColor(preset.text);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, -2, 1f);
        nameParams.leftMargin = dp(16);
        row.addView(name, nameParams);

        if (index == theme.index) {
            TextView check = new TextView(activity);
            check.setText("\u2713");
            check.setTextSize(18);
            check.setTypeface(Fonts.openSans(activity, true));
            check.setTextColor(preset.text);
            check.setGravity(Gravity.CENTER);
            check.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
            row.addView(check);
        }
        return row;
    }

    private View buildCompactRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);

        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("setup.compact_layout", "compact layout"));
        label.setTextSize(16);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.text);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

        final HarpySwitch toggle = new HarpySwitch(activity, theme);
        toggle.setChecked(compactDraft);
        toggle.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                compactDraft = isChecked;
                appearanceDirty = true;
                host.onSetupAppearanceApplied(compactDraft, fontDeltaDraft);
                appearanceDirty = false;
            }
        });
        row.addView(toggle);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggle.toggle();
            }
        });
        return row;
    }

    private View buildFontSizeRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);

        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("setup.font_size", "font size"));
        label.setTextSize(16);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.text);
        row.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView minus = stepperButton("\u2212");
        minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stepFontDelta(-1);
            }
        });
        row.addView(minus);

        fontDeltaView = new TextView(activity);
        fontDeltaView.setText(formatFontDelta(fontDeltaDraft));
        fontDeltaView.setTextSize(16);
        fontDeltaView.setTypeface(Fonts.comfortaa(activity, false));
        fontDeltaView.setTextColor(theme.text);
        fontDeltaView.setGravity(Gravity.CENTER);
        fontDeltaView.setTextSize(14);
        LinearLayout.LayoutParams deltaParams = new LinearLayout.LayoutParams(dp(72), -2);
        deltaParams.leftMargin = dp(4);
        deltaParams.rightMargin = dp(4);
        row.addView(fontDeltaView, deltaParams);

        TextView plus = stepperButton("+");
        plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stepFontDelta(1);
            }
        });
        row.addView(plus);
        return row;
    }

    private TextView stepperButton(String text) {
        TextView button = new TextView(activity);
        button.setText(text);
        button.setTextSize(20);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setTextColor(theme.accent);
        button.setGravity(Gravity.CENTER);
        button.setMinWidth(dp(36));
        button.setMinHeight(dp(36));
        button.setPadding(dp(8), dp(4), dp(8), dp(4));
        return button;
    }

    private void stepFontDelta(int direction) {
        int best = 0;
        int bestDist = Math.abs(fontDeltaDraft - FONT_DELTAS[0]);
        for (int i = 1; i < FONT_DELTAS.length; i++) {
            int dist = Math.abs(fontDeltaDraft - FONT_DELTAS[i]);
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        int next = Math.max(0, Math.min(FONT_DELTAS.length - 1, best + direction));
        fontDeltaDraft = FONT_DELTAS[next];
        appearanceDirty = true;
        if (fontDeltaView != null) {
            fontDeltaView.setText(formatFontDelta(fontDeltaDraft));
        }
        host.onSetupAppearanceApplied(compactDraft, fontDeltaDraft);
        appearanceDirty = false;
    }

    private String formatFontDelta(int delta) {
        int best = 0;
        int bestDist = Math.abs(delta - FONT_DELTAS[0]);
        for (int i = 1; i < FONT_DELTAS.length; i++) {
            int dist = Math.abs(delta - FONT_DELTAS[i]);
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        String[] tiers = {
                HarpyI18n.t("settings.font_smallest", "smallest"),
                HarpyI18n.t("settings.font_small", "small"),
                HarpyI18n.t("settings.font_normal", "normal"),
                HarpyI18n.t("settings.font_big", "big"),
                HarpyI18n.t("settings.font_biggest", "biggest")
        };
        return tiers[best];
    }

    private TextView buildPrimaryButton(String label, View.OnClickListener onClick) {
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTextSize(16);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setTextColor(theme.onPrimary);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(24), dp(12), dp(24), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.accent);
        bg.setCornerRadius(dp(24));
        button.setBackground(bg);
        button.setOnClickListener(onClick);
        return button;
    }

    private TextView buildSecondaryButton(String label, View.OnClickListener onClick) {
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTextSize(16);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setTextColor(theme.text);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(16), dp(12), dp(16), dp(12));
        button.setOnClickListener(onClick);
        return button;
    }

    private void goToStep(int next) {
        boolean isPush = next >= step;
        step = next;
        if (content == null) return;
        content.removeAllViews();
        buildContent();
        if (rootView != null) rootView.scrollTo(0, 0);
        if (!theme.performanceMode && rootView != null && rootView.getWidth() > 0) {
            content.animate().cancel();
            float dx = isPush ? rootView.getWidth() * 0.14f : -rootView.getWidth() * 0.08f;
            content.setTranslationX(dx);
            content.setAlpha(0f);
            content.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(isPush ? 220 : 180)
                    .setInterpolator(new android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f))
                    .start();
        }
    }

    private void finishSetup() {
        if (appearanceDirty) {
            host.onSetupAppearanceApplied(compactDraft, fontDeltaDraft);
        }
        host.onSetupFinished();
    }

    @Override
    public boolean onBackPressed() {
        if (step > STEP_WELCOME) {
            goToStep(step - 1);
            return true;
        }
        finishSetup();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (content == null) return;
        content.removeAllViews();
        buildContent();
    }

    private View spacer(int dpValue) {
        View view = new View(activity);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(dpValue)));
        return view;
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private LinearLayout.LayoutParams centeredParams(int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        if (topDp > 0) params.topMargin = dp(topDp);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
