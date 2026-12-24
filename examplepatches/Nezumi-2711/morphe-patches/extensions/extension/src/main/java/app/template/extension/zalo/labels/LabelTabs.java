package app.template.extension.zalo.labels;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.messages.MessagesTab;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.navigation.LabelGlassBar;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * The label tab bar of the Messages tab: the hooks into Zalo's Messages screen and the per-account data
 * behind them.
 *
 * <p>Zalo 26.12.01 already splits the Messages list into "Ưu tiên" (label tab 0) and "Khác" (tab 1)
 * behind its Conversation label feature. While the tab bar is enabled the patch forces that feature on
 * and uses label index 2, for which Zalo's own split returns the whole list, for every tab but Focused
 * and Other: All, Unread, Personal, Groups and one tab per Zalo label. That whole list is Focused followed by Other,
 * so it is put back in one order first. The filtering for those tabs happens here, on the list
 * MessagesView.V6 hands to the adapter (after Zalo applied its own funnel filter, so both apply).
 * The selected tab is kept in our preferences; Zalo keeps the label index (CURRENT_LABEL_INDEX) itself.
 * With the tab bar switched off none of this runs and Zalo's own bar shows.
 */
public final class LabelTabs {
    private LabelTabs() { }

    static final String TAG = "LabelTabs";
    static final Patch PATCH = Patch.CONVERSATION_LABELS;
    /** Zalo's label index for every tab that is not Focused (0) or Other (1). */
    static final int EXTRA_INDEX = 2;

    private static WeakReference<Activity> lastActivity = new WeakReference<>(null);

    // ==================== data ====================

