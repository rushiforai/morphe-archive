package app.pcx.ext;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * The cart's "Allow substitutions for this order" switch for items added later. The server keeps a substitution choice per product and applies
 * it when that product is added again, so a product once allowed arrived allowed and turned the order switch back ON. The add request itself
 * cannot carry the choice (the server answers 404 ITEM_NOT_FOUND), so the add stays stock and, when the server's reply shows a NEW item with a
 * choice different from the last switch position, the app's own per-item update (CartEntrySubstitutionModification through
 * OnlineCartRepository.t) is sent once for that item. Items already in the cart are never touched. Nothing happens until the switch was used.
 * Watches cart traffic as the last application interceptor of every OkHttpClient (read only, the request and response pass unchanged).
 */
public final class PcxSubs implements Yu.B {
    private static final String TAG = "PCXSUBS";
    static final PcxSubs INSTANCE = new PcxSubs();
    static final String KEY = "pcx_subs_order";
    /** R8 names in 26.9.11 (580); the patch checks both by structure before it applies. */
    static final String MOD_CLASS = "com.loblaw.onlinecart.modifications.i";
    private static final String CART_PATH = "(?:/[^/?#]+)*/pcx-bff/api/v[0-9]/carts/[^/?#]+";
    /** -1 not read yet, 0 never set, 1 off, 2 on. */
    private static volatile int state = -1;
    private static volatile Object repo;
    /** Product codes in the cart after the last cart response; null until one was seen. */
    private static volatile Set<String> inCart;

    private PcxSubs() {}

