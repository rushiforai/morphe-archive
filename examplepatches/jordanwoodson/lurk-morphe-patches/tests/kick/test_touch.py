#!/usr/bin/env python3
"""Run Kick's production player touch handling (KickTouch) on the JVM with a small window double.

Usage: python3 tests/kick/test_touch.py
Requires the configured JDK; no APK, Android SDK or device. The probe builds a window with a player view (an
instance of the class the patch hands KickTouch) next to a chat column, sends the touch events MainActivity's
dispatchTouchEvent would, and checks which ones KickTouch takes.

Player gestures: off and unregistered take nothing; in landscape a vertical swipe on the right changes the media
volume and on the left the window's brightness, the app gets one cancel, and the brightness goes back to the
system's at the next touch in portrait; the middle of the video, its top and bottom edges, portrait,
picture-in-picture, TalkBack, a sideways drag, a small player, a hidden player and a touch beside the player are
left to Kick; a second finger ends a swipe.

Refresh stream: KickTouch's four patch-time bridges (reload, duration, position, seek) are swapped for recorders,
as the patch swaps them for calls into Kick's player view. A touch held still on the video for the long-press
timeout reloads once, in either orientation, and the app gets one cancel; moving past the touch slop, lifting
early, a second finger, the switch off or no stream to reload leave the touch to Kick; a video seeks back to where
it was, a live stream doesn't; swipes still work with both switches on.

Hold for 2x speed: the same long press while a recording plays sets 2x, with one cancel for Kick and a label for as
long as the finger is down; lifting it, a cancel or a new touch puts the speed back. It goes before Refresh stream,
which keeps the long press on live streams and paused videos; either works without the other.

Kick's mini player is the same view under a parent that is scaled down: a touch beside what is drawn, or on it, is
Kick's, and it doesn't keep a brightness set by a swipe. A parent that is scaled up (pinch to zoom) changes nothing.
What starts while another of Kick's screens (a sheet) is open over the player's is Kick's too.
"""
import re
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from host_java import run  # noqa: E402
import test_speed  # noqa: E402

KICK_TOUCH = (Path(__file__).resolve().parents[2] /
              'extensions/shared/src/main/java/io/github/jordanwoodson/extension/shared/kick/KickTouch.java').read_text()
BRIDGES = {
    'address': 'return bridge.Bridge.address;',
    'askForAddress': 'bridge.Bridge.asked = String.valueOf(event);',
    'reload': 'return bridge.Bridge.reload(view);',
    'duration': 'return bridge.Bridge.duration;',
    'position': 'return bridge.Bridge.position;',
    'seek': 'bridge.Bridge.seek(view, seconds);',
}

# KickSpeed's bridges, over one recording or live stream.
SPEED_BRIDGES = {
    'videoPlayer': 'return view;',
    'id': 'return null;',
    'live': 'return bridge.Bridge.live;',
    'playing': 'return bridge.Bridge.playing;',
    'speed': 'return bridge.Bridge.speed;',
    'setSpeed': 'bridge.Bridge.speed = speed;',
}


def bridged():
    """KickTouch with each empty bridge stub's body replaced, as the patch replaces them."""
    source = KICK_TOUCH
    for name, body in BRIDGES.items():
        pattern = re.compile(r'(private static [\w.]+ ' + name + r'\([^)]*\) \{)[^}]*(\})')
        source, count = pattern.subn(lambda m: m.group(1) + ' ' + body + ' ' + m.group(2), source)
        assert count == 1, f'expected one {name} stub in KickTouch'
    return source


