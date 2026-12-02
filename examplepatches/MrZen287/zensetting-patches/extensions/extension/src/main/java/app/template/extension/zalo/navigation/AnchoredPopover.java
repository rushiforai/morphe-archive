package app.template.extension.zalo.navigation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import app.template.extension.zalo.ui.ZaloUi;

final class AnchoredPopover {
    private final View anchor;
    private final PopupWindow window;
    private final LinearLayout root;
    private final FrameLayout arrowRow;
    final LinearLayout content;

    AnchoredPopover(View anchor) {
        this.anchor = anchor;
        Context context = anchor.getContext();
        int color = ZaloUi.dialogColor(context, ZaloUi.isDarkMode(context));
        root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        arrowRow = new FrameLayout(context);
        root.addView(arrowRow, new LinearLayout.LayoutParams(-1, dp(context, 8)));
        int arrowId = context.getResources().getIdentifier(
            "ic_popover_arrow_top_center", "drawable", context.getPackageName());
        View arrow;
        if (arrowId != 0) {
            ImageView image = new ImageView(context);
            image.setImageResource(arrowId);
            image.setColorFilter(color);
            image.setScaleType(ImageView.ScaleType.FIT_XY);
            arrow = image;
        } else {
            arrow = new View(context) {
                private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Path tip = new Path();
                @Override protected void onDraw(Canvas canvas) {
                    paint.setColor(color);
                    tip.reset();
                    tip.moveTo(getWidth() / 2f, 0);
                    tip.lineTo(getWidth(), getHeight());
                    tip.lineTo(0, getHeight());
                    tip.close();
                    canvas.drawPath(tip, paint);
                }
            };
        }
        arrowRow.addView(arrow, new FrameLayout.LayoutParams(dp(context, 16), -1));
        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(color);
        fill.setCornerRadius(dp(context, 12));
        content.setBackground(fill);
        content.setClipToOutline(true);
        root.addView(content, new LinearLayout.LayoutParams(-1, -2));

        window = new PopupWindow(root, 0, -2, true);
        window.setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        window.setOutsideTouchable(true);
        window.setElevation(dp(context, 8));
    }

    void show(int widthDp) {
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
        View arrow = arrowRow.getChildAt(0);
        FrameLayout.LayoutParams placement = (FrameLayout.LayoutParams) arrow.getLayoutParams();
        placement.leftMargin = Math.max(inset, Math.min(center - left - placement.width / 2,
            width - inset - placement.width));
        arrow.setLayoutParams(placement);
        window.setWidth(width);
        window.showAsDropDown(anchor, left - position[0], dp(context, 2), Gravity.LEFT);
    }

    void dismiss() {
        window.dismiss();
    }

    static int dp(Context context, int dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
