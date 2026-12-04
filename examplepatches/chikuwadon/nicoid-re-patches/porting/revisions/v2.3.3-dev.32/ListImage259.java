package e.e.a;
import android.animation.ValueAnimator;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.view.View;
import android.view.animation.*;
import android.widget.ImageView;
import java.util.WeakHashMap;

/** Preserve an existing immutable thumbnail when rebinding the same bitmap. */
public final class ListImage259 {
    private ListImage259(){}
    // Compile-only mirror; the overlay retains the original field and helpers.
    private static WeakHashMap<Bitmap,Boolean> networkBitmap240;
    private static synchronized boolean takeNetwork240(Bitmap bitmap){
        return bitmap!=null&&networkBitmap240!=null&&networkBitmap240.remove(bitmap)!=null;
    }
    private static void clearStock240(ImageView view){
        Object own=view.getTag(0x7e023343);
        if(own instanceof Animation&&own==view.getAnimation())view.clearAnimation();
        view.setTag(0x7e023343,null);
    }
    static boolean reuseStock259(boolean thumb,boolean same,boolean immutable,boolean valid,boolean attached,boolean layoutPending){
        return thumb&&same&&immutable&&valid&&attached&&!layoutPending;
    }
    public static void stockImage240(ImageView view,Bitmap bitmap){
        boolean thumb=view.getId()==0x7f0801b2;
        boolean same=view.getDrawable() instanceof BitmapDrawable&&((BitmapDrawable)view.getDrawable()).getBitmap()==bitmap;
        if(thumb&&same&&bitmap!=null&&reuseStock259(true,true,!bitmap.isMutable(),!bitmap.isRecycled(),view.isAttachedToWindow(),view.isLayoutRequested())){
            // Consume the same network marker as the original path, but do
            // not reset the existing drawable or interrupt its active fade.
            takeNetwork240(bitmap);
            Object own=view.getTag(0x7e023343);
            if(own instanceof Animation&&(own!=view.getAnimation()||((Animation)own).hasEnded()))
                view.setTag(0x7e023343,null);
            return;
        }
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
}
