package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * The trip progress bar while navigating: the route from the start to the destination, the part already driven grey, a
 * dot where the car is, and the rest in the colors of the route line ({@link RouteTraffic}): the slow stretches Google
 * sends with the route and the places where its times have the car waiting, orange for slower traffic, red for a jam,
 * blue elsewhere. The owner chooses its place ({@link TrafficDelay#barInCard}): a thin line in Maps' trip card ({@link
 * TripCardBar}, the default), or this view at the edge of Maps' screen. A card without room for the line for {@link
 * #NO_ROOM_MS} gets the bar at the edge until it has room or the bar hides. Without a card on the screen (the search
 * page, a menu) the line waits for it.
 * <p>
 * At the edge: on the side away from Maps' cards (the map buttons' side; DriverSide; the right before Maps chose a
 * side), the start at the bottom. Delayed stretches with short normal gaps between them are merged and labeled with
 * their summed extra time; the labels share out the nav box's +N exactly (every remaining stretch's extra time goes to
 * its nearest delayed stretch, whole minutes by largest remainder), and stretches with 0 minutes or overlapping labels
 * merge.
 * <p>
 * Data: the route's live remaining-time table (a point every few tens of meters, Google's live update) and its
 * normal table (a point per step), the same ones {@link TrafficDelay} uses, read again only when Maps replaces a
 * table. Fed from TrafficDelay.onGuidance at most every 2 s; at the edge drawn as a non-touchable view under Maps' cards
 * ({@link MapLayer}), so the search page and the cards cover it, or on top of the decor when Maps has no such layer;
 * Maps' own views and touches are not changed. Hidden as soon as Maps says guidance is over ({@link #guidance}), or when
 * no guidance update arrived for {@link #STALE_MS}.
 * <p>
 * A recalculated route (a detour) starts again at its own 0 m. The bar keeps the whole trip: when the position on
 * the route drops by more than {@link #REROUTE_DROP_M} while guidance goes on, the distance driven so far becomes
 * {@link #offset}, drawn grey before the new route. The offset ends with the guidance.
 */
final class TripProgressBar extends View {
    private static final String TAG = "MorpheTripBar";
    private static final long STALE_MS = 20_000, LOG_MS = 60_000;
    /** After the end of guidance, updates this long still belong to the ended trip and don't bring the bar back. */
    private static final long END_MS = 5_000;
    /**
     * The least normal time a row's extra time is measured over. Maps' live points are whole seconds and can be 2 s
     * apart, where rounding alone looks like a delay.
     */
    private static final double COMPARE_S = 20;
    static final int BLUE = 0xFF4285F4;
    private static final int GREY = 0xFF9AA0A6, ORANGE = TrafficDelay.ORANGE, RED = TrafficDelay.RED;
    /** How long the trip card must be without room before the bar shows at the edge: Maps builds the card in steps. */
    private static final long NO_ROOM_MS = 4_000;

    private static final Handler main = new Handler(Looper.getMainLooper());
    /** Weak: the bar holds its activity. */
    private static volatile WeakReference<TripProgressBar> view = new WeakReference<>(null);
    private static volatile Snapshot latest;
    private static volatile long latestAt, loggedAt;
    /** A drop in the route position larger than this, while guidance goes on, is a new route (Maps recalculated). */
    private static final double REROUTE_DROP_M = 200;
    /** Trip meters driven before the current route (detours); only touched in update and guidance. */
    private static double offset, lastMeters = -1;
    /** When the trip on the bar ended (elapsed realtime), 0 while guidance is on; only touched in update and guidance. */
    private static long endedAt;
    /** Maps said it guides. Its first true comes up to half a second after the bar's first update. */
    private static boolean guided;
    private static final Runnable hideIfStale = TripProgressBar::hideIfStale;
    /** The bar's side: left when Maps' cards are on the right. Set on the main thread when shown. */
    private static volatile boolean onLeft;
    /** Where the bar at the edge went last: "below_cards" or "on_top"; null before it was shown. */
    private static volatile String layer;
    /** What {@link TripCardBar#show} said last, null while the bar is set to the edge; and since when it had no room. */
    private static volatile String card;
    private static long noRoomSince;
    /** The card had no room: the bar is at the edge instead, also while the card is covered. */
    private static volatile boolean fellBack;
    private static volatile boolean drawFailedLogged;
    /** The last point arrays read and their points (update only): read again when Maps gives a table a new array. */
    private static Object liveArray, normalArray;
    private static List<double[]> livePoints, normalPoints;
    // Reflection on the tables' classes, resolved once per class (update and tablePoints).
    private static Class<?> tableType, pointType, durationType;
    private static List<Field> arrayFields = new ArrayList<>();
    private static Field metersField, timeField;
    private static Method secondsGetter;

    /** One route state: points (meters ascending) of remaining seconds, live and normal, and where the car is. */
    static final class Snapshot {
        int[] liveM, normalM;
        double[] liveS, normalS;
        double meters, total;
        /** Meters driven on earlier routes of this trip (before a recalculation); 0 without one. */
        double offset;
        /** The share of the normal time the (+N) counts from: 1, or the route's lowest / normal time. */
        double share;
        /** The slow stretches of {@link RouteTraffic#stretches}. */
        int[][] slow;

        /** The share of the whole trip already driven, 0 to 1. */
        double driven() {
            return Math.max(0, Math.min(1, (offset + meters) / (offset + total)));
        }

        /**
         * The colors of the whole trip (the meters driven on earlier routes, then the current route) in equal cells,
         * cell 0 at the destination; and, when [extra] is given, the seconds each cell ahead takes longer than what the
         * (+N) counts from.
         */
        void fill(int[] color, double[] extra) {
            int cells = color.length;
            double tripTotal = offset + total, tripMeters = offset + meters;
            for (int r = 0; r < cells; r++) {
                // Cell r covers trip meters [m0, m1].
                double m1 = tripTotal * (cells - r) / cells, m0 = tripTotal * (cells - r - 1) / cells;
                if (m1 <= tripMeters) {
                    color[r] = GREY;
                    continue;
                }
                // In the current route's meters from here on.
                m0 = Math.max(m0, tripMeters) - offset;
                m1 -= offset;
                int traffic = traffic(slow, m0, m1);
                color[r] = traffic == 2 ? RED : traffic == 1 ? ORANGE : BLUE;
                if (extra == null) continue;
                double dist = m1 - m0;
                double usual = at(normalM, normalS, m0) - at(normalM, normalS, m1);
                double ratio = 1;
                if (usual > 0) {
                    // The cell, widened to COMPARE_S of normal time within the rest of the route.
                    double wider = Math.max(0, dist * (COMPARE_S / usual - 1) / 2);
                    double from = Math.max(meters, m0 - wider), to = Math.min(total, m1 + wider);
                    double usualThere = at(normalM, normalS, from) - at(normalM, normalS, to);
                    if (usualThere > 0) ratio = (at(liveM, liveS, from) - at(liveM, liveS, to)) / usualThere;
                }
                extra[r] = Math.max(0, usual * (ratio - share));
            }
        }
    }

    /** The last update's route for {@link TripCardBar}, null before one. */
    static Snapshot latest() {
        return latest;
    }

    /** The traffic on [m0, m1] m of the route: 0 free, 1 slower somewhere in it, 2 a jam somewhere in it. */
    private static int traffic(int[][] slow, double m0, double m1) {
        int worst = 0;
        for (int[] s : slow) if (s[0] < m1 && s[1] > m0) worst = Math.max(worst, 1 + s[2]);
        return worst;
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float dp;

    private TripProgressBar(Context context) {
        super(context);
        dp = context.getResources().getDisplayMetrics().density;
        text.setTextSize(20 * dp);
        text.setFakeBoldText(true);
        text.setTextAlign(Paint.Align.RIGHT);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /**
     * From TrafficDelay.guidance: whether Maps guides now. Maps repeats false in free drive; only one after a true
     * counts. An update after {@link #END_MS} shows the bar again even without a true. Maps tells it while its speed
     * limit sign is on the screen; a trip that ends without it leaves the bar to {@link #STALE_MS}.
     */
    static synchronized void guidance(boolean on) {
        if (on) {
            guided = true;
            endedAt = 0;
            return;
        }
        if (!guided) return;
        guided = false;
        if (lastMeters < 0) return;
        endedAt = SystemClock.elapsedRealtime();
        lastMeters = -1;
        main.post(TripProgressBar::hideEnded);
    }

    /** From TrafficDelay.onGuidance (the thread that builds guidance states). */
    static synchronized void update(Object live0, Object normal0, int[][] slow, double meters, double share) {
        try {
            if (endedAt != 0) {
                if (SystemClock.elapsedRealtime() - endedAt < END_MS) return;
                endedAt = 0;
            }
            Snapshot s = new Snapshot();
            Object liveNow = pointArray(live0), normalNow = pointArray(normal0);
            if (liveNow != liveArray || livePoints == null || livePoints.size() < 2) {
                livePoints = points(liveNow);
                liveArray = liveNow;
            }
            if (normalNow != normalArray || normalPoints == null || normalPoints.size() < 2) {
                normalPoints = points(normalNow);
                normalArray = normalNow;
            }
            List<double[]> live = livePoints, normal = normalPoints;
            if (live.size() < 2 || normal.size() < 2) return;
            s.liveM = new int[live.size()];
            s.liveS = new double[live.size()];
            for (int i = 0; i < live.size(); i++) {
                s.liveM[i] = (int) live.get(i)[0];
                s.liveS[i] = live.get(i)[1];
            }
            s.normalM = new int[normal.size()];
            s.normalS = new double[normal.size()];
            for (int i = 0; i < normal.size(); i++) {
                s.normalM[i] = (int) normal.get(i)[0];
                s.normalS[i] = normal.get(i)[1];
            }
            s.meters = meters;
            s.share = share;
            s.total = Math.max(s.liveM[s.liveM.length - 1], s.normalM[s.normalM.length - 1]);
            long nowMs = SystemClock.elapsedRealtime();
            if (lastMeters < 0 || nowMs - latestAt >= STALE_MS) {
                if (offset > 0) ReportLog.i(TAG, "new trip: driven before " + Math.round(offset) + " m cleared");
                offset = 0;
            } else if (meters < lastMeters - REROUTE_DROP_M) {
                offset += lastMeters - meters;
                ReportLog.i(TAG, "route recalculated: at " + Math.round(meters) + " m of the new route (was " + Math.round(lastMeters)
                        + " m), driven before " + Math.round(offset) + " m kept grey");
            }
            lastMeters = meters;
            s.offset = offset;
            s.slow = slow;
            if (s.total <= 0) return;
            latest = s;
            latestAt = SystemClock.elapsedRealtime();
            main.post(TripProgressBar::show);
        } catch (Throwable t) {
            ReportLog.w(TAG, "update failed: " + t);
        }
    }

    /** A remaining-time table's points as {meters, remaining seconds}, meters ascending. */
    static synchronized List<double[]> tablePoints(Object table) throws Exception {
        return points(pointArray(table));
    }

    /** The table's array of points, null without one; the fields that can hold it are found once per class. */
    private static Object pointArray(Object table) throws Exception {
        if (table == null) return null;
        if (table.getClass() != tableType) {
            // The fields that can hold the points' array; the first holding one is read, in declared order.
            List<Field> fields = new ArrayList<>();
            for (Field f : table.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                if (f.getType() != Object.class && !(f.getType().isArray() && !f.getType().getComponentType().isPrimitive())) continue;
                f.setAccessible(true);
                fields.add(f);
            }
            arrayFields = fields;
            tableType = table.getClass();
        }
        for (Field f : arrayFields) {
            Object v = f.get(table);
            if (v instanceof Object[]) return v;
        }
        return null;
    }

    /** The points as {meters, remaining seconds}, meters ascending; the point fields are resolved once per class. */
    private static List<double[]> points(Object array) throws Exception {
        List<double[]> out = new ArrayList<>();
        if (!(array instanceof Object[])) return out;
        for (Object p : (Object[]) array) {
            if (p == null) continue;
            if (p.getClass() != pointType) {
                metersField = null;
                timeField = null;
                for (Field f : p.getClass().getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    if (f.getType() == int.class && metersField == null) metersField = f;
                    else if (f.getType().getName().endsWith(".time.Duration") && timeField == null) timeField = f;
                }
                if (metersField != null) metersField.setAccessible(true);
                if (timeField != null) timeField.setAccessible(true);
                pointType = p.getClass();
            }
            if (metersField == null || timeField == null) return out;
            Object d = timeField.get(p);
            if (d == null) continue;
            if (d.getClass() != durationType) {
                secondsGetter = d.getClass().getMethod("getSeconds");
                durationType = d.getClass();
            }
            out.add(new double[]{metersField.getInt(p), (Long) secondsGetter.invoke(d)});
        }
        out.sort((a, b) -> Double.compare(a[0], b[0]));
        return out;
    }

    private static void show() {
        try {
            // Switched off after the update that posted this.
            if (!TrafficDelay.enabled(TrafficDelay.BAR)) return;
            Activity activity = SendToCarPush.mapsActivity();
            if (activity == null || activity.isFinishing()) return;
            View decor = activity.getWindow().peekDecorView();
            if (!(decor instanceof ViewGroup)) return;
            main.removeCallbacks(hideIfStale);
            main.postDelayed(hideIfStale, STALE_MS);
            if (inCard(activity)) {
                hideEdge();
                return;
            }
            TripProgressBar v = view.get();
            boolean created = v == null || v.getContext() != activity;
            if (created) {
                if (v != null && v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
                v = new TripProgressBar(activity);
                view = new WeakReference<>(v);
            }
            // Away from Maps' cards: on the left when they are on the right (a right-hand-drive car).
            boolean left = DriverSide.RIGHT.equals(DriverSide.cardsSide());
            boolean moved = left != onLeft;
            if (moved && v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
            onLeft = left;
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams((int) (160 * v.dp),
                    ViewGroup.LayoutParams.MATCH_PARENT, left ? Gravity.LEFT : Gravity.RIGHT);
            String now = MapLayer.place(activity, v, (ViewGroup) decor, lp, 0);
            if (now == null) {
                // Maps is still building its views: hidden until the next update finds the layer.
                v.setVisibility(GONE);
                return;
            }
            if (created || moved || !now.equals(layer)) {
                layer = now;
                ReportLog.i(TAG, "shown on " + activity.getClass().getSimpleName() + ", " + (left ? "left" : "right") + " edge, "
                        + (now.equals("below_cards") ? "under Maps' cards" : "on top of the decor"));
            }
            v.setVisibility(VISIBLE);
            v.invalidate();
        } catch (Throwable t) {
            ReportLog.w(TAG, "show failed: " + t);
        }
    }

    /** Whether the bar belongs in the trip card now (there, or waiting for the card), rather than at the edge. */
    private static boolean inCard(Activity activity) {
        if (!TrafficDelay.barInCard()) {
            TripCardBar.remove();
            card = null;
            return false;
        }
        String now;
        try {
            now = TripCardBar.show(activity);
        } catch (Throwable t) {
            now = TripCardBar.NO_ROOM;
            ReportLog.w(TAG, "trip card failed: " + t);
        }
        if (!now.equals(card)) {
            card = now;
            ReportLog.i(TAG, "trip card: " + now + (TripCardBar.gapDp == TripCardBar.NO_GAP ? "" : ", gap " + TripCardBar.gapDp + " dp"));
        }
        if (now.equals(TripCardBar.SHOWN)) fellBack = false;
        else if (now.equals(TripCardBar.NO_ID)) fellBack = true;
        if (!now.equals(TripCardBar.NO_ROOM)) {
            noRoomSince = 0;
            return !fellBack;
        }
        long time = SystemClock.elapsedRealtime();
        if (noRoomSince == 0) noRoomSince = time;
        fellBack |= time - noRoomSince >= NO_ROOM_MS;
        return !fellBack;
    }

    /** From TrafficDelay's settings dialog, main thread: moves a bar that shows to the place chosen now. */
    static void placeChanged() {
        if (hide("place changed")) show();
    }

    /** From MapChip after the pill moved, main thread: draws the bar again so it keeps clear of the pill. */
    static void pillMoved() {
        TripProgressBar v = view.get();
        if (v != null && v.getVisibility() == VISIBLE) v.invalidate();
    }

    private static void hideEnded() {
        hide("guidance ended");
    }

    /** From TrafficDelay's settings dialog, main thread. Switched on again, the next guidance update shows the bar. */
    static void hideSwitchedOff() {
        hide("switched off");
    }

    /** Takes the bar off the card and the edge; whether it was on one of them. */
    private static boolean hide(String why) {
        main.removeCallbacks(hideIfStale);
        noRoomSince = 0;
        fellBack = false;
        boolean hidden = TripCardBar.remove() | hideEdge();
        if (hidden) ReportLog.i(TAG, "hidden (" + why + ")");
        return hidden;
    }

    private static boolean hideEdge() {
        if (!edgeShows()) return false;
        TripProgressBar v = view.get();
        if (v != null) v.setVisibility(GONE);
        return true;
    }

    /** Whether the bar shows at the edge, also under a page that covers it. */
    static boolean edgeShows() {
        TripProgressBar v = view.get();
        return v != null && v.getVisibility() == VISIBLE;
    }

    /** Whether the bar shows its minutes: at the edge, chosen or because the trip card has no room. */
    static boolean hasMinutes() {
        return fellBack || !TrafficDelay.barInCard();
    }

    private static void hideIfStale() {
        if (SystemClock.elapsedRealtime() - latestAt >= STALE_MS) hide("no navigation update");
        else main.postDelayed(hideIfStale, STALE_MS);
    }

    /** Remaining seconds at [m], linear between the points. */
    private static double at(int[] ms, double[] ss, double m) {
        if (m <= ms[0]) return ss[0];
        if (m >= ms[ms.length - 1]) return ss[ss.length - 1];
        int lo = 0, hi = ms.length - 1;
        while (hi - lo > 1) {
            int mid = (lo + hi) >>> 1;
            if (ms[mid] <= m) lo = mid;
            else hi = mid;
        }
        double span = ms[hi] - ms[lo];
        return span <= 0 ? ss[lo] : ss[lo] + (ss[hi] - ss[lo]) * (m - ms[lo]) / span;
    }

    /** Whole minutes per stretch, in proportion to its extra time, adding up to [target] (largest remainder). */
    private static long[] share(List<Run> runs, long target) {
        long[] out = new long[runs.size()];
        if (runs.isEmpty() || target <= 0) return out;
        double sum = 0;
        for (Run r : runs) sum += Math.max(0, r.extra);
        double[] rest = new double[runs.size()];
        long given = 0;
        for (int i = 0; i < runs.size(); i++) {
            double exact = sum > 0 ? target * Math.max(0, runs.get(i).extra) / sum : (double) target / runs.size();
            out[i] = (long) Math.floor(exact);
            rest[i] = exact - out[i];
            given += out[i];
        }
        while (given < target) {
            int best = 0;
            for (int i = 1; i < rest.length; i++) if (rest[i] > rest[best]) best = i;
            out[best]++;
            rest[best] = -1;
            given++;
        }
        return out;
    }

    /** A delayed stretch of rows [from, to] (row 0 = top = destination), its extra seconds and worst color. */
    private static final class Run {
        int from, to;
        double extra;
        boolean red;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            drawBar(canvas);
        } catch (Throwable t) {
            if (!drawFailedLogged) {
                drawFailedLogged = true;
                ReportLog.w(TAG, "draw failed: " + t);
            }
        }
    }

    private void drawBar(Canvas canvas) {
        Snapshot s = latest;
        if (s == null) return;
        int h = getHeight(), w = getWidth();
        boolean left = onLeft;
        // From 6 % to 88 % of the height: clear of Maps' logo at the bottom, and clear of the speed and battery pill
        // on the same side: the bar ends above it at the bottom corner, or starts below it at the top one.
        float top = h * 0.06f, bottom = h * 0.88f;
        int[] pill = MapChip.inWindow(this);
        if (pill != null) {
            int[] at = new int[2];
            getLocationInWindow(at);
            float pillTop = pill[0] - at[1], pillBottom = pill[1] - at[1];
            if (pillTop + pillBottom > h) bottom = Math.min(bottom, pillTop - 8 * dp);
            else top = Math.max(top, pillBottom + 8 * dp);
        }
        if (bottom - top < 40 * dp) return;
        int rows = Math.max(10, (int) (bottom - top));
        float barW = 12 * dp, barX = left ? 14 * dp : w - 14 * dp - barW;
        // Labels on the map's side of the bar.
        text.setTextAlign(left ? Paint.Align.LEFT : Paint.Align.RIGHT);

        // Backing for contrast on light and dark maps; bar and backing rounded at both ends.
        paint.setColor(0x99000000);
        rect.set(barX - 4 * dp, top - 4 * dp, barX + barW + 4 * dp, bottom + 4 * dp);
        canvas.drawRoundRect(rect, barW / 2 + 4 * dp, barW / 2 + 4 * dp, paint);

        int[] color = new int[rows];
        double[] extra = new double[rows];
        s.fill(color, extra);
        android.graphics.Path clip = new android.graphics.Path();
        rect.set(barX, top, barX + barW, top + rows);
        clip.addRoundRect(rect, barW / 2, barW / 2, android.graphics.Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        for (int r = 0; r < rows; r++) {
            paint.setColor(color[r]);
            float y = top + r;
            canvas.drawRect(barX, y, barX + barW, y + 1.5f, paint);
        }
        canvas.restore();

        // Labels: the nav box's +N shared out over the delayed stretches, so they add up to it.
        // 1. Delayed stretches (orange/red rows), merged across short normal gaps.
        int gap = Math.max((int) (6 * dp), rows / 50);
        List<Run> runs = new ArrayList<>();
        Run cur = null;
        int lastDelayed = -1000;
        for (int r = 0; r < rows; r++) {
            boolean delayed = color[r] == ORANGE || color[r] == RED;
            if (!delayed) continue;
            if (cur == null || r - lastDelayed > gap) {
                cur = new Run();
                cur.from = r;
                runs.add(cur);
            }
            cur.to = r;
            cur.red |= color[r] == RED;
            lastDelayed = r;
        }
        // 2. Every remaining row's extra time (blue rows too) goes to its nearest stretch.
        long target = TrafficDelay.shownMinutes;
        if (runs.isEmpty() && target > 0) {
            // No orange/red: one label where the extra time is largest.
            int best = -1;
            for (int r = 0; r < rows; r++) if (color[r] != GREY && (best < 0 || extra[r] > extra[best])) best = r;
            if (best >= 0) {
                Run only = new Run();
                only.from = only.to = best;
                runs.add(only);
            }
        }
        for (int r = 0; r < rows && !runs.isEmpty(); r++) {
            if (color[r] == GREY) continue;
            Run nearest = runs.get(0);
            int dist = Integer.MAX_VALUE;
            for (Run run : runs) {
                int d = r < run.from ? run.from - r : r > run.to ? r - run.to : 0;
                if (d < dist) {
                    dist = d;
                    nearest = run;
                }
            }
            nearest.extra += extra[r];
        }
        // 3. Whole minutes adding up to the box's N (largest remainder); a stretch with 0 minutes, or a label
        //    that would overlap the next, merges into its neighbor and the share is done again.
        float labelH = text.getTextSize() + 10 * dp;
        long[] minutes = new long[0];
        while (true) {
            minutes = share(runs, target);
            int merge = -1;
            for (int i = 0; i < runs.size() && merge < 0; i++) {
                if (minutes[i] == 0 && runs.size() > 1) merge = i;
            }
            for (int i = 0; i + 1 < runs.size() && merge < 0; i++) {
                float ya = (runs.get(i).from + runs.get(i).to) / 2f, yb = (runs.get(i + 1).from + runs.get(i + 1).to) / 2f;
                if (yb - ya < labelH) merge = i;
            }
            if (merge < 0) break;
            // Merge into the neighbor with less extra time, so the labels stay where the time is.
            int other = merge + 1 < runs.size() && (merge == 0 || runs.get(merge + 1).extra <= runs.get(merge - 1).extra)
                    ? merge + 1 : merge - 1;
            Run a = runs.get(Math.min(merge, other)), b = runs.get(Math.max(merge, other));
            if (minutes[merge] == 0) {
                // A stretch without a minute of its own gives its seconds away; the label stays at the other one.
                if (b.extra > a.extra) {
                    a.from = b.from;
                    a.to = b.to;
                }
            } else a.to = b.to;
            a.extra += b.extra;
            a.red |= b.red;
            runs.remove(b);
        }
        StringBuilder log = new StringBuilder();
        for (int i = 0; i < runs.size(); i++) {
            if (minutes[i] < 1) continue;
            Run run = runs.get(i);
            String label = TrafficDelay.label(minutes[i]);
            float y = top + (run.from + run.to) / 2f + text.getTextSize() / 3;
            float tw = text.measureText(label);
            paint.setColor(0xCC000000);
            float textX = left ? barX + barW + 12 * dp : barX - 12 * dp;
            if (left) rect.set(barX + barW + 6 * dp, y - text.getTextSize() - 2 * dp, textX + tw + 6 * dp, y + 6 * dp);
            else rect.set(textX - tw - 6 * dp, y - text.getTextSize() - 2 * dp, barX - 6 * dp, y + 6 * dp);
            canvas.drawRoundRect(rect, 6 * dp, 6 * dp, paint);
            // Label color by its own minutes, as the nav box: orange from +1, red from +10 (a short jam
            // stays orange).
            text.setColor(minutes[i] >= TrafficDelay.RED_FROM_MINUTES ? RED : ORANGE);
            canvas.drawText(label, textX, y, text);
            log.append(' ').append(label).append(" @").append(Math.round(100.0 * (rows - run.to) / rows)).append('%');
        }

        // The car.
        float carY = top + (float) (rows * (1 - s.driven()));
        paint.setColor(Color.WHITE);
        canvas.drawCircle(barX + barW / 2, carY, 10 * dp, paint);
        paint.setColor(BLUE);
        canvas.drawCircle(barX + barW / 2, carY, 7 * dp, paint);

        logRoute(s, color, "labels:" + (log.length() == 0 ? " none" : log));
    }

    /** The route as drawn, at most every {@link #LOG_MS}. */
    static void logRoute(Snapshot s, int[] color, String how) {
        long now = SystemClock.elapsedRealtime();
        if (now - loggedAt < LOG_MS) return;
        loggedAt = now;
        ReportLog.i(TAG, "route " + Math.round(s.total) + " m, at " + Math.round(s.meters) + " m, driven before "
                + Math.round(s.offset) + " m, live points "
                + s.liveM.length + ", normal points " + s.normalM.length + ", "
                + slowAhead(s) + ", slow " + Math.round(100.0 * slow(color) / color.length) + "% of the bar, " + how);
    }

    /** The slow stretches ahead for the log: how many, and where the first ones are, with the seconds lost in a wait. */
    private static String slowAhead(Snapshot s) {
        StringBuilder first = new StringBuilder();
        int n = 0;
        for (int[] stretch : s.slow) {
            if (stretch[1] <= s.meters) continue;
            if (n++ < 6) first.append(stretch[2] == 1 ? " jam " : " slower ").append(stretch[0]).append('-').append(stretch[1]).append(" m")
                    .append(stretch[3] > 0 ? " +" + stretch[3] + " s" : "");
        }
        return n + " slow stretches ahead" + (n > 0 ? " (" + first.substring(1) + (n > 6 ? " ..." : "") + ")" : "");
    }

    /** The orange and red rows. */
    private static int slow(int[] color) {
        int n = 0;
        for (int c : color) if (c == ORANGE || c == RED) n++;
        return n;
    }

    /** For the problem report: whether and where the bar shows, the last route's sizes. No position. */
    static JSONObject report() throws JSONException {
        Snapshot s = latest;
        TripProgressBar v = view.get();
        long at = latestAt;
        boolean edge = edgeShows(), inCard = !edge && TripCardBar.placed();
        return new JSONObject()
                .put("shown", edge || inCard)
                .put("place", TrafficDelay.barInCard() ? "card" : "edge")
                .put("shown_at", inCard ? "card" : edge ? "edge" : JSONObject.NULL)
                .put("card", card != null ? card : JSONObject.NULL)
                .put("card_gap_dp", TripCardBar.gapDp != TripCardBar.NO_GAP ? TripCardBar.gapDp : JSONObject.NULL)
                .put("side", v == null ? JSONObject.NULL : onLeft ? "left" : "right")
                .put("layer", layer != null ? layer : JSONObject.NULL)
                .put("update_age_s", at > 0 ? (SystemClock.elapsedRealtime() - at) / 1000 : JSONObject.NULL)
                .put("live_points", s == null ? JSONObject.NULL : s.liveM.length)
                .put("normal_points", s == null ? JSONObject.NULL : s.normalM.length)
                .put("slow_stretches", s == null ? JSONObject.NULL : s.slow.length)
                .put("draw_failed", drawFailedLogged || TripCardBar.drawFailed());
    }
}
