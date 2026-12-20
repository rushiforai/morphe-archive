/*
 * Opt-in RAM-only NotificationListenerService for Bangla Smart Reply context (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.service.notification.*;
import java.text.Normalizer;
import java.util.*;

/** Captures latest safe incoming notification text strictly in RAM when explicitly opted in. */
public final class RamblerBanglaNotificationListenerService extends NotificationListenerService {
    static final int MAX_PACKAGES = 8;
    static final long TTL_MS = 10L * 60_000L;
    private static final long MAX_FUTURE_SKEW_MS = 60_000L;
    private static final String SECURE_ENABLED_LISTENERS = "enabled_notification_listeners";

    private static final String[] SENSITIVE_SUBSTRINGS = {
            "bkash", "nagad", "upay", "mcash", "ucash", "surecash", "nexuspay", "cellfin", "citytouch",
            "skybanking", "sonali", "dutchbangla", "okwallet", "stpay", "mycash", "telecash", "trustaxiata",
            "islami", "bank", "fintech", "paypal", "venmo", "cashapp", "wallet", "googlepay", "gpay",
            "applepay", "samsungpay", "paytm", "phonepe", "stripe", "revolut", "binance", "coinbase",
            "metamask", "crypto", "creditcard", "authenticator", "authy", "duomobile", "bitwarden",
            "1password", "onepassword", "keepass", "lastpass", "dashlane", "enpass", "nordpass",
            "protonpass", "roboform", "keeper", "passkey", "password", "keyguard", "lockscreen",
            "systemui", "packageinstaller", "permissioncontroller", "biometric", "keychain", "credential",
            "fido", "konasl", "paisa"
    };
    private static final Set<String> SENSITIVE_SEGMENTS = Set.of(
            "pay", "tap", "atm", "otp", "totp", "2fa", "mfa", "auth", "pin", "cvv", "upi", "mfs",
            "scb", "hsbc", "citi", "amex", "chase", "wise", "dbbl", "ibbl", "brac", "ebl", "astha",
            "rocket", "zelle", "settings"
    );
    private static final Set<String> REDACTED_PLACEHOLDERS = Set.of(
            "sensitive notification content hidden",
            "sensitive content hidden",
            "contents hidden",
            "content hidden",
            "notification content hidden"
    );

    private static final class CachedMessage {
        final String text;
        final long timestampMs;
        CachedMessage(String text, long timestampMs) { this.text = text; this.timestampMs = timestampMs; }
    }

