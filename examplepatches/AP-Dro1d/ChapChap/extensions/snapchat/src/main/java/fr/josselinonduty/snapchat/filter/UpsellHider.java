package fr.josselinonduty.snapchat.filter;

import fr.josselinonduty.snapchat.SnapStrings;
import android.app.Activity;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.Ui;

/**
 * Hides Snapchat+ upsell banners and AI feature rows from the current activity window by walking
 * the decor view hierarchy. Conservative: only small clickable containers or the label itself are
 * hidden, and everything is restored when the matching toggle is turned off.
 */
public final class UpsellHider {
    private static final Pattern PLUS_ACTION = Pattern.compile(
            "(?is)(?:snapchat\\s*\\+|snapchat\\s*plus).{0,60}?(?:try|get|upgrade|subscribe|join|unlock|offer|free trial|ad[- ]?free|exclusive|limited|discount|%\\s*off|save|essayer|abonn|passez|offre|testen|jetzt|werbefrei|prueba|suscr|hazte)"
                    + "|(?:try|get|upgrade|subscribe|join|unlock|offer|free trial|ad[- ]?free|go ad|remove ads|essayer|abonnez|passez|teste|jetzt|prueba|suscr).{0,40}?(?:snapchat\\s*\\+|snapchat\\s*plus)");
    private static final Pattern AI = Pattern.compile(
            "(?i)(?:^|\\b)(?:my ai|ai assistant|ask ai|chat with (?:my )?ai|ai chat|ai style|dream lab|ai lens|imagine lens|ai generated|ai chatbot|talk to ai)(?:\\b|$)");
    private static final Pattern SPONSORED = Pattern.compile(
            "(?i)^(?:sponsored|publicité|publicite|anzeige|patrocinado|sponsorisé|gesponsert)$");

    private static final Map<Activity, UpsellHider> ACTIVE = new WeakHashMap<>();