DOUBLES = {
    'bridge/Bridge.java': '''package bridge; public class Bridge {
        public static boolean stream=true; public static int reloads; public static Object duration; public static int position;
        public static double seeked=-1; public static boolean live,playing; public static float speed;
        public static String address,asked;
        public static boolean reload(Object view){if(stream)reloads++;return stream;}
        public static void seek(Object view,double s){seeked=s;}
        public static void reset(){stream=true;reloads=0;duration=null;position=0;seeked=-1;live=false;playing=true;speed=1;address=null;asked=null;} }''',
    'android/util/Base64.java': '''package android.util; public class Base64 {public static final int URL_SAFE=8;
        public static byte[] decode(String s,int f){if(f!=URL_SAFE)throw new AssertionError(); return java.util.Base64.getUrlDecoder().decode(s);} }''',
    'android/view/ViewConfiguration.java': '''package android.view; public class ViewConfiguration {
        public static ViewConfiguration get(android.content.Context c){return new ViewConfiguration();}
        public static int getLongPressTimeout(){return 400;}
        public int getScaledTouchSlop(){return 8;} }''',

    'android/content/res/Configuration.java': '''package android.content.res; public class Configuration {
        public static final int ORIENTATION_PORTRAIT=1,ORIENTATION_LANDSCAPE=2; public int orientation=ORIENTATION_PORTRAIT; }''',
    'android/content/res/Resources.java': '''package android.content.res; public class Resources {
        public final Configuration configuration=new Configuration();
        public Configuration getConfiguration(){return configuration;}
        /** The top of the system brightness setting's range, as config_screenBrightnessSettingMaximum. */
        public static int brightnessMaximum=255;
        public static Resources getSystem(){return new Resources();}
        public int getIdentifier(String name,String type,String pkg){return name.equals("config_screenBrightnessSettingMaximum")?7:0;}
        public int getInteger(int id){return brightnessMaximum;}
        public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();} }''',
    'android/app/Activity.java': '''package android.app; public class Activity extends android.content.ContextWrapper {
        public boolean pip; public final android.content.res.Resources resources=new android.content.res.Resources();
        public final android.view.Window window=new android.view.Window();
        public final android.media.AudioManager audio=new android.media.AudioManager();
        public final android.view.accessibility.AccessibilityManager accessibility=new android.view.accessibility.AccessibilityManager();
        public boolean isInPictureInPictureMode(){return pip;} public android.view.Window getWindow(){return window;}
        @Override public android.content.res.Resources getResources(){return resources;}
        @Override public Object getSystemService(String s){return s.equals("audio")?audio:s.equals("accessibility")?accessibility:null;} }''',
    'android/view/Window.java': '''package android.view; public class Window {
        public final ViewGroup decor=new ViewGroup(); public int cancels;
        public WindowManager.LayoutParams attributes=new WindowManager.LayoutParams();
        public WindowManager.LayoutParams getAttributes(){return attributes;}
        public void setAttributes(WindowManager.LayoutParams p){attributes=p;} public View getDecorView(){return decor;}
        public boolean superDispatchTouchEvent(MotionEvent e){if(e.action==MotionEvent.ACTION_CANCEL)cancels++;return true;} }''',
    'android/view/View.java': '''package android.view; public class View implements ViewParent {
        public static final int VISIBLE=0,GONE=8,IMPORTANT_FOR_ACCESSIBILITY_NO=2;
        public int left,top,width,height,visibility; public ViewGroup parent; public int haptics; public float scaleX=1,scaleY=1,translationY;
        public void setTranslationY(float y){translationY=y;}
        public float getScaleX(){return scaleX;} public float getScaleY(){return scaleY;}
        public View at(int l,int t,int w,int h){left=l;top=t;width=w;height=h;return this;}
        public int getWidth(){return width;} public int getHeight(){return height;}
        public int getVisibility(){return visibility;} public void setVisibility(int i){visibility=i;}
        public boolean isShown(){return visibility==VISIBLE&&(parent==null||parent.isShown());}
        public ViewParent getParent(){return parent;} public void getLocationOnScreen(int[] xy){xy[0]=left;xy[1]=top;}
        public boolean performHapticFeedback(int i){haptics++;return true;}
        public void setBackground(Object o){} public void setImportantForAccessibility(int i){}
        public void setPadding(int l,int t,int r,int b){} }''',
    'android/view/ViewGroup.java': '''package android.view; public class ViewGroup extends View {
        public static class LayoutParams {public static final int WRAP_CONTENT=-2;}
        public final java.util.List<View> children=new java.util.ArrayList<>();
        public int getChildCount(){return children.size();} public View getChildAt(int i){return children.get(i);}
        public void addView(View v,Object p){children.add(v);v.parent=this;} public void add(View v){addView(v,null);}
        public void removeView(View v){children.remove(v);v.parent=null;} }''',
    'com/swmansion/rnscreens/ScreenStack.java': '''package com.swmansion.rnscreens;
        public class ScreenStack extends android.view.ViewGroup {}''',
    'android/view/MotionEvent.java': '''package android.view; public class MotionEvent {
        public static final int ACTION_DOWN=0,ACTION_UP=1,ACTION_MOVE=2,ACTION_CANCEL=3,ACTION_POINTER_DOWN=5,ACTION_POINTER_UP=6;
        public int action,pointers=1; public float x,y; public long downTime;
        public MotionEvent(int action,float x,float y){this.action=action;this.x=x;this.y=y;}
        public static MotionEvent obtain(MotionEvent e){MotionEvent c=new MotionEvent(e.action,e.x,e.y);c.pointers=e.pointers;return c;}
        public static MotionEvent obtain(long down,long time,int action,float x,float y,int meta){
          MotionEvent c=new MotionEvent(action,x,y);c.downTime=down;return c;}
        public void setAction(int a){action=a;} public void recycle(){}
        public int getActionMasked(){return action;} public int getPointerCount(){return pointers;}
        public int getPointerId(int i){return 0;} public int findPointerIndex(int i){return 0;}
        public long getDownTime(){return downTime;} public float getX(){return x;} public float getY(){return y;}
        public float getX(int i){return x;} public float getY(int i){return y;}
        public float getRawX(){return x;} public float getRawY(){return y;} }''',
    'android/media/AudioManager.java': '''package android.media; public class AudioManager {
        public static final int STREAM_MUSIC=3; public int volume=5;
        public int getStreamVolume(int i){return volume;} public int getStreamMaxVolume(int i){return 15;}
        public void setStreamVolume(int s,int v,int f){volume=v;} }''',
    'android/view/accessibility/AccessibilityManager.java': '''package android.view.accessibility;
        public class AccessibilityManager {public boolean talkBack; public boolean isTouchExplorationEnabled(){return talkBack;} }''',
    'android/widget/TextView.java': '''package android.widget; public class TextView extends android.view.View {
        public String text; public TextView(android.content.Context c){} public void setTextColor(int c){}
        public void setTextSize(int s){} public void setText(String s){text=s;} }''',
}

