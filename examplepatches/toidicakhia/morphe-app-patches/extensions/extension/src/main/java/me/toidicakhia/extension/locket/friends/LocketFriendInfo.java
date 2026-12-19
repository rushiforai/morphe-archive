package me.toidicakhia.extension.locket.friends;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Captures deserialized Locket User objects (Lmc5) so the Friends list can
 * display @username + UID and tapping a friend opens a User Info dialog.
 */
@SuppressWarnings("unused")
public final class LocketFriendInfo {
    private static final String TAG = "LocketFriendInfo";
    private static final int VIRTUAL_ID_LIMIT = 400;
    private static volatile String lastBadgeSignature = "";
    private static volatile String lastStateSignature = "";
    private static volatile String lastErrorSignature = "";

    public static final class UserRecord {
        public final String uid;
        public final String firstName;
        public final String lastName;
        public final String username;
        public final String profilePictureUrl;
        public final String badge;
        public final String celebrity;
        public String originalDisplayName;

        UserRecord(String uid, String firstName, String lastName, String username,
                   String profilePictureUrl, String badge, String celebrity) {
            this.uid = uid == null ? "" : uid;
            this.firstName = firstName == null ? "" : firstName;
            this.lastName = lastName == null ? "" : lastName;
            this.username = username == null ? "" : username;
            this.profilePictureUrl = profilePictureUrl == null ? "" : profilePictureUrl;
            this.badge = badge == null ? "" : badge;
            this.celebrity = celebrity == null ? "" : celebrity;
            this.originalDisplayName = displayName();
        }

        public String displayName() {
            String full = (firstName + " " + lastName).trim();
            if (!full.isEmpty()) return full;
            if (!username.isEmpty()) return "@" + username;
            return uid;
        }
    }

    private static final Map<String, UserRecord> BY_UID =
            Collections.synchronizedMap(new LinkedHashMap<>());

    private LocketFriendInfo() {
    }

    /** Hooked on Lkc5;->c(Lgz3;)Ljava/lang/Object; and Lvy3;->D(Ljava/lang/String;)Lul0;. */
    public static void recordParsedUser(Object parsed) {
        if (parsed == null) return;
        try {
            if ("sl0".equals(parsed.getClass().getName())) {
                recordUser(readObject(parsed, "a"));
            } else {
                recordUser(parsed);
            }
        } catch (Throwable t) {
            LocketLogger.d(TAG, "recordParsedUser skipped: " + t.getMessage());
        }
    }

    public static void recordUser(Object user) {
        if (user == null) return;
        try {
            String uid = readString(user, "a");
            if (uid == null || uid.isEmpty()) return;
            String first = readString(user, "b");
            String last = readString(user, "c");
            String cls = user.getClass().getName();
            String username;
            String picUrl;
            String badge;
            String celeb;
            if ("q11".equals(cls)) {
                // AuthProfileProjection: a uid, b first, c last, d temp,
                // e deleted, f username, g phone, h profile_picture_url, i birthday.
                username = unwrapFogString(user, "f");
                picUrl = unwrapFogString(user, "h");
                badge = "";
                celeb = "";
            } else {
                // mc5 (PublicProfile): e username, f imageUrl, h badge, i celebrity.
                username = unwrapFogString(user, "e");
                picUrl = unwrapFogString(user, "f");
                badge = unwrapFogString(user, "h");
                celeb = unwrapFogString(user, "i");
            }
            UserRecord baseRecord = new UserRecord(uid, first, last, username, picUrl, badge, celeb);
            String originalName = baseRecord.displayName();
            String nickname = LocketFriendExtras.resolveDisplayName(uid, originalName);
            UserRecord record = baseRecord;
            if (nickname != null && !nickname.equals(originalName)) {
                applyDisplayNickname(user, nickname);
                record = new UserRecord(uid, nickname, "", username, picUrl, badge, celeb);
            }
            record.originalDisplayName = originalName;
            BY_UID.put(uid, record);
        } catch (Throwable t) {
            LocketLogger.d(TAG, "recordUser skipped: " + t.getMessage());
        }
    }

