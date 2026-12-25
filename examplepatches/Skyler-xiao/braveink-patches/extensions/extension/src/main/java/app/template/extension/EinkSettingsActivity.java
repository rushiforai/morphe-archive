package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Process;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Menue "E-Ink": zeigt die eingebauten Patches und schaltet sie, im Stil des Bigme-Browsers. */
public final class EinkSettingsActivity extends Activity {

    private static final int LIVE = 0, START = 1, FIXED = 2;

    /** Ja/Nein-Unterpunkt oder (mit names) eine Auswahl. */
    private static final class Part {
        final String key, title;
        final boolean preset;
        final String[] names;
        final int[] values;
        final int choice;

        Part(String key, String title, boolean preset) { this(key, title, preset, null, null, 0); }

        Part(String key, String title, boolean preset, String[] names, int[] values, int choice) {
            this.key = key;
            this.title = title;
            this.preset = preset;
            this.names = names;
            this.values = values;
            this.choice = choice;
        }

        Object fallback() { return names == null ? (Object) preset : (Object) choice; }
    }

    private static final class Entry {
        final String id, title, text;
        final int kind;
        final Part[] parts;

        Entry(String id, int kind, String title, String text, Part... parts) {
            this.id = id;
            this.kind = kind;
            this.title = title;
            this.text = text;
            this.parts = parts;
        }
    }

    private static String t(String en, String de) { return EinkConfig.tr(en, de); }

    /** Bei jedem Zeichnen neu, damit ein Sprachwechsel sofort wirkt. */
    private static Object[] list() {
        return new Object[] {
                t("Web pages", "Webseiten"),
                new Entry("contrast", LIVE, t("Contrast", "Kontrast"), t("Pages in strong black and white", "Seiten in kräftigem Schwarz-Weiß"),
                        new Part("contrast.strength", t("Strength", "Stärke"), false,
                                new String[] {t("Light", "Leicht"), "Normal", t("Strong", "Stark")}, new int[] {0, 1, 2}, 1),
                        new Part("contrast.dark", t("Show dark pages light", "Dunkle Seiten hell umkehren"), true),
                        new Part("contrast.links", t("Underline links in text", "Links im Text unterstreichen"), true)),
                new Entry("still", START, t("Still web pages", "Webseiten stillhalten"), t("Less motion and flicker", "Weniger Bewegung und Flackern"),
                        new Part("still.gif", t("Stop GIFs", "GIFs anhalten"), true),
                        new Part("still.css", t("Skip animations", "Animationen überspringen"), true),
                        new Part("still.video", t("Muted videos do not start by themselves", "Stumme Videos nicht von selbst starten"), true)),
                new Entry("scroll", START, t("Scrolling and rendering", "Scrollen und Darstellung"), t("A calmer picture while paging", "Ruhigeres Bild beim Blättern"),
                        new Part("scroll.smooth", t("No smooth scrolling", "Ohne weiches Scrollen"), true),
                        new Part("scroll.motion", t("Ask pages for reduced motion", "Seiten um weniger Bewegung bitten"), true),
                        new Part("scroll.pull", t("No pull-down effect", "Ohne Effekt beim Herunterziehen"), true),
                        new Part("scroll.text", t("Text without colour fringes", "Schrift ohne Farbsäume"), true)),
                t("Controls", "Bedienung"),
                new Entry("keys", LIVE, t("Page with the volume keys", "Mit Lautstärketasten blättern"), t("A short press moves one page", "Kurz drücken blättert eine Seite"),
                        new Part("keys.swap", t("Volume up pages forward instead of back", "Lauter blättert weiter statt zurück"), false),
                        new Part("keys.long", t("Hold volume up: contrast on/off", "Lauter lang halten: Kontrast an/aus"), true)),
                new Entry("search", LIVE, t("Brave Search as start page", "Brave Search als Startseite"), t("For new tabs and home, unless you set your own", "Für neue Tabs und Home, wenn keine eigene gesetzt ist")),
                new Entry("newtab", LIVE, t("New tabs open the start page", "Neue Tabs öffnen die Startseite"), t("Instead of the new tab screen", "Statt des Neuer-Tab-Bildschirms")),
                new Entry("rotation", LIVE, t("Bottom toolbar after rotating", "Untere Leiste nach dem Drehen"), t("Fixes a bug in Brave", "Korrigiert einen Fehler in Brave")),
                t("Appearance", "Aussehen"),
                new Entry("settings", LIVE, t("Bigme-style settings", "Einstellungen im Bigme-Stil"), t("Lines and check boxes", "Linien und Kästchen")),
                new Entry("popups", LIVE, t("Bigme-style menus and dialogs", "Menüs und Dialoge im Bigme-Stil"), t("Black frames instead of shadows", "Schwarze Rahmen statt Schatten")),
                new Entry("border", START, t("Frame around the address bar", "Rahmen um die Adressleiste"), null),
                new Entry("theme", LIVE, t("Ignore page colour", "Seitenfarbe ignorieren"), t("Address bar stays white; from the next page on", "Adressleiste bleibt weiß; gilt ab der nächsten Seite")),
                t("Switch off Brave services", "Brave-Dienste abschalten"),
                new Entry("rewards", START, t("Brave Rewards off", "Brave Rewards aus"), null),
                new Entry("wallet", START, t("Brave Wallet off", "Brave Wallet aus"), null),
                new Entry("news", START, t("Brave News off", "Brave News aus"), null),
                new Entry("vpn", START, t("Brave VPN off", "Brave VPN aus"), null),
                new Entry("talk", START, t("Brave Talk off", "Brave Talk aus"), null),
                new Entry("leo", START, t("Leo (AI) off", "Leo (KI) aus"), null),
                new Entry("playlist", START, t("Playlist off", "Playlist aus"), null),
                new Entry("p3a", START, t("Usage statistics off", "Nutzungsstatistik aus"), null),
                new Entry("statsPing", START, t("Usage ping off", "Nutzungs-Ping aus"), null),
                new Entry("webDiscovery", START, t("Web Discovery off", "Web Discovery aus"), null),
                t("Built in", "Fest eingebaut"),
                new Entry("anim", FIXED, t("No animations", "Keine Animationen"), null),
                new Entry("gray", FIXED, t("Greyscale app", "Graustufen in der App"), null),
                new Entry("buttons", FIXED, t("Address bar without icon background", "Adressleiste ohne Symbol-Hintergrund"), null),
                new Entry("lion", FIXED, t("Black Brave lion", "Schwarzer Brave-Löwe"), null),
                new Entry("name", FIXED, t("Name and icon", "Name und Icon"), null),
                new Entry("package", FIXED, t("Own package ID", "Eigene Paket-ID"), null),
        };
    }