    /** The tab bar switch in Nezumi Settings; default on. */
    public static boolean isEnabled(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.CONVERSATION_LABELS_TABS, true);
    }

    private static String account() {
        String account = ZaloEnv.currentAccount(PATCH);
        return account == null ? "" : account;
    }

    private static final Object CACHE_LOCK = new Object();
    private static String cachedKey;
    private static String cachedRaw;
    private static LabelTabStore cachedStore;

    /** The saved arrangement, parsed once per change. Shared: read it, never modify it; use {@link #edit}. */
    public static LabelTabStore load(Context context) {
        String key = NezumiPrefs.CONVERSATION_LABELS_LAYOUT + account();
        String raw = NezumiPrefs.of(context).getString(key, null);
        synchronized (CACHE_LOCK) {
            if (cachedStore != null && key.equals(cachedKey) && Objects.equals(raw, cachedRaw)) return cachedStore;
        }
        LabelTabStore store = LabelTabStore.parse(raw);
        synchronized (CACHE_LOCK) {
            cachedKey = key;
            cachedRaw = raw;
            cachedStore = store;
        }
        return store;
    }

    /** A private copy of the saved arrangement, to change and {@link #save}. */
    public static LabelTabStore edit(Context context) {
        return LabelTabStore.parse(NezumiPrefs.of(context).getString(NezumiPrefs.CONVERSATION_LABELS_LAYOUT + account(), null));
    }

    public static void save(Context context, LabelTabStore store) {
        synchronized (CACHE_LOCK) {
            cachedStore = null;
        }
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.CONVERSATION_LABELS_LAYOUT + account(), store.serialize()).apply();
    }

    /** The tab the user picked last; "all" until they pick one, or when that tab is gone or hidden. */
    public static String selected(Context context, List<String> visible) {
        String stored = NezumiPrefs.of(context).getString(NezumiPrefs.CONVERSATION_LABELS_SELECTED + account(), null);
        return stored != null && visible.contains(stored) ? stored : LabelTabStore.ALL;
    }

    static void setSelected(Context context, String tab) {
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.CONVERSATION_LABELS_SELECTED + account(), tab).apply();
    }

    public static int labelIndexOf(String tab) {
        if (LabelTabStore.FOCUSED.equals(tab)) return 0;
        if (LabelTabStore.OTHER.equals(tab)) return 1;
        return EXTRA_INDEX;
    }

    /** Drops Zalo's cached Conversation label state (i74.d()) so the tab bar switch takes effect. */
    public static void resetChatLabels() {
        try {
            Class.forName("i74").getMethod("d").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "label state reset unavailable (i74.d)", failure);
        }
    }

    /** A tap on a tab: remember it and let Zalo switch to its label index, which rebuilds the list. */
    public static void selectTab(Context context, Object messagesView, String tab) {
        setSelected(context, tab);
        selectLabelIndex(messagesView, labelIndexOf(tab));
    }

    /** After a change in Settings or a screen of Zalo's: redraw the bars and rebuild the list. */
    public static void refresh() {
        LabelGlassBar.refreshAll();
        MessagesTab.refreshList(PATCH);
    }

    /** An Activity to open Zalo's screens from: the one holding the Messages tab. */
    public static Activity activity() {
        return lastActivity.get();
    }

    public static void rememberActivity(Context context) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity != null) lastActivity = new WeakReference<>(activity);
    }

    // ==================== hooks ====================

    /** Start of i74.b() (is Conversation label on): true forces it on while the tab bar is enabled. */
    public static boolean forceChatLabels() {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            return context != null && isEnabled(context);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "forceChatLabels failed", failure);
            return false;
        }
    }

    /**
     * MainTabView.T6 (does Back go to the first label tab instead of leaving Zalo?): Zalo's first tab is
     * index 0, ours is "All" on {@link #EXTRA_INDEX}, so report that one as 0 or Back would never leave Zalo.
     */
    public static int backIndex(int index) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (index != EXTRA_INDEX || context == null || !isEnabled(context)) return index;
            List<String> visible = load(context).visibleTabs(LabelTags.ids(LabelTags.all()));
            return LabelTabStore.ALL.equals(selected(context, visible)) ? 0 : index;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "backIndex failed", failure);
            return 0;
        }
    }

    /** MessagesView.X7 (updateTabUI), before it scrolls the list to the top: puts the glass bar in place of Zalo's label tabs. */
    public static void onTabUi(Object messagesView) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || messagesView == null) return;
            if (!isEnabled(context)) {
                // Left on an extra index from when the tab bar was on: back to Zalo's own first tab.
                if (labelIndex(messagesView) >= EXTRA_INDEX) selectLabelIndex(messagesView, 0);
                return;
            }
            LabelGlassBar.sync(messagesView);
            LabelMigration.onMessagesShown();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "onTabUi failed", failure);
        }
    }

    private static final long COUNT_DELAY_MS = 300;
    private static Handler countHandler;
    private static WeakReference<Object> countView = new WeakReference<>(null);
    private static WeakReference<List> countItems = new WeakReference<>(null);
    private static String countTab = LabelTabStore.ALL;
    private static final Runnable COUNT_JOB = LabelTabs::runCount;
    private static String lastTagSignature;

    /** MessagesView.V6, the list Zalo is about to show: keeps the selected tab's conversations. */
    public static List filter(Object messagesView, List items) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || items == null || !isEnabled(context)) return items;
            List<LabelTag> tags = LabelTags.all();
            List<String> visible = load(context).visibleTabs(LabelTags.ids(tags));
            notePossibleTagChange(tags);
            int index = labelIndex(messagesView);
            String tab = index == 1 ? LabelTabStore.OTHER : selected(context, visible);
            if (index >= EXTRA_INDEX && labelIndexOf(tab) != EXTRA_INDEX) tab = LabelTabStore.ALL;
            if (index >= EXTRA_INDEX) items = inZaloOrder(items);
            List result = items;
            boolean degraded = false;
            if (index >= EXTRA_INDEX && !LabelTabStore.ALL.equals(tab)) {
                Set<String> members = LabelTabStore.isTag(tab) ? LabelTags.members(LabelTabStore.tagId(tab)) : null;
                degraded = LabelTabStore.isTag(tab) && members == null;
                if (!degraded) result = keep(context, tab, members, items);
            }
            markLastRow(result);
            LabelGlassBar.onEmpty(messagesView, tab, result.isEmpty() && index >= EXTRA_INDEX && !LabelTabStore.ALL.equals(tab));
            scheduleCount(messagesView, tab, index >= EXTRA_INDEX && LabelTabStore.ALL.equals(tab) ? items : null);
            return result;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "filter failed, showing the whole list", failure);
            return items;
        }
    }

    /** A label was added, removed, renamed or recoloured since the bars last drew: redraw them. */
    private static void notePossibleTagChange(List<LabelTag> tags) {
        String signature = LabelTags.signature(tags);
        if (signature.equals(lastTagSignature)) return;
        boolean first = lastTagSignature == null;
        lastTagSignature = signature;
        if (!first) LabelGlassBar.refreshAll();
    }

    /** Unread counts are slow and V6 runs on every sync: note the latest list and count once it settles. */
    private static void scheduleCount(Object messagesView, String tab, List items) {
        countView = new WeakReference<>(messagesView);
        countItems = new WeakReference<>(items);
        countTab = tab;
        if (countHandler == null) countHandler = new Handler(Looper.getMainLooper());
        countHandler.removeCallbacks(COUNT_JOB);
        countHandler.postDelayed(COUNT_JOB, COUNT_DELAY_MS);
    }

    private static void runCount() {
        try {
            Object messagesView = countView.get();
            Context context = ZaloEnv.appContext(PATCH);
            if (messagesView == null || context == null || !isEnabled(context)) return;
            List all = countItems.get();
            if (all == null) all = fullList();
            List<LabelTag> tags = LabelTags.all();
            notePossibleTagChange(tags);
            List<String> visible = load(context).visibleTabs(LabelTags.ids(tags));
            LabelGlassBar.onListBuilt(messagesView, countTab, counts(context, visible, all));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "unread counts failed", failure);
        }
    }

    /**
     * Returns of ManageConversationLabelSetting.V6: hides Zalo's "separate Focused and Other" switch
     * while the tab bar keeps that split on; Zalo's tag and filter options stay.
     */
    public static void onLabelSettingView(View root) {
        try {
            if (root == null || !isEnabled(root.getContext())) return;
            int id = root.getResources().getIdentifier("item_separate_focused_and_other", "id",
                root.getContext().getPackageName());
            View row = id == 0 ? null : root.findViewById(id);
            if (row != null) row.setVisibility(View.GONE);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "label setting row not hidden", failure);
        }
    }

    // ==================== filtering ====================

    private static final ListOrder.Rows<Object> ROWS = new ListOrder.Rows<Object>() {
        @Override public String uid(Object row) { return LabelTabs.uid(row); }
        @Override public boolean isConversation(Object row) { return LabelTabs.isConversation(row); }
        @Override public boolean isPinned(Object row) { return Boolean.TRUE.equals(rowValue(row, "r")); }
        @Override public long time(Object row) {
            Object time = rowValue(row, "f");
            return time instanceof Long ? (Long) time : 0;
        }
    };

    /** The list in the order Zalo had before it split off Other; unchanged when that is unavailable. */
    @SuppressWarnings("unchecked")
    private static List inZaloOrder(List items) {
        try {
            return ListOrder.restore((List<Object>) items, zaloPositions(), ROWS);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "Zalo's order unavailable (gng.b0)", failure);
            return items;
        }
    }

    private static List keep(Context context, String tab, Set<String> members, List items) {
        ArrayList result = new ArrayList(items.size());
        for (Object item : items) {
            if (!isConversation(item)) continue;
            String uid = uid(item);
            if (uid != null && matches(context, tab, members, uid)) result.add(item);
        }
        return result;
    }

    private static boolean matches(Context context, String tab, Set<String> members, String uid) {
        switch (tab) {
            case LabelTabStore.UNREAD: return isUnread(unreadStore(), uid);
            case LabelTabStore.GROUPS: return isGroup(uid);
            case LabelTabStore.PERSONAL: return !isGroup(uid) && !OfficialAccounts.isOfficialAccount(context, uid);
            default: return members != null && members.contains(uid);
        }
    }

    private static boolean isGroup(String uid) {
        return uid.startsWith("group_");
    }

    /** Unread conversations that are not muted, per tab; "all" and "unread" get none (Zalo shows that count already). */
    private static Map<String, Integer> counts(Context context, List<String> tabs, List all) {
        Map<String, Integer> counts = new HashMap<>();
        if (all == null) return counts;
        Set<String> focused = tabs.contains(LabelTabStore.FOCUSED) ? labelUids(0) : null;
        Set<String> other = tabs.contains(LabelTabStore.OTHER) ? labelUids(1) : null;
        Map<String, Set<String>> tagMembers = new HashMap<>();
        for (String tab : tabs) {
            if (!LabelTabStore.isTag(tab)) continue;
            Set<String> members = LabelTags.members(LabelTabStore.tagId(tab));
            tagMembers.put(tab, members == null ? new HashSet<>() : members);
        }
        Object unreadStore = unreadStore();
        Object muteSettings = muteSettings();
        for (Object item : new ArrayList<Object>(all)) {
            if (!isConversation(item)) continue;
            String uid = uid(item);
            if (uid == null || !isUnread(unreadStore, uid) || isMuted(muteSettings, uid)) continue;
            for (String tab : tabs) {
                boolean hit;
                if (LabelTabStore.ALL.equals(tab) || LabelTabStore.UNREAD.equals(tab)) continue;
                if (LabelTabStore.FOCUSED.equals(tab)) hit = focused != null && focused.contains(uid);
                else if (LabelTabStore.OTHER.equals(tab)) hit = other != null && other.contains(uid);
                else hit = matches(context, tab, tagMembers.get(tab), uid);
                if (hit) counts.put(tab, counts.containsKey(tab) ? counts.get(tab) + 1 : 1);
            }
        }
        return counts;
    }

    // ==================== Zalo bridge ====================

    private static volatile Class<?> conversationClass;
    private static volatile Method uidMethod;
    private static volatile Method unreadMethod;
    private static volatile Method muteMethod;

    /** Conversation rows are g74 (Zalo's xeq subclass for a thread); boxes, headers and ads are not. */
    static boolean isConversation(Object item) {
        if (item == null) return false;
        try {
            Class<?> type = conversationClass;
            if (type == null) {
                type = Class.forName("g74");
                conversationClass = type;
            }
            return type.isInstance(item);
        } catch (ReflectiveOperationException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "conversation class unavailable (g74)", failure);
            return false;
        }
    }

    private static volatile Field positionsField;

    /** gng.b0: thread id (or box id) to its place in the list, saved on every rebuild before the split. */
    @SuppressWarnings("unchecked")
    private static Map<String, Integer> zaloPositions() throws ReflectiveOperationException {
        Field field = positionsField;
        if (field == null) {
            field = Class.forName("gng").getField("b0");
            positionsField = field;
        }
        Map<String, Integer> positions = (Map<String, Integer>) field.get(null);
        // A synchronizedMap the rebuild thread writes to: copy it under its own lock.
        synchronized (positions) {
            return new HashMap<>(positions);
        }
    }

    private static volatile Field lastRowField;

    /**
     * xeq.d: the row is the last conversation and draws no divider. Zalo sets it per half, which leaves a gap
     * in the middle of the joined list; the rows are shared between the tabs, so every tab sets its own.
     */
    private static void markLastRow(List items) {
        try {
            Field field = lastRowField;
            if (field == null) {
                field = Class.forName("xeq").getField("d");
                lastRowField = field;
            }
            Object last = null;
            for (Object item : items) {
                if (!isConversation(item)) continue;
                field.setBoolean(item, false);
                last = item;
            }
            if (last != null) field.setBoolean(last, true);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "row dividers unavailable (xeq.d)", failure);
        }
    }

    /** A value of a Messages row, only asked for the few rows Zalo has no place for: xeq.r() pinned, xeq.f() time. */
    private static Object rowValue(Object row, String method) {
        try {
            return Class.forName("xeq").getMethod(method).invoke(row);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "row value unavailable (xeq." + method + ")", failure);
            return null;
        }
    }

    /** xeq.e(): the thread id of a Messages row. */
    static String uid(Object item) {
        if (item == null) return null;
        try {
            Method method = uidMethod;
            if (method == null || !method.getDeclaringClass().isInstance(item)) {
                method = Class.forName("xeq").getMethod("e");
                uidMethod = method;
            }
            Object uid = method.invoke(item);
            return uid instanceof String ? (String) uid : null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "row uid unavailable (xeq.e)", failure);
            return null;
        }
    }

    private static volatile Method unreadStoreMethod;
    private static volatile Method labelsMethod;
    private static volatile Method labelRowsMethod;
    private static volatile Method listRepositoryMethod;
    private static volatile Method listMethod;
    private static volatile Method muteSettingsMethod;
    private static volatile Method labelIndexMethod;

    /** yvr.j(): the store behind the unread state; null when unavailable. */
    private static Object unreadStore() {
        try {
            Method method = unreadStoreMethod;
            if (method == null) {
                method = Class.forName("yvr").getMethod("j");
                unreadStoreMethod = method;
            }
            return method.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "unread store unavailable (yvr.j)", failure);
            return null;
        }
    }

    /** oj7.b(): the conversation settings; null when unavailable. */
    private static Object muteSettings() {
        try {
            Method method = muteSettingsMethod;
            if (method == null) {
                method = Class.forName("oj7").getMethod("b");
                muteSettingsMethod = method;
            }
            return method.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "mute settings unavailable (oj7.b)", failure);
            return null;
        }
    }

    /** store.B(uid): the conversation shows as unread (count, or marked unread by hand). */
    private static boolean isUnread(Object store, String uid) {
        if (store == null) return false;
        try {
            Method method = unreadMethod;
            if (method == null || !method.getDeclaringClass().isInstance(store)) {
                method = Class.forName("yvr").getMethod("B", String.class);
                unreadMethod = method;
            }
            return Boolean.TRUE.equals(method.invoke(store, uid));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "unread state unavailable (yvr.B)", failure);
            return false;
        }
    }

    /** settings.c(uid): the conversation has a mute setting. */
    private static boolean isMuted(Object settings, String uid) {
        if (settings == null) return false;
        try {
            Method method = muteMethod;
            if (method == null || !method.getDeclaringClass().isInstance(settings)) {
                method = settings.getClass().getMethod("c", String.class);
                muteMethod = method;
            }
            return Boolean.TRUE.equals(method.invoke(settings, uid));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "mute state unavailable (oj7.b().c)", failure);
            return false;
        }
    }

    /** Thread ids Zalo files under label tab {@code index}: fd6.a().v(index). */
    private static Set<String> labelUids(int index) {
        Set<String> uids = new HashSet<>();
        try {
            Method entry = labelsMethod;
            if (entry == null) {
                entry = Class.forName("fd6").getMethod("a");
                labelsMethod = entry;
            }
            Object labels = entry.invoke(null);
            Method rowsMethod = labelRowsMethod;
            if (rowsMethod == null || !rowsMethod.getDeclaringClass().isInstance(labels)) {
                rowsMethod = labels.getClass().getMethod("v", int.class);
                labelRowsMethod = rowsMethod;
            }
            List rows = (List) rowsMethod.invoke(labels, index);
            for (Object row : rows) {
                String uid = uid(row);
                if (uid != null) uids.add(uid);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "label threads unavailable (hd6.v)", failure);
        }
        return uids;
    }

    /** gng.s().u(no filters): the whole Messages list (Nezumi's hide options applied). */
    private static List fullList() {
        try {
            Method entry = listRepositoryMethod;
            if (entry == null) {
                entry = Class.forName("gng").getMethod("s");
                listRepositoryMethod = entry;
            }
            Object repository = entry.invoke(null);
            Method method = listMethod;
            if (method == null || !method.getDeclaringClass().isInstance(repository)) {
                method = repository.getClass().getMethod("u", ArrayList.class);
                listMethod = method;
            }
            return (List) method.invoke(repository, new ArrayList());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "full list unavailable (gng.u)", failure);
            return null;
        }
    }

    /** MessagesView.o7(): Zalo's current label index. */
    public static int labelIndex(Object messagesView) {
        try {
            Method method = labelIndexMethod;
            if (method == null || !method.getDeclaringClass().isInstance(messagesView)) {
                method = messagesView.getClass().getMethod("o7");
                labelIndexMethod = method;
            }
            return (Integer) method.invoke(messagesView);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "label index unavailable (o7)", failure);
            return 0;
        }
    }

    /** MessagesView.K7(index): Zalo's own tab click, which records the index and rebuilds the list. */
    public static void selectLabelIndex(Object messagesView, int index) {
        try {
            messagesView.getClass().getMethod("K7", int.class).invoke(messagesView, index);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "tab switch unavailable (K7)", failure);
        }
    }

    /** Re-reads the label tab height (MessagesView.G3, cached once) and re-pads the list (J7). */
    public static void remeasureLabelBar(Object messagesView) {
        try {
            Field height = messagesView.getClass().getField("G3");
            height.setInt(messagesView, 0);
            messagesView.getClass().getMethod("J7").invoke(messagesView);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "label bar height not refreshed (G3/J7)", failure);
        }
    }
}
