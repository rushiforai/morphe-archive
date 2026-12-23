/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.ui.Dim;

/**
 * The row {@link FileTypes} puts over shared media's file list: a search box, and under it a chip
 * for each type that scrolls sideways when they don't fit. Its colors come from the text Telegram
 * already draws on the page, so it follows the theme, a change while it's open included.
 */
@SuppressLint("ViewConstructor")
final class FileTypeRow extends LinearLayout implements ViewTreeObserver.OnPreDrawListener {
    /** What the row's chips and box do, and where it sits on each frame. */
    interface Owner {
        void picked(FileTypes.Type type);
        void typed(String text);
        void frame(FileTypeRow row);
    }

    private static final int GAP = 6;
    private static final int BOX = 38;
    private static final int BETWEEN = 8;
    private static final int CHIP = 32;

    final EditText box;
    final ImageView clear;
    final HorizontalScrollView scroller;
    final Map<FileTypes.Type, TextView> chips = new EnumMap<>(FileTypes.Type.class);
    private final Owner owner;
    private final LinearLayout field;
    private final ImageView glass;
    private FileTypes.Type shown = FileTypes.Type.ALL;
    /** Set while the box is emptied from here rather than typed in. */
    private boolean quiet;
    private boolean painted;
    private int text;
    private int ground;

