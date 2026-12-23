#!/usr/bin/env python3
"""Run Rumble's production Player gestures (RumbleGestures) on the JVM with small window doubles.

In landscape a vertical swipe on the right of the video changes the media volume and on the left the window's
brightness, and Rumble gets one cancel; taps, sideways drags, the edges, portrait, picture-in-picture, TalkBack, a
small player and a second finger are left to Rumble. The brightness goes back to the system's when the video leaves
the screen without a touch (every layout asks), also in the window of an activity that was made again.
"""
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run  # noqa: E402

DOUBLES = {
    'androidx/media3/ui/AspectRatioFrameLayout.java':
        'package androidx.media3.ui; public class AspectRatioFrameLayout extends android.view.ViewGroup {}',
    'android/content/res/Configuration.java': '''package android.content.res; public class Configuration {
        public static final int ORIENTATION_PORTRAIT=1,ORIENTATION_LANDSCAPE=2; public int orientation=ORIENTATION_LANDSCAPE; }''',
    'android/content/res/Resources.java': '''package android.content.res; public class Resources {
        public final Configuration configuration=new Configuration(); public Configuration getConfiguration(){return configuration;}
        public static Resources getSystem(){return new Resources();} public int getIdentifier(String n,String t,String p){return 0;}
        public int getInteger(int id){return 255;}
        public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();} }''',
    'android/app/Activity.java': '''package android.app; public class Activity extends android.content.ContextWrapper {
        public boolean pip; public final android.content.res.Resources resources=new android.content.res.Resources();
        public final android.view.Window window=new android.view.Window();
        public static final android.media.AudioManager audio=new android.media.AudioManager();
        public final android.view.accessibility.AccessibilityManager accessibility=new android.view.accessibility.AccessibilityManager();
        public boolean isInPictureInPictureMode(){return pip;} public android.view.Window getWindow(){return window;}
        @Override public android.content.res.Resources getResources(){return resources;}
        @Override public Object getSystemService(String s){return s.equals("audio")?audio:s.equals("accessibility")?accessibility:null;} }''',
    'android/view/Window.java': '''package android.view; public class Window {public final ViewGroup decor=new ViewGroup(); public int cancels;
        final WindowManager.LayoutParams attributes=new WindowManager.LayoutParams();
        public WindowManager.LayoutParams getAttributes(){return attributes;} public void setAttributes(WindowManager.LayoutParams p){}
        public View getDecorView(){return decor;}
        public boolean superDispatchTouchEvent(MotionEvent e){if(e.action==MotionEvent.ACTION_CANCEL)cancels++;return true;} }''',
    'android/view/ViewTreeObserver.java': '''package android.view; public class ViewTreeObserver {
        public interface OnGlobalLayoutListener {void onGlobalLayout();}
        public final java.util.List<OnGlobalLayoutListener> listeners=new java.util.ArrayList<>(); public boolean isAlive(){return true;}
        public void addOnGlobalLayoutListener(OnGlobalLayoutListener l){listeners.add(l);}
        public void removeOnGlobalLayoutListener(OnGlobalLayoutListener l){listeners.remove(l);}
        public void layout(){for(OnGlobalLayoutListener l:new java.util.ArrayList<>(listeners))l.onGlobalLayout();} }''',
    'android/view/View.java': '''package android.view; public class View implements ViewParent {
        public static final int VISIBLE=0,GONE=8,IMPORTANT_FOR_ACCESSIBILITY_NO=2;
        public int left,top,width,height,visibility; public ViewGroup parent; public final ViewTreeObserver observer=new ViewTreeObserver();
        public View at(int l,int t,int w,int h){left=l;top=t;width=w;height=h;return this;} public ViewTreeObserver getViewTreeObserver(){return observer;}
        public int getWidth(){return width;} public int getHeight(){return height;} public int getVisibility(){return visibility;} public void setVisibility(int v){visibility=v;}
        public boolean isShown(){return visibility==VISIBLE&&(parent==null||parent.isShown());} public ViewParent getParent(){return parent;}
        public void getLocationOnScreen(int[] xy){xy[0]=left;xy[1]=top;} public void getLocationInWindow(int[] xy){xy[0]=left;xy[1]=top;}
        public void setTranslationX(float x){} public void setTranslationY(float y){} public void setBackground(Object o){}
        public void setImportantForAccessibility(int i){} public void setPadding(int l,int t,int r,int b){} }''',
    'android/view/ViewGroup.java': '''package android.view; public class ViewGroup extends View {
        public static class LayoutParams {public static final int WRAP_CONTENT=-2;}
        public final java.util.List<View> children=new java.util.ArrayList<>(); public int getChildCount(){return children.size();}
        public View getChildAt(int i){return children.get(i);} public void addView(View v,Object p){children.add(v);v.parent=this;}
        public void removeView(View v){children.remove(v);v.parent=null;} }''',
    'android/view/MotionEvent.java': '''package android.view; public class MotionEvent {
        public static final int ACTION_DOWN=0,ACTION_UP=1,ACTION_MOVE=2,ACTION_CANCEL=3,ACTION_POINTER_DOWN=5;
        public int action,pointers=1; public final float x,y; public MotionEvent(int a,float x,float y){action=a;this.x=x;this.y=y;}
        public static MotionEvent obtain(MotionEvent e){return new MotionEvent(e.action,e.x,e.y);} public void setAction(int a){action=a;}
        public void recycle(){} public int getActionMasked(){return action;} public int getPointerCount(){return pointers;}
        public int getPointerId(int i){return 0;} public int findPointerIndex(int i){return 0;} public float getX(){return x;} public float getY(){return y;}
        public float getX(int i){return x;} public float getY(int i){return y;} public float getRawX(){return x;} public float getRawY(){return y;} }''',
    'android/media/AudioManager.java': '''package android.media; public class AudioManager {public static final int STREAM_MUSIC=3; public int volume=5;
        public int getStreamVolume(int i){return volume;} public int getStreamMaxVolume(int i){return 15;} public void setStreamVolume(int s,int v,int f){volume=v;} }''',
    'android/view/accessibility/AccessibilityManager.java': '''package android.view.accessibility; public class AccessibilityManager {
        public boolean talkBack; public boolean isTouchExplorationEnabled(){return talkBack;} }''',
    'android/widget/TextView.java': '''package android.widget; public class TextView extends android.view.View {public String text;
        public TextView(android.content.Context c){} public void setTextColor(int c){} public void setTextSize(int s){} public void setText(String s){text=s;} }''',
    # Its package's dispatch isn't public.
    'io/github/jordanwoodson/extension/shared/rumble/Caller.java': '''package io.github.jordanwoodson.extension.shared.rumble; public class Caller {
        public static boolean touch(android.app.Activity a,android.view.MotionEvent e){return RumbleGestures.dispatch(a,e);} }''',
}

