/*
 * Copyright 2026 De-Vanced
 * https://github.com/RookieEnough/De-Vanced/pull/114
 */
package app.morphe.extension.shared.patches;

import android.accounts.*;
import android.annotation.SuppressLint;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import androidx.annotation.Nullable;
import org.json.JSONObject;
import java.io.*;
import java.lang.reflect.Field;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.*;

import app.morphe.extension.shared.*;
import app.morphe.extension.shared.requests.TrustedGoogleMedia;

/** Universal Google Photos account avatar bridge for toolbar disc, Bento center/switch discs, and sheet rows. */
public final class GooglePhotosAccountAvatar {
    private static final String PROFILE_TOKEN_TYPE = "oauth2:openid",
            USER_INFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo",
            CACHE_FILE_PREFIX = "google_account_profile_avatar_";
    public static final String NO_ACCOUNT_SENTINEL = "NO_ACCOUNT", MORPHE_ACCOUNT_PREFS = "morphe_account_prefs",
            KEY_SELECTED_ACCOUNT_INDEX = "selected_account_index";
    private static final long CACHE_MAX_AGE_MILLIS = 6L * 3600L * 1000L;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}", Pattern.CASE_INSENSITIVE);
    private static final String[] DISC_NAMES = {"og_bento_available_account_avatar", "account_avatar",
            "account_header_avatar", "account_particle_disc_item", "og_apd_internal_image_view",
            "photos_settings_account_avatar", "photos_settings_account_adapter_avatar"};

    private static final LruCache<String, Bitmap> MEMORY_AVATARS = new LruCache<String, Bitmap>(8 * 1024 * 1024) {
        @Override protected int sizeOf(String k, Bitmap b) { return b != null ? b.getAllocationByteCount() : 0; }
    };
    private static final Set<String> FETCHING_ACCOUNTS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final AtomicBoolean WINDOW_SCAN_ERROR_LOGGED = new AtomicBoolean();
    private static final Set<View> OBSERVED_WINDOW_ROOTS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>())),
            WATCHED_TOOLBAR_VIEWS = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Map<ImageView, int[]> APPLIED_AVATAR_STATE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String, Integer> RES_ID_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Integer>(32, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Integer> e) { return size() > 512; }
            });

    private static volatile long lastWindowScanUptime, lastGlobalLayoutUptime;
    private static volatile String activeSelectedEmail;
    private static volatile boolean lifecycleRegistered;
    private static SharedPreferences.OnSharedPreferenceChangeListener sAccountsListener;

    private GooglePhotosAccountAvatar() {}

    private static Account[] getAccounts(Context ctx) {
        try { return AccountManager.get(ctx).getAccountsByType(GmsCoreSupportPatch.getEffectiveGmsCoreVendorGroupId()); } catch (Throwable t) { return new Account[0]; }
    }

    public static void install(Activity activity) {
        warmUpMemoryCache(activity);
        restoreSelectedAccount(activity);
        ensureOneGoogleFlagsConfigured(activity);

        if (!lifecycleRegistered && activity.getApplication() != null) {
            activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { tryObserve(a, true, false); }
                @Override public void onActivityStarted(Activity a) { tryObserve(a, false, false); }
                @Override public void onActivityResumed(Activity a) { tryObserve(a, false, true); }
                @Override public void onActivityPaused(Activity a) {}
                @Override public void onActivityStopped(Activity a) {}
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                @Override public void onActivityDestroyed(Activity a) {}
            });
            lifecycleRegistered = true;
        }
        try {
            if (sAccountsListener == null) {
                Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
                sAccountsListener = (sp, key) -> {
                    if (!"key.active-account-key".equals(key)) return;
                    String nat = getNativeActiveEmail(appCtx);
                    if (nat != null) activeSelectedEmail = nat;
                    APPLIED_AVATAR_STATE.clear();
                    Utils.runOnMainThread(() -> scanAllWindowRoots(activity, true));
                };
                appCtx.getSharedPreferences("accounts", Context.MODE_PRIVATE).registerOnSharedPreferenceChangeListener(sAccountsListener);
            }
        } catch (Exception ignored) {}

        Utils.runOnMainThread(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                View decor = activity.getWindow().getDecorView();
                observeWindowRoot(activity, decor);
                prefetchRegisteredAccounts(activity, decor);
                scanAllWindowRoots(activity, true);
            } catch (Throwable t) { Logger.printException(() -> "Error in deferred avatar bridge init", t); }
        });
        for (long d : new long[]{100, 300, 600, 1200, 2000}) Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), d);
    }

    private static void tryObserve(Activity a, boolean peekOnly, boolean scan) {
        try {
            if (a.getWindow() != null) {
                View decor = peekOnly ? a.getWindow().peekDecorView() : a.getWindow().getDecorView();
                if (decor != null) observeWindowRoot(a, decor);
            }
            if (scan) scanAllWindowRoots(a, true);
        } catch (Throwable ignored) {}
    }

    public static void restoreSelectedAccount(Activity activity) {
        try {
            String nativeEmail = getNativeActiveEmail(activity);
            if (nativeEmail != null) { activeSelectedEmail = nativeEmail; return; }
            int idx = activity.getSharedPreferences(MORPHE_ACCOUNT_PREFS, Context.MODE_PRIVATE).getInt(KEY_SELECTED_ACCOUNT_INDEX, -99);
            if (idx == -1) activeSelectedEmail = NO_ACCOUNT_SENTINEL;
            else if (idx >= 0) {
                Account[] accs = getAccounts(activity);
                if (idx < accs.length) activeSelectedEmail = accs[idx].name;
            }
        } catch (Exception e) { Logger.printException(() -> "Could not restore selected account", e); }
    }

    public static void ensureOneGoogleFlagsConfigured(Context ctx) {
        if (ctx != null) Utils.runOnBackgroundThread(() -> syncOneGoogleFlags(ctx));
    }

    public static void syncOneGoogleFlags(Context context) {
        if (context == null) return;
        try {
            File dir = new File(context.getFilesDir(), "phenotype/shared");
            for (String n : new String[]{"com.google.android.libraries.onegoogle#" + context.getPackageName() + ".pb",
                    "com.google.android.libraries.onegoogle#com.google.android.apps.photos.pb"}) {
                File f = new File(dir, n);
                if (f.exists()) f.delete();
            }
        } catch (Throwable t) { Logger.printException(() -> "Could not purge legacy OneGoogle phenotype flags", t); }
    }

    public static boolean isBlueRingEnabled(Context context) {
        if (context == null) return true;
        try { return context.getSharedPreferences("com.google.android.apps.photos.phenotype", Context.MODE_PRIVATE).getBoolean("45781251", true); }
        catch (Throwable t) { return true; }
    }

    private static void warmUpMemoryCache(Activity activity) {
        for (Account acc : getAccounts(activity)) readCachedAvatar(activity, acc.name);
    }

    private static void observeWindowRoot(Activity activity, View root) {
        if (!OBSERVED_WINDOW_ROOTS.add(root)) return;
        ViewTreeObserver vto = root.getViewTreeObserver();
        vto.addOnGlobalLayoutListener(() -> {
            long now = SystemClock.uptimeMillis();
            if (now - lastGlobalLayoutUptime < 300L) return;
            lastGlobalLayoutUptime = now;
            refresh(activity, root);
            scanAllWindowRoots(activity, false);
        });
        vto.addOnWindowFocusChangeListener(hasFocus -> { refresh(activity, root); scanAllWindowRoots(activity, true); });
        refresh(activity, root);
    }

    private static void scanAllWindowRoots(Activity activity, boolean force) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        long now = SystemClock.uptimeMillis();
        if (!force && now - lastWindowScanUptime < 100L) return;
        lastWindowScanUptime = now;
        try {
            View decor = activity.getWindow() != null ? activity.getWindow().peekDecorView() : null;
            if (decor != null) refresh(activity, decor);
            Class<?> wmg = Class.forName("android.view.WindowManagerGlobal");
            Field f = wmg.getDeclaredField("mViews"); f.setAccessible(true);
            Object roots = f.get(wmg.getMethod("getInstance").invoke(null));
            if (roots instanceof List<?>) {
                for (Object r : (List<?>) roots) if (r instanceof View) { observeWindowRoot(activity, (View) r); refresh(activity, (View) r); }
            }
        } catch (Exception e) {
            if (WINDOW_SCAN_ERROR_LOGGED.compareAndSet(false, true)) Logger.printException(() -> "Could not scan all window roots", e);
        }
    }

    private static void refresh(Activity activity, View root) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        applyToolbarAvatar(activity, root);
        applyBentoCenterAvatar(activity, root);
        applySwitchAccountRowAvatar(activity, root);
        findAndApplyAccountRowAvatars(activity, root);
    }

    private static void applyAccountSwitch(Activity activity, String email) {
        activeSelectedEmail = email;
        persistAccountSelection(activity, email);
        APPLIED_AVATAR_STATE.clear();
    }

    private static void applyEmailAvatar(Activity activity, View disc, View root, String email) {
        if (disc == null || email == null || NO_ACCOUNT_SENTINEL.equals(email)) return;
        if (!sameEmail(activeSelectedEmail, email)) applyAccountSwitch(activity, email);
        Bitmap bmp = getOrFetchAvatar(activity, root, email);
        if (bmp != null) setAvatarOnView(activity, disc, bmp);
    }

    private static View findByRes(Activity a, View root, String name) {
        int id = getResId(a, name);
        return id != 0 ? root.findViewById(id) : null;
    }

    private static void applyToolbarAvatar(Activity activity, View root) {
        View v = findByRes(activity, root, "og_apd_internal_image_view");
        if (v == null) return;
        String liveEmail = findEmailOrAccountNearView(activity, v);
        if (liveEmail != null && !sameEmail(liveEmail, activeSelectedEmail)) applyAccountSwitch(activity, liveEmail);
        String nativeEmail = getNativeActiveEmail(activity);
        if (nativeEmail != null && !sameEmail(nativeEmail, activeSelectedEmail)) applyAccountSwitch(activity, nativeEmail);
        if (NO_ACCOUNT_SENTINEL.equals(activeSelectedEmail) || NO_ACCOUNT_SENTINEL.equals(liveEmail)) return;
        String email = activeSelectedEmail != null ? activeSelectedEmail : (nativeEmail != null ? nativeEmail : liveEmail);
        applyEmailAvatar(activity, v, root, email);
        View cur = v;
        for (int d = 0; d < 4 && cur != null; d++) {
            if (WATCHED_TOOLBAR_VIEWS.add(cur)) cur.addOnLayoutChangeListener((x, l, t, r, b, ol, ot, or, ob) -> applyToolbarAvatar(activity, root));
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
    }

    private static void applyBentoCenterAvatar(Activity activity, View root) {
        View disc = findByRes(activity, root, "og_bento_selected_account_avatar");
        if (disc == null) return;
        String email = readEmailFromBentoHeader(activity, root);
        if (email == null) email = activeSelectedEmail != null ? activeSelectedEmail : resolveActiveEmail(activity);
        applyEmailAvatar(activity, disc, root, email);
    }

    private static void applySwitchAccountRowAvatar(Activity activity, View root) {
        View disc = findByRes(activity, root, "og_bento_header_account_avatar");
        Account[] accounts = disc != null ? getAccounts(activity) : new Account[0];
        if (accounts.length <= 1) return;
        String active = readEmailFromBentoHeader(activity, root);
        if (active == null) active = activeSelectedEmail;
        if (active == null || NO_ACCOUNT_SENTINEL.equals(active)) active = accounts[0].name;
        for (Account acc : accounts) {
            if (!sameEmail(acc.name, active)) {
                Bitmap bmp = getOrFetchAvatar(activity, root, acc.name);
                if (bmp != null) setAvatarOnView(activity, disc, bmp);
                return;
            }
        }
    }

    private static void findAndApplyAccountRowAvatars(Activity activity, View root) {
        List<TextView> allTvs = new ArrayList<>();
        collectTextViews(root, allTvs);
        for (TextView tv : allTvs) {
            String email = extractEmail(tv.getText());
            if (email == null) email = extractEmail(tv.getContentDescription());
            if (email != null) {
                attachRowTouchHook(activity, tv, email, false);
                Bitmap bmp = getOrFetchAvatar(activity, root, email);
                View disc = bmp != null ? findRowAvatarDisc(activity, tv) : null;
                if (disc != null) setAvatarOnView(activity, disc, bmp);
            } else if (tv.getText() != null) {
                String s = tv.getText().toString().toLowerCase(Locale.ROOT);
                if (s.contains("without an account") || s.contains("use photos without an account")) {
                    attachRowTouchHook(activity, tv, NO_ACCOUNT_SENTINEL, true);
                }
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private static void attachRowTouchHook(Activity activity, TextView tv, String targetEmail, boolean upOnly) {
        try {
            ViewParent p = tv.getParent();
            for (int d = 0; d < 3 && p instanceof ViewGroup; d++, p = p.getParent()) {
                ((ViewGroup) p).setOnTouchListener((v, ev) -> {
                    int a = ev.getAction();
                    if (a == MotionEvent.ACTION_UP || (!upOnly && a == MotionEvent.ACTION_DOWN)) {
                        activeSelectedEmail = targetEmail;
                        persistAccountSelection(activity, targetEmail);
                        Utils.runOnMainThreadDelayed(() -> scanAllWindowRoots(activity, true), 50);
                    }
                    return false;
                });
            }
        } catch (Throwable ignored) {}
    }

    private static void persistAccountSelection(Activity activity, String email) {
        try {
            SharedPreferences.Editor ed = activity.getSharedPreferences(MORPHE_ACCOUNT_PREFS, Context.MODE_PRIVATE).edit();
            if (NO_ACCOUNT_SENTINEL.equals(email)) { ed.putInt(KEY_SELECTED_ACCOUNT_INDEX, -1).apply(); return; }
            Account[] accounts = getAccounts(activity);
            for (int i = 0; i < accounts.length; i++) {
                if (sameEmail(accounts[i].name, email)) { ed.putInt(KEY_SELECTED_ACCOUNT_INDEX, i).apply(); return; }
            }
        } catch (Exception e) { Logger.printException(() -> "Could not persist account selection", e); }
    }

    @Nullable
    private static Bitmap getOrFetchAvatar(Activity activity, View root, String email) {
        if (email == null || NO_ACCOUNT_SENTINEL.equals(email)) return null;
        Bitmap cached = readCachedAvatar(activity, email);
        if (cached != null) return cached;
        for (Account acc : getAccounts(activity)) {
            if (sameEmail(acc.name, email)) { fetchProfileToken(activity, root, acc); break; }
        }
        return null;
    }

    @Nullable
    private static String readEmailFromBentoHeader(Activity activity, View root) {
        for (String n : new String[]{"og_bento_account_menu_title_text", "og_bento_header_title",
                "og_bento_subtitle_text", "og_bento_account_name_text", "og_bento_email_text"}) {
            View v = findByRes(activity, root, n);
            if (v instanceof TextView) {
                String e = extractEmail(((TextView) v).getText());
                if (e != null) return e;
            }
        }
        List<TextView> tvs = new ArrayList<>();
        collectTextViews(root, tvs);
        for (TextView tv : tvs) { String e = extractEmail(tv.getText()); if (e != null) return e; }
        return null;
    }

    @Nullable
    private static String getNativeActiveEmail(Context context) {
        if (context == null) return null;
        try {
            SharedPreferences pa = context.getSharedPreferences("accounts", Context.MODE_PRIVATE);
            int key = pa.getInt("key.active-account-key", -99);
            if (key == -1) return NO_ACCOUNT_SENTINEL;
            if (key >= 0) {
                String name = pa.getString(key + ".account_name", null);
                if (name != null && !name.trim().isEmpty()) return name.trim();
            }
        } catch (Exception ignored) {}
        return null;
    }

    @Nullable
    private static String resolveActiveEmail(Activity activity) {
        String nat = getNativeActiveEmail(activity);
        if (nat != null) {
            if (!sameEmail(nat, activeSelectedEmail)) { activeSelectedEmail = nat; APPLIED_AVATAR_STATE.clear(); }
            return NO_ACCOUNT_SENTINEL.equals(nat) ? null : nat;
        }
        return (activeSelectedEmail != null && !NO_ACCOUNT_SENTINEL.equals(activeSelectedEmail)) ? activeSelectedEmail : null;
    }

    @Nullable
    private static String findEmailOrAccountNearView(Activity activity, @Nullable View view) {
        Account[] accounts = view != null ? getAccounts(activity) : new Account[0];
        if (accounts.length == 0) return null;
        View cur = view;
        for (int d = 0; cur != null && d < 6; d++) {
            CharSequence desc = cur.getContentDescription();
            if (desc != null) {
                String email = extractEmail(desc);
                if (email != null) return email;
                String sDesc = desc.toString().toLowerCase(Locale.ROOT);
                if (sDesc.contains("without an account") || sDesc.contains("no account") || sDesc.contains("signed out") || sDesc.contains("use without")) {
                    return NO_ACCOUNT_SENTINEL;
                }
                String cleanDesc = sDesc.replaceAll("[^a-z0-9]", "");
                for (Account acc : accounts) {
                    String np = acc.name.toLowerCase(Locale.ROOT);
                    int at = np.indexOf('@');
                    String cu = (at > 0 ? np.substring(0, at) : np).replaceAll("[^a-z0-9]", "");
                    if (sDesc.contains(np) || (!cu.isEmpty() && cleanDesc.contains(cu))) return acc.name;
                }
            }
            String cn = cur.getClass().getName();
            if (!cn.startsWith("android.") && !cn.startsWith("androidx.")) {
                try {
                    for (Field f : cur.getClass().getDeclaredFields()) {
                        f.setAccessible(true);
                        Object val = f.get(cur);
                        if (val == null) continue;
                        String vs = val.toString().toLowerCase(Locale.ROOT);
                        for (Account acc : accounts) if (vs.contains(acc.name.toLowerCase(Locale.ROOT))) return acc.name;
                    }
                } catch (Throwable ignored) {}
            }
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        return null;
    }

    private static boolean isKnownDiscId(Activity a, int id) {
        if (id == 0 || id == View.NO_ID) return false;
        if (id == android.R.id.icon) return true;
        for (String name : DISC_NAMES) if (id == getResId(a, name)) return true;
        return false;
    }

    @Nullable
    private static View findRowAvatarDisc(Activity activity, TextView emailTv) {
        ViewParent parent = emailTv.getParent();
        for (int depth = 0; depth < 4 && parent instanceof ViewGroup; depth++, parent = parent.getParent()) {
            ViewGroup row = (ViewGroup) parent;
            for (int i = 0; i < 6; i++) {
                View d = i < 5 ? findByRes(activity, row, DISC_NAMES[i]) : row.findViewById(android.R.id.icon);
                if (d != null && !isExcluded(activity, d)) return d;
            }
            View childDisc = findAvatarLikeChild(activity, row, emailTv, 0);
            if (childDisc != null) return childDisc;
        }
        return null;
    }

    @Nullable
    private static View findAvatarLikeChild(Activity activity, ViewGroup group, View exclude, int depth) {
        if (depth > 3) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == exclude || isExcluded(activity, child)) continue;
            String cls = child.getClass().getName();
            if (cls.contains("Disc") || cls.contains("Avatar") || isKnownDiscId(activity, child.getId())) return child;
            if (child instanceof ImageView) {
                int w = child.getWidth(), h = child.getHeight();
                if (w == 0 || h == 0 || (w <= 150 && h <= 150)) return child;
            } else if (child instanceof ViewGroup) {
                View nested = findAvatarLikeChild(activity, (ViewGroup) child, exclude, depth + 1);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static void setAvatarOnView(Activity activity, View view, Bitmap bitmap) {
        if (view == null || bitmap == null || isExcluded(activity, view)) return;
        List<ImageView> targets = new ArrayList<>();
        if (view instanceof ImageView) targets.add((ImageView) view);
        else if (view instanceof ViewGroup) collectAvatarImageViews(activity, (ViewGroup) view, targets);

        int bmpHash = bitmap.hashCode();
        for (ImageView target : targets) {
            if (isExcluded(activity, target)) continue;
            int[] prev = APPLIED_AVATAR_STATE.get(target);
            Drawable cur = target.getDrawable();
            if (prev != null && prev[0] == bmpHash && cur instanceof BitmapDrawable
                    && ((BitmapDrawable) cur).getBitmap() != null
                    && System.identityHashCode(((BitmapDrawable) cur).getBitmap()) == prev[1]) continue;
            int size = Math.min(target.getWidth(), target.getHeight());
            Bitmap scaled = (size > 0 && (bitmap.getWidth() != size || bitmap.getHeight() != size))
                    ? Bitmap.createScaledBitmap(bitmap, size, size, true) : bitmap;
            target.setScaleType(ImageView.ScaleType.FIT_CENTER);
            target.setImageDrawable(new BitmapDrawable(target.getResources(), scaled));
            if (target.getForeground() != null) target.setForeground(null);
            target.setVisibility(View.VISIBLE);
            APPLIED_AVATAR_STATE.put(target, new int[]{bmpHash, System.identityHashCode(scaled)});
        }
    }

    private static void collectAvatarImageViews(Activity activity, ViewGroup vg, List<ImageView> out) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View ch = vg.getChildAt(i);
            if (isExcluded(activity, ch)) continue;
            if (ch instanceof ImageView) out.add((ImageView) ch);
            else if (ch instanceof ViewGroup) collectAvatarImageViews(activity, (ViewGroup) ch, out);
        }
    }

    private static boolean containsAnyLower(String s, String... keys) {
        String l = s.toLowerCase(Locale.ROOT);
        for (String k : keys) if (l.contains(k)) return true;
        return false;
    }

    private static boolean isExcluded(Activity activity, @Nullable View view) {
        if (view == null) return true;
        int id = view.getId();
        if (id != 0 && id != View.NO_ID) {
            if (id == getResId(activity, "og_bento_toolbar_close_button") || id == getResId(activity, "og_collapsed_chevron")) return true;
            try {
                if (containsAnyLower(activity.getResources().getResourceEntryName(id),
                        "close", "chevron", "arrow", "toggle", "settings_icon", "help_icon",
                        "backup_status", "feedback", "check_mark", "radio", "switch")) return true;
            } catch (Exception ignored) {}
        }
        CharSequence desc = view.getContentDescription();
        if (desc != null && containsAnyLower(desc.toString(), "close", "dismiss", "collapse", "expand", "backup complete", "settings")) return true;
        for (View cur = view; cur != null; cur = cur.getParent() instanceof View ? (View) cur.getParent() : null) {
            Object tag = cur.getTag();
            if (tag instanceof CharSequence && tag.toString().toLowerCase(Locale.ROOT).contains("no_avatar")) return true;
        }
        return false;
    }

    private static void prefetchRegisteredAccounts(Activity activity, View root) {
        Utils.runOnBackgroundThread(() -> {
            try {
                boolean anyReady = false;
                for (Account acc : getAccounts(activity)) {
                    if (readCachedAvatar(activity, acc.name) != null) anyReady = true;
                    else fetchProfileToken(activity, root, acc);
                }
                if (anyReady) Utils.runOnMainThread(() -> refresh(activity, root));
            } catch (Exception ignored) {}
        });
    }

    private static void fetchProfileToken(Activity activity, View root, Account account) {
        String key = account.name.toLowerCase(Locale.ROOT);
        if (MEMORY_AVATARS.get(key) != null || !FETCHING_ACCOUNTS.add(key)) return;
        try {
            Bundle opts = new Bundle();
            opts.putString("androidPackageName", activity.getPackageName());
            AccountManagerFuture<Bundle> fut = AccountManager.get(activity).getAuthToken(account, PROFILE_TOKEN_TYPE, opts, false, null, null);
            Utils.runOnBackgroundThread(() -> {
                try {
                    String tok = fut.getResult().getString(AccountManager.KEY_AUTHTOKEN);
                    if (tok != null && !tok.isEmpty()) {
                        Bitmap avatar = downloadAvatar(tok);
                        if (avatar != null) {
                            writeCachedAvatar(activity, account.name, avatar);
                            Utils.runOnMainThread(() -> scanAllWindowRoots(activity, true));
                        }
                    }
                } catch (Exception ignored) {} finally { FETCHING_ACCOUNTS.remove(key); }
            });
        } catch (Exception e) { FETCHING_ACCOUNTS.remove(key); }
    }

    @Nullable
    private static Bitmap downloadAvatar(String token) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(USER_INFO_URL).openConnection();
        StringBuilder sb = new StringBuilder();
        try {
            conn.setRequestMethod("GET"); conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Authorization", "Bearer " + token); conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(10000); conn.setReadTimeout(10000);
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            try (BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String ln; while ((ln = r.readLine()) != null) sb.append(ln);
            }
        } finally { conn.disconnect(); }
        String pictureUrl = new JSONObject(sb.toString()).optString("picture", null);
        if (pictureUrl == null || pictureUrl.isEmpty() || containsAnyLower(pictureUrl, "default-user", "default_avatar")) return null;
        HttpURLConnection imgConn = TrustedGoogleMedia.open(pictureUrl, null);
        try (InputStream in = imgConn.getInputStream()) {
            Bitmap raw = BitmapFactory.decodeStream(in);
            return (raw == null || isDefaultBlueSilhouette(raw)) ? null : makeCircular(raw);
        } finally { imgConn.disconnect(); }
    }

    private static boolean nearRgb(int c, int r, int g, int b) {
        return Math.abs(((c >> 16) & 0xff) - r) <= 10 && Math.abs(((c >> 8) & 0xff) - g) <= 10 && Math.abs((c & 0xff) - b) <= 10;
    }

    private static boolean isDefaultBlueSilhouette(@Nullable Bitmap b) {
        if (b == null || b.getWidth() <= 0 || b.getHeight() <= 0) return false;
        try {
            int cx = b.getWidth() / 2;
            return nearRgb(b.getPixel(cx, b.getHeight() / 2), 67, 116, 224)
                    && nearRgb(b.getPixel(cx, Math.max(1, b.getHeight() / 10)), 160, 195, 255);
        } catch (Throwable ignored) { return false; }
    }

    @Nullable
    private static Bitmap makeCircular(@Nullable Bitmap src) {
        if (src == null) return null;
        int size = Math.min(src.getWidth(), src.getHeight());
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        c.drawARGB(0, 0, 0, 0);
        p.setColor(0xFF000000);
        c.drawCircle(size / 2f, size / 2f, size / 2f, p);
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        int ox = (src.getWidth() - size) / 2, oy = (src.getHeight() - size) / 2;
        c.drawBitmap(src, new Rect(ox, oy, ox + size, oy + size), new Rect(0, 0, size, size), p);
        p.setXfermode(null);
        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        float stroke = Math.max(2f, size * 0.025f);
        ring.setStrokeWidth(stroke); ring.setColor(0x25000000);
        c.drawCircle(size / 2f, size / 2f, (size / 2f) - (stroke / 2f), ring);
        return out;
    }

    @Nullable
    private static Bitmap readCachedAvatar(Activity activity, String email) {
        if (email == null || NO_ACCOUNT_SENTINEL.equals(email)) return null;
        String key = email.toLowerCase(Locale.ROOT);
        Bitmap mem = MEMORY_AVATARS.get(key);
        if (mem != null) return mem;
        File f = cacheFile(activity, email);
        if (!f.isFile()) return null;
        if (System.currentTimeMillis() - f.lastModified() > CACHE_MAX_AGE_MILLIS) { f.delete(); return null; }
        try (InputStream in = new FileInputStream(f)) {
            Bitmap bmp = makeCircular(BitmapFactory.decodeStream(in));
            if (bmp == null) return null;
            if (isDefaultBlueSilhouette(bmp)) { f.delete(); return null; }
            MEMORY_AVATARS.put(key, bmp);
            return bmp;
        } catch (Exception ignored) { return null; }
    }

    private static void writeCachedAvatar(Activity activity, String email, Bitmap bmp) {
        if (email == null || bmp == null || NO_ACCOUNT_SENTINEL.equals(email) || isDefaultBlueSilhouette(bmp)) return;
        MEMORY_AVATARS.put(email.toLowerCase(Locale.ROOT), bmp);
        File f = cacheFile(activity, email);
        Utils.runOnBackgroundThread(() -> {
            try (FileOutputStream out = new FileOutputStream(f)) { bmp.compress(Bitmap.CompressFormat.PNG, 100, out); }
            catch (Exception ignored) {}
        });
    }

    private static File cacheFile(Activity activity, String email) {
        String h;
        try {
            byte[] b = MessageDigest.getInstance("SHA-256").digest(email.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(b.length * 2);
            for (byte x : b) sb.append(String.format(Locale.ROOT, "%02x", x & 0xff));
            h = sb.toString();
        } catch (Exception e) { h = Integer.toHexString(email.toLowerCase(Locale.ROOT).hashCode()); }
        return new File(activity.getCacheDir(), CACHE_FILE_PREFIX + h + ".png");
    }

    private static int getResId(Activity activity, String name) {
        Integer cached = RES_ID_CACHE.get(name);
        if (cached != null) return cached;
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        if (id == 0) id = activity.getResources().getIdentifier(name, "id", "com.google.android.apps.photos");
        if (id != 0) RES_ID_CACHE.put(name, id);
        return id;
    }

    private static void collectTextViews(View v, List<TextView> out) {
        if (v instanceof TextView) out.add((TextView) v);
        else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) collectTextViews(vg.getChildAt(i), out);
        }
    }

    @Nullable private static String extractEmail(@Nullable CharSequence t) {
        if (t == null) return null;
        Matcher m = EMAIL_PATTERN.matcher(t);
        return m.find() ? m.group() : null;
    }

    private static boolean sameEmail(@Nullable String a, @Nullable String b) { return a != null && b != null && a.equalsIgnoreCase(b); }
}
