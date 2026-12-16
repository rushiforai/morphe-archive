package dev.vtsal.blinkitlit.extension;
import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.animation.ValueAnimator;

final class CommunityTransitions {
    private CommunityTransitions(){}
    static boolean isProfile(Activity a){
        String n=a.getClass().getName();
        return n.equals("com.blinkit.consumerapp.ui.screens.profile.views.ProfileActivity") ||
            n.equals("com.blinkit.consumerapp.ui.screens.profile.views.ProfileCwActivity");
    }
    private static int anim(Activity a,String name,int fallback){
        int id=a.getResources().getIdentifier(name,"anim",a.getPackageName());
        return id==0?fallback:id;
    }
    static void configure(Activity a){
        if(!ValueAnimator.areAnimatorsEnabled())return;
        try{
            int enter=anim(a,"community_screen_enter",android.R.anim.fade_in);
            if(Build.VERSION.SDK_INT>=34){
                a.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN,enter,android.R.anim.fade_out);
                // Alpha 13's stock Profile close snaps immediately on the tested device.
                // Restore a continuous outgoing slide only for the two Profile activities.
                // PatchSettingsActivity keeps its already-working native close transition.
                if(isProfile(a)){
                    int exit=anim(a,"community_profile_exit",android.R.anim.slide_out_right);
                    a.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE,0,exit);
                }
            }else if(isProfile(a))a.overridePendingTransition(enter,android.R.anim.fade_out);
        }catch(RuntimeException ignored){}
    }
    static void openSettings(Activity a){
        a.startActivity(new Intent(a,PatchSettingsActivity.class));
        if(Build.VERSION.SDK_INT<34 && ValueAnimator.areAnimatorsEnabled())
            a.overridePendingTransition(anim(a,"community_screen_enter",android.R.anim.fade_in),android.R.anim.fade_out);
    }
    static void onFinish(Activity a){
        // Native close transition: no overridePendingTransition on finish.
    }
}
