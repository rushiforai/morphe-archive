package dev.jason.gboardpatches.extension.settings.keyboardpreview;

import android.annotation.TargetApi;
import android.app.*;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.InputType;
import android.util.Log;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.List;
import java.util.function.Supplier;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Shared Patches-shell affordance for opening an editor that immediately shows Gboard. */
public final class GboardKeyboardPreviewController {
    private static final String TAG = "GboardPatches";
    private static final String[] RICH_CONTENT_MIME_TYPES = new String[] { "image/gif", "image/*" };
    private static final int BUTTON_SIZE_DP = 56, BUTTON_MARGIN_DP = 16, CONTENT_CLEARANCE_DP = 88;
    private final Activity activity;
    private final Runnable onDialogShown, onDialogDismissed;
    private final int accentColor, iconColor;
    private ImageButton launcher;
    private AlertDialog previewDialog;
    private int rightInset, bottomInset, bottomObstruction;

    public GboardKeyboardPreviewController(Activity activity, Supplier<List<String>> targetPackageNames,
            Runnable onDialogShown, Runnable onDialogDismissed, int accentColor, int iconColor) {
        this.activity = activity; this.onDialogShown = onDialogShown; this.onDialogDismissed = onDialogDismissed;
        this.accentColor = accentColor; this.iconColor = iconColor;
    }

    public void attachTo(FrameLayout root) {
        runSafely("attach keyboard preview", () -> { if (root != null && launcher == null) { launcher = buildLauncher(); root.addView(launcher, launcherLp()); } });
    }
    public void updateSafeAreaInsets(int rightInset, int bottomInset) {
        this.rightInset = rightInset; this.bottomInset = bottomInset;
        runSafely("update keyboard preview insets", () -> { if (launcher != null) launcher.setLayoutParams(launcherLp()); });
    }
    public void setBottomObstruction(int height) {
        int normalized = Math.max(0, height); if (normalized == bottomObstruction) return;
        bottomObstruction = normalized;
        runSafely("update keyboard preview obstruction", () -> { if (launcher != null) launcher.setLayoutParams(launcherLp()); });
    }
    public int contentBottomPadding(int bottomInset) {
        try { return Math.max(0, bottomInset) + dp(CONTENT_CLEARANCE_DP); }
        catch (Throwable throwable) { logWarn("Failed to resolve keyboard preview content padding", throwable); return Math.max(0, bottomInset); }
    }
    public void detach() {
        runSafely("detach keyboard preview", () -> {
            AlertDialog dialog = previewDialog; previewDialog = null;
            if (dialog != null) runSafely("dismiss keyboard preview dialog", () -> { if (dialog.isShowing()) dialog.dismiss(); });
            if (launcher != null && launcher.getParent() instanceof ViewGroup parent) parent.removeView(launcher);
            launcher = null;
        });
    }

