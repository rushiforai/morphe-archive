package dev.vtsal.blinkitlit.extension;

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
    // Lit keeps the official launcher namespace. Preserve old preference indices for upgrades, but never display the
    // duplicate patch-selected DEFAULT or synthetic seasonal aliases.
    private static final String[] LEGACY={"DEFAULT","DEFAULT","HFS","DIWALI",
        "PATCH_MIDNIGHT","PATCH_GROCERY","PATCH_ROSE","PATCH_FESTIVE"};
    private static final String[] COMMUNITY={"PATCH_MIDNIGHT","PATCH_GROCERY","PATCH_ROSE","PATCH_FESTIVE",
        "PATCH_EMERALD_SPEED","PATCH_ELECTRIC_BLACK","PATCH_WINKING_B","PATCH_WORDMARK_3D","PATCH_EMERALD_GLOW"};
    private static final String[] COMMUNITY_LABEL={"Midnight Gold","Grocery Classic","Rose Minimal","Festive Glow",
        "Emerald Speed","Electric Black","Winking B","3D Wordmark","Emerald Glow"};
    private static final String HOME="com.blinkit.home.HomeActivity";
    private static final class Choice {
        final String alias,label;
        Choice(String alias,String label){this.alias=alias;this.label=label;}
    }
    private ProfileIconPicker(){}
    private static SharedPreferences prefs(Context c){
        return c.getSharedPreferences("blinkit_community_icon",Context.MODE_PRIVATE);
    }
    private static String choice(Context c){
        SharedPreferences p=prefs(c);
        String saved=p.getString("alias",null);
        if(saved!=null)return saved;
        int n=p.getInt("choice",0);
        return n>=0&&n<LEGACY.length?LEGACY[n]:"DEFAULT";
    }
    public static boolean hasManualChoice(Context c){
        try{return Build.VERSION.SDK_INT>=33&&c!=null;}
        catch(RuntimeException ignored){return false;}
    }
    private static ComponentName component(Context c,String alias){
        return new ComponentName(c.getPackageName(),(alias.startsWith("PATCH_")?c.getPackageName():"com.grofers.customerapp")+"."+alias);
    }
    private static String suffix(Context c,String full){
        String prefix=c.getPackageName()+".";
        if(full==null)return null;
        if(full.startsWith(prefix))return full.substring(prefix.length());
        String stockPrefix="com.grofers.customerapp.";
        return full.startsWith(stockPrefix)?full.substring(stockPrefix.length()):null;
    }
    private static boolean isHomeAlias(ActivityInfo i){
        return i!=null&&HOME.equals(i.targetActivity);
    }
    private static java.util.LinkedHashMap<String,ActivityInfo> launchers(Context c){
        java.util.LinkedHashMap<String,ActivityInfo> result=new java.util.LinkedHashMap<>();
        PackageManager pm=c.getPackageManager();
        android.content.Intent intent=new android.content.Intent(android.content.Intent.ACTION_MAIN);
        intent.addCategory(android.content.Intent.CATEGORY_LAUNCHER);intent.setPackage(c.getPackageName());
        for(android.content.pm.ResolveInfo r:pm.queryIntentActivities(intent,PackageManager.MATCH_DISABLED_COMPONENTS)){
            ActivityInfo info=r.activityInfo;
            if(!isHomeAlias(info)||!c.getPackageName().equals(info.packageName))continue;
            String alias=suffix(c,info.name);
            if(alias!=null)result.put(alias,info);
        }
        // Keep the three verified original aliases and older community choices
        // discoverable even if a device's query omits a disabled alias.
        List<String> known=new ArrayList<>();
        java.util.Collections.addAll(known,"DEFAULT","HFS","CHRISTMAS");
        java.util.Collections.addAll(known,COMMUNITY);
        for(String alias:known)if(!result.containsKey(alias))try{
            ActivityInfo info=pm.getActivityInfo(component(c,alias),PackageManager.MATCH_DISABLED_COMPONENTS);
            if(isHomeAlias(info))result.put(alias,info);
        }catch(PackageManager.NameNotFoundException ignored){}
        return result;
    }
    private static String officialLabel(String alias){
        if("DEFAULT".equals(alias))return "Original Blinkit";
        if("HFS".equals(alias))return "HFS";
        String[] words=alias.toLowerCase(java.util.Locale.ROOT).split("[_ .-]+");
        StringBuilder label=new StringBuilder();
        for(String w:words)if(!w.isEmpty()){
            if(label.length()>0)label.append(' ');
            label.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return label.length()==0?alias:label.toString();
    }
    private static List<Choice> choices(Context c){
        java.util.Map<String,ActivityInfo> available=launchers(c);
        List<Choice> result=new ArrayList<>();
        for(int n=0;n<COMMUNITY.length;n++)
            if(available.containsKey(COMMUNITY[n]))result.add(new Choice(COMMUNITY[n],COMMUNITY_LABEL[n]));
        List<String> stock=new ArrayList<>();
        for(String a:available.keySet())if(!a.startsWith("PATCH_"))stock.add(a);
        stock.sort((a,b)->"DEFAULT".equals(a)?("DEFAULT".equals(b)?0:-1):"DEFAULT".equals(b)?1:a.compareTo(b));
        // Only actual official launcher aliases present in this APK appear here.
        // Future seasonal aliases appear automatically when a compatible APK includes them.
        for(String alias:stock)result.add(new Choice(alias,officialLabel(alias)));
        return result;
    }
    public static String currentLabel(Context c){
        try{
            List<Choice> options=choices(c);
            int index=selectedIndex(c,options);
            if(index>=0)return options.get(index).label;
        }catch(RuntimeException ignored){}
        return "Original Blinkit";
    }
    private static int selectedIndex(Context c,List<Choice> options){
        List<String> aliases=new ArrayList<>();
        for(Choice option:options)aliases.add(option.alias);
        return IconChoicePolicy.selectedIndex(choice(c),aliases);
    }
    private static Drawable preview(Activity a,String alias){
        try{
            PackageManager pm=a.getPackageManager();
            ActivityInfo info=pm.getActivityInfo(component(a,alias),PackageManager.MATCH_DISABLED_COMPONENTS);
            if(info.icon!=0){
                Drawable d=pm.getDrawable(a.getPackageName(),info.icon,info.applicationInfo);
                if(d!=null)return d;
            }
            return info.loadIcon(pm);
        }catch(Exception ignored){return null;}
    }
    private static int dp(Context c,int n){return SettingsStyle.dp(c,n);}
    public static void choose(Activity a) { choose(a,null); }
    public static void choose(Activity a,Runnable onApplied) {
        if(Build.VERSION.SDK_INT<33){Toast.makeText(a,"Requires Android 13 or later",Toast.LENGTH_SHORT).show();return;}
        final List<Choice> options;
        try{options=choices(a);}catch(RuntimeException e){Toast.makeText(a,"Icon gallery unavailable",Toast.LENGTH_SHORT).show();return;}
        if(options.isEmpty()){Toast.makeText(a,"No launcher icons found",Toast.LENGTH_SHORT).show();return;}
        int initial=selectedIndex(a,options);
        if(initial<0){Toast.makeText(a,"No launcher icons found",Toast.LENGTH_SHORT).show();return;}
        final int[] selected={initial};
        final LinearLayout[] cards=new LinearLayout[options.size()];
        final TextView[] ticks=new TextView[options.size()];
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
        int communityCount=0;
        for(Choice item:options)if(item.alias.startsWith("PATCH_"))communityCount++;
        for(int pos=0;pos<options.size();){
            if(pos==communityCount){
                TextView stock=SettingsStyle.text(a,"Original options",14,SettingsStyle.ink(a),true);
                stock.setPadding(dp(a,4),dp(a,12),0,dp(a,4));content.addView(stock);
            }
            LinearLayout row=new LinearLayout(a);row.setOrientation(LinearLayout.HORIZONTAL);
            for(int j=0;j<2;j++){
                if(pos>=options.size()||(j>0&&pos==communityCount)){
                    View space=new View(a);
                    LinearLayout.LayoutParams blank=new LinearLayout.LayoutParams(0,-2,1);
                    blank.setMargins(dp(a,4),0,dp(a,4),0);row.addView(space,blank);continue;
                }
                final int index=pos++;
                final Choice item=options.get(index);
                LinearLayout cell=new LinearLayout(a);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);
                cell.setPadding(dp(a,8),dp(a,10),dp(a,8),dp(a,8));
                ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                image.setImageDrawable(preview(a,item.alias));
                cell.addView(image,new LinearLayout.LayoutParams(dp(a,84),dp(a,84)));
                TextView name=SettingsStyle.text(a,item.label,13,SettingsStyle.ink(a),true);
                name.setGravity(Gravity.CENTER);name.setPadding(0,dp(a,8),0,0);cell.addView(name);
                TextView tick=SettingsStyle.text(a,"",11,SettingsStyle.green(a),true);tick.setGravity(Gravity.CENTER);
                tick.setMinHeight(dp(a,18));cell.addView(tick);
                cards[index]=cell;ticks[index]=tick;
                cell.setContentDescription(item.label);cell.setClickable(true);cell.setFocusable(true);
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
        confirm.setOnClickListener(v->{if(apply(a,options.get(selected[0]).alias)){dialog.dismiss();if(onApplied!=null)onApplied.run();}});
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
    private static boolean apply(Activity a,String alias){
        if(Build.VERSION.SDK_INT<33||alias==null)return false;
        SharedPreferences p=prefs(a);
        String prior=p.getString("alias",null);
        try{
            PackageManager pm=a.getPackageManager();
            java.util.Map<String,ActivityInfo> all=launchers(a);
            if(!all.containsKey(alias))return false;
            List<PackageManager.ComponentEnabledSetting> changes=new ArrayList<>();
            for(String name:all.keySet()){
                int state=name.equals(alias)?PackageManager.COMPONENT_ENABLED_STATE_ENABLED:PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                changes.add(new PackageManager.ComponentEnabledSetting(component(a,name),state,PackageManager.DONT_KILL_APP));
            }
            if(!p.edit().putString("alias",alias).commit())throw new IllegalStateException("Preference write failed");
            pm.setComponentEnabledSettings(changes);
            Toast.makeText(a,"Icon selected. Launcher may take a moment to refresh.",Toast.LENGTH_SHORT).show();
            return true;
        }catch(Exception ignored){
            SharedPreferences.Editor edit=p.edit();
            if(prior==null)edit.remove("alias");else edit.putString("alias",prior);
            edit.commit();
            Toast.makeText(a,"Could not change icon. Previous choice retained.",Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}
