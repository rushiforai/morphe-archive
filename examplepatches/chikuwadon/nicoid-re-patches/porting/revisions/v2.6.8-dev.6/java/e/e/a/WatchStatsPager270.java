package e.e.a;
import android.app.Activity;
import android.animation.*;
import android.graphics.Rect;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;

/** Inner and outer pagers share gesture ownership. The outer pager still controls its normal edge path. */
final class WatchStatsPager270 extends FrameLayout {
    interface Screens {ScrollView page(int index); void position(int index,float toward);void selected(int index);}
    private static final WeakHashMap<Activity,WeakReference<WatchStatsPager270>> ACTIVE=new WeakHashMap<>();
    final Activity a;final Screens factory;final int[] scroll=new int[5];final Rect bounds=new Rect();final int[] origin=new int[2];HorizontalScrollView innerStrip,hostStrip;
    int index,target=-1,axis,activePointer=-1,hostOwner;float downX,downY,dx,hostX,hostY;boolean armed,claimed,outerCandidate;ScrollView current,other;VelocityTracker velocity;ValueAnimator settle;
    WatchStatsPager270(Activity a,int i,Screens f){super(a);this.a=a;index=i;factory=f;setClipToPadding(true);}
    void mount(){current=factory.page(index);addView(current,new FrameLayout.LayoutParams(-1,-1));restore(current,index);}
    void restore(ScrollView view,int i){int y=scroll[i];view.post(()->{if(view.isAttachedToWindow())view.scrollTo(0,y);});}
    private void forget(){if(velocity!=null){velocity.recycle();velocity=null;}claimed=armed=false;axis=0;activePointer=-1;innerStrip=null;}
    void reset(){if(settle!=null){settle.removeAllListeners();settle.cancel();settle=null;}if(other!=null){removeView(other);other=null;}if(current!=null)current.setTranslationX(0);target=-1;dx=0;factory.position(index,0);}
    void reload(boolean resetScroll){forget();reset();if(current!=null){scroll[index]=current.getScrollY();removeView(current);}if(resetScroll)Arrays.fill(scroll,0);mount();}
    private void dest(int to){if(target==to)return;if(other!=null){removeView(other);other=null;}target=to;if(to<0||to>4)return;other=factory.page(to);addView(other,new FrameLayout.LayoutParams(-1,-1));restore(other,to);}
    boolean visibleAt(View v,int rawX,int rawY){return v.getVisibility()==View.VISIBLE&&v.getGlobalVisibleRect(bounds)&&bounds.contains(rawX-origin[0],rawY-origin[1]);}
    boolean in(int x,int y){getRootView().getLocationOnScreen(origin);return isShown()&&visibleAt(this,x,y);}
    private HorizontalScrollView stripAt(View v,int rawX,int rawY){
        if(v==null||!visibleAt(v,rawX,rawY))return null;
        if(v instanceof HorizontalScrollView)return (HorizontalScrollView)v;
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=g.getChildCount()-1;i>=0;i--){HorizontalScrollView h=stripAt(g.getChildAt(i),rawX,rawY);if(h!=null)return h;}}return null;
    }
    static boolean stripOwns(HorizontalScrollView h,float dx){return h!=null&&h.canScrollHorizontally(dx<0?1:-1);}
    boolean edge(float x){View decor=a.getWindow().getDecorView();int[] l=new int[2];decor.getLocationOnScreen(l);float d=NgWidgets269.dp(a,32);return x<l[0]+d||x>l[0]+decor.getWidth()-d;}
    static boolean childOwns(Activity a,MotionEvent e){
        WeakReference<WatchStatsPager270> r=ACTIVE.get(a);WatchStatsPager270 p=r==null?null:r.get();if(p==null)return false;
        int act=e.getActionMasked();if(act==MotionEvent.ACTION_DOWN){p.outerCandidate=p.in((int)e.getRawX(),(int)e.getRawY())&&!p.edge(e.getRawX());p.hostStrip=p.outerCandidate?p.stripAt(p.current,(int)e.getRawX(),(int)e.getRawY()):null;p.hostX=e.getRawX();p.hostY=e.getRawY();p.hostOwner=0;return false;}
        if(!p.outerCandidate)return false;
        if(act==MotionEvent.ACTION_MOVE&&p.hostOwner==0){float x=e.getRawX()-p.hostX,y=e.getRawY()-p.hostY;int slop=ViewConfiguration.get(a).getScaledTouchSlop();
            if(Math.abs(y)>slop&&Math.abs(y)>=Math.abs(x))p.hostOwner=-1;
            else if(Math.abs(x)>slop&&Math.abs(x)>Math.abs(y)*1.35f){int i=p.index+(x<0?1:-1);p.hostOwner=stripOwns(p.hostStrip,x)||i>=0&&i<5?1:-1;if(p.hostOwner==1)TabPager233.destroy(a);}
        }
        boolean result=p.hostOwner==1;if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_CANCEL){p.outerCandidate=false;p.hostStrip=null;}return result;
    }
    protected void onAttachedToWindow(){super.onAttachedToWindow();ACTIVE.put(a,new WeakReference<>(this));}
    protected void onDetachedFromWindow(){WeakReference<WatchStatsPager270> p=ACTIVE.get(a);if(p!=null&&p.get()==this)ACTIVE.remove(a);forget();reset();super.onDetachedFromWindow();}
    private void drag(float distance){int w=getWidth();if(w<=0)return;
        float x=Math.max(-w,Math.min(w,distance));int i=index+(x<0?1:-1);if(x==0)i=target;
        if(i<0||i>=5){dest(-1);dx=x*.15f;current.setTranslationX(dx);factory.position(index,0);return;}
        dest(i);dx=x;current.setTranslationX(x);other.setTranslationX(x+(i>index?w:-w));factory.position(i,Math.min(1,Math.abs(x)/w));
    }
    void tap(int i){if(i<0||i>4||i==index)return;forget();reset();dest(i);dx=0;other.setTranslationX((i>index?1:-1)*getWidth());finish(true,0);}
    void finish(boolean complete,float speed){
        int w=getWidth(),to=target;final boolean commit=complete&&to>=0&&other!=null;
        float start=dx,end=commit?(to>index?-w:w):0;Runnable done=()->{if(commit){scroll[index]=current.getScrollY();removeView(current);current=other;other=null;index=to;current.setTranslationX(0);factory.selected(index);}reset();};
        if(w<=0||!ExpressiveMotion264.startEnabled(this)||Math.abs(start-end)<1){done.run();return;}
        settle=ValueAnimator.ofFloat(start,end);settle.setDuration(Math.max(100,Math.min(300,(int)(250*Math.abs(end-start)/w)/(Math.abs(speed)>w*3?2:1)+70)));
        settle.setInterpolator(ExpressiveMotion264.fastSpatial());settle.addUpdateListener(anim->{float x=(Float)anim.getAnimatedValue();current.setTranslationX(x);if(other!=null){other.setTranslationX(x+(to>index?w:-w));factory.position(to,Math.min(1,Math.abs(x)/w));}});
        settle.addListener(new AnimatorListenerAdapter(){public void onAnimationEnd(Animator anim){settle=null;done.run();}});settle.start();
    }
    // Dispatch-level ownership survives ScrollView disallowIntercept requests; vertical/taps always go to the child.
    public boolean dispatchTouchEvent(MotionEvent ev){int action=ev.getActionMasked();if(action==MotionEvent.ACTION_DOWN){forget();if(settle!=null)reset();armed=!edge(ev.getRawX());getRootView().getLocationOnScreen(origin);innerStrip=armed?stripAt(current,(int)ev.getRawX(),(int)ev.getRawY()):null;downX=ev.getX();downY=ev.getY();activePointer=ev.getPointerId(0);velocity=VelocityTracker.obtain();velocity.addMovement(ev);return super.dispatchTouchEvent(ev)||armed;}
        if(!armed)return super.dispatchTouchEvent(ev);if(velocity!=null)velocity.addMovement(ev);
        if(ev.getPointerCount()!=1||ev.getPointerId(0)!=activePointer||action==MotionEvent.ACTION_CANCEL){boolean was=claimed;if(was)finish(false,0);forget();return was||super.dispatchTouchEvent(ev);}
        float x=ev.getX()-downX,y=ev.getY()-downY;
        if(action==MotionEvent.ACTION_MOVE&&!claimed&&axis==0){int slop=ViewConfiguration.get(a).getScaledTouchSlop();if(Math.abs(y)>slop&&Math.abs(y)>=Math.abs(x))axis=-1;
            else if(Math.abs(x)>slop&&Math.abs(x)>1.35f*Math.abs(y)){if(stripOwns(innerStrip,x)){axis=-1;return super.dispatchTouchEvent(ev);}claimed=true;axis=1;MotionEvent cancel=MotionEvent.obtain(ev);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();}}
        if(claimed){if(action==MotionEvent.ACTION_MOVE)drag(x);else if(action==MotionEvent.ACTION_UP){velocity.computeCurrentVelocity(1000);float vx=velocity.getXVelocity(activePointer);boolean commit=Math.abs(dx)>getWidth()*.35f||Math.abs(dx)>ViewConfiguration.get(a).getScaledTouchSlop()*2&&vx*dx>0&&Math.abs(vx)>NgWidgets269.dp(a,540);finish(commit,vx);forget();}return true;}
        if(action==MotionEvent.ACTION_UP)forget();return super.dispatchTouchEvent(ev);
    }
}