    private int ink, paper;
    private LinearLayout rows, footer;
    private TextView close;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        ink = night ? 0xffffffff : 0xff000000;
        paper = night ? 0xff000000 : 0xffffffff;
        getWindow().setStatusBarColor(paper);
        getWindow().setNavigationBarColor(paper);

        LinearLayout page = column();
        page.setBackgroundColor(paper);
        page.setFitsSystemWindows(true);
        if (!night) page.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        FrameLayout head = new FrameLayout(this);
        head.setForeground(new EinkUi.Line(ink, dp(1)));
        TextView title = text("E-Ink", 19, true);
        head.addView(title, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        close = text("✕", 20, false);
        close.setGravity(Gravity.CENTER);
        close.setOnClickListener(v -> finish());
        head.addView(close, new FrameLayout.LayoutParams(dp(56), -1, Gravity.END));
        page.addView(head, new LinearLayout.LayoutParams(-1, dp(55)));

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalFadingEdgeEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        rows = column();
        scroll.addView(rows);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        footer = column();
        page.addView(footer);
        setContentView(page);
        fill();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    private void fill() {
        rows.removeAllViews();
        String heading = null;
        boolean restart = false, fixed = false;
        close.setContentDescription(t("Close", "Schließen"));
        choice(new Entry("language", LIVE, "", null), new Part("language", t("Language", "Sprache"), false,
                new String[] {"English", "Deutsch"}, new int[] {0, 1}, 0), 0);
        for (Object o : list()) {
            if (o instanceof String) {
                heading = (String) o;
                continue;
            }
            Entry e = (Entry) o;
            if (!EinkConfig.installed(e.id)) continue;
            if (heading != null) {
                TextView h = text(heading, 15, true);
                h.setPadding(dp(16), dp(18), dp(16), dp(4));
                rows.addView(h);
                heading = null;
            }
            if (e.kind == FIXED) {
                row(e.title, null, 0);
                fixed = true;
                continue;
            }
            boolean on = isOn(e);
            row(e.title, e.text, 0, on, () -> change(e, e.id, !on));
            if (e.kind == START) restart |= EinkConfig.changedSinceStart(e.id, true);
            for (Part p : e.parts) {
                if (e.kind == START) restart |= EinkConfig.changedSinceStart(p.key, p.fallback());
                if (!on || p.key.equals("keys.long") && !EinkConfig.installed("contrast")) continue;
                if (p.names != null) choice(e, p, 24);
                else {
                    boolean yes = EinkConfig.on(p.key, p.preset);
                    row(p.title, null, 24, yes, () -> change(e, p.key, !yes));
                }
            }
        }
        if (fixed) note(t("These can only be selected or deselected when patching.",
                "Diese Punkte lassen sich nur beim Patchen an- oder abwählen."));
        else if (rows.getChildCount() == 1) note(t("No E-Ink patches built in.", "Keine E-Ink-Patches eingebaut."));

        footer.removeAllViews();
        if (restart) {
            View line = new View(this);
            line.setBackgroundColor(ink);
            footer.addView(line, new LinearLayout.LayoutParams(-1, dp(1)));
            TextView button = text(t("Restart Brave to apply everything", "Brave neu starten, damit alles wirkt"), 17, true);
            button.setGravity(Gravity.CENTER);
            GradientDrawable frame = new GradientDrawable();
            frame.setColor(paper);
            frame.setStroke(Math.max(2, dp(1.5f)), ink);
            frame.setCornerRadius(dp(24));
            button.setBackground(frame);
            button.setOnClickListener(v -> restart());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(48));
            lp.setMargins(dp(16), dp(10), dp(16), dp(10));
            footer.addView(button, lp);
        }
    }

