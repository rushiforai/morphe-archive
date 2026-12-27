package org.ungoogled.mockgps;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * Simple, distraction-free controller for the built-in Berlin Reichpietschufer
 * speed-trap test drive. One tap to start mocking GPS, one tap to open Google Maps navigation.
 */
public final class MainActivity extends Activity implements MockLocationService.StateListener {
    private static final int REQ_PERMS_AND_START = 401;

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

    private float dp;

    private TextView statusBadge;
    private LinearLayout setupBanner;
    private TextView setupBannerText;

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

        // 1. Preselected Test Route Card
        LinearLayout routeCard = card();
        TextView routeHeading = new TextView(this);
        routeHeading.setText("PRESELECTED TEST ROUTE");
        routeHeading.setTextColor(ACCENT);
        routeHeading.setTextSize(11f);
        routeHeading.setTypeface(Typeface.DEFAULT_BOLD);
        routeCard.addView(routeHeading);

        TextView routeTitle = new TextView(this);
        routeTitle.setText(MockRouteEngine.ROUTE_TITLE);
        routeTitle.setTextColor(TEXT_PRI);
        routeTitle.setTextSize(16.5f);
        routeTitle.setTypeface(Typeface.DEFAULT_BOLD);
        routeTitle.setPadding(0, p(4), 0, p(2));
        routeCard.addView(routeTitle);

        TextView routeSub = new TextView(this);
        routeSub.setText(MockRouteEngine.ROUTE_SUBTITLE);
        routeSub.setTextColor(TEXT_SEC);
        routeSub.setTextSize(12.5f);
        routeSub.setPadding(0, 0, 0, p(12));
        routeCard.addView(routeSub);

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
        hint.setText("Tip: Press START MOCK GPS, then tap Nav in Maps to drive past both fixed 50 km/h Blitzer cameras right away.");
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

    private void syncUi() {
        MockLocationService.Snapshot s = MockLocationService.snapshot(this);
        boolean mockAllowed = MockLocationService.isMockLocationAllowed(this);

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

        int prog = (int) Math.round((s.traveledM / Math.max(1.0, s.totalLengthM)) * 1000.0);
        routeProgress.setProgress(Math.max(0, Math.min(1000, prog)));
        distanceText.setText(String.format(Locale.ROOT, "%d / %d m",
                Math.round(s.traveledM), Math.round(s.totalLengthM)));
        telemetryText.setText(String.format(Locale.ROOT, "%.5f, %.5f", s.curLat, s.curLng));

        MockRouteEngine.FixedTrap nextTrap = MockRouteEngine.nextTrapAhead(s.traveledM);
        if (nextTrap != null) {
            long remM = Math.max(0L, Math.round(nextTrap.distAlongRouteM - s.traveledM));
            nextTrapText.setText(String.format(Locale.ROOT,
                    "Fixed %d km/h Blitzer ahead: %d m (%s)",
                    nextTrap.limitKmh, remM, nextTrap.name));
            nextTrapText.setTextColor(remM <= 250 ? CORAL : AMBER);
        } else {
            nextTrapText.setText("Both fixed 50 km/h speed traps passed on this run");
            nextTrapText.setTextColor(EMERALD);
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

    private void launchMapsNavigation() {
        MockRouteEngine.RouteGeometry g = MockRouteEngine.defaultRoute();
        String uriStr = String.format(Locale.ROOT, "google.navigation:q=%.6f,%.6f&mode=d",
                g.endLat(), g.endLng());
        try {
            Intent nav = new Intent(Intent.ACTION_VIEW, Uri.parse(uriStr));
            nav.setPackage("com.google.android.apps.maps");
            nav.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(nav);
        } catch (Throwable t) {
            launchGoogleMaps();
        }
    }

    private void launchGoogleMaps() {
        Intent maps = getPackageManager().getLaunchIntentForPackage("com.google.android.apps.maps");
        if (maps != null) {
            maps.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(maps);
        } else {
            Toast.makeText(this, "Google Maps is not installed on this device", Toast.LENGTH_SHORT).show();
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
