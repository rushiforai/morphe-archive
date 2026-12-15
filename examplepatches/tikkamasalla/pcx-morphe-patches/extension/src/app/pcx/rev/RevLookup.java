package app.pcx.rev;

import android.util.Log;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * The lookup for one PC product: every eligible outside source is asked in parallel (each its own thread, each through its own gate), the
 * answers are merged into one RevResult. A source that cannot answer now (paused after a wall, timeout) is
 * remembered in miss and asked again by refill() once it can; a source that answered "no match" is not asked again for 14 days. The result is
 * only SHOWN when the merged count of outside reviews reaches MIN_REVIEWS (1; PC's own rating joins the average, see PcxRev.combined).
 */
final class RevLookup {
    private RevLookup() {}

    private static final String TAG = "PCXREV";
    static final int MIN_REVIEWS = 1;
    /** A source that was missing is not asked again before this much time has passed since the last try. */
    static final long RETRY_MS = 10L * 60 * 1000;
    private static final long DEADLINE_MS = 45000;
    private static final ExecutorService POOL = Executors.newCachedThreadPool(new ThreadFactory() {
        @Override public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "pcx-reviews-src");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY + 1);
            return t;
        }
    });

    static boolean usable(RevResult r) {
        return r != null && !r.none && r.count >= MIN_REVIEWS;
    }

    /** True when some missing source of a cached result can answer now and the last try is old enough. */
    static boolean refillable(RevResult r) {
        if (r == null || r.miss.isEmpty()) return false;
        boolean page = RevNet.origin() == RevNet.PAGE, old = System.currentTimeMillis() - r.tried >= RETRY_MS;
        for (int i = 0; i < r.miss.length(); i++) {
            RevSource s = RevSource.byId(r.miss.charAt(i));
            if (s == null || !s.ready()) continue;
            // a page-only source (never asked by the prefetch) is asked the first time the product page opens, without the retry wait
            if (s.instant() || (s.pageOnly() ? page : old)) return true;
        }
        return false;
    }

    /**
     * The cached result with the exact-code mirror's answer added when the pc index lists the product (no request, no save): the index answers at
     * once, so tile stars and the product-page row show it without the lookup of the slower sources. c may be null (nothing cached). Returns c
     * itself when the index is not loaded or lists no file for the code. A result that already holds the pc answer is returned as is.
     */
    static RevResult withPc(RevResult c, RevMatch.Prod p) {
        if (p == null || p.code == null) return c;
        if (c != null && c.src('p') != null) return c;
        double[] pc = RevPc.stars(p.code);
        if (pc == null || pc[1] < 1) return c;
        RevResult r = new RevResult();
        r.code = p.code;
        r.ts = c != null ? c.ts : System.currentTimeMillis();
        r.tried = c != null ? c.tried : 0;
        r.pv = p.variant;
        // the pc file already holds the Loblaw and ChickAdvisor reviews: the name-matched source is not asked for this product
        StringBuilder miss = new StringBuilder(c != null ? c.miss.replace("p", "").replace("a", "") : "");
        if (c == null) for (RevSource o : RevSource.ALL) if (o.id != 'p' && o.id != 'a' && o.eligible(p)) miss.append(o.id);
        r.miss = miss.toString();
        // the pc file already holds the ChickAdvisor reviews: a cached name-matched source would be counted twice
        if (c != null) for (RevResult.Src o : c.srcs) if (o.id != 'a') r.srcs.add(o);
        RevResult.Src s = new RevResult.Src();
        s.id = 'p';
        s.key = p.code;
        s.avg = pc[0];
        s.count = (int) pc[1];
        r.srcs.add(s);
        r.none = false;
        r.merge();
        return r;
    }

    /**
     * The cached result with the star index's answer added when the cache does not have one yet (not saved, no request): the index answers at once, so
     * tile stars and the product-page row do not wait for the lookup of the slower sources. c may be null (nothing cached): the other eligible
     * sources are then marked missing, so a later lookup still asks them. The exact-code mirror (withPc above) answers first; only when it has no
     * file for the product does the ChickAdvisor name match answer. Returns c itself when no index is loaded, already answered
     * or has no match.
     */
    static boolean needsIndex(RevResult c) {
        // a cached result already holds the index's answer (a match, or "asked, no match": 'a' is not among its missing sources)
        return !(c != null && (c.src('a') != null || c.miss.indexOf('a') < 0));
    }

    static RevResult withIndex(RevResult c, RevMatch.Prod p) {
        c = withPc(c, p);
        // the exact-code file already contains the Loblaw and ChickAdvisor reviews: no name-matched source is added for this product
        if (c != null && c.src('p') != null) return c;
        if (!needsIndex(c)) return c;
        RevSource a = RevSource.byId('a');
        if (a == null || !a.eligible(p) || !a.ready()) return c;
        RevIndex.Hit h = RevIndex.match(p);
        if (h == null) return c;
        RevResult.Src s = new RevResult.Src();
        s.id = 'a';
        s.key = RevIndex.keyOf(h);
        s.avg = h.avg;
        s.count = h.count;
        RevResult r = new RevResult();
        r.code = p.code;
        r.ts = c != null ? c.ts : System.currentTimeMillis();
        r.tried = c != null ? c.tried : 0;
        r.pv = p.variant;
        StringBuilder miss = new StringBuilder(c != null ? c.miss.replace("a", "") : "");
        if (c == null) for (RevSource o : RevSource.ALL) if (o.id != 'a' && o.eligible(p)) miss.append(o.id);
        r.miss = miss.toString();
        if (c != null) r.srcs.addAll(c.srcs);
        r.srcs.add(s);
        r.none = false;
        r.merge();
        return r;
    }

    /** All sources, or (prev given) only those prev could not answer; sources that answered before keep their answer. */
    static RevResult run(final RevMatch.Prod p, RevResult prev) {
        final int origin = RevNet.origin();
        final StringBuilder miss = new StringBuilder();
        final ArrayList<RevResult.Src> srcs = new ArrayList<>();
        final ArrayList<RevSource> asked = new ArrayList<>();
        final ArrayList<Future<RevResult.Src>> futures = new ArrayList<>();
        for (final RevSource s : RevSource.ALL) {
            if (!s.eligible(p)) continue;
            if (prev != null) {
                RevResult.Src old = prev.src(s.id);
                if (old != null) {
                    srcs.add(old);
                    continue;
                }
                if (prev.miss.indexOf(s.id) < 0) continue;
            }
            if (s.pageOnly() && origin != RevNet.PAGE) {
                miss.append(s.id);
                continue;
            }
            if (!s.ready()) {
                miss.append(s.id);
                continue;
            }
            asked.add(s);
            futures.add(POOL.submit(new Callable<RevResult.Src>() {
                @Override public RevResult.Src call() throws Exception {
                    RevNet.origin(origin);
                    return s.find(p);
                }
            }));
        }
        long end = System.currentTimeMillis() + DEADLINE_MS;
        for (int i = 0; i < futures.size(); i++) {
            RevSource s = asked.get(i);
            try {
                RevResult.Src got = futures.get(i).get(Math.max(1, end - System.currentTimeMillis()), TimeUnit.MILLISECONDS);
                if (got != null) {
                    got.id = s.id;
                    srcs.add(got);
                }
            } catch (TimeoutException e) {
                futures.get(i).cancel(true);
                miss.append(s.id);
            } catch (ExecutionException e) {
                miss.append(s.id);
                Throwable c = e.getCause();
                String m = c == null ? "" : String.valueOf(c.getMessage());
                if (!(c instanceof IOException) || !(m.equals("paused") || m.equals("budget") || m.equals("partial"))) Log.d(TAG, "source " + s.id + " failed for " + p.code + ": " + c);
            } catch (InterruptedException e) {
                miss.append(s.id);
            }
        }
        // the exact-code file already contains the Loblaw and ChickAdvisor reviews: the name-matched source is not kept for this product
        boolean pc = false;
        for (RevResult.Src s : srcs) if (s.id == 'p' && s.count > 0) pc = true;
        if (pc) {
            java.util.Iterator<RevResult.Src> it = srcs.iterator();
            while (it.hasNext()) if (it.next().id == 'a') it.remove();
            String m = miss.toString().replace("a", "");
            miss.setLength(0);
            miss.append(m);
        }
        RevResult r = new RevResult();
        r.code = p.code;
        r.ts = prev != null ? prev.ts : System.currentTimeMillis();
        r.tried = System.currentTimeMillis();
        r.pv = p.variant;
        r.miss = miss.toString();
        r.srcs.addAll(srcs);
        r.none = srcs.isEmpty();
        r.merge();
        return r;
    }

    static String best(List<RevMatch.Cand> rk) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(3, rk.size()); i++) {
            RevMatch.Cand c = rk.get(i);
            sb.append("{").append(c.name).append(" sc=").append(String.format("%.2f", c.score)).append(" rc=").append(String.format("%.2f", c.recall))
                .append(" n=").append(c.count).append(" v=").append(c.variant).append("}");
        }
        return sb.toString();
    }

    /** Fills the per-star counts and review texts of every source that has not got them yet (called off the main thread, when the sheet opens). */
    static void fillDetails(RevResult r) {
        final int origin = RevNet.PAGE;
        ArrayList<Future<?>> fs = new ArrayList<>();
        for (final RevResult.Src s : r.srcs) {
            if (s.detail && !s.stale()) continue;
            final RevSource src = RevSource.byId(s.id);
            if (src == null) continue;
            fs.add(POOL.submit(new Callable<Object>() {
                @Override public Object call() throws Exception {
                    RevNet.origin(origin);
                    src.detail(s);
                    return null;
                }
            }));
        }
        long end = System.currentTimeMillis() + 20000;
        for (Future<?> f : fs) {
            try {
                f.get(Math.max(1, end - System.currentTimeMillis()), TimeUnit.MILLISECONDS);
            } catch (Throwable t) {
                f.cancel(true);
            }
        }
        for (RevResult.Src s : r.srcs) if (!s.detail || s.stale()) s.failedAt = System.currentTimeMillis();
        r.merge();
    }
}