    private ImageButton buildLauncher() {
        ImageButton button = new ImageButton(activity);
        int ripple = Color.argb(Math.round(Color.alpha(iconColor) * 0.16f), Color.red(iconColor), Color.green(iconColor), Color.blue(iconColor));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), rounded(accentColor), rounded(Color.WHITE)));
        button.setImageDrawable(loadKeyboardDrawable());
        button.setScaleType(ImageButton.ScaleType.CENTER_INSIDE); button.setPadding(dp(16), dp(16), dp(16), dp(16));
        String action = text(R.string.gboard_patches_keyboard_preview_action); button.setContentDescription(action);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) button.setTooltipText(action);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) button.setElevation(dp(8));
        button.setOnClickListener(v -> runSafely("open keyboard preview", this::showPreviewDialog));
        return button;
    }
    private FrameLayout.LayoutParams launcherLp() {
        var p = new FrameLayout.LayoutParams(dp(BUTTON_SIZE_DP), dp(BUTTON_SIZE_DP), Gravity.END | Gravity.BOTTOM);
        p.rightMargin = dp(BUTTON_MARGIN_DP) + Math.max(0, rightInset);
        p.bottomMargin = bottomObstruction > 0 ? bottomObstruction : dp(BUTTON_MARGIN_DP) + Math.max(0, bottomInset);
        return p;
    }
    private GradientDrawable rounded(int c) { var d = new GradientDrawable(); d.setColor(c); d.setCornerRadius(dp(16)); return d; }
    private Drawable loadKeyboardDrawable() { return new KeyboardIconDrawable(iconColor); }

    private void showPreviewDialog() {
        LinearLayout box = new LinearLayout(activity); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(24), dp(8), dp(24), dp(8));
        EditText input = new RichContentSinkEditText(activity);
        input.setContentDescription(text(R.string.gboard_patches_keyboard_preview_input_accessibility));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setSingleLine(false); input.setHorizontallyScrolling(false); input.setMaxLines(6);
        box.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(text(R.string.gboard_patches_keyboard_preview_title))
                .setView(box).setPositiveButton(text(R.string.gboard_patches_dialog_close), null).create();
        dialog.setOnShowListener(ignored -> runSafely("initialize keyboard preview dialog", () -> {
            TextView pos = dialog.getButton(AlertDialog.BUTTON_POSITIVE); if (pos != null) pos.setTextColor(accentColor);
            Window w = dialog.getWindow();
            if (w != null) w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            input.post(() -> runSafely("show keyboard from preview", () -> {
                input.requestFocus();
                InputMethodManager mgr = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (mgr != null) mgr.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
            }));
        }));
        dialog.setOnDismissListener(ignored -> { if (previewDialog == dialog) previewDialog = null; runCallbackSafely("notify keyboard preview dismissed", onDialogDismissed); });
        try { dialog.show(); previewDialog = dialog; runCallbackSafely("notify keyboard preview shown", onDialogShown); }
        catch (Throwable throwable) { if (previewDialog == dialog) previewDialog = null; logWarn("Failed to show keyboard preview dialog", throwable); }
    }

    private void runCallbackSafely(String op, Runnable cb) { runSafely(op, cb); }
    private void runSafely(String op, Runnable act) { if (act != null) try { act.run(); } catch (Throwable t) { logWarn("Failed to " + op, t); } }
    private void logWarn(String msg, Throwable throwable) { try { Log.w(TAG, msg, throwable); } catch (Throwable ignored) {} }
    private String text(int id) { return GboardSettingsText.get(activity, id); }
    private int dp(int v) { return Math.round(v * activity.getResources().getDisplayMetrics().density); }

    private final class KeyboardIconDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        KeyboardIconDrawable(int color) { paint.setColor(color); paint.setStrokeJoin(Paint.Join.ROUND); }
        @Override public void draw(Canvas canvas) {
            if (canvas == null || getBounds().isEmpty()) return;
            int save = canvas.save(); canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(getBounds().width() / 960f, getBounds().height() / 960f);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(80f); canvas.drawRoundRect(120f, 240f, 840f, 720f, 40f, 40f, paint);
            paint.setStyle(Paint.Style.FILL);
            for (int c = 0; c < 5; c++) { float l = 200f + c * 120f; drawKeyboardKey(canvas, l, 320f, l + 80f, 400f); drawKeyboardKey(canvas, l, 440f, l + 80f, 520f); }
            drawKeyboardKey(canvas, 320f, 560f, 640f, 640f); canvas.restoreToCount(save);
        }
        private void drawKeyboardKey(Canvas c, float l, float t, float r, float b) { c.drawRect(l, t, r, b, paint); }
        @Override public void setAlpha(int a) { paint.setAlpha(a); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        @Override public int getIntrinsicWidth() { return dp(24); }
        @Override public int getIntrinsicHeight() { return dp(24); }
    }

    private static final class RichContentSinkEditText extends EditText {
        RichContentSinkEditText(Context context) { super(context); }
        @Override public InputConnection onCreateInputConnection(EditorInfo outAttrs) {
            InputConnection conn = null;
            try {
                conn = super.onCreateInputConnection(outAttrs);
                if (conn == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return conn;
                outAttrs.contentMimeTypes = RICH_CONTENT_MIME_TYPES.clone(); return buildRichContentSink(conn);
            } catch (Throwable throwable) {
                try { Log.w(TAG, "Failed to create keyboard preview input connection", throwable); } catch (Throwable ignored) {}
                return conn;
            }
        }
        @TargetApi(Build.VERSION_CODES.N_MR1)
        private InputConnection buildRichContentSink(InputConnection conn) {
            return new InputConnectionWrapper(conn, false) { @Override public boolean commitContent(InputContentInfo i, int f, Bundle o) { return true; } };
        }
    }
}
