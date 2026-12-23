package app.kyra.extension.shein;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime logic for the Morphe SHEIN patches, ported from the tested
 * SHEIN Helper module. Everything runs in the foreground only, while the
 * user is using the app: no background farming, no captcha/payment bypass,
 * coupons come only from public pages, with pauses and limits.
 *
 * Each patch enables its feature bit; the in-app settings screen can then
 * turn features on/off without re-patching (saved in app preferences).
 */
@SuppressWarnings("unused")
public final class SheinExtension {
    public static final int FEATURE_PROMO_POPUPS = 1;
    public static final int FEATURE_COUPONS = 2;
    public static final int FEATURE_DAILY_REWARDS = 4;
    public static final int FEATURE_REWARD_WIDGET_POPUPS = 8;
    public static final int FEATURE_CLEANER_HOME = 16;
    public static final int FEATURE_SETTINGS = 32;

    // Individual status-toast switches (Settings > Toasts). The master
    // "show toast as status" switch silences all of them at once.
    static final String TOAST_PROMO_POPUP = "toastPromoPopup";
    static final String TOAST_COUPON_TRYING = "toastCouponTrying";
    static final String TOAST_COUPON_BEST = "toastCouponBest";
    static final String TOAST_REWARD_CLAIMED = "toastRewardClaimed";
    static final String TOAST_GAMES_SEARCHING = "toastGamesSearching";
    static final String TOAST_REWARD_WIDGET_POPUP = "toastRewardWidgetPopup";

    private static final String TAG = "MorpheShein";
    private static final String PREFS = "morphe_shein";
    private static final int SETTINGS_ENTRY_TAG = 7712401;
    private static final String[] BUNDLED_CODES = {"M5965V7", "ZBCMKM4", "TLRC33H", "362P265"};

    private static volatile int features;
    private static volatile boolean initialized;
    private static volatile Context ctx;
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> current = new WeakReference<>(null);
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static long lastToastAt;
    private static volatile boolean gamesRunning;
    private static volatile long lastGamesStart;
    private static volatile boolean gamesToastShown;
    private static volatile boolean gamesNoButtonsToastShown;
    private static final Set<Object> handledSheets =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Object> runningSheets =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static volatile long lastGiftBoxClickAt;
    private static volatile long lastRewardClaimToastAt;

    private SheinExtension() {
    }

    // ---------- entry points called from the patches ----------

    public static void enableFeature(int feature) {
        features |= feature;
    }

    public static void init(Context context) {
        if (initialized || context == null) return;
        initialized = true;
        try {
            ctx = context.getApplicationContext();
            prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (context instanceof Application) {
                ((Application) context).registerActivityLifecycleCallbacks(
                        new Application.ActivityLifecycleCallbacks() {
                            public void onActivityCreated(Activity a, Bundle b) {
                            }

                            public void onActivityStarted(Activity a) {
                            }

                            public void onActivityResumed(Activity a) {
                                current = new WeakReference<>(a);
                                startScanLoop();
                            }

                            public void onActivityPaused(Activity a) {
                                if (current.get() == a) current = new WeakReference<>(null);
                                removeSettingsEntry(a);
                            }

                            public void onActivityStopped(Activity a) {
                            }

                            public void onActivitySaveInstanceState(Activity a, Bundle b) {
                            }

                            public void onActivityDestroyed(Activity a) {
                            }
                        });
            }
        } catch (Throwable t) {
            Log.w(TAG, "init fail", t);
        }
    }

    /** Called at the start of SHEIN's promo popup entry points. */
    public static boolean shouldBlockPromoPopup() {
        boolean block = featureOn(FEATURE_PROMO_POPUPS, "promoPopups");
        if (block) toast(t("Popup omitido", "Popup skipped"), true, TOAST_PROMO_POPUP);
        return block;
    }

    // ---------- preferences / helpers ----------

    static boolean featureOn(int feature, String prefKey) {
        if ((features & feature) == 0) return false;
        SharedPreferences p = prefs;
        return p == null || p.getBoolean(prefKey, true);
    }

    static int featuresMask() {
        return features;
    }

    static String userCodes() {
        SharedPreferences p = prefs;
        return p == null ? "" : p.getString("userCodes", "");
    }

