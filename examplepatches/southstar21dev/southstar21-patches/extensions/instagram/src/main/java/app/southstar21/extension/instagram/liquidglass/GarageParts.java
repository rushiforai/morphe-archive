package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.GlassGarage.CATEGORIES;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.List;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.ui.ColorWheelView;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.instagram.liquidglass.GlassGarage.Part;
import app.southstar21.extension.instagram.liquidglass.GlassGarage.Scrub;
import app.southstar21.extension.instagram.liquidglass.GlassGarage.Mask;
import app.southstar21.extension.instagram.liquidglass.GlassGarage.ScrubHost;

/** The garage's Tune card: the categories and each part's card (slider, switch, choice, tint swatches) with its marks and notes. */
final class GarageParts {
    private final GlassGarage garage;

    GarageParts(GlassGarage garage) {
        this.garage = garage;
    }

    Fluid.Segmented categorySeg;
    /** Under the Tune card: what to know about the category's settings. */
    TextView footnote;
    /** The setting whose value is being typed, or null. */
    private Part typing;

    private static final String SLIDERS_NOTE = " The mark on each slider is stock. Tap a value to type one.";
    private static final String[] NOTES = {
            "Blur needs Android 12; refraction, and vibrancy with it, Android 13." + SLIDERS_NOTE,
            "Clear edge shows in dark mode and end glare in light: touching one switches the stage."
                    + SLIDERS_NOTE,
            "Slide across the colors to preview each, and let go on the one you want. Custom opens a color wheel.",
            "Sizes are in dp, like the rest of Android." + SLIDERS_NOTE,
            "Tap the tabs on the stage to move the selection." + SLIDERS_NOTE,
            "Press and hold a tab on the stage to feel it." + SLIDERS_NOTE,
    };

