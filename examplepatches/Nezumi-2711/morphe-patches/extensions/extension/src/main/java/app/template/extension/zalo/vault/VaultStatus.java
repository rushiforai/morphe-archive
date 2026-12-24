package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.format.DateUtils;

import java.text.NumberFormat;
import java.util.Locale;

/** What Chat File Keeper has done and whether it needs anything, for the settings row and {@link VaultDashboard}. */
final class VaultStatus {
    enum State { INCOMPATIBLE, NOT_SET_UP, ERROR, WORKING, OFFLINE, WAITING_FOR_WIFI, FIRST_RUN, OVERDUE, PENDING, OK }

    /** What a waiting file is waiting for. */
    enum Waiting { ZALO, NETWORK, RETRY, UPLOAD }

    private static final long HOUR = 60L * 60 * 1000;

    boolean broken;
    boolean setUp;
    boolean online;
    boolean wifi;
    boolean wifiOnly;
    boolean backfilling;
    boolean restoring;
    /** Uploaded by this install; files from an earlier one are in the vault but not counted. */
    long files;
    long fileBytes;
    long pending;
    /** {@link #pending} split by {@link Waiting}, by ordinal. */
    final long[] waiting = new long[Waiting.values().length];
    long lost;
    long lastUpload;
    long backfillAt;
    int backfillAdded;
    String error;
    long errorAt;
    /** Whether message backup is on (and somebody is logged in). */
    boolean messagesOn;
    boolean messagesRunning;
    long messages;
    long messagesAt;
    /** Host and bucket; null when not set up. */
    String server;
    /** Of the bucket's listing, as in {@link VaultCatalog}. */
    long listedAt;
    boolean listing;
    String listError;

    /** Reads SQLite: not on the main thread. */
    static VaultStatus load(Context context) {
        VaultStatus status = new VaultStatus();
        SharedPreferences prefs = VaultConfig.prefs(context);
        VaultStore store = VaultServices.store();
        status.broken = prefs.getLong(VaultConfig.HOOK_FAILING_SINCE, 0) != 0 || ZVault.bridgeBroken();
        status.setUp = VaultServices.active();
        status.online = VaultServices.online(context);
        status.wifi = VaultServices.onWifi(context);
        status.wifiOnly = VaultConfig.wifiOnly(context);
        status.backfilling = VaultBackfill.running();
        status.restoring = TextRestore.running();
        status.files = store.uploadedCount();
        status.fileBytes = store.uploadedBytes();
        long now = System.currentTimeMillis();
        for (VaultStore.Item item : store.unfinished(Integer.MAX_VALUE)) {
            boolean blocked = !status.online || VaultWorker.waitsForWifi(item, status.wifi, status.wifiOnly, now);
            status.waiting[waitingFor(item, blocked, now).ordinal()]++;
            status.pending++;
        }
        status.lost = store.lostCount();
        status.lastUpload = prefs.getLong(VaultConfig.LAST_UPLOAD, 0);
        status.backfillAt = prefs.getLong(VaultConfig.BACKFILL_DONE_AT, 0);
        status.backfillAdded = prefs.getInt(VaultConfig.BACKFILL_ADDED, 0);
        status.error = prefs.getString(VaultConfig.LAST_ERROR, null);
        status.errorAt = prefs.getLong(VaultConfig.LAST_ERROR_AT, 0);
        TextBackup.Status text = TextBackup.status(context);
        if (text != null) {
            status.messagesOn = true;
            status.messagesRunning = text.running;
            status.messages = text.messages;
            status.messagesAt = text.finishedAt;
        }
        if (VaultConfig.hasCredentials(context)) {
            status.server = ZVaultSettings.hostOf(VaultConfig.endpoint(context)) + " · " + VaultConfig.bucket(context);
        }
        status.listedAt = VaultCatalog.listedAt(context);
        status.listing = VaultCatalog.refreshing();
        status.listError = VaultCatalog.error();
        return status;
    }

    static Waiting waitingFor(VaultStore.Item item, boolean blocked, long now) {
        // After a failed attempt the next one is later; a wait without one is for a download Zalo already runs.
        if (item.nextTry > now) return item.attempts > 0 ? Waiting.RETRY : Waiting.ZALO;
        if (blocked) return Waiting.NETWORK;
        return item.state == VaultStore.READY ? Waiting.UPLOAD : Waiting.ZALO;
    }

    /** The last error, unless a backup has worked since. With files waiting, only an upload proves that they can go. */
    boolean failing() {
        return error != null && errorAt > (pending > 0 ? lastUpload : lastBackup());
    }

