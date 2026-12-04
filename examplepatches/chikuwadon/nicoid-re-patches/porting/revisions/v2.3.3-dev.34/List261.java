package e.e.a;
import android.view.View;

/** Limit touch monitoring to lists with an outstanding restore request. */
public final class List261 {
    private List261(){}
    // Compile-only mirrors. The merge retains the delivered fields and initializer.
    private static final int NATIVE_RESTORE248=0x7e023348;
    private static java.util.WeakHashMap<android.widget.ListView,Boolean> NATIVE_LISTS248;
    private static java.util.WeakHashMap<android.widget.ListView,float[]> RESTORE_TOUCH249;
    static boolean touchNeedsScan261(int action,boolean pending,boolean tracking){
        if(!pending)return false;
        if(action==android.view.MotionEvent.ACTION_DOWN||action==android.view.MotionEvent.ACTION_SCROLL)return true;
        return tracking&&(action==android.view.MotionEvent.ACTION_MOVE||action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL);
    }
    public static void markNative248(android.widget.ListView list,int position,int top) {
        if(list==null)return;
        try {
            if(position==0&&top==0){clearNative248(list);return;}
            NATIVE_LISTS248.put(list,Boolean.TRUE);
            Object old=list.getTag(NATIVE_RESTORE248);
            if(!(old instanceof int[])||((int[])old)[0]!=position||((int[])old)[1]!=top)
                list.setTag(NATIVE_RESTORE248,new int[]{position,top,0,0});
            android.util.Log.i("nicoid-scroll248","request index="+position+" top="+top+" count="+list.getCount());
        }catch(RuntimeException ignored){}
    }
    public static void clearNative248(android.widget.ListView list) {
        if(list!=null){list.setTag(NATIVE_RESTORE248,null);RESTORE_TOUCH249.remove(list);NATIVE_LISTS248.remove(list);}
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
            float x=event.getRawX(),y=event.getRawY();
            for(android.widget.ListView list:new java.util.ArrayList<>(NATIVE_LISTS248.keySet())){
                if(list==null||!(list.getTag(NATIVE_RESTORE248) instanceof int[])||
                    !list.isShown()||!list.isAttachedToWindow()||list.getRootView()!=decor)continue;
                if(action==android.view.MotionEvent.ACTION_UP||action==android.view.MotionEvent.ACTION_CANCEL){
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
}
