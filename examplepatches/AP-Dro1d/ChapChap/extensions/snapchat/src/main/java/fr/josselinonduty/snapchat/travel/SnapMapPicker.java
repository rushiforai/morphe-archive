package fr.josselinonduty.snapchat.travel;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.ui.BC;
import fr.josselinonduty.snapchat.ui.IconView;

/**
 * In-map Teleport / Routes picker drawn over the original Snap Map. No second map: the user pans
 * and zooms Snapchat's own map, the centre crosshair selects the point, search moves the real map
 * camera, and the route polyline is projected onto the real map.
 */
public final class SnapMapPicker implements LocationSpoofer.Listener {
    public static final int MODE_TELEPORT = 0;
    public static final int MODE_ROUTES = 1;
    private static final String TAG = "SnapTweaksMapPicker";

    private final SnapMapRail rail;
    private final Activity activity;
    private final FrameLayout overlay;
    private final int mode;
    private final Handler main = new Handler(Looper.getMainLooper());

    private FrameLayout root;
    private MapCanvas canvas;
    private LinearLayout sheet;
    private EditText searchField;
    private TextView statusText;
    private boolean active = false;

    // Current map centre (updated from the real Snap Map camera).
    private double centerLat = 40.7128;
    private double centerLon = -74.0060;
    private double centerZoom = 15.0;
    private boolean haveCenter = false;

    // Teleport state.
    private LinearLayout favoritesRow;
    private TextView accuracyLabel;
    private SeekBar accuracyBar;
    private TextView teleportButton;

