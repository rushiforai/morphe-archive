package oto.swipe;

import android.animation.ValueAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.Toast;

public final class QueueSwipe implements View.OnTouchListener, View.OnAttachStateChangeListener {
    enum Action { QUEUE, ADD_TO_PLAYLIST, REMOVE_FROM_PLAYLIST }

    private static final int SWIPE_TAG = 0x7f0a0083;
    private static final int LIBRARY_HOST = 0x7f0a0387;
    private static final int SEARCH_FRAGMENT = 0x7f0a0575;
    private static final int SEARCH_VIEW = 0x7f0a049a;
    private final int slop;
    private final float density;
    private Object song;
    private Object holder, playlist;
    private Action action;
    private int direction;
    private boolean armed;
    private ViewGroup feedbackHost;
    private SwipeFeedback feedback;
    private float downX, downY, originalTranslation;
    private boolean tracking, dragging;
    private int pointerId;
    private ValueAnimator recovery;

    private QueueSwipe(View view) {
        slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
        density = view.getResources().getDisplayMetrics().density;
    }

    public static void bind(View view, Object song, Object holder) {
        QueueSwipe swipe = (QueueSwipe) view.getTag(SWIPE_TAG);
        if (swipe == null) {
            swipe = new QueueSwipe(view);
            view.setTag(SWIPE_TAG, swipe);
            view.addOnAttachStateChangeListener(swipe);
        } else if (swipe.song != song || swipe.holder != holder) {
            swipe.reset(view);
        }
        swipe.song = song;
        swipe.holder = holder;
        view.setOnTouchListener(swipe);
    }

