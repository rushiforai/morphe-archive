package org.ungoogled.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/**
 * "Customization" screen, reached from the account sheet. Laid out like Maps'
 * own Settings screen (account sheet -> Settings): a 22 sp left-aligned title
 * with Maps' own close icon (gs_close_vd_theme_24) on the right, then plain
 * rows -- 16 sp title, 14 sp summary, 60 dp tall, no icons, no cards -- with
 * sizes measured pixel-for-pixel against that screen. Each toggle is shown
 * only when the patch it controls was included when Maps was patched.
 */
public final class CustomizationActivity extends Activity {
    // Maps' own Material 3 palette: light = white / grey900 / grey700 / Google Blue;
    // dark = neutral6 (#131314) / neutral90 / Maps Blue; Black theme = pure black surface.
    private static final int BG = 0xFFFFFFFF, TEXT = 0xFF1F1F1F, SUMMARY = 0xFF5F6368, ACCENT = 0xFF0B57D0, DIVIDER = 0x14000000;
    private static final int BG_D = 0xFF131314, TEXT_D = 0xFFE3E3E3, SUMMARY_D = 0xFFC4C7C5, ACCENT_D = 0xFFA8C7FA, DIVIDER_D = 0x1FFFFFFF;
    /**
     * Which page of this same screen: the main list; one of its sections (UI, Hide Telemetry,
     * Misc Features); or a page with its own account sheet row (Power Saving Options, Waze & external data source).
     */
    static final String EXTRA_PAGE = "org.ungoogled.ui.page";
    static final String PAGE_POWER = "power", PAGE_WAZE = "waze", PAGE_UI = "ui", PAGE_HIDE = "hide", PAGE_MISC = "misc", PAGE_SPOOF = "spoof";

    private static String title(String page) {
        if (PAGE_POWER.equals(page)) return I18n.tr("Power Saving Options", "Energiesparoptionen");
        if (PAGE_WAZE.equals(page)) return I18n.tr("Speed Traps & External Alerts", "Blitzer & externe Warnungen");
        if (PAGE_UI.equals(page)) return I18n.tr("Appearance & Display", "Darstellung & Anzeige");
        if (PAGE_HIDE.equals(page)) return I18n.tr("Hide Clutter & Telemetry", "Elemente & Telemetrie ausblenden");
        if (PAGE_MISC.equals(page)) return I18n.tr("Navigation & System", "Navigation & System");
        if (PAGE_SPOOF.equals(page)) return I18n.tr("GPS Mock Spoof", "GPS-Simulation");
        return I18n.tr("Customization", "Anpassung");
    }
    private boolean dark, black;
    private TextView proxySub;
    private TextView playingMediaSub;

    private String proxySummary() {
        String effective = Shapes.proxy(this);
        return effective.isEmpty() ? I18n.off() : effective;
    }

    @Override protected void onResume() {
        super.onResume();
        if (proxySub != null) proxySub.setText(proxySummary());
        if (playingMediaSub != null) playingMediaSub.setText(playingMediaSummary(Screens.declared(this, MediaListener.class)));
    }

    private int bg() { return black ? 0xFF000000 : dark ? BG_D : BG; }
    private int text() { return dark ? TEXT_D : TEXT; }
    private int summary() { return dark ? SUMMARY_D : SUMMARY; }
    private int accent() { return dark ? ACCENT_D : ACCENT; }
    private int dividerColor() { return dark ? DIVIDER_D : DIVIDER; }

