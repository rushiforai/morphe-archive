package app.tweakbox.extension.reddit;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.inputmethod.InputMethodManager;

/** Closes the keyboard before something opens over the page, so it never covers what the user asked for. */
final class SoftKeyboard {
    private SoftKeyboard() {}

    static void hide(Activity activity) {
        if (activity == null) return;
        View focus = activity.getCurrentFocus();
        if (focus == null) {
            hideUnfocused(activity.getWindow().getDecorView());
            return;
        }
        InputMethodManager keyboard = activity.getSystemService(InputMethodManager.class);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        focus.clearFocus();
    }

    /** A hardware key can bring the keyboard up while no field has focus, which the input service won't close for us. */
    private static void hideUnfocused(View root) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        WindowInsets insets = root.getRootWindowInsets();
        WindowInsetsController controller = root.getWindowInsetsController();
        if (insets == null || controller == null || !insets.isVisible(WindowInsets.Type.ime())) return;
        controller.hide(WindowInsets.Type.ime());
    }
}
