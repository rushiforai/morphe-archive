package io.github.forsigh.waze.extension.audioapps.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import io.github.forsigh.waze.extension.audioapps.Brand;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Forsigh Patches: one screen for the switches our patch bundle exposes.
 *
 * <p>Rows come in two kinds. A <b>live</b> row is read by the patched bytecode at the moment it
 * matters, so flipping it takes effect on the next alert or screen with no restart. A <b>restart</b>
 * row is read once while Waze boots, so the change is parked and the bottom bar offers a restart.
 * The bar only exists while something is parked.
 *
 * <p>The whole screen is built in code on purpose: Waze's own Settings list is native and cannot
 * take extra rows, and an extension carries no resources.
 */
public final class ForsighSettingsActivity extends Activity {

    private static final String ISSUES = "https://github.com/Forsigh/waze-patches/issues";
    private static final String SUPPORT = "https://buymeacoffee.com/forsigh";

    private Brand.Palette palette;
    private boolean night;
    private String lang;
    private boolean collectingLogs;
    private android.os.Bundle features;
    /** 5.29.0.0 carries the car alert card the one switch can remove; 5.28 has no such card. */
    private boolean hasCarAlertCard;
    private FrameLayout bar;
    private TextView barText;
    private TextView barAction;
    private TextView barNote;
    private ScrollView scroll;
    /** Resting bottom padding of the list: the bar must not hide the last rows. */
    private int basePadBottom;

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private int panelColor() {
        return palette.bg;
    }

    private int textColor() {
        return palette.text;
    }

    private int mutedColor() {
        return palette.muted;
    }

    private int dividerColor() {
        return palette.divider;
    }

    private int barColor() {
        return palette.bar;
    }

