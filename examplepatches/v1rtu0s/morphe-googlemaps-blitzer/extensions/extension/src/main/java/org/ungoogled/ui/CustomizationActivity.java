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
    static final String PAGE_POWER = "power", PAGE_WAZE = "waze", PAGE_UI = "ui", PAGE_HIDE = "hide", PAGE_MISC = "misc";

    private static String title(String page) {
        if (PAGE_POWER.equals(page)) return "Power Saving Options";
        if (PAGE_WAZE.equals(page)) return "Speed Traps & External Alerts";
        if (PAGE_UI.equals(page)) return "Appearance & Display";
        if (PAGE_HIDE.equals(page)) return "Hide Clutter & Telemetry";
        if (PAGE_MISC.equals(page)) return "Navigation & System";
        return "Customization";
    }
    private boolean dark, black;
    private TextView proxySub;
    private TextView playingMediaSub;

    private String proxySummary() {
        String effective = Shapes.proxy(this);
        return effective.isEmpty() ? "Off" : effective;
    }

    @Override protected void onResume() {
        super.onResume();
        if (Shapes.mobileSpeedCamerasPatched()) {
            MobileSpeedCameras.stopDebugNav();
        }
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
        close.setContentDescription("Close");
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
        else buildMainPage(body);

        ScrollView sv = new ScrollView(this);
        sv.addView(body);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
    }

    /** The main list: one row a section, each opening its own page, shown when any of its patches is present. */
    private void buildMainPage(LinearLayout body) {
        section(body, PAGE_UI, names(
                Shapes.rectShapesPatched(), "Rectangle Shapes",
                Shapes.blackThemePatched(), "Black theme",
                Shapes.lightMapPatched(), "Light map",
                Shapes.highRefreshPatched(), "120 refresh rate"));
        section(body, PAGE_HIDE, names(
                Shapes.hideAdsPatched(), "Sponsored content",
                Shapes.hideExplorePatched(), "Explore sheet",
                Shapes.hideTabsPatched(), "Bottom tabs",
                Shapes.hideDirectoryPatched(), "Suggestions",
                Shapes.hideAiPatched(), "AI"));
        section(body, PAGE_MISC, names(
                Shapes.navZoomPatched(), "Zoom controls in navigation",
                Shapes.betterOfflinePatched(), "Better offline maps",
                Shapes.locationSourcePatched(), "Location source",
                Shapes.mapRegionPatched(), "Map region",
                Shapes.proxyPatched(), "Proxy",
                Shapes.playingMediaPatched(), "Follow playing media",
                Shapes.anyMediaPatched(), "Media apps in navigation"));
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
            body.addView(toggleRow("Rectangle shapes", "Replace circular buttons and pills with crisp rounded rectangles", rect));
            rect.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.blackThemePatched()) {
            Switch black = new Switch(this);
            black.setChecked(Shapes.blackEnabled(this));
            body.addView(toggleRow("Pure black theme", "Use true AMOLED black for menus and sheets (choosing a theme in Maps settings turns this off)", black));
            black.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setBlackEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.lightMapPatched()) {
            Switch light = new Switch(this);
            light.setChecked(Shapes.lightMapEnabled(this));
            body.addView(toggleRow("Always light map", "Keep the map canvas bright even when dark mode is enabled", light));
            light.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setLightMapEnabled(this, on);
                // the map picks its style when it is created
                restartSoon(b);
            });
        }

        if (Shapes.highRefreshPatched()) {
            Switch hz = new Switch(this);
            hz.setChecked(Shapes.highRefreshEnabled(this));
            body.addView(toggleRow("120 Hz refresh rate", "Unlock smoother map panning and navigation on high-refresh displays", hz));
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
            body.addView(toggleRow("Hide sponsored content", "Remove promoted pins and sponsored search results", ads));
            ads.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideAdsEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideExplorePatched()) {
            Switch explore = new Switch(this);
            explore.setChecked(Shapes.hideExploreEnabled(this));
            body.addView(toggleRow("Hide Explore sheet", "Remove the bottom discovery drawer on the home map", explore));
            explore.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideExploreEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideTabsPatched()) {
            Switch tabs = new Switch(this);
            tabs.setChecked(Shapes.hideTabsEnabled(this));
            body.addView(toggleRow("Hide bottom tabs", "Remove the Explore, You, and Contribute navigation bar", tabs));
            tabs.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setHideTabsEnabled(this, on);
                restartSoon(b);
            });
        }

        if (Shapes.hideDirectoryPatched()) {
            Switch directory = new Switch(this);
            directory.setChecked(Shapes.hideDirectoryEnabled(this));
            body.addView(toggleRow("Hide place suggestions", "Hide the nearby business carousel inside place cards", directory));
            // read each time a place sheet opens, so no restart
            directory.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setHideDirectoryEnabled(this, on));
        }

        if (Shapes.hideAiPatched()) {
            Switch ai = new Switch(this);
            ai.setChecked(Shapes.hideAiEnabled(this));
            body.addView(toggleRow("Hide AI summaries", "Hide Gemini review summaries and \"Know before you go\" cards", ai));
            // read each time a place sheet opens, so no restart
            ai.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setHideAiEnabled(this, on));
        }
    }

    /** Misc Features. */
    private void buildMiscPage(LinearLayout body) {
        if (Shapes.navZoomPatched()) {
            Switch navz = new Switch(this);
            navz.setChecked(Shapes.navZoomEnabled(this));
            body.addView(toggleRow("Zoom controls in navigation", "Show on-screen + / − zoom buttons during turn-by-turn guidance", navz));
            navz.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
                Shapes.setNavZoomEnabled(this, on);
                // no restart: the navigation ticker adds and removes the tiles live
            });
        }

        if (Shapes.betterOfflinePatched()) {
            Switch offline = new Switch(this);
            offline.setChecked(Shapes.betterOfflineEnabled(this));
            body.addView(toggleRow("Better offline maps", "Allow larger custom download areas in the offline map picker", offline));
            // read live by the picker, so no restart
            offline.setOnCheckedChangeListener((CompoundButton b, boolean on) -> Shapes.setBetterOfflineEnabled(this, on));
        }

        if (Shapes.locationSourcePatched()) {
            // OsmAnd-style single choice. Every source is always listed; the two Play services ones
            // are greyed out and unselectable while they cannot answer. com.google.android.gms is
            // Google's or original microG; app.revanced.android.gms is microG-RE (issue #76).
            final String[] sources = {Shapes.SOURCE_ANDROID, Shapes.SOURCE_GOOGLE, Shapes.SOURCE_MICROG};
            final String[] options = {"Android location API", "Google Play Services or microG", "microG-RE"};
            final boolean[] usable = new boolean[sources.length];
            for (int i = 0; i < sources.length; i++) usable[i] = Shapes.locationSourceUsable(this, sources[i]);
            final int inUse = java.util.Arrays.asList(sources).indexOf(Shapes.locationSourceInUse(this));
            View locRow = row("Location source", options[inUse]);
            locRow.setOnClickListener(v -> {
                ChoiceAdapter adapter = new ChoiceAdapter(this, options, usable, text(), dark ? 0xFF6B6B6B : 0xFFB0B0B0);
                new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                        .setTitle("Location source")
                        .setSingleChoiceItems(adapter, inUse, (d, which) -> {
                            d.dismiss();
                            if (which == inUse) return;
                            Shapes.setLocationSource(this, sources[which]);
                            restartSoon(v);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
            body.addView(locRow);
        }

        if (Shapes.mapRegionPatched()) {
            // Every country with a name in the phone's language, "Automatic" (Maps' own) first.
            String[] codes = java.util.Locale.getISOCountries();
            String[][] byName = new String[codes.length][];
            for (int i = 0; i < codes.length; i++) byName[i] = new String[] {new java.util.Locale("", codes[i]).getDisplayCountry(), codes[i]};
            java.util.Arrays.sort(byName, (x, y) -> java.text.Collator.getInstance().compare(x[0], y[0]));
            final String[] regions = new String[codes.length + 1], labels = new String[codes.length + 1];
            regions[0] = "";
            labels[0] = "Automatic";
            for (int i = 0; i < byName.length; i++) { labels[i + 1] = byName[i][0]; regions[i + 1] = byName[i][1]; }
            final int current = Math.max(0, java.util.Arrays.asList(regions).indexOf(Shapes.mapRegion(this)));
            View regionRow = row("Map region", current == 0 ? "Automatic (your SIM's country)" : labels[current]);
            regionRow.setOnClickListener(v -> choose("Map region", labels, current, which -> {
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
            LinearLayout mediaRow = rowBase("Follow playing media", playingMediaSummary(declared));
            playingMediaSub = (TextView) ((LinearLayout) mediaRow.getChildAt(0)).getChildAt(1);
            if (declared) mediaRow.setOnClickListener(v -> PlayingMedia.requestAccess(this,
                    dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert));
            body.addView(mediaRow);
        }

        if (Shapes.anyMediaPatched()) {
            // The row of other apps in navigation's media panel shows about five (issue #78).
            LinearLayout appsRow = rowBase("Media apps in navigation", mediaAppsSummary());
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
                chooseMany("Media apps in navigation", labels, mask, out -> {
                    java.util.List<String> picked = new java.util.ArrayList<>();
                    for (int i = 0; i < apps.size(); i++) if ((out & (1 << i)) != 0) picked.add(apps.get(i));
                    // read when navigation starts, so no restart
                    MediaApps.setChosen(this, picked);
                    appsSub.setText(mediaAppsSummary());
                });
            });
            body.addView(appsRow);
        }
    }

    private String mediaAppsSummary() {
        java.util.List<String> chosen = MediaApps.chosen(this);
        if (chosen.isEmpty()) return "All, the one playing first";
        java.util.List<String> names = new java.util.ArrayList<>();
        for (String p : chosen) names.add(MediaApps.label(this, p));
        if (names.size() <= 3) return String.join(", ", names);
        return String.join(", ", names.subList(0, 2)) + " & " + (names.size() - 2) + " more";
    }

    /** Speed traps, speeding alerts, OSM cameras & Waze bridge — grouped cleanly with Material 3 headers. */
    private void buildWazePage(LinearLayout body) {
        if (Shapes.mobileSpeedCamerasPatched()) {
            sectionHeader(body, "Live speed traps", false);

            final boolean initOn = MobileSpeedCameras.enabled(this);
            Switch mobileApi = new Switch(this);
            mobileApi.setChecked(initOn);
            body.addView(toggleRow("Enable live speed traps",
                    "Show mobile speed traps, enforcement trailers, and fixed cameras on the map and while navigating",
                    mobileApi));

            Switch mobileMap = new Switch(this);
            mobileMap.setChecked(MobileSpeedCameras.onMap(this));
            View mobileMapRow = toggleRow("Show traps on map",
                    "Display speed trap pins on the map and load new regions automatically as you pan",
                    mobileMap);
            body.addView(mobileMapRow);

            LinearLayout renderModeRow = rowBase("Map marker rendering",
                    MobileSpeedCameras.RENDER_MODE_LABELS[MobileSpeedCameras.renderMode(this)]);
            TextView renderModeSub = (TextView) ((LinearLayout) renderModeRow.getChildAt(0)).getChildAt(1);
            renderModeRow.setOnClickListener(v -> choose("Map marker rendering", MobileSpeedCameras.RENDER_MODE_LABELS,
                    MobileSpeedCameras.renderMode(this), which -> {
                        MobileSpeedCameras.setRenderMode(this, which);
                        renderModeSub.setText(MobileSpeedCameras.RENDER_MODE_LABELS[which]);
                    }));
            body.addView(renderModeRow);

            LinearLayout markerSizeRow = rowBase("Marker size & labels",
                    MobileSpeedCameras.MARKER_SIZE_LABELS[MobileSpeedCameras.markerSize(this)]);
            TextView markerSizeSub = (TextView) ((LinearLayout) markerSizeRow.getChildAt(0)).getChildAt(1);
            markerSizeRow.setOnClickListener(v -> choose("Marker size & labels", MobileSpeedCameras.MARKER_SIZE_LABELS,
                    MobileSpeedCameras.markerSize(this), which -> {
                        MobileSpeedCameras.setMarkerSize(this, which);
                        markerSizeSub.setText(MobileSpeedCameras.MARKER_SIZE_LABELS[which]);
                    }));
            body.addView(markerSizeRow);

            LinearLayout iconStyleRow = rowBase("Marker icon style",
                    MobileSpeedCameras.ICON_STYLE_LABELS[MobileSpeedCameras.iconStyle(this)]);
            TextView iconStyleSub = (TextView) ((LinearLayout) iconStyleRow.getChildAt(0)).getChildAt(1);
            iconStyleRow.setOnClickListener(v -> choose("Marker icon style", MobileSpeedCameras.ICON_STYLE_LABELS,
                    MobileSpeedCameras.iconStyle(this), which -> {
                        MobileSpeedCameras.setIconStyle(this, which);
                        iconStyleSub.setText(MobileSpeedCameras.ICON_STYLE_LABELS[which]);
                    }));
            body.addView(iconStyleRow);

            Switch mobileMapBtn = new Switch(this);
            mobileMapBtn.setChecked(MobileSpeedCameras.mapButton(this));
            View mobileMapBtnRow = toggleRow("Watcher button on map",
                    "Floating radar button to toggle background Watcher Mode (wakes screen when approaching a trap) and scan nearby",
                    mobileMapBtn);
            body.addView(mobileMapBtnRow);

            Switch mobileNav = new Switch(this);
            mobileNav.setChecked(MobileSpeedCameras.onNav(this));
            View mobileNavRow = toggleRow("Navigation alerts",
                    "Show the warning banner, distance bar, and sound for traps ahead on your route; ignores parallel roads",
                    mobileNav);
            body.addView(mobileNavRow);

            LinearLayout soundRow = rowBase("Alert sound",
                    Chime.MOBILE_SOUND_LABELS[MobileSpeedCameras.mobileSound(this)]);
            TextView soundSub = (TextView) ((LinearLayout) soundRow.getChildAt(0)).getChildAt(1);
            soundRow.setOnClickListener(v -> {
                Chime.warmUpVoice(this);
                choose("Alert sound", Chime.MOBILE_SOUND_LABELS,
                        MobileSpeedCameras.mobileSound(this), which -> {
                            MobileSpeedCameras.setMobileSound(this, which);
                            soundSub.setText(Chime.MOBILE_SOUND_LABELS[which]);
                            Chime.previewMobileSound(which);
                            if (which != Chime.SOUND_SILENT) {
                                android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
                                if (am != null && am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) == 0) {
                                    Toast.makeText(this, "Media volume is 0 — turn up volume to hear alerts", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            });
            body.addView(soundRow);

            Switch mobileAaAlerts = new Switch(this);
            mobileAaAlerts.setChecked(MobileSpeedCameras.aaAlerts(this));
            View mobileAaAlertsRow = toggleRow("Android Auto alert cards",
                    "Send silent car-screen banner alerts on approaching traps during background Watcher mode (keeps chime/voice audio)",
                    mobileAaAlerts);
            body.addView(mobileAaAlertsRow);

            View testAaRow = rowBase("Test Android Auto alert",
                    "Play alert sound and post a sample speed trap card to test on your head unit");
            testAaRow.setOnClickListener(v -> {
                if (android.os.Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 701);
                    Toast.makeText(this, "Allow notifications so alerts can appear on Android Auto", Toast.LENGTH_LONG).show();
                    return;
                }
                if (MobileSpeedCameras.mobileSound(this) != Chime.SOUND_SILENT) {
                    android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
                    if (am != null && am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) == 0) {
                        Toast.makeText(this, "Media volume is 0 — turn up volume to hear alerts", Toast.LENGTH_SHORT).show();
                    }
                }
                boolean ok = MobileSpeedCameras.triggerTestAaAlert(this);
                Toast.makeText(this,
                        ok ? "Sample Android Auto alert sent" : "Could not post alert notification",
                        Toast.LENGTH_SHORT).show();
            });
            body.addView(testAaRow);

            Switch mobileBatterySaver = new Switch(this);
            mobileBatterySaver.setChecked(MobileSpeedCameras.batterySaver(this));
            View mobileBatterySaverRow = toggleRow("Battery saver",
                    "Auto-pauses parked Watcher after 25 min, skips extra map lookups, relaxes cruise GPS, and caps overlay refresh (screen-wake stays on)",
                    mobileBatterySaver);
            body.addView(mobileBatterySaverRow);

            sectionHeader(body, "Sources & filtering", true);

            LinearLayout sourceRow = rowBase("Data sources",
                    MobileSpeedCameras.SOURCE_LABELS[MobileSpeedCameras.sourceMode(this)]);
            TextView sourceSub = (TextView) ((LinearLayout) sourceRow.getChildAt(0)).getChildAt(1);
            sourceRow.setOnClickListener(v -> choose("Data sources", MobileSpeedCameras.SOURCE_LABELS,
                    MobileSpeedCameras.sourceMode(this), which -> {
                        MobileSpeedCameras.setSourceMode(this, which);
                        sourceSub.setText(MobileSpeedCameras.SOURCE_LABELS[which]);
                    }));
            body.addView(sourceRow);

            LinearLayout profileRow = rowBase("Refresh frequency",
                    MobileSpeedCameras.PROFILE_LABELS[MobileSpeedCameras.profile(this)]);
            TextView profileSub = (TextView) ((LinearLayout) profileRow.getChildAt(0)).getChildAt(1);
            profileRow.setOnClickListener(v -> choose("Refresh frequency", MobileSpeedCameras.PROFILE_LABELS,
                    MobileSpeedCameras.profile(this), which -> {
                        MobileSpeedCameras.setProfile(this, which);
                        profileSub.setText(MobileSpeedCameras.PROFILE_LABELS[which]);
                    }));
            body.addView(profileRow);

            LinearLayout confRow = rowBase("Minimum confirmations",
                    MobileSpeedCameras.CONFIRM_LABELS[MobileSpeedCameras.minConfirmsIdx(this)]);
            TextView confSub = (TextView) ((LinearLayout) confRow.getChildAt(0)).getChildAt(1);
            confRow.setOnClickListener(v -> choose("Minimum confirmations", MobileSpeedCameras.CONFIRM_LABELS,
                    MobileSpeedCameras.minConfirmsIdx(this), which -> {
                        MobileSpeedCameras.setMinConfirmsIdx(this, which);
                        confSub.setText(MobileSpeedCameras.CONFIRM_LABELS[which]);
                    }));
            body.addView(confRow);

            Switch mobileRedLight = new Switch(this);
            mobileRedLight.setChecked(MobileSpeedCameras.filterRedLight(this));
            View mobileRedLightRow = toggleRow("Hide red-light cameras",
                    "Exclude red-light traps from map pins and approach warnings",
                    mobileRedLight);
            body.addView(mobileRedLightRow);

            Switch mobilePolice = new Switch(this);
            mobilePolice.setChecked(MobileSpeedCameras.includePolice(this));
            View mobilePoliceRow = toggleRow("Police & traffic warnings",
                    "Include official police and road hazard dispatches from Blitzer.de",
                    mobilePolice);
            body.addView(mobilePoliceRow);

            sectionHeader(body, "Preview & diagnostics", true);

            LinearLayout testNavRow = rowBase("Preview navigation alert",
                    "Run a simulated drive to preview the alert card, distance bar, and sound");
            testNavRow.setOnClickListener(v -> {
                if (!MobileSpeedCameras.enabled(this)) {
                    MobileSpeedCameras.setEnabled(this, true);
                }
                if (!MobileSpeedCameras.onNav(this)) {
                    MobileSpeedCameras.setOnNav(this, true);
                }
                if (MobileSpeedCameras.mobileSound(this) != Chime.SOUND_SILENT) {
                    android.media.AudioManager am = (android.media.AudioManager) getSystemService(AUDIO_SERVICE);
                    if (am != null && am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) == 0) {
                        Toast.makeText(this, "Turn up media volume to hear preview sound", Toast.LENGTH_SHORT).show();
                    }
                }
                MobileSpeedCameras.requestStartDebugNav();
                finish();
            });
            body.addView(testNavRow);

            LinearLayout mobileNow = rowBase("Live status", MobileSpeedCameras.status());
            TextView mobileNowSub = (TextView) ((LinearLayout) mobileNow.getChildAt(0)).getChildAt(1);
            mobileNow.setOnClickListener(v -> {
                MobileSpeedCameras.retryNow();
                mobileNowSub.setText(MobileSpeedCameras.status());
            });
            body.addView(mobileNow);
            live(() -> mobileNowSub.setText(MobileSpeedCameras.status()));

            Switch mobileDebugHud = new Switch(this);
            mobileDebugHud.setChecked(MobileSpeedCameras.debugHud(this));
            View mobileDebugHudRow = toggleRow("Developer overlay",
                    "Show live camera projection, zoom, tilt, and cache metrics on the map",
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
                    Toast.makeText(this, "Allow notifications so alerts can appear on Android Auto", Toast.LENGTH_LONG).show();
                }
            });
            mobileBatterySaver.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setBatterySaver(this, on));
            mobileRedLight.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setFilterRedLight(this, on));
            mobilePolice.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setIncludePolice(this, on));
            mobileDebugHud.setOnCheckedChangeListener((CompoundButton b, boolean on) -> MobileSpeedCameras.setDebugHud(this, on));
        }

        if (Shapes.speedingChimePatched()) {
            sectionHeader(body, "Speeding", true);
            LinearLayout chimeRow = rowBase("Speeding chime", CHIME_LABELS[Shapes.speedingChime(this)]);
            TextView chimeSub = (TextView) ((LinearLayout) chimeRow.getChildAt(0)).getChildAt(1);
            chimeRow.setOnClickListener(v -> choose("Speeding chime", CHIME_LABELS, Shapes.speedingChime(this), which -> {
                // read on every speedometer change, so no restart
                Shapes.setSpeedingChime(this, which);
                chimeSub.setText(CHIME_LABELS[which]);
            }));
            body.addView(chimeRow);
        }

        if (Shapes.speedCamerasPatched()) {
            sectionHeader(body, "OpenStreetMap cameras", true);
            Switch cams = new Switch(this);
            cams.setChecked(SpeedCameras.enabled(this));
            body.addView(toggleRow("OSM speed cameras", "Download fixed cameras near you from OpenStreetMap and alert ahead", cams));
            Switch camsMap = new Switch(this);
            camsMap.setChecked(SpeedCameras.onMap(this));
            View camsMapRow = toggleRow("Show OSM cameras on map", "Display downloaded OpenStreetMap speed cameras on the map", camsMap);
            setRowEnabled(camsMapRow, camsMap, cams.isChecked());
            body.addView(camsMapRow);
            if (Shapes.flockCamerasPatched()) {
                Switch flock = new Switch(this);
                flock.setChecked(SpeedCameras.flockEnabled(this));
                body.addView(toggleRow("Flock license plate readers", "Download nearby Flock and ALPR cameras mapped by DeFlock via OpenStreetMap", flock));
                Switch flockMap = new Switch(this);
                flockMap.setChecked(SpeedCameras.flockOnMap(this));
                View flockMapRow = toggleRow("Show Flock cameras on map", "Display Flock camera pins on the map", flockMap);
                setRowEnabled(flockMapRow, flockMap, flock.isChecked());
                body.addView(flockMapRow);
                Switch flockAlert = new Switch(this);
                flockAlert.setChecked(SpeedCameras.flockAlert(this));
                View flockAlertRow = toggleRow("Chime for Flock camera ahead", "Play an audio alert when approaching a Flock camera", flockAlert);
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
                    View avoidRow = toggleRow("Avoid Flock cameras", "Route driving directions around Flock cameras using BRouter (receives route start and end)", avoid);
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
            LinearLayout areaRow = rowBase("OSM download radius", SpeedCameras.AREA_LABELS[SpeedCameras.area(this)]);
            TextView areaSub = (TextView) ((LinearLayout) areaRow.getChildAt(0)).getChildAt(1);
            areaRow.setOnClickListener(v -> choose("OSM download radius", SpeedCameras.AREA_LABELS, SpeedCameras.area(this), which -> {
                SpeedCameras.setArea(this, which);
                areaSub.setText(SpeedCameras.AREA_LABELS[which]);
            }));
            body.addView(areaRow);
            // What the downloads are doing now -- how many cameras, or what they wait for; tap to try again.
            LinearLayout camsNow = rowBase("OSM status", cameraStatus());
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
            sectionHeader(body, "Waze alerts bridge", true);
            Switch waze = new Switch(this);
            waze.setChecked(WazeAlerts.enabled(this));
            body.addView(toggleRow("Alerts from Waze", "Receive police and hazard reports from a patched Waze app running on this phone", waze));
            LinearLayout kindsRow = rowBase("Waze alert types", WazeAlerts.kindsSummary(this));
            TextView kindsSub = (TextView) ((LinearLayout) kindsRow.getChildAt(0)).getChildAt(1);
            kindsRow.setOnClickListener(v -> chooseMany("Waze alert types", WazeAlerts.KIND_LABELS, WazeAlerts.kinds(this), mask -> {
                // read live, so no restart
                WazeAlerts.setKinds(this, mask);
                kindsSub.setText(WazeAlerts.kindsSummary(this));
            }));
            body.addView(kindsRow);
            Switch wazeMap = new Switch(this);
            wazeMap.setChecked(WazeAlerts.onMap(this));
            View wazeMapRow = toggleRow("Show Waze alerts on map", "Display forwarded Waze incidents as pins on the map", wazeMap);
            setRowEnabled(wazeMapRow, wazeMap, waze.isChecked());
            body.addView(wazeMapRow);
            Switch wazeChime = new Switch(this);
            wazeChime.setChecked(WazeAlerts.chime(this));
            View wazeChimeRow = toggleRow("Chime for Waze alert ahead", "Play an audio alert when approaching a forwarded Waze report", wazeChime);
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
            LinearLayout wazeNow = rowBase("Waze status", WazeAlerts.status());
            TextView wazeNowSub = (TextView) ((LinearLayout) wazeNow.getChildAt(0)).getChildAt(1);
            wazeNow.setOnClickListener(v -> WazeAlerts.ask());
            body.addView(wazeNow);
            live(() -> wazeNowSub.setText(WazeAlerts.status()));
        }
    }

    /** "Speed cameras: 42 cameras around you", and Flock cameras' line below it when that patch is in. */
    private String cameraStatus() {
        String out = "Speed cameras: " + SpeedCameras.status(false);
        if (Shapes.flockCamerasPatched()) out += "\nFlock cameras: " + SpeedCameras.status(true);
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
    private static final String[] IDLE_LABELS = {"Off", "After 15 seconds", "After 30 seconds", "After 1 minute", "After 2 minutes"};
    private static final String[] LOW_FPS_LABELS = {"Off", "While navigating", "Everywhere"};

    private static String idleSummary(int seconds) {
        for (int i = 0; i < PowerSaving.IDLE_CHOICES.length; i++) {
            if (PowerSaving.IDLE_CHOICES[i] == seconds) return IDLE_LABELS[i];
        }
        return seconds > 0 ? "After " + seconds + " seconds" : "Off";
    }

    private static final String[] WAKE_LABELS = {"Off", "Back after 30 seconds", "Back after 1 minute", "Back after 2 minutes", "Back after 5 minutes"};

    private static String wakeSummary(int seconds) {
        for (int i = 1; i < PowerSaving.WAKE_CHOICES.length; i++) {
            if (PowerSaving.WAKE_CHOICES[i] == seconds) return PowerSaving.WAKE_METERS + " m before a turn, " + WAKE_LABELS[i].toLowerCase(java.util.Locale.ROOT);
        }
        return seconds > 0 ? PowerSaving.WAKE_METERS + " m before a turn, back after " + seconds + " seconds" : "Off";
    }

    private static String lowFpsSummary(int mode) {
        if (mode <= 0 || mode >= LOW_FPS_LABELS.length) return "Off";
        return LOW_FPS_LABELS[mode] + ": 15 fps and 30 Hz, as on the power saving screen";
    }

    /** Power Saving Options: Power saving mode itself, then the options around it. */
    private void buildPowerPage(LinearLayout body) {
        Switch power = new Switch(this);
        power.setChecked(PowerSaving.allPhones(this));
        body.addView(toggleRow("Power saving mode", "Enables the power saving mode from pixels for all devices", power));
        power.setOnCheckedChangeListener((CompoundButton b, boolean on) -> {
            PowerSaving.setAllPhones(this, on);
            // Maps asks whether to offer the feature when it starts
            restartSoon(b);
        });

        Switch unlocked = new Switch(this);
        unlocked.setChecked(PowerSaving.unlocked(this));
        body.addView(toggleRow("Open without locking", "A button in navigation opens the power saving screen", unlocked));
        // no restart: the navigation ticker adds and removes the button live
        unlocked.setOnCheckedChangeListener((CompoundButton b, boolean on) -> PowerSaving.setUnlocked(this, on));

        LinearLayout idleRow = rowBase("Auto-switch when idle", idleSummary(PowerSaving.idleSeconds(this)));
        TextView idleSub = (TextView) ((LinearLayout) idleRow.getChildAt(0)).getChildAt(1);
        idleRow.setOnClickListener(v -> {
            int current = 0;
            for (int i = 0; i < PowerSaving.IDLE_CHOICES.length; i++) {
                if (PowerSaving.IDLE_CHOICES[i] == PowerSaving.idleSeconds(this)) current = i;
            }
            choose("Auto-switch when idle", IDLE_LABELS, current, which -> {
                // read on every navigation tick, so no restart
                PowerSaving.setIdleSeconds(this, PowerSaving.IDLE_CHOICES[which]);
                idleSub.setText(IDLE_LABELS[which]);
            });
        });
        body.addView(idleRow);

        LinearLayout wakeRow = rowBase("Normal screen near turns", wakeSummary(PowerSaving.wakeSeconds(this)));
        TextView wakeSub = (TextView) ((LinearLayout) wakeRow.getChildAt(0)).getChildAt(1);
        wakeRow.setOnClickListener(v -> {
            int current = 0;
            for (int i = 0; i < PowerSaving.WAKE_CHOICES.length; i++) {
                if (PowerSaving.WAKE_CHOICES[i] == PowerSaving.wakeSeconds(this)) current = i;
            }
            choose("Normal screen near turns", WAKE_LABELS, current, which -> {
                // read for every navigation update, so no restart
                PowerSaving.setWakeSeconds(this, PowerSaving.WAKE_CHOICES[which]);
                wakeSub.setText(wakeSummary(PowerSaving.WAKE_CHOICES[which]));
            });
        });
        body.addView(wakeRow);

        Switch speedo = new Switch(this);
        speedo.setChecked(PowerSaving.speedometer(this));
        body.addView(toggleRow("Speedometer", "Your speed and the speed limit on the power saving screen", speedo));
        // read each time the power saving screen opens, so no restart
        speedo.setOnCheckedChangeListener((CompoundButton b, boolean on) -> PowerSaving.setSpeedometer(this, on));

        LinearLayout fpsRow = rowBase("Lower frame rate", lowFpsSummary(PowerSaving.lowFps(this)));
        fpsRow.setOnClickListener(v -> choose("Lower frame rate", LOW_FPS_LABELS, PowerSaving.lowFps(this), which -> {
            if (which == PowerSaving.lowFps(this)) return;
            PowerSaving.setLowFps(this, which);
            // the window's rate is set when Maps starts
            restartSoon(v);
        }));
        body.addView(fpsRow);

        LinearLayout themeRow = rowBase("Power saving theme", themeSummary(PowerSaving.theme(this)));
        themeRow.setOnClickListener(v -> choose("Power saving theme", THEME_LABELS, PowerSaving.theme(this), which -> {
            if (which == PowerSaving.theme(this)) return;
            PowerSaving.setTheme(this, which);
            // the map picks its style when it is built
            restartSoon(v);
        }));
        body.addView(themeRow);
    }

    private static final String[] THEME_LABELS = {"Off", "While navigating", "Everywhere"};

    private static String themeSummary(int mode) {
        if (mode == PowerSaving.THEME_NAV) return "While navigating: the power saving screen's black map";
        if (mode == PowerSaving.THEME_ALL) return "Everywhere: the power saving screen's black map, roads only, no place names";
        return "Off";
    }

    private interface Choice { void chosen(int which); }

    /** A single-choice dialog in Maps' theme, as the Location source row uses. */
    private void choose(String title, String[] labels, int checked, Choice then) {
        new AlertDialog.Builder(this, dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(title)
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    d.dismiss();
                    then.chosen(which);
                })
                .setNegativeButton("Cancel", null)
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
                .setPositiveButton("OK", (d, w) -> {
                    int out = 0;
                    for (int i = 0; i < checked.length; i++) if (checked[i]) out |= 1 << i;
                    then.chosen(out);
                })
                .setNegativeButton("Cancel", null)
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
        Toast.makeText(this, "Restarting Maps to apply", Toast.LENGTH_SHORT).show();
        v.postDelayed(() -> Shapes.restart(this), 600);
    }

    /** [title 16 sp / summary 14 sp] -- the Settings row, text only. */
    private String playingMediaSummary(boolean declared) {
        if (!declared) return "Not on a root mount install";
        return PlayingMedia.allowed(this) ? "On" : "Needs notification access";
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
