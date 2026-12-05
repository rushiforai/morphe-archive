package app.template.extension.zalo.messages;

import android.animation.ValueAnimator;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;

import java.util.WeakHashMap;

/** Routes left swipes through the same native tab click as the dock. */
public final class FoldDockSwipe {
    private static final WeakHashMap<View, Integer> selectedTabs = new WeakHashMap<>();
    private static final int STATE_TAG = 0x7e0f0331;
    private static final String TAB_BAR = "com.zing.zalo.ui.maintab.widget.CustomMainTab";

    private static boolean switchingFromSwipe;

    private FoldDockSwipe() {}

    static boolean isSwitchingFromSwipe() {
        return switchingFromSwipe;
    }

    static void onDockSelected(View tabBar, int index) {
        selectedTabs.put(tabBar, index);
    }

    /** 0 lets Zalo handle the event, 2 cancels the child stream, 1 consumes the event. */
    public static int dispatch(View frame, MotionEvent event) {
        Gesture gesture = (Gesture) frame.getTag(STATE_TAG);
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            if (gesture != null && gesture.settle != null) gesture.settle.end();
            gesture = findGesture(frame, event);
            frame.setTag(STATE_TAG, gesture);
            return 0;
        }
        if (gesture == null) return 0;
        int result = gesture.update(event);
        if (gesture.finished) frame.setTag(STATE_TAG, null);
        return result;
    }

    private static Gesture findGesture(View frame, MotionEvent event) {
        View pager = find(frame, "pager");
        View tab = find(frame, "sliding_tabs");
        if (pager == null || tab == null || !TAB_BAR.equals(tab.getClass().getName())
                || app.template.extension.zalo.settings.ZenPrefs.stockAppearance(frame.getContext())
                || FoldMessages.hasFullScreenPhotoEditor(pager)) return null;
        try {
            Class<?> modelType = Class.forName("y5f", false, frame.getClass().getClassLoader());
            Object model = modelType.getMethod("h").invoke(null);
            int messages = (Integer) modelType.getMethod("k").invoke(model);
            int current = (Integer) pager.getClass().getMethod("getCurrentItem").invoke(pager);
            boolean fold = FoldMessages.useFoldDockSwipe(pager);
            if (!fold && !FoldMessages.isNarrowBackSurface(pager)) return null;
            View column = fold ? FoldMessages.visibleListColumn(pager, new Rect()) : null;
            View page = FoldMessages.swipeableLeftPage(column);
            if (page != null && current == messages) {
                if (!FoldMessages.isGlobalSearchInColumn(column)) {
                    current = selectedTabs.getOrDefault(tab, messages);
                    if (current == messages) return null;
                }
            } else {
                if (current == messages) return null;
                page = pager;
            }
            if (!contains(page, event)) return null;
            View[] tabs = (View[]) tab.getClass().getField("b").get(tab);
            if (tabs == null || messages < 0 || messages >= tabs.length) return null;
            View target = tabs[messages];
            if (target != null && target.isShown() && target.isEnabled() && target.isClickable()) {
                return new Gesture(page, page == pager ? null : column, target, tab, event, !fold);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Leave unrecognized tab layouts to the original touch dispatcher.
        }
        return null;
    }

    private static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static boolean contains(View view, MotionEvent event) {
        Rect bounds = new Rect();
        if (!view.getLocalVisibleRect(bounds)) return false;
        int[] position = new int[2];
        view.getLocationOnScreen(position);
        bounds.offset(position[0], position[1]);
        return bounds.contains((int) event.getRawX(), (int) event.getRawY());
    }

    private static final class Gesture {
        private final View page;
        private final View next;
        private final View dock;
        private final FoldReveal reveal;
        private final float startX;
        private final float startY;
        private final float origin;
        private final boolean rightOnly;
        private final int slop;
        private final ViewParent parent;
        private boolean dragging;
        private boolean finished;
        private ValueAnimator settle;
        private float direction;

        Gesture(View page, View underlay, View next, View dock, MotionEvent event, boolean rightOnly) {
            this.rightOnly = rightOnly;
            this.page = page;
            this.next = next;
            this.dock = dock;
            reveal = new FoldReveal(underlay);
            startX = event.getRawX();
            startY = event.getRawY();
            origin = page.getTranslationX();
            slop = ViewConfiguration.get(page.getContext()).getScaledTouchSlop();
            parent = page.getParent();
        }

        int update(MotionEvent event) {
            if (settle != null) return 1;
            float delta = event.getRawX() - startX;
            float distance = delta * direction;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    if (dragging) {
                        move(distance);
                        return 1;
                    }
                    float vertical = Math.abs(event.getRawY() - startY);
                    if (rightOnly && delta < -slop) {
                        finished = true;
                        return 0;
                    }
                    if (Math.abs(delta) > slop && Math.abs(delta) > 1.35f * vertical) {
                        page.clearAnimation();
                        page.animate().cancel();
                        dragging = true;
                        direction = Math.signum(delta);
                        move(Math.abs(delta));
                        return 2;
                    }
                    if (vertical > slop) finished = true;
                    return 0;
                case MotionEvent.ACTION_UP:
                    return finish(distance >= Math.max(4 * slop, page.getWidth() * .20f));
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_POINTER_DOWN:
                    return finish(false);
                default:
                    return dragging ? 1 : 0;
            }
        }

        private void move(float distance) {
            float width = Math.max(1, page.getWidth());
            float offset = Math.min(width, Math.max(0, distance));
            page.setTranslationX(origin + direction * offset);
            reveal.update(offset / width);
        }

        private int finish(boolean commit) {
            finished = !dragging;
            if (!dragging) return 0;
            settle = ValueAnimator.ofFloat(Math.abs(page.getTranslationX() - origin),
                commit ? page.getWidth() : 0f);
            settle.setDuration(commit ? 160 : 150);
            settle.setInterpolator(new android.view.animation.DecelerateInterpolator());
            settle.addUpdateListener(animation -> move((Float) animation.getAnimatedValue()));
            settle.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator animation) {
                    try {
                        if (commit && page.getParent() == parent && next.isShown()) {
                            switchingFromSwipe = true;
                            if (direction > 0f) FoldMessages.showMessagesHome(page.getContext(), dock);
                            else next.performClick();
                        }
                    } finally {
                        settle = null;
                        switchingFromSwipe = false;
                        page.setTranslationX(origin);
                        reveal.clear();
                        finished = true;
                    }
                }
            });
            settle.start();
            return 1;
        }
    }
}
