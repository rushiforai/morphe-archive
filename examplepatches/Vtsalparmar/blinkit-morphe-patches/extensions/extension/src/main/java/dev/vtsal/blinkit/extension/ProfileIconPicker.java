package dev.vtsal.blinkit.extension;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.Window;
import android.view.WindowManager;
import android.animation.ValueAnimator;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/** Exact approved artwork, previewed from the same launcher component that will be enabled. */
public final class ProfileIconPicker {
    // Preserve Alpha 7/8 choice indices 0..3 for in-place upgrades.
    private static final String[] CHOICES = {"DEFAULT", "DEFAULT", "PATCH_HFS", "PATCH_DIWALI",
        "PATCH_MIDNIGHT", "PATCH_GROCERY", "PATCH_ROSE", "PATCH_FESTIVE"};
    private static final String[] LABELS = {"Automatic (Blinkit)", "Patch-selected icon", "HFS", "Diwali",
        "Midnight Gold", "Grocery Classic", "Rose Minimal", "Festive Glow"};
    private static final String[] ALIASES = {"DEFAULT", "HFS", "DIWALI", "PATCH_HFS", "PATCH_DIWALI",
        "PATCH_MIDNIGHT", "PATCH_GROCERY", "PATCH_ROSE", "PATCH_FESTIVE"};
    private ProfileIconPicker() {}
    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("blinkit_community_icon", Context.MODE_PRIVATE);
    }
    private static int choice(Context c) {
        int n = prefs(c).getInt("choice", 0);
        return n >= 0 && n < CHOICES.length ? n : 0;
    }
    public static boolean hasManualChoice(Context c) {
        try { return Build.VERSION.SDK_INT >= 33 && c != null && choice(c) > 0; }
        catch (RuntimeException ignored) { return false; }
    }
    public static String currentLabel(Context c) { return LABELS[choice(c)]; }
    private static ComponentName component(Context c,String alias) {
        return new ComponentName(c.getPackageName(), c.getPackageName()+"."+alias);
    }
    private static Drawable preview(Activity a,int index) {
        try {
            PackageManager pm=a.getPackageManager();
            ActivityInfo info=pm.getActivityInfo(component(a,CHOICES[index]),PackageManager.MATCH_DISABLED_COMPONENTS);
            if(info.icon!=0) {
                Drawable d=pm.getDrawable(a.getPackageName(),info.icon,info.applicationInfo);
                if(d!=null)return d;
            }
            return info.loadIcon(pm);
        } catch(Exception ignored) { return null; }
    }
    private static int dp(Context c,int n){return SettingsStyle.dp(c,n);}
    public static void choose(Activity a) { choose(a,null); }
    public static void choose(Activity a,Runnable onApplied) {
        if(Build.VERSION.SDK_INT<33){Toast.makeText(a,"Requires Android 13 or later",Toast.LENGTH_SHORT).show();return;}
        final int[] selected={choice(a)};
        final LinearLayout[] cards=new LinearLayout[CHOICES.length];
        final TextView[] ticks=new TextView[CHOICES.length];
        final Dialog dialog=new Dialog(a);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel=new LinearLayout(a);panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(SettingsStyle.rounded(a,SettingsStyle.surface(a),20));panel.setClipToOutline(true);
        LinearLayout heading=new LinearLayout(a);heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(dp(a,20),dp(a,14),dp(a,12),dp(a,12));
        TextView title=SettingsStyle.text(a,"Custom icon",20,SettingsStyle.ink(a),true);
        heading.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView close=SettingsStyle.text(a,"×",26,SettingsStyle.secondary(a),false);
        close.setGravity(Gravity.CENTER);close.setContentDescription("Close icon gallery");
        close.setOnClickListener(v->dialog.dismiss());heading.addView(close,new LinearLayout.LayoutParams(dp(a,44),dp(a,44)));
        panel.addView(heading);
        View topLine=new View(a);topLine.setBackgroundColor(SettingsStyle.line(a));
        panel.addView(topLine,new LinearLayout.LayoutParams(-1,dp(a,1)));
        ScrollView scroll=new ScrollView(a);scroll.setVerticalScrollBarEnabled(false);scroll.setFillViewport(false);
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout content=new LinearLayout(a);content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(a,14),dp(a,8),dp(a,14),dp(a,12));content.setBackgroundColor(SettingsStyle.surface(a));scroll.addView(content);
        TextView intro=SettingsStyle.text(a,"Choose a design",16,SettingsStyle.ink(a),true);
        intro.setPadding(dp(a,4),dp(a,8),0,dp(a,4));content.addView(intro);
        TextView desc=SettingsStyle.text(a,"Select a preview, then tap Apply. No repatching needed.",13,SettingsStyle.secondary(a),false);
        desc.setPadding(dp(a,4),0,dp(a,4),dp(a,12));content.addView(desc);
        Runnable repaint=()->{
            for(int i=0;i<cards.length;i++){
                if(cards[i]==null)continue;
                boolean chosen=i==selected[0];
                GradientDrawable bg=SettingsStyle.rounded(a,chosen?SettingsStyle.selected(a):SettingsStyle.surface(a),12);
                bg.setStroke(dp(a,chosen?2:1),chosen?SettingsStyle.green(a):SettingsStyle.line(a));
                cards[i].setBackground(bg);cards[i].setSelected(chosen);
                ticks[i].setText(chosen?"✓ Selected":"");
            }
        };
        int[] order={4,5,6,7,0,1,2,3};
        for(int pos=0;pos<order.length;pos+=2){
            if(pos==4){
                TextView stock=SettingsStyle.text(a,"Original options",14,SettingsStyle.ink(a),true);
                stock.setPadding(dp(a,4),dp(a,12),0,dp(a,4));content.addView(stock);
            }
            LinearLayout row=new LinearLayout(a);row.setOrientation(LinearLayout.HORIZONTAL);
            for(int j=0;j<2;j++){
                final int index=order[pos+j];
                LinearLayout cell=new LinearLayout(a);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);
                cell.setPadding(dp(a,8),dp(a,10),dp(a,8),dp(a,8));
                ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                image.setImageDrawable(preview(a,index));
                cell.addView(image,new LinearLayout.LayoutParams(dp(a,84),dp(a,84)));
                TextView name=SettingsStyle.text(a,LABELS[index],13,SettingsStyle.ink(a),true);
                name.setGravity(Gravity.CENTER);name.setPadding(0,dp(a,8),0,0);cell.addView(name);
                TextView tick=SettingsStyle.text(a,"",11,SettingsStyle.green(a),true);tick.setGravity(Gravity.CENTER);
                tick.setMinHeight(dp(a,18));cell.addView(tick);
                cards[index]=cell;ticks[index]=tick;
                cell.setContentDescription(LABELS[index]);cell.setClickable(true);cell.setFocusable(true);
                cell.setOnClickListener(v->{
                    if(selected[0]==index)return;
                    selected[0]=index;repaint.run();
                    if(ValueAnimator.areAnimatorsEnabled()){
                        cell.animate().cancel();cell.setScaleX(.96f);cell.setScaleY(.96f);
                        cell.animate().scaleX(1f).scaleY(1f).setDuration(160).start();
                    }
                });
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
                lp.setMargins(dp(a,4),dp(a,4),dp(a,4),dp(a,4));row.addView(cell,lp);
            }
            content.addView(row);
        }
        repaint.run();
        View bottomLine=new View(a);bottomLine.setBackgroundColor(SettingsStyle.line(a));
        panel.addView(bottomLine,new LinearLayout.LayoutParams(-1,dp(a,1)));
        LinearLayout footer=new LinearLayout(a);footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(a,18),dp(a,12),dp(a,18),dp(a,16));
        TextView cancel=button(a,"Cancel",false), confirm=button(a,"Apply icon",true);
        LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(0,dp(a,48),1);
        left.rightMargin=dp(a,10);footer.addView(cancel,left);footer.addView(confirm,new LinearLayout.LayoutParams(0,dp(a,48),1));
        panel.addView(footer);
        cancel.setOnClickListener(v->dialog.dismiss());
        confirm.setOnClickListener(v->{if(apply(a,selected[0])){dialog.dismiss();if(onApplied!=null)onApplied.run();}});
        dialog.setContentView(panel);
        dialog.setCanceledOnTouchOutside(true);
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setDimAmount(.60f);
            window.setWindowAnimations(android.R.style.Animation_Dialog);
        }
        dialog.show();
        if(window!=null){
            android.graphics.Rect frame=new android.graphics.Rect();
            a.getWindow().getDecorView().getWindowVisibleDisplayFrame(frame);
            int width=frame.width()>0?frame.width():a.getResources().getDisplayMetrics().widthPixels;
            int height=frame.height()>0?frame.height():a.getResources().getDisplayMetrics().heightPixels;
            window.setLayout(Math.min(width-dp(a,32),dp(a,460)),Math.min(height-dp(a,48),dp(a,720)));
            window.setGravity(Gravity.CENTER);
        }
    }
    private static TextView button(Activity a,String label,boolean primary){
        TextView v=SettingsStyle.text(a,label,15,primary?Color.WHITE:SettingsStyle.ink(a),true);
        v.setGravity(Gravity.CENTER);v.setClickable(true);v.setFocusable(true);
        GradientDrawable bg=SettingsStyle.rounded(a,primary?0xff218746:SettingsStyle.surface(a),12);
        if(!primary)bg.setStroke(dp(a,1),SettingsStyle.line(a));
        v.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x24ffffff),bg,null));
        return v;
    }
    private static boolean apply(Activity a,int choice) {
        if(Build.VERSION.SDK_INT<33||choice<0||choice>=CHOICES.length)return false;
        SharedPreferences p=prefs(a);int prior=p.getInt("choice",0);
        try {
            PackageManager pm=a.getPackageManager();
            String enabled=CHOICES[choice];
            List<PackageManager.ComponentEnabledSetting> changes=new ArrayList<>();
            for(String alias:ALIASES){
                ComponentName c=component(a,alias);
                pm.getActivityInfo(c,PackageManager.MATCH_DISABLED_COMPONENTS);
                int state=alias.equals(enabled)?PackageManager.COMPONENT_ENABLED_STATE_ENABLED:PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                if(choice==0&&!alias.startsWith("PATCH_"))state=PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
                changes.add(new PackageManager.ComponentEnabledSetting(c,state,PackageManager.DONT_KILL_APP));
            }
            if(!p.edit().putInt("choice",choice).commit())throw new IllegalStateException("Preference write failed");
            pm.setComponentEnabledSettings(changes);
            Toast.makeText(a,"Icon selected. Launcher may take a moment to refresh.",Toast.LENGTH_SHORT).show();
            return true;
        } catch(Exception ignored){
            p.edit().putInt("choice",prior).commit();
            Toast.makeText(a,"Could not change icon. Previous choice retained.",Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}