    FileTypeRow(Context context, Owner owner) {
        super(context);
        this.owner = owner;
        setOrientation(VERTICAL);
        setPadding(0, Dim.dp(GAP), 0, Dim.dp(GAP));

        field = new LinearLayout(context);
        field.setGravity(Gravity.CENTER_VERTICAL);
        glass = new ImageView(context);
        glass.setImageDrawable(new Glyph(false));
        glass.setScaleType(ImageView.ScaleType.CENTER);
        glass.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        field.addView(glass, new LayoutParams(Dim.dp(BOX), LayoutParams.MATCH_PARENT));
        box = new EditText(context);
        box.setBackground(null);
        box.setPadding(0, 0, 0, 0);
        box.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        box.setSingleLine(true);
        box.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        box.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        box.setImportantForAutofill(IMPORTANT_FOR_AUTOFILL_NO);
        box.setSaveEnabled(false);
        box.setHint(L10n.t("Search files"));
        box.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            hideKeyboard();
            return true;
        });
        field.addView(box, new LayoutParams(0, LayoutParams.MATCH_PARENT, 1));
        clear = new ImageView(context);
        clear.setImageDrawable(new Glyph(true));
        clear.setScaleType(ImageView.ScaleType.CENTER);
        clear.setContentDescription(L10n.t("Clear search"));
        clear.setVisibility(INVISIBLE);
        clear.setOnClickListener(tapped -> box.setText(""));
        field.addView(clear, new LayoutParams(Dim.dp(BOX), LayoutParams.MATCH_PARENT));
        LayoutParams fieldParams = new LayoutParams(LayoutParams.MATCH_PARENT, Dim.dp(BOX));
        fieldParams.setMargins(Dim.dp(12), 0, Dim.dp(12), Dim.dp(BETWEEN));
        addView(field, fieldParams);

        LinearLayout line = new LinearLayout(context);
        line.setPadding(Dim.dp(12), 0, Dim.dp(12), 0);
        for (FileTypes.Type type : FileTypes.Type.values()) {
            TextView chip = new TextView(context);
            chip.setText(label(type));
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setPadding(Dim.dp(14), 0, Dim.dp(14), 0);
            chip.setOnClickListener(tapped -> owner.picked(type));
            LayoutParams chipParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT);
            if (!chips.isEmpty()) chipParams.setMarginStart(Dim.dp(6));
            line.addView(chip, chipParams);
            chips.put(type, chip);
        }
        scroller = new HorizontalScrollView(context) {
            @Override public boolean dispatchTouchEvent(MotionEvent event) {
                // Shared media changes tabs on a sideways swipe, and the screen closes on one from its edge.
                ViewParent parent = getParent();
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN && parent != null
                        && (canScrollHorizontally(1) || canScrollHorizontally(-1))) parent.requestDisallowInterceptTouchEvent(true);
                return super.dispatchTouchEvent(event);
            }
        };
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setOverScrollMode(OVER_SCROLL_NEVER);
        scroller.addView(line, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        addView(scroller, new LayoutParams(LayoutParams.MATCH_PARENT, Dim.dp(CHIP)));

        box.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable typed) {
                clear.setVisibility(typed.length() == 0 ? INVISIBLE : VISIBLE);
                if (!quiet) owner.typed(typed.toString());
            }
        });
        show(FileTypes.Type.ALL);
    }

    /** What the row takes over the list, its gaps included. */
    static int height() {
        return Dim.dp(GAP) + Dim.dp(BOX) + Dim.dp(BETWEEN) + Dim.dp(CHIP) + Dim.dp(GAP);
    }

    static String label(FileTypes.Type type) {
        switch (type) {
            case DOCUMENTS: return L10n.t("Documents");
            case EBOOKS: return L10n.t("Ebooks");
            case ARCHIVES: return L10n.t("Archives");
            case APKS: return L10n.t("APKs");
            case PLAYLISTS: return L10n.t("Playlists");
            case OTHER: return L10n.t("Other");
            default: return L10n.t("All");
        }
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnPreDrawListener(this);
        super.onDetachedFromWindow();
    }

    @Override public boolean onPreDraw() {
        if (getVisibility() == VISIBLE) owner.frame(this);
        return true;
    }

    /** Marks [type]'s chip as the picked one. */
    void show(FileTypes.Type type) {
        shown = type;
        for (Map.Entry<FileTypes.Type, TextView> each : chips.entrySet()) each.getValue().setSelected(each.getKey() == type);
        color();
        TextView chip = chips.get(type);
        // A chip that's only partly in view comes all the way in.
        if (chip == null || chip.getWidth() == 0) return;
        int left = chip.getLeft() - Dim.dp(12);
        int right = chip.getRight() + Dim.dp(12) - scroller.getWidth();
        if (scroller.getScrollX() > left) scroller.smoothScrollTo(left, 0);
        else if (scroller.getScrollX() < right) scroller.smoothScrollTo(right, 0);
    }

    /** Empties the box without searching, and puts the keyboard away. */
    void clear() {
        quiet = true;
        try {
            box.setText("");
        } finally {
            quiet = false;
        }
        hideKeyboard();
    }

    /** Whether the box takes text. It doesn't while the header's own search is open. */
    void enable(boolean enabled) {
        if (!enabled) hideKeyboard();
        box.setEnabled(enabled);
        field.setAlpha(enabled ? 1 : 0.5f);
    }

    private void hideKeyboard() {
        if (!box.hasFocus()) return;
        InputMethodManager keyboard = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(box.getWindowToken(), 0);
        box.clearFocus();
    }

    void place(float y) {
        if (getTranslationY() != y) setTranslationY(y);
    }

    /** Takes the text color from the first line of text in [words] and the ground from what's behind [page]. */
    void paint(View words, View page) {
        List<TextView> lines = texts(words);
        int textColor = lines.isEmpty() ? (painted ? text : Color.WHITE) : lines.get(0).getCurrentTextColor() | 0xFF000000;
        int groundColor = behind(page, textColor);
        if (painted && textColor == text && groundColor == ground) return;
        painted = true;
        text = textColor;
        ground = groundColor;
        color();
    }

    private void color() {
        if (!painted) return;
        int pill = mix(ground, text, 0.08f);
        int faint = mix(ground, text, 0.6f);
        field.setBackground(pill(pill, BOX));
        box.setTextColor(text);
        box.setHintTextColor(faint);
        glass.setImageTintList(ColorStateList.valueOf(faint));
        clear.setImageTintList(ColorStateList.valueOf(faint));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setSize(Dim.dp(2), Dim.dp(20));
            cursor.setColor(text);
            box.setTextCursorDrawable(cursor);
        }
        for (Map.Entry<FileTypes.Type, TextView> each : chips.entrySet()) {
            boolean picked = each.getKey() == shown;
            each.getValue().setBackground(pill(picked ? text : pill, CHIP));
            each.getValue().setTextColor(picked ? ground : text);
        }
    }

    private static Drawable pill(int color, int height) {
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(Dim.dp(height) / 2f);
        pill.setColor(color);
        return pill;
    }

    /** [over] laid on the opaque [under] at [share] of its strength. */
    static int mix(int under, int over, float share) {
        return Color.rgb(Math.round(Color.red(under) + (Color.red(over) - Color.red(under)) * share),
                Math.round(Color.green(under) + (Color.green(over) - Color.green(under)) * share),
                Math.round(Color.blue(under) + (Color.blue(over) - Color.blue(under)) * share));
    }

    /**
     * The nearest opaque plain color behind [view] that [text] reads on, or a plain white or near
     * black. The window's own color can be the launch theme's, light under a dark app.
     */
    private static int behind(View view, int text) {
        float light = SideMenuPanel.luminance(text);
        for (Object at = view; at instanceof View; at = ((View) at).getParent()) {
            Drawable background = ((View) at).getBackground();
            if (!(background instanceof ColorDrawable)) continue;
            int color = ((ColorDrawable) background).getColor();
            if (Color.alpha(color) == 0xFF && Math.abs(SideMenuPanel.luminance(color) - light) > 0.4f) return color;
        }
        return light < 0.5f ? Color.WHITE : 0xFF1C1C1E;
    }

    /** The lines of text in [view], top to bottom. */
    static List<TextView> texts(@Nullable View view) {
        List<TextView> lines = new ArrayList<>();
        if (view instanceof TextView) {
            lines.add((TextView) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) lines.addAll(texts(group.getChildAt(i)));
        }
        return lines;
    }

    /** The box's magnifier, or its clear cross. */
    private static final class Glyph extends Drawable {
        private final boolean cross;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private ColorStateList tint = ColorStateList.valueOf(Color.GRAY);

        Glyph(boolean cross) {
            this.cross = cross;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Dim.dp(1.8f));
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override public void draw(Canvas canvas) {
            paint.setColor(tint.getDefaultColor());
            float unit = getBounds().width() / 18f;
            canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            if (cross) {
                canvas.drawLine(5 * unit, 5 * unit, 13 * unit, 13 * unit, paint);
                canvas.drawLine(13 * unit, 5 * unit, 5 * unit, 13 * unit, paint);
            } else {
                canvas.drawCircle(8 * unit, 8 * unit, 5 * unit, paint);
                canvas.drawLine(11.8f * unit, 11.8f * unit, 15.5f * unit, 15.5f * unit, paint);
            }
            canvas.restore();
        }

        @Override public int getIntrinsicWidth() {
            return Dim.dp(18);
        }

        @Override public int getIntrinsicHeight() {
            return Dim.dp(18);
        }

        @Override public void setTintList(@Nullable ColorStateList color) {
            tint = color == null ? ColorStateList.valueOf(Color.GRAY) : color;
            invalidateSelf();
        }

        @Override public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override public void setColorFilter(@Nullable ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
