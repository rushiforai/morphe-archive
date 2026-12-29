package app.morphe.extension.swiftkey.mods.editor;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.swiftkey.I18n;
import app.morphe.extension.swiftkey.mods.settings.ModSettings;

import java.lang.ref.WeakReference;

/**
 * Native 5x6 text editing overlay inspired by My Keyboard:
 * - Haptic feedback (KEYBOARD_TAP) + visible press highlight on every key
 * - Monochrome vector clipboard icon (no colored emoji)
 * - Direct InputConnection.setSelection(anchor, cursor) for <···> selection mode and line select
 *   so selection works reliably across Google Keep, Word, WPS Office, and all EditText fields.
 */
public final class TextEditOverlay {
    private static final String TAG = "SwiftKeyTextEdit";
    private static final String OVERLAY_TAG = "swiftkey_studio_text_edit_overlay";

    private static volatile boolean visible = false;
    private static volatile boolean selectMode = false;
    private static int selAnchor = -1;
    private static WeakReference<View> overlayRef = new WeakReference<>(null);
    private static WeakReference<TextView> selectBtnRef = new WeakReference<>(null);

    // Spacebar swipe-down gesture tracking
    private static boolean trackingSwipe = false;
    private static float downX = 0f;
    private static float downY = 0f;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private TextEditOverlay() {}

    /**
     * Patched to return true by TextEditingPanelPatch when the Morphe patch is enabled.
     */
    public static boolean isPatchEnabled() {
        return false;
    }

    public static boolean isVisible() {
        View v = overlayRef.get();
        return visible && v != null && v.getParent() != null && v.getVisibility() == View.VISIBLE;
    }

    public static boolean handleWindowTouch(InputMethodService ims, Window win, MotionEvent ev) {
        if (ims == null || win == null || ev == null) return false;
        if (!isPatchEnabled() || !ModSettings.textEditPanel()) {
            trackingSwipe = false;
            return false;
        }
        if (isVisible()) {
            trackingSwipe = false;
            return false;
        }
        int action = ev.getActionMasked();
        float density = ims.getResources().getDisplayMetrics().density;

        if (action == MotionEvent.ACTION_DOWN) {
            View inputArea = win.getDecorView().findViewById(android.R.id.inputArea);
            if (inputArea == null || inputArea.getWidth() <= 0 || inputArea.getHeight() <= 0) {
                trackingSwipe = false;
                return false;
            }
            View keyFrame = findKeyboardFrame(ims, inputArea);
            if (keyFrame != null && keyFrame.getWidth() > 0 && keyFrame.getHeight() > 0) {
                int[] loc = new int[2];
                keyFrame.getLocationOnScreen(loc);
                float rx = ev.getRawX() - loc[0];
                float ry = ev.getRawY() - loc[1];
                int w = keyFrame.getWidth();
                int h = keyFrame.getHeight();
                int bottomInset = resolveBottomInset(keyFrame);
                float kbdBottom = Math.max(0f, h - bottomInset);
                float spaceRowHeight = 56f * density;
                float spaceTop = Math.max(kbdBottom - spaceRowHeight, kbdBottom * 0.78f);
                boolean inSpaceX = rx >= w * 0.34f && rx <= w * 0.66f;
                boolean inSpaceY = ry >= spaceTop && ry <= kbdBottom;
                if (inSpaceX && inSpaceY) {
                    trackingSwipe = true;
                    downX = ev.getRawX();
                    downY = ev.getRawY();
                } else {
                    trackingSwipe = false;
                }
                return false;
            }
            int[] loc = new int[2];
            inputArea.getLocationOnScreen(loc);
            float rx = ev.getRawX() - loc[0];
            float ry = ev.getRawY() - loc[1];
            int w = inputArea.getWidth();
            int h = inputArea.getHeight();
            int bottomInset = resolveBottomInset(inputArea);
            float kbdBottom = Math.max(0f, h - bottomInset);
            float spaceRowHeight = 56f * density;
            float spaceTop = Math.max(kbdBottom - spaceRowHeight, kbdBottom * 0.80f);
            boolean inSpaceX = rx >= w * 0.34f && rx <= w * 0.66f;
            boolean inSpaceY = ry >= spaceTop && ry <= kbdBottom;
            if (inSpaceX && inSpaceY) {
                trackingSwipe = true;
                downX = ev.getRawX();
                downY = ev.getRawY();
            } else {
                trackingSwipe = false;
            }
            return false;
        }

        if (trackingSwipe && action == MotionEvent.ACTION_MOVE) {
            float dx = ev.getRawX() - downX;
            float dy = ev.getRawY() - downY;
            float minDy = 26f * density;
            if (dy >= minDy && Math.abs(dy) > Math.abs(dx) * 1.6f) {
                trackingSwipe = false;
                MotionEvent cancel = MotionEvent.obtain(ev);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                try {
                    win.superDispatchTouchEvent(cancel);
                } catch (Throwable ignored) {
                } finally {
                    cancel.recycle();
                }
                show(ims);
                return true;
            }
            // Cancel quickly on upward or sideways gestures so Flow/cursor sliding never triggers panel
            if (dy < -16f * density || (Math.abs(dx) > 28f * density && Math.abs(dx) > Math.abs(dy) * 1.2f)) {
                trackingSwipe = false;
            }
            return false;
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            trackingSwipe = false;
        }
        return false;
    }

