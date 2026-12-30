package app.southstar21.extension.shared.community;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.HeroView;

/**
 * Community's header: bars people made, as unlike each other as the gallery has, each the real
 * glass bar of its theme and nothing around it, in a stack. Every few seconds the front one
 * springs to the back and the next comes forward, round and round.
 */
@SuppressLint("ViewConstructor")
final class CommunityHero extends FrameLayout {
    private static final long EVERY_MS = 2800;
    private static final float CARD_W = 290f, RATIO = 0.6f, STEP_DP = 34f;

    private final float density;
    private final List<FrameLayout> cards = new ArrayList<>();
    private final List<CommunityApp.Stage> stages = new ArrayList<>();
    private final List<android.graphics.RectF> shapes = new ArrayList<>();
    private final List<float[]> radii = new ArrayList<>();
    private final android.graphics.RectF probe = new android.graphics.RectF();
    /** When each bar was found and may start coming in (uptime ms; 0 until then). */
    private final List<long[]> shownAt = new ArrayList<>();
    /** The built-in styles wait this long before showing: if the gallery's own come first, they never do. */
    private static final long FIRST_WAIT_MS = 500, STAGGER_MS = 110, IN_MS = 420;
    /** Whether the next bars are the gallery's (not the built-in stand-ins). */
    private boolean real;
    private final Driver driver;

    /** Draws the glow, and moves the cards with its springs each frame. */
    private final class Driver extends HeroView {
        Spring[] place;
        private int front;
        private final Runnable turn = new Runnable() {
            @Override
            public void run() {
                int n = place.length;
                if (n < 2) return;
                // The front bar drops toward you and fades; the others step forward. Once it's
                // gone it comes back in at the very back, fading in, so nothing passes through.
                int leaving = front;
                front = (front + 1) % n;
                for (int i = 0; i < n; i++) if (i != leaving) place[i].to(Math.floorMod(i - front, n));
                place[leaving].to(-1f);
                postDelayed(() -> {
                    if (place.length != n) return;
                    place[leaving].snap(n);
                    place[leaving].to(n - 1);
                }, 520);
                postDelayed(this, EVERY_MS);
            }
        };

        Driver(Activity activity, int count) {
            super(activity, CommunityApp.get().palette(activity).dark);
            reset(count);
        }

        void reset(int count) {
            front = 0;
            place = new Spring[count];
            for (int i = 0; i < count; i++) place[i] = spring(i, 70f, 0.92f);
        }

        @Override
        protected boolean moves() {
            return animating();
        }

        @Override
        protected void paintHero(Canvas c) {
            glow(c, w / 2f, 150f, 150f, 0xFFA855F7, 1f);
            place();
            // Until every bar is built, keep looking for their shapes.
            for (float[] r : radii) if (r[0] < 0f) postInvalidateOnAnimation();
        }

