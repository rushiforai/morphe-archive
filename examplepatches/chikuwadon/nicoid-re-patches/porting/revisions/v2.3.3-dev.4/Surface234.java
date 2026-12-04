package e.e.a;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.Spinner;

/** Device-feedback fixes; preserve existing widget layout, callbacks and checked state. */
public final class Surface234 {
    private Surface234() {}
    private static int popupColor233(Context context) {
        TypedValue value=new TypedValue();
        if(context.getTheme().resolveAttribute(0x7f0301cf,value,true)
                && value.type>=TypedValue.TYPE_FIRST_COLOR_INT && value.type<=TypedValue.TYPE_LAST_COLOR_INT)
            return value.data;
        // Fallback for a context without the new theme attribute.
        if(context.getTheme().resolveAttribute(0x7f030197,value,true)
                && value.type>=TypedValue.TYPE_FIRST_COLOR_INT && value.type<=TypedValue.TYPE_LAST_COLOR_INT)
            return value.data==0xff303238?0xff222428:value.data;
        return (context.getResources().getConfiguration().uiMode&48)==32?0xff222428:0xfff5f5f5;
    }
    public static void spinner233(Spinner spinner,Drawable previous) {
        // Unlike a menu, the spinner dropdown needs no vertical background padding.
        // Its adapter already supplies the existing per-item height and padding.
        GradientDrawable surface=new GradientDrawable();
        surface.setColor(popupColor233(spinner.getContext()));
        surface.setCornerRadius(12*spinner.getResources().getDisplayMetrics().density);
        spinner.setPopupBackgroundDrawable(surface);
    }
    public static void spinnerRow234(View row) {
        // The old ThemedSpinner path painted an opaque rectangular row with
        // the dialog surface. Let the popup surface and native list selector show.
        row.setBackgroundColor(Color.TRANSPARENT);
    }
    public static void follow234(View button,Drawable background) {
        // FollowIcon renders the user glyph itself in onDraw. The old default
        // foreground can be square; give this particular button a circular mask.
        int l=button.getPaddingLeft(),t=button.getPaddingTop(),r=button.getPaddingRight(),b=button.getPaddingBottom();
        GradientDrawable mask=new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);mask.setColor(Color.WHITE);
        int surface=popupColor233(button.getContext());
        int ink=Color.red(surface)*299+Color.green(surface)*587+Color.blue(surface)*114<128000?0x33ffffff:0x26000000;
        button.setForeground(null);
        button.setStateListAnimator(null);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(ink),background,mask));
        button.setPadding(l,t,r,b);
    }
}
