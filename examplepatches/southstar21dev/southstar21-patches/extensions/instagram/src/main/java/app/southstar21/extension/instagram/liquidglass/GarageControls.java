package app.southstar21.extension.instagram.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.SweepGradient;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.ui.ColorWheelView;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.ExpressiveShapes;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.shared.settings.Tr;

/** A garage's settings: one card for the open category, with a control for each of its items. */
final class GarageControls {
    private final Garage garage;
    /** The setting whose value is being typed, or null. */
    private GarageItem typing;

    GarageControls(Garage garage) {
        this.garage = garage;
    }

    View page(GarageItem.Category category) {
        LinearLayout page = new LinearLayout(garage.activity);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(Garage.SIDE_DP), dp(8), dp(Garage.SIDE_DP), 0);
        // The ring around a bar's picture reaches out of the page's sides.
        page.setClipToPadding(false);
        page.setClipChildren(false);
        String note = garage.kind.note();
        if (note != null) page.addView(garage.looks.note(note));
        LinearLayout card = new LinearLayout(garage.activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(garage.activity, garage.pal, 26));
        card.setPadding(0, dp(8), 0, dp(8));
        for (GarageItem item : category.items) {
            // The bars are pictures, on the page itself.
            if (item.setting == LiquidGlassNavBarPatch.EXPRESSIVE_BAR) page.addView(garage.looks.bars());
            else card.addView(row(category, item));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        page.addView(card, lp);
        garage.refreshers.add(() -> {
            boolean any = false;
            for (int i = 0; i < card.getChildCount(); i++) any |= card.getChildAt(i).getVisibility() == View.VISIBLE;
            card.setVisibility(any ? View.VISIBLE : View.GONE);
        });
        return page;
    }