    private static SharedPreferences prefs() {
        try {
            Object app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            return app instanceof Context ? ((Context) app).getSharedPreferences(PcxPrefs.FILE, Context.MODE_PRIVATE) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** CartViewModel$onAllowSubstitutionsToggled$1.create: the switch was set to [enabled]. */
    public static void remember(boolean enabled) {
        state = enabled ? 2 : 1;
        try {
            SharedPreferences p = prefs();
            if (p != null) p.edit().putBoolean(KEY, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    private static int state() {
        int s = state;
        if (s >= 0) return s;
        try {
            SharedPreferences p = prefs();
            s = p == null || !p.contains(KEY) ? 0 : (p.getBoolean(KEY, false) ? 2 : 1);
        } catch (Throwable t) {
            s = 0;
        }
        state = s;
        return s;
    }

    /** OnlineCartRepository constructor (end): the app's single cart repository. */
    public static void repo(Object r) { repo = r; }

    /** First instruction of OkHttpClient(Builder): append the watcher once per builder. */
    public static void attach(Object builder) {
        try {
            ArrayList list = ((Yu.G) builder).c;
            if (!list.contains(INSTANCE)) list.add(INSTANCE);
        } catch (Throwable ignored) {
        }
    }

    @Override public Yu.S intercept(Yu.A a) {
        dv.e chain = (dv.e) a;
        Yu.K req = chain.e;
        String body = null;
        try {
            String url = req.a.toString();
            int s = url.indexOf("://"), p = s < 0 ? -1 : url.indexOf('/', s + 3), q = url.indexOf('?');
            String path = p < 0 ? "" : url.substring(p, q > p ? q : url.length());
            if (!path.matches(CART_PATH)) return chain.b(req);
            if ("POST".equals(req.b) && req.d != null && !req.d.isOneShot()) {
                qv.k buf = newBuffer();
                req.d.writeTo(buf);
                body = new String(buf.i0(), "UTF-8");
            }
        } catch (Throwable t) {
            return chain.b(req);
        }
        Yu.S r = chain.b(req);
        try {
            seen(body, r);
        } catch (Throwable t) {
            Log.d(TAG, "watch failed " + t);
        }
        return r;
    }

    private static volatile Method emptyBody;

    /** A new empty okio Buffer, taken from an empty body of Yu.u.e("") as in PcxCache (R8 removed Buffer's constructor). */
    private static qv.k newBuffer() throws Exception {
        Method m = emptyBody;
        if (m == null) {
            m = Class.forName("Yu.u").getDeclaredMethod("e", String.class);
            m.setAccessible(true);
            emptyBody = m;
        }
        return (qv.k) ((Yu.U) m.invoke(null, "")).s();
    }

    private static void seen(String reqBody, Yu.S r) throws Exception {
        JSONObject cart = null;
        if (r != null && r.d == 200 && r.g != null) {
            String s = new String(r.u(4L << 20).a(), "UTF-8").trim();
            if (s.startsWith("{")) {
                JSONObject o = new JSONObject(s);
                cart = o.optJSONObject("cart") != null ? o.getJSONObject("cart") : o;
                if (!cart.has("orders")) cart = null;
            }
        }
        JSONObject sent = reqBody == null ? null : new JSONObject(reqBody).optJSONObject("entries");
        Set<String> before = inCart;
        if (cart != null) {
            HashSet<String> now = new HashSet<>();
            for (JSONObject e : entries(cart)) now.add(code(e));
            inCart = Collections.unmodifiableSet(now);
        } else if (sent != null && before != null && r != null && r.d == 200) {
            HashSet<String> now = new HashSet<>(before);
            for (Iterator<String> it = sent.keys(); it.hasNext(); ) {
                String c = it.next();
                if (sent.getJSONObject(c).optDouble("quantity", 1) <= 0) now.remove(c);
            }
            inCart = Collections.unmodifiableSet(now);
        }
        int st = state();
        if (sent == null || cart == null || before == null || st == 0) return;
        boolean want = st == 2;
        for (Iterator<String> it = sent.keys(); it.hasNext(); ) {
            String c = it.next();
            JSONObject in = sent.getJSONObject(c);
            if (in.has("substitutionAllowed") || in.optDouble("quantity", 0) <= 0 || before.contains(c)) continue;
            for (JSONObject e : entries(cart)) {
                JSONObject sp = e.optJSONObject("substitutionPreference");
                if (!c.equals(code(e)) || sp == null || !sp.has("substitutionAllowed")) continue;
                boolean got = sp.getBoolean("substitutionAllowed");
                Log.d(TAG, "new " + c + " arrived " + got + ", order switch " + want);
                if (got != want) {
                    String sel = e.isNull("selectedSubstitution") ? "" : e.optString("selectedSubstitution", "");
                    update(c, in.optString("fulfillmentMethod", "courier"), new BigDecimal(String.valueOf(e.optDouble("quantity", 1))), want,
                        sp.isNull("comment") ? "" : sp.optString("comment", ""), "Customer Substitute: " + (sel.isEmpty() ? "" : "ArticleID: " + sel),
                        in.optString("sellerId", null));
                }
            }
        }
    }

    private static ArrayList<JSONObject> entries(JSONObject cart) {
        ArrayList<JSONObject> out = new ArrayList<>();
        JSONArray orders = cart.optJSONArray("orders");
        for (int i = 0; orders != null && i < orders.length(); i++) {
            JSONObject od = orders.optJSONObject(i);
            JSONArray es = od == null ? null : od.optJSONArray("entries");
            for (int j = 0; es != null && j < es.length(); j++) out.add(es.optJSONObject(j));
        }
        return out;
    }

    private static String code(JSONObject e) {
        JSONObject offer = e == null ? null : e.optJSONObject("offer");
        return offer == null ? "" : offer.optString("id", "");
    }

    /** OnlineCartRepository.t(new CartEntrySubstitutionModification(...)).subscribe(ignore, log): the app's own per-item request + cart update. */
    private static void update(String code, String ff, BigDecimal qty, boolean allowed, String comment, String selected, String seller) {
        final Object r = repo;
        if (r == null) { Log.d(TAG, "no repository"); return; }
        try {
            Class<?> ft = Class.forName("com.loblaw.onlinecart.FulfillmentType");
            Constructor<?> k = Class.forName(MOD_CLASS).getConstructor(String.class, ft, BigDecimal.class, Boolean.class, String.class, String.class, String.class);
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object mod = k.newInstance(code, Enum.valueOf((Class) ft, ff), qty, Boolean.valueOf(allowed), comment, selected, seller);
            Method t = null;
            for (Method m : r.getClass().getMethods()) {
                if (m.getName().equals("t") && m.getParameterTypes().length == 1 && m.getParameterTypes()[0].isInstance(mod)
                    && m.getReturnType().getName().equals("io.reactivex.Observable")) t = m;
            }
            Object obs = t.invoke(r, mod);
            Method sub = null;
            for (Method m : obs.getClass().getMethods()) {
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 2 && p[0] == io.reactivex.functions.Consumer.class && p[1] == io.reactivex.functions.Consumer.class
                    && m.getReturnType().getName().equals("io.reactivex.disposables.Disposable")) sub = m;
            }
            sub.invoke(obs, new io.reactivex.functions.Consumer<Object>() {
                @Override public void accept(Object o) { Log.d(TAG, "updated"); }
            }, new io.reactivex.functions.Consumer<Object>() {
                @Override public void accept(Object e) { Log.d(TAG, "update failed " + e); }
            });
            Log.d(TAG, "update sent " + code + " -> " + allowed);
        } catch (Throwable e) {
            Log.d(TAG, "update not sent " + e);
        }
    }
}
