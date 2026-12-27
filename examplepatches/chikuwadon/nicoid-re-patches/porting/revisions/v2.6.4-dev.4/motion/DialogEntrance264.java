package e.e.a;
import android.app.AlertDialog;
import android.app.Dialog;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
/** One pending traversal at most per dialog content, no posted polling or global references. */
final class DialogEntrance264 implements ViewTreeObserver.OnPreDrawListener,View.OnAttachStateChangeListener {
    static final int PENDING=0x7e026404;
    private final Dialog d;
    private final View content;
    private final boolean glass;
    private ViewTreeObserver observer;
    private boolean ended;
    private DialogEntrance264(Dialog d,View v,boolean glass){this.d=d;content=v;this.glass=glass;}
    static void start(Dialog d,boolean glass){
        if(!(d instanceof AlertDialog)||!d.isShowing()||!ExpressiveMotion264.systemEnabled())return;
        Window w=d.getWindow(); if(w==null||w.peekDecorView()==null)return;
        if(glass && w.getAttributes().windowAnimations!=0)return;
        View v=w.findViewById(android.R.id.content);
        if(v==null||v.getTag(0x7e023332)!=null||v.getTag(PENDING)!=null)return;
        if(v.isAttachedToWindow()){show(d,v,glass);return;}
        // Pre-draw before initial attach uses a floating observer which Android merges on attach.
        DialogEntrance264 p=new DialogEntrance264(d,v,glass);
        p.observer=v.getViewTreeObserver(); if(!p.observer.isAlive())return;
        v.setTag(PENDING,p);v.addOnAttachStateChangeListener(p);p.observer.addOnPreDrawListener(p);
    }
    private static void show(Dialog d,View v,boolean glass){
        Window w=d.getWindow();
        if(!d.isShowing()||w==null||w.peekDecorView()!=v.getRootView()||w.findViewById(android.R.id.content)!=v||!ExpressiveMotion264.enabled(v))return;
        if(glass && w.getAttributes().windowAnimations!=0)return;
        FlatUi191.dialog233(d);
        if(!glass)FlatUi191.dialogExit240(d);
    }
    private boolean clear(){
        if(ended)return false;ended=true;
        ViewTreeObserver current=content.getViewTreeObserver();
        if(observer!=null && observer.isAlive())observer.removeOnPreDrawListener(this);
        if(observer!=current && current.isAlive())current.removeOnPreDrawListener(this);
        observer=null;content.removeOnAttachStateChangeListener(this);
        if(content.getTag(PENDING)!=this)return false;
        content.setTag(PENDING,null);return true;
    }
    public boolean onPreDraw(){if(clear())show(d,content,glass);return true;}
    public void onViewAttachedToWindow(View v){}
    public void onViewDetachedFromWindow(View v){clear();}
}
