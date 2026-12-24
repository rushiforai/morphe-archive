package fr.josselinonduty.snapchat.travel;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.ui.BC;
import fr.josselinonduty.snapchat.ui.IconView;

/**
 * Location Spoofer entry in Snap Map's right-hand rail, expanding the action panel (Teleport,
 * Routes, Schedules, Instant reset) on tap.
 *
 * Snap Map's chrome (chips, rail buttons, friends tray) is drawn by Valdi inside one custom view
 * (com.snap.modules.map_chrome.MapChrome), so there are no per-button Android views to hook or
 * push aside. The rail button itself is rendered by Snapchat's own Valdi runtime using the
 * SnapRailButton component in the injected chapchap_nav_probe module (runtime captured from the
 * MapChrome attach hook), and anchored to the MapChrome bounds as the new top rail item directly
 * above the Bitmoji avatar. A native view button is kept as a fallback when the Valdi runtime has
 * not been captured yet.
 */
public final class SnapMapRail implements LocationSpoofer.Listener {
    private static final String TAG = "SnapTweaksMapRail";
    private static final String ICON_B64 = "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";
    private static final Map<Activity, SnapMapRail> attached = new WeakHashMap<>();
    private static Bitmap iconBitmap;

    // Snap Map rail metrics in dp, measured from the MapChrome canvas at 1440x3120 @ 600dpi:
    // rail buttons are 40dp circles in a right-aligned column 10dp from the screen edge, stacked
    // bottom-up on 8dp gaps (Bitmoji avatar top sits 1053px above the chrome bottom = 280.8dp).
    // The globe button becomes the new top rail item: its top is 329dp above the chrome bottom,
    // leaving the same 8dp gap above the avatar.
    private static final float RAIL_BUTTON_DP = 40f;
    private static final float RAIL_RIGHT_DP = 10f;
    private static final float RAIL_TOP_OFFSET_DP = 329f;
    private static final float PANEL_WIDTH_DP = 236f;
    private static final float PANEL_MARGIN_DP = 14f;

    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean destroyed = false;
    private boolean panelOpen = false;