        /** The cards where their springs are: the front one lowest and biggest, the others up and back. */
        void place() {
            for (int i = 0; i < cards.size(); i++) {
                View card = cards.get(i);
                float d = place[i].x;
                // In front (d < 0) it drops a little and grows as it fades; behind, it steps up and back.
                float bob = animating() ? (float) Math.sin(age() / 1000.0 * 2 * Math.PI / 4.0 + i * 0.9) * 2f : 0f;
                card.setTranslationY((d < 0f ? -26f * d : -STEP_DP * d + bob) * density);
                float s = d < 0f ? 1f - 0.12f * d : 1f - 0.08f * d;
                // Only the bar: the card is cut to its pill, which also casts the shadow.
                float[] r = radii.get(i);
                CommunityApp.Stage stage = stages.get(i);
                android.graphics.RectF shape = shapes.get(i);
                // Read every frame: the stage lays its bar out again after it is first built.
                float found = stage == null ? -1f : stage.barShape(probe);
                if (found >= 0f && probe.width() > 0f) {
                    probe.offset(stage.view().getLeft(), stage.view().getTop());
                    if (!probe.equals(shape) || found != r[0]) {
                        shape.set(probe);
                        r[0] = found;
                        card.invalidateOutline();
                    }
                }
                // What stands beside a bar (X's + button) is cut away: what's left goes to the middle.
                if (r[0] >= 0f) {
                    card.setPivotX(shape.centerX());
                    card.setTranslationX(card.getWidth() / 2f - shape.centerX());
                }
                // Coming in: once found, each bar rises a little and fades in, one after another.
                long[] at = shownAt.get(i);
                long now = android.os.SystemClock.uptimeMillis();
                if (r[0] >= 0f && at[0] == 0) at[0] = now + (real ? 0 : FIRST_WAIT_MS) + (cards.size() - 1 - i) * STAGGER_MS;
                float in = !animating() ? 1f : at[0] == 0 ? 0f
                        : Math.max(0f, Math.min(1f, (now - at[0]) / (float) IN_MS));
                in = 1f - (1f - in) * (1f - in) * (1f - in);
                if (in < 1f) postInvalidateOnAnimation();
                card.setTranslationY(card.getTranslationY() + (1f - in) * 18f * density);
                s *= 0.94f + 0.06f * in;
                card.setScaleX(s);
                card.setScaleY(s);
                // Hidden until its bar is found (still building, it would show the whole poster).
                int n = place.length;
                float a = d < 0f ? 1f + d : d > n - 1 ? (n - d) * (1f - 0.3f * (n - 1)) : 1f - 0.3f * d;
                card.setAlpha(r[0] < 0f ? 0f : Math.max(0f, Math.min(1f, a)) * in);
                card.setTranslationZ((place.length - d) * 4f * density);
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (animating()) postDelayed(turn, EVERY_MS);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(turn);
            super.onDetachedFromWindow();
        }
    }

    private final Activity activity;
    private final CommunityApp.Looks looks;
    private List<String> showing = new ArrayList<>();

