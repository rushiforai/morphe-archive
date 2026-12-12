package app.template.extension.zalo.folders;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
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
import app.template.extension.zalo.navigation.FolderGlassBar;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Conversation folders: the hooks into Zalo's Messages tab and the per-account data behind them.
 *
 * <p>Zalo 26.11.01 already splits the Messages list into "Ưu tiên" (label tab 0) and "Khác" (tab 1)
 * behind its Conversation label feature. This patch forces that feature on and uses label index 2,
 * for which Zalo's own split returns the whole list, for every other tab (All, Unread, Personal,
 * Groups and the user's folders); the filtering for those happens here, on the list
 * MessagesView.V6 hands to the adapter. The selected tab is kept in our preferences; Zalo keeps the
 * label index (CURRENT_LABEL_INDEX) itself.
 */
public final class Folders {
    private Folders() { }

    static final String TAG = "Folders";
    static final Patch PATCH = Patch.CONVERSATION_FOLDERS;
    /** Context-menu option id; Zalo's own ids stop at 20. */
    static final int MENU_ID = 1001;
    /** Zalo's label index for every tab that is not Focused (0) or Other (1). */
    static final int EXTRA_INDEX = 2;
    private static final int PIN_ID = 9;
    private static final int UNPIN_ID = 10;
    private static final int DELETE_ID = 8;

    private static WeakReference<Activity> lastActivity = new WeakReference<>(null);
    private static WeakReference<Object> menuTarget = new WeakReference<>(null);

    // ==================== data ====================

