package fr.josselinonduty.snapchat.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.tools.MessageVaultDialog;

/**
 * Adds a native action strip ("Message vault" / "SnapTweaks") directly above Snapchat's message
 * long-press sheet. 14.33.1.0 renders that sheet as Valdi virtual rows inside a PopupWindow
 * (PopupDecorView > FrameLayout id_0x7f0b1a60), so its rows cannot be extended as child views.
 * Instead we add our own native LinearLayout as a sibling child of the PopupDecorView, positioned
 * just above the sheet bounds. It lives and dies with the popup window.
 */
public final class MessageSheetInjector {
    private static final String TAG = "snapbtweaks_msg_strip";
    private static final String LOG = "SnapTweaksMsgSheet";
    private static final int CONTAINER_ID = 0x7f0b1a60;
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Runnable> tickers = new WeakHashMap<>();
    private static boolean reflTried;
    private static Object wmgInstance;
    private static java.lang.reflect.Field fViews;
    private static volatile String lastDiag = "";
    private static final java.util.Map<ViewGroup, View> observers = new WeakHashMap<>();
    private static volatile float lastTouchX, lastTouchY;
    private static volatile long lastTouchAt;
    private static volatile int containerId = CONTAINER_ID;
    private static volatile boolean resolved;

    private MessageSheetInjector() {}

    private static void diag(String msg) {
        if (msg == null || msg.equals(lastDiag)) return;
        lastDiag = msg;
        Log.i(LOG, msg);
    }

    private static void resolve(Context ctx) {
        if (resolved || ctx == null) return;
        resolved = true;
        try {
            int id = ctx.getResources().getIdentifier("id_0x7f0b1a60", "id", ctx.getPackageName());
            if (id != 0) containerId = id;
        } catch (Throwable ignored) {
        }
    }

    public static void attach(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) return;
        synchronized (tickers) {
            if (tickers.containsKey(activity)) return;
            final Runnable tick = new Runnable() {
                @Override
                public void run() {
                    try {
                        if (activity.isFinishing() || activity.isDestroyed()) return;
                        inject(activity);
                    } catch (Throwable ignored) {
                    }
                    main.postDelayed(this, 320L);
                }
            };
            tickers.put(activity, tick);
            main.post(tick);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        Runnable r;
        synchronized (tickers) {
            r = tickers.remove(activity);
        }
        if (r != null) main.removeCallbacks(r);
    }

