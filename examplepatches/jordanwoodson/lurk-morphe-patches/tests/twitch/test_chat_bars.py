#!/usr/bin/env python3
"""Hide chat header and input (TwitchChatBars, issue 111) against small view doubles (no APK).

Pins what each setting hides and that a hidden bar only loses its height: the header only in landscape, the
input in landscape or always by its choice; a collapsed container gets Twitch's height back when the setting or
the orientation no longer asks for it, keeps new layout parameters Twitch gave it meanwhile, and with everything
off (or the patch's settings unregistered) no layout parameter is ever written. The chat stops following the
window's layout passes once it is detached.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run

VIEWS = {
    'android/content/res/Configuration.java': '''package android.content.res; public class Configuration {
        public static final int ORIENTATION_PORTRAIT=1,ORIENTATION_LANDSCAPE=2; public static int current=1;
        public int orientation=current; }''',
    'android/content/res/Resources.java': '''package android.content.res; public class Resources {
        public Configuration getConfiguration(){return new Configuration();}
        public int getIdentifier(String n,String t,String p){
            return n.equals("chat_header_container")?1:n.equals("chat_message_input_view_container")?2:
                n.equals("chomments_header_container")?3:0;}
        public String getResourcePackageName(int i){return "app";}
        public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();} }''',
    'android/content/Context.java': '''package android.content; public class Context {
        public static final int MODE_PRIVATE=0;
        public String getPackageName(){return "tv.twitch.android.app";}
        public Context getApplicationContext(){return this;}
        public Object getSystemService(String s){return null;} public <T>T getSystemService(Class<T> c){return null;}
        public Object getContentResolver(){return null;} public java.io.File getCacheDir(){return null;}
        public android.content.res.Resources getResources(){return new android.content.res.Resources();}
        public SharedPreferences getSharedPreferences(String s,int m){throw new AssertionError("unexpected Context");} }''',
    'android/view/ViewTreeObserver.java': '''package android.view; public class ViewTreeObserver {
        public interface OnGlobalLayoutListener {void onGlobalLayout();}
        public final java.util.List<OnGlobalLayoutListener> listeners=new java.util.ArrayList<>();
        public boolean isAlive(){return true;}
        public void addOnGlobalLayoutListener(OnGlobalLayoutListener l){listeners.add(l);}
        public void removeOnGlobalLayoutListener(OnGlobalLayoutListener l){listeners.remove(l);}
        public void layout(){for(OnGlobalLayoutListener l:new java.util.ArrayList<>(listeners))l.onGlobalLayout();} }''',
    'android/view/View.java': '''package android.view; public class View implements ViewParent {
        public static final int VISIBLE=0,GONE=8;
        public final java.util.Map<Integer,View> children=new java.util.HashMap<>();
        public final java.util.List<OnAttachStateChangeListener> attach=new java.util.ArrayList<>();
        public ViewTreeObserver observer=new ViewTreeObserver(); public boolean attached;
        public ViewGroup.LayoutParams params; public int writes, visibility;
        public android.content.Context getContext(){return new android.content.Context();}
        public android.content.res.Resources getResources(){return getContext().getResources();}
        public View findViewById(int id){return children.get(id);}
        public ViewGroup.LayoutParams getLayoutParams(){return params;}
        public void setLayoutParams(ViewGroup.LayoutParams p){params=p;writes++;}
        public int getVisibility(){return visibility;} public void setVisibility(int v){visibility=v;}
        public boolean isAttachedToWindow(){return attached;} public ViewTreeObserver getViewTreeObserver(){return observer;}
        public ViewParent getParent(){return null;}
        public interface OnAttachStateChangeListener {void onViewAttachedToWindow(View v);void onViewDetachedFromWindow(View v);}
        public void addOnAttachStateChangeListener(OnAttachStateChangeListener l){attach.add(l);} }''',
    'android/view/ViewGroup.java': '''package android.view; public class ViewGroup extends View {
        public static class LayoutParams {public static final int WRAP_CONTENT=-2; public int width,height;
            public LayoutParams(){} public LayoutParams(int w,int h){width=w;height=h;}} }''',
}

PROBE = r'''
import android.content.res.Configuration;
import android.view.*;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.TwitchChatBars;

public class TwitchChatBarsProbe {
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    static View root, header, input;

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static void chat() {
        root = new View();
        header = new View();
        input = new View();
        header.params = new ViewGroup.LayoutParams(-1, WRAP);
        input.params = new ViewGroup.LayoutParams(-1, WRAP);
        root.children.put(1, header);
        root.children.put(2, input);
        TwitchChatBars.attach(root);
        check(root.attach.size() == 1 && root.observer.listeners.isEmpty(), "waits for the window");
        root.attached = true;
        root.attach.get(0).onViewAttachedToWindow(root);
        check(root.observer.listeners.size() == 1, "follows the window's layout passes");
    }

    static void layout(int orientation) {
        Configuration.current = orientation;
        root.observer.layout();
    }

    static void expect(int headerHeight, int inputHeight, String what) {
        check(header.params.height == headerHeight, what + ": header height " + header.params.height);
        check(input.params.height == inputHeight, what + ": input height " + input.params.height);
        check(header.visibility == View.VISIBLE && input.visibility == View.VISIBLE, what + ": visibility is Twitch's");
    }

    public static void main(String[] args) {
        // Patch not included, then everything off: Twitch's layout, and no layout parameter is written.
        chat();
        layout(Configuration.ORIENTATION_LANDSCAPE);
        Settings.values.put("chat_hide_landscape_header", "false");
        Settings.values.put("chat_hide_input", "0");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, WRAP, "off");
        check(header.writes == 0 && input.writes == 0, "off: nothing written");

        // The header only in landscape.
        Settings.values.put("chat_hide_landscape_header", "true");
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, WRAP, "header switch, portrait");
        check(header.writes == 0, "portrait header untouched");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        expect(0, WRAP, "header switch, landscape");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        check(header.writes == 1, "written once, not on every layout pass");
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, WRAP, "back in portrait");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        Settings.values.put("chat_hide_landscape_header", "false");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        expect(WRAP, WRAP, "header switch off again");

        // The input: in landscape, or always.
        Settings.values.put("chat_hide_input", "1");
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, WRAP, "input in landscape, portrait");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        expect(WRAP, 0, "input in landscape, landscape");
        Settings.values.put("chat_hide_input", "2");
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, 0, "input always, portrait");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        expect(WRAP, 0, "input always, landscape");
        Settings.values.put("chat_hide_input", "7");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        expect(WRAP, WRAP, "an unknown choice hides nothing");

        // A fixed height comes back as it was; parameters Twitch set while the bar was collapsed stay Twitch's.
        input.params = new ViewGroup.LayoutParams(-1, 120);
        Settings.values.put("chat_hide_input", "2");
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, 0, "fixed height collapsed");
        Settings.values.put("chat_hide_input", "0");
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, 120, "fixed height restored");
        Settings.values.put("chat_hide_input", "2");
        layout(Configuration.ORIENTATION_PORTRAIT);
        input.params = new ViewGroup.LayoutParams(-1, 90);
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, 0, "collapsed again after Twitch's new parameters");
        Settings.values.put("chat_hide_input", "0");
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, 90, "Twitch's newer height restored");
        Settings.values.put("chat_hide_input", "2");
        layout(Configuration.ORIENTATION_PORTRAIT);
        input.params = new ViewGroup.LayoutParams(-1, 60);
        Settings.values.put("chat_hide_input", "0");
        layout(Configuration.ORIENTATION_PORTRAIT);
        expect(WRAP, 60, "parameters Twitch set while collapsed are kept");

        // Detached: no more layout passes; attached again: one listener.
        Settings.values.put("chat_hide_input", "2");
        root.attach.get(0).onViewDetachedFromWindow(root);
        check(root.observer.listeners.isEmpty(), "detached chat stops listening");
        root.attach.get(0).onViewAttachedToWindow(root);
        root.attach.get(0).onViewAttachedToWindow(root);
        check(root.observer.listeners.size() == 1, "one listener after attaching again");
        expect(WRAP, 0, "applied on attach");

        // A recording has its own header and no input, even when the live input is set to always hide.
        root = new View();
        root.attached = true;
        header = new View();
        header.params = new ViewGroup.LayoutParams(-1, WRAP);
        root.children.put(3, header);
        Configuration.current = Configuration.ORIENTATION_LANDSCAPE;
        TwitchChatBars.attachReplay(root);
        check(header.writes == 0 && root.observer.listeners.size() == 1, "replay off, already attached");
        Settings.values.put("chat_hide_landscape_header", "true");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        check(header.params.height == 0, "landscape replay header hidden");
        layout(Configuration.ORIENTATION_PORTRAIT);
        check(header.params.height == WRAP, "portrait replay restored");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        Settings.values.put("chat_hide_landscape_header", "false");
        layout(Configuration.ORIENTATION_LANDSCAPE);
        check(header.params.height == WRAP && header.writes == 4, "replay switch off restores height");
        root.attach.get(0).onViewDetachedFromWindow(root);
        check(root.observer.listeners.isEmpty(), "replay detached");

        // A layout without the containers is left alone.
        View other = new View();
        TwitchChatBars.attach(other);
        TwitchChatBars.attachReplay(other);
        TwitchChatBars.attach(null);
        check(other.attach.isEmpty(), "unknown layout: nothing attached");
        System.out.println("PASS: header hidden only in landscape, input by its choice, heights restored (Twitch's "
                + "newer ones kept), visibility never touched, nothing written while off, listener follows attachment");
    }
}
'''

if __name__ == '__main__':
    run('TwitchChatBarsProbe', ['twitch/TwitchChatBars.java'], PROBE, extra=VIEWS)
