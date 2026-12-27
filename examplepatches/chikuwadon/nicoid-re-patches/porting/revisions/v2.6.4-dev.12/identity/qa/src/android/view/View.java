package android.view;
import android.content.Context;
import java.util.ArrayList;
public class View implements ViewParent {
    public static final int VISIBLE=0, GONE=8, IMPORTANT_FOR_ACCESSIBILITY_YES=1, IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS=4, ACCESSIBILITY_LIVE_REGION_POLITE=1;
    public ViewParent parent; public ViewGroup.LayoutParams lp;
    public int x,y,w,h,visibility=0,a11y,background,padding;
    public float translationY; public android.os.IBinder token; public boolean attached=true, focusable;
    public int visibilityChanges;
    public final ArrayList<OnLayoutChangeListener> layout=new ArrayList<>();
    public final ArrayList<OnAttachStateChangeListener> attach=new ArrayList<>();
    public View(Context c){}
    public ViewParent getParent(){return parent;}
    public int getWidth(){return w;} public int getHeight(){return h;}
    public void getLocationInWindow(int[] xy){xy[0]=x;xy[1]=y+Math.round(translationY);}
    public boolean isShown(){return visibility==0 && (parent==null || !(parent instanceof View) || ((View)parent).isShown());}
    public boolean isAttachedToWindow(){return attached;}
    public android.os.IBinder getWindowToken(){return token;}
    public float getTranslationY(){return translationY;}
    public void setVisibility(int v){visibility=v;visibilityChanges++;}
    public int getImportantForAccessibility(){return a11y;}
    public void setImportantForAccessibility(int x){a11y=x;}
    public void setAccessibilityLiveRegion(int x){}
    public void setFocusable(boolean x){focusable=x;}
    public void setBackgroundColor(int c){background=c;}
    public void setPadding(int l,int t,int r,int b){padding=l;}
    public void setLayoutParams(ViewGroup.LayoutParams p){lp=p;}
    public ViewGroup.LayoutParams getLayoutParams(){return lp;}
    public void addOnLayoutChangeListener(OnLayoutChangeListener l){layout.add(l);}
    public void removeOnLayoutChangeListener(OnLayoutChangeListener l){layout.remove(l);}
    public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){attach.add(l);}
    public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l){attach.remove(l);}
    public void change(){for(OnLayoutChangeListener l:new ArrayList<>(layout))l.onLayoutChange(this,x,y,x+w,y+h,0,0,0,0);}
    public void detached(){attached=false;for(OnAttachStateChangeListener l:new ArrayList<>(attach))l.onViewDetachedFromWindow(this);}
    public boolean onTouchEvent(MotionEvent e){return false;}
    public interface OnLayoutChangeListener{void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int orr,int ob);}
    public interface OnAttachStateChangeListener{void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
}
