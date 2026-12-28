package dev.coloros17.gboard.extension.stickers;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.net.Uri;
import android.graphics.Rect;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.io.File;
import java.lang.ref.WeakReference;

/** Hooks run on the IME main thread. Do not retain the service between input sessions. */
public final class StickerPanel {
    private static PopupWindow active;
    private static WeakReference<InputMethodService> current = new WeakReference<>(null);

    public static String id() { return "aqua_personal_stickers"; }

    public static String[] includeInOrder(String[] original) {
        for (String item : original) if (id().equals(item)) return original;
        String[] result = java.util.Arrays.copyOf(original, original.length + 1);
        result[original.length] = id();
        return result;
    }

    public static Runnable action() { return StickerPanel::open; }

    private static final String HOLDER =
            "com.google.android.libraries.inputmethod.keyboard.impl.KeyboardViewHolder";

    public static android.graphics.drawable.Icon icon() {
        return StickerMark.icon();
    }

    // Header, candidates and body share a class. Select the largest visible holder.
    // Never substitute the IME window or InputView: either can cover the display.
    private static View body(View view, View best) {
        if (!view.isShown() || view.getAlpha() <= 0f) return best;
        if (HOLDER.equals(view.getClass().getName())) {
            if (view.getWidth() > 0 && (best == null || view.getHeight() > best.getHeight())) return view;
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) best = body(group.getChildAt(i), best);
        }
        return best;
    }

    static int trayHeight(int visibleHeight, int screenHeight, int maxHeight) {
        return Math.min(visibleHeight, Math.min(screenHeight / 2, maxHeight));
    }

    // Measure the native toolbar in screen coordinates. It can be a sibling of the
    // keys, so a search inside the body alone would leave both toolbars visible.
    private static View header(View node, View keys, Rect body, int limit) {
        if (node == keys || !node.isShown() || node.getAlpha() <= 0f) return null;
        String type = node.getClass().getName();
        if (".keyboard-header-area".equals(node.getTag()) || HOLDER.equals(type)
                || type.endsWith(".AccessPointsBar")) {
            Rect row = bounds(node);
            if (row != null && row.top < body.top && row.top >= body.top - limit
                    && row.bottom <= body.top + limit / 4 && row.bottom >= body.top - limit / 2
                    && row.centerX() >= body.left && row.centerX() < body.right
                    && row.width() >= body.width() / 2) return node;
        }
        if (node instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = header(group.getChildAt(i), keys, body, limit);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Rect bounds(View view) {
        Rect rect = new Rect();
        if (!view.getLocalVisibleRect(rect)) return null;
        int[] xy = new int[2];
        view.getLocationOnScreen(xy);
        rect.offset(xy[0], xy[1]);
        return rect;
    }

    private static View keyboardPanel(View keys) {
        for (ViewParent p = keys.getParent(); p instanceof View v; p = v.getParent()) {
            if (".keyboard-base-area.keyboard-outline".equals(v.getTag())
                    || ".keyboard-base-area".equals(v.getTag())) return v;
        }
        return null;
    }

    private static void open() {
        InputMethodService ime = current.get();
        if (ime == null || !allowed(ime) || ime.getWindow() == null) return;
        Window window = ime.getWindow().getWindow();
        if (window == null) return;
        View root = window.getDecorView();
        closeTray();
        locate(ime, root, 8);
    }

    private static void locate(InputMethodService ime, View root, int retries) {
        root.postOnAnimation(() -> {
            if (current.get() != ime || !root.isAttachedToWindow() || !allowed(ime) || active != null) return;
            View keys = body(root, null);
            android.graphics.Rect visible = new android.graphics.Rect();
            if (keys == null || !keys.getLocalVisibleRect(visible) ||
                    visible.height() < StickerTray.dp(ime, 96)) {
                // The tools panel may still be closing during the first frame.
                if (retries > 0) locate(ime, root, retries - 1);
                else Toast.makeText(ime, "Aqua Stickers · " + (vi(ime)
                        ? "Hãy mở lại khi hàng phím hiện ra" : "Reopen when the keys are visible"),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            int height = trayHeight(visible.height(), ime.getResources().getDisplayMetrics().heightPixels,
                    StickerTray.dp(ime, 320));
            Rect bodyBounds = bounds(keys);
            if (bodyBounds == null) return;
            View panel = keyboardPanel(keys);
            int limit = StickerTray.dp(ime, 96);
            View row = header(panel != null ? panel : root, keys, bodyBounds, limit);
            if (row == null && panel != null) row = header(root, keys, bodyBounds, limit);
            if (row == null && retries > 0) {
                locate(ime, root, retries - 1);
                return;
            }
            Rect rowBounds = row == null ? null : bounds(row);
            Rect frame = panel == null ? null : bounds(panel);
            int extra = 0;
            if (rowBounds != null && height == bodyBounds.height()) {
                int top = rowBounds.top;
                if (frame != null && frame.top <= top && frame.top >= bodyBounds.top - limit)
                    top = frame.top;
                extra = bodyBounds.top - top;
            }
            showTray(ime, keys, visible, height + extra, extra > 0 ? row : null, extra);
        });
    }

    private static boolean vi(Context context) {
        return "vi".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
    }

    private static String pickerPackage;
    private static int pickerField;
    private static long returnUntil;

    // Reopen only for the original editor, on its immediate return from the picker.
    static void pickerDone() {
        returnUntil = android.os.SystemClock.uptimeMillis() + 5000;
    }

    public static void attach(InputMethodService ime) {
        closeTray();
        current = new WeakReference<>(ime);
        EditorInfo info = ime.getCurrentInputEditorInfo();
        if (returnUntil > 0 && pickerPackage != null) {
            boolean same = android.os.SystemClock.uptimeMillis() < returnUntil && info != null &&
                    pickerPackage.equals(info.packageName) && pickerField == info.fieldId;
            pickerPackage = null;
            returnUntil = 0;
            if (same) open();
        }
    }

    public static void detach(InputMethodService ime) {
        if (current.get() != ime) return;
        current.clear();
        closeTray();
    }

    private static void closeTray() {
        PopupWindow previous = active;
        active = null;
        if (previous != null && previous.isShowing()) previous.dismiss();
    }

    private static boolean allowed(InputMethodService ime) {
        EditorInfo info = ime.getCurrentInputEditorInfo();
        if (info == null || info.inputType == InputType.TYPE_NULL ||
                ime.getSystemService(android.app.KeyguardManager.class).isDeviceLocked()) return false;
        int type = info.inputType & InputType.TYPE_MASK_CLASS;
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        if (type == InputType.TYPE_CLASS_NUMBER) return variation != InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        return type != InputType.TYPE_CLASS_TEXT || (variation != InputType.TYPE_TEXT_VARIATION_PASSWORD
                && variation != InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                && variation != InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD);
    }

    private static void showTray(InputMethodService ime, View keys, Rect area, int height,
                                 View header, int headerHeight) {
        // Leave the original panel, its rounded outline and live blur in place.
        // Alpha preserves the exact IME geometry and keeps the popup anchor attached.
        boolean overlay = header != null;
        int keysAccessibility = keys.getImportantForAccessibility();
        int headerAccessibility = overlay ? header.getImportantForAccessibility() : 0;
        float keysAlpha = keys.getAlpha();
        float headerAlpha = overlay ? header.getAlpha() : 1f;
        StickerTray tray = new StickerTray(ime, keys, headerHeight, StickerPanel::closeTray, () -> pick(ime),
                file -> insert(ime, file, StickerPanel::closeTray));
        // A touchable IME subwindow gets its own input channel. Gboard's gesture
        // dispatch and the host app cannot receive taps inside this rectangle.
        PopupWindow popup = new PopupWindow(tray, area.width(), height, false);
        popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0x00000000));
        popup.setTouchable(true);
        popup.setOutsideTouchable(true);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
        popup.setAnimationStyle(0);
        View.OnLayoutChangeListener resize = (v, l, t, r, b, ol, ot, or, ob) -> {
            if (active == popup && (l != ol || t != ot || r != or || b != ob)) closeTray();
        };
        popup.setOnDismissListener(() -> {
            keys.removeOnLayoutChangeListener(resize);
            if (overlay) {
                header.removeOnLayoutChangeListener(resize);
                keys.setImportantForAccessibility(keysAccessibility);
                header.setImportantForAccessibility(headerAccessibility);
                if (keys.getAlpha() == 0f) keys.setAlpha(keysAlpha);
                if (header.getAlpha() == 0f) header.setAlpha(headerAlpha);
            }
            if (active == popup) active = null;
        });
        active = popup;
        try {
            // Anchor at the bottom of the visible keys, including in one-handed mode.
            popup.showAsDropDown(keys, area.left, area.bottom - keys.getHeight() - height, Gravity.LEFT);
            if (popup.isShowing() && overlay) {
                keys.addOnLayoutChangeListener(resize);
                header.addOnLayoutChangeListener(resize);
                keys.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                header.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                keys.setAlpha(0f);
                header.setAlpha(0f);
            }
        } catch (WindowManager.BadTokenException | IllegalStateException e) {
            closeTray();
            Toast.makeText(ime, vi(ime) ? "Không mở được bảng sticker" : "Could not open stickers",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private static void pick(InputMethodService ime) {
        EditorInfo info = ime.getCurrentInputEditorInfo();
        pickerPackage = info == null ? null : info.packageName;
        pickerField = info == null ? 0 : info.fieldId;
        returnUntil = 0;
        closeTray();
        try {
            ime.startActivity(new Intent(ime, StickerActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS));
        } catch (ActivityNotFoundException | SecurityException blocked) {
            Toast.makeText(ime, vi(ime) ? "Không mở được trình chọn ảnh" : "Cannot open image picker",
                    Toast.LENGTH_SHORT).show();
        }
    }

    static void refresh() {
        if (active != null && active.getContentView() instanceof StickerTray)
            ((StickerTray) active.getContentView()).refresh();
    }

    private static void insert(InputMethodService ime, File file, Runnable close) {
        if (!allowed(ime)) return;
        EditorInfo editor = ime.getCurrentInputEditorInfo();
        InputConnection connection = ime.getCurrentInputConnection();
        Uri uri = StickerProvider.uri(ime, file);
        if (connection != null && editor.contentMimeTypes != null) {
            for (String mime : editor.contentMimeTypes) {
                if (!ClipDescription.compareMimeTypes("image/png", mime)) continue;
                InputContentInfo content = new InputContentInfo(uri,
                        new ClipDescription("Sticker", new String[]{"image/png"}), null);
                try {
                    if (connection.commitContent(content, InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION, null)) {
                        close.run();
                        return;
                    }
                } catch (RuntimeException ignored) {
                    // The editor may disappear or reject the permission. Offer explicit sharing below.
                }
                break;
            }
        }
        Intent send = new Intent(Intent.ACTION_SEND).setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            ime.startActivity(Intent.createChooser(send, "Aqua Stickers").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException ignored) {
            Toast.makeText(ime, "PNG sharing unavailable", Toast.LENGTH_SHORT).show();
        }
    }
}
