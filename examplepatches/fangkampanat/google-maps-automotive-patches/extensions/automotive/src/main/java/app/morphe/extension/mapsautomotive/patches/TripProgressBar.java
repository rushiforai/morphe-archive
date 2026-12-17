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
 * A trip progress bar at the edge of Maps' screen while navigating, on the side away from Maps' cards (the map
 * buttons' side; DriverSide; the right before Maps chose a side): the route from the start (bottom) to the
 * destination (top), the part already driven grey, a dot where the car is, and the rest colored by traffic: Google's
 * current speed against the speed limit (from the route steps' speed limit changes): blue from 60 % of the limit,
 * orange under 60 %, red under 35 %, blue where the limit is unknown. Without speed limits on the route (Thailand),
 * against Google's normal time: orange from 25 % slower, red from 100 %. Delayed stretches with short normal gaps
 * between them are merged and labeled with their summed extra time; the labels share out the nav box's +N exactly
 * (every remaining stretch's extra time goes to its nearest delayed stretch, whole minutes by largest remainder), and
 * stretches with 0 minutes or overlapping labels merge.
 * <p>
 * Data: the route's live remaining-time table (a point every few tens of meters, Google's live update) and its
 * normal table (a point per step), the same ones {@link TrafficDelay} uses, read again only when Maps replaces a
 * table. Fed from TrafficDelay.onGuidance at most every 2 s; drawn as a non-touchable view under Maps' cards
 * ({@link MapLayer}), so the search page and the cards cover it, or on top of the decor when Maps has no such layer;
 * Maps' own views and touches are not changed. Hidden when no guidance update arrived for {@link #STALE_MS}.
 * <p>
 * A recalculated route (a detour) starts again at its own 0 m. The bar keeps the whole trip: when the position on
 * the route drops by more than {@link #REROUTE_DROP_M} while guidance goes on, the distance driven so far becomes
 * {@link #offset}, drawn grey before the new route. The offset ends with the guidance (no update for STALE_MS).
 */
final class TripProgressBar extends View {
    private static final String TAG = "MorpheTripBar";
    private static final long STALE_MS = 20_000, LOG_MS = 60_000;
    private static final double ORANGE_FROM = 1.25, RED_FROM = 2.0;
    /** With speed limits: Google's current speed as a share of the limit; orange under 60 %, red under 35 %. */
    private static final double SPEED_ORANGE_UNDER = 0.60, SPEED_RED_UNDER = 0.35;
    private static final int BLUE = 0xFF4285F4, GREY = 0xFF9AA0A6, ORANGE = TrafficDelay.ORANGE, RED = TrafficDelay.RED;

    private static final Handler main = new Handler(Looper.getMainLooper());
    /** Weak: the bar holds its activity. */
    private static volatile WeakReference<TripProgressBar> view = new WeakReference<>(null);
    private static volatile Snapshot latest;
    private static volatile long latestAt, loggedAt;
    /** A drop in the route position larger than this, while guidance goes on, is a new route (Maps recalculated). */
    private static final double REROUTE_DROP_M = 200;
    /** Trip meters driven before the current route (detours); only touched in update. */
    private static double offset, lastMeters = -1;
    private static final Runnable hideIfStale = TripProgressBar::hideIfStale;
    /** The bar's side: left when Maps' cards are on the right. Set on the main thread when shown. */
    private static volatile boolean onLeft;
    /** Where the bar went last: "below_cards" or "on_top"; null before it was shown. */
    private static volatile String layer;
    private static volatile boolean drawFailedLogged;
    /** The last point arrays read and their points (update only): read again when Maps gives a table a new array. */
    private static Object liveArray, normalArray;
    private static List<double[]> livePoints, normalPoints;
    // Reflection on the tables' classes, resolved once per class (update only).
    private static Class<?> tableType, pointType, durationType;
    private static List<Field> arrayFields = new ArrayList<>();
    private static Field metersField, timeField;
    private static Method secondsGetter;

    /** One route state: points (meters ascending) of remaining seconds, live and normal, and where the car is. */
    private static final class Snapshot {
        int[] liveM, normalM;
        double[] liveS, normalS;
        double meters, total;
        /** Meters driven on earlier routes of this trip (before a recalculation); 0 without one. */
        double offset;
        /** Speed limit changes along the route: position (m) and limit (km/h, -1 unknown); null without. */
        int[] limitM, limitKmh;
    }

    private static final java.util.Map<Object, int[][]> limitsCache =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /** The route's speed limit changes {positions, km/h} from its steps, cached per step array; null without. */
    private static int[][] limits(Object steps) {
        if (!(steps instanceof Object[])) return null;
        int[][] cached = limitsCache.get(steps);
        if (cached != null) return cached.length == 0 ? null : cached;
        List<int[]> changes = new ArrayList<>();
        try {
            String distName = TrafficDelay.stepDistanceField(), listName = TrafficDelay.stepSpeedLimitsField();
            if (distName.isEmpty() || listName.isEmpty()) return null;
            long at = 0;
            for (Object step : (Object[]) steps) {
                if (step == null) continue;
                Field dist = step.getClass().getDeclaredField(distName);
                Field list = step.getClass().getDeclaredField(listName);
                dist.setAccessible(true);
                list.setAccessible(true);
                // A step's position is the sum of the distances so far, as in the normal table.
                at += dist.getInt(step);
                Object entries = list.get(step);
                if (!(entries instanceof List)) continue;
                for (Object entry : (List<?>) entries) {
                    // Speed limit change: number fields in declared order {presence, offset in step, km/h, unit}.
                    List<Integer> ints = new ArrayList<>();
                    for (Field f : entry.getClass().getDeclaredFields()) {
                        if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType() != int.class) continue;
                        f.setAccessible(true);
                        ints.add(f.getInt(entry));
                    }
                    if (ints.size() >= 3) changes.add(new int[]{(int) (at + ints.get(1)), ints.get(2)});
                }
            }
        } catch (Throwable t) {
            ReportLog.w(TAG, "speed limits not read: " + t);
        }
        changes.sort((a, b) -> Integer.compare(a[0], b[0]));
        int[][] out = new int[2][changes.size()];
        for (int i = 0; i < changes.size(); i++) {
            out[0][i] = changes.get(i)[0];
            out[1][i] = changes.get(i)[1];
        }
        limitsCache.put(steps, changes.isEmpty() ? new int[0][] : out);
        return changes.isEmpty() ? null : out;
    }

    /** The limit (km/h) at [m], -1 when unknown. */
    private static int limitAt(Snapshot s, double m) {
        if (s.limitM == null || s.limitM.length == 0 || m < s.limitM[0]) return -1;
        int lo = 0, hi = s.limitM.length - 1;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (s.limitM[mid] <= m) lo = mid;
            else hi = mid - 1;
        }
        return s.limitKmh[lo];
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

    /** From TrafficDelay.onGuidance (the thread that builds guidance states). */
    static synchronized void update(Object live0, Object normal0, Object steps, double meters) {
        try {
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
            int[][] lim = limits(steps);
            if (lim != null) {
                s.limitM = lim[0];
                s.limitKmh = lim[1];
            }
            if (s.total <= 0) return;
            latest = s;
            latestAt = SystemClock.elapsedRealtime();
            main.post(TripProgressBar::show);
        } catch (Throwable t) {
            ReportLog.w(TAG, "update failed: " + t);
        }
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
            Activity activity = SendToCarPush.mapsActivity();
            if (activity == null || activity.isFinishing()) return;
            View decor = activity.getWindow().peekDecorView();
            if (!(decor instanceof ViewGroup)) return;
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
            main.removeCallbacks(hideIfStale);
            main.postDelayed(hideIfStale, STALE_MS);
        } catch (Throwable t) {
            ReportLog.w(TAG, "show failed: " + t);
        }
    }

    /** From MapChip after the pill moved, main thread: draws the bar again so it keeps clear of the pill. */
    static void pillMoved() {
        TripProgressBar v = view.get();
        if (v != null && v.getVisibility() == VISIBLE) v.invalidate();
    }

    private static void hideIfStale() {
        TripProgressBar v = view.get();
        if (v == null) return;
        if (SystemClock.elapsedRealtime() - latestAt >= STALE_MS) {
            v.setVisibility(GONE);
            ReportLog.i(TAG, "hidden (no navigation update)");
        } else {
            main.postDelayed(hideIfStale, STALE_MS);
        }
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
        // The whole trip: the meters driven on earlier routes (offset), then the current route.
        double tripTotal = s.offset + s.total, tripMeters = s.offset + s.meters;
        for (int r = 0; r < rows; r++) {
            // Row r covers trip meters [m0, m1]; row 0 is the destination end.
            double m1 = tripTotal * (rows - r) / rows, m0 = tripTotal * (rows - r - 1) / rows;
            if (m1 <= tripMeters) {
                color[r] = GREY;
                continue;
            }
            // In the current route's meters from here on.
            m0 = Math.max(m0, tripMeters) - s.offset;
            m1 -= s.offset;
            double live = at(s.liveM, s.liveS, m0) - at(s.liveM, s.liveS, m1);
            if (s.limitM != null) {
                // Google's current speed here against the speed limit; the extra time is what driving at the
                // limit would save. Unknown limit: blue, no extra.
                int limit = limitAt(s, (m0 + m1) / 2);
                double dist = m1 - m0;
                if (limit > 0 && live > 0 && dist > 0) {
                    double atLimit = dist / (limit / 3.6);
                    double share = (dist / live) / (limit / 3.6);
                    extra[r] = Math.max(0, live - atLimit);
                    color[r] = share < SPEED_RED_UNDER ? RED : share < SPEED_ORANGE_UNDER ? ORANGE : BLUE;
                } else {
                    color[r] = BLUE;
                }
                continue;
            }
            // Without speed limits: against Google's normal time for the stretch.
            double usual = at(s.normalM, s.normalS, m0) - at(s.normalM, s.normalS, m1);
            double ratio = usual > 0 ? live / usual : 1;
            extra[r] = Math.max(0, live - usual);
            color[r] = ratio >= RED_FROM ? RED : ratio >= ORANGE_FROM ? ORANGE : BLUE;
        }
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
            a.to = b.to;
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
            // Label color by its own minutes, as the nav box: orange from +1, red from +10 (a stretch with one
            // red row, e.g. a junction twice as slow, stays orange).
            text.setColor(minutes[i] >= TrafficDelay.RED_FROM_MINUTES ? RED : ORANGE);
            canvas.drawText(label, textX, y, text);
            log.append(' ').append(label).append(" @").append(Math.round(100.0 * (rows - run.to) / rows)).append('%');
        }

        // The car.
        float carY = top + (float) (rows * (1 - tripMeters / tripTotal));
        paint.setColor(Color.WHITE);
        canvas.drawCircle(barX + barW / 2, carY, 10 * dp, paint);
        paint.setColor(BLUE);
        canvas.drawCircle(barX + barW / 2, carY, 7 * dp, paint);

        long now = SystemClock.elapsedRealtime();
        if (now - loggedAt >= LOG_MS) {
            loggedAt = now;
            ReportLog.i(TAG, "route " + Math.round(s.total) + " m, at " + Math.round(s.meters) + " m, driven before "
                    + Math.round(s.offset) + " m, live points "
                    + s.liveM.length + ", normal points " + s.normalM.length + ", speed limits "
                    + (s.limitM == null ? "none (colors against the normal time)" : s.limitM.length + " changes") + ", labels:" + (log.length() == 0 ? " none" : log));
        }
    }

    /** For the problem report: whether and where the bar shows, the last route's sizes. No position. */
    static JSONObject report() throws JSONException {
        Snapshot s = latest;
        TripProgressBar v = view.get();
        long at = latestAt;
        return new JSONObject()
                .put("shown", v != null && v.getVisibility() == VISIBLE)
                .put("side", v == null ? JSONObject.NULL : onLeft ? "left" : "right")
                .put("layer", layer != null ? layer : JSONObject.NULL)
                .put("update_age_s", at > 0 ? (SystemClock.elapsedRealtime() - at) / 1000 : JSONObject.NULL)
                .put("live_points", s == null ? JSONObject.NULL : s.liveM.length)
                .put("normal_points", s == null ? JSONObject.NULL : s.normalM.length)
                .put("speed_limit_changes", s == null || s.limitM == null ? 0 : s.limitM.length)
                .put("draw_failed", drawFailedLogged);
    }
}