    public static boolean isEnabled(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.CONVERSATION_FOLDERS, true);
    }

    private static String account() {
        String account = ZaloEnv.currentAccount(PATCH);
        return account == null ? "" : account;
    }

    private static final Object CACHE_LOCK = new Object();
    private static String cachedKey;
    private static String cachedRaw;
    private static FolderStore cachedStore;

    /** The saved folders, parsed once per change. Shared: read it, never modify it; use {@link #edit}. */
    public static FolderStore load(Context context) {
        String key = NezumiPrefs.CONVERSATION_FOLDERS_DATA + account();
        String raw = NezumiPrefs.of(context).getString(key, null);
        synchronized (CACHE_LOCK) {
            if (cachedStore != null && key.equals(cachedKey) && Objects.equals(raw, cachedRaw)) return cachedStore;
        }
        FolderStore store = FolderStore.parse(raw);
        synchronized (CACHE_LOCK) {
            cachedKey = key;
            cachedRaw = raw;
            cachedStore = store;
        }
        return store;
    }

    /** A private copy of the saved folders, to change and {@link #save}. */
    public static FolderStore edit(Context context) {
        return FolderStore.parse(NezumiPrefs.of(context).getString(NezumiPrefs.CONVERSATION_FOLDERS_DATA + account(), null));
    }

    public static void save(Context context, FolderStore store) {
        synchronized (CACHE_LOCK) {
            cachedStore = null;
        }
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.CONVERSATION_FOLDERS_DATA + account(), store.serialize()).apply();
    }

    /** The tab the user picked last; "all" until they pick one, or when that tab is gone or hidden. */
    public static String selected(Context context, FolderStore store) {
        String stored = NezumiPrefs.of(context).getString(NezumiPrefs.CONVERSATION_FOLDERS_SELECTED + account(), null);
        return stored != null && store.visibleTabs().contains(stored) ? stored : FolderStore.ALL;
    }

    static void setSelected(Context context, String tab) {
        NezumiPrefs.of(context).edit().putString(NezumiPrefs.CONVERSATION_FOLDERS_SELECTED + account(), tab).apply();
    }

    public static int labelIndexOf(String tab) {
        if (FolderStore.OTHER.equals(tab)) return 1;
        return EXTRA_INDEX;
    }

    /** Drops Zalo's cached Conversation label state (i74.d()) so the folders switch takes effect. */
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

    /** After a change in Settings or a dialog: redraw the bars and rebuild the list. */
    public static void refresh() {
        FolderGlassBar.refreshAll();
        MessagesTab.refreshList(PATCH);
    }

    /** An Activity to show dialogs on: the one holding the Messages tab. */
    public static Activity activity() {
        return lastActivity.get();
    }

    public static void rememberActivity(Context context) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity != null) lastActivity = new WeakReference<>(activity);
    }

    // ==================== hooks ====================

    /** Start of i74.b() (is Conversation label on): true forces it on while folders are enabled. */
    public static boolean forceChatLabels() {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            return context != null && isEnabled(context);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "forceChatLabels failed", failure);
            return false;
        }
    }

    /** End of MessagesView.X7 (updateTabUI): puts the glass bar in place of Zalo's label tabs. */
    public static void onTabUi(Object messagesView) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || messagesView == null) return;
            if (!isEnabled(context)) {
                // Left on an extra index from when folders were on: back to Zalo's own first tab.
                if (labelIndex(messagesView) >= EXTRA_INDEX) selectLabelIndex(messagesView, 0);
                return;
            }
            FolderGlassBar.sync(messagesView);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "onTabUi failed", failure);
        }
    }

    private static final long COUNT_DELAY_MS = 300;
    private static Handler countHandler;
    private static WeakReference<Object> countView = new WeakReference<>(null);
    private static WeakReference<List> countItems = new WeakReference<>(null);
    private static String countTab = FolderStore.ALL;
    private static final Runnable COUNT_JOB = Folders::runCount;

    /** MessagesView.V6, the list Zalo is about to show: keeps the selected tab's conversations. */
    public static List filter(Object messagesView, List items) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || items == null || !isEnabled(context)) return items;
            FolderStore store = load(context);
            int index = labelIndex(messagesView);
            String tab = index == 1 ? FolderStore.OTHER : selected(context, store);
            if (index >= EXTRA_INDEX && labelIndexOf(tab) != EXTRA_INDEX) tab = FolderStore.ALL;
            List result = index >= EXTRA_INDEX ? keep(context, store, tab, items) : items;
            FolderGlassBar.onEmpty(messagesView, tab, result.isEmpty() && index >= EXTRA_INDEX && !FolderStore.ALL.equals(tab));
            scheduleCount(messagesView, tab, index >= EXTRA_INDEX && FolderStore.ALL.equals(tab) ? items : null);
            return result;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "filter failed, showing the whole list", failure);
            return items;
        }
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
            FolderGlassBar.onListBuilt(messagesView, countTab, counts(context, load(context), all));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "unread counts failed", failure);
        }
    }

    /** Start of TabMsgContextMenuView.Z6(xeq): the row the menu is for. */
    public static void rememberMenuTarget(Object item) {
        menuTarget = new WeakReference<>(item);
    }

    /** Returns of TabMsgContextMenuView.Z6: adds "Add to folder" after Pin/Unpin for a conversation. */
    public static List addMenuItem(List items) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            Object target = menuTarget.get();
            if (context == null || items == null || !isEnabled(context) || !isConversation(target)) return items;
            Activity activity = activity();
            Context themed = activity != null ? activity : context;
            boolean vi = ZaloEnv.isVietnamese(PATCH, themed);
            Object option = menuOption(themed, vi ? "Thêm vào thư mục" : "Add to folder");
            int at = -1;
            for (int index = 0; index < items.size(); index++) {
                int id = optionId(items.get(index));
                if (id == PIN_ID || id == UNPIN_ID) at = index + 1;
                else if (id == DELETE_ID && at < 0) at = index;
            }
            ArrayList result = new ArrayList(items);
            result.add(at < 0 ? result.size() : at, option);
            return result;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "menu option unavailable", failure);
            return items;
        }
    }

    /** Start of the Messages context-menu click handler (dpf.f0): true when it was our option. */
    public static boolean onMenuClick(Object option, Object item) {
        try {
            if (optionId(option) != MENU_ID) return false;
            String uid = uid(item);
            Activity activity = activity();
            if (uid != null && activity != null && !activity.isFinishing()) FolderDialogs.pick(activity, uid);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "menu click failed", failure);
            return false;
        }
    }

    /**
     * Returns of ManageConversationLabelSetting.W6: hides Zalo's "separate Focused and Other" switch,
     * which folders keep on; Zalo's tag and filter options stay.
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

    /**
     * Start of SettingMessageV2View.d7: hides Zalo's Conversation label row while folders are on, since
     * the folders bar replaces it and keeps the label split on.
     */
    public static void onLabelSettingRow(Object settingView) {
        try {
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || settingView == null || !isEnabled(context)) return;
            Object binding = settingView.getClass().getMethod("Z6").invoke(settingView);
            Object row = binding.getClass().getField("l").get(binding);
            if (row instanceof View) ((View) row).setVisibility(View.GONE);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "Conversation label row not hidden", failure);
        }
    }

    // ==================== filtering ====================

    private static List keep(Context context, FolderStore store, String tab, List items) {
        if (FolderStore.ALL.equals(tab)) return items;
        ArrayList result = new ArrayList(items.size());
        for (Object item : items) {
            if (!isConversation(item)) continue;
            String uid = uid(item);
            if (uid != null && matches(context, store, tab, uid)) result.add(item);
        }
        return result;
    }

    private static boolean matches(Context context, FolderStore store, String tab, String uid) {
        switch (tab) {
            case FolderStore.UNREAD: return isUnread(unreadStore(), uid);
            case FolderStore.GROUPS: return isGroup(uid);
            case FolderStore.PERSONAL: return !isGroup(uid) && !OfficialAccounts.isOfficialAccount(context, uid);
            default: return store.contains(tab, uid);
        }
    }

    private static boolean isGroup(String uid) {
        return uid.startsWith("group_");
    }

    /** Unread conversations that are not muted, per tab; "all" and "unread" get none (Zalo shows that count already). */
    private static Map<String, Integer> counts(Context context, FolderStore store, List all) {
        Map<String, Integer> counts = new HashMap<>();
        if (all == null) return counts;
        List<String> tabs = store.visibleTabs();
        Set<String> other = tabs.contains(FolderStore.OTHER) ? labelUids(1) : null;
        Object unreadStore = unreadStore();
        Object muteSettings = muteSettings();
        for (Object item : new ArrayList<Object>(all)) {
            if (!isConversation(item)) continue;
            String uid = uid(item);
            if (uid == null || !isUnread(unreadStore, uid) || isMuted(muteSettings, uid)) continue;
            for (String tab : tabs) {
                boolean hit;
                if (FolderStore.ALL.equals(tab) || FolderStore.UNREAD.equals(tab)) continue;
                if (FolderStore.OTHER.equals(tab)) hit = other != null && other.contains(uid);
                else hit = matches(context, store, tab, uid);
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

    private static volatile Constructor<?> optionConstructor;

    /** A context-menu row: new hnj(id, icon, title, subtitle, false, null, knj.NORMAL, null, null). */
    private static Object menuOption(Context context, String title) throws ReflectiveOperationException {
        Constructor<?> constructor = optionConstructor;
        Class<?> optionClass = Class.forName("hnj");
        if (constructor == null) {
            for (Constructor<?> candidate : optionClass.getConstructors()) {
                if (candidate.getParameterTypes().length == 9) constructor = candidate;
            }
            if (constructor == null) throw new NoSuchMethodException("hnj(9 args)");
            optionConstructor = constructor;
        }
        Class<?> style = Class.forName("knj");
        Object normal = Enum.valueOf((Class) style, "NORMAL");
        int iconId = context.getResources().getIdentifier("zds_ic_tag_horizontal_line_24", "drawable", context.getPackageName());
        Drawable icon = iconId == 0 ? null : context.getDrawable(iconId);
        return constructor.newInstance(MENU_ID, icon, title, "", false, null, normal, null, null);
    }

    private static int optionId(Object option) throws ReflectiveOperationException {
        if (option == null) return -1;
        return option.getClass().getField("a").getInt(option);
    }
}
