/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * Swiping a room right pins it and left mutes it, as in Reddit's list. The action is revealed under
 * the row and runs only once the swipe passes the threshold.
 */
final class ChatSwipe extends FrameLayout {
    interface OnSwipe { void accept(boolean right); }

    /** What a swipe reveals: a label, one of Sync's icons and the panel's colour. */
    static final class Action {
        final String label;
        final String icon;
        final int color;

        Action(String label, String icon, int color) {
            this.label = label;
            this.icon = icon;
            this.color = color;
        }
    }

    private static final int START_DP = 32;
    private static final float SIDEWAYS_RATIO = 2.5f;
    private static final int MIN_THRESHOLD_DP = 96;
    private static final float THRESHOLD_SHARE = 0.35f;

    private ChatRow row;
    private final TextView start;
    private final TextView end;
    private float downX;
    private float downY;
    /** Where the swipe started, so the row follows the finger from there without a jump. */
    private float startX;
    private boolean armed;
    private boolean swiping;
    private OnSwipe listener;

    ChatSwipe(Context context) {
        super(context);
        start = panel(context, Gravity.CENTER_VERTICAL | Gravity.START);
        end = panel(context, Gravity.CENTER_VERTICAL | Gravity.END);
        setClipChildren(true);
    }

    private TextView panel(Context context, int gravity) {
        TextView view = Chat.line(context, 14, Typeface.BOLD);
        view.setGravity(gravity);
        int inset = Chat.dp(context, 24);
        view.setPadding(inset, 0, inset, 0);
        view.setTextColor(Chat.background(context));
        view.setCompoundDrawablePadding(Chat.dp(context, 8));
        view.setVisibility(View.INVISIBLE);
        addView(view, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        return view;
    }

    ChatRow row() { return row; }

    /** Swiping right reveals [right], left reveals [left]. Without an [action], the row doesn't swipe. */
    void bind(ChatRow value, Action right, Action left, OnSwipe action) {
        if (row == null) {
            row = value;
            addView(value.root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        }
        reveal(0);
        listener = action;
        if (action == null) return;
        int tint = Chat.background(getContext());
        start.setText(right.label);
        start.setBackgroundColor(right.color);
        start.setCompoundDrawablesRelativeWithIntrinsicBounds(Chat.drawable(getContext(), right.icon, tint), null, null, null);
        end.setText(left.label);
        end.setBackgroundColor(left.color);
        end.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, Chat.drawable(getContext(), left.icon, tint), null);
    }

    private void reveal(float offset) {
        row.root.setTranslationX(offset);
        start.setVisibility(offset > 0 ? View.VISIBLE : View.INVISIBLE);
        end.setVisibility(offset < 0 ? View.VISIBLE : View.INVISIBLE);
        float strength = Math.min(1f, Math.abs(offset) / threshold());
        (offset > 0 ? start : end).setAlpha(0.5f + strength / 2);
    }

    /** How far a row must be dragged to act: a share of its width, so it takes a deliberate swipe. */
    private float threshold() {
        return Math.max(Chat.dp(getContext(), MIN_THRESHOLD_DP), getWidth() * THRESHOLD_SHARE);
    }

    private void settle() {
        row.root.animate().translationX(0).setDuration(180)
                .withEndAction(() -> reveal(0)).start();
        swiping = false;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        if (listener == null) return super.onInterceptTouchEvent(event);
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
            swiping = false;
        } else if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
            float horizontal = Math.abs(event.getX() - downX);
            float vertical = Math.abs(event.getY() - downY);
            // A swipe starts only on a clearly sideways drag, so scrolling the list never trips it.
            if (horizontal > Chat.dp(getContext(), START_DP) && horizontal > vertical * SIDEWAYS_RATIO) {
                swiping = true;
                startX = event.getX();
                getParent().requestDisallowInterceptTouchEvent(true);
            }
        }
        return swiping || super.onInterceptTouchEvent(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                float offset = Math.max(-getWidth() / 2f, Math.min(getWidth() / 2f, event.getX() - startX));
                reveal(offset);
                boolean past = Math.abs(offset) >= threshold();
                // A tick when the swipe crosses the point where letting go acts, either way.
                if (past != armed) Chat.haptic(this, android.view.HapticFeedbackConstants.CLOCK_TICK);
                armed = past;
                return true;
            case MotionEvent.ACTION_UP:
                float movement = event.getX() - startX;
                armed = false;
                settle();
                if (Math.abs(movement) >= threshold() && listener != null)
                    listener.accept(movement > 0);
                return true;
            case MotionEvent.ACTION_CANCEL:
                armed = false;
                settle();
                return true;
            default:
                return true;
        }
    }
}