    private View row(GarageItem.Category category, GarageItem item) {
        Setting s = item.setting;
        // Touching a setting anywhere has the stage show it, for as long as it's touched.
        LinearLayout box = new LinearLayout(garage.activity) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) garage.setFocus(item);
                boolean handled = super.dispatchTouchEvent(e);
                // A touch nothing in here takes gets no up or cancel: let go now.
                boolean ends = a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL
                        || a == MotionEvent.ACTION_DOWN && !handled;
                if (ends && typing != item) garage.releaseFocus();
                return handled;
            }
        };
        box.setOrientation(LinearLayout.VERTICAL);
        box.setTag(item);
        box.setPadding(dp(20), dp(8), dp(20), dp(8));
        if (s instanceof IntSetting) slider(box, item, (IntSetting) s);
        else if (s == ExpressiveLook.SHAPE) shapes(box, item);
        else if (s instanceof ChoiceSetting && ((ChoiceSetting) s).colors != null) colors(box, item, (ChoiceSetting) s);
        else if (s instanceof ChoiceSetting) choice(box, item, ((ChoiceSetting) s).labels);
        else if (item.names != null) choice(box, item, item.names);
        else toggle(box, item, (BooleanSetting) s);
        boolean works = Build.VERSION.SDK_INT >= item.minSdk;
        if (!works) {
            box.addView(small(Tr.f("Needs Android %s or newer, so it won't show on this phone.",
                    item.minSdk == 31 ? "12" : "13"), garage.pal.sub));
        } else if (!item.masks.isEmpty()) {
            box.addView(hiddenBy(category, item));
        }
        garage.refreshers.add(() -> {
            int visible = item.isShown(garage) ? View.VISIBLE : View.GONE;
            if (box.getVisibility() != visible) box.setVisibility(visible);
        });
        return box;
    }

    /** Lights a setting up for a moment, so the eye finds it. */
    void flash(GarageItem item) {
        View row = garage.scroll.findViewWithTag(item);
        if (row == null) return;
        row.requestRectangleOnScreen(new android.graphics.Rect(0, 0, row.getWidth(), row.getHeight()));
        garage.setFocus(item);
        garage.releaseFocus();
        GradientDrawable lit = (GradientDrawable) Garage.round((garage.accent & 0x00FFFFFF) | 0x24000000, dp(20));
        row.setBackground(lit);
        garage.handler.postDelayed(() -> row.setBackground(null), 1400);
    }

    private TextView small(String text, int color) {
        TextView t = Fluid.text(garage.activity, text, 13, color, Fluid.REGULAR);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(0, dp(2), 0, dp(4));
        return t;
    }

    /** Says that another setting hides this one, with a tap to fix it; nothing while it shows. */
    private View hiddenBy(GarageItem.Category category, GarageItem item) {
        LinearLayout row = new LinearLayout(garage.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Garage.round(garage.pal.accentTint, dp(16)));
        row.setPaddingRelative(dp(14), dp(6), dp(6), dp(6));
        TextView why = Fluid.text(garage.activity, "", 13, garage.pal.text, Fluid.REGULAR);
        row.addView(why, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView fix = Fluid.text(garage.activity, "", 13, garage.pal.accentInk, Fluid.BOLD);
        fix.setGravity(Gravity.CENTER);
        fix.setPadding(dp(12), dp(9), dp(10), dp(9));
        Fluid.press(fix);
        row.addView(fix);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(6));
        row.setLayoutParams(lp);
        row.setVisibility(View.GONE);
        fix.setOnClickListener(v -> {
            GarageItem.Mask mask = item.mask(garage);
            if (mask == null) return;
            Garage.tick(v);
            garage.set(mask.by, mask.fixTo);
        });
        garage.refreshers.add(() -> {
            // Never while a finger is on the page: the setting under it would move.
            if (garage.touching) return;
            GarageItem.Mask mask = item.mask(garage);
            // Said once a page: a setting further up that the same one hides says it already.
            for (GarageItem other : category.items) {
                if (mask == null || other == item) break;
                GarageItem.Mask said = other.isShown(garage) ? other.mask(garage) : null;
                if (said != null && said.by == mask.by) mask = null;
            }
            row.setVisibility(mask != null ? View.VISIBLE : View.GONE);
            if (mask == null) return;
            why.setText(Tr.f(mask.why, garage.format(mask.by, garage.value(mask.by))));
            fix.setText(Tr.t(mask.fix));
        });
        return row;
    }

    private TextView title(LinearLayout box, String text) {
        TextView t = Fluid.text(garage.activity, text, 16, garage.pal.text, Fluid.REGULAR);
        box.addView(t);
        return t;
    }

    // region Switches and choices

    private void toggle(LinearLayout box, GarageItem item, BooleanSetting s) {
        box.setPadding(0, 0, 0, 0);
        SpringSwitch toggle = new SpringSwitch(garage.activity, garage.pal.dark, garage.accent);
        toggle.setChecked(garage.value(s) != 0, false);
        toggle.setContentDescription(Tr.t(s.title));
        toggle.setListener(checked -> {
            garage.setFocus(item);
            garage.set(s, checked ? 1 : 0);
            garage.releaseFocus();
        });
        LinearLayout row = Fluid.switchRow(garage.activity, garage.pal, s.title, s.summary, toggle);
        row.setPaddingRelative(dp(20), dp(10), dp(18), dp(10));
        box.addView(row);
        garage.refreshers.add(() -> {
            boolean on = garage.value(s) != 0;
            if (toggle.isChecked() != on) toggle.setChecked(on, true);
        });
    }

    private void choice(LinearLayout box, GarageItem item, String[] names) {
        title(box, item.names != null ? "When you press it" : item.setting.title);
        Fluid.Segmented pick = new Fluid.Segmented(garage.activity, garage.pal, names, garage.value(item.setting), 44, 14);
        pick.setListener(i -> garage.set(item.setting, i));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        lp.setMargins(0, dp(10), 0, dp(4));
        box.addView(pick, lp);
        garage.refreshers.add(() -> pick.setChosen(garage.value(item.setting), true));
    }

    /** The open tab's shape, each as itself. */
    private void shapes(LinearLayout box, GarageItem item) {
        title(box, item.setting.title);
        ChoiceSetting s = (ChoiceSetting) item.setting;
        Grid grid = new Grid(7);
        for (int i = 0; i < s.labels.length; i++) {
            int index = i;
            grid.add(new Pick(s.labels[i], (canvas, paint, c, r, k) -> {
                paint.setColor(ColorMath.mix(garage.pal.track, garage.accent, k));
                Path path = new Path();
                if (index == 0) {
                    // One of each: four small ones.
                    int[] some = {ExpressiveShapes.COOKIE_9, ExpressiveShapes.SUNNY, ExpressiveShapes.CLOVER, ExpressiveShapes.COOKIE_4};
                    for (int n = 0; n < 4; n++) {
                        ExpressiveShapes.path(path, some[n], some[n], 0f, c + (n % 2 == 0 ? -0.5f : 0.5f) * r,
                                c + (n < 2 ? -0.5f : 0.5f) * r, r * 0.45f, 0f);
                        canvas.drawPath(path, paint);
                    }
                    return;
                }
                int shape = ExpressiveLook.shapeAt(index);
                ExpressiveShapes.path(path, shape, shape, 0f, c, c, r, 0f);
                canvas.drawPath(path, paint);
            }, false, () -> {
                garage.set(s, index);
                garage.releaseFocus();
            }));
        }
        box.addView(grid);
        garage.refreshers.add(() -> grid.choose(garage.value(s)));
    }

    // endregion

    // region Colors

    private void colors(LinearLayout box, GarageItem item, ChoiceSetting s) {
        box.setPadding(dp(12), dp(8), dp(12), dp(4));
        Grid grid = new Grid(6);
        for (int i = 0; i < s.labels.length; i++) {
            int index = i;
            grid.add(new Pick(s.labels[i], (canvas, paint, c, r, k) -> swatch(canvas, paint, s, index, c, r), true, () -> garage.set(s, index)));
        }
        box.addView(grid);
        View wheel = wheel(s);
        box.addView(wheel);
        garage.refreshers.add(() -> {
            grid.choose(garage.value(s));
            boolean custom = s.isCustom(garage.value(s));
            if (custom == (wheel.getVisibility() == View.VISIBLE)) return;
            wheel.setVisibility(custom ? View.VISIBLE : View.GONE);
            if (!custom) return;
            wheel.setAlpha(0f);
            wheel.animate().alpha(1f).setDuration(Motion.BASE).setInterpolator(Motion.EASE).start();
        });
    }

    private void swatch(Canvas canvas, Paint paint, ChoiceSetting s, int index, float c, float r) {
        float d = garage.density;
        if (index == 0 && garage.kind.expressive) {
            // The phone's own colors: two of them, side by side.
            ExpressiveColors now = ExpressiveColors.of(garage.activity, 0, 0, garage.pal.dark);
            paint.setColor(now.primary);
            canvas.drawArc(c - r, c - r, c + r, c + r, 90, 180, true, paint);
            paint.setColor(now.primaryContainer);
            canvas.drawArc(c - r, c - r, c + r, c + r, 270, 180, true, paint);
            return;
        }
        if (index == 0) {
            // None: an empty ring, struck through.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * d);
            paint.setColor(garage.pal.off);
            canvas.drawCircle(c, c, r - d, paint);
            float k = (r - d) * 0.707f;
            canvas.drawLine(c - k, c + k, c + k, c - k, paint);
            paint.setStyle(Paint.Style.FILL);
            return;
        }
        int color = s.isCustom(index) ? customColor(s) : s.colorAt(index);
        paint.setColor(color);
        canvas.drawCircle(c, c, r, paint);
        paint.setStyle(Paint.Style.STROKE);
        if (s.isCustom(index)) {
            // A rainbow rim: this one is any color, picked on a wheel.
            paint.setStrokeWidth(3.5f * d);
            paint.setShader(new SweepGradient(c, c, new int[]{0xFFFF3B30, 0xFFFFD60A, 0xFF34C759, 0xFF32ADE6,
                    0xFF5E5CE6, 0xFFFF2D55, 0xFFFF3B30}, null));
            canvas.drawCircle(c, c, r - 1.75f * d, paint);
            paint.setShader(null);
        } else if (ColorMath.luminance(color) > 0.9f) {
            // White on a light card: a thin edge so it shows.
            paint.setStrokeWidth(1.5f * d);
            paint.setColor(garage.pal.off);
            canvas.drawCircle(c, c, r - 0.75f * d, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    /** The Custom color, as the draft has it. */
    private int customColor(ChoiceSetting s) {
        Integer c = garage.draft.get(s.customKey());
        return (c != null ? c : s.getCustomColor()) | 0xFF000000;
    }

    private View wheel(ChoiceSetting s) {
        LinearLayout panel = new LinearLayout(garage.activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8), dp(6), dp(8), dp(10));
        ColorWheelView wheel = new ColorWheelView(garage.activity);
        panel.addView(wheel, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        ColorWheelView.BrightnessBar brightness = new ColorWheelView.BrightnessBar(garage.activity);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        barLp.topMargin = dp(6);
        panel.addView(brightness, barLp);
        wheel.attach(brightness);
        // The color it shows: a look or Discard that brings another one moves it there.
        int[] shown = {customColor(s)};
        wheel.setColor(shown[0]);
        garage.refreshers.add(() -> {
            int color = customColor(s);
            if (color == shown[0]) return;
            shown[0] = color;
            wheel.setColor(color);
        });
        wheel.setListener((color, fromUser) -> {
            if (!fromUser) return;
            shown[0] = color | 0xFF000000;
            garage.draft.put(s.customKey(), shown[0]);
            garage.changed();
        });
        wheel.setContentDescription(Tr.t("Custom color wheel"));
        panel.setVisibility(s.isCustom(garage.value(s)) ? View.VISIBLE : View.GONE);
        return panel;
    }

    // endregion

    // region Things to pick from

    private interface Drawing {
        /** @param chosen 0 to 1 */
        void draw(Canvas canvas, Paint paint, float center, float radius, float chosen);
    }

    /** One to pick: a drawing with its name under it, ringed when it's the one. */
    private final class Pick extends LinearLayout {
        private final TextView name;
        private final View art;
        private float chosen;
        private android.animation.ValueAnimator anim;
        private boolean set;

        Pick(String label, Drawing drawing, boolean ringed, Runnable then) {
            super(garage.activity);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            setPadding(0, dp(6), 0, dp(6));
            art = new View(garage.activity) {
                private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

                @Override
                protected void onDraw(Canvas canvas) {
                    float c = getWidth() / 2f, d = garage.density, k = Math.max(0f, Math.min(1f, chosen));
                    if (ringed && k > 0f) {
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(2.5f * d);
                        paint.setColor(garage.accent);
                        paint.setAlpha(Math.round(255 * k));
                        canvas.drawCircle(c, c, c - 1.25f * d - (1f - k) * 3 * d, paint);
                        paint.setStyle(Paint.Style.FILL);
                    }
                    drawing.draw(canvas, paint, c, ringed ? c - 5.5f * d : (c - 2 * d) * (0.9f + 0.1f * k), k);
                }
            };
            addView(art, new LayoutParams(dp(ringed ? 46 : 42), dp(ringed ? 46 : 42)));
            name = Fluid.text(garage.activity, label, 12, garage.pal.sub, Fluid.MEDIUM);
            name.setSingleLine(true);
            name.setGravity(Gravity.CENTER);
            LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(4);
            addView(name, lp);
            setContentDescription(Tr.t(label));
            setOnClickListener(v -> {
                Garage.tick(v);
                then.run();
            });
            Fluid.press(this, 0.92f, 0.92f);
        }

        void choose(boolean on) {
            // Colors can change under it.
            art.invalidate();
            if (set && isSelected() == on) return;
            boolean animate = set;
            set = true;
            setSelected(on);
            name.setTextColor(on ? garage.pal.accentInk : garage.pal.sub);
            name.setTypeface(on ? Fluid.BOLD : Fluid.MEDIUM);
            if (anim != null) anim.cancel();
            if (!animate) {
                chosen = on ? 1f : 0f;
                return;
            }
            anim = android.animation.ValueAnimator.ofFloat(chosen, on ? 1f : 0f);
            anim.setDuration(220);
            anim.setInterpolator(Motion.EASE);
            anim.addUpdateListener(a -> {
                chosen = (float) a.getAnimatedValue();
                art.invalidate();
            });
            anim.start();
        }
    }

    /** Rows of things to pick from, {@code columns} to a row. */
    private final class Grid extends LinearLayout {
        private final int columns;
        private final java.util.List<Pick> picks = new java.util.ArrayList<>();
        private LinearLayout row;

        Grid(int columns) {
            super(garage.activity);
            this.columns = columns;
            setOrientation(VERTICAL);
        }

        void add(Pick pick) {
            if (picks.size() % columns == 0) {
                row = new LinearLayout(garage.activity);
                for (int i = 0; i < columns; i++) row.addView(new View(garage.activity), new LayoutParams(0, 1, 1f));
                addView(row);
            }
            int at = picks.size() % columns;
            row.removeViewAt(at);
            row.addView(pick, at, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            picks.add(pick);
        }

        void choose(int index) {
            for (int i = 0; i < picks.size(); i++) picks.get(i).choose(i == index);
        }
    }

    // endregion

    // region Sliders

    private void slider(LinearLayout box, GarageItem item, IntSetting s) {
        SliderBox slider = new SliderBox(item, s);
        box.addView(slider);
        garage.refreshers.add(() -> {
            int v = garage.value(s);
            if (slider.shown == v) return;
            slider.shown = v;
            slider.slider.setValue(v);
            if (!slider.field.hasFocus()) slider.field.setText(String.valueOf(v));
        });
    }

    /** The id of a slider's "Type a value" action for TalkBack; any not used by Android's own. */
    private static final int TYPE_ACTION = 0x7f5a2000;

    /** A slider whose value can be typed too, by a tap on it. It holds a little at the usual value. */
    private final class SliderBox extends FrameLayout {
        final Fluid.PillSlider slider;
        final EditText field;
        int shown;
        private final LinearLayout editor;
        private final GarageItem item;
        private final IntSetting s;
        private final int slop;
        private float downX, downY;
        private long downAt;
        private boolean held;

        SliderBox(GarageItem item, IntSetting s) {
            super(garage.activity);
            this.item = item;
            this.s = s;
            slop = android.view.ViewConfiguration.get(garage.activity).getScaledTouchSlop();
            shown = garage.value(s);
            slider = new Fluid.PillSlider(garage.activity, garage.pal, s.title, s.min, s.max, shown);
            slider.setFormat(v -> garage.format(s, v));
            slider.setStock(s.getDefault());
            int snap = Math.max(1, Math.round((s.max - s.min) * 0.03f));
            slider.setListener((v, fromUser) -> {
                if (!fromUser) return;
                garage.setFocus(item);
                // Only under a finger: TalkBack's steps of 1 from the usual value would snap straight back.
                if (held && v != s.getDefault() && Math.abs(v - s.getDefault()) <= snap) {
                    v = s.getDefault();
                    slider.setValue(v);
                }
                shown = v;
                garage.set(s, v);
            });
            slider.setOnRelease(() -> {
                // Without a touch, from TalkBack: the box isn't there to let go of the focus.
                if (!held) garage.releaseFocus();
            });
            slider.setAccessibilityDelegate(new AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.addAction(new AccessibilityNodeInfo.AccessibilityAction(TYPE_ACTION, Tr.t("Type a value")));
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);
                }

                @Override
                public boolean performAccessibilityAction(View host, int action, Bundle args) {
                    if (action == TYPE_ACTION) {
                        openEditor();
                        return true;
                    }
                    if (action == android.R.id.accessibilityActionSetProgress && args != null) {
                        set(Math.round(args.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)));
                        garage.releaseFocus();
                        return true;
                    }
                    return super.performAccessibilityAction(host, action, args);
                }
            });
            addView(slider, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // The value being typed: an accent pill over the slider's value.
            int ink = garage.pal.onAccent();
            editor = new LinearLayout(garage.activity);
            // A number then its unit reads that way in every language.
            editor.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            editor.setGravity(Gravity.CENTER_VERTICAL);
            editor.setBackground(Fluid.pill(garage.accent));
            editor.setPadding(dp(12), 0, dp(12), 0);
            field = new EditText(garage.activity);
            field.setBackground(null);
            field.setPadding(0, 0, 0, 0);
            field.setIncludeFontPadding(false);
            field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            field.setTextColor(ink);
            field.setTypeface(Fluid.BOLD);
            field.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            field.setSingleLine(true);
            field.setSelectAllOnFocus(true);
            field.setHighlightColor((ink & 0x00FFFFFF) | 0x66000000);
            field.setMinWidth(dp(14));
            if (Build.VERSION.SDK_INT >= 29) {
                GradientDrawable cursor = new GradientDrawable();
                cursor.setColor(ink);
                cursor.setSize(dp(2), dp(18));
                field.setTextCursorDrawable(cursor);
            }
            field.setInputType(InputType.TYPE_CLASS_NUMBER);
            field.setImeOptions(EditorInfo.IME_ACTION_DONE);
            // Nothing over the top can be typed. A number still on its way up to a higher minimum,
            // like the 4 of 48, is let through and lifted to the minimum when typing ends.
            field.setFilters(new android.text.InputFilter[]{(source, start, end, dest, dstart, dend) -> {
                String next = dest.subSequence(0, dstart) + source.subSequence(start, end).toString()
                        + dest.subSequence(dend, dest.length());
                try {
                    return next.isEmpty() || Long.parseLong(next) <= s.max ? null : "";
                } catch (NumberFormatException e) {
                    return "";
                }
            }});
            field.setContentDescription(Tr.f("%1$s, type a value from %2$s to %3$s", Tr.t(s.title), s.min, s.max));
            field.setText(String.valueOf(shown));
            editor.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
            editor.addView(Fluid.text(garage.activity, "%".equals(s.unit) ? "%" : " " + s.unit, 15, ink, Fluid.BOLD));
            editor.setVisibility(GONE);
            LayoutParams editorLp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34), Gravity.END | Gravity.TOP);
            editorLp.setMarginEnd(dp(-6));
            editorLp.topMargin = dp((Fluid.PillSlider.WORDS_DP - 34) / 2f);
            addView(editor, editorLp);
            field.setOnEditorActionListener((v, action, event) -> {
                field.clearFocus();
                return true;
            });
            field.setOnFocusChangeListener((v, has) -> {
                if (has) return;
                try {
                    set(Integer.parseInt(field.getText().toString().trim()));
                } catch (NumberFormatException ignored) {
                    // Left empty: as it was.
                }
                field.setText(String.valueOf(garage.value(s)));
                if (typing == item) typing = null;
                garage.releaseFocus();
                garage.hideKeyboard(field);
                editor.setVisibility(GONE);
            });
        }

        private void set(int v) {
            garage.setFocus(item);
            garage.set(s, Math.max(s.min, Math.min(s.max, v)));
        }

        void openEditor() {
            typing = item;
            garage.setFocus(item);
            field.setText(String.valueOf(garage.value(s)));
            editor.setVisibility(VISIBLE);
            editor.setAlpha(0f);
            editor.setScaleX(0.8f);
            editor.setScaleY(0.8f);
            editor.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.SPRING).start();
            field.requestFocus();
            field.selectAll();
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    garage.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(field, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            if (editor.getVisibility() == VISIBLE) return super.dispatchTouchEvent(e);
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = e.getX();
                downY = e.getY();
                downAt = e.getEventTime();
                held = true;
            } else if (action == MotionEvent.ACTION_UP) {
                boolean tap = Math.abs(e.getX() - downX) < slop && Math.abs(e.getY() - downY) < slop
                        && e.getEventTime() - downAt < android.view.ViewConfiguration.getLongPressTimeout();
                // The value is at the end: on the left when laid out right to left.
                float fromStart = Dims.isRtl(this) ? getWidth() - e.getX() : e.getX();
                if (tap && fromStart > getWidth() - dp(76) && e.getY() < dp(Fluid.PillSlider.WORDS_DP + 4)) {
                    MotionEvent cancel = MotionEvent.obtain(e);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    super.dispatchTouchEvent(cancel);
                    cancel.recycle();
                    held = false;
                    openEditor();
                    return true;
                }
            }
            boolean handled = super.dispatchTouchEvent(e);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) held = false;
            return handled;
        }
    }

    // endregion

    private int dp(float value) {
        return garage.dp(value);
    }
}
