package app.schweizerle.extension.beeper.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;

import app.schweizerle.extension.beeper.ChatMotion;
import app.schweizerle.extension.beeper.Landscape;
import app.schweizerle.extension.beeper.ParticleLayer;
import app.schweizerle.extension.beeper.RowGlass;

import static app.schweizerle.extension.beeper.settings.Options.*;

/**
 * The live picture of Beeper: one screen, or all of them next to each other. A tap opens what was
 * tapped, a drag plays with it and holding it shows the look before the changes. A new look spreads as a circle from where it was chosen.
 */
final class StageView extends FrameLayout implements StageGestures.Owner {
    interface Listener {
        /** A part of the shown screen was tapped. */
        void onPick(Tool tool);

        /** One of the screens in the overview was tapped. */
        void onPick(Tool.Screen screen);
    }

    private static final float UNFOLD_MS = 190f, REVEAL_MS = 620f, FOCUS_IN_MS = 150f, FOCUS_HOLD_MS = 420f, FOCUS_OUT_MS = 380f;
    private static final float FOCUS_DIM = .42f;
    private static final long FRAME_MS = 33L, DETAIL_FRAME_MS = 16L, AWAKE_MS = 4200L, REST_MS = 1600L;

    private final StageArt art;
    private final StageGestures gestures;
    private final ParticleLayer particles;
    private final RenderNode[] nodes = {new RenderNode("Studio A"), new RenderNode("Studio B")};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path circle = new Path();
    private final float dp;
    private final Listener listener;
    private Draft draft, before;
    private Tool.Screen screen;
    private int front;
    private float revealX, revealY;
    private long revealedAt, focusedAt, awakeUntil, lastFrame;
    private Tool focus;
    private boolean comparing, dropdown = true;

    StageView(Context context, Draft draft, Draft before, Tool.Screen screen, boolean night, Listener listener) {
        super(context);
        this.draft = draft;
        this.before = before;
        this.screen = screen;
        this.listener = listener;
        dp = getResources().getDisplayMetrics().density;
        art = new StageArt(night);
        gestures = new StageGestures(this, art, dp);
        // Kept as a texture, so the particles above do not compute the picture again.
        for (RenderNode node : nodes) node.setUseCompositingLayer(true, null);
        particles = new ParticleLayer(context, true);
        addView(particles, new LayoutParams(-1, -1));
        setWillNotDraw(false);
        setClipToOutline(true);
        // Everything the stage offers can be reached through the tools below it.
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        configureParticles();
    }

    // region State

    /** A value changed under the finger. The picture follows at once. */
    void update(Draft next) {
        if (VEIL.get(next) != VEIL.get(draft)) art.chat.details.hold();
        draft = next;
        configureParticles();
        wake();
    }

    /** Another look, screen or theme. It spreads from x, y given as fractions of the stage. */
    void reveal(Draft next, Tool.Screen on, float x, float y) {
        spread(x * getWidth(), y * getHeight());
        draft = next;
        screen = on;
        configureParticles();
        wake();
    }

    /** A new background in the chat opens from the profile picture, as it does in Beeper. */
    void revealFromAvatar(Draft next) {
        reveal(next, screen, ChatArt.AVATAR_X * dp / Math.max(1, getWidth()), ChatArt.AVATAR_Y * dp / Math.max(1, getHeight()));
    }

    void theme(boolean night, float x, float y) {
        spread(x * getWidth(), y * getHeight());
        art.theme(night);
        configureParticles();
        wake();
    }

    void compare(boolean on) {
        if (comparing == on) return;
        spread(getWidth() / 2f, getHeight() / 2f);
        comparing = on;
        configureParticles();
        wake();
    }

    boolean isComparing() {
        return comparing;
    }

    /** Sets the scene for a part, or for the whole screen with null. An open dropdown would cover the tiles. */
    void prepare(Tool tool) {
        dropdown = tool != Tool.TILES;
        // Android 12L has no shader for the drops. Beeper's own elements stay there.
        boolean detailed = tool == Tool.DETAILS && Build.VERSION.SDK_INT >= 33;
        if (detailed && !art.chat.detailed) art.chat.details.open();
        art.chat.detailed = detailed;
        invalidate();
    }

