package app.template.extension.samsungkeyboard.controls;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.SurroundingText;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import java.util.Locale;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.samsungkeyboard.look.Glass;

/**
 * "Text editing buttons": a row of cursor and clipboard buttons over the keyboard's toolbar, opened by the "Text
 * editing" toolbar item ({@link TextEditingBee}). The row is a pop-up that never takes the focus, so the text field
 * stays active; it closes with its own button or with the keyboard. Names and colours are the ones Samsung's removed
 * text editing panel left in the app. Which buttons there are, and in which order, is the user's {@link EditOrder}.
 */
@SuppressWarnings("unused")
public final class TextEditing {
    private static final String TAG = "Morphe-SamsungKeyboard";

    static final String FEATURE = "samsungkeyboard.text_editing";

    /** The toolbar's first row (a name the layout XML keeps), and the whole keyboard when the toolbar is not shown. */
    private static final String TOOLBAR = "BeeHivePrimaryContainer";
    private static final String KEYBOARD = "HoneyBoardLayout";

    private static final int MIN_HEIGHT_DP = 40;
    private static final int MIN_WIDTH_DP = 36;

    /** A held arrow starts to repeat after the first delay, then moves at the second. */
    private static final int REPEAT_DELAY_MS = 400;
    private static final int REPEAT_INTERVAL_MS = 50;

    private static final int OTHER_LENGTH = -2;

    private static PopupWindow shown;

    /** Whether the arrows select text (the Select button is on). */
    private static boolean selecting;

    /** Whether an arrow selects text now: Select is on, so the row is open. The volume keys ask this too. */
    static boolean isSelecting() {
        return selecting;
    }

    /** Opens the buttons, or closes them when they are open. */
    static void toggle() {
        try {
            if (shown != null) {
                hide();
                return;
            }
            if (!HevalSettings.isEnabled(FEATURE)) return;
            InputMethodService service = KeyboardService.get();
            if (service == null || service.getWindow() == null || service.getWindow().getWindow() == null) {
                Log.w(TAG, "Text editing buttons: the keyboard is not running");
                return;
            }
            View window = service.getWindow().getWindow().getDecorView();
            View toolbar = find(window, TOOLBAR);
            View anchor = toolbar != null ? fullRow(toolbar) : find(window, KEYBOARD);
            if (anchor == null) {
                Log.w(TAG, "Text editing buttons: no toolbar to show them on");
                return;
            }
            open(service, anchor, toolbar != null);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            hide();
        }
    }

