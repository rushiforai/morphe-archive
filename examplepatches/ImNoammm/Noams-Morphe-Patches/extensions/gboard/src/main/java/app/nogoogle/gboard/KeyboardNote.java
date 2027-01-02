package app.nogoogle.gboard;

import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import app.nogoogle.gboard.voice.LeftoverText;

import java.lang.ref.WeakReference;

/**
 * A note on the keyboard, in place of a toast: Android drops a keyboard's toasts while its notifications
 * are off (as they are until allowed).
 */
@SuppressWarnings("unused")
public final class KeyboardNote {
    private static final String TAG = "NoGoogleNote";
    private static volatile WeakReference<InputMethodService> keyboard = new WeakReference<>(null);
    private static String waiting; // main thread only: a note for when the keyboard shows
    private static String page; // main thread only: the settings page its button opens, or null for no button
    private static PopupWindow shown; // main thread only

    private KeyboardNote() {
    }

    /** Patched in at the start of Gboard's onStartInputView: a note that came while it was hidden shows now. */
    public static void keyboardShown(InputMethodService ime) {
        keyboard = new WeakReference<>(ime);
        Calculator.hide(); // an answer from the text field before
        LeftoverText.keyboardShown(ime);
        if (waiting != null) main().postDelayed(KeyboardNote::showWaiting, 500); // once it is on screen
    }

    /** The app's text field the keyboard was last shown for, or null. */
    public static EditorInfo field() {
        InputMethodService ime = keyboard.get();
        return ime == null ? null : ime.getCurrentInputEditorInfo();
    }

    /** The way into that text field, or null. */
    static InputConnection text() {
        InputMethodService ime = keyboard.get();
        return ime == null ? null : ime.getCurrentInputConnection();
    }

    /** Starts that text field again, as its app can: Gboard reads its settings for it anew. */
    static void restartField() {
        InputMethodService ime = keyboard.get();
        EditorInfo field = field();
        if (field == null) return;
        ime.onStartInput(field, true);
        ime.onStartInputView(field, true);
    }

    static void closeKeyboard() {
        InputMethodService ime = keyboard.get();
        if (ime != null) ime.requestHideSelf(0);
    }

    public static void show(String message) {
        show(message, null);
    }

    /** @param section the page of our settings that fixes it (ModMenuActivity.SECTION_...) */
    public static void show(String message, String section) {
        Log.i(TAG, message);
        main().post(() -> {
            waiting = message;
            page = section;
            showWaiting();
        });
    }

    private static Handler main() {
        return new Handler(Looper.getMainLooper());
    }

    private static void showWaiting() {
        InputMethodService ime = keyboard.get();
        Window w = ime == null || ime.getWindow() == null ? null : ime.getWindow().getWindow();
        View parent = w == null ? null : w.getDecorView();
        if (waiting == null || parent == null || !ime.isInputViewShown() || parent.getWindowToken() == null) return;
        float dp = ime.getResources().getDisplayMetrics().density;
        String section = page;
        LinearLayout note = new LinearLayout(ime);
        note.setBaselineAligned(false);
        note.setGravity(Gravity.CENTER_VERTICAL);
        TextView text = text(ime, waiting, 0xFFFFFFFF);
        waiting = null;
        text.setMaxWidth((int) (ime.getResources().getDisplayMetrics().widthPixels * 0.9f - (section == null ? 0 : 100 * dp)));
        // Android makes the note 320 dp wide at most: the text gives way, not the button
        note.addView(text, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xFF303134);
        background.setCornerRadius(18 * dp);
        note.setBackground(background);
        PopupWindow popup = new PopupWindow(note, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        popup.setAnimationStyle(android.R.style.Animation_Toast);
        note.setOnClickListener(v -> dismiss(popup));
        if (section != null) {
            TextView button = text(ime, "Settings", 0xFF8AB4F8);
            button.setMinHeight((int) (48 * dp));
            button.setOnClickListener(v -> {
                dismiss(popup);
                ModMenuActivity.open(ime, section);
            });
            note.addView(button);
        }
        dismiss(shown);
        shown = popup;
        try {
            popup.showAtLocation(parent, Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, (int) (8 * dp));
            main().postDelayed(() -> dismiss(popup), 7000);
        } catch (RuntimeException e) {
            Log.w(TAG, "cannot show the note", e);
        }
    }

    /**
     * Shows a chip over the suggestions, like the answer to a sum. Null when the keyboard isn't there.
     * @param wide it can come while the toolbar's buttons are there: over all of them but the first and the last
     */
    public static PopupWindow overSuggestions(InputMethodService ime, View chip, boolean wide) {
        Window w = ime.getWindow() == null ? null : ime.getWindow().getWindow();
        View parent = w == null ? null : w.getDecorView();
        if (parent == null || parent.getWindowToken() == null) return null;
        // Where Android is told the keyboard is; a floating one covers only the touchable part.
        InputMethodService.Insets insets = new InputMethodService.Insets();
        ime.onComputeInsets(insets);
        Rect place = insets.touchableInsets == InputMethodService.Insets.TOUCHABLE_INSETS_REGION
                && !insets.touchableRegion.isEmpty() ? insets.touchableRegion.getBounds()
                : new Rect(0, insets.contentTopInsets, parent.getWidth(), parent.getHeight());
        chip.setBackground(Look.rounded(ime, 0xFF303134, 20));
        if (wide) chip.setMinimumWidth(Math.min(place.width() * 2 / 3, Look.dp(ime, 320)));
        int height = Look.dp(ime, 40);
        chip.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        PopupWindow popup = new PopupWindow(chip, ViewGroup.LayoutParams.WRAP_CONTENT, height);
        popup.setAnimationStyle(android.R.style.Animation_Dialog);
        try {
            popup.showAtLocation(parent, Gravity.TOP | Gravity.LEFT, place.centerX() - chip.getMeasuredWidth() / 2,
                    place.top + Look.dp(ime, 4));
        } catch (RuntimeException e) {
            Log.w(TAG, "cannot show the chip", e);
        }
        return popup;
    }

    private static TextView text(InputMethodService ime, String text, int color) {
        float dp = ime.getResources().getDisplayMetrics().density;
        TextView t = new TextView(ime);
        t.setText(text);
        t.setTextColor(color);
        t.setTextSize(14);
        Fonts.applyLikeKeys(t);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding((int) (16 * dp), (int) (10 * dp), (int) (16 * dp), (int) (10 * dp));
        return t;
    }

    private static void dismiss(PopupWindow note) {
        try {
            if (note != null) note.dismiss();
        } catch (RuntimeException ignored) { // the keyboard went away meanwhile
        }
    }
}