    /** Dims everything except the part a tool changes, for a moment. */
    void focus(Tool tool) {
        focus = tool == null || art.area(tool, draft, getWidth() / dp, getHeight() / dp) == null ? null : tool;
        focusedAt = SystemClock.uptimeMillis();
        if (tool == Tool.MOMENTS) art.chat.dawnAt = focusedAt;
        invalidate();
    }

    /** A wave through the chat, to show how lively the effects are. */
    void ripple() {
        if (ChatMotion.WAVES_OFF.equals(WAVES.get(draft))) return;
        art.motion.drop(OverviewArt.WIDTH / 2, OverviewArt.HEIGHT * .4f, 1f);
        invalidate();
    }

    private void spread(float x, float y) {
        if (Landscape.motion(true) && nodes[front].hasDisplayList()) {
            front = 1 - front;
            revealX = x;
            revealY = y;
            revealedAt = SystemClock.uptimeMillis();
        }
    }

    private Draft shown() {
        return comparing ? before : draft;
    }

    private void configureParticles() {
        Draft d = shown();
        boolean link = LINK_FINISH.get(d);
        particles.configure(INBOX_FINISH.get(d), (link ? INBOX_FINISH : HEADER_FINISH).get(d),
                INBOX_DETAIL.get(d), (link ? INBOX_DETAIL : HEADER_DETAIL).get(d),
                DENSITY.get(d), FORCE.get(d), art.base);
        particles.show(screen == Tool.Screen.INBOX && StageArt.seeThrough(d) && PARTICLES.get(d));
    }

    private void wake() {
        awakeUntil = SystemClock.uptimeMillis() + AWAKE_MS;
        invalidate();
    }