    private int accent() {
        return palette.accent;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Tr.init(this);
        lang = Tr.lang();
        io.github.forsigh.waze.extension.audioapps.DebugLog.init(this);
        KeepWazeForeground.apply(this);
        palette = Brand.palette(this, getIntent());
        night = palette.night;
        hasCarAlertCard = feature("no_car_alert_card");

        getWindow().setStatusBarColor(panelColor());
        getWindow().setNavigationBarColor(panelColor());
        // A white panel under white system icons leaves both bars unreadable in day mode.
        int ui = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            ui |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(night ? 0 : ui);

        // Android 16 delivers the back gesture through OnBackInvokedDispatcher and never calls
        // onBackPressed, so the panel would swallow it and skip the restart question. Register the
        // same exit path there; the legacy override below still serves older releases.
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    new android.window.OnBackInvokedCallback() {
                        @Override
                        public void onBackInvoked() {
                            leaving();
                        }
                    });
        }

        final FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(panelColor());
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public android.view.WindowInsets onApplyWindowInsets(View view, android.view.WindowInsets insets) {
                int top = insets.getSystemWindowInsetTop();
                int bottom = insets.getSystemWindowInsetBottom();
                view.setPadding(0, top, 0, 0);
                if (bar != null) {
                    bar.setPadding(dp(20), dp(12), dp(20), dp(12) + bottom);
                }
                // The list scrolls under the navigation bar: its last row must still clear it.
                if (basePadBottom != bottom) {
                    basePadBottom = bottom;
                    if (bar != null) {
                        refreshBar();
                    }
                }
                return insets;
            }
        });

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(panelColor());

        page.addView(header());
        scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        // Audio apps: the picker is the list, this row is the door. The picker activity is declared by
        // the audio-apps patch, so section and row only exist in a build that carries it - otherwise
        // the tap is an ActivityNotFoundException inside Waze, and an empty heading above nothing.
        if (feature("audio_apps")) {
            list.addView(section(Tr.t("Audio")));
            list.addView(linkRow(Tr.t("Audio apps"), Tr.t("Pick the apps Waze offers in its audio player."),
                    new Runnable() {
                        @Override
                        public void run() {
                            launch("io.github.forsigh.waze.extension.audioapps.AudioAppPickerActivity",
                                    41, true);
                        }
                    }));
        }

        boolean alertsSection = false;
        // The sheet exists from 5.29 (its patch says so); on 5.28 the same row stays a fixed switch
        // in the catalogue below, and a tap here would open an activity whose hooks were never filled.
        if (feature("alert_distances") && wazeVersion().startsWith("5.29")) {
            list.addView(section(Tr.t("Alerts")));
            alertsSection = true;
            list.addView(linkRow(Tr.t("Alert distances"),
                    Tr.t("How early each alert sounds, per alert type. Waze restarts to apply."),
                    new Runnable() {
                        @Override
                        public void run() {
                            openAlertDistances();
                        }
                    }));
        }
        if (presentIds().contains("radars")) {
            if (!alertsSection) {
                list.addView(section(Tr.t("Alerts")));
                alertsSection = true;
            }
            list.addView(switchRow(Tr.t("Speed cameras"),
                    Tr.t("Radarbot's fixed cameras, about a kilometre ahead: phone card and Android Auto."),
                    "radars_on", false, false));
            list.addView(switchRow(Tr.t("Camera icons on the map"),
                    Tr.t("A limit sign on the map, phone and Android Auto, for each camera Waze does not show itself. Tap one for its type."),
                    "radars_map_icons", true, false));
            list.addView(unitsRow());
        }
        if (presentIds().contains("stop-signs")) {
            if (!alertsSection) {
                list.addView(section(Tr.t("Alerts")));
                alertsSection = true;
            }
            list.addView(switchRow(Tr.t("Stop signs on the map"),
                    Tr.t("OpenStreetMap stop signs from an offline pack, shown at junctions on the map."),
                    "stop_signs_on", false, false));
            list.addView(linkRow(Tr.t("Stop signs database"),
                    Tr.f("%1$s. Tap to import an offline SQLite pack (stop_signs: lat_e6, lon_e6).",
                            io.github.forsigh.waze.extension.audioapps.radars.StopSigns.packLabel(this)),
                    new Runnable() {
                        @Override
                        public void run() {
                            openStopSignsImport();
                        }
                    }));
            list.addView(linkRow(Tr.t("Fetch stop signs for a city or country"),
                    Tr.t("Downloads OpenStreetMap stop signs over the internet, then keeps them offline."),
                    new Runnable() {
                        @Override
                        public void run() {
                            showStopSignsFetchDialog();
                        }
                    }));
        }
        if (hasCarAlertCard) {
            if (!alertsSection) {
                list.addView(section(Tr.t("Alerts")));
            }
            list.addView(switchRow(Tr.t("No duplicate car alerts"),
                    Tr.t("Stops the second, car-side alert card. The map alert stays."),
                    ForsighSettings.KEY_NO_CAR_ALERT_CARD, false, false));
        }

        // The driving assistant has its own screen (declared by its patch): one clean door here.
        if (presentIds().contains("driving-assistant")) {
            list.addView(section(io.github.forsigh.waze.extension.audioapps.drive.T.t("Driving assistant")));
            list.addView(linkRow(io.github.forsigh.waze.extension.audioapps.drive.T.t("Driving assistant"),
                    io.github.forsigh.waze.extension.audioapps.drive.T.t(
                            "Camera distance by speed, sections, overspeed, weather, routes, fuel, convoy and more."),
                    new Runnable() {
                        @Override
                        public void run() {
                            launch("io.github.forsigh.waze.extension.audioapps.drive.DriveSettingsActivity", 44, true);
                        }
                    }));
        }

        // Map skins and UI chrome share the section: the driver thinks of both as "how it looks".
        // UI Themes has no feature flag of its own - presence in the build is the honest test.
        boolean uiThemes = presentIds().contains("ui-themes");
        if (feature("map_theme") || uiThemes) {
            list.addView(section(Tr.t("Customization")));
            if (feature("map_theme")) {
                list.addView(themeRow(Tr.t("Day map"), MapThemeHook.KEY_DAY));
                list.addView(themeRow(Tr.t("Night map"), MapThemeHook.KEY_NIGHT));
            }
            if (uiThemes) {
                // Colours are compiled into the APK's resources, so these say what the build carries
                // instead of pretending to be pickers.
                list.addView(infoRow(Tr.t("Day UI theme"), metaText("io.github.forsigh.ui_day")));
                list.addView(infoRow(Tr.t("Night UI theme"), metaText("io.github.forsigh.ui_night")));
            }
        }

        boolean showResume = feature("resume_drive_prompt");
        boolean showHideRecents = presentIds().contains("hide-recent-destinations");
        if (showResume || showHideRecents) {
            list.addView(section(Tr.t("Driving")));
        }
        if (showResume) {
            list.addView(switchRow(Tr.t("Resume drive prompt"),
                    Tr.t("Offer your last trip when Waze starts. Off keeps the map clean."),
                    ForsighSettings.KEY_RESUME_DRIVE_PROMPT, true, true));
        }
        if (showHideRecents) {
            list.addView(switchRow(Tr.t("Hide recent destinations"),
                    Tr.t("Past destinations stay out of the recent lists. Waze still stores them. Off shows them as Waze does."),
                    ForsighSettings.KEY_HIDE_RECENTS, false, false));
        }

        addCatalogueRows(list);

        list.addView(section(Tr.t("About")));
        list.addView(infoRow(Tr.t("Version"), bundleVersion() + " · Waze " + wazeVersion()));
        list.addView(linkRow(Tr.t("Logs"),
                Tr.t("What the mod did lately, to share or save when you report a problem. No positions."),
                new Runnable() {
                    @Override
                    public void run() {
                        openLogs();
                    }
                }));
        // A complaint should never need scrolling past a wall of switches.
        list.addView(linkRow(Tr.t("Report an issue"),
                Tr.t("Browse existing issues before opening a new one."),
                new Runnable() {
                    @Override
                    public void run() {
                        openUrl(ISSUES);
                    }
                }));
        // The panel's own language switch lives at the foot of the menu.
        list.addView(languageRow());
        // Quiet, optional support link at the very bottom; never shown anywhere else.
        list.addView(linkRow(Tr.t("Support Forsigh Patches"),
                Tr.t("Optional — buy me a coffee if these patches help you."),
                new Runnable() {
                    @Override
                    public void run() {
                        openUrl(SUPPORT);
                    }
                }));

        scroll.addView(list);
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        bar = buildBar();
        FrameLayout.LayoutParams barParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        root.addView(bar, barParams);

        setContentView(root);
        refreshBar();
    }

    /**
     * True when this APK was built with the patch behind a row. Read from manifest meta-data, which is
     * fixed at build time - a stale preference cannot make a switch appear in a build that lacks it.
     */
    /**
     * Every way out of the panel passes here. Changes parked for the next launch get one question:
     * the restart bar sits at the bottom, and a driver who never scrolls to it would otherwise leave
     * wondering why nothing changed.
     */
    private void leaving() {
        if (!ForsighSettings.hasPending(this)) {
            finish();
            return;
        }
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this,
                android.R.style.Theme_DeviceDefault_Dialog_Alert);
        builder.setTitle(Tr.t("Changes made"));
        builder.setMessage(Tr.t("Restart Waze now to apply them?"));
        builder.setPositiveButton(Tr.t("Yes"), new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                restartWaze();
            }
        });
        builder.setNegativeButton(Tr.t("No"), new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                finish();
            }
        });
        builder.show();
    }

    @Override
    @android.annotation.SuppressLint("GestureBackNavigation") // API 33+ exits through the dispatcher above
    public void onBackPressed() {
        leaving();
    }

    private boolean feature(String name) {
        try {
            if (features == null) {
                features = getPackageManager().getApplicationInfo(getPackageName(),
                        android.content.pm.PackageManager.GET_META_DATA).metaData;
            }
            return features != null && features.getBoolean("io.github.forsigh.feature." + name);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** The bundle that built this APK, written into the manifest by the settings patch. */
    /** A manifest value the build wrote, or a plain sentence when it is missing. */
    private String metaText(String key) {
        try {
            if (features == null) {
                features = getPackageManager().getApplicationInfo(getPackageName(),
                        android.content.pm.PackageManager.GET_META_DATA).metaData;
            }
            String value = features == null ? null : features.getString(key);
            return value == null || value.isEmpty() ? Tr.t("Set when this APK was built") : value;
        } catch (Throwable ignored) {
            return Tr.t("Set when this APK was built");
        }
    }

    private String bundleVersion() {
        try {
            android.os.Bundle meta = getPackageManager().getApplicationInfo(getPackageName(),
                    android.content.pm.PackageManager.GET_META_DATA).metaData;
            String version = meta == null ? null : meta.getString("io.github.forsigh.bundle_version");
            return version == null ? "dev" : version;
        } catch (Throwable ignored) {
            return "dev";
        }
    }

    /** Waze's own version, so a row that only exists on one build can stay off the other. */
    private String wazeVersion() {
        try {
            return String.valueOf(getPackageManager().getPackageInfo(getPackageName(), 0).versionName);
        } catch (Throwable ignored) {
            return "";
        }
    }

    // ------------------------------------------------------------------ pieces

    private View header() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), dp(10), dp(16), dp(10));

        TextView back = text("\u2039", 30, textColor(), false);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription(Tr.t("Back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                leaving();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));

        ImageView mark = new ImageView(this);
        mark.setImageBitmap(Brand.avatarSmall(this));
        mark.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(dp(26), dp(26));
        markParams.leftMargin = dp(8);
        header.addView(mark, markParams);

        TextView title = text(Brand.NAME, 20, textColor(), true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.leftMargin = dp(10);
        header.addView(title, params);
        return header;
    }

    private View section(String label) {
        TextView view = text(Tr.upper(label), 12, mutedColor(), false);
        view.setLetterSpacing(0.08f);
        view.setPadding(dp(20), dp(18), dp(20), dp(6));
        return view;
    }

    /**
     * Every patch this bundle knows about, whether or not this APK contains it.
     *
     * The screen used to show only what the build carried, so a row simply vanished when its patch was
     * not ticked in Morphe. Now the whole catalogue is listed and anything missing is greyed out with
     * "Not built into this APK": the menu answers "what can this APK do" in one look, and a greyed row
     * cannot be switched into something the code will never read.
     */
    private static final String[][] CATALOGUE = {
            new String[]{"accept-aare-as-car-host", "Accept AARE as car host"},
            new String[]{"alert-distances", "Alert distances"},
            new String[]{"allow-high-refresh-rate", "Allow high refresh rate"},
            new String[]{"auto-zoom", "Auto zoom"},
            new String[]{"bigger-alert-pins", "Bigger alert pins"},
            new String[]{"brief-voice-guidance", "Brief voice guidance"},
            new String[]{"cameras-hazards", "Cameras & hazards"},
            new String[]{"car-alerts-as-notifications", "Car alerts as notifications"},
            new String[]{"car-map-zoom", "Car map zoom"},
            new String[]{"car-trip-screen-text", "Car trip screen text"},
            new String[]{"change-waze-icon", "Change Waze icon"},
            new String[]{"disable-play-store-updates", "Disable Play Store updates"},
            new String[]{"enable-police-enforcement-alerts", "Enable police & enforcement alerts"},
            new String[]{"extra-map-info", "Extra map info"},
            new String[]{"extra-map-info-tolls", "Toll prices on route"},
            new String[]{"hide-recent-destinations", "Hide recent destinations"},
            new String[]{"instrument-cluster-support", "Instrument cluster support"},
            new String[]{"keep-waze-alive", "Keep Waze alive"},
            new String[]{"lane-guidance", "Lane guidance"},
            new String[]{"launch-screen-background-colour", "Launch screen background colour"},
            new String[]{"live-drive-sharing", "Live drive sharing"},
            new String[]{"new-alert-icons", "New alert icons"},
            new String[]{"no-usage-stats", "No usage stats"},
            new String[]{"picture-in-picture", "Picture-in-picture"},
            new String[]{"remove-ads", "Remove ads"},
            new String[]{"remove-telemetry", "Remove telemetry"},
            new String[]{"rename-app", "Rename app"},
            new String[]{"show-fps-counter", "Show FPS counter"},
            new String[]{"skip-sign-in", "Skip sign-in"},
            new String[]{"smoother-android-auto-map", "Smoother Android Auto map"},
            new String[]{"speed-limits", "Speed limits"},
            new String[]{"speedometer-limit-sign", "Speedometer & limit sign"},
            new String[]{"traffic-meter", "Traffic meter"},
            new String[]{"ui-themes", "UI Themes"},
            new String[]{"unlock-driver-moods", "Unlock driver moods"},
            new String[]{"youtube-music-as-a-waze-audio-partner", "YouTube Music as a Waze audio partner"}
    };

    /**
     * What a switch does while it is on, in the driver's words. Each line is written from the config
     * keys the patch forces (ConfigOps), so it says what changes and nothing the row cannot do.
     * A row missing here still works; it just shows the restart line alone.
     */
    private static final java.util.Map<String, String> WHAT = new java.util.HashMap<>();

    static {
        WHAT.put("accept-aare-as-car-host", "Lets AARE and other non-Google car hosts show Waze's car screen.");
        WHAT.put("alert-distances", "Alerts sound at the distances chosen when this APK was patched.");
        WHAT.put("auto-zoom", "Uses the auto-zoom mode below instead of the one Waze picks.");
        WHAT.put("brief-voice-guidance", "Shorter spoken directions.");
        WHAT.put("cameras-hazards", "Speed and red-light cameras on the map and announced on your route, "
                + "plus the extra camera and hazard kinds chosen when patching.");
        WHAT.put("car-alerts-as-notifications", "Alerts on the car screen arrive as notifications.");
        WHAT.put("car-map-zoom", "Zooms the map on the car screen.");
        WHAT.put("car-trip-screen-text", "Arrival time and time left in the car screen's trip bar.");
        WHAT.put("enable-police-enforcement-alerts", "Police and enforcement alerts, even where Waze hides them.");
        WHAT.put("extra-map-info", "Keeps the compass on the phone map. Off: Waze's own behaviour.");
        WHAT.put("extra-map-info-tolls", "Shows the toll price on each route. Off: hidden.");
        WHAT.put("instrument-cluster-support", "Map, next turn, arrival time and alerts on the car's cluster screen.");
        WHAT.put("keep-waze-alive", "Waze keeps running in the background instead of closing.");
        WHAT.put("lane-guidance", "Shows which lane to take, keep-straight hints included.");
        WHAT.put("live-drive-sharing", "Adds the link that shares your drive live.");
        WHAT.put("no-usage-stats", "No usage statistics, crash or performance reports built or sent.");
        WHAT.put("remove-ads", "No ad pins, search ads, sponsored start screen or ad targeting.");
        WHAT.put("show-fps-counter", "The map's frame rate, phone and Android Auto, in a small box at the top of the map.");
        WHAT.put("smoother-android-auto-map", "Smoother Android Auto map, using the car's GPS and compass.");
        WHAT.put("speed-limits", "Limit sign always shown, a warning 1 km before the limit drops, "
                + "and limit reporting.");
        WHAT.put("speedometer-limit-sign", "Speedometer always on screen, from 0 km/h.");
        WHAT.put("traffic-meter", "Traffic meter on the car screen.");
        WHAT.put("youtube-music-as-a-waze-audio-partner", "YouTube Music plays through Waze's audio player.");
        // Patches with no switch: shown on the always-on screen.
        WHAT.put("allow-high-refresh-rate", "Runs above 60 Hz, up to the screen's limit.");
        WHAT.put("bigger-alert-pins", "Larger alert pins on the map, phone and car screen; the speed-camera icons grow with them.");
        WHAT.put("change-waze-icon", "Launcher icon chosen when patching.");
        WHAT.put("disable-play-store-updates", "The Play Store does not replace this APK with stock Waze.");
        WHAT.put("hide-recent-destinations", "Past destinations stay out of the recent lists.");
        WHAT.put("launch-screen-background-colour", "Colour behind the logo while Waze starts.");
        WHAT.put("new-alert-icons", "Waze's newer alert icons.");
        WHAT.put("picture-in-picture", "Waze floats in a small window when you leave it.");
        WHAT.put("remove-telemetry", "Crash reports, analytics and performance data stay on the phone.");
        WHAT.put("rename-app", "Launcher name chosen when patching.");
        WHAT.put("skip-sign-in", "Starts as a guest, straight to the map.");
        WHAT.put("ui-themes", "Interface colours chosen when patching, for light and dark mode.");
        WHAT.put("unlock-driver-moods", "Every mood can be picked.");
    }

    /** What a switch does, in Waze's language. */
    private static String what(String id) {
        String text = WHAT.get(id);
        return text == null ? null : Tr.t(text);
    }

    private void addCatalogueRows(LinearLayout list) {
        java.util.Set<String> present = presentIds();
        java.util.Map<String, java.util.List<String>> configRows = configKeys();
        java.util.Set<String> restartRows = restartRows();
        java.util.List<View> switches = new java.util.ArrayList<>();
        // Runtime rows travel to their own screen: a dozen dead names inline push the switches that
        // matter off the fold, but hiding them entirely hides what the build carries.
        java.util.List<String> runtimeTitles = new java.util.ArrayList<>();
        final java.util.List<String> runtimeWhats = new java.util.ArrayList<>();
        java.util.List<Boolean> runtimeBuilt = new java.util.ArrayList<>();
        int runtimeCount = 0;
        // From 5.29 the sheet above owns the distances, so the catalogue must not offer a second,
        // dead switch for the same keys - it says where the row went instead.
        boolean sheetDistances = feature("alert_distances") && wazeVersion().startsWith("5.29");
        for (String[] entry : CATALOGUE) {
            String id = entry[0];
            String title = Tr.t(entry[1]);
            boolean built = present.contains(id);
            java.util.List<String> keys = configRows.get(id);
            if (sheetDistances && "alert-distances".equals(id)) {
                // Owned by the sheet above; no second switch, no dead line either.
                continue;
            } else if (built && keys != null && !keys.isEmpty()) {
                switches.add(configRow(id, title, restartRows.contains(id), keys.toArray(new String[0])));
                // Below the switch, the keys that take a value rather than only on/off get their own
                // picker: the switch still decides whether the patch applies at all.
                for (String key : keys) {
                    Choice choice = CHOICES.get(key);
                    if (choice != null) {
                        switches.add(choiceRow(id, key, choice, restartRows.contains(id)));
                    }
                }
            } else {
                if (feature("audio_apps") && id.contains("audio-partner")) {
                    // Reached through the Audio apps picker; a dead name here is clutter.
                    continue;
                }
                // Switched on the panel itself (Driving section), not on the read-only screen.
                if (built && ("hide-recent-destinations".equals(id) || "resume-drive-prompt".equals(id))) {
                    continue;
                }
                runtimeTitles.add(title);
                runtimeWhats.add(what(id));
                runtimeBuilt.add(built);
                if (built) {
                    runtimeCount++;
                }
            }
        }
        if (!switches.isEmpty()) {
            list.addView(section(Tr.t("Waze tweaks")));
            for (View row : switches) {
                list.addView(row);
            }
        }
        // One door at the bottom instead of a wall of dead rows. The count is the honest number of
        // patches this build carries that have nothing to switch.
        if (!runtimeTitles.isEmpty()) {
            list.addView(linkRow(Tr.t("Runtime patches"),
                    Tr.f(runtimeCount == 1 ? "%d patch is always on in this APK. See which."
                            : "%d patches are always on in this APK. See which.", runtimeCount),
                    new Runnable() {
                        @Override
                        public void run() {
                            openRuntime(runtimeTitles, runtimeWhats, runtimeBuilt);
                        }
                    }));
        }
    }

    /** Opens the read-only list, carrying the catalogue over so the screen cannot drift from it. */
    private void openRuntime(java.util.List<String> titles, java.util.List<String> whats,
                             java.util.List<Boolean> built) {
        try {
            Intent intent = Brand.carry(new Intent(), palette);
            intent.setClassName(this,
                    "io.github.forsigh.waze.extension.audioapps.settings.RuntimePatchesActivity");
            intent.putExtra(RuntimePatchesActivity.EXTRA_TITLES, titles.toArray(new String[0]));
            intent.putExtra(RuntimePatchesActivity.EXTRA_WHAT, whats.toArray(new String[0]));
            boolean[] flags = new boolean[built.size()];
            for (int i = 0; i < flags.length; i++) {
                flags[i] = built.get(i);
            }
            intent.putExtra(RuntimePatchesActivity.EXTRA_BUILT, flags);
            startActivity(intent);
        } catch (Throwable ignored) {
            // Nothing to open: stay on the panel instead of dying.
        }
    }

    /** Builds the report off the main thread, then offers to share it or save it in Downloads. */
    private void openLogs() {
        if (collectingLogs) {
            return;
        }
        collectingLogs = true;
        final android.widget.Toast wait = android.widget.Toast.makeText(this, Tr.t("Collecting the log..."),
                android.widget.Toast.LENGTH_SHORT);
        wait.show();
        final String header = "Bundle " + bundleVersion() + ", Waze " + wazeVersion()
                + ", lang=" + Tr.lang() + "\n"
                + io.github.forsigh.waze.extension.audioapps.radars.Radars.diagnosticSummary(this);
        new Thread(new Runnable() {
            @Override
            public void run() {
                final String report;
                try {
                    report = io.github.forsigh.waze.extension.audioapps.DebugLog.report(
                            ForsighSettingsActivity.this, header);
                } catch (Throwable t) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            collectingLogs = false;
                            if (!isFinishing() && !isDestroyed()) {
                                android.widget.Toast.makeText(ForsighSettingsActivity.this,
                                        Tr.t("Could not collect the log"),
                                        android.widget.Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                    return;
                }
                final int kb = Math.max(1, (report.length() + 512) / 1024);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        collectingLogs = false;
                        if (isFinishing() || isDestroyed()) return;
                        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(
                                ForsighSettingsActivity.this, android.R.style.Theme_DeviceDefault_Dialog_Alert);
                        b.setTitle(Tr.t("Logs"));
                        b.setMessage(Tr.f("%d KB of diagnostics. Positions are masked.", kb));
                        b.setPositiveButton(Tr.t("Share"), new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface d, int which) {
                                try {
                                    io.github.forsigh.waze.extension.audioapps.DebugLog.share(
                                            ForsighSettingsActivity.this, report, Tr.t("Share the log"));
                                } catch (Throwable ignored) {
                                    // No app to share with: Save to Downloads still works.
                                }
                            }
                        });
                        b.setNeutralButton(Tr.t("Save to Downloads"), new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface d, int which) {
                                final Context app = getApplicationContext();
                                new Thread(new Runnable() {
                                    @Override
                                    public void run() {
                                        final String name = io.github.forsigh.waze.extension.audioapps.DebugLog
                                                .saveToDownloads(app, report);
                                        runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                android.widget.Toast.makeText(app,
                                                        name == null ? Tr.t("Could not save the log")
                                                                : Tr.f("Saved in Downloads: %s", name),
                                                        android.widget.Toast.LENGTH_LONG).show();
                                            }
                                        });
                                    }
                                }, "forsigh-log-save").start();
                            }
                        });
                        b.setNegativeButton(Tr.t("Close"), null);
                        b.show();
                    }
                });
            }
        }, "forsigh-log").start();
    }

    /** Opens [url] in whatever browser the phone has. */
    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Throwable ignored) {
            // No browser: leave the panel instead of dying on a missing handler.
        }
    }

    /** Ids the patch emitted into ConfigManager.uaPresent(); empty when this build has no list. */
    private java.util.Set<String> presentIds() {
        java.util.Set<String> ids = new java.util.HashSet<>();
        try {
            Class<?> manager = Class.forName("com.waze.ConfigManager");
            Object raw = manager.getMethod("uaPresent").invoke(null);
            if (raw instanceof String) {
                for (String id : ((String) raw).split(",")) {
                    if (!id.isEmpty()) {
                        ids.add(id);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ids;
    }

    /** Config keys per row, from the same list the injected getters consult. */
    private java.util.Map<String, java.util.List<String>> configKeys() {
        java.util.Map<String, java.util.List<String>> map = new java.util.HashMap<>();
        String raw = ConfigGate.rowList();
        if (raw == null) {
            return map;
        }
        try {
            org.json.JSONArray array = new org.json.JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                org.json.JSONObject row = array.optJSONObject(i);
                if (row == null) {
                    continue;
                }
                org.json.JSONArray keys = row.optJSONArray("keys");
                java.util.List<String> names = new java.util.ArrayList<>();
                for (int k = 0; keys != null && k < keys.length(); k++) {
                    org.json.JSONObject entry = keys.optJSONObject(k);
                    if (entry != null) {
                        names.add(entry.optString("key"));
                    }
                }
                map.put(row.optString("id"), names);
            }
        } catch (Throwable ignored) {
        }
        return map;
    }

    /** Rows whose change only lands on the next Waze start, as declared by the build itself. */
    private java.util.Set<String> restartRows() {
        java.util.Set<String> ids = new java.util.HashSet<>();
        String raw = ConfigGate.rowList();
        if (raw == null) {
            return ids;
        }
        try {
            org.json.JSONArray array = new org.json.JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                org.json.JSONObject row = array.optJSONObject(i);
                if (row != null && row.optBoolean("restart", false)) {
                    ids.add(row.optString("id"));
                }
            }
        } catch (Throwable ignored) {
        }
        return ids;
    }

    /** A row for a patch that is in this build but has no runtime switch. */
    private View statusRow(String title, boolean built) {
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        TextView name = text(title, 17, built ? textColor() : mutedColor(), false);
        if (!built) {
            name.setAlpha(0.45f);
        }
        column.addView(name);
        if (!built) {
            TextView sub = text(Tr.t("Not in this build."), 13, mutedColor(), false);
            sub.setAlpha(0.45f);
            sub.setPadding(0, dp(3), 0, 0);
            column.addView(sub);
        }
        row.addView(column, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setClickable(false);
        return row;
    }

    /**
     * Config keys the panel can set to a value instead of only on/off, with the choices offered.
     *
     * <p>The first entry of each array is the "leave it as patched" value (null), so a row never
     * loses the value the build was made with. Only keys whose getter consults ConfigGate belong
     * here: a value written for anything else would never be read.
     */
    private static final java.util.Map<String, Choice> CHOICES = new java.util.HashMap<>();

    static {
        CHOICES.put("CONFIG_VALUE_ROUTING_AUTO_ZOOM", new Choice("Auto zoom mode",
                new String[]{"As patched", "Off", "On", "On, by speed"},
                new String[]{null, "no", "yes", "speed"}));
        CHOICES.put("CONFIG_VALUE_MAP_SPEEDOMETER_STYLE", new Choice("Limit sign style",
                new String[]{"As patched", "Rectangle (US)", "Circle (Europe & world)"},
                new String[]{null, "us", "world"}));
        String[] minutesLabels = {"As patched", "5 min", "15 min", "30 min", "60 min"};
        String[] minutesValues = {null, "300000", "900000", "1800000", "3600000"};
        CHOICES.put("CONFIG_VALUE_POWER_BACKGROUND_TIMEOUT_MS", new Choice("Phone background time",
                minutesLabels, minutesValues));
        CHOICES.put("CONFIG_VALUE_AAP_SHUTDOWN_DELAY_ON_MAIN_SERVICE_DESTROY_MS",
                new Choice("Android Auto reconnect time", minutesLabels, minutesValues));
    }

    private static String[] translated(String[] english) {
        String[] out = new String[english.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = Tr.t(english[i]);
        }
        return out;
    }

    private static final class Choice {
        final String title;
        final String[] labels;
        final String[] values;

        Choice(String title, String[] labels, String[] values) {
            this.title = title;
            this.labels = labels;
            this.values = values;
        }

        int indexOf(String value) {
            for (int i = 0; i < values.length; i++) {
                if (values[i] == null ? value == null : values[i].equals(value)) {
                    return i;
                }
            }
            return 0;
        }
    }

    /** A row with a chevron and the chosen label under the title; the dialog does the writing. */
    private View choiceRow(final String patchId, final String cfgKey, final Choice choice,
                           final boolean restartRow) {
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(Tr.t(choice.title), 17, textColor(), false));

        final TextView sub = text(Tr.t(choice.labels[choice.indexOf(ForsighSettings.value(cfgKey))]),
                13, mutedColor(), false);
        sub.setPadding(0, dp(3), 0, 0);
        column.addView(sub);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = text("\u203A", 24, mutedColor(), false);
        chevron.setGravity(Gravity.CENTER);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(32), dp(32)));

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(
                        ForsighSettingsActivity.this, android.R.style.Theme_DeviceDefault_Dialog_Alert);
                builder.setTitle(Tr.t(choice.title));
                builder.setSingleChoiceItems(translated(choice.labels),
                        choice.indexOf(ForsighSettings.value(cfgKey)),
                        new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                String value = choice.values[which];
                                if (value == null) {
                                    ForsighSettings.clearValue(ForsighSettingsActivity.this, cfgKey);
                                } else {
                                    ForsighSettings.setValue(ForsighSettingsActivity.this, cfgKey, value);
                                }
                                sub.setText(Tr.t(choice.labels[which]));
                                if (restartRow) {
                                    ForsighSettings.markPending(ForsighSettingsActivity.this,
                                            "cfg_" + patchId);
                                    refreshBar();
                                }
                                dialog.dismiss();
                            }
                        });
                builder.show();
            }
        });
        return row;
    }

    /** One switch for a config row: off means the injected getter falls through to Waze's value. */
    private View configRow(final String id, String title, final boolean restartRow, final String[] keys) {
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(title, 17, textColor(), false));
        String what = what(id);
        if (what != null) {
            TextView sub = text(what, 13, mutedColor(), false);
            sub.setPadding(0, dp(3), 0, 0);
            column.addView(sub);
        }
        TextView when = text(restartRow
                        ? Tr.t("Off: no longer forced. Applies after a restart.")
                        : Tr.t("Off: no longer forced. Applies right away."),
                12, mutedColor(), false);
        when.setAlpha(0.7f);
        when.setPadding(0, dp(3), 0, 0);
        column.addView(when);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        boolean allOn = true;
        for (String key : keys) {
            allOn &= ForsighSettings.flag("cfg_" + key, ConfigGate.defaultOn(key));
        }
        final boolean[] on = {allOn};
        final View thumb = new View(this);
        final GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(dp(15));
        FrameLayout toggle = new FrameLayout(this);
        toggle.setBackground(track);
        GradientDrawable thumbShape = new GradientDrawable();
        thumbShape.setShape(GradientDrawable.OVAL);
        thumbShape.setColor(Color.WHITE);
        thumb.setBackground(thumbShape);
        FrameLayout.LayoutParams thumbParams = new FrameLayout.LayoutParams(dp(22), dp(22),
                Gravity.CENTER_VERTICAL);
        thumbParams.leftMargin = dp(4);
        toggle.addView(thumb, thumbParams);
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(dp(52), dp(30));
        toggleParams.leftMargin = dp(16);
        row.addView(toggle, toggleParams);
        paintSwitch(track, thumb, on[0], false);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        describe(row, title, on[0]);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                on[0] = !on[0];
                paintSwitch(track, thumb, on[0], true);
                describe(row, title, on[0]);
                for (String key : keys) {
                    ForsighSettings.setEnabled(ForsighSettingsActivity.this, "cfg_" + key, on[0]);
                }
                // Only a row that is read once per start parks a restart. Everything else is live, and
                // a restart prompt for a switch that already took effect is just noise.
                if (restartRow) {
                    ForsighSettings.markPending(ForsighSettingsActivity.this, "cfg_" + id);
                    refreshBar();
                }
            }
        });
        return row;
    }

    private View switchRow(String title, String summary, String key, boolean fallback,
                           boolean restartBound) {
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(title, 17, textColor(), false));
        TextView sub = text(summary, 13, mutedColor(), false);
        sub.setPadding(0, dp(3), 0, 0);
        column.addView(sub);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final boolean[] on = {ForsighSettings.isEnabled(this, key, fallback)};
        final View thumb = new View(this);
        final GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(dp(15));
        FrameLayout toggle = new FrameLayout(this);
        toggle.setBackground(track);
        GradientDrawable thumbShape = new GradientDrawable();
        thumbShape.setShape(GradientDrawable.OVAL);
        thumbShape.setColor(Color.WHITE);
        thumb.setBackground(thumbShape);
        FrameLayout.LayoutParams thumbParams = new FrameLayout.LayoutParams(dp(22), dp(22),
                Gravity.CENTER_VERTICAL);
        thumbParams.leftMargin = dp(4);
        toggle.addView(thumb, thumbParams);
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(dp(52), dp(30));
        toggleParams.leftMargin = dp(16);
        row.addView(toggle, toggleParams);
        paintSwitch(track, thumb, on[0], false);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        describe(row, title, on[0]);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                on[0] = !on[0];
                paintSwitch(track, thumb, on[0], true);
                describe(row, title, on[0]);
                ForsighSettings.setEnabled(ForsighSettingsActivity.this, key, on[0]);
                if (on[0] && "radars_on".equals(key)) {
                    try {
                        io.github.forsigh.waze.extension.audioapps.radars.Radars.startNow();
                    } catch (Throwable ignored) {
                    }
                }
                if ("radars_on".equals(key) || "radars_map_icons".equals(key)) {
                    try {
                        io.github.forsigh.waze.extension.audioapps.radars.Radars.mapIconsChanged();
                    } catch (Throwable ignored) {
                    }
                }
                if ("stop_signs_on".equals(key)) {
                    try {
                        io.github.forsigh.waze.extension.audioapps.radars.StopSigns.onToggle();
                    } catch (Throwable ignored) {
                    }
                }
                if (restartBound) {
                    ForsighSettings.markPending(ForsighSettingsActivity.this, key);
                    refreshBar();
                }
            }
        });
        return row;
    }

    /** Waze's own unit, or an override; applies at once and survives a restart. */
    private View unitsRow() {
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(Tr.t("Camera units"), 17, textColor(), false));
        final TextView sub = text(unitsLabel(), 13, mutedColor(), false);
        sub.setPadding(0, dp(3), 0, 0);
        column.addView(sub);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chevron = text("\u203A", 24, mutedColor(), false);
        chevron.setGravity(Gravity.CENTER);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(32), dp(32)));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String[] labels = {Tr.t("Waze's setting"), "km/h", "mph"};
                new android.app.AlertDialog.Builder(ForsighSettingsActivity.this,
                        android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(Tr.t("Camera units"))
                        .setSingleChoiceItems(labels, units(), new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                io.github.forsigh.waze.extension.audioapps.radars.Radars.setUnits(
                                        ForsighSettingsActivity.this, which);
                                sub.setText(unitsLabel());
                                dialog.dismiss();
                            }
                        })
                        .show();
            }
        });
        return row;
    }

    private int units() {
        try {
            return io.github.forsigh.waze.extension.audioapps.radars.Radars.units(this);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private String unitsLabel() {
        int units = units();
        return units == 1 ? "km/h" : units == 2 ? "mph" : Tr.t("Follows Waze");
    }

    /**
     * Panel language: the wired {@link Tr#LANGUAGES} list, stored as an override so the panel can
     * differ from Waze's own language. Empty preference follows Waze again. The choice applies at
     * once (recreate) and survives restarts.
     */
    private View languageRow() {
        final String chosen = ForsighSettings.text(this, ForsighSettings.KEY_PANEL_LANG, "");
        String label = Tr.isLanguage(chosen) ? Tr.languageName(chosen) : Tr.t("Follows Waze");
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(Tr.t("Language"), 17, textColor(), false));
        final TextView sub = text(label, 13, mutedColor(), false);
        sub.setPadding(0, dp(3), 0, 0);
        column.addView(sub);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chevron = text("\u203A", 24, mutedColor(), false);
        chevron.setGravity(Gravity.CENTER);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(32), dp(32)));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String[] labels = new String[Tr.LANGUAGES.length + 1];
                labels[0] = Tr.t("Follows Waze");
                int selected = 0;
                for (int i = 0; i < Tr.LANGUAGES.length; i++) {
                    labels[i + 1] = Tr.LANGUAGES[i][1];
                    if (Tr.LANGUAGES[i][0].equals(chosen)) {
                        selected = i + 1;
                    }
                }
                new android.app.AlertDialog.Builder(ForsighSettingsActivity.this,
                        android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(Tr.t("Language"))
                        .setSingleChoiceItems(labels, selected, new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                String code = which == 0 ? "" : Tr.LANGUAGES[which - 1][0];
                                ForsighSettings.setText(ForsighSettingsActivity.this,
                                        ForsighSettings.KEY_PANEL_LANG, code);
                                dialog.dismiss();
                                recreate();
                            }
                        })
                        .show();
            }
        });
        return row;
    }

    private View themeRow(String title, final String key) {
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(title, 17, textColor(), false));
        String chosen = ForsighSettings.text(this, key, MapThemeHook.STOCK);
        String label = MapThemeHook.STOCK.equals(chosen) ? Tr.t(MapThemeHook.STOCK) : chosen;
        TextView sub = text(label, 13, mutedColor(), false);
        sub.setPadding(0, dp(3), 0, 0);
        column.addView(sub);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chevron = text("\u203A", 24, mutedColor(), false);
        chevron.setGravity(Gravity.CENTER);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(32), dp(32)));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                launch("io.github.forsigh.waze.extension.audioapps.settings.MapThemePickerActivity",
                        42, false, key);
            }
        });
        return row;
    }

    /**
     * Opens one of our own screens, and never takes Waze down if that screen is not in this build:
     * a row can outlive the patch that declared its target.
     */
    private void launch(String className, int requestCode, boolean fromSettings, String... extras) {
        try {
            Intent intent = Brand.carry(new Intent(), palette);
            intent.setClassName(this, className);
            if (fromSettings) {
                intent.putExtra("from_settings", true);
            }
            for (String extra : extras) {
                intent.putExtra("slot", extra);
            }
            startActivityForResult(intent, requestCode);
        } catch (Throwable ignored) {
            // Nothing to open: stay on this screen instead of dying.
        }
    }

    /**
     * The alert-distances sheet is a screen of its own, declared by its patch; a build without that
     * patch must not show the row at all (feature("alert_distances")) and a stale tap must not crash.
     */
    private void openAlertDistances() {
        try {
            Intent intent = Brand.carry(new Intent(), palette);
            intent.setClassName(this,
                    "io.github.forsigh.waze.extension.alertdistances.AlertDistancesActivity");
            int colour = panelColor();
            boolean dark = (Color.red(colour) + Color.green(colour) + Color.blue(colour)) / 3 < 128;
            intent.putExtra("night", dark);
            startActivityForResult(intent, 43);
        } catch (Throwable ignored) {
            // Nothing to open: stay on this screen instead of dying.
        }
    }

    private View linkRow(String title, String summary, Runnable action) {
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(title, 17, textColor(), false));
        TextView sub = text(summary, 13, mutedColor(), false);
        sub.setPadding(0, dp(3), 0, 0);
        column.addView(sub);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chevron = text("\u203A", 24, mutedColor(), false);
        chevron.setGravity(Gravity.CENTER);
        row.addView(chevron, new LinearLayout.LayoutParams(dp(32), dp(32)));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.run();
            }
        });
        return row;
    }

    private View infoRow(String title, String value) {
        LinearLayout row = rowShell();
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(text(title, 17, textColor(), false));
        TextView sub = text(value, 14, mutedColor(), false);
        sub.setPadding(0, dp(3), 0, 0);
        column.addView(sub);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    /**
     * A custom switch is invisible to TalkBack, so the row itself carries the name and the state;
     * otherwise a driver hears "button" and learns nothing.
     */
    private void describe(View row, String title, boolean on) {
        row.setContentDescription(title + ", " + Tr.t(on ? "On" : "Off"));
    }

    private LinearLayout rowShell() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        row.setPadding(dp(20), dp(12), dp(20), dp(12));
        row.setBackground(divider());
        return row;
    }

    private GradientDrawable divider() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(panelColor());
        return drawable;
    }

    private void paintSwitch(GradientDrawable track, View thumb, boolean on, boolean animate) {
        track.setColor(on ? accent() : (night ? Color.parseColor("#5F6368") : Color.parseColor("#BDC1C6")));
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) thumb.getLayoutParams();
        params.gravity = on ? (Gravity.CENTER_VERTICAL | Gravity.END) : (Gravity.CENTER_VERTICAL | Gravity.START);
        params.leftMargin = dp(4);
        params.rightMargin = on ? dp(4) : 0;
        if (!on) {
            params.leftMargin = dp(4);
        }
        thumb.setLayoutParams(params);
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        }
        return view;
    }

    // ------------------------------------------------------------------ restart bar

    private FrameLayout buildBar() {
        FrameLayout bar = new FrameLayout(this);
        bar.setBackgroundColor(barColor());
        bar.setVisibility(View.GONE);
        bar.setPadding(dp(20), dp(12), dp(20), dp(12));

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);

        barText = text("", 15, textColor(), true);
        column.addView(barText);

        barNote = text(Tr.t("If Android Auto is connected, the car screen drops while Waze restarts."),
                12, mutedColor(), false);
        barNote.setPadding(0, dp(4), 0, 0);
        column.addView(barNote);

        barAction = text(Tr.t("Restart now"), 15, accent(), true);
        barAction.setGravity(Gravity.END);
        barAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                restartWaze();
            }
        });

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setGravity(Gravity.CENTER_VERTICAL);
        body.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        body.addView(barAction, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        bar.addView(body, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return bar;
    }

    private void refreshBar() {
        final int pending = ForsighSettings.pendingCount(this);
        bar.post(new Runnable() {
            @Override
            public void run() {
            int extra = pending == 0 || bar.getVisibility() != View.VISIBLE
                    ? 0 : bar.getHeight() + dp(8);
            if (scroll != null && scroll.getPaddingBottom() != basePadBottom + extra) {
                scroll.setPadding(scroll.getPaddingLeft(), scroll.getPaddingTop(),
                        scroll.getPaddingRight(), basePadBottom + extra);
            }
            }
        });
        if (pending == 0) {
            bar.setVisibility(View.GONE);
            return;
        }
        barText.setText(pending == 1
                ? Tr.t("1 change will apply when Waze restarts")
                : Tr.f("%d changes will apply when Waze restarts", pending));
        bar.setVisibility(View.VISIBLE);
    }

    /** Same relaunch the audio picker uses: a fresh task, then this process goes away. */
    private void restartWaze() {
        ForsighSettings.clearPending(this);
        Context context = getApplicationContext();
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null || launch.getComponent() == null) {
            return;
        }
        Intent restart = Intent.makeRestartActivityTask(launch.getComponent());
        restart.setPackage(context.getPackageName());
        context.startActivity(restart);
        System.exit(0);
    }

    private void openStopSignsImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, 45);
        } catch (Throwable t) {
            android.widget.Toast.makeText(this, Tr.t("No file picker available"),
                    android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void showStopSignsFetchDialog() {
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setSingleLine(true);
        input.setHint(Tr.t("e.g. Netherlands or Berlin"));
        android.widget.FrameLayout wrap = new android.widget.FrameLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        wrap.setPadding(pad, pad / 2, pad, 0);
        wrap.addView(input);
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Tr.t("Fetch stop signs"))
                .setMessage(Tr.t("Enter a city or country name. Uses OpenStreetMap Overpass once; the pack stays offline."))
                .setView(wrap)
                .setPositiveButton(Tr.t("Fetch"), new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        final String region = input.getText().toString().trim();
                        if (region.length() < 2) {
                            android.widget.Toast.makeText(ForsighSettingsActivity.this,
                                    Tr.t("Enter a city or country name"), android.widget.Toast.LENGTH_SHORT).show();
                            return;
                        }
                        android.widget.Toast.makeText(ForsighSettingsActivity.this,
                                Tr.f("Fetching stop signs for %1$s...", region), android.widget.Toast.LENGTH_SHORT).show();
                        io.github.forsigh.waze.extension.audioapps.radars.StopSigns.fetchArea(
                                ForsighSettingsActivity.this, region,
                                new io.github.forsigh.waze.extension.audioapps.radars.StopSigns.FetchDone() {
                                    @Override
                                    public void done(final boolean ok, final int count, final String message) {
                                        runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (isFinishing()) return;
                                                android.widget.Toast.makeText(ForsighSettingsActivity.this,
                                                        message, android.widget.Toast.LENGTH_LONG).show();
                                                if (ok) recreate();
                                            }
                                        });
                                    }
                                });
                    }
                })
                .setNegativeButton(Tr.t("Cancel"), null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 41 && resultCode == RESULT_OK) {
            ForsighSettings.markPending(this, "audio_apps");
            refreshBar();
        }
        if (requestCode == 42 && resultCode == RESULT_OK) {
            // The picker wrote the preference and parked the change; redraw so the row shows it.
            recreate();
        }
        if (requestCode == 45 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            boolean ok = false;
            try {
                java.io.InputStream in = getContentResolver().openInputStream(data.getData());
                if (in != null) {
                    ok = io.github.forsigh.waze.extension.audioapps.radars.StopSigns
                            .importDatabase(this, in);
                    in.close();
                }
            } catch (Throwable t) {
                ok = false;
            }
            android.widget.Toast.makeText(this,
                    ok ? Tr.t("Stop signs database imported") : Tr.t("Not a stop signs database"),
                    android.widget.Toast.LENGTH_SHORT).show();
            if (ok) recreate();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshBar();
    }

    /** Waze's own dark-mode switch can flip while this screen is open; follow it instead of stale colours. */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        boolean nowNight = (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        Tr.init(this);
        if (nowNight != night || !Tr.lang().equals(lang)) {
            recreate();
        }
    }
}