    private static void applyDisplayNickname(Object user, String nickname) {
        try {
            Field first = user.getClass().getField("b");
            Field last = user.getClass().getField("c");
            if (first.getType() != String.class || last.getType() != String.class) {
                return;
            }
            first.setAccessible(true);
            last.setAccessible(true);
            first.set(user, nickname);
            last.set(user, "");
        } catch (Throwable ignored) {
        }
    }

    public static UserRecord findByUid(String uid) {
        return uid == null ? null : BY_UID.get(uid);
    }

    public static UserRecord findByDisplayName(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        String needle = text.trim().toLowerCase(Locale.ROOT);
        synchronized (BY_UID) {
            for (UserRecord u : BY_UID.values()) {
                if (u.displayName().toLowerCase(Locale.ROOT).equals(needle)
                        || (u.originalDisplayName != null
                        && u.originalDisplayName.toLowerCase(Locale.ROOT).equals(needle))
                        || (!u.username.isEmpty()
                        && u.username.toLowerCase(Locale.ROOT).equals(needle))) {
                    return u;
                }
            }
        }
        return null;
    }

    public static List<UserRecord> allUsers() {
        synchronized (BY_UID) {
            return new ArrayList<>(BY_UID.values());
        }
    }

    public static void install(Activity activity) {
        if (activity == null) return;
        android.view.Window window = activity.getWindow();
        if (window == null) return;
        android.view.View decorView = window.getDecorView();
        if (!(decorView instanceof FrameLayout)) return;
        FrameLayout decor = (FrameLayout) decorView;
        decor.post(() -> {
            decor.getViewTreeObserver().addOnGlobalLayoutListener(
                    () -> syncFriendListBadges(activity, decor));
            final Runnable poll = new Runnable() {
                @Override
                public void run() {
                    if (activity.isFinishing() || activity.isDestroyed()
                            || !decor.isAttachedToWindow()) {
                        return;
                    }
                    syncFriendListBadges(activity, decor);
                    decor.postDelayed(this, 450L);
                }
            };
            decor.postDelayed(poll, 450L);
        });
    }

