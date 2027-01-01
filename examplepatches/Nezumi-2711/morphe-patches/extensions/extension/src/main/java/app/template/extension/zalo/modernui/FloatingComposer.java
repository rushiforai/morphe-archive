package app.template.extension.zalo.modernui;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.richtext.RichTextToolbar;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The floating look of the Modern UI chat composer: the message field and its buttons in one glass pill, the
 * gallery / Send button in a glass circle beside it, the reply strip as a glass card above, the formatting row as
 * a glass block below, and the messages scrolling behind them.
 *
 * <p>Zalo's views keep their places and keep working; they only lose their backgrounds, and margins and paddings
 * move their parts into the blocks ({@link #beforeMeasure}, before every measure of the input bar). The one view
 * that changes parents is the sticker button, from the left group into the input row, at the pill's right end.
 * All the glass is in one layer of ours, a child of {@code ChatFrameLayout} above the message list and below the
 * input bar and the reply strip, which follows Zalo's views before every frame.
 *
 * <p>Whether a chat floats is decided once, when its input bar is first attached. The mini chat (its window is not
 * an Activity) keeps the flat composer, like the header. On any failure everything is put back.
 */
public final class FloatingComposer implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
    private static final String TAG = "FloatingComposer";
    private static final String CHAT_FRAME = "com.zing.zalo.ui.chat.ChatFrameLayout";
    /** The bar's key for its composer. */
    private static final int TAG_KEY = 0x7E4E5A31;
    /** ChatInputBar's input modes: 0 buttons, 1 Send, 2 close (sticker search), 3 dictation. */
    private static final int MODE_DICTATION = 3;
    private static final int TOOLBAR_ROW_DP = 40;
    private static final float TOOLBAR_RADIUS_DP = 16f;
    /** The message field's hint; Zalo's is made for white and black and is faint on the glass. */
    private static final int HINT_LIGHT = 0xFF626975;
    private static final int HINT_DARK = 0xFFA3A9B1;

    private final ViewGroup bar;
    private final List<Runnable> undo = new ArrayList<>();
    /** Views whose background or margins are already on {@link #undo}. */
    private final Map<View, Boolean> cleared = new WeakHashMap<>();
    private final ComposerGeometry.Box cardRest = new ComposerGeometry.Box();
    private final ReplyMotion motion = new ReplyMotion();
    private final RectF one = new RectF();
    private final RectF two = new RectF();

    private boolean installed;
    private boolean dead;
    private ModernChat.Look look;
    private ViewGroup frame;
    private int attachmentId;
    private View list;
    private TextView input;
    private FrameLayout row;
    private LinearLayout left;
    private LinearLayout functions;
    private View sticker;
    private View send;
    private View close;
    private ViewGroup styledToolbar;

    private Layer layer;
    private Underlay underlay;
    private View scrim;
    private String scrimFor;
    private LiquidGlassView glass;
    private LiquidGlassView circle;
    /** Under the formatting row. */
    private LiquidGlassView tray;
    private ListBleed bleed;
    /** The chat has a theme or wallpaper behind it; the glass is made for that, see {@link HeaderSurface}. */
    private boolean themed;
    private ViewTreeObserver observer;

    private boolean seenCard;
    private boolean hasRest;
    /** The card's resting height, and its bottom relative to the pill's top. */
    private float restHeight;
    private float restBottom;
    private boolean touching;
    private long lastFrame;
    private boolean pressed;

    private FloatingComposer(ViewGroup bar) {
        this.bar = bar;
    }

    /** From {@link ModernComposer#style}, in the input bar's constructor, before it has a parent. */
    static void attach(ViewGroup bar) {
        bar.addOnAttachStateChangeListener(new FloatingComposer(bar));
    }

    /** Patch-called at the start of {@code ChatInputBar.onMeasure}; {@code mode} is the bar's input mode. */
    public static void beforeMeasure(ViewGroup bar, int mode) {
        Object composer = bar.getTag(TAG_KEY);
        if (!(composer instanceof FloatingComposer)) return;
        FloatingComposer self = (FloatingComposer) composer;
        try {
            self.arrange(mode);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "arranging the composer failed, keeping the stock one", failure);
            self.dead = true;
            bar.post(self::remove);
        }
    }

    /** Whether {@code bar} is laid out floating now. */
    public static boolean isFloating(View bar) {
        return bar.getTag(TAG_KEY) instanceof FloatingComposer;
    }

    // ==================== on and off ====================

    @Override
    public void onViewAttachedToWindow(View view) {
        // Nothing else here: the parent may be walking its children to attach them, so none can be added to it.
        if (!dead) watch();
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        unwatch();
        try {
            if (!installed) return;
            motion.settle(motion.isOpen());
            lastFrame = 0;
            View attachment = attachment();
            if (attachment != null) attachment.setAlpha(1f);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "detaching the floating composer failed", failure);
        }
    }

    private void install() {
        Context context = bar.getContext();
        if (!(bar.getParent() instanceof ViewGroup) || !CHAT_FRAME.equals(bar.getParent().getClass().getName())
                || !(((ViewGroup) bar.getParent()).getContext() instanceof Activity)
                || !NezumiPrefs.bool(context, NezumiPrefs.FLOATING_CHAT_COMPOSER, true)) {
            dead = true;
            return;
        }
        look = ModernChat.look(context);
        frame = (ViewGroup) bar.getParent();
        attachmentId = id(frame, "chat_attachment_container_view");
        View found = find(bar, "chatinput_text");
        input = found instanceof TextView ? (TextView) found : null;
        row = input != null && input.getParent() instanceof FrameLayout && input.getParent().getParent() == bar
            ? (FrameLayout) input.getParent() : null;
        send = find(bar, "new_chat_input_btn_chat_send");
        close = find(bar, "new_chat_input_btn_close_media_search");
        sticker = find(bar, "new_chat_input_btn_chat_emoji");
        if (row != null) {
            for (int index = 0; index < row.getChildCount(); index++) {
                View child = row.getChildAt(index);
                if (!(child instanceof LinearLayout) || !(child.getLayoutParams() instanceof FrameLayout.LayoutParams)) continue;
                int gravity = ((FrameLayout.LayoutParams) child.getLayoutParams()).gravity;
                if ((gravity & Gravity.HORIZONTAL_GRAVITY_MASK) == Gravity.RIGHT) functions = (LinearLayout) child;
                else left = (LinearLayout) child;
            }
        }
        list = find(frame, "chatlinelist");
        if (!look.enabled || row == null || left == null || functions == null || send == null || send.getParent() != row
                || !(list instanceof ViewGroup) || list.getParent() != frame) {
            if (look.enabled) NezumiLog.w(Patch.MODERN_UI, TAG, "composer not laid out as expected, keeping the stock one");
            dead = true;
            return;
        }
        // Set before anything changes, so that a failure from here on is undone.
        installed = true;
        bar.setTag(TAG_KEY, this);
        bleed = ListBleed.of(frame, list);
        saveRowPadding();
        moveSticker();
        centreSend();
        ColorStateList hint = input.getHintTextColors();
        undo.add(() -> input.setHintTextColor(hint));
        clearBackground(input);
        addLayer(context);
        bar.requestLayout();
    }

    private void saveRowPadding() {
        int l = row.getPaddingLeft(), t = row.getPaddingTop(), r = row.getPaddingRight(), b = row.getPaddingBottom();
        undo.add(() -> row.setPadding(l, t, r, b));
    }

    /** Out of the left group, whose width Zalo then computes without it, to the pill's right end. */
    private void moveSticker() {
        if (sticker == null || sticker.getParent() != left) return;
        ViewGroup.LayoutParams old = sticker.getLayoutParams();
        int index = left.indexOfChild(sticker);
        left.removeView(sticker);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(old.width, old.height, Gravity.BOTTOM | Gravity.RIGHT);
        params.rightMargin = dp(ComposerGeometry.STICKER_MARGIN_END);
        row.addView(sticker, params);
        undo.add(() -> {
            row.removeView(sticker);
            sticker.setTranslationX(0f);
            left.addView(sticker, Math.min(index, left.getChildCount()), old);
        });
    }

    /** Scrolls the arrow inside the button, which itself stays on the circle. */
    private void centreSend() {
        int old = send.getScrollX();
        send.setScrollX(old - Math.round(ComposerGeometry.SEND_SHIFT * bar.getResources().getDisplayMetrics().density));
        undo.add(() -> send.setScrollX(old));
    }

    private void addLayer(Context context) {
        underlay = new Underlay(context);
        frame.addView(underlay, 0, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        themed = !(ModernChat.chatBackground(frame) instanceof ColorDrawable);
        layer = new Layer(context);
        layer.setClipChildren(false);
        layer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        scrim = new View(context);
        glass = HeaderSurface.create(context, look, frame, list, themed, false);
        circle = HeaderSurface.create(context, look, frame, list, themed, false);
        circle.setCornerRadius(dp(ComposerGeometry.PILL_RADIUS));
        tray = HeaderSurface.create(context, look, frame, list, themed, false);
        tray.setCornerRadius(dp(TOOLBAR_RADIUS_DP));
        layer.addView(scrim);
        layer.addView(glass);
        layer.addView(circle);
        layer.addView(tray);
        scrim.setVisibility(View.INVISIBLE);
        glass.setVisibility(View.INVISIBLE);
        circle.setVisibility(View.INVISIBLE);
        tray.setVisibility(View.INVISIBLE);
        frame.addView(layer, frame.indexOfChild(bar), new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** Puts back what this class changed. */
    private void remove() {
        dead = true;
        if (!installed) return;
        installed = false;
        unwatch();
        bar.setTag(TAG_KEY, null);
        try {
            if (layer != null) frame.removeView(layer);
            if (underlay != null) frame.removeView(underlay);
            if (bleed != null) bleed.bottom(0);
            View attachment = attachment();
            if (attachment != null) {
                attachment.setAlpha(1f);
                attachment.setPadding(0, 0, 0, 0);
            }
            for (int index = undo.size() - 1; index >= 0; index--) undo.get(index).run();
            undo.clear();
            for (int index = 0; index < functions.getChildCount(); index++) margins(functions.getChildAt(index), 0, 0, 0, 0);
            width(functions, sum(functions));
            width(left, sum(left));
            margins(input, left.getLayoutParams().width, 0, functions.getLayoutParams().width, 0);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "restoring the stock composer failed", failure);
        }
    }

    // ==================== before each measure ====================

    /** Absolute values only, so that running again changes nothing. */
    private void arrange(int mode) {
        ViewGroup toolbar = toolbar();
        float opened = 0f;
        if (toolbar != null && toolbar.getVisibility() != View.GONE) {
            opened = ComposerGeometry.clamp(toolbar.getLayoutParams().height / (float) dp(TOOLBAR_ROW_DP), 0f, 1f);
        }
        padding(row, dp(ComposerGeometry.ROW_PAD_START), dp(ComposerGeometry.ROW_PAD_VERTICAL), dp(ComposerGeometry.ROW_PAD_END),
            dp(ComposerGeometry.ROW_PAD_VERTICAL + ComposerGeometry.GAP * opened));
        int edge = dp(ComposerGeometry.EDGE);
        int gap = dp(ComposerGeometry.GAP);
        // The formatting row hangs at the bar's bottom, GAP under the pill and GAP above what is below.
        if (toolbar != null) margins(toolbar, edge, 0, edge, dp(ComposerGeometry.GAP * opened));
        for (int index = 0; index < bar.getChildCount(); index++) {
            View panel = bar.getChildAt(index);
            if (isPanel(panel, toolbar)) margins(panel, edge, gap, edge, gap);
        }

        float density = bar.getResources().getDisplayMetrics().density;
        int slot = sticker != null && sticker.getVisibility() != View.GONE ? sticker.getLayoutParams().width : 0;
        View last = lastShown(functions);
        for (int index = 0; index < functions.getChildCount(); index++) {
            View button = functions.getChildAt(index);
            margins(button, button == last ? dp(ComposerGeometry.circleMargin(slot / density)) : 0, 0, 0, 0);
        }
        int functionsWidth = sum(functions);
        width(functions, functionsWidth);
        int leftWidth = sum(left);
        width(left, leftWidth);
        if (mode != MODE_DICTATION) {
            margins(input, leftWidth, 0, dp(ComposerGeometry.inputMarginEnd(mode, functionsWidth / density, slot / density)), 0);
        }
        // Zalo hides the left group for dictation, and the sticker button is no longer in it. Moved off screen rather
        // than hidden: Zalo reads its visibility to decide what the left group does.
        if (sticker != null && sticker.getParent() == row) {
            float away = mode == MODE_DICTATION ? bar.getResources().getDisplayMetrics().widthPixels : 0f;
            if (sticker.getTranslationX() != away) sticker.setTranslationX(away);
        }
        textInsets(leftWidth > 0 ? ComposerGeometry.TEXT_INSET_BESIDE_BUTTON : ComposerGeometry.TEXT_INSET);
    }

    /** {@link ModernComposer}'s spacers: less room beside a button than beside the pill's rounded end. */
    private void textInsets(float start) {
        Drawable[] drawables = input.getCompoundDrawables();
        if (!(drawables[0] instanceof ColorDrawable) || !(drawables[2] instanceof ColorDrawable)) return;
        int startWidth = dp(start);
        int endWidth = dp(ComposerGeometry.TEXT_INSET_BESIDE_BUTTON);
        if (drawables[0].getBounds().width() == startWidth && drawables[2].getBounds().width() == endWidth) return;
        input.setCompoundDrawables(ModernComposer.spacer(startWidth), drawables[1], ModernComposer.spacer(endWidth), drawables[3]);
    }

    // ==================== before each frame ====================

    private void watch() {
        ViewTreeObserver current = bar.getViewTreeObserver();
        if (observer == current || !current.isAlive()) return;
        unwatch();
        current.addOnPreDrawListener(this);
        observer = current;
    }

    private void unwatch() {
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
        observer = null;
    }

    @Override
    public boolean onPreDraw() {
        try {
            if (!installed) {
                if (!dead) install();
                if (dead) {
                    unwatch();
                    return true;
                }
                // Not this frame: measure it floating first.
                return false;
            }
            sync();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.MODERN_UI, TAG, "floating composer failed, keeping the stock one", failure);
            dead = true;
            bar.post(this::remove);
            unwatch();
        }
        return true;
    }

    /** Follows Zalo's views; changes a view only when it is not as it should be. */
    private void sync() {
        View attachment = attachment();
        keepOrder(attachment);
        styleViews(attachment);
        boolean shown = bar.getParent() == frame && bar.getVisibility() == View.VISIBLE && bar.getHeight() > 0;
        show(layer, shown);
        show(underlay, shown);
        if (!shown) {
            bleed.bottom(0);
            if (attachment != null) attachment.setAlpha(1f);
            return;
        }
        float density = bar.getResources().getDisplayMetrics().density;
        float width = frame.getWidth() / density;
        boolean typing = row.getVisibility() == View.VISIBLE;
        boolean beside = typing && occupied();
        ComposerGeometry.Box pill = null;
        if (typing) {
            float top = bar.getY() + row.getY();
            pill = ComposerGeometry.pill(width, (top + row.getPaddingTop()) / density,
                (top + row.getHeight() - row.getPaddingBottom()) / density, beside);
        } else {
            View panel = shownPanel();
            if (panel != null) {
                float x = bar.getX() + panel.getX();
                float y = bar.getY() + panel.getY();
                pill = new ComposerGeometry.Box(x / density, y / density, (x + panel.getWidth()) / density,
                    (y + panel.getHeight()) / density, ComposerGeometry.PILL_RADIUS);
            }
        }

        Drawable background = ModernChat.chatBackground(frame);
        material(!(background instanceof ColorDrawable));
        underlay.follow(background, bar.getPaddingBottom());
        ComposerGeometry.Box card = moveCard(attachment, pill, width, density);
        ComposerGeometry.Box body = pill;
        if (pill != null && !motion.atRest()) body = ComposerGeometry.squashed(pill, motion.squash.value);
        placeGlass(body, card, density);

        if (beside && pill != null) {
            ComposerGeometry.Box round = ComposerGeometry.circle(width, pill);
            layer.place(circle, Math.round(round.left * density), Math.round(round.top * density),
                Math.round(round.right * density), Math.round(round.bottom * density));
        }
        show(circle, beside && pill != null);
        press(beside);
        placeTray();

        show(scrim, pill != null);
        if (pill != null) {
            float top = card == null ? pill.top : Math.min(pill.top, card.top);
            layer.place(scrim, 0, (int) ((top - 2f) * density), frame.getWidth(), Math.round(bar.getY()) + bar.getHeight());
            fade();
        }
        bleed.bottom(frame.getHeight() - list.getBottom());
    }

    /** The reply card's place now, or null when there is none; steps its springs. */
    private ComposerGeometry.Box moveCard(View attachment, ComposerGeometry.Box pill, float width, float density) {
        boolean open = attachment != null && attachment.getVisibility() == View.VISIBLE && attachment.getHeight() > 0;
        if (open && pill != null) {
            restHeight = attachment.getHeight() / density;
            restBottom = (attachment.getY() + attachment.getHeight()) / density - pill.top;
            // Zalo puts other strips (quick replies) between the two at times: no neck across them.
            touching = Math.abs(attachment.getY() + attachment.getHeight() - bar.getY()) <= 1.5f;
            hasRest = true;
        }
        if (!seenCard) {
            seenCard = true;
            motion.settle(open);
        } else if (open != motion.isOpen()) {
            if (HeaderMenu.animationsOn(bar.getContext())) motion.setOpen(open);
            else motion.settle(open);
        }
        if (!motion.atRest()) {
            long now = AnimationUtils.currentAnimationTimeMillis();
            if (lastFrame != 0 && now > lastFrame) motion.step(Math.min(0.04f, (now - lastFrame) / 1000f));
            lastFrame = now;
        }
        boolean moving = !motion.atRest();
        if (moving) layer.postInvalidateOnAnimation();
        else lastFrame = 0;
        if (attachment != null) {
            float alpha = moving && motion.isOpen() ? motion.contentAlpha() : 1f;
            if (attachment.getAlpha() != alpha) attachment.setAlpha(alpha);
        }
        if (pill == null || !hasRest || !moving && !motion.isOpen()) return null;
        cardRest.set(ComposerGeometry.EDGE, pill.top + restBottom - restHeight, width - ComposerGeometry.EDGE,
            pill.top + restBottom, ComposerGeometry.CARD_RADIUS);
        return moving ? ComposerGeometry.card(pill, cardRest, motion.rise.value, motion.wide.value) : cardRest;
    }

    /** One glass view over the pill and the card, drawn as their two shapes. */
    private void placeGlass(ComposerGeometry.Box pill, ComposerGeometry.Box card, float density) {
        show(glass, pill != null);
        if (pill == null) return;
        float progress = motion.rise.value;
        // Still inside the pill: the pill alone.
        if (card != null && !motion.atRest() && card.top >= pill.top - 0.01f && progress < 0.02f) card = null;
        float gap = ComposerGeometry.gapAt(progress);
        float neck = card == null || motion.atRest() || !touching ? 0f
            : ComposerGeometry.neck(ReplyMotion.NECK_STRENGTH, progress, gap);
        float margin = neck > 0f ? neck / 4f + 3f : 0f;
        int l = (int) Math.floor((Math.min(pill.left, card == null ? pill.left : card.left) - margin) * density);
        int t = (int) Math.floor((Math.min(pill.top, card == null ? pill.top : card.top) - margin) * density);
        int r = (int) Math.ceil((Math.max(pill.right, card == null ? pill.right : card.right) + margin) * density);
        int b = (int) Math.ceil((Math.max(pill.bottom, card == null ? pill.bottom : card.bottom) + margin) * density);
        layer.place(glass, l, t, r, b);
        one.set(pill.left * density - l, pill.top * density - t, pill.right * density - l, pill.bottom * density - t);
        if (card != null) {
            two.set(card.left * density - l, card.top * density - t, card.right * density - l, card.bottom * density - t);
        }
        glass.setShapes(one, pill.radius * density, card == null ? null : two, card == null ? 0f : card.radius * density);
        if (neck > 0f) {
            glass.setNeck(neck * density, ComposerGeometry.neckCenter(pill, card) * density - l,
                ComposerGeometry.neckHalfWidth(pill, card) * density, ComposerGeometry.taper(gap));
        } else {
            glass.setNeck(0f, 0f, 0f, 0f);
        }
        float sweep = motion.sweepProgress();
        if (card != null && sweep >= 0f) {
            float light = (float) Math.sin(Math.PI * sweep);
            float x = ComposerGeometry.lerp(card.left - 90f, card.right + 90f, ComposerGeometry.smooth(sweep));
            float fill = light * (!look.dark ? 0.3f : themed ? 0.17f : 0.11f);
            float edge = light * (!look.dark ? 0.9f : themed ? 0.85f : 0.65f);
            glass.setSweep((x - 46f) * density - l, card.top * density - t, (x + 46f) * density - l,
                (card.top + 34f) * density - t, (card.top - 6f) * density - t, (card.bottom + 6f) * density - t, fill, edge);
        } else {
            glass.setSweep(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f);
        }
        glass.setSpecularBoost(motion.motion());
    }

    /** The formatting row's glass, which grows and fades with the row. */
    private void placeTray() {
        ViewGroup toolbar = toolbar();
        boolean shown = toolbar != null && toolbar.getVisibility() == View.VISIBLE && toolbar.getHeight() > 0;
        if (shown) {
            int left = Math.round(bar.getX() + toolbar.getX());
            int top = Math.round(bar.getY() + toolbar.getY());
            layer.place(tray, left, top, left + toolbar.getWidth(), top + toolbar.getHeight());
            if (tray.getAlpha() != toolbar.getAlpha()) tray.setAlpha(toolbar.getAlpha());
        }
        show(tray, shown);
    }

    private void material(boolean wanted) {
        if (themed == wanted) return;
        themed = wanted;
        for (LiquidGlassView part : new LiquidGlassView[] { glass, circle, tray }) {
            HeaderSurface.style(part, bar.getContext(), look, themed, false);
        }
    }

    /** The mirror of the header's fade: dark over a chat theme or wallpaper. */
    private void fade() {
        String wanted = themed + "/" + look.headerSurface;
        if (wanted.equals(scrimFor)) return;
        scrimFor = wanted;
        int surface = look.headerSurface & 0x00FFFFFF;
        scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP,
            themed ? new int[] { 0x99000000, 0x4D000000, 0 }
                : new int[] { 0xFF000000 | surface, 0xBC000000 | surface, surface }));
    }

    /** The circle gives while its button is held, like the header's blocks; Zalo's buttons get no listeners. */
    private void press(boolean beside) {
        View last = lastShown(functions);
        boolean held = beside && (held(send) || held(close) || functions.getVisibility() == View.VISIBLE && held(last));
        if (held == pressed) return;
        pressed = held;
        circle.animate().scaleX(held ? 0.88f : 1f).scaleY(held ? 0.88f : 1f).setDuration(held ? 90L : 380L)
            .setInterpolator(held ? null : new OvershootInterpolator(3f)).start();
    }

    private static boolean held(View button) {
        return button != null && button.getVisibility() == View.VISIBLE && button.isPressed();
    }

    /** Whether the circle has a button on it. */
    private boolean occupied() {
        // Not VISIBLE: Zalo keeps the incoming button INVISIBLE for the length of its transition.
        return send.getVisibility() != View.GONE || close != null && close.getVisibility() != View.GONE
            || functions.getVisibility() != View.GONE && lastShown(functions) != null;
    }

    // ==================== Zalo's views ====================

    /** Our layer stays below the input bar and the reply strip, which Zalo adds later. */
    private void keepOrder(View attachment) {
        int index = frame.indexOfChild(layer);
        int lowest = frame.indexOfChild(bar);
        if (attachment != null) lowest = Math.min(lowest, frame.indexOfChild(attachment));
        if (index < 0 || lowest < 0 || index < lowest) return;
        ViewGroup.LayoutParams params = layer.getLayoutParams();
        frame.removeViewAt(index);
        frame.addView(layer, lowest, params);
    }

    private void styleViews(View attachment) {
        clearBackground(bar);
        int hint = look.dark ? HINT_DARK : HINT_LIGHT;
        if (input.getCurrentHintTextColor() != hint) input.setHintTextColor(hint);
        ViewGroup toolbar = toolbar();
        for (int index = 0; index < bar.getChildCount(); index++) {
            View child = bar.getChildAt(index);
            // Zalo's separator lines and the panels that take the input row's place.
            if (child.getClass() == View.class || isPanel(child, toolbar)) clearBackground(child);
            // Also here: Read-only chats adds its line during a measure, after beforeMeasure has run.
            if (isPanel(child, toolbar)) {
                margins(child, dp(ComposerGeometry.EDGE), dp(ComposerGeometry.GAP), dp(ComposerGeometry.EDGE),
                    dp(ComposerGeometry.GAP));
            }
        }
        if (toolbar != null && toolbar != styledToolbar) styleToolbar(toolbar);
        if (!(attachment instanceof ViewGroup)) return;
        clearBackground(attachment);
        int side = dp(ComposerGeometry.EDGE);
        padding(attachment, side, 0, side, 0);
        ViewGroup strip = (ViewGroup) attachment;
        for (int index = 0; index < strip.getChildCount(); index++) {
            View item = strip.getChildAt(index);
            if (item.getBackground() != null) item.setBackground(null);
            if (!(item instanceof ViewGroup)) continue;
            ViewGroup parts = (ViewGroup) item;
            for (int part = 0; part < parts.getChildCount(); part++) {
                View line = parts.getChildAt(part);
                if (line.getClass() == View.class && line.getLayoutParams().height == 1 && line.getBackground() != null) {
                    line.setBackground(null);
                }
            }
        }
    }

    /** The formatting row without its own surface, its buttons clipped to the {@link #tray}'s corners. */
    private void styleToolbar(ViewGroup toolbar) {
        styledToolbar = toolbar;
        GradientDrawable surface = new GradientDrawable();
        // Only the outline to clip to.
        surface.setColor(0);
        surface.setCornerRadius(dp(TOOLBAR_RADIUS_DP));
        Drawable old = toolbar.getBackground();
        toolbar.setBackground(surface);
        toolbar.setClipToOutline(true);
        View line = toolbar.findViewWithTag(RichTextToolbar.TOP_LINE_TAG);
        int visibility = line == null ? View.VISIBLE : line.getVisibility();
        if (line != null) line.setVisibility(View.GONE);
        undo.add(() -> {
            toolbar.setBackground(old);
            toolbar.setClipToOutline(false);
            if (line != null) line.setVisibility(visibility);
            margins(toolbar, 0, 0, 0, 0);
        });
    }

    private void clearBackground(View view) {
        Drawable old = view.getBackground();
        if (old == null) return;
        int l = view.getPaddingLeft(), t = view.getPaddingTop(), r = view.getPaddingRight(), b = view.getPaddingBottom();
        view.setBackground(null);
        view.setPadding(l, t, r, b);
        if (cleared.put(view, true) != null) return;
        boolean panel = view != bar && view.getParent() == bar && view instanceof ViewGroup;
        undo.add(() -> {
            int left = view.getPaddingLeft(), top = view.getPaddingTop(), right = view.getPaddingRight(), bottom = view.getPaddingBottom();
            view.setBackground(old);
            view.setPadding(left, top, right, bottom);
            if (panel) margins(view, 0, 0, 0, 0);
        });
    }

    private View attachment() {
        for (int index = frame.getChildCount() - 1; attachmentId != 0 && index >= 0; index--) {
            if (frame.getChildAt(index).getId() == attachmentId) return frame.getChildAt(index);
        }
        return null;
    }

    /** Rich text formatting's row under the input row, known by its top line. */
    private ViewGroup toolbar() {
        for (int index = bar.getChildCount() - 1; index >= 0; index--) {
            View child = bar.getChildAt(index);
            if (!(child instanceof ViewGroup) || child == row) continue;
            ViewGroup group = (ViewGroup) child;
            for (int part = 0; part < group.getChildCount(); part++) {
                if (RichTextToolbar.TOP_LINE_TAG.equals(group.getChildAt(part).getTag())) return group;
            }
        }
        return null;
    }

    /** What Zalo (photo row, cannot chat, blocked) and Read-only chats put in the input row's place. */
    private boolean isPanel(View child, View toolbar) {
        return child instanceof ViewGroup && child != row && child != toolbar;
    }

    private View shownPanel() {
        ViewGroup toolbar = toolbar();
        for (int index = 0; index < bar.getChildCount(); index++) {
            View child = bar.getChildAt(index);
            if (isPanel(child, toolbar) && child.getVisibility() == View.VISIBLE && child.getHeight() > 0) return child;
        }
        return null;
    }

    // ==================== views ====================

    private static int id(View view, String name) {
        Context context = view.getContext();
        return context.getResources().getIdentifier(name, "id", context.getPackageName());
    }

    private static View find(View root, String name) {
        int id = id(root, name);
        return id == 0 ? null : root.findViewById(id);
    }

    private static View lastShown(ViewGroup group) {
        for (int index = group.getChildCount() - 1; index >= 0; index--) {
            if (group.getChildAt(index).getVisibility() != View.GONE) return group.getChildAt(index);
        }
        return null;
    }

    /** As {@code ChatInputBar.j(LinearLayout)}: the widths and margins of the children that are not gone. */
    private static int sum(ViewGroup group) {
        int width = 0;
        for (int index = 0; index < group.getChildCount(); index++) {
            View child = group.getChildAt(index);
            if (child.getVisibility() == View.GONE) continue;
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) child.getLayoutParams();
            width += params.width + params.leftMargin + params.rightMargin;
        }
        return width;
    }

    private static void show(View view, boolean shown) {
        int visibility = shown ? View.VISIBLE : View.INVISIBLE;
        if (view.getVisibility() != visibility) view.setVisibility(visibility);
    }

    private static void width(View view, int width) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params.width == width) return;
        params.width = width;
        view.setLayoutParams(params);
    }

    private static void margins(View view, int left, int top, int right, int bottom) {
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        if (params.leftMargin == left && params.topMargin == top && params.rightMargin == right
                && params.bottomMargin == bottom) {
            return;
        }
        params.setMargins(left, top, right, bottom);
        view.setLayoutParams(params);
    }

    private static void padding(View view, int left, int top, int right, int bottom) {
        if (view.getPaddingLeft() == left && view.getPaddingTop() == top && view.getPaddingRight() == right
                && view.getPaddingBottom() == bottom) {
            return;
        }
        view.setPadding(left, top, right, bottom);
    }

    private int dp(float value) {
        return ZaloUi.px(bar.getContext(), Math.round(value));
    }

    // ==================== our views ====================

    /**
     * Holds the fade and the glass at places set from outside. {@link #place} measures and lays the child out at
     * once, without a layout request, so the blocks move in the same frame as Zalo's views and cause no layout pass.
     */
    private static final class Layer extends FrameLayout {
        private final Map<View, int[]> places = new WeakHashMap<>();

        Layer(Context context) {
            super(context);
        }

        void place(View child, int left, int top, int right, int bottom) {
            int[] place = places.get(child);
            if (place != null && place[0] == left && place[1] == top && place[2] == right && place[3] == bottom
                    && child.getWidth() == right - left && child.getHeight() == bottom - top) {
                return;
            }
            places.put(child, new int[] { left, top, right, bottom });
            apply(child);
        }

        private void apply(View child) {
            int[] place = places.get(child);
            if (place == null) place = new int[4];
            child.measure(MeasureSpec.makeMeasureSpec(Math.max(0, place[2] - place[0]), MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.max(0, place[3] - place[1]), MeasureSpec.EXACTLY));
            child.layout(place[0], place[1], place[2], place[3]);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), MeasureSpec.getSize(heightSpec));
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            for (int index = 0; index < getChildCount(); index++) apply(getChildAt(index));
        }
    }

    /**
     * The chat background under the system navigation bar: {@code ChatFrameLayout} stops painting above it, which
     * the opaque input bar used to cover. Below the message list, so messages are drawn over it.
     */
    private static final class Underlay extends View {
        private Drawable background;
        private int strip;

        Underlay(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void follow(Drawable next, int height) {
            if (next == background && height == strip) return;
            background = next;
            strip = height;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (strip <= 0 || background == null) return;
            canvas.clipRect(0, getHeight() - strip, getWidth(), getHeight());
            // The frame sets the drawable's bounds: a colour stops above the strip, a wallpaper mostly covers it.
            if (background instanceof ColorDrawable) canvas.drawColor(((ColorDrawable) background).getColor());
            else background.draw(canvas);
        }
    }
}
