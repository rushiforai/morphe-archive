package app.template.extension;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.SeekBar;

/** Exact, verified native UI controls only. No listener, adapter or download change. */
final class NativeAccent89 {
    private NativeAccent89(){}
    static void tabs(View root){
        if(root==null||!Appearance85.identityActive())return;
        int id=root.getResources().getIdentifier("tabLayout","id",root.getContext().getPackageName());
        if(id==0)return;
        View tabs=root.getId()==id?root:root.findViewById(id);
        if(tabs==null||!"com.google.android.material.tabs.TabLayout".equals(tabs.getClass().getName()))return;
        try{
            java.lang.reflect.Method get=tabs.getClass().getMethod("getTabTextColors");
            java.lang.reflect.Method set=tabs.getClass().getMethod("setTabTextColors",ColorStateList.class);
            java.lang.reflect.Method indicator=tabs.getClass().getMethod("setSelectedTabIndicatorColor",int.class);
            ColorStateList old=(ColorStateList)get.invoke(tabs);
            int normal=old==null?Appearance85.color(0xff9aadb9,Appearance85.MUTED):
                old.getColorForState(new int[]{-android.R.attr.state_selected},old.getDefaultColor());
            int disabled=old==null?normal:old.getColorForState(new int[]{-android.R.attr.state_enabled},normal);
            int accent=Appearance85.accent(0xff82c8f2);
            set.invoke(tabs,new ColorStateList(new int[][]{{-android.R.attr.state_enabled},{android.R.attr.state_selected},{}},new int[]{disabled,accent,normal}));
            try{indicator.invoke(tabs,accent);}catch(Throwable e){set.invoke(tabs,old);throw e;}
        }catch(Throwable e){CrashLog.note("Stage89 tab tint "+e.getClass().getSimpleName());}
    }
    static void player(Activity activity){
        if(!Appearance85.identityActive())return;
        try{
            int id=activity.getResources().getIdentifier("player_playback_seek_bar","id",activity.getPackageName());
            View view=id==0?null:activity.findViewById(id);
            if(!(view instanceof SeekBar))return;
            SeekBar bar=(SeekBar)view;
            int accent=Appearance85.playerAccent(0xff9d7bff);
            ColorStateList old=bar.getProgressTintList(),oldThumb=bar.getThumbTintList();
            try{
                bar.setProgressTintList(ColorStateList.valueOf(accent));
                bar.setThumbTintList(ColorStateList.valueOf(accent));
            }catch(Throwable e){bar.setProgressTintList(old);bar.setThumbTintList(oldThumb);throw e;}
        }catch(Throwable e){CrashLog.note("Stage89 player tint "+e.getClass().getSimpleName());}
    }
}