    View categories() {
        FrameLayout box = new FrameLayout(garage.activity);
        box.setPadding(dp(16), 0, dp(16), 0);
        categorySeg = new Fluid.Segmented(garage.activity, garage.pal, CATEGORIES, 0, 40, 12);
        categorySeg.setListener(this::showCategory);
        box.addView(categorySeg, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        return box;
    }

    void showCategory(int index) {
        garage.category = index;
        // A shorter category would end the page above where it's scrolled to, and the page
        // would drop in one jump: the room at the end takes over the old settings' height
        // first, and gives it up only as far as it's out of sight (see fitTail).
        if (garage.tail != null) {
            ViewGroup.LayoutParams lp = garage.tail.getLayoutParams();
            lp.height += garage.partsList.getHeight();
            garage.tail.setLayoutParams(lp);
        }
        garage.partsList.removeAllViews();
        garage.refreshers.clear();
        for (Part part : garage.parts.get(index)) garage.partsList.addView(partView(part));
        // The new settings' texts and warnings come from the draft as it is now.
        for (Runnable r : garage.refreshers) r.run();
        footnote.setText(NOTES[Math.min(index, NOTES.length - 1)]);
        // Keep the category row in view: back up to it if the old category was scrolled past it.
        int top = garage.categoryRow.getTop() - garage.stageCover();
        if (garage.partsScroll.getScrollY() > top) garage.partsScroll.smoothScrollTo(0, Math.max(0, top));
        garage.partsScroll.post(garage::fitTail);
        // The new settings rise in one after another.
        for (int i = 0; i < garage.partsList.getChildCount(); i++) {
            View child = garage.partsList.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(dp(12));
            child.animate().alpha(1f).translationY(0f).setStartDelay(i * 35L).setDuration(Motion.LONG).setInterpolator(Motion.EASE).start();
        }
    }

    private View partView(Part part) {
        Setting s = part.setting;
        // Touching a setting anywhere points the stage at it, for as long as it's touched.
        LinearLayout box = new LinearLayout(garage.activity) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) garage.setFocus(part);
                boolean handled = super.dispatchTouchEvent(e);
                // A touch nothing in here takes (between two cards) gets no up or cancel: let go now.
                boolean ends = a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL
                        || a == MotionEvent.ACTION_DOWN && !handled;
                if (ends && typing != part) garage.releaseFocus();
                return handled;
            }
        };
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(6), dp(16), dp(6));
        box.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        if (s == LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE) return styleCards(box, part);
        if (s instanceof IntSetting) return sliderPart(box, part, (IntSetting) s);
        if (s instanceof ChoiceSetting) return swatchPart(box, part, (ChoiceSetting) s);
        return switchPart(box, part, (BooleanSetting) s);
    }

    private TextView badge(Part part) {
        if (part.minSdk == 0 || Build.VERSION.SDK_INT >= part.minSdk) return null;
        TextView b = Fluid.text(garage.activity, "Android " + (part.minSdk == 31 ? "12"
                : part.minSdk == 33 ? "13" : String.valueOf(part.minSdk)) + "+", 10, Color.WHITE, Fluid.BOLD);
        b.setBackground(Fluid.pill(garage.warn));
        b.setPadding(dp(7), dp(2), dp(7), dp(2));
        b.setContentDescription("Needs a newer Android, so it won't show on this phone");
        return b;
    }

    /** Play: runs the setting from its value up, down and back, over the part of its range that shows best. */
    private View playButton(Part part, IntSetting s) {
        View play = new View(garage.activity) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path tri = new Path();
            private final RectF square = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                boolean on = garage.sweeping == part;
                p.setColor(on ? garage.accent : garage.trackColor);
                float c = getWidth() / 2f, d = garage.density;
                canvas.drawCircle(c, c, c, p);
                p.setColor(on ? Color.WHITE : garage.textColor);
                if (on) {
                    // Playing: a stop, which a tap is.
                    square.set(c - 4.5f * d, c - 4.5f * d, c + 4.5f * d, c + 4.5f * d);
                    canvas.drawRoundRect(square, 1.5f * d, 1.5f * d, p);
                    return;
                }
                tri.reset();
                tri.moveTo(c - 3.5f * d, c - 5.5f * d);
                tri.lineTo(c + 5.5f * d, c);
                tri.lineTo(c - 3.5f * d, c + 5.5f * d);
                tri.close();
                canvas.drawPath(tri, p);
            }
        };
        play.setContentDescription("Show what " + s.title + " does");
        play.setOnClickListener(v -> garage.playButtons.startSweep(part, s));
        Fluid.press(play, 0.9f, 0.84f);
        garage.refreshers.add(play::invalidate);
        return play;
    }

    /** Puts the cursor in a value and brings up the number keyboard. */
    private void editValue(android.widget.EditText field) {
        field.requestFocus();
        field.selectAll();
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                garage.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
    }

    void hideKeyboard(View view) {
        android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                garage.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    /**
     * A slider setting: a thick pill with its name inside and its value at the end (tap the value
     * to type one), Play beside it, and under it its two ends with the stock value between them,
     * which a tap goes back to.
     */
    private View sliderPart(LinearLayout box, Part part, IntSetting s) {
        LinearLayout row = new LinearLayout(garage.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        SliderBox slider = new SliderBox(part, s);
        row.addView(slider, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        playLp.setMarginStart(dp(8));
        row.addView(playButton(part, s), playLp);
        box.addView(row);

        LinearLayout ends = new LinearLayout(garage.activity);
        ends.setGravity(Gravity.CENTER_VERTICAL);
        ends.setPaddingRelative(dp(14), dp(3), dp(14 + 52), 0);
        TextView lo = Fluid.text(garage.activity, part.lo, 11, garage.subColor, Fluid.MEDIUM);
        lo.setSingleLine(true);
        ends.addView(lo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView badge = badge(part);
        if (badge != null) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.setMarginEnd(dp(4));
            ends.addView(badge, blp);
        }
        TextView stockText = Fluid.text(garage.activity, "Stock " + garage.format(s, s.getDefault()), 11, garage.faintColor, Fluid.MEDIUM);
        stockText.setGravity(Gravity.CENTER);
        stockText.setPadding(dp(6), dp(3), dp(6), dp(3));
        stockText.setContentDescription("Back to stock, " + garage.format(s, s.getDefault()));
        stockText.setOnClickListener(v -> {
            if (garage.value(s) == s.getDefault()) return;
            garage.setFocus(part);
            garage.set(s, s.getDefault());
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            garage.releaseFocus();
        });
        ends.addView(stockText);
        TextView hi = Fluid.text(garage.activity, part.hi, 11, garage.subColor, Fluid.MEDIUM);
        hi.setSingleLine(true);
        hi.setGravity(Gravity.END);
        ends.addView(hi, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(ends);

        View hint = maskHint(part);
        if (hint != null) box.addView(hint);

        int[] last = {Integer.MIN_VALUE};
        garage.refreshers.add(() -> {
            int v = garage.value(s);
            if (v == last[0]) return;
            last[0] = v;
            slider.slider.setValue(v);
            if (!slider.field.hasFocus()) slider.field.setText(String.valueOf(v));
            stockText.setTextColor(v == s.getDefault() ? garage.faintColor : garage.accentInk);
        });
        return box;
    }

    /**
     * A setting's pill slider, with its value typed in place: a tap on the value at its end opens
     * a field there; a tap anywhere else, or a drag, sets it as usual. Dragging shows the value and
     * what it was over the finger, and snaps to stock close to it.
     */
    private final class SliderBox extends FrameLayout {
        final Fluid.PillSlider slider;
        final android.widget.EditText field;
        private final LinearLayout editor;
        private final Part part;
        private final IntSetting s;
        private final int slop;
        private float downX, downY;
        private long downAt;
        private boolean touching;
        private int atDown;

        SliderBox(Part part, IntSetting s) {
            super(garage.activity);
            this.part = part;
            this.s = s;
            slop = android.view.ViewConfiguration.get(garage.activity).getScaledTouchSlop();
            slider = new Fluid.PillSlider(garage.activity, garage.pal, s.title, s.min, s.max, garage.value(s));
            slider.setFormat(v -> garage.format(s, v));
            slider.setStock(s.getDefault());
            int snap = Math.max(1, Math.round((s.max - s.min) * 0.03f));
            slider.setListener((v, fromUser) -> {
                if (!fromUser) return;
                // Keeps the stage on it for as long as it moves.
                garage.setFocus(part);
                // Only under a finger: TalkBack's steps of 1 from stock would snap straight back.
                if (touching && v != s.getDefault() && Math.abs(v - s.getDefault()) <= snap) {
                    v = s.getDefault();
                    slider.setValue(v);
                }
                garage.set(s, v);
                if (touching) {
                    garage.showChip(slider, chipX(v), garage.format(s, v), v == atDown ? "no change" : "was " + garage.format(s, atDown));
                }
            });
            slider.setOnRelease(() -> {
                garage.hideChip();
                // Without a touch, from TalkBack: the box isn't there to let go of the focus.
                if (!touching) garage.releaseFocus();
            });
            slider.setAccessibilityDelegate(new AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.addAction(new AccessibilityNodeInfo.AccessibilityAction(TYPE_ACTION, "Type a value"));
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);
                }

                @Override
                public boolean performAccessibilityAction(View host, int action, Bundle args) {
                    if (action == TYPE_ACTION) {
                        openEditor();
                        return true;
                    }
                    if (action == android.R.id.accessibilityActionSetProgress && args != null) {
                        int to = Math.round(args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE));
                        garage.setFocus(part);
                        garage.set(s, Math.max(s.min, Math.min(s.max, to)));
                        garage.releaseFocus();
                        return true;
                    }
                    return super.performAccessibilityAction(host, action, args);
                }
            });
            addView(slider, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            // The value being typed: an accent pill over the slider's value.
            editor = new LinearLayout(garage.activity);
            // A number then its unit reads that way in every language.
            editor.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            editor.setGravity(Gravity.CENTER_VERTICAL);
            editor.setBackground(Fluid.pill(garage.accent));
            editor.setPadding(dp(12), 0, dp(12), 0);
            field = new android.widget.EditText(garage.activity);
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
            field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                    | (s.min < 0 ? android.text.InputType.TYPE_NUMBER_FLAG_SIGNED : 0));
            field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
            // Only numbers in the setting's range can be typed: a key that would go over the top
            // (or under 0) does nothing. One still on its way up to a higher minimum, like the 4 of
            // 48, is let through and lifted to the minimum when typing ends.
            field.setFilters(new android.text.InputFilter[]{(source, start, end, dest, dstart, dend) -> {
                String next = dest.subSequence(0, dstart) + source.subSequence(start, end).toString()
                        + dest.subSequence(dend, dest.length());
                if (next.isEmpty() || (s.min < 0 && next.equals("-"))) return null;
                try {
                    long v = Long.parseLong(next);
                    if (v > s.max || v < Math.min(0, s.min) || next.length() > String.valueOf(s.max).length() + 1) return "";
                    return null;
                } catch (NumberFormatException e) {
                    return "";
                }
            }});
            field.setContentDescription(s.title + ", type a value from " + s.min + " to " + s.max);
            field.setText(String.valueOf(garage.value(s)));
            editor.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            TextView unit = Fluid.text(garage.activity, "%".equals(s.unit) ? "%" : " " + s.unit, 15, Color.WHITE, Fluid.BOLD);
            editor.addView(unit);
            editor.setVisibility(View.GONE);
            // Over the value, at the end of the line of words above the track.
            FrameLayout.LayoutParams editorLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34),
                    Gravity.END | Gravity.TOP);
            editorLp.setMarginEnd(dp(-6));
            editorLp.topMargin = dp((Fluid.PillSlider.WORDS_DP - 34) / 2f);
            addView(editor, editorLp);

            Runnable commit = () -> {
                String typed = field.getText().toString().trim();
                int v = garage.value(s);
                try {
                    v = Math.max(s.min, Math.min(s.max, Integer.parseInt(typed)));
                } catch (NumberFormatException ignored) {
                }
                field.setText(String.valueOf(v));
                if (v != garage.value(s)) {
                    garage.setFocus(part);
                    garage.set(s, v);
                }
                if (typing == part) typing = null;
                if (garage.focus == part) garage.releaseFocus();
            };
            // The stage follows as you type, once the number is in range.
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
                        int v = Integer.parseInt(e.toString().trim());
                        if (v >= s.min && v <= s.max && v != garage.value(s)) {
                            garage.setFocus(part);
                            garage.set(s, v);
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
                commit.run();
                hideKeyboard(field);
                editor.animate().cancel();
                editor.setVisibility(View.GONE);
            });
        }

        /** Where value {@code v} sits along the slider, for the chip over it. */
        private float chipX(int v) {
            float h = slider.getHeight();
            float f = s.max == s.min ? 0f : (v - s.min) / (float) (s.max - s.min);
            float x = h / 2f + f * (slider.getWidth() - h);
            // The low end is at the start: on the right when laid out right to left.
            return Dims.isRtl(slider) ? slider.getWidth() - x : x;
        }

        void openEditor() {
            typing = part;
            garage.setFocus(part);
            field.setText(String.valueOf(garage.value(s)));
            editor.setVisibility(View.VISIBLE);
            editor.setScaleX(0.8f);
            editor.setScaleY(0.8f);
            editor.setAlpha(0f);
            editor.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.SPRING).start();
            editValue(field);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            if (editor.getVisibility() == View.VISIBLE) return super.dispatchTouchEvent(e);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX();
                    downY = e.getY();
                    downAt = e.getEventTime();
                    touching = true;
                    garage.playButtons.stopSweep();
                    garage.setFocus(part);
                    atDown = garage.value(s);
                    if (super.dispatchTouchEvent(e)) return true;
                    // Not taken (a disabled slider): no up will come to let go.
                    touching = false;
                    garage.releaseFocus();
                    return false;
                case MotionEvent.ACTION_UP: {
                    boolean tap = Math.abs(e.getX() - downX) < slop && Math.abs(e.getY() - downY) < slop
                            && e.getEventTime() - downAt < android.view.ViewConfiguration.getLongPressTimeout();
                    // The value is at the end: on the left when laid out right to left.
                    float fromStart = Dims.isRtl(this) ? getWidth() - e.getX() : e.getX();
                    if (tap && fromStart > getWidth() - dp(76) && e.getY() < dp(Fluid.PillSlider.WORDS_DP + 4)) {
                        // On the value: type one, instead of setting the slider to the far end.
                        MotionEvent cancel = MotionEvent.obtain(e);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(cancel);
                        cancel.recycle();
                        touching = false;
                        openEditor();
                        return true;
                    }
                    boolean handled = super.dispatchTouchEvent(e);
                    touching = false;
                    return handled;
                }
                case MotionEvent.ACTION_CANCEL: {
                    boolean handled = super.dispatchTouchEvent(e);
                    touching = false;
                    return handled;
                }
                default:
                    return super.dispatchTouchEvent(e);
            }
        }
    }

    /** The id of a slider's "Type a value" action for TalkBack; any not used by Android's own. */
    private static final int TYPE_ACTION = 0x7f5a2000;

    /**
     * One slim line under a setting that another one can hide, the same height either way so
     * dragging the other setting never moves the page: a mark, why it's hidden and a fix while
     * it is; a check and a quiet note while it shows.
     */
    private View maskHint(Part part) {
        if (part.masks.isEmpty()) return null;
        Mask first = part.masks.get(0);
        LinearLayout row = new LinearLayout(garage.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(4), 0, 0, 0);
        StatusMark mark = new StatusMark();
        row.addView(mark, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView why = garage.text("", 13, garage.subColor, false);
        // Two lines, so the warning reads whole next to its fix button.
        why.setMaxLines(2);
        why.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams whyLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        whyLp.setMarginStart(dp(8));
        row.addView(why, whyLp);
        TextView fix = Fluid.text(garage.activity, first.fixLabel, 12, Color.WHITE, Fluid.BOLD);
        fix.setGravity(Gravity.CENTER);
        fix.setBackground(Fluid.pill(garage.warn));
        fix.setPadding(dp(12), 0, dp(12), 0);
        fix.setOnClickListener(v -> {
            Mask mask = garage.maskOf(part);
            if (mask == null) return;
            garage.setFocus(part);
            garage.set(mask.by, mask.fixValue);
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            garage.releaseFocus();
        });
        garage.pressable(fix);
        LinearLayout.LayoutParams fixLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(28));
        fixLp.setMarginStart(dp(8));
        row.addView(fix, fixLp);
        // Room for the two lines at any font size, so a longer warning never moves the page.
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(dp(32), 2 * why.getLineHeight() + why.getPaddingTop() + why.getPaddingBottom()));
        lp.topMargin = dp(6);
        row.setLayoutParams(lp);

        // 0 shows, 1 a quiet note, 2 a warning with its fix.
        int[] state = {garage.maskState(part)};
        Runnable look = () -> {
            why.setTextColor(state[0] == 2 ? garage.warn : garage.subColor);
            fix.setVisibility(state[0] == 2 ? View.VISIBLE : View.GONE);
        };
        Runnable update = () -> {
            Mask mask = garage.maskOf(part);
            String hidden = garage.masked(part);
            String text = hidden != null ? hidden
                    : part.maskOk != null ? part.maskOk
                    : "Shows: nothing covers it at " + first.by.title + " " + garage.format(first.by, garage.value(first.by)) + ".";
            if (!text.contentEquals(why.getText())) why.setText(text);
            if (mask != null && !mask.fixLabel.contentEquals(fix.getText())) fix.setText(mask.fixLabel);
            int now = garage.maskState(part);
            if (now == state[0]) return;
            state[0] = now;
            mark.set(now > 0, now == 1, true);
            look.run();
            if (now == 2) {
                fix.setAlpha(0f);
                fix.setScaleX(0.8f);
                fix.setScaleY(0.8f);
                fix.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(240).setInterpolator(Motion.SPRING).start();
            }
        };
        mark.set(state[0] > 0, state[0] == 1, false);
        look.run();
        garage.refreshers.add(update);
        update.run();
        return row;
    }

    /** A small round mark: a "!" or a check, turning from one to the other. */
    private final class StatusMark extends View {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private boolean warn, quiet;

        StatusMark() {
            super(garage.activity);
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
            ink.setColor(Color.WHITE);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void set(boolean warn, boolean animate) {
            set(warn, false, animate);
        }

        /** {@code quiet}: the "!" in grey, for a note rather than a warning. */
        void set(boolean warn, boolean quiet, boolean animate) {
            this.warn = warn;
            this.quiet = quiet;
            animate().cancel();
            if (!animate) {
                setScaleX(1f);
                setScaleY(1f);
                invalidate();
                return;
            }
            setScaleX(0.5f);
            setScaleY(0.5f);
            animate().scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.SPRING).start();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), c = w / 2f, d = garage.density;
            fill.setColor(!warn ? garage.good : quiet ? garage.faintColor : garage.warn);
            canvas.drawCircle(c, h / 2f, Math.min(w, h) / 2f, fill);
            ink.setStrokeWidth(1.8f * d);
            path.reset();
            if (warn) {
                canvas.drawLine(c, h / 2f - 4 * d, c, h / 2f + 0.5f * d, ink);
                canvas.drawPoint(c, h / 2f + 3.5f * d, ink);
            } else {
                path.moveTo(c - 3.5f * d, h / 2f);
                path.lineTo(c - 1 * d, h / 2f + 2.5f * d);
                path.lineTo(c + 3.8f * d, h / 2f - 2.8f * d);
                canvas.drawPath(path, ink);
            }
        }
    }

    static void bump(View view) {
        view.animate().cancel();
        view.setScaleX(0.9f);
        view.setScaleY(0.9f);
        view.animate().scaleX(1f).scaleY(1f).setDuration(Motion.BASE).setInterpolator(Motion.SPRING).start();
    }

    private View switchPart(LinearLayout box, Part part, BooleanSetting s) {
        box.setPadding(0, 0, 0, 0);
        SpringSwitch toggle = new SpringSwitch(garage.activity, garage.pal.dark, garage.accent);
        toggle.setChecked(garage.value(s) != 0, false);
        toggle.setContentDescription(s.title);
        toggle.setListener(checked -> {
            garage.setFocus(part);
            garage.set(s, checked ? 1 : 0);
            garage.releaseFocus();
        });
        LinearLayout row = Fluid.switchRow(garage.activity, garage.pal, s.title, s.summary, toggle);
        box.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        View hint = maskHint(part);
        if (hint != null) {
            // The row has its own padding; the hint lines up with its text.
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) hint.getLayoutParams();
            lp.setMarginStart(dp(16));
            lp.setMarginEnd(dp(16));
            lp.topMargin = 0;
            lp.bottomMargin = dp(10);
            box.addView(hint);
        }
        garage.refreshers.add(() -> {
            boolean on = garage.value(s) != 0;
            if (toggle.isChecked() != on) toggle.setChecked(on, true);
        });
        return box;
    }

    private View swatchPart(LinearLayout box, Part part, ChoiceSetting s) {
        box.setPadding(dp(6), dp(4), dp(6), dp(6));
        Swatches swatches = new Swatches(part, s);
        box.addView(swatches, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        View wheel = customWheel(part, s);
        box.addView(wheel);
        garage.refreshers.add(() -> {
            swatches.invalidate();
            if (Build.VERSION.SDK_INT >= 30) swatches.setStateDescription(garage.format(s, garage.value(s)));
            boolean custom = s.isCustom(garage.value(s));
            if (custom != (wheel.getVisibility() == View.VISIBLE)) {
                wheel.setVisibility(custom ? View.VISIBLE : View.GONE);
                if (custom) {
                    wheel.setAlpha(0f);
                    wheel.animate().alpha(1f).setDuration(Motion.BASE).setInterpolator(Motion.EASE).start();
                }
            }
        });
        return box;
    }

    /** The Custom tint's color, as the draft has it. */
    private int customColor(ChoiceSetting s) {
        Integer c = garage.draft.get(s.customKey());
        return (c != null ? c : s.getCustomColor()) | 0xFF000000;
    }

    private int customIndex(ChoiceSetting s) {
        for (int i = 0; i < s.labels.length; i++) if (s.isCustom(i)) return i;
        return -1;
    }

    /** A color wheel and brightness bar for the Custom tint, shown while it's the tint. */
    private View customWheel(Part part, ChoiceSetting s) {
        LinearLayout panel = new LinearLayout(garage.activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(10), 0, dp(10), 0);
        ColorWheelView wheel = new ColorWheelView(garage.activity);
        LinearLayout.LayoutParams wheelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        wheelLp.topMargin = dp(10);
        panel.addView(wheel, wheelLp);
        ColorWheelView.BrightnessBar brightness = new ColorWheelView.BrightnessBar(garage.activity);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        barLp.topMargin = dp(6);
        panel.addView(brightness, barLp);
        wheel.attach(brightness);
        wheel.setColor(customColor(s));
        // The color it shows: a build, Undo or Reset that brings another one moves it there.
        int[] shown = {customColor(s) | 0xFF000000};
        garage.refreshers.add(() -> {
            int color = customColor(s) | 0xFF000000;
            if (color == shown[0]) return;
            shown[0] = color;
            wheel.setColor(color);
        });
        wheel.setListener((color, fromUser) -> {
            if (!fromUser) return;
            shown[0] = color | 0xFF000000;
            garage.draft.put(s.customKey(), color | 0xFF000000);
            int custom = customIndex(s);
            if (custom >= 0 && garage.value(s) != custom) garage.draft.put(s.key, custom);
            garage.changed();
        });
        wheel.setContentDescription("Custom tint color wheel");
        panel.setVisibility(s.isCustom(garage.value(s)) ? View.VISIBLE : View.GONE);
        return panel;
    }

    /**
     * The tints as a grid of circles, five to a row, each named under it and the chosen one ringed
     * with a check. Slide across them to put each on the stage, let go to keep it.
     */
    private final class Swatches extends View {
        private static final int COLUMNS = 5;
        private final Part part;
        private final ChoiceSetting s;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path check = new Path();
        /** The Custom circle's rainbow rim, made once its place is known. */
        private android.graphics.Shader rainbow;
        private int hover = -1;
        private int atDown;

        Swatches(Part part, ChoiceSetting s) {
            super(garage.activity);
            this.part = part;
            this.s = s;
            label.setTextAlign(Paint.Align.CENTER);
            // The names are words to read: they grow with the font size, like the rest of the page's.
            label.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 12,
                    garage.activity.getResources().getDisplayMetrics()));
            float d = garage.density;
            check.moveTo(-4.2f * d, 0.3f * d);
            check.lineTo(-1.3f * d, 3.2f * d);
            check.lineTo(4.4f * d, -2.8f * d);
            setContentDescription("Tint");
        }

        private float rowHeight() {
            // Room for names bigger than 12dp, with large text.
            return 74 * garage.density + Math.max(0f, (label.getTextSize() - 12 * garage.density) * 1.2f);
        }

        private float centerX(int k) {
            float x = (k % COLUMNS + 0.5f) * getWidth() / (float) COLUMNS;
            // The first tint is at the start: on the right when laid out right to left.
            return Dims.isRtl(this) ? getWidth() - x : x;
        }

        private float centerY(int k) {
            return 14 * garage.density + (k / COLUMNS) * rowHeight() + 20 * garage.density;
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int rows = (s.labels.length + COLUMNS - 1) / COLUMNS;
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), Math.round(14 * garage.density + rows * rowHeight()));
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            super.onSizeChanged(w, h, oldW, oldH);
            int custom = customIndex(s);
            rainbow = custom < 0 ? null : new android.graphics.SweepGradient(centerX(custom), centerY(custom),
                    new int[]{SystemColors.PINK, SystemColors.YELLOW, SystemColors.GREEN, SystemColors.BLUE, SystemColors.PURPLE, SystemColors.PINK}, null);
        }

        // To TalkBack: the tint chosen, and swipes up or down step through the others.
        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            if (Build.VERSION.SDK_INT >= 30) info.setStateDescription(garage.format(s, garage.value(s)));
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            int k = garage.value(s);
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) k++;
            else if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) k--;
            else return super.performAccessibilityAction(action, arguments);
            k = Math.floorMod(k, s.labels.length);
            garage.setFocus(part);
            garage.set(s, k);
            garage.releaseFocus();
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float d = garage.density, r0 = 20 * d;
            int chosen = garage.value(s);
            for (int i = 0; i < s.labels.length; i++) {
                float cx = centerX(i), cy = centerY(i);
                float r = r0 * (i == hover ? 1.12f : 1f);
                boolean on = i == chosen;
                if (on) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2 * d);
                    paint.setColor(garage.accent);
                    canvas.drawCircle(cx, cy, r + 4.5f * d, paint);
                }
                if (i == 0) {
                    // None: an empty ring, struck through.
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.5f * d);
                    paint.setColor(garage.pal.off);
                    canvas.drawCircle(cx, cy, r - 0.75f * d, paint);
                    paint.setStrokeWidth(2 * d);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setColor(garage.bad);
                    float k = 9.2f * d * (r / r0);
                    canvas.drawLine(cx - k, cy + k, cx + k, cy - k, paint);
                    paint.setStrokeCap(Paint.Cap.BUTT);
                } else {
                    int color = s.isCustom(i) ? customColor(s) : s.colorAt(i);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(color);
                    canvas.drawCircle(cx, cy, r, paint);
                    if (s.isCustom(i) && rainbow != null) {
                        // A rainbow rim: this one is any color, picked on a wheel.
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(3 * d);
                        paint.setShader(rainbow);
                        canvas.drawCircle(cx, cy, r - 1.5f * d, paint);
                        paint.setShader(null);
                    } else if (Color.red(color) > 225 && Color.green(color) > 225 && Color.blue(color) > 225) {
                        // White on a light card: a thin edge so it shows.
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(1.5f * d);
                        paint.setColor(garage.pal.off);
                        canvas.drawCircle(cx, cy, r - 0.75f * d, paint);
                    }
                }
                if (on) {
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(0x59000000);
                    canvas.drawCircle(cx, cy, 9 * d, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.2f * d);
                    paint.setStrokeCap(Paint.Cap.ROUND);
                    paint.setStrokeJoin(Paint.Join.ROUND);
                    paint.setColor(Color.WHITE);
                    canvas.save();
                    canvas.translate(cx, cy);
                    canvas.drawPath(check, paint);
                    canvas.restore();
                    paint.setStrokeCap(Paint.Cap.BUTT);
                }
                label.setTypeface(on ? Fluid.BOLD : Fluid.MEDIUM);
                label.setColor(on ? garage.accentInk : garage.subColor);
                canvas.drawText(s.labels[i], cx, cy + r0 + 8 * d - label.ascent(), label);
            }
        }

        private int optionAt(float x, float y) {
            if (Dims.isRtl(this)) x = getWidth() - x;
            int col = Math.max(0, Math.min(COLUMNS - 1, (int) (x / Math.max(1f, getWidth() / (float) COLUMNS))));
            int row = Math.max(0, (int) ((y - 4 * garage.density) / rowHeight()));
            return Math.max(0, Math.min(s.labels.length - 1, row * COLUMNS + col));
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            return scrub.onTouch(e);
        }

        private final Scrub scrub = garage.new Scrub(this, new ScrubHost() {
            @Override
            public void scrubStart(float x, float y) {
                atDown = garage.value(s);
                garage.setFocus(part);
                hoverOn(optionAt(x, y));
            }

            @Override
            public void scrubMove(float x, float y) {
                hoverOn(optionAt(x, y));
            }

            @Override
            public void scrubEnd(boolean keep) {
                // The tint under the finger is already on the stage: letting go keeps it.
                if (keep) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                else garage.set(s, atDown);
                hover = -1;
                garage.hideChip();
                garage.releaseFocus();
                invalidate();
            }
        });

        /** Puts the tint under the finger on the stage, with its name above the finger. */
        private void hoverOn(int k) {
            if (k != hover) {
                if (hover != -1) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                hover = k;
                garage.set(s, k);
                invalidate();
            }
            garage.showChip(this, centerX(k), s.labels[k], k == atDown ? "now" : "was " + s.labels[atDown]);
        }
    }

    /** Two cards to pick how a pressed tab moves, each with a radio dot. */
    private View styleCards(LinearLayout box, Part part) {
        box.setPadding(dp(16), dp(10), dp(16), dp(6));
        LinearLayout row = new LinearLayout(garage.activity);
        row.setBaselineAligned(false);
        String[][] cards = {{"iOS", "Grey capsule, glides along the bar"}, {"southstar21", "Swells into a drop, bar leans in"}};
        List<View> views = new ArrayList<>();
        List<RadioDot> dots = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            int on = i;
            LinearLayout card = new LinearLayout(garage.activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            LinearLayout top = new LinearLayout(garage.activity);
            top.setGravity(Gravity.CENTER_VERTICAL);
            RadioDot dot = new RadioDot();
            top.addView(dot, new LinearLayout.LayoutParams(dp(18), dp(18)));
            TextView name = Fluid.text(garage.activity, cards[i][0], 15, garage.textColor, Fluid.BOLD);
            name.setPaddingRelative(dp(8), 0, 0, 0);
            name.setSingleLine(true);
            name.setEllipsize(TextUtils.TruncateAt.END);
            top.addView(name);
            card.addView(top);
            TextView sub = Fluid.text(garage.activity, cards[i][1], 12, garage.subColor, Typeface.DEFAULT);
            sub.setLineSpacing(0, 1.2f);
            sub.setPadding(0, dp(6), 0, 0);
            card.addView(sub);
            card.setContentDescription(cards[i][0] + " style: " + cards[i][1]);
            card.setOnClickListener(v -> {
                garage.setFocus(part);
                garage.set(part.setting, on);
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                garage.releaseFocus();
            });
            garage.pressable(card);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i == 1) lp.setMarginStart(dp(10));
            row.addView(card, lp);
            views.add(card);
            dots.add(dot);
        }
        box.addView(row);
        int[] last = {-1};
        garage.refreshers.add(() -> {
            int v = garage.value(part.setting);
            if (v == last[0]) return;
            last[0] = v;
            for (int i = 0; i < views.size(); i++) {
                boolean on = i == v;
                GradientDrawable d = new GradientDrawable();
                d.setCornerRadius(dp(18));
                d.setStroke(on ? dp(2) : Math.max(1, dp(1)), on ? garage.accent : garage.pal.off);
                views.get(i).setBackground(d);
                views.get(i).setSelected(on);
                dots.get(i).set(on);
            }
        });
        return box;
    }

    /** A radio button's dot: a ring, filled in the middle while chosen. */
    private final class RadioDot extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean on;

        RadioDot() {
            super(garage.activity);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void set(boolean on) {
            if (this.on == on) return;
            this.on = on;
            if (on) {
                setScaleX(0.7f);
                setScaleY(0.7f);
                animate().scaleX(1f).scaleY(1f).setDuration(300).setInterpolator(Motion.SPRING).start();
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float c = getWidth() / 2f, d = garage.density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * d);
            paint.setColor(on ? garage.accent : garage.pal.off);
            canvas.drawCircle(c, c, c - d, paint);
            if (!on) return;
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(c, c, 5 * d, paint);
        }
    }

    private int dp(float value) {
        return garage.dp(value);
    }
}