    /** Same override configuration every Maps Activity gets from the patched base class. */
    @Override protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(Shapes.wrap(base));
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        Screens.prepare(this);
        super.onCreate(savedInstanceState);
        // Follow Maps' theme, not the system's: Maps decides dark/light from its own
        // settings_preference/dark_mode (ON | OFF | FOLLOW_SYSTEM), see Shapes.enforceDark.
        black = Shapes.BLACK;
        String darkMode = getSharedPreferences("settings_preference", MODE_PRIVATE).getString("dark_mode", "FOLLOW_SYSTEM");
        boolean systemNight = (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        dark = black || "ON".equals(darkMode) || (!"OFF".equals(darkMode) && systemNight);
        String page = getIntent().getStringExtra(EXTRA_PAGE);
        String pageTitle = title(page);
        setTitle(pageTitle);
        if (getActionBar() != null) getActionBar().hide();
        getWindow().getDecorView().setBackgroundColor(bg());
        getWindow().setStatusBarColor(bg());
        getWindow().setNavigationBarColor(bg());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg());
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int[] sb = Shapes.barInsets(insets, false);
            v.setPadding(sb[0], sb[1], sb[2], sb[3]);
            return insets;
        });

        // Header matching Maps' Material 3 Settings bar: 22sp title + 40dp ripple close target + hairline divider
        android.widget.FrameLayout header = new android.widget.FrameLayout(this);
        header.setPadding(dp(20), dp(14), dp(12), dp(14));
        TextView title = new TextView(this);
        title.setText(pageTitle);
        title.setTextColor(text());
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        header.addView(title, new android.widget.FrameLayout.LayoutParams(-2, -2, Gravity.START | Gravity.CENTER_VERTICAL));
        ImageView close = new ImageView(this);
        int closeRes = getResources().getIdentifier("gs_close_vd_theme_24", "drawable", getPackageName());
        close.setImageResource(closeRes != 0 ? closeRes : android.R.drawable.ic_menu_close_clear_cancel);
        close.setColorFilter(text());
        close.setPadding(dp(8), dp(8), dp(8), dp(8));
        close.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        applyRipple(close, true);
        close.setContentDescription(I18n.close());
        close.setOnClickListener(v -> finish());
        header.addView(close, new android.widget.FrameLayout.LayoutParams(dp(40), dp(40), Gravity.END | Gravity.CENTER_VERTICAL));
        root.addView(header);

        View headerLine = new View(this);
        headerLine.setBackgroundColor(dividerColor());
        root.addView(headerLine, new LinearLayout.LayoutParams(-1, Math.max(1, dp(1))));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, dp(4), 0, dp(32));

        if (PAGE_POWER.equals(page)) buildPowerPage(body);
        else if (PAGE_WAZE.equals(page)) buildWazePage(body);
        else if (PAGE_UI.equals(page)) buildUiPage(body);
        else if (PAGE_HIDE.equals(page)) buildHidePage(body);
        else if (PAGE_MISC.equals(page)) buildMiscPage(body);
        else if (PAGE_SPOOF.equals(page)) buildSpoofPage(body);
        else buildMainPage(body);

        ScrollView sv = new ScrollView(this);
        sv.addView(body);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
    }

    /** The main list: one row a section, each opening its own page, shown when any of its patches is present. */
    private void buildMainPage(LinearLayout body) {
        section(body, PAGE_UI, names(
                Shapes.rectShapesPatched(), I18n.tr("Rectangle Shapes", "Rechteckige Formen"),
                Shapes.blackThemePatched(), I18n.tr("Black theme", "Schwarzes Design"),
                Shapes.lightMapPatched(), I18n.tr("Light map", "Helle Karte"),
                Shapes.highRefreshPatched(), I18n.tr("120 refresh rate", "120 Hz Bildwiederholrate")));
        section(body, PAGE_HIDE, names(
                Shapes.hideAdsPatched(), I18n.tr("Sponsored content", "Gesponserte Inhalte"),
                Shapes.hideExplorePatched(), I18n.tr("Explore sheet", "Entdecken-Ansicht"),
                Shapes.hideTabsPatched(), I18n.tr("Bottom tabs", "Untere Tabs"),
                Shapes.hideDirectoryPatched(), I18n.tr("Suggestions", "Vorschl\u00E4ge"),
                Shapes.hideAiPatched(), I18n.tr("AI", "KI")));
        section(body, PAGE_MISC, names(
                Shapes.navZoomPatched(), I18n.tr("Zoom controls in navigation", "Zoom-Tasten in der Navigation"),
                Shapes.betterOfflinePatched(), I18n.tr("Better offline maps", "Bessere Offline-Karten"),
                Shapes.locationSourcePatched(), I18n.tr("Location source", "Standortquelle"),
                Shapes.mapRegionPatched(), I18n.tr("Map region", "Kartenregion"),
                Shapes.proxyPatched(), "Proxy",
                Shapes.playingMediaPatched(), I18n.tr("Follow playing media", "Laufenden Medien folgen"),
                Shapes.anyMediaPatched(), I18n.tr("Media apps in navigation", "Medien-Apps in der Navigation"),
                Shapes.mobileSpeedCamerasPatched(), I18n.tr("GPS mock spoof", "GPS-Simulation")));
        LinearLayout langRow = rowBase(I18n.tr("Language", "Sprache"), I18n.languageSummary(this));
        langRow.setOnClickListener(v -> choose(
                I18n.tr("Language", "Sprache"),
                I18n.languageLabels(),
                I18n.mode(this),
                which -> {
                    if (which == I18n.mode(this)) return;
                    I18n.setMode(this, which);
                    recreate();
                }));
        body.addView(langRow);
    }

    /** A section's row: its title, what it holds, and its page when tapped. Left out when it holds nothing. */
    private void section(LinearLayout body, String page, String holds) {
        if (holds == null) return;
        LinearLayout r = rowBase(title(page), holds);
        r.setOnClickListener(v -> startActivity(Screens.intent(this, CustomizationActivity.class).putExtra(EXTRA_PAGE, page)));
        body.addView(r);
    }

    /** "A, B & C" of the names whose patch is present, from (present, name) pairs; null when none is. */
    private static String names(Object... pairs) {
        java.util.List<String> present = new java.util.ArrayList<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) if ((Boolean) pairs[i]) present.add((String) pairs[i + 1]);
        if (present.isEmpty()) return null;
        if (present.size() == 1) return present.get(0);
        return String.join(", ", present.subList(0, present.size() - 1)) + " & " + present.get(present.size() - 1);
    }

    /** UI: how Maps looks. */
    private void buildUiPage(LinearLayout body) {
        if (Shapes.rectShapesPatched()) {
            Switch rect = new Switch(this);
            rect.setChecked(Shapes.enabled(this));
            body.addView(toggleRow(
                    I18n.tr("Rectangle shapes", "Rechteckige Formen"),
                    I18n.tr("Replace circular buttons and pills with crisp rounded rectangles",
                            "Runde Schaltfl\u00E4chen und Pillen durch abgerundete Rechtecke ersetzen"),
                    rect));
            rect.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.blackThemePatched()) {
            Switch black = new Switch(this);
            black.setChecked(Shapes.blackEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Pure black theme", "Tiefschwarzes Design"),
                    I18n.tr("Use true AMOLED black for menus and sheets (choosing a theme in Maps settings turns this off)",
                            "Echtes AMOLED-Schwarz f\u00FCr Men\u00FCs und Ansichten nutzen (eine Design-Wahl in Maps deaktiviert dies)"),
                    black));
            black.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setBlackEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.lightMapPatched()) {
            Switch light = new Switch(this);
            light.setChecked(Shapes.lightMapEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Always light map", "Immer helle Karte"),
                    I18n.tr("Keep the map canvas bright even when dark mode is enabled",
                            "Kartenansicht auch im dunklen Modus hell halten"),
                    light));
            light.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setLightMapEnabled(this, on);
                // the map picks its style when it is created
                restartSoon(b);
            });
        }

        if (Shapes.highRefreshPatched()) {
            Switch hz = new Switch(this);
            hz.setChecked(Shapes.highRefreshEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("120 Hz refresh rate", "120 Hz Bildwiederholrate"),
                    I18n.tr("Unlock smoother map panning and navigation on high-refresh displays",
                            "Fl\u00FCssigeres Verschieben und Navigieren auf Displays mit hoher Bildwiederholrate"),
                    hz));
            hz.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHighRefreshEnabled(this, on);
                // the window's rate is set when Maps starts
                restartSoon(b);
            });
        }
    }

    /** Hide Telemetry: what Maps shows that it should not. */
    private void buildHidePage(LinearLayout body) {
        if (Shapes.hideAdsPatched()) {
            Switch ads = new Switch(this);
            ads.setChecked(Shapes.hideAdsEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Hide sponsored content", "Gesponserte Inhalte ausblenden"),
                    I18n.tr("Remove promoted pins and sponsored search results",
                            "Beworbene Markierungen und gesponserte Suchergebnisse entfernen"),
                    ads));
            ads.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideAdsEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideExplorePatched()) {
            Switch explore = new Switch(this);
            explore.setChecked(Shapes.hideExploreEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Hide Explore sheet", "Entdecken-Ansicht ausblenden"),
                    I18n.tr("Remove the bottom discovery drawer on the home map",
                            "Untere Entdecken-Leiste auf der Startkarte entfernen"),
                    explore));
            explore.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideExploreEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideTabsPatched()) {
            Switch tabs = new Switch(this);
            tabs.setChecked(Shapes.hideTabsEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Hide bottom tabs", "Untere Tabs ausblenden"),
                    I18n.tr("Remove the Explore, You, and Contribute navigation bar",
                            "Navigationsleiste f\u00FCr Entdecken, Du und Beitragen entfernen"),
                    tabs));
            tabs.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideTabsEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideDirectoryPatched()) {
            Switch directory = new Switch(this);
            directory.setChecked(Shapes.hideDirectoryEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Hide place suggestions", "Ortsvorschl\u00E4ge ausblenden"),
                    I18n.tr("Hide the nearby business carousel inside place cards",
                            "Karussell mit Gesch\u00E4ften in der N\u00E4he in Ortskarten ausblenden"),
                    directory));
            // read each time a place sheet opens, so no restart
            directory.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setHideDirectoryEnabled(this, on));
        }

        if (Shapes.hideAiPatched()) {
            Switch ai = new Switch(this);
            ai.setChecked(Shapes.hideAiEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Hide AI summaries", "KI-Zusammenfassungen ausblenden"),
                    I18n.tr("Hide Gemini review summaries and \"Know before you go\" cards",
                            "Gemini-Bewertungszusammenfassungen und Hinweise vor dem Besuch ausblenden"),
                    ai));
            // read each time a place sheet opens, so no restart
            ai.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setHideAiEnabled(this, on));
        }
    }

    /** Misc Features. */
    private void buildMiscPage(LinearLayout body) {
        if (Shapes.navZoomPatched()) {
            Switch navz = new Switch(this);
            navz.setChecked(Shapes.navZoomEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Zoom controls in navigation", "Zoom-Tasten in der Navigation"),
                    I18n.tr("Show on-screen + / \u2212 zoom buttons during turn-by-turn guidance",
                            "Zoom-Schaltfl\u00E4chen (+ / \u2212) w\u00E4hrend der Navigation anzeigen"),
                    navz));
            navz.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setNavZoomEnabled(this, on);
                // no restart: the navigation ticker adds and removes the tiles live
            });
        }

        if (Shapes.betterOfflinePatched()) {
            Switch offline = new Switch(this);
            offline.setChecked(Shapes.betterOfflineEnabled(this));
            body.addView(toggleRow(
                    I18n.tr("Better offline maps", "Bessere Offline-Karten"),
                    I18n.tr("Allow larger custom download areas in the offline map picker",
                            "Gr\u00F6\u00DFere eigene Download-Bereiche f\u00FCr Offline-Karten erlauben"),
                    offline));
            // read live by the picker, so no restart
            offline.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setBetterOfflineEnabled(this, on));
        }

        if (Shapes.locationSourcePatched()) {
            // OsmAnd-style single choice. Every source is always listed; the two Play services ones
            // are greyed out and unselectable while they cannot answer. com.google.android.gms is
            // Google's or original microG; app.revanced.android.gms is microG-RE (issue #76).
            final String[] sources = {Shapes.SOURCE_ANDROID, Shapes.SOURCE_GOOGLE, Shapes.SOURCE_MICROG};
            final String[] options = {
                    I18n.tr("Android location API", "Android-Standort-API"),
                    I18n.tr("Google Play Services or microG", "Google Play-Dienste oder microG"),
                    "microG-RE"
            };
            final boolean[] usable = new boolean[sources.length];
            for (int i = 0; i < sources.length; i++) usable[i] = Shapes.locationSourceUsable(this, sources[i]);
            final int inUse = java.util.Arrays.asList(sources).indexOf(Shapes.locationSourceInUse(this));
            View locRow = row(I18n.tr("Location source", "Standortquelle"), options[inUse]);
            locRow.setOnClickListener(v -> {
                ChoiceAdapter adapter = new ChoiceAdapter(this, options, usable, text(), dark ? 0xFF6B6B6B : 0xFFB0B0B0);
                new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                        .setTitle(I18n.tr("Location source", "Standortquelle"))
                        .setSingleChoiceItems(adapter, inUse, (d, which) -> {
                            d.dismiss();
                            if (which == inUse) return;
                            Shapes.setLocationSource(this, sources[which]);
                            restartSoon(v);
                        })
                        .setNegativeButton(I18n.cancel(), null)
                        .show();
            });
            body.addView(locRow);
        }

        if (Shapes.mapRegionPatched()) {
            // Every country with a name in the active UI language, "Automatic" (Maps' own) first.
            java.util.Locale loc = I18n.displayLocale();
            String[] codes = java.util.Locale.getISOCountries();
            String[][] byName = new String[codes.length][];
            for (int i = 0; i < codes.length; i++) byName[i] = new String[] {new java.util.Locale("", codes[i]).getDisplayCountry(loc), codes[i]};
            java.util.Arrays.sort(byName, (x, y) -> java.text.Collator.getInstance(loc).compare(x[0], y[0]));
            final String[] regions = new String[codes.length + 1], labels = new String[codes.length + 1];
            regions[0] = "";
            labels[0] = I18n.tr("Automatic", "Automatisch");
            for (int i = 0; i < byName.length; i++) { labels[i + 1] = byName[i][0]; regions[i + 1] = byName[i][1]; }
            final int current = Math.max(0, java.util.Arrays.asList(regions).indexOf(Shapes.mapRegion(this)));
            View regionRow = row(
                    I18n.tr("Map region", "Kartenregion"),
                    current == 0 ? I18n.tr("Automatic (your SIM's country)", "Automatisch (Land der SIM-Karte)") : labels[current]);
            regionRow.setOnClickListener(v -> choose(I18n.tr("Map region", "Kartenregion"), labels, current, which -> {
                if (which == current) return;
                Shapes.setMapRegion(this, regions[which]);
                // read when the map asks for tiles; a restart drops the ones already drawn
                restartSoon(v);
            }));
            body.addView(regionRow);
        }

        if (Shapes.proxyPatched()) {
            // its own screen (Enable / Host / Port), like OsmAnd's
            LinearLayout proxyRow = rowBase("Proxy", proxySummary());
            proxySub = (TextView) ((LinearLayout) proxyRow.getChildAt(0)).getChildAt(1);
            proxyRow.setOnClickListener(v -> startActivity(Screens.intent(this, ProxyActivity.class)));
            body.addView(proxyRow);
        }

        if (Shapes.playingMediaPatched()) {
            // Notification access is granted in Android's settings; the row says whether it is.
            boolean declared = Screens.declared(this, MediaListener.class);
            LinearLayout mediaRow = rowBase(I18n.tr("Follow playing media", "Laufenden Medien folgen"), playingMediaSummary(declared));
            playingMediaSub = (TextView) ((LinearLayout) mediaRow.getChildAt(0)).getChildAt(1);
            if (declared) mediaRow.setOnClickListener(v -> PlayingMedia.requestAccess(this,
                    dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert));
            body.addView(mediaRow);
        }

        if (Shapes.anyMediaPatched()) {
            // The row of other apps in navigation's media panel shows about five (issue #78).
            LinearLayout appsRow = rowBase(I18n.tr("Media apps in navigation", "Medien-Apps in der Navigation"), mediaAppsSummary());
            TextView appsSub = (TextView) ((LinearLayout) appsRow.getChildAt(0)).getChildAt(1);
            appsRow.setOnClickListener(v -> {
                java.util.List<String> all = MediaApps.candidates(this);
                java.util.List<String> chosen = MediaApps.chosen(this);
                for (String p : chosen) if (!all.contains(p)) all.add(p);     // chosen but not offered right now
                if (all.size() > 31) all = all.subList(0, 31);
                final java.util.List<String> apps = all;
                String[] labels = new String[apps.size()];
                int mask = 0;
                for (int i = 0; i < apps.size(); i++) {
                    labels[i] = MediaApps.label(this, apps.get(i));
                    if (chosen.contains(apps.get(i))) mask |= 1 << i;
                }
                chooseMany(I18n.tr("Media apps in navigation", "Medien-Apps in der Navigation"), labels, mask, out -> {
                    java.util.List<String> picked = new java.util.ArrayList<>();
                    for (int i = 0; i < apps.size(); i++) if ((out & (1 << i)) != 0) picked.add(apps.get(i));
                    // read when navigation starts, so no restart
                    MediaApps.setChosen(this, picked);
                    appsSub.setText(mediaAppsSummary());
                });
            });
            body.addView(appsRow);
        }

        if (Shapes.mobileSpeedCamerasPatched()) {
            GpsSpoofer.ensureLoaded(this);
            LinearLayout spoofRow = rowBase(
                    I18n.tr("GPS mock spoof", "GPS-Simulation"),
                    spoofEntrySummary());
            TextView spoofSub = (TextView) ((LinearLayout) spoofRow.getChildAt(0)).getChildAt(1);
            spoofRow.setOnClickListener(v -> startActivity(Screens.intent(this, CustomizationActivity.class).putExtra(EXTRA_PAGE, PAGE_SPOOF)));
            body.addView(spoofRow);
            live(() -> spoofSub.setText(spoofEntrySummary()));
        }
    }

    private String mediaAppsSummary() {
        java.util.List<String> chosen = MediaApps.chosen(this);
        if (chosen.isEmpty()) return I18n.tr("All, the one playing first", "Alle, aktuell laufende zuerst");
        java.util.List<String> names = new java.util.ArrayList<>();
        for (String p : chosen) names.add(MediaApps.label(this, p));
        if (names.size() <= 3) return String.join(", ", names);
        return String.join(", ", names.subList(0, 2)) + " & " + (names.size() - 2) + I18n.tr(" more", " weitere");
    }

    /** Speed traps, speeding alerts, OSM cameras & Waze bridge — grouped cleanly with Material 3 headers. */
    private void buildWazePage(LinearLayout body) {
        if (Shapes.mobileSpeedCamerasPatched()) {
            sectionHeader(body, I18n.tr("Live speed traps", "Live-Blitzer"), false);

            final boolean initOn = MobileSpeedCameras.enabled(this);
            Switch mobileApi = new Switch(this);
            mobileApi.setChecked(initOn);
            body.addView(toggleRow(
                    I18n.tr("Enable live speed traps", "Live-Blitzer aktivieren"),
                    I18n.tr("Show mobile speed traps, enforcement trailers, and fixed cameras on the map and while navigating",
                            "Mobile Blitzer, Anh\u00E4nger und feste Blitzer auf der Karte und w\u00E4hrend der Navigation anzeigen"),
                    mobileApi));

            Switch mobileMap = new Switch(this);
            mobileMap.setChecked(MobileSpeedCameras.onMap(this));
            View mobileMapRow = toggleRow(
                    I18n.tr("Show traps on map", "Blitzer auf der Karte anzeigen"),
                    I18n.tr("Display speed trap pins on the map and load new regions automatically as you pan",
                            "Blitzer-Pins auf der Karte anzeigen und neue Bereiche beim Verschieben automatisch laden"),
                    mobileMap);
            body.addView(mobileMapRow);

            String[] renderLabels = MobileSpeedCameras.renderModeLabels();
            LinearLayout renderModeRow = rowBase(
                    I18n.tr("Map marker rendering", "Kartenmarkierungen"),
                    renderLabels[MobileSpeedCameras.renderMode(this)]);
            TextView renderModeSub = (TextView) ((LinearLayout) renderModeRow.getChildAt(0)).getChildAt(1);
            renderModeRow.setOnClickListener(v -> choose(
                    I18n.tr("Map marker rendering", "Kartenmarkierungen"), renderLabels,
                    MobileSpeedCameras.renderMode(this), which -> {
                        MobileSpeedCameras.setRenderMode(this, which);
                        renderModeSub.setText(renderLabels[which]);
                    }));
            body.addView(renderModeRow);

            String[] sizeLabels = MobileSpeedCameras.markerSizeLabels();
            LinearLayout markerSizeRow = rowBase(
                    I18n.tr("Marker size & labels", "Symbolgr\u00F6\u00DFe & Beschriftung"),
                    sizeLabels[MobileSpeedCameras.markerSize(this)]);
            TextView markerSizeSub = (TextView) ((LinearLayout) markerSizeRow.getChildAt(0)).getChildAt(1);
            markerSizeRow.setOnClickListener(v -> choose(
                    I18n.tr("Marker size & labels", "Symbolgr\u00F6\u00DFe & Beschriftung"), sizeLabels,
                    MobileSpeedCameras.markerSize(this), which -> {
                        MobileSpeedCameras.setMarkerSize(this, which);
                        markerSizeSub.setText(sizeLabels[which]);
                    }));
            body.addView(markerSizeRow);

            String[] styleLabels = MobileSpeedCameras.iconStyleLabels();
            LinearLayout iconStyleRow = rowBase(
                    I18n.tr("Marker icon style", "Pin-Symbolstil"),
                    styleLabels[MobileSpeedCameras.iconStyle(this)]);
            TextView iconStyleSub = (TextView) ((LinearLayout) iconStyleRow.getChildAt(0)).getChildAt(1);
            LinearLayout customIconsRow = rowBase(
                    I18n.tr("Customize pin icons", "Pin-Symbole anpassen"),
                    MobileSpeedCameras.effectiveIconSummary(this));
            TextView customIconsSub = (TextView) ((LinearLayout) customIconsRow.getChildAt(0)).getChildAt(1);
            iconStyleRow.setOnClickListener(v -> choose(
                    I18n.tr("Marker icon style", "Pin-Symbolstil"), styleLabels,
                    MobileSpeedCameras.iconStyle(this), which -> {
                        MobileSpeedCameras.setIconStyle(this, which);
                        iconStyleSub.setText(styleLabels[which]);
                        customIconsSub.setText(MobileSpeedCameras.effectiveIconSummary(this));
                    }));
            body.addView(iconStyleRow);
            customIconsRow.setOnClickListener(v -> showCustomPinIconCategories(() ->
                    customIconsSub.setText(MobileSpeedCameras.effectiveIconSummary(this))));
            body.addView(customIconsRow);

            Switch mobileMapBtn = new Switch(this);
            mobileMapBtn.setChecked(MobileSpeedCameras.mapButton(this));
            View mobileMapBtnRow = toggleRow(
                    I18n.tr("Watcher button on map", "W\u00E4chter-Taste auf der Karte"),
                    I18n.tr("Floating radar button to toggle background Watcher Mode (wakes screen when approaching a trap) and scan nearby",
                            "Schwebende Radar-Taste f\u00FCr den Hintergrund-W\u00E4chter-Modus (weckt den Bildschirm bei Blitzern) und Umkreissuche"),
                    mobileMapBtn);
            body.addView(mobileMapBtnRow);

            Switch mobileNav = new Switch(this);
            mobileNav.setChecked(MobileSpeedCameras.onNav(this));
            View mobileNavRow = toggleRow(
                    I18n.tr("Navigation alerts", "Navigationswarnungen"),
                    I18n.tr("Show the warning banner, distance bar, and sound for traps ahead on your route; ignores parallel roads",
                            "Warnbanner, Distanzleiste und Ton f\u00FCr Blitzer auf der Route anzeigen; ignoriert Parallelstra\u00DFen"),
                    mobileNav);
            body.addView(mobileNavRow);

            String[] soundLabels = Chime.mobileSoundLabels();
            LinearLayout soundRow = rowBase(
                    I18n.tr("Alert sound", "Warnton"),
                    soundLabels[MobileSpeedCameras.mobileSound(this)]);
            TextView soundSub = (TextView) ((LinearLayout) soundRow.getChildAt(0)).getChildAt(1);
            soundRow.setOnClickListener(v -> {
                Chime.warmUpVoice(this);
                choose(I18n.tr("Alert sound", "Warnton"), soundLabels,
                        MobileSpeedCameras.mobileSound(this), which -> {
                            MobileSpeedCameras.setMobileSound(this, which);
                            soundSub.setText(soundLabels[which]);
                            Chime.previewMobileSound(which);
                            if (which != Chime.SOUND_SILENT) {
                                android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
                                if (am != null && am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) == 0) {
                                    Toast.makeText(this,
                                            I18n.tr("Media volume is 0 \u2014 turn up volume to hear alerts",
                                                    "Medienlautst\u00E4rke ist 0 \u2014 erh\u00F6hen, um Warnungen zu h\u00F6ren"),
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            });
            body.addView(soundRow);

            Switch mobileAaAlerts = new Switch(this);
            mobileAaAlerts.setChecked(MobileSpeedCameras.aaAlerts(this));
            View mobileAaAlertsRow = toggleRow(
                    I18n.tr("Android Auto alert cards", "Android-Auto-Warnkarten"),
                    I18n.tr("Send silent car-screen banner alerts on approaching traps during background Watcher mode (keeps chime/voice audio)",
                            "Stille Warnkarten auf dem Fahrzeugdisplay im Hintergrund-W\u00E4chter-Modus anzeigen (Ton/Sprache bleibt erhalten)"),
                    mobileAaAlerts);
            body.addView(mobileAaAlertsRow);

            View testAaRow = rowBase(
                    I18n.tr("Test Android Auto alert", "Android-Auto-Warnung testen"),
                    I18n.tr("Play alert sound and post a sample speed trap card to test on your head unit",
                            "Warnton abspielen und eine Test-Blitzerkarte f\u00FCr das Fahrzeugdisplay senden"));
            testAaRow.setOnClickListener(v -> {
                if (android.os.Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 701);
                    Toast.makeText(this,
                            I18n.tr("Allow notifications so alerts can appear on Android Auto",
                                    "Benachrichtigungen erlauben, damit Warnungen in Android Auto erscheinen"),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                if (MobileSpeedCameras.mobileSound(this) != Chime.SOUND_SILENT) {
                    android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
                    if (am != null && am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) == 0) {
                        Toast.makeText(this,
                                I18n.tr("Media volume is 0 \u2014 turn up volume to hear alerts",
                                        "Medienlautst\u00E4rke ist 0 \u2014 erh\u00F6hen, um Warnungen zu h\u00F6ren"),
                                Toast.LENGTH_SHORT).show();
                    }
                }
                boolean ok = MobileSpeedCameras.triggerTestAaAlert(this);
                Toast.makeText(this,
                        ok ? I18n.tr("Sample Android Auto alert sent", "Test-Warnung f\u00FCr Android Auto gesendet")
                                : I18n.tr("Could not post alert notification", "Warnbenachrichtigung konnte nicht gesendet werden"),
                        Toast.LENGTH_SHORT).show();
            });
            body.addView(testAaRow);

            Switch mobileBatterySaver = new Switch(this);
            mobileBatterySaver.setChecked(MobileSpeedCameras.batterySaver(this));
            View mobileBatterySaverRow = toggleRow(
                    I18n.tr("Battery saver", "Akkusparmodus"),
                    I18n.tr("Auto-pauses parked Watcher after 25 min, skips extra map lookups, relaxes cruise GPS, and caps overlay refresh (screen-wake stays on)",
                            "Pausiert den geparkten W\u00E4chter nach 25 Min., reduziert Kartenabfragen und GPS-Takt und begrenzt Overlay-Updates (Bildschirm-Wecken bleibt aktiv)"),
                    mobileBatterySaver);
            body.addView(mobileBatterySaverRow);

            sectionHeader(body, I18n.tr("Sources & filtering", "Quellen & Filter"), true);

            String[] sourceLabels = MobileSpeedCameras.sourceLabels();
            LinearLayout sourceRow = rowBase(
                    I18n.tr("Data sources", "Datenquellen"),
                    sourceLabels[MobileSpeedCameras.sourceMode(this)]);
            TextView sourceSub = (TextView) ((LinearLayout) sourceRow.getChildAt(0)).getChildAt(1);
            sourceRow.setOnClickListener(v -> choose(
                    I18n.tr("Data sources", "Datenquellen"), sourceLabels,
                    MobileSpeedCameras.sourceMode(this), which -> {
                        MobileSpeedCameras.setSourceMode(this, which);
                        sourceSub.setText(sourceLabels[which]);
                    }));
            body.addView(sourceRow);

            String[] profileLabels = MobileSpeedCameras.profileLabels();
            LinearLayout profileRow = rowBase(
                    I18n.tr("Refresh frequency", "Aktualisierungsintervall"),
                    profileLabels[MobileSpeedCameras.profile(this)]);
            TextView profileSub = (TextView) ((LinearLayout) profileRow.getChildAt(0)).getChildAt(1);
            profileRow.setOnClickListener(v -> choose(
                    I18n.tr("Refresh frequency", "Aktualisierungsintervall"), profileLabels,
                    MobileSpeedCameras.profile(this), which -> {
                        MobileSpeedCameras.setProfile(this, which);
                        profileSub.setText(profileLabels[which]);
                    }));
            body.addView(profileRow);

            String[] confirmLabels = MobileSpeedCameras.confirmLabels();
            LinearLayout confRow = rowBase(
                    I18n.tr("Minimum confirmations", "Mindestbest\u00E4tigungen"),
                    confirmLabels[MobileSpeedCameras.minConfirmsIdx(this)]);
            TextView confSub = (TextView) ((LinearLayout) confRow.getChildAt(0)).getChildAt(1);
            confRow.setOnClickListener(v -> choose(
                    I18n.tr("Minimum confirmations", "Mindestbest\u00E4tigungen"), confirmLabels,
                    MobileSpeedCameras.minConfirmsIdx(this), which -> {
                        MobileSpeedCameras.setMinConfirmsIdx(this, which);
                        confSub.setText(confirmLabels[which]);
                    }));
            body.addView(confRow);

            Switch mobileRedLight = new Switch(this);
            mobileRedLight.setChecked(MobileSpeedCameras.filterRedLight(this));
            View mobileRedLightRow = toggleRow(
                    I18n.tr("Hide red-light cameras", "Ampelblitzer ausblenden"),
                    I18n.tr("Exclude red-light traps from map pins and approach warnings",
                            "Ampelblitzer bei Karten-Pins und Warnungen ausschlie\u00DFen"),
                    mobileRedLight);
            body.addView(mobileRedLightRow);

            Switch mobilePolice = new Switch(this);
            mobilePolice.setChecked(MobileSpeedCameras.includePolice(this));
            View mobilePoliceRow = toggleRow(
                    I18n.tr("Police & traffic warnings", "Polizei & Verkehrswarnungen"),
                    I18n.tr("Include official police and road hazard dispatches from Blitzer.de",
                            "Polizeikontrollen und Gefahrenmeldungen von Blitzer.de einbeziehen"),
                    mobilePolice);
            body.addView(mobilePoliceRow);

            sectionHeader(body, I18n.tr("Preview & diagnostics", "Vorschau & Diagnose"), true);

            GpsSpoofer.ensureLoaded(this);
            LinearLayout spoofRow = rowBase(
                    I18n.tr("GPS mock spoof", "GPS-Simulation"),
                    spoofEntrySummary());
            TextView spoofSub = (TextView) ((LinearLayout) spoofRow.getChildAt(0)).getChildAt(1);
            spoofRow.setOnClickListener(v -> startActivity(Screens.intent(this, CustomizationActivity.class).putExtra(EXTRA_PAGE, PAGE_SPOOF)));
            body.addView(spoofRow);
            live(() -> spoofSub.setText(spoofEntrySummary()));

            LinearLayout mobileNow = rowBase(I18n.tr("Live status", "Live-Status"), MobileSpeedCameras.status());
            TextView mobileNowSub = (TextView) ((LinearLayout) mobileNow.getChildAt(0)).getChildAt(1);
            mobileNow.setOnClickListener(v -> {
                MobileSpeedCameras.retryNow();
                mobileNowSub.setText(MobileSpeedCameras.status());
            });
            body.addView(mobileNow);
            live(() -> mobileNowSub.setText(MobileSpeedCameras.status()));

            Switch mobileDebugHud = new Switch(this);
            mobileDebugHud.setChecked(MobileSpeedCameras.debugHud(this));
            View mobileDebugHudRow = toggleRow(
                    I18n.tr("Developer overlay", "Entwickler-Overlay"),
                    I18n.tr("Show live camera projection, zoom, tilt, and cache metrics on the map",
                            "Live-Projektion, Zoom, Neigung und Cache-Werte auf der Karte anzeigen"),
                    mobileDebugHud);
            body.addView(mobileDebugHudRow);

            final Runnable syncEnabled = () -> {
                boolean on = mobileApi.isChecked();
                setRowEnabled(mobileMapRow, mobileMap, on);
                setRowEnabled(renderModeRow, null, on);
                setRowEnabled(markerSizeRow, null, on);
                setRowEnabled(iconStyleRow, null, on);
                setRowEnabled(mobileMapBtnRow, mobileMapBtn, on);
                setRowEnabled(mobileNavRow, mobileNav, on);
                setRowEnabled(soundRow, null, on);
                setRowEnabled(mobileAaAlertsRow, mobileAaAlerts, on);
                setRowEnabled(testAaRow, null, on);
                setRowEnabled(mobileBatterySaverRow, mobileBatterySaver, on);
                setRowEnabled(sourceRow, null, on);
                setRowEnabled(profileRow, null, on);
                setRowEnabled(confRow, null, on);
                setRowEnabled(mobileRedLightRow, mobileRedLight, on);
                setRowEnabled(mobilePoliceRow, mobilePolice, on);
                setRowEnabled(mobileDebugHudRow, mobileDebugHud, on);
            };
            syncEnabled.run();

            mobileApi.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                MobileSpeedCameras.setEnabled(this, on);
                syncEnabled.run();
                mobileNowSub.setText(MobileSpeedCameras.status());
            });
            mobileMap.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setOnMap(this, on));
            mobileMapBtn.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setMapButton(this, on));
            mobileNav.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setOnNav(this, on));
            mobileAaAlerts.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                MobileSpeedCameras.setAaAlerts(this, on);
                if (on && android.os.Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 701);
                    Toast.makeText(this,
                            I18n.tr("Allow notifications so alerts can appear on Android Auto",
                                    "Benachrichtigungen erlauben, damit Warnungen in Android Auto erscheinen"),
                            Toast.LENGTH_LONG).show();
                }
            });
            mobileBatterySaver.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setBatterySaver(this, on));
            mobileRedLight.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setFilterRedLight(this, on));
            mobilePolice.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setIncludePolice(this, on));
            mobileDebugHud.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setDebugHud(this, on));
        }

        if (Shapes.speedingChimePatched()) {
            sectionHeader(body, I18n.tr("Speeding", "Geschwindigkeits\u00FCberschreitung"), true);
            String[] chimeLabels = chimeLabels();
            LinearLayout chimeRow = rowBase(
                    I18n.tr("Speeding chime", "Tempowarnton"),
                    chimeLabels[Shapes.speedingChime(this)]);
            TextView chimeSub = (TextView) ((LinearLayout) chimeRow.getChildAt(0)).getChildAt(1);
            chimeRow.setOnClickListener(v -> choose(
                    I18n.tr("Speeding chime", "Tempowarnton"), chimeLabels,
                    Shapes.speedingChime(this), which -> {
                        // read on every speedometer change, so no restart
                        Shapes.setSpeedingChime(this, which);
                        chimeSub.setText(chimeLabels[which]);
                    }));
            body.addView(chimeRow);
        }

        if (Shapes.speedCamerasPatched()) {
            sectionHeader(body, I18n.tr("OpenStreetMap cameras", "OpenStreetMap-Blitzer"), true);
            Switch cams = new Switch(this);
            cams.setChecked(SpeedCameras.enabled(this));
            body.addView(toggleRow(
                    I18n.tr("OSM speed cameras", "OSM-Blitzer"),
                    I18n.tr("Download fixed cameras near you from OpenStreetMap and alert ahead",
                            "Feste Blitzer in der N\u00E4he aus OpenStreetMap laden und rechtzeitig warnen"),
                    cams));
            Switch camsMap = new Switch(this);
            camsMap.setChecked(SpeedCameras.onMap(this));
            View camsMapRow = toggleRow(
                    I18n.tr("Show OSM cameras on map", "OSM-Blitzer auf der Karte anzeigen"),
                    I18n.tr("Display downloaded OpenStreetMap speed cameras on the map",
                            "Geladene OpenStreetMap-Blitzer auf der Karte anzeigen"),
                    camsMap);
            setRowEnabled(camsMapRow, camsMap, cams.isChecked());
            body.addView(camsMapRow);
            if (Shapes.flockCamerasPatched()) {
                Switch flock = new Switch(this);
                flock.setChecked(SpeedCameras.flockEnabled(this));
                body.addView(toggleRow(
                        I18n.tr("Flock license plate readers", "Flock-Kennzeichenscanner"),
                        I18n.tr("Download nearby Flock and ALPR cameras mapped by DeFlock via OpenStreetMap",
                                "Nahegelegene Flock- und ALPR-Kameras von DeFlock \u00FCber OpenStreetMap laden"),
                        flock));
                Switch flockMap = new Switch(this);
                flockMap.setChecked(SpeedCameras.flockOnMap(this));
                View flockMapRow = toggleRow(
                        I18n.tr("Show Flock cameras on map", "Flock-Kameras auf der Karte anzeigen"),
                        I18n.tr("Display Flock camera pins on the map",
                                "Pins f\u00FCr Flock-Kameras auf der Karte anzeigen"),
                        flockMap);
                setRowEnabled(flockMapRow, flockMap, flock.isChecked());
                body.addView(flockMapRow);
                Switch flockAlert = new Switch(this);
                flockAlert.setChecked(SpeedCameras.flockAlert(this));
                View flockAlertRow = toggleRow(
                        I18n.tr("Chime for Flock camera ahead", "Ton bei Flock-Kamera voraus"),
                        I18n.tr("Play an audio alert when approaching a Flock camera",
                                "Einen Warnton abspielen, wenn Sie sich einer Flock-Kamera n\u00E4hern"),
                        flockAlert);
                setRowEnabled(flockAlertRow, flockAlert, flock.isChecked());
                body.addView(flockAlertRow);
                // all read live, so no restart
                flock.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                    SpeedCameras.setFlockEnabled(this, on);
                    setRowEnabled(flockMapRow, flockMap, on);
                    setRowEnabled(flockAlertRow, flockAlert, on);
                });
                if (Shapes.flockAvoidPatched()) {
                    Switch avoid = new Switch(this);
                    avoid.setChecked(SpeedCameras.flockAvoid(this));
                    View avoidRow = toggleRow(
                            I18n.tr("Avoid Flock cameras", "Flock-Kameras umfahren"),
                            I18n.tr("Route driving directions around Flock cameras using BRouter (receives route start and end)",
                                    "Routen \u00FCber BRouter um Flock-Kameras herumf\u00FChren (erh\u00E4lt Start und Ziel)"),
                            avoid);
                    setRowEnabled(avoidRow, avoid, flock.isChecked());
                    body.addView(avoidRow);
                    flock.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                        SpeedCameras.setFlockEnabled(this, on);
                        setRowEnabled(flockMapRow, flockMap, on);
                        setRowEnabled(flockAlertRow, flockAlert, on);
                        setRowEnabled(avoidRow, avoid, on);
                    });
                    // read live, so no restart
                    avoid.setOnCheckedChangeListener((CompoundButton b, boolean on) -> SpeedCameras.setFlockAvoid(this, on));
                }
                flockMap.setOnCheckedChangeListener((CompoundButton b, boolean on) -> SpeedCameras.setFlockOnMap(this, on));
                flockAlert.setOnCheckedChangeListener((CompoundButton b, boolean on) -> SpeedCameras.setFlockAlert(this, on));
            }
            // How much of the map around you is downloaded and drawn; read live, so no restart.
            String[] areaLabels = SpeedCameras.areaLabels();
            LinearLayout areaRow = rowBase(
                    I18n.tr("OSM download radius", "OSM-Download-Radius"),
                    areaLabels[SpeedCameras.area(this)]);
            TextView areaSub = (TextView) ((LinearLayout) areaRow.getChildAt(0)).getChildAt(1);
            areaRow.setOnClickListener(v -> choose(
                    I18n.tr("OSM download radius", "OSM-Download-Radius"), areaLabels,
                    SpeedCameras.area(this), which -> {
                        SpeedCameras.setArea(this, which);
                        areaSub.setText(areaLabels[which]);
                    }));
            body.addView(areaRow);
            // What the downloads are doing now -- how many cameras, or what they wait for; tap to try again.
            LinearLayout camsNow = rowBase(I18n.tr("OSM status", "OSM-Status"), cameraStatus());
            TextView camsNowSub = (TextView) ((LinearLayout) camsNow.getChildAt(0)).getChildAt(1);
            camsNow.setOnClickListener(v -> {
                SpeedCameras.retryNow();
                camsNowSub.setText(cameraStatus());
            });
            body.addView(camsNow);
            live(() -> camsNowSub.setText(cameraStatus()));
            // both read live, so no restart
            cams.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                SpeedCameras.setEnabled(this, on);
                setRowEnabled(camsMapRow, camsMap, on);
            });
            camsMap.setOnCheckedChangeListener((CompoundButton b, boolean on) -> SpeedCameras.setOnMap(this, on));
        }

        if (Shapes.wazeAlertsPatched()) {
            sectionHeader(body, I18n.tr("Waze alerts bridge", "Waze-Warnbr\u00FCcke"), true);
            Switch waze = new Switch(this);
            waze.setChecked(WazeAlerts.enabled(this));
            body.addView(toggleRow(
                    I18n.tr("Alerts from Waze", "Warnungen von Waze"),
                    I18n.tr("Receive police and hazard reports from a patched Waze app running on this phone",
                            "Polizei- und Gefahrenmeldungen einer gepatchten Waze-App auf diesem Ger\u00E4t empfangen"),
                    waze));
            String[] wazeKinds = WazeAlerts.kindLabels();
            LinearLayout kindsRow = rowBase(
                    I18n.tr("Waze alert types", "Waze-Warnungstypen"),
                    WazeAlerts.kindsSummary(this));
            TextView kindsSub = (TextView) ((LinearLayout) kindsRow.getChildAt(0)).getChildAt(1);
            kindsRow.setOnClickListener(v -> chooseMany(
                    I18n.tr("Waze alert types", "Waze-Warnungstypen"), wazeKinds,
                    WazeAlerts.kinds(this), mask -> {
                        // read live, so no restart
                        WazeAlerts.setKinds(this, mask);
                        kindsSub.setText(WazeAlerts.kindsSummary(this));
                    }));
            body.addView(kindsRow);
            Switch wazeMap = new Switch(this);
            wazeMap.setChecked(WazeAlerts.onMap(this));
            View wazeMapRow = toggleRow(
                    I18n.tr("Show Waze alerts on map", "Waze-Warnungen auf der Karte anzeigen"),
                    I18n.tr("Display forwarded Waze incidents as pins on the map",
                            "Weitergeleitete Waze-Meldungen als Pins auf der Karte anzeigen"),
                    wazeMap);
            setRowEnabled(wazeMapRow, wazeMap, waze.isChecked());
            body.addView(wazeMapRow);
            Switch wazeChime = new Switch(this);
            wazeChime.setChecked(WazeAlerts.chime(this));
            View wazeChimeRow = toggleRow(
                    I18n.tr("Chime for Waze alert ahead", "Ton bei Waze-Warnung voraus"),
                    I18n.tr("Play an audio alert when approaching a forwarded Waze report",
                            "Einen Warnton abspielen, wenn Sie sich einer Waze-Meldung n\u00E4hern"),
                    wazeChime);
            setRowEnabled(wazeChimeRow, wazeChime, waze.isChecked());
            body.addView(wazeChimeRow);
            setRowEnabled(kindsRow, null, waze.isChecked());
            // all read live, so no restart
            waze.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                WazeAlerts.setEnabled(this, on);
                setRowEnabled(kindsRow, null, on);
                setRowEnabled(wazeMapRow, wazeMap, on);
                setRowEnabled(wazeChimeRow, wazeChime, on);
            });
            wazeMap.setOnCheckedChangeListener((CompoundButton b, boolean on) -> WazeAlerts.setOnMap(this, on));
            wazeChime.setOnCheckedChangeListener((CompoundButton b, boolean on) -> WazeAlerts.setChime(this, on));
            // The last word from Waze; tap to ask it for its list again.
            LinearLayout wazeNow = rowBase(I18n.tr("Waze status", "Waze-Status"), WazeAlerts.status());
            TextView wazeNowSub = (TextView) ((LinearLayout) wazeNow.getChildAt(0)).getChildAt(1);
            wazeNow.setOnClickListener(v -> WazeAlerts.ask());
            body.addView(wazeNow);
            live(() -> wazeNowSub.setText(WazeAlerts.status()));
        }
    }

    private String spoofEntrySummary() {
        return GpsSpoofer.isSpoofEnabled()
                ? GpsSpoofer.detailedSummary()
                : I18n.tr("Mock GPS route, speed, loops & live controls for real Maps navigation testing",
                        "GPS-Route, Tempo, Rundkurse & Live-Steuerung f\u00FCr echte Maps-Navigation");
    }

    /** GPS Mock Spoofer configuration: route presets, P2P roads/loop/free-steer/static, speed & telemetry. */
    private void buildSpoofPage(LinearLayout body) {
        GpsSpoofer.ensureLoaded(this);

        LinearLayout restartRow = rowBase(
                I18n.tr("Restart recommended", "Neustart empfohlen"),
                I18n.tr("Tap to restart Maps once so fused Play/microG GPS hands over cleanly to the mock GPS provider",
                        "Antippen, um Maps einmal neu zu starten, damit Play/microG-GPS sauber auf den Mock-Anbieter wechselt"));
        restartRow.setVisibility(GpsSpoofer.needsRestartForLocationSource() ? View.VISIBLE : View.GONE);
        restartRow.setOnClickListener(this::restartSoon);
        body.addView(restartRow);

        Switch master = new Switch(this);
        master.setChecked(GpsSpoofer.isSpoofEnabled());
        body.addView(toggleRow(
                I18n.tr("Enable GPS mock spoof", "GPS-Simulation aktivieren"),
                I18n.tr("Override GPS updates across Google Maps, turn-by-turn nav, speedometer, and traps",
                        "GPS-Positionen f\u00FCr Google Maps, Turn-by-Turn-Navigation, Tacho und Blitzer simulieren"),
                master));

        sectionHeader(body, I18n.tr("Route & coordinates", "Route & Koordinaten"), true);

        final String[] presets = GpsSpoofer.presetLabels();
        LinearLayout presetRow = rowBase(
                I18n.tr("Quick route preset", "Routen-Vorlage"),
                GpsSpoofer.presetIndex(this) >= 0 && GpsSpoofer.presetIndex(this) < presets.length
                        ? presets[GpsSpoofer.presetIndex(this)]
                        : I18n.tr("Custom coordinates", "Eigene Koordinaten"));
        TextView presetSub = (TextView) ((LinearLayout) presetRow.getChildAt(0)).getChildAt(1);
        body.addView(presetRow);

        final String[] modes = GpsSpoofer.routeModeLabels();
        LinearLayout modeRow = rowBase(
                I18n.tr("Route mode", "Routen-Modus"),
                modes[Math.max(0, Math.min(modes.length - 1, GpsSpoofer.routeMode(this)))]);
        TextView modeSub = (TextView) ((LinearLayout) modeRow.getChildAt(0)).getChildAt(1);
        body.addView(modeRow);

        LinearLayout centerStartRow = rowBase(
                I18n.tr("Set Start to current map center", "Kartenmitte als Start setzen"),
                I18n.tr("Pin your current Google Maps viewport center as the spoof starting point",
                        "Aktuelle Google-Maps-Kartenmitte als Startpunkt der Simulation setzen"));
        body.addView(centerStartRow);

        LinearLayout startRow = rowBase(
                I18n.tr("Start coordinates", "Start-Koordinaten"),
                formatCoords(GpsSpoofer.startLat(), GpsSpoofer.startLng()));
        TextView startSub = (TextView) ((LinearLayout) startRow.getChildAt(0)).getChildAt(1);
        body.addView(startRow);

        LinearLayout destRow = rowBase(
                I18n.tr("Destination coordinates", "Ziel-Koordinaten"),
                formatCoords(GpsSpoofer.destLat(), GpsSpoofer.destLng()));
        TextView destSub = (TextView) ((LinearLayout) destRow.getChildAt(0)).getChildAt(1);
        body.addView(destRow);

        final float[] loopRadii = {400f, 800f, 1500f, 3000f};
        final String[] loopLabels = {"400 m", "800 m", "1.5 km", "3.0 km"};
        LinearLayout loopRow = rowBase(
                I18n.tr("Loop circuit radius", "Rundkurs-Radius"),
                findLoopRadiusLabel(GpsSpoofer.loopRadiusM(), loopRadii, loopLabels));
        TextView loopSub = (TextView) ((LinearLayout) loopRow.getChildAt(0)).getChildAt(1);
        body.addView(loopRow);

        sectionHeader(body, I18n.tr("Speed & driving behavior", "Tempo & Fahrverhalten"), true);

        final float[] speedValues = {0f, 30f, 50f, 70f, 100f, 130f, 180f};
        final String[] speedChoices = {
                I18n.tr("0 km/h (parked)", "0 km/h (geparkt)"),
                "30 km/h", "50 km/h", "70 km/h", "100 km/h", "130 km/h", "180 km/h",
                I18n.tr("Custom speed...", "Eigenes Tempo...")
        };
        LinearLayout speedRow = rowBase(
                I18n.tr("Target speed", "Zielgeschwindigkeit"),
                Math.round(GpsSpoofer.speedKmh()) + " km/h");
        TextView speedSub = (TextView) ((LinearLayout) speedRow.getChildAt(0)).getChildAt(1);
        body.addView(speedRow);

        final int[] tickChoices = {500, 1000, 2000};
        final String[] tickLabels = {
                I18n.tr("500 ms (smooth 2 Hz)", "500 ms (fl\u00FCssig 2 Hz)"),
                I18n.tr("1000 ms (standard 1 Hz)", "1000 ms (Standard 1 Hz)"),
                I18n.tr("2000 ms (low power 0.5 Hz)", "2000 ms (sparsam 0.5 Hz)")
        };
        LinearLayout tickRow = rowBase(
                I18n.tr("GPS update interval", "GPS-Aktualisierungsrate"),
                findTickLabel(GpsSpoofer.tickIntervalMs(), tickChoices, tickLabels));
        TextView tickSub = (TextView) ((LinearLayout) tickRow.getChildAt(0)).getChildAt(1);
        body.addView(tickRow);

        final String[] endBehaviors = GpsSpoofer.endBehaviorLabels();
        LinearLayout endRow = rowBase(
                I18n.tr("At route end", "Am Routenende"),
                endBehaviors[Math.max(0, Math.min(endBehaviors.length - 1, GpsSpoofer.endBehavior()))]);
        TextView endSub = (TextView) ((LinearLayout) endRow.getChildAt(0)).getChildAt(1);
        body.addView(endRow);

        Switch jitterSw = new Switch(this);
        jitterSw.setChecked(GpsSpoofer.speedJitter());
        View jitterRow = toggleRow(
                I18n.tr("Natural speed variation", "Nat\u00FCrliche Tempo-Schwankung"),
                I18n.tr("Gently vary speed (\u00B16%) instead of locking to an artificial flat value",
                        "Tempo leicht variieren (\u00B16%), statt exakt konstant zu fahren"),
                jitterSw);
        body.addView(jitterRow);

        Switch cornerSw = new Switch(this);
        cornerSw.setChecked(GpsSpoofer.cornerSlowdown());
        View cornerRow = toggleRow(
                I18n.tr("Slow down for sharp turns", "In scharfen Kurven abbremsen"),
                I18n.tr("Reduce speed proportionally when approaching tight bends",
                        "Geschwindigkeit vor engen Kurven realistisch verringern"),
                cornerSw);
        body.addView(cornerRow);

        sectionHeader(body, I18n.tr("Live control & status", "Steuerung & Status"), true);

        LinearLayout statusRow = rowBase(I18n.tr("Live telemetry", "Live-Status"), GpsSpoofer.detailedSummary());
        TextView statusSub = (TextView) ((LinearLayout) statusRow.getChildAt(0)).getChildAt(1);
        statusRow.setOnClickListener(v -> {
            GpsSpoofer.togglePause();
            statusSub.setText(GpsSpoofer.detailedSummary());
        });
        body.addView(statusRow);

        LinearLayout restartRouteRow = rowBase(
                I18n.tr("Restart route from start", "Route von vorn starten"),
                I18n.tr("Reset progress back to 0% and resume driving",
                        "Fortschritt auf 0% zur\u00FCcksetzen und Fahrt fortsetzen"));
        restartRouteRow.setOnClickListener(v -> {
            GpsSpoofer.restartRoute();
            statusSub.setText(GpsSpoofer.detailedSummary());
            Toast.makeText(this, I18n.tr("Route restarted", "Route neu gestartet"), Toast.LENGTH_SHORT).show();
        });
        body.addView(restartRouteRow);

        final Runnable refreshSpoofRows = () -> {
            int rm = GpsSpoofer.routeMode(this);
            int pIdx = GpsSpoofer.presetIndex(this);
            presetSub.setText(pIdx >= 0 && pIdx < presets.length
                    ? presets[pIdx]
                    : I18n.tr("Custom coordinates", "Eigene Koordinaten"));
            modeSub.setText(modes[Math.max(0, Math.min(modes.length - 1, rm))]);
            startSub.setText(formatCoords(GpsSpoofer.startLat(), GpsSpoofer.startLng()));
            destSub.setText(formatCoords(GpsSpoofer.destLat(), GpsSpoofer.destLng()));
            loopSub.setText(findLoopRadiusLabel(GpsSpoofer.loopRadiusM(), loopRadii, loopLabels));
            speedSub.setText(Math.round(GpsSpoofer.speedKmh()) + " km/h");
            tickSub.setText(findTickLabel(GpsSpoofer.tickIntervalMs(), tickChoices, tickLabels));
            endSub.setText(endBehaviors[Math.max(0, Math.min(endBehaviors.length - 1, GpsSpoofer.endBehavior()))]);
            statusSub.setText(GpsSpoofer.detailedSummary());
            restartRow.setVisibility(GpsSpoofer.needsRestartForLocationSource() ? View.VISIBLE : View.GONE);

            boolean usesDest = rm == GpsSpoofer.ROUTE_CUSTOM_P2P;
            boolean usesLoop = rm == GpsSpoofer.ROUTE_LOOP_CIRCUIT;
            boolean usesEndBehavior = rm == GpsSpoofer.ROUTE_CUSTOM_P2P || rm == GpsSpoofer.ROUTE_ACTIVE_MAPS;
            boolean moves = rm != GpsSpoofer.ROUTE_STATIC;
            setRowEnabled(destRow, null, usesDest);
            setRowEnabled(loopRow, null, usesLoop);
            setRowEnabled(endRow, null, usesEndBehavior);
            setRowEnabled(speedRow, null, moves);
            setRowEnabled(jitterRow, jitterSw, moves);
            setRowEnabled(cornerRow, cornerSw, moves && (rm == GpsSpoofer.ROUTE_ACTIVE_MAPS || rm == GpsSpoofer.ROUTE_CUSTOM_P2P || rm == GpsSpoofer.ROUTE_LOOP_CIRCUIT));
            setRowEnabled(restartRouteRow, null, GpsSpoofer.isSpoofEnabled() && moves);
        };
        refreshSpoofRows.run();

        live(() -> {
            statusSub.setText(GpsSpoofer.detailedSummary());
            restartRow.setVisibility(GpsSpoofer.needsRestartForLocationSource() ? View.VISIBLE : View.GONE);
        });

        master.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
            GpsSpoofer.setEnabled(this, on);
            refreshSpoofRows.run();
        });

        presetRow.setOnClickListener(v -> choose(
                I18n.tr("Quick route preset", "Routen-Vorlage"),
                presets,
                Math.max(0, GpsSpoofer.presetIndex(this)),
                which -> {
                    GpsSpoofer.applyPreset(this, which);
                    refreshSpoofRows.run();
                }));

        modeRow.setOnClickListener(v -> choose(
                I18n.tr("Route mode", "Routen-Modus"),
                modes,
                GpsSpoofer.routeMode(this),
                which -> {
                    GpsSpoofer.setRouteMode(this, which);
                    refreshSpoofRows.run();
                }));

        centerStartRow.setOnClickListener(v -> {
            if (GpsSpoofer.useMapCenterAsStart(this)) {
                refreshSpoofRows.run();
                Toast.makeText(this,
                        I18n.tr("Start moved to map center", "Start auf Kartenmitte gesetzt"),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                        I18n.tr("Open the map view first so viewport coordinates exist",
                                "Zuerst die Kartenansicht \u00F6ffnen, damit Kartenkoordinaten vorliegen"),
                        Toast.LENGTH_SHORT).show();
            }
        });

        startRow.setOnClickListener(v -> showCoordInputDialog(true, refreshSpoofRows));
        destRow.setOnClickListener(v -> showCoordInputDialog(false, refreshSpoofRows));

        loopRow.setOnClickListener(v -> {
            int cur = 1;
            float r = GpsSpoofer.loopRadiusM();
            for (int i = 0; i < loopRadii.length; i++) {
                if (Math.abs(loopRadii[i] - r) < 50f) { cur = i; break; }
            }
            choose(I18n.tr("Loop circuit radius", "Rundkurs-Radius"), loopLabels, cur, which -> {
                GpsSpoofer.setLoopRadiusM(this, loopRadii[which]);
                refreshSpoofRows.run();
            });
        });

        speedRow.setOnClickListener(v -> {
            int cur = 3;
            float sp = GpsSpoofer.speedKmh();
            for (int i = 0; i < speedValues.length; i++) {
                if (Math.abs(speedValues[i] - sp) < 1.5f) { cur = i; break; }
            }
            choose(I18n.tr("Target speed", "Zielgeschwindigkeit"), speedChoices, cur, which -> {
                if (which == speedValues.length) {
                    showCustomSpeedDialog(refreshSpoofRows);
                } else {
                    GpsSpoofer.setSpeedKmh(this, speedValues[which]);
                    refreshSpoofRows.run();
                }
            });
        });

        tickRow.setOnClickListener(v -> {
            int cur = 1;
            int ms = GpsSpoofer.tickIntervalMs();
            for (int i = 0; i < tickChoices.length; i++) {
                if (tickChoices[i] == ms) { cur = i; break; }
            }
            choose(I18n.tr("GPS update interval", "GPS-Aktualisierungsrate"), tickLabels, cur, which -> {
                GpsSpoofer.setTickIntervalMs(this, tickChoices[which]);
                refreshSpoofRows.run();
            });
        });

        endRow.setOnClickListener(v -> choose(
                I18n.tr("At route end", "Am Routenende"),
                endBehaviors,
                GpsSpoofer.endBehavior(),
                which -> {
                    GpsSpoofer.setEndBehavior(this, which);
                    refreshSpoofRows.run();
                }));

        jitterSw.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
            GpsSpoofer.setSpeedJitter(this, on);
            statusSub.setText(GpsSpoofer.detailedSummary());
        });

        cornerSw.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
            GpsSpoofer.setCornerSlowdown(this, on);
            statusSub.setText(GpsSpoofer.detailedSummary());
        });
    }

    private static String formatCoords(double lat, double lng) {
        return String.format(java.util.Locale.ROOT, "%.5f, %.5f", lat, lng);
    }

    private static String findLoopRadiusLabel(float radiusM, float[] choices, String[] labels) {
        for (int i = 0; i < choices.length; i++) {
            if (Math.abs(choices[i] - radiusM) < 50f) return labels[i];
        }
        return Math.round(radiusM) + " m";
    }

    private static String findTickLabel(int ms, int[] choices, String[] labels) {
        for (int i = 0; i < choices.length; i++) {
            if (choices[i] == ms) return labels[i];
        }
        return ms + " ms";
    }

    private void showCoordInputDialog(boolean isStart, Runnable onSaved) {
        float dp = getResources().getDisplayMetrics().density;
        int pad = Math.round(18 * dp);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, Math.round(12 * dp), pad, 0);

        TextView hint = new TextView(this);
        hint.setText(I18n.tr("Enter coordinates as \"latitude, longitude\":",
                "Koordinaten als \"Breitengrad, L\u00E4ngengrad\" eingeben:"));
        hint.setTextSize(13f);
        hint.setPadding(0, 0, 0, Math.round(8 * dp));
        box.addView(hint);

        android.widget.EditText field = new android.widget.EditText(this);
        field.setSingleLine(true);
        field.setText(isStart
                ? formatCoords(GpsSpoofer.startLat(), GpsSpoofer.startLng())
                : formatCoords(GpsSpoofer.destLat(), GpsSpoofer.destLng()));
        box.addView(field);

        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        new AlertDialog.Builder(this, theme)
                .setTitle(isStart
                        ? I18n.tr("Start coordinates", "Start-Koordinaten")
                        : I18n.tr("Destination coordinates", "Ziel-Koordinaten"))
                .setView(box)
                .setPositiveButton(I18n.save(), (d, w) -> {
                    String raw = field.getText().toString().trim();
                    String[] parts = raw.split("[,;\\s]+");
                    if (parts.length >= 2) {
                        try {
                            double lat = Double.parseDouble(parts[0]);
                            double lng = Double.parseDouble(parts[1]);
                            if (MobileSpeedCameras.isValidNonZeroLatLng(lat, lng)) {
                                if (isStart) GpsSpoofer.setStartCoords(this, lat, lng);
                                else GpsSpoofer.setDestCoords(this, lat, lng);
                                onSaved.run();
                                return;
                            }
                        } catch (NumberFormatException ignored) {}
                    }
                    Toast.makeText(this,
                            I18n.tr("Invalid coordinates", "Ung\u00FCltige Koordinaten"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(I18n.tr("Swap Start \u2194 Dest", "Start \u2194 Ziel"), (d, w) -> {
                    GpsSpoofer.swapStartAndDest(this);
                    onSaved.run();
                })
                .setNegativeButton(I18n.cancel(), null)
                .show();
    }

    private void showCustomSpeedDialog(Runnable onSaved) {
        float dp = getResources().getDisplayMetrics().density;
        int pad = Math.round(18 * dp);
        android.widget.EditText field = new android.widget.EditText(this);
        field.setSingleLine(true);
        field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        field.setText(String.valueOf(Math.round(GpsSpoofer.speedKmh())));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, Math.round(12 * dp), pad, 0);
        box.addView(field);

        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        new AlertDialog.Builder(this, theme)
                .setTitle(I18n.tr("Custom speed (km/h, 0\u2013250)", "Eigenes Tempo (km/h, 0\u2013250)"))
                .setView(box)
                .setPositiveButton(I18n.save(), (d, w) -> {
                    try {
                        float val = Float.parseFloat(field.getText().toString().trim());
                        GpsSpoofer.setSpeedKmh(this, val);
                        onSaved.run();
                    } catch (NumberFormatException ignored) {
                        Toast.makeText(this,
                                I18n.tr("Invalid speed", "Ung\u00FCltiges Tempo"),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(I18n.cancel(), null)
                .show();
    }

    /** "Speed cameras: 42 cameras around you", and Flock cameras' line below it when that patch is in. */
    private String cameraStatus() {
        String out = I18n.tr("Speed cameras: ", "Blitzer: ") + SpeedCameras.status(false);
        if (Shapes.flockCamerasPatched()) out += I18n.tr("\nFlock cameras: ", "\nFlock-Kameras: ") + SpeedCameras.status(true);
        return out;
    }

    /** Runs [update] every second while this screen is open. */
    private void live(Runnable update) {
        Handler h = new Handler(Looper.getMainLooper());
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;
                try {
                    update.run();
                } catch (Throwable t) {
                    android.util.Log.w("UA", "customization status", t);
                }
                h.postDelayed(this, 1000L);
            }
        }, 1000L);
    }

    /** SpeedAlerts' choices, in order. */
    private static final String[] CHIME_LABELS = {"Off", "Past the speed limit", "When the speedometer turns red", "10 mph or 20 km/h over the limit"};
    private static final String[] CHIME_LABELS_DE = {"Aus", "Ab Tempolimit", "Wenn der Tacho rot wird", "10 mph oder 20 km/h \u00FCber dem Limit"};
    private static final String[] IDLE_LABELS = {"Off", "After 15 seconds", "After 30 seconds", "After 1 minute", "After 2 minutes"};
    private static final String[] IDLE_LABELS_DE = {"Aus", "Nach 15 Sekunden", "Nach 30 Sekunden", "Nach 1 Minute", "Nach 2 Minuten"};
    private static final String[] LOW_FPS_LABELS = {"Off", "While navigating", "Everywhere"};
    private static final String[] LOW_FPS_LABELS_DE = {"Aus", "W\u00E4hrend der Navigation", "\u00DCberall"};
    private static final String[] WAKE_LABELS = {"Off", "Back after 30 seconds", "Back after 1 minute", "Back after 2 minutes", "Back after 5 minutes"};
    private static final String[] WAKE_LABELS_DE = {"Aus", "Zur\u00FCck nach 30 Sekunden", "Zur\u00FCck nach 1 Minute", "Zur\u00FCck nach 2 Minuten", "Zur\u00FCck nach 5 Minuten"};
    private static final String[] THEME_LABELS = {"Off", "While navigating", "Everywhere"};
    private static final String[] THEME_LABELS_DE = {"Aus", "W\u00E4hrend der Navigation", "\u00DCberall"};

    private static String[] chimeLabels() { return I18n.isGerman() ? CHIME_LABELS_DE : CHIME_LABELS; }
    private static String[] idleLabels() { return I18n.isGerman() ? IDLE_LABELS_DE : IDLE_LABELS; }
    private static String[] lowFpsLabels() { return I18n.isGerman() ? LOW_FPS_LABELS_DE : LOW_FPS_LABELS; }
    private static String[] wakeLabels() { return I18n.isGerman() ? WAKE_LABELS_DE : WAKE_LABELS; }
    private static String[] themeLabels() { return I18n.isGerman() ? THEME_LABELS_DE : THEME_LABELS; }

    private static String idleSummary(int seconds) {
        String[] labels = idleLabels();
        for (int i = 0; i < PowerSaving.IDLE_CHOICES.length; i++) {
            if (PowerSaving.IDLE_CHOICES[i] == seconds) return labels[i];
        }
        if (seconds > 0) {
            return I18n.isGerman() ? ("Nach " + seconds + " Sekunden") : ("After " + seconds + " seconds");
        }
        return I18n.off();
    }

    private static String wakeSummary(int seconds) {
        String[] labels = wakeLabels();
        for (int i = 1; i < PowerSaving.WAKE_CHOICES.length; i++) {
            if (PowerSaving.WAKE_CHOICES[i] == seconds) {
                if (I18n.isGerman()) {
                    return PowerSaving.WAKE_METERS + " m vor einer Abzweigung, " + labels[i].toLowerCase(java.util.Locale.GERMAN);
                }
                return PowerSaving.WAKE_METERS + " m before a turn, " + labels[i].toLowerCase(java.util.Locale.ROOT);
            }
        }
        if (seconds > 0) {
            return I18n.isGerman()
                    ? (PowerSaving.WAKE_METERS + " m vor einer Abzweigung, zur\u00FCck nach " + seconds + " Sekunden")
                    : (PowerSaving.WAKE_METERS + " m before a turn, back after " + seconds + " seconds");
        }
        return I18n.off();
    }

    private static String lowFpsSummary(int mode) {
        String[] labels = lowFpsLabels();
        if (mode <= 0 || mode >= labels.length) return I18n.off();
        return labels[mode] + I18n.tr(": 15 fps and 30 Hz, as on the power saving screen",
                ": 15 fps und 30 Hz, wie auf dem Energiesparbildschirm");
    }

    /** Power Saving Options: Power saving mode itself, then the options around it. */
    private void buildPowerPage(LinearLayout body) {
        Switch power = new Switch(this);
        power.setChecked(PowerSaving.allPhones(this));
        body.addView(toggleRow(
                I18n.tr("Power saving mode", "Energiesparmodus"),
                I18n.tr("Enables the power saving mode from pixels for all devices",
                        "Aktiviert den Pixel-Energiesparmodus auf allen Ger\u00E4ten"),
                power));
        power.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
            PowerSaving.setAllPhones(this, on);
            // Maps asks whether to offer the feature when it starts
            restartSoon(b);
        });

        Switch unlocked = new Switch(this);
        unlocked.setChecked(PowerSaving.unlocked(this));
        body.addView(toggleRow(
                I18n.tr("Open without locking", "Ohne Sperre \u00F6ffnen"),
                I18n.tr("A button in navigation opens the power saving screen",
                        "Eine Taste in der Navigation \u00F6ffnet den Energiesparbildschirm"),
                unlocked));
        // no restart: the navigation ticker adds and removes the button live
        unlocked.setOnCheckedChangeListener((CompoundButton b, boolean on) -> PowerSaving.setUnlocked(this, on));

        String[] idleLabels = idleLabels();
        LinearLayout idleRow = rowBase(
                I18n.tr("Auto-switch when idle", "Automatisch bei Inaktivit\u00E4t"),
                idleSummary(PowerSaving.idleSeconds(this)));
        TextView idleSub = (TextView) ((LinearLayout) idleRow.getChildAt(0)).getChildAt(1);
        idleRow.setOnClickListener(v -> {
            int current = 0;
            for (int i = 0; i < PowerSaving.IDLE_CHOICES.length; i++) {
                if (PowerSaving.IDLE_CHOICES[i] == PowerSaving.idleSeconds(this)) current = i;
            }
            choose(I18n.tr("Auto-switch when idle", "Automatisch bei Inaktivit\u00E4t"), idleLabels, current, which -> {
                // read on every navigation tick, so no restart
                PowerSaving.setIdleSeconds(this, PowerSaving.IDLE_CHOICES[which]);
                idleSub.setText(idleLabels[which]);
            });
        });
        body.addView(idleRow);

        String[] wakeLabels = wakeLabels();
        LinearLayout wakeRow = rowBase(
                I18n.tr("Normal screen near turns", "Normale Ansicht vor Abzweigungen"),
                wakeSummary(PowerSaving.wakeSeconds(this)));
        TextView wakeSub = (TextView) ((LinearLayout) wakeRow.getChildAt(0)).getChildAt(1);
        wakeRow.setOnClickListener(v -> {
            int current = 0;
            for (int i = 0; i < PowerSaving.WAKE_CHOICES.length; i++) {
                if (PowerSaving.WAKE_CHOICES[i] == PowerSaving.wakeSeconds(this)) current = i;
            }
            choose(I18n.tr("Normal screen near turns", "Normale Ansicht vor Abzweigungen"), wakeLabels, current, which -> {
                // read for every navigation update, so no restart
                PowerSaving.setWakeSeconds(this, PowerSaving.WAKE_CHOICES[which]);
                wakeSub.setText(wakeSummary(PowerSaving.WAKE_CHOICES[which]));
            });
        });
        body.addView(wakeRow);

        Switch speedo = new Switch(this);
        speedo.setChecked(PowerSaving.speedometer(this));
        body.addView(toggleRow(
                I18n.tr("Speedometer", "Tachometer"),
                I18n.tr("Your speed and the speed limit on the power saving screen",
                        "Eigene Geschwindigkeit und Tempolimit auf dem Energiesparbildschirm"),
                speedo));
        // read each time the power saving screen opens, so no restart
        speedo.setOnCheckedChangeListener((CompoundButton b, boolean on) -> PowerSaving.setSpeedometer(this, on));

        String[] fpsLabels = lowFpsLabels();
        LinearLayout fpsRow = rowBase(
                I18n.tr("Lower frame rate", "Niedrigere Bildrate"),
                lowFpsSummary(PowerSaving.lowFps(this)));
        fpsRow.setOnClickListener(v -> choose(
                I18n.tr("Lower frame rate", "Niedrigere Bildrate"), fpsLabels,
                PowerSaving.lowFps(this), which -> {
                    if (which == PowerSaving.lowFps(this)) return;
                    PowerSaving.setLowFps(this, which);
                    // the window's rate is set when Maps starts
                    restartSoon(v);
                }));
        body.addView(fpsRow);

        String[] themeLabels = themeLabels();
        LinearLayout themeRow = rowBase(
                I18n.tr("Power saving theme", "Energiespar-Design"),
                themeSummary(PowerSaving.theme(this)));
        themeRow.setOnClickListener(v -> choose(
                I18n.tr("Power saving theme", "Energiespar-Design"), themeLabels,
                PowerSaving.theme(this), which -> {
                    if (which == PowerSaving.theme(this)) return;
                    PowerSaving.setTheme(this, which);
                    // the map picks its style when it is built
                    restartSoon(v);
                }));
        body.addView(themeRow);
    }

    private static String themeSummary(int mode) {
        if (mode == PowerSaving.THEME_NAV) {
            return I18n.tr("While navigating: the power saving screen's black map",
                    "W\u00E4hrend der Navigation: schwarze Karte des Energiesparbildschirms");
        }
        if (mode == PowerSaving.THEME_ALL) {
            return I18n.tr("Everywhere: the power saving screen's black map, roads only, no place names",
                    "\u00DCberall: schwarze Karte, nur Stra\u00DFen, ohne Ortsnamen");
        }
        return I18n.off();
    }

    private interface Choice { void chosen(int which); }

    /** A single-choice dialog in Maps' theme, as the Location source row uses. */
    private void showCustomPinIconCategories(Runnable onChanged) {
        int style = MobileSpeedCameras.iconStyle(this);
        boolean hasCustom = MobileSpeedCameras.hasCustomIcons(this);
        String[] slotLabels = MobileSpeedCameras.iconSlotLabels();
        int n = slotLabels.length;
        String[] items = new String[hasCustom ? n + 1 : n];
        for (int i = 0; i < n; i++) {
            String ov = MobileSpeedCameras.customIcon(this, i);
            String glyph = ov.isEmpty() ? MobileSpeedCameras.presetEmojiForSlot(style, i) : ov;
            items[i] = glyph + "   " + slotLabels[i] + (ov.isEmpty() ? "" : I18n.tr(" (custom)", " (benutzerdefiniert)"));
        }
        if (hasCustom) {
            items[n] = I18n.tr("Reset all icons to preset", "Alle Symbole auf Standard zur\u00FCcksetzen");
        }
        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        new AlertDialog.Builder(this, theme)
                .setTitle(I18n.tr("Customize pin icons", "Pin-Symbole anpassen"))
                .setItems(items, (d, which) -> {
                    if (hasCustom && which == n) {
                        MobileSpeedCameras.clearCustomIcons(this);
                        onChanged.run();
                    } else {
                        showCustomPinIconPicker(which, onChanged);
                    }
                })
                .setNegativeButton(I18n.close(), null)
                .show();
    }

    private void showCustomPinIconPicker(int slot, Runnable onChanged) {
        float dp = getResources().getDisplayMetrics().density;
        int pad = Math.round(18 * dp);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, Math.round(12 * dp), pad, 0);

        TextView hint = new TextView(this);
        hint.setText(I18n.tr(
                "Type or paste any symbol or emoji from your keyboard, or tap a suggestion:",
                "Beliebiges Symbol oder Emoji eingeben/einf\u00FCgen oder einen Vorschlag antippen:"));
        hint.setTextSize(13f);
        hint.setPadding(0, 0, 0, Math.round(10 * dp));
        box.addView(hint);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.EditText field = new android.widget.EditText(this);
        field.setSingleLine(true);
        field.setTextSize(24f);
        field.setGravity(android.view.Gravity.CENTER);
        field.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(16)});
        String preset = MobileSpeedCameras.presetEmojiForSlot(MobileSpeedCameras.iconStyle(this), slot);
        String current = MobileSpeedCameras.customIcon(this, slot);
        field.setText(current.isEmpty() ? preset : current);
        row.addView(field, new LinearLayout.LayoutParams(Math.round(64 * dp), -2));

        String[] suggestions = {
                "\u26A1", "\uD83D\uDCF8", "\uD83C\uDFA5", "\uD83D\uDCF9", "\uD83D\uDD2D",
                "\uD83D\uDEA6", "\uD83D\uDEA5", "\uD83D\uDEA8", "\uD83D\uDE90", "\uD83D\uDE9A", "\uD83D\uDCE6",
                "\uD83D\uDCCF", "\u23F1\uFE0F", "\u23F3", "\u2194\uFE0F",
                "\uD83D\uDE93", "\uD83D\uDC6E", "\uD83D\uDEE1\uFE0F",
                "\uD83D\uDCE1", "\uD83D\uDD0D", "\uD83D\uDD0E", "\uD83D\uDC41\uFE0F",
                "\uD83D\uDD3A", "\uD83D\uDD36", "\uD83D\uDD37", "\u2757", "\u26A0\uFE0F", "\u270B",
                "\uD83D\uDFE0", "\uD83D\uDFE1", "\uD83D\uDFE2", "\uD83D\uDD35", "\uD83D\uDFE3", "\uD83D\uDFE7",
        };
        android.widget.HorizontalScrollView scroll = new android.widget.HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout picks = new LinearLayout(this);
        for (String sym : suggestions) {
            TextView t = new TextView(this);
            t.setText(sym);
            t.setTextSize(22f);
            t.setGravity(android.view.Gravity.CENTER);
            t.setPadding(Math.round(7 * dp), Math.round(6 * dp), Math.round(7 * dp), Math.round(6 * dp));
            t.setOnClickListener(v -> field.setText(sym));
            picks.addView(t);
        }
        scroll.addView(picks);
        row.addView(scroll, new LinearLayout.LayoutParams(0, -2, 1f));
        box.addView(row);

        int theme = dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
        new AlertDialog.Builder(this, theme)
                .setTitle(MobileSpeedCameras.iconSlotLabels()[slot])
                .setView(box)
                .setPositiveButton(I18n.save(), (d, w) -> {
                    String g = SavedPlaces.firstGrapheme(field.getText().toString().trim());
                    MobileSpeedCameras.setCustomIcon(this, slot, g.equals(preset) ? "" : g);
                    onChanged.run();
                })
                .setNeutralButton(I18n.tr("Use preset", "Standard nutzen"), (d, w) -> {
                    MobileSpeedCameras.setCustomIcon(this, slot, "");
                    onChanged.run();
                })
                .setNegativeButton(I18n.cancel(), null)
                .show();
    }

    private void choose(String title, String[] labels, int checked, Choice then) {
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(title)
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    d.dismiss();
                    then.chosen(which);
                })
                .setNegativeButton(I18n.cancel(), null)
                .show();
    }

    private interface Mask { void chosen(int mask); }

    /** A tick-list dialog in Maps' theme: bit i of [mask] is [labels][i]; OK hands the new mask on. */
    private void chooseMany(String title, String[] labels, int mask, Mask then) {
        boolean[] checked = new boolean[labels.length];
        for (int i = 0; i < labels.length; i++) checked[i] = (mask & (1 << i)) != 0;
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(title)
                .setMultiChoiceItems(labels, checked, (d, which, on) -> checked[which] = on)
                .setPositiveButton(I18n.ok(), (d, w) -> {
                    int out = 0;
                    for (int i = 0; i < checked.length; i++) if (checked[i]) out |= 1 << i;
                    then.chosen(out);
                })
                .setNegativeButton(I18n.cancel(), null)
                .show();
    }

    /** Single-choice list whose unavailable entries (a location source that cannot answer) are
     *  greyed out and unselectable. */
    private static final class ChoiceAdapter extends android.widget.ArrayAdapter<String> {
        private final boolean[] available; private final int on, off;
        ChoiceAdapter(android.content.Context c, String[] items, boolean[] available, int on, int off) {
            super(c, android.R.layout.simple_list_item_single_choice, items);
            this.available = available; this.on = on; this.off = off;
        }
        @Override public boolean isEnabled(int position) { return available[position]; }
        @Override public boolean areAllItemsEnabled() {
            for (boolean a : available) if (!a) return false;
            return true;
        }
        @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
            View row = super.getView(position, convertView, parent);
            boolean enabled = isEnabled(position);
            row.setEnabled(enabled);
            if (row instanceof TextView) ((TextView) row).setTextColor(enabled ? on : off);
            return row;
        }
    }

    private void restartSoon(View v) {
        Toast.makeText(this, I18n.restarting(), Toast.LENGTH_SHORT).show();
        v.postDelayed(() -> Shapes.restart(this), 600);
    }

    /** [title 16 sp / summary 14 sp] -- the Settings row, text only. */
    private String playingMediaSummary(boolean declared) {
        if (!declared) return I18n.tr("Not on a root mount install", "Bei Root-Mount-Installation nicht verf\u00FCgbar");
        return PlayingMedia.allowed(this) ? I18n.on() : I18n.tr("Needs notification access", "Benachrichtigungszugriff erforderlich");
    }

    private void sectionHeader(LinearLayout body, String label, boolean withDivider) {
        if (withDivider && body.getChildCount() > 0) {
            View div = new View(this);
            div.setBackgroundColor(dividerColor());
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
            dlp.setMargins(0, dp(8), 0, dp(4));
            body.addView(div, dlp);
        }
        TextView h = new TextView(this);
        h.setText(label);
        h.setTextColor(accent());
        h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        h.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        h.setPadding(dp(20), dp(14), dp(20), dp(4));
        body.addView(h);
    }

    private void setRowEnabled(View row, Switch sw, boolean enabled) {
        row.setEnabled(enabled);
        row.setAlpha(enabled ? 1f : 0.42f);
        if (sw != null) sw.setEnabled(enabled);
    }

    private void applyRipple(View v, boolean borderless) {
        try {
            TypedValue tv = new TypedValue();
            int attr = borderless ? android.R.attr.selectableItemBackgroundBorderless : android.R.attr.selectableItemBackground;
            if (getTheme().resolveAttribute(attr, tv, true) && tv.resourceId != 0) {
                v.setBackgroundResource(tv.resourceId);
            }
        } catch (Throwable ignored) {}
    }

    private void styleSwitch(Switch sw) {
        try {
            int[][] states = new int[][] {
                    new int[] { android.R.attr.state_checked },
                    new int[] {}
            };
            int thumbOn = dark ? 0xFF062E6F : 0xFFFFFFFF;
            int thumbOff = dark ? 0xFF8E918F : 0xFFFFFFFF;
            int trackOn = dark ? 0xFFA8C7FA : 0xFF0B57D0;
            int trackOff = dark ? 0xFF444746 : 0xFFBDC1C6;
            sw.setThumbTintList(new android.content.res.ColorStateList(states, new int[] { thumbOn, thumbOff }));
            sw.setTrackTintList(new android.content.res.ColorStateList(states, new int[] { trackOn, trackOff }));
        } catch (Throwable ignored) {}
    }

    private LinearLayout rowBase(String label, String sub) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(20), dp(12), dp(20), dp(12));
        r.setMinimumHeight(dp(60));
        applyRipple(r, false);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(text());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setLineSpacing(0f, 1.15f);
        col.addView(tv);
        if (sub != null) {
            TextView s = new TextView(this);
            s.setText(sub);
            s.setTextColor(summary());
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            s.setLineSpacing(0f, 1.24f);
            s.setPadding(0, dp(2), 0, 0);
            col.addView(s);
        }
        r.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        return r;
    }

    private View row(String label, String sub) { return rowBase(label, sub); }

    private View toggleRow(String label, String sub, Switch sw) {
        styleSwitch(sw);
        LinearLayout r = rowBase(label, sub);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(dp(16));
        r.addView(sw, lp);
        r.setOnClickListener(v -> { if (sw.isEnabled()) sw.toggle(); });
        return r;
    }

    private int dp(int v) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()); }

    /**
     * The account sheet's "Customization" row: opens this screen and leaves the sheet open
     * behind it (when Keep account sheet open is applied; otherwise the flag is unread).
     * The row builder hands over its Activity, because the sheet calls row listeners with
     * a null View.
     */
    public static final class Open implements View.OnClickListener {
        private final android.content.Context context;

        public Open(android.content.Context context) { this.context = context; }

        @Override
        public void onClick(View v) {
            Shapes.SKIP_DISMISS = true;
            context.startActivity(Screens.intent(context, CustomizationActivity.class));
        }
    }

    /** The Power Saving Options row on the account sheet: this screen's power page, the sheet left open behind it. */
    public static final class OpenPower implements View.OnClickListener {
        private final android.content.Context context;

        public OpenPower(android.content.Context context) { this.context = context; }

        @Override
        public void onClick(View v) {
            Shapes.SKIP_DISMISS = true;
            context.startActivity(Screens.intent(context, CustomizationActivity.class).putExtra(EXTRA_PAGE, PAGE_POWER));
        }
    }

    /** The Waze & external data source row on the account sheet: this screen's Waze page, the sheet left open behind it. */
    public static final class OpenWaze implements View.OnClickListener {
        private final android.content.Context context;

        public OpenWaze(android.content.Context context) { this.context = context; }

        @Override
        public void onClick(View v) {
            Shapes.SKIP_DISMISS = true;
            context.startActivity(Screens.intent(context, CustomizationActivity.class).putExtra(EXTRA_PAGE, PAGE_WAZE));
        }
    }

    /**
     * The Power Saving Options row's icon: Android's battery saver, a battery outline with a
     * plus, cut out of Maps' own solid battery (gs_battery_full_fill1) so it is tinted like the
     * sheet's other icons, in every theme.
     */
    public static android.graphics.drawable.Drawable powerRowIcon(android.graphics.drawable.Drawable battery) {
        return battery == null ? null : new BatterySaverIcon(battery);
    }

    /** [battery] seen through a stencil on Maps' 24 x 24 icon grid: its walls, and a plus inside. */
    static final class BatterySaverIcon extends android.graphics.drawable.DrawableWrapper {
        private final android.graphics.Path stencil = new android.graphics.Path(), scaled = new android.graphics.Path();
        private final android.graphics.Matrix matrix = new android.graphics.Matrix();

        BatterySaverIcon(android.graphics.drawable.Drawable battery) {
            super(battery);
            stencil.setFillType(android.graphics.Path.FillType.EVEN_ODD);
            stencil.addRect(-1, -1, 25, 25, android.graphics.Path.Direction.CW);
            // The battery's inside, as Maps' empty battery (gs_battery_0_bar) has it ...
            stencil.addRect(9, 6, 15, 20, android.graphics.Path.Direction.CW);
            // ... with a plus in its middle, clear of the walls.
            float cx = 12, cy = 13, a = 2.2f, t = 0.9f;
            stencil.moveTo(cx - t, cy - a);
            stencil.lineTo(cx + t, cy - a);
            stencil.lineTo(cx + t, cy - t);
            stencil.lineTo(cx + a, cy - t);
            stencil.lineTo(cx + a, cy + t);
            stencil.lineTo(cx + t, cy + t);
            stencil.lineTo(cx + t, cy + a);
            stencil.lineTo(cx - t, cy + a);
            stencil.lineTo(cx - t, cy + t);
            stencil.lineTo(cx - a, cy + t);
            stencil.lineTo(cx - a, cy - t);
            stencil.lineTo(cx - t, cy - t);
            stencil.close();
        }

        @Override
        public void draw(android.graphics.Canvas c) {
            android.graphics.Rect b = getBounds();
            if (b.isEmpty()) return;
            matrix.setScale(b.width() / 24f, b.height() / 24f);
            matrix.postTranslate(b.left, b.top);
            stencil.transform(matrix, scaled);
            int saved = c.save();
            c.clipPath(scaled);
            super.draw(c);
            c.restoreToCount(saved);
        }
    }
}
