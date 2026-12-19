package app.template.extension;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Local, rounded settings dialogs. Never intercept native dialog callbacks. */
final class SettingsDialog88 extends Dialog {
    private final Context c;
    private final Builder b;
    private final int panel, ink, muted, line, accent;
    private final java.util.Map<Integer,TextView> buttons=new java.util.HashMap<>();
    private SettingsDialog88(Builder b){
        super(b.c);
        this.b=b;c=b.c;
        int nativeInk=0;
        try{
            int id=c.getResources().getIdentifier("primaryTextColor","color",c.getPackageName());
            if(id!=0)nativeInk=c.getColor(id);
        }catch(Throwable ignored){}
        boolean dark=nativeInk==0||Color.luminance(nativeInk)>.5f;
        panel=Appearance85.color(dark?0xff13252f:0xffffffff,Appearance85.PANEL);
        ink=Appearance85.color(dark?0xffeef2f5:0xff182830,Appearance85.INK);
        muted=Appearance85.color(dark?0xff9aadb9:0xff647783,Appearance85.MUTED);
        line=Appearance85.color(dark?0xff243640:0xffe0e6ea,Appearance85.LINE);
        accent=Theme87.readable(Appearance85.accent(dark?0xff82c8f2:0xff246e9e),panel);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
    }
    private int dp(float x){return Math.round(c.getResources().getDisplayMetrics().density*x);}
    private GradientDrawable shape(int color,float corner){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(corner));return d;
    }
    private TextView text(CharSequence value,int sp,int color){
        TextView t=new TextView(c);t.setText(value);t.setTextSize(sp);t.setTextColor(color);
        t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);return t;
    }
    private LinearLayout column(){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private void divider(LinearLayout l){
        View v=new View(c);v.setBackgroundColor(line);l.addView(v,new LinearLayout.LayoutParams(-1,Math.max(1,dp(1))));
    }
    private void click(TextView v,Runnable action){
        v.setFocusable(true);
        v.setOnClickListener(w->{try{action.run();}catch(Throwable e){CrashLog.note("Stage88 dialog action "+e.getClass().getSimpleName());}});
    }
    private void button(LinearLayout bar,int which,CharSequence label,DialogInterface.OnClickListener cb){
        if(label==null)return;
        boolean primary=which==DialogInterface.BUTTON_POSITIVE;
        TextView v=text(label,15,primary?(Color.luminance(accent)>.179?Color.BLACK:Color.WHITE):accent);
        v.setGravity(Gravity.CENTER);v.setMinHeight(dp(48));v.setPadding(dp(8),dp(6),dp(8),dp(6));
        v.setTypeface(null,Typeface.BOLD);v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x18000000),
            shape(primary?accent:Theme87.mix(panel,accent,.08f),12),null));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMarginStart(dp(4));lp.setMarginEnd(dp(4));bar.addView(v,lp);
        buttons.put(which,v);click(v,()->{dismiss();if(cb!=null)cb.onClick(this,which);});
    }
    @Override protected void onCreate(android.os.Bundle saved){
        super.onCreate(saved);
        LinearLayout root=column();root.setPadding(dp(18),dp(16),dp(18),dp(14));root.setBackground(shape(panel,23));
        root.setLayoutDirection(c.getResources().getConfiguration().getLayoutDirection());
        if(b.title!=null){TextView title=text(b.title,20,ink);title.setTypeface(null,Typeface.BOLD);title.setPadding(0,0,0,dp(12));root.addView(title);}
        ScrollView scroll=new ScrollView(c){
            @Override protected void onMeasure(int width,int height){
                int limit=dp(Math.max(100,Math.min(450,c.getResources().getConfiguration().screenHeightDp-170)));
                int cap=View.MeasureSpec.getMode(height)==View.MeasureSpec.UNSPECIFIED?limit:Math.min(limit,View.MeasureSpec.getSize(height));
                super.onMeasure(width,View.MeasureSpec.makeMeasureSpec(cap,View.MeasureSpec.AT_MOST));
            }
        };
        scroll.setFillViewport(false);
        LinearLayout body=column();scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        if(b.message!=null){TextView msg=text(b.message,15,muted);msg.setPadding(0,0,0,dp(12));body.addView(msg);}
        if(b.view!=null){
            if(b.view.getParent()==null)body.addView(b.view,new LinearLayout.LayoutParams(-1,-2));
        }
        if(b.items!=null)for(int i=0;i<b.items.length;i++){
            final int which=i;
            if(i>0)divider(body);
            LinearLayout row=new LinearLayout(c);row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(52));row.setPaddingRelative(dp(10),dp(6),dp(10),dp(6));
            boolean chosen=b.selected==i;
            TextView title=text(b.items[i],16,chosen?accent:ink);
            row.addView(title,new LinearLayout.LayoutParams(0,-2,1));
            if(chosen){TextView check=text("✓",19,accent);check.setContentDescription("ar".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage())?"محدد":"Selected");row.addView(check);}
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(Theme87.withAlpha(accent,0x22000000)),
                chosen?shape(Theme87.mix(panel,accent,.13f),10):null,shape(Color.WHITE,10)));
            row.setFocusable(true);row.setSelected(chosen);
            row.setOnClickListener(v->{try{dismiss();if(b.itemClick!=null)b.itemClick.onClick(this,which);}catch(Throwable e){CrashLog.note("Stage88 dialog choice "+e.getClass().getSimpleName());}});
            body.addView(row,new LinearLayout.LayoutParams(-1,-2));
        }
        root.addView(scroll,new LinearLayout.LayoutParams(-1,-2));
        if(b.positive!=null||b.negative!=null||b.neutral!=null){
            LinearLayout bar=new LinearLayout(c);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(0,dp(12),0,0);
            button(bar,DialogInterface.BUTTON_NEGATIVE,b.negative,b.negativeClick);
            button(bar,DialogInterface.BUTTON_NEUTRAL,b.neutral,b.neutralClick);
            button(bar,DialogInterface.BUTTON_POSITIVE,b.positive,b.positiveClick);root.addView(bar);
        }
        setContentView(root);
        Window w=getWindow();if(w!=null){
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setDimAmount(.45f);w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }
    @Override public void show(){
        super.show();Window w=getWindow();
        if(w!=null){w.setLayout(dp(Math.max(120,Math.min(460,c.getResources().getConfiguration().screenWidthDp-32))),-2);w.setGravity(Gravity.CENTER);}
    }
    TextView getButton(int which){return buttons.get(which);}
    static final class Builder {
        final Context c;CharSequence title,message,positive,negative,neutral;
        CharSequence[] items;int selected=-1;View view;
        DialogInterface.OnClickListener positiveClick,negativeClick,neutralClick,itemClick;
        Builder(Context c){this.c=c;}
        Builder setTitle(CharSequence x){title=x;return this;}
        Builder setMessage(CharSequence x){message=x;return this;}
        Builder setView(View x){view=x;return this;}
        Builder setItems(CharSequence[] x,DialogInterface.OnClickListener cb){items=x;itemClick=cb;selected=-1;return this;}
        Builder setSingleChoiceItems(CharSequence[] x,int checked,DialogInterface.OnClickListener cb){items=x;itemClick=cb;selected=checked;return this;}
        Builder setPositiveButton(CharSequence x,DialogInterface.OnClickListener cb){positive=x;positiveClick=cb;return this;}
        Builder setNegativeButton(CharSequence x,DialogInterface.OnClickListener cb){negative=x;negativeClick=cb;return this;}
        Builder setNeutralButton(CharSequence x,DialogInterface.OnClickListener cb){neutral=x;neutralClick=cb;return this;}
        SettingsDialog88 create(){return new SettingsDialog88(this);}
        SettingsDialog88 show(){SettingsDialog88 d=create();d.show();return d;}
    }
}