    @Override public boolean onTouch(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                reset(view);
                pointerId = event.getPointerId(0);
                downX = event.getRawX();
                downY = event.getRawY();
                tracking = song != null && view.isEnabled();
                if (tracking) disallowIntercept(view, true);
                return false;
            case MotionEvent.ACTION_MOVE:
                if (!tracking || event.findPointerIndex(pointerId) != 0) return dragging;
                float dx = event.getRawX() - downX;
                float dy = event.getRawY() - downY;
                if (!dragging) {
                    if (Math.abs(dy) > slop && Math.abs(dy) >= Math.abs(dx)) {
                        tracking = false;
                        disallowIntercept(view, false);
                        return false;
                    }
                    if (Math.abs(dx) <= slop || Math.abs(dx) <= 1.4f * Math.abs(dy)) return false;
                    if (!chooseAction(view, dx)) {
                        tracking = false;
                        disallowIntercept(view, false);
                        return false;
                    }
                    beginDrag(view, event);
                }
                float distance = Math.max(0, direction * dx - slop);
                boolean ready = distance >= threshold(view);
                if (ready && !armed) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                armed = ready;
                moveRow(view, Math.min(1.35f * threshold(view), distance));
                return true;
            case MotionEvent.ACTION_UP:
                if (!dragging) {
                    if (tracking) disallowIntercept(view, false);
                    tracking = false;
                    return false;
                }
                boolean commit = event.findPointerIndex(pointerId) == 0 &&
                        direction * (event.getRawX() - downX) - slop >= threshold(view);
                finish(view, commit && action == Action.REMOVE_FROM_PLAYLIST);
                if (commit) commit(view, action, playlist);
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_CANCEL:
                boolean consumed = dragging;
                if (dragging) finish(view, false);
                else if (tracking) disallowIntercept(view, false);
                tracking = false;
                return consumed;
            default:
                return dragging;
        }
    }

    private boolean chooseAction(View view, float dx) {
        direction = dx < 0 ? -1 : 1;
        if (direction < 0) {
            action = Action.QUEUE;
            return true;
        }
        try {
            playlist = PlaylistActions.get(holder).playlistFor(holder);
            if (playlist != null) {
                action = Action.REMOVE_FROM_PLAYLIST;
                return true;
            }
        } catch (ReflectiveOperationException error) {
            Log.w("OtoQueueSwipe", "Contesto playlist non disponibile", error);
            return false;
        }
        for (View current = view; current.getParent() instanceof View; current = (View) current.getParent()) {
            int id = current.getId();
            if (id == LIBRARY_HOST || id == SEARCH_VIEW || id == SEARCH_FRAGMENT) {
                action = Action.ADD_TO_PLAYLIST;
                return true;
            }
        }
        return false;
    }

    private float threshold(View view) {
        return Math.min(72 * density, 0.26f * view.getWidth());
    }

    private void beginDrag(View view, MotionEvent event) {
        originalTranslation = view.getTranslationX();
        dragging = true;
        if (view.getParent() instanceof ViewGroup) {
            feedbackHost = (ViewGroup) view.getParent();
            feedback = new SwipeFeedback(view.getContext(), action, density);
            feedbackHost.getOverlay().add(feedback);
        }
        MotionEvent cancel = MotionEvent.obtain(event);
        try {
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            view.onTouchEvent(cancel);
        } finally {
            cancel.recycle();
        }
    }

    private void finish(View view, boolean immediate) {
        tracking = dragging = false;
        disallowIntercept(view, false);
        if (immediate || !ValueAnimator.areAnimatorsEnabled()) {
            view.setTranslationX(originalTranslation);
            clearFeedback();
            return;
        }
        recovery = ValueAnimator.ofFloat(Math.abs(view.getTranslationX() - originalTranslation), 0);
        recovery.setDuration(155);
        recovery.addUpdateListener(animation -> moveRow(view, (float) animation.getAnimatedValue()));
        recovery.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) { clearFeedback(); }
        });
        recovery.start();
    }

    private void reset(View view) {
        if (tracking) disallowIntercept(view, false);
        if (dragging) view.setTranslationX(originalTranslation);
        tracking = dragging = false;
        if (recovery != null) {
            if (recovery.isRunning()) {
                recovery.cancel();
                view.setTranslationX(originalTranslation);
            }
            recovery = null;
        }
        armed = false;
        playlist = null;
        clearFeedback();
    }

    private void moveRow(View view, float offset) {
        view.setTranslationX(originalTranslation + direction * offset);
        if (feedback == null) return;
        int left = Math.round(view.getLeft() + originalTranslation);
        int top = Math.round(view.getY());
        int right = left + view.getWidth();
        int revealed = Math.round(offset);
        if (direction < 0) left = right - revealed;
        else right = left + revealed;
        feedback.setBounds(left, top, right, top + view.getHeight());
        feedback.setReady(armed);
        feedback.invalidateSelf();
    }

    private void clearFeedback() {
        if (feedbackHost != null) feedbackHost.getOverlay().remove(feedback);
        feedbackHost = null;
        feedback = null;
    }

    private static void disallowIntercept(View view, boolean disallow) {
        ViewParent parent = view.getParent();
        if (parent != null) parent.requestDisallowInterceptTouchEvent(disallow);
    }

    private void commit(View view, Action action, Object playlist) {
        String message;
        try {
            switch (action) {
                case QUEUE:
                    message = QueueActions.add(song) ? "Aggiunto alla coda" : "Coda non disponibile";
                    break;
                case ADD_TO_PLAYLIST:
                    if (PlaylistActions.get(holder).choose(view, song)) return;
                    message = "Selettore playlist non disponibile";
                    break;
                default:
                    message = PlaylistActions.get(holder).remove(view, holder, song, playlist)
                            ? "Rimosso dalla playlist" : "Questa playlist non è modificabile";
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("OtoQueueSwipe", "Azione swipe non disponibile", error);
            message = "Azione non disponibile";
        }
        Toast.makeText(view.getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override public void onViewAttachedToWindow(View view) {}

    @Override public void onViewDetachedFromWindow(View view) { reset(view); }
}
