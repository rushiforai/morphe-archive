#!/usr/bin/env python3
"""Twitch's navigation button hider (nav_hide_*) on the JVM: what it hides, and the life of its layout listener. Also
Force ExoPlayer's choices.

The hider runs again after every layout pass of the main window, since Twitch shows the buttons again when its
own state changes. The listener must be one per group, leave the window with the group and come back with it,
not keep a group alive that Twitch dropped, do nothing while no switch is on, and not look resources up again
on every pass. No APK or Android SDK: views, menus and the view tree observer are small doubles.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run, STUBS


def with_members(source, members):
    source = source.rstrip()
    assert source.endswith('}')
    return source[:-1] + members + '}'


VIEW = STUBS['android/view/View.java'].replace(
    'public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){}',
    'public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){attachListeners.add(l);}').replace(
    'public int getVisibility(){return 0;} public void setVisibility(int i){}',
    'public int visibility; public int getVisibility(){return visibility;} public void setVisibility(int i){visibility=i;}').replace(
    'public int getId(){return 0;}', 'public int id; public int getId(){return id;}').replace(
    'public ViewParent getParent(){return null;}', 'public ViewParent parent; public ViewParent getParent(){return parent;}')
assert VIEW != STUBS['android/view/View.java']
EXTRA = {
    'android/app/Application.java': 'package android.app; public class Application extends android.content.ContextWrapper {}',
    'android/view/Menu.java': 'package android.view; public interface Menu {MenuItem findItem(int id);}',
    'android/view/MenuItem.java': 'package android.view; public interface MenuItem {boolean isVisible(); MenuItem setVisible(boolean visible);}',
    'android/view/ViewTreeObserver.java': '''package android.view; public class ViewTreeObserver {
        public interface OnGlobalLayoutListener {void onGlobalLayout();}
        public final java.util.List<OnGlobalLayoutListener> listeners=new java.util.ArrayList<>();
        public void addOnGlobalLayoutListener(OnGlobalLayoutListener l){listeners.add(l);}
        public void removeOnGlobalLayoutListener(OnGlobalLayoutListener l){listeners.remove(l);}
        public void layout(){for(OnGlobalLayoutListener l:new java.util.ArrayList<>(listeners))l.onGlobalLayout();} }''',
    'android/view/View.java': with_members(VIEW, '''
        public static final int GONE=8;
        public final java.util.List<OnAttachStateChangeListener> attachListeners=new java.util.ArrayList<>();
        public ViewTreeObserver window; public final ViewTreeObserver floating=new ViewTreeObserver();
        public ViewTreeObserver getViewTreeObserver(){return window!=null?window:floating;}
        public boolean isAttachedToWindow(){return window!=null;}
        public void attach(ViewTreeObserver w){window=w;for(OnAttachStateChangeListener l:new java.util.ArrayList<>(attachListeners))l.onViewAttachedToWindow(this);}
        public void detach(){for(OnAttachStateChangeListener l:new java.util.ArrayList<>(attachListeners))l.onViewDetachedFromWindow(this);window=null;}
        public Object getTag(){return null;} public ViewGroup.LayoutParams getLayoutParams(){return null;}
        public int getPaddingLeft(){return 0;} public int getPaddingTop(){return 0;} public int getPaddingRight(){return 0;} public int getPaddingBottom(){return 0;}
        public <T extends View> T findViewById(int id){return null;} '''),
    'android/view/ViewGroup.java': with_members(STUBS['android/view/ViewGroup.java'], '''
        public static class MarginLayoutParams extends LayoutParams {public int bottomMargin;} '''),
    'android/content/res/Resources.java': with_members(STUBS['android/content/res/Resources.java'].replace(
        'public int getIdentifier(String n,String t,String p){return 0;}',
        'public int getIdentifier(String n,String t,String p){lookups++;return ids.getOrDefault(n,0);}'), '''
        public static int lookups; public static final java.util.Map<String,Integer> ids=new java.util.HashMap<>(); '''),
}

PROBE = r'''
import android.view.*;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.TwitchLayout;
import java.lang.ref.WeakReference;
import java.util.*;

public class TwitchLayoutProbe {
  static int finds;
  public static class Item implements MenuItem {boolean visible=true;
    public boolean isVisible(){return visible;} public MenuItem setVisible(boolean v){visible=v;return this;}}
  public static class Items implements Menu {final Map<Integer,Item> items=new HashMap<>();
    Items(int... ids){for(int id:ids)items.put(id,new Item());}
    public MenuItem findItem(int id){finds++;return items.get(id);}}
  /** A navigation bar or rail: any view with a public getMenu() returning a Menu. */
  public static class Bar extends View {final Items menu;Bar(int... ids){menu=new Items(ids);} public Menu getMenu(){return menu;}}
  public static class Group extends ViewGroup {final List<View> children=new ArrayList<>();View create;
    public int getChildCount(){return children.size();} public View getChildAt(int i){return children.get(i);}
    @SuppressWarnings("unchecked") public <T extends View> T findViewById(int id){return create!=null&&id==20?(T)create:null;}}
  static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
  static final int CREATE=10,BROWSE=11,ACTIVITY=12;

  /** A main screen as Twitch builds it: the bar's group in a parent that also holds the navigation rail. */
  static Group screen(ViewTreeObserver window){
    Group group=new Group(),parent=new Group();
    Bar bar=new Bar(CREATE,BROWSE,ACTIVITY),rail=new Bar(CREATE,BROWSE,ACTIVITY);
    group.children.add(bar);group.children.add(new View());group.create=new View();
    parent.children.add(group);parent.children.add(rail);parent.children.add(new View());
    group.parent=parent;group.window=window;
    return group;
  }
  static Items bar(Group group){return ((Bar)group.children.get(0)).menu;}
  static Items rail(Group group){return ((Bar)((Group)group.parent).children.get(1)).menu;}

  enum Format {HLS,MP4}
  /** Force ExoPlayer: only HLS, and how close to live it plays (microseconds, from three target durations and one). */
  static void exoPlayer(){
    Settings.values.put("force_exoplayer","false");
    check(!TwitchLayout.forceExoPlayer(false,Format.HLS)&&TwitchLayout.forceExoPlayer(true,Format.HLS),"off: Twitch's own choice");
    check(TwitchLayout.exoLiveDistance(18_000_000)==18_000_000&&TwitchLayout.exoPlaylistReload(6_000_000)==6_000_000,"off: ExoPlayer's own distance and reload");
    Settings.values.put("force_exoplayer","true");
    check(TwitchLayout.forceExoPlayer(false,Format.HLS)&&!TwitchLayout.forceExoPlayer(false,Format.MP4),"on: live channels and videos, not clips");
    check(TwitchLayout.exoLiveDistance(18_000_000)==8_000_000&&TwitchLayout.exoPlaylistReload(6_000_000)==2_000_000,"on: closer to live, looking for segments more often");
    check(TwitchLayout.exoLiveDistance(6_000_000)==6_000_000&&TwitchLayout.exoPlaylistReload(1_000_000)==1_000_000,"on: never further from live than ExoPlayer");
    System.out.println("PASS Force ExoPlayer: HLS only, 8 s from live with a reload every 2 s, unchanged while off");
  }

  public static void main(String[] args)throws Exception{
    exoPlayer();
    android.content.res.Resources.ids.put("viewer_bottom_nav_create_placeholder",CREATE);
    android.content.res.Resources.ids.put("viewer_bottom_nav_explore",BROWSE);
    android.content.res.Resources.ids.put("viewer_bottom_nav_activity",ACTIVITY);
    android.content.res.Resources.ids.put("custom_create_bottom_nav_button",20);
    for(String key:new String[]{"nav_hide_create","nav_hide_browse","nav_hide_activity"})Settings.values.put(key,"false");
    ViewTreeObserver window=new ViewTreeObserver();
    Group group=screen(window);

    // Off: Twitch's bar as it is, and nothing is registered.
    TwitchLayout.landingInsets(group);
    check(window.listeners.isEmpty()&&group.attachListeners.isEmpty()&&finds==0&&android.content.res.Resources.lookups==0,"off, but the hider did something");

    Settings.values.put("nav_hide_browse","true");
    TwitchLayout.landingInsets(group);
    check(!bar(group).items.get(BROWSE).visible&&!rail(group).items.get(BROWSE).visible,"Browse still shown in the bar or the rail");
    check(bar(group).items.get(CREATE).visible&&bar(group).items.get(ACTIVITY).visible&&group.create.visibility==0,"other buttons hidden");
    check(window.listeners.size()==1,"one layout listener on the window: "+window.listeners.size());
    int lookups=android.content.res.Resources.lookups;

    // Twitch shows the button again; the next layout pass hides it again, without new resource lookups.
    bar(group).items.get(BROWSE).visible=true;
    window.layout();
    check(!bar(group).items.get(BROWSE).visible,"a button Twitch showed again stayed");
    for(int i=0;i<50;i++)window.layout();
    check(android.content.res.Resources.lookups==lookups,"resource IDs looked up again on a layout pass: "+(android.content.res.Resources.lookups-lookups));

    // The insets listener runs again and again: still one listener.
    for(int i=0;i<5;i++)TwitchLayout.landingInsets(group);
    check(window.listeners.size()==1&&group.attachListeners.size()==1,"listeners added again: "+window.listeners.size());

    // Every switch off: a layout pass does no menu work at all, and a button Twitch shows stays.
    Settings.values.put("nav_hide_browse","false");
    bar(group).items.get(BROWSE).visible=true;
    int before=finds;
    for(int i=0;i<20;i++)window.layout();
    check(finds==before&&bar(group).items.get(BROWSE).visible,"switched off, but layout passes still worked on the bars");

    // The Create button: its menu slot and the round button over it.
    Settings.values.put("nav_hide_create","true");
    window.layout();
    check(!bar(group).items.get(CREATE).visible&&group.create.visibility==View.GONE,"Create's slot or button still shown");
    check(bar(group).items.get(BROWSE).visible,"Browse hidden with only Create switched off");

    // The group leaves the window (Twitch rebuilds the main screen): the listener leaves with it, and comes
    // back when the group is attached again, to that window.
    group.detach();
    check(window.listeners.isEmpty(),"the listener stayed on the window after the group left it");
    ViewTreeObserver next=new ViewTreeObserver();
    group.attach(next);
    check(next.listeners.size()==1&&window.listeners.isEmpty(),"not watching the window the group came back to");
    bar(group).items.get(CREATE).visible=true;
    next.layout();
    check(!bar(group).items.get(CREATE).visible,"hidden again after coming back");

    // A group that isn't in a window yet is watched once it is.
    Group later=screen(null);
    TwitchLayout.landingInsets(later);
    check(!bar(later).items.get(CREATE).visible&&later.floating.listeners.isEmpty(),"an unattached group");
    later.attach(next);
    check(next.listeners.size()==2,"watched from its attach on");

    // A group that is dropped while still attached isn't kept alive by the window's listener.
    ViewTreeObserver held=new ViewTreeObserver();
    WeakReference<Group> dropped=register(held);
    for(int i=0;i<50&&dropped.get()!=null;i++){System.gc();Thread.sleep(20);}
    check(dropped.get()==null,"the window's listener keeps a dropped main screen alive");
    held.layout();
    System.out.println("PASS navigation button hider: hides, follows Twitch's own changes, one listener per group that leaves and returns with it");
  }
  static WeakReference<Group> register(ViewTreeObserver window){
    Group group=screen(window);
    TwitchLayout.landingInsets(group);
    check(window.listeners.size()==1,"registered");
    return new WeakReference<>(group);
  }
}
'''

if __name__ == '__main__':
    run('TwitchLayoutProbe', ['twitch/TwitchLayout.java', 'twitch/TwitchContext.java'], PROBE, [''], extra=EXTRA)
