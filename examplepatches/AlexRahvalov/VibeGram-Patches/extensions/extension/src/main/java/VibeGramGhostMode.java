import android.app.Activity;
import android.content.Context;
import app.vibegram.extension.settings.VibeGramDiagnostics;
import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramSettingItem;
import app.vibegram.extension.settings.VibeGramSettingsCategory;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.ui.ActionBar.e;

/**
 * Ghost Mode runtime coordinator for Telegram Android 13.4.6 (build 74211).
 *
 * Registers the Level-1 "Режим призрака / Ghost Mode" category (opening VibeGramPrivacyGroupScreen),
 * filters outgoing MTProto requests inside ConnectionsManager.sendRequestInternal,
 * and delegates deferred sending and online/last-seen handling to focused helpers.
 */
public final class VibeGramGhostMode implements
        VibeGramSettingItem.ValueProvider,
        VibeGramSettingsCategory.ScreenFactory,
        VibeGramSettingsRegistry.ResetListener,
        VibeGramSettingsRegistry.ReloadListener,
        VibeGramSettingsRegistry.DiagnosticProvider {
    public static final String KEY_MASTER = "ghost_mode_enabled";
    public static final String KEY_HIDE_READ = "ghost_hide_read";
    public static final String KEY_HIDE_TYPING = "ghost_hide_typing";
    public static final String KEY_HIDE_STORY_VIEWS = "ghost_hide_story_views";
    public static final String KEY_HIDE_ONLINE = "ghost_hide_online";
    public static final String KEY_HIDE_LOCAL_ONLINE = "ghost_hide_local_online";
    public static final String KEY_DEFERRED_SEND = "ghost_deferred_send";
    public static final String KEY_DEFERRED_DELAY_SEC = "ghost_deferred_delay_sec";
    private static final String KEY_SAVED_SUB_MASK = "ghost_saved_sub_mask";

    private static final int MASK_HIDE_READ = 1;
    private static final int MASK_HIDE_TYPING = 1 << 1;
    private static final int MASK_HIDE_STORY_VIEWS = 1 << 2;
    private static final int MASK_HIDE_ONLINE = 1 << 3;
    private static final int MASK_HIDE_LOCAL_ONLINE = 1 << 4;
    private static final int MASK_DEFERRED_SEND = 1 << 5;
    private static final int MASK_ALL_SUBS =
            MASK_HIDE_READ
                    | MASK_HIDE_TYPING
                    | MASK_HIDE_STORY_VIEWS
                    | MASK_HIDE_ONLINE
                    | MASK_HIDE_LOCAL_ONLINE
                    | MASK_DEFERRED_SEND;

    private static final boolean DEFAULT_MASTER = false;
    private static final boolean DEFAULT_SUB_OPTION = false;

    // Verified in resources.arsc of Telegram Android 13.4.6 (build 74211): drawable/settings_privacy.
    private static final int ICON_SETTINGS_PRIVACY = 0x7f0807e4;
    private static final int PRIVACY_COLOR_TOP = 0xFF55CA47;
    private static final int PRIVACY_COLOR_BOTTOM = 0xFF27B434;

    private static final Set<String> READ_REQUESTS = new HashSet<String>(8);
    private static final Set<String> TYPING_REQUESTS = new HashSet<String>(4);
    private static final Set<String> STORY_VIEW_REQUESTS = new HashSet<String>(4);

    static {
        READ_REQUESTS.add("org.telegram.tgnet.TLRPC$TL_messages_readHistory");
        READ_REQUESTS.add("org.telegram.tgnet.TLRPC$TL_channels_readHistory");
        READ_REQUESTS.add("org.telegram.tgnet.TLRPC$TL_messages_readEncryptedHistory");
        READ_REQUESTS.add("org.telegram.tgnet.TLRPC$TL_messages_readDiscussion");
        READ_REQUESTS.add("org.telegram.tgnet.TLRPC$TL_messages_readMessageContents");

        TYPING_REQUESTS.add("org.telegram.tgnet.TLRPC$TL_messages_setTyping");
        TYPING_REQUESTS.add("org.telegram.tgnet.TLRPC$TL_messages_setEncryptedTyping");

        STORY_VIEW_REQUESTS.add("org.telegram.tgnet.tl.TL_stories$TL_stories_readStories");
        STORY_VIEW_REQUESTS.add("org.telegram.tgnet.tl.TL_stories$TL_stories_incrementStoryViews");
    }

    private static final VibeGramGhostMode INSTANCE = new VibeGramGhostMode();
    private static final Object LISTENERS_LOCK = new Object();
    private static final List<Runnable> STATE_LISTENERS = new ArrayList<Runnable>();

    private static volatile boolean initialized;
    private static volatile Context appContext;
    private static volatile boolean masterEnabled = DEFAULT_MASTER;
    private static volatile boolean hideRead = DEFAULT_SUB_OPTION;
    private static volatile boolean hideTyping = DEFAULT_SUB_OPTION;
    private static volatile boolean hideStoryViews = DEFAULT_SUB_OPTION;
    private static volatile boolean hideOnline = DEFAULT_SUB_OPTION;
    private static volatile boolean hideLocalOnline = DEFAULT_SUB_OPTION;
    private static volatile boolean deferredSend = DEFAULT_SUB_OPTION;
    private static volatile int deferredDelaySec = VibeGramGhostDeferredSend.DEFAULT_DELAY_SEC;

    private VibeGramGhostMode() {
    }

    public static boolean isMasterEnabled() {
        return masterEnabled;
    }

    public static void registerStateListener(Runnable listener) {
        if (listener == null) {
            return;
        }
        synchronized (LISTENERS_LOCK) {
            if (!STATE_LISTENERS.contains(listener)) {
                STATE_LISTENERS.add(listener);
            }
        }
    }

    private static void notifyStateListeners() {
        List<Runnable> snapshot;
        synchronized (LISTENERS_LOCK) {
            if (STATE_LISTENERS.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<Runnable>(STATE_LISTENERS);
        }
        for (int i = 0; i < snapshot.size(); i++) {
            try {
                snapshot.get(i).run();
            } catch (Throwable t) {
                VibeGramLog.warn("ghost.stateListener", t);
            }
        }
    }

    public static void init(Context context) {
        if (initialized) {
            return;
        }
        initialized = true;
        VibeGramLocale.install();
        if (context != null) {
            Context app = context.getApplicationContext();
            appContext = app != null ? app : context;
        }
        masterEnabled = VibeGramSettingsStore.getBoolean(context, KEY_MASTER, DEFAULT_MASTER);
        if (masterEnabled) {
            hideRead = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_READ, true);
            hideTyping = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_TYPING, true);
            hideStoryViews = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_STORY_VIEWS, true);
            hideOnline = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_ONLINE, true);
            hideLocalOnline = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_LOCAL_ONLINE, true);
            deferredSend = VibeGramSettingsStore.getBoolean(context, KEY_DEFERRED_SEND, true);
            if (currentSubMask() == 0) {
                masterEnabled = false;
                VibeGramSettingsStore.setBoolean(context, KEY_MASTER, false);
            }
        } else {
            int staleMask = readStoredSubMask(context);
            if (staleMask != 0) {
                int saved = VibeGramSettingsStore.getInt(context, KEY_SAVED_SUB_MASK, 0);
                if (saved == 0) {
                    VibeGramSettingsStore.setInt(context, KEY_SAVED_SUB_MASK, staleMask);
                }
                applySubMask(context, 0);
            } else {
                hideRead = false;
                hideTyping = false;
                hideStoryViews = false;
                hideOnline = false;
                hideLocalOnline = false;
                deferredSend = false;
            }
        }
        deferredDelaySec = VibeGramGhostDeferredSend.normalizeDelaySec(
                VibeGramSettingsStore.getInt(
                        context,
                        KEY_DEFERRED_DELAY_SEC,
                        VibeGramGhostDeferredSend.DEFAULT_DELAY_SEC
                )
        );
        VibeGramGhostLastSeen.loadRecordedOffline(context);

        VibeGramSettingsRegistry.registerPatchModule("ghost_mode");
        VibeGramSettingsRegistry.registerResetListener(INSTANCE);
        VibeGramSettingsRegistry.registerReloadListener(INSTANCE);
        VibeGramSettingsRegistry.registerDiagnosticProvider(INSTANCE);

        VibeGramSettingsRegistry.registerCategory(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                VibeGramStrings.text("Режим призрака", "Ghost Mode"),
                INSTANCE,
                "settings_privacy",
                ICON_SETTINGS_PRIVACY,
                PRIVACY_COLOR_TOP,
                PRIVACY_COLOR_BOTTOM,
                INSTANCE
        );

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                "vibegram_privacy_master",
                10,
                VibeGramStrings.text("Режим призрака", "Ghost Mode"),
                VibeGramStrings.text(
                        "При отключении выключает все зависимые параметры и сразу возвращает статус «в сети»; при повторном включении восстанавливает выбранные параметры.",
                        "Turning it off disables all dependent options and immediately restores online status; turning it back on restores your selected options."
                ),
                VibeGramSettingItem.toggle(
                        KEY_MASTER,
                        VibeGramStrings.text("Режим призрака", "Ghost Mode"),
                        DEFAULT_MASTER,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                handleMasterToggle(ctx, newValue);
                            }
                        }
                )
        );

        registerHideActivitySection();
        registerSendingSection();
        registerProfileSection();
    }

    private static void registerHideActivitySection() {
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                "vibegram_privacy_filters",
                20,
                VibeGramStrings.text("Скрывать активность", "Hide activity"),
                null,
                VibeGramSettingItem.toggle(
                        KEY_HIDE_READ,
                        VibeGramStrings.text("Не отправлять «прочитано»", "Hide read receipts"),
                        DEFAULT_SUB_OPTION,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                hideRead = newValue;
                                syncMasterAfterSubToggle(ctx, newValue, false);
                            }
                        }
                )
        );
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                "vibegram_privacy_filters",
                20,
                VibeGramStrings.text("Скрывать активность", "Hide activity"),
                null,
                VibeGramSettingItem.toggle(
                        KEY_HIDE_TYPING,
                        VibeGramStrings.text("Не отправлять «печатает…»", "Hide typing status"),
                        DEFAULT_SUB_OPTION,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                hideTyping = newValue;
                                syncMasterAfterSubToggle(ctx, newValue, false);
                            }
                        }
                )
        );
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                "vibegram_privacy_filters",
                20,
                VibeGramStrings.text("Скрывать активность", "Hide activity"),
                null,
                VibeGramSettingItem.toggle(
                        KEY_HIDE_STORY_VIEWS,
                        VibeGramStrings.text("Скрывать просмотр историй", "Hide story views"),
                        DEFAULT_SUB_OPTION,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                hideStoryViews = newValue;
                                syncMasterAfterSubToggle(ctx, newValue, false);
                            }
                        }
                )
        );
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                "vibegram_privacy_filters",
                20,
                VibeGramStrings.text("Скрывать активность", "Hide activity"),
                null,
                VibeGramSettingItem.toggle(
                        KEY_HIDE_ONLINE,
                        VibeGramStrings.text("Не отправлять статус «в сети»", "Hide online status"),
                        DEFAULT_SUB_OPTION,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                hideOnline = newValue;
                                syncMasterAfterSubToggle(ctx, newValue, true);
                            }
                        }
                )
        );
    }

    private static void registerSendingSection() {
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                "vibegram_privacy_deferred",
                30,
                VibeGramStrings.text("Отправка", "Sending"),
                null,
                VibeGramSettingItem.toggle(
                        KEY_DEFERRED_SEND,
                        VibeGramStrings.text(
                                "Отправлять сообщения отложенно",
                                "Send messages deferred"
                        ),
                        DEFAULT_SUB_OPTION,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                deferredSend = newValue;
                                if (!newValue) {
                                    VibeGramGhostDeferredSend.clearSuppressionWindow();
                                }
                                syncMasterAfterSubToggle(ctx, newValue, false);
                            }
                        }
                )
        );
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                "vibegram_privacy_deferred",
                30,
                VibeGramStrings.text("Отправка", "Sending"),
                VibeGramStrings.text(
                        "Сообщения отправляются через очередь отложенных на выбранную задержку, чтобы не переводить аккаунт в «в сети». Не применяется в «Избранном», секретных чатах и ботах.",
                        "Outgoing messages are scheduled by the chosen delay so sending keeps your account offline. Skipped in Saved Messages, secret chats, and bots."
                ),
                VibeGramSettingItem.action(
                        KEY_DEFERRED_DELAY_SEC,
                        VibeGramStrings.text("Задержка отправки", "Send delay"),
                        new VibeGramSettingItem.ValueProvider() {
                            @Override
                            public CharSequence getValue(Context ctx) {
                                int sec = ctx != null
                                        ? VibeGramGhostDeferredSend.normalizeDelaySec(
                                                VibeGramSettingsStore.getInt(
                                                        ctx,
                                                        KEY_DEFERRED_DELAY_SEC,
                                                        deferredDelaySec
                                                ))
                                        : deferredDelaySec;
                                return sec + VibeGramStrings.pick(" сек", "s");
                            }
                        },
                        new VibeGramSettingItem.VisibilityProvider() {
                            @Override
                            public boolean isVisible(Context ctx) {
                                return ctx != null
                                        ? VibeGramSettingsStore.getBoolean(
                                                ctx, KEY_DEFERRED_SEND, deferredSend)
                                        : deferredSend;
                            }
                        },
                        new VibeGramSettingItem.OnActionClickListener() {
                            @Override
                            public void onClick(final Context ctx, final Runnable refreshList) {
                                final int[] options = VibeGramGhostDeferredSend.DELAY_OPTIONS_SEC;
                                CharSequence[] labels = new CharSequence[options.length];
                                String unit = VibeGramStrings.pick(" сек", "s");
                                for (int i = 0; i < options.length; i++) {
                                    labels[i] = options[i] + unit;
                                }
                                Activity activity = VibeGramSettingsRegistry.getHostActivity();
                                if (activity != null) {
                                    VibeGramDialogs.showChoiceList(
                                            activity,
                                            VibeGramStrings.pick(
                                                    "Задержка отправки",
                                                    "Send delay"
                                            ),
                                            labels,
                                            new VibeGramDialogs.ChoiceCallback() {
                                                @Override
                                                public void onSelected(int index) {
                                                    if (index >= 0 && index < options.length) {
                                                        deferredDelaySec = options[index];
                                                        VibeGramSettingsStore.setInt(
                                                                ctx,
                                                                KEY_DEFERRED_DELAY_SEC,
                                                                options[index]
                                                        );
                                                        VibeGramSettingsRegistry.clearResetFeedback();
                                                        if (refreshList != null) {
                                                            refreshList.run();
                                                        }
                                                    }
                                                }
                                            }
                                    );
                                }
                            }
                        }
                )
        );
    }

    private static void registerProfileSection() {
        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_PRIVACY,
                "vibegram_privacy_profile",
                40,
                VibeGramStrings.text("Профиль", "Profile"),
                VibeGramStrings.text(
                        "Заменяет локальную надпись «в сети» в собственном профиле на реальное время последней активности при скрытии статуса «в сети».",
                        "Replaces the local Online label in your own profile with real last-seen time when Hide online status is active."
                ),
                VibeGramSettingItem.toggle(
                        KEY_HIDE_LOCAL_ONLINE,
                        VibeGramStrings.text(
                                "Показывать реальное время активности",
                                "Show real last seen time"
                        ),
                        DEFAULT_SUB_OPTION,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                hideLocalOnline = newValue;
                                syncMasterAfterSubToggle(ctx, newValue, false);
                            }
                        }
                )
        );
    }

    private static void handleMasterToggle(Context ctx, boolean enabled) {
        Context target = ctx != null ? ctx : appContext;
        if (enabled) {
            masterEnabled = true;
            int mask = currentSubMask();
            if (mask == 0) {
                int saved = VibeGramSettingsStore.getInt(target, KEY_SAVED_SUB_MASK, MASK_ALL_SUBS);
                mask = (saved & MASK_ALL_SUBS) != 0 ? (saved & MASK_ALL_SUBS) : MASK_ALL_SUBS;
                applySubMask(target, mask);
            }
            if (hideOnline) {
                VibeGramGhostLastSeen.recordOfflineNow(target, appContext);
                VibeGramGhostLastSeen.pushOfflineNow();
            }
        } else {
            int activeMask = currentSubMask();
            if (activeMask != 0) {
                VibeGramSettingsStore.setInt(target, KEY_SAVED_SUB_MASK, activeMask);
            }
            masterEnabled = false;
            VibeGramGhostDeferredSend.clearSuppressionWindow();
            applySubMask(target, 0);
            VibeGramGhostLastSeen.clearOfflineTimestamp(target, appContext);
            VibeGramGhostLastSeen.pushOnlineNow();
        }
        notifyStateListeners();
    }

    private static void syncMasterAfterSubToggle(
            Context ctx,
            boolean newValue,
            boolean isOnlineToggle
    ) {
        Context target = ctx != null ? ctx : appContext;
        int mask = currentSubMask();
        if (newValue) {
            VibeGramSettingsStore.setInt(target, KEY_SAVED_SUB_MASK, mask);
            if (!masterEnabled) {
                masterEnabled = true;
                VibeGramSettingsStore.setBoolean(target, KEY_MASTER, true);
                if (hideOnline) {
                    VibeGramGhostLastSeen.recordOfflineNow(target, appContext);
                    VibeGramGhostLastSeen.pushOfflineNow();
                }
                notifyStateListeners();
            } else if (isOnlineToggle) {
                VibeGramGhostLastSeen.recordOfflineNow(target, appContext);
                VibeGramGhostLastSeen.pushOfflineNow();
            }
        } else {
            if (isOnlineToggle) {
                VibeGramGhostLastSeen.clearOfflineTimestamp(target, appContext);
                VibeGramGhostLastSeen.pushOnlineNow();
            }
            if (mask == 0 && masterEnabled) {
                masterEnabled = false;
                VibeGramGhostDeferredSend.clearSuppressionWindow();
                VibeGramSettingsStore.setBoolean(target, KEY_MASTER, false);
                VibeGramGhostLastSeen.clearOfflineTimestamp(target, appContext);
                if (!isOnlineToggle) {
                    VibeGramGhostLastSeen.pushOnlineNow();
                }
                notifyStateListeners();
            } else if (mask != 0) {
                VibeGramSettingsStore.setInt(target, KEY_SAVED_SUB_MASK, mask);
            }
        }
    }

    private static int currentSubMask() {
        int mask = 0;
        if (hideRead) {
            mask |= MASK_HIDE_READ;
        }
        if (hideTyping) {
            mask |= MASK_HIDE_TYPING;
        }
        if (hideStoryViews) {
            mask |= MASK_HIDE_STORY_VIEWS;
        }
        if (hideOnline) {
            mask |= MASK_HIDE_ONLINE;
        }
        if (hideLocalOnline) {
            mask |= MASK_HIDE_LOCAL_ONLINE;
        }
        if (deferredSend) {
            mask |= MASK_DEFERRED_SEND;
        }
        return mask;
    }

    private static int readStoredSubMask(Context ctx) {
        int mask = 0;
        if (VibeGramSettingsStore.getBoolean(ctx, KEY_HIDE_READ, false)) {
            mask |= MASK_HIDE_READ;
        }
        if (VibeGramSettingsStore.getBoolean(ctx, KEY_HIDE_TYPING, false)) {
            mask |= MASK_HIDE_TYPING;
        }
        if (VibeGramSettingsStore.getBoolean(ctx, KEY_HIDE_STORY_VIEWS, false)) {
            mask |= MASK_HIDE_STORY_VIEWS;
        }
        if (VibeGramSettingsStore.getBoolean(ctx, KEY_HIDE_ONLINE, false)) {
            mask |= MASK_HIDE_ONLINE;
        }
        if (VibeGramSettingsStore.getBoolean(ctx, KEY_HIDE_LOCAL_ONLINE, false)) {
            mask |= MASK_HIDE_LOCAL_ONLINE;
        }
        if (VibeGramSettingsStore.getBoolean(ctx, KEY_DEFERRED_SEND, false)) {
            mask |= MASK_DEFERRED_SEND;
        }
        return mask;
    }

    private static void applySubMask(Context ctx, int mask) {
        hideRead = (mask & MASK_HIDE_READ) != 0;
        hideTyping = (mask & MASK_HIDE_TYPING) != 0;
        hideStoryViews = (mask & MASK_HIDE_STORY_VIEWS) != 0;
        hideOnline = (mask & MASK_HIDE_ONLINE) != 0;
        hideLocalOnline = (mask & MASK_HIDE_LOCAL_ONLINE) != 0;
        deferredSend = (mask & MASK_DEFERRED_SEND) != 0;

        VibeGramSettingsStore.setBoolean(ctx, KEY_HIDE_READ, hideRead);
        VibeGramSettingsStore.setBoolean(ctx, KEY_HIDE_TYPING, hideTyping);
        VibeGramSettingsStore.setBoolean(ctx, KEY_HIDE_STORY_VIEWS, hideStoryViews);
        VibeGramSettingsStore.setBoolean(ctx, KEY_HIDE_ONLINE, hideOnline);
        VibeGramSettingsStore.setBoolean(ctx, KEY_HIDE_LOCAL_ONLINE, hideLocalOnline);
        VibeGramSettingsStore.setBoolean(ctx, KEY_DEFERRED_SEND, deferredSend);
    }

    public static boolean shouldBlockRequest(TLObject request) {
        if (!masterEnabled || request == null) {
            return false;
        }
        try {
            if (hideOnline && request instanceof TL_account.updateStatus) {
                return !((TL_account.updateStatus) request).offline;
            }
            String className = request.getClass().getName();
            if (hideRead && READ_REQUESTS.contains(className)) {
                return true;
            }
            if (hideTyping && TYPING_REQUESTS.contains(className)) {
                return true;
            }
            if (hideStoryViews && STORY_VIEW_REQUESTS.contains(className)) {
                return true;
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.shouldBlockRequest", t);
            return false;
        }
        return false;
    }

    public static void applyDeferredSend(vc0 sender, f4a params) {
        if (!masterEnabled || !deferredSend) {
            return;
        }
        VibeGramGhostDeferredSend.applyDeferredSend(sender, params, deferredDelaySec);
    }

    public static boolean shouldSuppressOpenScheduled() {
        return VibeGramGhostDeferredSend.shouldSuppressOpenScheduled(
                masterEnabled && deferredSend
        );
    }

    public static String getLocalSelfStatus(int account, TLRPC.User user, boolean[] isOnline) {
        if (!masterEnabled || !hideOnline || !hideLocalOnline || user == null) {
            return null;
        }
        try {
            if (!user.self) {
                return null;
            }
            if (isOnline != null && isOnline.length > 0) {
                isOnline[0] = false;
            }
            return VibeGramGhostLastSeen.formatLocalLastSeen(account, user, appContext);
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.getLocalSelfStatus", t);
            return null;
        }
    }

    public static String overrideLocalProfileOnline(String original) {
        if (masterEnabled && hideOnline && hideLocalOnline) {
            return VibeGramGhostLastSeen.overrideLocalProfileOnline(appContext);
        }
        return original;
    }

    @Override
    public e createScreen(String categoryId) {
        return new VibeGramPrivacyGroupScreen();
    }

    @Override
    public void onReset(Context context) {
        boolean wasActive = masterEnabled && hideOnline;
        masterEnabled = DEFAULT_MASTER;
        hideRead = DEFAULT_SUB_OPTION;
        hideTyping = DEFAULT_SUB_OPTION;
        hideStoryViews = DEFAULT_SUB_OPTION;
        hideOnline = DEFAULT_SUB_OPTION;
        hideLocalOnline = DEFAULT_SUB_OPTION;
        deferredSend = DEFAULT_SUB_OPTION;
        deferredDelaySec = VibeGramGhostDeferredSend.DEFAULT_DELAY_SEC;
        VibeGramGhostLastSeen.resetInMemory();
        VibeGramGhostDeferredSend.clearSuppressionWindow();
        if (wasActive) {
            VibeGramGhostLastSeen.pushOnlineNow();
        }
        notifyStateListeners();
    }

    @Override
    public void onSettingsImported(Context context) {
        boolean wasActive = masterEnabled && hideOnline;
        masterEnabled = VibeGramSettingsStore.getBoolean(context, KEY_MASTER, DEFAULT_MASTER);
        if (masterEnabled) {
            hideRead = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_READ, false);
            hideTyping = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_TYPING, false);
            hideStoryViews = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_STORY_VIEWS, false);
            hideOnline = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_ONLINE, false);
            hideLocalOnline = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_LOCAL_ONLINE, false);
            deferredSend = VibeGramSettingsStore.getBoolean(context, KEY_DEFERRED_SEND, false);
        } else {
            hideRead = false;
            hideTyping = false;
            hideStoryViews = false;
            hideOnline = false;
            hideLocalOnline = false;
            deferredSend = false;
        }
        deferredDelaySec = VibeGramGhostDeferredSend.normalizeDelaySec(
                VibeGramSettingsStore.getInt(
                        context,
                        KEY_DEFERRED_DELAY_SEC,
                        VibeGramGhostDeferredSend.DEFAULT_DELAY_SEC
                )
        );
        boolean nowActive = masterEnabled && hideOnline;
        if (wasActive && !nowActive) {
            VibeGramGhostLastSeen.pushOnlineNow();
        }
        notifyStateListeners();
    }

    @Override
    public CharSequence getValue(Context context) {
        boolean active = context != null
                ? VibeGramSettingsStore.getBoolean(context, KEY_MASTER, masterEnabled)
                : masterEnabled;
        if (!active) {
            return VibeGramStrings.pick("Выкл", "Off");
        }
        int count = countActiveStoredSubToggles(context);
        if (count == 0) {
            return VibeGramStrings.pick("Без фильтров", "No filters");
        }
        return VibeGramStrings.pick("Активно: ", "Active: ") + count + "/6";
    }

    private static int countActiveStoredSubToggles(Context context) {
        if (context == null) {
            return Integer.bitCount(currentSubMask());
        }
        int count = 0;
        if (VibeGramSettingsStore.getBoolean(context, KEY_HIDE_READ, hideRead)) count++;
        if (VibeGramSettingsStore.getBoolean(context, KEY_HIDE_TYPING, hideTyping)) count++;
        if (VibeGramSettingsStore.getBoolean(context, KEY_HIDE_STORY_VIEWS, hideStoryViews)) count++;
        if (VibeGramSettingsStore.getBoolean(context, KEY_HIDE_ONLINE, hideOnline)) count++;
        if (VibeGramSettingsStore.getBoolean(context, KEY_HIDE_LOCAL_ONLINE, hideLocalOnline)) count++;
        if (VibeGramSettingsStore.getBoolean(context, KEY_DEFERRED_SEND, deferredSend)) count++;
        return count;
    }

    @Override
    public void appendDiagnostics(Context context, StringBuilder sb) {
        boolean m = VibeGramSettingsStore.getBoolean(context, KEY_MASTER, DEFAULT_MASTER);
        boolean r = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_READ, DEFAULT_SUB_OPTION);
        boolean t = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_TYPING, DEFAULT_SUB_OPTION);
        boolean s = VibeGramSettingsStore.getBoolean(
                context, KEY_HIDE_STORY_VIEWS, DEFAULT_SUB_OPTION);
        boolean o = VibeGramSettingsStore.getBoolean(context, KEY_HIDE_ONLINE, DEFAULT_SUB_OPTION);
        boolean l = VibeGramSettingsStore.getBoolean(
                context, KEY_HIDE_LOCAL_ONLINE, DEFAULT_SUB_OPTION);
        boolean d = VibeGramSettingsStore.getBoolean(
                context, KEY_DEFERRED_SEND, DEFAULT_SUB_OPTION);
        int delay = VibeGramGhostDeferredSend.normalizeDelaySec(
                VibeGramSettingsStore.getInt(
                        context,
                        KEY_DEFERRED_DELAY_SEC,
                        VibeGramGhostDeferredSend.DEFAULT_DELAY_SEC
                )
        );
        sb.append('\n')
                .append("ghost_mode: ").append(VibeGramDiagnostics.onOff(m))
                .append(" (read=").append(VibeGramDiagnostics.onOff(r))
                .append(", typing=").append(VibeGramDiagnostics.onOff(t))
                .append(", stories=").append(VibeGramDiagnostics.onOff(s))
                .append(", online=").append(VibeGramDiagnostics.onOff(o))
                .append(", local_online=").append(VibeGramDiagnostics.onOff(l))
                .append(", deferred=").append(VibeGramDiagnostics.onOff(d))
                .append('/').append(delay).append("s)");
    }
}
