package app.pcx.rev;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewParent;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Entry points called from the patched PC Express code (no references to obfuscated app classes; everything is read by reflection
 * from the product-details object):
 *  onView    PcxProductDetailsViewController.onViewCreated: the page's root view
 *  onDetails PDP view model, when it builds the page items: starts the outside-rating lookup and the Zero/Diet check
 *  title     the same place: product title, with " · Zero Sugar" / " · Diet" appended when the page proves it and the title does not say it
 *  onSummary the product summary view holder (title + price card): adds the native-looking rating row under the title
 *  tileKey / tileRatings / tileTitle  ProductTileDetails constructor: outside stars for tiles PC shows none for, and the Zero/Diet suffix
 * Mod settings: "pcx_reviews" switches the whole outside-rating feature (lookups, row, tile stars, prefetch), "pcx_zero_tag" the title suffix.
 */
public final class PcxRev {
    private PcxRev() {}

    private static final String TAG = "PCXREV";

    /** Mod settings "Outside reviews" (default on). */
    static boolean on() {
        return app.pcx.ext.PcxPrefs.get(app.pcx.ext.PcxPrefs.REVIEWS);
    }

    /** Mod settings "Zero Sugar title tag" (default on). */
    static boolean zeroOn() {
        return app.pcx.ext.PcxPrefs.get(app.pcx.ext.PcxPrefs.ZERO_TAG);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "pcx-reviews");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY + 1);
            return t;
        }
    });
    private static volatile String curCode;
    private static volatile RevMatch.Prod curProd;
    /** The confident outside result for curCode, shown by the rating row (null: none). */
    private static volatile RevResult curResult;
    private static volatile WeakReference<View> curRoot;
    private static String shownCode;
    private static WeakReference<View> shownRoot;

    // ---- hooks ----

    public static void onView(View root) {
        try {
            RevStore.init(root.getContext());
            RevSheet.dismissNow();
            curRoot = new WeakReference<>(root);
            curCode = null;
            curResult = null;
            shownCode = null;
            MAIN.post(new Runnable() {
                @Override public void run() { RevRow.syncAll(); }
            });
        } catch (Throwable t) {
            Log.w(TAG, "onView", t);
        }
    }

    /** The summary view holder's constructor: title + price card of the product page. */
    public static void onSummary(View itemView) {
        try {
            RevRow.attach(itemView);
        } catch (Throwable t) {
            Log.w(TAG, "onSummary", t);
        }
    }

    /** The result the rating row of a page shows, or null when the row is not on the current page or there is none. */
    static RevResult rowResult(View row) {
        RevResult r = curResult;
        View root = curRoot == null ? null : curRoot.get();
        if (!on() || r == null || root == null || r.code == null || !r.code.equals(curCode)) return null;
        for (ViewParent v = row.getParent(); v != null; v = v.getParent()) if (v == root) return r;
        return null;
    }

    /** Average and count shown for a result: PC's own tile rating of the product (when seen this session) merged with the outside one, weighted by count. */
    static double[] combined(RevResult r) {
        double[] pc = RevTiles.PC.get(r.code);
        if (pc == null || pc[1] <= 0) return new double[] {r.avg, r.count};
        double n = pc[1] + r.count;
        return new double[] {(pc[0] * pc[1] + r.avg * r.count) / n, n};
    }

    /** The details object the current thread's page builder is working on (set by onDetails, read by title). */
    private static final ThreadLocal<Info> BUILDING = new ThreadLocal<>();

    public static void onDetails(Object details) {
        try {
            Info in = Info.of(details);
            BUILDING.set(in);
            if (in == null) return;
            RevStore.zeroPut(in.code, in.zero);
            if (!on()) {
                curResult = null;
                return;
            }
            final View root = curRoot == null ? null : curRoot.get();
            curCode = in.code;
            if (root == null) return;
            if (in.code.equals(shownCode) && shownRoot != null && shownRoot.get() == root) return;
            shownCode = in.code;
            shownRoot = new WeakReference<>(root);
            final RevMatch.Prod p = in.prod();
            final String code = in.code;
            // a cached answer is in place before the page binds, so the row shows with the first layout
            RevResult c = RevStore.get(code);
            final RevResult prev = c != null && RevLookup.refillable(c) ? c : null;
            double[] pcr = RevTiles.PC.get(code);
            Log.d(TAG, "pdp " + code + (c != null ? " cache=hit" + (c.none ? " none" : " rated " + c.avg + " (" + c.count + ")") + (c.miss.isEmpty() ? "" : " miss=" + c.miss) : " cache=miss")
                + (pcr != null ? " pc=" + pcr[0] + " (" + (int) pcr[1] + ")" : ""));
            RevIndex.ensure();
            RevPc.ensure();
            curProd = p;
            RevResult ov = RevLookup.withIndex(c, p);
            curResult = RevLookup.usable(ov) ? ov : null;
            MAIN.post(new Runnable() {
                @Override public void run() { RevRow.syncAll(); }
            });
            if (c == null || prev != null) WORKER.execute(new Runnable() {
                @Override public void run() { work(p, code, prev); }
            });
            else prefetchDetails(curResult);   // no lookup follows: the sheet's histogram and reviews are read now
        } catch (Throwable t) {
            Log.w(TAG, "onDetails", t);
        }
    }

    public static String title(String name) {
        try {
            if (name == null || !zeroOn()) return name;
            Info in = BUILDING.get();
            if (in == null || in.zero == RevMatch.REG || RevMatch.variantOf(name) != RevMatch.REG) return name;
            return name + " · " + label(in.zero);
        } catch (Throwable t) {
            return name;
        }
    }

    public static void tileKey(String productId, String offerId, String articleNumber, List<?> images, String brand, String title, String size) {
        RevTiles.key(productId, brand, title, size);
    }

    public static Object tileRatings(Object ratings) {
        return RevTiles.ratings(ratings);
    }

    public static String tileTitle(String title) {
        return RevTiles.title(title);
    }

    static String label(int kind) {
        return kind == RevMatch.DIET ? "Diet" : "Zero Sugar";
    }

    // ---- work ----

    private static void work(RevMatch.Prod p, String code, RevResult prev) {
        if (!code.equals(curCode)) return;
        long t0 = System.currentTimeMillis();
        RevResult r;
        try {
            RevNet.origin(RevNet.PAGE);
            r = RevLookup.run(p, prev);
            RevStore.put(r);
        } catch (Throwable t) {
            Log.w(TAG, "lookup failed for " + code + ": " + t);
            return;
        }
        Log.d(TAG, "result " + code + " none=" + r.none + (r.none ? "" : " " + r.avg + " (" + r.count + ") srcs=" + r.srcs.size()
            + (RevTiles.PC.get(code) != null ? " pc=" + RevTiles.PC.get(code)[0] + " (" + (int) RevTiles.PC.get(code)[1] + ")" : "")) + (r.miss.isEmpty() ? "" : " miss=" + r.miss) + " in " + (System.currentTimeMillis() - t0) + " ms");
        if (!code.equals(curCode)) return;
        RevResult ov = RevLookup.withIndex(r, p);
        curResult = RevLookup.usable(ov) ? ov : null;
        MAIN.post(new Runnable() {
            @Override public void run() { RevRow.syncAll(); }
        });
        prefetchDetails(curResult);
    }

    // ---- sheet details, read while the product page is open ----

    /** One detail fetch at a time (the page's prefetch and an open sheet share the same source objects). */
    private static final Object DETAIL_LOCK = new Object();
    private static final ExecutorService DETAIL = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "pcx-reviews-detail");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY + 1);
            return t;
        }
    });

    /** The page shows r in its rating row: its per-star counts and review texts are fetched in the background now, so the sheet opens filled. */
    static void prefetchDetails(final RevResult r) {
        if (r == null || !r.needsDetail()) return;
        DETAIL.execute(new Runnable() {
            @Override public void run() {
                if (r != curResult) return;   // the page changed before this ran
                long t0 = System.currentTimeMillis();
                if (details(r)) Log.d(TAG, "sheet prefetch " + r.code + " in " + (System.currentTimeMillis() - t0) + " ms");
                MAIN.post(new Runnable() {
                    @Override public void run() { RevRow.syncAll(); }
                });
            }
        });
    }

    /**
     * Fetches what r still needs for the sheet and saves it (off the main thread). Waits while another fetch runs; while it fetches r reports
     * needsDetail(), so an open sheet keeps its spinner until merge() is done. Returns true when it fetched.
     */
    static boolean details(RevResult r) {
        synchronized (DETAIL_LOCK) {
            if (!r.needsDetail()) return false;
            r.filling = true;
            try {
                RevLookup.fillDetails(r);
                RevStore.put(r);
            } finally {
                r.filling = false;
            }
            return true;
        }
    }

    /**
     * The open sheet reached the end of its list: every source that has more texts fetches its next page, then the list is merged and saved
     * (off the main thread, one fetch at a time like details). True when at least one page arrived.
     */
    static boolean morePages(RevResult r) {
        synchronized (DETAIL_LOCK) {
            boolean got = false;
            for (RevResult.Src s : r.srcs) {
                RevSource src = s.detail && s.more ? RevSource.byId(s.id) : null;
                if (src == null) continue;
                try {
                    int before = s.reviews.size();
                    if (src.page(s)) got = true;
                    Log.d(TAG, "sheet page " + s.id + " " + r.code + ": +" + (s.reviews.size() - before) + " = " + s.reviews.size() + (s.more ? ", more" : ", end"));
                } catch (Throwable t) {
                    Log.d(TAG, "sheet page " + s.id + " " + r.code + " failed: " + t.getMessage());
                }
            }
            if (got) {
                r.merge();
                RevStore.put(r);
            }
            return got;
        }
    }

    /** A star index has just been loaded (the pc index, or the ChickAdvisor one): the page that is open (its lookup began before) gets the numbers now. */
    static void indexReady() {
        try {
            RevTiles.forgetAll();   // tiles built before the index loaded resolve again now (exact-code first)
            RevMatch.Prod p = curProd;
            if (p == null || p.code == null || !p.code.equals(curCode) || !on()) return;
            RevResult ov = RevLookup.withIndex(RevStore.get(p.code), p);
            if (!RevLookup.usable(ov)) return;
            curResult = ov;
            MAIN.post(new Runnable() {
                @Override public void run() { RevRow.syncAll(); }
            });
            prefetchDetails(ov);
        } catch (Throwable t) {
            Log.w(TAG, "indexReady", t);
        }
    }

    // ---- product details, read by reflection ----

    /** What the page's details object tells us. */
    static final class Info {
        String code, brand, name, size;
        int zero = RevMatch.REG;

        private static Object lastObj;
        private static Info lastInfo;

        static synchronized Info of(Object d) {
            if (d == null) return null;
            if (d == lastObj) return lastInfo;
            Info in = read(d);
            lastObj = d;
            lastInfo = in;
            return in;
        }

        RevMatch.Prod prod() {
            RevMatch.Prod p = new RevMatch.Prod();
            p.code = code;
            p.brand = brand == null ? "" : brand;
            p.name = name == null ? "" : name;
            p.size = size == null ? "" : size;
            int v = RevMatch.variantOf(p.name);
            p.variant = v != RevMatch.REG ? v : zero;
            return p;
        }

        private static Info read(Object d) {
            try {
                Info in = new Info();
                in.code = str(d, "getCode");
                String number = str(d, "getNumber");
                if (in.code == null || in.code.isEmpty()) in.code = number;
                if (in.code == null || in.code.isEmpty()) return null;
                in.brand = str(d, "getBrand");
                in.name = str(d, "getName");
                in.size = str(d, "getProductTitleSizeDetail");
                String desc = str(d, "getDescription");
                Object nut = call(d, "getNutrition");
                String ing = text(call(d, "getIngredients"), "getValue");
                if (ing.isEmpty() && nut != null) ing = text(call(nut, "getIngredients"), "getValue");
                double sugar = Double.NaN;
                if (nut != null) sugar = sugarOf(call(nut, "getNutrientsPerServing"));
                if (Double.isNaN(sugar)) {
                    Object list = call(d, "getNutritionList");
                    if (list instanceof List && !((List<?>) list).isEmpty()) sugar = sugarOf(call(((List<?>) list).get(0), "getNutrientsPerServing"));
                }
                StringBuilder specs = new StringBuilder();
                Object sl = call(d, "getSpecifications");
                if (sl instanceof List) {
                    for (Object s : (List<?>) sl) {
                        String t = str(s, "getTitle"), v = str(s, "getValue");
                        specs.append(t).append(": ").append(v).append(". ");
                    }
                }
                in.zero = RevZero.verdict(in.name, desc, ing, specs.toString(), sugar);
                Log.d(TAG, "details code=" + in.code + " number=" + number + " brand=" + in.brand + " name=" + in.name + " size=" + in.size
                    + " sugar=" + sugar + " zero=" + in.zero + " specs=" + (specs.length() > 160 ? specs.substring(0, 160) : specs));
                return in;
            } catch (Throwable t) {
                Log.w(TAG, "read details", t);
                return null;
            }
        }

        private static double sugarOf(Object arr) {
            if (!(arr instanceof Object[])) return Double.NaN;
            for (Object n : (Object[]) arr) {
                String name = str(n, "getName");
                if (name != null && name.toLowerCase().contains("sugar") && !name.toLowerCase().contains("added")) {
                    double g = RevZero.grams(str(n, "getInGram"));
                    if (!Double.isNaN(g)) return g;
                }
                double sub = sugarOf(call(n, "getSubNutrients"));
                if (!Double.isNaN(sub)) return sub;
            }
            return Double.NaN;
        }

        private static String text(Object o, String m) {
            String s = o == null ? null : str(o, m);
            return s == null ? "" : s;
        }

        static Object call(Object o, String m) {
            if (o == null) return null;
            try {
                Method me = o.getClass().getMethod(m);
                return me.invoke(o);
            } catch (Throwable t) {
                return null;
            }
        }

        static String str(Object o, String m) {
            Object r = call(o, m);
            return r == null ? null : String.valueOf(r);
        }
    }
}
