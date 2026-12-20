package app.bin0culars.extension.reddit;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

public final class SwipePostsPatch {

    private static final String PREF_ENABLED = "swipe_posts";
    private static final String PREF_RIGHT = "swipe_posts_right";
    private static final String PREF_LEFT = "swipe_posts_left";

    private static final String CHOICE_NONE = "none";
    private static final String CHOICE_SAVE = "save";
    private static final String CHOICE_HIDE = "hide";
    private static final String CHOICE_VIEWED = "viewed";
    private static final String CHOICE_FOLLOW = "follow";
    private static final String CHOICE_SHOW_FEWER = "show_fewer";
    private static final String CHOICE_REPORT = "report";
    private static final String CHOICE_MENU = "menu";

    private static final float THRESHOLD_FRACTION = 0.35f;
    private static final float MAX_ROTATION_DEG = 4f;
    private static final float FLICK_VELOCITY_DP = 1000f;
    private static final float FLICK_MIN_OFFSET_DP = 48f;
    private static final float HIDE_OFFSCREEN_FACTOR = 1.2f;
    private static final long ANIM_DURATION_MS = 220L;

    private static final float ICON_CENTER_EDGE_DP = 44f;
    private static final float ICON_SIZE_DP = 28f;
    private static final float ICON_SCALE_BELOW = 0.85f;
    private static final float ICON_SCALE_ABOVE = 1.1f;
    private static final float VERTICAL_CLAMP_DP = 40f;
    private static final float LABEL_MARGIN_DP = 12f;
    private static final float LABEL_GAP_DP = 4f;
    private static final float MIN_BACKDROP_ALPHA = 0.45f;

    private static final float DENSITY = Resources.getSystem().getDisplayMetrics().density;
    private static final DecelerateInterpolator DECELERATE = new DecelerateInterpolator();
    private static final Paint BG_PAINT = createBgPaint();
    private static final Paint TEXT_PAINT = createTextPaint();

    private static final Map<Object, Card> CARDS = new WeakHashMap<>();
    private static final Map<String, Drawable> ICON_CACHE = new HashMap<>();
    private static final Map<String, String> LABEL_CACHE = new HashMap<>();
    private static final Set<String> LOCALLY_REMOVED_IDS = ConcurrentHashMap.newKeySet();
    private static final Object NO_METHOD = new Object();
    private static final Map<Class<?>, Object> LINK_ID_METHODS = new ConcurrentHashMap<>();

    private static WeakReference<Activity> activityRef;
    private static Card activeCard;
    private static Field fOffsetPacked;

    private SwipePostsPatch() {}

    private static Paint createBgPaint() {
        Paint paint = new Paint();
        paint.setStyle(Paint.Style.FILL);
        return paint;
    }