    private static void initRefl() {
        if (reflTried) return;
        reflTried = true;
        try {
            Class<?> wmg = Class.forName("android.view.WindowManagerGlobal");
            wmgInstance = wmg.getMethod("getInstance").invoke(null);
            java.lang.reflect.Field f = wmg.getDeclaredField("mViews");
            f.setAccessible(true);
            fViews = f;
        } catch (Throwable t) {
            Log.w(LOG, "WindowManagerGlobal init failed: " + t);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<View> allWindowViews() {
        List<View> out = new ArrayList<>();
        initRefl();
        if (wmgInstance == null || fViews == null) return out;
        try {
            Object v = fViews.get(wmgInstance);
            if (v instanceof List) {
                for (Object o : (List<Object>) v) {
                    if (o instanceof View) out.add((View) o);
                }
            }
        } catch (Throwable t) {
            diag("mViews failed: " + t);
        }
        return out;
    }

    private static void inject(final Activity activity) {
        resolve(activity);
        ensureObserver(activity);
        List<View> roots = allWindowViews();
        for (View root : roots) {
            if (!(root instanceof ViewGroup)) continue;
            if (root.getClass().getName().contains("PopupDecorView") == false) continue;
            View container = root.findViewById(containerId);
            if (container == null) continue;
            ViewGroup popup = (ViewGroup) root;
            if (popup.findViewWithTag(TAG) != null) {
                diag("strip already present");
                return;
            }
            if (container.getHeight() <= 0) return;
            try {
                int top = 0;
                View cur = container;
                int guard = 0;
                while (cur != null && cur != popup && guard++ < 12) {
                    top += cur.getTop();
                    android.view.ViewParent vp = cur.getParent();
                    cur = (vp instanceof View) ? (View) vp : null;
                }
                if (cur != popup || top <= 0) {
                    int[] rl = new int[2];
                    int[] cl = new int[2];
                    popup.getLocationOnScreen(rl);
                    container.getLocationOnScreen(cl);
                    top = cl[1] - rl[1];
                    if (top <= 0) top = container.getTop();
                }
                int stripH = BC.dp(activity, 48f);
                int gap = BC.dp(activity, 10f);
                int topMargin = Math.max(BC.dp(activity, 12f), top - stripH - gap);

                try {
                    if (lastTouchAt > 0 && android.os.SystemClock.uptimeMillis() - lastTouchAt < 12000L) {
                        float tx = lastTouchX, ty = lastTouchY;
                        lastTouchAt = 0;
                        fr.josselinonduty.snapchat.tools.MessageTools.captureForPoint(tx, ty);
                    }
                } catch (Throwable ignored) {
                }
                LinearLayout strip = new LinearLayout(activity);
                strip.setOrientation(LinearLayout.HORIZONTAL);
                strip.setGravity(Gravity.CENTER_VERTICAL);
                strip.setTag(TAG);
                strip.setBackground(BC.round(BC.card(), BC.dpf(activity, 18f), BC.stroke(), BC.dpf(activity, 1f)));
                strip.setPadding(BC.dp(activity, 6f), BC.dp(activity, 5f), BC.dp(activity, 6f), BC.dp(activity, 5f));
                strip.setElevation(BC.dpf(activity, 8f));

                strip.addView(stripButton(activity, "Message vault", false, v -> {
                    try {
                        new MessageVaultDialog(activity).show();
                    } catch (Throwable ignored) {
                    }
                }), BC.margins(BC.lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f), 0, 0, BC.dp(activity, 6f), 0));
                if (fr.josselinonduty.snapchat.tools.MessageTools.hasCurrent()) {
                    strip.addView(stripButton(activity, "Tools", false, v -> {
                        try {
                            fr.josselinonduty.snapchat.tools.MessageTools.show(activity);
                        } catch (Throwable ignored) {
                        }
                    }), BC.margins(BC.lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.8f), 0, 0, BC.dp(activity, 6f), 0));
                }
                if (fr.josselinonduty.snapchat.tools.DeletedItems.hasDismissableHoldTarget()) {
                    final String dismissLabel = fr.josselinonduty.snapchat.tools.DeletedItems.holdDismissLabel();
                    strip.addView(stripButton(activity, dismissLabel, false, v -> {
                        try {
                            fr.josselinonduty.snapchat.tools.DeletedItems.dismissHoldTarget();
                            if (strip.getParent() instanceof ViewGroup) {
                                ((ViewGroup) strip.getParent()).removeView(strip);
                            }
                        } catch (Throwable ignored) {
                        }
                    }), BC.margins(BC.lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.35f), 0, 0, BC.dp(activity, 6f), 0));
                    strip.addView(stripButton(activity, "SnapTweaks", true, v -> {
                        try {
                            ModOverlay.openPanel(activity, "home");
                        } catch (Throwable ignored) {
                        }
                    }), BC.lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
                } else {
                    strip.addView(stripButton(activity, "SnapTweaks", true, v -> {
                        try {
                            ModOverlay.openPanel(activity, "home");
                        } catch (Throwable ignored) {
                        }
                    }), BC.lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
                }

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, stripH);
                lp.gravity = Gravity.TOP;
                lp.topMargin = topMargin;
                lp.leftMargin = BC.dp(activity, 12f);
                lp.rightMargin = BC.dp(activity, 12f);
                popup.addView(strip, lp);
                diag("injected strip top=" + top + " topMargin=" + topMargin + " height=" + container.getHeight());
            } catch (Throwable t) {
                diag("inject failed: " + t);
            }
            return;
        }
    }

    private static void ensureObserver(Activity activity) {
        try {
            View contentV = activity.findViewById(android.R.id.content);
            if (!(contentV instanceof ViewGroup)) return;
            ViewGroup content = (ViewGroup) contentV;
            View existing = observers.get(content);
            if (existing != null && existing.getParent() == content) return;
            if (content.findViewWithTag("chapchap_touch_observer") != null) return;
            TouchObserver obs = new TouchObserver(activity);
            obs.setTag("chapchap_touch_observer");
            content.addView(obs, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            observers.put(content, obs);
        } catch (Throwable ignored) {
        }
    }

    private static final class TouchObserver extends View {
        TouchObserver(Context c) {
            super(c);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            setClickable(false);
            setFocusable(false);
        }

        @Override
        public boolean dispatchTouchEvent(android.view.MotionEvent ev) {
            try {
                if (ev != null && ev.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                    lastTouchX = ev.getRawX();
                    lastTouchY = ev.getRawY();
                    lastTouchAt = android.os.SystemClock.uptimeMillis();
                }
            } catch (Throwable ignored) {
            }
            return false;
        }
    }

    private static TextView stripButton(Context c, String label, boolean primary, View.OnClickListener click) {
        int accent = BC.accent(c);
        TextView tv = BC.text(c, label, 13.5f, primary ? BC.onAccent(c) : BC.text(), true);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setBackground(primary
                ? BC.pressable(BC.round(accent, BC.dpf(c, 14f)), BC.alpha(0xFFFFFFFF, 0.20f))
                : BC.pressable(BC.round(BC.chip(), BC.dpf(c, 14f)), BC.alpha(accent, 0.22f)));
        tv.setClickable(true);
        tv.setPadding(BC.dp(c, 10f), 0, BC.dp(c, 10f), 0);
        tv.setOnClickListener(click);
        return tv;
    }
}