    long lastBackup() {
        return Math.max(lastUpload, messagesAt);
    }

    State state(long now) {
        if (broken) return State.INCOMPATIBLE;
        if (!setUp) return State.NOT_SET_UP;
        if (messagesRunning || backfilling || restoring) return State.WORKING;
        if (failing()) return State.ERROR;
        if (pending > 0 || messagesOn && now - messagesAt > HOUR) {
            if (!online) return State.OFFLINE;
            if (wifiOnly && !wifi) return State.WAITING_FOR_WIFI;
        }
        if (messagesOn && messagesAt == 0) return State.FIRST_RUN;
        if (messagesOn && now - messagesAt > 24 * HOUR) return State.OVERDUE;
        return pending > 0 ? State.PENDING : State.OK;
    }

    static String title(State state, boolean vi) {
        switch (state) {
            case INCOMPATIBLE: return vi ? "Không tương thích" : "Not compatible";
            case NOT_SET_UP: return vi ? "Chưa thiết lập xong" : "Setup not finished";
            case ERROR: return vi ? "Sao lưu đang gặp lỗi" : "Backup is failing";
            case WORKING: return vi ? "Đang chạy…" : "Working…";
            case OFFLINE: return vi ? "Đang chờ mạng" : "Waiting for a connection";
            case WAITING_FOR_WIFI: return vi ? "Đang chờ Wi‑Fi" : "Waiting for Wi‑Fi";
            case FIRST_RUN: return vi ? "Sắp sao lưu tin nhắn lần đầu" : "First message backup is due";
            case OVERDUE: return vi ? "Lâu chưa sao lưu tin nhắn" : "Message backup is overdue";
            case PENDING: return vi ? "Còn tệp đang chờ" : "Files are waiting";
            default: return vi ? "Hoạt động bình thường" : "Everything is fine";
        }
    }

    /** What the state means and what the user can do about it. */
    String advice(State state, boolean vi) {
        switch (state) {
            case INCOMPATIBLE: return vi ? "Sao lưu không chạy được trên thiết bị này. Hãy gửi bug log."
                : "Backups cannot run on this device. Please send a bug log.";
            case NOT_SET_UP: return vi ? "Hãy nhập máy chủ và mật khẩu kho để bắt đầu sao lưu."
                : "Enter the server and the vault passphrase to start backing up.";
            case ERROR: return error + " · " + when(errorAt, vi);
            case WORKING: return restoring ? TextRestore.describe(vi)
                : messagesRunning ? (vi ? "Đang sao lưu tin nhắn" : "Backing up messages")
                : (vi ? "Đang tìm tệp bị sót" : "Looking for missed files");
            case OFFLINE: return vi ? "Sẽ tự tiếp tục khi có mạng." : "Continues by itself once you are online.";
            case WAITING_FOR_WIFI: return vi ? "Sẽ tự tiếp tục khi có Wi‑Fi." : "Continues by itself once you are on Wi‑Fi.";
            case FIRST_RUN: return vi ? "Sẽ tự chạy trong giây lát khi Zalo đang mở." : "Starts by itself shortly while Zalo is open.";
            case OVERDUE: return vi
                ? "Lần cuối " + when(messagesAt, true) + ". Hãy mở Zalo một lúc, và cho phép Zalo tự khởi chạy trong cài đặt điện thoại."
                : "Last run " + when(messagesAt, false) + ". Keep Zalo open for a moment, and allow it to auto-start in the phone's settings.";
            case PENDING: return vi ? "Các tệp này sẽ được tự động tải lên." : "They are uploaded automatically.";
            default: return lastBackup() == 0 ? (vi ? "Tệp mới sẽ được tự động sao lưu." : "New files are backed up automatically.")
                // The dashboard has the last times next to the counts.
                : "";
        }
    }

    /** The settings row: the state, then what the server holds, or what this phone uploaded before it was ever listed. */
    String summary(State state, VaultTotals server, boolean vi) {
        long count = server == null ? files : server.files;
        return title(state, vi) + '\n' + (server == null || server.bytes == 0 ? "" : ZVaultSettings.formatSize(server.bytes) + " · ")
            + VaultLabels.count(count, vi)
            + (messagesOn ? " · " + number(messages, vi) + (vi ? " tin nhắn" : messages == 1 ? " message" : " messages") : "");
    }

    static String when(long time, boolean vi) {
        return time > 0 ? DateUtils.getRelativeTimeSpanString(time).toString() : vi ? "chưa có" : "never";
    }

    static String number(long value, boolean vi) {
        return NumberFormat.getIntegerInstance(vi ? new Locale("vi") : Locale.US).format(value);
    }
}
