package app.southstar21.extension.instagram.mascot;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.List;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.settings.Tr;

/**
 * A small stage with the real mascot on it: a sketch of the feed, a reel or the dark feed
 * behind, and a little tab bar it sits on (or its bubble, or the edge). Used by the studio
 * and the page's card; only the mascot moves, so the stage itself draws once.
 */
final class MascotStage extends FrameLayout {
    static final int FEED = 0, REELS = 1, DARK = 2;
    private static final String[] TAB_ICONS = {"home", "search", "create", "reels", "person"};
    private static final String[] REEL_ICONS = {"heart", "comment", "send"};
    /** The feed sketch's photo (a gradient) and the next post's avatar. */
    private static final int PHOTO_FROM = 0xFFFFC58A, PHOTO_TO = 0xFFFF7EB3, AVATAR = SystemColors.INDIGO;
    private static final PathInterpolator HOP = new PathInterpolator(0.3f, 1.3f, 0.5f, 1f);
    /** The feed sketch's photo is this far in from the stage's sides (dp). */
    static final int PHOTO_SIDE_DP = 14;
    /**
     * A pill over the stage ("Live", "Preview") sits on the photo, this far in from its top
     * and its side (dp), and this tall: it fits the page card's shorter photo too.
     */
    static final int CHIP_INSET_DP = 8, CHIP_DP = 24;
    /** As the mascot on screen: at rest its bubble tucks into the edge, this share of it showing. */
    private static final float BUBBLE_PEEK = 0.4f;
    /** As the mascot on screen in Reels: this size and this opaque (see MascotOverlay#updatePresence). */
    private static final float REELS_SCALE = 0.8f, REELS_ALPHA = 0.7f;
    /** In Reels the bubble stays above this share of the height, clear of the reel's caption. */
    private static final float REELS_BUBBLE_BOTTOM = 0.74f;
    /** In Reels at most this much of the mascot on the bar (dp) shows above it: under the seek line. */
    private static final float REELS_ABOVE_BAR_DP = 18f;
    /** The bar's tabs: the Reels one is selected on the Reels backdrop, Home on the others. */
    private static final int HOME_TAB = 0, REELS_TAB = 3;

    /** The stages on screen, to pause the ones a studio covers (see {@link #coverAll}). */
    private static final List<MascotStage> ON_WINDOW = new ArrayList<>();

