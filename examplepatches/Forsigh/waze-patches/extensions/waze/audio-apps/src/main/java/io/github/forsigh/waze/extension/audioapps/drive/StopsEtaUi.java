package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;
import io.github.forsigh.waze.extension.audioapps.settings.PipUi;

/**
 * Native-feel multi-stop & fuel-suggestion integration inside Waze 5.30's scrollable ETA drawer
 * ({@code com.waze.main_screen.bottom_bars.scrollable_eta.scrollable_widgets.o}).
 *
 * <p>Resolves Waze's live Day/Night/AMOLED color and dimension tokens dynamically so every card,
 * number badge, fuel suggestion banner, and quick-action footer matches stock Waze. All methods
 * invoked from injected smali are {@code public static} and hooked at method entry before {@code p0}
 * is overwritten. Zero lambdas/method references are used to avoid D8 synthetic classes.
 */
public final class StopsEtaUi {
    static final String TAG_CONTAINER = "forsigh_stops_eta";
    static final String TAG_STOP1_REMOVE = "forsigh_stop1_remove";
    static final String TAG_STOP1_META = "forsigh_stop1_meta";
    static final String TAG_FUEL_BANNER = "forsigh_fuel_banner";

    private static WeakReference<ViewGroup> hostRef;
    private static WeakReference<LinearLayout> addStopRef;
    private static WeakReference<TextView> addrRef;
    private static int origAddrPadEnd;
    private static boolean dirty;
    private static boolean preDrawAttached;
    private static int lastDestEtaSec;
    private static int lastWpEtaSec;
    private static String lastDestEtaText = "";
    private static String lastDestTitle = "";
    private static boolean lastIsWaypoint;
    private static boolean hiddenForReset;

    private static Field cjEtaDestField;
    private static Field cjEtaWpField;
    private static Field cjIsWpField;
    private static Field cjWpTitleField;
    private static Field cjDestTitleField;
    private static boolean cjFieldsLookedUp;

    private static Field drawerCallbackField;
    private static Method drawerCollapseMethod;
    private static boolean drawerRefLookedUp;

    static final class ThemeTokens {
        final int bgCard;
        final int bgSurface;
        final int textPrimary;
        final int textSecondary;
        final int accent;
        final int separator;
        final int danger;
        final int stroke;
        final boolean night;
        final int cornerPx;
        final int cardMarginPx;
        final int stopNumberMarginPx;

        ThemeTokens(int bgCard, int bgSurface, int textPrimary, int textSecondary,
                    int accent, int separator, int danger, int stroke, boolean night,
                    int cornerPx, int cardMarginPx, int stopNumberMarginPx) {
            this.bgCard = bgCard;
            this.bgSurface = bgSurface;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.accent = accent;
            this.separator = separator;
            this.danger = danger;
            this.stroke = stroke;
            this.night = night;
            this.cornerPx = cornerPx;
            this.cardMarginPx = cardMarginPx;
            this.stopNumberMarginPx = stopNumberMarginPx;
        }

        boolean needsBorder() {
            return bgCard == bgSurface || isVeryDark(bgCard);
        }

        private static boolean isVeryDark(int color) {
            return Color.red(color) < 12 && Color.green(color) < 12 && Color.blue(color) < 12;
        }
    }

    private StopsEtaUi() {
    }

    /** Resolves Waze's native Day/Night/AMOLED colors and ETA dimens, with safe fallbacks. */
    static ThemeTokens resolveTheme(Context c) {
        boolean night = DriveUi.isNight(c);
        int bgCard = colorRes(c, "background_default", night ? 0xFF202124 : Color.WHITE);
        int bgSurface = colorRes(c, "surface_default", night ? 0xFF303134 : 0xFFF2F4F7);
        int textPrimary = colorRes(c, "content_default", DriveUi.textPrimary(night));
        int textSecondary = colorRes(c, "content_p2", DriveUi.textMuted(night));
        int accent = colorRes(c, "primary_variant", DriveUi.accent(night));
        int separator = colorRes(c, "separator_default", night ? 0xFF3C4043 : 0xFFE0E0E0);
        int danger = colorRes(c, "alarming", night ? 0xFFF28B82 : 0xFFE53935);
        int stroke = separator;
        if (bgCard == bgSurface || (Color.red(bgCard) < 12 && Color.green(bgCard) < 12 && Color.blue(bgCard) < 12)) {
            stroke = night ? 0x2EFFFFFF : 0x1F000000;
        }
        int cornerPx = dimenRes(c, "scrollable_eta_card_corner_radius", DriveUi.dp(c, 10));
        int cardMarginPx = dimenRes(c, "scrollable_eta_card_margin", DriveUi.dp(c, 15));
        int stopNumberMarginPx = dimenRes(c, "scrollable_eta_with_stop_number_margin", DriveUi.dp(c, 45));
        return new ThemeTokens(bgCard, bgSurface, textPrimary, textSecondary, accent, separator,
                danger, stroke, night, cornerPx, cardMarginPx, stopNumberMarginPx);
    }

