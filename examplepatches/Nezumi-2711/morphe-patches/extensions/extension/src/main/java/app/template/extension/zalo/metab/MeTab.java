package app.template.extension.zalo.metab;

import android.content.Context;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Hides promotion rows of the Me tab (issue 108): zBusiness, zCloud and zStyle.
 *
 * <p>The Me tab is drawn by a Zinstant template that pulls its rows from the list {@code TabMeView.Q6}
 * builds. {@link #hideRow} runs on every row of that list just before Zalo drops its hidden rows, so a row
 * flagged here disappears with no gap. zStyle is part of the server-downloaded layout, so no data hook
 * reaches it: {@link #hideZStyle} edits the layout tree (ZOM) of the Me tab body instead, when Zalo gives
 * the tree to the layout, and {@link #onDocumentUpdate} redoes the edit when Zalo lays the same tree out again.
 */
public final class MeTab {
    private MeTab() { }

    private static final String TAG = "MeTab";
    private static final String CLOUD_TIP = "tip.tabme.zcloud";

    // Row ids of Zalo's row enum (xc9.a).
    private static final int BA_TOOL = 7;
    private static final int BA_IAP = 8;
    private static final int ZALO_CLOUD = 10;
    private static final int PROMOTE_BA = 11;

    /** {@code View.GONE}; the value a hidden Zinstant node carries in mVisibility. */
    private static final int ZOM_GONE = 8;
    /** Largest height of a node taken as the blank spacer between two row groups. */
    private static final int SPACER_MAX_HEIGHT = 40;
    /** Tallest line that closes a row inside its own node. */
    private static final int DIVIDER_MAX_HEIGHT = 8;
    private static final int MAX_SEARCH_DEPTH = 8;
    private static final int MAX_SEARCH_NODES = 3000;

    // Dirty flags of a Zinstant node (ZOMDirtyFlags): the fields an edit writes, so the sync copies them to the views.
    private static final int REQUEST_LAYOUT = 2;
    private static final int VISIBILITY = 16;
    private static final int RELATIVE_VISIBILITY = 32;
    private static final int BOUND = 64;
    private static final int CONTENT_BOX = 256;
    private static final int CLICK = 1024;
    private static final int EDITED_FLAGS =
            REQUEST_LAYOUT | VISIBILITY | RELATIVE_VISIBILITY | BOUND | CONTENT_BOX | CLICK;

    /**
     * The edit of each Me tab body document, empty when there was nothing to remove. Also the lock of the edits:
     * they are made on the main thread and redone on Zalo's event loop. An edit holds nodes, never the document.
     */
    private static final Map<Object, Edit> EDITS = new WeakHashMap<>();

    private static Field flagHidden;
    private static Field rowType;
    private static Field typeId;
    private static boolean fieldsFailed;

    public static boolean isBusinessHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_ME_TAB_ZBUSINESS, true);
    }

    public static boolean isCloudHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_ME_TAB_ZCLOUD, false);
    }

    public static boolean isZStyleHidden(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.HIDE_ME_TAB_ZSTYLE, false);
    }

    /** Whether the zBusiness activation tooltip on the Business tools row must stay unshown. */
    public static boolean isBusinessTipHidden() {
        return isBusinessHidden(ZaloEnv.appContext(Patch.HIDE_ME_TAB_PROMOTIONS));
    }

    /** Whether the zCloud reminder (the row's warning text and the sheet it opens) must stay unshown. */
    public static boolean isCloudReminderHidden() {
        return isCloudHidden(ZaloEnv.appContext(Patch.HIDE_ME_TAB_PROMOTIONS));
    }

    /** Whether {@code tipId} is the tip behind the zCloud red dot of the Me tab and must stay unshown. */
    public static boolean isCloudTipHidden(String tipId) {
        return CLOUD_TIP.equals(tipId) && isCloudReminderHidden();
    }

    /** Has the main screen set the zCloud red dot again, so a changed option shows at once. */
    public static void refreshCloudDot() {
        try {
            // Event 44 of Zalo's event center: the tip with this id changed.
            Object events = Class.forName("iv8").getMethod("a").invoke(null);
            events.getClass().getMethod("c", int.class, Object[].class).invoke(events, 44, new Object[] {CLOUD_TIP});
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.HIDE_ME_TAB_PROMOTIONS, TAG, "zCloud dot refresh unavailable", failure);
        }
    }

    /**
     * Hook of {@code TabMeView.Q6}, before the hidden rows are removed: flags the rows the options hide.
     * {@code row} is a {@code zkm}; only {@code qvn} rows (list entries with a row id) are touched.
     */
    public static void hideRow(Object row) {
        try {
            if (row == null || !resolveFields(row)) return;
            if (!rowType.getDeclaringClass().isInstance(row)) return;
            Object type = rowType.get(row);
            if (type == null) return;
            int id = typeId.getInt(type);
            if (shouldHide(id)) flagHidden.setBoolean(row, true);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_ME_TAB_PROMOTIONS, TAG, "row flag failed", failure);
        }
    }

    private static boolean shouldHide(int id) {
        Context context = ZaloEnv.appContext(Patch.HIDE_ME_TAB_PROMOTIONS);
        if (context == null) return false;
        switch (id) {
            case PROMOTE_BA:
            case BA_TOOL:
            case BA_IAP:
                return isBusinessHidden(context);
            case ZALO_CLOUD:
                return isCloudHidden(context) && !hasCloudPlan();
            default:
                return false;
        }
    }

    /**
     * Whether the account has a zCloud plan: {@code d0w.f()} is the stored subscription plan, -1 for none
     * ({@code d0w.m()} is plan != -1, the check Zalo's own zCloud row uses). Treated as true when unknown.
     */
    private static boolean hasCloudPlan() {
        try {
            return (Integer) Class.forName("d0w").getMethod("f").invoke(null) != -1;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_ME_TAB_PROMOTIONS, TAG, "zCloud plan check unavailable (d0w.f)", failure);
            return true;
        }
    }

    /** Hook of {@code MyProfileView.n5}: whether the header of the user's own profile gets its decoration button. */
    public static boolean showProfileDecor(boolean enabled) {
        return enabled && !isZStyleHidden(ZaloEnv.appContext(Patch.HIDE_ME_TAB_PROMOTIONS));
    }

    /** Whether a profile without a song must not ask for one or suggest one; both lead to the zStyle music shop. */
    public static boolean isProfileMusicPromptHidden() {
        return isZStyleHidden(ZaloEnv.appContext(Patch.HIDE_ME_TAB_PROMOTIONS));
    }

    /** Hook of {@code ym1.B}: drops the zStyle button from the quick access buttons ({@code obk}) of a profile. */
    public static void removeZStyleQuickAccess(List<?> items) {
        try {
            if (items == null || !isZStyleHidden(ZaloEnv.appContext(Patch.HIDE_ME_TAB_PROMOTIONS))) return;
            for (java.util.Iterator<?> it = items.iterator(); it.hasNext(); ) {
                if (isZStyleButton(it.next())) it.remove();
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_ME_TAB_PROMOTIONS, TAG, "zStyle quick access removal failed", failure);
        }
    }

    /**
     * Whether a quick access button opens zStyle: by its action data ({@code obk.a}) or title ({@code obk.f}), as the
     * server does not send it with Zalo's own zStyle type.
     */
    static boolean isZStyleButton(Object item) throws ReflectiveOperationException {
        String button = field(item, "a") + " " + field(item, "f");
        return button.toLowerCase(java.util.Locale.ROOT).contains("zstyle");
    }

    /**
     * Hook at the start of {@code ZinstantRootLayout.setZinstantRootView(dax)} for the Me tab sections: removes the
     * zStyle row from the layout tree of the body. By then the tree is laid out, but the view nodes of {@code dax}
     * copied their bounds and visibility once, in its constructor, so after an edit a new {@code dax} is built over
     * the same document and returned; otherwise {@code dax} itself is returned.
     */
    public static Object hideZStyle(View layout, Object dax) {
        try {
            if (dax == null || layout == null || !layout.getClass().getName().endsWith("TabMeZinstantSection")) return dax;
            Context context = ZaloEnv.appContext(Patch.HIDE_ME_TAB_PROMOTIONS);
            if (context == null) return dax;
            Object document = field(dax, "b");
            if (document == null || !editDocument(document, isZStyleHidden(context))) return dax;
            for (java.lang.reflect.Constructor<?> constructor : dax.getClass().getDeclaredConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length == 1 && types[0].isInstance(document)) {
                    constructor.setAccessible(true);
                    return constructor.newInstance(document);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_ME_TAB_PROMOTIONS, TAG, "zStyle row removal failed", failure);
        }
        return dax;
    }

    /**
     * Hook at the start of {@code ZOMDocument.onUpdateData()}: Zalo laid the document out again (a theme change)
     * and is about to sync the changed nodes to the views.
     */
    public static void onDocumentUpdate(Object document) {
        try {
            synchronized (EDITS) {
                if (!EDITS.containsKey(document)) return;
            }
            Context context = ZaloEnv.appContext(Patch.HIDE_ME_TAB_PROMOTIONS);
            if (context != null) updateDocument(document, isZStyleHidden(context));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_ME_TAB_PROMOTIONS, TAG, "zStyle row removal after update failed", failure);
        }
    }

    /**
     * Tracks {@code document} for later updates and, with {@code hide}, removes its zStyle row unless it is already
     * removed; true when this call changed the tree.
     */
    static boolean editDocument(Object document, boolean hide) throws ReflectiveOperationException {
        synchronized (EDITS) {
            Edit edit = EDITS.get(document);
            if (edit == null) EDITS.put(document, edit = new Edit());
            return hide && edit.isEmpty() && removeZStyleRow(document, edit);
        }
    }

    /**
     * Redoes the edit of a tracked document. The new layout replaced only the values Zalo saw as changed, so the
     * rows come back while their ancestors stay short: the rest is restored first, or they would shrink twice.
     */
    static void updateDocument(Object document, boolean hide) throws ReflectiveOperationException {
        synchronized (EDITS) {
            Edit edit = EDITS.get(document);
            if (edit == null) return;
            Set<Object> dirty = Collections.newSetFromMap(new IdentityHashMap<>());
            dirty.addAll(edit.touched);
            try {
                edit.restore();
                if (hide) removeZStyleRow(document, edit);
            } finally {
                dirty.addAll(edit.touched);
                for (Object node : dirty) markDirty(node);
            }
        }
    }

    private static void markDirty(Object node) throws ReflectiveOperationException {
        java.lang.reflect.Method change = node.getClass().getMethod("onPropertyChange", int.class);
        change.setAccessible(true);
        change.invoke(node, EDITED_FLAGS);
    }

    /** Removes the zStyle row from the tree of {@code document}, recorded in {@code edit}; true when it changed. */
    private static boolean removeZStyleRow(Object document, Edit edit) throws ReflectiveOperationException {
        Object root = field(document, "mZOMRoot");
        if (root == null) return false;
        List<Object> path = new ArrayList<>();
        int index = findZStyleRow(root, path);
        if (index < 0) return false;
        Object[] rows = children(path.get(path.size() - 1));
        boolean done = false;
        try {
            boolean changed = removeRow(edit, path, rows, index);
            done = true;
            return changed;
        } finally {
            // Never leave the tree half edited.
            if (!done) edit.restore();
        }
    }

    /**
     * Finds the zStyle row: from the node that opens the zStyle shop, else the text that starts with "zStyle", up to
     * the whole row ({@link #rowDepth}). {@code path} gets the nodes from the root to the row's parent (the row
     * list); returns the row's index there, or -1 when there is no zStyle row or its bounds are unclear.
     */
    static int findZStyleRow(Object root, List<Object> path) throws ReflectiveOperationException {
        List<Object> found = new ArrayList<>();
        if (!findNode(root, 0, false, found, new int[] {0}) && !findNode(root, 0, true, found, new int[] {0})) return -1;
        int at = rowDepth(found);
        if (at < 1) {
            NezumiLog.w(Patch.HIDE_ME_TAB_PROMOTIONS, TAG, "zStyle row bounds unclear, row left as is");
            return -1;
        }
        path.addAll(found.subList(0, at));
        Object[] rows = children(found.get(at - 1));
        for (int i = 0; i < rows.length; i++) {
            if (rows[i] == found.get(at)) return i;
        }
        return -1;
    }

    /**
     * Depth in {@code path} of the whole row its last node is in: the closest node as wide as the root, then up while
     * the parent is no taller than that row and its divider, so never a node that holds other rows too. -1 for none.
     */
    private static int rowDepth(List<Object> path) throws ReflectiveOperationException {
        int width = width(path.get(0));
        int at = path.size() - 1;
        while (at > 0 && width(path.get(at)) < width) at--;
        while (at > 0 && height(path.get(at - 1)) <= height(path.get(at)) + DIVIDER_MAX_HEIGHT) at--;
        return at > 0 ? at : -1;
    }

    private static boolean findNode(Object node, int depth, boolean byText, List<Object> path, int[] budget)
            throws ReflectiveOperationException {
        if (node == null || depth > MAX_SEARCH_DEPTH || ++budget[0] > MAX_SEARCH_NODES || isGone(node)) return false;
        path.add(node);
        boolean match;
        if (byText) {
            String text = text(node);
            match = text != null && text.trim().toLowerCase(java.util.Locale.ROOT).startsWith("zstyle");
        } else {
            Object click = field(node, "mClick");
            Object data = click == null ? null : field(click, "mData");
            match = data != null && data.toString().toLowerCase(java.util.Locale.ROOT).contains("/s/zstyle");
        }
        if (match) return true;
        Object[] kids = children(node);
        if (kids != null) {
            for (Object kid : kids) {
                if (findNode(kid, depth + 1, byText, path, budget)) return true;
            }
        }
        path.remove(path.size() - 1);
        return false;
    }

    private static boolean removeRow(Edit edit, List<Object> path, Object[] rows, int index) throws ReflectiveOperationException {
        Object row = rows[index];
        int delta = height(row);
        if (delta <= 0) return false;

        int previous = -1;
        for (int i = index - 1; i >= 0; i--) {
            if (rows[i] != null && !isGone(rows[i])) { previous = i; break; }
        }
        int next = -1;
        for (int i = index + 1; i < rows.length; i++) {
            if (rows[i] != null && !isGone(rows[i])) { next = i; break; }
        }
        boolean nextIsSpacer = next >= 0 && isSpacer(rows[next]);
        boolean previousIsRow = previous >= 0 && !isSpacer(rows[previous]);
        boolean previousIsSpacerOrNone = previous < 0 || isSpacer(rows[previous]);

        // The 1px divider closing the row above must not be left dangling at the end of the group.
        if (previousIsRow && (next < 0 || nextIsSpacer)) {
            Object divider = lastDivider(rows[previous]);
            if (divider != null) gone(edit, divider);
        }
        gone(edit, row);
        // A group left empty: its spacer goes too.
        if (previousIsSpacerOrNone && nextIsSpacer) {
            delta += height(rows[next]);
            gone(edit, rows[next]);
        }

        Set<Object> moved = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int i = index + 1; i < rows.length; i++) shift(edit, rows[i], delta, moved);

        // The rows' ancestors, and anything else as tall as the whole body (backgrounds), get shorter.
        Object top = path.get(0);
        int oldBottom = bottom(top);
        for (int level = 0; level < path.size(); level++) {
            Object node = path.get(level);
            shrink(edit, node, delta);
            if (level + 1 >= path.size()) break;
            Object follow = path.get(level + 1);
            Object[] siblings = children(node);
            if (siblings == null) continue;
            for (Object sibling : siblings) {
                if (sibling != null && sibling != follow && bottom(sibling) == oldBottom) shrink(edit, sibling, delta);
            }
        }
        return true;
    }

    private static Object lastDivider(Object row) throws ReflectiveOperationException {
        Object[] kids = children(row);
        if (kids == null || kids.length == 0) return null;
        Object last = kids[kids.length - 1];
        if (last == null || isGone(last)) return null;
        Object[] lastKids = children(last);
        boolean leaf = lastKids == null || lastKids.length == 0;
        return leaf && height(last) == 1 ? last : null;
    }

    private static boolean isSpacer(Object node) throws ReflectiveOperationException {
        Object[] kids = children(node);
        if (kids != null && kids.length > 0) return false;
        Object click = field(node, "mClick");
        if (click != null && Boolean.TRUE.equals(field(click, "mClickable"))) return false;
        return height(node) <= SPACER_MAX_HEIGHT;
    }

    private static boolean isGone(Object node) throws ReflectiveOperationException {
        return intField(node, "mVisibility") == ZOM_GONE;
    }

    /** Hides {@code node} and everything under it; its click is cleared too, so nothing can be tapped. */
    private static void gone(Edit edit, Object node) throws ReflectiveOperationException {
        if (node == null) return;
        edit.set(node, node, "mVisibility", ZOM_GONE);
        edit.set(node, node, "mRelativeVisibility", ZOM_GONE);
        for (String name : new String[] {"mClick", "mLongClick"}) {
            Object click = field(node, name);
            if (click != null) edit.set(node, click, "mClickable", false);
        }
        Object[] kids = children(node);
        if (kids != null) {
            for (Object kid : kids) gone(edit, kid);
        }
    }

    /** Moves {@code node} and its subtree up by {@code delta}. */
    private static void shift(Edit edit, Object node, int delta, Set<Object> moved) throws ReflectiveOperationException {
        if (node == null) return;
        for (String name : new String[] {"mBound", "mContentBound"}) {
            Object rect = field(node, name);
            if (rect != null && moved.add(rect)) {
                edit.set(node, rect, "top", intField(rect, "top") - delta);
                edit.set(node, rect, "bottom", intField(rect, "bottom") - delta);
            }
        }
        Object[] kids = children(node);
        if (kids != null) {
            for (Object kid : kids) shift(edit, kid, delta, moved);
        }
    }

    /** Shortens {@code node} by {@code delta}, its top staying put. */
    private static void shrink(Edit edit, Object node, int delta) throws ReflectiveOperationException {
        Object bound = field(node, "mBound");
        if (bound != null) edit.set(node, bound, "bottom", intField(bound, "bottom") - delta);
        Object content = field(node, "mContentBound");
        if (content != null) edit.set(node, content, "bottom", intField(content, "bottom") - delta);
        int height = intField(node, "mHeight");
        if (height > 0) edit.set(node, node, "mHeight", Math.max(0, height - delta));
    }

    private static int bottom(Object node) throws ReflectiveOperationException {
        Object bound = field(node, "mBound");
        return bound == null ? -1 : intField(bound, "bottom");
    }

    private static int height(Object node) throws ReflectiveOperationException {
        Object bound = field(node, "mBound");
        int height = bound == null ? 0 : intField(bound, "bottom") - intField(bound, "top");
        return height > 0 ? height : intField(node, "mHeight");
    }

    private static int width(Object node) throws ReflectiveOperationException {
        Object bound = field(node, "mBound");
        return bound == null ? 0 : intField(bound, "right") - intField(bound, "left");
    }

    private static Object[] children(Object node) throws ReflectiveOperationException {
        Object kids = field(node, "mChildren");
        if (kids == null || !kids.getClass().isArray()) return null;
        int length = Array.getLength(kids);
        Object[] copy = new Object[length];
        for (int i = 0; i < length; i++) copy[i] = Array.get(kids, i);
        return copy;
    }

    private static String text(Object node) throws ReflectiveOperationException {
        Object spans = field(node, "mParagraph");
        if (spans == null || !spans.getClass().isArray()) return null;
        StringBuilder sb = new StringBuilder();
        int length = Array.getLength(spans);
        for (int i = 0; i < length; i++) {
            Object span = Array.get(spans, i);
            Object text = span == null ? null : field(span, "text");
            if (text != null) sb.append(text);
        }
        return sb.toString();
    }

    private static int intField(Object target, String name) throws ReflectiveOperationException {
        Object value = field(target, name);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field f = findField(target, name);
        return f == null ? null : f.get(target);
    }

    private static Field findField(Object target, String name) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field f = type.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException next) {
                // look in the superclass
            }
        }
        return null;
    }

    private static synchronized boolean resolveFields(Object row) throws ReflectiveOperationException {
        if (flagHidden != null) return true;
        if (fieldsFailed) return false;
        try {
            // zkm.b: row hidden flag; qvn.c: the row's xc9 id enum; xc9.a: its int id.
            flagHidden = Class.forName("zkm").getDeclaredField("b");
            flagHidden.setAccessible(true);
            rowType = Class.forName("qvn").getDeclaredField("c");
            rowType.setAccessible(true);
            typeId = Class.forName("xc9").getDeclaredField("a");
            typeId.setAccessible(true);
            return true;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            flagHidden = null;
            fieldsFailed = true;
            NezumiLog.swallowedOnce(Patch.HIDE_ME_TAB_PROMOTIONS, TAG, "Me tab row fields unavailable", failure);
            return false;
        }
    }

    /** The field writes of one removal, so they can be undone. */
    private static final class Edit {
        /** The nodes written to, their rects and clicks included. */
        final Set<Object> touched = Collections.newSetFromMap(new IdentityHashMap<>());
        private final List<Change> changes = new ArrayList<>();

        boolean isEmpty() {
            return changes.isEmpty();
        }

        /** Writes a field of {@code target}: {@code node} itself, its rect or its click. */
        void set(Object node, Object target, String name, Object value) throws ReflectiveOperationException {
            Field f = findField(target, name);
            if (f == null) return;
            Object before = f.get(target);
            if (value.equals(before)) return;
            f.set(target, value);
            changes.add(new Change(target, f, before, value));
            touched.add(node);
        }

        /** Undoes the writes that still hold; a value Zalo has replaced since is newer and stays. */
        void restore() throws ReflectiveOperationException {
            for (int i = changes.size() - 1; i >= 0; i--) {
                Change change = changes.get(i);
                if (change.after.equals(change.field.get(change.target))) change.field.set(change.target, change.before);
            }
            changes.clear();
            touched.clear();
        }
    }

    private static final class Change {
        final Object target;
        final Field field;
        final Object before;
        final Object after;

        Change(Object target, Field field, Object before, Object after) {
            this.target = target;
            this.field = field;
            this.before = before;
            this.after = after;
        }
    }
}
