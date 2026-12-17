package dev.syrup.tekelsilen.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import app.reseam.runtime.Export;

/** The settings page. It is made to look like the settings of the app itself. */
@Export
public final class SettingsActivity extends Activity {
    private static final int RED = 0xFFE60000;
    private static final int TEAL = 0xFF00697C;
    private static final int BLACK = 0xFF262626;
    private static final int GRAY = 0xFF6B6B6B;

    /** Key, then title and description in Turkish and English. An entry with only a title starts a section. */
    private static final String[][] SWITCHES = {
            {"Ana sayfa", "Home screen"},
            {"usage_on_home", "Kalan kullanımlar", "Remaining usage",
                    "Tarife kartını ve ek paketlerini ana sayfada gösterir.",
                    "Shows the tariff card and your add-on packages on the home screen."},
            {"wheel_on_home", "Hediye Çarkı", "Hediye Çarkı",
                    "Faturanın yanında Hediye Çarkı kartını gösterir.",
                    "Shows a card for the gift wheel next to the bill."},
            {"hide_home_promotions", "Kampanyaları gizle", "Hide promotions",
                    "Teklifleri, hikayeleri, ürünleri ve kampanyaları gizler.",
                    "Hides offers, stories, products and campaigns."},
            {"hide_categories", "Kategorileri gizle", "Hide categories",
                    "Pay, Happy, Premium gibi kutucukları gizler.",
                    "Hides the tiles for Pay, Happy, Premium and others."},

            {"Reklamlar", "Ads"},
            {"disable_popups", "Açılır pencereleri engelle", "Block popups",
                    "Kampanya pencerelerini ve puan verme isteğini engeller.",
                    "Blocks campaign popups and the request to rate the app."},
            {"hide_account_promotions", "Hesabım reklamlarını gizle", "Hide account promotions",
                    "Yanımda Premium ve Puanlar Yanımda kutucuklarını gizler.",
                    "Hides the Yanımda Premium and Puanlar Yanımda tiles."},
            {"hide_tariff_banners", "Tarife reklamlarını gizle", "Hide tariff banners",
                    "Tarifem ve Taahhüt sayfalarındaki reklamları gizler.",
                    "Hides the banners on the tariff and contract pages."},
            {"hide_usage_banner", "Kullanım reklamını gizle", "Hide usage banner",
                    "Kalan Kullanımlarım sayfasındaki reklamı gizler.",
                    "Hides the banner on the remaining usage page."},

            {"Menüler", "Menus"},
            {"hide_advantages", "Avantajlar sekmesini gizle", "Hide Avantajlar tab",
                    "Alt menüdeki Avantajlar sekmesini gizler.",
                    "Hides the Avantajlar tab in the bottom bar."},
            {"hide_digital_services", "Dijital servisleri gizle", "Hide Dijital servisler",
                    "Tarife menüsündeki Dijital servisler girişini gizler.",
                    "Hides the Dijital servisler entry in the tariff menu."},
            {"clean_shortcuts", "Kısayolları sadeleştir", "Clean up shortcuts",
                    "Uygulama simgesine basılı tutunca çıkan Eğlence ve Bana ne var? kısayollarını kaldırır.",
                    "Removes Eğlence and Bana ne var? from the menu of the app icon."},

            {"Diğer", "Other"},
            {"hide_tobi", "TOBi'yi gizle", "Hide TOBi",
                    "TOBi düğmesini, simgesini ve konuşma balonunu gizler.",
                    "Hides the button, the icon and the speech bubble of TOBi."},
            {"tariff_notifications", "Sadece tarife bildirimleri", "Only tariff notifications",
                    "Tarife ve paketler dışındaki bildirimleri gizler.",
                    "Hides all notifications that are not about your tariff and packages."},
            {"used_amounts", "Kullanılan miktarlar", "Used amounts",
                    "Ne kadar internet, dakika ve SMS kullandığını gösterir.",
                    "Shows how much data, minutes and SMS you have used."},
            {"skip_happy_animation", "Happy animasyonunu atla", "Skip the Happy animation",
                    "Vodafone Happy ve Hediye Çarkı açılış animasyonunu atlar.",
                    "Skips the animation when opening Vodafone Happy or Hediye Çarkı."},
    };

