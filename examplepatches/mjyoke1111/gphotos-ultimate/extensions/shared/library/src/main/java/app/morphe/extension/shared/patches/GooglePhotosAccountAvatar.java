/**
 * Copyright 2026 De-Vanced
 * https://github.com/RookieEnough/De-Vanced/pull/114
 */

package app.morphe.extension.shared.patches;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.accounts.AccountManagerFuture;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Base64;
import android.util.LruCache;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.DiagnosticRedactor;
import app.morphe.extension.shared.requests.TrustedGoogleMedia;

/**
 * Universal Google Photos account avatar bridge:
 * 1. Main Toolbar Disc (og_apd_internal_image_view) — reflection & fuzzy name matching on AccountParticleDisc
 * 2. Bento Center Large Disc (og_bento_selected_account_avatar)
 * 3. Bento Collapsed Switch Row Disc (og_bento_header_account_avatar)
 * 4. Expanded Switch Rows & "Choose an account" Bottom Sheet Rows (smooth 60/120fps, pre-warmed RAM cache)
 */
public final class GooglePhotosAccountAvatar {
    private static final String ACCOUNT_TYPE = "app.revanced";
    private static final String PROFILE_TOKEN_TYPE = "oauth2:openid";
    private static final String USER_INFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo";
    public static final String NO_ACCOUNT_SENTINEL = "NO_ACCOUNT";

    private static final String CACHE_FILE_PREFIX = "google_account_profile_avatar_";
    private static final long CACHE_MAX_AGE_MILLIS = 6L * 60L * 60L * 1000L;
    private static final long WINDOW_SCAN_THROTTLE_MILLIS = 100L;