    static void saveUserCodes(String codes) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString("userCodes", codes).apply();
    }

    // Cooldown between automatic coupon runs, in minutes. Default 10;
    // 0 (or the switch off) means no cooldown. Set from Settings > Coupons,
    // where a warning explains the account risk of trying too often.
    static int couponCooldownMinutes() {
        SharedPreferences p = prefs;
        if (p == null) return 10;
        if (!p.getBoolean("couponCooldownEnabled", true)) return 0;
        int mins = p.getInt("couponCooldownMinutes", 10);
        return Math.max(0, Math.min(1440, mins));
    }

    static int savedCouponCooldownMinutes() {
        SharedPreferences p = prefs;
        if (p == null) return 10;
        return Math.max(0, Math.min(1440, p.getInt("couponCooldownMinutes", 10)));
    }

    static void saveCouponCooldown(boolean enabled, int minutes) {
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean("couponCooldownEnabled", enabled && minutes > 0)
                    .putInt("couponCooldownMinutes",
                            Math.max(0, Math.min(1440, minutes)))
                    .apply();
        }
    }

    static boolean pref(String key, boolean def) {
        SharedPreferences p = prefs;
        return p == null ? def : p.getBoolean(key, def);
    }

    static void setPref(String key, boolean value) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(key, value).apply();
    }

    static boolean spanish() {
        return "es".equals(Locale.getDefault().getLanguage());
    }

    static String t(String es, String en) {
        return spanish() ? es : en;
    }

    /**
     * Status toast; silent when "show toast as status" is off. Toasts are
     * OFF by default: they only show if the user turned them on in
     * Settings > Toasts (a saved choice always wins over the default).
     */
    static void toast(final String msg, boolean throttle) {
        toast(msg, throttle, null);
    }

    /** Status toast of one kind; also silent when that kind is switched off. */
    static void toast(final String msg, boolean throttle, String type) {
        if (!pref("showToastStatus", false)) return;
        if (type != null && !pref(type, false)) return;
        long now = System.currentTimeMillis();
        if (throttle && now - lastToastAt < 3000) return;
        lastToastAt = now;
        final Context c = ctx;
        if (c == null) return;
        main.post(new Runnable() {
            public void run() {
                try {
                    Toast.makeText(c, msg, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    static String norm(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return n.toLowerCase(Locale.ROOT).trim();
    }

    // ---------- foreground scan loop ----------

    private static volatile boolean scanLoopRunning;

    private static void startScanLoop() {
        if (scanLoopRunning) return;
        scanLoopRunning = true;
        main.postDelayed(new Runnable() {
            public void run() {
                Activity a = current.get();
                if (a == null || a.isFinishing()) {
                    scanLoopRunning = false;
                    return;
                }
                try {
                    scan(a);
                } catch (Throwable t) {
                    Log.w(TAG, "scan fail", t);
                }
                main.postDelayed(this, 900);
            }
        }, 600);
    }

    private static void scan(Activity a) {
        if (a.getWindow() == null) return;
        View decor = a.getWindow().getDecorView();
        String decorText = viewText(decor);
        updateSettingsEntry(a, decor, decorText);

        boolean couponSheetOpen = false;
        for (View root : allWindowRoots()) {
            String text = viewText(root);
            if (isCouponSheet(root, text)) couponSheetOpen = true;
            if (featureOn(FEATURE_COUPONS, "coupons") && isCouponSheet(root, text)) {
                onCouponSheetFound(root);
                continue;
            }
            if (featureOn(FEATURE_REWARD_WIDGET_POPUPS, "rewardWidgetPopups")) {
                if (handleRewardPopup(root, text)) continue;
                if (isWidgetPromo(text) && root != decor) {
                    if (clickExact(root, "cerrar") || clickExact(root, "close")
                            || clickExact(root, "x") || clickExact(root, "×")) {
                        toast(t("Popup omitido: widget", "Popup skipped: widget"), true, TOAST_REWARD_WIDGET_POPUP);
                        continue;
                    }
                }
                hideLureIn(root, 0);
                hideWidgetBanner(root);
            }
            if (featureOn(FEATURE_PROMO_POPUPS, "promoPopups") && root != decor
                    && promoText(text) && !functional(text)) {
                if (clickExact(root, "cerrar") || clickExact(root, "close")
                        || clickExact(root, "x") || clickExact(root, "×")) {
                    toast(t("Popup omitido", "Popup skipped"), true, TOAST_PROMO_POPUP);
                }
            }
        }
        if (couponPanel != null) {
            // The sheet can flicker while it re-renders after applying a
            // code; only drop the panel once the sheet is really gone.
            if (couponSheetOpen) {
                couponPanelMissingScans = 0;
            } else if (!couponPanel.isAttachedToWindow()
                    || ++couponPanelMissingScans >= 3) {
                removeCouponPanel();
                couponPanelMissingScans = 0;
            }
        }
        if (featureOn(FEATURE_CLEANER_HOME, "cleanerHome")
                && a.getClass().getName().contains("MainTabsActivity")) {
            hidePromoBanners(decor, 0);
        }
        if (featureOn(FEATURE_REWARD_WIDGET_POPUPS, "rewardWidgetPopups")) scanWebPopups();
        if (featureOn(FEATURE_DAILY_REWARDS, "dailyRewards")) maybeStartGames(a);
    }

    // ---------- generic view helpers ----------

    static void collectViews(View v, List<View> out, int depth) {
        if (v == null || depth > 22 || out.size() > 3000) return;
        // Never read our own coupon panel back as if it were SHEIN's text:
        // its "ahorro $X" rows would fake the saving of every later code.
        Object tag = v.getTag();
        if (tag instanceof Integer && (Integer) tag == COUPON_PANEL_TAG) return;
        out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collectViews(g.getChildAt(i), out, depth + 1);
        }
    }

    static String viewText(View v) {
        StringBuilder s = new StringBuilder();
        List<View> all = new ArrayList<>();
        collectViews(v, all, 0);
        for (View x : all) {
            if (x instanceof TextView) {
                CharSequence t = ((TextView) x).getText();
                if (t != null) s.append(t).append(' ');
            }
            CharSequence cd = x.getContentDescription();
            if (cd != null) s.append(cd).append(' ');
        }
        return norm(s.toString());
    }

    /** Every window of the process (activity, dialogs, bottom sheets). Main thread only. */
    static List<View> allWindowRoots() {
        LinkedHashSet<View> roots = new LinkedHashSet<>();
        Activity a = current.get();
        try {
            Class<?> wmg = Class.forName("android.view.WindowManagerGlobal");
            Object inst = wmg.getMethod("getInstance").invoke(null);
            Field f = wmg.getDeclaredField("mViews");
            f.setAccessible(true);
            Object views = f.get(inst);
            if (views instanceof List) {
                for (Object v : new ArrayList<>((List<?>) views)) {
                    if (v instanceof View) roots.add((View) v);
                }
            }
        } catch (Throwable ignored) {
        }
        if (a != null && a.getWindow() != null) roots.add(a.getWindow().getDecorView());
        return new ArrayList<>(roots);
    }

    static List<String> captureTextsMain() {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (View r : allWindowRoots()) {
            List<View> all = new ArrayList<>();
            collectViews(r, all, 0);
            for (View x : all) {
                if (x.getVisibility() == View.GONE) continue;
                if (x instanceof TextView) {
                    CharSequence t = ((TextView) x).getText();
                    if (t != null) {
                        String v = t.toString().trim().replaceAll("\\s+", " ");
                        if (v.length() >= 2 && v.length() <= 300) out.add(v);
                    }
                }
                CharSequence cd = x.getContentDescription();
                if (cd != null && cd.length() >= 2 && cd.length() <= 300) out.add(cd.toString().trim());
            }
        }
        return new ArrayList<>(out);
    }

    static List<String> rawTexts() {
        if (Looper.myLooper() == Looper.getMainLooper()) return captureTextsMain();
        final List<String>[] box = new List[1];
        final CountDownLatch latch = new CountDownLatch(1);
        main.post(new Runnable() {
            public void run() {
                try {
                    box[0] = captureTextsMain();
                } catch (Throwable ignored) {
                }
                latch.countDown();
            }
        });
        try {
            latch.await(3, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
        }
        return box[0] == null ? new ArrayList<String>() : box[0];
    }

    static String screenText() {
        StringBuilder sb = new StringBuilder();
        for (String s : rawTexts()) sb.append(s).append(" | ");
        return norm(sb.toString());
    }

    static View findClickableExact(View root, String exact) {
        List<View> all = new ArrayList<>();
        collectViews(root, all, 0);
        for (View x : all) {
            if (x.getVisibility() != View.VISIBLE || !x.isShown()) continue;
            String t = "";
            if (x instanceof TextView) t = norm(String.valueOf(((TextView) x).getText()));
            if (t.isEmpty()) t = norm(String.valueOf(x.getContentDescription()));
            if (!t.equals(exact)) continue;
            View cur = x;
            for (int i = 0; i < 5 && cur != null; i++) {
                if (cur.isClickable() && cur.isEnabled()) return cur;
                cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            }
            return x;
        }
        return null;
    }

    static boolean clickExact(View root, String exact) {
        View v = findClickableExact(root, exact);
        if (v == null) return false;
        try {
            return v.performClick();
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean functional(String t) {
        String[] ok = {"login", "iniciar sesion", "password", "contrasena", "privacy", "privacidad",
                "payment", "pago", "tarjeta", "captcha", "verific", "permission", "permiso",
                "mis cupones", "aplicar cupon", "recomendado para ti", "cupon de producto"};
        for (String k : ok) if (t.contains(k)) return true;
        return false;
    }

    static boolean promoText(String t) {
        String[] k = {"ahorros maximos", "ver en el carrito", "ruleta", "gira y gana",
                "iphone dou", "sorteo", "regalo sorpresa", "cupon sorpresa",
                "oferta exclusiva para ti", "elige tu regalo", "creditos de recompensa",
                "hasta 60%", "producto gratis"};
        for (String s : k) if (t.contains(s)) return true;
        return false;
    }

    // ---------- reward / widget popups, floating offers ----------

    static boolean isWidgetPromo(String t) {
        return t.contains("agrega el widget") || t.contains("widget a tu pantalla de inicio")
                || t.contains("add the widget") || t.contains("widget to your home screen");
    }

    /**
     * Streak gift box ("Registro para 2 día / Abre tu caja de regalo
     * ahora" with an "Ábrelo" button). The gift wording must be in the
     * same window as the button, so "Ábrelo"/"Open it" is never tapped
     * on product pages or anywhere else.
     */
    static boolean isGiftBoxPopup(String t) {
        return t.contains("abre tu caja de regalo") || t.contains("caja de regalo ahora")
                || (t.contains("caja de regalo") && (t.contains("registro para")
                        || t.contains("dias racha") || t.contains("dias de racha")))
                || t.contains("open your gift box") || t.contains("gift box now")
                || (t.contains("gift box") && (t.contains("check-in")
                        || t.contains("check in") || t.contains("streak")
                        || t.contains("reward")));
    }

    static boolean isRewardPopup(String t) {
        return t.contains("aqui esta tu recompensa") || t.contains("here is your reward")
                || (t.contains("felicidades") && t.contains("puntos"))
                || (t.contains("congratulations") && t.contains("points"))
                || ((t.contains("dias de racha") || t.contains("dias racha"))
                        && t.contains("puntos"))
                || ((t.contains("day streak") || t.contains("days streak"))
                        && t.contains("points"))
                || (t.contains("entendido") && t.contains("puntos") && t.contains("recompensa"))
                || (t.contains("got it") && t.contains("points") && t.contains("reward"));
    }

    private static void rewardClaimedToast() {
        long now = System.currentTimeMillis();
        if (now - lastRewardClaimToastAt < 10000) return;
        lastRewardClaimToastAt = now;
        toast(t("Recompensa reclamada", "Reward claimed"), true, TOAST_REWARD_CLAIMED);
    }

    /** Re-scan soon after opening the gift box to catch "Entendido". */
    private static void scheduleFastRewardRescan() {
        for (long delay : new long[]{350, 750}) {
            main.postDelayed(new Runnable() {
                public void run() {
                    Activity a = current.get();
                    if (a == null || a.isFinishing()) return;
                    try {
                        scan(a);
                    } catch (Throwable t) {
                        Log.w(TAG, "fast reward rescan fail", t);
                    }
                }
            }, delay);
        }
    }

    /**
     * Hide the reward overlay before tapping its button, when it can be
     * told apart from the page underneath: a separate dialog window, or
     * the highest container below the decor whose own text is just the
     * popup's. Visibility is restored shortly after, so a reused window
     * can never stay invisible; by then the claim has normally closed
     * the popup, and if it has not, the next scan hides/taps it again.
     */
    private static void hideRewardOverlay(View root, View button) {
        try {
            Activity a = current.get();
            View decor = a != null && a.getWindow() != null
                    ? a.getWindow().getDecorView() : null;
            View target = null;
            if (root != decor) {
                target = root;
            } else {
                View cur = button.getParent() instanceof View
                        ? (View) button.getParent() : null;
                while (cur != null && cur != decor) {
                    String own = viewText(cur);
                    if (own.length() > 500
                            || !(isGiftBoxPopup(own) || isRewardPopup(own))) break;
                    target = cur;
                    cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
                }
            }
            if (target == null || target == decor
                    || target.getVisibility() != View.VISIBLE) return;
            final View hide = target;
            hide.setVisibility(View.INVISIBLE);
            main.postDelayed(new Runnable() {
                public void run() {
                    try {
                        if (hide.getVisibility() == View.INVISIBLE) {
                            hide.setVisibility(View.VISIBLE);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }, 1600);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Claim the streak reward quietly while SHEIN is in the foreground:
     * tap "Ábrelo" on the gift box, then "Entendido" on the points
     * popup, hiding the overlay first so it never interrupts. Only the
     * completed claim shows a status toast.
     */
    static boolean handleRewardPopup(View root, String text) {
        if (isGiftBoxPopup(text)) {
            View open = findClickableExact(root, "abrelo");
            if (open == null) open = findClickableExact(root, "open it");
            if (open == null) return false;
            long now = System.currentTimeMillis();
            if (now - lastGiftBoxClickAt < 2000) return true;
            lastGiftBoxClickAt = now;
            hideRewardOverlay(root, open);
            boolean clicked;
            try {
                clicked = open.performClick();
            } catch (Throwable ignored) {
                clicked = false;
            }
            if (clicked) scheduleFastRewardRescan();
            return clicked;
        }
        if (!isRewardPopup(text)) return false;
        View ok = findClickableExact(root, "entendido");
        if (ok == null) ok = findClickableExact(root, "got it");
        if (ok == null) return false;
        hideRewardOverlay(root, ok);
        boolean clicked;
        try {
            clicked = ok.performClick();
        } catch (Throwable ignored) {
            clicked = false;
        }
        if (clicked) rewardClaimedToast();
        return clicked;
    }

    static void hideLureIn(View v, int depth) {
        if (v == null || depth > 14 || v.getVisibility() != View.VISIBLE) return;
        String cn = v.getClass().getName();
        if (cn.contains("FloatingLure") || cn.contains("CartLure") || cn.contains("LureWidget")) {
            v.setVisibility(View.GONE);
            toast(t("Popup omitido: oferta flotante", "Popup skipped: floating offer"), true, TOAST_REWARD_WIDGET_POPUP);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) hideLureIn(g.getChildAt(i), depth + 1);
        }
    }

    /** Bottom banner "add the widget": hide its container, never tap it. */
    static void hideWidgetBanner(View root) {
        try {
            List<View> all = new ArrayList<>();
            collectViews(root, all, 0);
            float density = root.getResources().getDisplayMetrics().density;
            for (View x : all) {
                if (!(x instanceof TextView) || x.getVisibility() != View.VISIBLE) continue;
                if (!isWidgetPromo(norm(String.valueOf(((TextView) x).getText())))) continue;
                View target = x;
                View cur = x.getParent() instanceof View ? (View) x.getParent() : null;
                for (int i = 0; i < 4 && cur != null && cur != root; i++) {
                    if (cur.getHeight() > 0 && cur.getHeight() <= 190 * density) target = cur;
                    else break;
                    cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
                }
                if (target != root && target.getVisibility() == View.VISIBLE) {
                    target.setVisibility(View.GONE);
                    toast(t("Popup omitido: widget", "Popup skipped: widget"), true, TOAST_REWARD_WIDGET_POPUP);
                }
                return;
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * H5/WebView versions of the reward/widget popups, including the
     * streak gift box: hide its overlay, tap "Ábrelo", then tap
     * "Entendido" on the points popup. Never taps "Agregar ahora", and
     * "Ábrelo"/"Open it" only with gift-box wording on the same page.
     */
    static void scanWebPopups() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            main.post(new Runnable() {
                public void run() {
                    scanWebPopups();
                }
            });
            return;
        }
        try {
            for (WebView w : findWebViewsMain()) {
                if (!w.isShown()) continue;
                String js = "(function(){try{"
                        + "var norm=function(s){return (s||'').toString().normalize('NFD').replace(/[\\u0300-\\u036f]/g,'').toLowerCase();};"
                        + "var txt=function(e){return norm(e.innerText||e.textContent).replace(/\\s+/g,' ').trim();};"
                        + "var body=norm(document.body?document.body.innerText:'');"
                        + "var els=document.querySelectorAll('button,a,[role=button],div,span');"
                        + "var findBtn=function(names){var best=null,bestArea=1e18,bestPref=false;for(var i=0;i<els.length;i++){var e=els[i];if(names.indexOf(txt(e))<0)continue;var r=e.getBoundingClientRect();if(r.width<8||r.height<8)continue;var pref=(e.tagName==='BUTTON'||e.tagName==='A'||e.getAttribute('role')==='button');var area=r.width*r.height;if((pref&&!bestPref)||(pref===bestPref&&area<bestArea)){best=e;bestArea=area;bestPref=pref;}}return best;};"
                        + "var hideOverlay=function(btn){var best=null,c=btn.parentElement;while(c&&c!==document.body){var t=norm(c.innerText||'');if(t.length>500)break;var cs=window.getComputedStyle(c);var r=c.getBoundingClientRect();if((cs.position==='fixed'||cs.position==='absolute')&&r.height>=window.innerHeight*0.4)best=c;c=c.parentElement;}if(best){best.style.visibility='hidden';best.style.pointerEvents='none';setTimeout(function(){best.style.visibility='';best.style.pointerEvents='';},4000);}};"
                        + "var gift=(body.indexOf('abre tu caja de regalo')>=0||body.indexOf('caja de regalo ahora')>=0||(body.indexOf('caja de regalo')>=0&&(body.indexOf('registro para')>=0||body.indexOf('dias racha')>=0||body.indexOf('dias de racha')>=0))||body.indexOf('open your gift box')>=0||body.indexOf('gift box now')>=0||(body.indexOf('gift box')>=0&&(body.indexOf('check-in')>=0||body.indexOf('check in')>=0||body.indexOf('streak')>=0||body.indexOf('reward')>=0)));"
                        + "if(gift){var b=findBtn(['abrelo','open it']);if(b){var now=Date.now();if(window.__morpheGiftAt&&now-window.__morpheGiftAt<2000)return 'giftwait';window.__morpheGiftAt=now;hideOverlay(b);b.click();return 'gift';}}"
                        + "var reward=(body.indexOf('aqui esta tu recompensa')>=0||body.indexOf('here is your reward')>=0||(body.indexOf('felicidades')>=0&&body.indexOf('puntos')>=0)||(body.indexOf('congratulations')>=0&&body.indexOf('points')>=0)||((body.indexOf('dias de racha')>=0||body.indexOf('dias racha')>=0)&&body.indexOf('puntos')>=0)||((body.indexOf('day streak')>=0||body.indexOf('days streak')>=0)&&body.indexOf('points')>=0)||(body.indexOf('entendido')>=0&&body.indexOf('puntos')>=0&&body.indexOf('recompensa')>=0)||(body.indexOf('got it')>=0&&body.indexOf('points')>=0&&body.indexOf('reward')>=0));"
                        + "if(reward){var b2=findBtn(['entendido','got it']);if(b2){var now2=Date.now();if(window.__morpheRewardAt&&now2-window.__morpheRewardAt<2000)return 'rewardwait';window.__morpheRewardAt=now2;hideOverlay(b2);b2.click();return 'reward';}}"
                        + "if(body.indexOf('agrega el widget')>=0||body.indexOf('widget a tu pantalla de inicio')>=0){ for(var i=0;i<els.length;i++){var e=els[i];var t=txt(e);  if(t==='agregar ahora')continue;  if(t==='x'||t==='\\u00d7'||t==='cerrar'||t==='close'){var r=e.getBoundingClientRect();   if(r.width>=8&&r.height>=8){e.click();return 'widget';}}}"
                        + " for(var i=0;i<els.length;i++){var e=els[i];var t=norm(e.innerText||e.textContent);  if(t.indexOf('agrega el widget')>=0&&t.length<220){var c=e;   for(var k=0;k<6&&c.parentElement;k++){var pt=norm(c.parentElement.innerText||'');    if(pt.length>=220)break;c=c.parentElement;}   c.style.display='none';return 'widget';}}}"
                        + "return '';}catch(err){return '';}})()";
                w.evaluateJavascript(js, new android.webkit.ValueCallback<String>() {
                    public void onReceiveValue(String v) {
                        try {
                            String r = v == null ? "" : v.replaceAll("^\"|\"$", "").trim();
                            if (r.equals("gift")) {
                                scheduleFastRewardRescan();
                            } else if (r.equals("reward")) {
                                rewardClaimedToast();
                            } else if (r.equals("widget")) {
                                toast(t("Popup omitido: widget", "Popup skipped: widget"), true, TOAST_REWARD_WIDGET_POPUP);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    // ---------- cleaner home ----------

    /** Hide floating layers and promotional banners on the home tabs. */
    static void hidePromoBanners(View v, int depth) {
        if (v == null || depth > 16) return;
        if (v.getVisibility() == View.VISIBLE) {
            String cn = v.getClass().getName();
            if (cn.contains("HomeFloating") || cn.contains("FloatingLayer")
                    || cn.contains("FloatingLure") || cn.contains("CartLure")) {
                v.setVisibility(View.GONE);
                return;
            }
            if (v instanceof TextView) {
                String text = norm(String.valueOf(((TextView) v).getText()));
                if (promoText(text) && !functional(text)) {
                    float density = v.getResources().getDisplayMetrics().density;
                    View target = v;
                    View cur = v.getParent() instanceof View ? (View) v.getParent() : null;
                    for (int i = 0; i < 4 && cur != null; i++) {
                        if (cur.getHeight() > 0 && cur.getHeight() <= 190 * density) target = cur;
                        else break;
                        cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
                    }
                    if (target.getVisibility() == View.VISIBLE
                            && target.getHeight() > 0 && target.getHeight() <= 190 * density) {
                        target.setVisibility(View.GONE);
                        return;
                    }
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) hidePromoBanners(g.getChildAt(i), depth + 1);
        }
    }

    // ---------- in-app settings ----------

    /** Text of the views actually on screen (hidden tabs/fragments excluded). */
    private static String visibleText(View root) {
        StringBuilder sb = new StringBuilder();
        List<View> all = new ArrayList<>();
        collectViews(root, all, 0);
        for (View x : all) {
            if (!x.isShown()) continue;
            if (x instanceof TextView) {
                CharSequence t = ((TextView) x).getText();
                if (t != null) sb.append(t).append(' ');
            }
            CharSequence cd = x.getContentDescription();
            if (cd != null) sb.append(cd).append(' ');
        }
        return norm(sb.toString());
    }

    /**
     * True only on SHEIN's own Settings screen. The exact activity class is
     * definitive; otherwise several rows that only exist there must be
     * visible at once. Reading every text in the hierarchy (including
     * hidden tabs) made the entry pill appear all over the app, e.g. over
     * the cart's buy button, so only visible text counts and shopping
     * screens are ruled out explicitly.
     */
    private static boolean isSettingsScreen(Activity a, View decor) {
        String cls = a.getClass().getName();
        if (cls.endsWith(".SettingActivity") || cls.endsWith("/SettingActivity")) return true;
        String text = visibleText(decor);
        if (text.contains("carrito") || text.contains("mis cupones")
                || text.contains("aplicar cupon") || text.contains("my coupons")) {
            return false;
        }
        String[] rows = {"mi libreta de direcciones", "mis opciones de pago",
                "administrar mi cuenta", "preferencias de contacto",
                "lista de contactos bloqueados", "borrar cache",
                "politica de privacidad y cookies", "terminos y condiciones",
                "calificacion y comentarios", "my address book",
                "my payment options", "manage my account", "contact preferences",
                "blocked contacts", "clear cache", "privacy policy",
                "terms and conditions", "rate and review"};
        int hits = 0;
        for (String row : rows) if (text.contains(row)) hits++;
        return hits >= 3;
    }

    private static void removeSettingsEntry(Activity a) {
        try {
            if (a == null || a.getWindow() == null) return;
            View decor = a.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            View existing = ((FrameLayout) decor).findViewWithTag(SETTINGS_ENTRY_TAG);
            if (existing != null) ((FrameLayout) decor).removeView(existing);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Entry point on SHEIN's settings screen: a small "Morphe SHEIN" pill
     * that opens the mod settings. (Injecting a native-looking row into
     * SHEIN's own list is not reliable across layouts, so the entry floats
     * over the settings screen instead.)
     */
    private static void updateSettingsEntry(final Activity a, View decor, String decorText) {
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout frame = (FrameLayout) decor;
        View existing = frame.findViewWithTag(SETTINGS_ENTRY_TAG);
        boolean show = featureOn(FEATURE_SETTINGS, "settingsEntry") && isSettingsScreen(a, decor);
        if (!show) {
            if (existing != null) frame.removeView(existing);
            return;
        }
        if (existing != null) return;
        float density = a.getResources().getDisplayMetrics().density;
        TextView pill = new TextView(a);
        pill.setTag(SETTINGS_ENTRY_TAG);
        pill.setText("Morphe SHEIN");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(14);
        pill.setPadding((int) (16 * density), (int) (10 * density),
                (int) (16 * density), (int) (10 * density));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFE91E63);
        bg.setCornerRadius(24 * density);
        pill.setBackground(bg);
        pill.setElevation(8 * density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.END;
        lp.setMargins(0, 0, (int) (16 * density), (int) (96 * density));
        pill.setLayoutParams(lp);
        pill.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showSettings(a);
            }
        });
        frame.addView(pill);
    }

    private static Switch addToggle(Context c, LinearLayout parent, String label,
                                    final String key, boolean def) {
        Switch sw = new Switch(c);
        sw.setText(label);
        sw.setTextSize(16);
        sw.setChecked(pref(key, def));
        int pad = (int) (8 * c.getResources().getDisplayMetrics().density);
        sw.setPadding(pad, pad, pad, pad);
        sw.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(android.widget.CompoundButton b, boolean checked) {
                setPref(key, checked);
            }
        });
        parent.addView(sw);
        return sw;
    }

    /**
     * Opens the mod settings as its own full screen (SettingsActivity,
     * declared in the manifest by the In-app settings patch). Falls back
     * to the old dialog if the activity cannot be started.
     */
    static void showSettings(final Activity a) {
        try {
            a.startActivity(new android.content.Intent(a, SettingsActivity.class));
            return;
        } catch (Throwable t) {
            Log.w(TAG, "settings activity fail, using dialog", t);
        }
        showSettingsDialog(a);
    }

    private static void showSettingsDialog(final Activity a) {
        try {
            float density = a.getResources().getDisplayMetrics().density;
            LinearLayout layout = new LinearLayout(a);
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (16 * density);
            layout.setPadding(pad, pad, pad, pad);

            if ((features & FEATURE_PROMO_POPUPS) != 0) {
                addToggle(a, layout, t("Sin popups promocionales", "Disable promo popups"),
                        "promoPopups", true);
            }
            if ((features & FEATURE_COUPONS) != 0) {
                addToggle(a, layout, t("Cupones automáticos", "Automatic coupons"),
                        "coupons", true);
            }
            if ((features & FEATURE_DAILY_REWARDS) != 0) {
                addToggle(a, layout, t("Recompensas diarias y juegos", "Daily rewards and games"),
                        "dailyRewards", true);
            }
            if ((features & FEATURE_REWARD_WIDGET_POPUPS) != 0) {
                addToggle(a, layout,
                        t("Sin popups de recompensas ni widget", "No reward or widget popups"),
                        "rewardWidgetPopups", true);
            }
            if ((features & FEATURE_CLEANER_HOME) != 0) {
                addToggle(a, layout, t("Inicio más limpio", "Cleaner home screen"),
                        "cleanerHome", true);
            }
            addToggle(a, layout, t("Mostrar toast como status", "Show toast as status"),
                    "showToastStatus", false);
            if ((features & FEATURE_PROMO_POPUPS) != 0) {
                addToggle(a, layout, t("Toast: popup promocional omitido",
                        "Toast: promo popup skipped"), TOAST_PROMO_POPUP, false);
            }
            if ((features & FEATURE_COUPONS) != 0) {
                addToggle(a, layout, t("Toast: cupón probado",
                        "Toast: coupon being tried"), TOAST_COUPON_TRYING, false);
                addToggle(a, layout, t("Toast: mejor cupón aplicado",
                        "Toast: best coupon applied"), TOAST_COUPON_BEST, false);
            }
            if ((features & (FEATURE_DAILY_REWARDS | FEATURE_REWARD_WIDGET_POPUPS)) != 0) {
                addToggle(a, layout, t("Toast: recompensa o juego reclamado",
                        "Toast: reward or game claimed"), TOAST_REWARD_CLAIMED, false);
            }
            if ((features & FEATURE_DAILY_REWARDS) != 0) {
                addToggle(a, layout, t("Toast: buscando recompensas al abrir",
                        "Toast: looking for rewards on open"), TOAST_GAMES_SEARCHING, false);
            }
            if ((features & FEATURE_REWARD_WIDGET_POPUPS) != 0) {
                addToggle(a, layout, t("Toast: popup de recompensa o widget oculto",
                        "Toast: reward or widget popup hidden"),
                        TOAST_REWARD_WIDGET_POPUP, false);
            }

            if ((features & FEATURE_COUPONS) != 0) {
                TextView label = new TextView(a);
                label.setText(t("Tus códigos de cupón (opcional, separados por espacios)",
                        "Your coupon codes (optional, space separated)"));
                label.setPadding(0, pad, 0, 0);
                layout.addView(label);
                final EditText codes = new EditText(a);
                codes.setInputType(InputType.TYPE_CLASS_TEXT);
                codes.setText(prefs == null ? "" : prefs.getString("userCodes", ""));
                layout.addView(codes);
                TextView save = new TextView(a);
                save.setText(t("Guardar códigos", "Save codes"));
                save.setTextSize(16);
                save.setPadding(pad, pad, pad, pad);
                save.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        if (prefs != null) {
                            prefs.edit().putString("userCodes",
                                    codes.getText().toString().trim()).apply();
                        }
                        toast(t("Códigos guardados", "Codes saved"), false);
                    }
                });
                layout.addView(save);

                TextView warning = new TextView(a);
                warning.setText(t(
                        "⚠ Advertencia: probar cupones muy seguido puede hacer que SHEIN limite o marque tu cuenta. Desactivar el enfriamiento o bajarlo es bajo tu responsabilidad.",
                        "⚠ Warning: trying coupons too often can make SHEIN limit or flag your account. Turning the cooldown off or lowering it is at your own risk."));
                warning.setTextColor(0xFF8D5A00);
                warning.setPadding(0, pad, 0, 0);
                layout.addView(warning);
                addToggle(a, layout, t("Usar enfriamiento entre pruebas",
                        "Use cooldown between tries"), "couponCooldownEnabled", true);
                TextView minutesLabel = new TextView(a);
                minutesLabel.setText(t(
                        "Minutos de enfriamiento (0 = sin enfriamiento)",
                        "Cooldown minutes (0 = no cooldown)"));
                layout.addView(minutesLabel);
                final EditText minutes = new EditText(a);
                minutes.setInputType(InputType.TYPE_CLASS_NUMBER);
                minutes.setText(String.valueOf(savedCouponCooldownMinutes()));
                layout.addView(minutes);
                TextView saveCooldown = new TextView(a);
                saveCooldown.setText(t("Guardar enfriamiento", "Save cooldown"));
                saveCooldown.setTextSize(16);
                saveCooldown.setPadding(pad, pad, pad, pad);
                saveCooldown.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        int mins;
                        try {
                            mins = Integer.parseInt(minutes.getText().toString().trim());
                        } catch (Throwable e) {
                            mins = 10;
                        }
                        mins = Math.max(0, Math.min(1440, mins));
                        saveCouponCooldown(mins > 0
                                && pref("couponCooldownEnabled", true), mins);
                        toast(mins > 0 && pref("couponCooldownEnabled", true)
                                ? t("Enfriamiento guardado: " + mins + " min",
                                        "Cooldown saved: " + mins + " min")
                                : t("Enfriamiento desactivado",
                                        "Cooldown turned off"), false);
                    }
                });
                layout.addView(saveCooldown);
            }

            TextView note = new TextView(a);
            note.setText(t("Los cambios se aplican al momento, sin reparchear.",
                    "Changes apply right away, no re-patching needed."));
            note.setPadding(0, pad, 0, 0);
            layout.addView(note);

            ScrollView scroll = new ScrollView(a);
            scroll.addView(layout);
            new AlertDialog.Builder(a)
                    .setTitle("Morphe SHEIN")
                    .setView(scroll)
                    .setPositiveButton(t("Cerrar", "Close"), null)
                    .show();
        } catch (Throwable t) {
            Log.w(TAG, "settings fail", t);
        }
    }

    // ---------- automatic coupons ----------

    // Amounts look like "$MXN126.28" / "$ MXN 1,234.56" / "$126.28".
    private static final String MONEY =
            "\\$\\s?(?:mxn\\s?)?([0-9]{1,3}(?:,[0-9]{3})*(?:\\.[0-9]{1,2})?|[0-9]+(?:\\.[0-9]{1,2})?)";

    static double moneyAfter(String text, String... keys) {
        double best = 0;
        for (String k : keys) {
            Matcher m = Pattern.compile(k + "[^$]{0,30}" + MONEY).matcher(text);
            while (m.find()) {
                try {
                    double v = Double.parseDouble(m.group(1).replace(",", ""));
                    if (v > best) best = v;
                } catch (Throwable ignored) {
                }
            }
        }
        return best;
    }

    static double savingAmount(String text) {
        return moneyAfter(text, "ahorraste", "guardar", "ahorra", "ahorro");
    }

    static EditText findCouponField(View root, String text) {
        List<View> all = new ArrayList<>();
        collectViews(root, all, 0);
        EditText anyVisible = null;
        for (View x : all) {
            if (!(x instanceof EditText) || x.getVisibility() != View.VISIBLE) continue;
            EditText e = (EditText) x;
            if (anyVisible == null) anyVisible = e;
            String hint = norm(String.valueOf(e.getHint()));
            if (hint.contains("cupon") || hint.contains("coupon") || hint.contains("codigo")) return e;
        }
        if (anyVisible != null && (text.contains("mis cupones")
                || text.contains("recomendado para ti") || text.contains("cupon de producto"))) {
            return anyVisible;
        }
        return null;
    }

    static View findApplyButton(View root) {
        List<View> all = new ArrayList<>();
        collectViews(root, all, 0);
        View fallback = null;
        for (View x : all) {
            if (x.getVisibility() != View.VISIBLE) continue;
            String t = "";
            if (x instanceof TextView) t = norm(String.valueOf(((TextView) x).getText()));
            if (t.isEmpty()) t = norm(String.valueOf(x.getContentDescription()));
            if (t.equals("aplicar") || t.equals("apply")) {
                if (x.isClickable()) return x;
                if (fallback == null) fallback = x;
            }
        }
        if (fallback != null) {
            View cur = fallback;
            for (int i = 0; i < 5 && cur != null; i++) {
                if (cur.isClickable()) return cur;
                cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            }
            return fallback;
        }
        return null;
    }

    static boolean isCouponSheet(View root, String text) {
        if (findCouponField(root, text) == null || findApplyButton(root) == null) return false;
        return text.contains("mis cupones") || text.contains("aplicar cupon")
                || text.contains("recomendado para ti") || text.contains("cupon de producto")
                || text.contains("otros cupones") || text.contains("my coupons")
                || text.contains("apply coupon");
    }

    private static void onCouponSheetFound(View root) {
        synchronized (handledSheets) {
            if (handledSheets.contains(root) || runningSheets.contains(root)) return;
            handledSheets.add(root);
        }
        toast(t("Hoja de cupones detectada", "Coupon sheet detected"), false, TOAST_COUPON_TRYING);
        startCouponTester(root);
    }

    static boolean sheetAlive(View root) {
        if (root == null || !root.isAttachedToWindow()) return false;
        String t = screenText();
        return t.contains("mis cupones") || t.contains("aplicar cupon")
                || t.contains("my coupons") || t.contains("apply coupon");
    }

    static boolean clickCardWithText(View v, String needle, int depth) {
        if (v == null || depth > 14) return false;
        if (v instanceof TextView && String.valueOf(((TextView) v).getText()).contains(needle)) {
            View cur = v;
            for (int i = 0; i < 6 && cur != null; i++) {
                if (cur.isClickable()) {
                    cur.performClick();
                    return true;
                }
                cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                if (clickCardWithText(g.getChildAt(i), needle, depth + 1)) return true;
            }
        }
        return false;
    }

    /** Fill the field and tap Apply on the main thread. */
    static boolean applyCode(final View root, final String code) {
        final boolean[] ok = {false};
        final CountDownLatch latch = new CountDownLatch(1);
        main.post(new Runnable() {
            public void run() {
                try {
                    // The sheet may live in its own window; re-find it there.
                    View sheet = root;
                    for (View r : allWindowRoots()) {
                        String text = viewText(r);
                        if (isCouponSheet(r, text)) {
                            sheet = r;
                            break;
                        }
                    }
                    String text = viewText(sheet);
                    EditText field = findCouponField(sheet, text);
                    View apply = findApplyButton(sheet);
                    if (field != null && apply != null) {
                        field.setText(code);
                        ok[0] = apply.performClick();
                        if (!ok[0]) {
                            long now = SystemClock.uptimeMillis();
                            apply.dispatchTouchEvent(MotionEvent.obtain(now, now,
                                    MotionEvent.ACTION_DOWN, 10, 10, 0));
                            apply.dispatchTouchEvent(MotionEvent.obtain(now, now,
                                    MotionEvent.ACTION_UP, 10, 10, 0));
                            ok[0] = true;
                        }
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "applyCode fail", t);
                }
                latch.countDown();
            }
        });
        try {
            latch.await(3, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
        }
        return ok[0];
    }

    // ---------- live coupon panel inside the coupon sheet ----------

    private static final int COUPON_PANEL_TAG = 7712403;
    private static volatile View couponPanel;
    private static int couponPanelMissingScans;
    private static volatile LinearLayout couponPanelRows;
    private static volatile TextView couponPanelTitle;
    private static final List<String> panelCodes = new ArrayList<>();
    private static final List<String> panelStatus = new ArrayList<>();
    private static final List<Integer> panelColors = new ArrayList<>();

    /**
     * Small card pinned to the bottom of the "Mis cupones" sheet showing
     * each code and its live state, so the user can see the testing happen
     * instead of staring at an empty sheet. It never covers the code field
     * or the Apply button, does not take touches, and disappears with the
     * sheet (the scan loop removes it once no coupon sheet is open).
     */
    private static void showCouponPanel(final View root, final String title) {
        main.post(new Runnable() {
            public void run() {
                try {
                    View sheet = root;
                    for (View r : allWindowRoots()) {
                        if (isCouponSheet(r, viewText(r))) {
                            sheet = r;
                            break;
                        }
                    }
                    if (!(sheet instanceof ViewGroup)) return;
                    ViewGroup parent = (ViewGroup) sheet;
                    View existing = parent.findViewWithTag(COUPON_PANEL_TAG);
                    if (existing != null) {
                        couponPanel = existing;
                        if (couponPanelTitle != null) couponPanelTitle.setText(title);
                        return;
                    }
                    removeCouponPanel();
                    float density = parent.getResources().getDisplayMetrics().density;
                    LinearLayout panel = new LinearLayout(parent.getContext());
                    panel.setTag(COUPON_PANEL_TAG);
                    panel.setOrientation(LinearLayout.VERTICAL);
                    panel.setClickable(false);
                    panel.setFocusable(false);
                    int padH = (int) (14 * density);
                    int padV = (int) (10 * density);
                    panel.setPadding(padH, padV, padH, padV);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(Color.WHITE);
                    bg.setCornerRadius(16 * density);
                    bg.setStroke((int) Math.max(1, density), 0xFFF3C6D8);
                    panel.setBackground(bg);
                    panel.setElevation(6 * density);

                    TextView titleView = new TextView(parent.getContext());
                    titleView.setText(title);
                    titleView.setTextSize(14);
                    titleView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                    titleView.setTextColor(0xFF222222);
                    panel.addView(titleView);

                    LinearLayout rows = new LinearLayout(parent.getContext());
                    rows.setOrientation(LinearLayout.VERTICAL);
                    rows.setPadding(0, (int) (6 * density), 0, 0);
                    panel.addView(rows);

                    if (parent instanceof FrameLayout) {
                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                        lp.gravity = Gravity.BOTTOM;
                        int m = (int) (16 * density);
                        lp.setMargins(m, 0, m, (int) (28 * density));
                        panel.setLayoutParams(lp);
                    }
                    parent.addView(panel);
                    couponPanel = panel;
                    couponPanelRows = rows;
                    couponPanelTitle = titleView;
                    rebuildCouponPanelRows();
                } catch (Throwable t) {
                    Log.w(TAG, "coupon panel fail", t);
                }
            }
        });
    }

    private static void rebuildCouponPanelRows() {
        LinearLayout rows = couponPanelRows;
        if (rows == null) return;
        rows.removeAllViews();
        float density = rows.getResources().getDisplayMetrics().density;
        synchronized (panelCodes) {
            for (int i = 0; i < panelCodes.size(); i++) {
                LinearLayout row = new LinearLayout(rows.getContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(0, (int) (3 * density), 0, (int) (3 * density));
                TextView code = new TextView(rows.getContext());
                code.setText(panelCodes.get(i));
                code.setTextSize(13);
                code.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                code.setTextColor(0xFF222222);
                row.addView(code, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView status = new TextView(rows.getContext());
                status.setText(panelStatus.get(i));
                status.setTextSize(13);
                status.setTextColor(panelColors.get(i));
                status.setGravity(Gravity.END);
                row.addView(status);
                rows.addView(row);
            }
        }
    }

    private static void panelSetCodes(final List<String> codes) {
        synchronized (panelCodes) {
            panelCodes.clear();
            panelStatus.clear();
            panelColors.clear();
            for (String code : codes) {
                panelCodes.add(code);
                panelStatus.add(t("En espera", "Waiting"));
                panelColors.add(0xFF999999);
            }
        }
        main.post(new Runnable() {
            public void run() {
                rebuildCouponPanelRows();
            }
        });
    }

    private static void panelUpdate(final int index, final String status, final int color) {
        synchronized (panelCodes) {
            if (index < 0 || index >= panelCodes.size()) return;
            panelStatus.set(index, status);
            panelColors.set(index, color);
        }
        main.post(new Runnable() {
            public void run() {
                rebuildCouponPanelRows();
            }
        });
    }

    private static void panelTitle(final String title) {
        main.post(new Runnable() {
            public void run() {
                if (couponPanelTitle != null) couponPanelTitle.setText(title);
            }
        });
    }

    /** One explanatory line instead of the code list (searching, cooldown…). */
    private static void panelMessage(final String message) {
        synchronized (panelCodes) {
            panelCodes.clear();
            panelStatus.clear();
            panelColors.clear();
            panelCodes.add(message);
            panelStatus.add("");
            panelColors.add(0xFF888888);
        }
        main.post(new Runnable() {
            public void run() {
                rebuildCouponPanelRows();
            }
        });
    }

    private static void removeCouponPanel() {
        View panel = couponPanel;
        couponPanel = null;
        couponPanelRows = null;
        couponPanelTitle = null;
        if (panel != null && panel.getParent() instanceof ViewGroup) {
            ((ViewGroup) panel.getParent()).removeView(panel);
        }
    }

    private static void startCouponTester(final View root) {
        if (!runningSheets.add(root)) return;
        new Thread(new Runnable() {
            public void run() {
                try {
                    runCouponTester(root);
                } catch (Throwable t) {
                    Log.w(TAG, "coupon tester fail", t);
                } finally {
                    runningSheets.remove(root);
                }
            }
        }).start();
    }

    private static void runCouponTester(View root) throws Exception {
        SharedPreferences p = prefs;
        if (p == null) return;
        long now = System.currentTimeMillis();
        showCouponPanel(root, t("Cupones automáticos", "Automatic coupons"));
        panelMessage(t("Preparando…", "Getting ready…"));
        long lastRun = p.getLong("lastCouponRun", 0);
        long cooldownMs = couponCooldownMinutes() * 60L * 1000L;
        if (cooldownMs > 0 && lastRun > 0 && now - lastRun < cooldownMs) {
            long mins = Math.max(1, (cooldownMs - (now - lastRun) + 59999) / 60000);
            panelMessage(t("En enfriamiento: faltan ~" + mins + " min para volver a probar",
                    "Cooling down: ~" + mins + " min before trying again"));
            toast(t("Cupones en enfriamiento: faltan ~" + mins + " min",
                    "Coupons cooling down: ~" + mins + " min left"), false, TOAST_COUPON_TRYING);
            return;
        }

        // Public sources only, refreshed at most every 6 hours.
        String extracted = p.getString("extractedCodes", "");
        long lastFetch = p.getLong("lastCouponFetch", 0);
        if (lastFetch == 0 || now - lastFetch > 6 * 60 * 60 * 1000) {
            panelMessage(t("Buscando cupones en fuentes públicas…",
                    "Looking for coupons on public pages…"));
            toast(t("Buscando cupones en fuentes públicas…",
                    "Looking for coupons on public pages…"), false, TOAST_COUPON_TRYING);
            try {
                CouponFetcher.Result r = CouponFetcher.fetchAll();
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, String> e : r.codes.entrySet()) {
                    sb.append(e.getKey()).append('|').append(e.getValue()).append('\n');
                }
                p.edit().putLong("lastCouponFetch", now)
                        .putString("extractedCodes", sb.toString()).apply();
                if (!r.codes.isEmpty()) extracted = sb.toString();
                toast(t("Cupones encontrados: " + r.codes.size(),
                        "Coupons found: " + r.codes.size()), false, TOAST_COUPON_TRYING);
            } catch (Throwable t) {
                Log.w(TAG, "coupon fetch fail", t);
            }
        }

        // Always test every code, even if rejected before (it depends on
        // each purchase); history only orders previously successful first.
        Set<String> succeeded = new HashSet<>();
        for (String line : p.getString("successCodes", "").split("\n")) {
            String code = line.split("\\|")[0].trim();
            if (!code.isEmpty()) succeeded.add(code);
        }
        List<String> extractedCodes = new ArrayList<>();
        for (String line : extracted.split("\n")) {
            String code = line.split("\\|")[0].trim();
            if (!code.isEmpty() && !extractedCodes.contains(code)) extractedCodes.add(code);
        }
        List<String> userCodes = new ArrayList<>();
        for (String u : p.getString("userCodes", "").split("[\\s,;]+")) {
            if (!u.trim().isEmpty() && !userCodes.contains(u.trim())) userCodes.add(u.trim());
        }
        List<String> bundledCodes = new ArrayList<>();
        for (String b : BUNDLED_CODES) if (!bundledCodes.contains(b)) bundledCodes.add(b);

        List<String> codes = new ArrayList<>();
        List<List<String>> tiers = new ArrayList<>();
        tiers.add(extractedCodes);
        tiers.add(userCodes);
        tiers.add(bundledCodes);
        for (List<String> tier : tiers) {
            for (String code : tier) if (succeeded.contains(code) && !codes.contains(code)) codes.add(code);
            for (String code : tier) if (!codes.contains(code)) codes.add(code);
        }
        if (codes.size() > 8) codes = new ArrayList<>(codes.subList(0, 8));
        if (codes.isEmpty()) {
            panelMessage(t("Sin códigos para probar", "No codes to try"));
            toast(t("Sin códigos para probar", "No codes to try"), false, TOAST_COUPON_TRYING);
            return;
        }

        panelSetCodes(codes);
        panelTitle(t("Probando cupones (0/" + codes.size() + ")",
                "Trying coupons (0/" + codes.size() + ")"));
        // Saving already in place before trying anything (the recommended
        // coupon). A code only counts as applied if it beats this; the
        // recommended saving must never be credited to a tried code.
        double baseline = savingAmount(screenText());
        for (int retry = 0; baseline <= 0 && retry < 3 && sheetAlive(root); retry++) {
            Thread.sleep(700);
            baseline = savingAmount(screenText());
        }
        boolean baselineKnown = baseline > 0;
        double prevAmt = baseline;
        String best = null;
        double bestAmt = baseline;
        String lastApplied = null;
        boolean started = false;
        Random rnd = new Random();
        for (int i = 0; i < codes.size(); i++) {
            if (!sheetAlive(root)) break;
            String code = codes.get(i);
            panelTitle(t("Probando cupones (" + (i + 1) + "/" + codes.size() + ")",
                    "Trying coupons (" + (i + 1) + "/" + codes.size() + ")"));
            panelUpdate(i, t("Probando…", "Trying…"), 0xFFE91E63);
            toast(t("Probando cupón " + code + " (" + (i + 1) + "/" + codes.size() + ")",
                    "Trying coupon " + code + " (" + (i + 1) + "/" + codes.size() + ")"), false, TOAST_COUPON_TRYING);
            // Saving in place right before this code: the code is only
            // credited with what it improves over this, not with a saving
            // that was already there from the recommended/previous coupon.
            double beforeAmt = prevAmt;
            double readBefore = savingAmount(screenText());
            if (readBefore > 0) beforeAmt = readBefore;
            if (!applyCode(root, code)) {
                panelUpdate(i, t("No se pudo aplicar", "Could not apply"), 0xFFD32F2F);
                panelTitle(t("Cupones automáticos: detenido",
                        "Automatic coupons: stopped"));
                toast(t("No pude pulsar APLICAR; revisa la hoja de cupones",
                        "Could not tap Apply; check the coupon sheet"), false, TOAST_COUPON_TRYING);
                handledSheets.remove(root);
                return;
            }
            if (!started) {
                started = true;
                p.edit().putLong("lastCouponRun", System.currentTimeMillis()).apply();
            }
            lastApplied = code;
            double amt = beforeAmt;
            long[] waits = {500, 1000, 1500};
            for (long w : waits) {
                Thread.sleep(w);
                double a = savingAmount(screenText());
                if (a > 0) amt = a;
            }
            Thread.sleep(rnd.nextInt(2000));
            String text = screenText();
            double fa = savingAmount(text);
            if (fa > 0) amt = fa;
            if (text.contains("captcha") || text.contains("verificacion de seguridad")
                    || text.contains("demasiados intentos") || text.contains("bloquead")) {
                panelUpdate(i, t("Detenido", "Stopped"), 0xFFD32F2F);
                panelTitle(t("Cupones automáticos: detenido",
                        "Automatic coupons: stopped"));
                toast(t("Cupones: detenido por señal antifraude",
                        "Coupons: stopped by an anti-fraud signal"), false, TOAST_COUPON_TRYING);
                return;
            }
            if (!sheetAlive(root)) break;
            if (!baselineKnown && amt > 0) {
                // The recommended saving only became readable after the
                // first try, so it cannot be credited to this code: it
                // becomes the bar the rest have to beat.
                baseline = amt;
                bestAmt = amt;
                baselineKnown = true;
                panelUpdate(i, t("Sin mejora", "No improvement"), 0xFF999999);
            } else if (amt > beforeAmt + 0.01 && amt > baseline + 0.01) {
                // Real improvement over what was already applied: only
                // then is it "applied", with its own extra saving.
                panelUpdate(i, t("Aplicado · ahorro extra $"
                                + String.format(Locale.US, "%.2f", amt - baseline),
                        "Applied · extra saving $"
                                + String.format(Locale.US, "%.2f", amt - baseline)),
                        0xFF2E7D32);
            } else if (amt < beforeAmt - 0.01) {
                panelUpdate(i, t("Rechazado", "Rejected"), 0xFF999999);
            } else {
                // Same saving as before trying it: the code did not add
                // anything, whatever saving was already on screen.
                panelUpdate(i, t("Sin mejora", "No improvement"), 0xFF999999);
            }
            if (amt > beforeAmt + 0.01 && amt > bestAmt + 0.01) {
                bestAmt = amt;
                best = code;
                if (!succeeded.contains(code)) {
                    succeeded.add(code);
                    StringBuilder sb = new StringBuilder();
                    for (String s : succeeded) sb.append(s).append('\n');
                    p.edit().putString("successCodes", sb.toString()).apply();
                }
            }
            prevAmt = amt;
        }

        if (best != null) {
            // best is only set on a real improvement over the recommended
            // saving, so the star and the extra amount are truly its own.
            double saving = bestAmt - baseline;
            panelUpdate(codes.indexOf(best),
                    t("★ Mejor aplicado · ahorro extra $"
                                    + String.format(Locale.US, "%.2f", saving),
                            "★ Best applied · extra saving $"
                                    + String.format(Locale.US, "%.2f", saving)),
                    0xFF2E7D32);
            panelTitle(t("Mejor cupón aplicado: " + best,
                    "Best coupon applied: " + best));
            if (!best.equals(lastApplied) && sheetAlive(root)) {
                applyCode(root, best);
                Thread.sleep(2500);
            }
            toast(t("Mejor cupón aplicado: " + best
                            + " (ahorro extra $" + String.format(Locale.US, "%.2f", saving) + ")",
                    "Best coupon applied: " + best
                            + " (extra saving $" + String.format(Locale.US, "%.2f", saving) + ")"), false, TOAST_COUPON_BEST);
        } else if (started) {
            if (sheetAlive(root) && baseline > 0 && savingAmount(screenText()) < baseline - 0.01) {
                final String amtStr = String.format(Locale.US, "%.2f", baseline);
                final View sheet = root;
                main.post(new Runnable() {
                    public void run() {
                        try {
                            clickCardWithText(sheet, amtStr, 0);
                        } catch (Throwable ignored) {
                        }
                    }
                });
                Thread.sleep(1500);
            }
            panelTitle(baseline > 0
                    ? t("Ningún cupón superó al recomendado",
                            "No coupon beat the recommended one")
                    : t("Ningún cupón funcionó esta vez",
                            "No coupon worked this time"));
            toast(baseline > 0
                    ? t("Ningún cupón superó al recomendado ($"
                            + String.format(Locale.US, "%.2f", baseline) + ")",
                            "No coupon beat the recommended one ($"
                                    + String.format(Locale.US, "%.2f", baseline) + ")")
                    : t("Ningún cupón funcionó en esta corrida",
                            "No coupon worked this time"), false, TOAST_COUPON_BEST);
        }
    }

    // ---------- daily rewards / check-in / games ----------
    // Only while a games screen the user opened is in the foreground.

    static boolean isGamesText(String t) {
        String[] k = {"juegos", "check-in", "check in", "registro diario", "ugrowth",
                "mis puntos", "puntos shein", "recompensas", "monedas", "girar",
                "ruleta de", "daily check", "points center", "centro de puntos"};
        for (String s : k) if (t.contains(s)) return true;
        return false;
    }

    static boolean gamesStopText(String t) {
        String[] k = {"captcha", "verificacion de seguridad", "demasiados intentos",
                "bloquead", "introduce tu tarjeta", "datos de pago", "confirmar pago"};
        for (String s : k) if (t.contains(s)) return true;
        return false;
    }

    static boolean denyLabel(String t) {
        String[] k = {"comprar", "pagar", "pay", "buy", "checkout", "finalizar compra",
                "continuar compra", "anadir al carrito", "agregar al carrito", "add to cart",
                "confirmar pedido", "realizar pedido", "agregar ahora"};
        for (String s : k) if (t.contains(s)) return true;
        return false;
    }

    static boolean isClaimLabel(String t) {
        if (t.isEmpty() || t.length() > 60 || denyLabel(t)) return false;
        String[] k = {"reclamar", "recoger", "check-in", "check in", "registro diario",
                "obtener puntos", "girar", "jugar", "claim", "collect", "canjear",
                "obtener recompensa", "recibir puntos", "reclamar ahora", "get points",
                "spin", "play now", "jugar ahora", "obtener monedas"};
        for (String s : k) if (t.contains(s)) return true;
        return t.equals("obtener") || t.equals("recibir") || t.equals("reclamar");
    }

    static View findGameButtonMain() {
        for (View r : allWindowRoots()) {
            List<View> all = new ArrayList<>();
            collectViews(r, all, 0);
            for (View x : all) {
                if (x.getVisibility() != View.VISIBLE || !x.isShown()) continue;
                String t = "";
                if (x instanceof TextView) t = norm(String.valueOf(((TextView) x).getText()));
                if (t.isEmpty()) t = norm(String.valueOf(x.getContentDescription()));
                if (!isClaimLabel(t)) continue;
                View cur = x;
                for (int i = 0; i < 5 && cur != null; i++) {
                    if (cur.isClickable() && cur.isEnabled()) {
                        cur.setTag(7712402, t);
                        return cur;
                    }
                    cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
                }
            }
        }
        return null;
    }

    static List<WebView> findWebViewsMain() {
        List<WebView> out = new ArrayList<>();
        for (View r : allWindowRoots()) {
            List<View> all = new ArrayList<>();
            collectViews(r, all, 0);
            for (View x : all) if (x instanceof WebView && x.isShown()) out.add((WebView) x);
        }
        return out;
    }

    static boolean webViewIsGames(WebView w) {
        try {
            String u = norm(String.valueOf(w.getUrl()));
            return u.contains("ugrowth") || u.contains("game") || u.contains("points")
                    || u.contains("checkin") || u.contains("check-in") || u.contains("reward");
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean gamesWebViewPresent() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            for (WebView w : findWebViewsMain()) if (webViewIsGames(w)) return true;
            return false;
        }
        final boolean[] g = {false};
        final CountDownLatch l = new CountDownLatch(1);
        main.post(new Runnable() {
            public void run() {
                try {
                    for (WebView w : findWebViewsMain()) if (webViewIsGames(w)) g[0] = true;
                } catch (Throwable ignored) {
                }
                l.countDown();
            }
        });
        try {
            l.await(2, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
        }
        return g[0];
    }

    /** Click one claim button inside an H5 game; returns its label or "". */
    static String clickWebGameButton() {
        final String[] result = {""};
        final CountDownLatch latch = new CountDownLatch(1);
        main.post(new Runnable() {
            public void run() {
                try {
                    List<WebView> wvs = findWebViewsMain();
                    if (wvs.isEmpty()) {
                        latch.countDown();
                        return;
                    }
                    WebView target = wvs.get(0);
                    for (WebView w : wvs) if (webViewIsGames(w)) {
                        target = w;
                        break;
                    }
                    String js = "(function(){try{"
                            + "var norm=function(s){return (s||'').toString().normalize('NFD').replace(/[\\u0300-\\u036f]/g,'').toLowerCase().trim();};"
                            + "var deny=['comprar','pagar','pay','buy','checkout','finalizar compra','continuar compra','anadir al carrito','agregar al carrito','add to cart','confirmar pedido','agregar ahora'];"
                            + "var keys=['reclamar','recoger','check-in','check in','registro diario','obtener puntos','girar','jugar','claim','collect','canjear','obtener recompensa','recibir puntos','get points','spin','play now','jugar ahora','obtener monedas'];"
                            + "var els=document.querySelectorAll('button,a,[role=button],div,span');"
                            + "for(var i=0;i<els.length;i++){var e=els[i];var t=norm(e.innerText||e.textContent);"
                            + "if(!t||t.length>60)continue;var bad=false;"
                            + "for(var d=0;d<deny.length;d++)if(t.indexOf(deny[d])>=0)bad=true;if(bad)continue;"
                            + "var hit=false;for(var k=0;k<keys.length;k++)if(t.indexOf(keys[k])>=0)hit=true;"
                            + "if(!hit)continue;var r=e.getBoundingClientRect();"
                            + "if(r.width<8||r.height<8)continue;"
                            + "var st=window.getComputedStyle(e);if(st.visibility==='hidden'||st.display==='none')continue;"
                            + "e.click();return t;}"
                            + "return '';}catch(err){return '';}})()";
                    target.evaluateJavascript(js, new android.webkit.ValueCallback<String>() {
                        public void onReceiveValue(String v) {
                            try {
                                result[0] = v == null ? "" : v.replaceAll("^\"|\"$", "").trim();
                            } catch (Throwable ignored) {
                            }
                            latch.countDown();
                        }
                    });
                    main.postDelayed(new Runnable() {
                        public void run() {
                            latch.countDown();
                        }
                    }, 2500);
                } catch (Throwable t) {
                    latch.countDown();
                }
            }
        });
        try {
            latch.await(4, TimeUnit.SECONDS);
        } catch (Throwable ignored) {
        }
        String r = result[0] == null ? "" : result[0];
        return ("null".equals(r) || r.isEmpty()) ? "" : r;
    }

    private static void maybeStartGames(final Activity a) {
        if (gamesRunning || a == null || a.isFinishing()) return;
        long now = System.currentTimeMillis();
        if (now - lastGamesStart < 8000) return;
        if (!isGamesText(screenText()) && !gamesWebViewPresent()) return;
        lastGamesStart = now;
        gamesRunning = true;
        new Thread(new Runnable() {
            public void run() {
                int taps = 0;
                Map<String, Integer> labelCounts = new HashMap<>();
                Set<Object> clickedViews =
                        Collections.newSetFromMap(new WeakHashMap<>());
                Random rnd = new Random();
                try {
                    if (!gamesToastShown) {
                        gamesToastShown = true;
                        toast(t("Juegos: buscando recompensas…",
                                "Games: looking for rewards…"), false, TOAST_GAMES_SEARCHING);
                    }
                    while (taps < 20) {
                        Activity cur = current.get();
                        if (cur == null || cur.isFinishing() || cur.isDestroyed()) break;
                        if (featureOn(FEATURE_REWARD_WIDGET_POPUPS, "rewardWidgetPopups")) {
                            scanWebPopups();
                        }
                        String text = screenText();
                        if (gamesStopText(text)) {
                            toast(t("Juegos: detenido por captcha/bloqueo/pago",
                                    "Games: stopped by captcha/block/payment"), false, TOAST_REWARD_CLAIMED);
                            break;
                        }
                        if (!isGamesText(text) && !gamesWebViewPresent()) break;

                        String label = "";
                        final View[] btn = {null};
                        final CountDownLatch l2 = new CountDownLatch(1);
                        main.post(new Runnable() {
                            public void run() {
                                try {
                                    btn[0] = findGameButtonMain();
                                } catch (Throwable ignored) {
                                }
                                l2.countDown();
                            }
                        });
                        l2.await(3, TimeUnit.SECONDS);
                        if (btn[0] != null && !clickedViews.contains(btn[0])) {
                            label = String.valueOf(btn[0].getTag(7712402));
                            Integer count = labelCounts.get(label);
                            if (count != null && count >= 3) break;
                            final View b = btn[0];
                            final boolean[] ok = {false};
                            final CountDownLatch l3 = new CountDownLatch(1);
                            main.post(new Runnable() {
                                public void run() {
                                    try {
                                        ok[0] = b.performClick();
                                    } catch (Throwable ignored) {
                                    }
                                    l3.countDown();
                                }
                            });
                            l3.await(3, TimeUnit.SECONDS);
                            if (!ok[0]) break;
                            clickedViews.add(b);
                        } else {
                            label = norm(clickWebGameButton());
                            if (label.isEmpty() || denyLabel(label)) break;
                            Integer count = labelCounts.get(label);
                            if (count != null && count >= 3) break;
                        }
                        taps++;
                        Integer prev = labelCounts.get(label);
                        labelCounts.put(label, prev == null ? 1 : prev + 1);
                        Thread.sleep(1500 + rnd.nextInt(2000));
                        toast(t("Reclamado: " + label, "Claimed: " + label), false, TOAST_REWARD_CLAIMED);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "games fail", t);
                } finally {
                    gamesRunning = false;
                    if (taps > 0) {
                        toast(t("Juegos: " + taps + " reclamo(s) en esta sesión",
                                "Games: " + taps + " claim(s) this session"), false, TOAST_REWARD_CLAIMED);
                    } else if (!gamesNoButtonsToastShown) {
                        gamesNoButtonsToastShown = true;
                        toast(t("Juegos: sin botones de reclamo visibles",
                                "Games: no claim buttons visible"), true, TOAST_REWARD_CLAIMED);
                    }
                }
            }
        }).start();
    }
}
