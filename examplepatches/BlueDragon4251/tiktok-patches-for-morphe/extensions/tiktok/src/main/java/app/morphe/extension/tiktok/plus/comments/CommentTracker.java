package app.morphe.extension.tiktok.plus.comments;

import android.app.Activity;
import app.morphe.extension.tiktok.plus.ToolDialog;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import app.morphe.extension.tiktok.plus.BlueTools;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Tracks only visible, bound native comment cells. Runs on the UI thread. */
public final class CommentTracker {
    private static final WeakHashMap<View, Cell> cells = new WeakHashMap<>();
    private static final List<Cell> visible = new ArrayList<>();
    private static final HashSet<String> notified = new HashSet<>();
    private static String owner = "", video = "";
    private static Visits visit;
    private static long lastVisible;

    private CommentTracker() {}

    static final class Cell {
        final String id, root, aid, snippet;
        final long created;
        final ColorDrawable stripe = new ColorDrawable();
        int top;
        boolean attached;
        Cell(Object model) {
            id = read(model, "getCid");
            aid = read(model, "getAwemeId");
            String parent = read(model, "getRootCommentId");
            if (!valid(parent)) parent = read(model, "getReplyId");
            if (!valid(parent)) parent = read(model, "getDirectReplyCid");
            root = valid(parent) ? parent : id;
            String value = read(model, "getText").replace('\n', ' ').trim();
            snippet = value.isEmpty() ? "Comment …" + id.substring(Math.max(0, id.length() - 6))
                    : value.substring(0, value.offsetByCodePoints(0, Math.min(64, value.codePointCount(0, value.length()))));
            long seconds;
            try { seconds = Long.parseLong(read(model, "getCreateTime")); }
            catch (NumberFormatException ignored) { seconds = 0; }
            created = seconds;
        }
        void remove(View view) {
            if (attached) view.getOverlay().remove(stripe);
            attached = false;
        }
        void mark(View view, boolean fresh, boolean watched) {
            if (!fresh && !watched) { remove(view); return; }
            int width = Math.max(2, Math.round(view.getResources().getDisplayMetrics().density * 3));
            int x = view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? view.getWidth() - width : 0;
            int color = fresh ? Color.rgb(0, 204, 207) : Color.rgb(166, 119, 255);
            if (stripe.getColor() != color) stripe.setColor(color);
            stripe.setBounds(x, width, x + width, Math.max(width, view.getHeight() - width));
            if (!attached) { view.getOverlay().add(stripe); attached = true; }
        }
    }