    public static final String MORPHE_ACCOUNT_PREFS = "morphe_account_prefs";
    public static final String KEY_SELECTED_ACCOUNT_INDEX = "selected_account_index";

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}",
            Pattern.CASE_INSENSITIVE
    );

    private static final int AVATAR_CACHE_BYTES = 8 * 1024 * 1024;
    private static final LruCache<String, Bitmap> MEMORY_AVATARS = new LruCache<String, Bitmap>(AVATAR_CACHE_BYTES) {
        @Override
        protected int sizeOf(String key, Bitmap bmp) {
            return bmp != null ? bmp.getAllocationByteCount() : 0;
        }
    };
    private static final Set<String> FETCHING_ACCOUNTS = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final AtomicBoolean WINDOW_SCAN_ERROR_LOGGED = new AtomicBoolean();
    private static final int MAX_RES_ID_CACHE_ENTRIES = 512;
    private static final Set<View> OBSERVED_WINDOW_ROOTS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<View> WATCHED_TOOLBAR_VIEWS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Map<ImageView, Integer> APPLIED_AVATAR_HASHES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ImageView, Integer> APPLIED_AVATAR_IDENTITY = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String, Integer> RES_ID_CACHE = Collections.synchronizedMap(
            new java.util.LinkedHashMap<String, Integer>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > MAX_RES_ID_CACHE_ENTRIES;
                }
            });

    private static volatile long lastWindowScanUptime;
    private static volatile long lastGlobalLayoutUptime;
    private static final long GLOBAL_LAYOUT_THROTTLE_MILLIS = 300L;
    private static volatile String activeSelectedEmail = null;
    private static volatile boolean lifecycleRegistered = false;
    private static SharedPreferences.OnSharedPreferenceChangeListener sAccountsListener;

    private GooglePhotosAccountAvatar() {
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Public entry points (called from patched bytecode)
    // ─────────────────────────────────────────────────────────────────────────

    public static void install(Activity activity) {
        Logger.printInfo(() -> "Installing the Google Photos account avatar bridge");

        warmUpMemoryCache(activity);
        restoreSelectedAccount(activity);
        ensureOneGoogleFlagsConfigured(activity);

        if (!lifecycleRegistered && activity.getApplication() != null) {
            activity.getApplication().registerActivityLifecycleCallbacks(
                    new android.app.Application.ActivityLifecycleCallbacks() {
                        @Override public void onActivityCreated(Activity a, Bundle b) {
                            try {
                                if (a.getWindow() != null) {
                                    View decor = a.getWindow().peekDecorView();
                                    if (decor != null) observeWindowRoot(a, decor);
                                }
                            } catch (Throwable ignored) {}
                        }
                        @Override public void onActivityStarted(Activity a) {
                            try {
                                if (a.getWindow() != null) {
                                    View decor = a.getWindow().getDecorView();
                                    observeWindowRoot(a, decor);
                                }
                            } catch (Throwable ignored) {}
                        }
                        @Override public void onActivityResumed(Activity a) {
                            try {
                                if (a.getWindow() != null) {
                                    View decor = a.getWindow().getDecorView();
                                    observeWindowRoot(a, decor);
                                }
                                scanAllWindowRoots(a, true);
                            } catch (Throwable ignored) {}
                        }
                        @Override public void onActivityPaused(Activity a) {}
                        @Override public void onActivityStopped(Activity a) {}
                        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                        @Override public void onActivityDestroyed(Activity a) {}
                    });
            lifecycleRegistered = true;
        }

        try {
            if (sAccountsListener == null) {
                sAccountsListener = (sp, key) -> {
                    if ("key.active-account-key".equals(key)) {
                        int newKey = sp.getInt(key, -99);
                        if (newKey == -1) {
                            activeSelectedEmail = NO_ACCOUNT_SENTINEL;
                            Logger.printInfo(() -> "Native account key switched to: SIGNED_OUT");
                        } else if (newKey >= 0) {
                            String accName = sp.getString(newKey + ".account_name", null);
                            if (accName != null && !accName.trim().isEmpty()) {
                                activeSelectedEmail = accName.trim();
                                Logger.printInfo(() -> "Native account key switched to: " + activeSelectedEmail);
                            }
                        }
                        APPLIED_AVATAR_HASHES.clear();
                        APPLIED_AVATAR_IDENTITY.clear();
                        Utils.runOnMainThread(() -> scanAllWindowRoots(activity, true));
                    }
                };
                Context appContext = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
                appContext.getSharedPreferences("accounts", Context.MODE_PRIVATE)
                        .registerOnSharedPreferenceChangeListener(sAccountsListener);
            }
        } catch (Exception ignored) {}

        // Defer window decor view attachment to the main message queue so that
        // Activity.onCreate(), super.onCreate(), Window.requestFeature(), and layout inflation
        // complete first without triggering "requestFeature() must be called before adding content"
        // or premature decor installation on modern Android versions (Android 15 & Android 16 / API 36).
        Utils.runOnMainThread(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                View decorView = activity.getWindow().getDecorView();
                observeWindowRoot(activity, decorView);
                prefetchRegisteredAccounts(activity, decorView);
                scanAllWindowRoots(activity, true);
            } catch (Throwable t) {
                Logger.printException(() -> "Error in deferred avatar bridge window initialization", t);
            }
        });

        Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), 100);
        Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), 300);
        Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), 600);
        Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), 1200);
        Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), 2000);
    }

    public static void restoreSelectedAccount(Activity activity) {
        try {
            // Priority 1: Read Google Photos' native active account from "accounts.xml"
            SharedPreferences photosAccounts = activity.getSharedPreferences("accounts", Context.MODE_PRIVATE);
            int activeKey = photosAccounts.getInt("key.active-account-key", -99);
            if (activeKey == -1) {
                activeSelectedEmail = NO_ACCOUNT_SENTINEL;
                Logger.printInfo(() -> "Restored active account from Google Photos native prefs: SIGNED_OUT");
                return;
            }
            if (activeKey >= 0) {
                String accountName = photosAccounts.getString(activeKey + ".account_name", null);
                if (accountName != null && !accountName.trim().isEmpty()) {
                    activeSelectedEmail = accountName.trim();
                    Logger.printInfo(() -> "Restored active account from Google Photos native prefs: " + activeSelectedEmail);
                    return;
                }
            }

            // Priority 2: Fallback to Morphe account prefs if native prefs not yet populated
            SharedPreferences prefs = activity.getSharedPreferences(
                    MORPHE_ACCOUNT_PREFS, Context.MODE_PRIVATE);
            int savedIndex = prefs.getInt(KEY_SELECTED_ACCOUNT_INDEX, -99);
            if (savedIndex == -1) {
                activeSelectedEmail = NO_ACCOUNT_SENTINEL;
                return;
            }
            if (savedIndex >= 0) {
                Account[] accounts = AccountManager.get(activity).getAccountsByType(ACCOUNT_TYPE);
                if (savedIndex < accounts.length) {
                    activeSelectedEmail = accounts[savedIndex].name;
                    Logger.printInfo(() -> "Restored account selection from fallback: index "
                            + savedIndex + " (" + activeSelectedEmail + ")");
                }
            }
        } catch (Exception e) {
            Logger.printException(() -> "Could not restore selected account", e);
        }
    }

    public static void ensureOneGoogleFlagsConfigured(Context context) {
        if (context == null) return;
        Utils.runOnBackgroundThread(() -> syncOneGoogleFlags(context));
    }

    public static void syncOneGoogleFlags(Context context) {
        if (context == null) return;
        try {
            File sharedDir = new File(context.getFilesDir(), "phenotype/shared");
            String pkgName = context.getPackageName();
            String[] targetNames = {
                    "com.google.android.libraries.onegoogle#" + pkgName + ".pb",
                    "com.google.android.libraries.onegoogle#com.google.android.apps.photos.pb"
            };

            for (String targetName : targetNames) {
                File pbFile = new File(sharedDir, targetName);
                if (pbFile.exists()) {
                    boolean deleted = pbFile.delete();
                    Logger.printInfo(() -> "Purged legacy OneGoogle pb file: " + targetName + " (deleted=" + deleted + ")");
                }
            }
        } catch (Throwable t) {
            Logger.printException(() -> "Could not purge legacy OneGoogle phenotype flags", t);
        }
    }

    public static boolean isBlueRingEnabled(Context context) {
        if (context == null) return true;
        try {
            SharedPreferences prefs = context.getSharedPreferences(
                    "com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE);
            return prefs.getBoolean("45781251", true);
        } catch (Throwable t) {
            return true;
        }
    }

    private static void warmUpMemoryCache(Activity activity) {
        try {
            Account[] accounts = AccountManager.get(activity).getAccountsByType(ACCOUNT_TYPE);
            for (Account acc : accounts) {
                readCachedAvatar(activity, acc.name);
            }
        } catch (Exception ignored) {}
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Window root management
    // ─────────────────────────────────────────────────────────────────────────

    private static void observeWindowRoot(Activity activity, View root) {
        if (!OBSERVED_WINDOW_ROOTS.add(root)) return;

        ViewTreeObserver observer = root.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(() -> {
            long now = SystemClock.uptimeMillis();
            if (now - lastGlobalLayoutUptime < GLOBAL_LAYOUT_THROTTLE_MILLIS) return;
            lastGlobalLayoutUptime = now;

            refresh(activity, root);
            scanAllWindowRoots(activity, false);
        });
        observer.addOnWindowFocusChangeListener(hasFocus -> {
            refresh(activity, root);
            scanAllWindowRoots(activity, true);
        });
        refresh(activity, root);
    }

    private static void scanAllWindowRoots(Activity activity, boolean force) {
        if (activity.isFinishing() || activity.isDestroyed()) return;

        long now = SystemClock.uptimeMillis();
        if (!force && now - lastWindowScanUptime < WINDOW_SCAN_THROTTLE_MILLIS) return;
        lastWindowScanUptime = now;

        try {
            if (activity.getWindow() != null) {
                View decor = activity.getWindow().peekDecorView();
                if (decor != null) {
                    refresh(activity, decor);
                }
            }
        } catch (Throwable ignored) {}

        try {
            Class<?> wmgClass = Class.forName("android.view.WindowManagerGlobal");
            Object wmg = wmgClass.getMethod("getInstance").invoke(null);
            java.lang.reflect.Field viewsField = wmgClass.getDeclaredField("mViews");
            viewsField.setAccessible(true);
            Object roots = viewsField.get(wmg);
            if (roots instanceof List<?>) {
                for (Object r : (List<?>) roots) {
                    if (!(r instanceof View)) continue;
                    View windowRoot = (View) r;
                    observeWindowRoot(activity, windowRoot);
                    refresh(activity, windowRoot);
                }
            }
        } catch (Exception exception) {
            if (WINDOW_SCAN_ERROR_LOGGED.compareAndSet(false, true)) {
                Logger.printException(
                        () -> "Could not scan all window roots for avatar injection",
                        exception);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Refresh dispatcher
    // ─────────────────────────────────────────────────────────────────────────

    private static void refresh(Activity activity, View root) {
        if (activity.isFinishing() || activity.isDestroyed()) return;

        // Surface 1: Gallery Toolbar Disc (with reflection on AccountParticleDisc)
        applyToolbarAvatar(activity, root);

        // Surface 2: Bento Center Large 88x88dp Disc
        applyBentoCenterAvatar(activity, root);

        // Surface 3: Bento Collapsed Switch Row 30x30dp Disc
        applySwitchAccountRowAvatar(activity, root);

        // Surface 4: Bento Expanded Switch Rows & "Choose an account" Bottom Sheet Rows
        findAndApplyAccountRowAvatars(activity, root);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Per-surface avatar appliers
    // ─────────────────────────────────────────────────────────────────────────

    /** Surface 1: Main Gallery Toolbar Disc (44x44dp og_apd_internal_image_view) */
    private static void applyToolbarAvatar(Activity activity, View root) {
        int id = getResId(activity, "og_apd_internal_image_view");
        if (id == 0) return;
        View v = root.findViewById(id);
        if (v == null) return;

        // 1. Check live view first: AccountParticleDisc contentDescription / reflection
        String liveEmail = findEmailOrAccountNearView(activity, v);
        if (liveEmail != null && !sameEmail(liveEmail, activeSelectedEmail)) {
            Logger.printInfo(() -> "Detected account switch from toolbar view: " + liveEmail);
            activeSelectedEmail = liveEmail;
            persistAccountSelection(activity, liveEmail);
            APPLIED_AVATAR_HASHES.clear();
            APPLIED_AVATAR_IDENTITY.clear();
        }

        // 2. Check native prefs
        String nativeEmail = getNativeActiveEmail(activity);
        if (nativeEmail != null && !sameEmail(nativeEmail, activeSelectedEmail)) {
            Logger.printInfo(() -> "Detected account switch from native prefs: " + nativeEmail);
            activeSelectedEmail = nativeEmail;
            persistAccountSelection(activity, nativeEmail);
            APPLIED_AVATAR_HASHES.clear();
            APPLIED_AVATAR_IDENTITY.clear();
        }

        // If signed out or "Use without an account", do not touch toolbar view
        if (NO_ACCOUNT_SENTINEL.equals(activeSelectedEmail) || isSignedOutToolbar(v)) {
            return;
        }

        String email = activeSelectedEmail;
        if (email == null) email = nativeEmail;
        if (email == null) email = liveEmail;
        if (email == null || NO_ACCOUNT_SENTINEL.equals(email)) return;

        if (activeSelectedEmail == null) {
            activeSelectedEmail = email;
            persistAccountSelection(activity, email);
        }

        Bitmap bmp = getOrFetchAvatar(activity, root, email);
        if (bmp != null) {
            setAvatarOnView(activity, v, bmp);
        }

        attachPersistentToolbarWatcher(activity, root, v);
    }

    private static void attachPersistentToolbarWatcher(Activity activity, View root, View toolbarView) {
        if (!WATCHED_TOOLBAR_VIEWS.add(toolbarView)) return;

        toolbarView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            applyToolbarAvatar(activity, root);
        });

        ViewParent p = toolbarView.getParent();
        for (int depth = 0; depth < 3 && p instanceof View; depth++) {
            View pv = (View) p;
            if (WATCHED_TOOLBAR_VIEWS.add(pv)) {
                pv.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                    applyToolbarAvatar(activity, root);
                });
            }
            p = pv.getParent();
        }
    }

    private static boolean isSignedOutToolbar(View view) {
        View cur = view;
        for (int d = 0; cur != null && d < 6; d++) {
            CharSequence desc = cur.getContentDescription();
            if (desc != null) {
                String s = desc.toString().toLowerCase(Locale.ROOT);
                if (s.contains("without an account") || s.contains("signed out") ||
                    s.contains("no account") || s.contains("use without")) {
                    return true;
                }
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return false;
    }

    /** Surface 2: Bento Center Large 88x88dp Disc */
    private static void applyBentoCenterAvatar(Activity activity, View root) {
        int centerId = getResId(activity, "og_bento_selected_account_avatar");
        View centerDisc = centerId != 0 ? root.findViewById(centerId) : null;
        if (centerDisc == null) return;

        String email = readEmailFromBentoHeader(activity, root);
        if (email == null) email = activeSelectedEmail;
        if (email == null) email = resolveActiveEmail(activity);
        if (email == null || NO_ACCOUNT_SENTINEL.equals(email)) return;

        // Synchronize activeSelectedEmail with what Bento header is displaying
        if (!sameEmail(activeSelectedEmail, email)) {
            activeSelectedEmail = email;
            persistAccountSelection(activity, email);
        }

        Bitmap bmp = getOrFetchAvatar(activity, root, email);
        if (bmp != null) setAvatarOnView(activity, centerDisc, bmp);
    }

    /** Surface 3: Bento Collapsed Switch Row 30x30dp Disc */
    private static void applySwitchAccountRowAvatar(Activity activity, View root) {
        if (activity.isFinishing() || activity.isDestroyed()) return;

        int switchDiscId = getResId(activity, "og_bento_header_account_avatar");
        if (switchDiscId == 0) return;
        View switchDisc = root.findViewById(switchDiscId);
        if (switchDisc == null) return;

        Account[] accounts = AccountManager.get(activity).getAccountsByType(ACCOUNT_TYPE);
        if (accounts.length <= 1) return;

        String activeEmail = readEmailFromBentoHeader(activity, root);
        if (activeEmail == null) activeEmail = activeSelectedEmail;
        if (activeEmail == null || NO_ACCOUNT_SENTINEL.equals(activeEmail)) activeEmail = accounts[0].name;

        Account secondary = null;
        for (Account acc : accounts) {
            if (!sameEmail(acc.name, activeEmail)) { secondary = acc; break; }
        }
        if (secondary == null) return;

        Bitmap bmp = getOrFetchAvatar(activity, root, secondary.name);
        if (bmp != null) setAvatarOnView(activity, switchDisc, bmp);
    }

    /** Surface 4: Expanded Switch Rows & "Choose an account" Bottom Sheet Rows */
    private static void findAndApplyAccountRowAvatars(Activity activity, View root) {
        if (activity.isFinishing() || activity.isDestroyed()) return;

        List<TextView> emailViews = new ArrayList<>();
        collectEmailTextViews(root, emailViews);

        for (TextView tv : emailViews) {
            String email = extractEmail(tv.getText());
            if (email == null) email = extractEmail(tv.getContentDescription());
            if (email == null) continue;

            attachAccountSelectionHook(activity, tv, email);

            Bitmap bmp = getOrFetchAvatar(activity, root, email);
            if (bmp == null) continue;

            View disc = findRowAvatarDisc(activity, tv);
            if (disc != null) {
                setAvatarOnView(activity, disc, bmp);
            }
        }

        attachSignedOutRowHook(activity, root);
    }

    private static void attachSignedOutRowHook(Activity activity, View root) {
        try {
            List<TextView> allTvs = new ArrayList<>();
            collectAllTextViews(root, allTvs);
            for (TextView tv : allTvs) {
                CharSequence text = tv.getText();
                if (text != null) {
                    String s = text.toString().toLowerCase(Locale.ROOT);
                    if (s.contains("without an account") || s.contains("use photos without an account")) {
                        ViewParent p = tv.getParent();
                        for (int d = 0; d < 3 && p instanceof ViewGroup; d++) {
                            ((ViewGroup) p).setOnTouchListener((v, event) -> {
                                try {
                                    if (event.getAction() == MotionEvent.ACTION_UP) {
                                        activeSelectedEmail = NO_ACCOUNT_SENTINEL;
                                        persistAccountSelection(activity, NO_ACCOUNT_SENTINEL);
                                        Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), 50);
                                    }
                                } catch (Throwable ignored) {}
                                return false;
                            });
                            p = p.getParent();
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Touch hook
    // ─────────────────────────────────────────────────────────────────────────

    private static void attachAccountSelectionHook(Activity activity, TextView tv, String email) {
        try {
            ViewParent parent = tv.getParent();
            for (int depth = 0; depth < 3 && parent instanceof ViewGroup; depth++) {
                ViewGroup row = (ViewGroup) parent;
                row.setOnTouchListener((v, event) -> {
                    try {
                        int action = event.getAction();
                        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP) {
                            activeSelectedEmail = email;
                            persistAccountSelection(activity, email);
                            Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), 50);
                        }
                    } catch (Throwable ignored) {}
                    return false;
                });
                parent = parent.getParent();
            }
        } catch (Throwable ignored) {}
    }

    private static void persistAccountSelection(Activity activity, String email) {
        try {
            if (NO_ACCOUNT_SENTINEL.equals(email)) {
                activity.getSharedPreferences(MORPHE_ACCOUNT_PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putInt(KEY_SELECTED_ACCOUNT_INDEX, -1)
                        .apply();
                return;
            }

            Account[] accounts = AccountManager.get(activity).getAccountsByType(ACCOUNT_TYPE);
            for (int i = 0; i < accounts.length; i++) {
                if (sameEmail(accounts[i].name, email)) {
                    activity.getSharedPreferences(MORPHE_ACCOUNT_PREFS, Context.MODE_PRIVATE)
                            .edit()
                            .putInt(KEY_SELECTED_ACCOUNT_INDEX, i)
                            .apply();
                    return;
                }
            }
        } catch (Exception e) {
            Logger.printException(() -> "Could not persist account selection", e);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Avatar resolution helpers
    // ─────────────────────────────────────────────────────────────────────────

    @Nullable
    private static Bitmap getOrFetchAvatar(Activity activity, View root, String email) {
        if (email == null || NO_ACCOUNT_SENTINEL.equals(email)) return null;
        Bitmap cached = readCachedAvatar(activity, email);
        if (cached != null) return cached;
        Account account = findAccount(activity, email);
        if (account != null) fetchProfileToken(activity, root, account);
        return null;
    }

    @Nullable
    private static String readEmailFromBentoHeader(Activity activity, View root) {
        String[] headerIds = {
                "og_bento_account_menu_title_text",
                "og_bento_header_title",
                "og_bento_subtitle_text",
                "og_bento_account_name_text",
                "og_bento_email_text",
        };
        for (String name : headerIds) {
            int id = getResId(activity, name);
            if (id == 0) continue;
            View v = root.findViewById(id);
            if (!(v instanceof TextView)) continue;
            String email = extractEmail(((TextView) v).getText());
            if (email != null) return email;
        }

        List<TextView> tvs = new ArrayList<>();
        collectEmailTextViews(root, tvs);
        if (!tvs.isEmpty()) {
            String e = extractEmail(tvs.get(0).getText());
            if (e != null) return e;
        }

        return null;
    }

    @Nullable
    private static String getNativeActiveEmail(Context context) {
        if (context == null) return null;
        try {
            SharedPreferences photosAccounts = context.getSharedPreferences("accounts", Context.MODE_PRIVATE);
            int activeKey = photosAccounts.getInt("key.active-account-key", -99);
            if (activeKey == -1) {
                return NO_ACCOUNT_SENTINEL;
            }
            if (activeKey >= 0) {
                String accountName = photosAccounts.getString(activeKey + ".account_name", null);
                if (accountName != null && !accountName.trim().isEmpty()) {
                    return accountName.trim();
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    @Nullable
    private static String resolveActiveEmail(Activity activity) {
        String nativeEmail = getNativeActiveEmail(activity);
        if (nativeEmail != null) {
            if (!sameEmail(nativeEmail, activeSelectedEmail)) {
                activeSelectedEmail = nativeEmail;
                APPLIED_AVATAR_HASHES.clear();
                APPLIED_AVATAR_IDENTITY.clear();
            }
            return NO_ACCOUNT_SENTINEL.equals(nativeEmail) ? null : nativeEmail;
        }
        if (activeSelectedEmail != null) {
            return NO_ACCOUNT_SENTINEL.equals(activeSelectedEmail) ? null : activeSelectedEmail;
        }
        return null;
    }

    @Nullable
    private static String findEmailOrAccountNearView(Activity activity, @Nullable View view) {
        if (view == null) return null;
        Account[] accounts = AccountManager.get(activity).getAccountsByType(ACCOUNT_TYPE);
        if (accounts.length == 0) return null;

        View cur = view;
        for (int d = 0; cur != null && d < 6; d++) {
            // 1. Check content description for email or display name
            CharSequence desc = cur.getContentDescription();
            if (desc != null) {
                String email = extractEmail(desc);
                if (email != null) return email;

                String sDesc = desc.toString().toLowerCase(Locale.ROOT);
                if (sDesc.contains("without an account") || sDesc.contains("no account") || sDesc.contains("signed out")) {
                    return NO_ACCOUNT_SENTINEL;
                }

                // Match username or clean alphanumeric prefix (e.g. "akashsriram" matches "Akashsriram Ganapathy")
                String cleanDesc = sDesc.replaceAll("[^a-z0-9]", "");
                for (Account acc : accounts) {
                    String namePart = acc.name.toLowerCase(Locale.ROOT);
                    int atIdx = namePart.indexOf('@');
                    String userPart = atIdx > 0 ? namePart.substring(0, atIdx) : namePart;
                    String cleanUser = userPart.replaceAll("[^a-z0-9]", "");

                    if (sDesc.contains(namePart) || cleanDesc.contains(cleanUser)) {
                        return acc.name;
                    }
                }
            }

            // 2. Check reflection on fields of the AccountParticleDisc ViewGroup
            String className = cur.getClass().getName();
            if (!className.startsWith("android.") && !className.startsWith("androidx.")) {
                try {
                    Field[] fields = cur.getClass().getDeclaredFields();
                    for (Field f : fields) {
                        f.setAccessible(true);
                        Object val = f.get(cur);
                        if (val != null) {
                            String valStr = val.toString().toLowerCase(Locale.ROOT);
                            for (Account acc : accounts) {
                                if (valStr.contains(acc.name.toLowerCase(Locale.ROOT))) {
                                    return acc.name;
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }

            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }

        return null;
    }

    /** Surface 4 Row Disc Discovery (Recursive search through container ViewGroups) */
    @Nullable
    private static View findRowAvatarDisc(Activity activity, TextView emailTv) {
        int[] discIds = {
                getResId(activity, "og_bento_available_account_avatar"),
                getResId(activity, "account_avatar"),
                getResId(activity, "account_header_avatar"),
                getResId(activity, "account_particle_disc_item"),
                getResId(activity, "og_apd_internal_image_view"),
                android.R.id.icon,
        };

        ViewParent parent = emailTv.getParent();
        for (int depth = 0; depth < 4 && parent instanceof ViewGroup; depth++) {
            ViewGroup row = (ViewGroup) parent;

            for (int discId : discIds) {
                if (discId == 0) continue;
                View disc = row.findViewById(discId);
                if (disc != null && !isExcluded(activity, disc)) return disc;
            }

            View disc = findAvatarLikeChildRecursive(activity, row, emailTv, 0);
            if (disc != null) return disc;

            parent = row.getParent();
        }
        return null;
    }

    @Nullable
    private static View findAvatarLikeChildRecursive(Activity activity, ViewGroup group, View exclude, int depth) {
        if (depth > 3) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == exclude || isExcluded(activity, child)) continue;

            String cls = child.getClass().getName();
            if (cls.contains("Disc") || cls.contains("Avatar")) return child;

            int id = child.getId();
            if (id != 0 && (id == getResId(activity, "og_bento_available_account_avatar") ||
                            id == getResId(activity, "account_avatar") ||
                            id == getResId(activity, "photos_settings_account_avatar") ||
                            id == getResId(activity, "photos_settings_account_adapter_avatar") ||
                            id == getResId(activity, "og_apd_internal_image_view") ||
                            id == android.R.id.icon)) {
                return child;
            }

            if (child instanceof ImageView) {
                int w = child.getWidth(), h = child.getHeight();
                if (w == 0 || h == 0 || (w <= 150 && h <= 150)) {
                    return child;
                }
            } else if (child instanceof ViewGroup) {
                View nested = findAvatarLikeChildRecursive(activity, (ViewGroup) child, exclude, depth + 1);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // View application
    // ─────────────────────────────────────────────────────────────────────────

    private static void setAvatarOnView(Activity activity, View view, Bitmap bitmap) {
        if (view == null || bitmap == null || isExcluded(activity, view)) return;

        List<ImageView> targets = new ArrayList<>();
        if (view instanceof ImageView) {
            targets.add((ImageView) view);
        } else if (view instanceof ViewGroup) {
            collectAvatarImageViews(activity, (ViewGroup) view, targets);
        }

        int bmpHash = bitmap.hashCode();
        for (ImageView target : targets) {
            if (isExcluded(activity, target)) continue;
            Integer lastHash = APPLIED_AVATAR_HASHES.get(target);
            Integer lastIdentity = APPLIED_AVATAR_IDENTITY.get(target);
            Drawable curDrawable = target.getDrawable();
            if (lastHash != null && lastHash == bmpHash && lastIdentity != null && curDrawable instanceof BitmapDrawable) {
                Bitmap curBmp = ((BitmapDrawable) curDrawable).getBitmap();
                if (curBmp != null && System.identityHashCode(curBmp) == lastIdentity) {
                    continue;
                }
            }

            int size = Math.min(target.getWidth(), target.getHeight());
            Bitmap scaled = (size > 0 && (bitmap.getWidth() != size || bitmap.getHeight() != size))
                    ? Bitmap.createScaledBitmap(bitmap, size, size, true)
                    : bitmap;
            target.setScaleType(ImageView.ScaleType.FIT_CENTER);
            target.setImageDrawable(new BitmapDrawable(target.getResources(), scaled));
            if (target.getForeground() != null) target.setForeground(null);
            target.setVisibility(View.VISIBLE);
            APPLIED_AVATAR_HASHES.put(target, bmpHash);
            APPLIED_AVATAR_IDENTITY.put(target, System.identityHashCode(scaled));
            Logger.printDebug(() -> String.format(Locale.ROOT,
                    "Applied avatar on %s (viewId=%s, size=%dx%d, bmp=%dx%d, hash=%d)",
                    target.getClass().getSimpleName(), target.getId() != View.NO_ID ? target.getId() : "NO_ID",
                    target.getWidth(), target.getHeight(), bitmap.getWidth(), bitmap.getHeight(), bmpHash));
        }
    }

    private static void collectAvatarImageViews(Activity activity, ViewGroup group, List<ImageView> out) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (isExcluded(activity, child)) continue;
            if (child instanceof ImageView) out.add((ImageView) child);
            else if (child instanceof ViewGroup) collectAvatarImageViews(activity, (ViewGroup) child, out);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Exclusion guard
    // ─────────────────────────────────────────────────────────────────────────

    private static boolean isExcluded(Activity activity, @Nullable View view) {
        if (view == null) return true;
        int id = view.getId();
        if (id != 0 && id != View.NO_ID) {
            if (id == getResId(activity, "og_bento_toolbar_close_button")) return true;
            if (id == getResId(activity, "og_collapsed_chevron")) return true;
            try {
                String name = activity.getResources().getResourceEntryName(id).toLowerCase(Locale.ROOT);
                if (name.contains("close") || name.contains("chevron") || name.contains("arrow") ||
                        name.contains("toggle") || name.contains("settings_icon") ||
                        name.contains("help_icon") || name.contains("backup_status") ||
                        name.contains("feedback") || name.contains("check_mark") ||
                        name.contains("radio") || name.contains("switch")) return true;
            } catch (Exception ignored) {}
        }
        CharSequence desc = view.getContentDescription();
        if (desc != null) {
            String d = desc.toString().toLowerCase(Locale.ROOT);
            if (d.contains("close") || d.contains("dismiss") || d.contains("collapse") ||
                    d.contains("expand") || d.contains("backup complete") || d.contains("settings"))
                return true;
        }
        View cur = view;
        while (cur != null) {
            Object tag = cur.getTag();
            if (tag instanceof CharSequence && tag.toString().toLowerCase(Locale.ROOT).contains("no_avatar")) {
                return true;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Prefetch + token fetch
    // ─────────────────────────────────────────────────────────────────────────

    private static void prefetchRegisteredAccounts(Activity activity, View root) {
        Utils.runOnBackgroundThread(() -> {
            try {
                Account[] accounts = AccountManager.get(activity).getAccountsByType(ACCOUNT_TYPE);
                Logger.printInfo(() -> "[AvatarDiagnostic:prefetch] Found " + accounts.length + " accounts: " + Arrays.toString(accounts));
                boolean anyReady = false;
                for (Account acc : accounts) {
                    Bitmap cached = readCachedAvatar(activity, acc.name);
                    Logger.printInfo(() -> "[AvatarDiagnostic:prefetch] Account " + acc.name + " cached=" + (cached != null));
                    if (cached != null) anyReady = true;
                    else fetchProfileToken(activity, root, acc);
                }
                if (anyReady) Utils.runOnMainThread(() -> refresh(activity, root));
            } catch (Exception e) {
                Logger.printInfo(() -> "[AvatarDiagnostic:prefetch] Could not prefetch account avatars: " + e.getMessage());
            }
        });
    }

    private static void fetchProfileToken(Activity activity, View root, Account account) {
        String key = account.name.toLowerCase(Locale.ROOT);
        boolean inMem = MEMORY_AVATARS.get(key) != null;
        boolean added = FETCHING_ACCOUNTS.add(key);
        Logger.printInfo(() -> "[AvatarDiagnostic:fetchProfileToken] " + account.name + " inMem=" + inMem + " added=" + added);
        if (inMem || !added) return;

        try {
            Bundle options = new Bundle();
            options.putString("androidPackageName", activity.getPackageName());
            Logger.printDebug(() -> "Requesting token for " + account.name);
            AccountManagerFuture<Bundle> future = AccountManager.get(activity).getAuthToken(
                    account, PROFILE_TOKEN_TYPE, options, false, null, null);

            Utils.runOnBackgroundThread(() -> {
                try {
                    Bundle result = future.getResult();
                    String token = result.getString(AccountManager.KEY_AUTHTOKEN);
                    Logger.printDebug(() -> "Token result for " + account.name
                            + ": token=" + (token != null ? ("len=" + token.length()) : "null"));
                    if (token != null && !token.isEmpty()) {
                        Bitmap avatar = downloadAvatar(token);
                        if (avatar != null) {
                            writeCachedAvatar(activity, account.name, avatar);
                            Utils.runOnMainThread(() -> scanAllWindowRoots(activity, true));
                        }
                    }
                } catch (Exception e) {
                    Logger.printDebug(() -> "Error fetching token for " + account.name + ": " + e.getMessage());
                } finally {
                    FETCHING_ACCOUNTS.remove(key);
                }
            });
        } catch (Exception e) {
            FETCHING_ACCOUNTS.remove(key);
            Logger.printDebug(() -> "Could not request avatar token: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Network
    // ─────────────────────────────────────────────────────────────────────────

    @Nullable
    private static Bitmap downloadAvatar(String token) throws Exception {
        Logger.printDebug(() -> "Requesting userinfo: " + USER_INFO_URL);
        HttpURLConnection conn = (HttpURLConnection) new URL(USER_INFO_URL).openConnection();
        StringBuilder sb = new StringBuilder();
        try {
            conn.setRequestMethod("GET");
            // This authenticated API has a fixed endpoint; never forward its token on redirects.
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            int respCode = conn.getResponseCode();
            Logger.printDebug(() -> "userinfo HTTP response code: " + respCode);
            if (respCode != HttpURLConnection.HTTP_OK) return null;

            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
            }
        } finally {
            conn.disconnect();
        }

        String json = sb.toString();
        Logger.printDebug(() -> "userinfo response: " + DiagnosticRedactor.sanitize(json));
        String pictureUrl = new JSONObject(json).optString("picture", null);
        Logger.printDebug(() -> "pictureUrl length: " + (pictureUrl != null ? pictureUrl.length() : 0));
        if (pictureUrl == null || pictureUrl.isEmpty() || isDefaultAvatarUrl(pictureUrl)) {
            Logger.printDebug(() -> "Skipping default or empty picture URL");
            return null;
        }

        HttpURLConnection imgConn = TrustedGoogleMedia.open(pictureUrl, null);
        try (InputStream in = imgConn.getInputStream()) {
            Bitmap raw = BitmapFactory.decodeStream(in);
            Logger.printDebug(() -> "Downloaded raw bitmap: " + (raw != null ? (raw.getWidth() + "x" + raw.getHeight()) : "null"));
            if (raw == null || isDefaultBlueSilhouette(raw)) {
                Logger.printInfo(() -> "Downloaded avatar is null or default blue silhouette, skipping");
                return null;
            }
            return makeCircular(raw);
        } finally { imgConn.disconnect(); }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Bitmap helpers
    // ─────────────────────────────────────────────────────────────────────────

    private static boolean isDefaultAvatarUrl(@Nullable String url) {
        if (url == null || url.isEmpty()) return true;
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.contains("default-user") || lower.contains("default_avatar");
    }

    private static boolean isDefaultBlueSilhouette(@Nullable Bitmap bmp) {
        if (bmp == null || bmp.getWidth() <= 0 || bmp.getHeight() <= 0) return false;
        try {
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int centerPixel = bmp.getPixel(w / 2, h / 2);
            int cr = (centerPixel >> 16) & 0xff;
            int cg = (centerPixel >> 8) & 0xff;
            int cb = centerPixel & 0xff;

            int topBgPixel = bmp.getPixel(w / 2, Math.max(1, h / 10));
            int br = (topBgPixel >> 16) & 0xff;
            int bg = (topBgPixel >> 8) & 0xff;
            int bb = topBgPixel & 0xff;

            boolean centerMatches = Math.abs(cr - 67) <= 10 && Math.abs(cg - 116) <= 10 && Math.abs(cb - 224) <= 10;
            boolean bgMatches = Math.abs(br - 160) <= 10 && Math.abs(bg - 195) <= 10 && Math.abs(bb - 255) <= 10;

            return centerMatches && bgMatches;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Nullable
    private static Bitmap makeCircular(@Nullable Bitmap src) {
        if (src == null) return null;
        int size = Math.min(src.getWidth(), src.getHeight());
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        canvas.drawARGB(0, 0, 0, 0);
        p.setColor(0xFF000000);
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, p);

        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        int ox = (src.getWidth() - size) / 2, oy = (src.getHeight() - size) / 2;
        canvas.drawBitmap(src, new Rect(ox, oy, ox + size, oy + size), new Rect(0, 0, size, size), p);
        p.setXfermode(null);

        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        float stroke = Math.max(2f, size * 0.025f);
        ring.setStrokeWidth(stroke);
        ring.setColor(0x25000000);
        canvas.drawCircle(size / 2f, size / 2f, (size / 2f) - (stroke / 2f), ring);
        return out;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Cache
    // ─────────────────────────────────────────────────────────────────────────

    @Nullable
    private static Bitmap readCachedAvatar(Activity activity, String email) {
        if (email == null || NO_ACCOUNT_SENTINEL.equals(email)) return null;
        String key = email.toLowerCase(Locale.ROOT);
        Bitmap mem = MEMORY_AVATARS.get(key);
        if (mem != null) {
            Logger.printDebug(() -> email + " hit RAM cache (" + mem.getWidth() + "x" + mem.getHeight() + ")");
            return mem;
        }

        File f = cacheFile(activity, email);
        if (!f.isFile()) {
            Logger.printDebug(() -> email + " disk cache miss (" + f.getAbsolutePath() + ")");
            return null;
        }
        if (System.currentTimeMillis() - f.lastModified() > CACHE_MAX_AGE_MILLIS) {
            Logger.printInfo(() -> email + " disk cache expired, deleting");
            //noinspection ResultOfMethodCallIgnored
            f.delete();
            return null;
        }
        try (InputStream in = new FileInputStream(f)) {
            Bitmap bmp = makeCircular(BitmapFactory.decodeStream(in));
            if (bmp != null) {
                if (isDefaultBlueSilhouette(bmp)) {
                    Logger.printInfo(() -> email + " cached avatar is default blue silhouette, deleting file");
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                    return null;
                }
                MEMORY_AVATARS.put(key, bmp);
                Logger.printDebug(() -> email + " loaded from disk (" + bmp.getWidth() + "x" + bmp.getHeight() + ")");
            }
            return bmp;
        } catch (Exception e) {
            Logger.printDebug(() -> "Could not read cached avatar: " + e.getMessage());
            return null;
        }
    }

    private static void writeCachedAvatar(Activity activity, String email, Bitmap bitmap) {
        if (email == null || bitmap == null || NO_ACCOUNT_SENTINEL.equals(email) || isDefaultBlueSilhouette(bitmap)) return;
        MEMORY_AVATARS.put(email.toLowerCase(Locale.ROOT), bitmap);
        File f = cacheFile(activity, email);
        Logger.printDebug(() -> "Writing cached avatar for " + email + " to " + f.getAbsolutePath());
        Utils.runOnBackgroundThread(() -> {
            try (FileOutputStream out = new FileOutputStream(f)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            } catch (Exception e) {
                Logger.printDebug(() -> "Could not cache avatar: " + e.getMessage());
            }
        });
    }

    private static File cacheFile(Activity activity, String email) {
        return new File(activity.getCacheDir(), CACHE_FILE_PREFIX + hashEmail(email) + ".png");
    }

    private static String hashEmail(String email) {
        try {
            MessageDigest d = MessageDigest.getInstance("SHA-256");
            byte[] bytes = d.digest(email.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) hex.append(String.format(Locale.ROOT, "%02x", b & 0xff));
            return hex.toString();
        } catch (Exception e) {
            return Integer.toHexString(email.toLowerCase(Locale.ROOT).hashCode());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Utilities
    // ─────────────────────────────────────────────────────────────────────────

    private static int getResId(Activity activity, String name) {
        Integer cached = RES_ID_CACHE.get(name);
        if (cached != null) return cached;

        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        if (id == 0) {
            id = activity.getResources().getIdentifier(name, "id", "com.google.android.apps.photos");
        }
        if (id != 0) {
            RES_ID_CACHE.put(name, id);
        }
        return id;
    }

    @Nullable
    private static Account findAccount(Activity activity, String email) {
        for (Account acc : AccountManager.get(activity).getAccountsByType(ACCOUNT_TYPE)) {
            if (sameEmail(acc.name, email)) return acc;
        }
        return null;
    }

    private static void collectEmailTextViews(View view, List<TextView> out) {
        if (view == null) return;
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            if (extractEmail(tv.getText()) != null || extractEmail(tv.getContentDescription()) != null)
                out.add(tv);
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) collectEmailTextViews(vg.getChildAt(i), out);
        }
    }

    private static void collectAllTextViews(View view, List<TextView> out) {
        if (view == null) return;
        if (view instanceof TextView) out.add((TextView) view);
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) collectAllTextViews(vg.getChildAt(i), out);
        }
    }

    @Nullable
    private static String extractEmail(@Nullable CharSequence text) {
        if (text == null) return null;
        Matcher m = EMAIL_PATTERN.matcher(text);
        return m.find() ? m.group() : null;
    }

    private static boolean sameEmail(@Nullable String a, @Nullable String b) {
        return a != null && b != null && a.equalsIgnoreCase(b);
    }
}
