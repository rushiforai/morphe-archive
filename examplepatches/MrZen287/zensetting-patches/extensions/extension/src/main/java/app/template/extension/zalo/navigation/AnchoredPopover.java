package app.template.extension.zalo.navigation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import app.template.extension.zalo.ui.ZaloUi;

public final class AnchoredPopover {
    private final View anchor;
    private final PopupWindow window;
    private final LinearLayout root;
    private float arrowCenter;
    private boolean aboveAnchor;
    final LinearLayout content;

    public AnchoredPopover(View anchor) {
        this(anchor, false);
    }

    public AnchoredPopover(View anchor, boolean scrollable) {
        this.anchor = anchor;
        Context context = anchor.getContext();
        boolean dark = ZaloUi.isDarkMode(context, anchor);
        int color = dark ? 0xFF2B2D30 : ZaloUi.dialogColor(context, false);
        int arrowHeight = dp(context, 8);
        int radius = dp(context, 12);
        float stroke = Math.max(1, dp(context, 1));
        root = new LinearLayout(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path outline = new Path();
            private final RectF corner = new RectF();

            @Override protected void onDraw(Canvas canvas) {
                float left = stroke / 2, top = arrowHeight + left;
                float right = getWidth() - left, bottom = getHeight() - left;
                float r = Math.min(radius, Math.min((right - left) / 2, (bottom - top) / 2));
                if (r <= 0) return;
                float half = Math.min(arrowHeight, Math.max(0, (right - left) / 2 - r));
                float tip = Math.max(left + r + half, Math.min(arrowCenter, right - r - half));
                outline.reset();
                outline.moveTo(left + r, top);
                outline.lineTo(tip - half, top);
                outline.lineTo(tip, left);
                outline.lineTo(tip + half, top);
                outline.lineTo(right - r, top);
                corner.set(right - 2*r, top, right, top + 2*r);
                outline.arcTo(corner, -90, 90);
                outline.lineTo(right, bottom - r);
                corner.offsetTo(right - 2*r, bottom - 2*r);
                outline.arcTo(corner, 0, 90);
                outline.lineTo(left + r, bottom);
                corner.offsetTo(left, bottom - 2*r);
                outline.arcTo(corner, 90, 90);
                outline.lineTo(left, top + r);
                corner.offsetTo(left, top);
                outline.arcTo(corner, 180, 90);
                outline.close();
                int state = canvas.save();
                if (aboveAnchor) {
                    canvas.translate(0, getHeight());
                    canvas.scale(1, -1);
                }
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(color);
                canvas.drawPath(outline, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                paint.setColor(dark ? 0x30FFFFFF : 0x200F172A);
                canvas.drawPath(outline, paint);
                canvas.restoreToCount(state);
            }
        };
        root.setWillNotDraw(false);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, arrowHeight, 0, 0);
        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        if (scrollable) {
            var scroll = new android.widget.ScrollView(context);
            scroll.addView(content, new android.widget.FrameLayout.LayoutParams(-1, -2));
            root.addView(scroll, new LinearLayout.LayoutParams(-1, -2));
        } else {
            root.addView(content, new LinearLayout.LayoutParams(-1, -2));
        }

        window = new PopupWindow(root, 0, -2, true);
        window.setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        window.setOutsideTouchable(true);
        root.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) -> alignArrow());
        window.setElevation(dp(context, 8));
    }

    public void addRow(View row, int heightDp) {
        content.addView(row, new LinearLayout.LayoutParams(-1, dp(anchor.getContext(), heightDp)));
    }

    public void addContentView(View view) {
        content.addView(view, new LinearLayout.LayoutParams(-1, -2));
    }

    public void addAction(String label, int iconId, boolean dark, Runnable action) {
        Context context = content.getContext();
        android.widget.Button button = new android.widget.Button(context, null, android.R.attr.borderlessButtonStyle);
        button.setText(label);
        button.setAllCaps(false);
        button.setSingleLine(true);
        button.setEllipsize(android.text.TextUtils.TruncateAt.END);
        button.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        android.graphics.drawable.Drawable icon = context.getDrawable(iconId);
        if (icon != null) {
            icon = icon.mutate();
            int size = dp(context, 20);
            icon.setBounds(0, 0, size, size);
            icon.setTint(dark ? android.graphics.Color.WHITE : 0xFF192532);
            button.setCompoundDrawablesRelative(icon, null, null, null);
            button.setCompoundDrawablePadding(dp(context, 9));
        }
        button.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
        int inset = dp(context, 16);
        button.setPaddingRelative(inset, 0, inset, 0);
        button.setTextColor(dark ? 0xFFF1F4FA : 0xFF192532);
        content.addView(button, new android.widget.LinearLayout.LayoutParams(-1, dp(context, 46)));
        button.setOnClickListener(view -> {
            dismiss();
            action.run();
        });
    }

    public void show(int widthDp) {
        Context context = anchor.getContext();
        Rect frame = new Rect();
        anchor.getWindowVisibleDisplayFrame(frame);
        int[] position = new int[2];
        anchor.getLocationOnScreen(position);
        int inset = dp(context, 8);
        int width = Math.min(dp(context, widthDp), frame.width() - 2 * inset);
        if (width <= 0 || !anchor.isAttachedToWindow()) return;
        int center = position[0] + anchor.getWidth() / 2;
        int left = Math.max(frame.left + inset, Math.min(center - width / 2, frame.right - inset - width));
        arrowCenter = center - left;
        window.setWidth(width);
        window.showAsDropDown(anchor, left - position[0], dp(context, 0), Gravity.LEFT);
        alignArrow();
    }

    private void alignArrow() {
        if (!window.isShowing() || aboveAnchor == window.isAboveAnchor()) return;
        aboveAnchor = window.isAboveAnchor();
        int tip = dp(anchor.getContext(), 8);
        root.setPadding(0, aboveAnchor ? 0 : tip, 0, aboveAnchor ? tip : 0);
        root.invalidate();
    }

    public void enableKeyboardInput() {
        window.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }

    public void dismiss() {
        window.dismiss();
    }

    static int dp(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