    private static int resolveBottomInset(View inputArea) {
        int inset = inputArea.getPaddingBottom();
        try {
            WindowInsets wi = inputArea.getRootWindowInsets();
            if (wi != null) {
                int navBottom = Build.VERSION.SDK_INT >= 30
                        ? wi.getInsets(WindowInsets.Type.navigationBars()).bottom
                        : wi.getSystemWindowInsetBottom();
                if (navBottom > inset) {
                    inset = navBottom;
                }
            }
        } catch (Throwable ignored) {
        }
        return Math.max(0, inset);
    }

    public static void show(InputMethodService ims) {
        if (ims == null) return;
        HANDLER.post(() -> {
            try {
                Dialog dlg = ims.getWindow();
                if (dlg == null || dlg.getWindow() == null) return;
                ViewGroup inputArea = dlg.getWindow().getDecorView().findViewById(android.R.id.inputArea);
                if (inputArea == null) return;

                View existing = inputArea.findViewWithTag(OVERLAY_TAG);
                if (existing != null) {
                    inputArea.removeView(existing);
                }

                selectMode = false;
                selAnchor = -1;
                int panelH = computeKeyboardBodyHeight(ims, inputArea);
                int bottomInset = resolveBottomInset(inputArea);
                View panel = buildPanel(ims, panelH, bottomInset);
                panel.setTag(OVERLAY_TAG);

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, panelH);
                lp.gravity = Gravity.BOTTOM;
                inputArea.addView(panel, lp);
                overlayRef = new WeakReference<>(panel);
                visible = true;
                Log.i(TAG, "TextEditOverlay shown (5x6, panelH=" + panelH
                        + ", inputH=" + inputArea.getHeight()
                        + ", bottomInset=" + bottomInset + ")");
            } catch (Throwable t) {
                Log.e(TAG, "Failed to show TextEditOverlay", t);
            }
        });
    }

    public static void hide(InputMethodService ims) {
        HANDLER.post(() -> {
            visible = false;
            selectMode = false;
            selAnchor = -1;
            View v = overlayRef.get();
            if (v != null && v.getParent() instanceof ViewGroup) {
                ((ViewGroup) v.getParent()).removeView(v);
            }
            overlayRef = new WeakReference<>(null);
            selectBtnRef = new WeakReference<>(null);
            if (ims != null) {
                try {
                    Dialog dlg = ims.getWindow();
                    if (dlg != null && dlg.getWindow() != null) {
                        ViewGroup inputArea = dlg.getWindow().getDecorView().findViewById(android.R.id.inputArea);
                        if (inputArea != null) {
                            View existing = inputArea.findViewWithTag(OVERLAY_TAG);
                            if (existing != null) inputArea.removeView(existing);
                        }
                    }
                } catch (Throwable ignored) {}
            }
        });
    }

    private static View findKeyboardFrame(InputMethodService ims, View inputArea) {
        if (ims == null || inputArea == null) return null;
        String pkg = ims.getPackageName();
        String[] candidates = {"keyboard_frame", "keyboard_frame_keyboard_view", "keyboard_frame_flow_view"};
        for (String name : candidates) {
            try {
                int id = ims.getResources().getIdentifier(name, "id", pkg);
                if (id != 0) {
                    View v = inputArea.findViewById(id);
                    if (v != null && v.getVisibility() == View.VISIBLE && v.getHeight() > 0 && v.getWidth() > 0) {
                        return v;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static int computeKeyboardBodyHeight(InputMethodService ims, ViewGroup inputArea) {
        int fallback = dp(ims, 282);
        if (inputArea == null) return fallback;
        int inputH = inputArea.getHeight();
        if (inputH <= 0) return fallback;

        View keyFrame = findKeyboardFrame(ims, inputArea);
        if (keyFrame != null) {
            int[] rootLoc = new int[2];
            int[] kfLoc = new int[2];
            inputArea.getLocationOnScreen(rootLoc);
            keyFrame.getLocationOnScreen(kfLoc);
            int inputBottom = rootLoc[1] + inputH;
            int exactH = inputBottom - kfLoc[1];
            if (exactH >= dp(ims, 120) && exactH <= inputH) {
                Log.i(TAG, "computeKeyboardBodyHeight keyboard_frame=" + exactH
                        + " (kfH=" + keyFrame.getHeight() + ", inputH=" + inputH + ")");
                return exactH;
            }
        }
        return Math.min(fallback, inputH);
    }

    private static int currentIconSizePx = 0;
    private static int currentIconTopPadPx = 0;
    private static float currentLabelScale = 1f;

    private static View buildPanel(InputMethodService ims, int panelH, int bottomInset) {
        Context ctx = ims;
        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0C0F"));
        int pad = dp(ctx, 6);
        int bottomPad = Math.max(dp(ctx, 6), bottomInset + dp(ctx, 4));
        int topPad = panelH < dp(ctx, 190) ? dp(ctx, 2) : dp(ctx, 4);
        root.setPadding(pad, topPad, pad, bottomPad);
        root.setClickable(true);
        root.setFocusable(true);

        int availH = Math.max(dp(ctx, 120), panelH - topPad - bottomPad - dp(ctx, 14));
        int rowH = availH / 5;
        currentIconSizePx = Math.max(dp(ctx, 16), Math.min(dp(ctx, 25), Math.round(rowH * 0.64f)));
        currentIconTopPadPx = Math.max(0, (rowH - currentIconSizePx) / 2);
        currentLabelScale = Math.max(0.75f, Math.min(1f, rowH / (float) dp(ctx, 46)));

        // Row 1: Undo, Redo, Doc Start, Doc End, Select Line, Clipboard
        LinearLayout r1 = makeRow(ctx);
        r1.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.UNDO), () -> performUndo(ims)));
        r1.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.REDO), () -> performRedo(ims)));
        r1.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.DOC_START), () -> moveToDocStart(ims)));
        r1.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.DOC_END), () -> moveToDocEnd(ims)));
        r1.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.SELECT_LINE), () -> selectCurrentLine(ims)));
        r1.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.CLIPBOARD), () -> openClipboard(ims)));
        root.addView(r1, rowLp(ctx));

        // Row 2: Tab, Backspace, Cut, Paste, Select All, Copy
        LinearLayout r2 = makeRow(ctx);
        r2.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.TAB), () -> {
            InputConnection c = ic(ims);
            if (c != null) c.commitText("\t", 1);
        }));
        r2.addView(makeKey(ctx, "", 1f, true, false, icon(ctx, IconType.BACKSPACE), () -> sendKey(ims, KeyEvent.KEYCODE_DEL, 0)));
        r2.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.CUT), () -> performCut(ims)));
        r2.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.PASTE), () -> performPaste(ims)));
        r2.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.SELECT_ALL), () -> performSelectAll(ims)));
        r2.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.COPY), () -> performCopy(ims)));
        root.addView(r2, rowLp(ctx));

        // Row 3: Enter, Del Word Left, Del Word Right | Home, Up, End
        LinearLayout r3 = makeRow(ctx);
        r3.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.ENTER), () -> sendKey(ims, KeyEvent.KEYCODE_ENTER, 0)));
        r3.addView(makeKey(ctx, "a←", 1f, true, false, null, () -> deleteWordLeft(ims)));
        r3.addView(makeKey(ctx, "→b", 1f, true, false, null, () -> deleteWordRight(ims)));
        r3.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.LINE_START), () -> moveLineEdge(ims, true)));
        r3.addView(makeKey(ctx, "", 1f, true, false, icon(ctx, IconType.UP), () -> sendKey(ims, KeyEvent.KEYCODE_DPAD_UP, selectMode ? KeyEvent.META_SHIFT_ON : 0)));
        r3.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.LINE_END), () -> moveLineEdge(ims, false)));
        root.addView(r3, rowLp(ctx));

        // Row 4: ABC, Case Toggle (Aa), Select Word | Left, Select Toggle (<···>), Right
        LinearLayout r4 = makeRow(ctx);
        r4.addView(makeKey(ctx, I18n.tr("АБВ", "ABC", "ABC"), 1f, false, false, null, () -> hide(ims)));
        r4.addView(makeKey(ctx, "Aa", 1f, false, false, null, () -> toggleCase(ims)));
        r4.addView(makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.SELECT_WORD), () -> selectCurrentWord(ims)));
        r4.addView(makeKey(ctx, "", 1f, true, false, icon(ctx, IconType.LEFT), () -> moveHorizontal(ims, -1, false)));
        TextView selBtn = makeKey(ctx, "", 1f, false, false, icon(ctx, IconType.SELECT_MODE), () -> {
            selectMode = !selectMode;
            if (selectMode) {
                ExtractedText et = getExtracted(ims);
                selAnchor = (et != null) ? Math.max(0, et.selectionStart) : -1;
            } else {
                selAnchor = -1;
            }
            updateSelectButtonStyle();
        });
        selectBtnRef = new WeakReference<>(selBtn);
        r4.addView(selBtn);
        r4.addView(makeKey(ctx, "", 1f, true, false, icon(ctx, IconType.RIGHT), () -> moveHorizontal(ims, 1, false)));
        root.addView(r4, rowLp(ctx));

        // Row 5: Wide Spacebar (weight 3) | Word Left, Down, Word Right
        LinearLayout r5 = makeRow(ctx);
        r5.addView(makeKey(ctx, "", 3f, false, true, icon(ctx, IconType.SPACE), () -> {
            InputConnection c = ic(ims);
            if (c != null) c.commitText(" ", 1);
        }));
        r5.addView(makeKey(ctx, "", 1f, true, false, icon(ctx, IconType.WORD_LEFT), () -> moveHorizontal(ims, -1, true)));
        r5.addView(makeKey(ctx, "", 1f, true, false, icon(ctx, IconType.DOWN), () -> sendKey(ims, KeyEvent.KEYCODE_DPAD_DOWN, selectMode ? KeyEvent.META_SHIFT_ON : 0)));
        r5.addView(makeKey(ctx, "", 1f, true, false, icon(ctx, IconType.WORD_RIGHT), () -> moveHorizontal(ims, 1, true)));
        root.addView(r5, rowLp(ctx));

        return root;
    }

    private static void updateSelectButtonStyle() {
        TextView btn = selectBtnRef.get();
        if (btn == null) return;
        Context ctx = btn.getContext();
        if (selectMode) {
            btn.setBackground(makeBorderBg(ctx, "#1E293B", "#60A5FA"));
            btn.setTextColor(Color.parseColor("#93C5FD"));
        } else {
            btn.setBackground(null);
            btn.setTextColor(Color.parseColor("#E5E7EB"));
        }
    }

    private static LinearLayout makeRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    private static LinearLayout.LayoutParams rowLp(Context ctx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lp.topMargin = dp(ctx, 2);
        return lp;
    }

    private static TextView makeKey(Context ctx, String label, float weight, boolean repeatable,
                                    boolean bordered, Drawable icon, Runnable action) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(Color.parseColor("#E5E7EB"));
        float baseSp = label.length() >= 3 ? 17f : 20f;
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSp * currentLabelScale);
        tv.setTypeface(Typeface.DEFAULT);
        if (icon != null) {
            int sz = currentIconSizePx > 0 ? currentIconSizePx : dp(ctx, 25);
            int topIconPad = currentIconSizePx > 0 ? currentIconTopPadPx : dp(ctx, 9);
            icon.setBounds(0, 0, sz, sz);
            tv.setText("");
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, 1f);
            tv.setCompoundDrawables(null, icon, null, null);
            tv.setCompoundDrawablePadding(0);
            tv.setPadding(0, topIconPad, 0, 0);
        }
        Drawable normalBg = bordered ? makeBorderBg(ctx, "#111318", "#4B5563") : null;
        Drawable pressedBg = makeBorderBg(ctx, "#2A3242", "#60A5FA");
        tv.setBackground(normalBg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
        int m = dp(ctx, 2);
        lp.setMargins(m, m, m, m);
        tv.setLayoutParams(lp);

        if (repeatable) {
            final Runnable[] repeatTask = new Runnable[1];
            repeatTask[0] = () -> {
                tv.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                action.run();
                HANDLER.postDelayed(repeatTask[0], 70L);
            };
            tv.setOnTouchListener((v, ev) -> {
                int a = ev.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) {
                    v.setBackground(pressedBg);
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    action.run();
                    HANDLER.postDelayed(repeatTask[0], 320L);
                    return true;
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    v.setBackground(normalBg);
                    HANDLER.removeCallbacks(repeatTask[0]);
                    return true;
                }
                return false;
            });
        } else {
            tv.setOnTouchListener((v, ev) -> {
                int a = ev.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) {
                    v.setBackground(pressedBg);
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    if (v == selectBtnRef.get() && selectMode) {
                        updateSelectButtonStyle();
                    } else {
                        v.setBackground(normalBg);
                    }
                }
                return false;
            });
            tv.setOnClickListener(v -> action.run());
        }
        return tv;
    }

    private static GradientDrawable makeBorderBg(Context ctx, String fillHex, String strokeHex) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.parseColor(fillHex));
        d.setCornerRadius(dp(ctx, 8));
        d.setStroke(dp(ctx, 1), Color.parseColor(strokeHex));
        return d;
    }

    private static InputConnection ic(InputMethodService ims) {
        return ims == null ? null : ims.getCurrentInputConnection();
    }

    private static ExtractedText getExtracted(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return null;
        return c.getExtractedText(new ExtractedTextRequest(), 0);
    }

    private static void sendKey(InputMethodService ims, int keyCode, int meta) {
        InputConnection c = ic(ims);
        if (c == null) return;
        long now = SystemClock.uptimeMillis();
        c.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, meta));
        c.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0, meta));
    }

    private static void moveHorizontal(InputMethodService ims, int dir, boolean byWord) {
        InputConnection c = ic(ims);
        if (c == null) return;
        if (!selectMode) {
            int key = dir < 0 ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT;
            sendKey(ims, key, byWord ? KeyEvent.META_CTRL_ON : 0);
            return;
        }
        ExtractedText et = getExtracted(ims);
        if (et == null || et.text == null) {
            int key = dir < 0 ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT;
            sendKey(ims, key, KeyEvent.META_SHIFT_ON | (byWord ? KeyEvent.META_CTRL_ON : 0));
            return;
        }
        String s = et.text.toString();
        int len = s.length();
        int start = Math.max(0, Math.min(et.selectionStart, len));
        int end = Math.max(0, Math.min(et.selectionEnd, len));
        if (selAnchor < 0 || selAnchor > len) selAnchor = start;
        int cursor = (selAnchor == start) ? end : start;
        int next = cursor;
        if (!byWord) {
            next = Math.max(0, Math.min(len, cursor + dir));
        } else if (dir < 0) {
            while (next > 0 && Character.isWhitespace(s.charAt(next - 1))) next--;
            while (next > 0 && !Character.isWhitespace(s.charAt(next - 1))) next--;
        } else {
            while (next < len && Character.isWhitespace(s.charAt(next))) next++;
            while (next < len && !Character.isWhitespace(s.charAt(next))) next++;
        }
        c.setSelection(selAnchor, next);
    }

    private static void moveLineEdge(InputMethodService ims, boolean toStart) {
        InputConnection c = ic(ims);
        if (c == null) return;
        ExtractedText et = getExtracted(ims);
        if (et == null || et.text == null) {
            sendKey(ims, toStart ? KeyEvent.KEYCODE_MOVE_HOME : KeyEvent.KEYCODE_MOVE_END,
                    selectMode ? KeyEvent.META_SHIFT_ON : 0);
            return;
        }
        String s = et.text.toString();
        int len = s.length();
        int start = Math.max(0, Math.min(et.selectionStart, len));
        int end = Math.max(0, Math.min(et.selectionEnd, len));
        int cursor = (selectMode && selAnchor == start) ? end : start;
        int target;
        if (toStart) {
            int nl = s.lastIndexOf('\n', Math.max(0, cursor - 1));
            target = (nl < 0) ? 0 : nl + 1;
        } else {
            int nl = s.indexOf('\n', cursor);
            target = (nl < 0) ? len : nl;
        }
        if (selectMode) {
            if (selAnchor < 0 || selAnchor > len) selAnchor = start;
            c.setSelection(selAnchor, target);
        } else {
            c.setSelection(target, target);
        }
    }

    public static void performSelectAll(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        if (!c.performContextMenuAction(android.R.id.selectAll)) {
            sendKey(ims, KeyEvent.KEYCODE_A, KeyEvent.META_CTRL_ON);
        }
    }

    public static void performCopy(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        if (!c.performContextMenuAction(android.R.id.copy)) {
            CharSequence sel = c.getSelectedText(0);
            if (sel != null && sel.length() > 0) {
                ClipboardManager cm = (ClipboardManager) ims.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("text", sel));
            } else {
                sendKey(ims, KeyEvent.KEYCODE_C, KeyEvent.META_CTRL_ON);
            }
        }
    }

    public static void performCut(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        if (!c.performContextMenuAction(android.R.id.cut)) {
            CharSequence sel = c.getSelectedText(0);
            if (sel != null && sel.length() > 0) {
                ClipboardManager cm = (ClipboardManager) ims.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("text", sel));
                c.commitText("", 1);
            } else {
                sendKey(ims, KeyEvent.KEYCODE_X, KeyEvent.META_CTRL_ON);
            }
        }
    }

    public static void performPaste(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        if (!c.performContextMenuAction(android.R.id.paste)) {
            ClipboardManager cm = (ClipboardManager) ims.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence txt = cm.getPrimaryClip().getItemAt(0).coerceToText(ims);
                if (txt != null) c.commitText(txt, 1);
            } else {
                sendKey(ims, KeyEvent.KEYCODE_V, KeyEvent.META_CTRL_ON);
            }
        }
    }

    public static void openClipboard(InputMethodService ims) {
        if (ims == null) return;
        try {
            Dialog dlg = ims.getWindow();
            View decor = (dlg != null && dlg.getWindow() != null) ? dlg.getWindow().getDecorView() : null;
            if (decor != null) {
                String localized = null;
                try {
                    int resId = ims.getResources().getIdentifier("clipboard", "string", ims.getPackageName());
                    if (resId != 0) localized = ims.getString(resId);
                } catch (Throwable ignored) {}

                View target = findClipboardToolbarButton(decor, localized);
                if (target != null) {
                    hide(ims);
                    final View btn = target;
                    HANDLER.postDelayed(() -> {
                        try {
                            if (!btn.performClick()) {
                                btn.callOnClick();
                            }
                            Log.i(TAG, "Opened SwiftKey clipboard via toolbar button");
                        } catch (Throwable t) {
                            Log.e(TAG, "Failed clicking clipboard toolbar button", t);
                        }
                    }, 40L);
                    return;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "openClipboard lookup failed", t);
        }
        Log.w(TAG, "Clipboard toolbar button not found, falling back to paste");
        performPaste(ims);
    }

    private static View findClipboardToolbarButton(View root, String localizedLabel) {
        if (root == null) return null;
        if (OVERLAY_TAG.equals(root.getTag())) return null;
        if (root.getVisibility() != View.VISIBLE) return null;

        CharSequence cd = root.getContentDescription();
        if (cd != null && cd.length() > 0) {
            String s = cd.toString().trim();
            String lower = s.toLowerCase();
            boolean match = (localizedLabel != null && !localizedLabel.isEmpty()
                    && s.equalsIgnoreCase(localizedLabel.trim()))
                    || lower.contains("clipboard")
                    || lower.contains("буфер");
            if (match) {
                View clickable = root;
                while (clickable != null && !clickable.isClickable() && clickable.getParent() instanceof View) {
                    clickable = (View) clickable.getParent();
                }
                if (clickable != null && clickable.isClickable() && !OVERLAY_TAG.equals(clickable.getTag())) {
                    return clickable;
                }
                return root;
            }
        }

        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findClipboardToolbarButton(vg.getChildAt(i), localizedLabel);
                if (found != null) return found;
            }
        }
        return null;
    }

    public static void performUndo(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        if (!c.performContextMenuAction(android.R.id.undo)) {
            sendKey(ims, KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON);
        }
    }

    public static void performRedo(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        if (!c.performContextMenuAction(android.R.id.redo)) {
            sendKey(ims, KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON | KeyEvent.META_SHIFT_ON);
        }
    }

    private static void moveToDocStart(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        if (selectMode) {
            ExtractedText et = getExtracted(ims);
            int anchor = (selAnchor >= 0) ? selAnchor : (et != null ? Math.max(0, et.selectionStart) : 0);
            c.setSelection(anchor, 0);
        } else {
            c.setSelection(0, 0);
        }
    }

    private static void moveToDocEnd(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        ExtractedText et = getExtracted(ims);
        if (et != null && et.text != null) {
            int len = et.text.length();
            if (selectMode) {
                int anchor = (selAnchor >= 0) ? selAnchor : Math.max(0, et.selectionStart);
                c.setSelection(anchor, len);
            } else {
                c.setSelection(len, len);
            }
        } else {
            sendKey(ims, KeyEvent.KEYCODE_MOVE_END, KeyEvent.META_CTRL_ON | (selectMode ? KeyEvent.META_SHIFT_ON : 0));
        }
    }

    private static void selectCurrentLine(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        ExtractedText et = getExtracted(ims);
        if (et != null && et.text != null) {
            String s = et.text.toString();
            int len = s.length();
            int pos = Math.max(0, Math.min(et.selectionStart, len));
            int nlStart = s.lastIndexOf('\n', Math.max(0, pos - 1));
            int start = (nlStart < 0) ? 0 : nlStart + 1;
            int nlEnd = s.indexOf('\n', pos);
            int end = (nlEnd < 0) ? len : nlEnd;
            c.setSelection(start, end);
            return;
        }
        sendKey(ims, KeyEvent.KEYCODE_MOVE_HOME, 0);
        sendKey(ims, KeyEvent.KEYCODE_MOVE_END, KeyEvent.META_SHIFT_ON);
    }

    private static void selectCurrentWord(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        ExtractedText et = getExtracted(ims);
        if (et == null || et.text == null) return;
        String s = et.text.toString();
        int pos = Math.max(0, Math.min(et.selectionStart, s.length()));
        int start = pos;
        while (start > 0 && !Character.isWhitespace(s.charAt(start - 1))) start--;
        int end = pos;
        while (end < s.length() && !Character.isWhitespace(s.charAt(end))) end++;
        if (end > start) {
            c.setSelection(start, end);
        }
    }

    private static void toggleCase(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        CharSequence sel = c.getSelectedText(0);
        if (sel == null || sel.length() == 0) {
            selectCurrentWord(ims);
            sel = c.getSelectedText(0);
        }
        if (sel == null || sel.length() == 0) return;
        String s = sel.toString();
        String next;
        if (s.equals(s.toLowerCase())) {
            next = Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
        } else if (s.equals(s.toUpperCase())) {
            next = s.toLowerCase();
        } else {
            next = s.toUpperCase();
        }
        c.commitText(next, 1);
    }

    private static void deleteWordLeft(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        CharSequence before = c.getTextBeforeCursor(64, 0);
        if (before == null || before.length() == 0) return;
        int i = before.length();
        while (i > 0 && Character.isWhitespace(before.charAt(i - 1))) i--;
        while (i > 0 && !Character.isWhitespace(before.charAt(i - 1))) i--;
        int count = before.length() - i;
        if (count > 0) c.deleteSurroundingText(count, 0);
    }

    private static void deleteWordRight(InputMethodService ims) {
        InputConnection c = ic(ims);
        if (c == null) return;
        CharSequence after = c.getTextAfterCursor(64, 0);
        if (after == null || after.length() == 0) return;
        int i = 0;
        while (i < after.length() && Character.isWhitespace(after.charAt(i))) i++;
        while (i < after.length() && !Character.isWhitespace(after.charAt(i))) i++;
        if (i > 0) c.deleteSurroundingText(0, i);
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    private enum IconType {
        UNDO, REDO, DOC_START, DOC_END, SELECT_LINE, CLIPBOARD,
        TAB, BACKSPACE, CUT, PASTE, SELECT_ALL, COPY,
        ENTER, LINE_START, UP, LINE_END,
        SELECT_WORD, LEFT, SELECT_MODE, RIGHT,
        SPACE, WORD_LEFT, DOWN, WORD_RIGHT
    }

    private static Drawable icon(Context ctx, IconType type) {
        return new KeyIconDrawable(ctx, type);
    }

    /** Uniform 24x24 vector line-art icons matching My Keyboard's monolithic style. */
    private static final class KeyIconDrawable extends Drawable {
        private final Paint paint;
        private final Paint fillPaint;
        private final IconType type;

        KeyIconDrawable(Context ctx, IconType type) {
            this.type = type;
            float d = ctx.getResources().getDisplayMetrics().density;
            paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(Color.parseColor("#E5E7EB"));
            paint.setStrokeWidth(Math.max(2f, d * 1.8f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);

            fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(Color.parseColor("#E5E7EB"));
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            float s = Math.min(b.width(), b.height()) / 24f;
            float ox = b.left + (b.width() - 24f * s) * 0.5f;
            float oy = b.top + (b.height() - 24f * s) * 0.5f;
            c.save();
            c.translate(ox, oy);

            Path p = new Path();
            switch (type) {
                case UNDO:
                    p.moveTo(9 * s, 7 * s); p.lineTo(4 * s, 11 * s); p.lineTo(9 * s, 15 * s);
                    c.drawPath(p, paint);
                    p.reset();
                    p.moveTo(5 * s, 11 * s); p.lineTo(14.5f * s, 11 * s);
                    p.cubicTo(19 * s, 11 * s, 19 * s, 18 * s, 14.5f * s, 18 * s);
                    p.lineTo(11 * s, 18 * s);
                    c.drawPath(p, paint);
                    break;
                case REDO:
                    p.moveTo(15 * s, 7 * s); p.lineTo(20 * s, 11 * s); p.lineTo(15 * s, 15 * s);
                    c.drawPath(p, paint);
                    p.reset();
                    p.moveTo(19 * s, 11 * s); p.lineTo(9.5f * s, 11 * s);
                    p.cubicTo(5 * s, 11 * s, 5 * s, 18 * s, 9.5f * s, 18 * s);
                    p.lineTo(13 * s, 18 * s);
                    c.drawPath(p, paint);
                    break;
                case DOC_START:
                    c.drawLine(5 * s, 5 * s, 19 * s, 5 * s, paint);
                    c.drawLine(12 * s, 8 * s, 12 * s, 20 * s, paint);
                    p.moveTo(7 * s, 13 * s); p.lineTo(12 * s, 8 * s); p.lineTo(17 * s, 13 * s);
                    c.drawPath(p, paint);
                    break;
                case DOC_END:
                    c.drawLine(5 * s, 19 * s, 19 * s, 19 * s, paint);
                    c.drawLine(12 * s, 4 * s, 12 * s, 16 * s, paint);
                    p.moveTo(7 * s, 11 * s); p.lineTo(12 * s, 16 * s); p.lineTo(17 * s, 11 * s);
                    c.drawPath(p, paint);
                    break;
                case SELECT_LINE:
                    c.drawLine(4 * s, 7 * s, 20 * s, 7 * s, paint);
                    c.drawLine(4 * s, 12 * s, 20 * s, 12 * s, paint);
                    c.drawLine(4 * s, 17 * s, 15 * s, 17 * s, paint);
                    break;
                case CLIPBOARD:
                    c.drawRoundRect(new RectF(5 * s, 5 * s, 19 * s, 21 * s), 2 * s, 2 * s, paint);
                    c.drawRoundRect(new RectF(9 * s, 3 * s, 15 * s, 6.5f * s), 1.2f * s, 1.2f * s, paint);
                    c.drawLine(8.5f * s, 11 * s, 15.5f * s, 11 * s, paint);
                    c.drawLine(8.5f * s, 14.5f * s, 15.5f * s, 14.5f * s, paint);
                    c.drawLine(8.5f * s, 18 * s, 13 * s, 18 * s, paint);
                    break;
                case TAB:
                    p.moveTo(6 * s, 6 * s); p.lineTo(12 * s, 12 * s); p.lineTo(6 * s, 18 * s);
                    p.moveTo(12 * s, 6 * s); p.lineTo(18 * s, 12 * s); p.lineTo(12 * s, 18 * s);
                    c.drawPath(p, paint);
                    break;
                case BACKSPACE:
                    p.moveTo(9 * s, 6 * s); p.lineTo(20 * s, 6 * s); p.lineTo(20 * s, 18 * s);
                    p.lineTo(9 * s, 18 * s); p.lineTo(3.5f * s, 12 * s); p.close();
                    c.drawPath(p, paint);
                    c.drawLine(11.5f * s, 9.5f * s, 16.5f * s, 14.5f * s, paint);
                    c.drawLine(16.5f * s, 9.5f * s, 11.5f * s, 14.5f * s, paint);
                    break;
                case CUT:
                    c.drawCircle(7.5f * s, 17 * s, 2.6f * s, paint);
                    c.drawCircle(16.5f * s, 17 * s, 2.6f * s, paint);
                    c.drawLine(9 * s, 14.8f * s, 17 * s, 5 * s, paint);
                    c.drawLine(15 * s, 14.8f * s, 7 * s, 5 * s, paint);
                    break;
                case PASTE:
                    c.drawRoundRect(new RectF(5 * s, 5 * s, 19 * s, 21 * s), 2 * s, 2 * s, paint);
                    c.drawRoundRect(new RectF(9 * s, 3 * s, 15 * s, 6.5f * s), 1.2f * s, 1.2f * s, paint);
                    c.drawLine(12 * s, 9.5f * s, 12 * s, 17.5f * s, paint);
                    p.moveTo(9 * s, 14.5f * s); p.lineTo(12 * s, 17.5f * s); p.lineTo(15 * s, 14.5f * s);
                    c.drawPath(p, paint);
                    break;
                case SELECT_ALL:
                    // Corner brackets
                    p.moveTo(4 * s, 8 * s); p.lineTo(4 * s, 4 * s); p.lineTo(8 * s, 4 * s);
                    p.moveTo(16 * s, 4 * s); p.lineTo(20 * s, 4 * s); p.lineTo(20 * s, 8 * s);
                    p.moveTo(20 * s, 16 * s); p.lineTo(20 * s, 20 * s); p.lineTo(16 * s, 20 * s);
                    p.moveTo(8 * s, 20 * s); p.lineTo(4 * s, 20 * s); p.lineTo(4 * s, 16 * s);
                    c.drawPath(p, paint);
                    c.drawLine(8 * s, 9 * s, 16 * s, 9 * s, paint);
                    c.drawLine(8 * s, 12 * s, 16 * s, 12 * s, paint);
                    c.drawLine(8 * s, 15 * s, 13 * s, 15 * s, paint);
                    break;
                case COPY:
                    c.drawRoundRect(new RectF(8 * s, 8 * s, 19 * s, 20 * s), 1.8f * s, 1.8f * s, paint);
                    p.moveTo(16 * s, 8 * s); p.lineTo(16 * s, 5 * s); p.lineTo(5 * s, 5 * s);
                    p.lineTo(5 * s, 16 * s); p.lineTo(8 * s, 16 * s);
                    c.drawPath(p, paint);
                    break;
                case ENTER:
                    p.moveTo(19 * s, 6 * s); p.lineTo(19 * s, 14 * s); p.lineTo(6 * s, 14 * s);
                    c.drawPath(p, paint);
                    p.reset();
                    p.moveTo(10 * s, 10 * s); p.lineTo(6 * s, 14 * s); p.lineTo(10 * s, 18 * s);
                    c.drawPath(p, paint);
                    break;
                case LINE_START:
                    c.drawLine(5 * s, 6 * s, 5 * s, 18 * s, paint);
                    c.drawLine(9 * s, 12 * s, 20 * s, 12 * s, paint);
                    p.moveTo(14 * s, 7 * s); p.lineTo(9 * s, 12 * s); p.lineTo(14 * s, 17 * s);
                    c.drawPath(p, paint);
                    break;
                case LINE_END:
                    c.drawLine(19 * s, 6 * s, 19 * s, 18 * s, paint);
                    c.drawLine(4 * s, 12 * s, 15 * s, 12 * s, paint);
                    p.moveTo(10 * s, 7 * s); p.lineTo(15 * s, 12 * s); p.lineTo(10 * s, 17 * s);
                    c.drawPath(p, paint);
                    break;
                case UP:
                    p.moveTo(5 * s, 15 * s); p.lineTo(12 * s, 8 * s); p.lineTo(19 * s, 15 * s);
                    c.drawPath(p, paint);
                    break;
                case DOWN:
                    p.moveTo(5 * s, 9 * s); p.lineTo(12 * s, 16 * s); p.lineTo(19 * s, 9 * s);
                    c.drawPath(p, paint);
                    break;
                case LEFT:
                    p.moveTo(15 * s, 5 * s); p.lineTo(8 * s, 12 * s); p.lineTo(15 * s, 19 * s);
                    c.drawPath(p, paint);
                    break;
                case RIGHT:
                    p.moveTo(9 * s, 5 * s); p.lineTo(16 * s, 12 * s); p.lineTo(9 * s, 19 * s);
                    c.drawPath(p, paint);
                    break;
                case SELECT_MODE:
                    p.moveTo(7 * s, 7 * s); p.lineTo(2.5f * s, 12 * s); p.lineTo(7 * s, 17 * s);
                    p.moveTo(17 * s, 7 * s); p.lineTo(21.5f * s, 12 * s); p.lineTo(17 * s, 17 * s);
                    c.drawPath(p, paint);
                    c.drawCircle(8.5f * s, 12 * s, 1.3f * s, fillPaint);
                    c.drawCircle(12f * s, 12 * s, 1.3f * s, fillPaint);
                    c.drawCircle(15.5f * s, 12 * s, 1.3f * s, fillPaint);
                    break;
                case SELECT_WORD:
                    p.moveTo(5 * s, 19 * s); p.lineTo(7 * s, 13 * s); p.lineTo(16 * s, 4 * s);
                    p.lineTo(20 * s, 8 * s); p.lineTo(11 * s, 17 * s); p.close();
                    c.drawPath(p, paint);
                    c.drawLine(14 * s, 19 * s, 20 * s, 19 * s, paint);
                    break;
                case SPACE:
                    p.moveTo(4 * s, 11 * s); p.lineTo(4 * s, 15 * s); p.lineTo(20 * s, 15 * s); p.lineTo(20 * s, 11 * s);
                    c.drawPath(p, paint);
                    break;
                case WORD_LEFT:
                    c.drawLine(5 * s, 12 * s, 19 * s, 12 * s, paint);
                    p.moveTo(11 * s, 6 * s); p.lineTo(5 * s, 12 * s); p.lineTo(11 * s, 18 * s);
                    c.drawPath(p, paint);
                    break;
                case WORD_RIGHT:
                    c.drawLine(5 * s, 12 * s, 19 * s, 12 * s, paint);
                    p.moveTo(13 * s, 6 * s); p.lineTo(19 * s, 12 * s); p.lineTo(13 * s, 18 * s);
                    c.drawPath(p, paint);
                    break;
            }
            c.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); fillPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); fillPaint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