    private static String read(Object object, String name) {
        try {
            Method method = object.getClass().getMethod(name);
            method.setAccessible(true);
            Object result = method.invoke(object);
            return result == null ? "" : result.toString();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { return ""; }
    }
    static boolean valid(String value) { return value != null && value.matches("[1-9][0-9]{0,24}"); }

    public static void bind(View view, Object manager) {
        if (view == null || !BlueTools.enabled("comments")) return;
        try {
            Cell old = cells.remove(view);
            if (old != null) old.remove(view);
            Cell row = resolve(manager);
            if (row != null) cells.put(view, row);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {}
    }

    static Cell resolve(Object manager) throws IllegalAccessException {
        if (manager == null) return null;
        Cell result = null;
        Object selected = null;
        for (Class<?> type = manager.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) ||
                        !field.getType().getName().equals("com.ss.android.ugc.aweme.comment.model.Comment")) continue;
                field.setAccessible(true);
                Object model = field.get(manager);
                if (model == null || model == selected) continue;
                Cell row = new Cell(model);
                if (!valid(row.id) || !valid(row.aid)) continue;
                // Two distinct valid models may refer to a reply and its parent. Never guess.
                if (result != null) return null;
                selected = model;
                result = row;
            }
        }
        return result;
    }

    // Global visibility clips to parents, not to the composer drawn over the list.
    // Resolve each 48.4.2 list once per snapshot, without retaining its window.
    static final class Viewports {
        private static final int LIST = 0x7f0a69be, CONTENT = 0x7f0a18b1; // w6a, h0g
        private static final int COLUMN = 0x7f0a4a85, SHEET = 0x7f0a2d2e; // qb_, ku8
        private static final int BAR = 0x7f0a2a54, INPUT = 0x7f0a184c; // kah, gxq
        private final Map<View, Rect> areas = new IdentityHashMap<>();

        private static View parent(View v) {
            return v != null && v.getParent() instanceof View ? (View) v.getParent() : null;
        }

        private static View ancestor(View v, int id) {
            for (View p = parent(v); p != null; p = parent(p)) if (p.getId() == id) return p;
            return null;
        }

        private static boolean overlaps(View sheet, int id, Rect area, Rect bar) {
            View v = sheet.findViewById(id);
            return v instanceof ViewGroup && v.isShown() && v.getAlpha() > 0f
                    && v.getGlobalVisibleRect(bar) && bar.intersect(area)
                    && bar.width() >= area.width() * .75f && bar.top >= area.centerY();
        }

        private static Rect viewport(View list) {
            View column = parent(ancestor(list, CONTENT));
            View sheet = parent(column);
            if (sheet == null || sheet.getId() != SHEET || column.getId() != COLUMN) return null;
            Rect area = new Rect(), bar = new Rect();
            if (!list.getGlobalVisibleRect(area)) return new Rect();
            if (overlaps(sheet, BAR, area, bar) || overlaps(sheet, INPUT, area, bar)) area.bottom = bar.top;
            return area;
        }

        boolean includes(View row, Rect bounds) {
            if (bounds.height() < 12) return false;
            View list = ancestor(row, LIST);
            if (list == null) return true;
            if (!areas.containsKey(list)) areas.put(list, viewport(list));
            Rect area = areas.get(list);
            if (area == null) return true;
            int minimum = Math.round(24 * row.getResources().getDisplayMetrics().density);
            return bounds.intersect(area) && bounds.height() >= Math.min(minimum, row.getHeight())
                    && bounds.width() >= Math.min(minimum, row.getWidth());
        }
    }

    public static void tick(Activity activity) {
        refresh(activity, BlueTools.account());
    }

    private static void refresh(Activity activity, String account) {
        long now = SystemClock.elapsedRealtime();
        if (!account.equals(owner)) {
            if (!owner.isEmpty()) disable();
            owner = account;
        }
        visible.clear();
        if (account.isEmpty() || cells.isEmpty()) return;
        Rect bounds = new Rect();
        Viewports viewports = new Viewports();
        for (Map.Entry<View, Cell> item : cells.entrySet()) {
            View v = item.getKey();
            Cell row = item.getValue();
            if (v == null) continue;
            boolean shown = v.isAttachedToWindow() && v.isShown() && v.getGlobalVisibleRect(bounds)
                    && viewports.includes(v, bounds)
                    && app.morphe.extension.tiktok.plus.editor.ThemeEditor.ownsWindow(activity, v.getRootView());
            if (!shown || !v.hasWindowFocus()) {
                if (shown && visit != null && video.equals(row.aid)) lastVisible = now;
                row.remove(v);
                continue;
            }
            if (visible.isEmpty()) {
                if (!video.equals(row.aid) || visit == null || now - lastVisible > 2500) {
                    video = row.aid;
                    notified.clear();
                    visit = new Visits(activity, account, video, System.currentTimeMillis() / 1000L);
                }
                lastVisible = now;
            }
            if (!video.equals(row.aid)) { row.remove(v); continue; }
            row.top = bounds.top;
            visible.add(row);
            boolean watched = visit.watched(row.root);
            boolean fresh = visit.isNew(row.created);
            row.mark(v, fresh, watched);
            if (fresh && watched && !row.root.equals(row.id) && notified.add(row.root)) {
                Toast.makeText(activity, "New reply in a saved discussion", Toast.LENGTH_SHORT).show();
            }
        }
        java.util.Collections.sort(visible, (a, b) -> Integer.compare(a.top, b.top));
    }

    // Capture while the comments window still has focus. Opening the tools dialog
    // will temporarily make every row fail the visibility check.
    public static Runnable menuAction(Activity activity) {
        final String account = BlueTools.account();
        try {
            refresh(activity, account);
        } catch (RuntimeException | LinkageError detached) {
            visible.clear();
        }
        final Visits session = visit;
        final List<Cell> rows = new ArrayList<>(visible);
        return () -> {
            if (!account.equals(BlueTools.account()) || session != visit) return;
            if (account.isEmpty()) {
                Toast.makeText(activity, "Sign in to track discussions", Toast.LENGTH_SHORT).show();
                return;
            }
            open(activity, account, session, rows);
        };
    }

    private static void open(Activity activity, String account, Visits session, List<Cell> rows) {
        ArrayList<String> labels = new ArrayList<>();
        if (session != null && owner.equals(account)) for (Cell row : rows) {
            labels.add((session.watched(row.root) ? "★ " : "☆ ") +
                    (session.isNew(row.created) ? "NEW · " : "") + row.snippet);
        }
        if (labels.isEmpty()) { saved(activity, account); return; }
        new ToolDialog(activity)
                .setTitle("Tap a thread to save or remove it")
                .setItems(labels.toArray(new String[0]), (d, i) -> {
                    if (!account.equals(BlueTools.account()) || session != visit) return;
                    String root = rows.get(i).root;
                    boolean save = !session.watched(root);
                    session.watch(root, save);
                    Toast.makeText(activity, save ? "Discussion saved" : "Discussion removed", Toast.LENGTH_SHORT).show();
                }).setPositiveButton("Saved discussions", (d, i) -> saved(activity, account))
                .setNegativeButton("Close", null).show();
    }

    private static void saved(Activity a, String account) {
        if (!account.equals(BlueTools.account())) return;
        List<String> ids = Visits.bookmarks(a, account);
        AlertDialog.Builder dialog = new ToolDialog(a).setTitle("Saved discussions");
        if (ids.isEmpty()) dialog.setMessage("Open comments and tap BlueIT to save a thread. Cyan marks new comments since your previous visit. Purple marks saved threads. Updates are checked when you view replies.");
        else {
            List<String> labels = new ArrayList<>();
            for (String id : ids) labels.add("Video " + id.replace("/", "\nThread "));
            dialog.setItems(labels.toArray(new String[0]), (d, i) -> {
                if (!account.equals(BlueTools.account())) return;
                String id = ids.get(i);
                String[] parts = id.split("/");
                if (parts.length != 2 || !valid(parts[0]) || !valid(parts[1])) return;
                new ToolDialog(a).setTitle("Saved discussion").setMessage(labels.get(i))
                        .setPositiveButton("Open video", (dd, j) -> {
                            if (!account.equals(BlueTools.account())) return;
                            try {
                                Uri link = Uri.parse("snssdk1233://aweme/detail/" + parts[0])
                                        .buildUpon().appendQueryParameter("comment_id", parts[1])
                                        .appendQueryParameter("show_comment", "1").build();
                                a.startActivity(new Intent(Intent.ACTION_VIEW, link).setPackage(a.getPackageName()));
                            } catch (RuntimeException e) {
                                Toast.makeText(a, "Video unavailable", Toast.LENGTH_SHORT).show();
                            }
                        }).setNeutralButton("Remove", (dd, j) -> {
                            if (account.equals(BlueTools.account())) Visits.remove(a, account, id);
                        }).setNegativeButton("Cancel", null).show();
            });
        }
        dialog.setNegativeButton("Close", null).show();
    }

    public static void disable() {
        for (Map.Entry<View, Cell> item : cells.entrySet()) {
            View v = item.getKey();
            if (v != null) item.getValue().remove(v);
        }
        cells.clear();
        visible.clear();
        notified.clear();
        visit = null;
        owner = video = "";
    }
    public static void clear(Context context) { disable(); Visits.clear(context); }
}
