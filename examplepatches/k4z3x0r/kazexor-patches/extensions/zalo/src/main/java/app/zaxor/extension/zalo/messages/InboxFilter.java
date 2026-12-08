package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Horizontal quick-filter chip bar at the top of Zalo's Messages tab
 * (All, Unread, Direct, Groups, Strangers, OA) paired with live list filtering.
 */
public final class InboxFilter {
    private InboxFilter() { }

    private static final String TAG = "InboxFilter";
    private static final String BAR_TAG = "zaxor-inbox-filter-bar";
    private static final String MY_CLOUD_UID = "204278670";
    private static final String ZALO_SYSTEM_UID = "68386082";

    public enum Mode {
        ALL,
        UNREAD,
        DIRECT,
        GROUPS,
        STRANGERS,
        OA;

        public String label(boolean vietnamese) {
            switch (this) {
                case ALL: return vietnamese ? "Tất cả" : "All";
                case UNREAD: return vietnamese ? "Chưa đọc" : "Unread";
                case DIRECT: return vietnamese ? "Cá nhân" : "Direct";
                case GROUPS: return vietnamese ? "Nhóm" : "Groups";
                case STRANGERS: return vietnamese ? "Người lạ" : "Strangers";
                case OA: return "OA";
                default: return name();
            }
        }
    }

    private static final Object LOCK = new Object();
    /**
     * Store WeakReference values so BarHandle's strong reference to container never pins the
     * WeakHashMap key in memory across Activity / MessagesView recreations.
     */
    private static final WeakHashMap<View, java.lang.ref.WeakReference<BarHandle>> BARS = new WeakHashMap<>();
    private static volatile Mode activeMode = Mode.ALL;
    private static volatile boolean defaultApplied;

