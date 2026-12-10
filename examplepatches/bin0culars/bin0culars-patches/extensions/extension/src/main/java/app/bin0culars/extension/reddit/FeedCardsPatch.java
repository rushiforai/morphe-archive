package app.bin0culars.extension.reddit;

import android.content.res.Resources;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.jvm.functions.Function1;

public final class FeedCardsPatch {

    private static final boolean ENABLED = BinocularsMods.isEnabled("feed_cards");
    private static final boolean STACKED = ENABLED && BinocularsMods.isEnabled("feed_cards_stacked");
    private static final int DECK_CARDS =
            STACKED ? Math.max(1, Math.min(5, BinocularsMods.getInt("feed_cards_stack_count"))) : 3;
    private static final int CORNER_DP = ENABLED ? BinocularsMods.getInt("feed_cards_corner") : 0;
    private static final int SPACING_DP = ENABLED ? BinocularsMods.getInt("feed_cards_spacing") : 0;
    private static final int SHADOW_DP = 6;
    private static final int TRAVEL_DP = 160;
    private static final float MIN_SCALE = 0.94f;
    private static final float MIN_ALPHA = 0.55f;
    private static final int PEEK_DP = 64;
    private static final int BOTTOM_INSET_DP = 88;
    private static final int EXTRA_DP = 2500;
    private static final float DENSITY = Resources.getSystem().getDisplayMetrics().density;
    private static final float SHADOW_BLUR_DP = 10f;
    private static final float SHADOW_OFFSET_DP = 3f;
    private static final int SHADOW_ALPHA_LIGHT = 70;
    private static final int SHADOW_ALPHA_DARK = 170;
    private static final Paint SHADOW_PAINT = createShadowPaint();
    private static final Path SHADOW_PATH = new Path();
    private static final RectF SHADOW_RECT = new RectF();
    private static final IdentityHashMap<Object, PositionCallback> LIVE = new IdentityHashMap<>();
    private static final Set<String> DECK_FEEDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("HOME", "POPULAR", "LATEST", "NEWS", "FOLLOWING")));
    private static volatile Object cachedShape;
    private static volatile boolean deckFeed;
    private static volatile boolean listDeck;
    private static volatile boolean darkCards;

    private static Paint createShadowPaint() {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.BLACK);
        paint.setMaskFilter(new BlurMaskFilter(SHADOW_BLUR_DP * DENSITY, BlurMaskFilter.Blur.NORMAL));
        return paint;
    }

    private FeedCardsPatch() {}

    public static Object outerModifier(Object modifier) {
        if (!ENABLED || modifier == null) {
            return modifier;
        }
        try {
            Object current = modifier;
            if (SPACING_DP > 0) {
                float horizontal = (float) SPACING_DP;
                float vertical = horizontal / 2f;
                Object padded = padding(current, horizontal, vertical);
                if (padded == null) {
                    return modifier;
                }
                current = padded;
            }
            if (!STACKED || !deckFeed) {
                return current;
            }
            Object progressState = newFloatState(0f);
            Object shiftState = newFloatState(0f);
            Object visibleState = newFloatState(1f);
            Object shadowState = newFloatState(0f);
            if (progressState == null
                    || shiftState == null
                    || visibleState == null
                    || shadowState == null) {
                return modifier;
            }
            // Measure outside the graphics layer so the layer's own transform does not affect top.
            Object positioned = onPositioned(
                    current,
                    new PositionCallback(progressState, shiftState, visibleState, shadowState));
            if (positioned == null) {
                return modifier;
            }
            Object layered = graphicsLayer(
                    positioned, new StackLayerBlock(progressState, shiftState, visibleState));
            if (layered == null) {
                return modifier;
            }
            Object shadowed = drawWithContent(layered, new CardShadowDraw(shadowState));
            return shadowed != null ? shadowed : layered;
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static Object cardShape(Object rect) {
        if (!ENABLED || CORNER_DP <= 0) {
            return rect;
        }
        try {
            Object shape = getShape();
            return shape != null ? shape : rect;
        } catch (Throwable ignored) {
            return rect;
        }
    }

    public static Object clipCard(Object modifier) {
        if (!ENABLED || modifier == null) {
            return modifier;
        }
        try {
            Object current = modifier;
            if (CORNER_DP > 0) {
                Object shape = getShape();
                if (shape == null) {
                    return modifier;
                }
                Object clipped = clip(current, shape);
                if (clipped == null) {
                    return modifier;
                }
                current = clipped;
            }
            return current;
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    public static long cardColor(long color) {
        if (!ENABLED || (color & 0x3FL) != 0L) {
            return color;
        }
        int argb = (int) (color >>> 32);
        int a = (argb >>> 24) & 0xFF;
        if (a == 0) {
            return color;
        }
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        double luminance = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0;
        darkCards = luminance <= 0.5;
        if (luminance > 0.5) {
            r = Math.round(r * 0.95f);
            g = Math.round(g * 0.95f);
            b = Math.round(b * 0.95f);
        } else {
            r = Math.round(r + (255 - r) * 0.09f);
            g = Math.round(g + (255 - g) * 0.09f);
            b = Math.round(b + (255 - b) * 0.09f);
        }
        int out = (a << 24) | (r << 16) | (g << 8) | b;
        return ((long) out) << 32;
    }

    public static boolean hideDivider() {
        return ENABLED;
    }

    private static Object getShape() {
        if (CORNER_DP <= 0) {
            return null;
        }
        Object shape = cachedShape;
        if (shape == null) {
            shape = roundedShape((float) CORNER_DP, 0);
            if (shape != null) {
                cachedShape = shape;
            }
        }
        return shape;
    }

    private static final class PositionCallback implements Function1<Object, Object> {
        private final Object progressState;
        private final Object shiftState;
        private final Object visibleState;
        private final Object shadowState;
        private Object root;
        private Object coords;
        private float topPx;
        private float leftPx;
        private float widthPx;
        private boolean hasPos;
        private float lastProgress;
        private float lastShift;
        private float lastVisible = 1f;
        private float lastShadow;

        PositionCallback(
                Object progressState,
                Object shiftState,
                Object visibleState,
                Object shadowState) {
            this.progressState = progressState;
            this.shiftState = shiftState;
            this.visibleState = visibleState;
            this.shadowState = shadowState;
        }

        @Override
        public Object invoke(Object coords) {
            if (coords == null) {
                return null;
            }
            try {
                if (this.coords != null && this.coords != coords && LIVE.get(this.coords) == this) {
                    LIVE.remove(this.coords);
                }
                this.coords = coords;
                LIVE.put(coords, this);
                if (root == null) {
                    root = findRootCoords(coords);
                }
                long rSize = coordsSize(root, null);
                float rootW = (float) (int) (rSize >>> 32);
                float rootH = (float) (int) (rSize & 0xFFFFFFFFL);
                long cSize = coordsSize(coords, null);
                widthPx = (float) (int) (cSize >>> 32);
                long pos = localPositionOf(root, coords, 0L);
                leftPx = Float.intBitsToFloat((int) (pos >>> 32));
                topPx = Float.intBitsToFloat((int) (pos & 0xFFFFFFFFL));
                hasPos = true;
                updateProgress();
                relayout(root, rootW, rootH);
            } catch (Throwable ignored) {
            }
            return null;
        }

        private void updateProgress() {
            float travel = TRAVEL_DP * DENSITY;
            float progress = travel > 0f ? -topPx / travel : 0f;
            if (!(progress > 0f)) {
                progress = 0f;
            } else if (progress > 1f) {
                progress = 1f;
            }
            if (Math.abs(progress - lastProgress) >= 0.002f) {
                lastProgress = progress;
                setStateValue(progressState, Float.valueOf(progress));
            }
        }

        void writeDeck(float shift, float visible, float shadow) {
            if (Math.abs(shift - lastShift) >= 0.5f) {
                lastShift = shift;
                setStateValue(shiftState, Float.valueOf(shift));
            }
            if (visible != lastVisible) {
                lastVisible = visible;
                setStateValue(visibleState, Float.valueOf(visible));
            }
            if (shadow != lastShadow) {
                lastShadow = shadow;
                setStateValue(shadowState, Float.valueOf(shadow));
            }
        }
    }

    private static Object findRootCoords(Object coords) {
        Object curr = coords;
        while (true) {
            Object parent = parentCoords(curr);
            if (parent == null) {
                return curr;
            }
            curr = parent;
        }
    }

    private static void relayout(Object root, float rootW, float rootH) {
        if (rootH <= 0f || rootW <= 0f) {
            return;
        }
        float peek = PEEK_DP * DENSITY;
        float deckTop = rootH - BOTTOM_INSET_DP * DENSITY - DECK_CARDS * peek;
        List<PositionCallback> candidates = collectCandidates(root, rootW);
        Collections.sort(candidates, (a, b) -> Float.compare(a.topPx, b.topPx));
        int rank = 0;
        float d0 = 0f;
        for (int i = 0; i < candidates.size(); i++) {
            PositionCallback cb = candidates.get(i);
            if (cb.topPx <= deckTop) {
                cb.writeDeck(0f, 1f, 0f);
            } else {
                if (rank == 0) {
                    d0 = cb.topPx - deckTop;
                }
                float display = deckTop + Math.min(d0, peek) + rank * peek;
                float visible = rank < DECK_CARDS ? 1f : 0f;
                float shadow =
                        (rank < DECK_CARDS && (rank > 0 || d0 > peek) && display > deckTop + 1f)
                                ? 1f
                                : 0f;
                cb.writeDeck(display - cb.topPx, visible, shadow);
                rank++;
            }
        }
    }

    private static List<PositionCallback> collectCandidates(Object root, float rootW) {
        List<PositionCallback> candidates = new ArrayList<>();
        float halfW = rootW * 0.5f;
        Iterator<Map.Entry<Object, PositionCallback>> it = LIVE.entrySet().iterator();
        while (it.hasNext()) {
            PositionCallback cb = it.next().getValue();
            if (cb.coords == null || !isAttachedSafe(cb.coords)) {
                it.remove();
                continue;
            }
            if (cb.root != root) {
                if (!isAttachedSafe(cb.root)) {
                    it.remove();
                }
                continue;
            }
            if (cb.hasPos && cb.leftPx > -halfW && cb.leftPx < halfW) {
                candidates.add(cb);
            } else {
                cb.writeDeck(0f, 1f, 0f);
            }
        }
        return candidates;
    }

    private static boolean isAttachedSafe(Object coords) {
        if (coords == null) {
            return false;
        }
        try {
            return coordsAttached(coords);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final class StackLayerBlock implements Function1<Object, Object> {
        private final Object progressState;
        private final Object shiftState;
        private final Object visibleState;

        StackLayerBlock(Object progressState, Object shiftState, Object visibleState) {
            this.progressState = progressState;
            this.shiftState = shiftState;
            this.visibleState = visibleState;
        }

        @Override
        public Object invoke(Object scope) {
            if (scope == null) {
                return null;
            }
            try {
                // Reading states inside the layer block subscribes the draw phase to scroll updates.
                float p = readFloatState(progressState, 0f);
                float shift = readFloatState(shiftState, 0f);
                float visible = readFloatState(visibleState, 1f);
                float scale = 1f - (1f - MIN_SCALE) * p;
                float alpha = (1f - (1f - MIN_ALPHA) * p) * visible;
                layerScaleX(scope, scale);
                layerScaleY(scope, scale);
                layerAlpha(scope, alpha);
                layerTranslationY(scope, shift);
                layerShadow(scope, SHADOW_DP * DENSITY);
                Object shape = getShape();
                if (shape != null) {
                    layerShape(scope, shape);
                }
                layerClip(scope, false);
            } catch (Throwable ignored) {
            }
            return null;
        }
    }

    private static final class CardShadowDraw implements Function1<Object, Object> {
        private final Object shadowState;

        CardShadowDraw(Object shadowState) {
            this.shadowState = shadowState;
        }

        @Override
        public Object invoke(Object scope) {
            if (scope == null) {
                return null;
            }
            try {
                if (readFloatState(shadowState, 0f) > 0f) {
                    long size = drawScopeSize(scope);
                    float w = Float.intBitsToFloat((int) (size >>> 32));
                    float h = Float.intBitsToFloat((int) size);
                    float inset = 2f * DENSITY;
                    if (w > inset * 2f && h > 0f) {
                        Object composeC = composeCanvas(scope);
                        Canvas c = composeC != null ? nativeCanvas(composeC) : null;
                        if (c != null) {
                            float r = CORNER_DP * DENSITY;
                            float blur = SHADOW_BLUR_DP * DENSITY;
                            float offset = SHADOW_OFFSET_DP * DENSITY;
                            SHADOW_PAINT.setAlpha(darkCards ? SHADOW_ALPHA_DARK : SHADOW_ALPHA_LIGHT);
                            int saveCount = c.save();
                            try {
                                c.clipRect(-2f * blur, -3f * blur, w + 2f * blur, r + blur);
                                SHADOW_PATH.reset();
                                SHADOW_RECT.set(0f, 0f, w, h);
                                SHADOW_PATH.addRoundRect(SHADOW_RECT, r, r, Path.Direction.CW);
                                c.clipOutPath(SHADOW_PATH);
                                SHADOW_RECT.set(inset, -offset, w - inset, 2f * r + blur);
                                c.drawRoundRect(SHADOW_RECT, r, r, SHADOW_PAINT);
                            } finally {
                                c.restoreToCount(saveCount);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                drawContent(scope);
            }
            return null;
        }
    }

    private static float readFloatState(Object state, float fallback) {
        Object raw = stateValue(state);
        return raw instanceof Number ? ((Number) raw).floatValue() : fallback;
    }

    public static float feedSpacingDp(Object feedType) {
        if (!STACKED) {
            deckFeed = false;
            listDeck = false;
            return 0f;
        }
        try {
            if (feedType instanceof Enum<?>) {
                String name = ((Enum<?>) feedType).name();
                boolean isDeck = DECK_FEEDS.contains(name);
                listDeck = isDeck;
                if (!"PDP".equals(name)) {
                    deckFeed = isDeck;
                }
            } else {
                listDeck = false;
                deckFeed = false;
            }
            return 0f;
        } catch (Throwable ignored) {
            deckFeed = false;
            listDeck = false;
            return 0f;
        }
    }

    public static Object feedListModifier(Object modifier) {
        if (!listDeck || modifier == null) {
            return modifier;
        }
        try {
            Object align = newBiasVertical(-1f, null);
            if (align == null) {
                return modifier;
            }
            // Extend LazyColumn max height past the screen so off-screen deck cards stay composed.
            Object wrapped = wrapContentHeight(modifier, align, true);
            if (wrapped == null) {
                return modifier;
            }
            float screenHeightDp = Resources.getSystem().getDisplayMetrics().heightPixels / DENSITY;
            Object sized = requiredHeight(wrapped, screenHeightDp + EXTRA_DP);
            return sized != null ? sized : modifier;
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    // Mask is passed as 0 so the bridge needs no local registers.
    private static Object roundedShape(float r, int mask) {
        return null;
    }

    private static Object clip(Object modifier, Object shape) {
        return modifier;
    }

    private static Object padding(Object modifier, float horizontal, float vertical) {
        return modifier;
    }

    private static Object graphicsLayer(Object modifier, Object block) {
        return modifier;
    }

    private static Object onPositioned(Object modifier, Object callback) {
        return modifier;
    }

    private static Object parentCoords(Object coords) {
        return null;
    }

    private static long localPositionOf(Object root, Object coords, long zero) {
        return 0L;
    }

    private static Object newFloatState(float value) {
        return null;
    }

    private static Object stateValue(Object state) {
        return null;
    }

    private static void setStateValue(Object state, Object value) {}

    private static void layerScaleX(Object scope, float v) {}

    private static void layerScaleY(Object scope, float v) {}

    private static void layerAlpha(Object scope, float v) {}

    private static void layerTranslationY(Object scope, float v) {}

    private static void layerShadow(Object scope, float v) {}

    private static void layerShape(Object scope, Object shape) {}

    private static void layerClip(Object scope, boolean clip) {}

    private static Object wrapContentHeight(Object modifier, Object align, boolean unbounded) {
        return modifier;
    }

    private static Object newBiasVertical(float bias, Object scratch) {
        return null;
    }

    private static Object requiredHeight(Object modifier, float dp) {
        return modifier;
    }

    private static boolean coordsAttached(Object coords) {
        return false;
    }

    private static long coordsSize(Object coords, Object scratch) {
        return 0L;
    }

    private static Object drawWithContent(Object modifier, Object block) {
        return modifier;
    }

    private static void drawContent(Object scope) {}

    private static long drawScopeSize(Object scope) {
        return 0L;
    }

    private static Object composeCanvas(Object scope) {
        return null;
    }

    private static Canvas nativeCanvas(Object c) {
        return null;
    }
}