    /** Tells the page which language the app is in. */
    static final String TURKISH = "turkish";

    private View restartBar;
    private boolean isTurkish;

    private String text(String turkish, String english) {
        return isTurkish ? turkish : english;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        isTurkish = getIntent().getBooleanExtra(TURKISH, true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !DarkMode.isAllowed()) {
            getWindow().getDecorView().setForceDarkAllowed(false);
        }

        LinearLayout page = column();
        page.setBackgroundColor(0xFFF2F2F2);
        View header = header();
        page.addView(header);
        LinearLayout content = column();
        content.setPadding(dp(14), dp(8), dp(14), dp(24));
        if (Settings.isOffered(Settings.DARK_MODE) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) addDarkMode(content);
        addSwitches(content);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        restartBar = restartBar();
        page.addView(restartBar);
        setContentView(page);

        page.setOnApplyWindowInsetsListener((view, insets) -> {
            int top;
            int bottom;
            int left;
            int right;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                top = bars.top;
                bottom = bars.bottom;
                left = bars.left;
                right = bars.right;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            header.setPadding(0, top, 0, 0);
            page.setPadding(left, 0, right, bottom);
            return insets;
        });
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(0xFFF2F2F2);
        boolean dark = DarkMode.isDark(this);
        if (dark) getWindow().setNavigationBarColor(0xFF1B1B1B);
        page.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | (dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR));
        updateRestartBar();
    }

    private View header() {
        LinearLayout bar = new LinearLayout(this);
        bar.setBackgroundColor(Color.WHITE);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        ImageView back = new ImageView(this);
        back.setImageResource(id("ic_arrow_left", "drawable"));
        // Android darkens colours by itself, but not pictures.
        if (DarkMode.isDark(this)) back.setColorFilter(Color.WHITE);
        back.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        back.setPadding(dp(14), dp(14), dp(14), dp(14));
        back.setContentDescription(text("Geri", "Back"));
        back.setOnClickListener(view -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(56), dp(56)));
        TextView title = label("Tekel Silen", 18, BLACK);
        title.setGravity(Gravity.CENTER);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        bar.addView(new View(this), new LinearLayout.LayoutParams(dp(56), dp(56)));
        return bar;
    }

    private void addDarkMode(LinearLayout content) {
        content.addView(section(text("Görünüm", "Appearance")));
        LinearLayout card = card();
        String[] names = {
                text("Telefonla aynı", "Same as the phone"),
                text("Her zaman açık renk", "Always light"),
                text("Her zaman koyu renk", "Always dark"),
        };
        // Older versions can not give a single app its own theme.
        int count = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? 3 : 2;
        RadioButton[] buttons = new RadioButton[count];
        for (int i = 0; i < count; i++) {
            int mode = i;
            buttons[i] = new RadioButton(this);
            buttons[i].setButtonTintList(colors(TEAL, GRAY));
            buttons[i].setChecked(i == Settings.selectedDarkMode(this));
            card.addView(row(names[i], null, buttons[i], i == 0, () -> {
                for (int k = 0; k < buttons.length; k++) buttons[k].setChecked(k == mode);
                Settings.selectDarkMode(this, mode);
                DarkMode.apply(this, mode);
                updateRestartBar();
            }));
        }
        content.addView(card, matchWidth());
    }

    private void addSwitches(LinearLayout content) {
        String[] section = null;
        LinearLayout card = null;
        for (String[] entry : SWITCHES) {
            if (entry.length == 2) {
                section = entry;
                card = null;
                continue;
            }
            String key = entry[0];
            if (!Settings.isOffered(key)) continue;
            boolean first = card == null;
            if (first) {
                content.addView(section(text(section[0], section[1])));
                card = card();
                content.addView(card, matchWidth());
            }
            Switch toggle = new Switch(this);
            styleSwitch(toggle);
            toggle.setChecked(Settings.isSelected(this, key));
            card.addView(row(text(entry[1], entry[2]), text(entry[3], entry[4]), toggle, first, () -> {
                toggle.setChecked(!toggle.isChecked());
                Settings.select(this, key, toggle.isChecked());
                updateRestartBar();
            }));
        }
    }

    private void styleSwitch(Switch toggle) {
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(Color.WHITE);
        thumb.setSize(dp(26), dp(26));
        // Half of the border lies over the white, so this leaves a margin of 3 dp.
        thumb.setStroke(dp(6), Color.TRANSPARENT);
        toggle.setThumbDrawable(thumb);
        GradientDrawable track = new GradientDrawable();
        track.setColor(colors(TEAL, 0xFF999999));
        track.setCornerRadius(dp(13));
        track.setSize(dp(46), dp(26));
        toggle.setTrackDrawable(track);
        toggle.setSwitchMinWidth(dp(46));
        toggle.setShowText(false);
    }

    private View row(String title, String description, CompoundButton button, boolean first, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(12), dp(12));
        LinearLayout texts = column();
        texts.addView(label(title, 16, BLACK));
        if (description != null) texts.addView(label(description, 14, GRAY));
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        // The whole row can be tapped, and is read out as one.
        button.setClickable(false);
        button.setFocusable(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(12);
        row.addView(button, params);
        row.setBackground(new RippleDrawable(
                ColorStateList.valueOf(0x1F000000), null, new ColorDrawable(Color.WHITE)));
        row.setOnClickListener(view -> onClick.run());
        if (first) return row;

        LinearLayout withDivider = column();
        View divider = new View(this);
        divider.setBackgroundColor(0xFFEBEBEB);
        LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        line.setMargins(dp(16), 0, dp(16), 0);
        withDivider.addView(divider, line);
        withDivider.addView(row);
        return withDivider;
    }

    private View restartBar() {
        LinearLayout bar = column();
        bar.setBackgroundColor(Color.WHITE);
        bar.setElevation(dp(8));
        bar.setPadding(dp(16), dp(12), dp(16), dp(12));
        TextView note = label(text("Değişiklikler uygulama yeniden başlayınca geçerli olur.",
                "Changes apply after restarting the app."), 14, GRAY);
        note.setGravity(Gravity.CENTER);
        bar.addView(note, matchWidth());
        TextView button = label(text("Yeniden başlat", "Restart"), 16, Color.WHITE);
        button.setGravity(Gravity.CENTER);
        GradientDrawable red = new GradientDrawable();
        red.setColor(RED);
        red.setCornerRadius(dp(6));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), red, null));
        button.setOnClickListener(view -> restart());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        params.topMargin = dp(10);
        bar.addView(button, params);
        return bar;
    }

    /** Only shown while a switch differs from what the running app uses. */
    private void updateRestartBar() {
        boolean changed = false;
        for (String[] entry : SWITCHES) {
            if (entry.length > 2 && Settings.isOffered(entry[0])
                    && Settings.isSelected(this, entry[0]) != Settings.isOn(entry[0])) changed = true;
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                && Settings.selectedDarkMode(this) != Settings.darkMode()) changed = true;
        restartBar.setVisibility(changed ? View.VISIBLE : View.GONE);
    }

    private void restart() {
        Intent start = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (start == null) return;
        startActivity(Intent.makeRestartActivityTask(start.getComponent()));
        System.exit(0);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout card() {
        LinearLayout card = column();
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(6));
        card.setBackground(background);
        card.setClipToOutline(true);
        card.setElevation(dp(1));
        return card;
    }

    private TextView section(String title) {
        TextView view = label(title, 14, GRAY);
        view.setPadding(dp(2), dp(14), 0, dp(6));
        return view;
    }

    private TextView label(String text, int size, int color) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        Typeface font = getResources().getFont(id("vodafone_rg", "font"));
        view.setTypeface(font);
        return view;
    }

    private static ColorStateList colors(int checked, int unchecked) {
        return new ColorStateList(
                new int[][] {{android.R.attr.state_checked}, {}}, new int[] {checked, unchecked});
    }

    private static LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int id(String name, String type) {
        Context context = getApplicationContext();
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }
}
