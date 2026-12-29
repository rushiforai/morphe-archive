import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.TextPaint;
import android.text.TextUtils;
import app.vibegram.extension.settings.VibeGramDiagnostics;
import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramSettingItem;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Runtime controller for Edit History (records text snapshots on new/edited updates
 * and chat rendering, marks edited messages with a native-themed ✎ indicator,
 * and lets users browse or clear saved versions from VibeGram Settings -> Content)
 * on Telegram Android 13.4.6 (build 74211).
 *
 * Default state is OFF (false). Secret Chats (negative message IDs) remain unaffected.
 */
public final class VibeGramEditHistory implements
        VibeGramSettingItem.OnToggleListener,
        VibeGramSettingsRegistry.ResetListener,
        VibeGramSettingsRegistry.ReloadListener,
        VibeGramSettingsRegistry.DiagnosticProvider {
    public static final String PREF_KEY = "edit_history_enabled";
    public static final String PREF_KEEP_ALIVE_KEY = "edit_history_keep_alive";
    private static final String ACTION_CLEAR_KEY = "edit_history_clear";
    private static final String ACTION_BATTERY_KEY = "edit_history_battery_mode";
    private static final int OPTION_EDIT_HISTORY = 915001;
    private static final boolean DEFAULT_ENABLED = false;
    private static final boolean DEFAULT_KEEP_ALIVE = false;

    private static final VibeGramEditHistory INSTANCE = new VibeGramEditHistory();

    private static final String CLS_UPDATE_NEW =
            "org.telegram.tgnet.tl.TL_update$TL_updateNewMessage";
    private static final String CLS_UPDATE_NEW_CH =
            "org.telegram.tgnet.tl.TL_update$TL_updateNewChannelMessage";
    private static final String CLS_UPDATE_EDIT =
            "org.telegram.tgnet.tl.TL_update$TL_updateEditMessage";
    private static final String CLS_UPDATE_EDIT_CH =
            "org.telegram.tgnet.tl.TL_update$TL_updateEditChannelMessage";

    private static volatile boolean initialized;
    private static volatile boolean enabled = DEFAULT_ENABLED;
    private static volatile boolean keepAlive = DEFAULT_KEEP_ALIVE;

    private static volatile Field newMsgField;
    private static volatile Field newChMsgField;
    private static volatile Field editMsgField;
    private static volatile Field editChMsgField;
    private static volatile boolean updateFieldsReady;

    private static volatile boolean tlFieldsReady;
    private static volatile Field tlMsgIdField;
    private static volatile Field tlMsgTextField;
    private static volatile Field tlMsgDateField;
    private static volatile Field tlMsgEditDateField;
    private static volatile Field tlMsgPeerField;
    private static volatile Field peerChannelIdField;

    private static volatile boolean uiFieldsReady;
    private static volatile Field msgObjOwnerField;
    private static volatile Field cellTimeStringField;
    private static volatile Field cellTimeWidthField;
    private static volatile Field cellTimeTextWidthField;
    private static volatile Field themeTimePaintField;
    private static volatile Field chatSelectedObjField;
    private static volatile java.lang.reflect.Method chatGetActivityMethod;
    private static volatile java.lang.reflect.Method chatPresentFragmentMethod;
    private static volatile int cachedHistoryIconRes = -1;

    private VibeGramEditHistory() {
    }

    public static void init(Context context) {
        if (initialized) {
            return;
        }
        initialized = true;
        VibeGramLocale.install();
        enabled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
        keepAlive = enabled && VibeGramSettingsStore.getBoolean(context, PREF_KEEP_ALIVE_KEY, DEFAULT_KEEP_ALIVE);
        VibeGramEditHistoryStore.init(context);
        if (keepAlive) {
            VibeGramKeepAliveService.start(context);
        }

        VibeGramSettingsRegistry.registerPatchModule("edit_history");
        VibeGramSettingsRegistry.registerResetListener(INSTANCE);
        VibeGramSettingsRegistry.registerReloadListener(INSTANCE);
        VibeGramSettingsRegistry.registerDiagnosticProvider(INSTANCE);
        VibeGramSettingsRegistry.ensureChatsCategory();

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_edits",
                40,
                VibeGramStrings.text("История правок", "Edit history"),
                VibeGramStrings.text(
                        "Локально сохраняет предыдущие версии изменённых сообщений в обычных чатах и каналах. Открывайте их через пункт «История» в меню сообщения. Секретные чаты не затрагиваются.",
                        "Locally saves previous versions of edited messages in regular chats and channels. Open them from the History item in the message menu. Secret Chats are unaffected."
                ),
                VibeGramSettingItem.toggle(
                        PREF_KEY,
                        VibeGramStrings.text(
                                "Сохранять историю правок",
                                "Save edit history"
                        ),
                        DEFAULT_ENABLED,
                        INSTANCE
                )
        );

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_edits",
                40,
                VibeGramStrings.text("История правок", "Edit history"),
                null,
                VibeGramSettingItem.toggle(
                        PREF_KEEP_ALIVE_KEY,
                        VibeGramStrings.text(
                                "Удерживать в фоне",
                                "Keep alive in background"
                        ),
                        DEFAULT_KEEP_ALIVE,
                        new VibeGramSettingItem.OnToggleListener() {
                            @Override
                            public void onToggle(Context ctx, boolean newValue) {
                                keepAlive = enabled && newValue;
                                if (keepAlive) {
                                    VibeGramKeepAliveService.start(ctx);
                                } else {
                                    VibeGramKeepAliveService.stop(ctx);
                                }
                            }
                        }
                )
        );

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_edits",
                40,
                VibeGramStrings.text("История правок", "Edit history"),
                null,
                VibeGramSettingItem.action(
                        ACTION_BATTERY_KEY,
                        VibeGramStrings.text(
                                "Работа в фоне (батарея)",
                                "Background mode (battery)"
                        ),
                        new VibeGramSettingItem.ValueProvider() {
                            @Override
                            public CharSequence getValue(Context ctx) {
                                return isIgnoringBatteryOptimizations(ctx)
                                        ? VibeGramStrings.pick("Без ограничений", "Unrestricted")
                                        : VibeGramStrings.pick("Ограничено", "Restricted");
                            }
                        },
                        new VibeGramSettingItem.VisibilityProvider() {
                            @Override
                            public boolean isVisible(Context ctx) {
                                return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M;
                            }
                        },
                        new VibeGramSettingItem.OnActionClickListener() {
                            @Override
                            public void onClick(Context ctx, Runnable refreshList) {
                                requestUnrestrictedBattery(ctx);
                                if (refreshList != null) {
                                    refreshList.run();
                                }
                            }
                        }
                )
        );

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_edits",
                40,
                VibeGramStrings.text("История правок", "Edit history"),
                null,
                VibeGramSettingItem.action(
                        ACTION_CLEAR_KEY,
                        VibeGramStrings.text(
                                "Очистить историю правок",
                                "Clear edit history"
                        ),
                        new VibeGramSettingItem.ValueProvider() {
                            @Override
                            public CharSequence getValue(Context ctx) {
                                return "";
                            }
                        },
                        new VibeGramSettingItem.VisibilityProvider() {
                            @Override
                            public boolean isVisible(Context ctx) {
                                return VibeGramEditHistoryStore.getEditedMessageCount() > 0;
                            }
                        },
                        new VibeGramSettingItem.OnActionClickListener() {
                            @Override
                            public void onClick(final Context ctx, final Runnable refreshList) {
                                final Runnable performClear = new Runnable() {
                                    @Override
                                    public void run() {
                                        VibeGramEditHistoryStore.clearAll(ctx);
                                        if (refreshList != null) {
                                            refreshList.run();
                                        }
                                    }
                                };
                                Activity activity = VibeGramSettingsRegistry.getHostActivity();
                                if (activity != null) {
                                    VibeGramDialogs.showConfirm(
                                            activity,
                                            VibeGramStrings.pick(
                                                    "Очистить историю правок?",
                                                    "Clear edit history?"
                                            ),
                                            VibeGramStrings.pick(
                                                    "Все сохранённые версии изменённых сообщений будут удалены.",
                                                    "All saved message edit versions will be removed."
                                            ),
                                            VibeGramStrings.pick("Очистить", "Clear"),
                                            VibeGramStrings.pick("Отмена", "Cancel"),
                                            performClear
                                    );
                                } else {
                                    performClear.run();
                                }
                            }
                        }
                )
        );
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * Called at the top of Lnb7.m1 (MessagesStorage.putMessagesInternal).
     * Captures text snapshots for messages arriving via background push wake-ups,
     * getDifference, getChannelDifference, and normal history persistence.
     */
    public static void observeMessages(ArrayList<?> messages) {
        if (!enabled || messages == null || messages.isEmpty()) {
            return;
        }
        try {
            if (!ensureTlFields()) {
                return;
            }
            int size = messages.size();
            for (int i = 0; i < size; i++) {
                Object msg = messages.get(i);
                if (msg != null) {
                    captureMessage(msg);
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.observeMessages", t);
        }
    }

    /**
     * Called at the top of Lx87.Y3 (MessagesController.processUpdateArray).
     * Captures text snapshots from new and edited message updates.
     */
    public static void observeUpdates(ArrayList<?> updates) {
        if (!enabled || updates == null || updates.isEmpty()) {
            return;
        }
        try {
            ensureUpdateFields();
            for (int i = 0; i < updates.size(); i++) {
                Object upd = updates.get(i);
                if (upd == null) {
                    continue;
                }
                String clsName = upd.getClass().getName();
                Object tlMsg = null;
                if (CLS_UPDATE_NEW.equals(clsName) && newMsgField != null) {
                    tlMsg = newMsgField.get(upd);
                } else if (CLS_UPDATE_NEW_CH.equals(clsName) && newChMsgField != null) {
                    tlMsg = newChMsgField.get(upd);
                } else if (CLS_UPDATE_EDIT.equals(clsName) && editMsgField != null) {
                    tlMsg = editMsgField.get(upd);
                } else if (CLS_UPDATE_EDIT_CH.equals(clsName) && editChMsgField != null) {
                    tlMsg = editChMsgField.get(upd);
                }
                if (tlMsg != null) {
                    captureMessage(tlMsg);
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.observeUpdates", t);
        }
    }

    /**
     * Called before return-void in Lf92.X2 (ChatMessageCell.measureTime).
     * Captures the currently displayed message snapshot for edit history tracking.
     */
    public static void onMeasureTime(Object cell, Object messageObject) {
        if (!enabled || cell == null || messageObject == null) {
            return;
        }
        try {
            if (!ensureOwnerField(messageObject)) {
                return;
            }
            Object tlMsg = msgObjOwnerField.get(messageObject);
            if (tlMsg != null) {
                captureMessage(tlMsg);
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.onMeasureTime", t);
        }
    }

    /**
     * Called before return-void in Lvr1.I6 (ChatActivity.fillMessageMenu).
     * Adds an "История изменений / Edit history" option directly into the message
     * context menu whenever the message has at least two saved versions (AyuGram-style).
     */
    @SuppressWarnings("unchecked")
    public static void addMessageMenuOption(
            Object chatActivity,
            Object messageObject,
            ArrayList items,
            ArrayList options,
            ArrayList icons
    ) {
        if (!enabled || chatActivity == null || messageObject == null
                || items == null || options == null || items.isEmpty() || options.isEmpty()) {
            return;
        }
        try {
            if (!ensureOwnerField(messageObject)) {
                return;
            }
            Object tlMsg = msgObjOwnerField.get(messageObject);
            if (tlMsg == null) {
                return;
            }
            long[] meta = captureMessage(tlMsg);
            if (meta == null) {
                return;
            }
            long channelId = meta[0];
            int msgId = (int) meta[1];
            if (!VibeGramEditHistoryStore.hasHistory(channelId, msgId)) {
                return;
            }
            if (options.contains(OPTION_EDIT_HISTORY)) {
                return;
            }
            String label = VibeGramStrings.pick("История", "History");
            int iconRes = resolveHistoryIcon(chatActivity);
            int insertIdx = findMenuInsertIndex(items);
            if (insertIdx >= 0 && insertIdx <= items.size() && insertIdx <= options.size()) {
                items.add(insertIdx, label);
                options.add(insertIdx, OPTION_EDIT_HISTORY);
                if (icons != null && insertIdx <= icons.size()) {
                    icons.add(insertIdx, iconRes);
                }
            } else {
                items.add(label);
                options.add(OPTION_EDIT_HISTORY);
                if (icons != null) {
                    icons.add(iconRes);
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.addMenuOption", t);
        }
    }

    /**
     * Called at the top of Lvr1.Ta(I) (ChatActivity.processSelectedOption).
     * Opens the native version history dialog for the selected message.
     */
    public static boolean handleSelectedOption(Object chatActivity, int option) {
        if (option != OPTION_EDIT_HISTORY || chatActivity == null) {
            return false;
        }
        try {
            Activity activity = getChatActivity(chatActivity);
            if (activity == null) {
                return true;
            }
            Field selField = getChatSelectedField(chatActivity);
            if (selField == null) {
                return true;
            }
            Object messageObject = selField.get(chatActivity);
            if (messageObject == null || !ensureOwnerField(messageObject)) {
                return true;
            }
            Object tlMsg = msgObjOwnerField.get(messageObject);
            if (tlMsg == null) {
                return true;
            }
            long[] meta = captureMessage(tlMsg);
            if (meta == null) {
                return true;
            }
            if (!openHistoryScreen(chatActivity, meta[0], (int) meta[1])) {
                showVersionsDialog(activity, meta[0], (int) meta[1]);
            }
            return true;
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.handleOption", t);
            return true;
        }
    }

    private static long[] captureMessage(Object tlMsg) {
        if (!ensureTlFields()) {
            return null;
        }
        try {
            int msgId = tlMsgIdField.getInt(tlMsg);
            if (msgId <= 0) {
                return null;
            }
            long channelId = 0L;
            if (tlMsgPeerField != null) {
                Object peer = tlMsgPeerField.get(tlMsg);
                if (peer != null) {
                    ensurePeerChannelField(peer);
                    if (peerChannelIdField != null) {
                        channelId = peerChannelIdField.getLong(peer);
                    }
                }
            }
            String text = (String) tlMsgTextField.get(tlMsg);
            if (text != null && text.length() > 0) {
                int editDate = tlMsgEditDateField != null ? tlMsgEditDateField.getInt(tlMsg) : 0;
                int msgDate = tlMsgDateField != null ? tlMsgDateField.getInt(tlMsg) : 0;
                long tsMs = (editDate > 0 ? editDate : msgDate) * 1000L;
                if (tsMs <= 0L) {
                    tsMs = System.currentTimeMillis();
                }
                VibeGramEditHistoryStore.recordSnapshot(channelId, msgId, text, tsMs);
            }
            return new long[] { channelId, msgId };
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.captureMessage", t);
            return null;
        }
    }

    private static boolean openHistoryScreen(Object chatActivity, long channelId, int msgId) {
        try {
            java.lang.reflect.Method m = chatPresentFragmentMethod;
            if (m == null) {
                m = chatActivity.getClass().getMethod(
                        "presentFragment",
                        org.telegram.ui.ActionBar.e.class
                );
                chatPresentFragmentMethod = m;
            }
            VibeGramEditHistoryScreen screen = new VibeGramEditHistoryScreen(channelId, msgId);
            Object res = m.invoke(chatActivity, screen);
            return !(res instanceof Boolean) || ((Boolean) res).booleanValue();
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.openScreen", t);
            return false;
        }
    }

    private static boolean isIgnoringBatteryOptimizations(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || context == null) {
            return true;
        }
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.batteryCheck", t);
            return false;
        }
    }

    private static void requestUnrestrictedBattery(Context context) {
        Activity activity = VibeGramSettingsRegistry.getHostActivity();
        Context target = activity != null ? activity : context;
        if (target == null) {
            return;
        }
        String pkg = target.getPackageName();
        boolean ignoring = isIgnoringBatteryOptimizations(target);

        if (!ignoring && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + pkg));
                if (activity == null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                target.startActivity(intent);
                return;
            } catch (Throwable t) {
                VibeGramLog.warn("edithistory.batteryRequest", t);
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !ignoring) {
            try {
                Intent listIntent = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                if (activity == null) {
                    listIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                target.startActivity(listIntent);
                return;
            } catch (Throwable t) {
                VibeGramLog.warn("edithistory.batteryList", t);
            }
        }

        try {
            Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            details.setData(Uri.parse("package:" + pkg));
            if (activity == null) {
                details.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            target.startActivity(details);
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.appDetails", t);
        }
    }

    private static void showVersionsDialog(Activity activity, long channelId, int msgId) {
        List<VibeGramEditHistoryStore.EditEntry> versions =
                VibeGramEditHistoryStore.getVersions(channelId, msgId);
        if (versions.isEmpty()) {
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < versions.size(); i++) {
            VibeGramEditHistoryStore.EditEntry e = versions.get(i);
            if (i > 0) {
                sb.append("\n\n");
            }
            String label = i == 0
                    ? VibeGramStrings.pick("Исходное", "Original")
                    : VibeGramStrings.pick("Правка #" + i, "Edit #" + i);
            sb.append(label)
                    .append(" · ")
                    .append(fmt.format(new Date(e.editedAt)))
                    .append('\n')
                    .append(e.text);
        }
        VibeGramDialogs.showConfirm(
                activity,
                VibeGramStrings.pick("Версии сообщения", "Message versions"),
                sb.toString(),
                VibeGramStrings.pick("OK", "OK"),
                VibeGramStrings.pick("Закрыть", "Close"),
                null
        );
    }

    private static void ensureUpdateFields() {
        if (updateFieldsReady) {
            return;
        }
        updateFieldsReady = true;
        newMsgField = findMessageField(CLS_UPDATE_NEW, "edithistory.newMsg");
        newChMsgField = findMessageField(CLS_UPDATE_NEW_CH, "edithistory.newChMsg");
        editMsgField = findMessageField(CLS_UPDATE_EDIT, "edithistory.editMsg");
        editChMsgField = findMessageField(CLS_UPDATE_EDIT_CH, "edithistory.editChMsg");
    }

    private static Field findMessageField(String className, String tag) {
        try {
            Class<?> cls = Class.forName(className);
            Field f = cls.getField("message");
            f.setAccessible(true);
            return f;
        } catch (Throwable t) {
            VibeGramLog.warn(tag, t);
            return null;
        }
    }

    private static boolean ensureTlFields() {
        if (tlFieldsReady) {
            return tlMsgIdField != null && tlMsgTextField != null;
        }
        synchronized (VibeGramEditHistory.class) {
            if (tlFieldsReady) {
                return tlMsgIdField != null && tlMsgTextField != null;
            }
            try {
                Class<?> tlMsgCls = Class.forName("org.telegram.tgnet.TLRPC$Message");
                tlMsgIdField = getAccessibleField(tlMsgCls, "id");
                tlMsgTextField = getAccessibleField(tlMsgCls, "message");
                tlMsgDateField = getAccessibleField(tlMsgCls, "date");
                tlMsgEditDateField = getAccessibleField(tlMsgCls, "edit_date");
                tlMsgPeerField = getAccessibleField(tlMsgCls, "peer_id");
            } catch (Throwable t) {
                VibeGramLog.warn("edithistory.reflectTl", t);
            } finally {
                tlFieldsReady = true;
            }
        }
        return tlMsgIdField != null && tlMsgTextField != null;
    }

    private static boolean ensureUiFields(Object cell, Object messageObject) {
        if (uiFieldsReady) {
            return msgObjOwnerField != null
                    && cellTimeStringField != null
                    && cellTimeWidthField != null
                    && cellTimeTextWidthField != null;
        }
        synchronized (VibeGramEditHistory.class) {
            if (uiFieldsReady) {
                return msgObjOwnerField != null
                        && cellTimeStringField != null
                        && cellTimeWidthField != null
                        && cellTimeTextWidthField != null;
            }
            try {
                Field owner = messageObject.getClass().getDeclaredField("k");
                owner.setAccessible(true);
                msgObjOwnerField = owner;

                Class<?> cellCls = cell.getClass();
                cellTimeStringField = getDeclaredAccessibleField(cellCls, "T9");
                cellTimeWidthField = getDeclaredAccessibleField(cellCls, "P9");
                cellTimeTextWidthField = getDeclaredAccessibleField(cellCls, "Q9");

                try {
                    Class<?> themeCls = Class.forName("hjb");
                    themeTimePaintField = getDeclaredAccessibleField(themeCls, "T2");
                } catch (Throwable t) {
                    VibeGramLog.warn("edithistory.reflectThemePaint", t);
                }
            } catch (Throwable t) {
                VibeGramLog.warn("edithistory.reflectUi", t);
            } finally {
                uiFieldsReady = true;
            }
        }
        return msgObjOwnerField != null
                && cellTimeStringField != null
                && cellTimeWidthField != null
                && cellTimeTextWidthField != null;
    }

    private static void ensurePeerChannelField(Object peer) {
        if (peerChannelIdField != null) {
            return;
        }
        try {
            peerChannelIdField = getAccessibleField(peer.getClass(), "channel_id");
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.reflectPeerChannel", t);
        }
    }

    private static boolean ensureOwnerField(Object messageObject) {
        if (msgObjOwnerField != null) {
            return true;
        }
        try {
            Field owner = messageObject.getClass().getDeclaredField("k");
            owner.setAccessible(true);
            msgObjOwnerField = owner;
            return true;
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.reflectOwner", t);
            return false;
        }
    }

    private static Activity getChatActivity(Object chatActivity) {
        try {
            java.lang.reflect.Method m = chatGetActivityMethod;
            if (m == null) {
                m = chatActivity.getClass().getMethod("getParentActivity");
                chatGetActivityMethod = m;
            }
            Object result = m.invoke(chatActivity);
            return result instanceof Activity ? (Activity) result : null;
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.getActivity", t);
            return null;
        }
    }

    private static Field getChatSelectedField(Object chatActivity) {
        Field f = chatSelectedObjField;
        if (f != null) {
            return f;
        }
        try {
            f = chatActivity.getClass().getDeclaredField("v5");
            f.setAccessible(true);
            chatSelectedObjField = f;
            return f;
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.reflectSelected", t);
            return null;
        }
    }

    private static int findMenuInsertIndex(ArrayList items) {
        if (items == null) {
            return -1;
        }
        int size = items.size();
        for (int i = 0; i < size; i++) {
            Object raw = items.get(i);
            if (raw == null) {
                continue;
            }
            String text = raw.toString().toLowerCase(Locale.ROOT);
            if (text.contains("удал") || text.contains("delete")
                    || text.contains("пожал") || text.contains("report")) {
                return i;
            }
        }
        return size;
    }

    private static int resolveHistoryIcon(Object chatActivity) {
        if (cachedHistoryIconRes >= 0) {
            return cachedHistoryIconRes;
        }
        int resolved = 0;
        try {
            Activity activity = getChatActivity(chatActivity);
            if (activity != null && activity.getResources() != null) {
                String pkg = activity.getPackageName();
                String[] candidates = new String[] { "msg_log", "msg_edit", "msg_info" };
                for (int i = 0; i < candidates.length; i++) {
                    int id = activity.getResources().getIdentifier(candidates[i], "drawable", pkg);
                    if (id != 0) {
                        resolved = id;
                        break;
                    }
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("edithistory.resolveIcon", t);
        }
        cachedHistoryIconRes = resolved;
        return resolved;
    }

    private static Field getAccessibleField(Class<?> cls, String name) throws NoSuchFieldException {
        Field f = cls.getField(name);
        f.setAccessible(true);
        return f;
    }

    private static Field getDeclaredAccessibleField(Class<?> cls, String name)
            throws NoSuchFieldException {
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    @Override
    public void onToggle(Context context, boolean newValue) {
        enabled = newValue;
        if (!newValue && keepAlive) {
            keepAlive = false;
            VibeGramSettingsStore.setBoolean(context, PREF_KEEP_ALIVE_KEY, false);
            VibeGramKeepAliveService.stop(context);
        }
    }

    @Override
    public void onReset(Context context) {
        enabled = DEFAULT_ENABLED;
        keepAlive = DEFAULT_KEEP_ALIVE;
        VibeGramKeepAliveService.stop(context);
        VibeGramEditHistoryStore.clearAll(context);
    }

    @Override
    public void onSettingsImported(Context context) {
        enabled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
        keepAlive = enabled && VibeGramSettingsStore.getBoolean(
                context,
                PREF_KEEP_ALIVE_KEY,
                DEFAULT_KEEP_ALIVE
        );
        if (!enabled) {
            VibeGramSettingsStore.setBoolean(context, PREF_KEEP_ALIVE_KEY, false);
        }
        if (keepAlive) {
            VibeGramKeepAliveService.start(context);
        } else {
            VibeGramKeepAliveService.stop(context);
        }
    }

    @Override
    public void appendDiagnostics(Context context, StringBuilder sb) {
        boolean val = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
        sb.append('\n')
                .append("edit_history: ")
                .append(VibeGramDiagnostics.onOff(val))
                .append(" (edited=")
                .append(VibeGramEditHistoryStore.getEditedMessageCount())
                .append(')');
    }
}
