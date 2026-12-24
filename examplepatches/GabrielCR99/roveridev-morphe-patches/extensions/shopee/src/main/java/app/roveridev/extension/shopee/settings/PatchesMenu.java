/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.Locale;

/**
 * Adds a "Roveridev patches" row to Shopee's account settings, which opens a page with a switch
 * for each patch that can be turned off. Changing a switch offers to restart Shopee.
 */
@SuppressWarnings("unused")
public final class PatchesMenu {

    private static final String TAG = "PatchesMenu";

    private static final String SETTINGS_ACTIVITY = "com.shopee.app.ui.myaccount.MyAccountActivity_";
    private static final String SETTINGS_SECTION = "llSettings";
    private static final String OPTION_ROW = "com.shopee.app.ui.home.me.v3.OptionRow";
    private static final String ROW_TAG = "roveridev_patches_row";
    private static final String TITLE = "Roveridev patches";

    private static final int ACCENT = 0xFFEE4D2D;

    private static final Section[] SECTIONS = {
            new Section("Browsing", "Navegação",
                    new Item(PatchSettings.SPONSORED_ITEMS,
                            "Remove sponsored items", "Remover itens patrocinados",
                            "Removes paid placements from search, Home and recommendations.",
                            "Tira os anúncios pagos da busca, da Home e das recomendações."),
                    new Item(PatchSettings.PROMOTIONAL_POPUPS,
                            "Remove promotional popups", "Remover pop-ups promocionais",
                            "Stops the campaign popup over Home and hides the promotional banner strip.",
                            "Impede o pop-up de campanha na Home e esconde a faixa de banners promocionais.")),
            new Section("Appearance", "Aparência",
                    new Item(PatchSettings.FLOATING_NAVIGATION_BAR,
                            "Floating navigation bar", "Barra de navegação flutuante",
                            "Shows the bottom tabs in a floating bar of frosted glass.",
                            "Mostra as abas de baixo numa barra flutuante de vidro fosco."),
                    new Item(PatchSettings.DARK_MODE,
                            "Dark mode", "Modo escuro",
                            "Darkens Shopee's screens when the phone is in dark mode.",
                            "Escurece as telas da Shopee quando o celular está no modo escuro.")),
            new Section("Privacy", "Privacidade",
                    new Item(PatchSettings.ANALYTICS,
                            "Disable analytics", "Desativar rastreamento",
                            "Blocks usage tracking by Shopee's trackers and AppsFlyer.",
                            "Bloqueia o rastreamento de uso pelos rastreadores da Shopee e pelo AppsFlyer."),
                    new Item(PatchSettings.COOKIES,
                            "Reject cookies", "Recusar cookies",
                            "Rejects the optional analytics and advertising cookies at every start.",
                            "Recusa os cookies opcionais de análise e publicidade a cada abertura.")),
    };

    private PatchesMenu() {
    }

    /** Called by the patch at the start of Application.attachBaseContext. */
    public static void install(Application application) {
        if (android.os.Process.isIsolated()) {
            return;
        }
        // Registered from the main thread's next message, once Shopee's Application is set up.
        new Handler(Looper.getMainLooper()).post(() ->
                application.registerActivityLifecycleCallbacks(new SettingsScreenWatcher()));
    }

    private static void addRow(Activity activity) {
        int sectionId = activity.getResources().getIdentifier(SETTINGS_SECTION, "id", activity.getPackageName());
        View found = sectionId == 0 ? null : activity.findViewById(sectionId);
        if (!(found instanceof ViewGroup)) {
            return;
        }
        ViewGroup section = (ViewGroup) found;
        if (section.findViewWithTag(ROW_TAG) != null) {
            return;
        }
        View row = createRow(activity);
        row.setTag(ROW_TAG);
        row.setOnClickListener(view -> show(activity));
        section.addView(row);
    }

    /** A row like Shopee's own settings rows, or a plain one if their class has changed. */
    private static View createRow(Activity activity) {
        try {
            Class<?> optionRow = Class.forName(OPTION_ROW, true, activity.getClassLoader());
            View row = (View) optionRow.getConstructor(Context.class, AttributeSet.class).newInstance(activity, null);
            optionRow.getMethod("setText", String.class).invoke(row, TITLE);
            optionRow.getMethod("setTrackEnabled", boolean.class).invoke(row, false);
            return row;
        } catch (Throwable ex) {
            Log.w(TAG, "Using a plain settings row", ex);
            Palette palette = new Palette(activity);
            TextView row = text(activity, TITLE, 15, palette.text, false);
            int padding = dp(activity, 16);
            row.setPadding(padding, padding, padding, padding);
            row.setBackground(ripple(palette, null));
            return row;
        }
    }

