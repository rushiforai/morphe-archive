package app.southstar21.extension.shared.settings;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * A number setting's row in the menu: a {@link Fluid.PillSlider}, its icon, name and value on a
 * line over its track, and under it the two ends with the default between them.
 * <ul>
 *   <li>Drag or tap along it to set it; close to the default it snaps onto it.</li>
 *   <li>Tap the value to type one, in place.</li>
 *   <li>Tap the default under it to go back to it.</li>
 * </ul>
 */
@SuppressLint("ViewConstructor")
public final class ValueSlider extends LinearLayout {
    /** The number a slider sets: each app's IntSetting. */
    public interface Range {
        String title();

        int min();

        int max();

        /** Shown after the value, e.g. "%" or "dp"; null for none. */
        String unit();

        int get();

        int getDefault();
    }

    public interface Listener {
        /** While it moves (dragged or typed), for pages whose preview follows the finger. */
        void moved(int value);

        /** Once it's let go, typed or reset: {@code before} is what it was when that began. */
        void set(int before, int after);
    }

    /** The id of the "Type a value" action for TalkBack; any not used by Android's own. */
    private static final int TYPE_ACTION = 0x7f5a2100;

    public final Fluid.PillSlider slider;
    private final Fluid.Palette p;
    private final Range s;
    private final Fluid.PillSlider.Format format;
    private final Listener listener;
    private final FrameLayout box;
    private final LinearLayout editor;
    private final EditText field;
    private final TextView stock;
    private final int slop;
    private int before;
    private float downX, downY;
    private long downAt;
    private Runnable onLongPress;
    /** Set once a long press took the touch: the rest of it goes nowhere. */
    private boolean longPressed;
    private final Runnable longPress = () -> {
        if (onLongPress == null) return;
        longPressed = true;
        MotionEvent cancel = MotionEvent.obtain(0, 0, MotionEvent.ACTION_CANCEL, 0, 0, 0);
        ValueSlider.this.slider.dispatchTouchEvent(cancel);
        cancel.recycle();
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        onLongPress.run();
    };

