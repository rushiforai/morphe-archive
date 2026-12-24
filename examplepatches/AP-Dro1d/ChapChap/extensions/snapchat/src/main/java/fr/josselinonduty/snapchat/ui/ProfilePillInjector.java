package fr.josselinonduty.snapchat.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * Native SnapTweaks control surface on Snapchat profile pages (markers: Our Chat / Group Members /
 * Public Profile / Friendships are Private). Collapsed: M3 pill with optional gold Snapchat+ badge.
 * Tap -> expands to a native row card with live toggles (Snapchat+ badge, Stealth mode, Fake
 * Snapscore, Fake Snapstreak) and an "Open SnapTweaks panel" row. Removed when leaving the page.
 */
public final class ProfilePillInjector {
    private static final String TAG_VIEW = "snaptweaks_profile_pill";
    private static final String LOG = "SnapTweaksProfilePill";
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Runnable> tickers = new WeakHashMap<>();
    private static final Map<Activity, Boolean> expandedState = new WeakHashMap<>();
    private static boolean logged;

    private ProfilePillInjector() {}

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
                        scan(activity);
                    } catch (Throwable ignored) {
                    }
                    main.postDelayed(this, 450L);
                }
            };
            tickers.put(activity, tick);
            main.postDelayed(tick, 500L);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        Runnable r;
        synchronized (tickers) {
            r = tickers.remove(activity);
        }
        if (r != null) main.removeCallbacks(r);
        expandedState.remove(activity);
    }

    private static boolean expanded(Activity a) {
        Boolean b = expandedState.get(a);
        return b != null && b;
    }

    private static String signature(Activity a) {
        return (expanded(a) ? "1" : "0") + "|" + (Prefs.getBool(Prefs.SNAPCHAT_PLUS_SPOOF, false) ? "1" : "0")
                + "|" + (Prefs.isStealth() ? "1" : "0")
                + "|" + (Prefs.getBool(Prefs.FAKE_SNAP_SCORE_ON, false) ? "1" : "0")
                + "|" + (Prefs.getBool(Prefs.FAKE_SNAPSTREAK_ON, false) ? "1" : "0");
    }

    private static void scan(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        // Marker text can vanish while the profile RecyclerView recycles or scrolls; the
        // profile list id is the stable page identity, so prefer either signal.
        boolean profile = hasMarker(root, 0) || hasProfileList(activity, root);
        // Native integration only: wrap the profile page's RecyclerView adapter so our rows are
        // real Snapchat list items (ProfileRowsAdapter). No floating overlay card is added.
        ProfileRowsInjector.scan(activity, root, profile);
        View existing = root.findViewWithTag(TAG_VIEW);
        if (existing != null && existing.getParent() == root) root.removeView(existing);
        if (profile && !logged) {
            logged = true;
            Log.i(LOG, "native profile rows active (no overlay card)");
        }
    }

    private static View buildCollapsed(final Activity activity, Context c) {
        LinearLayout pill = new LinearLayout(c);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setBackground(BC.round(BC.card(), BC.dpf(c, 26f), BC.stroke(), BC.dpf(c, 1f)));
        pill.setPadding(BC.dp(c, 7f), BC.dp(c, 6f), BC.dp(c, 7f), BC.dp(c, 6f));
        pill.setElevation(BC.dpf(c, 12f));

        if (Prefs.getBool(Prefs.SNAPCHAT_PLUS_SPOOF, false)) {
            TextView badge = BC.text(c, "\u2726 Snapchat+", 12.5f, 0xFF1A1300, true);
            badge.setPadding(BC.dp(c, 12f), BC.dp(c, 8f), BC.dp(c, 12f), BC.dp(c, 8f));
            badge.setBackground(BC.round(0xFFFFD36E, BC.dpf(c, 18f)));
            badge.setSingleLine(true);
            badge.setTypeface(Typeface.create(BC.fontFamily(), Typeface.BOLD));
            pill.addView(badge, BC.margins(BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 34f)), 0, 0, BC.dp(c, 6f), 0));
        }

        TextView btn = BC.text(c, "SnapTweaks", 12.5f, BC.onAccent(c), true);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setPadding(BC.dp(c, 14f), 0, BC.dp(c, 14f), 0);
        btn.setBackground(BC.pressable(BC.round(BC.accent(c), BC.dpf(c, 18f)), BC.alpha(0xFFFFFFFF, 0.2f)));
        btn.setClickable(true);
        btn.setOnClickListener(v -> {
            expandedState.put(activity, true);
        });
        pill.addView(btn, BC.lp(ViewGroup.LayoutParams.WRAP_CONTENT, BC.dp(c, 34f)));
        return pill;
    }

    private static View buildExpanded(final Activity activity, Context c) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(BC.round(BC.card(), BC.dpf(c, 22f), BC.stroke(), BC.dpf(c, 1f)));
        card.setPadding(BC.dp(c, 14f), BC.dp(c, 10f), BC.dp(c, 14f), BC.dp(c, 10f));
        card.setElevation(BC.dpf(c, 14f));
        int width = Math.min(BC.dp(c, 330f), BC.screenW(c) - BC.dp(c, 36f));
        card.setMinimumWidth(width);
        card.setLayoutParams(new ViewGroup.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout header = new LinearLayout(c);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = BC.text(c, "SnapTweaks", 15f, BC.text(), true);
        header.addView(title, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = BC.text(c, "\u00D7", 20f, BC.dim(), true);
        close.setGravity(Gravity.CENTER);
        close.setPadding(BC.dp(c, 10f), 0, BC.dp(c, 4f), 0);
        close.setClickable(true);
        close.setOnClickListener(v -> expandedState.put(activity, false));
        header.addView(close);
        card.addView(header, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, 0, 0, BC.dp(c, 6f)));

        addToggleRow(activity, c, card, "Snapchat+ badge", Prefs.SNAPCHAT_PLUS_SPOOF, false, null);
        addToggleRow(activity, c, card, "Stealth mode", null, false, "stealth");
        addToggleRow(activity, c, card, "Fake Snapscore", Prefs.FAKE_SNAP_SCORE_ON, false, null);
        addToggleRow(activity, c, card, "Fake Snapstreak", Prefs.FAKE_SNAPSTREAK_ON, false, null);
        if (Prefs.getBool(Prefs.PROFILE_PICTURE_DOWNLOAD, false)) {
            LinearLayout saveRow = new LinearLayout(c);
            saveRow.setOrientation(LinearLayout.HORIZONTAL);
            saveRow.setGravity(Gravity.CENTER_VERTICAL);
            saveRow.setPadding(BC.dp(c, 10f), BC.dp(c, 5f), BC.dp(c, 4f), BC.dp(c, 5f));
            TextView saveTxt = BC.text(c, "Save profile picture", 13.5f, BC.text(), true);
            saveRow.addView(saveTxt, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            saveRow.setClickable(true);
            saveRow.setBackground(BC.pressable(BC.round(BC.chip(), BC.dpf(c, 12f)), BC.alpha(BC.accent(c), 0.16f)));
            saveRow.setOnClickListener(v -> {
                try {
                    fr.josselinonduty.snapchat.tools.ProfilePictureDownloader.save(activity);
                } catch (Throwable ignored) {
                }
            });
            card.addView(saveRow, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 38f)));
        }

        LinearLayout openRow = new LinearLayout(c);
        openRow.setOrientation(LinearLayout.HORIZONTAL);
        openRow.setGravity(Gravity.CENTER_VERTICAL);
        openRow.setPadding(BC.dp(c, 10f), BC.dp(c, 10f), BC.dp(c, 10f), BC.dp(c, 6f));
        openRow.setBackground(BC.pressable(BC.round(BC.accent(c), BC.dpf(c, 14f)), BC.alpha(0xFFFFFFFF, 0.18f)));
        TextView openTxt = BC.text(c, "Open full SnapTweaks panel", 13f, BC.onAccent(c), true);
        openRow.addView(openTxt, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        openRow.setClickable(true);
        openRow.setOnClickListener(v -> {
            try {
                ModOverlay.openPanel(activity, "home");
            } catch (Throwable ignored) {
            }
        });
        card.addView(openRow, BC.margins(BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 38f)), 0, BC.dp(c, 6f), 0, 0));
        return card;
    }

    private static void addToggleRow(final Activity activity, Context c, LinearLayout card, String label, final String prefKey, boolean def, final String special) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(BC.dp(c, 10f), BC.dp(c, 5f), BC.dp(c, 4f), BC.dp(c, 5f));
        TextView tv = BC.text(c, label, 13.5f, BC.text(), true);
        row.addView(tv, BC.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final ToggleView sw = new ToggleView(c);
        boolean on;
        if ("stealth".equals(special)) on = Prefs.isStealth();
        else on = Prefs.getBool(prefKey, def);
        sw.setChecked(on);
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> {
            try {
                if ("stealth".equals(special)) Prefs.setStealth(isChecked);
                else Prefs.setBool(prefKey, isChecked);
            } catch (Throwable ignored) {
            }
        });
        row.addView(sw, BC.lp(BC.dp(c, 48f), BC.dp(c, 28f)));
        card.addView(row, BC.lp(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 40f)));
    }

    private static boolean hasProfileList(Activity activity, View root) {
        try {
            int id = activity.getResources().getIdentifier("id_0x7f0b1561", "id", activity.getPackageName());
            if (id == 0) id = 0x7f0b1561;
            return root.findViewById(id) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasMarker(View v, int depth) {
        if (v == null || depth > 28) return false;
        if (v instanceof TextView) {
            CharSequence t = ((TextView) v).getText();
            if (t != null) {
                String s = t.toString().trim();
                if ("Our Chat".equals(s) || "Group Members".equals(s) || "Public Profile".equals(s)
                        || "Friendships are Private".equals(s)) {
                    return true;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = Math.min(g.getChildCount(), 60);
            for (int i = 0; i < n; i++) {
                if (hasMarker(g.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }
}
