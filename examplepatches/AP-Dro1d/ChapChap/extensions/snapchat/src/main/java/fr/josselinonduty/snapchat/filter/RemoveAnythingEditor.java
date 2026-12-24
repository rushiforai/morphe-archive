package fr.josselinonduty.snapchat.filter;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/**
 * Temporary in-memory Remove Anything edit session plus host-screen overlay.
 * While active, visible eligible Snapchat controls are outlined in place with a dashed
 * border and a small x badge; tapping x opens exact control/screen confirmation.
 * State is static and exits on process relaunch.
 */
public final class RemoveAnythingEditor {
    private static boolean active = false;
    private static final LinkedHashMap<String, Boolean> UNDO = new LinkedHashMap<>();
    private static WeakReference<Activity> hostRef = new WeakReference<>(null);
    private static OverlayView overlay;
    private static ViewGroup overlayParent;

    private RemoveAnythingEditor() {}

    public static boolean isActive() {
        return active;
    }

    public static void start() {
        active = true;
    }

    public static void stop() {
        active = false;
        UNDO.clear();
        detachOverlay();
        refreshHost();
    }

    public static boolean hasUndo() {
        return !UNDO.isEmpty();
    }

    public static int undoSize() {
        return UNDO.size();
    }

    public static boolean isHidden(RemoveAnythingCatalog.Entry e) {
        return e != null && Prefs.getBoolRaw(e.prefKey, false);
    }

    public static int setRule(RemoveAnythingCatalog.Entry e, boolean value) {
        if (e == null || !e.eligible) return 0;
        boolean cur = Prefs.getBoolRaw(e.prefKey, false);
        if (cur == value) return 0;
        if (!UNDO.containsKey(e.id)) UNDO.put(e.id, cur);
        Prefs.setBool(e.prefKey, value);
        refreshHost();
        scheduleOverlayRefresh();
        return 1;
    }

    public static int restoreAll() {
        int n = 0;
        for (RemoveAnythingCatalog.Entry e : RemoveAnythingCatalog.entries()) {
            if (!e.eligible || !Prefs.getBoolRaw(e.prefKey, false)) continue;
            if (!UNDO.containsKey(e.id)) UNDO.put(e.id, true);
            Prefs.setBool(e.prefKey, false);
            n++;
        }
        refreshHost();
        scheduleOverlayRefresh();
        return n;
    }

    public static int undo() {
        int restored = 0;
        for (Map.Entry<String, Boolean> en : new ArrayList<>(UNDO.entrySet())) {
            RemoveAnythingCatalog.Entry e = RemoveAnythingCatalog.byId(en.getKey());
            if (e == null) continue;
            Prefs.setBool(e.prefKey, en.getValue());
            restored++;
        }
        UNDO.clear();
        refreshHost();
        scheduleOverlayRefresh();
        return restored;
    }

