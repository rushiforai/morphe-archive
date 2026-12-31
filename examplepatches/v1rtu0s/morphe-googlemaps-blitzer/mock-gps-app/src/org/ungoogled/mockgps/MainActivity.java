package org.ungoogled.mockgps;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Controller for RouteMock GPS: detects patched/stock Google Maps packages,
 * lets the user choose preset, custom A->B (OSRM), or GPX routes, and launches Maps navigation.
 */
public final class MainActivity extends Activity implements MockLocationService.StateListener {
    private static final int REQ_PERMS_AND_START = 401;
    private static final int REQ_IMPORT_GPX = 402;

    private static final String[] KNOWN_MAPS_PACKAGES = {
            "org.ungoogled.android.apps.maps.microg",
            "org.ungoogled.android.apps.maps",
            "app.morphe.android.apps.maps",
            "app.revanced.android.apps.maps",
            "com.google.android.apps.maps"
    };

    private static final int BG_DARK = 0xFF0B0F17;
    private static final int CARD_BG = 0xFF131A27;
    private static final int CHIP_BG = 0xFF1C2638;
    private static final int BORDER = 0xFF233044;
    private static final int ACCENT = 0xFF22D3EE;
    private static final int EMERALD = 0xFF10B981;
    private static final int AMBER = 0xFFF59E0B;
    private static final int CORAL = 0xFFF43F5E;
    private static final int TEXT_PRI = 0xFFF1F5F9;
    private static final int TEXT_SEC = 0xFF94A3B8;

    private static final class MapsAppInfo {
        final String packageName;
        final String label;
        final boolean supportsNav;

        MapsAppInfo(String packageName, String label, boolean supportsNav) {
            this.packageName = packageName;
            this.label = label;
            this.supportsNav = supportsNav;
        }
    }

    private final ExecutorService netExec = Executors.newSingleThreadExecutor();
    private float dp;

    private TextView statusBadge;
    private TextView targetMapsChip;
    private LinearLayout setupBanner;
    private TextView setupBannerText;

    private TextView routeTitleText;
    private TextView routeSubText;
    private ProgressBar routeProgress;
    private TextView distanceText;
    private TextView nextTrapText;
    private TextView telemetryText;

    private TextView speedValueText;
    private SeekBar speedSeek;
    private Button loopToggleBtn;