    private FrameLayout mapRoot;
    private ViewGroup host;
    private FrameLayout overlay;
    private View railButton;
    private ImageView railIcon;
    private LinearLayout panel;
    private TextView statusLabel;
    private int lastChromeTop = Integer.MIN_VALUE;
    private int lastChromeH = -1;
    private SnapMapBridge bridge;
    private SnapMapPicker picker;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            try {
                tickOnce();
            } catch (Throwable t) {
                Log.w(TAG, "tick failed: " + t);
            }
            main.postDelayed(this, 450L);
        }
    };

    private SnapMapRail(Activity activity) {
        this.activity = activity;
        main.post(ticker);
    }

    public static void attach(Activity activity) {
        if (activity == null || Looper.myLooper() != Looper.getMainLooper()) return;
        if (attached.containsKey(activity)) return;
        SnapMapRail rail = new SnapMapRail(activity);
        attached.put(activity, rail);
        LocationSpoofer.addListener(rail);
    }

    public static void detach(Activity activity) {
        if (activity == null || Looper.myLooper() != Looper.getMainLooper()) return;
        SnapMapRail rail = attached.remove(activity);
        if (rail != null) rail.destroy();
    }

    private void destroy() {
        destroyed = true;
        main.removeCallbacks(ticker);
        LocationSpoofer.removeListener(this);
        if (picker != null) {
            try { picker.close(false); } catch (Throwable ignored) {}
            picker = null;
        }
        bridge = null;
        try {
            if (overlay != null && overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
        } catch (Throwable ignored) {
        }
        overlay = null;
        mapRoot = null;
        host = null;
        panel = null;
        railButton = null;
        statusLabel = null;
    }

    private static Bitmap iconBitmap() {
        if (iconBitmap == null) {
            try {
                byte[] bytes = Base64.decode(ICON_B64, Base64.DEFAULT);
                iconBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            } catch (Throwable ignored) {
            }
        }
        return iconBitmap;
    }

    // ---------------------------------------------------------------------------------------------
    // Discovery + anchoring.
    // ---------------------------------------------------------------------------------------------

    private void tickOnce() {
        if (destroyed || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        int screenH = activity.getResources().getDisplayMetrics().heightPixels;
        FrameLayout root = findSnapMapRoot(decor, screenW, screenH);
        if (root == null) {
            hideRail();
            return;
        }
        if (root != mapRoot) {
            if (picker != null) {
                try { picker.close(false); } catch (Throwable ignored) {}
                picker = null;
            }
            if (overlay != null && overlay.getParent() instanceof ViewGroup) {
                try {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                } catch (Throwable ignored) {
                }
            }
            mapRoot = root;
            host = null;
            overlay = null;
            panel = null;
            railButton = null;
            loggedMissingRoot = false;
        }
        View chrome = findMapChrome(root);
        if (chrome == null) {
            hideRail();
            return;
        }
        if (!loggedMissingRoot) {
            loggedMissingRoot = true;
            Log.i(TAG, "Snap Map chrome found " + chrome.getClass().getName());
        }
        bridge = SnapMapBridge.find(root);
        if (overlay == null) buildOverlay();
        if (overlay == null) return;
        // MapScreenRoot.dispatchTouchEvent routes every touch straight to its content child
        // (id 0x7f0b0fe8) and returns there, bypassing normal child dispatch. Our overlay must
        // therefore live inside that content FrameLayout (the direct child of MapScreenRoot that
        // contains MapChrome) so it receives taps and draws above the Valdi chrome.
        ViewGroup targetHost = findContentHost(root, chrome);
        if (host != targetHost) {
            try {
                if (overlay.getParent() instanceof ViewGroup) ((ViewGroup) overlay.getParent()).removeView(overlay);
            } catch (Throwable ignored) {
            }
            host = targetHost;
        }
        if (overlay.getParent() != host) {
            try {
                if (overlay.getParent() instanceof ViewGroup) ((ViewGroup) overlay.getParent()).removeView(overlay);
                host.addView(overlay, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } catch (Throwable t) {
                return;
            }
        }
        try {
            if (host.indexOfChild(overlay) != host.getChildCount() - 1) overlay.bringToFront();
        } catch (Throwable ignored) {
        }

        int[] hostLoc = new int[2];
        int[] chromeLoc = new int[2];
        host.getLocationOnScreen(hostLoc);
        chrome.getLocationOnScreen(chromeLoc);
        if (chrome.getHeight() <= 0) return;
        lastChromeTop = chromeLoc[1] - hostLoc[1];
        lastChromeH = chrome.getHeight();

        float density = activity.getResources().getDisplayMetrics().density;
        int size = (int) (RAIL_BUTTON_DP * density);
        int railLeft = (chromeLoc[0] - hostLoc[0]) + chrome.getWidth() - (int) (RAIL_RIGHT_DP * density) - size;
        int railTop = lastChromeTop + lastChromeH - (int) (RAIL_TOP_OFFSET_DP * density);

        overlay.setVisibility(View.VISIBLE);
        if (railButton != null) {
            if (!(railButton.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
                railButton.setLayoutParams(new FrameLayout.LayoutParams(size, size));
            }
            FrameLayout.LayoutParams blp = (FrameLayout.LayoutParams) railButton.getLayoutParams();
            if (blp.width != size || blp.height != size || blp.leftMargin != railLeft || blp.topMargin != railTop) {
                blp.width = size;
                blp.height = size;
                blp.leftMargin = railLeft;
                blp.topMargin = railTop;
                railButton.setLayoutParams(blp);
                if (railIcon != null) {
                    int iconSize = Math.round(size * 0.56f);
                    FrameLayout.LayoutParams ilp = (FrameLayout.LayoutParams) railIcon.getLayoutParams();
                    ilp.width = iconSize;
                    ilp.height = iconSize;
                    ilp.gravity = Gravity.CENTER;
                    railIcon.setLayoutParams(ilp);
                }
            }
        }
        layoutPanel(railLeft, railTop);
        updateStatus();
    }

    private boolean loggedMissingRoot = false;

    /** Direct child of MapScreenRoot that contains MapChrome (MapScreenRoot's touch-forwarded content). */
    private ViewGroup findContentHost(ViewGroup root, View chrome) {
        View child = chrome;
        android.view.ViewParent p = chrome.getParent();
        while (p != null) {
            if (p == root) {
                return child instanceof ViewGroup ? (ViewGroup) child : root;
            }
            if (!(p instanceof View)) break;
            child = (View) p;
            p = p.getParent();
        }
        return root;
    }

    private FrameLayout findSnapMapRoot(View v, int screenW, int screenH) {
        if (v == null || !v.isShown()) return null;
        CharSequence cd = v.getContentDescription();
        if (cd != null && "Snap Map".contentEquals(cd) && v instanceof FrameLayout) {
            if (v.getWidth() >= screenW * 9 / 10 && v.getHeight() >= screenH * 8 / 10) return (FrameLayout) v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = g.getChildCount() - 1; i >= 0; i--) {
                FrameLayout found = findSnapMapRoot(g.getChildAt(i), screenW, screenH);
                if (found != null) return found;
            }
        }
        return null;
    }

    private View findMapChrome(View v) {
        if (v == null || !v.isShown()) return null;
        Class<?> c = v.getClass();
        while (c != null) {
            String n = c.getName();
            if (n.equals("com.snap.modules.map_chrome.MapChrome") || n.endsWith(".MapChrome")) return v;
            c = c.getSuperclass();
        }
        if (v instanceof ViewGroup && v != overlay) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View found = findMapChrome(g.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private void hideRail() {
        if (picker != null) {
            try { picker.close(false); } catch (Throwable ignored) {}
            picker = null;
            if (railButton != null) railButton.setVisibility(View.VISIBLE);
        }
        if (loggedMissingRoot) {
            loggedMissingRoot = false;
            Log.i(TAG, "rail hidden (Snap Map left)");
        }
        if (overlay != null && overlay.getVisibility() != View.GONE) overlay.setVisibility(View.GONE);
        if (panelOpen) {
            panelOpen = false;
            if (panel != null) panel.setVisibility(View.GONE);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Overlay UI.
    // ---------------------------------------------------------------------------------------------

    private void buildOverlay() {
        try {
            FrameLayout ov = new FrameLayout(activity);
            ov.setClickable(false);
            ov.setFocusable(false);
            ov.setClipChildren(false);
            ov.setClipToPadding(false);

            View button = null;
            ImageView icon = null;
            try {
                button = fr.josselinonduty.snapchat.ui.ValdiHost.createRailButtonView(activity, this::togglePanel);
            } catch (Throwable t) {
                Log.w(TAG, "Valdi rail button unavailable: " + t);
                button = null;
            }
            if (button != null) {
                button.setContentDescription(Loc.t("Location spoofer"));
                button.setClickable(true);
                button.setFocusable(true);
                Log.i(TAG, "rail button rendered via Valdi module chapchap_nav_probe");
            } else {
                FrameLayout nativeButton = new FrameLayout(activity);
                nativeButton.setContentDescription(Loc.t("Location spoofer"));
                nativeButton.setClickable(true);
                nativeButton.setFocusable(true);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(TravelStyle.RAIL_BG);
                nativeButton.setBackground(BC.pressable(circle, BC.alpha(TravelStyle.ACCENT, 0.20f)));
                nativeButton.setElevation(BC.dpf(activity, 4f));
                icon = new ImageView(activity);
                icon.setImageBitmap(iconBitmap());
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(BC.dp(activity, 22f), BC.dp(activity, 22f));
                ilp.gravity = Gravity.CENTER;
                nativeButton.addView(icon, ilp);
                nativeButton.setOnClickListener(v -> {
                    try {
                        v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
                    } catch (Throwable ignored) {
                    }
                    togglePanel();
                });
                button = nativeButton;
                Log.i(TAG, "rail button rendered via native fallback");
            }
            ov.addView(button, new FrameLayout.LayoutParams(BC.dp(activity, 40f), BC.dp(activity, 40f)));

            LinearLayout pnl = buildPanel();
            pnl.setVisibility(View.GONE);
            ov.addView(pnl, new FrameLayout.LayoutParams(BC.dp(activity, 236f), ViewGroup.LayoutParams.WRAP_CONTENT));

            overlay = ov;
            railButton = button;
            railIcon = icon;
            panel = pnl;
            updateStatus();
            updateRailActiveState();
        } catch (Throwable t) {
            Log.w(TAG, "buildOverlay failed: " + t);
            overlay = null;
        }
    }

    private LinearLayout buildPanel() {
        LinearLayout pnl = new LinearLayout(activity);
        pnl.setOrientation(LinearLayout.VERTICAL);
        pnl.setPadding(BC.dp(activity, 12f), BC.dp(activity, 12f), BC.dp(activity, 12f), BC.dp(activity, 12f));
        pnl.setBackground(BC.round(TravelStyle.PANEL, BC.dpf(activity, 20f), TravelStyle.STROKE, BC.dpf(activity, 1f)));
        pnl.setElevation(BC.dpf(activity, 10f));
        pnl.setClickable(true);

        TextView title = BC.text(activity, "Location Spoofer", 16.5f, TravelStyle.TEXT, true);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        pnl.addView(title, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        statusLabel = BC.text(activity, "Live GPS", 11.5f, TravelStyle.SUB, false);
        statusLabel.setPadding(0, BC.dp(activity, 2f), 0, BC.dp(activity, 8f));
        statusLabel.setSingleLine(true);
        pnl.addView(statusLabel, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        addCard(pnl, "navigation", "Teleport",
                "Search an address or tap the map. Most apps read the new place.",
                () -> openPicker(SnapMapPicker.MODE_TELEPORT));
        addCard(pnl, "map", "Routes",
                "Pick a start, an end and a speed, and your phone travels on real roads.",
                () -> openPicker(SnapMapPicker.MODE_ROUTES));
        addCard(pnl, "clock", "Schedules",
                "Save a movement and let it start at the time you choose.",
                () -> openDialog(new SchedulesDialog(activity)));
        addCard(pnl, "refresh-cw", "Instant reset",
                "One tap and your real GPS is back.",
                this::instantReset);
        TravelStyle.sansify(pnl);
        return pnl;
    }

    private void addCard(LinearLayout parent, String iconKey, String heading, String description, Runnable onClick) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(BC.dp(activity, 10f), BC.dp(activity, 9f), BC.dp(activity, 10f), BC.dp(activity, 9f));
        card.setBackground(BC.pressable(BC.round(TravelStyle.CARD, BC.dpf(activity, 14f), TravelStyle.STROKE, BC.dpf(activity, 1f)),
                BC.alpha(TravelStyle.ACCENT, 0.22f)));
        card.setClickable(true);

        FrameLayout badge = new FrameLayout(activity);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(TravelStyle.RAIL_BG);
        badge.setBackground(badgeBg);
        IconView icon = new IconView(activity, iconKey, 19f, TravelStyle.TEXT);
        FrameLayout.LayoutParams iclp = new FrameLayout.LayoutParams(BC.dp(activity, 19f), BC.dp(activity, 19f));
        iclp.gravity = Gravity.CENTER;
        badge.addView(icon, iclp);
        card.addView(badge, BC.margins(BC.lp(BC.dp(activity, 36f), BC.dp(activity, 36f)), 0, 0, BC.dp(activity, 10f), 0));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = BC.text(activity, heading, 14.5f, TravelStyle.TEXT, true);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        texts.addView(t, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView d = BC.text(activity, description, 10.5f, TravelStyle.SUB, false);
        d.setLineSpacing(BC.dpf(activity, 1.5f), 1.04f);
        d.setPadding(0, BC.dp(activity, 1f), 0, 0);
        texts.addView(d, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(texts, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        card.setOnClickListener(v -> {
            try {
                onClick.run();
            } catch (Throwable t2) {
                Log.w(TAG, "card action failed: " + t2);
            }
        });
        parent.addView(card, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, BC.dp(activity, 7f)));
    }

    SnapMapBridge bridge() {
        return bridge;
    }

    private void openPicker(int mode) {
        if (destroyed || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (overlay == null) return;
        if (picker != null) {
            try { picker.close(false); } catch (Throwable ignored) {}
            picker = null;
        }
        setPanelOpen(false);
        if (railButton != null) railButton.setVisibility(View.GONE);
        picker = new SnapMapPicker(this, activity, overlay, mode);
        try {
            picker.open();
        } catch (Throwable t) {
            Log.w(TAG, "picker open failed: " + t);
            picker = null;
            if (railButton != null) railButton.setVisibility(View.VISIBLE);
        }
    }

    void onPickerClosed() {
        picker = null;
        if (!destroyed && railButton != null) {
            railButton.setVisibility(View.VISIBLE);
            updateStatus();
        }
    }

    private void openDialog(android.app.Dialog dialog) {
        setPanelOpen(false);
        try {
            dialog.show();
        } catch (Throwable t) {
            Log.w(TAG, "dialog failed: " + t);
        }
    }

    private void instantReset() {
        setPanelOpen(false);
        try {
            LocationSpoofer.stop();
            Toast.makeText(activity, Loc.t("Real GPS restored"), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
        updateStatus();
    }

    private void togglePanel() {
        setPanelOpen(!panelOpen);
        Log.i(TAG, "globe tapped, panel=" + panelOpen);
    }

    private void setPanelOpen(boolean open) {
        panelOpen = open;
        if (panel == null) return;
        if (open) {
            panel.setVisibility(View.VISIBLE);
            panel.setAlpha(0f);
            panel.setTranslationX(BC.dpf(activity, 18f));
            panel.animate().alpha(1f).translationX(0f).setDuration(160L).start();
            updateStatus();
            layoutPanelFromCurrent();
        } else {
            panel.setVisibility(View.GONE);
        }
    }

    private void layoutPanelFromCurrent() {
        if (railButton == null) return;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) railButton.getLayoutParams();
        layoutPanel(lp.leftMargin, lp.topMargin);
    }

    private void layoutPanel(int railLeft, int railTop) {
        if (panel == null || mapRoot == null) return;
        int margin = BC.dp(activity, (int) PANEL_MARGIN_DP);
        int panelW = BC.dp(activity, (int) PANEL_WIDTH_DP);
        int left = Math.max(BC.dp(activity, 8f), railLeft - margin - panelW);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) panel.getLayoutParams();
        lp.leftMargin = left;
        lp.topMargin = Math.max(BC.dp(activity, 130f), railTop - BC.dp(activity, 8f));
        lp.width = panelW;
        lp.gravity = Gravity.TOP | Gravity.START;
        panel.setLayoutParams(lp);
        final int finalRailTop = railTop;
        panel.post(() -> {
            if (panel == null || destroyed) return;
            int h = panel.getHeight();
            if (h <= 0 || lastChromeH <= 0) return;
            int bottomLimit = lastChromeTop + lastChromeH - BC.dp(activity, 78f);
            int maxTop = bottomLimit - h;
            int minTop = BC.dp(activity, 128f);
            int want = finalRailTop - BC.dp(activity, 8f);
            if (want > maxTop) want = maxTop;
            if (want < minTop) want = minTop;
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) panel.getLayoutParams();
            if (p.topMargin != want) {
                p.topMargin = want;
                panel.setLayoutParams(p);
            }
        });
    }

    private void updateStatus() {
        if (statusLabel == null) return;
        try {
            if (LocationSpoofer.isEnabled()) {
                if (LocationSpoofer.isRouteRunning()) {
                    int pct = (int) Math.round(LocationSpoofer.getRouteProgress() * 100);
                    statusLabel.setText(String.format(Locale.US, "Spoofing · driving %d%% · %.5f, %.5f", pct,
                            LocationSpoofer.getLat(), LocationSpoofer.getLon()));
                } else {
                    statusLabel.setText(String.format(Locale.US, "Spoofing · %.5f, %.5f",
                            LocationSpoofer.getLat(), LocationSpoofer.getLon()));
                }
                statusLabel.setTextColor(TravelStyle.ACCENT);
            } else if (LocationSpoofer.getLastError() != null) {
                statusLabel.setText(Loc.t("Mock location permission needed"));
                statusLabel.setTextColor(TravelStyle.WARN);
            } else {
                statusLabel.setText(Loc.t("Live GPS · not spoofing"));
                statusLabel.setTextColor(TravelStyle.SUB);
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onSpooferChanged() {
        if (destroyed) return;
        main.post(() -> {
            updateStatus();
            updateRailActiveState();
        });
    }

    private void updateRailActiveState() {
        if (railButton == null || railIcon != null) return;
        try {
            fr.josselinonduty.snapchat.ui.ValdiHost.updateRailButtonActive(railButton,
                    LocationSpoofer.isEnabled(), this::togglePanel);
        } catch (Throwable ignored) {
        }
    }
}
