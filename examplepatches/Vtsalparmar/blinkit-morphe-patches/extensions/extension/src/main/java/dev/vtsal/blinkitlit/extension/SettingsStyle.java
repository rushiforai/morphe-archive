package dev.vtsal.blinkitlit.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

final class SettingsStyle {
    private SettingsStyle(){}
    // Read the verified Blinkit preference helpers without changing the user's theme.
    // For System Default use system configuration; explicit choices use the app preference.
    static boolean dark(Context c){
        if(c instanceof PatchSettingsActivity){
            Boolean night=AmoledTheme.currentNight();
            if(night!=null)return night;
            return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        }
        try {
            Class<?> appearance=Class.forName("org.chromium.support_lib_boundary.util.b");
            boolean follow=Boolean.TRUE.equals(appearance.getMethod("b0").invoke(null));
            if(follow)return (Resources.getSystem().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
            return Boolean.TRUE.equals(appearance.getMethod("a0").invoke(null));
        }catch(ReflectiveOperationException | RuntimeException | LinkageError ignored){
            return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        }
    }
    static boolean amoled(Context c){return AmoledTheme.active()&&dark(c);}
    static int ink(Context c){return dark(c)?0xfff2f2f2:0xff202020;}
    static int secondary(Context c){return dark(c)?0xffb0b0b0:0xff686868;}
    static int line(Context c){return amoled(c)?0xff292929:dark(c)?0xff363636:0xffe9e9e9;}
    static int surface(Context c){return amoled(c)?AmoledPalette.SURFACE:dark(c)?0xff242424:0xffffffff;}
    static int background(Context c){return amoled(c)?AmoledPalette.BLACK:dark(c)?0xff121212:0xfff6f6f6;}
    static int green(Context c){return dark(c)?0xff72d28b:0xff16853e;}
    static int selected(Context c){return dark(c)?0xff203c2b:0xfff0faf2;}
    static int inactive(Context c){return dark(c)?0xff777777:0xffbdbdbd;}
    static int dp(Context c,int n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
    static Typeface font(Context c,boolean bold){
        try {
            int id=c.getResources().getIdentifier(bold?"okra_semibold":"okra_regular","font",c.getPackageName());
            if(id!=0 && Build.VERSION.SDK_INT>=26)return c.getResources().getFont(id);
        }catch(RuntimeException ignored){}
        return Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL);
    }
    static TextView text(Context c,String value,int size,int color,boolean bold){
        TextView t=new TextView(c);t.setText(value);t.setTextColor(color);t.setTextSize(size);t.setTypeface(font(c,bold));return t;
    }
    static GradientDrawable rounded(Context c,int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));return d;
    }
    static LinearLayout row(Context c,String title,String sub,boolean arrow){
        LinearLayout r=new LinearLayout(c);r.setOrientation(LinearLayout.HORIZONTAL);r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(dp(c,56));r.setPadding(dp(c,16),dp(c,12),dp(c,16),dp(c,12));
        r.setBackground(new RippleDrawable(ColorStateList.valueOf(dark(c)?0x20ffffff:0x12000000),rounded(c,surface(c),0),null));
        LinearLayout words=new LinearLayout(c);words.setOrientation(LinearLayout.VERTICAL);
        words.addView(text(c,title,15,ink(c),true));
        if(sub!=null){TextView s=text(c,sub,12,secondary(c),false);s.setPadding(0,dp(c,4),0,0);words.addView(s);}
        r.addView(words,new LinearLayout.LayoutParams(0,-2,1));
        if(arrow){TextView a=text(c,"›",24,secondary(c),false);a.setPadding(dp(c,12),0,0,0);r.addView(a);}
        return r;
    }
}
