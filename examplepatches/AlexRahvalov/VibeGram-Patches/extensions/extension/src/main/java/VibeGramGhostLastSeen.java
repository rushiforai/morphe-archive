import android.content.Context;
import app.vibegram.extension.settings.VibeGramLog;
import app.vibegram.extension.settings.VibeGramSettingsStore;
import app.vibegram.extension.settings.VibeGramStrings;
import java.lang.reflect.Field;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

/**
 * Online/offline presence and local last-seen status helper for Ghost Mode
 * on Telegram Android 13.4.6 (build 74211).
 */
final class VibeGramGhostLastSeen {
    static final String KEY_LAST_OFFLINE_SEC = "ghost_last_offline_sec";
    private static final int MAX_ACCOUNTS = 4;

    private static volatile int lastOfflineSec = 0;
    private static volatile Field mcStatusSettingField;
    private static volatile Field mcStatusSentField;
    private static volatile Field mcLastStatusTimeField;
    private static volatile Field mcStatusRequestField;

    private VibeGramGhostLastSeen() {
    }

    static void loadRecordedOffline(Context context) {
        lastOfflineSec = VibeGramSettingsStore.getInt(context, KEY_LAST_OFFLINE_SEC, 0);
    }

    static void resetInMemory() {
        lastOfflineSec = 0;
    }

    static void recordOfflineNow(Context ctx, Context fallbackCtx) {
        int account = 0;
        try {
            int selected = a6c.t0;
            if (selected >= 0 && selected < MAX_ACCOUNTS) {
                account = selected;
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.recordOfflineAccount", t);
        }
        int now = getServerTimeSec(account);
        lastOfflineSec = now;
        Context target = ctx != null ? ctx : fallbackCtx;
        VibeGramSettingsStore.setInt(target, KEY_LAST_OFFLINE_SEC, now);
    }

    static void clearOfflineTimestamp(Context ctx, Context fallbackCtx) {
        lastOfflineSec = 0;
        Context target = ctx != null ? ctx : fallbackCtx;
        VibeGramSettingsStore.setInt(target, KEY_LAST_OFFLINE_SEC, 0);
    }

    static void pushOfflineNow() {
        for (int account = 0; account < MAX_ACCOUNTS; account++) {
            try {
                if (!isAccountLoggedIn(account)) {
                    continue;
                }
                ConnectionsManager cm = ConnectionsManager.getInstance(account);
                if (cm == null) {
                    continue;
                }
                TL_account.updateStatus req = new TL_account.updateStatus();
                req.offline = true;
                cm.sendRequest(req, null);
            } catch (Throwable t) {
                VibeGramLog.warn("ghost.pushOffline", t);
            }
        }
    }

    /**
     * Restores normal Telegram online presence immediately when Ghost Mode (or Hide Online)
     * is disabled: resets MessagesController's cached status state (G2/H2/E2/F2) so periodic
     * heartbeats resume cleanly, and pushes TL_account.updateStatus(offline=false).
     */
    static void pushOnlineNow() {
        for (int account = 0; account < MAX_ACCOUNTS; account++) {
            try {
                if (!isAccountLoggedIn(account)) {
                    continue;
                }
                resetMessagesControllerStatusState(account);
                ConnectionsManager cm = ConnectionsManager.getInstance(account);
                if (cm == null) {
                    continue;
                }
                TL_account.updateStatus req = new TL_account.updateStatus();
                req.offline = false;
                cm.sendRequest(req, null);
            } catch (Throwable t) {
                VibeGramLog.warn("ghost.pushOnline", t);
            }
        }
    }

    static String formatLocalLastSeen(int account, TLRPC.User user, Context fallbackCtx) {
        int now = getServerTimeSec(account);
        TLRPC.User selfUser = user;
        if (selfUser == null) {
            try {
                a6c userConfig = a6c.h(account);
                if (userConfig != null) {
                    long selfId = userConfig.e();
                    if (selfId > 0L) {
                        x87 controller = x87.s1(account);
                        if (controller != null) {
                            selfUser = controller.X1(Long.valueOf(selfId));
                        }
                    }
                }
            } catch (Throwable t) {
                VibeGramLog.warn("ghost.resolveSelfUser", t);
            }
        }

        int ts = 0;
        if (selfUser != null && selfUser.status != null) {
            int expires = selfUser.status.expires;
            if (expires > 0 && expires <= now) {
                ts = expires;
            }
        }
        if (ts <= 0) {
            int recorded = lastOfflineSec;
            if (recorded > 0 && recorded <= now) {
                ts = recorded;
            } else {
                ts = now;
                lastOfflineSec = now;
                VibeGramSettingsStore.setInt(fallbackCtx, KEY_LAST_OFFLINE_SEC, now);
            }
        }

        try {
            String formatted = n76.w((long) ts, null);
            if (formatted != null && formatted.length() > 0) {
                return formatted;
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.formatDateOnline", t);
        }
        VibeGramLocale.install();
        return VibeGramStrings.pick("был(а) недавно", "last seen recently");
    }

    static String overrideLocalProfileOnline(Context fallbackCtx) {
        try {
            int account = a6c.t0;
            if (account < 0 || account >= MAX_ACCOUNTS) {
                account = 0;
            }
            String formatted = formatLocalLastSeen(account, null, fallbackCtx);
            if (formatted != null && formatted.length() > 0) {
                return formatted;
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.overrideLocalProfileOnline", t);
        }
        VibeGramLocale.install();
        return VibeGramStrings.pick("был(а) недавно", "last seen recently");
    }

    private static int getServerTimeSec(int account) {
        try {
            ConnectionsManager cm = ConnectionsManager.getInstance(account);
            if (cm != null) {
                int t = cm.getCurrentTime();
                if (t > 0) {
                    return t;
                }
            }
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.getServerTime", t);
        }
        return (int) (System.currentTimeMillis() / 1000L);
    }

    private static boolean isAccountLoggedIn(int account) {
        try {
            a6c userConfig = a6c.h(account);
            return userConfig != null && userConfig.e() > 0L;
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.isAccountLoggedIn", t);
            return account == 0;
        }
    }

    private static void resetMessagesControllerStatusState(int account) {
        try {
            x87 controller = x87.s1(account);
            if (controller == null) {
                return;
            }
            Field fSetting = mcStatusSettingField;
            if (fSetting == null) {
                fSetting = x87.class.getDeclaredField("G2");
                fSetting.setAccessible(true);
                mcStatusSettingField = fSetting;
            }
            Field fSent = mcStatusSentField;
            if (fSent == null) {
                fSent = x87.class.getDeclaredField("H2");
                fSent.setAccessible(true);
                mcStatusSentField = fSent;
            }
            Field fTime = mcLastStatusTimeField;
            if (fTime == null) {
                fTime = x87.class.getDeclaredField("E2");
                fTime.setAccessible(true);
                mcLastStatusTimeField = fTime;
            }
            Field fReq = mcStatusRequestField;
            if (fReq == null) {
                fReq = x87.class.getDeclaredField("F2");
                fReq.setAccessible(true);
                mcStatusRequestField = fReq;
            }
            fSetting.setByte(controller, (byte) 0);
            fSent.setBoolean(controller, false);
            fTime.setLong(controller, 0L);
            fReq.setInt(controller, 0);
        } catch (Throwable t) {
            VibeGramLog.warn("ghost.resetStatusState", t);
        }
    }
}