    CommunityHero(Activity activity, List<String> codes) {
        super(activity);
        this.activity = activity;
        looks = CommunityApp.get().looks();
        density = activity.getResources().getDisplayMetrics().density;
        driver = new Driver(activity, 0);
        addView(driver, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        use(codes);
    }

    /**
     * Shows the most unlike bars of {@code codes} (the built in styles while the gallery has
     * fewer than four): called again once the gallery's lists come in.
     */
    void use(List<String> codes) {
        List<String> pool = new ArrayList<>(codes);
        if (pool.size() < 4) pool.addAll(looks.starters());
        List<String> use = mostDifferent(looks, pool, 4);
        if (use.equals(showing)) return;
        showing = use;
        real = codes.size() >= 4;
        // The bars before fade away (those not shown yet simply go), and the new ones come in.
        for (View card : cards) {
            if (card.getAlpha() <= 0.01f || !HeroView.lively()) {
                removeView(card);
                continue;
            }
            card.animate().alpha(0f).scaleX(card.getScaleX() * 0.96f).scaleY(card.getScaleY() * 0.96f)
                    .setDuration(200).withEndAction(() -> removeView(card)).start();
        }
        cards.clear();
        stages.clear();
        shapes.clear();
        radii.clear();
        shownAt.clear();
        driver.reset(use.size());
        int cw = Dims.dp(density, CARD_W), ch = Math.round(cw * RATIO);
        // Back to front, so the first is on top until the springs take over.
        for (int i = use.size() - 1; i >= 0; i--) {
            FrameLayout card = card(activity, use.get(i), cw, ch, i);
            LayoutParams lp = new LayoutParams(cw, ch, Gravity.CENTER_HORIZONTAL | Gravity.TOP);
            // The front bar a little under the middle, the others stepping up behind it.
            lp.topMargin = Dims.dp(density, 76);
            addView(card, lp);
            cards.add(0, card);
        }
        driver.place();
    }

    /** One theme: its real stage, the poster with the bar at its foot, in a rounded frame. */
    private FrameLayout card(Activity activity, String code, int cw, int ch, int index) {
        android.graphics.RectF shape = new android.graphics.RectF();
        float[] radius = {-1f}, cutTop = {0f};
        FrameLayout card = new FrameLayout(activity) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                // The stage's top is cut, as in the gallery's cards: the bar sits at the card's foot.
                if (getChildCount() > 0) {
                    int cut = Math.round(cw * cutTop[0]);
                    LayoutParams lp = (LayoutParams) getChildAt(0).getLayoutParams();
                    lp.topMargin = -cut;
                    lp.height = ch + cut;
                }
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        card.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (radius[0] < 0f) {
                    outline.setEmpty();
                    return;
                }
                outline.setRoundRect(Math.round(shape.left), Math.round(shape.top), Math.round(shape.right),
                        Math.round(shape.bottom), radius[0]);
            }
        });
        card.setClipToOutline(true);
        CommunityApp.Stage stage = looks.stage(activity, code, 0, false);
        if (stage != null) {
            cutTop[0] = stage.topCut();
            stage.poster(Math.floorMod(code.hashCode() + index, 8));
            card.addView(stage.view(), new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ch));
        }
        stages.add(0, stage);
        shapes.add(0, shape);
        radii.add(0, radius);
        shownAt.add(0, new long[1]);
        // Not for touching: the gallery below is.
        card.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        return card;
    }

    /**
     * The bars' cut-outs follow their stages before every frame, moving or not: a stage lays its
     * bar out again after it's built, and with the header still nothing else would catch that.
     */
    private final android.view.ViewTreeObserver.OnPreDrawListener follow = this::follow;

    private boolean follow() {
        driver.place();
        return true;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(follow);
    }

    @Override
    protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(follow);
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onInterceptTouchEvent(android.view.MotionEvent ev) {
        return true;
    }

    // region Which bars

    /**
     * Up to {@code n} of {@code codes} that look as unlike each other as they can: the squarest
     * first, then each time the one furthest from those picked (corners count most).
     */
    static List<String> mostDifferent(CommunityApp.Looks looks, List<String> codes, int n) {
        String round = looks.roundness();
        List<String> seen = new ArrayList<>();
        List<Map<String, Integer>> values = new ArrayList<>();
        for (String code : codes) {
            if (code == null || seen.contains(code)) continue;
            Map<String, Integer> look = looks.values(code);
            if (look == null) continue;
            values.add(look);
            seen.add(code);
        }
        List<String> out = new ArrayList<>();
        if (seen.isEmpty()) return out;
        boolean[] taken = new boolean[seen.size()];
        int first = 0;
        for (int i = 1; i < seen.size(); i++) {
            if (value(values.get(i), round) < value(values.get(first), round)) first = i;
        }
        taken[first] = true;
        out.add(seen.get(first));
        while (out.size() < n && out.size() < seen.size()) {
            int best = -1;
            float bestDistance = -1f;
            for (int i = 0; i < seen.size(); i++) {
                if (taken[i]) continue;
                float nearest = Float.MAX_VALUE;
                for (int j = 0; j < seen.size(); j++) {
                    if (taken[j]) nearest = Math.min(nearest, distance(values.get(i), values.get(j), round));
                }
                if (nearest > bestDistance) {
                    bestDistance = nearest;
                    best = i;
                }
            }
            taken[best] = true;
            out.add(seen.get(best));
        }
        return out;
    }

    private static int value(Map<String, Integer> v, String key) {
        Integer x = v.get(key);
        return x == null ? 100 : x;
    }

    private static float distance(Map<String, Integer> a, Map<String, Integer> b, String round) {
        float d = 0f;
        Set<String> keys = new HashSet<>(a.keySet());
        keys.addAll(b.keySet());
        for (String k : keys) {
            int x = a.containsKey(k) ? a.get(k) : 0, y = b.containsKey(k) ? b.get(k) : 0;
            float part = Math.abs(x - y) / (1f + Math.max(Math.abs(x), Math.abs(y)));
            d += k.equals(round) ? part * 4f : part;
        }
        return d;
    }

    // endregion
}
