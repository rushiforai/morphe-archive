package dev.vtsal.blinkitlit.extension;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.widget.ImageView;
import android.widget.Toast;
import android.os.Bundle;
import android.os.Build;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public final class PatchSettingsActivity extends Activity {
    private static final String PREFIX="dev.vtsal.blinkitlit.patch.";
    private Bundle applied;
    private boolean renderedDark;
    private LinearLayout content,root,card;
    @Override public void onCreate(Bundle b){
        renderedDark=SettingsStyle.dark(this);
        setTheme(renderedDark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(b);
        CommunityTransitions.configure(this);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(SettingsStyle.background(this)));
        if(Build.VERSION.SDK_INT>=29)getWindow().getDecorView().setForceDarkAllowed(false);
        try { applied=getPackageManager().getApplicationInfo(getPackageName(),PackageManager.GET_META_DATA).metaData; }
        catch(PackageManager.NameNotFoundException ignored){}
        render();
    }
    @Override protected void onResume(){
        super.onResume();
        if(renderedDark!=SettingsStyle.dark(this))recreate();
    }
    private boolean installed(String k){return applied!=null && applied.getBoolean(PREFIX+k,false);}
    private int dp(int n){return SettingsStyle.dp(this,n);}
    @Override public void finish(){super.finish();CommunityTransitions.onFinish(this);}
    private void render(){
        getWindow().setStatusBarColor(SettingsStyle.surface(this));getWindow().setNavigationBarColor(SettingsStyle.surface(this));
        getWindow().getDecorView().setSystemUiVisibility(renderedDark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if(Build.VERSION.SDK_INT>=30 && getWindow().getInsetsController()!=null){
            int flags=android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            getWindow().getInsetsController().setSystemBarsAppearance(renderedDark?0:flags,flags);
        }
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(SettingsStyle.background(this));
        if(Build.VERSION.SDK_INT>=30) root.setOnApplyWindowInsetsListener((v,insets)->{
            android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars());
            v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
        });
        LinearLayout toolbar=new LinearLayout(this);toolbar.setGravity(Gravity.CENTER_VERTICAL);toolbar.setBackgroundColor(SettingsStyle.surface(this));
        ImageView back=icon(SettingsGlyph.BACK,SettingsStyle.ink(this));
        back.setPadding(dp(14),dp(16),dp(14),dp(16));
        back.setContentDescription("Back");back.setFocusable(true);
        back.setBackground(new android.graphics.drawable.RippleDrawable(
            ColorStateList.valueOf(renderedDark?0x24ffffff:0x18000000),null,
            SettingsStyle.rounded(this,Color.WHITE,24)));
        toolbar.addView(back,new LinearLayout.LayoutParams(dp(52),dp(56)));
        back.setOnClickListener(v->finish());
        TextView heading=SettingsStyle.text(this,"Patches Settings",19,SettingsStyle.ink(this),true);
        heading.setIncludeFontPadding(false);
        toolbar.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(toolbar,new LinearLayout.LayoutParams(-1,dp(56)));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(16),dp(16),dp(16),dp(24));
        scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);root.requestApplyInsets();
        section("Appearance");
        if(installed("amoled"))toggle("AMOLED dark mode","amoled","Pure black backgrounds in Dark mode. Fully close and reopen Blinkit to apply.");
        addRow("Custom icon",ProfileIconPicker.currentLabel(this)+" · View icon gallery",()->ProfileIconPicker.choose(this,()->render()));
        section("Performance");
        toggle("Force highest refresh rate","refresh");
        section("Feedback");
        toggle("Disable app vibrations","haptics");
        if(installed("post_delivery_review"))toggle("Hide post-delivery review prompt","post_delivery_review","Hide automatic in-app review prompts after delivery.");
        if(installed("cart_value")){
            section("Shopping");
            toggle("Show live cart value","cart_value");
        }
        if(installed("hide_district")||installed("spending_dashboard")){
            section("Navigation");
            if(installed("hide_district"))toggle("Hide District shortcut","hide_district","Hide District when Insights is off. Reopen Blinkit to apply.");
            if(installed("spending_dashboard")){
                toggle("Insights · Spending dashboard","spending_dashboard","Show spending insights in the bottom navigation instead of District. Reopen Blinkit to apply.");
            }
        }
        createCard(24);
        addLinkRow("vts:) patches","morphe blinkit lit 0.1.0",SettingsGlyph.REPOSITORY,
            SettingsStyle.ink(this),"https://github.com/Vtsalparmar/blinkit-morphe-patches");
        addLinkRow("Join Telegram group","Request features and report bugs",SettingsGlyph.PLANE,
            renderedDark?0xff64c4f5:0xff147cae,"https://t.me/vtspatches");
    }
    private void section(String title){
        TextView t=SettingsStyle.text(this,title,16,SettingsStyle.ink(this),true);
        t.setPadding(dp(3),dp(12),0,dp(8));content.addView(t);
        createCard(0);
    }
    private void createCard(int top){
        card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setBackground(SettingsStyle.rounded(this,SettingsStyle.surface(this),12));card.setClipToOutline(true);
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
        params.topMargin=dp(top);content.addView(card,params);
    }
    private ImageView icon(int kind,int color){
        ImageView v=new ImageView(this);v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setImageDrawable(new SettingsGlyph(kind,color));return v;
    }
    private void addLinkRow(String title,String sub,int kind,int color,String url){
        divider();
        LinearLayout row=SettingsStyle.row(this,title,sub,false);
        ImageView leading=icon(kind,color);
        LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(dp(24),dp(24));
        left.rightMargin=dp(12);row.addView(leading,0,left);
        ImageView external=icon(SettingsGlyph.EXTERNAL,SettingsStyle.secondary(this));
        LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(dp(18),dp(18));
        right.leftMargin=dp(12);row.addView(external,right);
        row.setFocusable(true);row.setOnClickListener(v->openLink(url));card.addView(row);
    }
    private void openLink(String url){
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));
        } catch(android.content.ActivityNotFoundException | SecurityException ignored){
            Toast.makeText(this,"No app available to open this link",Toast.LENGTH_SHORT).show();
        }
    }
    private void divider(){
        if(card.getChildCount()==0)return;
        View v=new View(this);v.setBackgroundColor(SettingsStyle.line(this));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(1));p.leftMargin=p.rightMargin=dp(16);card.addView(v,p);
    }
    private void addRow(String title,String sub,Runnable action){
        divider();LinearLayout r=SettingsStyle.row(this,title,sub,action!=null);
        if(action!=null)r.setOnClickListener(v->action.run());card.addView(r);
    }
    private void toggle(String title,String key){toggle(title,key,null);}
    private void toggle(String title,String key,String subtitle){
        divider();
        boolean applied=installed(key);
        LinearLayout r=SettingsStyle.row(this,title,subtitle,false);
        if(!applied)r.setAlpha(.55f);
        Switch s=new Switch(this);s.setEnabled(applied);
        s.setContentDescription(applied?title:title+" (not applied in Morphe Manager)");s.setChecked(applied&&("refresh".equals(key)?RefreshPreference.isEnabled(this):"amoled".equals(key)?RuntimePreferences.amoledEnabled():RuntimePreferences.enabled(key)));
        s.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{SettingsStyle.green(this),SettingsStyle.inactive(this)}));
        s.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{SettingsStyle.selected(this),SettingsStyle.line(this)}));
        s.setOnCheckedChangeListener((button,checked)->{
            if(!applied)return;
            if("refresh".equals(key))RefreshPreference.setEnabled(this,checked);
            else RuntimePreferences.set(this,key,checked);
            if("amoled".equals(key)||"hide_district".equals(key)||"spending_dashboard".equals(key))Toast.makeText(this,"Fully close and reopen Blinkit to apply",Toast.LENGTH_LONG).show();
        });
        r.addView(s);if(applied)r.setOnClickListener(v->s.setChecked(!s.isChecked()));card.addView(r);
    }
}
