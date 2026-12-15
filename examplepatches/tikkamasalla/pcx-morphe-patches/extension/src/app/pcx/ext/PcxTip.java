package app.pcx.ext;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import io.reactivex.functions.Consumer;
import java.lang.reflect.Field;
import java.math.BigDecimal;

/**
 * Delivery tip helpers, called from patched smali (TipFragment / rapid.view.b tip combiner / dq.a save step).
 * Nothing here sends anything: it only reads the cart the app already has, remembers the last SAVED tip and shows a toast.
 */
public final class PcxTip {
    private static final String TAG = "PCXTIP";
    private static final String PREFS = "pcx_tip";
    private static volatile Context appContext;

    /** TipFragment.onViewCreated, first thing: keep the application context for prefs and the toast. */
    public static void begin(View view) {
        try {
            if (view != null) appContext = view.getContext().getApplicationContext();
        } catch (Throwable t) {
            Log.w(TAG, "begin", t);
        }
    }

    /**
     * Tip combiner, before it decides which chip is selected: if the cart has no tip yet, answer the tip this user saved last time for
     * this service type, else the cart's own value (null stays null, so the app's configured default applies). The combiner only selects
     * an option whose amount equals the result, otherwise it falls back to its default, so a remembered amount that is no longer offered
     * is ignored.
     */
    public static BigDecimal remember(BigDecimal cartTip, Object cart) {
        if (cartTip != null || !PcxPrefs.rememberTip()) return cartTip;
        try {
            Context c = appContext;
            if (c == null) return null;
            String s = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("tip_" + serviceKey(cart), null);
            return s == null ? null : new BigDecimal(s);
        } catch (Throwable t) {
            Log.w(TAG, "remember", t);
            return null;
        }
    }

    /** doOnNext on the save request's response (the updated cart): compare the tip the server now reports with the one the user chose. */
    public static final class Save implements Consumer<Object> {
        private final Object chosen; // cq.a: a = id, b = priceInDollars, d = priceInCents

        public Save(Object chosen) {
            this.chosen = chosen;
        }

        @Override public void accept(Object cart) {
            try {
                BigDecimal want = (BigDecimal) field(chosen, "b");
                BigDecimal got = serverTip(cart);
                Log.i(TAG, "saved: chose=" + want + " server=" + got);
                if (want == null) return;
                if (got == null) got = BigDecimal.ZERO;
                if (want.compareTo(got) == 0) {
                    Context c = appContext;
                    if (c != null && PcxPrefs.rememberTip()) c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                        .putString("tip_" + serviceKey(cart), want.toPlainString()).apply();
                } else {
                    toast("Tip saved as $" + money(got) + ", not $" + money(want) + ". Check before placing your order.");
                }
            } catch (Throwable t) {
                Log.w(TAG, "save check failed", t);
            }
        }
    }

    private static String money(BigDecimal b) {
        return b.stripTrailingZeros().scale() <= 0 ? b.setScale(0, java.math.RoundingMode.HALF_UP).toPlainString() : b.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    private static void toast(final String msg) {
        final Context c = appContext;
        if (c == null) return;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override public void run() {
                Toast.makeText(c, msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Cart.e() = Map<OrderState, W>; W.l = totalDeliveryTip (dollars). */
    private static BigDecimal serverTip(Object cart) throws Exception {
        java.util.Map<?, ?> m = (java.util.Map<?, ?>) cart.getClass().getMethod("e").invoke(cart);
        Class<?> os = Class.forName("com.loblaw.onlinecart.OrderState");
        Object w = m.get(Enum.valueOf((Class) os, "open"));
        return w == null ? null : (BigDecimal) field(w, "l");
    }

    /** onlinecart.y.u(cart) = the cart's FulfillmentType (pickup / courier / delivery). */
    private static String serviceKey(Object cart) {
        try {
            Object ft = Class.forName("com.loblaw.onlinecart.y").getMethod("u", Class.forName("com.loblaw.onlinecart.w")).invoke(null, cart);
            return ft == null ? "unknown" : ((Enum<?>) ft).name();
        } catch (Throwable t) {
            return "unknown";
        }
    }

    private static Object field(Object o, String name) throws Exception {
        Field f = o.getClass().getField(name);
        return f.get(o);
    }
}