PROBE = r'''
import android.app.Activity;
import android.content.res.Configuration;
import android.view.*;
import io.github.jordanwoodson.extension.shared.rumble.Caller;
import io.github.jordanwoodson.extension.shared.settings.Settings;
public class RumbleGesturesProbe {
  static int checks;
  static void check(boolean b,String m){if(!b)throw new AssertionError(m);checks++;}
  static Activity activity; static View frame;
  /** A 1600x720 landscape window with the video in the middle of it. */
  static void window(){
    activity=new Activity(); activity.window.decor.at(0,0,1600,720);
    frame=new androidx.media3.ui.AspectRatioFrameLayout().at(160,0,1280,720); activity.window.decor.addView(frame,null); Activity.audio.volume=5;
  }
  static boolean send(int action,float x,float y){return Caller.touch(activity,new MotionEvent(action,x,y));}
  /** Down, four moves and up: how many of the six events the gesture took. */
  static int drag(float x,float y,float dx,float dy){
    int taken=send(MotionEvent.ACTION_DOWN,x,y)?1:0;
    for(int i=1;i<=4;i++)if(send(MotionEvent.ACTION_MOVE,x+dx*i/4,y+dy*i/4))taken++;
    if(send(MotionEvent.ACTION_UP,x+dx,y+dy))taken++; return taken;}
  static float brightness(){return activity.window.getAttributes().screenBrightness;}
  static boolean untouched(){return Activity.audio.volume==5&&brightness()<0&&activity.window.cancels==0;}

  public static void main(String[] a){
    window(); check(drag(1200,400,0,-240)==0&&untouched(),"unregistered: a swipe was taken");
    Settings.values.put("player_gestures","false"); check(drag(1200,400,0,-240)==0&&drag(300,400,0,-240)==0&&untouched(),"off: a swipe was taken");
    Settings.values.put("player_gestures","true");
    check(drag(1200,400,0,-240)==5&&Activity.audio.volume>5&&brightness()<0&&activity.window.cancels==1,"right: volume "+Activity.audio.volume);
    window(); check(drag(1200,300,0,240)==5&&Activity.audio.volume<5,"right, down: volume "+Activity.audio.volume);
    window(); check(drag(300,500,0,-240)==5&&brightness()>0.5f&&Activity.audio.volume==5&&activity.window.cancels==1,"left: brightness "+brightness());

    String[] what={"a tap","a sideways drag","the middle","the top edge","the bottom edge"};
    float[][] drags={{1200,400,0,0},{1200,400,-300,-40},{800,400,0,-240},{1200,10,0,240},{1200,715,0,-240}};
    for(int i=0;i<drags.length;i++){window(); float[] d=drags[i]; check(drag(d[0],d[1],d[2],d[3])==0&&untouched(),what[i]+" was taken");}
    window(); activity.resources.configuration.orientation=Configuration.ORIENTATION_PORTRAIT; check(drag(1200,400,0,-240)==0&&untouched(),"portrait");
    window(); activity.pip=true; check(drag(1200,400,0,-240)==0&&untouched(),"picture-in-picture");
    window(); activity.accessibility.talkBack=true; check(drag(1200,400,0,-240)==0&&untouched(),"TalkBack");
    window(); frame.at(1000,400,400,225); check(drag(1300,500,0,-90)==0&&untouched(),"a small player");
    window(); send(MotionEvent.ACTION_DOWN,1200,400); send(MotionEvent.ACTION_MOVE,1200,300);
    check(send(MotionEvent.ACTION_POINTER_DOWN,1200,300)&&!send(MotionEvent.ACTION_MOVE,1200,100),"a second finger must end the swipe");

    // The video leaves without a touch: the next layout hands the brightness back, once.
    window(); drag(300,500,0,-240); check(activity.window.decor.observer.listeners.size()==1,"one watcher: "+activity.window.decor.observer.listeners.size());
    activity.window.decor.observer.layout(); check(brightness()>0,"a layout with the video still there");
    frame.visibility=View.GONE; activity.window.decor.observer.layout();
    check(brightness()<0&&activity.window.decor.observer.listeners.isEmpty(),"the video left and the brightness stayed: "+brightness());
    window(); drag(300,500,0,-240); activity.resources.configuration.orientation=Configuration.ORIENTATION_PORTRAIT; activity.window.decor.observer.layout();
    check(brightness()<0,"back in portrait the brightness stayed");

    // The activity is made again (dark mode) while a swipe's brightness is set, and swiped in again.
    window(); drag(300,500,0,-240); Activity old=activity; window(); drag(300,500,0,-240);
    check(old.window.decor.observer.listeners.isEmpty()&&activity.window.decor.observer.listeners.size()==1,"the new window isn't watched");
    frame.visibility=View.GONE; activity.window.decor.observer.layout(); check(brightness()<0,"the new window kept its brightness: "+brightness());
    System.out.println("PASS: Rumble player gestures "+checks+" checks");
  }
}
'''

if __name__ == '__main__':
    run('RumbleGesturesProbe', ['ScreenBrightness.java', 'rumble/RumbleGestures.java'], PROBE, extra=DOUBLES)