    private static final Object CACHE_LOCK = new Object();
    private static final LinkedHashMap<String, CachedMessage> CACHE = new LinkedHashMap<>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, CachedMessage> eldest) {
            return size() > MAX_PACKAGES;
        }
    };

    private BroadcastReceiver screenOffReceiver;

    @Override public void onCreate() {
        super.onCreate();
        registerScreenOffReceiver();
    }

    @Override public void onListenerConnected() {
        super.onListenerConnected();
        registerScreenOffReceiver();
        if (!RamblerBanglaAiSettings.readNotificationContextEnabled(this)) clearAll();
    }

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null) return;
        if (RamblerTextPipeline.isManualIncognitoActive() || !RamblerBanglaAiSettings.readNotificationContextEnabled(this)) {
            clearAll();
            return;
        }
        Notification n = sbn.getNotification();
        if (n == null) return;
        boolean ongoing = (n.flags & Notification.FLAG_ONGOING_EVENT) != 0;
        boolean groupSummary = (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0;
        if (ongoing || groupSummary) return;
        CharSequence extracted = extractLatestIncomingText(n);
        if (extracted == null || extracted.length() == 0) return;
        handleNotificationRecord(this, sbn.getPackageName(), false, false, extracted, System.currentTimeMillis());
    }

    @Override public void onListenerDisconnected() {
        clearAll();
        super.onListenerDisconnected();
    }

    @Override public void onDestroy() {
        unregisterScreenOffReceiver();
        clearAll();
        super.onDestroy();
    }

    /** Returns the latest safe cached incoming notification for {@code targetPkg}, or {@code ""}. */
    public static String getRecentIncomingMessage(Context ctx, String targetPkg) {
        return getRecentIncomingMessage(ctx, targetPkg, System.currentTimeMillis());
    }

    static String getRecentIncomingMessage(Context ctx, String targetPkg, long nowMs) {
        if (ctx == null || RamblerTextPipeline.isManualIncognitoActive()) return "";
        if (!RamblerBanglaAiSettings.readNotificationContextEnabled(ctx)) {
            clearAll();
            return "";
        }
        String normPkg = normalizePackage(targetPkg);
        if (normPkg.isEmpty() || isOwnPackage(ctx, normPkg) || isSensitivePackage(normPkg)) return "";
        synchronized (CACHE_LOCK) {
            CachedMessage entry = CACHE.get(normPkg);
            if (entry == null) return "";
            long age = nowMs - entry.timestampMs;
            if (age > TTL_MS || age < -MAX_FUTURE_SKEW_MS) {
                CACHE.remove(normPkg);
                return "";
            }
            return entry.text;
        }
    }

    /** Checks whether Android's Notification Listener permission is enabled for this service. */
    public static boolean isSystemPermissionGranted(Context ctx) {
        if (ctx == null) return false;
        try {
            ContentResolver cr = ctx.getContentResolver();
            if (cr == null) return false;
            String flat = Settings.Secure.getString(cr, SECURE_ENABLED_LISTENERS);
            return isComponentListed(flat, ctx.getPackageName(), RamblerBanglaNotificationListenerService.class.getName());
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Clears all cached notification context from RAM immediately. */
    public static void clearAll() {
        synchronized (CACHE_LOCK) { CACHE.clear(); }
    }

    /** Shared filter & RAM-cache insertion entrypoint used by {@link #onNotificationPosted} and unit tests. */
    static boolean handleNotificationRecord(Context ctx, String pkg, boolean ongoing, boolean groupSummary, CharSequence rawText, long nowMs) {
        if (ctx == null || ongoing || groupSummary || RamblerTextPipeline.isManualIncognitoActive()) return false;
        if (!RamblerBanglaAiSettings.readNotificationContextEnabled(ctx)) {
            clearAll();
            return false;
        }
        String normPkg = normalizePackage(pkg);
        if (normPkg.isEmpty() || isOwnPackage(ctx, normPkg) || isSensitivePackage(normPkg)) return false;
        if (rawText == null) return false;
        String trimmed = Normalizer.normalize(rawText.toString().trim(), Normalizer.Form.NFC);
        if (trimmed.isEmpty() || isRedactedPlaceholder(trimmed) || !RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate(trimmed)) return false;
        synchronized (CACHE_LOCK) {
            CACHE.put(normPkg, new CachedMessage(trimmed, nowMs));
            while (CACHE.size() > MAX_PACKAGES) {
                Iterator<String> it = CACHE.keySet().iterator();
                if (!it.hasNext()) break;
                it.next();
                it.remove();
            }
        }
        return true;
    }

    static boolean isRedactedPlaceholder(String text) {
        if (text == null) return false;
        String norm = text.trim().toLowerCase(Locale.US);
        while (norm.endsWith(".")) norm = norm.substring(0, norm.length() - 1).trim();
        return REDACTED_PLACEHOLDERS.contains(norm);
    }

    /** Denylist covering banking, MFS, payment wallets, authenticators, password managers, and system/security apps. */
    static boolean isSensitivePackage(String pkg) {
        String norm = normalizePackage(pkg);
        if (norm.isEmpty()) return true;
        for (String sub : SENSITIVE_SUBSTRINGS) {
            if (norm.contains(sub)) return true;
        }
        int start = 0, len = norm.length();
        for (int i = 0; i <= len; i++) {
            char c = i < len ? norm.charAt(i) : '.';
            if (c == '.' || c == '_' || c == '-') {
                if (i > start && SENSITIVE_SEGMENTS.contains(norm.substring(start, i))) return true;
                start = i + 1;
            }
        }
        return false;
    }

    static boolean isComponentListed(String flatList, String pkgName, String serviceClassName) {
        if (flatList == null || flatList.trim().isEmpty() || pkgName == null || serviceClassName == null) return false;
        for (String item : flatList.split(":")) {
            String trimmed = item.trim();
            if (trimmed.isEmpty()) continue;
            ComponentName cn = ComponentName.unflattenFromString(trimmed);
            if (cn != null && pkgName.equals(cn.getPackageName()) && serviceClassName.equals(cn.getClassName())) return true;
        }
        return false;
    }

    static boolean isOwnPackage(Context ctx, String normPkg) {
        String own = ctx == null ? null : ctx.getPackageName();
        return own != null && normPkg.equals(own.trim().toLowerCase(Locale.US));
    }

    static String normalizePackage(String pkg) {
        return pkg == null ? "" : pkg.trim().toLowerCase(Locale.US);
    }

    @SuppressWarnings("deprecation")
    private static CharSequence extractLatestIncomingText(Notification n) {
        Bundle extras = n.extras;
        if (extras == null) return null;
        Parcelable[] msgs = extras.getParcelableArray(Notification.EXTRA_MESSAGES);
        if (msgs != null && msgs.length > 0) {
            String selfKey = null, selfName = null;
            CharSequence selfDisplay = extras.getCharSequence(Notification.EXTRA_SELF_DISPLAY_NAME);
            if (selfDisplay != null && selfDisplay.length() > 0) selfName = selfDisplay.toString().trim();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Object userObj = extras.getParcelable(Notification.EXTRA_MESSAGING_PERSON);
                if (userObj instanceof Person user) {
                    if (user.getKey() != null && !user.getKey().trim().isEmpty()) selfKey = user.getKey().trim();
                    if (selfName == null && user.getName() != null && user.getName().length() > 0) selfName = user.getName().toString().trim();
                }
            }
            boolean sawMessageBundle = false;
            for (int i = msgs.length - 1; i >= 0; i--) {
                if (!(msgs[i] instanceof Bundle msg)) continue;
                sawMessageBundle = true;
                if (msg.getBoolean("is_self", false) || isMessageFromSelf(msg, selfKey, selfName)) continue;
                CharSequence text = msg.getCharSequence("text");
                if (text != null && text.toString().trim().length() > 0) return text;
            }
            if (sawMessageBundle) return null;
        }
        CharSequence bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (bigText != null && bigText.toString().trim().length() > 0) return bigText;
        return extras.getCharSequence(Notification.EXTRA_TEXT);
    }

    @SuppressWarnings("deprecation")
    private static boolean isMessageFromSelf(Bundle msg, String selfKey, String selfName) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Object senderObj = msg.getParcelable("sender_person");
            if (senderObj instanceof Person sender) {
                String key = sender.getKey();
                if (selfKey != null && key != null && selfKey.equals(key.trim())) return true;
                CharSequence name = sender.getName();
                if (selfName != null && name != null && selfName.equalsIgnoreCase(name.toString().trim())) return true;
                if (key == null && name == null) return false;
            }
        }
        if (selfName != null) {
            CharSequence sender = msg.getCharSequence("sender");
            if (sender != null && selfName.equalsIgnoreCase(sender.toString().trim())) return true;
        }
        return false;
    }

    private void registerScreenOffReceiver() {
        if (screenOffReceiver != null) return;
        BroadcastReceiver r = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                if (intent != null && Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) clearAll();
            }
        };
        try {
            IntentFilter f = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(r, f);
            screenOffReceiver = r;
        } catch (Throwable ignored) {}
    }

    private void unregisterScreenOffReceiver() {
        BroadcastReceiver r = screenOffReceiver;
        screenOffReceiver = null;
        if (r != null) try { unregisterReceiver(r); } catch (Throwable ignored) {}
    }
}