    // Routes state.
    private TextView routesStatus;
    private TextView startButton;
    private TextView endButton;
    private TextView loopChip;
    private TextView routeAction;
    private SeekBar speedBar;
    private TextView speedLabel;
    private LocationSpoofer.LatLng startPoint;
    private LocationSpoofer.LatLng endPoint;
    private List<LocationSpoofer.LatLng> previewRoute;
    private int speedKmh = 30;
    private boolean loop = false;
    private boolean routeBusy = false;
    private int fetchSeq = 0;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!active) return;
            try {
                refreshLive();
            } catch (Throwable t) {
                // keep ticking; a transient native-map miss must not kill the sheet
            }
            main.postDelayed(this, 140L);
        }
    };

    public SnapMapPicker(SnapMapRail rail, Activity activity, FrameLayout overlay, int mode) {
        this.rail = rail;
        this.activity = activity;
        this.overlay = overlay;
        this.mode = mode;
    }

    // ---------------------------------------------------------------------------------------------
    // Lifecycle + layout.
    // ---------------------------------------------------------------------------------------------

    public void open() {
        if (active) return;
        active = true;
        Context c = activity;
        SnapMapBridge bridge = rail.bridge();
        SnapMapBridge.Camera cam = bridge == null ? null : bridge.camera();
        if (cam != null) {
            centerLat = cam.lat;
            centerLon = cam.lon;
            centerZoom = cam.zoom;
            haveCenter = true;
        } else {
            LocationSpoofer.LatLng live = LocationSpoofer.getLivePoint(c);
            centerLat = live.lat;
            centerLon = live.lon;
        }

        root = new FrameLayout(c);
        root.setClickable(false);
        root.setFocusable(false);
        root.setClipChildren(false);
        root.setClipToPadding(false);

        canvas = new MapCanvas(c);
        root.addView(canvas, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        addSearchBar(c);
        addSheet(c);
        TravelStyle.sansify(root);

        overlay.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LocationSpoofer.addListener(this);
        if (mode == MODE_ROUTES) {
            seedRouteFromSpoofer();
            refreshRoutesUi();
        } else {
            refreshFavorites();
            refreshTeleportUi();
        }
        refreshLive();
        main.post(ticker);
    }

    /** Removes the picker. notifyHost=false is used when the whole rail overlay is torn down. */
    public void close(boolean notifyHost) {
        if (!active) return;
        active = false;
        main.removeCallbacks(ticker);
        LocationSpoofer.removeListener(this);
        hideIme();
        try {
            if (root != null && root.getParent() instanceof ViewGroup) {
                ((ViewGroup) root.getParent()).removeView(root);
            }
        } catch (Throwable ignored) {
        }
        root = null;
        canvas = null;
        sheet = null;
        if (notifyHost && rail != null) rail.onPickerClosed();
    }

    public boolean isActive() {
        return active;
    }

    public int mode() {
        return mode;
    }

    private void addSearchBar(Context c) {
        LinearLayout bar = new LinearLayout(c);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackground(BC.pressable(BC.round(0xF01A0D18, BC.dpf(c, 26f), 0x38FFFFFF, BC.dpf(c, 1f)),
                BC.alpha(TravelStyle.ACCENT, 0.16f)));
        bar.setElevation(BC.dpf(c, 10f));
        bar.setPadding(BC.dp(c, 14f), 0, BC.dp(c, 6f), 0);
        bar.setClickable(true);

        IconView searchIcon = new IconView(c, "search", 18f, TravelStyle.SUB);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(BC.dp(c, 22f), BC.dp(c, 22f));
        ilp.rightMargin = BC.dp(c, 8f);
        bar.addView(searchIcon, ilp);

        searchField = new EditText(c);
        searchField.setHint(Loc.t("Search place, address or lat, lon"));
        searchField.setHintTextColor(TravelStyle.FAINT);
        searchField.setTextColor(TravelStyle.TEXT);
        searchField.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        searchField.setSingleLine(true);
        searchField.setBackgroundColor(Color.TRANSPARENT);
        searchField.setPadding(0, 0, 0, 0);
        searchField.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchField.setInputType(InputType.TYPE_CLASS_TEXT);
        searchField.setImeActionLabel("Search", EditorInfo.IME_ACTION_SEARCH);
        searchField.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_GO
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                doSearch(searchField.getText() == null ? "" : searchField.getText().toString());
                return true;
            }
            return false;
        });
        bar.addView(searchField, BC.lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        TextView go = smallPill(c, "Search", true);
        go.setPadding(BC.dp(c, 14f), 0, BC.dp(c, 14f), 0);
        go.setOnClickListener(v -> doSearch(searchField.getText() == null ? "" : searchField.getText().toString()));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 38f));
        glp.leftMargin = BC.dp(c, 6f);
        bar.addView(go, glp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 50f));
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.leftMargin = BC.dp(c, 16f);
        lp.rightMargin = BC.dp(c, 16f);
        lp.topMargin = BC.dp(c, 146f);
        root.addView(bar, lp);
    }

    private void addSheet(Context c) {
        sheet = new LinearLayout(c);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(BC.round(0xFA1A0D18, BC.dpf(c, 26f), 0x33FFFFFF, BC.dpf(c, 1f)));
        sheet.setElevation(BC.dpf(c, 14f));
        sheet.setPadding(BC.dp(c, 16f), BC.dp(c, 8f), BC.dp(c, 16f), BC.dp(c, 14f));
        sheet.setClickable(true);
        sheet.setFocusable(false);

        View handle = new View(c);
        GradientDrawable hb = new GradientDrawable();
        hb.setCornerRadius(BC.dpf(c, 2f));
        hb.setColor(0x55FFFFFF);
        handle.setBackground(hb);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(BC.dp(c, 38f), BC.dp(c, 4f));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.bottomMargin = BC.dp(c, 8f);
        sheet.addView(handle, hlp);

        LinearLayout header = new LinearLayout(c);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = BC.text(c, mode == MODE_TELEPORT ? "Teleport" : "Routes", 17f, TravelStyle.TEXT, true);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        header.addView(title, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeBtn = new FrameLayout(c);
        closeBtn.setContentDescription(Loc.t("Close"));
        closeBtn.setClickable(true);
        GradientDrawable cb = new GradientDrawable();
        cb.setShape(GradientDrawable.OVAL);
        cb.setColor(0x26FFFFFF);
        closeBtn.setBackground(BC.pressable(cb, BC.alpha(TravelStyle.ACCENT, 0.25f)));
        IconView xIcon = new IconView(c, "x", 15f, TravelStyle.TEXT);
        FrameLayout.LayoutParams xlp = new FrameLayout.LayoutParams(BC.dp(c, 15f), BC.dp(c, 15f));
        xlp.gravity = Gravity.CENTER;
        closeBtn.addView(xIcon, xlp);
        closeBtn.setOnClickListener(v -> close(true));
        header.addView(closeBtn, new LinearLayout.LayoutParams(BC.dp(c, 32f), BC.dp(c, 32f)));
        sheet.addView(header, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        statusText = BC.text(c, "Live GPS", 12f, TravelStyle.SUB, false);
        statusText.setSingleLine(true);
        statusText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams slp = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = BC.dp(c, 2f);
        slp.bottomMargin = BC.dp(c, 8f);
        sheet.addView(statusText, slp);

        if (mode == MODE_TELEPORT) buildTeleportBody(c);
        else buildRoutesBody(c);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.leftMargin = BC.dp(c, 12f);
        lp.rightMargin = BC.dp(c, 12f);
        lp.bottomMargin = BC.dp(c, 94f);
        root.addView(sheet, lp);
    }

    private void buildTeleportBody(Context c) {
        HorizontalScrollView hs = new HorizontalScrollView(c);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setClipToPadding(false);
        favoritesRow = BC.horizontal(c);
        hs.addView(favoritesRow, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.addView(hs, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 36f)));

        LinearLayout accRow = new LinearLayout(c);
        accRow.setOrientation(LinearLayout.HORIZONTAL);
        accRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView accTitle = BC.text(c, "Accuracy", 11.5f, TravelStyle.FAINT, false);
        accRow.addView(accTitle, new LinearLayout.LayoutParams(BC.dp(c, 58f), ViewGroup.LayoutParams.WRAP_CONTENT));
        accuracyBar = new SeekBar(c);
        accuracyBar.setMax(38);
        int acc = Math.round(LocationSpoofer.getAccuracy());
        if (acc < 2) acc = 5;
        if (acc > 40) acc = 40;
        accuracyBar.setProgress(acc - 2);
        tintSeekBar(accuracyBar);
        accuracyBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int meters = progress + 2;
                accuracyLabel.setText(meters + Loc.t(" m"));
                if (fromUser) LocationSpoofer.setAccuracy(meters);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        accRow.addView(accuracyBar, BC.lp(0, BC.dp(c, 30f), 1f));
        accuracyLabel = BC.text(c, acc + " m", 11.5f, TravelStyle.SUB, false);
        accuracyLabel.setGravity(Gravity.END);
        accRow.addView(accuracyLabel, new LinearLayout.LayoutParams(BC.dp(c, 40f), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams arlp = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 32f));
        arlp.topMargin = BC.dp(c, 2f);
        sheet.addView(accRow, arlp);

        LinearLayout actions = new LinearLayout(c);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        TextView saveBtn = smallPill(c, "Save place", false);
        saveBtn.setOnClickListener(v -> promptSavePlace());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, BC.dp(c, 38f), 1f);
        slp.rightMargin = BC.dp(c, 8f);
        actions.addView(saveBtn, slp);
        TextView gpsBtn = smallPill(c, "Use my GPS", false);
        gpsBtn.setOnClickListener(v -> useMyGps());
        actions.addView(gpsBtn, new LinearLayout.LayoutParams(0, BC.dp(c, 38f), 1f));
        LinearLayout.LayoutParams al = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 38f));
        al.topMargin = BC.dp(c, 4f);
        sheet.addView(actions, al);

        teleportButton = smallPill(c, "Teleport here", true);
        teleportButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        teleportButton.setOnClickListener(v -> teleportHere());
        LinearLayout.LayoutParams tlp = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 46f));
        tlp.topMargin = BC.dp(c, 8f);
        sheet.addView(teleportButton, tlp);
    }

    private void buildRoutesBody(Context c) {
        routesStatus = BC.text(c, "Pick a start and an end on the map.", 12f, TravelStyle.SUB, false);
        routesStatus.setLineSpacing(BC.dpf(c, 1.5f), 1.03f);
        routesStatus.setMaxLines(2);
        LinearLayout.LayoutParams rlp = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = BC.dp(c, 6f);
        sheet.addView(routesStatus, rlp);

        LinearLayout pointsRow = new LinearLayout(c);
        pointsRow.setOrientation(LinearLayout.HORIZONTAL);
        startButton = smallPill(c, "Set start", false);
        startButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        startButton.setPadding(BC.dp(c, 4f), 0, BC.dp(c, 4f), 0);
        startButton.setOnClickListener(v -> setStartPoint());
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, BC.dp(c, 36f), 1f);
        p1.rightMargin = BC.dp(c, 6f);
        pointsRow.addView(startButton, p1);
        endButton = smallPill(c, "Set end", false);
        endButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        endButton.setPadding(BC.dp(c, 4f), 0, BC.dp(c, 4f), 0);
        endButton.setOnClickListener(v -> setEndPoint());
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, BC.dp(c, 36f), 1f);
        p2.rightMargin = BC.dp(c, 6f);
        pointsRow.addView(endButton, p2);
        TextView clearBtn = smallPill(c, "Clear", false);
        clearBtn.setOnClickListener(v -> clearRoutePoints());
        pointsRow.addView(clearBtn, new LinearLayout.LayoutParams(BC.dp(c, 70f), BC.dp(c, 36f)));
        sheet.addView(pointsRow, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 36f)));

        LinearLayout speedRow = new LinearLayout(c);
        speedRow.setOrientation(LinearLayout.HORIZONTAL);
        speedRow.setGravity(Gravity.CENTER_VERTICAL);
        speedLabel = BC.text(c, "Speed 30 km/h", 11.5f, TravelStyle.SUB, false);
        speedRow.addView(speedLabel, new LinearLayout.LayoutParams(BC.dp(c, 96f), ViewGroup.LayoutParams.WRAP_CONTENT));
        speedBar = new SeekBar(c);
        speedBar.setMax(115);
        speedKmh = Math.max(5, Math.min(120, Math.round(LocationSpoofer.getSpeedKmh())));
        speedBar.setProgress(speedKmh - 5);
        tintSeekBar(speedBar);
        speedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                speedKmh = progress + 5;
                speedLabel.setText(Loc.t("Speed ") + speedKmh + Loc.t(" km/h"));
                if (fromUser) LocationSpoofer.setSpeedKmh(speedKmh);
                refreshRoutesUi();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        speedRow.addView(speedBar, BC.lp(0, BC.dp(c, 30f), 1f));
        LinearLayout.LayoutParams srlp = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 34f));
        srlp.topMargin = BC.dp(c, 2f);
        sheet.addView(speedRow, srlp);

        LinearLayout actionRow = new LinearLayout(c);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        loopChip = smallPill(c, "Loop off", false);
        loopChip.setOnClickListener(v -> {
            loop = !loop;
            refreshRoutesUi();
        });
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(BC.dp(c, 98f), BC.dp(c, 44f));
        llp.rightMargin = BC.dp(c, 8f);
        actionRow.addView(loopChip, llp);
        routeAction = smallPill(c, "Start route", true);
        routeAction.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        routeAction.setOnClickListener(v -> onRouteAction());
        actionRow.addView(routeAction, new LinearLayout.LayoutParams(0, BC.dp(c, 44f), 1f));
        LinearLayout.LayoutParams arl = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 44f));
        arl.topMargin = BC.dp(c, 6f);
        sheet.addView(actionRow, arl);
    }

    private void tintSeekBar(SeekBar bar) {
        try {
            ColorStateList accent = ColorStateList.valueOf(TravelStyle.ACCENT);
            bar.setProgressTintList(accent);
            bar.setThumbTintList(accent);
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(0x40FFFFFF));
        } catch (Throwable ignored) {
        }
    }

    private TextView smallPill(Context c, String label, boolean primary) {
        TextView tv = new TextView(c);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTextColor(primary ? Color.WHITE : TravelStyle.TEXT);
        tv.setTypeface(Typeface.create(primary ? "sans-serif-medium" : "sans-serif",
                primary ? Typeface.BOLD : Typeface.NORMAL));
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tv.setPadding(BC.dp(c, 10f), 0, BC.dp(c, 10f), 0);
        tv.setClickable(true);
        if (primary) {
            tv.setBackground(BC.pressable(BC.round(TravelStyle.ACCENT, BC.dpf(c, 23f)),
                    BC.alpha(Color.WHITE, 0.28f)));
        } else {
            tv.setBackground(BC.pressable(BC.round(0x2BFFFFFF, BC.dpf(c, 21f), 0x45FFFFFF, BC.dpf(c, 1f)),
                    BC.alpha(TravelStyle.ACCENT, 0.24f)));
        }
        return tv;
    }

    // ---------------------------------------------------------------------------------------------
    // Live map + sheet updates.
    // ---------------------------------------------------------------------------------------------

    private String lastCamKey = "";

    private void refreshLive() {
        if (!active) return;
        SnapMapBridge bridge = rail.bridge();
        boolean moved = false;
        if (bridge != null) {
            SnapMapBridge.Camera cam = bridge.camera();
            if (cam != null) {
                String key = String.format(Locale.US, "%.6f,%.6f,%.3f,%.2f", cam.lat, cam.lon, cam.zoom, cam.bearing);
                if (!key.equals(lastCamKey)) {
                    moved = true;
                    lastCamKey = key;
                }
                centerLat = cam.lat;
                centerLon = cam.lon;
                centerZoom = cam.zoom;
                haveCenter = true;
            }
        }
        if (mode == MODE_TELEPORT) refreshTeleportUi();
        else refreshRoutesUi();
        if (canvas != null && (moved || LocationSpoofer.isRouteRunning())) canvas.invalidate();
    }

    private static void setTextIfChanged(TextView tv, String text) {
        if (tv == null || text == null) return;
        if (!text.contentEquals(tv.getText())) tv.setText(text);
    }

    private void refreshTeleportUi() {
        if (statusText == null) return;
        String live = LocationSpoofer.isEnabled() ? "Spoofing active" : "Live GPS · not spoofing";
        setTextIfChanged(statusText, String.format(Locale.US, "Pin %.5f, %.5f  ·  %s", centerLat, centerLon, live));
        if (accuracyLabel != null) {
            int acc = Math.round(LocationSpoofer.getAccuracy());
            setTextIfChanged(accuracyLabel, acc + " m");
        }
    }

    private void refreshFavorites() {
        if (favoritesRow == null) return;
        Context c = activity;
        favoritesRow.removeAllViews();
        List<TravelFavorites.Place> places = TravelFavorites.list();
        if (places.isEmpty()) {
            TextView hint = new TextView(c);
            hint.setText(Loc.t("★ Save place to pin it here"));
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            hint.setTextColor(TravelStyle.FAINT);
            hint.setGravity(Gravity.CENTER_VERTICAL);
            hint.setPadding(BC.dp(c, 4f), 0, BC.dp(c, 4f), 0);
            favoritesRow.addView(hint, BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 32f)));
        } else {
            for (final TravelFavorites.Place place : places) {
                TextView chip = new TextView(c);
                chip.setText(place.name);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                chip.setTextColor(TravelStyle.TEXT);
                chip.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                chip.setGravity(Gravity.CENTER);
                chip.setSingleLine(true);
                chip.setMaxWidth(BC.dp(c, 160f));
                chip.setEllipsize(android.text.TextUtils.TruncateAt.END);
                chip.setPadding(BC.dp(c, 12f), 0, BC.dp(c, 12f), 0);
                chip.setBackground(BC.pressable(BC.round(0x26FFFFFF, BC.dpf(c, 16f), 0x40FFFFFF, BC.dpf(c, 1f)),
                        BC.alpha(TravelStyle.ACCENT, 0.22f)));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 32f));
                lp.rightMargin = BC.dp(c, 6f);
                chip.setOnClickListener(v -> teleportToPlace(place));
                chip.setOnLongClickListener(v -> {
                    TravelFavorites.remove(place.name);
                    Toast.makeText(c, Loc.t("Removed ") + place.name, Toast.LENGTH_SHORT).show();
                    refreshFavorites();
                    return true;
                });
                favoritesRow.addView(chip, lp);
            }
        }
        TravelStyle.sansify(favoritesRow);
    }

    private void refreshRoutesUi() {
        if (routesStatus == null) return;
        Context c = activity;
        List<LocationSpoofer.LatLng> activeRoute = currentRoute();
        boolean driving = LocationSpoofer.isRouteRunning();
        String live = LocationSpoofer.isEnabled() ? "Spoofing active" : "Live GPS · not spoofing";
        setTextIfChanged(statusText, String.format(Locale.US, "Pin %.5f, %.5f  ·  %s", centerLat, centerLon, live));
        startButton.setText(startPoint == null ? Loc.t("Set start") : String.format(Locale.US, "A %.3f, %.3f", startPoint.lat, startPoint.lon));
        endButton.setText(endPoint == null ? Loc.t("Set end") : String.format(Locale.US, "B %.3f, %.3f", endPoint.lat, endPoint.lon));
        setTextIfChanged(loopChip, loop ? "Loop on" : "Loop off");
        if (loop) {
            loopChip.setBackground(BC.pressable(BC.round(BC.alpha(TravelStyle.ACCENT, 0.28f), BC.dpf(c, 21f),
                    TravelStyle.ACCENT, BC.dpf(c, 1f)), BC.alpha(TravelStyle.ACCENT, 0.3f)));
        } else {
            loopChip.setBackground(BC.pressable(BC.round(0x2BFFFFFF, BC.dpf(c, 21f), 0x45FFFFFF, BC.dpf(c, 1f)),
                    BC.alpha(TravelStyle.ACCENT, 0.24f)));
        }
        if (routeBusy) {
            setTextIfChanged(routesStatus, "Finding a road route…");
            setTextIfChanged(routeAction, "Start route");
        } else if (activeRoute != null && activeRoute.size() >= 2) {
            double total = 0.0;
            for (int i = 1; i < activeRoute.size(); i++) total += LocationSpoofer.haversineMeters(activeRoute.get(i - 1), activeRoute.get(i));
            // When driving follows the global route use its accurate total; otherwise sum the preview.
            double routeMeters = driving && LocationSpoofer.getRouteTotalMeters() > 0 ? LocationSpoofer.getRouteTotalMeters() : total;
            String line = String.format(Locale.US, "Driving route: %.2f km · %d km/h", routeMeters / 1000.0, speedKmh);
            if (driving) {
                int pct = (int) Math.round(LocationSpoofer.getRouteProgress() * 100);
                line += String.format(Locale.US, " · driving %d%%", pct);
            }
            setTextIfChanged(routesStatus, line);
            setTextIfChanged(routeAction, driving ? "Stop driving" : "Start route");
        } else {
            setTextIfChanged(routesStatus, "Pan Snap Map to a point, tap Set start, then move to the end and tap Set end.");
            setTextIfChanged(routeAction, driving ? "Stop driving" : "Start route");
        }
        if (routeAction != null) {
            routeAction.setBackground(BC.pressable(BC.round(driving ? 0x33FFFFFF : TravelStyle.ACCENT, BC.dpf(c, 22f)),
                    BC.alpha(Color.WHITE, 0.28f)));
            routeAction.setTextColor(driving ? TravelStyle.TEXT : Color.WHITE);
        }
    }

    private void seedRouteFromSpoofer() {
        List<LocationSpoofer.LatLng> existing = LocationSpoofer.getRoute();
        if (existing != null && existing.size() >= 2) {
            previewRoute = existing;
            startPoint = existing.get(0);
            endPoint = existing.get(existing.size() - 1);
        }
        loop = false;
    }

    private List<LocationSpoofer.LatLng> currentRoute() {
        if (previewRoute != null && previewRoute.size() >= 2) return previewRoute;
        List<LocationSpoofer.LatLng> r = LocationSpoofer.getRoute();
        if (r != null && r.size() >= 2) return r;
        return null;
    }

    // ---------------------------------------------------------------------------------------------
    // Search + actions.
    // ---------------------------------------------------------------------------------------------

    private void doSearch(String raw) {
        final String q = raw == null ? "" : raw.trim();
        if (q.isEmpty()) {
            Toast.makeText(activity, Loc.t("Type a place, address or lat, lon"), Toast.LENGTH_SHORT).show();
            return;
        }
        hideIme();
        final SnapMapBridge bridge = rail.bridge();
        double[] coords = TravelGeo.parseCoordinates(q);
        if (coords != null) {
            if (bridge != null) bridge.moveTo(coords[0], coords[1], 15.0);
            centerLat = coords[0];
            centerLon = coords[1];
            centerZoom = 15.0;
            haveCenter = true;
            searchField.setText(String.format(Locale.US, "%.5f, %.5f", coords[0], coords[1]));
            Toast.makeText(activity, Loc.t("Moved Snap Map to coordinates"), Toast.LENGTH_SHORT).show();
            lastCamKey = "";
            refreshLive();
            if (canvas != null) canvas.invalidate();
            return;
        }
        final String original = q;
        searchField.setEnabled(false);
        Toast.makeText(activity, Loc.t("Searching…"), Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final TravelGeo.Place place = TravelGeo.geocode(original);
            main.post(() -> {
                if (!active || searchField == null) return;
                searchField.setEnabled(true);
                if (place == null) {
                    Toast.makeText(activity, Loc.t("No place found for \"") + original + Loc.t("\""), Toast.LENGTH_SHORT).show();
                    return;
                }
                SnapMapBridge b = rail.bridge();
                if (b != null) b.moveTo(place.lat, place.lon, 15.0);
                centerLat = place.lat;
                centerLon = place.lon;
                centerZoom = 15.0;
                haveCenter = true;
                searchField.setText(place.name);
                searchField.setSelection(searchField.getText().length());
                hideIme();
                Toast.makeText(activity, Loc.t("Moved Snap Map to ") + place.name, Toast.LENGTH_SHORT).show();
                lastCamKey = "";
                refreshLive();
                if (canvas != null) canvas.invalidate();
            });
        }, "SnapTweaksMapSearch").start();
    }

    private boolean ensureSpooferStarted() {
        LocationSpoofer.init(activity);
        if (LocationSpoofer.isEnabled()) return true;
        if (!LocationSpoofer.start()) {
            String err = LocationSpoofer.getLastError();
            Toast.makeText(activity, err == null || err.isEmpty() ? Loc.t("Could not start mock location") : err, Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    private void teleportHere() {
        if (!haveCenter) refreshLive();
        if (!ensureSpooferStarted()) return;
        LocationSpoofer.setTarget(centerLat, centerLon);
        Toast.makeText(activity, String.format(Locale.US, "Teleported to %.5f, %.5f", centerLat, centerLon), Toast.LENGTH_SHORT).show();
        refreshTeleportUi();
        if (canvas != null) canvas.invalidate();
    }

    private void teleportToPlace(final TravelFavorites.Place place) {
        SnapMapBridge bridge = rail.bridge();
        if (bridge != null) bridge.moveTo(place.lat, place.lon, 15.0);
        centerLat = place.lat;
        centerLon = place.lon;
        haveCenter = true;
        if (!ensureSpooferStarted()) return;
        LocationSpoofer.setTarget(place.lat, place.lon);
        Toast.makeText(activity, Loc.t("Teleported to ") + place.name, Toast.LENGTH_SHORT).show();
        refreshTeleportUi();
        if (canvas != null) canvas.invalidate();
    }

    private void useMyGps() {
        LocationSpoofer.LatLng real = LocationSpoofer.getRealLastKnown(activity);
        if (real == null) {
            Toast.makeText(activity, Loc.t("No recent real GPS fix yet"), Toast.LENGTH_SHORT).show();
            return;
        }
        SnapMapBridge bridge = rail.bridge();
        if (bridge != null) bridge.moveTo(real.lat, real.lon, 15.0);
        centerLat = real.lat;
        centerLon = real.lon;
        haveCenter = true;
        Toast.makeText(activity, Loc.t("Moved Snap Map to your GPS"), Toast.LENGTH_SHORT).show();
        lastCamKey = "";
        refreshLive();
        if (canvas != null) canvas.invalidate();
    }

    private void promptSavePlace() {
        final Context c = activity;
        final Dialog d = new Dialog(c, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        FrameLayout wrap = new FrameLayout(c);
        wrap.setBackgroundColor(0x99000000);
        wrap.setOnClickListener(v -> d.dismiss());
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(BC.round(0xFF1A0D18, BC.dpf(c, 24f), 0x33FFFFFF, BC.dpf(c, 1f)));
        card.setPadding(BC.dp(c, 18f), BC.dp(c, 18f), BC.dp(c, 18f), BC.dp(c, 16f));
        card.setClickable(true);
        TextView title = BC.text(c, "Save this place", 16f, TravelStyle.TEXT, true);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        card.addView(title, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final EditText name = new EditText(c);
        name.setHint(Loc.t("Place name"));
        name.setHintTextColor(TravelStyle.FAINT);
        name.setTextColor(TravelStyle.TEXT);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        name.setSingleLine(true);
        name.setImeOptions(EditorInfo.IME_ACTION_DONE);
        name.setInputType(InputType.TYPE_CLASS_TEXT);
        name.setBackground(BC.round(0x2BFFFFFF, BC.dpf(c, 14f), 0x45FFFFFF, BC.dpf(c, 1f)));
        name.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 14f), BC.dp(c, 10f));
        final Runnable doSave = () -> {
            String nm = name.getText() == null ? "" : name.getText().toString().trim();
            if (nm.isEmpty()) {
                Toast.makeText(c, Loc.t("Enter a name"), Toast.LENGTH_SHORT).show();
                return;
            }
            boolean ok = TravelFavorites.add(nm, centerLat, centerLon);
            Toast.makeText(c, ok ? Loc.t("Saved ") + nm : Loc.t("Saved places are full (16)"), Toast.LENGTH_SHORT).show();
            if (ok) {
                hideIme();
                refreshFavorites();
                d.dismiss();
            }
        };
        name.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                doSave.run();
                return true;
            }
            return false;
        });
        LinearLayout.LayoutParams nlp = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 48f));
        nlp.topMargin = BC.dp(c, 12f);
        card.addView(name, nlp);
        TextView coord = BC.text(c, String.format(Locale.US, "%.5f, %.5f", centerLat, centerLon), 11.5f, TravelStyle.SUB, false);
        LinearLayout.LayoutParams clp = BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = BC.dp(c, 8f);
        card.addView(coord, clp);
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancel = smallPill(c, "Cancel", false);
        cancel.setOnClickListener(v -> d.dismiss());
        LinearLayout.LayoutParams r1 = new LinearLayout.LayoutParams(0, BC.dp(c, 42f), 1f);
        r1.rightMargin = BC.dp(c, 8f);
        r1.topMargin = BC.dp(c, 14f);
        row.addView(cancel, r1);
        TextView save = smallPill(c, "Save", true);
        save.setOnClickListener(v -> doSave.run());
        LinearLayout.LayoutParams r2 = new LinearLayout.LayoutParams(0, BC.dp(c, 42f), 1f);
        r2.topMargin = BC.dp(c, 14f);
        row.addView(save, r2);
        card.addView(row, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TravelStyle.sansify(card);
        FrameLayout.LayoutParams cl = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cl.gravity = Gravity.CENTER;
        cl.leftMargin = BC.dp(c, 20f);
        cl.rightMargin = BC.dp(c, 20f);
        wrap.addView(card, cl);
        d.setContentView(wrap);
        d.show();
    }

    // ---------------------------------------------------------------------------------------------
    // Routes actions.
    // ---------------------------------------------------------------------------------------------

    private void setStartPoint() {
        if (LocationSpoofer.isRouteRunning()) LocationSpoofer.stopRouteDrive();
        startPoint = new LocationSpoofer.LatLng(centerLat, centerLon);
        endPoint = null;
        previewRoute = null;
        LocationSpoofer.clearRoute();
        Toast.makeText(activity, String.format(Locale.US, "Start set: %.5f, %.5f", centerLat, centerLon), Toast.LENGTH_SHORT).show();
        refreshRoutesUi();
        if (canvas != null) canvas.invalidate();
    }

    private void setEndPoint() {
        if (startPoint == null) {
            Toast.makeText(activity, Loc.t("Move the map and tap Set start first"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (LocationSpoofer.isRouteRunning()) LocationSpoofer.stopRouteDrive();
        endPoint = new LocationSpoofer.LatLng(centerLat, centerLon);
        fetchRoute(false);
    }

    private void clearRoutePoints() {
        if (LocationSpoofer.isRouteRunning()) LocationSpoofer.stopRouteDrive();
        startPoint = null;
        endPoint = null;
        previewRoute = null;
        routeBusy = false;
        fetchSeq++;
        LocationSpoofer.clearRoute();
        refreshRoutesUi();
        if (canvas != null) canvas.invalidate();
    }

    private void fetchRoute(final boolean thenStart) {
        if (startPoint == null || endPoint == null) return;
        final LocationSpoofer.LatLng s = startPoint;
        final LocationSpoofer.LatLng e = endPoint;
        final int seq = ++fetchSeq;
        routeBusy = true;
        refreshRoutesUi();
        new Thread(() -> {
            final List<LocationSpoofer.LatLng> stops = new ArrayList<>();
            stops.add(s);
            stops.add(e);
            final List<LocationSpoofer.LatLng> fetched = TravelGeo.fetchRoute(stops);
            final List<LocationSpoofer.LatLng> route = (fetched != null && fetched.size() >= 2) ? fetched : stops;
            main.post(() -> {
                if (!active || seq != fetchSeq) return;
                routeBusy = false;
                previewRoute = route;
                if (fetched == null) Toast.makeText(activity, Loc.t("OSRM unavailable — using straight line"), Toast.LENGTH_SHORT).show();
                if (thenStart) {
                    startRouteNow();
                } else {
                    refreshRoutesUi();
                }
                if (canvas != null) canvas.invalidate();
            });
        }, "SnapTweaksRouteFetch").start();
    }

    private void onRouteAction() {
        if (LocationSpoofer.isRouteRunning()) {
            LocationSpoofer.stopRouteDrive();
            Toast.makeText(activity, Loc.t("Route stopped"), Toast.LENGTH_SHORT).show();
            refreshRoutesUi();
            return;
        }
        if (startPoint == null || endPoint == null) {
            Toast.makeText(activity, Loc.t("Pan the map, set a start, then set an end"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (routeBusy) return;
        if (previewRoute == null || previewRoute.size() < 2) {
            fetchRoute(true);
            return;
        }
        startRouteNow();
    }

    private void startRouteNow() {
        if (previewRoute == null || previewRoute.size() < 2) return;
        if (!ensureSpooferStarted()) return;
        LocationSpoofer.setSpeedKmh(speedKmh);
        LocationSpoofer.setRoute(previewRoute);
        boolean ok = LocationSpoofer.startRouteDrive(speedKmh, loop);
        if (!ok) {
            Toast.makeText(activity, Loc.t("Could not start route"), Toast.LENGTH_SHORT).show();
            return;
        }
        SnapMapBridge bridge = rail.bridge();
        if (bridge != null && startPoint != null) {
            bridge.moveTo(startPoint.lat, startPoint.lon, Math.max(13.0, Math.min(15.5, centerZoom)));
        }
        Toast.makeText(activity, Loc.t("Route started at ") + speedKmh + Loc.t(" km/h"), Toast.LENGTH_SHORT).show();
        refreshRoutesUi();
        if (canvas != null) canvas.invalidate();
    }

    @Override
    public void onSpooferChanged() {
        main.post(() -> {
            if (!active) return;
            if (mode == MODE_ROUTES) refreshRoutesUi();
            else refreshTeleportUi();
            if (canvas != null) canvas.invalidate();
        });
    }

    private void hideIme() {
        try {
            if (searchField != null) {
                InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(searchField.getWindowToken(), 0);
                searchField.clearFocus();
            }
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Map overlay canvas: centre crosshair, start/end markers, route polyline, live position.
    // ---------------------------------------------------------------------------------------------

    private final class MapCanvas extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        MapCanvas(Context c) {
            super(c);
            setClickable(false);
            setFocusable(false);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onDraw(Canvas cv) {
            super.onDraw(cv);
            if (!active) return;
            SnapMapBridge bridge = rail.bridge();
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float d = getResources().getDisplayMetrics().density;

            if (bridge != null) {
                List<LocationSpoofer.LatLng> route = currentRoute();
                if (mode == MODE_ROUTES) {
                    if (route != null && route.size() >= 2) drawPolyline(cv, bridge, route, d);
                    if (startPoint != null) drawMarker(cv, bridge, startPoint, "A", TravelStyle.ACCENT, Color.WHITE, d);
                    if (endPoint != null) drawMarker(cv, bridge, endPoint, "B", 0xFFFFFC00, 0xFF1A0D18, d);
                    if (LocationSpoofer.isEnabled()) {
                        LocationSpoofer.LatLng live = new LocationSpoofer.LatLng(LocationSpoofer.getLat(), LocationSpoofer.getLon());
                        float[] p = bridge.latLngToScreen(live.lat, live.lon);
                        if (p != null) {
                            paint.setStyle(Paint.Style.FILL);
                            paint.setColor(0xCC000000);
                            cv.drawCircle(p[0], p[1] + 2f * d, 9f * d, paint);
                            paint.setColor(Color.WHITE);
                            cv.drawCircle(p[0], p[1], 8f * d, paint);
                            paint.setColor(0xFF23A7FF);
                            cv.drawCircle(p[0], p[1], 5f * d, paint);
                        }
                    }
                }
            }

            // Centre crosshair: the point under it is the map camera target.
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x55000000);
            cv.drawCircle(cx, cy + 2f * d, 17f * d, paint);
            paint.setColor(Color.WHITE);
            cv.drawCircle(cx, cy, 15f * d, paint);
            paint.setColor(TravelStyle.ACCENT);
            cv.drawCircle(cx, cy, 10f * d, paint);
            paint.setColor(Color.WHITE);
            cv.drawCircle(cx, cy, 3.2f * d, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f * d);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(0xCCFFFFFF);
            float a0 = 19f * d, a1 = 27f * d;
            cv.drawLine(cx, cy - a0, cx, cy - a1, paint);
            cv.drawLine(cx, cy + a0, cx, cy + a1, paint);
            cv.drawLine(cx - a0, cy, cx - a1, cy, paint);
            cv.drawLine(cx + a0, cy, cx + a1, cy, paint);
        }

        private void drawPolyline(Canvas cv, SnapMapBridge bridge, List<LocationSpoofer.LatLng> pts, float d) {
            if (pts.size() < 2) return;
            int step = pts.size() > 90 ? 2 : 1;
            List<Float> xs = new ArrayList<>();
            List<Float> ys = new ArrayList<>();
            for (int i = 0; i < pts.size(); i += step) {
                LocationSpoofer.LatLng p = pts.get(i);
                float[] s = bridge.latLngToScreen(p.lat, p.lon);
                if (s == null) return;
                xs.add(s[0]);
                ys.add(s[1]);
            }
            LocationSpoofer.LatLng last = pts.get(pts.size() - 1);
            float[] end = bridge.latLngToScreen(last.lat, last.lon);
            if (end == null) return;
            xs.add(end[0]);
            ys.add(end[1]);
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(xs.get(0), ys.get(0));
            for (int i = 1; i < xs.size(); i++) path.lineTo(xs.get(i), ys.get(i));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(0xCC1A0D18);
            paint.setStrokeWidth(9f * d);
            cv.drawPath(path, paint);
            paint.setColor(TravelStyle.ACCENT);
            paint.setStrokeWidth(5.5f * d);
            cv.drawPath(path, paint);
        }

        private void drawMarker(Canvas cv, SnapMapBridge bridge, LocationSpoofer.LatLng pt, String label,
                                int fill, int textColor, float d) {
            float[] s = bridge.latLngToScreen(pt.lat, pt.lon);
            if (s == null) return;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x66000000);
            cv.drawCircle(s[0], s[1] + 2f * d, 18f * d, paint);
            paint.setColor(Color.WHITE);
            cv.drawCircle(s[0], s[1], 18f * d, paint);
            paint.setColor(fill);
            cv.drawCircle(s[0], s[1], 14f * d, paint);
            textPaint.setColor(textColor);
            textPaint.setTextSize(15f * d);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = s[1] - (fm.ascent + fm.descent) / 2f;
            cv.drawText(label, s[0], baseline, textPaint);
        }
    }
}