    // endregion
    // region Drawing

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        art.motion.begin(true);
        wake();
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) wake();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (getWidth() == 0 || getHeight() == 0) return;
        art.redraw = this::postInvalidate;
        long now = SystemClock.uptimeMillis();
        boolean unfolding = unfold(now), drifts = advance(now);
        if (canvas.isHardwareAccelerated()) drawNodes(canvas, now);
        else {
            canvas.save();
            canvas.scale(dp, dp);
            art.draw(canvas, shown(), screen, getWidth() / dp, getHeight() / dp, false);
            canvas.restore();
        }
        boolean focusing = drawFocus(canvas, now);
        boolean chat = screen == Tool.Screen.CHAT || screen == Tool.Screen.LOOKS;
        if (now - revealedAt < REVEAL_MS || focusing || unfolding || gestures.isMoving()
                || chat && (art.motion.lively() || art.chat.isBusy())) {
            postInvalidateOnAnimation();
        } else if (isShown() && hasWindowFocus() && (drifts || chat && art.chat.detailed && Landscape.motion(true))) {
            postInvalidateDelayed(chat && art.chat.detailed ? DETAIL_FRAME_MS : FRAME_MS);
        }
    }

    /** Opens or closes the dropdown on the menu screen. True while it moves. */
    private boolean unfold(long now) {
        float goal = dropdown ? 1 : 0, step = Math.min(64, now - lastFrame) / UNFOLD_MS;
        if (!Landscape.motion(true)) step = 1;
        art.menus.open += Math.max(-step, Math.min(step, goal - art.menus.open));
        return art.menus.open != goal;
    }

    /** Moves the inbox scene like Beeper does: after a touch it drifts on and comes to rest. */
    private boolean advance(long now) {
        long passed = Math.min(64, now - lastFrame);
        lastFrame = now;
        // Of the three screens in the overview only the chat moves.
        Tool.Screen moving = screen == Tool.Screen.LOOKS ? Tool.Screen.CHAT : screen;
        if (!Landscape.motion(true) || StageArt.scene(shown(), moving) == null) return false;
        if (moving == Tool.Screen.CHAT) return DRIFT.get(shown());
        float speed = Math.max(0, Math.min(1, (awakeUntil - now) / (float) REST_MS));
        art.inboxClock += Math.round(passed * speed);
        return speed > 0;
    }

    private void drawNodes(Canvas canvas, long now) {
        RenderNode node = nodes[front];
        node.setPosition(0, 0, getWidth(), getHeight());
        Canvas recording = node.beginRecording();
        try {
            recording.scale(dp, dp);
            art.draw(recording, shown(), screen, getWidth() / dp, getHeight() / dp, true);
        } finally {
            node.endRecording();
        }
        float t = Math.min(1, (now - revealedAt) / REVEAL_MS);
        RenderNode old = nodes[1 - front];
        if (t >= 1 || !old.hasDisplayList()) {
            canvas.drawRenderNode(node);
            return;
        }
        float eased = 1 - (1 - t) * (1 - t) * (1 - t);
        float far = (float) Math.hypot(Math.max(revealX, getWidth() - revealX), Math.max(revealY, getHeight() - revealY));
        canvas.drawRenderNode(old);
        circle.rewind();
        circle.addCircle(revealX, revealY, far * eased, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(circle);
        canvas.drawRenderNode(node);
        canvas.restore();
        // A thin edge of light rides on the circle and fades as it grows.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f * dp);
        paint.setColor(RowGlass.blend(art.primary, 0xffffffff, .5f));
        paint.setAlpha(Math.round(150 * (1 - t)));
        canvas.drawCircle(revealX, revealY, far * eased, paint);
    }

    private boolean drawFocus(Canvas canvas, long now) {
        if (focus == null) return false;
        float t = now - focusedAt;
        float level = t < FOCUS_IN_MS ? t / FOCUS_IN_MS : t < FOCUS_IN_MS + FOCUS_HOLD_MS ? 1
                : 1 - (t - FOCUS_IN_MS - FOCUS_HOLD_MS) / FOCUS_OUT_MS;
        RectF area = level <= 0 ? null : art.area(focus, draft, getWidth() / dp, getHeight() / dp);
        if (area == null) {
            focus = null;
            return false;
        }
        area.set(area.left * dp + dp, area.top * dp + dp, area.right * dp - dp, area.bottom * dp - dp);
        float r = 16 * dp;
        circle.rewind();
        circle.setFillType(Path.FillType.EVEN_ODD);
        circle.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
        circle.addRoundRect(area, r, r, Path.Direction.CW);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(art.dark ? 0xff000000 : 0xff1a2430);
        paint.setAlpha(Math.round(255 * FOCUS_DIM * level));
        canvas.drawPath(circle, paint);
        circle.setFillType(Path.FillType.WINDING);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.6f * dp);
        paint.setColor(art.primary);
        paint.setAlpha(Math.round(255 * level));
        canvas.drawRoundRect(area, r, r, paint);
        return true;
    }

    // endregion
    // region Touch

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        awakeUntil = SystemClock.uptimeMillis() + AWAKE_MS;
        if (particles.getVisibility() == VISIBLE) particles.motion(event);
        gestures.touch(event, draft, screen);
        invalidate();
        return true;
    }

    @Override
    public void tapped(float x, float y) {
        performClick();
        if (screen == Tool.Screen.LOOKS) {
            Tool.Screen tapped = OverviewArt.at(x / dp, y / dp, getWidth() / dp, getHeight() / dp);
            if (tapped != null) listener.onPick(tapped);
            return;
        }
        if (screen == Tool.Screen.CHAT && art.chat.detailed && art.chat.details.tap(x / dp, y / dp)) {
            performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
            return;
        }
        Tool tool = art.at(screen, draft, x / dp, y / dp, getWidth() / dp, getHeight() / dp);
        if (tool == Tool.CHAT_SCENE && ChatMotion.WAVES_TOUCH.equals(WAVES.get(draft))) {
            art.motion.drop(x / dp, y / dp, 1f);
        }
        if (tool != null) listener.onPick(tool);
    }

    @Override
    public void held(boolean holding) {
        if (holding && draft.data.equals(before.data)) return;
        if (holding) performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        compare(holding);
    }

    @Override
    public StageView view() {
        return this;
    }

    int slop() {
        return ViewConfiguration.get(getContext()).getScaledTouchSlop();
    }

    // endregion
}
