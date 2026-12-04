package e.e.a;
import android.app.*;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.preference.*;
import android.view.View;
import android.view.Window;
import android.view.animation.*;
import android.widget.ImageView;
import java.util.Map;
import java.util.WeakHashMap;

/** Optional seek display and conservative stock-list image feedback. */
public final class Polish240 {
    private Polish240() {}
    private static WeakHashMap<Bitmap,Boolean> networkBitmap240;
    public static boolean seekEnabled240(View view) {
        if(view==null)return false;
        try{return PreferenceManager.getDefaultSharedPreferences(view.getContext()).getBoolean("nicoid_seek_timestamp",true);}
        catch(RuntimeException ignored){return true;}
    }
    public static void seekSetting240(PreferenceActivity a) {
        if(a==null||a.isFinishing()||a.isDestroyed()||a.getPreferenceScreen()==null)return;
        Preference existing=a.findPreference("nicoid_seek_timestamp");
        if(existing!=null&&!(existing instanceof CheckBoxPreference))return;
        CheckBoxPreference row=existing==null?new CheckBoxPreference(a):(CheckBoxPreference)existing;
        row.setTitle(PanelUi.tr(a,"シーク時刻表示","Seek time display","顯示跳轉時間"));
        row.setSummary(PanelUi.tr(a,"シークバーのドラッグ中に移動先の時刻を表示します","Show the target time while dragging the seek bar","拖曳進度列時顯示目標時間"));
        if(existing!=null)return;
        row.setKey("nicoid_seek_timestamp");
        row.setDefaultValue(Boolean.TRUE);
        row.setOrder(90);
        Preference group=a.findPreference("nicoid_group_205_10");
        (group instanceof PreferenceGroup?(PreferenceGroup)group:a.getPreferenceScreen()).addPreference(row);
    }
    public static int[] seekCategory240(Preference row) {
        return row!=null&&"nicoid_seek_timestamp".equals(row.getKey())?new int[]{9,9}:null;
    }
    public static void seekBackup240(Map<String,String> types) {
        types.put("nicoid_seek_timestamp","boolean");
    }
    public static void dialogExit240(Dialog dialog) {
        if(!(dialog instanceof AlertDialog)||!dialog.isShowing())return;
        try{
            Window w=dialog.getWindow();if(w==null||w.getAttributes().windowAnimations!=0)return;
            View content=w.findViewById(android.R.id.content);
            if(content==null||content.getTag(0x7e023332)==null||!ValueAnimator.areAnimatorsEnabled())return;
            w.setWindowAnimations(android.R.style.Animation_Dialog);
        }catch(RuntimeException ignored){}
    }
    public static synchronized void markNetwork240(Bitmap bitmap) {
        if(bitmap==null)return;
        try{
            if(networkBitmap240==null)networkBitmap240=new WeakHashMap<>();
            networkBitmap240.put(bitmap,Boolean.TRUE);
        }catch(RuntimeException ignored){}
    }
    private static synchronized boolean takeNetwork240(Bitmap bitmap) {
        return bitmap!=null&&networkBitmap240!=null&&networkBitmap240.remove(bitmap)!=null;
    }
    private static void clearStock240(ImageView view) {
        Object own=view.getTag(0x7e023343);
        if(own instanceof Animation&&own==view.getAnimation())view.clearAnimation();
        view.setTag(0x7e023343,null);
    }
    public static void stockImage240(ImageView view,Bitmap bitmap) {
        boolean thumb=view.getId()==0x7f0801b2;
        boolean same=view.getDrawable() instanceof BitmapDrawable&&((BitmapDrawable)view.getDrawable()).getBitmap()==bitmap;
        if(thumb)clearStock240(view);
        view.setImageBitmap(bitmap);
        if(!thumb||bitmap==null)return;
        try{
            if(!takeNetwork240(bitmap)||same||!view.isAttachedToWindow()||view.getWindowVisibility()!=View.VISIBLE||!ValueAnimator.areAnimatorsEnabled())return;
            Animation prior=view.getAnimation();if(prior!=null&&!prior.hasEnded())return;
            float scale=android.provider.Settings.Global.getFloat(view.getContext().getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1f);
            if(!(scale>0f)||Float.isInfinite(scale))return;
            AlphaAnimation fade=new AlphaAnimation(.78f,1f);
            fade.setDuration(Math.max(1,Math.round(120*Math.min(10f,scale))));
            fade.setFillAfter(false);view.setTag(0x7e023343,fade);view.startAnimation(fade);
        }catch(RuntimeException ignored){}
    }
    public static void stockPlaceholder240(ImageView view,int resource) {
        if(view.getId()==0x7f0801b2)clearStock240(view);
        view.setImageResource(resource);
    }
}