    private static void syncFriendListBadges(Activity activity, FrameLayout decor) {
        if (LocketSettings.isPaused() || Build.VERSION.SDK_INT < 21 || BY_UID.isEmpty()) {
            return;
        }
        try {
            View hostRoot = null;
            List<MatchedRow> matches = new ArrayList<>();
            for (View root : collectRootViews(decor)) {
                List<MatchedRow> local = new ArrayList<>();
                if (scanViewTree(root, local)) {
                    dedupeMatches(local);
                    hostRoot = root;
                    matches = local;
                    break;
                }
            }
            String state = BY_UID.size() + ":" + (hostRoot != null) + ":" + matches.size();
            if (!state.equals(lastStateSignature)) {
                lastStateSignature = state;
                LocketLogger.d(TAG, "friends-ui users=" + BY_UID.size()
                        + " header=" + (hostRoot != null) + " matches=" + matches.size());
            }
            if (hostRoot == null || matches.isEmpty() || !(hostRoot instanceof ViewGroup)) {
                hideBadgeLayer();
                return;
            }
            FrameLayout badgeLayer = findOrCreateBadgeLayer(activity, hostRoot);
            if (badgeLayer == null) {
                return;
            }
            String sig = hostRoot.hashCode() + "|" + buildLayoutSignature(matches);
            if (sig.equals(lastBadgeSignature)
                    && badgeLayer.getChildCount() == matches.size()) {
                return;
            }
            lastBadgeSignature = sig;
            badgeLayer.removeAllViews();
            badgeLayer.setVisibility(View.VISIBLE);
            int[] loc = new int[2];
            hostRoot.getLocationOnScreen(loc);
            float d = activity.getResources().getDisplayMetrics().density;
            for (MatchedRow row : matches) {
                TextView chip = new TextView(activity);
                String label = (row.user.username.isEmpty() ? "" : "@" + row.user.username + " · ")
                        + row.user.uid;
                chip.setText(label);
                chip.setTextSize(10.5f);
                chip.setTextColor(0xFFE8B84B);
                chip.setSingleLine(true);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xCC161616);
                bg.setCornerRadius(6 * d);
                chip.setBackground(bg);
                int padH = Math.round(6 * d);
                int padV = Math.round(2 * d);
                chip.setPadding(padH, padV, padH, padV);
                chip.setClickable(true);
                chip.setOnClickListener(v -> showUserInfoDialog(activity, row.user));
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.LEFT | Gravity.TOP);
                lp.leftMargin = Math.max(0, row.bounds.left - loc[0]);
                lp.topMargin = Math.max(0, row.bounds.bottom - loc[1]);
                badgeLayer.addView(chip, lp);
            }
        } catch (Throwable error) {
            String err = String.valueOf(error);
            if (!err.equals(lastErrorSignature)) {
                lastErrorSignature = err;
                LocketLogger.w(TAG, "syncFriendListBadges failed", error);
            }
        }
    }

    private static String buildLayoutSignature(List<MatchedRow> matches) {
        StringBuilder sb = new StringBuilder();
        for (MatchedRow row : matches) {
            sb.append(row.user.uid).append('@')
                    .append(row.bounds.left).append(',')
                    .append(row.bounds.top).append(',')
                    .append(row.bounds.right).append(',')
                    .append(row.bounds.bottom).append(';');
        }
        return sb.toString();
    }

    private static WeakReference<FrameLayout> activeBadgeLayer = new WeakReference<>(null);
    private static WeakReference<View> activeBadgeHost = new WeakReference<>(null);

    private static void hideBadgeLayer() {
        FrameLayout layer = activeBadgeLayer.get();
        if (layer != null) {
            layer.removeAllViews();
            layer.setVisibility(View.GONE);
        }
        lastBadgeSignature = "";
    }

    private static FrameLayout findOrCreateBadgeLayer(Activity activity, View hostRoot) {
        FrameLayout existingLayer = activeBadgeLayer.get();
        View existingHost = activeBadgeHost.get();
        if (existingLayer != null && existingHost == hostRoot
                && existingLayer.getParent() == hostRoot) {
            return existingLayer;
        }
        if (existingLayer != null && existingLayer.getParent() instanceof ViewGroup) {
            ((ViewGroup) existingLayer.getParent()).removeView(existingLayer);
        }
        FrameLayout layer = new FrameLayout(activity);
        layer.setClickable(false);
        layer.setFocusable(false);
        ViewGroup root = (ViewGroup) hostRoot;
        ViewGroup.LayoutParams params = root instanceof FrameLayout
                ? new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT)
                : new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
        root.addView(layer, params);
        activeBadgeLayer = new WeakReference<>(layer);
        activeBadgeHost = new WeakReference<>(hostRoot);
        return layer;
    }

    private static final class MatchedRow {
        final UserRecord user;
        final Rect bounds;
        MatchedRow(UserRecord user, Rect bounds) {
            this.user = user;
            this.bounds = bounds;
        }
    }

    private static List<View> collectRootViews(View decor) {
        List<View> roots = new ArrayList<>();
        try {
            Class<?> wmg = Class.forName("android.view.WindowManagerGlobal");
            Object instance = wmg.getMethod("getInstance").invoke(null);
            Field viewsField = wmg.getDeclaredField("mViews");
            viewsField.setAccessible(true);
            Object value = viewsField.get(instance);
            if (value instanceof List) {
                for (Object item : (List<?>) value) {
                    if (item instanceof View && ((View) item).isAttachedToWindow()) {
                        roots.add((View) item);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (roots.isEmpty() && decor != null) {
            roots.add(decor);
        }
        return roots;
    }

    private static void dedupeMatches(List<MatchedRow> matches) {
        for (int i = matches.size() - 1; i >= 0; i--) {
            MatchedRow a = matches.get(i);
            for (int j = 0; j < i; j++) {
                MatchedRow b = matches.get(j);
                if (a.user.uid.equals(b.user.uid) && a.bounds.equals(b.bounds)) {
                    matches.remove(i);
                    break;
                }
            }
        }
    }

    private static boolean scanViewTree(View view, List<MatchedRow> out) {
        if (view == null || view.getVisibility() != View.VISIBLE) return false;
        boolean found = false;
        try {
            AccessibilityNodeProvider provider = view.getAccessibilityNodeProvider();
            if (provider != null) {
                // Compose assigns virtual view ids straight from its semantics node ids,
                // which start at 1 and stay small. Querying them directly avoids the
                // hidden-API child-id array and works without an accessibility service.
                for (int id = 1; id <= VIRTUAL_ID_LIMIT; id++) {
                    AccessibilityNodeInfo node = null;
                    try {
                        node = provider.createAccessibilityNodeInfo(id);
                        if (node != null && processTextNode(node, out)) found = true;
                    } catch (Throwable ignored) {
                    } finally {
                        if (node != null) node.recycle();
                    }
                }
            } else {
                AccessibilityNodeInfo info = view.createAccessibilityNodeInfo();
                if (info != null) {
                    found |= processTextNode(info, out);
                    info.recycle();
                }
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (scanViewTree(group.getChildAt(i), out)) found = true;
                }
            }
        } catch (Throwable ignored) {
        }
        return found;
    }

    private static boolean processTextNode(AccessibilityNodeInfo node, List<MatchedRow> out) {
        CharSequence text = node.getText();
        if (text == null) return false;
        String s = text.toString();
        String lower = s.trim().toLowerCase(Locale.ROOT);
        boolean foundHeader = lower.contains("your friends")
                || lower.contains("bạn bè")
                || lower.contains("friends added")
                || (lower.contains("friends") && lower.contains("out of"));
        UserRecord u = findByDisplayName(s);
        if (u != null) {
            Rect r = new Rect();
            node.getBoundsInScreen(r);
            if (!r.isEmpty() && r.top > 200) {
                out.add(new MatchedRow(u, r));
            }
        }
        return foundHeader;
    }

    public static void showUserInfoDialog(Activity activity, UserRecord user) {
        if (activity == null || user == null || activity.isFinishing()) return;
        StringBuilder sb = new StringBuilder();
        sb.append("Name: ").append(user.displayName()).append("\n");
        if (user.originalDisplayName != null
                && !user.originalDisplayName.equals(user.displayName())) {
            sb.append("Original name: ").append(user.originalDisplayName).append("\n");
        }
        sb.append("Username: ").append(user.username.isEmpty() ? "(none)" : "@" + user.username)
                .append("\n");
        sb.append("UID: ").append(user.uid);
        if (!user.badge.isEmpty()) {
            sb.append("\nBadge: ").append(user.badge);
        }
        if (!user.celebrity.isEmpty()) {
            sb.append("\nCelebrity: ").append(user.celebrity);
        }
        if (!user.profilePictureUrl.isEmpty()) {
            sb.append("\nAvatar: ").append(user.profilePictureUrl);
        }
        final String fullInfo = sb.toString();
        new AlertDialog.Builder(activity)
                .setTitle(user.displayName())
                .setMessage(fullInfo)
                .setPositiveButton("Copy UID", (d, w) -> copy(activity, "UID", user.uid))
                .setNeutralButton("Copy @user", (d, w) -> copy(activity, "Username",
                        user.username.isEmpty() ? user.uid : "@" + user.username))
                .setNegativeButton("Close", null)
                .show();
    }

    private static void copy(Context context, String label, String value) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, value));
            Toast.makeText(context, "Copied " + label, Toast.LENGTH_SHORT).show();
        }
    }

    private static Object readObject(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            return f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readString(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            Object v = f.get(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String unwrapFogString(Object obj, String field) {
        try {
            Field f = obj.getClass().getField(field);
            Object fog = f.get(obj);
            if (fog == null) return "";
            Field val = fog.getClass().getField("a");
            Object inner = val.get(fog);
            return inner == null ? "" : String.valueOf(inner);
        } catch (Throwable ignored) {
            return "";
        }
    }
}