    private final WeakReference<Activity> activityRef;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<View, Integer> hidden = new WeakHashMap<>();
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            Activity activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            try {
                pass(activity);
            } catch (Throwable ignored) {
            }
            handler.postDelayed(this, 1000L);
        }
    };

    private UpsellHider(Activity activity) {
        this.activityRef = new WeakReference<>(activity);
    }

    public static void attach(Activity activity) {
        if (activity == null) return;
        synchronized (ACTIVE) {
            UpsellHider existing = ACTIVE.get(activity);
            if (existing != null) {
                existing.schedule();
                return;
            }
            UpsellHider hider = new UpsellHider(activity);
            ACTIVE.put(activity, hider);
            hider.schedule();
        }
    }

    public static void refresh(Activity activity) {
        if (activity == null) return;
        UpsellHider hider;
        synchronized (ACTIVE) {
            hider = ACTIVE.get(activity);
        }
        if (hider != null) hider.handler.post(hider.tick);
    }

    public static void stop(Activity activity) {
        if (activity == null) return;
        UpsellHider hider;
        synchronized (ACTIVE) {
            hider = ACTIVE.remove(activity);
        }
        if (hider != null) hider.handler.removeCallbacksAndMessages(null);
    }

    private void schedule() {
        handler.removeCallbacks(tick);
        handler.postDelayed(tick, 350L);
    }

    public static boolean matches(CharSequence text) {
        if (text == null) return false;
        if (Prefs.getBool(Prefs.BC_PAUSED, false)) return false;
        String s = text.toString().trim();
        if (s.length() < 3) return false;
        if (Prefs.getBool(Prefs.HIDE_UPSELLS, true)) {
            if (PLUS_ACTION.matcher(s).find()) return true;
            if (SPONSORED.matcher(s).matches()) return true;
        }
        if (Prefs.getBool(Prefs.HIDE_AI, true)) {
            if (AI.matcher(s).find()) return true;
        }
        // Chat filter bar chips / banner hiders (exact label matches, all off by default).
        if (Prefs.getBool(Prefs.HIDE_CHIP_NEW_REACTIONS, false) && SnapStrings.matchesEither(s, "New Reactions")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_NEAR_ME, false) && SnapStrings.matchesEither(s, "Near me")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_UNREPLIED, false) && SnapStrings.matchesEither(s, "Unreplied")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_CALLS, false) && SnapStrings.matchesEither(s, "Calls")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_BEST_FRIENDS, false) && SnapStrings.matchesEither(s, "Best Friends")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_STREAKS, false) && SnapStrings.matchesEither(s, "Streaks")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_NEW, false) && SnapStrings.matchesEither(s, "New")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_GAMES, false) && SnapStrings.matchesEither(s, "Games")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_GROUPS, false) && SnapStrings.matchesEither(s, "Groups")) return true;
        if (Prefs.getBool(Prefs.HIDE_CHIP_MY_AI, false) && SnapStrings.matchesEither(s, "My AI")) return true;
        if (Prefs.getBool(Prefs.HIDE_STRUCTURAL_UI, false) && matchesStructural(s)) return true;
        if (HiderRules.matches(s)) return true;
        return false;
    }

    private static boolean matchesStructural(CharSequence text) {
        if (text == null) return false;
        String low = text.toString().trim().toLowerCase(Locale.ROOT);
        if (low.isEmpty() || low.length() > 160) return false;
        return low.equals("share live location") || low.equals("live location")
                || low.equals("send live location") || low.equals("record a voice note")
                || low.equals("voice note") || low.equals("voice record")
                || low.equals("hold to record") || low.equals("add stickers")
                || low.equals("stickers") || low.equals("sticker")
                || low.equals("suggested friend stories") || low.equals("suggested stories")
                || low.equals("unread messages") || low.equals("unread message")
                || low.equals("new messages") || low.equals("jump to unread")
                || low.equals("my stories") || low.equals("my story")
                || low.equals("add to story") || low.equals("post to story")
                || low.equals("post to my story") || low.equals("map reactions")
                || low.equals("map reaction") || low.equals("billboard");
    }

    private static boolean structuralClass(View v) {
        if (v == null) return false;
        String cls = v.getClass().getName();
        return cls.contains("BillboardFeedHeaderPromptComponent")
                || cls.contains("MapReaction")
                || cls.contains("LiveLocationShare")
                || cls.contains("VoiceRecordButton")
                || cls.contains("StickerButton");
    }

    private void pass(Activity activity) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null) return;
        int screenH = Ui.screenHeight(activity);
        int screenW = Ui.screenWidth(activity);
        List<View> found = new ArrayList<>();
        scan(decor, found, 0, 0);
        for (View label : found) {
            View target = pickContainer(label, decor, screenW, screenH);
            if (target != null && target.getVisibility() == View.VISIBLE) {
                hidden.put(target, target.getVisibility());
                target.setVisibility(View.INVISIBLE);
            }
        }
        // Restore views we hid earlier that no longer show a matching label.
        List<View> restore = new ArrayList<>();
        for (View v : hidden.keySet()) {
            if (v == null) continue;
            if (!containsMatch(v, 0)) restore.add(v);
        }
        for (View v : restore) {
            hidden.remove(v);
            try {
                v.setVisibility(View.VISIBLE);
            } catch (Throwable ignored) {
            }
        }
        try {
            RemoveAnythingEditor.sync(activity, decor);
        } catch (Throwable ignored) {
        }
    }

    private void scan(View v, List<View> out, int depth, int skipped) {
        if (v == null || depth > 26 || out.size() >= 40) return;
        if (v.getVisibility() != View.VISIBLE) return;
        String cls = v.getClass().getName();
        if (cls.contains("RecyclerView") && depth > 0) {
            // Still scan its children: only rows on screen are attached.
        }
        if (!(v instanceof EditText)) {
            boolean hit = false;
            if (v instanceof TextView) {
                TextView tv = (TextView) v;
                CharSequence text = tv.getText();
                if (text != null && text.length() <= 240 && matches(text)) hit = true;
            }
            if (!hit) {
                CharSequence desc = v.getContentDescription();
                if (desc != null && desc.length() <= 120 && matches(desc)) hit = true;
            }
            if (!hit && Prefs.getBool(Prefs.HIDE_STRUCTURAL_UI, false)) {
                CharSequence desc = v.getContentDescription();
                if (desc != null && matchesStructural(desc)) hit = true;
                if (!hit && structuralClass(v)) hit = true;
            }
            if (hit) {
                Rect r = new Rect();
                if (v.getGlobalVisibleRect(r) && r.width() > 0 && r.height() > 0) {
                    out.add(v);
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int count = g.getChildCount();
            if (count > 80) count = 80;
            for (int i = 0; i < count; i++) {
                scan(g.getChildAt(i), out, depth + 1, skipped);
            }
        }
    }

    private View pickContainer(View label, View decor, int screenW, int screenH) {
        View best = label;
        View current = label;
        int maxArea = (int) (screenW * (float) screenH * 0.30f);
        for (int i = 0; i < 3; i++) {
            ViewParent p = current.getParent();
            if (!(p instanceof View)) break;
            View parent = (View) p;
            if (parent == decor) break;
            String cls = parent.getClass().getName();
            if (parent instanceof ViewGroup && (cls.contains("RecyclerView") || cls.contains("ListView")
                    || cls.contains("ScrollView") || cls.contains("ViewPager"))) {
                break;
            }
            if (parent instanceof EditText) break;
            int w = parent.getWidth();
            int h = parent.getHeight();
            if (w <= 0 || h <= 0) break;
            if (w * h > maxArea || parent.getHeight() > (int) (screenH * 0.30f)) break;
            int textCount = countTextViews(parent, 0);
            if (textCount > 8) break;
            if (parent.isClickable() || parent.getBackground() != null) {
                // Only hide a container when it is mostly the upsell unit.
                if (textCount <= 6) best = parent;
            }
            current = parent;
        }
        return best;
    }

    private int countTextViews(View v, int depth) {
        if (v == null || depth > 8) return 0;
        int n = v instanceof TextView ? 1 : 0;
        if (n > 8) return n;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int c = Math.min(g.getChildCount(), 30);
            for (int i = 0; i < c; i++) {
                n += countTextViews(g.getChildAt(i), depth + 1);
                if (n > 8) return n;
            }
        }
        return n;
    }

    private boolean containsMatch(View v, int depth) {
        if (v == null || depth > 8) return false;
        if (!(v instanceof EditText)) {
            if (v instanceof TextView) {
                CharSequence text = ((TextView) v).getText();
                if (text != null && matches(text)) return true;
            }
            CharSequence desc = v.getContentDescription();
            if (desc != null && desc.length() <= 120 && matches(desc)) return true;
            if (Prefs.getBool(Prefs.HIDE_STRUCTURAL_UI, false)) {
                desc = v.getContentDescription();
                if (desc != null && matchesStructural(desc)) return true;
                if (structuralClass(v)) return true;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int c = Math.min(g.getChildCount(), 30);
            for (int i = 0; i < c; i++) {
                if (containsMatch(g.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }
}