    private Button primaryBtn;
    private Button restartBtn;
    private Button stopBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dp = getResources().getDisplayMetrics().density;
        MockLocationService.ensureLoaded(this);

        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(BG_DARK);
        outer.setOnApplyWindowInsetsListener((v, insets) -> {
            int top, bottom, left, right;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets sys = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout());
                top = sys.top;
                bottom = sys.bottom;
                left = sys.left;
                right = sys.right;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            v.setPadding(left, top, right, bottom);
            return insets;
        });

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(p(16), p(14), p(16), p(10));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView appTitle = new TextView(this);
        appTitle.setText("RouteMock GPS");
        appTitle.setTextColor(TEXT_PRI);
        appTitle.setTextSize(19f);
        appTitle.setTypeface(Typeface.DEFAULT_BOLD);
        titleCol.addView(appTitle);

        statusBadge = new TextView(this);
        statusBadge.setTextSize(12.5f);
        statusBadge.setTextColor(TEXT_SEC);
        titleCol.addView(statusBadge);
        header.addView(titleCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button navMapsBtn = pillButton("Nav in Maps", ACCENT, 0xFF041016);
        navMapsBtn.setOnClickListener(v -> launchMapsNavigation());
        header.addView(navMapsBtn);

        Button openMapsBtn = pillButton("Open Maps", CHIP_BG, TEXT_PRI);
        LinearLayout.LayoutParams omLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        omLp.leftMargin = p(6);
        openMapsBtn.setOnClickListener(v -> launchGoogleMaps());
        header.addView(openMapsBtn, omLp);
        outer.addView(header);

        // Compact target Maps package bar (tappable to switch between patched/stock Maps)
        LinearLayout targetRow = new LinearLayout(this);
        targetRow.setOrientation(LinearLayout.HORIZONTAL);
        targetRow.setGravity(Gravity.CENTER_VERTICAL);
        targetRow.setPadding(p(16), p(0), p(16), p(8));

        targetMapsChip = new TextView(this);
        targetMapsChip.setTextSize(12f);
        targetMapsChip.setTextColor(TEXT_SEC);
        targetMapsChip.setPadding(p(10), p(6), p(10), p(6));
        targetMapsChip.setBackground(roundedRect(CARD_BG, 8, BORDER));
        targetMapsChip.setOnClickListener(v -> showTargetMapsPickerDialog());
        targetRow.addView(targetMapsChip, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        outer.addView(targetRow);

        // Developer Options Mock Location setup banner (shown until granted)
        setupBanner = new LinearLayout(this);
        setupBanner.setOrientation(LinearLayout.HORIZONTAL);
        setupBanner.setGravity(Gravity.CENTER_VERTICAL);
        setupBanner.setPadding(p(14), p(10), p(14), p(10));
        setupBanner.setBackgroundColor(0xFF3B1D26);
        setupBanner.setVisibility(View.GONE);

        setupBannerText = new TextView(this);
        setupBannerText.setTextColor(0xFFFECDD3);
        setupBannerText.setTextSize(12.5f);
        setupBanner.addView(setupBannerText, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button devBtn = pillButton("Dev Options", CORAL, Color.WHITE);
        devBtn.setOnClickListener(v -> MockLocationService.openDeveloperOptions(this));
        setupBanner.addView(devBtn);
        outer.addView(setupBanner);

        // Scrollable center content
        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(p(16), p(6), p(16), p(12));

        // 1. Active Route Card
        LinearLayout routeCard = card();
        LinearLayout routeHdr = new LinearLayout(this);
        routeHdr.setOrientation(LinearLayout.HORIZONTAL);
        routeHdr.setGravity(Gravity.CENTER_VERTICAL);

        TextView routeHeading = new TextView(this);
        routeHeading.setText("ACTIVE ROUTE");
        routeHeading.setTextColor(ACCENT);
        routeHeading.setTextSize(11f);
        routeHeading.setTypeface(Typeface.DEFAULT_BOLD);
        routeHdr.addView(routeHeading, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button reverseBtn = pillButton("Reverse", CHIP_BG, TEXT_PRI);
        reverseBtn.setOnClickListener(v -> {
            MockRouteEngine.MockRoute cur = MockLocationService.activeRoute(this);
            MockRouteEngine.MockRoute rev = cur.reversed("rev_" + System.currentTimeMillis());
            MockLocationService.setActiveRoute(this, rev, false);
            Toast.makeText(this, "Reversed: " + rev.title, Toast.LENGTH_SHORT).show();
        });
        routeHdr.addView(reverseBtn);

        Button changeRouteBtn = pillButton("Change Route", ACCENT, 0xFF041016);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        crLp.leftMargin = p(6);
        changeRouteBtn.setOnClickListener(v -> showRouteChooserDialog());
        routeHdr.addView(changeRouteBtn, crLp);
        routeCard.addView(routeHdr);

        routeTitleText = new TextView(this);
        routeTitleText.setTextColor(TEXT_PRI);
        routeTitleText.setTextSize(16.5f);
        routeTitleText.setTypeface(Typeface.DEFAULT_BOLD);
        routeTitleText.setPadding(0, p(6), 0, p(2));
        routeCard.addView(routeTitleText);

        routeSubText = new TextView(this);
        routeSubText.setTextColor(TEXT_SEC);
        routeSubText.setTextSize(12.5f);
        routeSubText.setPadding(0, 0, 0, p(12));
        routeCard.addView(routeSubText);

        routeProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        routeProgress.setMax(1000);
        routeCard.addView(routeProgress, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, p(8)));

        LinearLayout distRow = new LinearLayout(this);
        distRow.setOrientation(LinearLayout.HORIZONTAL);
        distRow.setPadding(0, p(8), 0, p(6));
        distanceText = new TextView(this);
        distanceText.setTextColor(TEXT_PRI);
        distanceText.setTextSize(13f);
        distanceText.setTypeface(Typeface.DEFAULT_BOLD);
        distRow.addView(distanceText, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        telemetryText = new TextView(this);
        telemetryText.setTextColor(TEXT_SEC);
        telemetryText.setTextSize(12f);
        distRow.addView(telemetryText);
        routeCard.addView(distRow);

        nextTrapText = new TextView(this);
        nextTrapText.setTextSize(13f);
        nextTrapText.setTypeface(Typeface.DEFAULT_BOLD);
        nextTrapText.setPadding(p(10), p(8), p(10), p(8));
        nextTrapText.setBackground(roundedRect(0xFF1A2333, 8, BORDER));
        routeCard.addView(nextTrapText);

        body.addView(routeCard);

        // 2. Speed & Loop Card
        LinearLayout speedCard = card();
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        scLp.topMargin = p(12);
        speedCard.setLayoutParams(scLp);

        LinearLayout spdHdr = new LinearLayout(this);
        spdHdr.setOrientation(LinearLayout.HORIZONTAL);
        spdHdr.setGravity(Gravity.CENTER_VERTICAL);
        TextView spdLbl = new TextView(this);
        spdLbl.setText("DRIVE SPEED");
        spdLbl.setTextColor(TEXT_SEC);
        spdLbl.setTextSize(11.5f);
        spdLbl.setTypeface(Typeface.DEFAULT_BOLD);
        spdHdr.addView(spdLbl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        speedValueText = new TextView(this);
        speedValueText.setTextColor(ACCENT);
        speedValueText.setTextSize(18f);
        speedValueText.setTypeface(Typeface.DEFAULT_BOLD);
        spdHdr.addView(speedValueText);
        speedCard.addView(spdHdr);

        speedSeek = new SeekBar(this);
        speedSeek.setMax(160);
        speedSeek.setPadding(p(4), p(10), p(4), p(8));
        speedSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    speedValueText.setText(progress + " km/h");
                    MockLocationService.setTargetSpeedKmh(MainActivity.this, progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        speedCard.addView(speedSeek);

        LinearLayout quickRow = new LinearLayout(this);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        quickRow.setGravity(Gravity.CENTER_VERTICAL);
        quickRow.setPadding(0, p(4), 0, 0);
        int[] quickSpeeds = {30, 50, 60, 80};
        for (int qs : quickSpeeds) {
            Button qb = pillButton(qs + "", CHIP_BG, TEXT_PRI);
            qb.setOnClickListener(v -> MockLocationService.setTargetSpeedKmh(this, qs));
            LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            qlp.rightMargin = p(6);
            quickRow.addView(qb, qlp);
        }

        View spacer = new View(this);
        quickRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        loopToggleBtn = pillButton("Loop: ON", CHIP_BG, ACCENT);
        loopToggleBtn.setOnClickListener(v -> {
            MockLocationService.Snapshot cur = MockLocationService.snapshot(this);
            MockLocationService.setLoopAtEnd(this, !cur.loopAtEnd);
        });
        quickRow.addView(loopToggleBtn);
        speedCard.addView(quickRow);

        body.addView(speedCard);

        // Quick usage note
        TextView hint = new TextView(this);
        hint.setText("Tip: Tap Change Route to plan any Start \u2192 Destination road route, paste a Maps link, or import a .gpx track. Tap Target Maps above to switch patched/stock Maps.");
        hint.setTextColor(TEXT_SEC);
        hint.setTextSize(12f);
        hint.setPadding(p(4), p(12), p(4), 0);
        body.addView(hint);

        scroll.addView(body);
        outer.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Bottom Playback Controls
        LinearLayout actionRow = new LinearLayout(this);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        actionRow.setGravity(Gravity.CENTER_VERTICAL);
        actionRow.setBackgroundColor(CARD_BG);
        actionRow.setPadding(p(16), p(12), p(16), p(14));

        primaryBtn = bigButton("START MOCK GPS", EMERALD, 0xFF04120C);
        primaryBtn.setOnClickListener(v -> onPrimaryAction());
        actionRow.addView(primaryBtn, new LinearLayout.LayoutParams(0, p(48), 1.8f));

        restartBtn = bigButton("0%", CHIP_BG, TEXT_PRI);
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(0, p(48), 0.55f);
        rLp.leftMargin = p(8);
        restartBtn.setOnClickListener(v -> MockLocationService.sendServiceAction(this, MockLocationService.ACTION_RESTART_ROUTE));
        actionRow.addView(restartBtn, rLp);

        stopBtn = bigButton("STOP", CORAL, Color.WHITE);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, p(48), 0.85f);
        sLp.leftMargin = p(8);
        stopBtn.setOnClickListener(v -> MockLocationService.sendServiceAction(this, MockLocationService.ACTION_STOP));
        actionRow.addView(stopBtn, sLp);

        outer.addView(actionRow);

        setContentView(outer);
        outer.requestApplyInsets();
        syncUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        MockLocationService.addListener(this);
        syncUi();
    }

    @Override
    protected void onPause() {
        MockLocationService.removeListener(this);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        netExec.shutdownNow();
        super.onDestroy();
    }

    @Override
    public void onMockStateChanged() {
        runOnUiThread(this::syncUi);
    }

    private void onPrimaryAction() {
        MockLocationService.Snapshot s = MockLocationService.snapshot(this);
        if (s.running) {
            MockLocationService.sendServiceAction(this, MockLocationService.ACTION_TOGGLE_PAUSE);
            return;
        }
        if (!hasRequiredPermissions()) {
            requestRequiredPermissions();
            return;
        }
        if (!MockLocationService.isMockLocationAllowed(this)) {
            Toast.makeText(this,
                    "Pick 'RouteMock GPS' under Developer options \u2192 Select mock location app",
                    Toast.LENGTH_LONG).show();
            MockLocationService.openDeveloperOptions(this);
            return;
        }
        MockLocationService.sendServiceAction(this, MockLocationService.ACTION_START);
    }

    private boolean hasRequiredPermissions() {
        boolean fine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarse = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        return fine || coarse;
    }

    private void requestRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.POST_NOTIFICATIONS
            }, REQ_PERMS_AND_START);
        } else {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, REQ_PERMS_AND_START);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMS_AND_START && hasRequiredPermissions()) {
            onPrimaryAction();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_IMPORT_GPX && resultCode == RESULT_OK && data != null && data.getData() != null) {
            importGpxUri(data.getData());
        }
    }

    private void syncUi() {
        MockLocationService.Snapshot s = MockLocationService.snapshot(this);
        MockRouteEngine.MockRoute route = s.route != null ? s.route : MockRouteEngine.defaultMockRoute();
        boolean mockAllowed = MockLocationService.isMockLocationAllowed(this);

        MapsAppInfo targetMaps = resolveTargetMapsApp();
        if (targetMaps != null) {
            targetMapsChip.setText("Target Maps: " + targetMaps.label + " (" + targetMaps.packageName + ") \u00B7 Tap to switch");
            targetMapsChip.setTextColor(TEXT_SEC);
        } else {
            targetMapsChip.setText("No Google Maps app detected \u00B7 Tap to pick or enter package");
            targetMapsChip.setTextColor(AMBER);
        }

        if (s.errorMsg != null) {
            setupBanner.setVisibility(View.VISIBLE);
            setupBannerText.setText(s.errorMsg);
        } else if (!mockAllowed) {
            setupBanner.setVisibility(View.VISIBLE);
            setupBannerText.setText("Setup required: Developer options \u2192 Select mock location app \u2192 RouteMock GPS");
        } else {
            setupBanner.setVisibility(View.GONE);
        }

        if (s.running) {
            int pct = (int) Math.round((s.traveledM / Math.max(1.0, s.totalLengthM)) * 100.0);
            if (s.paused) {
                statusBadge.setText("PAUSED \u00B7 " + pct + "%");
                statusBadge.setTextColor(AMBER);
            } else {
                statusBadge.setText(String.format(Locale.ROOT, "DRIVING \u00B7 %.0f km/h \u00B7 %d%%",
                        s.liveSpeedKmh, pct));
                statusBadge.setTextColor(ACCENT);
            }
        } else {
            statusBadge.setText(mockAllowed ? "Ready \u00B7 Mock location granted" : "Mock app not selected yet");
            statusBadge.setTextColor(mockAllowed ? TEXT_SEC : AMBER);
        }

        routeTitleText.setText(route.title);
        routeSubText.setText(route.subtitle);

        int prog = (int) Math.round((s.traveledM / Math.max(1.0, s.totalLengthM)) * 1000.0);
        routeProgress.setProgress(Math.max(0, Math.min(1000, prog)));
        distanceText.setText(String.format(Locale.ROOT, "%d / %d m",
                Math.round(s.traveledM), Math.round(s.totalLengthM)));
        telemetryText.setText(String.format(Locale.ROOT, "%.5f, %.5f", s.curLat, s.curLng));

        if (route.traps.length == 0) {
            long remDestM = Math.max(0L, Math.round(s.totalLengthM - s.traveledM));
            if (remDestM <= 5L) {
                nextTrapText.setText("Arrived at route destination");
                nextTrapText.setTextColor(EMERALD);
            } else {
                nextTrapText.setText("Destination ahead: " + MockRouteEngine.formatDistance(remDestM));
                nextTrapText.setTextColor(ACCENT);
            }
        } else {
            MockRouteEngine.FixedTrap nextTrap = route.nextTrapAhead(s.traveledM);
            if (nextTrap != null) {
                long remM = Math.max(0L, Math.round(nextTrap.distAlongRouteM - s.traveledM));
                nextTrapText.setText(String.format(Locale.ROOT,
                        "Fixed %d km/h Blitzer ahead: %d m (%s)",
                        nextTrap.limitKmh, remM, nextTrap.name));
                nextTrapText.setTextColor(remM <= 250 ? CORAL : AMBER);
            } else {
                nextTrapText.setText("All fixed speed traps passed on this run");
                nextTrapText.setTextColor(EMERALD);
            }
        }

        int spd = Math.round(s.targetSpeedKmh);
        if (speedSeek.getProgress() != spd) speedSeek.setProgress(Math.min(160, spd));
        speedValueText.setText(spd + " km/h");

        loopToggleBtn.setText(s.loopAtEnd ? "Loop: ON" : "Loop: OFF");
        loopToggleBtn.setTextColor(s.loopAtEnd ? ACCENT : TEXT_SEC);

        if (!s.running) {
            primaryBtn.setText("START MOCK GPS");
            primaryBtn.setBackground(roundedRect(EMERALD, 12, 0));
            primaryBtn.setTextColor(0xFF04120C);
            stopBtn.setEnabled(false);
            stopBtn.setAlpha(0.45f);
        } else {
            primaryBtn.setText(s.paused ? "RESUME" : "PAUSE");
            primaryBtn.setBackground(roundedRect(s.paused ? ACCENT : AMBER, 12, 0));
            primaryBtn.setTextColor(0xFF061018);
            stopBtn.setEnabled(true);
            stopBtn.setAlpha(1f);
        }
    }

    private List<MapsAppInfo> discoverMapsApps() {
        PackageManager pm = getPackageManager();
        Map<String, MapsAppInfo> found = new LinkedHashMap<>();

        // 1. Check known patched & stock Maps packages in priority order
        for (String pkg : KNOWN_MAPS_PACKAGES) {
            MapsAppInfo info = inspectPackage(pm, pkg, true);
            if (info != null) {
                found.put(pkg, info);
            }
        }

        // 2. User-saved custom package (if still installed)
        String saved = MockLocationService.getPreferredMapsPackage(this);
        if (saved != null && !saved.isEmpty() && !found.containsKey(saved)) {
            MapsAppInfo info = inspectPackage(pm, saved, supportsNavIntent(pm, saved));
            if (info != null) {
                found.put(saved, info);
            }
        }

        // 3. Query any custom-renamed Maps APK handling google.navigation:
        try {
            Intent navProbe = new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=52.5,13.4&mode=d"));
            List<ResolveInfo> navHandlers = pm.queryIntentActivities(navProbe, 0);
            for (ResolveInfo ri : navHandlers) {
                if (ri.activityInfo == null || ri.activityInfo.packageName == null) continue;
                String pkg = ri.activityInfo.packageName;
                if (!found.containsKey(pkg)) {
                    String lbl = ri.loadLabel(pm).toString();
                    found.put(pkg, new MapsAppInfo(pkg, lbl, true));
                }
            }
        } catch (Throwable ignored) {}

        // 4. Fallback geo: handlers that look like Maps/Navigation apps
        try {
            Intent geoProbe = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:52.5,13.4"));
            List<ResolveInfo> geoHandlers = pm.queryIntentActivities(geoProbe, 0);
            for (ResolveInfo ri : geoHandlers) {
                if (ri.activityInfo == null || ri.activityInfo.packageName == null) continue;
                String pkg = ri.activityInfo.packageName;
                if (found.containsKey(pkg)) continue;
                String lbl = ri.loadLabel(pm).toString();
                String combined = (pkg + " " + lbl).toLowerCase(Locale.ROOT);
                if (combined.contains("maps") || combined.contains("nav")) {
                    found.put(pkg, new MapsAppInfo(pkg, lbl, supportsNavIntent(pm, pkg)));
                }
            }
        } catch (Throwable ignored) {}

        return new ArrayList<>(found.values());
    }

    private MapsAppInfo inspectPackage(PackageManager pm, String pkg, boolean fallbackSupportsNav) {
        try {
            ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
            CharSequence cs = pm.getApplicationLabel(ai);
            String label = cs != null && cs.length() > 0 ? cs.toString() : pkg;
            return new MapsAppInfo(pkg, label, fallbackSupportsNav || supportsNavIntent(pm, pkg));
        } catch (Throwable t) {
            return null;
        }
    }

    private boolean supportsNavIntent(PackageManager pm, String pkg) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=52.5,13.4&mode=d"));
            i.setPackage(pkg);
            return !pm.queryIntentActivities(i, 0).isEmpty();
        } catch (Throwable t) {
            return false;
        }
    }

    private MapsAppInfo resolveTargetMapsApp() {
        List<MapsAppInfo> apps = discoverMapsApps();
        String preferred = MockLocationService.getPreferredMapsPackage(this);
        if (apps.isEmpty()) {
            return (preferred != null && !preferred.isEmpty())
                    ? new MapsAppInfo(preferred, preferred, true)
                    : null;
        }
        if (preferred != null && !preferred.isEmpty()) {
            for (MapsAppInfo info : apps) {
                if (preferred.equals(info.packageName)) return info;
            }
        }
        return apps.get(0);
    }

    private void showTargetMapsPickerDialog() {
        List<MapsAppInfo> apps = discoverMapsApps();
        MapsAppInfo active = resolveTargetMapsApp();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(p(16), p(12), p(16), p(8));

        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("Select Target Maps App");

        final AlertDialog[] holder = new AlertDialog[1];

        if (apps.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No Google Maps installation was auto-detected. Enter the custom package name of your patched Maps app below.");
            empty.setTextSize(13f);
            empty.setPadding(0, 0, 0, p(10));
            root.addView(empty);
        } else {
            for (MapsAppInfo info : apps) {
                boolean selected = active != null && active.packageName.equals(info.packageName);
                Button item = new Button(this);
                item.setAllCaps(false);
                item.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                item.setText((selected ? "\u2713  " : "    ") + info.label + "\n    " + info.packageName);
                item.setTextColor(selected ? ACCENT : TEXT_PRI);
                item.setBackground(roundedRect(selected ? CHIP_BG : CARD_BG, 10, selected ? ACCENT : BORDER));
                item.setPadding(p(12), p(10), p(12), p(10));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = p(8);
                item.setOnClickListener(v -> {
                    MockLocationService.setPreferredMapsPackage(this, info.packageName);
                    syncUi();
                    if (holder[0] != null) holder[0].dismiss();
                });
                root.addView(item, lp);
            }
        }

        Button customPkgBtn = pillButton("Enter custom package name...", CHIP_BG, ACCENT);
        customPkgBtn.setOnClickListener(v -> {
            if (holder[0] != null) holder[0].dismiss();
            showCustomPackageInputDialog();
        });
        root.addView(customPkgBtn);

        b.setView(root);
        b.setNegativeButton("Close", null);
        holder[0] = b.show();
    }

    private void showCustomPackageInputDialog() {
        EditText input = new EditText(this);
        input.setHint("org.ungoogled.android.apps.maps");
        String cur = MockLocationService.getPreferredMapsPackage(this);
        if (cur != null) input.setText(cur);
        input.setSingleLine(true);

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(p(18), p(12), p(18), p(6));
        wrap.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Custom Maps Package Name")
                .setMessage("Useful if you renamed Maps to a custom package outside Android's default visibility list.")
                .setView(wrap)
                .setPositiveButton("Save", (d, w) -> {
                    String pkg = input.getText().toString().trim();
                    if (!pkg.isEmpty()) {
                        MockLocationService.setPreferredMapsPackage(this, pkg);
                        syncUi();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRouteChooserDialog() {
        MockRouteEngine.MockRoute curRoute = MockLocationService.activeRoute(this);
        List<MockRouteEngine.MockRoute> presets = MockRouteEngine.presetRoutes();
        List<MockRouteEngine.MockRoute> saved = MockLocationService.loadSavedCustomRoutes(this);

        ScrollView scroll = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(p(16), p(10), p(16), p(10));

        final AlertDialog[] dlgRef = new AlertDialog[1];

        // Action buttons for planning or importing routes
        LinearLayout createRow = new LinearLayout(this);
        createRow.setOrientation(LinearLayout.HORIZONTAL);
        Button planBtn = bigButton("Plan A \u2192 B Route", ACCENT, 0xFF041016);
        planBtn.setOnClickListener(v -> {
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            showCustomRoutePlannerDialog();
        });
        createRow.addView(planBtn, new LinearLayout.LayoutParams(0, p(44), 1f));

        Button gpxBtn = bigButton("Import .GPX", CHIP_BG, TEXT_PRI);
        LinearLayout.LayoutParams gpLp = new LinearLayout.LayoutParams(0, p(44), 0.75f);
        gpLp.leftMargin = p(8);
        gpxBtn.setOnClickListener(v -> {
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            launchGpxPicker();
        });
        createRow.addView(gpxBtn, gpLp);
        box.addView(createRow);

        TextView presetHdr = new TextView(this);
        presetHdr.setText("BUILT-IN TEST ROUTES");
        presetHdr.setTextColor(ACCENT);
        presetHdr.setTextSize(11f);
        presetHdr.setTypeface(Typeface.DEFAULT_BOLD);
        presetHdr.setPadding(0, p(14), 0, p(6));
        box.addView(presetHdr);

        for (MockRouteEngine.MockRoute r : presets) {
            box.addView(routeOptionRow(r, r.id.equals(curRoute.id), false, () -> {
                MockLocationService.setActiveRoute(this, r, false);
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            }, null));
        }

        if (!saved.isEmpty()) {
            TextView savedHdr = new TextView(this);
            savedHdr.setText("SAVED CUSTOM ROUTES");
            savedHdr.setTextColor(ACCENT);
            savedHdr.setTextSize(11f);
            savedHdr.setTypeface(Typeface.DEFAULT_BOLD);
            savedHdr.setPadding(0, p(10), 0, p(6));
            box.addView(savedHdr);

            for (MockRouteEngine.MockRoute r : saved) {
                box.addView(routeOptionRow(r, r.id.equals(curRoute.id), true, () -> {
                    MockLocationService.setActiveRoute(this, r, false);
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                }, () -> {
                    MockLocationService.deleteSavedCustomRoute(this, r.id);
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                    showRouteChooserDialog();
                }));
            }
        }

        scroll.addView(box);
        dlgRef[0] = new AlertDialog.Builder(this)
                .setTitle("Choose or Create Route")
                .setView(scroll)
                .setNegativeButton("Close", null)
                .show();
    }

    private LinearLayout routeOptionRow(MockRouteEngine.MockRoute r, boolean selected, boolean deletable,
                                        Runnable onSelect, Runnable onDelete) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(roundedRect(selected ? CHIP_BG : CARD_BG, 10, selected ? ACCENT : BORDER));
        row.setPadding(p(12), p(10), p(10), p(10));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = p(8);
        row.setLayoutParams(rlp);

        LinearLayout txtCol = new LinearLayout(this);
        txtCol.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText((selected ? "\u2713 " : "") + r.title);
        t.setTextColor(selected ? ACCENT : TEXT_PRI);
        t.setTextSize(14f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        txtCol.addView(t);

        TextView sub = new TextView(this);
        sub.setText(r.subtitle);
        sub.setTextColor(TEXT_SEC);
        sub.setTextSize(12f);
        txtCol.addView(sub);
        row.addView(txtCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.setOnClickListener(v -> onSelect.run());

        if (deletable && onDelete != null) {
            Button del = pillButton("\u2715", 0xFF331C24, CORAL);
            del.setOnClickListener(v -> onDelete.run());
            row.addView(del);
        }
        return row;
    }

    private void showCustomRoutePlannerDialog() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(p(16), p(10), p(16), p(8));

        TextView help = new TextView(this);
        help.setText("Enter street addresses, places, lat,lng coordinates, or paste a Google Maps share link.");
        help.setTextSize(12.5f);
        help.setPadding(0, 0, 0, p(10));
        root.addView(help);

        TextView startLbl = new TextView(this);
        startLbl.setText("Start");
        startLbl.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(startLbl);

        LinearLayout startRow = new LinearLayout(this);
        startRow.setOrientation(LinearLayout.HORIZONTAL);
        startRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText startInput = new EditText(this);
        startInput.setHint("e.g. Alexanderplatz Berlin or 52.5219, 13.4132");
        startInput.setInputType(InputType.TYPE_CLASS_TEXT);
        startInput.setSingleLine(true);
        startRow.addView(startInput, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button curPosBtn = pillButton("Current", CHIP_BG, ACCENT);
        curPosBtn.setOnClickListener(v -> {
            double[] pos = resolveBestCurrentCoords();
            startInput.setText(String.format(Locale.ROOT, "%.5f, %.5f", pos[0], pos[1]));
        });
        startRow.addView(curPosBtn);
        root.addView(startRow);

        TextView endLbl = new TextView(this);
        endLbl.setText("Destination");
        endLbl.setTypeface(Typeface.DEFAULT_BOLD);
        endLbl.setPadding(0, p(8), 0, 0);
        root.addView(endLbl);

        EditText endInput = new EditText(this);
        endInput.setHint("e.g. Potsdamer Platz Berlin or Maps link");
        endInput.setInputType(InputType.TYPE_CLASS_TEXT);
        endInput.setSingleLine(true);
        root.addView(endInput);

        TextView nameLbl = new TextView(this);
        nameLbl.setText("Route label (optional)");
        nameLbl.setTypeface(Typeface.DEFAULT_BOLD);
        nameLbl.setPadding(0, p(8), 0, 0);
        root.addView(nameLbl);

        EditText nameInput = new EditText(this);
        nameInput.setHint("Auto-generated if left blank");
        nameInput.setSingleLine(true);
        root.addView(nameInput);

        TextView statusMsg = new TextView(this);
        statusMsg.setTextSize(12.5f);
        statusMsg.setPadding(0, p(8), 0, 0);
        statusMsg.setVisibility(View.GONE);
        root.addView(statusMsg);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("Plan Custom Road Route")
                .setView(root)
                .setPositiveButton("Build Route", null)
                .setNegativeButton("Cancel", null)
                .create();
        dlg.show();

        Button buildBtn = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
        buildBtn.setOnClickListener(v -> {
            String startRaw = startInput.getText().toString().trim();
            String endRaw = endInput.getText().toString().trim();
            String customTitle = nameInput.getText().toString().trim();
            if (startRaw.isEmpty() || endRaw.isEmpty()) {
                statusMsg.setVisibility(View.VISIBLE);
                statusMsg.setTextColor(CORAL);
                statusMsg.setText("Please enter both Start and Destination.");
                return;
            }
            buildBtn.setEnabled(false);
            statusMsg.setVisibility(View.VISIBLE);
            statusMsg.setTextColor(ACCENT);
            statusMsg.setText("Resolving start & destination and fetching road route...");

            netExec.execute(() -> {
                try {
                    MockRouteEngine.PlaceCandidate startPt = resolvePlaceOrCoords(startRaw, "Start");
                    MockRouteEngine.PlaceCandidate endPt = resolvePlaceOrCoords(endRaw, "Destination");
                    String osrmUrl = String.format(Locale.ROOT,
                            "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson",
                            startPt.lng, startPt.lat, endPt.lng, endPt.lat);
                    String osrmJson = httpGetString(osrmUrl);
                    String finalTitle = !customTitle.isEmpty()
                            ? customTitle
                            : startPt.label + " \u2192 " + endPt.label;
                    MockRouteEngine.MockRoute built = MockRouteEngine.parseOsrmRouteJson(
                            "custom_" + System.currentTimeMillis(), finalTitle, osrmJson);
                    runOnUiThread(() -> {
                        MockLocationService.setActiveRoute(this, built, true);
                        Toast.makeText(this, "Route ready: " + built.title, Toast.LENGTH_SHORT).show();
                        dlg.dismiss();
                    });
                } catch (Throwable err) {
                    String msg = err.getMessage() != null ? err.getMessage() : err.getClass().getSimpleName();
                    runOnUiThread(() -> {
                        buildBtn.setEnabled(true);
                        statusMsg.setVisibility(View.VISIBLE);
                        statusMsg.setTextColor(CORAL);
                        statusMsg.setText("Failed: " + msg);
                    });
                }
            });
        });
    }

    private double[] resolveBestCurrentCoords() {
        MockLocationService.Snapshot s = MockLocationService.snapshot(this);
        if (s.running) {
            return new double[]{s.curLat, s.curLng};
        }
        try {
            if (hasRequiredPermissions()) {
                LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
                if (lm != null) {
                    Location gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    if (gps != null) return new double[]{gps.getLatitude(), gps.getLongitude()};
                    Location net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                    if (net != null) return new double[]{net.getLatitude(), net.getLongitude()};
                }
            }
        } catch (Throwable ignored) {}
        return new double[]{s.curLat, s.curLng};
    }

    private MockRouteEngine.PlaceCandidate resolvePlaceOrCoords(String raw, String role) throws Exception {
        double[] coords = MockRouteEngine.parseCoordsFromText(raw);
        if (coords != null) {
            String lbl = String.format(Locale.ROOT, "%.4f, %.4f", coords[0], coords[1]);
            return new MockRouteEngine.PlaceCandidate(coords[0], coords[1], lbl);
        }
        String url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=1&q="
                + URLEncoder.encode(raw, "UTF-8");
        String body = httpGetString(url);
        MockRouteEngine.PlaceCandidate cand = MockRouteEngine.parseNominatimJson(body);
        if (cand == null) {
            throw new IllegalArgumentException(role + " not found: \"" + raw + "\"");
        }
        return cand;
    }

    private static String httpGetString(String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(15_000);
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "RouteMockGPS/1.1 (UngoogledMaps-Companion)");
        conn.setRequestProperty("Accept", "application/json");
        int code = conn.getResponseCode();
        InputStream stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        String body = readStreamUtf8(stream);
        if (code < 200 || code >= 300) {
            throw new IllegalStateException("HTTP " + code + (body.isEmpty() ? "" : ": " + body));
        }
        return body;
    }

    private static String readStreamUtf8(InputStream in) throws Exception {
        if (in == null) return "";
        try (InputStream src = in; ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = src.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private void launchGpxPicker() {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        pick.setType("*/*");
        try {
            startActivityForResult(pick, REQ_IMPORT_GPX);
        } catch (Throwable t) {
            Toast.makeText(this, "No file picker available on device", Toast.LENGTH_SHORT).show();
        }
    }

    private void importGpxUri(Uri uri) {
        netExec.execute(() -> {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                String xml = readStreamUtf8(is);
                String nameHint = uri.getLastPathSegment();
                if (nameHint != null) {
                    int slash = nameHint.lastIndexOf('/');
                    if (slash >= 0) nameHint = nameHint.substring(slash + 1);
                    if (nameHint.toLowerCase(Locale.ROOT).endsWith(".gpx")) {
                        nameHint = nameHint.substring(0, nameHint.length() - 4);
                    }
                }
                MockRouteEngine.MockRoute route = MockRouteEngine.parseGpx(
                        "gpx_" + System.currentTimeMillis(), nameHint, xml);
                runOnUiThread(() -> {
                    MockLocationService.setActiveRoute(this, route, true);
                    Toast.makeText(this, "Imported GPX: " + route.title, Toast.LENGTH_SHORT).show();
                });
            } catch (Throwable err) {
                String msg = err.getMessage() != null ? err.getMessage() : "Could not read GPX track";
                runOnUiThread(() -> Toast.makeText(this, "GPX import failed: " + msg, Toast.LENGTH_LONG).show());
            }
        });
    }

    private void launchMapsNavigation() {
        MapsAppInfo target = resolveTargetMapsApp();
        if (target == null) {
            Toast.makeText(this, "No Google Maps app found. Tap Target Maps to pick package.", Toast.LENGTH_LONG).show();
            return;
        }
        MockRouteEngine.RouteGeometry g = MockLocationService.activeRoute(this).geometry;
        String navUri = String.format(Locale.ROOT, "google.navigation:q=%.6f,%.6f&mode=d",
                g.endLat(), g.endLng());
        try {
            Intent nav = new Intent(Intent.ACTION_VIEW, Uri.parse(navUri));
            nav.setPackage(target.packageName);
            nav.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(nav);
            return;
        } catch (Throwable ignored) {}

        try {
            String webDir = String.format(Locale.ROOT,
                    "https://maps.google.com/?daddr=%.6f,%.6f&directionsmode=driving",
                    g.endLat(), g.endLng());
            Intent dir = new Intent(Intent.ACTION_VIEW, Uri.parse(webDir));
            dir.setPackage(target.packageName);
            dir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(dir);
            return;
        } catch (Throwable ignored) {}

        launchGoogleMaps();
    }

    private void launchGoogleMaps() {
        MapsAppInfo target = resolveTargetMapsApp();
        if (target == null) {
            Toast.makeText(this, "No Google Maps app found. Tap Target Maps to pick package.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            Intent maps = getPackageManager().getLaunchIntentForPackage(target.packageName);
            if (maps != null) {
                maps.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(maps);
                return;
            }
        } catch (Throwable ignored) {}

        try {
            MockLocationService.Snapshot s = MockLocationService.snapshot(this);
            Intent geo = new Intent(Intent.ACTION_VIEW, Uri.parse(
                    String.format(Locale.ROOT, "geo:%.6f,%.6f?q=%.6f,%.6f",
                            s.curLat, s.curLng, s.curLat, s.curLng)));
            geo.setPackage(target.packageName);
            geo.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(geo);
        } catch (Throwable t) {
            Toast.makeText(this, "Could not launch " + target.packageName, Toast.LENGTH_SHORT).show();
        }
    }

    private int p(int dps) {
        return Math.round(dps * dp);
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(roundedRect(CARD_BG, 14, BORDER));
        l.setPadding(p(14), p(14), p(14), p(14));
        return l;
    }

    private GradientDrawable roundedRect(int fill, int radiusDp, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(p(radiusDp));
        if (stroke != 0) d.setStroke(Math.max(1, p(1)), stroke);
        return d;
    }

    private Button pillButton(String label, int bg, int fg) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(12f);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(fg);
        b.setBackground(roundedRect(bg, 10, 0));
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setPadding(p(11), p(7), p(11), p(7));
        return b;
    }

    private Button bigButton(String label, int bg, int fg) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(14f);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(fg);
        b.setBackground(roundedRect(bg, 12, 0));
        b.setMinHeight(0);
        b.setMinimumHeight(p(46));
        return b;
    }
}
