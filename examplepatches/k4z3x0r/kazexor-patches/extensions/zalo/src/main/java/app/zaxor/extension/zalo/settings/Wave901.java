/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.chat.ConfirmSendGuard;
import app.zaxor.extension.zalo.chat.MessageReminders;
import app.zaxor.extension.zalo.extras.ZaloRemoteConfig;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Shared Lab bindings. Only the patcher can supply installed capabilities. */
public final class Wave901 {
    private Wave901() {}
    static final ExecutorService io = Executors.newSingleThreadExecutor();
    static final Handler main = new Handler(Looper.getMainLooper());
    public static String applied() { return ""; }
    private static final Set<String> installed = new HashSet<>(Arrays.asList(applied().split(",")));
    public static boolean installed(String id) { return installed.contains(id); }
    static Context ctx() { return ZaloEnv.appContext(Patch.HIDDEN_ZALO_FEATURES); }
    static String account() { return ZaloEnv.currentAccount(Patch.HIDDEN_ZALO_FEATURES); }
    static String tr(String lang, String en, String vi) { return AuroraI18n.selectEnViOrTr(lang, en, vi); }
    static void note(Context c, String message) {
        if (c != null) main.post(() -> Toast.makeText(c, message, Toast.LENGTH_SHORT).show());
    }
    static Object call(Object host, String name, Class<?>[] types) {
        if (host == null) return null;
        try {
            Method m = ZaloReflectCache.findMethod(host.getClass(), name, types);
            return m == null ? null : m.invoke(host);
        } catch (ReflectiveOperationException | RuntimeException failure) { return null; }
    }
    static String conv(Object host) {
        Object id = call(host, ConfirmSendGuard.bakedConvIdMethodName(), new Class<?>[0]);
        return id instanceof String ? (String) id : null;
    }
    static EditText editor(Object host) {
        Object view = ZaloReflectCache.readField(host, ConfirmSendGuard.bakedViewFieldName());
        Object field = view == null ? null : ZaloReflectCache.readField(view, MessageReminders.bakedComposerEditTextField());
        return field instanceof EditText ? (EditText) field : null;
    }
    static boolean active(EditText e) { return e != null && e.isAttachedToWindow() && e.isShown() && e.hasWindowFocus(); }
    public static String profileHooks() { return ""; }
    private static String notificationToolsHooks() { return ""; }
    static boolean standaloneNotificationTools() { return "ready".equals(notificationToolsHooks()); }
    private static String highlightToolsHooks() { return ""; }
    public static boolean standaloneHighlightTools() { return "ready".equals(highlightToolsHooks()); }
    private static String conversationStyleHooks() { return ""; }
    static boolean standaloneConversationStyle() { return "ready".equals(conversationStyleHooks()); }
    static boolean available(String key) {
        if (DeviceTools.AUDIO.equals(key)) return DeviceTools.watchAudioApplied();
        if (LocalNotificationRules.isApplied() && LocalNotificationRules.supports(key)) return true;
        if (standaloneHighlightTools() && ConversationTools.isHighlightKey(key)) return true;
        if (standaloneConversationStyle()
                && (Studio.TINT_KEY.equals(key) || Studio.CONTRAST_KEY.equals(key))) return true;
        if (DeviceTools.AV.equals(key) || DeviceTools.COVER.equals(key)) return "ready".equals(profileHooks());
        if (standaloneNotificationTools()
                && (ConversationTools.GROUP.equals(key) || LocalPolicy.PRIVACY_HOURS.equals(key))) return true;
        if ((ZaloRemoteConfig.bakedCapabilities() & ZaloRemoteConfig.CAP_HIDDEN_LAB) == 0) return false;
        if (key.equals(ViewerSpeed.KEY)) return ViewerSpeed.available();
        if (key.equals("lab901d_ocr") || key.equals("lab901d_scripts"))
            return installed.contains("offline-chat-exporter") && !ArchiveTools.engine().isEmpty();
        return LabRequirements.supports(key, installed);
    }
    static boolean on(Context c, String key) {
        return c != null && available(key) && !ZaxorPrefs.isMasterPaused(c) && ZaxorPrefs.of(c).getBoolean(key, false);
    }
    static void row(LinearLayout box, Context c, SharedPreferences prefs, boolean dark, String lang,
            String key, String en, String vi, String noteEn, String noteVi) {
        if (available(key)) ZaxorSettingsPage.addLabSwitch(box, c, prefs, dark, lang, key, en, vi, noteEn, noteVi, "Lab");
    }
}
