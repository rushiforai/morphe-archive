package e.e.a;
import android.view.View;

/** Limit touch monitoring to lists with an outstanding restore request. */
public final class BatchTab267 {
    private BatchTab267(){}
    // Compile-only mirrors. The merge retains the delivered fields and initializer.
    private static final int NATIVE_RESTORE248=0x7e023348;
    private static java.util.WeakHashMap<android.widget.ListView,Boolean> NATIVE_LISTS248;
    private static java.util.WeakHashMap<android.widget.ListView,float[]> RESTORE_TOUCH249;
    static boolean touchNeedsScan261(int action,boolean pending,boolean tracking){
        if(!pending)return false;
        if(action==android.view.MotionEvent.ACTION_DOWN||action==android.view.MotionEvent.ACTION_SCROLL)return true;
        return tracking&&(action==android.view.MotionEvent.ACTION_MOVE||action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL);
    }
    static boolean verticalIntent249(float dx,float dy,float slop){
        return Math.abs(dy)>slop&&Math.abs(dy)>Math.abs(dx);
    }
    public static android.widget.ListView touch248(android.app.Activity activity,android.view.MotionEvent event) {
        if(activity==null||event==null||activity.getWindow()==null)return null;
        int action=event.getActionMasked();
        if(action!=android.view.MotionEvent.ACTION_DOWN&&action!=android.view.MotionEvent.ACTION_MOVE
            &&action!=android.view.MotionEvent.ACTION_UP&&action!=android.view.MotionEvent.ACTION_CANCEL
            &&action!=android.view.MotionEvent.ACTION_SCROLL)return null;
        if(!touchNeedsScan261(action,!NATIVE_LISTS248.isEmpty(),!RESTORE_TOUCH249.isEmpty()))return null;
        try {
            View decor=activity.getWindow().getDecorView();
            boolean terminal=action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL;
            boolean trackedOnly=terminal||action==android.view.MotionEvent.ACTION_MOVE;
            float x=terminal?0f:event.getRawX(),y=terminal?0f:event.getRawY();
            // Only lists that received DOWN can cancel a restore on MOVE/UP.
            for(android.widget.ListView list:new java.util.ArrayList<>(trackedOnly?RESTORE_TOUCH249.keySet():NATIVE_LISTS248.keySet())){
                if(list==null)continue;
                if(!list.isAttachedToWindow()||!(list.getTag(NATIVE_RESTORE248) instanceof int[])){
                    RESTORE_TOUCH249.remove(list);continue;
                }
                if(list.getRootView()!=decor)continue;
                if(terminal||!list.isShown()){
                    RESTORE_TOUCH249.remove(list);continue;
                }
                if(action==android.view.MotionEvent.ACTION_MOVE){
                    float[] down=RESTORE_TOUCH249.get(list);
                    if(down!=null&&event.getPointerCount()==1&&verticalIntent249(x-down[0],y-down[1],
                            android.view.ViewConfiguration.get(activity).getScaledTouchSlop())){
                        android.util.Log.i("nicoid-scroll248","restore cancelled: deliberate vertical scroll");
                        return list;
                    }
                    continue;
                }
                int[] xy=new int[2];list.getLocationOnScreen(xy);
                if(x>=xy[0]&&x<xy[0]+list.getWidth()&&y>=xy[1]&&y<xy[1]+list.getHeight()){
                    if(action==android.view.MotionEvent.ACTION_SCROLL){
                        android.util.Log.i("nicoid-scroll248","restore cancelled: list wheel");
                        return list;
                    }
                    RESTORE_TOUCH249.put(list,new float[]{x,y});
                }else RESTORE_TOUCH249.remove(list);
            }
        }catch(RuntimeException ignored){}
        return null;
    }

    // Compile-only mirrors of the animation fields and retained finish method.
    private android.view.ViewGroup bar;
    private android.graphics.drawable.GradientDrawable floating;
    private android.graphics.Rect from,to;
    private boolean finished;
    private void finish(){}
    public void onAnimationUpdate(android.animation.ValueAnimator animation){
        if(finished||floating==null)return;
        if(!bar.isAttachedToWindow()){finish();return;}
        float f=(Float)animation.getAnimatedValue();
        int left=Math.round(from.left+(to.left-from.left)*f);
        int top=Math.round(from.top+(to.top-from.top)*f);
        int right=Math.round(from.right+(to.right-from.right)*f);
        int bottom=Math.round(from.bottom+(to.bottom-from.bottom)*f);
        android.graphics.Rect current=floating.getBounds();
        if(current.left==left&&current.top==top&&current.right==right&&current.bottom==bottom)return;
        floating.setBounds(left,top,right,bottom);
        bar.invalidate();
    }
}
