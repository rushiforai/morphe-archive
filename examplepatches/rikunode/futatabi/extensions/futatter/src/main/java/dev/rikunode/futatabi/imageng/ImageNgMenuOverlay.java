package dev.rikunode.futatabi.imageng;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

/** Supplemental native menu row. It does not replace or invoke stock Flutter actions.
 * The caller must have a fresh selected-image event from the visible ThumbDialog.
 */
public final class ImageNgMenuOverlay {
    private ImageNgMenuOverlay() {}

    public static PopupWindow show(Activity activity, Runnable register, Runnable manage) {
        if (activity.isFinishing() || activity.isDestroyed() || Build.VERSION.SDK_INT < 29)
            return null;
        View decor=activity.getWindow().getDecorView();
        if (!decor.isAttachedToWindow() || !activity.hasWindowFocus()) return null;
        float density=activity.getResources().getDisplayMetrics().density;
        int pad=Math.round(8*density);
        int width=Math.min(decor.getWidth()-4*pad,Math.round(320*density));
        if (width<Math.round(220*density)) return null;
        LinearLayout row=new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(pad,pad,pad,pad);
        GradientDrawable bg=new GradientDrawable();
        android.util.TypedValue color=new android.util.TypedValue();
        if(activity.getTheme().resolveAttribute(android.R.attr.colorBackgroundFloating,color,true)
                && color.type>=android.util.TypedValue.TYPE_FIRST_COLOR_INT
                && color.type<=android.util.TypedValue.TYPE_LAST_COLOR_INT)
            bg.setColor(color.data);
        else bg.setColor(Color.WHITE);
        bg.setCornerRadius(Math.round(12*density));
        row.setBackground(bg);
        PopupWindow popup=new PopupWindow(row,width,ViewGroup.LayoutParams.WRAP_CONTENT,true);
        popup.setBackgroundDrawable(bg);
        popup.setOutsideTouchable(true);
        popup.setTouchModal(false);
        popup.setElevation(Math.round(6*density));
        Button add=new Button(activity);
        add.setText("画像NG登録");
        Button rules=new Button(activity);
        rules.setText("画像NG管理");
        row.addView(add,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1));
        row.addView(rules,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1));
        add.setEnabled(register!=null);
        add.setOnClickListener(v->{popup.dismiss();if(register!=null)register.run();});
        rules.setOnClickListener(v->{popup.dismiss();if(manage!=null)manage.run();});
        popup.showAtLocation(decor,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,0,Math.round(24*density));
        return popup;
    }
}