    private static volatile Class<?> g74Class;
    private static volatile Field g74ConvField;
    private static volatile Method g74UnreadMethod;
    private static volatile Field g74UnreadField;
    private static volatile Field convUidField;
    private static volatile Method convStrangerMethod;

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INBOX_FILTER_CHIPS, true);
    }

    public static Mode activeMode() {
        return activeMode;
    }

    /** Parses a persisted mode name into a valid {@link Mode}, defaulting to {@link Mode#ALL}. */
    public static Mode parseMode(String name) {
        if (name == null || name.trim().isEmpty()) return Mode.ALL;
        String clean = name.trim().toUpperCase(java.util.Locale.ROOT);
        for (Mode m : Mode.values()) {
            if (m.name().equals(clean)) return m;
        }
        return Mode.ALL;
    }

    public static Mode defaultMode(Context context) {
        if (context == null) return Mode.ALL;
        return parseMode(ZaxorPrefs.of(context).getString(ZaxorPrefs.DEFAULT_INBOX_FILTER, "ALL"));
    }

    public static void setDefaultMode(Context context, Mode mode) {
        if (context == null) return;
        Mode next = mode == null ? Mode.ALL : mode;
        ZaxorPrefs.of(context).edit().putString(ZaxorPrefs.DEFAULT_INBOX_FILTER, next.name()).apply();
        defaultApplied = true;
        setActiveMode(next);
    }

    public static void resetSessionDefault() {
        boolean changed = activeMode != Mode.ALL;
        activeMode = Mode.ALL;
        defaultApplied = false;
        if (changed) {
            updateAllBars(true);
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        }
    }

    public static void setActiveMode(Mode mode) {
        Mode next = mode == null ? Mode.ALL : mode;
        defaultApplied = true;
        if (activeMode == next) return;
        activeMode = next;
        updateAllBars(true);
        MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_CHIPS, enabled).apply();
        if (!enabled && activeMode != Mode.ALL) {
            activeMode = Mode.ALL;
            MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
        } else if (enabled && !defaultApplied) {
            defaultApplied = true;
            Mode def = defaultMode(context);
            if (def != Mode.ALL && activeMode != def) {
                activeMode = def;
                MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
            }
        }
        updateAllBars(false);
    }

    /** Pure filter predicate for unit tests and runtime list filtering. */
    public static boolean matches(Mode mode, boolean unread, boolean group, boolean stranger, boolean official) {
        if (mode == null || mode == Mode.ALL) return true;
        switch (mode) {
            case UNREAD: return unread;
            case GROUPS: return group;
            case OA: return official;
            case STRANGERS: return !group && !official && stranger;
            case DIRECT: return !group && !official && !stranger;
            default: return true;
        }
    }

    /** Hooked at MessagesListFingerprint (gng.u) to filter conversations by the selected chip. */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static List filterList(List items) {
        if (items == null || items.isEmpty()) return items;
        Context context = ZaloEnv.appContext(Patch.INBOX_FILTER_CHIPS);
        if (context == null || !isEnabled(context)) return items;
        if (!defaultApplied) {
            defaultApplied = true;
            Mode def = defaultMode(context);
            if (def != Mode.ALL && activeMode == Mode.ALL) {
                activeMode = def;
                updateAllBars(false);
            }
        }
        Mode mode = activeMode;
        if (mode == Mode.ALL) return items;
        ArrayList filtered = new ArrayList(items.size());
        for (Object item : items) {
            try {
                if (item == null || !isConversationRow(item)) continue;
                Object conv = conversationOf(item);
                if (conv == null) continue;
                String uid = conversationUid(conv);
                boolean group = uid != null && uid.startsWith("group_");
                boolean official = !group && (ZALO_SYSTEM_UID.equals(uid)
                    || OfficialAccounts.isOfficialAccount(context, uid, conv));
                boolean unread = isUnread(item);
                boolean stranger = !group && !official && !MY_CLOUD_UID.equals(uid) && isStranger(conv);
                if (matches(mode, unread, group, stranger, official)) {
                    filtered.add(item);
                }
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "filterList item check failed", failure);
                filtered.add(item);
            }
        }
        return filtered;
    }

    /** Hooked at the end of MessagesView.o5(...) to attach the horizontal filter chip bar. */
    public static void attachFilterBar(View root) {
        if (root == null) return;
        try {
            Context context = root.getContext();
            if (context == null) return;
            if (root.findViewWithTag(BAR_TAG) != null) return;

            int rvId = context.getResources().getIdentifier(
                "recycler_view_msgList", "id", context.getPackageName());
            View listView = rvId == 0 ? null : root.findViewById(rvId);
            if (listView == null || !(listView.getParent() instanceof ViewGroup)) {
                ZaxorLog.w(Patch.INBOX_FILTER_CHIPS, TAG, "recycler_view_msgList unavailable");
                return;
            }
            ViewGroup parent = (ViewGroup) listView.getParent();
            boolean dark = ZaloUi.isDarkMode(context, root);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
            int barHeightPx = ZaloUi.px(context, 44);

            BarHandle handle = buildBar(context, dark, vietnamese, listView, barHeightPx);
            if (parent instanceof LinearLayout && ((LinearLayout) parent).getOrientation() == LinearLayout.VERTICAL) {
                int idx = parent.indexOfChild(listView);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx);
                parent.addView(handle.container, Math.max(0, idx), lp);
                handle.overlayMode = false;
            } else {
                handle.overlayMode = true;
                handle.baseTopPadding = listView.getPaddingTop();
                ViewGroup.LayoutParams lp;
                if (parent instanceof FrameLayout) {
                    FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx);
                    flp.gravity = Gravity.TOP;
                    lp = flp;
                } else if (parent instanceof RelativeLayout) {
                    RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx);
                    rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                    lp = rlp;
                } else {
                    lp = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx);
                }
                parent.addView(handle.container, lp);
                if (listView instanceof ViewGroup) {
                    ((ViewGroup) listView).setClipToPadding(false);
                }
            }
            synchronized (LOCK) {
                BARS.put(handle.container, new java.lang.ref.WeakReference<>(handle));
            }
            handle.container.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {
                    synchronized (LOCK) {
                        BARS.put(v, new java.lang.ref.WeakReference<>(handle));
                    }
                }
                @Override public void onViewDetachedFromWindow(View v) {
                    synchronized (LOCK) {
                        BARS.remove(v);
                    }
                }
            });
            boolean enabled = isEnabled(context);
            if (enabled && !defaultApplied) {
                defaultApplied = true;
                Mode def = defaultMode(context);
                if (def != Mode.ALL && activeMode == Mode.ALL) {
                    activeMode = def;
                    MessagesTab.refreshList(Patch.INBOX_FILTER_CHIPS);
                }
            }
            applyBarState(handle, enabled);
            ZaxorLog.i(Patch.INBOX_FILTER_CHIPS, TAG, "filter bar attached overlay=" + handle.overlayMode);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "attachFilterBar failed", failure);
        }
    }

    private static BarHandle buildBar(Context context, boolean dark, boolean vietnamese, View listView, int heightPx) {
        LinearLayout container = new LinearLayout(context);
        container.setTag(BAR_TAG);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setClickable(true);
        container.setFocusable(false);
        container.setBackgroundColor(ZaloUi.surface(context, dark));

        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padH = ZaloUi.px(context, 12);
        row.setPadding(padH, ZaloUi.px(context, 6), padH, ZaloUi.px(context, 6));

        Mode[] modes = Mode.values();
        TextView[] chips = new TextView[modes.length];
        for (int i = 0; i < modes.length; i++) {
            Mode mode = modes[i];
            TextView chip = ZaloUi.text(context, mode.label(vietnamese), dark);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(ZaloUi.px(context, 13), ZaloUi.px(context, 5),
                ZaloUi.px(context, 13), ZaloUi.px(context, 5));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> setActiveMode(mode));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(ZaloUi.px(context, 7));
            row.addView(chip, lp);
            chips[i] = chip;
        }
        scroll.addView(row, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

        container.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        View divider = new View(context);
        divider.setBackgroundColor(ZaloUi.divider(context, dark));
        container.addView(divider, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, ZaloUi.px(context, 0.5f))));

        return new BarHandle(container, listView, chips, dark, heightPx);
    }

    private static void updateAllBars(boolean scrollToTop) {
        List<BarHandle> snapshot = new ArrayList<>();
        synchronized (LOCK) {
            for (java.lang.ref.WeakReference<BarHandle> ref : BARS.values()) {
                BarHandle h = ref != null ? ref.get() : null;
                if (h != null) snapshot.add(h);
            }
        }
        if (snapshot.isEmpty()) return;
        Handler main = new Handler(Looper.getMainLooper());
        main.post(() -> {
            for (BarHandle handle : snapshot) {
                Context context = handle.container.getContext();
                applyBarState(handle, isEnabled(context));
                if (scrollToTop && handle.listView != null) {
                    try {
                        handle.listView.getClass().getMethod("scrollToPosition", int.class)
                            .invoke(handle.listView, 0);
                    } catch (ReflectiveOperationException | RuntimeException ignored) { }
                }
            }
        });
    }

    private static void applyBarState(BarHandle handle, boolean visible) {
        try {
            handle.container.setVisibility(visible ? View.VISIBLE : View.GONE);
            if (handle.overlayMode && handle.listView != null) {
                int targetTop = visible ? handle.baseTopPadding + handle.heightPx : handle.baseTopPadding;
                if (handle.listView.getPaddingTop() != targetTop) {
                    handle.listView.setPadding(
                        handle.listView.getPaddingLeft(),
                        targetTop,
                        handle.listView.getPaddingRight(),
                        handle.listView.getPaddingBottom());
                }
            }
            Context context = handle.container.getContext();
            boolean dark = ZaloUi.isDarkMode(context, handle.container);
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.INBOX_FILTER_CHIPS, context);
            handle.container.setBackgroundColor(ZaloUi.surface(context, dark));
            Mode[] modes = Mode.values();
            Mode selected = activeMode;
            int accent = ZaloUi.accentColor(dark);
            int onAccent = ZaloUi.onAccentColor(dark);
            int inactiveBg = dark ? 0xFF23262C : 0xFFF0F2F5;
            int inactiveBorder = dark ? 0xFF353A44 : 0xFFE1E5EB;
            int inactiveText = dark ? 0xFFD4D8E0 : 0xFF3D4552;
            int radius = ZaloUi.px(context, 16);
            int stroke = Math.max(1, ZaloUi.px(context, 0.75f));
            for (int i = 0; i < modes.length && i < handle.chips.length; i++) {
                TextView chip = handle.chips[i];
                chip.setText(modes[i].label(vietnamese));
                boolean active = modes[i] == selected;
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(radius);
                if (active) {
                    bg.setColor(accent);
                    chip.setTextColor(onAccent);
                    chip.setTypeface(Typeface.DEFAULT_BOLD);
                } else {
                    bg.setColor(inactiveBg);
                    bg.setStroke(stroke, inactiveBorder);
                    chip.setTextColor(inactiveText);
                    chip.setTypeface(Typeface.DEFAULT);
                }
                chip.setBackground(bg);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INBOX_FILTER_CHIPS, TAG, "applyBarState failed", failure);
        }
    }

    private static boolean isConversationRow(Object item) throws ClassNotFoundException {
        Class<?> cls = g74Class;
        if (cls == null) {
            cls = Class.forName("g74", false, item.getClass().getClassLoader());
            g74Class = cls;
        }
        return cls.isInstance(item);
    }

    private static Object conversationOf(Object item) throws ReflectiveOperationException {
        Field field = g74ConvField;
        if (field == null) {
            field = item.getClass().getField("f");
            g74ConvField = field;
        }
        return field.get(item);
    }

    private static String conversationUid(Object conv) throws ReflectiveOperationException {
        Field field = convUidField;
        if (field == null) {
            field = conv.getClass().getField("b");
            convUidField = field;
        }
        Object value = field.get(conv);
        return value instanceof String ? (String) value : null;
    }

    private static boolean isUnread(Object item) {
        try {
            Method m = g74UnreadMethod;
            if (m == null) {
                m = item.getClass().getMethod("h");
                g74UnreadMethod = m;
            }
            if (Boolean.TRUE.equals(m.invoke(item))) return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        try {
            Field f = g74UnreadField;
            if (f == null) {
                f = item.getClass().getField("h");
                g74UnreadField = f;
            }
            return f.getBoolean(item);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static boolean isStranger(Object conv) {
        try {
            Method m = convStrangerMethod;
            if (m == null) {
                m = conv.getClass().getMethod("u0");
                convStrangerMethod = m;
            }
            return Boolean.TRUE.equals(m.invoke(conv));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static final class BarHandle {
        final LinearLayout container;
        final View listView;
        final TextView[] chips;
        final int heightPx;
        boolean dark;
        boolean overlayMode;
        int baseTopPadding;

        BarHandle(LinearLayout container, View listView, TextView[] chips, boolean dark, int heightPx) {
            this.container = container;
            this.listView = listView;
            this.chips = chips;
            this.dark = dark;
            this.heightPx = heightPx;
        }
    }
}