    private static boolean isOn(Entry e) { return e.id.equals("contrast") ? EinkFlags.contrastOn() : EinkConfig.on(e.id); }

    private void change(Entry e, String key, Object value) {
        EinkConfig.set(key, value);
        if (e.id.equals("contrast")) EinkFlags.refreshPage();
        fill();
    }

    /** Braves eigener Neustart (wie bei brave://flags): ein Hilfsprozess beendet und startet die App. */
    private void restart() {
        String name = "org.chromium.chrome.browser.BrowserRestartActivity";
        startActivity(new Intent().setClassName(getPackageName(), name)
                .putExtra(name + ".main_pid", Process.myPid())
                .putExtra(name + ".restart", true));
    }

    // --- Bausteine ---

    private LinearLayout row(String title, String text, int indent) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(50));
        row.setPadding(dp(16 + indent), dp(8), dp(16), dp(9));
        row.setBackground(new EinkUi.Line(ink, dp(1)));
        LinearLayout words = column();
        words.addView(text(title, indent == 0 ? 18 : 16, false));
        if (text != null) words.addView(text(text, 15, false));
        row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        rows.addView(row);
        return row;
    }

    private void row(String title, String text, int indent, boolean on, Runnable tap) {
        LinearLayout row = row(title, text, indent);
        row.addView(new Check(this, on), new LinearLayout.LayoutParams(dp(40), dp(28)));
        row.setContentDescription(title + (on ? t(", on", ", an") : t(", off", ", aus")));
        row.setOnClickListener(v -> tap.run());
    }

    private void choice(Entry e, Part p, int indent) {
        LinearLayout row = row(p.title, null, indent);
        int now = EinkConfig.number(p.key, p.choice);
        for (int i = 0; i < p.names.length; i++) {
            int value = p.values[i];
            boolean on = value == now;
            TextView t = text(p.names[i], 15, on);
            t.setTextColor(on ? paper : ink);
            t.setGravity(Gravity.CENTER);
            t.setMinWidth(dp(44));
            t.setPadding(dp(8), 0, dp(8), 0);
            GradientDrawable box = new GradientDrawable();
            box.setColor(on ? ink : paper);
            box.setStroke(Math.max(2, dp(1)), ink);
            t.setBackground(box);
            t.setSelected(on);
            t.setOnClickListener(v -> change(e, p.key, value));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(36));
            if (i > 0) lp.leftMargin = -Math.max(2, dp(1));
            row.addView(t, lp);
        }
    }

    private void note(String words) {
        TextView t = text(words, 15, false);
        t.setPadding(dp(16), dp(10), dp(16), dp(20));
        rows.addView(t);
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView text(String words, int sp, boolean bold) {
        TextView t = new TextView(this);
        t.setText(words);
        t.setTextSize(sp);
        t.setTextColor(ink);
        t.setTypeface(Typeface.create("sans-serif-medium", bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private static final class Check extends View {
        private final EinkUi.Box box;
        private final boolean on;

        Check(Context c, boolean on) {
            super(c);
            this.on = on;
            box = new EinkUi.Box(this);
        }

        @Override
        protected void onDraw(Canvas c) {
            box.show(on, getWidth(), getHeight());
            box.draw(c);
        }
    }
}
