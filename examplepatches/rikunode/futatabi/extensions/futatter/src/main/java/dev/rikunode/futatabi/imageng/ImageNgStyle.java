package dev.rikunode.futatabi.imageng;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.*;

/** Native approximation of the stock 3.1.1 Material dialog palette and metrics.
 * Use the app's bundled default font, not the Android AlertDialog theme. */
final class ImageNgStyle {
    final Activity a;
    final int foreground, secondary, surface, accent, selection;
    private static Typeface medium,bold,regular;
    ImageNgStyle(Activity a){
        this.a=a;
        long mode=-1;
        int seed=0xff03a9f4;
        try{
            android.content.SharedPreferences p=a.getSharedPreferences("FlutterSharedPreferences",Context.MODE_PRIVATE);
            mode=p.getLong("flutter.themeMode",1L);
            Object value=p.getAll().get("flutter.mainColor");
            if(value instanceof Number)seed=(int)((Number)value).longValue()|0xff000000;
        }catch(RuntimeException ignored){}
        boolean dark=mode==1||mode==2||(mode<0&&(a.getResources().getConfiguration().uiMode&
                Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);
        foreground=dark?0xffe1e2e8:0xff191c20;
        secondary=dark?0xffc3c7ce:0xff43474e;
        surface=dark?0xff1b2027:0xffebeff7;
        accent=seed;selection=dark?0xffa0cafd:0xff36618e;
        if(medium==null){
            regular=font("Regular",Typeface.NORMAL);
            medium=font("Medium",Typeface.NORMAL);
            bold=font("Bold",Typeface.BOLD);
        }
    }
    private Typeface font(String name,int fallback){
        try{return Typeface.createFromAsset(a.getAssets(),"flutter_assets/assets/fonts/Noto_Sans_JP/NotoSansJP-"+name+".otf");}
        catch(RuntimeException e){return Typeface.create("sans-serif",fallback);}
    }
    int dp(float n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    void text(TextView v,int sp,int color,boolean strong){
        v.setTypeface(strong?bold:medium);v.setTextSize(sp);v.setTextColor(color);
        v.setIncludeFontPadding(false);
    }
    GradientDrawable shape(int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;
    }
    RippleDrawable ripple(){
        return new RippleDrawable(ColorStateList.valueOf((foreground&0xffffff)|0x18000000),null,new ColorDrawable(Color.WHITE));
    }
    LinearLayout column(){
        LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);return l;
    }
    TextView label(String s,int size,int color,boolean strong){
        TextView v=new TextView(a);text(v,size,color,strong);v.setText(s);return v;
    }
    EditText memo(String value){
        EditText e=new EditText(a);
        text(e,16,foreground,false);e.setTypeface(regular);
        e.setHintTextColor(secondary);e.setHint("メモ（任意・256文字まで）");
        e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        e.setSingleLine(true);
        e.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(256)});
        e.setText(value);
        GradientDrawable bg=shape(Color.TRANSPARENT,4);bg.setStroke(dp(1),secondary);
        e.setBackground(bg);e.setPadding(dp(12),dp(12),dp(12),dp(12));e.setMinHeight(dp(56));
        return e;
    }
    void radio(RadioButton b){
        text(b,16,foreground,false);b.setMinHeight(dp(48));
        b.setButtonTintList(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{android.R.attr.state_checked},new int[]{}},
                new int[]{(foreground&0xffffff)|0x60000000,selection,secondary}));
    }
    /** Keep content scrollable on small displays and with the keyboard open. */
    ScrollView scroll(View child){
        ScrollView s=new ScrollView(a);s.setFillViewport(false);s.addView(child);return s;
    }
    TextView action(String label){
        TextView b=label(label,14,accent,true);b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(48));b.setMinWidth(dp(64));b.setPadding(dp(12),0,dp(12),0);
        b.setBackground(ripple());b.setClickable(true);b.setFocusable(true);return b;
    }
    final class Modal {
        final Dialog dialog;
        final TextView positive,negative;
        Modal(String title,View body,String cancel,String confirm){
            dialog=new Dialog(a);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            LinearLayout outer=column();outer.setBackground(shape(surface,28));
            outer.setPadding(dp(24),dp(24),dp(24),dp(16));
            outer.setFocusableInTouchMode(true);
            TextView heading=label(title,24,foreground,true);
            LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.bottomMargin=dp(16);
            outer.addView(heading,hp);
            outer.addView(body,new LinearLayout.LayoutParams(-1,0,1));
            LinearLayout actions=new LinearLayout(a);actions.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=dp(12);
            negative=cancel==null?null:action(cancel);positive=confirm==null?null:action(confirm);
            if(negative!=null){actions.addView(negative);negative.setOnClickListener(v->dialog.dismiss());}
            if(positive!=null){actions.addView(positive);positive.setOnClickListener(v->dialog.dismiss());}
            if(negative!=null||positive!=null)outer.addView(actions,ap);
            dialog.setContentView(outer);
            Window w=dialog.getWindow();
            if(w!=null){
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                w.setDimAmount(.54f);
                w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
            }
            outer.requestFocus();
        }
        void show(){
            dialog.show();
            Window w=dialog.getWindow();
            if(w!=null){
                int width=a.getResources().getDisplayMetrics().widthPixels;
                w.setLayout(Math.min(dp(560),Math.max(dp(200),width-dp(80))),-2);
            }
        }
        void busy(boolean value){
            dialog.setCancelable(!value);dialog.setCanceledOnTouchOutside(!value);
            if(negative!=null)negative.setEnabled(!value);
            if(positive!=null)positive.setEnabled(!value);
        }
    }
}
