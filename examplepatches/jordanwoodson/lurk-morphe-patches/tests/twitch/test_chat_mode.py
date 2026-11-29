#!/usr/bin/env python3
"""The landscape player's chat mode button (TwitchChatMode, issue 109) against small doubles (no APK).

Pins both switches: Hide chat mode button turns the button's and its tooltip's flag off and leaves a flag
Twitch already had off; Chat mode button: selected modes only drops the modes unchecked in Twitch's Chat
switching shortcut preferences, keeps Twitch's order, and hands back Twitch's own list with the switch off,
with fewer than two modes left, with a mode it doesn't know, with a checkbox stored as another type, and
before the app has a context.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run

PREFERENCES = {
    'android/content/SharedPreferences.java': '''package android.content; public interface SharedPreferences {
        String getString(String k,String d); boolean getBoolean(String k,boolean d); Editor edit();
        interface Editor {Editor putString(String k,String v);void apply();} }''',
    'android/content/Context.java': '''package android.content; public class Context {
        public static final int MODE_PRIVATE=0;
        public static final java.util.Map<String,Object> stored=new java.util.HashMap<>();
        public static String opened;
        public Context getApplicationContext(){return this;}
        public Object getSystemService(String s){return null;} public <T>T getSystemService(Class<T> c){return null;}
        public Object getContentResolver(){return null;} public java.io.File getCacheDir(){return null;}
        public android.content.res.Resources getResources(){return new android.content.res.Resources();}
        public SharedPreferences getSharedPreferences(String name,int mode){opened=name;
            return new SharedPreferences(){
                public String getString(String k,String d){return (String)stored.getOrDefault(k,d);}
                public boolean getBoolean(String k,boolean d){return (Boolean)stored.getOrDefault(k,d);}
                public Editor edit(){throw new AssertionError("Twitch's preferences are only read");} };} }''',
}

PROBE = r'''
import android.content.Context;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.TwitchChatMode;
import java.util.*;

public class TwitchChatModeProbe {
    /** Twitch's chat mode enum, in its order. */
    enum Mode { Hidden, Column, OneChat }
    enum Unknown { Hidden, Theatre }

    static final String OVERLAY = "pref_chat_switching_shortcut_chat_overlay_checkbox";
    static final String COLUMN = "pref_chat_switching_shortcut_chat_overlay_column_chat";
    static final String NONE = "pref_chat_switching_shortcut_chat_overlay_no_chat";
    static final List<Mode> ALL = List.of(Mode.values());

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static void application(Context context) throws Exception {
        java.lang.reflect.Field field = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchContext")
                .getDeclaredField("application");
        field.setAccessible(true);
        field.set(null, context);
    }

    public static void main(String[] args) throws Exception {
        check(TwitchChatMode.buttonVisible(true) && !TwitchChatMode.buttonVisible(false), "patch not included: Twitch's flag");
        Settings.values.put("hide_chat_mode_button", "false");
        check(TwitchChatMode.buttonVisible(true) && !TwitchChatMode.buttonVisible(false), "hide off: Twitch's flag");
        Settings.values.put("hide_chat_mode_button", "true");
        check(!TwitchChatMode.buttonVisible(true) && !TwitchChatMode.buttonVisible(false), "hide on: never visible");

        application(new Context());
        Context.stored.put(OVERLAY, false);
        check(TwitchChatMode.buttonModes(ALL) == ALL, "patch not included: Twitch's list");
        Settings.values.put("chat_mode_button_selected", "false");
        check(TwitchChatMode.buttonModes(ALL) == ALL && Context.opened == null, "switch off: Twitch's list, nothing read");
        Settings.values.put("chat_mode_button_selected", "true");
        check(TwitchChatMode.buttonModes(ALL).equals(List.of(Mode.Hidden, Mode.Column)), "overlay unchecked");
        check("twitch_app_prefs".equals(Context.opened), "read from Twitch's preferences");
        Context.stored.clear();
        check(TwitchChatMode.buttonModes(ALL).equals(ALL), "nothing stored: every mode is checked");
        Context.stored.put(COLUMN, false);
        check(TwitchChatMode.buttonModes(ALL).equals(List.of(Mode.Hidden, Mode.OneChat)), "column unchecked, Twitch's order");
        Context.stored.put(COLUMN, true);
        Context.stored.put(NONE, false);
        check(TwitchChatMode.buttonModes(ALL).equals(List.of(Mode.Column, Mode.OneChat)), "no chat unchecked");
        Context.stored.put(OVERLAY, false);
        check(TwitchChatMode.buttonModes(ALL) == ALL, "one mode left: Twitch's list");
        Context.stored.put(COLUMN, false);
        check(TwitchChatMode.buttonModes(ALL) == ALL, "no mode left: Twitch's list");

        Context.stored.clear();
        Context.stored.put(OVERLAY, false);
        List<Unknown> unknown = List.of(Unknown.values());
        check(TwitchChatMode.buttonModes(unknown) == unknown, "a mode Lurk doesn't know: Twitch's list");
        List<Object> mixed = List.of(Mode.Hidden, "Column", Mode.OneChat);
        check(TwitchChatMode.buttonModes(mixed) == mixed, "not an enum: Twitch's list");
        check(TwitchChatMode.buttonModes(null) == null, "no list");
        Context.stored.put(COLUMN, "yes");
        check(TwitchChatMode.buttonModes(ALL) == ALL, "a checkbox stored as text: Twitch's list");
        Context.stored.clear();
        Context.stored.put(OVERLAY, false);
        application(null);
        // Without an application TwitchContext asks ActivityThread, which the JVM doesn't have.
        check(TwitchChatMode.buttonModes(ALL) == ALL, "no context yet: Twitch's list");
        System.out.println("PASS: chat mode button hidden with its tooltip only while the switch is on; selected modes "
                + "follow Twitch's three checkboxes in Twitch's order, and Twitch's list stays for fewer than two modes, "
                + "unknown modes, a wrongly typed checkbox, no context and the switch off");
    }
}
'''

if __name__ == '__main__':
    run('TwitchChatModeProbe', ['twitch/TwitchChatMode.java', 'twitch/TwitchContext.java'], PROBE, extra=PREFERENCES)