    private static void refreshHost() {
        try {
            Activity a = hostRef.get();
            if (a != null) UpsellHider.refresh(a);
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleOverlayRefresh() {
        try {
            final Activity a = hostRef.get();
            if (a == null || overlay == null) return;
            overlay.postDelayed(() -> {
                try {
                    Activity host = hostRef.get();
                    if (host != null && overlay != null) overlay.refresh(host);
                } catch (Throwable ignored) {
                }
            }, 450L);
        } catch (Throwable ignored) {
        }
    }

    private static void detachOverlay() {
        try {
            if (overlay != null && overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
        } catch (Throwable ignored) {
        }
        overlay = null;
        overlayParent = null;
    }

    /** Called from UpsellHider.pass every tick for attached Snapchat activities. */
    public static void sync(Activity activity, View decor) {
        if (activity == null) return;
        try {
            if (activity.getClass().getName().contains("SnapTweaksActivity")) return;
            if (!active) {
                if (overlay != null) detachOverlay();
                return;
            }
            hostRef = new WeakReference<>(activity);
            View contentV = activity.findViewById(android.R.id.content);
            if (!(contentV instanceof ViewGroup)) return;
            ViewGroup content = (ViewGroup) contentV;
            if (overlay == null || overlayParent != content) {
                detachOverlay();
                OverlayView ov = new OverlayView(activity, content);
                try {
                    content.addView(ov, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                } catch (Throwable t) {
                    return;
                }
                overlay = ov;
                overlayParent = content;
            }
            overlay.refresh(activity);
        } catch (Throwable ignored) {
        }
    }

    private static RemoveAnythingCatalog.Entry findEntry(String raw, Set<String> screens) {
        if (raw == null || screens == null || screens.isEmpty()) return null;
        String text = raw.trim();
        if (text.isEmpty() || text.length() > 56 || text.indexOf('\n') >= 0) return null;
        String lower = text.toLowerCase(Locale.US);
        RemoveAnythingCatalog.Entry best = null;
        int bestScore = -1;
        for (RemoveAnythingCatalog.Entry e : RemoveAnythingCatalog.entries()) {
            if (!e.eligible || e.label == null) continue;
            if (!screens.contains(e.screen)) continue;
            String label = e.label.trim().toLowerCase(Locale.US);
            if (label.isEmpty()) continue;
            boolean hit = e.prefix ? lower.startsWith(label) : lower.equals(label);
            if (!hit) continue;
            int score = (lower.equals(label) ? 1000 : 500) + label.length();
            if (score > bestScore) {
                bestScore = score;
                best = e;
            }
        }
        return best;
    }

    private static final class Target {
        final RectF label;
        final RectF badge;
        final RemoveAnythingCatalog.Entry entry;

        Target(RectF label, RectF badge, RemoveAnythingCatalog.Entry entry) {
            this.label = label;
            this.badge = badge;
            this.entry = entry;
        }
    }

    private static final class OverlayView extends View {
        private final WeakReference<Activity> actRef;
        private final ViewGroup content;
        private final float density;
        private final int accent;
        private final int onAccent;
        private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cross = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<Target> targets = new ArrayList<>();
        private final Handler handler = new Handler(Looper.getMainLooper());
        private Target pressed;

        OverlayView(Activity activity, ViewGroup content) {
            super(activity);
            this.actRef = new WeakReference<>(activity);
            this.content = content;
            this.density = activity.getResources().getDisplayMetrics().density;
            this.accent = BC.accent(activity);
            this.onAccent = BC.onAccent(activity);
            setWillNotDraw(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            try {
                setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            } catch (Throwable ignored) {
            }
            outline.setStyle(Paint.Style.STROKE);
            outline.setColor(accent);
            outline.setStrokeWidth(Math.max(1f, 1.2f * density));
            outline.setPathEffect(new DashPathEffect(new float[]{4f * density, 3f * density}, 0f));
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(accent);
            cross.setStyle(Paint.Style.STROKE);
            cross.setColor(onAccent);
            cross.setStrokeCap(Paint.Cap.ROUND);
            cross.setStrokeWidth(Math.max(1.4f, 1.8f * density));
        }

        void refresh(Activity activity) {
            if (!isActive()) {
                targets.clear();
                invalidate();
                return;
            }
            if (getWidth() <= 0 || getHeight() <= 0) {
                post(this::refreshFromHost);
                return;
            }
            List<Target> next = new ArrayList<>();
            int[] origin = new int[2];
            getLocationOnScreen(origin);
            int screenW = activity.getResources().getDisplayMetrics().widthPixels;
            int screenH = activity.getResources().getDisplayMetrics().heightPixels;
            Set<String> screens = detectScreens(content);
            scanCompat(content, origin, screenW, screenH, next, 0, screens);
            targets.clear();
            if (next.size() > 40) next = next.subList(0, 40);
            targets.addAll(next);
            invalidate();
        }

        private void refreshFromHost() {
            Activity a = actRef.get();
            if (a != null) refresh(a);
        }

        private void scanCompat(View v, int[] origin, int screenW, int screenH, List<Target> out, int depth, Set<String> screens) {
            if (v == null || v == this || depth > 28 || out.size() >= 40) return;
            if (v.getVisibility() != View.VISIBLE) return;
            if (!(v instanceof EditText)) {
                RemoveAnythingCatalog.Entry e = null;
                if (v instanceof TextView) {
                    CharSequence cs = ((TextView) v).getText();
                    if (cs != null) e = findEntry(cs.toString(), screens);
                }
                if (e == null) {
                    CharSequence desc = v.getContentDescription();
                    if (desc != null && desc.length() <= 120) e = findEntry(desc.toString(), screens);
                }
                if (e != null) {
                    Rect r = new Rect();
                    if (v.getGlobalVisibleRect(r) && r.width() > 0 && r.height() > 0
                            && r.width() < screenW * 0.80f && r.height() < screenH * 0.25f) {
                        float l = r.left - origin[0];
                        float t = r.top - origin[1];
                        float rr = r.right - origin[0];
                        float b = r.bottom - origin[1];
                        float padX = 5f * density;
                        float padY = 3f * density;
                        RectF label = new RectF(
                                Math.max(2f * density, l - padX),
                                Math.max(2f * density, t - padY),
                                Math.min(getWidth() - 2f * density, rr + padX),
                                Math.min(getHeight() - 2f * density, b + padY));
                        float rad = 10f * density;
                        float bx = Math.min(getWidth() - rad, Math.max(rad, label.right));
                        float by = Math.min(getHeight() - rad, Math.max(rad, label.top));
                        RectF badge = new RectF(bx - rad, by - rad, bx + rad, by + rad);
                        boolean duplicate = false;
                        for (Target ex : out) {
                            if (Math.abs(ex.label.left - label.left) < 2f && Math.abs(ex.label.top - label.top) < 2f) {
                                duplicate = true;
                                break;
                            }
                        }
                        if (!duplicate) out.add(new Target(label, badge, e));
                    }
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                int count = Math.min(g.getChildCount(), 120);
                for (int i = 0; i < count; i++) {
                    scanCompat(g.getChildAt(i), origin, screenW, screenH, out, depth + 1, screens);
                }
            }
        }

        private Set<String> detectScreens(View root) {
            Set<String> texts = new HashSet<>();
            collectTexts(root, texts, 0);
            Set<String> screens = new HashSet<>();
            boolean feedChips = texts.contains("games") && (texts.contains("near me") || texts.contains("unreplied")
                    || texts.contains("groups") || texts.contains("best friends") || texts.contains("calls"));
            if (feedChips) screens.add("Chat feed and filters");
            boolean cameraHome = (texts.contains(".5") && texts.contains("1x") && texts.contains("memories")
                    && texts.contains("ai"))
                    || (texts.contains("flip camera") && texts.contains("camera capture")
                    && (texts.contains("ai lens") || texts.contains("selfie settings") || texts.contains("memories")));
            if (cameraHome) screens.add("Camera and editor");
            boolean addFriends = texts.contains("added me") && texts.contains("find friends")
                    && texts.contains("all contacts");
            if (addFriends) screens.add("Friends and invitations");
            boolean inviteFriends = texts.contains("invite friends") && texts.contains("whatsapp")
                    && texts.contains("copy");
            if (inviteFriends) screens.add("Friends and invitations");
            boolean searchOverlay = texts.contains("best friends") && texts.contains("find friends");
            if (searchOverlay) screens.add("Friends and invitations");
            boolean chatScreen = texts.contains("jump to earliest available") && texts.contains("earliest");
            if (chatScreen) screens.add("Conversation and voice notes");
            if (chatScreen && (texts.contains("group") || texts.contains("members") || texts.contains("group members"))) {
                screens.add("Group chats");
            }
            boolean tabsNav = (texts.contains("chat") || texts.contains("camera"))
                    && (texts.contains("map") || texts.contains("spotlight") || texts.contains("stories"));
            if (tabsNav && !chatScreen) screens.add("Tabs and navigation");
            boolean actionSheet = (texts.contains("save in chat") || texts.contains("forward message")
                    || texts.contains("copy link") || texts.contains("generate song"))
                    && (texts.contains("copy") || texts.contains("save") || texts.contains("snap reply"));
            if (actionSheet) screens.add("Message action sheet");
            boolean profile = texts.contains("public profile") || texts.contains("edit profile")
                    || texts.contains("snapcode") || texts.contains("share profile");
            if (profile) screens.add("Profile and identity");
            if (texts.contains("camera roll") && (texts.contains("saved") || texts.contains("favorites") || texts.contains("favourites"))) {
                screens.add("Memories and saved items");
            }
            return screens;
        }

        private void collectTexts(View v, Set<String> out, int depth) {
            if (v == null || v == this || depth > 24 || out.size() > 260 || v.getVisibility() != View.VISIBLE) return;
            if (v instanceof TextView) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null) {
                    String t = cs.toString().trim().toLowerCase(Locale.US);
                    if (!t.isEmpty() && t.length() <= 80) out.add(t);
                }
            }
            CharSequence cd = v.getContentDescription();
            if (cd != null) {
                String t = cd.toString().trim().toLowerCase(Locale.US);
                if (!t.isEmpty() && t.length() <= 80) out.add(t);
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                int count = Math.min(g.getChildCount(), 80);
                for (int i = 0; i < count; i++) collectTexts(g.getChildAt(i), out, depth + 1);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (!isActive()) return;
            float rad = 10f * density;
            float s = 3.2f * density;
            for (Target t : targets) {
                canvas.drawRoundRect(t.label, 6f * density, 6f * density, outline);
                float cx = t.badge.centerX();
                float cy = t.badge.centerY();
                canvas.drawCircle(cx, cy, rad, fill);
                canvas.drawLine(cx - s, cy - s, cx + s, cy + s, cross);
                canvas.drawLine(cx - s, cy + s, cx + s, cy - s, cross);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!isActive()) return false;
            try {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    for (Target t : targets) {
                        if (t.badge.contains(event.getX(), event.getY())) {
                            pressed = t;
                            return true;
                        }
                    }
                    return false;
                }
                if (action == MotionEvent.ACTION_UP) {
                    Target t = pressed;
                    pressed = null;
                    if (t != null && t.badge.contains(event.getX(), event.getY())) {
                        showConfirm(t.entry);
                        return true;
                    }
                    return false;
                }
                if (action == MotionEvent.ACTION_CANCEL) {
                    pressed = null;
                    return false;
                }
            } catch (Throwable ignored) {
            }
            return false;
        }

        private void showConfirm(final RemoveAnythingCatalog.Entry e) {
            final Activity a = actRef.get();
            if (a == null || a.isFinishing()) return;
            final boolean hidden = Prefs.getBoolRaw(e.prefKey, false);
            final boolean willHide = !hidden;
            String msg = "Control label: \u201c" + e.label + "\u201d\nScreen: " + e.screen
                    + "\nRule key: " + e.id + " \u00b7 " + e.mode + " \u00b7 " + (e.prefix ? "prefix labels" : "exact label")
                    + "\n\n" + (willHide
                    ? "Only this identified optional label is hidden. Settings, Back, consent, destructive confirmations, reporting, blocking, account security and content disclosures stay reachable."
                    : "The control returns immediately on the identified screen.");
            try {
                new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(willHide ? Loc.t("Hide this control?") : Loc.t("Bring back this control?"))
                        .setMessage(Loc.t(msg))
                        .setPositiveButton(willHide ? Loc.t("Hide") : Loc.t("Bring back"), (d, w) -> {
                            setRule(e, willHide);
                            handler.postDelayed(() -> {
                                Activity host = actRef.get();
                                if (host != null) {
                                    try {
                                        UpsellHider.refresh(host);
                                    } catch (Throwable ignored) {
                                    }
                                    refresh(host);
                                }
                            }, 250L);
                        })
                        .setNegativeButton(Loc.t("Cancel"), null)
                        .show();
            } catch (Throwable ignored) {
            }
        }
    }
}