    private static Paint createTextPaint() {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 13f, Resources.getSystem().getDisplayMetrics()));
        return paint;
    }

    public static void onActivityResumed(Activity activity) {
        try {
            if (activity != null) {
                activityRef = new WeakReference<>(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    static void markRemoveLocally(String linkId) {
        try {
            String norm = ViewedPosts.normaliseId(linkId);
            if (norm != null && !norm.isEmpty()) {
                if (LOCALLY_REMOVED_IDS.size() > 64) {
                    LOCALLY_REMOVED_IDS.clear();
                }
                LOCALLY_REMOVED_IDS.add(norm);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void addFeedElement(ArrayList<Object> list, Object element) {
        if (list == null) {
            return;
        }
        try {
            if (!LOCALLY_REMOVED_IDS.isEmpty() && element != null) {
                String norm = ViewedPosts.normaliseId(getElementLinkId(element));
                if (norm != null && LOCALLY_REMOVED_IDS.remove(norm)) {
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            list.add(element);
        } catch (Throwable ignored) {
        }
    }

    private static String getElementLinkId(Object element) {
        Class<?> cls = element.getClass();
        Object cached = LINK_ID_METHODS.get(cls);
        if (cached == NO_METHOD) {
            return null;
        }
        Method method;
        if (cached instanceof Method) {
            method = (Method) cached;
        } else {
            try {
                method = cls.getMethod("getLinkId");
                if (method.getReturnType() != String.class) {
                    LINK_ID_METHODS.put(cls, NO_METHOD);
                    return null;
                }
                method.setAccessible(true);
                LINK_ID_METHODS.put(cls, method);
            } catch (Throwable ignored) {
                LINK_ID_METHODS.put(cls, NO_METHOD);
                return null;
            }
        }
        try {
            Object res = method.invoke(element);
            return res instanceof String ? (String) res : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void showToast(String resName) {
        try {
            Context context = getContext();
            if (context == null) {
                return;
            }
            String msg = BinocularsMods.getString(context, resName);
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    public static Object swipeModifier(
            Object modifier,
            Object source,
            Object indication,
            boolean enabled,
            String clickLabel,
            Object role,
            String longClickLabel,
            Object longClick,
            Object click,
            int mask) {
        if (modifier == null || longClick == null || !BinocularsMods.isEnabled(PREF_ENABLED)) {
            return modifier;
        }
        try {
            Card card = CARDS.get(longClick);
            if (card == null) {
                card = createCard(longClick);
                if (card == null) {
                    return modifier;
                }
                CARDS.put(longClick, card);
            }
            if (!card.actionRunning && card.collapse < 1f) {
                card.setCollapse(1f);
                card.setOffset(0f);
            }
            float collapse = readFloatState(card.collapseState, 1f);
            if (collapse < 1f && card.height > 0f) {
                Object sized = requiredHeight(modifier, card.height * collapse / DENSITY);
                if (sized != null) {
                    modifier = sized;
                }
            }
            Object drawn = drawWithContent(modifier, card.backdrop);
            if (drawn == null) {
                return modifier;
            }
            Object dragged = draggable(drawn, card.dragState, card.onStarted, card.onStopped);
            if (dragged == null) {
                return modifier;
            }
            Object layered = graphicsLayer(dragged, card.layer);
            return layered != null ? layered : modifier;
        } catch (Throwable ignored) {
            return modifier;
        }
    }

    private static Card createCard(Object longClick) {
        Object offsetState = newFloatState(0f);
        Object collapseState = newFloatState(1f);
        if (offsetState == null || collapseState == null) {
            return null;
        }
        Class<?> callbackType = dragCallbackType();
        if (callbackType == null) {
            return null;
        }
        Card card = new Card(longClick, offsetState, collapseState);
        Object dragState = newDragState(new DeltaCallback(card));
        if (dragState == null) {
            return null;
        }
        ClassLoader loader = callbackType.getClassLoader();
        Class<?>[] interfaces = new Class<?>[] {callbackType};
        Object onStarted = Proxy.newProxyInstance(
                loader, interfaces, new DragCallbackHandler("SwipeDragStart", card::onDragStarted));
        Object onStopped = Proxy.newProxyInstance(
                loader, interfaces, new DragCallbackHandler("SwipeDragStop", card::onDragStopped));
        card.dragState = dragState;
        card.onStarted = onStarted;
        card.onStopped = onStopped;
        return card;
    }

    private static Context getContext() {
        Activity activity = activityRef != null ? activityRef.get() : null;
        if (activity != null) {
            return activity;
        }
        try {
            return (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void performHaptic() {
        try {
            Activity activity = activityRef != null ? activityRef.get() : null;
            Window window = activity != null ? activity.getWindow() : null;
            View decor = window != null ? window.getDecorView() : null;
            if (decor != null) {
                decor.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
            }
        } catch (Throwable ignored) {
        }
    }

    private static float extractOffsetY(Object boxedOffset) {
        if (boxedOffset == null) {
            return Float.NaN;
        }
        try {
            Field f = fOffsetPacked;
            if (f == null) {
                for (Field candidate : boxedOffset.getClass().getDeclaredFields()) {
                    if (!Modifier.isStatic(candidate.getModifiers()) && candidate.getType() == long.class) {
                        candidate.setAccessible(true);
                        f = candidate;
                        fOffsetPacked = f;
                        break;
                    }
                }
            }
            if (f != null) {
                long packed = f.getLong(boxedOffset);
                return Float.intBitsToFloat((int) packed);
            }
        } catch (Throwable ignored) {
        }
        return Float.NaN;
    }

    private static int actionColor(String choice) {
        switch (choice) {
            case CHOICE_SAVE:
                return 0xFF2E7D32;
            case CHOICE_HIDE:
                return 0xFF546E7A;
            case CHOICE_VIEWED:
                return 0xFF00897B;
            case CHOICE_FOLLOW:
                return 0xFF3949AB;
            case CHOICE_SHOW_FEWER:
                return 0xFFB26A00;
            case CHOICE_REPORT:
                return 0xFFC62828;
            case CHOICE_MENU:
            default:
                return 0xFF455A64;
        }
    }

    private static String iconResName(String choice) {
        switch (choice) {
            case CHOICE_SAVE:
                return "icon_save_fill";
            case CHOICE_HIDE:
                return "icon_hide_fill";
            case CHOICE_VIEWED:
                return "icon_show_fill";
            case CHOICE_FOLLOW:
                return "icon_notifications_fill";
            case CHOICE_SHOW_FEWER:
                return "icon_downvote_fill";
            case CHOICE_REPORT:
                return "icon_report_fill";
            case CHOICE_MENU:
                return "icon_overflow_horizontal_fill";
            default:
                return null;
        }
    }

    private static String labelResName(String choice) {
        switch (choice) {
            case CHOICE_SAVE:
                return "bin0culars_swipe_save";
            case CHOICE_HIDE:
                return "bin0culars_swipe_hide";
            case CHOICE_VIEWED:
                return "bin0culars_swipe_viewed";
            case CHOICE_FOLLOW:
                return "bin0culars_swipe_follow";
            case CHOICE_SHOW_FEWER:
                return "bin0culars_swipe_show_fewer";
            case CHOICE_REPORT:
                return "bin0culars_swipe_report";
            case CHOICE_MENU:
                return "bin0culars_swipe_menu";
            default:
                return null;
        }
    }

    private static Drawable getActionIcon(String choice) {
        if (ICON_CACHE.containsKey(choice)) {
            return ICON_CACHE.get(choice);
        }
        String resName = iconResName(choice);
        Context context = getContext();
        if (resName == null || context == null) {
            return null;
        }
        Drawable tinted = null;
        int resId = BinocularsMods.appDrawable(context, resName);
        if (resId != 0) {
            Drawable raw = context.getDrawable(resId);
            if (raw != null) {
                tinted = raw.mutate();
                tinted.setTint(Color.WHITE);
            }
        }
        ICON_CACHE.put(choice, tinted);
        return tinted;
    }

    private static String getActionLabel(String choice) {
        String cached = LABEL_CACHE.get(choice);
        if (cached != null) {
            return cached;
        }
        String resName = labelResName(choice);
        Context context = getContext();
        if (resName == null || context == null) {
            return "";
        }
        String label = BinocularsMods.getString(context, resName);
        LABEL_CACHE.put(choice, label);
        return label;
    }

    private static float readFloatState(Object state, float fallback) {
        Object raw = stateValue(state);
        return raw instanceof Number ? ((Number) raw).floatValue() : fallback;
    }

    private interface DragValueCallback {
        void onCall(Object value);
    }

    private static final class DragCallbackHandler implements InvocationHandler {
        private final String tag;
        private final DragValueCallback callback;

        DragCallbackHandler(String tag, DragValueCallback callback) {
            this.tag = tag;
            this.callback = callback;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            int argCount = args == null ? 0 : args.length;
            if ("equals".equals(name) && argCount == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name) && argCount == 0) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name) && argCount == 0) {
                return tag + "@" + Integer.toHexString(System.identityHashCode(proxy));
            }
            if (argCount == 3) {
                try {
                    callback.onCall(args[1]);
                } catch (Throwable ignored) {
                }
            }
            return null;
        }
    }

    private static final class DeltaCallback implements Function1<Float, Object> {
        private final Card card;

        DeltaCallback(Card card) {
            this.card = card;
        }

        @Override
        public Object invoke(Float delta) {
            try {
                if (delta != null) {
                    card.onDelta(delta);
                }
            } catch (Throwable ignored) {
            }
            return null;
        }
    }

    private static final class CardLayerBlock implements Function1<Object, Object> {
        private final Card card;

        CardLayerBlock(Card card) {
            this.card = card;
        }

        @Override
        public Object invoke(Object scope) {
            if (scope == null) {
                return null;
            }
            try {
                float x = readFloatState(card.offsetState, 0f);
                layerTranslationX(scope, x);
                float rot = 0f;
                if (x != 0f && card.width > 0f) {
                    rot = MAX_ROTATION_DEG * x / card.width;
                    if (rot > MAX_ROTATION_DEG) {
                        rot = MAX_ROTATION_DEG;
                    } else if (rot < -MAX_ROTATION_DEG) {
                        rot = -MAX_ROTATION_DEG;
                    }
                }
                layerRotationZ(scope, rot);
            } catch (Throwable ignored) {
            }
            return null;
        }
    }

    private static final class CardBackdrop implements Function1<Object, Object> {
        private final Card card;

        CardBackdrop(Card card) {
            this.card = card;
        }

        @Override
        public Object invoke(Object scope) {
            if (scope == null) {
                return null;
            }
            try {
                float x = readFloatState(card.offsetState, 0f);
                long size = drawScopeSize(scope);
                float w = Float.intBitsToFloat((int) (size >>> 32));
                float h = Float.intBitsToFloat((int) size);
                card.width = w;
                if (card.collapse >= 1f) {
                    card.height = h;
                }
                if (x != 0f && w > 0f && h > 0f) {
                    Object composeC = composeCanvas(scope);
                    Canvas c = composeC != null ? nativeCanvas(composeC) : null;
                    if (c != null) {
                        drawBackdrop(c, card, x, w, h);
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                try {
                    drawContent(scope);
                } catch (Throwable ignored) {
                }
            }
            return null;
        }
    }

    private static void drawBackdrop(Canvas c, Card card, float x, float w, float h) {
        String choice = x > 0f ? card.rightChoice : card.leftChoice;
        if (choice == null || CHOICE_NONE.equals(choice)) {
            return;
        }
        float threshold = w * THRESHOLD_FRACTION;
        float progress = threshold > 0f ? Math.min(1f, Math.abs(x) / threshold) : 0f;
        float alphaFrac = MIN_BACKDROP_ALPHA + (1f - MIN_BACKDROP_ALPHA) * progress;
        BG_PAINT.setColor(actionColor(choice));
        BG_PAINT.setAlpha(Math.round(255f * alphaFrac));
        c.drawRect(0f, 0f, w, h, BG_PAINT);

        int saveCount = c.save();
        try {
            if (x > 0f) {
                c.clipRect(0f, 0f, Math.min(x, w), h);
            } else {
                c.clipRect(Math.max(0f, w + x), 0f, w, h);
            }
            float edgeOffset = ICON_CENTER_EDGE_DP * DENSITY;
            float iconCx = x > 0f ? edgeOffset : w - edgeOffset;
            float clamp = Math.min(VERTICAL_CLAMP_DP * DENSITY, h * 0.5f);
            float rawY = Float.isNaN(card.fingerY) ? h * 0.5f : card.fingerY;
            float cy = Math.max(clamp, Math.min(h - clamp, rawY));
            float scale = Math.abs(x) >= threshold ? ICON_SCALE_ABOVE : ICON_SCALE_BELOW;
            float halfIcon = ICON_SIZE_DP * DENSITY * scale * 0.5f;

            Drawable icon = getActionIcon(choice);
            if (icon != null) {
                icon.setBounds(
                        Math.round(iconCx - halfIcon),
                        Math.round(cy - halfIcon),
                        Math.round(iconCx + halfIcon),
                        Math.round(cy + halfIcon));
                icon.draw(c);
            }

            String label = getActionLabel(choice);
            if (!label.isEmpty()) {
                float margin = LABEL_MARGIN_DP * DENSITY;
                float halfText = TEXT_PAINT.measureText(label) * 0.5f;
                float textCx = iconCx;
                if (textCx - halfText < margin) {
                    textCx = Math.min(w * 0.5f, margin + halfText);
                } else if (textCx + halfText > w - margin) {
                    textCx = Math.max(w * 0.5f, w - margin - halfText);
                }
                float baseline = cy + halfIcon + LABEL_GAP_DP * DENSITY - TEXT_PAINT.ascent();
                c.drawText(label, textCx, baseline, TEXT_PAINT);
            }
        } finally {
            c.restoreToCount(saveCount);
        }
    }

    private static final class Card {
        final WeakReference<Object> longClickRef;
        final Object offsetState;
        final Object collapseState;
        final Function1<Object, Object> backdrop;
        final Function1<Object, Object> layer;
        Object dragState;
        Object onStarted;
        Object onStopped;
        float offset;
        float collapse = 1f;
        float width;
        float height;
        float fingerY = Float.NaN;
        boolean crossedThreshold;
        boolean actionRunning;
        String rightChoice = CHOICE_NONE;
        String leftChoice = CHOICE_NONE;
        ValueAnimator animator;
        ValueAnimator collapseAnimator;

        Card(Object longClick, Object offsetState, Object collapseState) {
            this.longClickRef = new WeakReference<>(longClick);
            this.offsetState = offsetState;
            this.collapseState = collapseState;
            this.backdrop = new CardBackdrop(this);
            this.layer = new CardLayerBlock(this);
        }

        void onDragStarted(Object boxedOffset) {
            if (actionRunning) {
                return;
            }
            cancelAnimator(false);
            fingerY = extractOffsetY(boxedOffset);
            rightChoice = BinocularsMods.getChoice(PREF_RIGHT);
            leftChoice = BinocularsMods.getChoice(PREF_LEFT);
            if (activeCard != null && activeCard != this && (activeCard.offset != 0f || activeCard.collapse < 1f)) {
                Card prev = activeCard;
                prev.actionRunning = false;
                if (prev.collapse < 1f) {
                    prev.animateCollapseTo(1f, null);
                }
                prev.animateTo(0f);
            }
            activeCard = this;
            float threshold = width * THRESHOLD_FRACTION;
            crossedThreshold = threshold > 0f && Math.abs(offset) >= threshold;
        }

        void onDelta(float delta) {
            if (actionRunning) {
                return;
            }
            float next = offset + delta;
            if (next > 0f && CHOICE_NONE.equals(rightChoice)) {
                next = 0f;
            } else if (next < 0f && CHOICE_NONE.equals(leftChoice)) {
                next = 0f;
            }
            setOffset(next);
            float threshold = width * THRESHOLD_FRACTION;
            if (threshold > 0f) {
                boolean past = Math.abs(next) >= threshold;
                if (past != crossedThreshold) {
                    crossedThreshold = past;
                    performHaptic();
                }
            }
        }

        void onDragStopped(Object boxedVelocity) {
            if (actionRunning) {
                return;
            }
            if (offset == 0f || width <= 0f) {
                animateTo(0f);
                return;
            }
            String choice = offset > 0f ? rightChoice : leftChoice;
            if (choice == null || CHOICE_NONE.equals(choice)) {
                animateTo(0f);
                return;
            }
            float absOffset = Math.abs(offset);
            float threshold = width * THRESHOLD_FRACTION;
            float vel = boxedVelocity instanceof Number ? ((Number) boxedVelocity).floatValue() : 0f;
            boolean sameSign = (vel > 0f && offset > 0f) || (vel < 0f && offset < 0f);
            boolean flick = sameSign
                    && Math.abs(vel) > FLICK_VELOCITY_DP * DENSITY
                    && absOffset >= FLICK_MIN_OFFSET_DP * DENSITY;
            if (absOffset < threshold && !flick) {
                animateTo(0f);
                return;
            }
            Object longClick = longClickRef.get();
            if (longClick == null) {
                animateTo(0f);
                return;
            }
            triggerChoice(longClick, choice);
        }

        private void triggerChoice(Object longClick, String choice) {
            if (CHOICE_MENU.equals(choice)) {
                animateTo(0f);
                try {
                    ((Function0<?>) longClick).invoke();
                } catch (Throwable ignored) {
                }
                return;
            }
            if (CHOICE_VIEWED.equals(choice)) {
                if (!ViewedPosts.isActive()) {
                    animateTo(0f);
                    showToast("bin0culars_swipe_viewed_needs_hide");
                    return;
                }
                actionRunning = true;
                float offscreen = offset > 0f ? width * HIDE_OFFSCREEN_FACTOR : -width * HIDE_OFFSCREEN_FACTOR;
                animateTo(offscreen, () -> animateCollapseTo(0f, () -> runViewedAction(longClick)));
                return;
            }
            if (CHOICE_HIDE.equals(choice)) {
                actionRunning = true;
                animateTo(offset > 0f ? width * HIDE_OFFSCREEN_FACTOR : -width * HIDE_OFFSCREEN_FACTOR);
                boolean started = QuickButtonsPatch.runFeedAction(longClick, choice, (done, continuation) -> {
                    actionRunning = false;
                    if (done) {
                        ViewedPosts.onOpened(QuickButtonsOverflow.feedLinkId(continuation));
                        if (activeCard == Card.this) {
                            activeCard = null;
                        }
                    } else {
                        animateTo(0f);
                    }
                });
                if (!started) {
                    actionRunning = false;
                    animateTo(0f);
                }
                return;
            }
            animateTo(0f);
            QuickButtonsPatch.runFeedAction(longClick, choice, (done, continuation) -> {
                if (done) {
                    ViewedPosts.onOpened(QuickButtonsOverflow.feedLinkId(continuation));
                }
            });
        }

        private void runViewedAction(Object longClick) {
            boolean started = QuickButtonsPatch.runFeedAction(longClick, CHOICE_VIEWED, (done, continuation) -> {
                if (done) {
                    ViewedPosts.onOpened(QuickButtonsOverflow.feedLinkId(continuation));
                    if (activeCard == Card.this) {
                        activeCard = null;
                    }
                } else {
                    restoreFromViewed();
                }
            });
            if (!started) {
                restoreFromViewed();
            }
        }

        private void restoreFromViewed() {
            int[] pending = {2};
            Runnable finish = () -> {
                if (--pending[0] == 0) {
                    actionRunning = false;
                }
            };
            animateCollapseTo(1f, finish);
            animateTo(0f, finish);
        }

        private void setOffset(float value) {
            offset = value;
            setStateValue(offsetState, Float.valueOf(value));
            if (value == 0f && activeCard == this) {
                activeCard = null;
            }
        }

        private void setCollapse(float value) {
            collapse = value;
            setStateValue(collapseState, Float.valueOf(value));
        }

        private void cancelAnimator(boolean isCollapse) {
            ValueAnimator anim = isCollapse ? collapseAnimator : animator;
            if (anim != null) {
                if (isCollapse) {
                    collapseAnimator = null;
                } else {
                    animator = null;
                }
                anim.cancel();
            }
        }

        private void animateTo(float target) {
            animateTo(target, null);
        }

        private void animateTo(float target, Runnable onEnd) {
            crossedThreshold = false;
            runFloatAnim(false, offset, target, onEnd);
        }

        private void animateCollapseTo(float target, Runnable onEnd) {
            runFloatAnim(true, collapse, target, onEnd);
        }

        private void runFloatAnim(boolean isCollapse, float from, float to, Runnable onEnd) {
            cancelAnimator(isCollapse);
            if (from == to) {
                if (!isCollapse && to == 0f && activeCard == this) {
                    activeCard = null;
                }
                if (onEnd != null) {
                    onEnd.run();
                }
                return;
            }
            if (!ValueAnimator.areAnimatorsEnabled()) {
                if (isCollapse) {
                    setCollapse(to);
                } else {
                    setOffset(to);
                }
                if (onEnd != null) {
                    onEnd.run();
                }
                return;
            }
            ValueAnimator anim = ValueAnimator.ofFloat(from, to);
            anim.setDuration(ANIM_DURATION_MS);
            anim.setInterpolator(DECELERATE);
            anim.addUpdateListener(a -> {
                float val = (Float) a.getAnimatedValue();
                if (isCollapse) {
                    setCollapse(val);
                } else {
                    setOffset(val);
                }
            });
            anim.addListener(new AnimatorListenerAdapter() {
                private boolean cancelled;

                @Override
                public void onAnimationCancel(Animator animation) {
                    cancelled = true;
                    if (isCollapse && collapseAnimator == animation) {
                        collapseAnimator = null;
                    } else if (!isCollapse && animator == animation) {
                        animator = null;
                    }
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    if (isCollapse && collapseAnimator == animation) {
                        collapseAnimator = null;
                    } else if (!isCollapse && animator == animation) {
                        animator = null;
                    }
                    if (!cancelled && onEnd != null) {
                        onEnd.run();
                    }
                }
            });
            if (isCollapse) {
                collapseAnimator = anim;
            } else {
                animator = anim;
            }
            anim.start();
        }
    }

    private static Object drawWithContent(Object modifier, Object block) {
        // Modified during patching.
        return modifier;
    }

    private static void drawContent(Object scope) {
        // Modified during patching.
    }

    private static long drawScopeSize(Object scope) {
        // Modified during patching.
        return 0L;
    }

    private static Object composeCanvas(Object scope) {
        // Modified during patching.
        return null;
    }

    private static Canvas nativeCanvas(Object c) {
        // Modified during patching.
        return null;
    }

    private static Object newFloatState(float value) {
        // Modified during patching.
        return null;
    }

    private static Object stateValue(Object state) {
        // Modified during patching.
        return null;
    }

    private static void setStateValue(Object state, Object value) {
        // Modified during patching.
    }

    private static Object graphicsLayer(Object modifier, Object block) {
        // Modified during patching.
        return modifier;
    }

    private static void layerTranslationX(Object scope, float v) {
        // Modified during patching.
    }

    private static void layerRotationZ(Object scope, float v) {
        // Modified during patching.
    }

    private static Object newDragState(Object onDelta) {
        // Modified during patching.
        return null;
    }

    private static Class<?> dragCallbackType() {
        // Modified during patching.
        return null;
    }

    private static Object draggable(Object modifier, Object state, Object onStarted, Object onStopped) {
        // Modified during patching.
        return modifier;
    }

    private static Object requiredHeight(Object modifier, float dp) {
        // Modified during patching.
        return modifier;
    }
}
