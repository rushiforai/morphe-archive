package com.smartworldarafath.gboardpro.extension.settings;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.smartworldarafath.gboardpro.extension.updater.GboardBetaManager;
import com.smartworldarafath.gboardpro.extension.updater.GboardNotificationHelper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Additional hub containing Notification, Permissions, Reset, and Beta Program sub-sections.
 */
public final class GboardAdditionalFeature implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardAdditionalFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return "Additional";
    }

    @Override
    public String getEntrySummary() {
        return "Notification, Permissions, Reset & Beta Program";
    }

    @Override
    public boolean isAvailable(Context context) {
        return true;
    }

    @Override
    public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
        return Arrays.asList(
                new ChooseUiFeature(context),
                new NotificationSettingsFeature(context),
                new TestingModeFeature(context, "Permissions", "Review runtime & system permissions"),
                new TestingModeFeature(context, "Reset", "Reset Gboard Pro settings & caches"),
                new GboardBetaProgramFeature(context)
        );
    }

    @Override
    public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        final Context ctx = host != null && host.getContext() != null ? host.getContext() : context;
        final String currentUiSummary = GboardM3Helper.getActiveUiDisplayName(ctx) + " (Active)";

        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        rows.add(new GboardPatchesSettingsContract.NavigationRow(
                "Choose UI",
                currentUiSummary,
                true,
                () -> GboardPatchesSettingsContract.openFeature(host, new ChooseUiFeature(ctx))
        ));
        rows.add(new GboardPatchesSettingsContract.NavigationRow(
                "Notification",
                "App updates, beta APK & beta feature alert settings",
                true,
                () -> GboardPatchesSettingsContract.openFeature(host, new NotificationSettingsFeature(ctx))
        ));
        rows.add(new GboardPatchesSettingsContract.NavigationRow(
                "Permissions",
                "Review runtime & system permissions",
                true,
                () -> GboardPatchesSettingsContract.openFeature(
                        host, new TestingModeFeature(ctx, "Permissions",
                                "Review runtime & system permissions"))
        ));
        rows.add(new GboardPatchesSettingsContract.NavigationRow(
                "Reset",
                "Reset Gboard Pro settings & caches",
                true,
                () -> GboardPatchesSettingsContract.openFeature(
                        host, new TestingModeFeature(ctx, "Reset",
                                "Reset Gboard Pro settings & caches"))
        ));
        rows.add(new GboardPatchesSettingsContract.NavigationRow(
                "Beta Program",
                "Beta version testing & experimental features",
                true,
                () -> GboardPatchesSettingsContract.openFeature(host, new GboardBetaProgramFeature(ctx))
        ));

        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        sections.add(new GboardPatchesSettingsContract.Section("ADDITIONAL", rows));

        return new GboardPatchesSettingsContract.Screen(
                "Additional",
                null,
                "Additional",
                "Additional tools, preferences & testing modules",
                Collections.emptyList(),
                sections,
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT,
                null,
                false
        );
    }

    /**
     * Child placeholder screen shown for Additional items currently under testing mode.
     */
    public static final class TestingModeFeature implements GboardPatchesSettingsContract.Feature {

        private final Context context;
        private final String sectionTitle;
        private final String entrySummary;

        public TestingModeFeature(Context context, String sectionTitle, String entrySummary) {
            this.context = context;
            this.sectionTitle = sectionTitle;
            this.entrySummary = entrySummary;
        }

        @Override
        public String getEntryTitle() {
            return sectionTitle;
        }

        @Override
        public String getEntrySummary() {
            return entrySummary;
        }

        @Override
        public boolean isAvailable(Context context) {
            return true;
        }

        @Override
        public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                GboardPatchesSettingsContract.FeatureHost host) {
            List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
            rows.add(new GboardPatchesSettingsContract.DetailRow(
                    "Functions under testing mode",
                    sectionTitle + " controls are currently under testing and will be activated in a future Gboard Pro release.",
                    true
            ));

            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            sections.add(new GboardPatchesSettingsContract.Section("STATUS", rows));

            return new GboardPatchesSettingsContract.Screen(
                    sectionTitle,
                    null,
                    sectionTitle,
                    entrySummary,
                    Collections.emptyList(),
                    sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT,
                    null,
                    false
            );
        }
    }

    /**
     * Manages alert vs silent notification behavior for stable app updates,
     * beta testing APKs, and experimental beta features.
     */
    public static final class NotificationSettingsFeature implements GboardPatchesSettingsContract.Feature {

        private final Context context;

        public NotificationSettingsFeature(Context context) {
            this.context = context;
        }

        @Override
        public String getEntryTitle() {
            return "Notification";
        }

        @Override
        public String getEntrySummary() {
            return "App updates, beta APK & beta feature alert settings";
        }

        @Override
        public boolean isAvailable(Context context) {
            return true;
        }

        @Override
        public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
            final Context ctx = host != null && host.getContext() != null ? host.getContext() : context;
            boolean updateAlert = GboardNotificationHelper.isUpdateNotifyAlertEnabled(ctx);
            boolean betaApkAlert = GboardNotificationHelper.isBetaApkNotifyAlertEnabled(ctx);
            boolean betaFeatNotify = GboardNotificationHelper.isBetaFeaturesNotifyEnabled(ctx);

            List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    "App Update Notifications",
                    updateAlert
                            ? "ON: Standard alert notification when a new app update releases"
                            : "OFF: Silent notification arrives quietly without sound or popup",
                    true,
                    updateAlert,
                    value -> {
                        GboardNotificationHelper.setUpdateNotifyAlertEnabled(ctx, value);
                        if (value && ctx instanceof Activity act) {
                            GboardNotificationHelper.requestNotificationPermission(act);
                        }
                        GboardPatchesSettingsContract.refresh(host);
                    }
            ));
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    "Beta Testing APK Notifications",
                    betaApkAlert
                            ? "ON: Standard alert notification when a new beta testing APK releases"
                            : "OFF: Silent notification arrives quietly for new beta testing APKs",
                    true,
                    betaApkAlert,
                    value -> {
                        GboardNotificationHelper.setBetaApkNotifyAlertEnabled(ctx, value);
                        if (value && ctx instanceof Activity act) {
                            GboardNotificationHelper.requestNotificationPermission(act);
                        }
                        GboardPatchesSettingsContract.refresh(host);
                    }
            ));
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    "Beta Features Notifications",
                    betaFeatNotify
                            ? "ON: Notify when new features are added to New features (Beta)"
                            : "OFF: Do not notify about new experimental beta features",
                    true,
                    betaFeatNotify,
                    value -> {
                        GboardNotificationHelper.setBetaFeaturesNotifyEnabled(ctx, value);
                        if (value && ctx instanceof Activity act) {
                            GboardNotificationHelper.requestNotificationPermission(act);
                        }
                        GboardPatchesSettingsContract.refresh(host);
                    }
            ));

            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            sections.add(new GboardPatchesSettingsContract.Section("NOTIFICATION PREFERENCES", rows));

            return new GboardPatchesSettingsContract.Screen(
                    "Notification",
                    null,
                    "Notification",
                    "Configure alerts and silent delivery for updates and beta releases",
                    Collections.emptyList(),
                    sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT,
                    null,
                    false
            );
        }
    }

    /**
     * Allows switching seamlessly between the 3D water-drop Liquid Glass UI and the previous
     * clean Material 3 Classic UI across app settings and keyboard surfaces.
     */
    public static final class ChooseUiFeature implements GboardPatchesSettingsContract.Feature {

        private final Context context;

        public ChooseUiFeature(Context context) {
            this.context = context;
        }

        @Override
        public String getEntryTitle() {
            return "Choose UI";
        }

        @Override
        public String getEntrySummary() {
            return GboardM3Helper.getActiveUiDisplayName(context);
        }

        @Override
        public boolean isAvailable(Context context) {
            return true;
        }

        @Override
        public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
            return Arrays.asList(
                    new UiStylePreviewFeature(context, GboardM3Helper.UI_STYLE_NOTHING),
                    new UiStylePreviewFeature(context, GboardM3Helper.UI_STYLE_GLASSMORPHISM)
            );
        }

        @Override
        public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(
                final GboardPatchesSettingsContract.FeatureHost host) {
            final Context ctx = host != null && host.getContext() != null ? host.getContext() : context;
            final String activeMode = GboardM3Helper.getUiStyleMode(ctx);

            Runnable selectM3E = () -> applyUiMode(ctx, host, GboardM3Helper.UI_STYLE_CLASSIC);
            Runnable selectLiquidGlass = () -> applyUiMode(ctx, host, GboardM3Helper.UI_STYLE_LIQUID_GLASS);

            List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
            rows.add(new GboardPatchesSettingsContract.RadioRow(
                    "Material 3 Expressive (Default)",
                    "Clean Material 3 Expressive UI across app settings & keyboard",
                    true,
                    GboardM3Helper.UI_STYLE_CLASSIC.equals(activeMode),
                    selectM3E
            ));
            rows.add(new GboardPatchesSettingsContract.RadioRow(
                    "3D Liquid Glass UI",
                    "3D water-drop Liquid Glass cards, orbs, pills, switches & keyboard",
                    true,
                    GboardM3Helper.UI_STYLE_LIQUID_GLASS.equals(activeMode),
                    selectLiquidGlass
            ));
            rows.add(new GboardPatchesSettingsContract.NavigationRow(
                    "Nothing UI",
                    GboardM3Helper.UI_STYLE_NOTHING.equals(activeMode)
                            ? "Active • Nothing OS dot-matrix, OLED black & red accent"
                            : "Preview & apply Nothing OS dot-matrix UI & keyboard",
                    true,
                    () -> GboardPatchesSettingsContract.openFeature(
                            host, new UiStylePreviewFeature(ctx, GboardM3Helper.UI_STYLE_NOTHING))
            ));
            rows.add(new GboardPatchesSettingsContract.NavigationRow(
                    "Glassmorphism",
                    GboardM3Helper.UI_STYLE_GLASSMORPHISM.equals(activeMode)
                            ? "Active • Frosted translucent glass UI & keyboard"
                            : "Preview & apply Glassmorphism UI & keyboard",
                    true,
                    () -> GboardPatchesSettingsContract.openFeature(
                            host, new UiStylePreviewFeature(ctx, GboardM3Helper.UI_STYLE_GLASSMORPHISM))
            ));

            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            sections.add(new GboardPatchesSettingsContract.Section("CHOOSE UI STYLE", rows));

            return new GboardPatchesSettingsContract.Screen(
                    "Choose UI",
                    null,
                    "Choose UI",
                    "Select a visual UI theme across app settings and keyboard",
                    Collections.emptyList(),
                    sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT,
                    null,
                    false
            );
        }

        private void applyUiMode(
                Context ctx,
                GboardPatchesSettingsContract.FeatureHost host,
                String targetMode) {
            if (targetMode.equals(GboardM3Helper.getUiStyleMode(ctx))) {
                return;
            }
            GboardM3Helper.setUiStyleMode(ctx, targetMode);
            if (ctx instanceof GboardPatchesSettingsActivity act) {
                act.animateThemeChangeTransition();
            } else if (host != null) {
                host.submit(GboardPatchesSettingsContract.Host::refresh);
            }
        }
    }

    /**
     * Full-screen preview and apply section for Nothing UI and Glassmorphism.
     */
    public static final class UiStylePreviewFeature implements GboardPatchesSettingsContract.Feature {

        private final Context context;
        private final String targetMode;

        public UiStylePreviewFeature(Context context, String targetMode) {
            this.context = context;
            this.targetMode = targetMode;
        }

        public String getTargetMode() {
            return targetMode;
        }

        @Override
        public String getEntryTitle() {
            return GboardM3Helper.UI_STYLE_GLASSMORPHISM.equals(targetMode)
                    ? "Glassmorphism"
                    : "Nothing UI";
        }

        @Override
        public String getEntrySummary() {
            return GboardM3Helper.UI_STYLE_GLASSMORPHISM.equals(targetMode)
                    ? "Frosted translucent glass surfaces, cards & keyboard"
                    : "Nothing OS dot-matrix typography, OLED black & red accents";
        }

        @Override
        public boolean isAvailable(Context context) {
            return true;
        }

        @Override
        public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
        }

        @Override
        public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
            String title = getEntryTitle();
            return new GboardPatchesSettingsContract.Screen(
                    title,
                    null,
                    title,
                    getEntrySummary(),
                    Collections.emptyList(),
                    Collections.emptyList(),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT,
                    null,
                    false
            );
        }

        public View buildPreviewView(
                final GboardPatchesSettingsActivity activity,
                final GboardM3Helper.Palette palette) {
            final boolean isNothingSection = GboardM3Helper.UI_STYLE_NOTHING.equals(targetMode);
            final boolean isActive = targetMode.equals(GboardM3Helper.getUiStyleMode(activity));
            final boolean liquidGlass = GboardM3Helper.isLiquidGlassUiEnabled(activity);
            final boolean nothingActive = GboardM3Helper.isNothingUiEnabled(activity);
            final boolean glassActive = GboardM3Helper.isGlassmorphismUiEnabled(activity);

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // 1. Preview Carousel Card
            LinearLayout previewCard = new LinearLayout(activity);
            previewCard.setOrientation(LinearLayout.VERTICAL);
            previewCard.setPadding(
                    GboardM3Helper.dp(activity, 16),
                    GboardM3Helper.dp(activity, 16),
                    GboardM3Helper.dp(activity, 16),
                    GboardM3Helper.dp(activity, 18));
            if (nothingActive) {
                previewCard.setBackground(GboardM3Helper.createNothingCardDrawable(activity, 20));
            } else if (glassActive) {
                previewCard.setBackground(GboardM3Helper.createGlassmorphismCardDrawable(activity, palette, 22));
            } else if (liquidGlass) {
                previewCard.setBackground(GboardM3Helper.createLiquidGlassCardDrawable(activity, palette, 24, false));
            } else {
                previewCard.setBackground(GboardM3Helper.createCardDrawable(
                        palette.surface, palette.surfaceStroke, GboardM3Helper.dp(activity, 18)));
            }

            TextView previewLabel = new TextView(activity);
            previewLabel.setText("UI PREVIEW");
            previewLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            previewLabel.setLetterSpacing(0.08f);
            previewLabel.setTextColor(nothingActive ? 0xFFE2E2E8 : palette.accent);
            Typeface dotTf = nothingActive ? GboardM3Helper.getNothingDotTypeface(activity) : null;
            previewLabel.setTypeface(dotTf != null ? dotTf : Typeface.create("sans-serif-medium", Typeface.BOLD));
            previewCard.addView(previewLabel);

            HorizontalScrollView hScroll = new HorizontalScrollView(activity);
            hScroll.setHorizontalScrollBarEnabled(false);
            hScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
            LinearLayout.LayoutParams hsLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hsLp.topMargin = GboardM3Helper.dp(activity, 12);

            LinearLayout gallery = new LinearLayout(activity);
            gallery.setOrientation(LinearLayout.HORIZONTAL);
            gallery.setGravity(Gravity.CENTER_VERTICAL);

            String[][] items = isNothingSection
                    ? new String[][] {
                            {"ui_previews/nothing_1_home.webp", "Settings Home", "phone"},
                            {"ui_previews/nothing_2_prefs.webp", "Preferences", "phone"},
                            {"ui_previews/nothing_3_keyboard.webp", "Nothing Keyboard", "wide"},
                            {"ui_previews/nothing_4_menu.webp", "Features Menu", "wide"},
                            {"ui_previews/nothing_5_about.webp", "About", "phone"}
                    }
                    : new String[][] {
                            {"ui_previews/glass_1_prefs.webp", "Preferences", "phone"},
                            {"ui_previews/glass_2_additional.webp", "Additional", "phone"},
                            {"ui_previews/glass_3_keyboard_dark.webp", "Dark Keyboard", "wide"},
                            {"ui_previews/glass_4_keyboard_light.webp", "Light Keyboard", "wide"},
                            {"ui_previews/glass_5_about.webp", "About", "phone"}
                    };
            for (int i = 0; i < items.length; i++) {
                String assetPath = items[i][0];
                String caption = items[i][1];
                boolean isWide = "wide".equals(items[i][2]);
                int wDp = isWide ? 280 : 172;
                int hDp = isWide ? 240 : 372;

                LinearLayout shotCol = new LinearLayout(activity);
                shotCol.setOrientation(LinearLayout.VERTICAL);
                shotCol.setGravity(Gravity.CENTER_HORIZONTAL);
                LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) {
                    colLp.leftMargin = GboardM3Helper.dp(activity, 12);
                }

                ImageView img = new ImageView(activity);
                img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Bitmap bmp = loadAssetBitmap(activity, assetPath);
                if (bmp != null) {
                    img.setImageBitmap(bmp);
                }
                GradientDrawable frameBg = new GradientDrawable();
                frameBg.setColor(isNothingSection ? 0xFF0A0A0C : (glassActive ? 0x18FFFFFF : palette.surfaceAlt));
                frameBg.setCornerRadius(GboardM3Helper.dpF(activity, 18f));
                frameBg.setStroke(GboardM3Helper.dp(activity, 1),
                        nothingActive ? 0xFF38383E : (glassActive ? 0x58FFFFFF : palette.surfaceStroke));
                img.setBackground(frameBg);
                img.setPadding(GboardM3Helper.dp(activity, 1), GboardM3Helper.dp(activity, 1),
                        GboardM3Helper.dp(activity, 1), GboardM3Helper.dp(activity, 1));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    img.setOutlineProvider(new ViewOutlineProvider() {
                        @Override
                        public void getOutline(View view, Outline outline) {
                            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                                    GboardM3Helper.dpF(activity, 18f));
                        }
                    });
                    img.setClipToOutline(true);
                }
                shotCol.addView(img, new LinearLayout.LayoutParams(
                        GboardM3Helper.dp(activity, wDp), GboardM3Helper.dp(activity, hDp)));

                TextView capTv = new TextView(activity);
                capTv.setText(caption);
                capTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                capTv.setTextColor(palette.textSecondary);
                capTv.setGravity(Gravity.CENTER);
                if (dotTf != null) {
                    capTv.setTypeface(dotTf);
                }
                LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                capLp.topMargin = GboardM3Helper.dp(activity, 8);
                shotCol.addView(capTv, capLp);

                gallery.addView(shotCol, colLp);
            }
            hScroll.addView(gallery);
            previewCard.addView(hScroll, hsLp);

            LinearLayout.LayoutParams pcLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pcLp.bottomMargin = GboardM3Helper.dp(activity, 14);
            root.addView(previewCard, pcLp);

            // 2. Details Card
            LinearLayout infoCard = new LinearLayout(activity);
            infoCard.setOrientation(LinearLayout.VERTICAL);
            infoCard.setPadding(
                    GboardM3Helper.dp(activity, 18),
                    GboardM3Helper.dp(activity, 16),
                    GboardM3Helper.dp(activity, 18),
                    GboardM3Helper.dp(activity, 18));
            if (nothingActive) {
                infoCard.setBackground(GboardM3Helper.createNothingCardDrawable(activity, 20));
            } else if (glassActive) {
                infoCard.setBackground(GboardM3Helper.createGlassmorphismCardDrawable(activity, palette, 22));
            } else if (liquidGlass) {
                infoCard.setBackground(GboardM3Helper.createLiquidGlassCardDrawable(activity, palette, 24, false));
            } else {
                infoCard.setBackground(GboardM3Helper.createCardDrawable(
                        palette.surface, palette.surfaceStroke, GboardM3Helper.dp(activity, 18)));
            }

            TextView infoTitle = new TextView(activity);
            infoTitle.setText(isNothingSection ? "NOTHING OS DESIGN LANGUAGE" : "GLASSMORPHISM DESIGN");
            infoTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            infoTitle.setLetterSpacing(0.08f);
            infoTitle.setTextColor(nothingActive ? 0xFFE2E2E8 : palette.accent);
            infoTitle.setTypeface(dotTf != null ? dotTf : Typeface.create("sans-serif-medium", Typeface.BOLD));
            infoCard.addView(infoTitle);

            TextView infoBody = new TextView(activity);
            infoBody.setText(isNothingSection
                    ? "Applies signature dot-matrix headers, pure OLED black backgrounds, Nothing Red accents and switches, and a vertical-pill Nothing Keyboard with a red Enter key and voice dot. All features, typing tools, and settings remain unchanged."
                    : "Applies luminous frosted glass cards, floating capsule headers, Monet-adaptive accents, and a live cross-window blurred Glassmorphism Keyboard across Dark and Light themes while keeping every feature unchanged.");
            infoBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            infoBody.setLineSpacing(GboardM3Helper.dpF(activity, 2f), 1.25f);
            infoBody.setTextColor(palette.textSecondary);
            LinearLayout.LayoutParams ibLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ibLp.topMargin = GboardM3Helper.dp(activity, 10);
            infoCard.addView(infoBody, ibLp);

            LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            icLp.bottomMargin = GboardM3Helper.dp(activity, 20);
            root.addView(infoCard, icLp);

            // 3. Apply Button at Bottom
            TextView applyBtn = new TextView(activity);
            applyBtn.setGravity(Gravity.CENTER);
            applyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            applyBtn.setTypeface(dotTf != null ? dotTf : Typeface.create("sans-serif-medium", Typeface.BOLD));
            applyBtn.setPadding(
                    GboardM3Helper.dp(activity, 24),
                    GboardM3Helper.dp(activity, 14),
                    GboardM3Helper.dp(activity, 24),
                    GboardM3Helper.dp(activity, 14));

            if (isNothingSection) {
                if (isActive) {
                    applyBtn.setText("Nothing UI Active");
                    applyBtn.setTextColor(palette.textSecondary);
                    applyBtn.setBackground(GboardM3Helper.createNothingPillButtonDrawable(activity, false));
                    applyBtn.setEnabled(false);
                    applyBtn.setClickable(false);
                } else {
                    applyBtn.setText("Apply Nothing UI");
                    applyBtn.setTextColor(Color.WHITE);
                    applyBtn.setBackground(GboardM3Helper.createNothingPillButtonDrawable(activity, true));
                    applyBtn.setClickable(true);
                    applyBtn.setFocusable(true);
                    applyBtn.setOnClickListener(v -> {
                        GboardM3Helper.setUiStyleMode(activity, GboardM3Helper.UI_STYLE_NOTHING);
                        Toast.makeText(activity, "Nothing UI applied", Toast.LENGTH_SHORT).show();
                        activity.animateThemeChangeTransition();
                    });
                }
            } else {
                if (isActive) {
                    applyBtn.setText("Glassmorphism Active");
                    applyBtn.setTextColor(palette.textSecondary);
                    applyBtn.setBackground(GboardM3Helper.createGlassmorphismPillDrawable(activity, palette, 999));
                    applyBtn.setEnabled(false);
                    applyBtn.setClickable(false);
                } else {
                    applyBtn.setText("Apply Glassmorphism");
                    int btnInk = GboardM3Helper.colorLuminance(palette.accent) > 0.58f ? 0xFF121318 : Color.WHITE;
                    applyBtn.setTextColor(btnInk);
                    applyBtn.setBackground(GboardM3Helper.createGlassmorphismAccentPillDrawable(activity, palette));
                    applyBtn.setClickable(true);
                    applyBtn.setFocusable(true);
                    applyBtn.setOnClickListener(v -> {
                        GboardM3Helper.setUiStyleMode(activity, GboardM3Helper.UI_STYLE_GLASSMORPHISM);
                        Toast.makeText(activity, "Glassmorphism applied", Toast.LENGTH_SHORT).show();
                        activity.animateThemeChangeTransition();
                    });
                }
            }

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, GboardM3Helper.dp(activity, 52));
            btnLp.bottomMargin = GboardM3Helper.dp(activity, 10);
            root.addView(applyBtn, btnLp);

            return root;
        }

        private static Bitmap loadAssetBitmap(Context ctx, String assetPath) {
            try (InputStream is = ctx.getAssets().open(assetPath)) {
                return BitmapFactory.decodeStream(is);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