    /** Closes the buttons. Also patched in at the start of HoneyBoardService.onWindowHidden. */
    public static void hide() {
        PopupWindow popup = shown;
        shown = null;
        selecting = false;
        if (popup == null) return;
        try {
            popup.dismiss();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    @SuppressLint("RtlHardcoded")
    private static void open(InputMethodService service, View anchor, boolean overToolbar) {
        Context context = anchor.getContext();
        Integer behind = backgroundOf(anchor);
        boolean dark = behind != null ? Color.luminance(behind) < 0.5f : phoneIsDark(context);
        int background = behind != null ? behind
                : color(context, dark ? "text_edit_panel_background_color_dark" : "text_edit_panel_background_color_light",
                        dark ? 0xFF17171A : 0xFFF6F6F8);
        int ink = color(context, dark ? "text_edit_panel_text_dark" : "text_edit_panel_text_light", dark ? 0xFFFAFAFF : 0xFF252528);

        LinearLayout row = new LinearLayout(context);
        // The arrows move on screen, so left stays left whatever the direction of the phone's language.
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        ImageView[] select = new ImageView[1];
        for (EditButton button : EditOrder.read(context).visible()) {
            ImageView view = button(context, ink, button, () -> press(service, button, select[0]));
            if (button == EditButton.SELECT) select[0] = view;
            row.addView(view);
        }

        // The buttons share the row's width; on a narrow (floating, one-handed) keyboard the row scrolls instead.
        HorizontalScrollView scroller = new HorizontalScrollView(context);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setFillViewport(true);
        scroller.setBackgroundColor(background);
        scroller.addView(row, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int height = Math.max(overToolbar ? anchor.getHeight() : 0, dp(context, MIN_HEIGHT_DP));
        PopupWindow popup = new PopupWindow(scroller, anchor.getWidth(), height, false);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
        popup.setOutsideTouchable(false);
        popup.setClippingEnabled(false);
        popup.setAnimationStyle(0);
        // Turning the phone or changing the theme rebuilds the toolbar without hiding the keyboard: close with it.
        View.OnAttachStateChangeListener rebuilt = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                if (shown == popup) hide();
            }
        };
        popup.setOnDismissListener(() -> {
            anchor.removeOnAttachStateChangeListener(rebuilt);
            if (shown == popup) hide();
        });
        anchor.addOnAttachStateChangeListener(rebuilt);
        selecting = false;
        // Over the toolbar the bottom edges meet and a taller row grows upwards; without a toolbar the top edges meet.
        int offset = overToolbar ? -height : -anchor.getHeight();
        popup.showAsDropDown(anchor, 0, offset, Gravity.TOP | Gravity.LEFT);
        shown = popup;
    }

    /** What each button does. [select] is the Select button, null when it is hidden. */
    private static void press(InputMethodService service, EditButton button, View select) {
        switch (button) {
            case CLOSE:
                hide();
                break;
            case START:
                move(service, KeyEvent.KEYCODE_MOVE_HOME);
                break;
            case LEFT:
                move(service, KeyEvent.KEYCODE_DPAD_LEFT);
                break;
            case RIGHT:
                move(service, KeyEvent.KEYCODE_DPAD_RIGHT);
                break;
            case END:
                move(service, KeyEvent.KEYCODE_MOVE_END);
                break;
            case SELECT:
                setSelecting(select, !selecting);
                break;
            case SELECT_ALL:
                action(service, android.R.id.selectAll);
                break;
            case COPY:
                action(service, android.R.id.copy);
                setSelecting(select, false);
                break;
            case PASTE:
                paste(service);
                setSelecting(select, false);
                break;
            case UNDO:
                gesture("UNDO");
                break;
            case REDO:
                gesture("REDO");
                break;
            case CHANGE_CASE:
                changeCase(service);
                break;
        }
    }

    /**
     * Replaced by the patch: does one of the keyboard's own gesture actions (the ones of a two-finger swipe), named as
     * in its OreoShakeAction. Undo and redo send the app a Ctrl+Z or Ctrl+Y, which an app without them ignores.
     */
    private static void gesture(String action) {
        throw new IllegalStateException("not finished by the patch");
    }

    private static void move(InputMethodService service, int key) {
        CursorKeys.send(service, key, selecting);
    }

    private static void action(InputMethodService service, int id) {
        InputConnection field = service.getCurrentInputConnection();
        if (field != null) field.performContextMenuAction(id);
    }

    /** Formatted text loses its formatting while "Paste as plain text" is on; the app pastes everything else itself. */
    private static void paste(InputMethodService service) {
        InputConnection field = service.getCurrentInputConnection();
        String plain = field == null ? null : PlainPaste.forButton(service);
        if (plain == null) {
            action(service, android.R.id.paste);
            return;
        }
        // A word that is still being typed would be replaced otherwise.
        field.finishComposingText();
        field.commitText(plain, 1);
    }

    /** Writes the selected text in its next case ({@link TextCase}) and selects it again. Without a selection nothing happens. */
    private static void changeCase(InputMethodService service) {
        InputConnection field = service.getCurrentInputConnection();
        CharSequence selected = field == null ? null : field.getSelectedText(0);
        if (selected == null || selected.length() == 0) return;
        String changed = TextCase.next(selected.toString(), locale(service));
        if (changed == null) return;
        int start = selectionStart(field, selected.length());
        if (start == OTHER_LENGTH) {
            Log.w(TAG, "Change case: the app gave only a part of the selection");
            return;
        }
        field.beginBatchEdit();
        try {
            field.finishComposingText();
            field.commitText(changed, 1);
            // An app that does not say where the selection is keeps the new text, with the cursor behind it.
            if (start >= 0) field.setSelection(start, start + changed.length());
        } finally {
            field.endBatchEdit();
        }
    }

    /** Where the selection starts in the whole text, -1 when the app does not say, OTHER_LENGTH when it is not [length] long. */
    private static int selectionStart(InputConnection field, int length) {
        SurroundingText around = field.getSurroundingText(0, 0, 0);
        if (around != null) {
            if (Math.abs(around.getSelectionEnd() - around.getSelectionStart()) != length) return OTHER_LENGTH;
            if (around.getOffset() >= 0) return around.getOffset() + Math.min(around.getSelectionStart(), around.getSelectionEnd());
        }
        ExtractedText text = field.getExtractedText(new ExtractedTextRequest(), 0);
        if (text == null || text.selectionStart < 0 || text.selectionEnd < 0) return -1;
        if (Math.abs(text.selectionEnd - text.selectionStart) != length) return OTHER_LENGTH;
        return text.startOffset + Math.min(text.selectionStart, text.selectionEnd);
    }

    /** The language the keyboard is set to, for the rules of its letters (the Turkish i); else the phone's. */
    private static Locale locale(InputMethodService service) {
        try {
            String code = language(service);
            if (code != null && !code.isEmpty()) return new Locale(code);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
        }
        return Locale.getDefault();
    }

    /** Replaced by the patch: the code of the keyboard's language, for example "en". */
    private static String language(InputMethodService service) {
        throw new IllegalStateException("not finished by the patch");
    }

    /** Turns selecting on or off. [button] is the Select button, null when it is hidden. */
    private static void setSelecting(View button, boolean on) {
        selecting = on;
        if (button != null) button.setSelected(on);
    }

    /**
     * One icon button. Holding it shows its name, as the tabs of the keyboard's own panels do, and does nothing else;
     * only a held arrow moves on instead ({@link EditButton#repeats}). Every action is caught, so a button can never stop
     * the keyboard.
     */
    private static ImageView button(Context context, int ink, EditButton button, Runnable action) {
        boolean rightToLeft = context.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        String label = button.label(context);
        ImageView view = new ImageView(context);
        view.setImageDrawable(new EditGlyph(button.glyph, ink, dp(context, EditGlyph.SIZE_DP), rightToLeft && button.mirrors()));
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setBackground(buttonBackground(context, ink));
        view.setMinimumWidth(dp(context, MIN_WIDTH_DP));
        view.setMinimumHeight(dp(context, MIN_HEIGHT_DP));
        view.setContentDescription(label);
        // Android's own label: on a long press, or under a mouse or S Pen (there also for the arrows).
        view.setTooltipText(label);
        // TalkBack reads the icon as a button, and its name once.
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
                info.setTooltipText(null);
            }
        });
        view.setOnClickListener(clicked -> run(action));
        if (button.repeats()) repeatWhileHeld(view);
        view.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        return view;
    }

    private static void run(Runnable action) {
        try {
            action.run();
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
        }
    }

    /**
     * Acts as soon as [button] is touched, like a key, and again and again while it is held. It takes every touch, so
     * there is no long press left to show the name. The click listener stays for TalkBack, which sends no touches.
     */
    @SuppressLint("ClickableViewAccessibility")
    private static void repeatWhileHeld(View button) {
        Runnable repeat = new Runnable() {
            @Override
            public void run() {
                if (!button.isPressed() || !button.isAttachedToWindow()) return;
                button.callOnClick();
                button.postDelayed(this, REPEAT_INTERVAL_MS);
            }
        };
        button.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    view.setPressed(true);
                    view.callOnClick();
                    view.postDelayed(repeat, REPEAT_DELAY_MS);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.setPressed(false);
                    view.removeCallbacks(repeat);
                    return true;
                default:
                    return true;
            }
        });
    }

    /** A ripple, and a tinted rounded square while the button is on (Select). */
    private static Drawable buttonBackground(Context context, int ink) {
        GradientDrawable on = new GradientDrawable();
        on.setCornerRadius(dp(context, 10));
        on.setColor(withAlpha(ink, 0x33));
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[] {android.R.attr.state_selected}, on);
        states.addState(new int[0], new ColorDrawable(Color.TRANSPARENT));
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(dp(context, 10));
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(withAlpha(ink, 0x33)), states, mask);
    }

    /** The widest parent of the toolbar that is still just its row, so the buttons also cover the "..." button. */
    private static View fullRow(View toolbar) {
        View row = toolbar;
        while (row.getParent() instanceof View) {
            View parent = (View) row.getParent();
            if (parent.getHeight() > toolbar.getHeight() * 5 / 4) break;
            row = parent;
        }
        return row;
    }

    /** The first view on screen whose class has the simple name [name]. */
    private static View find(View view, String name) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (name.equals(view.getClass().getSimpleName())) return view.getWidth() > 0 && view.getHeight() > 0 ? view : null;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View hit = find(group.getChildAt(i), name);
            if (hit != null) return hit;
        }
        return null;
    }

    /** The plain colour of the keyboard's own theme behind [view], also when Frosted glass made it see-through, or null (a photo theme). */
    private static Integer backgroundOf(View view) {
        for (View at = view; at != null; at = at.getParent() instanceof View ? (View) at.getParent() : null) {
            Drawable background = at.getBackground();
            if (background instanceof ColorDrawable && Color.alpha(((ColorDrawable) background).getColor()) == 0xFF) {
                return ((ColorDrawable) background).getColor();
            }
            Integer own = Glass.ownColor(at);
            if (own != null) return own;
        }
        return null;
    }

    private static boolean phoneIsDark(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int color(Context context, String name, int fallback) {
        int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
        return id == 0 ? fallback : withAlpha(context.getColor(id), 0xFF);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | alpha << 24;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private TextEditing() { }
}
