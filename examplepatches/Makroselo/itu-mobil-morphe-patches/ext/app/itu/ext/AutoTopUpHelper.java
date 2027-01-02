package app.itu.ext;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.text.InputType;
import android.util.Base64;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public final class AutoTopUpHelper {
    private static final String PREFS_NAME = "itu_quick_rule";
    private static final String SECURE_PREFS_NAME = "itu_secure_login";
    private static final String SHORTCUTS_PREFS_NAME = "itu_portal_shortcuts";
    private static final String KEY_SHORTCUTS_LIST = "portal_shortcuts_v1";
    private static final String KEYSTORE_ALIAS = "itu_mobil_login_aes_v1";
    private static final String KEY_ENC_USER = "enc_u";
    private static final String KEY_ENC_PASS = "enc_p";
    private static final String KEY_LOGIN_ENABLED = "enabled";
    private static final String KEY_LAST_APP_USER = "last_app_user";
    private static final String KEY_THRESHOLD = "threshold";
    private static final String KEY_TARGET = "target";
    private static final String KEY_MEAL_PRICE = "meal_price";
    private static final String KEY_NOTIFY_LOW = "notify_low";
    private static final String KEY_NOTIFIED_LEVEL = "notified_level";
    private static final String KEY_NOTIF_PERM_ASKED = "notif_perm_asked";
    private static final String NOTIF_CHANNEL_ID = "itu_balance_alerts";
    private static final int NOTIF_ID_LOW_BAL = 4201;
    private static final int NOTIF_REQ_CODE = 9042;
    private static final String OVERLAY_TAG = "itu_quick_profile_overlay";
    private static final String HOME_BTN_TAG = "itu_home_fillup_btn";
    private static final String DRAWER_SUB_TAG = "itu_portal_sub_list";
    private static final String ADD_SC_SUB_TAG = "itu_add_sc_sub_list";
    private static final String HOME_PINNED_TAG = "itu_home_pinned_list";
    private static final String FINAL_ADD_BTN_TAG = "itu_final_add_all_btn";
    private static final int[] MULTIPLIERS = new int[]{1, 2, 10, 14};
    private static final long PENDING_TTL_MS = 60000L;
    private static final long AUTO_LOGIN_COOLDOWN_MS = 8000L;
    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr");
    private static final Set<String> ADD_SC_LABELS = new HashSet<String>(Arrays.asList(
            "itü webpage", "itu webpage", "itü web sayfası",
            "itü portal", "itu portal",
            "cafeteria", "yemekhane",
            "shuttle", "ring",
            "kepler öbs", "ninova",
            "radyo", "emergency", "acil durum",
            "weather forecast", "hava durumu",
            "maps", "haritalar",
            "library", "kütüphane",
            "webmail", "notifications", "bildirimler",
            "pharmacy", "eczane",
            "prospective student", "aday öğrenci",
            "services", "hizmetler",
            "profile", "profil"
    ));

    private static volatile String pendingAmount = null;
    private static volatile long pendingTimeMs = 0L;
    private static volatile String pendingPortalUrl = null;
    private static volatile long pendingPortalTimeMs = 0L;
    private static volatile String detectedLang = null;
    private static volatile Boolean detectedDarkMode = null;
    private static volatile long lastAutoLoginMs = 0L;
    private static volatile String lastCustomTabUrl = null;
    private static volatile double sessionFreshBalance = -1.0;
    private static volatile long lastCustomTabMs = 0L;

    private static final WeakHashMap<WebView, QuickTopUpBridge> BRIDGED_WEBVIEWS = new WeakHashMap<WebView, QuickTopUpBridge>();
    private static final WeakHashMap<Activity, OverlayHolder> ATTACHED_ACTIVITIES = new WeakHashMap<Activity, OverlayHolder>();

    private AutoTopUpHelper() {}

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static SharedPreferences securePrefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(SECURE_PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias(KEYSTORE_ALIAS)) {
            KeyStore.Entry entry = ks.getEntry(KEYSTORE_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build();
        kg.init(spec);
        return kg.generateKey();
    }

    private static String encryptText(String plain) {
        if (plain == null || plain.isEmpty()) return null;
        try {
            SecretKey key = getOrCreateKey();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] iv = cipher.getIV();
            byte[] ct = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] combined = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(ct, 0, combined, iv.length, ct.length);
            return Base64.encodeToString(combined, Base64.NO_WRAP);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String decryptText(String encoded) {
        if (encoded == null || encoded.isEmpty()) return "";
        try {
            byte[] combined = Base64.decode(encoded, Base64.NO_WRAP);
            if (combined.length <= 12) return "";
            SecretKey key = getOrCreateKey();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(128, combined, 0, 12);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            byte[] pt = cipher.doFinal(combined, 12, combined.length - 12);
            return new String(pt, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return "";
        }
    }

    public static boolean hasSavedLogin(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences sp = securePrefs(ctx);
        return sp.getBoolean(KEY_LOGIN_ENABLED, false)
                && sp.getString(KEY_ENC_USER, null) != null
                && sp.getString(KEY_ENC_PASS, null) != null;
    }

    public static void saveLogin(Context ctx, String user, String pass) {
        if (ctx == null || user == null || pass == null) return;
        String u = user.trim();
        if (u.isEmpty() || pass.isEmpty()) return;
        String eu = encryptText(u);
        String ep = encryptText(pass);
        if (eu == null || ep == null) return;
        securePrefs(ctx).edit()
                .putString(KEY_ENC_USER, eu)
                .putString(KEY_ENC_PASS, ep)
                .putBoolean(KEY_LOGIN_ENABLED, true)
                .apply();
    }

    public static String getSavedUser(Context ctx) {
        if (!hasSavedLogin(ctx)) return "";
        return decryptText(securePrefs(ctx).getString(KEY_ENC_USER, null));
    }

    public static String getSavedPass(Context ctx) {
        if (!hasSavedLogin(ctx)) return "";
        return decryptText(securePrefs(ctx).getString(KEY_ENC_PASS, null));
    }

    public static void clearSavedLogin(Context ctx, boolean clearCookies) {
        if (ctx == null) return;
        lastAutoLoginMs = 0L;
        securePrefs(ctx).edit()
                .remove(KEY_ENC_USER)
                .remove(KEY_ENC_PASS)
                .putBoolean(KEY_LOGIN_ENABLED, false)
                .apply();
        if (clearCookies) {
            try {
                CookieManager cm = CookieManager.getInstance();
                cm.removeAllCookies(null);
                cm.flush();
            } catch (Throwable t) {
                android.util.Log.w("ITU_PROF", "updateNow error", t);
            }
        }
    }

    public static boolean isPaymentGatewayUrl(String url) {
        if (url == null) return false;
        String low = url.toLowerCase(Locale.US);
        if (!low.startsWith("https://")) return false;
        if (low.contains(".itu.edu.tr")) return false;
        return low.contains("akbank")
                || low.contains("sanalpos")
                || low.contains("3dgate")
                || low.contains("est3d")
                || low.contains("3dsecure")
                || low.contains("guvenliodeme")
                || low.contains("bkm.com.tr")
                || low.contains("iyzico")
                || low.contains("paytr")
                || low.contains("parampos");
    }

    public static boolean openInCustomTab(Context ctx, String url) {
        if (ctx == null || url == null) return false;
        String u = url.trim();
        if (!u.startsWith("https://")) return false;
        long now = System.currentTimeMillis();
        if (u.equals(lastCustomTabUrl) && (now - lastCustomTabMs) < 2500L) {
            return false;
        }
        lastCustomTabUrl = u;
        lastCustomTabMs = now;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(u));
            Bundle extras = new Bundle();
            extras.putBinder("android.support.customtabs.extra.SESSION", null);
            intent.putExtras(extras);
            intent.putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", Color.parseColor("#002855"));
            intent.putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 1);
            intent.putExtra("android.support.customtabs.extra.ENABLE_URLBAR_HIDING", true);
            intent.putExtra("android.support.customtabs.extra.SHARE_MENU_ITEM", false);
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void onWebViewLoadUrl(WebView webView, String url) {
        onWebViewUrl(webView, url);
    }

    public static boolean isAllowedLoginUrl(String url) {
        if (url == null) return false;
        String low = url.toLowerCase(Locale.US);
        return low.startsWith("https://girisv3.itu.edu.tr/")
                || low.startsWith("https://webmail.itu.edu.tr/");
    }

    public static boolean isLogoutUrl(String url) {
        if (url == null) return false;
        String low = url.toLowerCase(Locale.US);
        return low.contains("/logout")
                || low.contains("/logoff")
                || low.contains("/signout")
                || low.contains("_task=logout")
                || low.contains("action=logout")
                || low.contains("/cikis");
    }

    public static boolean isDarkMode(Context ctx) {
        Boolean d = detectedDarkMode;
        if (d != null) return d;
        if (ctx != null) {
            try {
                int mask = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                return mask == Configuration.UI_MODE_NIGHT_YES;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static boolean isLightColor(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return (r * 299 + g * 587 + b * 114) > 140000;
    }

    private static int getEffectiveTextColor(TextView tv) {
        if (tv == null) return Color.BLACK;
        try {
            CharSequence cs = tv.getText();
            if (cs instanceof android.text.Spanned && cs.length() > 0) {
                android.text.style.ForegroundColorSpan[] spans =
                        ((android.text.Spanned) cs).getSpans(0, cs.length(), android.text.style.ForegroundColorSpan.class);
                if (spans != null && spans.length > 0) {
                    return spans[spans.length - 1].getForegroundColor();
                }
            }
        } catch (Throwable ignored) {
        }
        return tv.getCurrentTextColor();
    }

    private static void applyWebViewDarkMode(WebView webView, String url) {
        if (webView == null) return;
        try {
            boolean dark = isDarkMode(webView.getContext()) && !isPaymentGatewayUrl(url);
            WebSettings ws = webView.getSettings();
            if (Build.VERSION.SDK_INT >= 33) {
                ws.setAlgorithmicDarkeningAllowed(dark);
            } else if (Build.VERSION.SDK_INT >= 29) {
                try {
                    WebSettings.class.getMethod("setForceDark", int.class)
                            .invoke(ws, dark ? 2 : 0);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onWebViewUrl(WebView webView, String url) {
        if (webView == null) return;
        try {
            attachWebViewBridge(webView);
            QuickTopUpBridge bridge;
            synchronized (BRIDGED_WEBVIEWS) {
                bridge = BRIDGED_WEBVIEWS.get(webView);
            }
            if (bridge != null && url != null) {
                bridge.currentUrl = url;
            }
            if (isLogoutUrl(url)) {
                clearSavedLogin(webView.getContext(), false);
            }
            applyWebViewDarkMode(webView, url);
            boolean isItuAuthFlow = isAllowedLoginUrl(url)
                    || (url != null && (url.contains("kampuskart.itu.edu.tr") || url.contains("portal.itu.edu.tr")));
            if (isItuAuthFlow && hasSavedLogin(webView.getContext())) {
                webView.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
            } else {
                webView.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_YES);
            }
        } catch (Throwable ignored) {
        }
    }

    public static final class PortalShortcut {
        public final String title;
        public final String url;
        public final boolean pinnedHome;

        PortalShortcut(String title, String url, boolean pinnedHome) {
            this.title = title;
            this.url = url;
            this.pinnedHome = pinnedHome;
        }
    }

    private static SharedPreferences shortcutPrefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(SHORTCUTS_PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static List<PortalShortcut> getPortalShortcuts(Context ctx) {
        List<PortalShortcut> out = new ArrayList<PortalShortcut>();
        if (ctx == null) return out;
        String raw = shortcutPrefs(ctx).getString(KEY_SHORTCUTS_LIST, "");
        if (raw == null || raw.isEmpty()) return out;
        String[] lines = raw.split("\n");
        for (String line : lines) {
            String[] parts = line.split("\t");
            if (parts.length >= 2) {
                String t = parts[0].trim();
                String u = parts[1].trim();
                boolean pinned = parts.length >= 3 && "1".equals(parts[2].trim());
                if (!t.isEmpty() && u.startsWith("http")) {
                    out.add(new PortalShortcut(t, u, pinned));
                }
            }
        }
        return out;
    }

    public static List<PortalShortcut> getPortalShortcutsByPinned(Context ctx, boolean pinnedHome) {
        List<PortalShortcut> all = getPortalShortcuts(ctx);
        List<PortalShortcut> out = new ArrayList<PortalShortcut>();
        for (PortalShortcut sc : all) {
            if (sc.pinnedHome == pinnedHome) out.add(sc);
        }
        return out;
    }

    private static void savePortalShortcuts(Context ctx, List<PortalShortcut> list) {
        StringBuilder sb = new StringBuilder();
        for (PortalShortcut sc : list) {
            String t = sc.title.replace("\t", " ").replace("\n", " ").trim();
            String u = sc.url.replace("\t", "").replace("\n", "").trim();
            if (!t.isEmpty() && u.startsWith("http")) {
                sb.append(t).append('\t').append(u).append('\t').append(sc.pinnedHome ? "1" : "0").append('\n');
            }
        }
        shortcutPrefs(ctx).edit().putString(KEY_SHORTCUTS_LIST, sb.toString()).apply();
    }

    public static void addPortalShortcut(Context ctx, String title, String url) {
        if (ctx == null || title == null || url == null) return;
        String t = title.replace("\t", " ").replace("\n", " ").trim();
        String u = url.trim();
        if (t.isEmpty() || !u.startsWith("http")) return;
        List<PortalShortcut> list = getPortalShortcuts(ctx);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).url.equals(u)) {
                list.set(i, new PortalShortcut(t, u, list.get(i).pinnedHome));
                savePortalShortcuts(ctx, list);
                return;
            }
        }
        list.add(new PortalShortcut(t, u, false));
        savePortalShortcuts(ctx, list);
    }

    public static void setPortalShortcutPinned(Context ctx, String url, boolean pinned) {
        if (ctx == null || url == null) return;
        List<PortalShortcut> list = getPortalShortcuts(ctx);
        boolean changed = false;
        for (int i = 0; i < list.size(); i++) {
            PortalShortcut sc = list.get(i);
            if (sc.url.equals(url) && sc.pinnedHome != pinned) {
                list.set(i, new PortalShortcut(sc.title, sc.url, pinned));
                changed = true;
            }
        }
        if (changed) {
            savePortalShortcuts(ctx, list);
        }
    }

    public static void removePortalShortcut(Context ctx, String url) {
        if (ctx == null || url == null) return;
        List<PortalShortcut> list = getPortalShortcuts(ctx);
        boolean changed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).url.equals(url)) {
                list.remove(i);
                changed = true;
            }
        }
        if (changed) {
            savePortalShortcuts(ctx, list);
        }
    }

    public static void setPendingPortalUrl(String url) {
        if (url == null || !url.startsWith("http")) {
            pendingPortalUrl = null;
            pendingPortalTimeMs = 0L;
            return;
        }
        pendingPortalUrl = url;
        pendingPortalTimeMs = System.currentTimeMillis();
    }

    public static String consumePendingPortalUrl() {
        String u = pendingPortalUrl;
        long ts = pendingPortalTimeMs;
        pendingPortalUrl = null;
        pendingPortalTimeMs = 0L;
        if (u == null) return null;
        if (System.currentTimeMillis() - ts > 15000L) return null;
        return u;
    }

    static int dialogTheme(Context ctx) {
        return isDarkMode(ctx)
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    private static Context dialogContext(Context ctx) {
        return new ContextThemeWrapper(ctx, dialogTheme(ctx));
    }

    public static void promptAddShortcut(final Context uiCtx, final String suggestedTitle, final String url) {
        if (uiCtx == null || url == null || !url.startsWith("http")) return;
        try {
            final boolean isEn = "en".equals(getLang());
            boolean dlgDark = isDarkMode(uiCtx);
            Context dlgCtx = dialogContext(uiCtx);
            int lblColor = Color.parseColor(dlgDark ? "#D1D5DB" : "#444444");
            int inputColor = Color.parseColor(dlgDark ? "#F9FAFB" : "#111827");
            int subColor = Color.parseColor(dlgDark ? "#9CA3AF" : "#6B7280");
            LinearLayout layout = new LinearLayout(dlgCtx);
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(uiCtx, 20);
            layout.setPadding(pad, dp(uiCtx, 12), pad, dp(uiCtx, 4));

            TextView lbl = new TextView(dlgCtx);
            lbl.setText(isEn ? "Shortcut name (under İTÜ Portal)" : "Kısayol adı (İTÜ Portal altında)");
            lbl.setTextColor(lblColor);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            layout.addView(lbl);

            final EditText etName = new EditText(dlgCtx);
            String defName = (suggestedTitle != null && !suggestedTitle.trim().isEmpty())
                    ? suggestedTitle.trim()
                    : (isEn ? "Portal Shortcut" : "Portal Kısayolu");
            if (defName.length() > 36) defName = defName.substring(0, 36).trim();
            final String fallbackName = defName;
            etName.setTextColor(inputColor);
            etName.setHintTextColor(subColor);
            etName.setText(fallbackName);
            etName.setSelection(fallbackName.length());
            layout.addView(etName);

            TextView tvUrl = new TextView(dlgCtx);
            tvUrl.setText(url);
            tvUrl.setTextColor(subColor);
            tvUrl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            tvUrl.setMaxLines(2);
            LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ulp.topMargin = dp(uiCtx, 6);
            layout.addView(tvUrl, ulp);

            new AlertDialog.Builder(uiCtx, dialogTheme(uiCtx))
                    .setTitle(isEn ? "Add Shortcut?" : "Kısayol Ekle?")
                    .setView(layout)
                    .setNegativeButton(isEn ? "Cancel" : "İptal", null)
                    .setPositiveButton(isEn ? "Add" : "Ekle", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String name = etName.getText().toString().trim();
                            if (name.isEmpty()) name = fallbackName;
                            addPortalShortcut(uiCtx, name, url);
                            Toast.makeText(uiCtx,
                                    isEn ? ("Added to menu: " + name) : ("Menüye eklendi: " + name),
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();
        } catch (Throwable ignored) {
        }
    }

    public static String getThreshold(Context ctx) {
        return prefs(ctx).getString(KEY_THRESHOLD, "240");
    }

    public static String getTarget(Context ctx) {
        return prefs(ctx).getString(KEY_TARGET, "840");
    }

    public static String getMealPrice(Context ctx) {
        return prefs(ctx).getString(KEY_MEAL_PRICE, "60");
    }

    public static int getMealPriceInt(Context ctx) {
        double d = parseDoubleSafe(getMealPrice(ctx), 60);
        int v = (int) Math.round(d);
        return v > 0 ? v : 60;
    }

    public static void saveRule(Context ctx, String threshold, String target, String mealPrice) {
        double th = parseDoubleSafe(threshold, 240);
        double tg = parseDoubleSafe(target, 840);
        double mp = parseDoubleSafe(mealPrice, 60);
        if (th < 0) th = 0;
        if (tg < 0) tg = 0;
        if (mp <= 0) mp = 60;
        if (th > tg) th = tg;
        prefs(ctx).edit()
                .putString(KEY_THRESHOLD, formatNum(th))
                .putString(KEY_TARGET, formatNum(tg))
                .putString(KEY_MEAL_PRICE, formatNum(mp))
                .putInt(KEY_NOTIFIED_LEVEL, 0)
                .apply();
    }

    public static boolean isNotifyLowEnabled(Context ctx) {
        if (ctx == null) return false;
        return prefs(ctx).getBoolean(KEY_NOTIFY_LOW, true);
    }

    public static void setNotifyLowEnabled(Context ctx, boolean enabled) {
        if (ctx == null) return;
        prefs(ctx).edit()
                .putBoolean(KEY_NOTIFY_LOW, enabled)
                .putInt(KEY_NOTIFIED_LEVEL, 0)
                .apply();
    }

    private static boolean hasNotificationPermission(Context ctx) {
        if (ctx == null) return false;
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return false;
            if (Build.VERSION.SDK_INT >= 24 && !nm.areNotificationsEnabled()) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= 33) {
                return ctx.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void maybeRequestNotificationPermission(Activity activity, boolean force) {
        if (activity == null || Build.VERSION.SDK_INT < 33) return;
        try {
            if (activity.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED) {
                return;
            }
            SharedPreferences sp = prefs(activity);
            if (!force && sp.getBoolean(KEY_NOTIF_PERM_ASKED, false)) return;
            sp.edit().putBoolean(KEY_NOTIF_PERM_ASKED, true).apply();
            activity.requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, NOTIF_REQ_CODE);
        } catch (Throwable ignored) {
        }
    }

    private static void ensureNotificationChannel(Context ctx) {
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            boolean isEn = "en".equals(getLang());
            NotificationChannel ch = new NotificationChannel(
                    NOTIF_CHANNEL_ID,
                    isEn ? "Card Balance Alerts" : "Kart Bakiye Uyarıları",
                    NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription(isEn
                    ? "Notifies when your İTÜ Card balance drops below threshold."
                    : "İTÜ Kart bakiyeniz alt sınırın altına düştüğünde bildirim gönderir.");
            nm.createNotificationChannel(ch);
        } catch (Throwable ignored) {
        }
    }

    public static void maybeNotifyLowBalance(Context ctx, double curBal) {
        if (ctx == null || curBal < 0 || Double.isNaN(curBal) || Double.isInfinite(curBal)) return;
        try {
            if (!isNotifyLowEnabled(ctx)) return;
            double th = parseDoubleSafe(getThreshold(ctx), 240);
            double tg = parseDoubleSafe(getTarget(ctx), 840);
            double mp = parseDoubleSafe(getMealPrice(ctx), 60);

            int level = 0;
            if (curBal < mp) level = 2;
            else if (curBal <= th && th > 0) level = 1;

            SharedPreferences sp = prefs(ctx);
            int prevLevel = sp.getInt(KEY_NOTIFIED_LEVEL, 0);
            if (level == 0) {
                if (prevLevel != 0) {
                    sp.edit().putInt(KEY_NOTIFIED_LEVEL, 0).apply();
                }
                return;
            }
            if (level <= prevLevel) return;

            Context appCtx = ctx.getApplicationContext();
            if (!hasNotificationPermission(appCtx)) {
                if (ctx instanceof Activity) {
                    maybeRequestNotificationPermission((Activity) ctx, false);
                }
                return;
            }

            ensureNotificationChannel(appCtx);
            NotificationManager nm = (NotificationManager) appCtx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;

            boolean isEn = "en".equals(getLang());
            String balStr = formatNum(curBal);
            String thStr = formatNum(th);
            String tgStr = formatNum(tg);
            String mpStr = formatNum(mp);

            String title;
            String body;
            if (level == 2) {
                title = isEn ? "İTÜ Card balance too low" : "İTÜ Kart bakiyesi yetersiz";
                body = isEn
                        ? ("Balance: " + balStr + " ₺ (1 meal: " + mpStr + " ₺). Tap to top up.")
                        : ("Bakiye: " + balStr + " ₺ (1 yemek: " + mpStr + " ₺). Tamamlamak için dokun.");
            } else {
                title = isEn ? "İTÜ Card balance is low" : "İTÜ Kart bakiyesi düşük";
                if (tg > curBal) {
                    body = isEn
                            ? ("Balance: " + balStr + " ₺ (Threshold: " + thStr + " ₺). Tap to top up to " + tgStr + " ₺.")
                            : ("Bakiye: " + balStr + " ₺ (Alt sınır: " + thStr + " ₺). " + tgStr + " ₺'ye tamamlamak için dokun.");
                } else {
                    body = isEn
                            ? ("Balance: " + balStr + " ₺ (Threshold: " + thStr + " ₺).")
                            : ("Bakiye: " + balStr + " ₺ (Alt sınır: " + thStr + " ₺).");
                }
            }

            Intent launch = appCtx.getPackageManager().getLaunchIntentForPackage(appCtx.getPackageName());
            PendingIntent pi = null;
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
                if (Build.VERSION.SDK_INT >= 23) piFlags |= PendingIntent.FLAG_IMMUTABLE;
                pi = PendingIntent.getActivity(appCtx, NOTIF_ID_LOW_BAL, launch, piFlags);
            }

            int smallIcon = appCtx.getApplicationInfo().icon;
            if (smallIcon == 0) smallIcon = android.R.drawable.ic_dialog_info;

            Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(appCtx, NOTIF_CHANNEL_ID)
                    : new Notification.Builder(appCtx);
            nb.setSmallIcon(smallIcon)
                    .setColor(Color.parseColor("#D4AF37"))
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(new Notification.BigTextStyle().bigText(body))
                    .setAutoCancel(true);
            if (pi != null) nb.setContentIntent(pi);

            nm.notify(NOTIF_ID_LOW_BAL, nb.build());
            sp.edit().putInt(KEY_NOTIFIED_LEVEL, level).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void setSessionFreshBalance(double bal) {
        if (bal >= 0 && !Double.isNaN(bal) && !Double.isInfinite(bal)) {
            sessionFreshBalance = bal;
        }
    }

    public static void saveMealPrice(Context ctx, String mealPrice) {
        double mp = parseDoubleSafe(mealPrice, -1);
        if (mp <= 0) return;
        prefs(ctx).edit().putString(KEY_MEAL_PRICE, formatNum(mp)).apply();
    }

    private static String formatNum(double d) {
        if (d == Math.rint(d)) {
            return String.format(Locale.US, "%.0f", d);
        }
        return String.format(Locale.US, "%.2f", d);
    }

    public static String getLang() {
        String l = detectedLang;
        if (l != null) return l;
        return Locale.getDefault().getLanguage().startsWith("tr") ? "tr" : "en";
    }

    public static void setPendingAmount(double amount) {
        if (amount <= 0) {
            pendingAmount = null;
            pendingTimeMs = 0L;
            return;
        }
        pendingAmount = String.format(Locale.US, "%.2f", amount);
        pendingTimeMs = System.currentTimeMillis();
    }

    public static String consumePendingAmount() {
        String val = pendingAmount;
        long ts = pendingTimeMs;
        pendingAmount = null;
        pendingTimeMs = 0L;
        if (val == null) return "";
        if (System.currentTimeMillis() - ts > PENDING_TTL_MS) return "";
        return val;
    }

    private static double parseDoubleSafe(String raw, double fallback) {
        if (raw == null) return fallback;
        String s = raw.trim()
                .replace("₺", "")
                .replace("TL", "")
                .replace("tl", "")
                .replace(" ", "");
        if (s.contains(",") && s.contains(".")) {
            s = s.replace(".", "").replace(",", ".");
        } else if (s.contains(",")) {
            s = s.replace(",", ".");
        }
        if (s.isEmpty()) return fallback;
        try {
            return Double.parseDouble(s);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static int dp(Context ctx, float dpVal) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dpVal, ctx.getResources().getDisplayMetrics()));
    }

    public static void openRuleDialog(final Context uiCtx, final Runnable onSaved) {
        try {
            final boolean isEn = "en".equals(getLang());
            boolean dlgDark = isDarkMode(uiCtx);
            Context dlgCtx = dialogContext(uiCtx);
            int lblColor = Color.parseColor(dlgDark ? "#D1D5DB" : "#444444");
            int inputColor = Color.parseColor(dlgDark ? "#F9FAFB" : "#111827");
            int hintColor = Color.parseColor(dlgDark ? "#9CA3AF" : "#6B7280");
            int textColor = Color.parseColor(dlgDark ? "#F3F4F6" : "#333333");
            LinearLayout layout = new LinearLayout(dlgCtx);
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(uiCtx, 20);
            layout.setPadding(pad, dp(uiCtx, 12), pad, dp(uiCtx, 4));

            TextView lblTh = new TextView(dlgCtx);
            lblTh.setText(isEn ? "Threshold (₺)" : "Alt Sınır (₺)");
            lblTh.setTextColor(lblColor);
            lblTh.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            layout.addView(lblTh);

            final EditText etTh = new EditText(dlgCtx);
            etTh.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            etTh.setTextColor(inputColor);
            etTh.setHintTextColor(hintColor);
            etTh.setText(getThreshold(uiCtx));
            layout.addView(etTh);

            TextView lblTg = new TextView(dlgCtx);
            lblTg.setText(isEn ? "Target (₺)" : "Tamamlanacak (₺)");
            lblTg.setTextColor(lblColor);
            lblTg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            l2.topMargin = dp(uiCtx, 10);
            layout.addView(lblTg, l2);

            final EditText etTg = new EditText(dlgCtx);
            etTg.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            etTg.setTextColor(inputColor);
            etTg.setHintTextColor(hintColor);
            etTg.setText(getTarget(uiCtx));
            layout.addView(etTg);

            TextView lblMp = new TextView(dlgCtx);
            lblMp.setText(isEn ? "Unit Meal Price (₺)" : "Birim Yemek Fiyatı (₺)");
            lblMp.setTextColor(lblColor);
            lblMp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            LinearLayout.LayoutParams l3 = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            l3.topMargin = dp(uiCtx, 10);
            layout.addView(lblMp, l3);

            LinearLayout mpRow = new LinearLayout(dlgCtx);
            mpRow.setOrientation(LinearLayout.HORIZONTAL);
            mpRow.setGravity(Gravity.CENTER_VERTICAL);

            final EditText etMp = new EditText(dlgCtx);
            etMp.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            etMp.setTextColor(inputColor);
            etMp.setHintTextColor(hintColor);
            etMp.setText(getMealPrice(uiCtx));
            mpRow.addView(etMp, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Button btnAuto = new Button(dlgCtx);
            btnAuto.setText(isEn ? "Auto" : "Oto");
            btnAuto.setAllCaps(false);
            btnAuto.setTextColor(Color.WHITE);
            btnAuto.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            btnAuto.setTypeface(btnAuto.getTypeface(), Typeface.BOLD);
            btnAuto.setMinHeight(0);
            btnAuto.setMinimumHeight(0);
            btnAuto.setMinWidth(0);
            btnAuto.setMinimumWidth(0);
            btnAuto.setPadding(dp(uiCtx, 12), dp(uiCtx, 7), dp(uiCtx, 12), dp(uiCtx, 7));
            GradientDrawable abg = new GradientDrawable();
            abg.setColor(Color.parseColor("#28A745"));
            abg.setCornerRadius(dp(uiCtx, 5));
            btnAuto.setBackground(abg);
            btnAuto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startMealAutoDetect(uiCtx, new Runnable() {
                        @Override
                        public void run() {
                            etMp.setText(getMealPrice(uiCtx));
                            if (onSaved != null) onSaved.run();
                        }
                    });
                }
            });
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            alp.leftMargin = dp(uiCtx, 8);
            mpRow.addView(btnAuto, alp);
            layout.addView(mpRow);

            final CheckBox cbNotify = new CheckBox(dlgCtx);
            cbNotify.setText(isEn
                    ? "Notify when balance drops below threshold"
                    : "Bakiye alt sınırın altına düşünce bildirim gönder");
            cbNotify.setTextColor(textColor);
            cbNotify.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            cbNotify.setChecked(isNotifyLowEnabled(uiCtx));
            LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cbLp.topMargin = dp(uiCtx, 10);
            layout.addView(cbNotify, cbLp);

            if (hasSavedLogin(uiCtx)) {
                final Button btnClearLogin = new Button(uiCtx);
                btnClearLogin.setText(isEn ? "Clear saved auto-login" : "Kayıtlı otomatik girişi sil");
                btnClearLogin.setAllCaps(false);
                btnClearLogin.setTextColor(Color.WHITE);
                btnClearLogin.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                btnClearLogin.setTypeface(btnClearLogin.getTypeface(), Typeface.BOLD);
                btnClearLogin.setMinHeight(0);
                btnClearLogin.setMinimumHeight(0);
                btnClearLogin.setPadding(dp(uiCtx, 12), dp(uiCtx, 8), dp(uiCtx, 12), dp(uiCtx, 8));
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor(Color.parseColor("#DC3545"));
                cbg.setCornerRadius(dp(uiCtx, 5));
                btnClearLogin.setBackground(cbg);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.topMargin = dp(uiCtx, 14);
                btnClearLogin.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        clearSavedLogin(uiCtx, true);
                        btnClearLogin.setVisibility(View.GONE);
                        Toast.makeText(uiCtx,
                                isEn ? "Saved login cleared" : "Kayıtlı giriş silindi",
                                Toast.LENGTH_SHORT).show();
                    }
                });
                layout.addView(btnClearLogin, clp);
            }

            final AlertDialog dlg = new AlertDialog.Builder(uiCtx, dialogTheme(uiCtx))
                    .setTitle(isEn ? "Home 'Fill Up' & Meal Settings" : "Tamamla ve Yemek Ayarları")
                    .setView(layout)
                    .setNegativeButton(isEn ? "Cancel" : "İptal", null)
                    .setPositiveButton(isEn ? "Save" : "Kaydet", null)
                    .create();

            dlg.setOnShowListener(new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface d) {
                    dlg.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            double th = parseDoubleSafe(etTh.getText().toString(), -1);
                            double tg = parseDoubleSafe(etTg.getText().toString(), -1);
                            double mp = parseDoubleSafe(etMp.getText().toString(), -1);
                            if (th < 0 || tg < 0 || mp <= 0) {
                                Toast.makeText(uiCtx, isEn ? "Enter valid numbers." : "Geçerli sayılar girin.", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            if (th > tg) {
                                String msg = isEn
                                        ? "Threshold cannot exceed target."
                                        : "Alt sınır hedef tutardan büyük olamaz.";
                                etTh.setError(msg);
                                Toast.makeText(uiCtx, msg, Toast.LENGTH_SHORT).show();
                                return;
                            }
                            etTh.setError(null);
                            boolean notifyOn = cbNotify.isChecked();
                            setNotifyLowEnabled(uiCtx, notifyOn);
                            saveRule(uiCtx, formatNum(th), formatNum(tg), formatNum(mp));
                            if (notifyOn && uiCtx instanceof Activity) {
                                maybeRequestNotificationPermission((Activity) uiCtx, true);
                            }
                            if (onSaved != null) onSaved.run();
                            Toast.makeText(uiCtx, isEn ? "Saved" : "Kaydedildi", Toast.LENGTH_SHORT).show();
                            dlg.dismiss();
                        }
                    });
                }
            });
            dlg.show();
        } catch (Throwable ignored) {
        }
    }

    public static void startMealAutoDetect(final Context uiCtx, final Runnable onUpdated) {
        try {
            final boolean isEn = "en".equals(getLang());
            LinearLayout box = new LinearLayout(uiCtx);
            box.setOrientation(LinearLayout.VERTICAL);

            final TextView info = new TextView(uiCtx);
            info.setText(isEn
                    ? "Checking recent spending on İTÜ Portal..."
                    : "İTÜ Portal harcamaları kontrol ediliyor...");
            boolean dlgDark = isDarkMode(uiCtx);
            info.setTextColor(Color.parseColor(dlgDark ? "#E5E7EB" : "#333333"));
            info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            int p = dp(uiCtx, 14);
            info.setPadding(p, p, p, dp(uiCtx, 8));
            box.addView(info);

            final WebView wv = new WebView(uiCtx);
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(uiCtx, 320));
            box.addView(wv, wlp);

            final boolean[] finished = new boolean[]{false};
            final boolean[] dlgShown = new boolean[]{false};
            final int[] attempts = new int[]{0};

            final AlertDialog dlg = new AlertDialog.Builder(uiCtx, dialogTheme(uiCtx))
                    .setTitle(isEn ? "Auto-Detect Meal Price" : "Yemek Fiyatını Otomatik Bul")
                    .setView(box)
                    .setNegativeButton(isEn ? "Close" : "Kapat", null)
                    .create();
            dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialog) {
                    finished[0] = true;
                    try { wv.stopLoading(); } catch (Throwable ignored) {}
                    try { wv.destroy(); } catch (Throwable ignored) {}
                }
            });
            WebSettings ws = wv.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(true);
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            cm.setAcceptThirdPartyCookies(wv, true);

            Toast.makeText(uiCtx, isEn ? "Checking İTÜ Portal..." : "İTÜ Portal kontrol ediliyor...", Toast.LENGTH_SHORT).show();

            final String detectJs = "(function(){"
                    + "var t=(document.body&&document.body.innerText)||'';"
                    + "var re=/₺\\s*-\\s*([\\d.,]+)/g;"
                    + "var c={}; var m;"
                    + "while((m=re.exec(t))!==null){"
                    + "  var v=parseFloat(m[1].replace(/\\./g,'').replace(',','.'));"
                    + "  if(v>10 && v<500){ var k=(Math.round(v*100)/100).toString(); c[k]=(c[k]||0)+1; }"
                    + "}"
                    + "var bk='',bc=0;"
                    + "Object.keys(c).forEach(function(k){ if(c[k]>bc){ bc=c[k]; bk=k; } });"
                    + "return bk+':'+bc;"
                    + "})();";

            final Runnable[] checkHolder = new Runnable[1];
            checkHolder[0] = new Runnable() {
                @Override
                public void run() {
                    if (finished[0]) return;
                    attempts[0]++;
                    wv.evaluateJavascript(detectJs, new ValueCallback<String>() {
                        @Override
                        public void onReceiveValue(String value) {
                            if (finished[0] || value == null) return;
                            String clean = value.replace("\"", "").trim();
                            int colon = clean.indexOf(':');
                            String priceStr = colon > 0 ? clean.substring(0, colon) : "";
                            int count = 0;
                            if (colon > 0) {
                                try { count = Integer.parseInt(clean.substring(colon + 1)); } catch (Throwable ignored) {}
                            }
                            double price = parseDoubleSafe(priceStr, -1);
                            if (price > 0 && count >= 2) {
                                finished[0] = true;
                                saveMealPrice(uiCtx, formatNum(price));
                                if (onUpdated != null) onUpdated.run();
                                String msg = isEn
                                        ? ("Detected meal price: " + formatNum(price) + " ₺ (" + count + "x)")
                                        : ("Yemek fiyatı algılandı: " + formatNum(price) + " ₺ (" + count + " kez)");
                                Toast.makeText(uiCtx, msg, Toast.LENGTH_LONG).show();
                                if (dlgShown[0]) {
                                    try { dlg.dismiss(); } catch (Throwable ignored) {}
                                }
                                try { wv.destroy(); } catch (Throwable ignored) {}
                            } else if (attempts[0] < 4) {
                                wv.postDelayed(checkHolder[0], 1200);
                            } else if (!dlgShown[0]) {
                                dlgShown[0] = true;
                                info.setText(isEn
                                        ? "Sign in to scan your spending history."
                                        : "Harcama geçmişini taramak için giriş yapın.");
                                try { dlg.show(); } catch (Throwable ignored) {}
                            }
                        }
                    });
                }
            };

            wv.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(final WebView view, final String url) {
                    if (finished[0] || url == null) return;
                    if (!url.contains("portal.itu.edu.tr")) {
                        // Redirected to login page: show dialog so user can sign in
                        if (!dlgShown[0]) {
                            dlgShown[0] = true;
                            info.setText(isEn
                                    ? "Sign in to scan your spending history."
                                    : "Harcama geçmişini taramak için giriş yapın.");
                            try { dlg.show(); } catch (Throwable ignored) {}
                        }
                        return;
                    }
                    view.postDelayed(checkHolder[0], 1000);
                }
            });

            wv.loadUrl("https://portal.itu.edu.tr/");
        } catch (Throwable ignored) {
        }
    }

    public static void attachWebViewBridge(WebView webView) {
        if (webView == null) return;
        try {
            QuickTopUpBridge bridge;
            synchronized (BRIDGED_WEBVIEWS) {
                if (BRIDGED_WEBVIEWS.containsKey(webView)) {
                    return;
                }
                bridge = new QuickTopUpBridge(webView);
                BRIDGED_WEBVIEWS.put(webView, bridge);
            }
            webView.addJavascriptInterface(bridge, "ItuQuickTopUp");
        } catch (Throwable ignored) {
        }
    }

    public static final class QuickTopUpBridge {
        private final WebView webView;
        private final Context appCtx;
        volatile String currentUrl = "";

        QuickTopUpBridge(WebView webView) {
            this.webView = webView;
            this.appCtx = webView.getContext().getApplicationContext();
        }

        private void pushRefreshToWebView() {
            String th = AutoTopUpHelper.getThreshold(appCtx);
            String tg = AutoTopUpHelper.getTarget(appCtx);
            String mp = AutoTopUpHelper.getMealPrice(appCtx);
            String js = "if(window.__ituRefreshRule) window.__ituRefreshRule('" + th + "','" + tg + "','" + mp + "');";
            webView.evaluateJavascript(js, (ValueCallback<String>) null);
        }

        @JavascriptInterface
        public String consume() {
            return AutoTopUpHelper.consumePendingAmount();
        }

        @JavascriptInterface
        public String getLang() {
            return AutoTopUpHelper.getLang();
        }

        @JavascriptInterface
        public String getThreshold() {
            return AutoTopUpHelper.getThreshold(appCtx);
        }

        @JavascriptInterface
        public String getTarget() {
            return AutoTopUpHelper.getTarget(appCtx);
        }

        @JavascriptInterface
        public String getMealPrice() {
            return AutoTopUpHelper.getMealPrice(appCtx);
        }

        @JavascriptInterface
        public void saveMealPrice(String price) {
            AutoTopUpHelper.saveMealPrice(appCtx, price);
        }

        @JavascriptInterface
        public void reportBalance(String balanceStr) {
            double b = AutoTopUpHelper.parseDoubleSafe(balanceStr, -1.0);
            if (b >= 0) {
                AutoTopUpHelper.setSessionFreshBalance(b);
                AutoTopUpHelper.maybeNotifyLowBalance(appCtx, b);
            }
        }

        @JavascriptInterface
        public String hasSavedLogin() {
            if (!AutoTopUpHelper.isAllowedLoginUrl(currentUrl)) return "0";
            return AutoTopUpHelper.hasSavedLogin(appCtx) ? "1" : "0";
        }

        @JavascriptInterface
        public String canAutoLogin() {
            if (!AutoTopUpHelper.isAllowedLoginUrl(currentUrl)) return "0";
            if (!AutoTopUpHelper.hasSavedLogin(appCtx)) return "0";
            return (System.currentTimeMillis() - lastAutoLoginMs) > AUTO_LOGIN_COOLDOWN_MS ? "1" : "0";
        }

        @JavascriptInterface
        public void markAutoLoginAttempt() {
            if (!AutoTopUpHelper.isAllowedLoginUrl(currentUrl)) return;
            lastAutoLoginMs = System.currentTimeMillis();
        }

        @JavascriptInterface
        public String getSavedUser() {
            if (!AutoTopUpHelper.isAllowedLoginUrl(currentUrl)) return "";
            return AutoTopUpHelper.getSavedUser(appCtx);
        }

        @JavascriptInterface
        public String getSavedPass() {
            if (!AutoTopUpHelper.isAllowedLoginUrl(currentUrl)) return "";
            return AutoTopUpHelper.getSavedPass(appCtx);
        }

        @JavascriptInterface
        public void saveLogin(String user, String pass) {
            if (!AutoTopUpHelper.isAllowedLoginUrl(currentUrl)) return;
            AutoTopUpHelper.saveLogin(appCtx, user, pass);
        }

        @JavascriptInterface
        public void clearSavedLogin() {
            AutoTopUpHelper.clearSavedLogin(appCtx, false);
        }

        @JavascriptInterface
        public void promptAddShortcut(final String title, final String url) {
            webView.post(new Runnable() {
                @Override
                public void run() {
                    AutoTopUpHelper.promptAddShortcut(webView.getContext(), title, url);
                }
            });
        }

        @JavascriptInterface
        public void openInCustomTab(final String url) {
            webView.post(new Runnable() {
                @Override
                public void run() {
                    String target = (url != null && url.startsWith("https://")) ? url : currentUrl;
                    AutoTopUpHelper.openInCustomTab(webView.getContext(), target);
                }
            });
        }

        @JavascriptInterface
        public void openRuleDialog() {
            webView.post(new Runnable() {
                @Override
                public void run() {
                    AutoTopUpHelper.openRuleDialog(webView.getContext(), new Runnable() {
                        @Override
                        public void run() {
                            pushRefreshToWebView();
                        }
                    });
                }
            });
        }
    }

    public static void attach(final Activity activity) {
        if (activity == null) return;
        try {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    attachOnMain(activity);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void attachOnMain(final Activity activity) {
        try {
            OverlayHolder existing = ATTACHED_ACTIVITIES.get(activity);
            if (existing != null) {
                existing.startTicker();
                existing.scheduleUpdate();
                return;
            }
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            final OverlayHolder holder = new OverlayHolder(activity, content);
            ATTACHED_ACTIVITIES.put(activity, holder);
            ViewTreeObserver vto = content.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        holder.onLayoutChanged();
                    }
                });
            }
            holder.startTicker();
            holder.scheduleUpdate();
        } catch (Throwable ignored) {
        }
    }

    private static final class ScanResult {
        int orderCounter;
        TextView cardBalanceLabel;
        int cardBalanceOrder = -1;
        TextView homeBalanceLabel;
        int homeBalanceOrder = -1;
        TextView logoutText;
        int logoutOrder = -1;
        TextView balanceValue;
        TextView homeBalanceValue;
        TextView infoRowLabel;
        TextView portalMenuLabel;
        TextView addShortcutCardLabel;
        int addShortcutCardOrder = -1;
        TextView addScAnchorLabel;
        TextView addScPortalLabel;
        int addScAnchorOrder = -1;
        int addScAnchorTop = -1;
        int addScItemCount;
        boolean hasHomeMarker;
        TextView eventsLabel;
        int eventsOrder = -1;
        TextView settingsLabel;
        TextView finalScreenTitle;
        TextView finalFirstCrnLabel;
        TextView finalDateLabel;
        int finalDateOrder = -1;
        int webViewOrder = -1;
        int drawerOrder = -1;
        boolean hasNativeLogin;
        boolean hasLogoutPrompt;
        String detectedUserEmail;
        int contentLeft;
        int contentWidth;
        int contentHeight;
        final int[] tmpLoc = new int[2];

        void reset() {
            orderCounter = 0;
            cardBalanceLabel = null;
            cardBalanceOrder = -1;
            homeBalanceLabel = null;
            homeBalanceOrder = -1;
            logoutText = null;
            logoutOrder = -1;
            balanceValue = null;
            homeBalanceValue = null;
            infoRowLabel = null;
            portalMenuLabel = null;
            addShortcutCardLabel = null;
            addShortcutCardOrder = -1;
            addScAnchorLabel = null;
            addScPortalLabel = null;
            addScAnchorOrder = -1;
            addScAnchorTop = -1;
            addScItemCount = 0;
            hasHomeMarker = false;
            eventsLabel = null;
            eventsOrder = -1;
            settingsLabel = null;
            finalScreenTitle = null;
            finalFirstCrnLabel = null;
            finalDateLabel = null;
            finalDateOrder = -1;
            webViewOrder = -1;
            drawerOrder = -1;
            hasNativeLogin = false;
            hasLogoutPrompt = false;
            detectedUserEmail = null;
        }
    }

    private static final class OverlayHolder {
        private final Activity activity;
        private final ViewGroup content;
        private final ScanResult scanRes = new ScanResult();
        private final int[] contentLoc = new int[2];
        private final int[] tcLoc = new int[2];
        private final int[] gbLoc = new int[2];
        private LinearLayout card;
        private ViewGroup cardParent;
        private View cardDivider;
        private TextView tvTitle;
        private TextView tvLblAdd;
        private TextView tvLblEq;
        private TextView tvRuleHeader;
        private TextView tvRuleSummary;
        private Button btnRuleEdit;
        private Button btnOpenBrowser;
        private Button[] addButtons;
        private Button[] eqButtons;
        private Button homeFillBtn;
        private ViewGroup homeFillParent;
        private LinearLayout drawerSubList;
        private ViewGroup drawerSubParent;
        private String lastDrawerShortcutsKey = "";
        private int lastDrawerSubH = 0;
        private int lastDrawerSubTop = -1;
        private int lastDrawerSubW = -1;
        private TextView lastPortalMenuLabel;
        private LinearLayout addScSubList;
        private ViewGroup addScSubParent;
        private String lastAddScKey = "";
        private int lastAddScH = 0;
        private int lastAddScTop = -1;
        private int lastAddScW = -1;
        private LinearLayout homePinnedList;
        private ViewGroup homePinnedParent;
        private String lastHomePinnedKey = "";
        private int lastHomePinnedH = 0;
        private int lastHomePinnedTop = -1;
        private int lastHomePinnedW = -1;
        private Button finalAddAllBtn;
        private ViewGroup finalAddAllParent;
        private String lastFinalBtnKey = "";
        private int lastFinalBtnH = 0;
        private int lastFinalBtnTop = -1;
        private int lastFinalBtnW = -1;
        private ViewGroup lastBarParent;
        private Drawable origBarBg;
        private int lastBarState = -1;
        private int appliedMealPrice = -1;
        private int lastCardLeft = -1;
        private int lastCardWidth = -1;
        private int lastCardTop = -1;
        private int lastCardH = -1;
        private TextView lastBalanceLabel;
        private TextView lastBalanceValue;
        private TextView lastHomeBalanceValue;
        private String appliedLang = "";
        private Boolean appliedDark = null;
        private boolean updatePending;
        private boolean tickerActive;
        private int idleTicks = 0;
        private int lastScreenMode = -1;
        private double lastBalance = -1.0;
        private double lastEqBal = Double.NaN;
        private Boolean lastEqDark = null;
        private long suppressUntilMs = 0L;
        private long logoutPromptSeenMs = 0L;
        private boolean wasLoggedIn = false;
        private final WeakHashMap<View, Integer> origHeights = new WeakHashMap<View, Integer>();

        private final Runnable updateRunnable = new Runnable() {
            @Override
            public void run() {
                updatePending = false;
                updateNow();
            }
        };

        private final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    tickerActive = false;
                    return;
                }
                if (content.hasWindowFocus()) {
                    updateNow();
                    idleTicks++;
                }
                long delay = idleTicks > 15 ? 1500L : (idleTicks > 6 ? 600L : 250L);
                content.postDelayed(this, delay);
            }
        };

        OverlayHolder(Activity activity, ViewGroup content) {
            this.activity = activity;
            this.content = content;
        }

        void startTicker() {
            idleTicks = 0;
            if (tickerActive) return;
            tickerActive = true;
            content.postDelayed(ticker, 250L);
        }

        void onLayoutChanged() {
            idleTicks = 0;
            scheduleUpdate();
        }

        void scheduleUpdate() {
            if (updatePending) return;
            updatePending = true;
            content.post(updateRunnable);
        }

        private void triggerTapOn(final TextView target, double amount) {
            if (amount <= 0 || target == null) return;
            setPendingAmount(amount);
            suppressUntilMs = System.currentTimeMillis() + 1800L;
            if (card != null) card.setVisibility(View.GONE);
            dispatchRealTap(target, 80);
        }

        private void dispatchRealTap(final View target, long delayMs) {
            if (target == null) return;
            content.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        int[] tLoc = new int[2];
                        target.getLocationOnScreen(tLoc);
                        final float x = tLoc[0] + (target.getWidth() / 2f);
                        final float y = tLoc[1] + (target.getHeight() / 2f);
                        final long down = SystemClock.uptimeMillis();
                        MotionEvent evDown = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, x, y, 0);
                        evDown.setSource(InputDevice.SOURCE_TOUCHSCREEN);
                        activity.dispatchTouchEvent(evDown);
                        evDown.recycle();
                        content.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    long up = SystemClock.uptimeMillis();
                                    MotionEvent evUp = MotionEvent.obtain(down, up, MotionEvent.ACTION_UP, x, y, 0);
                                    evUp.setSource(InputDevice.SOURCE_TOUCHSCREEN);
                                    activity.dispatchTouchEvent(evUp);
                                    evUp.recycle();
                                } catch (Throwable ignored) {
                                }
                            }
                        }, 60);
                    } catch (Throwable ignored) {
                    }
                }
            }, delayMs);
        }

        private Button makeQuickButton(String text, int bgColor, final boolean isTarget, final int multIdx) {
            Button b = new Button(activity);
            b.setText(text);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            b.setTypeface(b.getTypeface(), Typeface.BOLD);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(0, dp(activity, 8), 0, dp(activity, 8));
            b.setStateListAnimator(null);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(bgColor);
            bg.setCornerRadius(dp(activity, 6));
            b.setBackground(bg);

            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!v.isEnabled()) return;
                    int value = MULTIPLIERS[multIdx] * getMealPriceInt(activity);
                    double amt;
                    if (isTarget) {
                        if (lastBalance < 0) return;
                        amt = Math.round((value - lastBalance) * 100.0) / 100.0;
                    } else {
                        amt = value;
                    }
                    if (amt > 0) {
                        TextView t = lastBalanceValue != null ? lastBalanceValue : lastBalanceLabel;
                        triggerTapOn(t, amt);
                    }
                }
            });
            return b;
        }

        private void ensureHomeFillButtonIn(ViewGroup barParent) {
            if (homeFillBtn == null) {
                homeFillBtn = new Button(activity);
                homeFillBtn.setTag(HOME_BTN_TAG);
                homeFillBtn.setAllCaps(false);
                homeFillBtn.setTextColor(Color.parseColor("#2E7D32"));
                homeFillBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                homeFillBtn.setTypeface(homeFillBtn.getTypeface(), Typeface.BOLD);
                homeFillBtn.setMinHeight(0);
                homeFillBtn.setMinimumHeight(0);
                homeFillBtn.setMinWidth(0);
                homeFillBtn.setMinimumWidth(0);
                homeFillBtn.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
                homeFillBtn.setStateListAnimator(null);
                homeFillBtn.setElevation(0);

                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Color.WHITE);
                bg.setCornerRadius(dp(activity, 14));
                homeFillBtn.setBackground(bg);

                homeFillBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        double tgt = parseDoubleSafe(getTarget(activity), 840);
                        double diff = Math.round((tgt - lastBalance) * 100.0) / 100.0;
                        if (diff > 0 && lastHomeBalanceValue != null) {
                            triggerTapOn(lastHomeBalanceValue, diff);
                        }
                    }
                });
            }

            if (homeFillParent != barParent) {
                if (homeFillBtn.getParent() instanceof ViewGroup) {
                    try {
                        ((ViewGroup) homeFillBtn.getParent()).removeView(homeFillBtn);
                    } catch (Throwable ignored) {}
                }
                if (homeFillBtn.getParent() != null) {
                    homeFillBtn = null;
                    homeFillParent = null;
                    ensureHomeFillButtonIn(barParent);
                    return;
                }
                barParent.setClipChildren(false);
                ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                barParent.addView(homeFillBtn, lp);
                homeFillParent = barParent;
            }
        }

        private void ensureCardIn(ViewGroup targetParent) {
            if (card == null) {
                card = new LinearLayout(activity);
                card.setTag(OVERLAY_TAG);
                card.setOrientation(LinearLayout.VERTICAL);
                int pad = dp(activity, 11);
                card.setPadding(pad, pad, pad, pad);

                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Color.parseColor("#F8F9FA"));
                float r = dp(activity, 8);
                bg.setCornerRadii(new float[]{0f, 0f, 0f, 0f, r, r, r, r});
                bg.setStroke(dp(activity, 1), Color.parseColor("#DEE2E6"));
                card.setBackground(bg);
                card.setElevation(dp(activity, 1));

                LinearLayout titleRow = new LinearLayout(activity);
                titleRow.setOrientation(LinearLayout.HORIZONTAL);
                titleRow.setGravity(Gravity.CENTER_VERTICAL);

                tvTitle = new TextView(activity);
                tvTitle.setTextColor(Color.parseColor("#002855"));
                tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                tvTitle.setTypeface(tvTitle.getTypeface(), Typeface.BOLD);
                titleRow.addView(tvTitle, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                btnOpenBrowser = new Button(activity);
                btnOpenBrowser.setAllCaps(false);
                btnOpenBrowser.setTextColor(Color.parseColor("#002855"));
                btnOpenBrowser.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                btnOpenBrowser.setTypeface(btnOpenBrowser.getTypeface(), Typeface.BOLD);
                btnOpenBrowser.setMinHeight(0);
                btnOpenBrowser.setMinimumHeight(0);
                btnOpenBrowser.setMinWidth(0);
                btnOpenBrowser.setMinimumWidth(0);
                btnOpenBrowser.setPadding(dp(activity, 9), dp(activity, 4), dp(activity, 9), dp(activity, 4));
                btnOpenBrowser.setStateListAnimator(null);
                GradientDrawable brBg = new GradientDrawable();
                brBg.setColor(Color.parseColor("#E8F0FE"));
                brBg.setStroke(dp(activity, 1), Color.parseColor("#C5D7F2"));
                brBg.setCornerRadius(dp(activity, 5));
                btnOpenBrowser.setBackground(brBg);
                btnOpenBrowser.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openInCustomTab(activity, "https://kampuskart.itu.edu.tr/User/LoginITU");
                    }
                });
                titleRow.addView(btnOpenBrowser);
                card.addView(titleRow);

                tvLblAdd = new TextView(activity);
                tvLblAdd.setTextColor(Color.parseColor("#555555"));
                tvLblAdd.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                l1.topMargin = dp(activity, 6);
                l1.bottomMargin = dp(activity, 4);
                card.addView(tvLblAdd, l1);

                LinearLayout rowAdd = new LinearLayout(activity);
                rowAdd.setOrientation(LinearLayout.HORIZONTAL);
                rowAdd.setGravity(Gravity.CENTER_VERTICAL);
                addButtons = new Button[MULTIPLIERS.length];
                int gap = dp(activity, 6);
                int navy = Color.parseColor("#002855");
                int mpInit = getMealPriceInt(activity);
                for (int i = 0; i < MULTIPLIERS.length; i++) {
                    Button b = makeQuickButton("+" + (MULTIPLIERS[i] * mpInit), navy, false, i);
                    addButtons[i] = b;
                    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (i > 0) bp.leftMargin = gap;
                    rowAdd.addView(b, bp);
                }
                card.addView(rowAdd);

                tvLblEq = new TextView(activity);
                tvLblEq.setTextColor(Color.parseColor("#555555"));
                tvLblEq.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                l2.topMargin = dp(activity, 7);
                l2.bottomMargin = dp(activity, 4);
                card.addView(tvLblEq, l2);

                LinearLayout rowEq = new LinearLayout(activity);
                rowEq.setOrientation(LinearLayout.HORIZONTAL);
                rowEq.setGravity(Gravity.CENTER_VERTICAL);
                eqButtons = new Button[MULTIPLIERS.length];
                int green = Color.parseColor("#28A745");
                for (int i = 0; i < MULTIPLIERS.length; i++) {
                    Button b = makeQuickButton("=" + (MULTIPLIERS[i] * mpInit), green, true, i);
                    eqButtons[i] = b;
                    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (i > 0) bp.leftMargin = gap;
                    rowEq.addView(b, bp);
                }
                card.addView(rowEq);

                cardDivider = new View(activity);
                cardDivider.setBackgroundColor(Color.parseColor("#DEE2E6"));
                LinearLayout.LayoutParams dpLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 1));
                dpLp.topMargin = dp(activity, 9);
                dpLp.bottomMargin = dp(activity, 7);
                card.addView(cardDivider, dpLp);

                tvRuleHeader = new TextView(activity);
                tvRuleHeader.setTextColor(Color.parseColor("#002855"));
                tvRuleHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                tvRuleHeader.setTypeface(tvRuleHeader.getTypeface(), Typeface.BOLD);
                card.addView(tvRuleHeader);

                LinearLayout ruleRow = new LinearLayout(activity);
                ruleRow.setOrientation(LinearLayout.HORIZONTAL);
                ruleRow.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams rrLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rrLp.topMargin = dp(activity, 3);

                tvRuleSummary = new TextView(activity);
                tvRuleSummary.setTextColor(Color.parseColor("#333333"));
                tvRuleSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                ruleRow.addView(tvRuleSummary, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                btnRuleEdit = new Button(activity);
                btnRuleEdit.setAllCaps(false);
                btnRuleEdit.setTextColor(Color.WHITE);
                btnRuleEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                btnRuleEdit.setTypeface(btnRuleEdit.getTypeface(), Typeface.BOLD);
                btnRuleEdit.setMinHeight(0);
                btnRuleEdit.setMinimumHeight(0);
                btnRuleEdit.setMinWidth(0);
                btnRuleEdit.setMinimumWidth(0);
                btnRuleEdit.setPadding(dp(activity, 12), dp(activity, 5), dp(activity, 12), dp(activity, 5));
                btnRuleEdit.setStateListAnimator(null);
                GradientDrawable ebg = new GradientDrawable();
                ebg.setColor(navy);
                ebg.setCornerRadius(dp(activity, 5));
                btnRuleEdit.setBackground(ebg);
                btnRuleEdit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openRuleDialog(activity, new Runnable() {
                            @Override
                            public void run() {
                                refreshRuleSummary();
                                updateEqButtons(lastBalance);
                            }
                        });
                    }
                });
                ruleRow.addView(btnRuleEdit);
                card.addView(ruleRow, rrLp);
            }

            if (cardParent != targetParent) {
                if (card.getParent() instanceof ViewGroup) {
                    try {
                        ((ViewGroup) card.getParent()).removeView(card);
                    } catch (Throwable ignored) {}
                }
                if (card.getParent() != null) {
                    // React Native's recycled/transitioning ViewGroup kept mParent: rebuild cleanly
                    card = null;
                    cardParent = null;
                    cardDivider = null;
                    appliedLang = "";
                    appliedDark = null;
                    appliedMealPrice = -1;
                    lastEqBal = Double.NaN;
                    lastEqDark = null;
                    lastCardWidth = -1;
                    lastCardH = -1;
                    ensureCardIn(targetParent);
                    return;
                }
                ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                targetParent.addView(card, lp);
                cardParent = targetParent;
            }
        }

        private void refreshRuleSummary() {
            if (tvRuleSummary == null) return;
            boolean isEn = "en".equals(getLang());
            String th = getThreshold(activity);
            String tg = getTarget(activity);
            String mp = getMealPrice(activity);
            String txt = isEn
                    ? ("Th: " + th + " ₺ · Tgt: " + tg + " ₺ · Meal: " + mp + " ₺")
                    : ("Alt: " + th + " ₺ · Hedef: " + tg + " ₺ · Yemek: " + mp + " ₺");
            if (!txt.contentEquals(tvRuleSummary.getText())) {
                tvRuleSummary.setText(txt);
            }
        }

        private void applyTheme(boolean dark) {
            if (appliedDark != null && appliedDark == dark) return;
            if (card == null) return;
            appliedDark = dark;

            if (card.getBackground() instanceof GradientDrawable) {
                GradientDrawable bg = (GradientDrawable) card.getBackground();
                bg.setColor(Color.parseColor(dark ? "#1C1C1E" : "#F8F9FA"));
                bg.setStroke(dp(activity, 1), Color.parseColor(dark ? "#2F2F33" : "#DEE2E6"));
            }
            if (tvTitle != null) tvTitle.setTextColor(Color.parseColor(dark ? "#E5E7EB" : "#002855"));
            if (tvLblAdd != null) tvLblAdd.setTextColor(Color.parseColor(dark ? "#9CA3AF" : "#555555"));
            if (tvLblEq != null) tvLblEq.setTextColor(Color.parseColor(dark ? "#9CA3AF" : "#555555"));
            if (tvRuleHeader != null) tvRuleHeader.setTextColor(Color.parseColor(dark ? "#93C5FD" : "#002855"));
            if (tvRuleSummary != null) tvRuleSummary.setTextColor(Color.parseColor(dark ? "#D1D5DB" : "#333333"));
            if (cardDivider != null) cardDivider.setBackgroundColor(Color.parseColor(dark ? "#2F2F33" : "#DEE2E6"));

            if (btnOpenBrowser != null) {
                btnOpenBrowser.setTextColor(Color.parseColor(dark ? "#DBEAFE" : "#002855"));
                if (btnOpenBrowser.getBackground() instanceof GradientDrawable) {
                    GradientDrawable brBg = (GradientDrawable) btnOpenBrowser.getBackground();
                    brBg.setColor(Color.parseColor(dark ? "#1E3A5F" : "#E8F0FE"));
                    brBg.setStroke(dp(activity, 1), Color.parseColor(dark ? "#2B5080" : "#C5D7F2"));
                }
            }
            int addColor = Color.parseColor(dark ? "#1E40AF" : "#002855");
            if (addButtons != null) {
                for (int i = 0; i < addButtons.length; i++) {
                    if (addButtons[i].getBackground() instanceof GradientDrawable) {
                        ((GradientDrawable) addButtons[i].getBackground()).setColor(addColor);
                    }
                }
            }
            if (btnRuleEdit != null && btnRuleEdit.getBackground() instanceof GradientDrawable) {
                ((GradientDrawable) btnRuleEdit.getBackground()).setColor(addColor);
            }
            updateEqButtons(lastBalance);
        }

        private void applyLanguage(String lang) {
            if (lang.equals(appliedLang) || tvTitle == null) return;
            appliedLang = lang;
            if ("en".equals(lang)) {
                tvTitle.setText("Quick Top-Up");
                tvLblAdd.setText("Quick add (top up by amount)");
                tvLblEq.setText("Top up to target (set balance to)");
                tvRuleHeader.setText("Home 'Fill Up' & meal settings");
                btnRuleEdit.setText("Edit");
                if (btnOpenBrowser != null) btnOpenBrowser.setText("Top up in Browser");
            } else {
                tvTitle.setText("Hızlı Yükleme");
                tvLblAdd.setText("Hızlı ekle (tutar kadar yükle)");
                tvLblEq.setText("Bakiyeyi tamamla (bakiye bu değere gelsin)");
                tvRuleHeader.setText("Ana ekran 'Tamamla' ve yemek ayarları");
                btnRuleEdit.setText("Düzenle");
                if (btnOpenBrowser != null) btnOpenBrowser.setText("Tarayıcıda Yükle");
            }
            refreshRuleSummary();
        }

        private void updateEqButtons(double curBal) {
            int mp = getMealPriceInt(activity);
            boolean mpChanged = mp != appliedMealPrice;
            if (mpChanged) {
                appliedMealPrice = mp;
                if (addButtons != null) {
                    for (int i = 0; i < MULTIPLIERS.length; i++) {
                        addButtons[i].setText("+" + (MULTIPLIERS[i] * mp));
                    }
                }
                if (eqButtons != null) {
                    for (int i = 0; i < MULTIPLIERS.length; i++) {
                        eqButtons[i].setText("=" + (MULTIPLIERS[i] * mp));
                    }
                }
            }
            if (eqButtons == null) return;
            boolean dark = isDarkMode(activity);
            if (!mpChanged && lastEqDark != null && lastEqDark == dark && Double.compare(lastEqBal, curBal) == 0) {
                return;
            }
            lastEqBal = curBal;
            lastEqDark = dark;
            int green = Color.parseColor(dark ? "#15803D" : "#28A745");
            int grey = Color.parseColor(dark ? "#374151" : "#ADB5BD");
            int disabledText = dark ? Color.parseColor("#9CA3AF") : Color.WHITE;
            for (int i = 0; i < MULTIPLIERS.length; i++) {
                Button b = eqButtons[i];
                int amtVal = MULTIPLIERS[i] * mp;
                boolean enabled = curBal >= 0 && amtVal > curBal;
                b.setEnabled(enabled);
                b.setAlpha(enabled ? 1f : (dark ? 0.7f : 0.55f));
                b.setTextColor(enabled ? Color.WHITE : disabledText);
                if (b.getBackground() instanceof GradientDrawable) {
                    ((GradientDrawable) b.getBackground()).setColor(enabled ? green : grey);
                }
            }
        }

        private void updateNow() {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (System.currentTimeMillis() < suppressUntilMs) return;

                ScanResult res = scanRes;
                res.reset();
                content.getLocationInWindow(contentLoc);
                res.contentLeft = contentLoc[0];
                res.contentWidth = content.getWidth();
                res.contentHeight = content.getHeight();
                scan(content, res);

                int profileOrder = Math.max(res.cardBalanceOrder, res.logoutOrder);
                boolean onProfile = res.cardBalanceLabel != null
                        && res.logoutText != null
                        && profileOrder > res.webViewOrder
                        && profileOrder > res.drawerOrder
                        && profileOrder > res.homeBalanceOrder;

                int homeTopOrder = Math.max(res.homeBalanceOrder, Math.max(res.eventsOrder, res.addShortcutCardOrder));
                boolean onAddScScreen = !onProfile
                        && res.drawerOrder < 0
                        && res.addScAnchorLabel != null
                        && res.addScItemCount >= 3
                        && res.addScAnchorTop >= 0
                        && res.addScAnchorTop < (int) (res.contentHeight * 0.45f)
                        && res.addScAnchorOrder > res.webViewOrder
                        && res.addScAnchorOrder > homeTopOrder;

                boolean onHome = !onProfile
                        && !onAddScScreen
                        && res.homeBalanceLabel != null
                        && res.homeBalanceValue != null
                        && res.homeBalanceOrder > res.webViewOrder
                        && res.homeBalanceOrder > res.drawerOrder;

                int screenMode = onProfile ? 2 : (onHome ? 1 : 0);
                if (screenMode != lastScreenMode) {
                    lastScreenMode = screenMode;
                    idleTicks = 0;
                }

                if (onHome || onProfile) {
                    wasLoggedIn = true;
                }
                if (res.detectedUserEmail != null) {
                    SharedPreferences sp = securePrefs(activity);
                    String prevUser = sp.getString(KEY_LAST_APP_USER, null);
                    if (prevUser != null && !prevUser.equals(res.detectedUserEmail)) {
                        clearSavedLogin(activity, true);
                    }
                    if (!res.detectedUserEmail.equals(prevUser)) {
                        sp.edit().putString(KEY_LAST_APP_USER, res.detectedUserEmail).apply();
                    }
                }
                if (res.hasLogoutPrompt) {
                    logoutPromptSeenMs = System.currentTimeMillis();
                }
                boolean loggedOutScreen = !onHome && !onProfile && res.drawerOrder < 0 && res.webViewOrder < 0 && res.hasNativeLogin;
                boolean postLogoutLeft = wasLoggedIn && !onHome && !onProfile && res.drawerOrder < 0
                        && logoutPromptSeenMs > 0L
                        && (System.currentTimeMillis() - logoutPromptSeenMs) < 12000L;
                if (loggedOutScreen || postLogoutLeft) {
                    if (hasSavedLogin(activity)) {
                        clearSavedLogin(activity, true);
                    }
                    if (loggedOutScreen) {
                        wasLoggedIn = false;
                        logoutPromptSeenMs = 0L;
                    }
                }

                if (res.settingsLabel != null) {
                    detectedDarkMode = isLightColor(getEffectiveTextColor(res.settingsLabel));
                } else if (res.infoRowLabel != null) {
                    detectedDarkMode = isLightColor(getEffectiveTextColor(res.infoRowLabel));
                } else if (res.portalMenuLabel != null) {
                    detectedDarkMode = isLightColor(getEffectiveTextColor(res.portalMenuLabel));
                } else if (res.eventsLabel != null) {
                    detectedDarkMode = isLightColor(getEffectiveTextColor(res.eventsLabel));
                } else if (res.addShortcutCardLabel != null) {
                    detectedDarkMode = isLightColor(getEffectiveTextColor(res.addShortcutCardLabel));
                } else if (res.addScAnchorLabel != null) {
                    detectedDarkMode = isLightColor(getEffectiveTextColor(res.addScAnchorLabel));
                }

                if (onProfile) {
                    CharSequence lblCs = res.logoutText.getText();
                    String lowOut = lblCs != null ? lblCs.toString().trim().toLowerCase(TR_LOCALE) : "";
                    if (lowOut.equals("logout")) detectedLang = "en";
                    else if (lowOut.contains("oturum") || lowOut.contains("çıkış") || lowOut.contains("cikis")) detectedLang = "tr";
                } else if (onHome) {
                    CharSequence hCs = res.homeBalanceLabel.getText();
                    String lowH = hCs != null ? hCs.toString().trim().toLowerCase(TR_LOCALE) : "";
                    if (lowH.contains("your card")) detectedLang = "en";
                    else if (lowH.contains("kart bakiye")) detectedLang = "tr";
                }

                if (onHome) {
                    updateHomeBar(res);
                    updateHomePinnedShortcuts(res);
                } else {
                    if (homeFillBtn != null && homeFillBtn.getVisibility() != View.GONE) {
                        homeFillBtn.setVisibility(View.GONE);
                    }
                    if (homePinnedList != null && homePinnedList.getVisibility() != View.GONE) {
                        homePinnedList.setVisibility(View.GONE);
                    }
                    if (lastHomeBalanceValue != null && lastHomeBalanceValue.getTranslationX() != 0f) {
                        lastHomeBalanceValue.setTranslationX(0f);
                    }
                }

                if (onAddScScreen) {
                    updateAddShortcutScreen(res);
                } else if (addScSubList != null && addScSubList.getVisibility() != View.GONE) {
                    addScSubList.setVisibility(View.GONE);
                }

                if (onProfile) {
                    updateProfileCard(res);
                } else {
                    if (res.cardBalanceLabel != null && res.logoutText != null) {
                        android.util.Log.d("ITU_PROF", "blocked profOrder=" + profileOrder + " wvOrder=" + res.webViewOrder + " drOrder=" + res.drawerOrder + " homeOrder=" + res.homeBalanceOrder);
                    }
                    if (card != null && card.getVisibility() != View.GONE) {
                        card.setVisibility(View.GONE);
                    }
                }

                boolean onDrawer = res.drawerOrder >= 0 && res.portalMenuLabel != null && res.drawerOrder > res.webViewOrder;
                if (onDrawer) {
                    updateDrawerShortcuts(res);
                } else if (drawerSubList != null && drawerSubList.getVisibility() != View.GONE) {
                    drawerSubList.setVisibility(View.GONE);
                }

                boolean onFinalSchedule = res.finalDateLabel != null
                        && res.finalDateOrder > res.webViewOrder
                        && res.finalDateOrder > res.drawerOrder
                        && !onHome && !onProfile && !onAddScScreen;
                if (onFinalSchedule) {
                    CharSequence fdCs = res.finalDateLabel.getText();
                    String lowFd = fdCs != null ? fdCs.toString().trim().toLowerCase(TR_LOCALE) : "";
                    if (lowFd.contains("exam date")) detectedLang = "en";
                    else if (lowFd.contains("final tarihi")) detectedLang = "tr";
                    updateFinalScheduleButton(res);
                } else if (finalAddAllBtn != null && finalAddAllBtn.getVisibility() != View.GONE) {
                    finalAddAllBtn.setVisibility(View.GONE);
                }
            } catch (Throwable t) {
                android.util.Log.w("ITU_PROF", "updateNow error", t);
            }
        }

        private void collectVisibleTexts(View v, List<String> out) {
            if (v == null || v.getVisibility() != View.VISIBLE) return;
            Object tag = v.getTag();
            if (FINAL_ADD_BTN_TAG.equals(tag) || OVERLAY_TAG.equals(tag) || HOME_BTN_TAG.equals(tag)
                    || DRAWER_SUB_TAG.equals(tag) || ADD_SC_SUB_TAG.equals(tag) || HOME_PINNED_TAG.equals(tag)) return;
            if (v instanceof TextView) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null) {
                    String t = cs.toString().trim();
                    if (!t.isEmpty()) out.add(t);
                }
                return;
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    collectVisibleTexts(vg.getChildAt(i), out);
                }
            }
        }

        private List<CalendarDialogHelper.FinalExamItem> parseFinalExamsFromScreen(ViewGroup root) {
            List<String> texts = new ArrayList<String>();
            collectVisibleTexts(root, texts);
            List<CalendarDialogHelper.FinalExamItem> out = new ArrayList<CalendarDialogHelper.FinalExamItem>();
            int n = texts.size();
            for (int i = 0; i < n; i++) {
                String low = texts.get(i).toLowerCase(TR_LOCALE);
                if (!low.equals("crn")) continue;
                String crn = (i + 1 < n) ? texts.get(i + 1) : "";
                String courseName = "";
                String courseCode = "";
                String dateRaw = "";
                StringBuilder locSb = new StringBuilder();
                int j = i + 2;
                while (j < n) {
                    String cur = texts.get(j);
                    String cl = cur.toLowerCase(TR_LOCALE);
                    if (cl.equals("crn")) break;
                    if (cl.equals("course name") || cl.equals("ders adı")) {
                        if (j + 1 < n) courseName = texts.get(++j);
                    } else if (cl.equals("course code") || cl.equals("ders kodu")) {
                        if (j + 1 < n) courseCode = texts.get(++j);
                    } else if (cl.equals("final exam date") || cl.equals("final tarihi")) {
                        if (j + 1 < n) dateRaw = texts.get(++j);
                    } else if (cl.equals("final exam place") || cl.equals("final yeri")) {
                        j++;
                        while (j < n) {
                            String lTxt = texts.get(j);
                            String ll = lTxt.toLowerCase(TR_LOCALE);
                            if (ll.equals("crn") || ll.equals("course name") || ll.equals("ders adı")
                                    || ll.equals("course code") || ll.equals("ders kodu")
                                    || ll.equals("final exam date") || ll.equals("final tarihi")) {
                                break;
                            }
                            if (locSb.length() > 0) locSb.append(", ");
                            locSb.append(lTxt);
                            j++;
                        }
                        break;
                    }
                    j++;
                }
                if (!courseCode.isEmpty() || !courseName.isEmpty()) {
                    long[] range = CalendarDialogHelper.parseFinalDateRange(dateRaw);
                    out.add(new CalendarDialogHelper.FinalExamItem(
                            crn, courseName, courseCode, dateRaw, locSb.toString(), range[0], range[1]));
                }
                i = Math.max(i, j - 1);
            }
            return out;
        }

        private ViewGroup findLowestCommonAncestor(View a, View b) {
            if (a == null || b == null) return null;
            java.util.HashSet<View> ancestors = new java.util.HashSet<View>();
            View cur = a;
            while (cur != null) {
                ancestors.add(cur);
                if (cur == content) break;
                cur = (cur.getParent() instanceof View) ? (View) cur.getParent() : null;
            }
            cur = b;
            while (cur != null) {
                if (cur instanceof ViewGroup && ancestors.contains(cur)) {
                    return (ViewGroup) cur;
                }
                if (cur == content) break;
                cur = (cur.getParent() instanceof View) ? (View) cur.getParent() : null;
            }
            return null;
        }

        private void updateFinalScheduleButton(ScanResult res) {
            TextView anchorTv = res.finalDateLabel;
            if (anchorTv == null) return;

            ViewGroup listContainer = findLowestCommonAncestor(res.finalScreenTitle, anchorTv);
            if (listContainer == null || listContainer == content) {
                // Fallback: walk up to the ScrollView content child, then step down if needed
                View cur = anchorTv;
                int g = 0;
                while (cur.getParent() instanceof ViewGroup && g < 10) {
                    ViewGroup p = (ViewGroup) cur.getParent();
                    if (p == content) break;
                    if (p.getClass().getSimpleName().contains("Scroll")) {
                        if (cur instanceof ViewGroup) listContainer = (ViewGroup) cur;
                        break;
                    }
                    cur = p;
                    g++;
                }
            }
            if (listContainer == null) return;

            // Find the direct child of listContainer containing the first CRN (top of Exam Card 1)
            View crnAnchor = res.finalFirstCrnLabel != null ? res.finalFirstCrnLabel : anchorTv;
            View firstCrnChild = crnAnchor;
            while (firstCrnChild.getParent() instanceof View && firstCrnChild.getParent() != listContainer) {
                firstCrnChild = (View) firstCrnChild.getParent();
            }
            if (firstCrnChild.getParent() != listContainer) return;

            int listW = listContainer.getWidth();
            if (listW <= 0) return;

            // Find Picker 2 (semester dropdown right above Exam Card 1) and Exam Card 1's top border box
            int crnTop = firstCrnChild.getTop();
            int insertTop = crnTop;
            int btnLeft = -1;
            int btnW = -1;
            View outerCardBg = null;
            int childCount = listContainer.getChildCount();
            int pickerBottom = -1;
            for (int i = 0; i < childCount; i++) {
                View ch = listContainer.getChildAt(i);
                if (ch == finalAddAllBtn) continue;
                int ct = ch.getTop();
                int cb = ch.getBottom();
                int cw = ch.getWidth();
                int chH = ch.getHeight();
                // Outer card background box spans from above the title down past the exam cards
                if (ct < crnTop - dp(activity, 80) && cb > crnTop + dp(activity, 60) && cw > listW * 0.8) {
                    outerCardBg = ch;
                    continue;
                }
                // Picker rows sit above CRN with height ~40-75dp and width > 70%
                if (cb <= crnTop && chH >= dp(activity, 32) && chH <= dp(activity, 85) && cw > listW * 0.7) {
                    if (cb > pickerBottom) {
                        pickerBottom = cb;
                        btnLeft = ch.getLeft();
                        btnW = cw;
                    }
                }
                // Exam Card 1's own border box starts just above CRN (within 40dp) and extends below CRN
                if (ct >= (pickerBottom > 0 ? pickerBottom - dp(activity, 4) : crnTop - dp(activity, 40))
                        && ct <= crnTop && cb > crnTop + dp(activity, 40) && cw > listW * 0.7) {
                    if (ct < insertTop) {
                        insertTop = ct;
                        if (btnLeft < 0) {
                            btnLeft = ch.getLeft();
                            btnW = cw;
                        }
                    }
                }
            }

            if (finalAddAllBtn == null) {
                finalAddAllBtn = new Button(activity);
                finalAddAllBtn.setTag(FINAL_ADD_BTN_TAG);
                finalAddAllBtn.setAllCaps(false);
                finalAddAllBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                finalAddAllBtn.setTypeface(finalAddAllBtn.getTypeface(), Typeface.BOLD);
                finalAddAllBtn.setMinHeight(0);
                finalAddAllBtn.setMinimumHeight(0);
                finalAddAllBtn.setStateListAnimator(null);
                finalAddAllBtn.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 14), dp(activity, 10));
                finalAddAllBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ViewGroup scanRoot = finalAddAllParent != null ? finalAddAllParent : content;
                        List<CalendarDialogHelper.FinalExamItem> exams = parseFinalExamsFromScreen(scanRoot);
                        CalendarDialogHelper.openFinalExamsDialog(activity, exams);
                    }
                });
            }
            if (finalAddAllParent != listContainer) {
                if (finalAddAllBtn.getParent() instanceof ViewGroup) {
                    try {
                        ((ViewGroup) finalAddAllBtn.getParent()).removeView(finalAddAllBtn);
                    } catch (Throwable ignored) {}
                }
                if (finalAddAllBtn.getParent() != null) {
                    finalAddAllBtn = null;
                    finalAddAllParent = null;
                    lastFinalBtnKey = "";
                    updateFinalScheduleButton(res);
                    return;
                }
                listContainer.addView(finalAddAllBtn, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                finalAddAllParent = listContainer;
                lastFinalBtnKey = "";
            }

            boolean isEn = "en".equals(getLang());
            boolean dark = isDarkMode(activity);
            String key = (isEn ? "en|" : "tr|") + (dark ? "d" : "l");
            boolean rebuilt = false;
            if (!key.equals(lastFinalBtnKey)) {
                lastFinalBtnKey = key;
                rebuilt = true;
                finalAddAllBtn.setText(isEn ? "+ Add All Dates to Calendar" : "+ Tüm Tarihleri Takvime Ekle");
                finalAddAllBtn.setTextColor(Color.WHITE);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Color.parseColor(dark ? "#2563EB" : "#002855"));
                bg.setCornerRadius(dp(activity, 6));
                finalAddAllBtn.setBackground(bg);
            }

            if (btnLeft < 0 || btnW <= dp(activity, 120)) {
                int padH = dp(activity, 28);
                btnLeft = padH;
                btnW = Math.max(dp(activity, 140), listW - padH * 2);
            }
            int btnTop = (pickerBottom > 0) ? (pickerBottom + dp(activity, 2)) : insertTop;

            if (rebuilt || lastFinalBtnW != btnW || lastFinalBtnH <= 0 || finalAddAllBtn.getVisibility() != View.VISIBLE) {
                finalAddAllBtn.measure(
                        View.MeasureSpec.makeMeasureSpec(btnW, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                lastFinalBtnH = finalAddAllBtn.getMeasuredHeight();
                lastFinalBtnW = btnW;
                lastFinalBtnTop = btnTop;
                finalAddAllBtn.layout(btnLeft, btnTop, btnLeft + btnW, btnTop + lastFinalBtnH);
            } else if (lastFinalBtnTop != btnTop) {
                lastFinalBtnTop = btnTop;
                finalAddAllBtn.layout(btnLeft, btnTop, btnLeft + btnW, btnTop + lastFinalBtnH);
            }
            finalAddAllBtn.setTranslationX(0f);
            finalAddAllBtn.setTranslationY(0f);
            if (finalAddAllBtn.getVisibility() != View.VISIBLE) {
                finalAddAllBtn.setVisibility(View.VISIBLE);
                finalAddAllBtn.bringToFront();
            }

            int desiredCardTop = btnTop + lastFinalBtnH + dp(activity, 12);
            int shiftPx = Math.max(lastFinalBtnH + dp(activity, 12), desiredCardTop - insertTop);
            listContainer.setClipChildren(false);
            for (int i = 0; i < childCount; i++) {
                View ch = listContainer.getChildAt(i);
                if (ch == finalAddAllBtn || ch == outerCardBg) continue;
                if (ch.getTop() >= insertTop - dp(activity, 2)) {
                    if (Math.abs(ch.getTranslationY() - shiftPx) > 1f) {
                        ch.setTranslationY(shiftPx);
                    }
                } else if (ch.getTranslationY() != 0f) {
                    ch.setTranslationY(0f);
                }
            }
            if (outerCardBg != null) {
                extendCardBottom(outerCardBg, shiftPx);
            }
            extendCardBottom(listContainer, shiftPx);
            View up = listContainer;
            for (int k = 0; k < 5; k++) {
                if (!(up.getParent() instanceof ViewGroup)) break;
                ViewGroup p = (ViewGroup) up.getParent();
                if (p == content) break;
                if (up instanceof ViewGroup) {
                    ((ViewGroup) up).setClipChildren(false);
                    ((ViewGroup) up).setClipToPadding(false);
                }
                if (p.getClass().getSimpleName().contains("Scroll")) {
                    if (up.getPaddingBottom() != shiftPx) {
                        up.setPadding(up.getPaddingLeft(), up.getPaddingTop(), up.getPaddingRight(), shiftPx);
                    }
                    extendCardBottom(up, shiftPx);
                    break;
                }
                extendCardBottom(up, shiftPx);
                up = p;
            }
        }

        private void updateDrawerShortcuts(ScanResult res) {
            TextView portalTv = res.portalMenuLabel;
            if (portalTv == null || !(portalTv.getParent() instanceof View)) return;
            View portalRow = (View) portalTv.getParent();
            if (!(portalRow.getParent() instanceof ViewGroup)) return;
            ViewGroup drawerList = (ViewGroup) portalRow.getParent();
            lastPortalMenuLabel = portalTv;

            List<PortalShortcut> list = getPortalShortcuts(activity);
            int rowBottom = portalRow.getBottom();
            if (list.isEmpty()) {
                if (drawerSubList != null && drawerSubList.getVisibility() != View.GONE) {
                    drawerSubList.setVisibility(View.GONE);
                }
                int cnt = drawerList.getChildCount();
                for (int i = 0; i < cnt; i++) {
                    View ch = drawerList.getChildAt(i);
                    if (ch == drawerSubList) continue;
                    if (ch.getTop() >= rowBottom && ch.getTranslationY() != 0f) {
                        ch.setTranslationY(0f);
                    }
                }
                lastDrawerShortcutsKey = "";
                lastDrawerSubH = 0;
                View upReset = drawerList;
                for (int k = 0; k < 4; k++) {
                    if (!(upReset.getParent() instanceof ViewGroup)) break;
                    ViewGroup p = (ViewGroup) upReset.getParent();
                    if (p == content) break;
                    if (p.getClass().getSimpleName().contains("Scroll")) {
                        if (upReset.getPaddingBottom() != 0) {
                            upReset.setPadding(upReset.getPaddingLeft(), upReset.getPaddingTop(), upReset.getPaddingRight(), 0);
                        }
                        break;
                    }
                    upReset = p;
                }
                return;
            }

            if (drawerSubList == null) {
                drawerSubList = new LinearLayout(activity);
                drawerSubList.setTag(DRAWER_SUB_TAG);
                drawerSubList.setOrientation(LinearLayout.VERTICAL);
            }
            if (drawerSubParent != drawerList) {
                if (drawerSubList.getParent() instanceof ViewGroup) {
                    try {
                        ((ViewGroup) drawerSubList.getParent()).removeView(drawerSubList);
                    } catch (Throwable ignored) {}
                }
                if (drawerSubList.getParent() != null) {
                    drawerSubList = null;
                    drawerSubParent = null;
                    lastDrawerShortcutsKey = "";
                    updateDrawerShortcuts(res);
                    return;
                }
                drawerList.addView(drawerSubList, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                drawerSubParent = drawerList;
                lastDrawerShortcutsKey = "";
            }

            boolean dark = isDarkMode(activity);
            StringBuilder keySb = new StringBuilder(dark ? "d|" : "l|");
            for (PortalShortcut sc : list) {
                keySb.append(sc.title).append('\t').append(sc.url).append('\n');
            }
            String curKey = keySb.toString();
            boolean rebuilt = false;
            if (!curKey.equals(lastDrawerShortcutsKey)) {
                lastDrawerShortcutsKey = curKey;
                rebuilt = true;
                drawerSubList.setBackgroundColor(Color.parseColor(dark ? "#161616" : "#F8FAFC"));
                drawerSubList.removeAllViews();
                for (int i = 0; i < list.size(); i++) {
                    final PortalShortcut sc = list.get(i);
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(activity, 52), dp(activity, 11), dp(activity, 16), dp(activity, 11));
                    row.setClickable(true);
                    row.setFocusable(true);

                    TextView arrow = new TextView(activity);
                    arrow.setText("↳");
                    arrow.setTextColor(Color.parseColor(dark ? "#3B82F6" : "#2563EB"));
                    arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                    arrow.setPadding(0, 0, dp(activity, 10), 0);
                    row.addView(arrow);

                    TextView titleTv = new TextView(activity);
                    titleTv.setText(sc.title);
                    titleTv.setTextColor(Color.parseColor(dark ? "#F3F4F6" : "#1F2937"));
                    titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                    titleTv.setSingleLine(true);
                    row.addView(titleTv, new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    row.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            setPendingPortalUrl(sc.url);
                            suppressUntilMs = System.currentTimeMillis() + 1200L;
                            if (lastPortalMenuLabel != null) {
                                dispatchRealTap(lastPortalMenuLabel, 40);
                            }
                        }
                    });
                    row.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            boolean isEn = "en".equals(getLang());
                            new AlertDialog.Builder(activity, dialogTheme(activity))
                                    .setTitle(isEn ? "Remove shortcut?" : "Kısayolu kaldır?")
                                    .setMessage(sc.title)
                                    .setNegativeButton(isEn ? "Cancel" : "İptal", null)
                                    .setPositiveButton(isEn ? "Remove" : "Kaldır", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            removePortalShortcut(activity, sc.url);
                                            scheduleUpdate();
                                        }
                                    })
                                    .show();
                            return true;
                        }
                    });
                    drawerSubList.addView(row, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                    View div = new View(activity);
                    div.setBackgroundColor(Color.parseColor(dark ? "#2A2A2A" : "#E5E7EB"));
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 0.7f)));
                    dlp.leftMargin = dp(activity, 48);
                    drawerSubList.addView(div, dlp);
                }
            }

            int listW = drawerList.getWidth();
            if (listW <= 0) return;
            if (rebuilt || lastDrawerSubW != listW || lastDrawerSubH <= 0 || drawerSubList.getVisibility() != View.VISIBLE) {
                drawerSubList.measure(
                        View.MeasureSpec.makeMeasureSpec(listW, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                lastDrawerSubH = drawerSubList.getMeasuredHeight();
                lastDrawerSubW = listW;
                lastDrawerSubTop = rowBottom;
                drawerSubList.layout(0, rowBottom, listW, rowBottom + lastDrawerSubH);
            } else if (lastDrawerSubTop != rowBottom) {
                lastDrawerSubTop = rowBottom;
                drawerSubList.layout(0, rowBottom, listW, rowBottom + lastDrawerSubH);
            }

            drawerSubList.setTranslationX(0f);
            drawerSubList.setTranslationY(0f);
            if (drawerSubList.getVisibility() != View.VISIBLE) {
                drawerSubList.setVisibility(View.VISIBLE);
                drawerSubList.bringToFront();
            }

            drawerList.setClipChildren(false);
            int cnt = drawerList.getChildCount();
            for (int i = 0; i < cnt; i++) {
                View ch = drawerList.getChildAt(i);
                if (ch == drawerSubList) continue;
                if (ch.getTop() >= rowBottom) {
                    if (Math.abs(ch.getTranslationY() - lastDrawerSubH) > 1f) {
                        ch.setTranslationY(lastDrawerSubH);
                    }
                }
            }
            extendCardBottom(drawerList, lastDrawerSubH);
            View up = drawerList;
            for (int k = 0; k < 4; k++) {
                if (!(up.getParent() instanceof ViewGroup)) break;
                ViewGroup p = (ViewGroup) up.getParent();
                if (p == content) break;
                if (up instanceof ViewGroup) {
                    ((ViewGroup) up).setClipChildren(false);
                    ((ViewGroup) up).setClipToPadding(false);
                }
                if (p.getClass().getSimpleName().contains("Scroll")) {
                    if (up.getPaddingBottom() != lastDrawerSubH) {
                        up.setPadding(up.getPaddingLeft(), up.getPaddingTop(), up.getPaddingRight(), lastDrawerSubH);
                    }
                    extendCardBottom(up, lastDrawerSubH);
                    break;
                }
                extendCardBottom(up, lastDrawerSubH);
                up = p;
            }
        }

        private void updateAddShortcutScreen(ScanResult res) {
            TextView anchorTv = res.addScPortalLabel != null ? res.addScPortalLabel : res.addScAnchorLabel;
            if (anchorTv == null || !(anchorTv.getParent() instanceof View)) return;
            View anchorRow = (View) anchorTv.getParent();
            if (!(anchorRow.getParent() instanceof ViewGroup)) return;
            ViewGroup listContainer = (ViewGroup) anchorRow.getParent();
            int insertTop = (res.addScPortalLabel != null) ? anchorRow.getBottom() : 0;

            List<PortalShortcut> unpinned = getPortalShortcutsByPinned(activity, false);
            if (unpinned.isEmpty()) {
                if (addScSubList != null && addScSubList.getVisibility() != View.GONE) {
                    addScSubList.setVisibility(View.GONE);
                }
                int cnt = listContainer.getChildCount();
                for (int i = 0; i < cnt; i++) {
                    View ch = listContainer.getChildAt(i);
                    if (ch == addScSubList) continue;
                    if (ch.getTranslationY() != 0f) ch.setTranslationY(0f);
                }
                lastAddScKey = "";
                lastAddScH = 0;
                return;
            }

            if (addScSubList == null) {
                addScSubList = new LinearLayout(activity);
                addScSubList.setTag(ADD_SC_SUB_TAG);
                addScSubList.setOrientation(LinearLayout.VERTICAL);
            }
            if (addScSubParent != listContainer) {
                if (addScSubList.getParent() instanceof ViewGroup) {
                    try {
                        ((ViewGroup) addScSubList.getParent()).removeView(addScSubList);
                    } catch (Throwable ignored) {}
                }
                if (addScSubList.getParent() != null) {
                    addScSubList = null;
                    addScSubParent = null;
                    lastAddScKey = "";
                    lastAddScH = 0;
                    lastAddScTop = -1;
                    lastAddScW = -1;
                    updateAddShortcutScreen(res);
                    return;
                }
                listContainer.addView(addScSubList, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                addScSubParent = listContainer;
                lastAddScKey = "";
            }

            boolean isEn = "en".equals(getLang());
            boolean dark = isDarkMode(activity);
            boolean underPortal = (res.addScPortalLabel != null);
            StringBuilder keySb = new StringBuilder((isEn ? "en|" : "tr|") + (dark ? "d|" : "l|") + (underPortal ? "p|" : "t|"));
            for (PortalShortcut sc : unpinned) {
                keySb.append(sc.title).append('\t').append(sc.url).append('\n');
            }
            String curKey = keySb.toString();
            boolean rebuilt = false;
            if (!curKey.equals(lastAddScKey)) {
                lastAddScKey = curKey;
                rebuilt = true;
                addScSubList.setBackgroundColor(Color.parseColor(dark ? "#161616" : (underPortal ? "#F8FAFC" : "#FFFFFF")));
                addScSubList.removeAllViews();
                for (int i = 0; i < unpinned.size(); i++) {
                    final PortalShortcut sc = unpinned.get(i);
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(activity, underPortal ? 52 : 24), dp(activity, 13), dp(activity, 20), dp(activity, 13));
                    row.setClickable(true);
                    row.setFocusable(true);

                    TextView iconTv = new TextView(activity);
                    iconTv.setText("↳");
                    iconTv.setTextColor(Color.parseColor(dark ? "#3B82F6" : "#2563EB"));
                    iconTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, underPortal ? 15 : 18);
                    iconTv.setGravity(Gravity.CENTER);
                    iconTv.setPadding(0, 0, dp(activity, underPortal ? 10 : 16), 0);
                    row.addView(iconTv);

                    TextView titleTv = new TextView(activity);
                    titleTv.setText(sc.title);
                    titleTv.setTextColor(Color.parseColor(dark ? "#F3F4F6" : "#111827"));
                    titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                    if (!underPortal) titleTv.setTypeface(titleTv.getTypeface(), Typeface.BOLD);
                    titleTv.setSingleLine(true);
                    row.addView(titleTv, new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    if (!underPortal) {
                        TextView badgeTv = new TextView(activity);
                        badgeTv.setText("İTÜ Portal");
                        badgeTv.setTextColor(Color.parseColor(dark ? "#60A5FA" : "#2563EB"));
                        badgeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                        row.addView(badgeTv);
                    }

                    row.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            setPortalShortcutPinned(activity, sc.url, true);
                            boolean en = "en".equals(getLang());
                            Toast.makeText(activity,
                                    en ? ("Added to Home: " + sc.title) : ("Ana ekrana eklendi: " + sc.title),
                                    Toast.LENGTH_SHORT).show();
                            try {
                                activity.onBackPressed();
                            } catch (Throwable ignored) {
                            }
                        }
                    });
                    addScSubList.addView(row, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                    View div = new View(activity);
                    div.setBackgroundColor(Color.parseColor(dark ? "#2A2A2A" : "#E5E7EB"));
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(activity, 0.7f)));
                    if (underPortal) dlp.leftMargin = dp(activity, 48);
                    addScSubList.addView(div, dlp);
                }
            }

            int listW = listContainer.getWidth();
            if (listW <= 0) return;
            if (rebuilt || lastAddScW != listW || lastAddScH <= 0 || addScSubList.getVisibility() != View.VISIBLE) {
                addScSubList.measure(
                        View.MeasureSpec.makeMeasureSpec(listW, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                lastAddScH = addScSubList.getMeasuredHeight();
                lastAddScW = listW;
                lastAddScTop = insertTop;
                addScSubList.layout(0, insertTop, listW, insertTop + lastAddScH);
            } else if (lastAddScTop != insertTop) {
                lastAddScTop = insertTop;
                addScSubList.layout(0, insertTop, listW, insertTop + lastAddScH);
            }
            addScSubList.setTranslationX(0f);
            addScSubList.setTranslationY(0f);
            if (addScSubList.getVisibility() != View.VISIBLE) {
                addScSubList.setVisibility(View.VISIBLE);
                addScSubList.bringToFront();
            }

            listContainer.setClipChildren(false);
            int cnt = listContainer.getChildCount();
            for (int i = 0; i < cnt; i++) {
                View ch = listContainer.getChildAt(i);
                if (ch == addScSubList) continue;
                if (ch.getTop() >= insertTop) {
                    if (Math.abs(ch.getTranslationY() - lastAddScH) > 1f) {
                        ch.setTranslationY(lastAddScH);
                    }
                } else if (ch.getTranslationY() != 0f) {
                    ch.setTranslationY(0f);
                }
            }
            extendCardBottom(listContainer, lastAddScH);
            View up = listContainer;
            for (int k = 0; k < 4; k++) {
                if (!(up.getParent() instanceof ViewGroup)) break;
                ViewGroup p = (ViewGroup) up.getParent();
                if (p == content) break;
                if (up instanceof ViewGroup) {
                    ((ViewGroup) up).setClipChildren(false);
                    ((ViewGroup) up).setClipToPadding(false);
                }
                if (p.getClass().getSimpleName().contains("Scroll")) {
                    if (up.getPaddingBottom() != lastAddScH) {
                        up.setPadding(up.getPaddingLeft(), up.getPaddingTop(), up.getPaddingRight(), lastAddScH);
                    }
                    extendCardBottom(up, lastAddScH);
                    break;
                }
                extendCardBottom(up, lastAddScH);
                up = p;
            }
        }

        private void updateHomePinnedShortcuts(ScanResult res) {
            TextView addCardTv = res.addShortcutCardLabel;
            if (addCardTv == null) return;
            int screenW = content.getWidth();
            View addCard = addCardTv;
            int g = 0;
            while (addCard.getParent() instanceof View && g < 4) {
                View p = (View) addCard.getParent();
                if (p.getWidth() > screenW * 0.75 && p.getHeight() < dp(activity, 110)) {
                    addCard = p;
                    g++;
                } else {
                    break;
                }
            }
            if (!(addCard.getParent() instanceof ViewGroup)) return;
            ViewGroup cardsContainer = (ViewGroup) addCard.getParent();

            List<PortalShortcut> pinned = getPortalShortcutsByPinned(activity, true);
            int addTop = addCard.getTop();
            if (pinned.isEmpty()) {
                if (homePinnedList != null && homePinnedList.getVisibility() != View.GONE) {
                    homePinnedList.setVisibility(View.GONE);
                }
                int cnt = cardsContainer.getChildCount();
                for (int i = 0; i < cnt; i++) {
                    View ch = cardsContainer.getChildAt(i);
                    if (ch == homePinnedList) continue;
                    if (ch.getTop() >= addTop - dp(activity, 2) && ch.getTranslationY() != 0f) {
                        ch.setTranslationY(0f);
                    }
                }
                lastHomePinnedKey = "";
                lastHomePinnedH = 0;
                return;
            }

            if (homePinnedList == null) {
                homePinnedList = new LinearLayout(activity);
                homePinnedList.setTag(HOME_PINNED_TAG);
                homePinnedList.setOrientation(LinearLayout.VERTICAL);
            }
            if (homePinnedParent != cardsContainer) {
                if (homePinnedList.getParent() instanceof ViewGroup) {
                    try {
                        ((ViewGroup) homePinnedList.getParent()).removeView(homePinnedList);
                    } catch (Throwable ignored) {}
                }
                if (homePinnedList.getParent() != null) {
                    homePinnedList = null;
                    homePinnedParent = null;
                    lastHomePinnedKey = "";
                    updateHomePinnedShortcuts(res);
                    return;
                }
                cardsContainer.addView(homePinnedList, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                homePinnedParent = cardsContainer;
                lastHomePinnedKey = "";
            }

            boolean isEn = "en".equals(getLang());
            boolean dark = isDarkMode(activity);
            StringBuilder keySb = new StringBuilder((isEn ? "en|" : "tr|") + (dark ? "d|" : "l|"));
            for (PortalShortcut sc : pinned) {
                keySb.append(sc.title).append('\t').append(sc.url).append('\n');
            }
            String curKey = keySb.toString();
            boolean rebuilt = false;
            if (!curKey.equals(lastHomePinnedKey)) {
                lastHomePinnedKey = curKey;
                rebuilt = true;
                homePinnedList.removeAllViews();
                for (int i = 0; i < pinned.size(); i++) {
                    final PortalShortcut sc = pinned.get(i);
                    LinearLayout item = new LinearLayout(activity);
                    item.setOrientation(LinearLayout.HORIZONTAL);
                    item.setGravity(Gravity.CENTER_VERTICAL);
                    item.setClickable(true);
                    item.setFocusable(true);

                    GradientDrawable ibg = new GradientDrawable();
                    ibg.setColor(dark ? Color.parseColor("#161616") : Color.WHITE);
                    ibg.setStroke(dp(activity, 1), Color.parseColor(dark ? "#2A2A2A" : "#E5E7EB"));
                    item.setBackground(ibg);

                    TextView iconBox = new TextView(activity);
                    iconBox.setText("↳");
                    iconBox.setTextColor(Color.parseColor(dark ? "#3B82F6" : "#2563EB"));
                    iconBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                    iconBox.setGravity(Gravity.CENTER);
                    item.addView(iconBox, new LinearLayout.LayoutParams(
                            dp(activity, 56), dp(activity, 56)));

                    View vDiv = new View(activity);
                    vDiv.setBackgroundColor(Color.parseColor(dark ? "#2A2A2A" : "#E5E7EB"));
                    item.addView(vDiv, new LinearLayout.LayoutParams(
                            dp(activity, 1), dp(activity, 56)));

                    LinearLayout txtCol = new LinearLayout(activity);
                    txtCol.setOrientation(LinearLayout.VERTICAL);
                    txtCol.setGravity(Gravity.CENTER_VERTICAL);
                    txtCol.setPadding(dp(activity, 16), dp(activity, 8), dp(activity, 12), dp(activity, 8));

                    TextView tMain = new TextView(activity);
                    tMain.setText(sc.title);
                    tMain.setTextColor(dark ? Color.WHITE : Color.BLACK);
                    tMain.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                    tMain.setTypeface(tMain.getTypeface(), Typeface.BOLD);
                    tMain.setSingleLine(true);
                    txtCol.addView(tMain);

                    TextView tSub = new TextView(activity);
                    tSub.setText(isEn ? "You can access this ITU Portal shortcut here." : "Bu İTÜ Portal kısayoluna buradan erişebilirsiniz.");
                    tSub.setTextColor(Color.parseColor(dark ? "#9CA3AF" : "#6B7280"));
                    tSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    tSub.setSingleLine(true);
                    txtCol.addView(tSub);

                    item.addView(txtCol, new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                    item.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            setPendingPortalUrl(sc.url);
                            suppressUntilMs = System.currentTimeMillis() + 1200L;
                            View tapTarget = lastHomeBalanceValue != null ? lastHomeBalanceValue : res.homeBalanceLabel;
                            if (tapTarget != null) {
                                dispatchRealTap(tapTarget, 40);
                            }
                        }
                    });
                    item.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            boolean en = "en".equals(getLang());
                            new AlertDialog.Builder(activity, dialogTheme(activity))
                                    .setTitle(en ? "Remove from Home?" : "Ana ekrandan kaldır?")
                                    .setMessage(sc.title)
                                    .setNegativeButton(en ? "Cancel" : "İptal", null)
                                    .setPositiveButton(en ? "Remove" : "Kaldır", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            setPortalShortcutPinned(activity, sc.url, false);
                                            scheduleUpdate();
                                        }
                                    })
                                    .show();
                            return true;
                        }
                    });

                    LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    ilp.bottomMargin = dp(activity, 10);
                    homePinnedList.addView(item, ilp);
                }
            }

            int cardLeft = addCard.getLeft();
            int cardW = addCard.getWidth();
            if (cardW <= 0) return;
            if (rebuilt || lastHomePinnedW != cardW || lastHomePinnedH <= 0 || homePinnedList.getVisibility() != View.VISIBLE) {
                homePinnedList.measure(
                        View.MeasureSpec.makeMeasureSpec(cardW, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                lastHomePinnedH = homePinnedList.getMeasuredHeight();
                lastHomePinnedW = cardW;
                lastHomePinnedTop = addTop;
                homePinnedList.layout(cardLeft, addTop, cardLeft + cardW, addTop + lastHomePinnedH);
            } else if (lastHomePinnedTop != addTop) {
                lastHomePinnedTop = addTop;
                homePinnedList.layout(cardLeft, addTop, cardLeft + cardW, addTop + lastHomePinnedH);
            }

            homePinnedList.setTranslationX(0f);
            homePinnedList.setTranslationY(0f);
            if (homePinnedList.getVisibility() != View.VISIBLE) {
                homePinnedList.setVisibility(View.VISIBLE);
                homePinnedList.bringToFront();
            }

            cardsContainer.setClipChildren(false);
            int cnt = cardsContainer.getChildCount();
            for (int i = 0; i < cnt; i++) {
                View ch = cardsContainer.getChildAt(i);
                if (ch == homePinnedList) continue;
                boolean sameColumn = Math.abs(ch.getLeft() - cardLeft) < dp(activity, 24);
                if (sameColumn && ch.getTop() >= addTop - dp(activity, 2)) {
                    if (Math.abs(ch.getTranslationY() - lastHomePinnedH) > 1f) {
                        ch.setTranslationY(lastHomePinnedH);
                    }
                } else if (ch.getTranslationY() != 0f) {
                    ch.setTranslationY(0f);
                }
            }
            extendCardBottom(cardsContainer, lastHomePinnedH);
            View up = cardsContainer;
            for (int k = 0; k < 4; k++) {
                if (up.getParent() instanceof ViewGroup) {
                    ViewGroup p = (ViewGroup) up.getParent();
                    if (p == content) break;
                    String clsName = p.getClass().getSimpleName();
                    if (clsName.contains("Horizontal") || clsName.contains("Pager")) {
                        break;
                    }
                    if (clsName.contains("Scroll")) {
                        extendCardBottom(up, lastHomePinnedH);
                        break;
                    }
                    extendCardBottom(p, lastHomePinnedH);
                    up = p;
                } else {
                    break;
                }
            }
        }

        private void updateHomeBar(ScanResult res) {
            TextView balVal = res.homeBalanceValue;
            double curBal = parseDoubleSafe(balVal.getText().toString(), -1.0);
            double fresh = sessionFreshBalance;
            if (fresh >= 0) {
                if (curBal >= 0 && Math.abs(fresh - curBal) < 0.01) {
                    sessionFreshBalance = -1.0;
                } else {
                    curBal = fresh;
                    String formatted = formatNum(fresh);
                    String newText = "₺" + formatted;
                    CharSequence curCs = balVal.getText();
                    if (curCs == null || !newText.equals(curCs.toString().trim())) {
                        try {
                            if (curCs instanceof android.text.Spanned) {
                                android.text.SpannableStringBuilder ssb = new android.text.SpannableStringBuilder(curCs);
                                ssb.replace(0, ssb.length(), newText);
                                balVal.setText(ssb);
                            } else {
                                balVal.setText(newText);
                            }
                            balVal.requestLayout();
                            balVal.invalidate();
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
            if (curBal >= 0) {
                lastBalance = curBal;
                maybeNotifyLowBalance(activity, curBal);
            }
            lastHomeBalanceValue = balVal;

            double th = parseDoubleSafe(getThreshold(activity), 240);
            double tg = parseDoubleSafe(getTarget(activity), 840);
            double mp = parseDoubleSafe(getMealPrice(activity), 60);
            boolean dark = isDarkMode(activity);
            int barState = 0;
            if (curBal >= 0 && curBal < mp) barState = 2;
            else if (curBal >= 0 && curBal <= th) barState = 1;
            int barStateKey = barState + (dark ? 10 : 0);

            if (balVal.getParent() instanceof ViewGroup) {
                ViewGroup barParent = (ViewGroup) balVal.getParent();
                if (lastBarParent != barParent) {
                    lastBarParent = barParent;
                    origBarBg = barParent.getBackground();
                    lastBarState = -1;
                }
                if (lastBarState != barStateKey) {
                    lastBarState = barStateKey;
                    if (barState == 2) {
                        barParent.setBackgroundColor(Color.parseColor(dark ? "#B91C1C" : "#D32F2F"));
                    } else if (barState == 1) {
                        barParent.setBackgroundColor(Color.parseColor(dark ? "#B45309" : "#F59E0B"));
                    } else if (dark) {
                        barParent.setBackgroundColor(Color.parseColor("#2E7D32"));
                    } else {
                        barParent.setBackground(origBarBg);
                    }
                }
            }

            boolean shouldShow = curBal >= 0 && curBal <= th && tg > curBal;
            if (!shouldShow) {
                if (homeFillBtn != null && homeFillBtn.getVisibility() != View.GONE) {
                    homeFillBtn.setVisibility(View.GONE);
                }
                if (balVal.getTranslationX() != 0f) {
                    balVal.setTranslationX(0f);
                }
                return;
            }

            if (!(balVal.getParent() instanceof ViewGroup)) return;
            ViewGroup barParent = (ViewGroup) balVal.getParent();
            ensureHomeFillButtonIn(barParent);
            if (dark) {
                if (homeFillBtn.getBackground() instanceof GradientDrawable) {
                    ((GradientDrawable) homeFillBtn.getBackground()).setColor(Color.parseColor("#18181B"));
                }
                homeFillBtn.setTextColor(barState == 2 ? Color.parseColor("#FCA5A5") : Color.parseColor("#FDE68A"));
            } else {
                if (homeFillBtn.getBackground() instanceof GradientDrawable) {
                    ((GradientDrawable) homeFillBtn.getBackground()).setColor(Color.WHITE);
                }
                homeFillBtn.setTextColor(barState == 2 ? Color.parseColor("#C62828") : Color.parseColor("#B45309"));
            }

            String label = "en".equals(getLang()) ? "Fill Up" : "Tamamla";
            if (!label.contentEquals(homeFillBtn.getText())) {
                homeFillBtn.setText(label);
            }

            if (homeFillBtn.getWidth() <= 0 || homeFillBtn.getHeight() <= 0) {
                homeFillBtn.measure(
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            }
            int bw = homeFillBtn.getWidth() > 0 ? homeFillBtn.getWidth() : homeFillBtn.getMeasuredWidth();
            int bh = homeFillBtn.getHeight() > 0 ? homeFillBtn.getHeight() : homeFillBtn.getMeasuredHeight();
            if (bw <= 0) bw = dp(activity, 68);
            if (bh <= 0) bh = dp(activity, 26);

            int rightEdge = balVal.getRight();
            int centerY = (balVal.getTop() + balVal.getBottom()) / 2;
            int left = rightEdge - bw;
            int top = centerY - (bh / 2);
            homeFillBtn.layout(left, top, left + bw, top + bh);
            homeFillBtn.setTranslationX(0f);
            homeFillBtn.setTranslationY(0f);

            float shiftLeft = -(bw + dp(activity, 8));
            if (Math.abs(balVal.getTranslationX() - shiftLeft) > 0.5f) {
                balVal.setTranslationX(shiftLeft);
            }

            if (homeFillBtn.getVisibility() != View.VISIBLE) {
                homeFillBtn.setVisibility(View.VISIBLE);
                homeFillBtn.bringToFront();
            }
        }

        private void extendCardBottom(View container, int shiftPx) {
            if (container == null || shiftPx <= 0) return;
            Integer baseH = origHeights.get(container);
            int curH = container.getHeight();
            if (baseH == null && curH > 0) {
                baseH = curH;
                origHeights.put(container, baseH);
            }
            if (baseH != null) {
                int targetBottom = container.getTop() + baseH + shiftPx;
                if (container.getBottom() < targetBottom) {
                    container.layout(container.getLeft(), container.getTop(), container.getRight(), targetBottom);
                    if (container.getBackground() != null) {
                        container.getBackground().setBounds(0, 0, container.getWidth(), targetBottom - container.getTop());
                    }
                    container.invalidate();
                }
            }
        }

        private void updateProfileCard(ScanResult res) {
            lastBalanceLabel = res.cardBalanceLabel;
            lastBalanceValue = res.balanceValue;
            if (res.balanceValue != null) {
                try {
                    CharSequence bcs = res.balanceValue.getText();
                    if (bcs != null && bcs.length() > 0) {
                        boolean isAlreadyWhite = res.balanceValue.getCurrentTextColor() == Color.WHITE;
                        if (bcs instanceof android.text.Spanned) {
                            android.text.style.ForegroundColorSpan[] spans =
                                    ((android.text.Spanned) bcs).getSpans(0, bcs.length(), android.text.style.ForegroundColorSpan.class);
                            if (spans != null && spans.length > 0) {
                                isAlreadyWhite = (spans.length == 1 && spans[0].getForegroundColor() == Color.WHITE);
                            }
                        }
                        if (!isAlreadyWhite) {
                            android.text.SpannableString ss = new android.text.SpannableString(bcs);
                            android.text.style.ForegroundColorSpan[] oldSpans =
                                    ss.getSpans(0, ss.length(), android.text.style.ForegroundColorSpan.class);
                            for (int i = 0; i < oldSpans.length; i++) {
                                ss.removeSpan(oldSpans[i]);
                            }
                            ss.setSpan(new android.text.style.ForegroundColorSpan(Color.WHITE),
                                    0, ss.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            res.balanceValue.setTextColor(Color.WHITE);
                            res.balanceValue.setText(ss);
                            res.balanceValue.invalidate();
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (res.infoRowLabel == null) return;

            int screenW = content.getWidth();
            View rowParent = res.infoRowLabel;
            ViewGroup tableContainer = null;
            int guard = 0;
            while (rowParent.getParent() instanceof ViewGroup && guard < 5) {
                ViewGroup p = (ViewGroup) rowParent.getParent();
                if (p.getWidth() > screenW * 0.7 && p.getHeight() > dp(activity, 250)) {
                    tableContainer = p;
                    break;
                }
                rowParent = p;
                guard++;
            }
            if (tableContainer == null) return;

            // Attach card DIRECTLY inside tableContainer so it moves & animates 100% natively with the screen!
            String prevLang = appliedLang;
            int prevMp = appliedMealPrice;
            boolean dark = isDarkMode(activity);
            ensureCardIn(tableContainer);
            applyLanguage(getLang());
            applyTheme(dark);
            refreshRuleSummary();

            if (res.balanceValue != null && res.balanceValue.getText() != null) {
                double parsed = parseDoubleSafe(res.balanceValue.getText().toString(), -1.0);
                if (parsed >= 0) {
                    lastBalance = parsed;
                    setSessionFreshBalance(parsed);
                    maybeNotifyLowBalance(activity, parsed);
                }
            }
            updateEqButtons(lastBalance);

            // Compute horizontal bounds matching the info rows / Logout button
            int cardLeft = dp(activity, 10);
            int cardWidth = tableContainer.getWidth() - dp(activity, 20);
            if (res.logoutText != null) {
                View lBox = res.logoutText;
                int lg = 0;
                while (lBox.getParent() instanceof View && lg < 3) {
                    View lp0 = (View) lBox.getParent();
                    if (lp0.getWidth() > screenW * 0.5 && lp0.getHeight() < dp(activity, 80)) {
                        lBox = lp0;
                        lg++;
                    } else {
                        break;
                    }
                }
                if (lBox.getParent() == tableContainer && lBox.getWidth() > screenW * 0.6) {
                    cardLeft = lBox.getLeft();
                    cardWidth = lBox.getWidth();
                }
            }

            // Measure card only when width or content/visibility changed
            boolean needMeasure = lastCardWidth != cardWidth || lastCardH <= 0
                    || card.getVisibility() != View.VISIBLE
                    || prevMp != appliedMealPrice
                    || !prevLang.equals(appliedLang);
            int cardH = lastCardH;
            if (needMeasure) {
                card.measure(
                        View.MeasureSpec.makeMeasureSpec(cardWidth, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
                cardH = card.getMeasuredHeight();
                if (cardH <= 0) cardH = dp(activity, 205);
            }

            // Compute exact bottom of the green/blue Card Balance bar in tableContainer-local coordinates
            int infoOrigTop = rowParent.getTop();
            int barBottomLocal = infoOrigTop;
            View greenBox = res.balanceValue != null ? res.balanceValue : res.cardBalanceLabel;
            if (greenBox != null) {
                while (greenBox.getParent() instanceof View && greenBox.getParent() != tableContainer) {
                    View p = (View) greenBox.getParent();
                    if (p.getHeight() < dp(activity, 110)) {
                        greenBox = p;
                    } else {
                        break;
                    }
                }
                tableContainer.getLocationInWindow(tcLoc);
                greenBox.getLocationInWindow(gbLoc);
                int candidate = (gbLoc[1] + greenBox.getHeight()) - tcLoc[1];
                if (candidate > 0 && candidate <= infoOrigTop + dp(activity, 12)) {
                    barBottomLocal = candidate;
                }
            }

            // Flush directly under the green/blue bar (0dp gap above Quick Top-Up)
            int cardTop = barBottomLocal;
            int shiftPx = cardH + dp(activity, 8);

            // Ensure tableContainer and its parents don't clip shifted children
            tableContainer.setClipChildren(false);
            if (tableContainer.getParent() instanceof ViewGroup) {
                ((ViewGroup) tableContainer.getParent()).setClipChildren(false);
            }

            // Shift every sibling starting right below the bar (catches İTÜ Number BORDER + text + all rows below!)
            int threshold = barBottomLocal - dp(activity, 4);
            int count = tableContainer.getChildCount();
            for (int i = 0; i < count; i++) {
                View ch = tableContainer.getChildAt(i);
                if (ch == card) continue;
                if (ch.getTop() >= threshold) {
                    if (Math.abs(ch.getTranslationY() - shiftPx) > 1f) {
                        ch.setTranslationY(shiftPx);
                    }
                }
            }

            // Layout card natively INSIDE tableContainer only when geometry changed
            if (needMeasure || lastCardLeft != cardLeft || lastCardTop != cardTop || card.getHeight() != cardH) {
                lastCardLeft = cardLeft;
                lastCardWidth = cardWidth;
                lastCardTop = cardTop;
                lastCardH = cardH;
                card.layout(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardH);
                card.setTranslationX(0f);
                card.setTranslationY(0f);
            }
            if (card.getVisibility() != View.VISIBLE) {
                card.setVisibility(View.VISIBLE);
                card.bringToFront();
            }

            // Extend ALL card wrapper borders up to the ScrollView so every row & Logout stay seamlessly inside
            extendCardBottom(tableContainer, shiftPx);
            View up = tableContainer;
            for (int k = 0; k < 5; k++) {
                if (up.getParent() instanceof ViewGroup) {
                    ViewGroup p = (ViewGroup) up.getParent();
                    if (p == content) break;
                    if (p.getClass().getSimpleName().contains("Scroll")) {
                        extendCardBottom(up, shiftPx);
                        break;
                    }
                    extendCardBottom(p, shiftPx);
                    up = p;
                } else {
                    break;
                }
            }
        }

        private void scan(View v, ScanResult res) {
            if (v == null || v.getVisibility() != View.VISIBLE) return;
            Object tag = v.getTag();
            if (OVERLAY_TAG.equals(tag) || HOME_BTN_TAG.equals(tag) || DRAWER_SUB_TAG.equals(tag)
                    || ADD_SC_SUB_TAG.equals(tag) || HOME_PINNED_TAG.equals(tag) || FINAL_ADD_BTN_TAG.equals(tag)) return;
            if (v.getAlpha() <= 0.1f) return;
            if (v.getWidth() <= 0 || v.getHeight() <= 0) return;

            int myOrder = res.orderCounter++;

            if (v instanceof WebView) {
                v.getLocationInWindow(res.tmpLoc);
                int relX = res.tmpLoc[0] - res.contentLeft;
                boolean onScreen = relX > -res.contentWidth / 2 && relX < res.contentWidth;
                if (onScreen && v.getWidth() > res.contentWidth * 0.5 && v.getHeight() > res.contentHeight * 0.4) {
                    res.webViewOrder = myOrder;
                }
                return;
            }

            if (v instanceof TextView) {
                CharSequence cs = ((TextView) v).getText();
                if (cs != null && cs.length() > 0 && cs.length() <= 160) {
                    String t = cs.toString().trim();
                    if (!t.isEmpty()) {
                        v.getLocationInWindow(res.tmpLoc);
                        int relX = res.tmpLoc[0] - res.contentLeft;
                        boolean onScreenX = relX >= -20 && relX < res.contentWidth;
                        if (onScreenX) {
                            String low = t.toLowerCase(TR_LOCALE);
                            if (low.equals("card balance") || low.equals("kart bakiyesi") || low.equals("kart bakiye")) {
                                res.cardBalanceLabel = (TextView) v;
                                res.cardBalanceOrder = myOrder;
                            } else if (low.equals("your card balance") || low.equals("kart bakiyeniz")) {
                                res.homeBalanceLabel = (TextView) v;
                                res.homeBalanceOrder = myOrder;
                                res.hasHomeMarker = true;
                            } else if (low.equals("events") || low.equals("etkinlikler")) {
                                res.eventsLabel = (TextView) v;
                                res.eventsOrder = myOrder;
                                res.hasHomeMarker = true;
                            } else if (low.equals("select theme") || low.equals("tema seç") || low.equals("tema seçimi") || low.equals("select language") || low.equals("dil seç")) {
                                res.settingsLabel = (TextView) v;
                            } else if (res.finalScreenTitle == null && (low.equals("final exams schedule") || low.equals("final exam schedule") || low.equals("final takvimi") || low.equals("final sınav takvimi"))) {
                                res.finalScreenTitle = (TextView) v;
                            } else if (res.finalScreenTitle != null && res.finalFirstCrnLabel == null && low.equals("crn")) {
                                res.finalFirstCrnLabel = (TextView) v;
                            } else if (res.finalDateLabel == null && (low.equals("final exam date") || low.equals("final tarihi"))) {
                                res.finalDateLabel = (TextView) v;
                                res.finalDateOrder = myOrder;
                            } else if (low.contains("you can add shortcut") || low.contains("buradan kısayol ekleyebilirsiniz") || low.contains("please login to display")) {
                                res.hasHomeMarker = true;
                            } else if (low.equals("logout") || low.equals("oturumu kapat") || low.equals("oturum kapat") || low.equals("çıkış yap") || low.equals("çıkış") || low.equals("cikis yap")) {
                                res.logoutText = (TextView) v;
                                res.logoutOrder = myOrder;
                            } else if (low.equals("digital business card") || low.equals("dijital kartvizit")) {
                                res.drawerOrder = myOrder;
                            } else if (res.drawerOrder >= 0 && (low.equals("itü portal") || low.equals("itu portal"))) {
                                res.portalMenuLabel = (TextView) v;
                            } else if (low.equals("add shortcut") || low.equals("kısayol ekle")) {
                                res.addShortcutCardLabel = (TextView) v;
                                res.addShortcutCardOrder = myOrder;
                            } else if (ADD_SC_LABELS.contains(low)) {
                                int relY = res.tmpLoc[1] - contentLoc[1];
                                if (relY >= 0 && relY < (int) (res.contentHeight * 0.85f)) {
                                    res.addScItemCount++;
                                    if (res.drawerOrder < 0 && (low.equals("itü portal") || low.equals("itu portal"))) {
                                        res.addScPortalLabel = (TextView) v;
                                    }
                                    if (relY < (int) (res.contentHeight * 0.45f)
                                            && (res.addScAnchorLabel == null || relY < res.addScAnchorTop)) {
                                        res.addScAnchorLabel = (TextView) v;
                                        res.addScAnchorOrder = myOrder;
                                        res.addScAnchorTop = relY;
                                    }
                                }
                            } else if (low.equals("itü number") || low.equals("itu number") || low.equals("itü numarası") || low.equals("itü numara") || low.equals("itü no")) {
                                res.infoRowLabel = (TextView) v;
                            } else if (low.contains("@itu.edu.tr")) {
                                res.detectedUserEmail = low;
                            } else if (low.equals("giriş yap") || low.equals("oturum aç") || low.equals("sign in") || low.equals("log in") || low.equals("misafir olarak devam et") || low.equals("continue as guest")) {
                                res.hasNativeLogin = true;
                            } else if ((low.contains("oturumu kapat") || low.contains("çıkış yap") || low.contains("log out") || low.contains("logout")) && (low.contains("emin") || low.contains("sure") || low.contains("want"))) {
                                res.hasLogoutPrompt = true;
                            } else if (t.contains("₺") || t.endsWith(" TL")) {
                                if (res.homeBalanceLabel != null && (res.homeBalanceValue == null || v.getParent() == res.homeBalanceLabel.getParent())) {
                                    if (v.getParent() == res.homeBalanceLabel.getParent() || res.homeBalanceValue == null) {
                                        res.homeBalanceValue = (TextView) v;
                                    }
                                }
                                if (res.cardBalanceLabel != null && (res.balanceValue == null || v.getParent() == res.cardBalanceLabel.getParent())) {
                                    if (v.getParent() == res.cardBalanceLabel.getParent() || res.balanceValue == null) {
                                        res.balanceValue = (TextView) v;
                                    }
                                }
                            }
                        }
                    }
                }
                return;
            }

            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                int count = vg.getChildCount();
                for (int i = 0; i < count; i++) {
                    scan(vg.getChildAt(i), res);
                }
            }
        }
    }
}