PROBE = r'''
import android.app.Activity;
import android.content.res.Configuration;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import io.github.jordanwoodson.extension.shared.kick.KickTouch;
import io.github.jordanwoodson.extension.shared.settings.Settings;

public class KickTouchProbe {
  /** Stands for KickIvsPlayerV2View, the class the patch passes to KickTouch. */
  static class PlayerView extends ViewGroup {}
  static int failures;
  static void check(boolean ok,String what){System.out.println((ok?"ok  ":"FAIL ")+what);if(!ok)failures++;}

  static Activity activity; static PlayerView player; static com.swmansion.rnscreens.ScreenStack screens;
  /** A 1600x720 landscape window: the player in the left two thirds, the chat column beside it. */
  static void window(){
    activity=new Activity(); activity.resources.configuration.orientation=Configuration.ORIENTATION_LANDSCAPE;
    activity.window.decor.at(0,0,1600,720);
    screens=new com.swmansion.rnscreens.ScreenStack(); screens.at(0,0,1600,720); activity.window.decor.add(screens);
    ViewGroup home=new ViewGroup(); home.at(0,0,1600,720); screens.add(home);
    ViewGroup screen=new ViewGroup(); screen.at(0,0,1600,720); screens.add(screen);
    player=new PlayerView(); player.at(0,0,1066,720); screen.add(player);
    View chat=new View(); chat.at(1066,0,534,720); screen.add(chat);
  }
  static boolean send(int action,float x,float y){return KickTouch.dispatch(activity,new MotionEvent(action,x,y),PlayerView.class);}
  /** Down at (x, y), then moves by (dx, dy) in four steps and up; returns how many events KickTouch took. */
  static int drag(float x,float y,float dx,float dy){
    int taken=send(MotionEvent.ACTION_DOWN,x,y)?1:0;
    for(int i=1;i<=4;i++)if(send(MotionEvent.ACTION_MOVE,x+dx*i/4,y+dy*i/4))taken++;
    if(send(MotionEvent.ACTION_UP,x+dx,y+dy))taken++;
    return taken;
  }
  static void resetMaximum(){
    try{java.lang.reflect.Field f=io.github.jordanwoodson.extension.shared.ScreenBrightness.class.getDeclaredField("maximum");f.setAccessible(true);f.setInt(null,0);}
    catch(ReflectiveOperationException e){throw new AssertionError(e);}
  }
  static boolean untouched(){return activity.audio.volume==5&&activity.window.attributes.screenBrightness<0&&activity.window.cancels==0;}

  public static void main(String[] a){
    gestures();
    refresh();
    expiredAddress();
    miniPlayer();
    sheet();
    holdSpeed();
    if(failures>0){System.out.println("FAIL: "+failures+" check(s)");System.exit(1);}
    System.out.println("PASS: Kick player touch");
  }

  static void gestures(){
    window(); Settings.values.clear();
    check(drag(900,400,0,-240)==0&&untouched(),"unregistered: a swipe on the right is Kick's");
    Settings.values.put("player_gestures","false");
    check(drag(900,400,0,-240)==0&&drag(100,400,0,-240)==0&&untouched(),"off: swipes on both sides are Kick's");

    Settings.values.put("player_gestures","true");
    window();
    check(!send(MotionEvent.ACTION_DOWN,900,400),"on: the touch down still reaches Kick");
    check(!send(MotionEvent.ACTION_MOVE,900,396)&&activity.window.cancels==0,"a move inside the touch slop is Kick's");
    check(send(MotionEvent.ACTION_MOVE,900,340)&&activity.window.cancels==1,"past the slop it becomes a swipe and Kick gets one cancel");
    // A third of the player's height from where the swipe was claimed: a third of the 15 volume steps.
    check(send(MotionEvent.ACTION_MOVE,900,100)&&activity.audio.volume==10&&activity.window.cancels==1,"up on the right raises the media volume: "+activity.audio.volume);
    check(send(MotionEvent.ACTION_MOVE,900,580)&&activity.audio.volume==0,"down lowers it, not below zero: "+activity.audio.volume);
    check(send(MotionEvent.ACTION_UP,900,580),"the swipe's end is taken too");
    check(activity.window.attributes.screenBrightness<0,"the right side leaves the brightness alone");
    check(!send(MotionEvent.ACTION_DOWN,900,400)&&!send(MotionEvent.ACTION_UP,900,400),"a tap afterwards is Kick's");

    window();
    check(drag(100,500,0,-360)==5,"a swipe on the left is taken after the touch down");
    float brightness=activity.window.attributes.screenBrightness;
    // From the system's 128 of 255, up by the 270 of 720 px moved after the swipe was claimed.
    check(brightness>0.87f&&brightness<0.885f&&activity.audio.volume==5,"up on the left raises the window's brightness: "+brightness);
    activity.resources.configuration.orientation=Configuration.ORIENTATION_PORTRAIT;
    send(MotionEvent.ACTION_DOWN,100,500); send(MotionEvent.ACTION_UP,100,500);
    check(activity.window.attributes.screenBrightness<0,"back in portrait the next touch hands brightness back to the system");

    // A device that stays in landscape (a tablet, a phone locked to it): the override lasts while the player is
    // on screen and ends with the first touch after it left, instead of staying on the app's window for good.
    window();
    check(drag(100,500,0,-360)==5&&activity.window.attributes.screenBrightness>0,"a brightness swipe in landscape");
    send(MotionEvent.ACTION_DOWN,1300,400); send(MotionEvent.ACTION_UP,1300,400);
    check(activity.window.attributes.screenBrightness>0,"a touch beside the player keeps the brightness while it is shown");
    send(MotionEvent.ACTION_DOWN,100,60); send(MotionEvent.ACTION_UP,100,60);
    check(activity.window.attributes.screenBrightness>0,"and so does a touch on the player's edge");
    player.at(1200,400,400,225);
    send(MotionEvent.ACTION_DOWN,300,300); send(MotionEvent.ACTION_UP,300,300);
    check(activity.window.attributes.screenBrightness<0,"a player shrunk to a corner: the next touch hands brightness back");
    window();
    check(drag(100,500,0,-360)==5&&activity.window.attributes.screenBrightness>0,"a brightness swipe again");
    ((ViewGroup)player.parent).removeView(player);
    send(MotionEvent.ACTION_DOWN,300,300); send(MotionEvent.ACTION_UP,300,300);
    check(activity.window.attributes.screenBrightness<0,"still in landscape with the player gone: the next touch hands brightness back");

    // A manufacturer's larger brightness range (the setting runs to 4095, half of it here would read as 8 of
    // 255ths): the swipe starts from the real share, so it can also go down.
    window(); android.content.res.Resources.brightnessMaximum=4095; android.provider.Settings.System.value=2048;
    resetMaximum();
    check(drag(100,300,0,180)==5,"a swipe down on the left");
    brightness=activity.window.attributes.screenBrightness;
    check(brightness>0.30f&&brightness<0.33f,"from half of a 4095 range, down by 135 of 720 px: "+brightness);
    android.content.res.Resources.brightnessMaximum=255; android.provider.Settings.System.value=128; resetMaximum();

    window();
    check(drag(533,400,0,-240)==0&&untouched(),"the middle of the video keeps Kick's own swipes");
    check(drag(900,60,0,300)==0&&untouched(),"the top edge is Kick's");
    check(drag(900,650,0,-300)==0&&untouched(),"the bottom edge (seek bar) is Kick's");
    check(drag(1300,400,0,-240)==0&&untouched(),"a swipe on the chat column is Kick's");
    check(drag(900,400,-300,-40)==0&&untouched(),"a sideways drag is Kick's");
    send(MotionEvent.ACTION_DOWN,900,400); send(MotionEvent.ACTION_MOVE,860,400);
    check(!send(MotionEvent.ACTION_MOVE,860,200)&&untouched(),"turning upwards after a sideways start stays Kick's");
    send(MotionEvent.ACTION_UP,860,200);

    window(); activity.resources.configuration.orientation=Configuration.ORIENTATION_PORTRAIT;
    check(drag(900,400,0,-240)==0&&untouched(),"portrait: nothing is taken");
    window(); activity.pip=true;
    check(drag(900,400,0,-240)==0&&untouched(),"picture-in-picture: nothing is taken");
    window(); activity.accessibility.talkBack=true;
    check(drag(900,400,0,-240)==0&&untouched(),"TalkBack: nothing is taken");
    window(); player.at(0,0,700,400);
    check(drag(600,200,0,-120)==0&&untouched(),"a player under half the window wide: nothing is taken");
    window(); player.visibility=View.GONE;
    check(drag(900,400,0,-240)==0&&untouched(),"a hidden player: nothing is taken");
    window(); MotionEvent two=new MotionEvent(MotionEvent.ACTION_DOWN,900,400); two.pointers=2;
    check(!KickTouch.dispatch(activity,two,PlayerView.class)&&!send(MotionEvent.ACTION_MOVE,900,200)&&untouched(),"two fingers down: nothing is taken");

    window();
    send(MotionEvent.ACTION_DOWN,900,400); send(MotionEvent.ACTION_MOVE,900,300);
    check(send(MotionEvent.ACTION_POINTER_DOWN,900,300),"a second finger ends a swipe");
    int volume=activity.audio.volume;
    check(!send(MotionEvent.ACTION_MOVE,900,100)&&activity.audio.volume==volume,"and the rest of that touch is Kick's");
    check(!KickTouch.dispatch(null,new MotionEvent(0,0,0),PlayerView.class)&&!KickTouch.dispatch(activity,null,PlayerView.class)
        &&!KickTouch.dispatch(activity,new MotionEvent(0,900,400),null),"missing arguments take nothing");
  }
  /** Kick's mini player: a parent scales the player to 65% and moves it, without a new size for the view itself. */
  static void shrink(int left,int top,float scale){
    player.at(left,top,player.width,player.height); player.parent.scaleX=player.parent.scaleY=scale;
  }
  static void hold(float x,float y){
    send(MotionEvent.ACTION_DOWN,x,y); android.os.Handler.advance(500); send(MotionEvent.ACTION_UP,x,y);
  }
  static void miniPlayer(){
    Settings.values.clear(); Settings.values.put("refresh_stream","true"); bridge.Bridge.reset(); window();
    // Portrait, a 1000x562 player drawn at 650x365 in the top left corner.
    activity.resources.configuration.orientation=Configuration.ORIENTATION_PORTRAIT;
    activity.window.decor.at(0,0,1000,2000); player.at(0,0,1000,562); shrink(16,900,0.65f);
    hold(800,1100);
    check(bridge.Bridge.reloads==0&&activity.window.cancels==0,"a hold beside the mini player is Kick's");
    hold(300,1080);
    check(bridge.Bridge.reloads==0&&activity.window.cancels==0,"and so is a hold on it");
    shrink(0,0,1); hold(800,300);
    check(bridge.Bridge.reloads==1,"back at full size a hold refreshes");
    shrink(-250,0,1.5f); hold(800,300);
    check(bridge.Bridge.reloads==2,"and so does one on a video zoomed in with two fingers");

    Settings.values.put("player_gestures","true"); window(); bridge.Bridge.reset();
    check(drag(100,500,0,-360)==5&&activity.window.attributes.screenBrightness>0,"a brightness swipe before shrinking the player");
    player.at(0,0,1600,720); shrink(540,300,0.65f);
    check(drag(650,600,0,-200)==0&&activity.window.attributes.screenBrightness<0,"on the mini player: no swipe, and the brightness goes back");
  }

  /** An address as Kick's live ones are: a token whose second part ends it [seconds] from now. */
  static String ending(long seconds){
    java.util.Base64.Encoder encoder=java.util.Base64.getUrlEncoder().withoutPadding();
    String claims="{\"aws:channel-arn\":\"arn:x\",\"exp\":"+(System.currentTimeMillis()/1000+seconds)+"}";
    return "https://x.playback.live-video.net/api/video/v1/y.m3u8?token="+encoder.encodeToString("{}".getBytes())+"."
        +encoder.encodeToString(claims.getBytes())+".c2ln&keyframeInterval=2";
  }
  static void expiredAddress(){
    Settings.values.clear(); Settings.values.put("refresh_stream","true"); bridge.Bridge.reset(); window();
    bridge.Bridge.address=ending(400); hold(500,400);
    check(bridge.Bridge.reloads==1&&bridge.Bridge.asked==null,"an address that is still good is loaded again");
    window(); bridge.Bridge.address=ending(-60);
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500);
    check(bridge.Bridge.reloads==1&&"{reason=expired}".equals(bridge.Bridge.asked),"for one that has expired Kick is asked: "+bridge.Bridge.asked);
    check("Refreshing stream".equals(indicator())&&activity.window.cancels==1,"with the same label and cancel");
    send(MotionEvent.ACTION_UP,500,400);
    bridge.Bridge.asked=null; bridge.Bridge.address=ending(5); hold(500,400);
    check(bridge.Bridge.asked!=null,"also for one that is about to");
    for(String other:new String[]{null,"","https://x/vod.m3u8","https://x/y.m3u8?token=","https://x/y.m3u8?token=a.%%%.b","https://x/y.m3u8?token=e30.e30.e30"}){
      bridge.Bridge.reset(); bridge.Bridge.address=other; hold(500,400);
      check(bridge.Bridge.reloads==1&&bridge.Bridge.asked==null,"no end in the address, it is loaded again: "+other);
    }
  }

  /** Kick's settings sheet in landscape: another screen in the same stack, over the player's. */
  static void sheet(){
    Settings.values.clear(); Settings.values.put("refresh_stream","true"); Settings.values.put("player_gestures","true");
    bridge.Bridge.reset(); window();
    ViewGroup sheet=new ViewGroup(); sheet.at(0,0,1600,720); screens.add(sheet);
    hold(500,400);
    check(bridge.Bridge.reloads==0&&activity.window.cancels==0,"a hold on a sheet over the video is Kick's");
    check(drag(900,400,0,-240)==0&&untouched(),"and so is scrolling it");
    sheet.visibility=View.GONE; hold(500,400);
    check(bridge.Bridge.reloads==1,"a screen that is hidden covers nothing");
    screens.removeView(sheet); hold(500,400);
    check(bridge.Bridge.reloads==2&&drag(900,400,0,-240)>0,"with the sheet closed both work again");
  }

  static void holdSpeed(){
    Settings.values.clear(); Settings.values.put("hold_speed","true"); Settings.values.put("refresh_stream","true");
    bridge.Bridge.reset(); window(); activity.resources.configuration.orientation=Configuration.ORIENTATION_PORTRAIT;
    check(!send(MotionEvent.ACTION_DOWN,500,400),"hold: the touch down still reaches Kick");
    android.os.Handler.advance(500);
    check(bridge.Bridge.speed==2&&bridge.Bridge.reloads==0,"held on a playing video: 2x, no refresh");
    check(activity.window.cancels==1&&player.haptics==1&&"2x speed".equals(indicator()),"one cancel for Kick, a haptic tick and a label");
    android.os.Handler.advance(5000);
    check(bridge.Bridge.speed==2&&indicator()!=null,"it lasts as long as the finger is down");
    check(send(MotionEvent.ACTION_MOVE,600,500)&&bridge.Bridge.speed==2,"also when the finger moves");
    MotionEvent second=new MotionEvent(MotionEvent.ACTION_POINTER_DOWN,500,400);
    check(KickTouch.dispatch(activity,second,PlayerView.class)&&bridge.Bridge.speed==2,"or a second one comes");
    check(send(MotionEvent.ACTION_UP,600,500),"the finger's end is Lurk's"); android.os.Handler.advance(0);
    check(bridge.Bridge.speed==1&&indicator()==null,"lifting it: the earlier speed, no label");
    bridge.Bridge.speed=1.25f;
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500);
    check(bridge.Bridge.speed==2,"from 1.25x too"); send(MotionEvent.ACTION_CANCEL,500,400); android.os.Handler.advance(0);
    check(bridge.Bridge.speed==1.25f,"a cancel ends it as well: "+bridge.Bridge.speed);
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500);
    send(MotionEvent.ACTION_DOWN,1300,400); android.os.Handler.advance(0);
    check(bridge.Bridge.speed==1.25f&&indicator()==null,"and so does a new touch after an end that never came");
    send(MotionEvent.ACTION_UP,1300,400);

    bridge.Bridge.reset(); bridge.Bridge.live=true; hold(500,400);
    check(bridge.Bridge.speed==1&&bridge.Bridge.reloads==1,"a live stream refreshes instead");
    bridge.Bridge.reset(); bridge.Bridge.playing=false; hold(500,400);
    check(bridge.Bridge.speed==1&&bridge.Bridge.reloads==1,"and so does a paused video");
    window(); bridge.Bridge.reset(); bridge.Bridge.speed=2; hold(500,400);
    check(bridge.Bridge.speed==2&&bridge.Bridge.reloads==0&&activity.window.cancels==0,"a video at 2x already: the touch stays Kick's");

    Settings.values.put("refresh_stream","false"); window(); bridge.Bridge.reset();
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500);
    check(bridge.Bridge.speed==2,"without Refresh stream the hold works too");
    send(MotionEvent.ACTION_UP,500,400); android.os.Handler.advance(0);
    window(); bridge.Bridge.reset(); bridge.Bridge.live=true; hold(500,400);
    check(bridge.Bridge.speed==1&&bridge.Bridge.reloads==0&&activity.window.cancels==0,"and a live stream's touch is Kick's");
    Settings.values.put("hold_speed","false"); window(); bridge.Bridge.reset(); hold(500,400);
    check(bridge.Bridge.speed==1&&activity.window.cancels==0,"off: nothing");
  }

  static String indicator(){
    for(View v:activity.window.decor.children)if(v instanceof android.widget.TextView)return ((android.widget.TextView)v).text;
    return null;
  }

  static void refresh(){
    Settings.values.clear(); Settings.values.put("refresh_stream","true"); bridge.Bridge.reset();
    window(); activity.resources.configuration.orientation=Configuration.ORIENTATION_PORTRAIT;
    check(!send(MotionEvent.ACTION_DOWN,500,400),"the touch down still reaches Kick");
    android.os.Handler.advance(399);
    check(bridge.Bridge.reloads==0&&activity.window.cancels==0,"nothing before the long-press timeout");
    android.os.Handler.advance(2);
    check(bridge.Bridge.reloads==1&&activity.window.cancels==1&&player.haptics==1,"held still past it: one reload, one cancel for Kick, a haptic tick");
    check("Refreshing stream".equals(indicator()),"and a label says so: "+indicator());
    // The player is the window's height here: a fifth from its top is 144 of 720, against the window's middle.
    check(activity.window.decor.children.get(1).translationY==144-360,"on the video's upper part: "+activity.window.decor.children.get(1).translationY);
    check(send(MotionEvent.ACTION_MOVE,520,420)&&send(MotionEvent.ACTION_UP,520,420),"the rest of that touch is Lurk's");
    check(bridge.Bridge.seeked<0,"a stream without a duration (live) isn't seeked");
    android.os.Handler.advance(1300);
    check(indicator()==null,"the label goes");
    check(!send(MotionEvent.ACTION_DOWN,500,400)&&!send(MotionEvent.ACTION_UP,500,400)&&bridge.Bridge.reloads==1,"a tap is Kick's");
    android.os.Handler.advance(1000);
    check(bridge.Bridge.reloads==1,"and nothing fires after it");

    send(MotionEvent.ACTION_DOWN,500,400); send(MotionEvent.ACTION_MOVE,540,400); android.os.Handler.advance(1000);
    check(bridge.Bridge.reloads==1&&!send(MotionEvent.ACTION_UP,540,400),"moving past the touch slop is no long press");
    send(MotionEvent.ACTION_DOWN,500,400); send(MotionEvent.ACTION_MOVE,504,403); android.os.Handler.advance(500);
    check(bridge.Bridge.reloads==2,"moving within the touch slop still is"); send(MotionEvent.ACTION_UP,504,403);
    MotionEvent second=new MotionEvent(MotionEvent.ACTION_POINTER_DOWN,500,400);
    send(MotionEvent.ACTION_DOWN,500,400); KickTouch.dispatch(activity,second,PlayerView.class); android.os.Handler.advance(1000);
    check(bridge.Bridge.reloads==2,"a second finger is no long press"); send(MotionEvent.ACTION_UP,500,400);
    window(); bridge.Bridge.reset();
    send(MotionEvent.ACTION_DOWN,500,400); send(MotionEvent.ACTION_UP,500,400); android.os.Handler.advance(1000);
    check(bridge.Bridge.reloads==0,"lifting before the timeout is no long press");
    send(MotionEvent.ACTION_DOWN,1300,400); android.os.Handler.advance(1000); send(MotionEvent.ACTION_UP,1300,400);
    send(MotionEvent.ACTION_DOWN,500,40); android.os.Handler.advance(1000); send(MotionEvent.ACTION_UP,500,40);
    check(bridge.Bridge.reloads==0&&activity.window.cancels==0,"beside the player and on its top edge: Kick's");

    bridge.Bridge.duration=Long.valueOf(3_600_000); bridge.Bridge.position=95;
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500); send(MotionEvent.ACTION_UP,500,400);
    check(bridge.Bridge.reloads==1&&bridge.Bridge.seeked==95,"a video reloads at the same point: "+bridge.Bridge.seeked);
    bridge.Bridge.reset(); bridge.Bridge.duration=Long.valueOf(-1); bridge.Bridge.position=95;
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500); send(MotionEvent.ACTION_UP,500,400);
    check(bridge.Bridge.reloads==1&&bridge.Bridge.seeked<0,"a live stream (duration -1) reloads at the live edge");
    bridge.Bridge.reset(); bridge.Bridge.duration=Long.valueOf(Long.MAX_VALUE); bridge.Bridge.position=95;
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500); send(MotionEvent.ACTION_UP,500,400);
    check(bridge.Bridge.reloads==1&&bridge.Bridge.seeked<0,"an endless duration counts as live");

    window(); bridge.Bridge.reset(); bridge.Bridge.stream=false;
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500);
    check(activity.window.cancels==0&&!send(MotionEvent.ACTION_UP,500,400),"no stream to reload: the touch stays Kick's");
    bridge.Bridge.reset(); Settings.values.put("refresh_stream","false");
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500); send(MotionEvent.ACTION_UP,500,400);
    check(bridge.Bridge.reloads==0&&activity.window.cancels==0,"off: nothing");
    Settings.values.put("refresh_stream","true"); activity.pip=true;
    send(MotionEvent.ACTION_DOWN,500,400); android.os.Handler.advance(500); send(MotionEvent.ACTION_UP,500,400);
    check(bridge.Bridge.reloads==0,"picture-in-picture: nothing");

    Settings.values.put("player_gestures","true"); window(); bridge.Bridge.reset();
    check(drag(900,400,0,-240)==5&&activity.audio.volume>5&&bridge.Bridge.reloads==0,"with both on, a swipe is still a swipe");
    send(MotionEvent.ACTION_DOWN,900,400); android.os.Handler.advance(500); send(MotionEvent.ACTION_UP,900,400);
    check(bridge.Bridge.reloads==1,"and a long press on the swipe side still refreshes");
  }
}
'''


def main():
    run('KickTouchProbe', ['ScreenBrightness.java'], PROBE, extra=DOUBLES | {
        'io/github/jordanwoodson/extension/shared/kick/KickTouch.java': bridged(),
        test_speed.PATH: test_speed.bridged(SPEED_BRIDGES),
        'android/content/SharedPreferences.java': test_speed.DOUBLES['android/content/SharedPreferences.java']})


if __name__ == '__main__':
    main()
