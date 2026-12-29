import android.app.Activity;
import android.content.Context;
import android.text.TextPaint;
import android.text.TextUtils;
import app.vibegram.extension.settings.VibeGramDiagnostics;
import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramSettingItem;
import app.vibegram.extension.settings.VibeGramSettingsRegistry;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Runtime controller for Anti-Delete (keeps deleted messages in non-secret chats
 * and marks them with a trash icon inside Telegram's native message time string)
 * on Telegram Android 13.4.6 (build 74211).
 *
 * Registers under the shared Level-1 "Контент / Content" category (VibeGramChatsGroupScreen).
 * Default state is OFF (false). Secret Chats (negative message IDs) remain unaffected.
 */
public final class VibeGramAntiDelete implements
        VibeGramSettingItem.OnToggleListener,
        VibeGramSettingsRegistry.ResetListener,
        VibeGramSettingsRegistry.ReloadListener,
        VibeGramSettingsRegistry.DiagnosticProvider {
    public static final String PREF_KEY = "anti_delete_messages";
    private static final String ACTION_CLEAR_KEY = "anti_delete_clear_log";
    private static final boolean DEFAULT_ENABLED = false;
    private static final String DELETED_PREFIX = "\uD83D\uDDD1 ";

    private static final VibeGramAntiDelete INSTANCE = new VibeGramAntiDelete();

    private static final String CLS_UPDATE_DELETE =
            "org.telegram.tgnet.tl.TL_update$TL_updateDeleteMessages";
    private static final String CLS_UPDATE_DELETE_CHANNEL =
            "org.telegram.tgnet.tl.TL_update$TL_updateDeleteChannelMessages";

    private static volatile boolean initialized;
    private static volatile boolean enabled = DEFAULT_ENABLED;

    private static volatile boolean updateFieldsReady;
    private static volatile Field updateMessagesField;
    private static volatile Field updateChannelMessagesField;
    private static volatile Field updateChannelIdField;

    private static volatile boolean uiFieldsReady;
    private static volatile Field msgObjOwnerField;
    private static volatile Field tlMsgIdField;
    private static volatile Field tlMsgPeerField;
    private static volatile Field peerChannelIdField;
    private static volatile Field cellTimeStringField;
    private static volatile Field cellTimeWidthField;
    private static volatile Field cellTimeTextWidthField;
    private static volatile Field themeTimePaintField;

    private VibeGramAntiDelete() {
    }

    public static void init(Context context) {
        if (initialized) {
            return;
        }
        initialized = true;
        VibeGramLocale.install();
        enabled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
        VibeGramAntiDeleteStore.init(context);

        VibeGramSettingsRegistry.registerPatchModule("anti_delete");
        VibeGramSettingsRegistry.registerResetListener(INSTANCE);
        VibeGramSettingsRegistry.registerReloadListener(INSTANCE);
        VibeGramSettingsRegistry.registerDiagnosticProvider(INSTANCE);
        VibeGramSettingsRegistry.ensureChatsCategory();

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_deleted",
                30,
                VibeGramStrings.text("Удалённые сообщения", "Deleted messages"),
                VibeGramStrings.text(
                        "Сохраняет удалённые сообщения (ваши и собеседников) в обычных чатах и каналах и помечает их значком 🗑. Секретные чаты не затрагиваются.",
                        "Keeps deleted messages (both yours and others') in regular chats and channels and marks them with a 🗑 icon. Secret Chats are unaffected."
                ),
                VibeGramSettingItem.toggle(
                        PREF_KEY,
                        VibeGramStrings.text(
                                "Сохранять удалённые сообщения",
                                "Keep deleted messages"
                        ),
                        DEFAULT_ENABLED,
                        INSTANCE
                )
        );

        VibeGramSettingsRegistry.registerSectionItem(
                VibeGramSettingsRegistry.CATEGORY_CHATS,
                "vibegram_content_deleted",
                30,
                VibeGramStrings.text("Удалённые сообщения", "Deleted messages"),
                null,
                VibeGramSettingItem.action(
                        ACTION_CLEAR_KEY,
                        VibeGramStrings.text(
                                "Очистить журнал удалённых",
                                "Clear deleted log"
                        ),
                        new VibeGramSettingItem.ValueProvider() {
                            @Override
                            public CharSequence getValue(Context ctx) {
                                int count = VibeGramAntiDeleteStore.getCount();
                                return count > 0
                                        ? String.valueOf(count)
                                        : VibeGramStrings.pick("Пусто", "Empty");
                            }
                        },
                        new VibeGramSettingItem.VisibilityProvider() {
                            @Override
                            public boolean isVisible(Context ctx) {
                                return enabled || VibeGramAntiDeleteStore.getCount() > 0;
                            }
                        },
                        new VibeGramSettingItem.OnActionClickListener() {
                            @Override
                            public void onClick(final Context ctx, final Runnable refreshList) {
                                final int count = VibeGramAntiDeleteStore.getCount();
                                if (count <= 0) {
                                    return;
                                }
                                final Runnable performClear = new Runnable() {
                                    @Override
                                    public void run() {
                                        VibeGramAntiDeleteStore.clearAll(ctx);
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
                                                    "Очистить журнал удалённых?",
                                                    "Clear deleted log?"
                                            ),
                                            VibeGramStrings.pick(
                                                    "Метки 🗑 будут удалены со всех сообщений.",
                                                    "All 🗑 marks will be cleared from messages."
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
     * Called at the top of Lx87.Y3 (MessagesController.processUpdateArray).
     * Records incoming deleted message IDs and clears update.messages so pts still advances.
     */
    @SuppressWarnings("unchecked")
    public static void filterIncomingUpdates(ArrayList<?> updates) {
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
                if (CLS_UPDATE_DELETE.equals(clsName) && updateMessagesField != null) {
                    ArrayList<Integer> mids = (ArrayList<Integer>) updateMessagesField.get(upd);
                    if (mids != null && !mids.isEmpty()) {
                        recordAndFilterIds(0L, mids);
                    }
                } else if (CLS_UPDATE_DELETE_CHANNEL.equals(clsName)
                        && updateChannelMessagesField != null
                        && updateChannelIdField != null) {
                    long channelId = updateChannelIdField.getLong(upd);
                    ArrayList<Integer> mids =
                            (ArrayList<Integer>) updateChannelMessagesField.get(upd);
                    if (channelId > 0L && mids != null && !mids.isEmpty()) {
                        recordAndFilterIds(channelId, mids);
                    }
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.filterIncoming", t);
        }
    }

    /**
     * Called at the top of Lnb7.R0 (MessagesStorage.markMessagesAsDeletedInternal).
     * Records positive message IDs (skipping Secret Chats / local negative IDs) and removes
     * them from the deletion list. Messages already marked as deleted (🗑) are allowed to be
     * removed when the user explicitly deletes them again.
     * Returns true if nothing remains to delete.
     */
    @SuppressWarnings("unchecked")
    public static boolean shouldSkipLocalDelete(int mode, long channelId, ArrayList<?> mids) {
        if (!enabled || mids == null || mids.isEmpty()) {
            return false;
        }
        try {
            ArrayList<Integer> intMids = (ArrayList<Integer>) mids;
            if (mode != 0) {
                // Local-only delete: clean up any preserved 🗑 markers being removed.
                removeAlreadyDeletedMarkers(channelId, intMids);
                return false;
            }
            recordAndFilterIds(channelId, intMids, true);
            return intMids.isEmpty();
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.shouldSkipLocal", t);
            return false;
        }
    }

    /**
     * Called in Lx87.Z before serializing/sending TL_channels_deleteMessages.
     * Strips message IDs that were already deleted by the sender and preserved locally
     * so Telegram's server does not reject the RPC with MESSAGE_ID_INVALID.
     * Returns true if no IDs remain to send to the server.
     */
    @SuppressWarnings("unchecked")
    public static boolean prepareServerDeleteChannel(Object req) {
        if (!enabled || req == null) {
            return false;
        }
        try {
            Field idField = req.getClass().getField("id");
            ArrayList<Integer> ids = (ArrayList<Integer>) idField.get(req);
            if (ids == null || ids.isEmpty()) {
                return false;
            }
            long channelId = 0L;
            try {
                Field chField = req.getClass().getField("channel");
                Object inputChannel = chField.get(req);
                if (inputChannel != null) {
                    Field cidField = inputChannel.getClass().getField("channel_id");
                    channelId = cidField.getLong(inputChannel);
                }
            } catch (Throwable t) {
                VibeGramLog.warn("antidelete.serverDeleteChannelId", t);
            }
            return stripAlreadyDeletedForServer(channelId, ids);
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.prepareServerDeleteChannel", t);
            return false;
        }
    }

    /**
     * Called in Lx87.Z before serializing/sending TL_messages_deleteMessages.
     * Strips message IDs that were already deleted by the sender and preserved locally
     * so Telegram's server does not reject the RPC with MESSAGE_ID_INVALID.
     * Returns true if no IDs remain to send to the server.
     */
    @SuppressWarnings("unchecked")
    public static boolean prepareServerDeleteMessages(Object req) {
        if (!enabled || req == null) {
            return false;
        }
        try {
            Field idField = req.getClass().getField("id");
            ArrayList<Integer> ids = (ArrayList<Integer>) idField.get(req);
            if (ids == null || ids.isEmpty()) {
                return false;
            }
            return stripAlreadyDeletedForServer(0L, ids);
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.prepareServerDeleteMessages", t);
            return false;
        }
    }

    private static boolean stripAlreadyDeletedForServer(long channelId, ArrayList<Integer> ids) {
        List<Integer> stripped = null;
        Iterator<Integer> it = ids.iterator();
        while (it.hasNext()) {
            Integer idObj = it.next();
            if (idObj != null && idObj.intValue() > 0
                    && VibeGramAntiDeleteStore.isDeleted(channelId, idObj.intValue())) {
                if (stripped == null) {
                    stripped = new ArrayList<Integer>();
                }
                stripped.add(idObj);
                it.remove();
            }
        }
        if (stripped != null && !stripped.isEmpty()) {
            VibeGramAntiDeleteStore.removeDeleted(channelId, stripped);
        }
        return ids.isEmpty();
    }

    private static void removeAlreadyDeletedMarkers(long channelId, ArrayList<Integer> mids) {
        List<Integer> toRemove = null;
        for (int i = 0; i < mids.size(); i++) {
            Integer idObj = mids.get(i);
            if (idObj != null && idObj.intValue() > 0
                    && VibeGramAntiDeleteStore.isDeleted(channelId, idObj.intValue())) {
                if (toRemove == null) {
                    toRemove = new ArrayList<Integer>();
                }
                toRemove.add(idObj);
            }
        }
        if (toRemove != null && !toRemove.isEmpty()) {
            VibeGramAntiDeleteStore.removeDeleted(channelId, toRemove);
        }
    }

    /**
     * Called before return-void in Lf92.X2 (ChatMessageCell.measureTime).
     * Prepends a trash icon to the message time string using Telegram's own theme TextPaint.
     */
    public static void decorateTimeString(Object cell, Object messageObject) {
        if (!enabled || cell == null || messageObject == null) {
            return;
        }
        try {
            if (!ensureUiFields(cell, messageObject)) {
                return;
            }
            Object tlMsg = msgObjOwnerField.get(messageObject);
            if (tlMsg == null) {
                return;
            }
            int msgId = tlMsgIdField.getInt(tlMsg);
            if (msgId <= 0) {
                return;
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
            if (!VibeGramAntiDeleteStore.isDeleted(channelId, msgId)) {
                return;
            }
            CharSequence current = (CharSequence) cellTimeStringField.get(cell);
            if (current == null || current.length() == 0) {
                return;
            }
            String currentStr = current.toString();
            if (currentStr.startsWith(DELETED_PREFIX)) {
                return;
            }
            CharSequence updated = TextUtils.concat(DELETED_PREFIX, current);
            cellTimeStringField.set(cell, updated);

            int extraWidth = 0;
            if (themeTimePaintField != null) {
                TextPaint paint = (TextPaint) themeTimePaintField.get(null);
                if (paint != null) {
                    extraWidth = (int) Math.ceil(paint.measureText(DELETED_PREFIX));
                }
            }
            if (extraWidth > 0) {
                cellTimeWidthField.setInt(cell, cellTimeWidthField.getInt(cell) + extraWidth);
                cellTimeTextWidthField.setInt(
                        cell,
                        cellTimeTextWidthField.getInt(cell) + extraWidth
                );
            }
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.decorateTime", t);
        }
    }

    private static void recordAndFilterIds(long channelId, ArrayList<Integer> mids) {
        recordAndFilterIds(channelId, mids, false);
    }

    private static void recordAndFilterIds(
            long channelId,
            ArrayList<Integer> mids,
            boolean allowAlreadyDeleted
    ) {
        List<Integer> kept = null;
        List<Integer> removed = null;
        Iterator<Integer> it = mids.iterator();
        while (it.hasNext()) {
            Integer idObj = it.next();
            if (idObj != null && idObj.intValue() > 0) {
                if (allowAlreadyDeleted
                        && VibeGramAntiDeleteStore.isDeleted(channelId, idObj.intValue())) {
                    if (removed == null) {
                        removed = new ArrayList<Integer>();
                    }
                    removed.add(idObj);
                    continue;
                }
                if (kept == null) {
                    kept = new ArrayList<Integer>();
                }
                kept.add(idObj);
                it.remove();
            }
        }
        if (removed != null && !removed.isEmpty()) {
            VibeGramAntiDeleteStore.removeDeleted(channelId, removed);
        }
        if (kept != null && !kept.isEmpty()) {
            VibeGramAntiDeleteStore.recordDeleted(channelId, kept);
        }
    }

    private static void ensureUpdateFields() {
        if (updateFieldsReady) {
            return;
        }
        updateFieldsReady = true;
        try {
            Class<?> delCls = Class.forName(CLS_UPDATE_DELETE);
            Field f = delCls.getField("messages");
            f.setAccessible(true);
            updateMessagesField = f;
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.reflectUpdateDelete", t);
        }
        try {
            Class<?> delChCls = Class.forName(CLS_UPDATE_DELETE_CHANNEL);
            Field fm = delChCls.getField("messages");
            fm.setAccessible(true);
            updateChannelMessagesField = fm;
            Field fc = delChCls.getField("channel_id");
            fc.setAccessible(true);
            updateChannelIdField = fc;
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.reflectUpdateDeleteChannel", t);
        }
    }

    private static boolean ensureUiFields(Object cell, Object messageObject) {
        if (uiFieldsReady) {
            return msgObjOwnerField != null
                    && tlMsgIdField != null
                    && cellTimeStringField != null
                    && cellTimeWidthField != null
                    && cellTimeTextWidthField != null;
        }
        synchronized (VibeGramAntiDelete.class) {
            if (uiFieldsReady) {
                return msgObjOwnerField != null
                        && tlMsgIdField != null
                        && cellTimeStringField != null
                        && cellTimeWidthField != null
                        && cellTimeTextWidthField != null;
            }
            try {
                Field owner = messageObject.getClass().getDeclaredField("k");
                owner.setAccessible(true);
                msgObjOwnerField = owner;

                Class<?> tlMsgCls = Class.forName("org.telegram.tgnet.TLRPC$Message");
                Field idF = tlMsgCls.getField("id");
                idF.setAccessible(true);
                tlMsgIdField = idF;
                Field peerF = tlMsgCls.getField("peer_id");
                peerF.setAccessible(true);
                tlMsgPeerField = peerF;

                Class<?> cellCls = cell.getClass();
                Field t9 = cellCls.getDeclaredField("T9");
                t9.setAccessible(true);
                cellTimeStringField = t9;
                Field p9 = cellCls.getDeclaredField("P9");
                p9.setAccessible(true);
                cellTimeWidthField = p9;
                Field q9 = cellCls.getDeclaredField("Q9");
                q9.setAccessible(true);
                cellTimeTextWidthField = q9;

                try {
                    Class<?> themeCls = Class.forName("hjb");
                    Field t2 = themeCls.getDeclaredField("T2");
                    t2.setAccessible(true);
                    themeTimePaintField = t2;
                } catch (Throwable t) {
                    VibeGramLog.warn("antidelete.reflectThemePaint", t);
                }
            } catch (Throwable t) {
                VibeGramLog.warn("antidelete.reflectUi", t);
            } finally {
                uiFieldsReady = true;
            }
        }
        return msgObjOwnerField != null
                && tlMsgIdField != null
                && cellTimeStringField != null
                && cellTimeWidthField != null
                && cellTimeTextWidthField != null;
    }

    private static void ensurePeerChannelField(Object peer) {
        if (peerChannelIdField != null) {
            return;
        }
        try {
            Field f = peer.getClass().getField("channel_id");
            f.setAccessible(true);
            peerChannelIdField = f;
        } catch (Throwable t) {
            VibeGramLog.warn("antidelete.reflectPeerChannel", t);
        }
    }

    @Override
    public void onToggle(Context context, boolean newValue) {
        enabled = newValue;
    }

    @Override
    public void onReset(Context context) {
        enabled = DEFAULT_ENABLED;
        VibeGramAntiDeleteStore.clearAll(context);
    }

    @Override
    public void onSettingsImported(Context context) {
        enabled = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
    }

    @Override
    public void appendDiagnostics(Context context, StringBuilder sb) {
        boolean val = VibeGramSettingsStore.getBoolean(context, PREF_KEY, DEFAULT_ENABLED);
        sb.append('\n')
                .append("anti_delete: ")
                .append(VibeGramDiagnostics.onOff(val))
                .append(" (count=")
                .append(VibeGramAntiDeleteStore.getCount())
                .append(')');
    }
}
