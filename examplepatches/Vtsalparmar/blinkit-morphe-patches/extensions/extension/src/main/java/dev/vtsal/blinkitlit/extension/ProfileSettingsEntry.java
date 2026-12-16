package dev.vtsal.blinkitlit.extension;
import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;

public final class ProfileSettingsEntry {
    private static final String PROFILE = "com.blinkit.consumerapp.ui.screens.profile.views.ProfileActivity";
    private static final String TAG = "blinkit.community.settings.entry";
    private static final int LEGACY_ROOT = 0x7f0b0c5a, LEGACY_LIST = 0x7f0b1225;
    private static boolean installed;
    private ProfileSettingsEntry() {}
    public static void install(Application app) {
        if(installed)return; installed=true;
        NativeProfileSettings.install(app);
        app.registerActivityLifecycleCallbacks(new ResumeCallback(){
            @Override public void onActivityCreated(Activity a,Bundle state){if(state==null && CommunityTransitions.isProfile(a))CommunityTransitions.configure(a); }
            @Override public void onActivityResumed(Activity a){ if(PROFILE.equals(a.getClass().getName()))schedule(a); }
        });
    }
    public static void attachFragment(Object fragment){
        if(fragment==null)return;
        try { Object v=fragment.getClass().getMethod("v3").invoke(fragment); if(v instanceof View)attachLegacy((View)v); }
        catch(ReflectiveOperationException | RuntimeException ignored){}
    }
    public static void attachLegacy(View v) {
        if(v==null)return;
        View target=v.findViewById(LEGACY_ROOT);
        if(!(target instanceof LinearLayout))return;
        LinearLayout root=(LinearLayout)target;
        if(root.findViewWithTag(TAG)!=null)return;
        View list=root.findViewById(LEGACY_LIST);
        int index=root.indexOfChild(list);
        if(index<0)return;
        try {
            LinearLayout row=SettingsStyle.row(root.getContext(),"Patches Settings",null,true);
            ProfileEntryArtwork.addLegacyIcon(row);
            row.setTag(TAG);
            row.setOnClickListener(w -> {
                if(w.getContext() instanceof Activity){CommunityTransitions.openSettings((Activity)w.getContext());return;}
                Intent intent=new Intent(w.getContext(),PatchSettingsActivity.class);
                if(!(w.getContext() instanceof Activity))intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                w.getContext().startActivity(intent);
            });
            root.addView(row,index,new LinearLayout.LayoutParams(-1,-2));
        } catch(RuntimeException ignored){}
    }
    public static void schedule(Activity a) {
        if(a==null || !PROFILE.equals(a.getClass().getName()))return;
        try { a.getWindow().getDecorView().post(()->attach(a,0)); } catch(RuntimeException ignored){}
    }
    private static void attach(Activity a,int n) {
        if(a.isFinishing()||a.isDestroyed())return;
        View content=a.findViewById(android.R.id.content);
        if(content==null)return;
        attachLegacy(content);
        if(content.findViewWithTag(TAG)==null && n<4) content.postDelayed(()->attach(a,n+1),200);
    }
}