    final MascotView mascot;
    private final float u;
    /** Plain fills: always set through {@link #solid}, so nothing of an earlier draw stays on it. */
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** The gradients (the photo, the reel): always set through {@link #shaded}, fully opaque. */
    private final Paint shade = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** The thin light line round its inside edge, as designed. */
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int edgeColor;
    /** The gradients, made again only when the stage's size (or the photo's tint) changes. */
    private Shader photoShader, reelShader;
    private float photoW = -1, photoBottom = -1, reelH = -1;
    private boolean photoDark;
    private float corner;
    private final RectF rect = new RectF();
    /** How many studios cover it now: while any do, its mascot is hidden and stops drawing. */
    private int covers;
    private final TextView chip, speech;
    private final Drawable[] tabIcons = new Drawable[TAB_ICONS.length];
    private final Drawable[] reelIcons = new Drawable[REEL_ICONS.length];
    private int iconColor;
    private int backdrop;
    private Mascot.Home home = Mascot.Home.BAR;
    private Mascot.Character character = Mascot.Character.MOCHI;
    private float bodyPx;
    private boolean inReels = true, followsFinger = true;
    private int laidW, laidH, laidMw, laidMh;
    private final Runnable hush;

    MascotStage(Context context, Fluid.Palette p) {
        super(context);
        this.u = context.getResources().getDisplayMetrics().density;
        setWillNotDraw(false);
        corner = 28 * u;
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), corner);
            }
        });
        setClipToOutline(true);
        setContentDescription(Tr.t("Preview of your mascot"));
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1f, 0.8f * u));
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(Math.max(1f, u));
        edgeColor = p.dark ? 0x1FFFFFFF : Color.WHITE;

        mascot = new MascotView(context);
        addView(mascot, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        chip = Fluid.text(context, "", 12, Color.WHITE, Fluid.BOLD);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(Math.round(10 * u), 0, Math.round(10 * u), 0);
        chip.setBackground(Fluid.pill(0xB8000000));
        chip.setVisibility(GONE);
        LayoutParams chipLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Math.round(CHIP_DP * u),
                Gravity.TOP | Gravity.START);
        // On the photo, as far in from its side as from the top.
        chipLp.setMarginStart(Math.round((PHOTO_SIDE_DP + CHIP_INSET_DP) * u));
        chipLp.topMargin = Math.round(CHIP_INSET_DP * u);
        addView(chip, chipLp);

        speech = Fluid.text(context, "", 13, SystemColors.INK_ON_LIGHT, Fluid.BOLD);
        speech.setPadding(Math.round(12 * u), Math.round(7 * u), Math.round(12 * u), Math.round(7 * u));
        speech.setBackground(Fluid.pill(p.dark ? 0xFFF4F4F8 : Color.WHITE));
        speech.setElevation(4 * u);
        speech.setVisibility(INVISIBLE);
        addView(speech, new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        hush = () -> speech.animate().alpha(0f).scaleX(0.9f).scaleY(0.9f).setDuration(200)
                .withEndAction(() -> speech.setVisibility(INVISIBLE)).start();
    }

    int backdrop() {
        return backdrop;
    }

    void setBackdrop(int backdrop) {
        if (this.backdrop == backdrop) return;
        this.backdrop = backdrop;
        invalidate();
        if (home != Mascot.Home.BUBBLE) {
            place(true);
            return;
        }
        // As on screen, the bubble pops over to its side (the left in Reels) rather than
        // flying across, with the mascot in it.
        place(false);
        Body body = mascot.body();
        if (body != null) body.squash(0.3f);
        mascot.wakeFrames();
    }

    /** The selected tab, where the mascot living on the bar stands: Reels on the Reels backdrop. */
    private int selectedTab() {
        return backdrop == REELS ? REELS_TAB : HOME_TAB;
    }

    /** Its size here: smaller in Reels, as on screen. */
    private float reelsScale() {
        return backdrop == REELS ? REELS_SCALE : 1f;
    }

    /** A small dark pill at the top left ("Live", "Preview"), or null for none. */
    void setChip(String text) {
        chip.setText(Tr.t(text == null ? "" : text));
        chip.setVisibility(text == null ? GONE : VISIBLE);
    }

    /** Shows the stored settings, as the mascot on screen has them. */
    void showStored() {
        setLook(MascotPatch.character(), MascotPatch.HUE.get(), MascotPatch.wear(), MascotPatch.SIZE.get(),
                MascotPatch.BOUNCE.get() / 100f, MascotPatch.CHATTINESS.get() / 100f, MascotPatch.IN_REELS.get(),
                MascotPatch.FOLLOWS_FINGER.get(),
                MascotPatch.home(), true);
    }

    void setLook(Mascot.Character character, int hue, Mascot.Wear wear, int sizeDp, float bounce,
                 float chattiness, boolean inReels, boolean followsFinger, Mascot.Home home, boolean animate) {
        this.character = character;
        boolean redraw = inReels != this.inReels;
        this.inReels = inReels;
        this.followsFinger = followsFinger;
        Body body = mascot.body();
        if (body != null) {
            body.setLook(character, hue, wear, MascotPatch.secretToday());
            body.setBounce(bounce);
            body.setChattiness(chattiness);
        }
        float px = sizeDp * u;
        if (px != bodyPx) {
            bodyPx = px;
            mascot.setBodySize(px);
            mascot.requestLayout();
        }
        boolean moved = home != this.home;
        this.home = home;
        if (moved || redraw) invalidate();
        mascot.wakeFrames();
        place(animate && moved);
    }

    void pet() {
        Body body = mascot.body();
        if (body != null) body.pet();
        mascot.wakeFrames();
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /** A happy hop, and its name in a bubble over it. */
    void sayHi(String name) {
        Body body = mascot.body();
        if (body != null) {
            body.express(Mascot.Expression.HAPPY, 1500);
            body.hop(0.3f);
        }
        mascot.wakeFrames();
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        speech.setText(Tr.f("Hi, I'm %s!", name));
        speech.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        float sw = speech.getMeasuredWidth(), sh = speech.getMeasuredHeight();
        float feetX = mascot.getX() + mascot.getPivotX(), feetY = mascot.getY() + mascot.getPivotY();
        float tall = MascotArt.bodyHeight(character, bodyPx) * mascot.getScaleY();
        float x, y;
        if (home == Mascot.Home.EDGES) {
            x = feetX - tall - sw - 8 * u;
            y = feetY - sh / 2f;
        } else {
            x = feetX - sw / 2f;
            y = feetY - tall - sh - 10 * u;
        }
        speech.setX(Math.max(10 * u, Math.min(getWidth() - sw - 10 * u, x)));
        speech.setY(Math.max(10 * u, Math.min(getHeight() - sh - 10 * u, y)));
        speech.setPivotX(Math.max(0f, Math.min(sw, feetX - speech.getX())));
        speech.setPivotY(sh);
        removeCallbacks(hush);
        speech.animate().cancel();
        speech.setVisibility(VISIBLE);
        speech.setAlpha(0f);
        speech.setScaleX(0.8f);
        speech.setScaleY(0.8f);
        speech.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(Motion.LONG).setInterpolator(HOP).start();
        postDelayed(hush, 1800);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!ON_WINDOW.contains(this)) ON_WINDOW.add(this);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(hush);
        ON_WINDOW.remove(this);
        super.onDetachedFromWindow();
    }

    /**
     * A studio ({@code over}, in a window of its own) now covers the whole screen: the stages
     * in the other windows under it (the page's card) pause until {@link #uncover}. Returns
     * what to pass to it.
     */
    static Object coverAll(View over) {
        View top = over.getRootView();
        List<MascotStage> under = new ArrayList<>();
        for (MascotStage stage : ON_WINDOW) {
            if (stage.getRootView() == top) continue;
            if (stage.covers++ == 0) stage.mascot.setVisibility(INVISIBLE);
            under.add(stage);
        }
        return under;
    }

    /** What {@link #coverAll} covered shows again (or is about to): its mascots go on. */
    static void uncover(Object covered) {
        if (!(covered instanceof List)) return;
        for (Object o : (List<?>) covered) {
            if (!(o instanceof MascotStage)) continue;
            MascotStage stage = (MascotStage) o;
            if (stage.covers > 0 && --stage.covers == 0) stage.mascot.setVisibility(VISIBLE);
        }
    }

    // Where things are, in px: the bar as on the design, 18 dp in from the sides and 15 up.

    private float barTop() {
        return getHeight() - 14.6f * u - 52.5f * u;
    }

    private float tabCenter(int index) {
        float left = 26 * u, right = getWidth() - 26 * u;
        return left + (right - left) / TAB_ICONS.length * (index + 0.5f);
    }

    private float bubbleRadius() {
        return Math.max(28 * u, bodyPx * 0.95f);
    }

    /**
     * At rest, as on screen: tucked into the right edge, only a slice of it showing. In Reels
     * it's on the left edge instead, away from the reel's buttons, and smaller.
     */
    private float bubbleX() {
        float r = bubbleRadius() * reelsScale(), peek = 2 * r * BUBBLE_PEEK;
        return backdrop == REELS ? peek - r : getWidth() - peek + r;
    }

    /**
     * Above the bar and clear of it, also on the page card's shorter stage. In Reels also
     * above {@link #REELS_BUBBLE_BOTTOM} of the height, as on screen.
     */
    private float bubbleY() {
        float r = bubbleRadius();
        float y = Math.min(getHeight() * 0.44f, barTop() - r - 10 * u);
        return backdrop == REELS ? Math.min(y, getHeight() * REELS_BUBBLE_BOTTOM - r) : y;
    }

    /**
     * How far the mascot on the bar sits down into the bar's top edge in Reels, as on screen:
     * at most {@link #REELS_ABOVE_BAR_DP} of it above the bar, never deeper than about half of
     * itself, its feet clear of the 24 dp Reels icon in the middle of a 52.5 dp bar.
     */
    private float reelsSink() {
        float tall = MascotArt.bodyHeight(character, bodyPx) * REELS_SCALE;
        float sink = tall - REELS_ABOVE_BAR_DP * u;
        return Math.max(0f, Math.min(sink, Math.min(tall * 0.45f, ((52.5f - 24f) / 2f - 3.5f) * u)));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (getWidth() == laidW && getHeight() == laidH && mascot.getWidth() == laidMw
                && mascot.getHeight() == laidMh) return;
        laidW = getWidth();
        laidH = getHeight();
        laidMw = mascot.getWidth();
        laidMh = mascot.getHeight();
        place(false);
    }

    /** Puts its feet where its home is: on the bar's first tab, in its bubble, on the edge. */
    private void place(boolean animate) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float fx = mascot.feetX(), fy = mascot.feetY();
        if (fx <= 0 && fy <= 0) {
            fx = mascot.getWidth() / 2f;
            fy = mascot.getHeight();
        }
        boolean reels = backdrop == REELS;
        // In Reels it's smaller and dimmer, or not there at all, as the mascot on screen has
        // it there (see MascotOverlay#updatePresence). It's scaled round its feet.
        float scale = reelsScale();
        float alpha = reels ? (inReels ? REELS_ALPHA : 0f) : 1f;
        float tx, ty, rotation = 0f;
        switch (home) {
            case BUBBLE:
                // In its bubble (on the left edge in Reels), the bubble scaled with it.
                tx = bubbleX();
                ty = bubbleY() + MascotArt.bodyHeight(character, bodyPx) * 0.45f * scale;
                break;
            case EDGES: {
                // Standing on the right edge, turned a quarter so its head is towards the
                // page (the feet against the edge): all of it inside the stage. Its width
                // (now up and down) stays between the top and the bar. In Reels it stays on
                // its edge too, only smaller and dimmer.
                tx = w - 3 * u;
                float half = bodyPx * 0.6f;
                ty = Math.max(half + 10 * u, Math.min(barTop() - half - 10 * u, h * 0.36f));
                rotation = -90f;
                break;
            }
            default:
                // On the selected tab; in Reels sitting down into the bar's top edge, under
                // the reel's seek line.
                tx = tabCenter(selectedTab());
                ty = barTop() + (reels ? Math.max(6 * u, 1.5f * u + reelsSink()) : 6 * u);
                break;
        }
        mascot.setPivotX(fx);
        mascot.setPivotY(fy);
        mascot.animate().cancel();
        if (animate && mascot.isLaidOut()) {
            mascot.animate().x(tx - fx).y(ty - fy).rotation(rotation).scaleX(scale).scaleY(scale).alpha(alpha)
                    .setDuration(460).setInterpolator(HOP).start();
        } else {
            mascot.setX(tx - fx);
            mascot.setY(ty - fy);
            mascot.setRotation(rotation);
            mascot.setScaleX(scale);
            mascot.setScaleY(scale);
            mascot.setAlpha(alpha);
        }
    }

    // Its eyes follow a finger on the stage, when that's on.
    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        Body body = mascot.body();
        if (!followsFinger || body == null) return false;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE: {
                float cx = mascot.getX() + mascot.getPivotX();
                float cy = mascot.getY() + mascot.getPivotY() - bodyPx * 0.5f;
                body.lookAt(clamp((e.getX() - cx) / (getWidth() * 0.5f)), clamp((e.getY() - cy) / (getHeight() * 0.5f)));
                mascot.wakeFrames();
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                body.lookAt(Float.NaN, Float.NaN);
                mascot.wakeFrames();
                return true;
            default:
                return true;
        }
    }

    private static float clamp(float v) {
        return Math.max(-1f, Math.min(1f, v));
    }

    // The backdrop: plain shapes, drawn again only when the backdrop or the home changes.

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        boolean dark = backdrop != FEED;
        if (backdrop == REELS) drawReel(canvas, w, h);
        else drawFeed(canvas, w, dark);
        drawBar(canvas, w, h, dark);
        if (home == Mascot.Home.BUBBLE) drawBubble(canvas, dark);
        // A thin light line round the inside edge, as the page's cards have, following the
        // corners it's cut to.
        edge.setColor(edgeColor);
        float in = edge.getStrokeWidth() / 2f;
        rect.set(in, in, w - in, h - in);
        canvas.drawRoundRect(rect, Math.max(0f, corner - in), Math.max(0f, corner - in), edge);
    }

    /**
     * {@link #paint} as a plain fill of {@code color}. Every fill sets it up through here: the
     * paint is shared, and an alpha, shader or shadow left on it by the last draw (the bar's
     * translucent fills) must never carry over to the next one.
     */
    private Paint solid(int color) {
        paint.setShader(null);
        paint.setColorFilter(null);
        paint.clearShadowLayer();
        paint.setColor(color);
        return paint;
    }

    /**
     * {@link #shade} with {@code shader}, fully opaque. A paint's alpha scales its shader, so
     * it's set back to opaque on every draw.
     */
    private Paint shaded(Shader shader) {
        shade.setColorFilter(null);
        shade.setColor(Color.BLACK);
        shade.setShader(shader);
        return shade;
    }

    /** Its corners' radius in dp (28 unless set), for the outline it's cut to and its edge line. */
    void setCorner(float radiusDp) {
        corner = radiusDp * u;
        invalidateOutline();
        invalidate();
    }

    /**
     * The feed, scrolled a little: the end of a photo at the top (under the chip), the next
     * post's name over the bar, and nothing under the bar. Laid out from the bar up, so it's
     * the same in the studio's stage and the page's shorter one, and nothing (a photo's edge,
     * an avatar) pokes out under or behind the bar.
     */
    private void drawFeed(Canvas canvas, float w, boolean dark) {
        canvas.drawColor(dark ? Color.BLACK : Color.WHITE);
        float bar = barTop();
        float bottom = bar - 66 * u;
        if (bottom > 20 * u) {
            rect.set(PHOTO_SIDE_DP * u, -40 * u, w - PHOTO_SIDE_DP * u, bottom);
            if (photoShader == null || photoW != w || photoBottom != bottom || photoDark != dark) {
                int a = PHOTO_FROM, b = PHOTO_TO;
                if (dark) {
                    a = dim(a);
                    b = dim(b);
                }
                photoShader = new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, a, b,
                        Shader.TileMode.CLAMP);
                photoW = w;
                photoBottom = bottom;
                photoDark = dark;
            }
            canvas.drawRoundRect(rect, 14 * u, 14 * u, shaded(photoShader));
        }
        float avatarY = bar - 42 * u;
        canvas.drawCircle(26 * u, avatarY, 12 * u, solid(AVATAR));
        rect.set(46 * u, avatarY - 4 * u, Math.min(136 * u, w - 46 * u), avatarY + 4 * u);
        canvas.drawRoundRect(rect, 4 * u, 4 * u, solid(dark ? SystemColors.GREY_DARK_RAISED : SystemColors.GREY_SEPARATOR_LIGHT));
    }

    private static int dim(int color) {
        return Color.rgb(Math.round(Color.red(color) * 0.55f), Math.round(Color.green(color) * 0.55f),
                Math.round(Color.blue(color) * 0.55f));
    }

    private void drawReel(Canvas canvas, float w, float h) {
        if (reelShader == null || reelH != h) {
            reelShader = new LinearGradient(0, 0, 0, h, new int[]{0xFF2E2A5C, 0xFF7A3E6E, 0xFFDB7D5E},
                    null, Shader.TileMode.CLAMP);
            reelH = h;
        }
        canvas.drawRect(0, 0, w, h, shaded(reelShader));
        float base = barTop() - 22 * u;
        canvas.drawCircle(26 * u, base - 22 * u, 10 * u, solid(0xCCFFFFFF));
        rect.set(42 * u, base - 26 * u, 122 * u, base - 18 * u);
        canvas.drawRoundRect(rect, 4 * u, 4 * u, solid(0xE6FFFFFF));
        rect.set(16 * u, base - 4 * u, Math.min(w - 70 * u, 190 * u), base + 3 * u);
        canvas.drawRoundRect(rect, 4 * u, 4 * u, solid(0x99FFFFFF));
        ensureIcons(Color.WHITE);
        int size = Math.round(24 * u);
        for (int k = 0; k < reelIcons.length; k++) {
            int cx = Math.round(w - 30 * u), cy = Math.round(base - 96 * u + k * 42 * u);
            reelIcons[k].setBounds(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2);
            reelIcons[k].draw(canvas);
        }
    }

    private void drawBar(Canvas canvas, float w, float h, boolean dark) {
        float top = barTop(), bottom = h - 14.6f * u, r = (bottom - top) / 2f;
        rect.set(18 * u, top, w - 18 * u, bottom);
        // As designed: light glass, or dark glass on a dark backdrop.
        Paint glass = solid(dark ? 0x8C1C1C1E : 0xB8FFFFFF);
        glass.setShadowLayer(9 * u, 0, 3 * u, dark ? 0x40000000 : 0x24000000);
        canvas.drawRoundRect(rect, r, r, glass);
        glass.clearShadowLayer();
        rim.setColor(dark ? 0x33FFFFFF : 0xB3FFFFFF);
        canvas.drawRoundRect(rect, r, r, rim);
        // The selected tab: a soft capsule round it (Home, or Reels on the Reels backdrop).
        float cell = (w - 52 * u) / TAB_ICONS.length, cx = tabCenter(selectedTab());
        rect.set(Math.max(21 * u, cx - cell / 2f - 4 * u), top + 3.3f * u,
                Math.min(w - 21 * u, cx + cell / 2f + 4 * u), bottom - 3.3f * u);
        canvas.drawRoundRect(rect, rect.height() / 2f, rect.height() / 2f, solid(dark ? 0x24FFFFFF : 0x12000000));
        ensureIcons(dark ? SystemColors.TEXT_ON_DARK : SystemColors.INK_ON_LIGHT);
        int size = Math.round(22 * u), cy = Math.round((top + bottom) / 2f);
        for (int k = 0; k < tabIcons.length; k++) {
            int x = Math.round(tabCenter(k));
            tabIcons[k].setBounds(x - size / 2, cy - size / 2, x + size / 2, cy + size / 2);
            tabIcons[k].draw(canvas);
        }
    }

    /**
     * The bubble, as on screen: in Reels smaller and dimmer with the mascot in it (or not
     * there at all with the mascot hidden in Reels).
     */
    private void drawBubble(Canvas canvas, boolean dark) {
        boolean reels = backdrop == REELS;
        if (reels && !inReels) return;
        float s = reelsScale(), a = reels ? REELS_ALPHA : 1f;
        float r = bubbleRadius() * s, x = bubbleX(), y = bubbleY();
        Paint fill = solid(fade(dark ? 0x33FFFFFF : 0x9EFFFFFF, a));
        fill.setShadowLayer(10 * u * s, 0, 4 * u * s, fade(0x2E000000, a));
        canvas.drawCircle(x, y, r, fill);
        fill.clearShadowLayer();
        rim.setShader(null);
        rim.setColorFilter(null);
        rim.setColor(fade(dark ? 0x40FFFFFF : Color.WHITE, a));
        canvas.drawCircle(x, y, r, rim);
    }

    /** {@code color} with its alpha scaled by {@code a}. */
    private static int fade(int color, float a) {
        return (Math.round(Color.alpha(color) * a) << 24) | (color & 0x00FFFFFF);
    }

    /** The line icons in {@code color}, made again only when the color changes. */
    private void ensureIcons(int color) {
        if (reelIcons[0] == null) {
            for (int k = 0; k < REEL_ICONS.length; k++) {
                reelIcons[k] = PatchIcons.line(REEL_ICONS[k], Color.WHITE, u, 24, 1.9f);
            }
        }
        if (tabIcons[0] != null && iconColor == color) return;
        iconColor = color;
        for (int k = 0; k < TAB_ICONS.length; k++) {
            tabIcons[k] = PatchIcons.line(TAB_ICONS[k], color, u, 22, 1.9f);
        }
    }
}
