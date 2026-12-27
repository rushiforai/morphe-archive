package android.view;
import android.content.Context;import android.os.IBinder; import java.util.*;
public class View implements ViewParent,android.graphics.drawable.Drawable.Callback {
 public Context context; public int w=400,h=600,x=0,y=0,access=1, color, visibility=0;
 public IBinder window=new IBinder(){};public float ty;public IBinder getWindowToken(){return window;}public float getTranslationY(){return ty;}
 public int id=-1;public float z;public int zWrites;public int getId(){return id;}public float getZ(){if(android.os.Build.VERSION.SDK_INT<21)throw new AssertionError("API below 21");return z;}public void setZ(float x){if(android.os.Build.VERSION.SDK_INT<21)throw new AssertionError("API below 21");z=x;zWrites++;}
 public float alpha=1f;public float getAlpha(){return alpha;}public void setAlpha(float x){alpha=x;}public ViewPropertyAnimator anim=new ViewPropertyAnimator(this);public ViewPropertyAnimator animate(){return anim;}public void layout(int l,int t,int r,int b){x=l;y=t;w=r-l;h=b-t;}public boolean postOnAnimation(Runnable r){r.run();return true;}public java.util.List<Runnable> delayed=new java.util.ArrayList<>(); public long delayMs;public boolean rejectPost;public boolean postDelayed(Runnable r,long ms){if(rejectPost)return false;delayed.add(r);delayMs=ms;return true;}public boolean post(Runnable r){r.run();return true;}public boolean removeCallbacks(Runnable r){return delayed.remove(r);}
public static class MeasureSpec{public static final int EXACTLY=0x40000000;public static int makeMeasureSpec(int n,int mode){return n|mode;}} public void measure(int w,int h){} public ViewTreeObserver observer=new ViewTreeObserver();public ViewTreeObserver getViewTreeObserver(){return observer;}protected void onDraw(android.graphics.Canvas c){}
 public boolean attached=true, clickable=false, focusable=true;
 public static final int GONE=8, IMPORTANT_FOR_ACCESSIBILITY_YES=1, IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS=4, ACCESSIBILITY_LIVE_REGION_POLITE=1, ACCESSIBILITY_LIVE_REGION_NONE=0;
 public ViewParent parent;
 public ViewGroup.LayoutParams layout;
 public List<OnLayoutChangeListener> layoutObservers=new ArrayList<>();
 public List<OnAttachStateChangeListener> attachObservers=new ArrayList<>();
 public View(Context c){context=c;}
 public Context getContext(){return context;}
 public android.content.res.Resources resources=new android.content.res.Resources();public android.content.res.Resources getResources(){return resources;}
 public CharSequence description;public void setContentDescription(CharSequence x){description=x;}public CharSequence getContentDescription(){return description;}
 public static final int VISIBLE=0,INVISIBLE=4;
 public int windowVisibility;public void attach(){attached=true;for(var c:List.copyOf(attachObservers))c.onViewAttachedToWindow(this);}
 
 public ViewParent getParent(){return parent;}
 public boolean isAttachedToWindow(){return attached;}
 public boolean isShown(){return visibility==0&&(parent==null||!(parent instanceof View)||((View)parent).isShown());}
 public View findViewById(int wanted){if(id==wanted)return this;if(this instanceof ViewGroup)for(View c:((ViewGroup)this).children){View f=c.findViewById(wanted);if(f!=null)return f;}return null;}
 public int getWidth(){return w;} public int getHeight(){return h;}
 public int getVisibility(){return visibility;} public void setVisibility(int n){visibility=n;}
 public int getWindowVisibility(){return windowVisibility;}
 public void getLocationInWindow(int[] a){a[0]=x;a[1]=y+Math.round(ty);}
 public void getLocationOnScreen(int[] a){getLocationInWindow(a);}
 public int getImportantForAccessibility(){return access;}
 public void setImportantForAccessibility(int n){access=n;}
 public int liveRegion;public void setAccessibilityLiveRegion(int n){liveRegion=n;}
 public void setFocusable(boolean v){focusable=v;}
 public void setClickable(boolean v){clickable=v;}
 public void setBackgroundColor(int c){color=c;}
 public void setPadding(int a,int b,int c,int d){}
 public boolean onTouchEvent(MotionEvent x){return false;}
 public void addOnLayoutChangeListener(OnLayoutChangeListener c){layoutObservers.add(c);}
 public void removeOnLayoutChangeListener(OnLayoutChangeListener c){layoutObservers.remove(c);}
 public void addOnAttachStateChangeListener(OnAttachStateChangeListener c){attachObservers.add(c);}
 public void removeOnAttachStateChangeListener(OnAttachStateChangeListener c){attachObservers.remove(c);}
 public ViewGroup.LayoutParams getLayoutParams(){return layout;}
 public void setLayoutParams(ViewGroup.LayoutParams p){layout=p;}
 public void layoutChanged(){for(var c:List.copyOf(layoutObservers))c.onLayoutChange(this,x,y,x+w,y+h,0,0,0,0);}
 public void detach(){attached=false;for(var c:List.copyOf(attachObservers))c.onViewDetachedFromWindow(this);}
 public interface OnLayoutChangeListener{void onLayoutChange(View v,int a,int b,int c,int d,int e,int f,int g,int h);}
 public interface OnAttachStateChangeListener{ void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
}