    private static int colorRes(Context c, String name, int fallback) {
        try {
            int id = c.getResources().getIdentifier(name, "color", c.getPackageName());
            if (id != 0) return c.getColor(id);
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static int dimenRes(Context c, String name, int fallback) {
        try {
            int id = c.getResources().getIdentifier(name, "dimen", c.getPackageName());
            if (id != 0) return c.getResources().getDimensionPixelOffset(id);
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static View findByName(View root, String idName) {
        if (root == null) return null;
        try {
            int id = root.getResources().getIdentifier(idName, "id", root.getContext().getPackageName());
            return id == 0 ? null : root.findViewById(id);
        } catch (Throwable t) {
            return null;
        }
    }

    // region smali hooks (MUST be public static)

    /** Hook: entry of {@code scrollable_widgets/o.f(cj)}. Never throws. */
    public static void onRouteDetailsBound(ViewGroup routeDetailsWidget, Object navResult) {
        try {
            if (routeDetailsWidget == null) return;
            hostRef = new WeakReference<>(routeDetailsWidget);
            hiddenForReset = false;
            if (navResult != null) readNavResult(navResult);
            dirty = true;
            schedulePreDraw(routeDetailsWidget);
        } catch (Throwable t) {
            Drive.log("stops ui: bind hook failed " + t);
        }
    }

    /** Hook: entry of {@code scrollable_widgets/o.k(o, cj, String)}. Never throws. */
    public static void onSecondStopBound(ViewGroup routeDetailsWidget, String formattedEta) {
        try {
            if (routeDetailsWidget == null) return;
            hostRef = new WeakReference<>(routeDetailsWidget);
            if (formattedEta != null) lastDestEtaText = formattedEta;
            dirty = true;
            schedulePreDraw(routeDetailsWidget);
        } catch (Throwable t) {
            Drive.log("stops ui: second stop hook failed " + t);
        }
    }

    /** Hook: entry of {@code scrollable_widgets/o.g()}. Never throws. */
    public static void onRouteDetailsReset(ViewGroup routeDetailsWidget) {
        try {
            if (routeDetailsWidget == null) return;
            hostRef = new WeakReference<>(routeDetailsWidget);
            hiddenForReset = true;
            View container = routeDetailsWidget.findViewWithTag(TAG_CONTAINER);
            if (container != null) container.setVisibility(View.GONE);
            View rm = routeDetailsWidget.findViewWithTag(TAG_STOP1_REMOVE);
            if (rm != null) rm.setVisibility(View.GONE);
            View meta = routeDetailsWidget.findViewWithTag(TAG_STOP1_META);
            if (meta != null) meta.setVisibility(View.GONE);
        } catch (Throwable t) {
            Drive.log("stops ui: reset hook failed " + t);
        }
    }

    /** Hook: entry of {@code AddAStopWidget.j()} (fires on init and theme switches). Never throws. */
    public static void onAddStopWidgetRefreshed(LinearLayout addStopWidget) {
        try {
            if (addStopWidget == null) return;
            addStopRef = new WeakReference<>(addStopWidget);
            ViewGroup host = findHostWidget(addStopWidget);
            if (host != null) {
                hostRef = new WeakReference<>(host);
                dirty = true;
                schedulePreDraw(host);
            } else {
                addStopWidget.post(new Runnable() {
                    @Override
                    public void run() {
                        LinearLayout w = addStopRef == null ? null : addStopRef.get();
                        if (w == null) return;
                        ViewGroup h = findHostWidget(w);
                        if (h != null) {
                            hostRef = new WeakReference<>(h);
                            dirty = true;
                            sync(h);
                        }
                    }
                });
            }
        } catch (Throwable t) {
            Drive.log("stops ui: add-stop hook failed " + t);
        }
    }

    /** Called by {@link PipUi} on PiP enter/exit. Never throws. */
    public static void setPip(final boolean entering) {
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                ViewGroup host = hostRef == null ? null : hostRef.get();
                if (host == null) return;
                if (entering) {
                    View c = host.findViewWithTag(TAG_CONTAINER);
                    if (c != null) c.setVisibility(View.GONE);
                    View rm = host.findViewWithTag(TAG_STOP1_REMOVE);
                    if (rm != null) rm.setVisibility(View.GONE);
                    View meta = host.findViewWithTag(TAG_STOP1_META);
                    if (meta != null) meta.setVisibility(View.GONE);
                } else {
                    dirty = true;
                    sync(host);
                }
            }
        });
    }

    /** Re-renders the ETA drawer stop cards and fuel banner immediately. */
    public static void refresh() {
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                ViewGroup host = hostRef == null ? null : hostRef.get();
                if (host == null) return;
                dirty = true;
                sync(host);
            }
        });
    }

    /** True when Waze's scrollable ETA drawer is expanded over the area where floating HUD pills sit. */
    public static boolean isDrawerExpanded() {
        try {
            ViewGroup host = hostRef == null ? null : hostRef.get();
            if (host == null || !host.isAttachedToWindow() || !host.isShown()) return false;
            View target = findByName(host, "contentContainer");
            if (target == null || !target.isShown()) target = host;
            android.graphics.Rect vis = new android.graphics.Rect();
            if (!target.getGlobalVisibleRect(vis) || vis.height() <= 0) return false;
            int screenH = host.getResources().getDisplayMetrics().heightPixels;
            return screenH > 0 && vis.top < (int) (screenH * 0.72f);
        } catch (Throwable ignored) {
            return false;
        }
    }

    // endregion

    private static ViewGroup findHostWidget(View v) {
        View cur = v;
        for (int i = 0; i < 8 && cur != null; i++) {
            Object parent = cur.getParent();
            if (!(parent instanceof ViewGroup)) return null;
            ViewGroup vg = (ViewGroup) parent;
            if (vg.getClass().getName().endsWith(".scrollable_widgets.o")) {
                return vg;
            }
            cur = vg;
        }
        return null;
    }

    private static void readNavResult(Object cj) {
        try {
            if (!cjFieldsLookedUp) {
                Class<?> cls = cj.getClass();
                cjEtaDestField = cls.getField("a");
                cjEtaWpField = cls.getField("b");
                cjIsWpField = cls.getField("f");
                cjWpTitleField = cls.getField("g");
                cjDestTitleField = cls.getField("h");
                cjFieldsLookedUp = true;
            }
            lastDestEtaSec = cjEtaDestField.getInt(cj);
            lastWpEtaSec = cjEtaWpField.getInt(cj);
            lastIsWaypoint = cjIsWpField.getBoolean(cj);
            Object destTitle = cjDestTitleField.get(cj);
            lastDestTitle = destTitle == null ? "" : String.valueOf(destTitle).trim();
        } catch (Throwable ignored) {
        }
    }

    static boolean shouldShowMultiStopUi(boolean guiding, boolean hasCurrent, boolean hasQueue) {
        return hasCurrent || (guiding && hasQueue);
    }

    private static void schedulePreDraw(final ViewGroup host) {
        final ViewTreeObserver vto = host.getViewTreeObserver();
        if (!preDrawAttached && vto != null && vto.isAlive()) {
            preDrawAttached = true;
            vto.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    preDrawAttached = false;
                    ViewTreeObserver observer = host.getViewTreeObserver();
                    if (observer != null && observer.isAlive()) {
                        observer.removeOnPreDrawListener(this);
                    }
                    if (dirty) sync(host);
                    return true;
                }
            });
        }
        host.post(new Runnable() {
            @Override
            public void run() {
                preDrawAttached = false;
                if (dirty) sync(host);
            }
        });
    }

    private static void sync(ViewGroup host) {
        dirty = false;
        try {
            if (host == null) return;
            if (PipUi.isInPip() || hiddenForReset) {
                hideAllInjected(host);
                return;
            }
            View contentCard = findByName(host, "contentContainer");
            View andThenCard = findByName(host, "andThenContainer");
            View nativeAddStop = findByName(host, "addAStopWidget");
            if (nativeAddStop instanceof LinearLayout) {
                addStopRef = new WeakReference<>((LinearLayout) nativeAddStop);
            }
            if (andThenCard == null || !(andThenCard.getParent() instanceof LinearLayout)) {
                return;
            }
            LinearLayout root = (LinearLayout) andThenCard.getParent();
            Context c = host.getContext();
            ThemeTokens theme = resolveTheme(c);

            LinearLayout container = ensureContainer(root, andThenCard, c);
            container.removeAllViews();

            Stops.Stop current = Stops.current();
            List<Stops.Stop> queue = Stops.queue();
            boolean hasStops = shouldShowMultiStopUi(Stops.guiding(), current != null, !queue.isEmpty());
            boolean showFuelBanner = FuelSearch.shouldShowBanner();

            if (!hasStops) {
                hideStop1Decorations(host);
                if (nativeAddStop != null) nativeAddStop.setVisibility(lastIsWaypoint ? View.GONE : View.VISIBLE);
                if (showFuelBanner) {
                    container.addView(buildFuelBanner(c, host, theme), cardLp(c, 5));
                    container.setVisibility(View.VISIBLE);
                } else {
                    container.setVisibility(View.GONE);
                }
                return;
            }

            // Multi-stop / active stop mode: replace Waze's single andThenContainer with our full chain.
            andThenCard.setVisibility(View.GONE);
            if (nativeAddStop != null) nativeAddStop.setVisibility(View.GONE);

            if (current != null && contentCard instanceof FrameLayout) {
                ensureStop1RemoveButton((FrameLayout) contentCard, theme);
                ensureStop1Meta(host, current, theme);
            } else {
                hideStop1Decorations(host);
            }

            List<Stops.Stop> allStops = new ArrayList<>();
            if (current != null) allStops.add(current);
            allStops.addAll(queue);

            double[] car = Stops.carPosition();
            double[] dest = Stops.destination();
            RouteTracker.Route r = Drive.route;
            double avgKmh = r != null ? Weather.averageKmh(r) : 90.0;
            double endLa = dest != null ? dest[0] : Double.NaN;
            double endLo = dest != null ? dest[1] : Double.NaN;
            double[] legSecs = Stops.legDurationsSec(allStops, car[0], car[1], endLa, endLo, avgKmh);

            long cumSec = 0;
            int offset = current != null ? 1 : 0;
            if (current != null) {
                cumSec = lastWpEtaSec > 0 ? lastWpEtaSec
                        : (legSecs.length > 0 && legSecs[0] > 0 ? Math.round(legSecs[0]) : 0);
                if (current.kind == Stops.KIND_FUEL) {
                    cumSec += Stops.DEFAULT_FUEL_STOP_MIN * 60L;
                }
            }
            boolean compact = !queue.isEmpty() && (current != null || queue.size() >= 2);
            int gapDp = compact ? 4 : 5;
            for (int i = 0; i < queue.size(); i++) {
                Stops.Stop s = queue.get(i);
                int legIdx = i + offset;
                double legSec = legIdx < legSecs.length ? legSecs[legIdx] : -1;
                if (legSec > 0) cumSec += Math.round(legSec);
                long pauseSec = s.kind == Stops.KIND_FUEL ? Stops.DEFAULT_FUEL_STOP_MIN * 60L : 0L;
                int displayNum = offset + i + 1;
                container.addView(
                        buildQueuedStopCard(c, host, theme, displayNum, i, queue.size(), current != null, s, legSec, cumSec, compact),
                        cardLp(c, gapDp));
                cumSec += pauseSec;
            }

            // Final destination card
            double lastLegSec = legSecs.length > 0 ? legSecs[legSecs.length - 1] : -1;
            if (lastLegSec > 0) cumSec += Math.round(lastLegSec);
            String destName = Stops.destinationName();
            // When stops are queued, Waze's current leg destination (cj.h) is the next stop, NOT the final destination.
            if (queue.isEmpty() && (destName.isEmpty() || destName.equals(T.t("Destination"))) && !lastDestTitle.isEmpty()) {
                destName = lastDestTitle;
            }
            long stop1FuelPause = current != null && current.kind == Stops.KIND_FUEL
                    ? Stops.DEFAULT_FUEL_STOP_MIN * 60L : 0L;
            long totalDisplaySec = (queue.isEmpty() && lastDestEtaSec > 0)
                    ? lastDestEtaSec + stop1FuelPause
                    : (cumSec > 0 ? cumSec : Math.max(0, lastDestEtaSec));
            int finalNum = allStops.size() + 1;
            container.addView(buildDestinationCard(c, theme, finalNum, destName, totalDisplaySec, compact), cardLp(c, gapDp));

            // Discreet fuel recommendation if trip still needs fuel and no fuel stop added yet
            if (showFuelBanner) {
                container.addView(buildFuelBanner(c, host, theme), cardLp(c, gapDp));
            }

            // Unified native-styled footer: "+ Add a stop" + Gas / Food / Parking + order/clear chips
            container.addView(buildActionFooter(c, host, theme, queue.size(), current != null, compact), cardLp(c, gapDp));
            container.setVisibility(View.VISIBLE);
        } catch (Throwable t) {
            Drive.log("stops ui: sync failed " + t);
        }
    }

    private static void hideAllInjected(ViewGroup host) {
        View c = host.findViewWithTag(TAG_CONTAINER);
        if (c != null) c.setVisibility(View.GONE);
        hideStop1Decorations(host);
    }

    private static void hideStop1Decorations(ViewGroup host) {
        View rm = host.findViewWithTag(TAG_STOP1_REMOVE);
        if (rm != null) rm.setVisibility(View.GONE);
        View meta = host.findViewWithTag(TAG_STOP1_META);
        if (meta != null) meta.setVisibility(View.GONE);
        TextView addr = addrRef == null ? null : addrRef.get();
        if (addr != null) {
            addr.setPaddingRelative(addr.getPaddingStart(), addr.getPaddingTop(),
                    origAddrPadEnd, addr.getPaddingBottom());
        }
    }

    private static LinearLayout ensureContainer(LinearLayout root, View andThenCard, Context c) {
        View existing = root.findViewWithTag(TAG_CONTAINER);
        if (existing instanceof LinearLayout) return (LinearLayout) existing;
        LinearLayout box = new LinearLayout(c);
        box.setTag(TAG_CONTAINER);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setClipChildren(false);
        box.setClipToPadding(false);
        int idx = root.indexOfChild(andThenCard);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        root.addView(box, idx >= 0 ? idx + 1 : root.getChildCount(), lp);
        return box;
    }

    private static void ensureStop1RemoveButton(FrameLayout contentCard, ThemeTokens theme) {
        View existing = contentCard.findViewWithTag(TAG_STOP1_REMOVE);
        TextView btn;
        if (existing instanceof TextView) {
            btn = (TextView) existing;
        } else {
            btn = new TextView(contentCard.getContext());
            btn.setTag(TAG_STOP1_REMOVE);
            btn.setText("✕");
            btn.setGravity(Gravity.CENTER);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            btn.setTypeface(Typeface.DEFAULT_BOLD);
            int size = DriveUi.dp(contentCard.getContext(), 32);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END);
            int m = DriveUi.dp(contentCard.getContext(), 10);
            lp.setMargins(0, m, m, 0);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Stops.removeCurrentStop();
                }
            });
            contentCard.addView(btn, lp);
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.bgSurface);
        if (theme.needsBorder()) bg.setStroke(DriveUi.dp(contentCard.getContext(), 1), theme.stroke);
        btn.setBackground(bg);
        btn.setTextColor(theme.textSecondary);
        btn.setVisibility(View.VISIBLE);
        View addrView = findByName(contentCard, "lblAddress");
        if (addrView instanceof TextView) {
            TextView addr = (TextView) addrView;
            TextView prev = addrRef == null ? null : addrRef.get();
            if (prev != addr) {
                addrRef = new WeakReference<>(addr);
                origAddrPadEnd = addr.getPaddingEnd();
            }
            int minPadEnd = Math.max(origAddrPadEnd, DriveUi.dp(contentCard.getContext(), 44));
            if (addr.getPaddingEnd() != minPadEnd) {
                addr.setPaddingRelative(addr.getPaddingStart(), addr.getPaddingTop(),
                        minPadEnd, addr.getPaddingBottom());
            }
        }
    }

    private static void ensureStop1Meta(ViewGroup host, Stops.Stop current, ThemeTokens theme) {
        View infoView = findByName(host, "infoContainer");
        if (!(infoView instanceof LinearLayout)) return;
        LinearLayout info = (LinearLayout) infoView;
        View existing = info.findViewWithTag(TAG_STOP1_META);
        if (current.kind != Stops.KIND_FUEL || current.meta.isEmpty()) {
            if (existing != null) existing.setVisibility(View.GONE);
            return;
        }
        TextView tv;
        if (existing instanceof TextView) {
            tv = (TextView) existing;
        } else {
            tv = new TextView(host.getContext());
            tv.setTag(TAG_STOP1_META);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setMaxLines(1);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.START;
            lp.bottomMargin = DriveUi.dp(host.getContext(), 4);
            tv.setGravity(Gravity.START);
            View via = findByName(host, "lblVia");
            int idx = via != null ? info.indexOfChild(via) : -1;
            info.addView(tv, idx >= 0 ? idx + 1 : 1, lp);
        }
        tv.setText("⛽ " + current.meta);
        tv.setTextColor(0xFF2E7D32);
        tv.setVisibility(View.VISIBLE);
    }

    private static LinearLayout.LayoutParams cardLp(Context c, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = DriveUi.dp(c, topDp);
        return lp;
    }

    private static GradientDrawable cardBg(Context c, ThemeTokens theme) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.cornerPx);
        bg.setColor(theme.bgCard);
        if (theme.needsBorder()) {
            bg.setStroke(DriveUi.dp(c, 1), theme.stroke);
        }
        return bg;
    }

    private static TextView numberBadge(Context c, String text, int strokeColor, int textColor, boolean filled) {
        TextView badge = new TextView(c);
        badge.setText(text);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setTextColor(filled ? Color.WHITE : textColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        if (filled) {
            bg.setColor(strokeColor);
        } else {
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(DriveUi.dp(c, 1.5f), strokeColor);
        }
        badge.setBackground(bg);
        int size = DriveUi.dp(c, 22);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.gravity = Gravity.TOP;
        lp.topMargin = DriveUi.dp(c, 2);
        badge.setLayoutParams(lp);
        return badge;
    }

    private static View buildQueuedStopCard(Context c, ViewGroup host, ThemeTokens theme,
                                            int displayNum, final int queueIndex, int queueSize,
                                            boolean hasCurrent, Stops.Stop s, double legSec, long cumSec,
                                            boolean compact) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(cardBg(c, theme));
        int pH = theme.cardMarginPx;
        int pV = DriveUi.dp(c, compact ? 8 : 12);
        card.setPadding(DriveUi.dp(c, 14), pV, DriveUi.dp(c, 10), pV);

        int badgeColor = s.kind == Stops.KIND_FUEL ? 0xFF2E7D32 : theme.textSecondary;
        card.addView(numberBadge(c, String.valueOf(displayNum), badgeColor, badgeColor, false));

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = Math.max(DriveUi.dp(c, 9), theme.stopNumberMarginPx - DriveUi.dp(c, 36));
        tlp.rightMargin = DriveUi.dp(c, 6);

        TextView title = new TextView(c);
        title.setText((s.kind == Stops.KIND_FUEL ? "⛽ " : "") + s.name);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(theme.textPrimary);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title);

        StringBuilder sub = new StringBuilder();
        if (s.meta != null && !s.meta.isEmpty()) sub.append(s.meta);
        if (legSec > 0) {
            if (sub.length() > 0) sub.append(" · ");
            sub.append("+").append(Routes.duration(Math.round(legSec)));
        }
        if (cumSec > 0) {
            if (sub.length() > 0) sub.append(" · ");
            sub.append(formatClock(c, cumSec));
        }
        if (sub.length() > 0) {
            TextView subTv = new TextView(c);
            subTv.setText(sub.toString());
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            subTv.setTextColor(s.kind == Stops.KIND_FUEL ? 0xFF2E7D32 : theme.textSecondary);
            subTv.setMaxLines(1);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            subTv.setPadding(0, DriveUi.dp(c, 2), 0, 0);
            texts.addView(subTv);
        }
        card.addView(texts, tlp);

        LinearLayout actions = new LinearLayout(c);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        if (queueIndex > 0 || hasCurrent) {
            actions.addView(roundActionBtn(c, theme, "↑", theme.textPrimary, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (queueIndex > 0) Stops.moveQueuedStop(queueIndex, queueIndex - 1);
                    else Stops.promoteQueuedToFirst(0);
                }
            }));
        }
        if (queueIndex < queueSize - 1) {
            actions.addView(roundActionBtn(c, theme, "↓", theme.textPrimary, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Stops.moveQueuedStop(queueIndex, queueIndex + 1);
                }
            }));
        }
        actions.addView(roundActionBtn(c, theme, "✕", theme.textSecondary, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Stops.removeQueuedStop(queueIndex);
            }
        }));
        card.addView(actions);
        return card;
    }

    private static View roundActionBtn(Context c, ThemeTokens theme, String label, int textColor,
                                       View.OnClickListener onClick) {
        TextView btn = new TextView(c);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.bgSurface);
        if (theme.needsBorder()) bg.setStroke(DriveUi.dp(c, 1), theme.stroke);
        btn.setBackground(bg);
        int size = DriveUi.dp(c, 32);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.leftMargin = DriveUi.dp(c, 4);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(onClick);
        return btn;
    }

    private static View buildDestinationCard(Context c, ThemeTokens theme, int displayNum,
                                             String destName, long totalSec, boolean compact) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(cardBg(c, theme));
        int pV = DriveUi.dp(c, compact ? 8 : 12);
        card.setPadding(DriveUi.dp(c, 14), pV, theme.cardMarginPx, pV);

        card.addView(numberBadge(c, String.valueOf(displayNum), theme.accent, theme.accent, true));

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = Math.max(DriveUi.dp(c, 9), theme.stopNumberMarginPx - DriveUi.dp(c, 36));

        TextView title = new TextView(c);
        title.setText(destName);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(theme.textPrimary);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title);

        if (totalSec > 0) {
            TextView eta = new TextView(c);
            eta.setText(formatClock(c, totalSec) + " · " + Routes.duration(totalSec));
            eta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            eta.setTypeface(Typeface.DEFAULT_BOLD);
            eta.setTextColor(theme.accent);
            eta.setPadding(0, DriveUi.dp(c, 2), 0, 0);
            texts.addView(eta);
        }
        card.addView(texts, tlp);
        return card;
    }

    private static View buildFuelBanner(Context c, final ViewGroup host, ThemeTokens theme) {
        LinearLayout card = new LinearLayout(c);
        card.setTag(TAG_FUEL_BANNER);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(cardBg(c, theme));
        int pV = DriveUi.dp(c, 11);
        card.setPadding(DriveUi.dp(c, 12), pV, DriveUi.dp(c, 10), pV);

        TextView icon = new TextView(c);
        icon.setText("⛽");
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        icon.setGravity(Gravity.CENTER);
        GradientDrawable ibg = new GradientDrawable();
        ibg.setShape(GradientDrawable.OVAL);
        ibg.setColor((theme.accent & 0x00FFFFFF) | 0x24000000);
        icon.setBackground(ibg);
        int iSize = DriveUi.dp(c, 36);
        card.addView(icon, new LinearLayout.LayoutParams(iSize, iSize));

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = DriveUi.dp(c, 10);
        tlp.rightMargin = DriveUi.dp(c, 8);

        TextView title = new TextView(c);
        title.setText(T.t("Refuel stop recommended"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(theme.textPrimary);
        title.setMaxLines(1);
        title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title);

        RouteTracker.Route r = Drive.route;
        double lenM = r != null ? r.length() : 0;
        int firstRange = FuelSearch.savedRangeKm();
        int maxRange = DriveConfig.num(DriveConfig.RANGE_KM);
        int estLegs = Math.max(1, Fuel.estimateStopsNeeded(lenM, firstRange, maxRange));
        int routeKm = (int) Math.round(lenM / 1000.0);

        TextView sub = new TextView(c);
        sub.setText(T.f("%1$d stop · %2$d km route", estLegs, routeKm));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setTextColor(theme.textSecondary);
        sub.setMaxLines(1);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(sub);
        card.addView(texts, tlp);

        TextView planBtn = new TextView(c);
        planBtn.setText(T.t("Plan"));
        planBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        planBtn.setTypeface(Typeface.DEFAULT_BOLD);
        planBtn.setTextColor(Color.WHITE);
        planBtn.setGravity(Gravity.CENTER);
        GradientDrawable pbg = new GradientDrawable();
        pbg.setCornerRadius(DriveUi.dp(c, 17));
        pbg.setColor(theme.accent);
        planBtn.setBackground(pbg);
        int ph = DriveUi.dp(c, 14);
        planBtn.setPadding(ph, 0, ph, 0);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, DriveUi.dp(c, 34));
        planBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                collapseEtaDrawer(host);
                Activity a = Drive.screen();
                if (a != null) FuelSearch.openPlanner(a);
            }
        });
        card.addView(planBtn, plp);

        TextView dismiss = new TextView(c);
        dismiss.setText("✕");
        dismiss.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        dismiss.setTypeface(Typeface.DEFAULT_BOLD);
        dismiss.setTextColor(theme.textSecondary);
        dismiss.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(DriveUi.dp(c, 28), DriveUi.dp(c, 28));
        dlp.leftMargin = DriveUi.dp(c, 4);
        dismiss.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FuelSearch.dismissBannerForCurrentTrip();
            }
        });
        card.addView(dismiss, dlp);
        return card;
    }

    private static View buildActionFooter(Context c, final ViewGroup host, ThemeTokens theme,
                                          int queueSize, boolean hasCurrent, boolean compact) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBg(c, theme));
        int pad = DriveUi.dp(c, compact ? 8 : 12);
        card.setPadding(pad, pad, pad, pad);

        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        int btnH = DriveUi.dp(c, compact ? 38 : 44);
        TextView addBtn = new TextView(c);
        addBtn.setText("+ " + T.t("Add a stop"));
        addBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 14.5f : 15.5f);
        addBtn.setTypeface(Typeface.DEFAULT_BOLD);
        addBtn.setTextColor(theme.accent);
        addBtn.setGravity(Gravity.CENTER);
        GradientDrawable abg = new GradientDrawable();
        abg.setCornerRadius(btnH / 2f);
        abg.setColor(theme.bgSurface);
        if (theme.needsBorder()) abg.setStroke(DriveUi.dp(c, 1), theme.stroke);
        addBtn.setBackground(abg);
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerNativeAddStop(host);
            }
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, btnH, 1f);
        row.addView(addBtn, alp);

        row.addView(quickCircleBtn(c, theme, "⛽", compact, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (DriveConfig.on(DriveConfig.FUEL_ON)) {
                    collapseEtaDrawer(host);
                    Activity a = Drive.screen();
                    if (a != null) FuelSearch.openPlanner(a);
                } else {
                    triggerNativeQuickCategory(host, 1, "gas_station");
                }
            }
        }));
        row.addView(quickCircleBtn(c, theme, "🍴", compact, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerNativeQuickCategory(host, 2, "food");
            }
        }));
        row.addView(quickCircleBtn(c, theme, "🅿️", compact, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                triggerNativeQuickCategory(host, 3, "parking");
            }
        }));
        card.addView(row);

        if (queueSize >= 2 || (hasCurrent && queueSize >= 1)) {
            int chipH = DriveUi.dp(c, compact ? 28 : 32);
            LinearLayout subRow = new LinearLayout(c);
            subRow.setOrientation(LinearLayout.HORIZONTAL);
            subRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = DriveUi.dp(c, compact ? 6 : 8);

            if (queueSize >= 2) {
                TextView opt = footerChip(c, theme, "⇅ " + T.t("Shortest order"), theme.accent, chipH);
                opt.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Stops.optimiseLiveOrder();
                    }
                });
                subRow.addView(opt);
            }
            if (queueSize >= 1) {
                TextView clear = footerChip(c, theme, T.t("Clear extra stops"), theme.textSecondary, chipH);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, chipH);
                if (queueSize >= 2) clp.leftMargin = DriveUi.dp(c, 8);
                clear.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Stops.clearQueuedStops();
                    }
                });
                subRow.addView(clear, clp);
            }
            card.addView(subRow, slp);
        }
        return card;
    }

    private static View quickCircleBtn(Context c, ThemeTokens theme, String emoji, boolean compact, View.OnClickListener click) {
        TextView tv = new TextView(c);
        tv.setText(emoji);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 15.5f : 17);
        tv.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.bgSurface);
        if (theme.needsBorder()) bg.setStroke(DriveUi.dp(c, 1), theme.stroke);
        tv.setBackground(bg);
        int size = DriveUi.dp(c, compact ? 38 : 44);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.leftMargin = DriveUi.dp(c, 8);
        tv.setLayoutParams(lp);
        tv.setOnClickListener(click);
        return tv;
    }

    private static TextView footerChip(Context c, ThemeTokens theme, String label, int textColor, int heightPx) {
        TextView tv = new TextView(c);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(textColor);
        tv.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(heightPx / 2f);
        bg.setColor(theme.bgSurface);
        if (theme.needsBorder()) bg.setStroke(DriveUi.dp(c, 1), theme.stroke);
        tv.setBackground(bg);
        int h = DriveUi.dp(c, 12);
        tv.setPadding(h, 0, h, 0);
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, heightPx));
        return tv;
    }

    private static void triggerNativeAddStop(ViewGroup host) {
        try {
            LinearLayout w = addStopRef == null ? null : addStopRef.get();
            if (w == null) {
                View found = findByName(host, "addAStopWidget");
                if (found instanceof LinearLayout) w = (LinearLayout) found;
            }
            if (w != null) {
                View btn = findByName(w, "btnAddAStop");
                if (btn != null && btn.performClick()) return;
            }
        } catch (Throwable t) {
            Drive.log("stops ui: native add stop click failed " + t);
        }
        // Fallback: open Waze's native gas/stop search if AddAStopWidget was not bound.
        collapseEtaDrawer(host);
    }

    static void triggerNativeGasSearch() {
        ViewGroup host = hostRef == null ? null : hostRef.get();
        triggerNativeQuickCategory(host, 1, "gas_station");
    }

    private static void triggerNativeQuickCategory(ViewGroup host, int childIndex, String category) {
        try {
            if (host != null) {
                LinearLayout w = addStopRef == null ? null : addStopRef.get();
                if (w == null) {
                    View found = findByName(host, "addAStopWidget");
                    if (found instanceof LinearLayout) w = (LinearLayout) found;
                }
                if (w != null) {
                    View bc = findByName(w, "buttonContainer");
                    if (bc instanceof ViewGroup && ((ViewGroup) bc).getChildCount() > childIndex) {
                        View target = ((ViewGroup) bc).getChildAt(childIndex);
                        if (target != null && target.performClick()) return;
                    }
                }
            }
        } catch (Throwable t) {
            Drive.log("stops ui: quick category click failed " + t);
        }
        if ("gas_station".equals(category) || "food".equals(category)) {
            openNativeCategorySearch(category);
            if (host != null) collapseEtaDrawer(host);
        }
    }

    /** Launches Waze's native SearchV2 in WAYPOINT mode for the given category id. */
    static void openNativeCategorySearch(String category) {
        try {
            Activity a = Drive.screen();
            if (a == null || a.isFinishing() || a.isDestroyed()) return;
            Class<?> aaCls = Class.forName("com.waze.search.aa");
            Class<?> apCls = Class.forName("com.waze.modules.navigation.ap");
            Object waypointEnum = apCls.getField("b").get(null);
            Object builder = aaCls.getDeclaredConstructor().newInstance();
            aaCls.getMethod("d", String.class).invoke(builder, category);
            aaCls.getMethod("i", apCls).invoke(builder, waypointEnum);
            aaCls.getMethod("j", Activity.class, int.class).invoke(builder, a, 0);
        } catch (Throwable t) {
            Drive.log("stops ui: native category search failed " + t);
        }
    }

    /** Collapses Waze's scrollable ETA drawer via {@code h.a.i()}. */
    static void collapseEtaDrawer(ViewGroup host) {
        if (host == null) return;
        try {
            if (!drawerRefLookedUp) {
                drawerRefLookedUp = true;
                Class<?> superCls = host.getClass().getSuperclass();
                if (superCls != null) {
                    drawerCallbackField = superCls.getDeclaredField("a");
                    drawerCallbackField.setAccessible(true);
                }
            }
            if (drawerCallbackField == null) return;
            Object cb = drawerCallbackField.get(host);
            if (cb == null) return;
            if (drawerCollapseMethod == null) {
                drawerCollapseMethod = cb.getClass().getMethod("i");
            }
            drawerCollapseMethod.invoke(cb);
        } catch (Throwable ignored) {
        }
    }

    private static String formatClock(Context c, long addSec) {
        long when = System.currentTimeMillis() + Math.max(0, addSec) * 1000L;
        DateFormat fmt = android.text.format.DateFormat.getTimeFormat(c);
        return fmt.format(new Date(when));
    }
}
