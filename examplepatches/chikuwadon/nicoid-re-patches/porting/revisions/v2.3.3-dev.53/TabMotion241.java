package e.e.a;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.HorizontalScrollView;

/** One bounded overlay per reconstructed main tab strip, with detach cleanup. */
public final class TabMotion241 implements ViewTreeObserver.OnPreDrawListener,
        ViewTreeObserver.OnScrollChangedListener, View.OnAttachStateChangeListener,
        ValueAnimator.AnimatorUpdateListener, Animator.AnimatorListener, Runnable {
    private static final int SNAPSHOT=0x7e023345, MOTION=0x7e023344, COLOR=0x7e023336;
    private final ViewGroup bar;
    private final Object[] snapshot;
    private View line;
    private Drawable target;
    private GradientDrawable floating;
    private Rect from,to;
    private ValueAnimator animator;
    private ViewTreeObserver observer;
    private boolean finished;
    private TabMotion241(ViewGroup bar,Object[] snapshot){this.bar=bar;this.snapshot=snapshot;}
    private static View selected(View view){
        if(view.getVisibility()!=View.VISIBLE)return null;
        Object color=view.getTag(COLOR);
        if("tab-underline".equals(view.getTag())&&color instanceof Integer
                &&Color.alpha((Integer)color)!=0)return view;
        if(view instanceof ViewGroup){
            ViewGroup g=(ViewGroup)view;
            for(int i=0;i<g.getChildCount();i++){View found=selected(g.getChildAt(i));if(found!=null)return found;}
        }
        return null;
    }
    private static String id(View line){
        if(!(line.getParent() instanceof View))return null;
        Object tag=((View)line.getParent()).getTag();
        return tag instanceof String?(String)tag:null;
    }
    private static Rect rect(View view){
        int[] xy=new int[2];view.getLocationInWindow(xy);
        return new Rect(xy[0],xy[1],xy[0]+view.getWidth(),xy[1]+view.getHeight());
    }
    private static Rect underline(View line){
        Rect r=rect(line);int inset=Math.max(1,Math.round(6*line.getResources().getDisplayMetrics().density));
        r.left+=inset;r.right-=inset;return r;
    }
    private static boolean insideViewport(View line,Rect bounds){
        android.view.ViewParent p=line.getParent();
        while(p instanceof View){
            if(p instanceof HorizontalScrollView)return rect((View)p).contains(bounds);
            p=p.getParent();
        }
        return false;
    }
    private static boolean enabled(){
        return ValueAnimator.areAnimatorsEnabled();
    }
    public static void capture(View oldBar){
        if(oldBar==null)return;
        try{
            View root=oldBar.getRootView();root.setTag(SNAPSHOT,null);
            Object running=oldBar.getTag(MOTION);
            TabMotion241 motion=running instanceof TabMotion241?(TabMotion241)running:null;
            try{
                if(!enabled()||!oldBar.isAttachedToWindow()||!oldBar.isShown())return;
                View line=selected(oldBar);if(line==null)return;
                String key=id(line);if(key==null)return;
                Rect bounds=underline(line);
                if(motion!=null&&motion.floating!=null){
                    bounds=new Rect(motion.floating.getBounds());Rect parent=rect(oldBar);
                    bounds.offset(parent.left,parent.top);
                }
                if(bounds.isEmpty()||!insideViewport(line,bounds))return;
                root.setTag(SNAPSHOT,new Object[]{key,bounds,line.getTag(COLOR),Long.valueOf(SystemClock.uptimeMillis())});
            }finally{if(motion!=null)motion.finish();}
        }catch(RuntimeException ignored){}
    }
    public static void schedule(View newBar){
        if(!(newBar instanceof ViewGroup))return;
        try{
            View root=newBar.getRootView();Object saved=root.getTag(SNAPSHOT);root.setTag(SNAPSHOT,null);
            if(!(saved instanceof Object[])||!enabled()||!newBar.isAttachedToWindow())return;
            Object[] data=(Object[])saved;
            if(SystemClock.uptimeMillis()-(Long)data[3]>500)return;
            Object running=newBar.getTag(MOTION);
            if(running instanceof TabMotion241)((TabMotion241)running).finish();
            TabMotion241 motion=new TabMotion241((ViewGroup)newBar,data);
            newBar.setTag(MOTION,motion);
            try{
                motion.observer=newBar.getViewTreeObserver();
                motion.observer.addOnPreDrawListener(motion);
                newBar.addOnAttachStateChangeListener(motion);
            }catch(RuntimeException ignored){motion.finish();}
        }catch(RuntimeException ignored){}
    }
    @Override public boolean onPreDraw(){
        try{
            if(observer!=null&&observer.isAlive())observer.removeOnPreDrawListener(this);
            line=selected(bar);
            if(finished||!enabled()||line==null||!line.isShown()||id(line)==null
                    ||id(line).equals(snapshot[0])||!snapshot[2].equals(line.getTag(COLOR))
                    ||SystemClock.uptimeMillis()-(Long)snapshot[3]>500){finish();return true;}
            Rect old=new Rect((Rect)snapshot[1]),next=underline(line);
            if(old.isEmpty()||next.isEmpty()||old.equals(next)||!insideViewport(line,old)
                    ||!insideViewport(line,next)||Math.abs(old.top-next.top)>next.height()){
                finish();return true;
            }
            Rect parent=rect(bar);old.offset(-parent.left,-parent.top);next.offset(-parent.left,-parent.top);
            from=old;to=next;target=line.getBackground();
            if(target==null){finish();return true;}
            floating=new GradientDrawable();floating.setColor((Integer)snapshot[2]);
            // Rounded overlay follows the same physical height as the static underline.
            floating.setCornerRadius(Math.max(0f,next.height()*0.5f));
            floating.setBounds(from);
            bar.getOverlay().add(floating);
            target.setAlpha(0);
            animator=ValueAnimator.ofFloat(0f,1f);
            animator.setDuration(180);animator.setInterpolator(new DecelerateInterpolator(1.5f));
            animator.addUpdateListener(this);animator.addListener(this);
            if(observer!=null&&observer.isAlive())observer.addOnScrollChangedListener(this);
            animator.start();
        }catch(RuntimeException ignored){finish();}
        return true;
    }
    @Override public void onAnimationUpdate(ValueAnimator animation){
        if(finished||floating==null)return;
        float f=(Float)animation.getAnimatedValue();
        int left=Math.round(from.left+(to.left-from.left)*f);
        int top=Math.round(from.top+(to.top-from.top)*f);
        int right=Math.round(from.right+(to.right-from.right)*f);
        int bottom=Math.round(from.bottom+(to.bottom-from.bottom)*f);
        Rect current=floating.getBounds();
        if(current.left==left&&current.top==top&&current.right==right&&current.bottom==bottom)return;
        floating.setBounds(left,top,right,bottom);
        bar.invalidate();
    }
    private void finish(){
        if(finished)return;finished=true;
        if(observer!=null&&observer.isAlive()){
            observer.removeOnPreDrawListener(this);observer.removeOnScrollChangedListener(this);
        }
        bar.removeOnAttachStateChangeListener(this);
        if(animator!=null){animator.removeAllUpdateListeners();animator.removeAllListeners();animator.cancel();}
        if(target!=null)target.setAlpha(255);
        if(floating!=null)bar.getOverlay().remove(floating);
        if(bar.getTag(MOTION)==this)bar.setTag(MOTION,null);
    }
    @Override public void onScrollChanged(){finish();}
    @Override public void onViewAttachedToWindow(View v){}
    @Override public void onViewDetachedFromWindow(View v){finish();}
    @Override public void onAnimationStart(Animator animation){}
    @Override public void onAnimationEnd(Animator animation){finish();}
    @Override public void onAnimationCancel(Animator animation){finish();}
    @Override public void onAnimationRepeat(Animator animation){}
    // Separate keyed tag for the initial settings Activity creation only.
    private static final int SETTINGS_ENTRY=0x7e023346;
    static int settingsDuration242(float scale) {
        if(!(scale>0f)||Float.isInfinite(scale))return 0;
        return Math.max(1,Math.round(160f*Math.min(scale,10f)));
    }
    public static void prepareSettings242(android.app.Activity activity,android.os.Bundle saved) {
        if(saved!=null||activity==null)return;
        try {
            if(activity.getWindow()!=null)
                activity.getWindow().getDecorView().setTag(SETTINGS_ENTRY,Boolean.TRUE);
        } catch(RuntimeException ignored){}
    }
    public static void enterSettings242(android.app.Activity activity) {
        if(activity==null)return;
        try {
            if(activity.getWindow()==null)return;
            View decor=activity.getWindow().getDecorView();
            Object fresh=decor.getTag(SETTINGS_ENTRY);
            decor.setTag(SETTINGS_ENTRY,null);
            if(fresh!=Boolean.TRUE||activity.isFinishing()||activity.isDestroyed()||!enabled())return;
            View list=activity.findViewById(android.R.id.list);
            if(!(list instanceof android.widget.ListView)||list.getVisibility()!=View.VISIBLE)return;
            android.view.animation.Animation current=list.getAnimation();
            if(current!=null&&!current.hasEnded())return;
            float scale=Math.min(
                android.provider.Settings.Global.getFloat(activity.getContentResolver(),android.provider.Settings.Global.TRANSITION_ANIMATION_SCALE,1f),
                android.provider.Settings.Global.getFloat(activity.getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1f));
            int time=settingsDuration242(scale);if(time==0)return;
            android.view.animation.AlphaAnimation fade=new android.view.animation.AlphaAnimation(.85f,1f);
            fade.setDuration(time);fade.setInterpolator(new DecelerateInterpolator(1.5f));fade.setFillAfter(false);
            list.startAnimation(fade);
        }catch(RuntimeException ignored){}
    }
    /** Scan only the fresh content tree. Never animate a whole activity or a media surface. */
    private static View browseList243(View root) {
        if(root==null)return null;
        java.util.ArrayDeque<View> pending=new java.util.ArrayDeque<>();
        pending.add(root);
        View found=null;
        int visited=0;
        while(!pending.isEmpty()){
            if(++visited>128)return null;
            View v=pending.removeFirst();
            if(v.getVisibility()!=View.VISIBLE)continue;
            if(v instanceof android.widget.ListView){
                if(found!=null)return null;
                found=v;
                continue; // Do not walk adapter rows or their children.
            }
            if(v instanceof ViewGroup){
                ViewGroup group=(ViewGroup)v;
                if(group.getChildCount()+pending.size()+visited>128)return null;
                for(int i=0;i<group.getChildCount();i++){
                    View child=group.getChildAt(i);
                    if(child!=null)pending.addLast(child);
                }
            }
        }
        return found;
    }
    public static void enterBrowse243(android.app.Activity activity,View root) {
        if(activity==null)return;
        try {
            if(activity.getWindow()==null)return;
            View decor=activity.getWindow().getDecorView();
            Object fresh=decor.getTag(SETTINGS_ENTRY);
            decor.setTag(SETTINGS_ENTRY,null);
            if(fresh!=Boolean.TRUE||activity.isFinishing()||activity.isDestroyed()||!enabled())return;
            if(root==null||root.getRootView()!=decor)return;
            View list=browseList243(root);
            if(list==null)return;
            android.view.animation.Animation current=list.getAnimation();
            if(current!=null&&!current.hasEnded())return;
            float scale=Math.min(
                android.provider.Settings.Global.getFloat(activity.getContentResolver(),android.provider.Settings.Global.TRANSITION_ANIMATION_SCALE,1f),
                android.provider.Settings.Global.getFloat(activity.getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1f));
            int time=settingsDuration242(scale);if(time==0)return;
            android.view.animation.AlphaAnimation fade=new android.view.animation.AlphaAnimation(.85f,1f);
            fade.setDuration(time);fade.setInterpolator(new DecelerateInterpolator(1.5f));fade.setFillAfter(false);
            list.startAnimation(fade);
        }catch(RuntimeException ignored){}
    }
    // Only these two screens use the common Activity hook; existing direct hooks are untouched.
    static boolean commonBrowse245(String name) {
        return "com.sauzask.nicoid.NicoidRankingActivity".equals(name)
            || "com.sauzask.nicoid.NicoidUserVideoListActivity".equals(name);
    }
    public static void prepareCommon245(android.app.Activity activity,android.os.Bundle saved) {
        if(activity!=null&&commonBrowse245(activity.getClass().getName()))
            prepareSettings242(activity,saved);
    }
    public static void enterCommon245(android.app.Activity activity,View root) {
        if(activity!=null&&commonBrowse245(activity.getClass().getName()))
            enterBrowse243(activity,root);
    }
    /** Nearest matching identity; missing/removed identities use a bounded positional fallback. */
    static int boundedRow246(int count,int position) {
        return count<=0?-1:Math.max(0,Math.min(position,count-1));
    }
    public static int findRow246(java.util.ArrayList<?> rows,String anchor,int position) {
        int count=rows==null?0:rows.size();
        int base=boundedRow246(count,position);
        if(base<0||anchor==null||anchor.isEmpty())return base;
        try {
            int far=Math.max(base,count-1-base);
            for(int distance=0;distance<=far;distance++){
                int left=base-distance;
                if(left>=0&&anchor.equals(ListActions.value(rows.get(left),"videourl")))return left;
                int right=base+distance;
                if(distance!=0&&right>=0&&right<count&&anchor.equals(ListActions.value(rows.get(right),"videourl")))return right;
            }
        }catch(RuntimeException ignored){}
        return base;
    }
    static boolean selectionMatches257(boolean layoutRequested,int count,int expected,int first,int children,boolean hasRow,int rowTop,int paddingTop,int top) {
        return !layoutRequested&&hasRow&&children>0&&expected>=0&&expected<count&&first==expected
            &&(long)rowTop-paddingTop==top;
    }
    private static boolean selectionMatches257(android.widget.ListView list,int position,int top) {
        View row=list.getChildAt(0);
        return selectionMatches257(list.isLayoutRequested(),list.getCount(),position,list.getFirstVisiblePosition(),
            list.getChildCount(),row!=null,row==null?0:row.getTop(),list.getPaddingTop(),top);
    }
    public static void restorePosition246(android.widget.ListView list,int position,int top) {
        if(list==null||position<0||!list.isAttachedToWindow())return;
        int target=boundedRow246(list.getCount(),position);
        if(target>=0&&!selectionMatches257(list,target,top))list.setSelectionFromTop(target,top);
    }
    /** Fresh snapshot of the still-visible cache rows, only on the UI thread at commit. */
    public static Object[] snapshotCache246(android.widget.ListView list,java.util.ArrayList<?> rows) {
        if(list==null||rows==null||!list.isAttachedToWindow())return null;
        try {
            int headers=list.getHeaderViewsCount(),footers=list.getFooterViewsCount();
            if(list.getCount()-headers-footers!=rows.size()||list.getChildCount()==0)return null;
            int first=list.getFirstVisiblePosition(),position=first-headers;
            if(position<0||position>=rows.size())return null;
            View child=list.getChildAt(0);
            if(child==null)return null;
            int top=child.getTop()-list.getPaddingTop();
            // A refresh from the actual top must still reveal new leading items.
            if(first==0&&top>=0)return null;
            String anchor=ListActions.value(rows.get(position),"videourl");
            return new Object[]{anchor,Integer.valueOf(position),Integer.valueOf(top)};
        }catch(RuntimeException ignored){return null;}
    }
    public static boolean restoreCache246(android.widget.ListView list,java.util.ArrayList<?> rows,Object[] saved) {
        if(list==null||rows==null||saved==null||saved.length!=3||!list.isAttachedToWindow())return false;
        try {
            int headers=list.getHeaderViewsCount(),footers=list.getFooterViewsCount();
            if(list.getCount()-headers-footers!=rows.size())return false;
            int row=findRow246(rows,(String)saved[0],(Integer)saved[1]);
            if(row<0)return false;
            int target=headers+row,top=(Integer)saved[2];
            if(!selectionMatches257(list,target,top))list.setSelectionFromTop(target,top);
            return true;
        }catch(RuntimeException ignored){return false;}
    }
    /** Never overwrite persisted scroll from a transient, unlaid-out list. */
    static boolean captureReady247(int count,int first,int children,boolean attached,boolean layoutRequested,boolean hasRow) {
        return attached&&!layoutRequested&&hasRow&&children>0&&first>=0&&first<count;
    }
    private static final int NATIVE_RESTORE248=0x7e023348;
    private static final java.util.WeakHashMap<android.widget.ListView,Boolean> NATIVE_LISTS248=new java.util.WeakHashMap<>();
    private static final java.util.WeakHashMap<android.widget.ListView,float[]> RESTORE_TOUCH249=new java.util.WeakHashMap<>();
    static boolean targetReached248(int expected,int expectedTop,int actual,int actualTop) {
        return expected==actual&&Math.abs((long)expectedTop-actualTop)<=2L;
    }
    public static void markNative248(android.widget.ListView list,int position,int top) {
        if(list==null)return;
        try {
            NATIVE_LISTS248.put(list,Boolean.TRUE);
            Object old=list.getTag(NATIVE_RESTORE248);
            if(position==0&&top==0)list.setTag(NATIVE_RESTORE248,null);
            else if(!(old instanceof int[])||((int[])old)[0]!=position||((int[])old)[1]!=top)
                list.setTag(NATIVE_RESTORE248,new int[]{position,top,0,0});
            android.util.Log.i("nicoid-scroll248","request index="+position+" top="+top+" count="+list.getCount());
        }catch(RuntimeException ignored){}
    }
    public static void clearNative248(android.widget.ListView list) {
        if(list!=null){list.setTag(NATIVE_RESTORE248,null);RESTORE_TOUCH249.remove(list);}
    }
    public static boolean layoutMoved248(android.widget.ListView list,boolean oldDecision) {
        if(!oldDecision)return false;
        // For native tab targets, position movement alone is not proof of touch.
        return list==null||!(list.getTag(NATIVE_RESTORE248) instanceof int[]);
    }
    public static boolean captureReady247(android.widget.ListView list) {
        if(list==null)return false;
        try {
            int first=list.getFirstVisiblePosition();
            View row=list.getChildAt(0);
            boolean ready=captureReady247(list.getCount(),first,list.getChildCount(),
                list.isAttachedToWindow(),list.isLayoutRequested(),row!=null);
            Object saved=list.getTag(NATIVE_RESTORE248);
            if(!ready){
                if(saved instanceof int[])android.util.Log.i("nicoid-scroll248","capture preserved: unlaid list");
                return false;
            }
            if(saved instanceof int[]){
                int[] target=(int[])saved;
                if(!targetReached248(target[0],target[1],first,row.getTop())){
                    android.util.Log.i("nicoid-scroll248","capture preserved: target="+target[0]+" actual="+first+" count="+list.getCount());
                    return false;
                }
                clearNative248(list);
            }
            android.util.Log.i("nicoid-scroll248","capture index="+first+" top="+row.getTop()+" count="+list.getCount());
            return true;
        }catch(RuntimeException ignored){return false;}
    }
    // Actual scroll intent, not ACTION_DOWN or ordinary layout movement.
    static boolean verticalIntent249(float dx,float dy,float slop){
        return Math.abs(dy)>slop&&Math.abs(dy)>Math.abs(dx);
    }
    public static android.widget.ListView touch248(android.app.Activity activity,android.view.MotionEvent event) {
        if(activity==null||event==null||activity.getWindow()==null)return null;
        int action=event.getActionMasked();
        if(action!=android.view.MotionEvent.ACTION_DOWN&&action!=android.view.MotionEvent.ACTION_MOVE
            &&action!=android.view.MotionEvent.ACTION_UP&&action!=android.view.MotionEvent.ACTION_CANCEL
            &&action!=android.view.MotionEvent.ACTION_SCROLL)return null;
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
    public static long waitMillis249(android.widget.ListView list){
        return list!=null&&list.getTag(NATIVE_RESTORE248) instanceof int[]?12000L:4000L;
    }
    // The stock pagination path is triggered by reaching the loaded list end.
    // Request at most once per strictly increasing count, never retry a stalled page.
    static int nextPage249(int count,int target,int previous,int steps){
        if(count<2||target<count||count<=previous||steps>=16)return -1;
        return Math.max(0,count-2);
    }
    public static int page249(android.widget.ListView list,int total,int position){
        if(list==null)return total;
        try {
            Object saved=list.getTag(NATIVE_RESTORE248);
            if(!(saved instanceof int[]))return total;
            int[] state=(int[])saved;
            if(state.length!=4||state[0]!=position)return total;
            int count=Math.max(0,total-list.getFooterViewsCount());
            if(!list.isAttachedToWindow()||!list.isShown()||list.getHeight()<=0||
               list.isLayoutRequested()||list.getChildCount()==0)return count;
            int next=nextPage249(count,position,state[2],state[3]);
            if(next>=0){
                state[2]=count;state[3]++;
                android.util.Log.i("nicoid-scroll248","paging index="+position+" loaded="+count+" step="+state[3]);
                list.setSelectionFromTop(next,0);
            }
            return count;
        }catch(RuntimeException error){
            android.util.Log.w("nicoid-scroll248","native paging skipped",error);
            return total;
        }
    }
    public static void applied248(android.widget.ListView list,int position,int top) {
        android.util.Log.i("nicoid-scroll248","selection requested index="+position+" top="+top+" count="+(list==null?0:list.getCount()));
    }
    public static void timeout248(int position,int top) {
        android.util.Log.i("nicoid-scroll248","restore deadline index="+position+" top="+top);
    }
    public static boolean persistExit248(android.content.SharedPreferences prefs,String state) {
        try {
            boolean ok=prefs.edit().putString("nicoid_video_tabs_v1",state).commit();
            android.util.Log.i("nicoid-scroll248","pause save committed="+ok);
            return ok;
        }catch(RuntimeException error){
            android.util.Log.w("nicoid-scroll248","pause save failed",error);
            return false;
        }
    }
    /** Missing URL is not a valid row identity; preserve positional fallback. */
    public static boolean sameRefreshAnchor(String anchor,Object candidate){
        return anchor!=null&&!anchor.isEmpty()&&anchor.equals(candidate);
    }

    // Keep recent measured bandwidth only on the same validated active network.
    private static long network250(android.content.Context c,int type){
        if(c==null||!(type==2||type==3||type==4||type==5||type==9||type==10))return 0L;
        try {
            android.net.ConnectivityManager cm=(android.net.ConnectivityManager)c.getSystemService(android.content.Context.CONNECTIVITY_SERVICE);
            if(cm==null)return 0L;
            android.net.Network n=cm.getActiveNetwork();
            if(n==null)return 0L;
            android.net.NetworkCapabilities caps=cm.getNetworkCapabilities(n);
            if(caps==null||!caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                ||caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN)
                ||!caps.hasTransport(type==2?android.net.NetworkCapabilities.TRANSPORT_WIFI:android.net.NetworkCapabilities.TRANSPORT_CELLULAR))return 0L;
            return n.getNetworkHandle();
        }catch(RuntimeException ignored){return 0L;}
    }
    static long sample250(long bytes,int ms,long estimate){
        if(ms<10||bytes<65536L||estimate<=0||(bytes<524288L&&ms<100))return 0L;
        return Math.max(1L,(long)Math.min(12000000d,Math.min((double)estimate,bytes*8000d/ms)*0.5d));
    }
    static boolean fresh250(long handle,long savedHandle,long elapsed,long savedElapsed,long wall,long savedWall){
        long age=elapsed-savedElapsed,wallAge=wall-savedWall;
        return handle!=0&&handle==savedHandle&&savedElapsed>0&&savedWall>0&&age>=0&&age<=120000L
            &&wallAge>=0&&wallAge<=125000L&&Math.abs(wallAge-age)<=5000L;
    }
    public static long cached250(android.content.Context c,int type,long fallback){
        long handle=network250(c,type);if(handle==0)return fallback;
        try {
            android.content.SharedPreferences p=c.getSharedPreferences("nicoid_bandwidth250",0);
            String k=Integer.toString(type);
            if(!fresh250(handle,p.getLong(k+"n",0),SystemClock.elapsedRealtime(),p.getLong(k+"e",0),
                System.currentTimeMillis(),p.getLong(k+"w",0)))return fallback;
            long rate=p.getLong(k+"r",0);
            if(rate<=0||rate>12000000L)return fallback;
            android.util.Log.i("nicoid-quality250","recent measured initial bandwidth="+rate);
            return rate;
        }catch(RuntimeException ignored){return fallback;}
    }
    public static synchronized void record250(android.content.Context c,int type,long bytes,int ms,long estimate){
        long rate=sample250(bytes,ms,estimate);
        if(rate==0)return;
        long handle=network250(c,type);if(handle==0)return;
        try {
            android.content.SharedPreferences p=c.getSharedPreferences("nicoid_bandwidth250",0);
            String k=Integer.toString(type);
            long now=SystemClock.elapsedRealtime(),wall=System.currentTimeMillis(),old=p.getLong(k+"r",0);
            boolean same=fresh250(handle,p.getLong(k+"n",0),now,p.getLong(k+"e",0),wall,p.getLong(k+"w",0));
            if(same&&now-p.getLong(k+"e",0)<5000L&&rate>=old/2L)return;
            p.edit().putLong(k+"n",handle).putLong(k+"e",now).putLong(k+"w",wall).putLong(k+"r",rate).apply();
        }catch(RuntimeException ignored){}
    }
    public static boolean headroom250(int previous,int target,int bitrate,long allocated,float speed){
        return previous>0&&target>previous&&bitrate>0&&speed==1f&&allocated>=2L*bitrate;
    }
    public static long retry250(java.lang.ref.WeakReference<?> ref){
        Object view=ref==null?null:ref.get();
        return view instanceof android.widget.ListView&&((android.widget.ListView)view).getTag(NATIVE_RESTORE248) instanceof int[]?32L:75L;
    }

    // Short-lived, anonymous public search result cache. Existing memory
    // cache and request coalescing remain the first level.
    private static final Object PAGE_LOCK251=new Object();
    private static final ThreadLocal<Long> PAGE_TIME251=new ThreadLocal<>();
    private static final int PAGE_MAX251=1024*1024, PAGE_COUNT251=8;
    private static final long PAGE_TTL251=30000L;
    private static long pageGeneration251;
    private static boolean pageDiskBlocked251;
    private static final Object PAGE_WRITE_LOCK280=new Object(), PAGE_SWEEP_LOCK280=new Object();
    private static java.io.File cleanupRoot280;
    private static boolean cleanupRunning280, cleanupScanned280;
    private static java.io.File pageDirectory251(){
        android.app.Application app=MultiTabs227.app;
        if(app==null)return null;
        java.io.File root=app.getCacheDir();
        return root==null?null:new java.io.File(root,"nicoid-public-search251");
    }
    static boolean publicUrl251(java.net.URL url){
        if(url==null||!"https".equalsIgnoreCase(url.getProtocol())||
                !"www.nicovideo.jp".equalsIgnoreCase(url.getHost())||
                (url.getPort()!=-1&&url.getPort()!=443)||url.getUserInfo()!=null||url.getRef()!=null)return false;
        String path=url.getPath();
        return path!=null&&(path.startsWith("/search/")||path.startsWith("/tag/"));
    }
    static boolean publicHeaders251(java.util.Map<String,java.util.List<String>> headers){
        if(headers==null)return false;
        for(java.util.Map.Entry<String,java.util.List<String>> entry:headers.entrySet()){
            if(!"User-Agent".equalsIgnoreCase(entry.getKey())||entry.getValue()==null||
                    entry.getValue().size()!=1||entry.getValue().get(0)==null)return false;
        }
        return true;
    }
    private static boolean eligible251(java.net.HttpURLConnection c,String key){
        return key!=null&&c!=null&&"GET".equals(c.getRequestMethod())&&!c.getDoOutput()&&
            "nicoid.network238.ReadOnlyConnection239".equals(c.getClass().getName())&&
            java.net.CookieHandler.getDefault()==null&&publicUrl251(c.getURL())&&publicHeaders251(c.getRequestProperties());
    }
    static long pageAge251(long wall,long elapsed,long savedWall,long savedElapsed){
        if(savedWall<=0||savedElapsed<0||wall<savedWall||elapsed<savedElapsed)return -1L;
        long a=wall-savedWall,b=elapsed-savedElapsed;
        return a<PAGE_TTL251&&b<PAGE_TTL251&&Math.abs(a-b)<=2000L?Math.max(a,b):-1L;
    }
    private static byte[] digest251(byte[] data)throws java.security.NoSuchAlgorithmException{
        return java.security.MessageDigest.getInstance("SHA-256").digest(data);
    }
    static String pageName251(String key)throws java.security.NoSuchAlgorithmException{
        byte[] bytes=digest251(key.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        char[] digits="0123456789abcdef".toCharArray(), chars=new char[64];
        for(int i=0;i<bytes.length;i++){chars[i*2]=digits[(bytes[i]&255)>>>4];chars[i*2+1]=digits[bytes[i]&15];}
        return new String(chars)+".page";
    }
    static Object[] readPage251(java.io.File file,long wall,long elapsed){
        long size=file.length();
        if(size<=48||size>PAGE_MAX251+48L)return null;
        try(java.io.DataInputStream in=new java.io.DataInputStream(new java.io.BufferedInputStream(new java.io.FileInputStream(file)))){
            long savedWall=in.readLong(),savedElapsed=in.readLong(),age=pageAge251(wall,elapsed,savedWall,savedElapsed);
            if(age<0)return null;
            byte[] checksum=new byte[32],body=new byte[(int)size-48];
            in.readFully(checksum);in.readFully(body);
            if(in.read()!=-1||!java.security.MessageDigest.isEqual(checksum,digest251(body)))return null;
            return new Object[]{body,Long.valueOf(age)};
        }catch(java.io.IOException|java.security.NoSuchAlgorithmException|RuntimeException ignored){return null;}
    }
    private static boolean ownedPage251(java.io.File file){
        return file!=null&&file.getName().matches("[0-9a-f]{64}\\.page");
    }
    private static boolean removePage251(java.io.File file){
        return !file.exists()||file.delete()||!file.exists();
    }
    static boolean clearPageFiles251(java.io.File dir){
        if(dir==null||!dir.exists())return true;
        java.io.File[] files=dir.listFiles();if(files==null)return false;
        boolean ok=true;
        for(java.io.File f:files)if(ownedPage251(f))ok=removePage251(f)&&ok;
        return ok;
    }
    private static void trimPages251(java.io.File dir,long now){
        java.io.File[] files=dir.listFiles();if(files==null)return;
        int count=0;
        for(java.io.File f:files){
            long age=now-f.lastModified();
            if(ownedPage251(f)){
                if(age>=PAGE_TTL251||age<0||f.length()>PAGE_MAX251+48L){if(removePage251(f))continue;}
                count++;
            }else if(f.getName().startsWith("page251-")&&f.getName().endsWith(".tmp")&&age>=PAGE_TTL251)removePage251(f);
        }
        while(count>PAGE_COUNT251){
            java.io.File oldest=null;
            for(java.io.File f:files)if(ownedPage251(f)&&f.exists()&&
                    (oldest==null||f.lastModified()<oldest.lastModified()||
                    (f.lastModified()==oldest.lastModified()&&f.getName().compareTo(oldest.getName())<0)))oldest=f;
            if(oldest==null||!removePage251(oldest))break;
            count--;
        }
    }
    static boolean writePage251(java.io.File dir,String name,byte[] body,long wall,long elapsed,long generation){
        if(dir==null||body==null||body.length==0||body.length>PAGE_MAX251||!name.matches("[0-9a-f]{64}\\.page"))return false;
        java.io.File temp=null;
        try{
            if(!dir.isDirectory()&&!dir.mkdirs()&&!dir.isDirectory())return false;
            temp=java.io.File.createTempFile("page251-",".tmp",dir);
            try(java.io.DataOutputStream stream=new java.io.DataOutputStream(new java.io.BufferedOutputStream(new java.io.FileOutputStream(temp)))){
                stream.writeLong(wall);stream.writeLong(elapsed);stream.write(digest251(body));stream.write(body);
            }
            // Serialize background publishers and their trim, but do not keep
            // the refresh/read generation lock during a directory scan.
            synchronized(PAGE_WRITE_LOCK280){
                synchronized(PAGE_LOCK251){
                    if(pageDiskBlocked251||generation!=pageGeneration251)return false;
                    java.io.File target=new java.io.File(dir,name);
                    if(!temp.renameTo(target))return false;
                }
                trimPages251(dir,System.currentTimeMillis());
                return true;
            }
        }catch(java.io.IOException|java.security.NoSuchAlgorithmException|RuntimeException ignored){return false;}
        finally{if(temp!=null)temp.delete();}
    }
    public static void invalidate251(){
        synchronized(PAGE_LOCK251){
            pageGeneration251++;
            try{if(!rotatePageDirectory280(pageDirectory251()))pageDiskBlocked251=true;}
            catch(RuntimeException ignored){pageDiskBlocked251=true;}
        }
    }

    // Invalidate the active path atomically before releasing the generation lock.
    // Only a metadata rename is synchronous on the normal path; a crash before
    // cleanup cannot make the retired directory readable as the active cache.
    static boolean rotatePageDirectory280(java.io.File dir){
        if(dir==null)return true;
        try{
            if(java.nio.file.Files.isSymbolicLink(dir.toPath()))return false;
            if(!dir.exists())return true;
            if(!dir.isDirectory())return false;
            java.io.File parent=dir.getParentFile();
            if(parent==null||!"nicoid-public-search251".equals(dir.getName()))return false;
            java.io.File retired=new java.io.File(parent,dir.getName()+".stale-"+Long.toHexString(System.nanoTime()));
            if(!retired.exists()&&dir.renameTo(retired)){
                scheduleSweep280(parent);
                return true;
            }
            // Preserve the original fail-closed deletion behavior if rename
            // is unsupported or fails. Never re-enable a failed cache.
            return clearPageFiles251(dir);
        }catch(RuntimeException ignored){return false;}
    }
    static void sweepPageDirectories280(java.io.File root){
        if(root==null)return;
        java.io.File[] dirs=root.listFiles();
        if(dirs==null)return;
        for(java.io.File dir:dirs){
            if(!dir.getName().matches("nicoid-public-search251\\.stale-[0-9a-f]{1,16}")||
               java.nio.file.Files.isSymbolicLink(dir.toPath())||!dir.isDirectory())continue;
            java.io.File[] files=dir.listFiles();
            if(files==null)continue;
            for(java.io.File f:files){
                String name=f.getName();
                if(ownedPage251(f)||(name.startsWith("page251-")&&name.endsWith(".tmp")))removePage251(f);
            }
            dir.delete(); // Never recurse into or remove unrelated cache files.
        }
    }
    private static boolean scheduleSweep280(java.io.File root){
        if(root==null)return false;
        synchronized(PAGE_SWEEP_LOCK280){
            cleanupRoot280=root;
            if(cleanupRunning280)return true;
            cleanupRunning280=true;
            try{
                // The same existing helper class carries a dedicated no-View
                // worker instance; no new application DEX class is introduced.
                Thread worker=new Thread(new TabMotion241(null,null),"nicoid-page-cleanup");
                worker.setDaemon(true);
                worker.setPriority(Thread.MIN_PRIORITY);
                worker.start();
                return true;
            }catch(RuntimeException ignored){cleanupRunning280=false;cleanupRoot280=null;return false;}
        }
    }
    private static void sweepOnce280(java.io.File dir){
        if(dir==null)return;
        synchronized(PAGE_SWEEP_LOCK280){
            if(!cleanupScanned280)cleanupScanned280=scheduleSweep280(dir.getParentFile());
        }
    }
    @Override public void run(){
        if(bar!=null||snapshot!=null)return;
        for(;;){
            java.io.File root;
            synchronized(PAGE_SWEEP_LOCK280){
                root=cleanupRoot280;cleanupRoot280=null;
                if(root==null){cleanupRunning280=false;return;}
            }
            try{sweepPageDirectories280(root);}catch(RuntimeException ignored){}
        }
    }
    private static boolean epoch251(long epoch){
        synchronized(PageCache.class){return PageCache.epoch251()==epoch;}
    }
    // Keep only the public items consumed by the actual ModernSearch parser.
    private static byte[] compactPage251(byte[] data){
        if(data==null||data.length>2*PAGE_MAX251)return null;
        try{
            String html=new String(data,java.nio.charset.StandardCharsets.UTF_8).replace("\r","").replace("\n","");
            String marker="<meta name=\"server-response\" content=\"";
            int start=html.indexOf(marker);
            if(start<0)return null;
            start+=marker.length();
            int end=html.indexOf('"',start);if(end<start)return null;
            String decoded=org.apache.commons.lang3.StringEscapeUtils.unescapeHtml4(html.substring(start,end));
            org.json.JSONArray items=new org.json.JSONObject(decoded).getJSONObject("data").getJSONObject("response")
                .getJSONObject("$getSearchVideoV2").getJSONObject("data").getJSONArray("items");
            String json=new org.json.JSONObject().put("data",new org.json.JSONObject().put("response",
                new org.json.JSONObject().put("$getSearchVideoV2",new org.json.JSONObject().put("data",
                    new org.json.JSONObject().put("items",items))))).toString();
            String encoded=json.replace("&","&amp;").replace("\"","&quot;").replace("<","&lt;").replace(">","&gt;");
            byte[] result=(marker+encoded+"\">").getBytes(java.nio.charset.StandardCharsets.UTF_8);
            return result.length<=PAGE_MAX251?result:null;
        }catch(org.json.JSONException|RuntimeException ignored){return null;}
    }
    public static byte[] fetch251(java.net.HttpURLConnection connection,String key,long epoch)throws java.io.IOException{
        PAGE_TIME251.remove();
        java.io.File dir=null;String name=null;long generation=-1;
        try{
            if(eligible251(connection,key)&&MultiTabs227.enabled()&&
                    android.os.Looper.myLooper()!=android.os.Looper.getMainLooper()){
                dir=pageDirectory251();sweepOnce280(dir);name=pageName251(key);
                synchronized(PAGE_LOCK251){if(!pageDiskBlocked251)generation=pageGeneration251;}
                if(dir!=null&&generation>=0&&epoch251(epoch)){
                    Object[] cached=readPage251(new java.io.File(dir,name),System.currentTimeMillis(),SystemClock.elapsedRealtime());
                    if(cached!=null){
                        synchronized(PAGE_LOCK251){
                            if(!pageDiskBlocked251&&generation==pageGeneration251){
                                PAGE_TIME251.set(Long.valueOf(System.nanoTime()-((Long)cached[1]).longValue()*1000000L));
                                android.util.Log.i("nicoid-scroll251","public search page cache hit");
                                return (byte[])cached[0];
                            }
                        }
                    }
                }else dir=null;
            }
        }catch(java.security.NoSuchAlgorithmException|RuntimeException ignored){dir=null;}
        byte[] original=PageCache.fetchDiskBridge251(connection);
        if(dir!=null&&name!=null&&generation>=0&&epoch251(epoch)){
            try{
                byte[] compact=compactPage251(original);
                if(compact!=null)writePage251(dir,name,compact,System.currentTimeMillis(),SystemClock.elapsedRealtime(),generation);
            }catch(RuntimeException ignored){}
        }
        return original;
    }
    public static long cacheTime251(){
        Long old=PAGE_TIME251.get();PAGE_TIME251.remove();
        return old==null?System.nanoTime():old.longValue();
    }
}
