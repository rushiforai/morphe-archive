package app.pvlang.extension.primevideo;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Availability icons (included / lock – paid) plus 🔊 / CC drawn in the top-left corner of the tile (like the web browser extensions).
 * <p>
 * Mechanism:
 * <ol>
 *   <li>{@code TitleCardViewModel.getTitleCardBadge()} (hook) remembers the tile's ASIN – {@link #setPendingTitle};</li>
 *   <li>right after that the same Composable calls {@code PVUITitleCarouselCardView-IBETo7Y(..., Modifier, ...)};
 *       a hook at its entry replaces the Modifier with {@code modifier.then(drawWithContent(lambda))} – {@link #wrapCardModifier};</li>
 *   <li>the lambda draws the tile content and then the icons; it reads the data during the draw phase (with a Compose state read),
 *       so icons appear/change without recomposing the tile.</li>
 * </ol>
 * Lambdas are cached per ASIN so the Modifier stays equal across recompositions.
 * <p>
 * Detail page: the badge text carries an invisible code ({@link #encode}); a hook at the entry of
 * {@code PVUILabelBadge(String, Modifier, ...)} strips it ({@link #stripBadgeText}) and adds space for the same icon strip
 * to the badge Modifier ({@link #wrapBadgeModifier}).
 */
@SuppressWarnings("unused")
public final class TileIcons {

    private static final String TAG = "PVLang";

    /** Time window between getTitleCardBadge() and the card call (same Composable, same thread). */
    private static final long PENDING_WINDOW_MS = 50;

    private static String pendingTitle;
    private static long pendingAt;

    private static final Map<String, Object> LAMBDAS = new LinkedHashMap<String, Object>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
            return size() > 400;
        }
    };

    private static volatile Method drawWithContent;
    private static volatile Class<?> modifierClass;
    private static volatile Class<?> function1Class;
    private static volatile Object unit;
    private static volatile Method nativeCanvas;
    private static volatile Method modifierThen;
    private static volatile boolean broken;
    /** Tile buttons could not be attached (touch filter) – tiles keep the icons, without buttons. */
    private static volatile boolean buttonsBroken;

    /** Availability per ASIN: {@link #ENTITLED}, {@link #PAID}; no entry = unknown. In memory only (changes over time). */
    static final int ENTITLED = 1;
    static final int PAID = 0;
    static final int UNKNOWN = -1;

    private static final Map<String, Integer> ENTITLEMENT = new java.util.concurrent.ConcurrentHashMap<>();

    private TileIcons() {
    }

    /** From exitTileBadge – availability state provided by the server in the tile data. */
    static void setEntitlement(String titleId, int state) {
        if (titleId == null) return;
        if (state == UNKNOWN) return; // do not overwrite a known state with missing data from another carousel
        if (ENTITLEMENT.size() > 2000) ENTITLEMENT.clear();
        ENTITLEMENT.put(titleId, state);
    }

    static int entitlement(String titleId) {
        if (titleId == null) return UNKNOWN;
        Integer state = ENTITLEMENT.get(titleId);
        return state == null ? UNKNOWN : state;
    }

    /** Diagnostics for the "About" screen: how many titles are known as included / paid. */
    static String accessSummary() {
        int included = 0;
        int paid = 0;
        for (Integer state : ENTITLEMENT.values()) {
            if (state == ENTITLED) included++;
            else if (state == PAID) paid++;
        }
        return "access: included " + included + ", paid " + paid;
    }

    // region Detail page badge

    /** Invisible separator (U+2063) followed by 3 flag characters: audio (A/a), subtitles (S/s), access (E/P/U). */
    static final char BADGE_SENTINEL = '⁣';

    /** Icon geometry on the detail page, in dp. */
    private static final float BADGE_CHIP_DP = 16;
    private static final float BADGE_PAD_DP = 2;
    private static final float BADGE_GAP_DP = 3;
    /** Gap between the server badge text and the icon strip. */
    private static final float BADGE_LEAD_DP = 6;

    private static volatile Method padding;
    private static volatile boolean badgeBroken;

    /** Code appended to the badge text by LanguageBadges (detail page). */
    static String encode(LanguageBadges.LangInfo info, int access) {
        return String.valueOf(BADGE_SENTINEL)
                + (info.audio ? 'A' : 'a')
                + (info.subtitles ? 'S' : 's')
                + (access == ENTITLED ? 'E' : access == PAID ? 'P' : 'U');
    }

    /** Decoded code: {audio, subtitles} and access. Returns null for a malformed code. */
    private static final class BadgeCode {
        final boolean audio;
        final boolean subtitles;
        final int access;

        BadgeCode(boolean audio, boolean subtitles, int access) {
            this.audio = audio;
            this.subtitles = subtitles;
            this.access = access;
        }

        static BadgeCode parse(String code) {
            if (code == null || code.length() < 4 || code.charAt(0) != BADGE_SENTINEL) return null;
            char access = code.charAt(3);
            return new BadgeCode(code.charAt(1) == 'A', code.charAt(2) == 'S',
                    access == 'E' ? ENTITLED : access == 'P' ? PAID : UNKNOWN);
        }

        int chips() {
            return 3;
        }

        /** Width of the icon strip in dp (without the leading gap). */
        float stripWidthDp() {
            int n = chips();
            return BADGE_PAD_DP * 2 + BADGE_CHIP_DP * n + BADGE_GAP_DP * (n - 1);
        }
    }

    /**
     * Hook: entry of PVUILabelBadge(String, Modifier, ...), called before {@link #stripBadgeText}.
     * For a badge carrying our code returns {@code modifier.drawWithContent { badge + icons }.padding(end = strip)}.
     */
    public static Object wrapBadgeModifier(String text, Object modifier) {
        int at = text == null ? -1 : text.indexOf(BADGE_SENTINEL);
        if (at < 0 || modifier == null || badgeBroken) return modifier;
        try {
            BadgeCode code = BadgeCode.parse(text.substring(at));
            if (code == null) return modifier;
            init();
            initBadge();
            boolean iconsOnly = at == 0;
            String key = text.substring(at) + (iconsOnly ? "|only" : "|after");
            Object lambda;
            synchronized (LAMBDAS) {
                lambda = LAMBDAS.get(key);
                if (lambda == null) {
                    lambda = Proxy.newProxyInstance(TileIcons.class.getClassLoader(),
                            new Class<?>[]{function1Class}, new BadgeDrawHandler(code, iconsOnly));
                    LAMBDAS.put(key, lambda);
                }
            }
            float extraDp = code.stripWidthDp() + (iconsOnly ? 0 : BADGE_LEAD_DP);
            Object drawn = drawWithContent.invoke(null, modifier, lambda);
            return padding.invoke(null, drawn, 0f, 0f, extraDp, 0f);
        } catch (Throwable t) {
            badgeBroken = true; // fall back to the text label (stripBadgeText)
            Log.e(TAG, "wrapBadgeModifier", t);
            return modifier;
        }
    }

    /** Hook: entry of PVUILabelBadge, after {@link #wrapBadgeModifier}. Removes our code from the displayed text. */
    public static String stripBadgeText(String text) {
        int at = text == null ? -1 : text.indexOf(BADGE_SENTINEL);
        if (at < 0) return text;
        String original = text.substring(0, at);
        if (!badgeBroken) return original;
        String label = LanguageBadges.labelFromCode(text.substring(at));
        if (label == null) return original;
        return original.isEmpty() ? label : original + "  " + label;
    }

    private static void initBadge() throws Exception {
        if (padding != null) return;
        // androidx.compose.foundation.layout padding-qDBjuR0(Modifier, start, top, end, bottom) – merged into OffsetKt.
        for (Method method : Class.forName("androidx.compose.foundation.layout.OffsetKt").getMethods()) {
            Class<?>[] p = method.getParameterTypes();
            if (method.getName().startsWith("padding") && !method.getName().contains("$default")
                    && p.length == 5 && p[0] == modifierClass
                    && p[1] == float.class && p[2] == float.class && p[3] == float.class && p[4] == float.class) {
                padding = method;
                return;
            }
        }
        throw new NoSuchMethodException("OffsetKt.padding(Modifier, Dp, Dp, Dp, Dp)");
    }

    /** Function1<ContentDrawScope, Unit> for the detail page badge. */
    private static final class BadgeDrawHandler implements InvocationHandler {
        private final BadgeCode code;
        private final boolean iconsOnly;

        BadgeDrawHandler(BadgeCode code, boolean iconsOnly) {
            this.code = code;
            this.iconsOnly = iconsOnly;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("invoke".equals(name) && args != null && args.length == 1) {
                drawBadge(args[0], code, iconsOnly);
                return unit;
            }
            if ("equals".equals(name)) return args != null && proxy == args[0];
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("toString".equals(name)) return "PVLangBadgeIcons";
            return null;
        }
    }

    private static void drawBadge(Object scope, BadgeCode code, boolean iconsOnly) {
        try {
            // Icons only (no server badge): the empty badge pill is not drawn at all.
            if (!iconsOnly) Reflect.call(scope, "drawContent");
        } catch (Throwable t) {
            Log.e(TAG, "badge drawContent", t);
            return;
        }
        try {
            float d = ((Number) Reflect.call(scope, "getDensity")).floatValue();
            long size = ((Number) Reflect.call(scope, "getSize-NH-jbRc")).longValue();
            float width = Float.intBitsToFloat((int) (size >>> 32));
            float height = Float.intBitsToFloat((int) size);

            float pad = BADGE_PAD_DP * d;
            float chip = Math.min(BADGE_CHIP_DP * d, height - 2 * pad);
            if (chip <= 0) return;
            float top = (height - chip - 2 * pad) / 2f;
            float left = iconsOnly ? 0f : width - code.stripWidthDp() * d;

            Object drawContext = Reflect.call(scope, "getDrawContext");
            Canvas c = (Canvas) nativeCanvas.invoke(null, Reflect.call(drawContext, "getCanvas"));
            Painter.strip(c, left, top, chip, pad, BADGE_GAP_DP * d,
                    code.access, true, code.audio, code.subtitles);
        } catch (Throwable t) {
            Log.e(TAG, "draw badge icons", t);
        }
    }

    // endregion

    /** From exitTileBadge (UI thread). */
    static void setPendingTitle(String titleId) {
        pendingTitle = titleId;
        pendingAt = SystemClock.uptimeMillis();
    }

    /** Hook: entry of PVUITitleCarouselCardView-IBETo7Y, the Modifier parameter. */
    public static Object wrapCardModifier(Object modifier) {
        String titleId = pendingTitle;
        long at = pendingAt;
        pendingTitle = null;
        if (broken || titleId == null || modifier == null) return modifier;
        if (SystemClock.uptimeMillis() - at > PENDING_WINDOW_MS) return modifier;
        try {
            init();
            CardHooks hooks;
            synchronized (LAMBDAS) {
                hooks = (CardHooks) LAMBDAS.get(titleId);
                if (hooks == null) {
                    hooks = new CardHooks(titleId);
                    LAMBDAS.put(titleId, hooks);
                }
            }
            Object result = drawWithContent.invoke(null, modifier, hooks.drawLambda);
            if (hooks.touchFilter != null) result = modifierThen.invoke(result, hooks.touchFilter);
            return result;
        } catch (Throwable t) {
            broken = true; // do not retry forever, tiles keep working without icons
            Log.e(TAG, "wrapCardModifier", t);
            return modifier;
        }
    }

    private static void init() throws Exception {
        if (drawWithContent != null) return;
        modifierClass = Class.forName("androidx.compose.ui.Modifier");
        function1Class = Class.forName("kotlin.jvm.functions.Function1");
        unit = Class.forName("kotlin.Unit").getField("INSTANCE").get(null);
        Class<?> composeCanvas = Class.forName("androidx.compose.ui.graphics.Canvas");
        nativeCanvas = Class.forName("androidx.compose.ui.graphics.AndroidCanvas_androidKt")
                .getMethod("getNativeCanvas", composeCanvas);
        modifierThen = modifierClass.getMethod("then", modifierClass);
        drawWithContent = Class.forName("androidx.compose.ui.draw.ClipKt")
                .getMethod("drawWithContent", modifierClass, function1Class);
    }

    /**
     * Per-ASIN objects attached to the card Modifier (cached, so the Modifier stays equal across recompositions):
     * the draw lambda and the touch filter for the tile buttons. Both share the last drawn tile size.
     */
    private static final class CardHooks {
        final TileState state;
        final Object drawLambda;
        final Object touchFilter;

        CardHooks(String titleId) {
            state = new TileState(titleId);
            drawLambda = Proxy.newProxyInstance(TileIcons.class.getClassLoader(),
                    new Class<?>[]{function1Class}, new DrawHandler(state));
            touchFilter = buttonsBroken ? null : createTouchFilter(state);
        }
    }

    /** Last drawn size of a tile (px) – the touch handler uses it to find the buttons. */
    static final class TileState {
        final String titleId;
        volatile float width;
        volatile float height;
        volatile float density;

        TileState(String titleId) {
            this.titleId = titleId;
        }
    }

    /**
     * androidx.compose.ui.input.pointer.PointerInteropFilter (public class, public fields) with our onTouchEvent:
     * MotionEvents arrive in tile-local coordinates; returning true for ACTION_DOWN claims the whole gesture
     * (the tile does not open), false lets the gesture through (tile click, carousel scroll).
     */
    private static Object createTouchFilter(TileState state) {
        try {
            Class<?> filterClass = Class.forName("androidx.compose.ui.input.pointer.PointerInteropFilter");
            Object filter = filterClass.getConstructor().newInstance();
            Object handler = Proxy.newProxyInstance(TileIcons.class.getClassLoader(),
                    new Class<?>[]{function1Class}, new TileButtons.TouchHandler(state));
            filterClass.getField("onTouchEvent").set(filter, handler);
            try {
                Class<?> disallowClass = Class.forName("androidx.compose.ui.input.pointer.RequestDisallowInterceptTouchEvent");
                Object disallow = disallowClass.getConstructor().newInstance();
                disallowClass.getField("pointerInteropFilter").set(disallow, filter);
                filterClass.getField("requestDisallowInterceptTouchEvent").set(filter, disallow);
            } catch (Throwable ignored) {
                // optional – only used when a child view asks to disallow intercepting
            }
            return filter;
        } catch (Throwable t) {
            buttonsBroken = true;
            Log.e(TAG, "createTouchFilter", t);
            return null;
        }
    }

    /** Implementation of kotlin.jvm.functions.Function1<ContentDrawScope, Unit>. */
    private static final class DrawHandler implements InvocationHandler {
        private final TileState state;

        DrawHandler(TileState state) {
            this.state = state;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("invoke".equals(name) && args != null && args.length == 1) {
                draw(args[0], state);
                return unit;
            }
            if ("equals".equals(name)) return args != null && proxy == args[0];
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("toString".equals(name)) return "PVLangTileIcons(" + state.titleId + ")";
            return null;
        }
    }

    /** Dark overlay over dimmed tiles (hidden by the user / not matching the filters). */
    private static final int DIM_COLOR = 0xB3000000;
    private static final Paint DIM_PAINT = new Paint();

    private static void draw(Object scope, TileState state) {
        String titleId = state.titleId;
        try {
            Reflect.call(scope, "drawContent");
        } catch (Throwable t) {
            broken = true;
            Log.e(TAG, "drawContent", t);
            return;
        }
        try {
            LanguageFetcher.readRefreshState(); // read during the draw phase -> redraw when new data arrives
            LanguageBadges.LangInfo info = LanguageBadges.cached(titleId);
            int access = entitlement(titleId);
            float density = ((Number) Reflect.call(scope, "getDensity")).floatValue();
            long size = ((Number) Reflect.call(scope, "getSize-NH-jbRc")).longValue();
            float width = Float.intBitsToFloat((int) (size >>> 32));
            float height = Float.intBitsToFloat((int) size);
            state.width = width;
            state.height = height;
            state.density = density;

            Object drawContext = Reflect.call(scope, "getDrawContext");
            Object canvas = Reflect.call(drawContext, "getCanvas");
            Canvas c = (Canvas) nativeCanvas.invoke(null, canvas);
            if (UserLists.shouldDim(titleId)) {
                DIM_PAINT.setColor(DIM_COLOR);
                c.drawRect(0, 0, width, height, DIM_PAINT);
            }
            if (info != null || access != UNKNOWN) Painter.paint(c, density, access, info);
            if (!buttonsBroken && Settings.tileButtons()) {
                TileButtons.paint(c, state, UserLists.isWatch(titleId), UserLists.isHidden(titleId));
            }
        } catch (Throwable t) {
            Log.e(TAG, "draw icons", t);
        }
    }

    /** Draws the icons on an android.graphics.Canvas (coordinates in dp * density). */
    static final class Painter {
        static final int STRIP_COLOR = 0xB3000000;
        static final int ON_COLOR = 0xFF2EA043;
        static final int OFF_COLOR = 0xFF4A4A4A;
        static final int ON_ICON = 0xFFFFFFFF;
        static final int OFF_ICON = 0x80FFFFFF;
        static final int PAID_COLOR = 0xFFC62828;
        static final int WATCH_COLOR = 0xFF1A98FF;
        static final int HIDDEN_COLOR = 0xFFE65100;

        static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
        static final Paint STROKE = new Paint(Paint.ANTI_ALIAS_FLAG);
        private static final Paint TEXT = new Paint(Paint.ANTI_ALIAS_FLAG);
        static final RectF RECT = new RectF();
        static final Path PATH = new Path();

        static {
            FILL.setStyle(Paint.Style.FILL);
            STROKE.setStyle(Paint.Style.STROKE);
            STROKE.setStrokeCap(Paint.Cap.ROUND);
            TEXT.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            TEXT.setTextAlign(Paint.Align.CENTER);
        }

        /** Tile: strip in the top-left corner; chip size shared with the tile buttons (TileButtons). */
        static void paint(Canvas c, float d, int access, LanguageBadges.LangInfo info) {
            strip(c, TileButtons.MARGIN * d, TileButtons.MARGIN * d, TileButtons.CHIP * d,
                    TileButtons.PAD * d, TileButtons.GAP * d, access,
                    info != null, info != null && info.audio, info != null && info.subtitles);
        }

        /**
         * Dark strip with chips: [access] [audio] [subtitles]; the access chip shows "?" when unknown,
         * the language chips only when hasInfo. Corner radii scale with the chip size.
         */
        static void strip(Canvas c, float left, float top, float chip, float pad, float gap,
                          int access, boolean hasInfo, boolean audio, boolean subtitles) {
            if (access == UNKNOWN && !hasInfo) return;
            // The access chip is always drawn (a "?" when unknown), so a missing lock never looks like "included".
            int chips = 1 + (hasInfo ? 2 : 0);

            float stripW = pad * 2 + chip * chips + gap * (chips - 1);
            float stripH = pad * 2 + chip;

            FILL.setColor(STRIP_COLOR);
            RECT.set(left, top, left + stripW, top + stripH);
            c.drawRoundRect(RECT, 0.3f * chip, 0.3f * chip, FILL);

            float x = left + pad;
            float y = top + pad;

            if (access == UNKNOWN) {
                chip(c, x, y, chip, OFF_COLOR);
                question(c, x, y, chip, OFF_ICON);
            } else {
                boolean entitled = access == ENTITLED;
                chip(c, x, y, chip, entitled ? ON_COLOR : PAID_COLOR);
                lock(c, x, y, chip, ON_ICON, entitled);
            }
            x += chip + gap;

            if (hasInfo) {
                chip(c, x, y, chip, audio ? ON_COLOR : OFF_COLOR);
                speaker(c, x, y, chip, audio ? ON_ICON : OFF_ICON);

                x += chip + gap;
                chip(c, x, y, chip, subtitles ? ON_COLOR : OFF_COLOR);
                cc(c, x, y, chip, subtitles ? ON_ICON : OFF_ICON);
            }
        }

        static void chip(Canvas c, float x, float y, float s, int color) {
            FILL.setColor(color);
            RECT.set(x, y, x + s, y + s);
            c.drawRoundRect(RECT, 0.2f * s, 0.2f * s, FILL);
        }

        /**
         * Lock: closed – the title costs extra (rental, purchase, channel);
         * open (shackle raised, right arm released) – the title is included in the user's plan.
         */
        static void lock(Canvas c, float x, float y, float s, int color, boolean open) {
            STROKE.setColor(color);
            STROKE.setStrokeWidth(0.09f * s);
            // open: shackle raised only slightly and the whole lock shifted down, so it stays within the chip
            // and is about as tall as the closed one; the gap on the right arm shows that it is open
            float lift = open ? 0.06f * s : 0f;
            y += open ? 0.03f * s : 0f;
            RECT.set(x + 0.34f * s, y + 0.18f * s - lift, x + 0.66f * s, y + 0.56f * s - lift);
            c.drawArc(RECT, 180, 180, false, STROKE);
            // the left arm always reaches the body; the right one only when closed (when open it hangs above the body)
            c.drawLine(x + 0.34f * s, y + 0.37f * s - lift, x + 0.34f * s, y + 0.46f * s, STROKE);
            if (!open) {
                c.drawLine(x + 0.66f * s, y + 0.37f * s, x + 0.66f * s, y + 0.46f * s, STROKE);
            }

            FILL.setColor(color);
            RECT.set(x + 0.25f * s, y + 0.44f * s, x + 0.75f * s, y + 0.80f * s);
            c.drawRoundRect(RECT, 0.06f * s, 0.06f * s, FILL);
        }

        static void speaker(Canvas c, float x, float y, float s, int color) {
            FILL.setColor(color);
            PATH.reset();
            PATH.moveTo(x + 0.18f * s, y + 0.38f * s);
            PATH.lineTo(x + 0.34f * s, y + 0.38f * s);
            PATH.lineTo(x + 0.52f * s, y + 0.22f * s);
            PATH.lineTo(x + 0.52f * s, y + 0.78f * s);
            PATH.lineTo(x + 0.34f * s, y + 0.62f * s);
            PATH.lineTo(x + 0.18f * s, y + 0.62f * s);
            PATH.close();
            c.drawPath(PATH, FILL);

            STROKE.setColor(color);
            STROKE.setStrokeWidth(0.07f * s);
            float cx = x + 0.50f * s;
            float cy = y + 0.50f * s;
            for (float r : new float[]{0.14f * s, 0.27f * s}) {
                RECT.set(cx - r, cy - r, cx + r, cy + r);
                c.drawArc(RECT, -45, 90, false, STROKE);
            }
        }

        /** Bookmark ("To watch"): filled when the title is on the list. */
        static void bookmark(Canvas c, float x, float y, float s, int color, boolean filled) {
            PATH.reset();
            PATH.moveTo(x + 0.30f * s, y + 0.20f * s);
            PATH.lineTo(x + 0.70f * s, y + 0.20f * s);
            PATH.lineTo(x + 0.70f * s, y + 0.82f * s);
            PATH.lineTo(x + 0.50f * s, y + 0.66f * s);
            PATH.lineTo(x + 0.30f * s, y + 0.82f * s);
            PATH.close();
            if (filled) {
                FILL.setColor(color);
                c.drawPath(PATH, FILL);
            } else {
                STROKE.setColor(color);
                STROKE.setStrokeWidth(0.08f * s);
                c.drawPath(PATH, STROKE);
            }
        }

        /** Crossed-out eye ("Hide"). */
        static void eyeSlash(Canvas c, float x, float y, float s, int color) {
            STROKE.setColor(color);
            STROKE.setStrokeWidth(0.08f * s);
            RECT.set(x + 0.16f * s, y + 0.32f * s, x + 0.84f * s, y + 0.68f * s);
            c.drawOval(RECT, STROKE);
            FILL.setColor(color);
            c.drawCircle(x + 0.5f * s, y + 0.5f * s, 0.10f * s, FILL);
            c.drawLine(x + 0.22f * s, y + 0.80f * s, x + 0.78f * s, y + 0.20f * s, STROKE);
        }

        /** Availability unknown (no data from the server yet). */
        private static void question(Canvas c, float x, float y, float s, int color) {
            TEXT.setColor(color);
            TEXT.setTextSize(0.65f * s);
            Paint.FontMetrics fm = TEXT.getFontMetrics();
            float baseline = y + s / 2f - (fm.ascent + fm.descent) / 2f;
            c.drawText("?", x + s / 2f, baseline, TEXT);
        }

        static void cc(Canvas c, float x, float y, float s, int color) {
            TEXT.setColor(color);
            TEXT.setTextSize(0.5f * s);
            Paint.FontMetrics fm = TEXT.getFontMetrics();
            float baseline = y + s / 2f - (fm.ascent + fm.descent) / 2f;
            c.drawText("CC", x + s / 2f, baseline, TEXT);
        }
    }
}