    public ValueSlider(Context context, Fluid.Palette p, Range s, Fluid.PillSlider.Format format, Drawable icon,
                       Listener listener) {
        super(context);
        this.p = p;
        this.s = s;
        this.format = format;
        this.listener = listener;
        this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        setOrientation(VERTICAL);

        box = new FrameLayout(context) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                boolean handled = route(e) || super.dispatchTouchEvent(e);
                // Not taken (the slider is off): the rest of the touch won't come here, so no long press.
                if (!handled && e.getActionMasked() == MotionEvent.ACTION_DOWN) removeCallbacks(longPress);
                return handled;
            }
        };
        slider = new Fluid.PillSlider(context, p, s.title(), s.min(), s.max(), s.get());
        slider.setFormat(format);
        slider.setStock(s.getDefault());
        if (icon != null) slider.setIcon(icon);
        int snap = Math.max(1, Math.round((s.max() - s.min()) * 0.025f));
        int[] shown = {s.get()};
        slider.setListener((v, fromUser) -> {
            if (!fromUser) return;
            int d = s.getDefault();
            if (v != d && Math.abs(v - d) <= snap) {
                v = d;
                slider.setValue(v);
            }
            if (v == shown[0]) return;
            shown[0] = v;
            refreshStock(v);
            listener.moved(v);
        });
        slider.setOnRelease(() -> {
            int after = slider.value();
            if (after != before) listener.set(before, after);
            before = after;
        });
        slider.setAccessibilityDelegate(new AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if (host.isEnabled()) info.addAction(new AccessibilityNodeInfo.AccessibilityAction(TYPE_ACTION, "Type a value"));
            }

            @Override
            public boolean performAccessibilityAction(View host, int action, Bundle args) {
                if (action == TYPE_ACTION) {
                    if (!host.isEnabled()) return false;
                    openEditor();
                    return true;
                }
                return super.performAccessibilityAction(host, action, args);
            }
        });
        // As tall as the slider says, which depends on the control style: never a fixed height
        // that a change of style would leave too short.
        box.addView(slider, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // The value being typed: an accent pill over the slider's value.
        editor = new LinearLayout(context);
        // A number then its unit reads that way in every language.
        editor.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        editor.setGravity(Gravity.CENTER_VERTICAL);
        editor.setBackground(Fluid.pill(p.accent));
        editor.setPadding(dp(12), 0, dp(12), 0);
        editor.setElevation(dp(2));
        field = new EditText(context);
        field.setBackground(null);
        field.setPadding(0, 0, 0, 0);
        field.setIncludeFontPadding(false);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        field.setTextColor(Color.WHITE);
        field.setTypeface(Fluid.BOLD);
        field.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        field.setSingleLine(true);
        field.setSelectAllOnFocus(true);
        field.setHighlightColor(0x66FFFFFF);
        field.setMinWidth(dp(14));
        if (Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(Color.WHITE);
            cursor.setSize(dp(2), dp(18));
            field.setTextCursorDrawable(cursor);
        }
        field.setInputType(InputType.TYPE_CLASS_NUMBER | (s.min() < 0 ? InputType.TYPE_NUMBER_FLAG_SIGNED : 0));
        field.setImeOptions(EditorInfo.IME_ACTION_DONE);
        // Numbers only, as many digits as the ends have. One past an end is taken and brought back
        // to it (400 for a 0 to 359 slider is 359), rather than losing the key that went over.
        int digits = Math.max(String.valueOf(Math.abs((long) s.max())).length(),
                String.valueOf(Math.abs((long) s.min())).length());
        field.setFilters(new InputFilter[]{(source, start, end, dest, dstart, dend) -> {
            String next = dest.subSequence(0, dstart) + source.subSequence(start, end).toString()
                    + dest.subSequence(dend, dest.length());
            if (next.isEmpty() || (s.min() < 0 && next.equals("-"))) return null;
            try {
                Long.parseLong(next);
                boolean negative = next.startsWith("-");
                if ((negative && s.min() >= 0) || next.length() - (negative ? 1 : 0) > digits) return "";
                return null;
            } catch (NumberFormatException e) {
                return "";
            }
        }});
        field.setContentDescription(Tr.f("%1$s, type a value from %2$s to %3$s", Tr.t(s.title()), s.min(), s.max()));
        editor.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        String unit = s.unit() == null || s.unit().startsWith(":") ? "" : "%".equals(s.unit()) || "×".equals(s.unit())
                ? s.unit() : " " + Tr.t(s.unit());
        if (!unit.isEmpty()) editor.addView(Fluid.text(context, unit, 15, Color.WHITE, Fluid.BOLD));
        editor.setVisibility(View.GONE);
        // Over the value, at the end of the line of words above the track.
        FrameLayout.LayoutParams editorLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34),
                Gravity.END | Gravity.TOP);
        editorLp.setMarginEnd(dp(-6));
        editorLp.topMargin = dp((Fluid.PillSlider.WORDS_DP - 34) / 2f);
        box.addView(editor, editorLp);
        field.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence c, int a, int b, int n) {
            }

            @Override
            public void onTextChanged(CharSequence c, int a, int b, int n) {
            }

            @Override
            public void afterTextChanged(android.text.Editable e) {
                // A digit typed after a lone 0 replaces it: 0 then 5 is 5, not 05.
                int zeros = 0;
                while (zeros < e.length() - 1 && e.charAt(zeros) == '0') zeros++;
                if (zeros > 0) {
                    e.delete(0, zeros);
                    return;
                }
                if (!field.hasFocus()) return;
                try {
                    // Past an end, the slider waits at that end.
                    int v = Math.max(s.min(), Math.min(s.max(), Integer.parseInt(e.toString().trim())));
                    if (v != slider.value()) {
                        slider.setValue(v);
                        refreshStock(v);
                        listener.moved(v);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        });
        field.setOnEditorActionListener((v, action, event) -> {
            field.clearFocus();
            return true;
        });
        field.setOnFocusChangeListener((v, has) -> {
            if (has) return;
            commitTyped();
            InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(field.getWindowToken(), 0);
            editor.animate().cancel();
            editor.setVisibility(View.GONE);
        });
        addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        // Its ends, and the default between them: a tap on it goes back to it.
        LinearLayout ends = new LinearLayout(context);
        ends.setGravity(Gravity.CENTER_VERTICAL);
        ends.setPadding(0, 0, 0, 0);
        TextView lo = Fluid.text(context, format.format(s.min()), 11, p.sub, Fluid.MEDIUM);
        lo.setSingleLine(true);
        ends.addView(lo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stock = Fluid.text(context, Tr.f("Default %s", format.format(s.getDefault())), 11, p.sub, Fluid.MEDIUM);
        stock.setGravity(Gravity.CENTER);
        stock.setPadding(dp(8), dp(4), dp(8), dp(4));
        stock.setContentDescription(Tr.f("Back to the default, %s", format.format(s.getDefault())));
        stock.setOnClickListener(v -> {
            int was = slider.value();
            if (was == s.getDefault()) return;
            slider.setValue(s.getDefault());
            refreshStock(s.getDefault());
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            listener.moved(s.getDefault());
            listener.set(was, s.getDefault());
            before = s.getDefault();
        });
        ends.addView(stock);
        TextView hi = Fluid.text(context, format.format(s.max()), 11, p.sub, Fluid.MEDIUM);
        hi.setSingleLine(true);
        hi.setGravity(Gravity.END);
        ends.addView(hi, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        addView(ends, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        before = s.get();
        refreshStock(before);
    }

    /** The default reads as a link while the value is off it, faint once it's on it. */
    private void refreshStock(int v) {
        boolean off = v != s.getDefault();
        stock.setTextColor(off ? p.accent : (p.sub & 0x00FFFFFF) | 0xA0000000);
        stock.setClickable(off);
    }

    /** Shows {@code v} without telling the listener, e.g. after an undo. */
    public void show(int v) {
        slider.setValue(v);
        before = v;
        refreshStock(v);
    }

    /** Runs on a long press of the slider that didn't move it: the row's menu. */
    public void setOnLongPress(Runnable onLongPress) {
        this.onLongPress = onLongPress;
    }

    /** A tap on the value opens the field to type one; anything else goes to the slider. */
    private boolean route(MotionEvent e) {
        // Greyed out: the slider itself turns the touch away too.
        if (!isEnabled()) return false;
        if (editor.getVisibility() == View.VISIBLE) {
            // Typing: a touch on the value goes to the field. One on the slider takes what's typed
            // first, then works as usual, so a drag isn't undone by the typed value afterwards.
            if (e.getActionMasked() != MotionEvent.ACTION_DOWN || (e.getX() >= editor.getLeft()
                    && e.getX() <= editor.getRight() && e.getY() >= editor.getTop() && e.getY() <= editor.getBottom())) {
                return false;
            }
            field.clearFocus();
        }
        if (longPressed) {
            if (e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                longPressed = false;
            }
            return true;
        }
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getX();
                downY = e.getY();
                downAt = e.getEventTime();
                before = slider.value();
                box.removeCallbacks(longPress);
                box.postDelayed(longPress, ViewConfiguration.getLongPressTimeout());
                return false;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(e.getX() - downX) > slop || Math.abs(e.getY() - downY) > slop) box.removeCallbacks(longPress);
                return false;
            case MotionEvent.ACTION_CANCEL:
                box.removeCallbacks(longPress);
                return false;
            case MotionEvent.ACTION_UP: {
                box.removeCallbacks(longPress);
                boolean tap = Math.abs(e.getX() - downX) < slop && Math.abs(e.getY() - downY) < slop
                        && e.getEventTime() - downAt < ViewConfiguration.getLongPressTimeout();
                // The value sits at the end of the slider: on its left when laid out right to left.
                float fromStart = Dims.isRtl(box) ? box.getWidth() - e.getX() : e.getX();
                if (tap && fromStart > box.getWidth() - dp(76) && e.getY() < dp(Fluid.PillSlider.WORDS_DP + 4)) {
                    MotionEvent cancel = MotionEvent.obtain(e);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    slider.dispatchTouchEvent(cancel);
                    cancel.recycle();
                    openEditor();
                    return true;
                }
                return false;
            }
            default:
                return false;
        }
    }

    private void openEditor() {
        before = slider.value();
        field.setText(String.valueOf(slider.value()));
        editor.setVisibility(View.VISIBLE);
        editor.setAlpha(0f);
        editor.animate().alpha(1f).setDuration(Motion.SHORT).setInterpolator(Motion.SPRING).start();
        field.requestFocus();
        field.selectAll();
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT);
    }

    private void commitTyped() {
        int v = slider.value();
        try {
            v = Math.max(s.min(), Math.min(s.max(), Integer.parseInt(field.getText().toString().trim())));
        } catch (NumberFormatException ignored) {
        }
        field.setText(String.valueOf(v));
        if (v != slider.value()) {
            slider.setValue(v);
            refreshStock(v);
            listener.moved(v);
        }
        if (v != before) listener.set(before, v);
        before = v;
    }

    private int dp(float v) {
        return Dims.dp(getContext(), v);
    }
}