    private static void show(Activity activity) {
        Palette palette = new Palette(activity);
        Dialog dialog = new Dialog(activity, palette.night
                ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);

        LinearLayout page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(palette.background);
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsets.CONSUMED;
        });

        page.addView(toolbar(activity, palette, dialog));

        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int margin = dp(activity, 16);
        content.setPadding(margin, 0, margin, margin);
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        boolean portuguese = isPortuguese(activity);
        for (Section section : SECTIONS) {
            LinearLayout card = null;
            for (Item item : section.items) {
                if (!PatchSettings.isApplied(item.key)) {
                    continue;
                }
                if (card == null) {
                    TextView header = text(activity, portuguese ? section.titlePt : section.titleEn, 14, ACCENT, true);
                    header.setPadding(dp(activity, 4), dp(activity, 20), 0, dp(activity, 8));
                    content.addView(header);
                    card = new LinearLayout(activity);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setBackground(rounded(palette.card, dp(activity, 20)));
                    card.setClipToOutline(true);
                    content.addView(card);
                } else {
                    View divider = new View(activity);
                    divider.setBackgroundColor(palette.divider);
                    LinearLayout.LayoutParams params =
                            new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                    params.setMarginStart(dp(activity, 16));
                    card.addView(divider, params);
                }
                card.addView(switchRow(activity, palette, item, portuguese));
            }
        }

        TextView footer = text(activity, portuguese
                ? "As alterações valem depois que a Shopee reinicia."
                : "Changes take effect after Shopee restarts.", 13, palette.secondary, false);
        footer.setPadding(dp(activity, 4), dp(activity, 16), dp(activity, 4), 0);
        content.addView(footer);

        dialog.setContentView(page);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setDecorFitsSystemWindows(false);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
        }
        dialog.show();
    }

    private static View toolbar(Activity activity, Palette palette, Dialog dialog) {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        int padding = dp(activity, 4);
        bar.setPadding(padding, padding, padding, padding);

        ImageButton back = new ImageButton(activity);
        back.setImageDrawable(new BackArrow(palette.text, dp(activity, 2)));
        back.setBackground(ripple(palette, null));
        back.setContentDescription(isPortuguese(activity) ? "Voltar" : "Back");
        back.setOnClickListener(view -> dialog.dismiss());
        int size = dp(activity, 48);
        bar.addView(back, new LinearLayout.LayoutParams(size, size));

        TextView title = text(activity, TITLE, 22, palette.text, false);
        title.setPadding(dp(activity, 12), 0, 0, 0);
        bar.addView(title);
        return bar;
    }

    private static View switchRow(Activity activity, Palette palette, Item item, boolean portuguese) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padding = dp(activity, 16);
        row.setPadding(padding, padding, padding, padding);
        row.setBackground(ripple(palette, null));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(activity, portuguese ? item.titlePt : item.titleEn, 16, palette.text, false));
        TextView summary = text(activity, portuguese ? item.summaryPt : item.summaryEn, 13, palette.secondary, false);
        summary.setPadding(0, dp(activity, 2), 0, 0);
        texts.addView(summary);
        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        textParams.setMarginEnd(dp(activity, 16));
        row.addView(texts, textParams);

        Switch toggle = materialSwitch(activity, palette);
        toggle.setChecked(PatchSettings.isSaved(activity, item.key));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            PatchSettings.save(activity, item.key, checked);
            if (PatchSettings.needsRestart(activity, item.key)) {
                askToRestart(activity, palette, portuguese);
            }
        });
        row.addView(toggle);
        row.setOnClickListener(view -> toggle.toggle());
        return row;
    }

    /** A Material 3 style switch: a 52 by 32 dp pill with a 24 dp knob, in Shopee's orange when on. */
    private static Switch materialSwitch(Context context, Palette palette) {
        int[][] states = {{android.R.attr.state_checked}, {}};

        GradientDrawable knob = new GradientDrawable();
        knob.setShape(GradientDrawable.OVAL);
        knob.setSize(dp(context, 24), dp(context, 24));
        knob.setColor(new ColorStateList(states, new int[]{Color.WHITE, palette.thumbOff}));

        GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(dp(context, 16));
        track.setSize(dp(context, 52), dp(context, 32));
        track.setColor(new ColorStateList(states, new int[]{ACCENT, palette.trackOff}));

        Switch toggle = new Switch(context);
        toggle.setThumbDrawable(new InsetDrawable(knob, dp(context, 4)));
        toggle.setTrackDrawable(track);
        toggle.setSwitchMinWidth(dp(context, 52));
        return toggle;
    }

    private static void askToRestart(Activity activity, Palette palette, boolean portuguese) {
        AlertDialog dialog = new AlertDialog.Builder(activity, palette.night
                ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle(portuguese ? "Reinício necessário" : "Restart required")
                .setMessage(portuguese
                        ? "A Shopee precisa reiniciar para aplicar a alteração."
                        : "Shopee must restart to apply the change.")
                .setNegativeButton(portuguese ? "Depois" : "Later", null)
                .setPositiveButton(portuguese ? "Reiniciar" : "Restart", (button, which) -> restart(activity))
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(ACCENT);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ACCENT);
    }

    private static void restart(Activity activity) {
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null || launch.getComponent() == null) {
            return;
        }
        activity.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        Runtime.getRuntime().exit(0);
    }

    private static TextView text(Context context, String value, float sizeSp, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        }
        return view;
    }

    private static GradientDrawable rounded(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private static RippleDrawable ripple(Palette palette, Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(palette.ripple), content, new GradientDrawable() {{
            setColor(Color.WHITE);
        }});
    }

    private static boolean isPortuguese(Context context) {
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        return "pt".equals(locale.getLanguage());
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }

    private static final class Palette {
        final boolean night;
        final int background;
        final int card;
        final int text;
        final int secondary;
        final int divider;
        final int ripple;
        final int thumbOff;
        final int trackOff;

        Palette(Context context) {
            Resources resources = context.getResources();
            night = (resources.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            background = night ? 0xFF101010 : 0xFFF5F5F5;
            card = night ? 0xFF1E1E1E : Color.WHITE;
            text = night ? 0xFFF2F2F2 : 0xFF1F1F1F;
            secondary = night ? 0xFFA8A8A8 : 0xFF6B6B6B;
            divider = night ? 0xFF2E2E2E : 0xFFE6E6E6;
            ripple = night ? 0x33FFFFFF : 0x1F000000;
            thumbOff = night ? 0xFFBDBDBD : 0xFFFAFAFA;
            trackOff = night ? 0xFF4A4A4A : 0xFFC4C4C4;
        }
    }

    private static final class Section {
        final String titleEn;
        final String titlePt;
        final Item[] items;

        Section(String titleEn, String titlePt, Item... items) {
            this.titleEn = titleEn;
            this.titlePt = titlePt;
            this.items = items;
        }
    }

    private static final class Item {
        final String key;
        final String titleEn;
        final String titlePt;
        final String summaryEn;
        final String summaryPt;

        Item(String key, String titleEn, String titlePt, String summaryEn, String summaryPt) {
            this.key = key;
            this.titleEn = titleEn;
            this.titlePt = titlePt;
            this.summaryEn = summaryEn;
            this.summaryPt = summaryPt;
        }
    }

    /** A Material back arrow, drawn so the menu needs no resources of its own. */
    private static final class BackArrow extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        BackArrow(int color, float strokeWidth) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokeWidth);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            float width = getBounds().width();
            float height = getBounds().height();
            float size = Math.min(width, height) * 0.36f;
            float left = getBounds().left + (width - size) / 2;
            float right = left + size;
            float middle = getBounds().top + height / 2;
            path.reset();
            path.moveTo(right, middle);
            path.lineTo(left, middle);
            path.moveTo(left + size / 2, middle - size / 2);
            path.lineTo(left, middle);
            path.lineTo(left + size / 2, middle + size / 2);
            canvas.drawPath(path, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return -1;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Adds the row whenever the account settings screen comes to the front. */
    private static final class SettingsScreenWatcher implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            if (SETTINGS_ACTIVITY.equals(activity.getClass().getName())) {
                try {
                    addRow(activity);
                } catch (Throwable ex) {
                    Log.w(TAG, "Could not add the settings row", ex);
                }
            }
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
