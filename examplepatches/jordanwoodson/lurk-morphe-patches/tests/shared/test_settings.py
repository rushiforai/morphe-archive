#!/usr/bin/env python3
"""Run the production settings framework on the JVM against real registries of all three apps.

    python3 tests/shared/test_settings.py                      # the stored registries (host suite)
    python3 tests/shared/test_settings.py <patched.apk> ...    # the registries inside patched APKs
    python3 tests/shared/test_settings.py --partial <patched.apk> ...  # selections that may omit Lurk icon
    python3 tests/shared/test_settings.py --update <patched.apk> ...   # refresh tests/shared/registry/

Each app's settings patch writes SettingsScreen.json() into Settings.registryJson() as a dex string.
tests/shared/registry/<app>.json holds that string as extracted from an APK patched with every patch
that registers settings (bin/patch <app> -- -e "<each patch not selected by default>", leaving out
Clone app and Rename app); --update rewrites them. The checks compile the real Settings, Registry and Logger against org.json and SharedPreferences
doubles (no Android SDK, APK or device) and cover:

- the JSON as SettingsScreen.json() writes it: unique keys, section order, titles sorted, each child
  right after its parent, choice defaults among the choices, switch defaults, restart flags;
- Registry.parse round trip: every field Java reads equals what Python reads from the same JSON;
- defaults, stored values and wrongly typed stored values for every registered key;
- failing closed: a missing, malformed, partly malformed or empty registry turns every switch off
  and every choice and text to "" (0 as a number), whatever was stored;
- ChatFilter keeps its keyword lists until a Lurk setting changes (Settings.changes()), reads them
  every time from preferences that take no listeners, and survives a vibrator that refuses;
- Logger.d follows Debug logging while i, w and blocked always write;
- Pause Lurk: every switch off from the next start except the ones marked to keep, every choice and
  text reading as 0 or "" for patched code (App icon excepted) while the screen still sees the stored
  values, nothing stored changes, unpausing needs a restart, Reset to defaults unpauses;
- a switch on trial: two crashes in a row soon after it was used turn off that switch alone, said once;
- the crash guard: three crashes in a row within a minute of starting pause Lurk, a later crash
  doesn't count, a minute of running ends the streak, every crash is passed on; the next start says
  once, on its first screen, that Lurk paused itself, and a pause the user chose says nothing;
- the sleep timer follows the screen: a time chosen while something plays counts from the change, Off
  cancels the pending pause, a reset cancels it too;
- Reset to defaults on Android 10 and older, where clearing the preferences tells listeners nothing:
  the keyword lists, the launcher entry and the change counter still follow;
- a start before the device's first unlock, when Android refuses the preferences: nothing throws, the
  defaults apply, nothing read then is kept, and the launcher entry is left alone;
- the restart bar: offered while a restart-flagged setting or the pause differs from the start;
- Export and Import settings: every setting written with its type, re-importing changes nothing,
  export-change-import restores every value, bad values and unknown keys are listed, not applied;
- the bug report URL: the form's fields, every switch under On or Off, list contents never sent;
- the launcher shortcut: on Android 11+ pushed back over the app's own conversation shortcuts on every start;
  before that added once and refreshed when its label or the versions changed; not published, and an
  earlier one removed, where the installed manifest has no settings activity (a root mount install);
- Lurk icon's App icon choice: registered in each app, the chosen launcher alias enabled before the other is
  disabled (on the screen, after a reset, at a start that finds both or neither enabled), nothing disabled when
  enabling fails, the settings shortcut published again, nothing touched on a mount install (no aliases, logged
  once) or without Lurk icon;
- translations (Strings, with the texts each app's settings patch writes for its registry, taken from the APK
  when one is given and compared with patches/src/main/resources/lurk/strings/): a Spanish app in any country
  shows every title, summary, section and choice in Spanish, any other language shows English, the Language
  choice overrides the app's language at once and survives Pause Lurk, the Spanish order keeps sections and
  children in place and sorts by the title shown, the exported file and the bug report stay as they are, and
  a file with wrong placeholders or unreadable JSON shows English; Simplified Chinese goes to zh-CN, zh-SG, zh-MY,
  zh-Hans-* and plain zh, and never to Traditional (zh-TW, zh-HK, zh-MO, zh-Hant-*), and the search splits Chinese
  from the Latin text next to it. tests/shared/test_strings.py checks that every text has a translation.
"""
import json
import re
import sys
import tempfile
import zipfile
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parent))
from host_java import PACKAGE, run  # noqa: E402
from json_double import JSON_DOUBLE  # noqa: E402
import test_strings  # noqa: E402

HERE = Path(__file__).resolve().parent
REGISTRIES = HERE / 'registry'
SECTIONS = ['Privacy', 'Interface', 'Playback', 'Chat', 'Premium', 'Advanced']
SETTINGS = PACKAGE + 'settings/'

# Platform boundaries the settings classes touch. Context hands out map-backed preferences per name.
ANDROID = {
    'android/util/Log.java': '''package android.util; public final class Log {
        public static final java.util.List<String> lines=new java.util.ArrayList<>();
        static int add(String level,String t,String m){lines.add(level+"/"+t+": "+m);return 0;}
        public static int d(String t,String m){return add("D",t,m);} public static int i(String t,String m){return add("I",t,m);}
        public static int w(String t,String m){return add("W",t,m);} public static int w(String t,String m,Throwable e){return add("W",t,m);}
        public static int e(String t,String m){return add("E",t,m);} public static int e(String t,String m,Throwable e){return add("E",t,m);} }''',
    'android/os/Bundle.java': 'package android.os; public class Bundle {}',
    'android/os/SystemClock.java': '''package android.os; public class SystemClock {public static long now=100_000;
        public static long uptimeMillis(){return now;} public static long elapsedRealtime(){return now;} }''',
    'android/os/Build.java': '''package android.os; public class Build {
        public static final String MANUFACTURER="Google",MODEL="Pixel Test";
        public static class VERSION {public static int SDK_INT=36; public static final String RELEASE="16";}
        public static class VERSION_CODES {public static final int N=24,N_MR1=25,O=26,P=28,Q=29,R=30,S=31,TIRAMISU=33;} }''',
    'android/content/Context.java': '''package android.content; public class Context {
        public static final int MODE_PRIVATE=0; public static final String ACCESSIBILITY_SERVICE="accessibility",AUDIO_SERVICE="audio";
        public static java.util.function.Function<String,SharedPreferences> preferences;
        public static java.util.function.Function<Class<?>,Object> services=c->null;
        public Object getSystemService(String s){return null;} public <T>T getSystemService(Class<T> c){return c.cast(services.apply(c));}
        public Object getContentResolver(){return null;}
        public static java.util.Locale appLocale=java.util.Locale.US; public java.util.Locale locale;
        public android.os.LocaleList locales;
        public android.content.res.Resources getResources(){android.content.res.Resources r=new android.content.res.Resources();
          r.configuration.locale=locale!=null?locale:appLocale;r.configuration.locales=locales;return r;}
        public android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
        public SharedPreferences getSharedPreferences(String name,int mode){return preferences.apply(name);}
        public Context getApplicationContext(){return this;}
        public String getPackageName(){return "app.test";}
        public android.content.pm.PackageManager getPackageManager(){return new android.content.pm.PackageManager();}
        public android.content.pm.ApplicationInfo getApplicationInfo(){return new android.content.pm.ApplicationInfo();}
        public static int started; public static boolean refuses;
        public void startActivity(Intent intent){if(refuses)throw new ActivityNotFoundException();started++;} }''',
    # The language a screen is shown in, and the APK's assets as a directory (none: every open fails as on Android).
    'android/os/LocaleList.java': '''package android.os; public class LocaleList {
        private final java.util.Locale[] list; public LocaleList(java.util.Locale... list){this.list=list;}
        public static LocaleList asked=new LocaleList(java.util.Locale.US); public static LocaleList getDefault(){return asked;}
        public int size(){return list.length;} public int indexOf(java.util.Locale l){return java.util.Arrays.asList(list).indexOf(l);}
        public boolean isEmpty(){return list.length==0;} public java.util.Locale get(int i){return list[i];} }''',
    'android/content/res/Configuration.java': '''package android.content.res; public class Configuration {
        public static final int ORIENTATION_LANDSCAPE=2; public int orientation; public java.util.Locale locale; public android.os.LocaleList locales;
        public android.os.LocaleList getLocales(){return locales!=null?locales:locale==null?new android.os.LocaleList():new android.os.LocaleList(locale);} }''',
    'android/content/res/Resources.java': '''package android.content.res; public class Resources {
        public final Configuration configuration=new Configuration();
        public Configuration getConfiguration(){return configuration;}
        public static Resources getSystem(){return new Resources();} public int getInteger(int id){return 255;}
        public int getIdentifier(String n,String t,String p){return 0;} public String getResourcePackageName(int i){return "app";}
        public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();} }''',
    'android/content/res/AssetManager.java': '''package android.content.res; public class AssetManager {
        public static java.nio.file.Path root; public static final java.util.List<String> opened=new java.util.ArrayList<>();
        public java.io.InputStream open(String name)throws java.io.IOException{
          opened.add(name);if(root==null)throw new java.io.FileNotFoundException(name);
          return java.nio.file.Files.newInputStream(root.resolve(name));} }''',
    'android/content/ActivityNotFoundException.java': '''package android.content;
        public class ActivityNotFoundException extends RuntimeException {}''',
    'android/content/SharedPreferences.java': '''package android.content; public interface SharedPreferences {
        interface OnSharedPreferenceChangeListener {void onSharedPreferenceChanged(SharedPreferences p,String key);}
        interface Editor {Editor putString(String k,String v);Editor putInt(String k,int v);Editor putLong(String k,long v);
          Editor putBoolean(String k,boolean v);Editor remove(String k);Editor clear();boolean commit();void apply();}
        java.util.Map<String,?> getAll(); String getString(String k,String d); int getInt(String k,int d);
        long getLong(String k,long d); boolean getBoolean(String k,boolean d); boolean contains(String k); Editor edit();
        void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l);
        void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l); }''',
    'android/content/ComponentName.java': '''package android.content; public class ComponentName {
        private String packageName,className; public ComponentName(){}
        public ComponentName(String p,String c){packageName=p;className=c;}
        public String getPackageName(){return packageName;} public String getClassName(){return className;} }''',
    'android/content/Intent.java': '''package android.content; public class Intent {
        public static final String ACTION_VIEW="android.intent.action.VIEW"; public static final int FLAG_ACTIVITY_NEW_TASK=0x10000000;
        public Intent(){} public Intent(String a){} public Intent(Context c,Class<?> t){}
        public Intent addFlags(int f){return this;} public Intent setClassName(Context c,String n){return this;}
        public ComponentName getComponent(){return null;}
        public static Intent makeRestartActivityTask(ComponentName c){return new Intent();} }''',
    # Activities and aliases as the installed manifest declares them (class name to android:enabled), their states
    # as set at runtime, and every state change in order. A class the manifest lacks is refused as Android does.
    'android/content/pm/PackageManager.java': '''package android.content.pm; public class PackageManager {
        public static final int COMPONENT_ENABLED_STATE_DEFAULT=0,COMPONENT_ENABLED_STATE_ENABLED=1,
          COMPONENT_ENABLED_STATE_DISABLED=2,DONT_KILL_APP=1,MATCH_DISABLED_COMPONENTS=0x200;
        public static String versionName="31.7.0";
        public static class NameNotFoundException extends Exception {}
        public static boolean declared=true;
        public static final java.util.Map<String,Boolean> components=new java.util.HashMap<>();
        public static final java.util.Map<String,Integer> states=new java.util.HashMap<>();
        public static final java.util.List<String> calls=new java.util.ArrayList<>();
        public static String refuse;
        public Object resolveActivity(android.content.Intent i,int flags){return declared?new Object():null;}
        public android.content.Intent getLaunchIntentForPackage(String p){return null;}
        public PackageInfo getPackageInfo(String p,int flags)throws NameNotFoundException{
          PackageInfo info=new PackageInfo();info.versionName=versionName;return info;}
        public ActivityInfo getActivityInfo(android.content.ComponentName c,int flags)throws NameNotFoundException{
          Boolean enabled=components.get(c.getClassName());if(enabled==null||flags!=MATCH_DISABLED_COMPONENTS)throw new NameNotFoundException();
          ActivityInfo info=new ActivityInfo();info.enabled=enabled;return info;}
        public int getComponentEnabledSetting(android.content.ComponentName c){return states.getOrDefault(c.getClassName(),0);}
        public void setComponentEnabledSetting(android.content.ComponentName c,int state,int flags){
          String name=c.getClassName();
          if(!components.containsKey(name))throw new IllegalArgumentException("Component class "+name+" does not exist");
          if(name.equals(refuse))throw new SecurityException("refused");
          calls.add((state==COMPONENT_ENABLED_STATE_ENABLED?"enable ":state==COMPONENT_ENABLED_STATE_DISABLED?"disable ":"reset ")
            +name.substring(name.lastIndexOf('.')+1)+(flags==DONT_KILL_APP?"":" killing the app"));
          states.put(name,state);} }''',
    'android/content/pm/ActivityInfo.java': 'package android.content.pm; public class ActivityInfo {public boolean enabled=true;}',
    'android/content/pm/PackageInfo.java': 'package android.content.pm; public class PackageInfo {public String versionName;}',
    'android/content/pm/ApplicationInfo.java': 'package android.content.pm; public class ApplicationInfo {public int icon;}',
    'android/content/pm/ShortcutInfo.java': '''package android.content.pm; public class ShortcutInfo {
        public String id="";public CharSequence shortLabel,longLabel;public int rank=-1;
        public String getId(){return id;} public CharSequence getShortLabel(){return shortLabel;}
        public CharSequence getLongLabel(){return longLabel;} public int getRank(){return rank;}
        public static class Builder {final ShortcutInfo info=new ShortcutInfo();
          public Builder(android.content.Context c,String id){info.id=id;}
          public Builder setShortLabel(CharSequence s){info.shortLabel=s;return this;}
          public Builder setLongLabel(CharSequence s){info.longLabel=s;return this;}
          public Builder setRank(int r){info.rank=r;return this;}
          public Builder setIcon(android.graphics.drawable.Icon i){return this;} public Builder setIntent(android.content.Intent i){return this;}
          public ShortcutInfo build(){return info;}} }''',
    # Dynamic shortcuts in rank order; pushDynamicShortcut puts one first (replacing its ID) as Android 11+ does.
    'android/content/pm/ShortcutManager.java': '''package android.content.pm; public class ShortcutManager {
        public final java.util.List<ShortcutInfo> dynamic=new java.util.ArrayList<>();
        public int added,updated,pushed,removed;
        public void removeDynamicShortcuts(java.util.List<String> ids){removed++;dynamic.removeIf(o->ids.contains(o.id));}
        public java.util.List<ShortcutInfo> getDynamicShortcuts(){return new java.util.ArrayList<>(dynamic);}
        public boolean addDynamicShortcuts(java.util.List<ShortcutInfo> s){added++;dynamic.addAll(s);return true;}
        public boolean updateShortcuts(java.util.List<ShortcutInfo> s){updated++;
          for(ShortcutInfo n:s)for(int i=0;i<dynamic.size();i++)if(dynamic.get(i).id.equals(n.id))dynamic.set(i,n);return true;}
        public void pushDynamicShortcut(ShortcutInfo s){pushed++;dynamic.removeIf(o->o.id.equals(s.id));dynamic.add(0,s);} }''',
    'android/widget/Toast.java': '''package android.widget; public class Toast {
        public static final int LENGTH_SHORT=0,LENGTH_LONG=1;
        public static final java.util.List<String> shown=new java.util.ArrayList<>();
        final String text; Toast(String text){this.text=text;}
        public static Toast makeText(android.content.Context c,CharSequence s,int length){return new Toast(String.valueOf(s));}
        public void show(){shown.add(text);} }''',
    'android/os/Process.java': '''package android.os; public class Process {
        public static long start=100_000; public static int killed;
        public static long getStartElapsedRealtime(){return start;} public static int myPid(){return 1;}
        public static void killProcess(int pid){killed++;} }''',
    'android/graphics/drawable/Icon.java': '''package android.graphics.drawable; public class Icon {
        public static Icon createWithResource(android.content.Context c,int r){return new Icon();} }''',
    'android/app/Activity.java': '''package android.app; public class Activity extends android.content.ContextWrapper {
        public boolean isInPictureInPictureMode(){return false;} public android.view.Window getWindow(){return null;}
        public boolean isFinishing(){return false;} }''',
    'android/app/Application.java': '''package android.app; public class Application extends android.content.ContextWrapper {
        public interface ActivityLifecycleCallbacks {
          void onActivityCreated(Activity a,android.os.Bundle b); void onActivityStarted(Activity a);
          void onActivityResumed(Activity a); void onActivityPaused(Activity a); void onActivityStopped(Activity a);
          void onActivitySaveInstanceState(Activity a,android.os.Bundle b); void onActivityDestroyed(Activity a);}
        public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks c){} }''',
    # The screen itself is UI; Settings only names its class.
    SETTINGS + 'SettingsActivity.java': '''package io.github.jordanwoodson.extension.shared.settings;
        public class SettingsActivity extends android.app.Activity {}''',
    SETTINGS + 'SettingsDialog.java': '''package io.github.jordanwoodson.extension.shared.settings;
        public class SettingsDialog {public static int shown; static void show(android.app.Activity a){shown++;}}''',
    # Production classes replace the doubles other host tests use.
    SETTINGS + 'Settings.java': None,
    PACKAGE + 'Logger.java': None,
    PACKAGE + 'Strings.java': None,
    # Package access for the probe, which lives in the default package.
    # What keeps a crash's text; tests/shared/test_crash_report.py runs the real one.
    SETTINGS + 'CrashReport.java': '''package io.github.jordanwoodson.extension.shared.settings;
        final class CrashReport {
          static final java.util.List<Throwable> kept=new java.util.ArrayList<>();
          static void keep(Throwable failure){kept.add(failure);throw new IllegalStateException("can't be kept");}
        }''',
    SETTINGS + 'Access.java': '''package io.github.jordanwoodson.extension.shared.settings;
        import java.lang.reflect.Field;
        public final class Access {
          public static java.util.List<Throwable> kept(){return CrashReport.kept;}
          public static Object parse(String json){return Registry.parse(json);}
          public static void install(Object registry)throws Exception{
            Field f=Settings.class.getDeclaredField("registry");f.setAccessible(true);f.set(null,registry);}
          public static void context(android.content.Context context)throws Exception{
            Field f=Settings.class.getDeclaredField("context");f.setAccessible(true);f.set(null,context);}
          public static boolean readable(Object r){return ((Registry)r).readable;}
          public static int size(Object r){return ((Registry)r).entries.size();}
          public static String name(Object r){Registry x=(Registry)r;return x.name+"\\u001f"+x.version+"\\u001f"+x.app;}
          public static String dump(Object r){
            StringBuilder out=new StringBuilder();
            for(Registry.Entry e:((Registry)r).entries){
              out.append(String.join("\\u001f",e.key,e.type,e.title,e.summary,e.section,String.valueOf(e.parent),
                e.defaultValue,String.valueOf(e.restart),String.valueOf(e.keepWhenPaused),String.valueOf(e.check),String.valueOf(e.font),
                String.join("\\u001e",e.choiceLabels),String.join("\\u001e",e.choiceValues)));
              out.append('\\n');}
            return out.toString();}
          public static String[][] entries(Object r){
            java.util.List<String[]> out=new java.util.ArrayList<>();
            for(Registry.Entry e:((Registry)r).entries)out.add(new String[]{e.key,e.type,e.defaultValue,
              e.choiceValues.length>1?e.choiceValues[e.choiceValues[0].equals(e.defaultValue)?1:0]:"",
              String.valueOf(e.restart),String.valueOf(e.keepWhenPaused)});
            return out.toArray(new String[0][]);}
          public static String getString(String key){return Settings.getString(key);}
          public static String storedString(String key){return Settings.storedString(Settings.registry().get(key));}
          public static java.util.List<String[]> problems(){return Settings.problems();}
          public static void putBoolean(String key,boolean value){Settings.putBoolean(key,value);}
          public static void putString(String key,String value){Settings.putString(key,value);}
          public static java.util.Map<String,String> values(){return Settings.values();}
          public static void putAll(java.util.Map<String,String> values){Settings.putAll(values);}
          public static void reset(){Settings.reset();}
          public static boolean pausedNow(){return Settings.pausedNow();}
          public static void open(android.content.Context from){Settings.open(from);}
          public static void resumed(android.app.Activity a){new ResumedActivityTracker().onActivityResumed(a);}
          public static void paused(android.app.Activity a){new ResumedActivityTracker().onActivityPaused(a);}
          public static boolean pauseRequested(){return Settings.pauseRequested();}
          public static boolean autoPaused(){return Settings.autoPaused();}
          public static String turnedOff(){Registry.Entry e=Settings.turnedOff();return e==null?null:e.key;}
          public static void announceAgain()throws Exception{
            Field f=Settings.class.getDeclaredField("pauseAnnounced");f.setAccessible(true);f.set(null,false);}
          public static void setPaused(boolean paused){Settings.setPaused(paused);}
          public static boolean restartNeeded(){return Settings.restartNeeded();}
          public static boolean stored(String key){return Settings.storedBoolean(Settings.registry().get(key));}
          public static String export(String pkg)throws Exception{return Backup.export(Settings.registry(),Settings.values(),pkg);}
          public static Object[] plan(String text)throws Exception{
            Backup.Plan p=Backup.plan(text,Settings.registry(),Settings.values());
            return new Object[]{p.app,p.changes,p.lines,p.unchanged,p.skipped};}
          public static String report(boolean paused,String appVersion,String device){
            return report(paused,appVersion,device,null);}
          public static String report(boolean paused,String appVersion,String device,String crash){
            return Report.url(Settings.registry(),Settings.values(),paused,appVersion,device,crash);}
          public static String reportSettings(boolean changedOnly){
            return Report.settings(Settings.registry(),Settings.values(),false,changedOnly);}
          public static void publishShortcut()throws Exception{
            java.lang.reflect.Method m=Settings.class.getDeclaredMethod("publishShortcut");m.setAccessible(true);m.invoke(null);}
          public static String[] iconAliases(){return new String[]{AppIcon.LURK,AppIcon.ORIGINAL};}
          public static java.util.List<String> notes(){return Settings.registry().notes;}
          public static boolean hasNews(){return Settings.hasNews(Settings.registry());}
          public static void newsSeen(){Settings.newsSeen(Settings.registry());}
          public static void iconInline(){AppIcon.background=Runnable::run;}
          public static boolean iconStart(){return AppIcon.apply(Settings.appContext());}
          public static void iconChanged(String key){AppIcon.changed(key);}
          public static String[][] texts(Object r){
            java.util.List<String[]> out=new java.util.ArrayList<>();
            for(Registry.Entry e:((Registry)r).entries){
              java.util.List<String> texts=new java.util.ArrayList<>(java.util.Arrays.asList(e.title,e.summary,e.section));
              texts.addAll(java.util.Arrays.asList(e.choiceLabels));out.add(texts.toArray(new String[0]));}
            return out.toArray(new String[0][]);}
          public static String[][] shown(Object r){
            java.util.List<String[]> out=new java.util.ArrayList<>();
            for(Registry.Entry e:((Registry)r).shown())out.add(new String[]{e.key,e.title,e.section,e.parent});
            return out.toArray(new String[0][]);}
          public static String language(){return Settings.language();}
          public static String keptWhenPaused(){
            StringBuilder out=new StringBuilder();
            for(Registry.Entry e:Settings.registry().entries)if(e.keepWhenPaused)out.append(e.key).append(',');
            return out.toString();}
        }''',
}

PROBE = r'''
import android.content.Context;
import android.content.SharedPreferences;
import io.github.jordanwoodson.extension.shared.ChatFilter;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.StreamFilter;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Access;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class SettingsProbe {
  /** SharedPreferences as Android implements it for the parts Settings uses: typed reads cast. */
  static class Preferences implements SharedPreferences {
    final Map<String,Object> values=new HashMap<>();
    final List<OnSharedPreferenceChangeListener> listeners=new ArrayList<>();
    int reads;
    public Map<String,?> getAll(){return new HashMap<>(values);}
    public String getString(String k,String d){reads++;Object v=values.get(k);return v==null?d:(String)v;}
    public int getInt(String k,int d){reads++;Object v=values.get(k);return v==null?d:(Integer)v;}
    public long getLong(String k,long d){reads++;Object v=values.get(k);return v==null?d:(Long)v;}
    public boolean getBoolean(String k,boolean d){reads++;Object v=values.get(k);return v==null?d:(Boolean)v;}
    public boolean contains(String k){return values.containsKey(k);}
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){listeners.add(l);}
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){listeners.remove(l);}
    public Editor edit(){
      Map<String,Object> pending=new HashMap<>();Set<String> removed=new HashSet<>();boolean[] clear={false};
      return new Editor(){
        public Editor putString(String k,String v){pending.put(k,v);return this;}
        public Editor putInt(String k,int v){pending.put(k,v);return this;}
        public Editor putLong(String k,long v){pending.put(k,v);return this;}
        public Editor putBoolean(String k,boolean v){pending.put(k,v);return this;}
        public Editor remove(String k){removed.add(k);return this;}
        public Editor clear(){clear[0]=true;return this;}
        public boolean commit(){
          Set<String> changed=new HashSet<>();
          // Android tells listeners of a clear with one null key, and only from Android 11 on; before that, nothing.
          boolean cleared=clear[0]&&android.os.Build.VERSION.SDK_INT>=30;
          if(clear[0])values.clear();
          for(String k:removed){if(values.remove(k)!=null)changed.add(k);}
          for(Map.Entry<String,Object> e:pending.entrySet()){values.put(e.getKey(),e.getValue());changed.add(e.getKey());}
          if(cleared)for(OnSharedPreferenceChangeListener l:new ArrayList<>(listeners))l.onSharedPreferenceChanged(Preferences.this,null);
          for(String k:changed)for(OnSharedPreferenceChangeListener l:new ArrayList<>(listeners))l.onSharedPreferenceChanged(Preferences.this,k);
          return true;}
        public void apply(){commit();}
      };}
  }

  static final Map<String,Preferences> FILES=new HashMap<>();
  static int checks;
  static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);checks++;}
  static Preferences prefs(){return FILES.computeIfAbsent("lurk_settings",n->new Preferences());}
  static String read(String path)throws Exception{return new String(Files.readAllBytes(Paths.get(path)),StandardCharsets.UTF_8);}
  static Object install(String json)throws Exception{Object r=Access.parse(json);Access.install(r);return r;}

  public static void main(String[] args)throws Exception{
    Context.preferences=name->FILES.computeIfAbsent(name,n->new Preferences());
    // App icon applies a change on a thread of its own; here on the caller's, so every scenario stays ordered.
    Access.iconInline();
    String[] a=args[0].split("\\|");
    switch(a[0]){
      case "registry":registry(a[1],a[2]);break;
      case "defaults":Access.context(new Context());defaults(read(a[1]));break;
      case "stored":Access.context(new Context());stored(read(a[1]));break;
      case "nocontext":nocontext(read(a[1]));break;
      case "empty":Access.context(new Context());empty(a.length>1?read(a[1]):null);break;
      case "chatfilter":Access.context(new Context());chatFilter();break;
      case "streamfilter":Access.context(new Context());streamFilter();break;
      case "news":Access.context(new Context());news();break;
      case "refusedtext":Access.context(new Context());refusedText();break;
      case "logger":logger();break;
      case "pause":Access.context(new Context());pause(read(a[1]));break;
      case "crash":crash();break;
      case "trial":trial();break;
      case "restart":Access.context(new Context());restart(read(a[1]));break;
      case "backup":Access.context(new Context());backup(read(a[1]));break;
      case "report":Access.context(new Context());report(read(a[1]));break;
      case "shortcut":shortcut();break;
      case "open":open();break;
      case "appicon":Access.context(new Context());appIcon(read(a[1]),Boolean.parseBoolean(a[2]));break;
      case "strings":Access.context(new Context());strings(read(a[1]),a[2]);break;
      case "stringspaused":Access.context(new Context());stringsPaused(read(a[1]),a[2]);break;
      case "sleeptimer":Access.context(new Context());sleepTimer();break;
      case "reset":Access.context(new Context());legacyReset();break;
      case "locked":locked();break;
      case "autopause":Access.context(new Context());autoPause(a[1]);break;
      default:throw new AssertionError(args[0]);
    }
    System.out.println("PASS settings "+a[0]+(a.length>1?" "+Paths.get(a[1]).getFileName():"")+": "+checks+" checks");
  }

  /** Registry.parse reads the JSON the patches wrote; Python compares every field with its own reading. */
  static void registry(String fixture,String dump)throws Exception{
    Object r=Access.parse(read(fixture));
    check(Access.readable(r),"registry unreadable");
    check(Access.size(r)>0,"registry empty");
    Files.write(Paths.get(dump),(Access.name(r)+"\n"+Access.dump(r)).getBytes(StandardCharsets.UTF_8));
  }

  /** With nothing stored, every registered key reads as its patch-time default. */
  static void defaults(String json)throws Exception{
    Object r=install(json);
    for(String[] e:Access.entries(r)){
      String key=e[0],type=e[1],def=e[2];
      check(Settings.isRegistered(key),key+" not registered");
      if(type.equals("switch")){
        check(def.equals("true")||def.equals("false"),key+": switch default "+def);
        check(Settings.isEnabled(key)==Boolean.parseBoolean(def),key+": default not read");
        check(Settings.getText(key).equals(def),key+": a switch's text is its default");
      }else{
        check(!Settings.isEnabled(key),key+": a "+type+" is not a switch");
        check(Access.getString(key).equals(def),key+": default "+def+" read as "+Access.getString(key));
        check(Settings.getText(key).equals(def),key+": text");
        int number;try{number=Integer.parseInt(def);}catch(NumberFormatException x){number=0;}
        check(Settings.getInt(key)==number,key+": number");
      }
    }
    unknownIsOff();
  }

  /** Values changed on the screen win over defaults; a value stored with the wrong type falls back. */
  static void stored(String json)throws Exception{
    Object r=install(json);
    Preferences p=prefs();
    for(String[] e:Access.entries(r)){
      String key=e[0],type=e[1],def=e[2],other=e[3];
      if(type.equals("switch")){
        boolean flipped=!Boolean.parseBoolean(def);
        p.edit().putBoolean(key,flipped).apply();
        check(Settings.isEnabled(key)==flipped,key+": stored switch not read");
        p.edit().putString(key,"oops").apply();
        check(Settings.isEnabled(key)==Boolean.parseBoolean(def),key+": wrongly typed switch didn't fall back");
      }else if(type.equals("choice")){
        check(!other.isEmpty(),key+": a choice needs two values");
        p.edit().putString(key,other).apply();
        check(Access.getString(key).equals(other),key+": stored choice not read");
        int number;try{number=Integer.parseInt(other);}catch(NumberFormatException x){number=0;}
        check(Settings.getInt(key)==number,key+": stored choice as a number");
        p.edit().putBoolean(key,true).apply();
        check(Access.getString(key).equals(def),key+": wrongly typed choice didn't fall back");
      }else{
        p.edit().putString(key,"a, b").apply();
        check(Settings.getText(key).equals("a, b"),key+": stored text not read");
      }
    }
    // Values stored for keys this registry doesn't have stay unread.
    p.edit().putBoolean("lurk_test_unregistered",true).putString("lurk_test_choice","5").apply();
    unknownIsOff();
  }

  /** Before the app has a Context (content providers, probes) the defaults apply. */
  static void nocontext(String json)throws Exception{
    Object r=install(json);
    for(String[] e:Access.entries(r)){
      if(e[1].equals("switch"))check(Settings.isEnabled(e[0])==Boolean.parseBoolean(e[2]),e[0]+": default without context");
      else check(Access.getString(e[0]).equals(e[2]),e[0]+": default without context");
    }
    unknownIsOff();
  }

  /** Any registry that can't be read in full is empty and turns everything off, whatever was stored. */
  static void empty(String valid)throws Exception{
    List<String> broken=new ArrayList<>(Arrays.asList(null,"","{","[]","{\"settings\":[]}","{\"settings\":{}}",
      "{\"name\":\"Lurk\",\"settings\":[{\"key\":\"a\"}]}"));
    if(valid!=null){
      // One damaged entry spoils the whole registry: all or nothing.
      broken.add(valid.replaceFirst("\"type\":\"switch\"","\"tipe\":\"switch\""));
      broken.add(valid.substring(0,valid.length()/2));
    }
    Set<String> keys=new TreeSet<>(Arrays.asList("lurk_test_on","block_ads","disable_analytics","sleep_timer","video_quality"));
    if(valid!=null)for(String[] e:Access.entries(Access.parse(valid)))keys.add(e[0]);
    Preferences p=prefs();
    for(String key:keys)p.edit().putBoolean(key,true).apply();
    for(String json:broken){
      Object r=install(json);
      check(!Access.readable(r),"readable: "+json);
      check(Access.size(r)==0,"entries survived: "+json);
      for(String key:keys){
        check(!Settings.isRegistered(key),key+" registered in a broken registry");
        check(!Settings.isEnabled(key),key+" on in a broken registry");
      }
      for(String key:keys)p.edit().putString(key,"5").apply();
      for(String key:keys){
        check(Access.getString(key).isEmpty(),key+": stored choice read from a broken registry");
        check(Settings.getInt(key)==0,key+": number from a broken registry");
        check(Settings.getText(key).isEmpty(),key+": text from a broken registry");
      }
      for(String key:keys)p.edit().putBoolean(key,true).apply();
    }
  }

  static String entry(String key,String type,String def,String parent){
    return "{\"key\":\""+key+"\",\"type\":\""+type+"\",\"title\":\""+key+"\",\"summary\":\"\",\"section\":\"Chat\","
      +"\"default\":\""+def+"\",\"parent\":"+(parent==null?"null":"\""+parent+"\"")+",\"restart\":false}";
  }

  /** Chat keyword lists are read once and kept until a Lurk setting changes; vibrating can't crash. */
  static void chatFilter()throws Exception{
    install("{\"name\":\"Lurk\",\"version\":\"1\",\"app\":\"Test\",\"settings\":["+String.join(",",
      entry("chat_keywords","switch","true",null),entry("chat_highlight_mentions","switch","true","chat_keywords"),
      entry("chat_highlight_words","text","","chat_keywords"),entry("chat_blocked_words","text","","chat_keywords"),
      entry("chat_blocked_users","text","","chat_keywords"),entry("lurk_test_other","switch","false",null))+"]}");
    Preferences p=prefs();
    check(Settings.changes()>=0,"preferences with listeners are watched");
    ChatFilter.Lists first=ChatFilter.lists("me","");
    p.reads=0;
    for(int i=0;i<100;i++)check(ChatFilter.lists("me","")==first,"lists rebuilt without a change");
    check(p.reads==0,"cached lists still read preferences "+p.reads+" times");
    p.edit().putString("chat_highlight_words","lurk").apply();
    ChatFilter.Lists changed=ChatFilter.lists("me","");
    check(changed!=first,"a changed highlight word kept the old lists");
    check(ChatFilter.classify("x","we lurk here",changed)==ChatFilter.HIGHLIGHT,"new word not highlighted");
    check(ChatFilter.classify("x","hi @me",changed)==ChatFilter.HIGHLIGHT,"mention not highlighted");
    p.edit().putBoolean("lurk_test_other",true).apply();
    ChatFilter.Lists unrelated=ChatFilter.lists("me","");
    check(ChatFilter.classify("x","we lurk here",unrelated)==ChatFilter.HIGHLIGHT,"unrelated change lost the word");
    // Chinese and Japanese have no spaces: their words count anywhere, and end a word in Latin letters.
    java.util.regex.Pattern words=ChatFilter.wordsPattern(ChatFilter.entries("剧透，lol, ネタバレ,C++,пять,𠮷"));
    for(String text:new String[]{"别剧透啊","剧透","哈哈LOL哈","lol","これはネタバレです","C++!","раз пять","在𠮷野家"})
      check(words.matcher(text).find(),"not found in "+text);
    for(String text:new String[]{"剧 透","lollipop","xlol","lol2","пятьдесят","C+"})check(!words.matcher(text).find(),"found in "+text);
    p.reads=0;
    check(ChatFilter.lists("me","")==unrelated&&p.reads==0,"lists not cached after an unrelated change");
    check(ChatFilter.lists("you","").self.equals("you"),"another account kept the old lists");
    p.edit().putBoolean("chat_highlight_mentions",false).apply();
    check(ChatFilter.classify("x","hi @you",ChatFilter.lists("you",""))==ChatFilter.NONE,"mentions switched off still highlight");
    // Preferences that take no listeners (probe doubles) are read for every message.
    Preferences deaf=new Preferences(){
      @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){throw new UnsupportedOperationException();}};
    Context.preferences=name->deaf;
    Access.context(new Context());
    check(Settings.changes()==-1,"unwatchable preferences reported as watched");
    deaf.values.put("chat_highlight_words","quiet");
    check(ChatFilter.classify("x","be quiet",ChatFilter.lists("me",""))==ChatFilter.HIGHLIGHT,"unwatched change missed");
    deaf.values.put("chat_highlight_words","loud");
    check(ChatFilter.classify("x","be quiet",ChatFilter.lists("me",""))==ChatFilter.NONE,"unwatched change missed twice");
    // An app without the VIBRATE permission: the highlight stays, the vibration is skipped.
    int[] attempts={0};
    android.os.Vibrator vibrator=new android.os.Vibrator(){
      @Override public boolean hasVibrator(){return true;}
      @Override public void vibrate(android.os.VibrationEffect e){attempts[0]++;throw new SecurityException("Requires VIBRATE permission");}
      @Override public void vibrate(long d){attempts[0]+=100;}};
    android.os.VibratorManager manager=new android.os.VibratorManager(){@Override public android.os.Vibrator getDefaultVibrator(){return vibrator;}};
    Context.services=type->type==android.os.VibratorManager.class?manager:null;
    ChatFilter.vibrate(new Context(),"message-1");
    check(attempts[0]==1,"vibrate was not attempted");
    // Android 7 (Kick) has no VibrationEffect class: the plain call, and nothing that needs it.
    int sdk=android.os.Build.VERSION.SDK_INT;
    android.os.Build.VERSION.SDK_INT=25;
    Context.services=type->type==android.os.Vibrator.class?vibrator:null;
    android.os.SystemClock.now+=60_000;
    ChatFilter.vibrate(new Context(),"message-2");
    android.os.Build.VERSION.SDK_INT=sdk;
    check(attempts[0]==101,"Android 7 didn't get the plain vibration: "+attempts[0]);
  }

  /** What a version changed is offered once after an update, never on the first version, and only when there is something. */
  static void news()throws Exception{
    install(versioned("1.0.0","\"First\""));
    check(!Access.hasNews(),"news on the first version seen");
    install(versioned("1.0.0","\"First\""));
    check(!Access.hasNews(),"news without an update");
    install(versioned("1.1.0","\"Added a thing\",\"Fixed a \\\"thing\\\"\""));
    check(Access.notes().equals(Arrays.asList("Added a thing","Fixed a \"thing\"")),"notes: "+Access.notes());
    check(Access.hasNews()&&Access.hasNews(),"no news after an update, or only until the list is drawn again");
    Access.newsSeen();
    check(!Access.hasNews(),"news again after it was read");
    install(versioned("1.2.0",""));
    check(!Access.hasNews(),"news without a change for the app");
    install(versioned("1.3.0","\"More\""));
    check(Access.hasNews(),"no news after a version that changed nothing");
    check(prefs().values.isEmpty(),"the version seen is stored with the settings, so an export would carry it");
  }

  static String versioned(String version,String notes){
    return "{\"name\":\"Lurk\",\"version\":\""+version+"\",\"app\":\"Test\",\"notes\":["+notes+"],\"settings\":["
      +entry("block_ads","switch","true",null)+"]}";
  }

  /** The check of a text setting, as the patch names it in the registry. */
  public static String onlyHttps(String text){return text.isEmpty()||text.startsWith("https://")?null:"Use https://";}

  /** Import leaves out a text its dialog would refuse, instead of reporting a change that does nothing. */
  @SuppressWarnings("unchecked")
  static void refusedText()throws Exception{
    install("{\"name\":\"Lurk\",\"version\":\"1\",\"app\":\"Test\",\"settings\":["
      +entry("lurk_url","text","",null).replace("\"restart\":false","\"restart\":false,\"check\":\"SettingsProbe#onlyHttps\"")+"]}");
    String file="{\"lurk\":1,\"app\":\"Test\",\"settings\":{\"lurk_url\":\"%s\"}}";
    Object[] bad=(Object[])Access.plan(String.format(file,"ftp://proxy"));
    check(((Map<String,String>)bad[1]).isEmpty()&&((List<String>)bad[4]).size()==1,"a refused text is imported");
    Object[] good=(Object[])Access.plan(String.format(file,"https://proxy"));
    check(((Map<String,String>)good[1]).size()==1&&((List<String>)good[4]).isEmpty(),"an accepted text is left out");
  }

  /** Hide streams: nothing while off or empty; channels by either name, whole categories, words in titles and tags. */
  static void streamFilter()throws Exception{
    install("{\"name\":\"Lurk\",\"version\":\"1\",\"app\":\"Test\",\"settings\":["+String.join(",",
      entry("stream_filter","switch","false",null),entry("stream_blocked_channels","text","","stream_filter"),
      entry("stream_blocked_categories","text","","stream_filter"),entry("stream_blocked_words","text","","stream_filter"))+"]}");
    Preferences p=prefs();
    p.edit().putString("stream_blocked_channels","@Some_Channel, Other Name").putString("stream_blocked_categories","Slots & Casino")
      .putString("stream_blocked_words","giveaway, 24/7").apply();
    check(!StreamFilter.active()&&!StreamFilter.hides("some_channel",null,null,null,null),"hides while the switch is off");
    p.edit().putBoolean("stream_filter",true).apply();
    check(StreamFilter.active(),"not active with the switch on");
    check(StreamFilter.hides("some_channel",null,null,null,null),"login with @ and capitals");
    check(StreamFilter.hides("x","OTHER NAME",null,null,null),"shown name");
    check(!StreamFilter.hides("some_channel2","Some","Slots",null,null),"part of a name or category");
    check(StreamFilter.hides("x","X","slots & casino",null,null),"category");
    check(StreamFilter.hides("x","X",null,"Big GIVEAWAY tonight",null),"word in the title");
    check(!StreamFilter.hides("x","X",null,"giveaways",null),"part of a word in the title");
    check(StreamFilter.hides("x","X",null,null,Arrays.asList(null,"English","24/7")),"word in a tag");
    check(!StreamFilter.hides(null,null,null,null,null),"nothing known about the item");
    p.edit().putString("stream_blocked_channels","").putString("stream_blocked_categories"," , ").putString("stream_blocked_words","").apply();
    check(!StreamFilter.active()&&!StreamFilter.hides("some_channel","","","",null),"empty lists still hide");
  }

  /** Logger.d follows the Debug logging switch; i, w and blocked always write; reading the switch can't recurse. */
  static void logger()throws Exception{
    List<String> lines=android.util.Log.lines;
    // No context and no registry: reading the switch logs on the way (no context, no registry) without recursing.
    Access.context(null);Access.install(null);Logger.refresh();
    Logger.d("before anything");
    check(!lines.contains("D/lurk: before anything"),"d wrote before the switch could be read");
    check(lines.contains("W/lurk: settings: no registry, every patch is off"),"a missing registry isn't reported: "+lines);
    Access.context(new Context());
    install("{\"name\":\"Lurk\",\"version\":\"1\",\"app\":\"Test\",\"settings\":["+entry("debug_logging","switch","false",null)+"]}");
    Logger.refresh();
    Settings.changes();
    Logger.d("off");Logger.i("info");Logger.w("warn");Logger.w("warn2",new RuntimeException());Logger.blocked("tracker");
    check(!lines.contains("D/lurk: off"),"d wrote while Debug logging is off");
    check(lines.containsAll(Arrays.asList("I/lurk: info","W/lurk: warn","W/lurk: warn2","I/lurk: blocked: tracker")),"always-on lines missing: "+lines);
    Access.putBoolean("debug_logging",true);
    Logger.d("on");
    check(lines.contains("D/lurk: on"),"d didn't write after Debug logging was turned on");
    prefs().edit().putBoolean("debug_logging",false).apply();
    Logger.d("off again");
    check(!lines.contains("D/lurk: off again"),"d kept writing after a change seen by the listener");
    // A registry that can't be read turns Debug logging off with everything else.
    prefs().edit().putBoolean("debug_logging",true).apply();
    install("{\"settings\":[{\"key\":\"debug_logging\"}]}");Logger.refresh();
    Logger.d("broken");
    check(!lines.contains("D/lurk: broken"),"d wrote with an unreadable registry");
  }

  static Preferences state(){return FILES.computeIfAbsent("lurk_state",n->new Preferences());}
  static String registry(String... entries){
    return "{\"name\":\"Lurk\",\"version\":\"1.12.0\",\"app\":\"Test\",\"settings\":["+String.join(",",entries)+"]}";
  }

  /** Pause Lurk: every switch off from the next start except the kept ones; nothing stored changes. */
  static void pause(String json)throws Exception{
    Object r=install(json);
    Preferences p=prefs();
    String kept=Access.keptWhenPaused();
    // Store the opposite of every default, so the paused reading can't be a default by accident.
    Map<String,Boolean> stored=new HashMap<>();
    for(String[] e:Access.entries(r))if(e[1].equals("switch")){boolean v=!Boolean.parseBoolean(e[2]);p.values.put(e[0],v);stored.put(e[0],v);}
    for(String[] e:Access.entries(r))if(e[1].equals("choice")&&!e[3].isEmpty())p.values.put(e[0],e[3]);
    for(String[] e:Access.entries(r))if(e[1].equals("text"))p.values.put(e[0],"a, b");
    state().values.put("paused",true);
    check(Access.pausedNow()&&Access.pauseRequested()&&!Access.autoPaused(),"paused state not read");
    for(String[] e:Access.entries(r)){
      if(e[1].equals("switch")){
        boolean keep=kept.contains(e[0]+",");
        check(Settings.isEnabled(e[0])==(keep&&stored.get(e[0])),e[0]+": paused reading "+Settings.isEnabled(e[0])+" keep="+keep);
        check(Access.stored(e[0])==stored.get(e[0]),e[0]+": pausing changed the stored value");
      }else if(e[0].equals("app_icon")){
        // The launcher entry isn't something the app does differently: pausing must not change the icon.
        check(Access.getString(e[0]).equals(e[3])&&Settings.getInt(e[0])==Integer.parseInt(e[3]),"App icon changed while paused");
      }else{
        // Patched code reads a paused choice or text as if its patch weren't there, the app's own behavior...
        check(Access.getString(e[0]).isEmpty()&&Settings.getInt(e[0])==0&&Settings.getText(e[0]).isEmpty(),
          e[0]+": paused, but patched code still reads "+Access.getString(e[0]));
        // ...while the screen, exports and the restart bar still see what is stored.
        String own=e[1].equals("text")?"a, b":e[3].isEmpty()?e[2]:e[3];
        check(Access.storedString(e[0]).equals(own)&&Access.values().get(e[0]).equals(own),e[0]+": pausing changed the stored value");
        check(Settings.isRegistered(e[0]),e[0]+": paused settings stay registered");
      }
    }
    // Unpausing applies from the next start: this process stays paused and needs a restart.
    Access.setPaused(false);
    check(Access.pausedNow()&&!Access.pauseRequested(),"unpausing applied at once");
    check(Access.restartNeeded(),"no restart offered after unpausing");
    for(String[] e:Access.entries(r))if(e[1].equals("switch")&&!kept.contains(e[0]+","))check(!Settings.isEnabled(e[0]),e[0]+" on before the restart");
    // Reset forgets the pause too.
    Access.setPaused(true);Access.reset();
    check(!Access.pauseRequested(),"reset kept the pause");
    check(p.values.isEmpty(),"reset kept settings: "+p.values);
  }

  /** Three crashes in a row within a minute of starting pause Lurk; later ones and a minute of running don't count. */
  static void crash()throws Exception{
    Context context=new Context();
    install(registry(entry("block_ads","switch","true",null)));
    List<Throwable> passedOn=new ArrayList<>();
    Thread.setDefaultUncaughtExceptionHandler((t,e)->passedOn.add(e));
    android.os.Process.start=100_000;android.os.SystemClock.now=105_000;
    Settings.init(context);
    Thread.UncaughtExceptionHandler guard=Thread.getDefaultUncaughtExceptionHandler();
    check(guard!=null&&!guard.getClass().getName().startsWith("SettingsProbe"),"no crash guard installed");
    Settings.init(context);
    check(Thread.getDefaultUncaughtExceptionHandler()==guard,"a second init wrapped the guard again");
    Preferences s=state();
    RuntimeException boom=new RuntimeException("boom");
    guard.uncaughtException(Thread.currentThread(),boom);
    check(passedOn.size()==1&&passedOn.get(0)==boom,"the crash wasn't passed on");
    check(Access.kept().equals(List.of(boom)),"the crash isn't kept for a problem report: "+Access.kept());
    check(s.getInt("crash_streak",0)==1&&!Access.pauseRequested(),"first early crash: "+s.values);
    guard.uncaughtException(Thread.currentThread(),boom);
    check(s.getInt("crash_streak",0)==2&&!Access.pauseRequested(),"second early crash: "+s.values);
    // A crash after the first minute doesn't count, and doesn't end the streak either.
    android.os.SystemClock.now=100_000+60_000;
    guard.uncaughtException(Thread.currentThread(),boom);
    check(s.getInt("crash_streak",0)==2,"a late crash counted");
    android.os.SystemClock.now=110_000;
    guard.uncaughtException(Thread.currentThread(),boom);
    check(Access.pauseRequested()&&Access.autoPaused(),"three early crashes didn't pause: "+s.values);
    check(s.getInt("crash_streak",0)==0,"the streak survived the pause");
    check(passedOn.size()==4,"crashes weren't all passed on");
    check(android.util.Log.lines.stream().anyMatch(l->l.startsWith("W/lurk: Lurk paused itself")),"auto-pause not logged");
    // Turning Pause Lurk off forgets that Lurk paused itself.
    Access.setPaused(false);
    check(!Access.autoPaused()&&!Access.pauseRequested(),"unpausing kept the auto-pause");
    // A run that lasts a minute ends the streak (the main-thread callback init scheduled).
    s.edit().putInt("crash_streak",2).apply();
    android.os.Handler.advance(60_000);
    check(s.getInt("crash_streak",-1)==0,"a minute of running didn't end the streak");
    check(android.os.Process.killed==0,"the guard killed the process itself despite a previous handler");
  }

  /** Two crashes in a row soon after a switch on trial turn that switch off, and only that one. */
  static void trial()throws Exception{
    install(registry(new String[]{entry("block_ads","switch","true",null),entry("native_player","switch","true",null)}));
    List<Throwable> passedOn=new ArrayList<>();
    Thread.setDefaultUncaughtExceptionHandler((t,e)->passedOn.add(e));
    android.os.Process.start=100_000;android.os.SystemClock.now=105_000;
    Settings.init(new Context());
    Thread.UncaughtExceptionHandler guard=Thread.getDefaultUncaughtExceptionHandler();
    Preferences s=state();
    // The guard passes a failed check on too: without this it would fail without a word.
    Thread.currentThread().setUncaughtExceptionHandler((t,e)->e.printStackTrace());
    RuntimeException boom=new RuntimeException("boom");
    List<String> shown=android.widget.Toast.shown;
    // A crash more than a minute after the last trial has nothing to do with it.
    Settings.onTrial("native_player");
    android.os.SystemClock.now+=60_000;
    guard.uncaughtException(Thread.currentThread(),boom);
    check(s.getInt("trial_streak_native_player",0)==0&&Settings.isEnabled("native_player"),"a crash after the trial counted: "+s.values);
    // The first counts, also long after the start, when it says nothing about pausing.
    android.os.SystemClock.now=900_000;
    Settings.onTrial("native_player");
    android.os.SystemClock.now+=59_000;
    guard.uncaughtException(Thread.currentThread(),boom);
    check(s.getInt("trial_streak_native_player",0)==1&&s.getInt("crash_streak",0)==0,"first crash on trial: "+s.values);
    check(Settings.isEnabled("native_player")&&Access.turnedOff()==null,"one crash turned the switch off");
    // A minute without one ends the count.
    Settings.onTrial("native_player");
    android.os.SystemClock.now+=60_000;
    android.os.Handler.advance(60_000);
    check(s.getInt("trial_streak_native_player",0)==0,"a minute of running didn't end the count: "+s.values);
    // Two in a row early after the start: the switch goes off before Lurk pauses itself.
    android.os.Process.start=android.os.SystemClock.now-5_000;
    Settings.onTrial("native_player");
    guard.uncaughtException(Thread.currentThread(),boom);
    check(s.getInt("crash_streak",0)==1,"an early crash on trial also counts towards the pause: "+s.values);
    guard.uncaughtException(Thread.currentThread(),boom);
    check(!Settings.isEnabled("native_player")&&"native_player".equals(Access.turnedOff()),"two crashes left the switch on: "+s.values);
    check(Settings.isEnabled("block_ads")&&!Access.pauseRequested()&&s.getInt("crash_streak",-1)==0,"more than the switch changed: "+s.values);
    check(android.util.Log.lines.stream().anyMatch(l->l.startsWith("W/lurk: Lurk turned native_player off")),"not logged");
    check(passedOn.size()==4,"crashes weren't all passed on");
    // Off, it is no longer to blame.
    guard.uncaughtException(Thread.currentThread(),boom);
    check(s.getInt("trial_streak_native_player",0)==0&&s.getInt("crash_streak",0)==1,"a switch that is off still counts: "+s.values);
    // The next start says so once.
    android.app.Activity first=new android.app.Activity();
    Access.resumed(first);
    check(shown.size()==1&&shown.get(0).equals("Lurk turned off “native_player” after Test crashed twice."),"notice: "+shown);
    Access.announceAgain();Access.paused(first);Access.resumed(first);
    check(shown.size()==1,"said again at the next start: "+shown);
    // Changed by hand, it is the user's choice again.
    Access.putBoolean("native_player",true);
    check(Settings.isEnabled("native_player")&&Access.turnedOff()==null,"turned on by hand");
    Access.putBoolean("native_player",false);
    check(Access.turnedOff()==null,"turned off by hand reads as Lurk's doing");
  }

  /** The restart bar: a restart-flagged setting or Pause Lurk differs from what the process started with. */
  static void restart(String json)throws Exception{
    Object r=install(json);
    String flagged=null,plain=null;
    for(String[] e:Access.entries(r)){
      if(!e[1].equals("switch"))continue;
      boolean restart=Boolean.parseBoolean(e[4]);
      if(restart&&flagged==null)flagged=e[0];
      if(!restart&&plain==null)plain=e[0];
    }
    check(!Access.restartNeeded(),"restart offered before any change");
    if(plain!=null){Access.putBoolean(plain,!Access.stored(plain));check(!Access.restartNeeded(),plain+" isn't read at startup");}
    if(flagged!=null){
      boolean was=Access.stored(flagged);
      Access.putBoolean(flagged,!was);check(Access.restartNeeded(),flagged+" changed without a restart offered");
      Access.putBoolean(flagged,was);check(!Access.restartNeeded(),flagged+" changed back, restart still offered");
    }
    Access.setPaused(true);check(Access.restartNeeded(),"pausing needs a restart");
    Access.setPaused(false);check(!Access.restartNeeded(),"unpausing again still offers a restart");
  }

  /** Export writes every setting; importing the same file changes nothing; changes, bad values and unknown keys are listed. */
  @SuppressWarnings("unchecked")
  static void backup(String json)throws Exception{
    Object r=install(json);
    Map<String,String> before=Access.values();
    String file=Access.export("app.test");
    org.json.JSONObject root=new org.json.JSONObject(file);
    check(root.getInt("lurk")==1&&root.getString("app").length()>0&&root.getString("package").equals("app.test"),"export header: "+file);
    org.json.JSONObject settings=root.getJSONObject("settings");
    check(settings.length()==Access.size(r),"export left settings out");
    for(String[] e:Access.entries(r)){
      Object v=settings.get(e[0]);
      check(e[1].equals("switch")?v instanceof Boolean:v instanceof String,e[0]+": exported as "+v.getClass().getSimpleName());
    }
    Object[] same=(Object[])Access.plan(file);
    check(((Map<String,String>)same[1]).isEmpty()&&(Integer)same[3]==Access.size(r)&&((List<String>)same[4]).isEmpty(),"re-importing an export changes something");
    // Change everything that can change, then import the export: every value comes back.
    Map<String,String> other=new LinkedHashMap<>();
    for(String[] e:Access.entries(r)){
      if(e[1].equals("switch"))other.put(e[0],String.valueOf(!Boolean.parseBoolean(before.get(e[0]))));
      else if(e[1].equals("choice")&&!e[3].isEmpty())other.put(e[0],before.get(e[0]).equals(e[3])?e[2]:e[3]);
      else if(e[1].equals("text"))other.put(e[0],"lurk test");
    }
    Access.putAll(other);
    check(!Access.values().equals(before),"putAll changed nothing");
    Object[] back=(Object[])Access.plan(file);
    Map<String,String> changes=(Map<String,String>)back[1];
    check(changes.size()==other.size(),"import would change "+changes.size()+" of "+other.size());
    check(((List<String>)back[2]).size()==changes.size(),"a change has no line");
    Access.putAll(changes);
    check(Access.values().equals(before),"export, change, import didn't restore every value");
    // Values a setting can't take and keys this build doesn't have are left out, and say so.
    String firstSwitch=null,firstChoice=null;
    for(String[] e:Access.entries(r)){if(firstSwitch==null&&e[1].equals("switch"))firstSwitch=e[0];if(firstChoice==null&&e[1].equals("choice"))firstChoice=e[0];}
    settings.put(firstSwitch,"maybe");
    if(firstChoice!=null)settings.put(firstChoice,"no such choice");
    settings.put("lurk_test_unknown",true);
    Object[] odd=(Object[])Access.plan(root.toString());
    List<String> skipped=(List<String>)odd[4];
    check(skipped.contains("lurk_test_unknown"),"unknown key not listed: "+skipped);
    check(skipped.size()==(firstChoice==null?2:3),"bad values not listed: "+skipped);
    check(((Map<String,String>)odd[1]).isEmpty(),"bad values would change something");
    // Strings for switches and numbers for choices are what people type when editing a file.
    settings=new org.json.JSONObject().put(firstSwitch,String.valueOf(!Boolean.parseBoolean(before.get(firstSwitch))).toUpperCase());
    Object[] typed=(Object[])Access.plan(new org.json.JSONObject().put("lurk",1).put("settings",settings).toString());
    check(((Map<String,String>)typed[1]).size()==1,"\"TRUE\"/\"FALSE\" for a switch not taken");
    for(String bad:new String[]{"","[]","{}","{\"lurk\":2,\"settings\":{}}","{\"lurk\":1}","not json"}){
      try{Access.plan(bad);check(false,"not a settings file, but read: "+bad);}catch(org.json.JSONException expected){checks++;}
    }
  }

  /** A screen of the app shown in this language comes to the front. */
  static void screen(String tag){
    android.app.Activity activity=new android.app.Activity();
    activity.locale=Locale.forLanguageTag(tag);
    Access.resumed(activity);
  }
  static android.os.LocaleList list(String tags){
    return new android.os.LocaleList(Arrays.stream(tags.split(",")).map(Locale::forLanguageTag).toArray(Locale[]::new));
  }
  /** The same, for a person whose languages are {@code asked}: Android gives the app {@code given}. */
  static void screen(String asked,String given){
    android.os.LocaleList.asked=list(asked);
    android.app.Activity activity=new android.app.Activity();
    activity.locales=list(given);
    Access.resumed(activity);
  }
  static boolean logged(String part){
    for(String line:android.util.Log.lines)if(line.contains(part))return true;
    return false;
  }
  static String keys(String[][] entries){
    StringBuilder out=new StringBuilder();
    for(String[] e:entries)out.append(e[0]).append(',');
    return out.toString();
  }

  /** An app in {@code tag} shows the settings by the title in that language, sections and children in place. */
  static void order(Object r,String tag,String[][] texts,String english)throws Exception{
    screen(tag);
    String[][] shown=Access.shown(r);
    List<String> all=new ArrayList<>(Arrays.asList(keys(shown).split(","))),before=new ArrayList<>(Arrays.asList(english.split(",")));
    check(!all.equals(before),tag+" keeps the English order");
    Collections.sort(all);Collections.sort(before);
    check(all.equals(before),"the "+tag+" order loses or repeats a setting");
    java.text.Collator collator=java.text.Collator.getInstance(Locale.forLanguageTag(tag));
    List<String> sections=new ArrayList<>(),englishSections=new ArrayList<>();
    for(String[] entry:texts)if(!englishSections.contains(entry[2]))englishSections.add(entry[2]);
    String[] last=null;
    for(int i=0;i<shown.length;i++){
      String[] e=shown[i];
      if(sections.isEmpty()||!sections.get(sections.size()-1).equals(e[2])){check(!sections.contains(e[2]),"section "+e[2]+" is split");sections.add(e[2]);last=null;}
      if(e[3]!=null){
        // Only the parent and its other children come before a child, back to the parent.
        int j=i-1;while(j>=0&&e[3].equals(shown[j][3]))j--;
        check(j>=0&&shown[j][0].equals(e[3]),e[0]+" isn't under "+e[3]);
        continue;
      }
      if(last!=null)check(collator.compare(Strings.t(last[1]),Strings.t(e[1]))<=0,Strings.t(last[1])+" is before "+Strings.t(e[1]));
      last=e;
    }
    check(sections.equals(englishSections),"sections moved: "+sections);
  }

  /**
   * Lurk's texts follow the language the app is shown in and the Language choice; a language without a file, a text
   * without a translation and a file that can't be used all show English; what is data stays English.
   */
  @SuppressWarnings("unchecked")
  static void strings(String json,String assets)throws Exception{
    android.content.res.AssetManager.root=Paths.get(assets);
    Object r=install(json);
    org.json.JSONObject spanish=new org.json.JSONObject(read(assets+"/lurk/strings-es.json"));
    String[][] texts=Access.texts(r);
    String english=keys(Access.shown(r));
    String export=Access.export("app.test"),report=Access.report(false,"31.7.0","Android 16 (API 36), Google Pixel Test");
    String settingsReport=Access.reportSettings(false);

    // An app shown in English: nothing is read, nothing changes.
    check(!Strings.translated()&&Strings.locale().getLanguage().equals("en"),"an English app isn't in English");
    for(String[] entry:texts)for(String text:entry)check(Strings.t(text).equals(text),"English changed: "+text);
    check(Strings.format("%s settings","Lurk").equals("Lurk settings"),"English format");
    check(Strings.t(null)==null&&Strings.t("").isEmpty(),"null or empty text");
    check(android.content.res.AssetManager.opened.isEmpty(),"English read "+android.content.res.AssetManager.opened);

    // Before any screen, the app's own language decides.
    Context.appLocale=Locale.forLanguageTag("es-VE");Strings.refresh();
    check(Strings.translated()&&Strings.locale().toLanguageTag().equals("es-VE"),"a Spanish app before its first screen");
    Context.appLocale=Locale.forLanguageTag("it-IT");Strings.refresh();
    check(!Strings.translated(),"an Italian app before its first screen");
    Context.appLocale=Locale.US;Strings.refresh();

    // Spanish, whatever the country: every title and summary has its translation, and that is what shows.
    for(String tag:new String[]{"es-VE","es-US","es-ES","es-419","es"}){
      screen(tag);
      check(Strings.translated()&&Strings.locale().toLanguageTag().equals(tag),tag+" isn't in Spanish");
      for(String[] entry:texts){
        check(spanish.has(entry[0]),"no Spanish title for: "+entry[0]);
        check(entry[1].isEmpty()||spanish.has(entry[1]),"no Spanish summary for: "+entry[1]);
        check(spanish.has(entry[2]),"no Spanish section for: "+entry[2]);
        for(String text:entry)check(Strings.t(text).equals(spanish.optString(text,text)),tag+" shows "+Strings.t(text)+" for "+text);
      }
      check(Strings.format("%s settings","Lurk").equals(String.format(spanish.getString("%s settings"),"Lurk")),tag+" format");
      check(Strings.t("lurk test, not a text of Lurk").equals("lurk test, not a text of Lurk"),"an unknown text isn't shown as it is");
    }
    // The file is read once per language tag, not once per text.
    check(android.content.res.AssetManager.opened.size()<=15,"read too often: "+android.content.res.AssetManager.opened.size());

    // Simplified Chinese, by script: a region that writes Simplified, a named script whatever the region, plain zh, and
    // a tag with the extensions Android adds for regional preferences.
    org.json.JSONObject chinese=new org.json.JSONObject(read(assets+"/lurk/strings-zh-Hans.json"));
    for(String tag:new String[]{"zh-CN","zh-Hans","zh-Hans-CN","zh-SG","zh-MY","zh","zh-Hans-SG","zh-Hans-MY","zh-Hans-HK","zh-Hans-TW","zh-Hans-CN-u-mu-celsius","zh-CN-u-fw-mon"}){
      screen(tag);
      check(Strings.translated()&&Strings.locale().toLanguageTag().equals(tag),tag+" isn't in Simplified Chinese");
      for(String[] entry:texts){
        check(chinese.has(entry[0])&&(entry[1].isEmpty()||chinese.has(entry[1]))&&chinese.has(entry[2]),"no Chinese text for: "+entry[0]);
        for(String text:entry)check(Strings.t(text).equals(chinese.optString(text,text)),tag+" shows "+Strings.t(text)+" for "+text);
      }
      check(Strings.format("%s settings","Lurk").equals("Lurk 设置"),tag+" format");
    }

    // Languages Lurk has no file for are English, and say nothing in the log. Traditional Chinese is one of them.
    for(String tag:new String[]{"it-IT","pt-BR","en-GB","de","ja-JP","und","zh-TW","zh-HK","zh-MO","zh-Hant","zh-Hant-TW","zh-Hant-HK","zh-Hant-MO","zh-Hant-CN","zh-Hant-MY","zh-TW-u-mu-celsius"}){
      screen(tag);
      check(!Strings.translated()&&Strings.locale().getLanguage().equals("en"),tag+" isn't in English");
      for(String[] entry:texts)check(Strings.t(entry[0]).equals(entry[0]),tag+" changed "+entry[0]);
    }
    check(!logged("strings:"),"a language without a file is logged: "+android.util.Log.lines);

    // An app without resources in the first language asked for (Rumble in Chinese) is given the next one or English,
    // moved to the front of the same list. Lurk shows the first one when it has it, else what the app shows.
    for(String[] c:new String[][]{{"zh-Hans-CN,en-US","en-US,zh-Hans-CN","zh-Hans-CN"},{"zh-CN,es-US,en-US","es-US,zh-CN,en-US","zh-CN"},
        {"zh-Hant-TW,en-US","en-US,zh-Hant-TW","en"},{"it-IT,es-VE","es-VE,it-IT","es-VE"},{"en-US,zh-Hans-CN","en-US,zh-Hans-CN","en"},
        {"zh-Hans-CN,en-US","es-ES,zh-Hans-CN,en-US","es-ES"},{"zh-Hans-CN,en-US","es-ES","es-ES"}}){
      screen(c[0],c[1]);
      check(Strings.locale().toLanguageTag().equals(c[2])&&Strings.translated()==!c[2].equals("en"),c[0]+" given "+c[1]+" shows "+Strings.locale());
    }
    android.os.LocaleList.asked=list("en-US");
    screen("en-US");

    // The order: English as the registry has it; a translation by the title shown, sections and children in place.
    check(keys(Access.shown(r)).equals(english),"the English order changed");
    order(r,"zh-Hans-CN",texts,english);
    order(r,"es-VE",texts,english);

    // What is data stays as it is: the exported file, the bug report.
    check(Access.export("app.test").equals(export),"the exported file changes with the language");
    check(Access.report(false,"31.7.0","Android 16 (API 36), Google Pixel Test").equals(report),"the bug report changes with the language");
    check(Access.reportSettings(false).equals(settingsReport),"the report's settings change with the language");

    // The import plan is for a person: translated titles and values.
    String firstSwitch=null,title=null;
    String[][] entries=Access.entries(r);
    for(int i=0;i<entries.length;i++)if(firstSwitch==null&&entries[i][1].equals("switch")){firstSwitch=entries[i][0];title=texts[i][0];}
    boolean was=Access.stored(firstSwitch);
    Access.putBoolean(firstSwitch,!was);
    Object[] plan=(Object[])Access.plan(export);
    String line=((List<String>)plan[2]).get(0);
    check(line.equals(spanish.getString(title)+": "+spanish.getString(was?"off":"on")+" → "+spanish.getString(was?"on":"off")),"import line: "+line);
    Access.putBoolean(firstSwitch,was);

    // The Language choice: there in every app, System default, and applied at once without a restart.
    check(Settings.isRegistered(Strings.KEY)&&Access.language().equals(Strings.SYSTEM),"no Language choice at System default");
    boolean restart=true;List<String> choices=new ArrayList<>();
    for(String[] e:Access.entries(r))if(e[0].equals(Strings.KEY)){restart=Boolean.parseBoolean(e[4]);check(e[1].equals("choice"),"Language isn't a choice");}
    check(!restart,"Language asks for a restart");
    org.json.JSONArray list=new org.json.JSONObject(json).getJSONArray("settings");
    for(int i=0;i<list.length();i++){
      org.json.JSONObject o=list.getJSONObject(i);
      if(!o.getString("key").equals(Strings.KEY))continue;
      check(o.getString("section").equals("Advanced"),"Language isn't under Advanced");
      org.json.JSONArray c=o.getJSONArray("choices");
      for(int j=0;j<c.length();j++)choices.add(c.getJSONArray(j).getString(0)+"="+c.getJSONArray(j).getString(1));
    }
    check(choices.equals(Arrays.asList("System default=system","English=en","Español=es","Français=fr","简体中文=zh-Hans")),"Language choices: "+choices);
    check(Strings.t("English").equals("English")&&Strings.t("Español").equals("Español")&&Strings.t("简体中文").equals("简体中文"),"a language's own name is translated");
    Access.putString(Strings.KEY,"en");
    check(!Strings.translated()&&Strings.t(title).equals(title),"English chosen in a Spanish app");
    check(keys(Access.shown(r)).equals(english),"English chosen: the order isn't the English one");
    screen("en-US");
    Access.putString(Strings.KEY,"es");
    check(Strings.translated()&&Strings.t(title).equals(spanish.getString(title)),"Español chosen in an English app");
    screen("it-IT");
    check(Strings.translated()&&Strings.locale().getLanguage().equals("es"),"a screen changed the chosen language");
    check(new org.json.JSONObject(Access.export("app.test")).getJSONObject("settings").getString(Strings.KEY).equals("es"),"the choice isn't exported");
    // Named by the person, Simplified Chinese shows in an app in Traditional too.
    screen("zh-Hant-TW");
    Access.putString(Strings.KEY,Strings.SYSTEM);
    check(!Strings.translated(),"System default in a Traditional Chinese app");
    Access.putString(Strings.KEY,"zh-Hans");
    check(Strings.t(title).equals(chinese.getString(title)),"简体中文 chosen in a Traditional Chinese app");
    screen("it-IT");
    Access.putString(Strings.KEY,Strings.SYSTEM);
    check(!Strings.translated(),"System default in an Italian app");
    screen("es-US");
    check(Strings.translated(),"System default in a Spanish app");
    // Import and Reset to defaults change it too.
    Access.putAll(Collections.singletonMap(Strings.KEY,"en"));
    check(!Strings.translated(),"an imported Language didn't apply");
    Access.reset();
    check(Access.language().equals(Strings.SYSTEM)&&Strings.translated(),"Reset to defaults kept the Language");

    // Files that can't be used: wrong placeholders show the English text, unreadable JSON shows English, both say so
    // once in the log; a file for the country is used before the language's.
    java.nio.file.Path odd=Files.createTempDirectory("lurk-strings");
    Files.createDirectories(odd.resolve("lurk"));
    Files.write(odd.resolve("lurk/strings-xx.json"),"{\"%s settings\":\"%d roto\",\"Back\":\"Atrás xx\",\"Save\":\"\"}".getBytes(StandardCharsets.UTF_8));
    Files.write(odd.resolve("lurk/strings-yy.json"),"not json".getBytes(StandardCharsets.UTF_8));
    Files.write(odd.resolve("lurk/strings-es-MX.json"),"{\"Back\":\"Regresar\"}".getBytes(StandardCharsets.UTF_8));
    android.content.res.AssetManager.root=odd;
    screen("xx");
    check(Strings.t("Back").equals("Atrás xx")&&Strings.t("Save").equals("Save"),"a partly translated file");
    check(Strings.format("%s settings","Lurk").equals("Lurk settings"),"wrong placeholders: "+Strings.format("%s settings","Lurk"));
    check(logged("strings: bad placeholders"),"wrong placeholders aren't logged");
    screen("yy");
    check(!Strings.translated()&&Strings.t("Back").equals("Back"),"an unreadable file");
    check(logged("strings: unreadable texts for yy"),"an unreadable file isn't logged");
    android.content.res.AssetManager.opened.clear();
    screen("zz-ZZ");
    check(Strings.t("Back").equals("Back"),"a language without a file");
    check(android.content.res.AssetManager.opened.equals(Arrays.asList("lurk/strings-zz-ZZ.json","lurk/strings-zz.json")),"files tried: "+android.content.res.AssetManager.opened);
    check(Strings.t("Save").equals("Save")&&android.content.res.AssetManager.opened.size()==2,"a missing file is tried again for every text");
    screen("es-MX");
    check(Strings.t("Back").equals("Regresar"),"the country's file isn't used first");
    // A tag that names no file never reaches the assets.
    android.content.res.AssetManager.opened.clear();
    Access.putString(Strings.KEY,"../../x");
    check(Strings.t("Back")!=null&&!android.content.res.AssetManager.opened.toString().contains(".."),"a stored value named a path: "+android.content.res.AssetManager.opened);
    Access.putString(Strings.KEY,Strings.SYSTEM);

    // Search compares without case or accents.
    check(Strings.fold("Sesión ÑANDÚ Über").equals("sesion nandu uber")&&Strings.fold(null).isEmpty()&&Strings.fold("Chat 7TV").equals("chat 7tv"),"fold");
    check(Strings.words("  Hide  CLIPS ").equals(Arrays.asList("hide","clips"))&&Strings.words(" ").isEmpty()&&Strings.words("don't 1.5x").equals(Arrays.asList("don't","1.5x")),"search words");
    // Chinese is typed without spaces, also next to Latin letters and digits, where the texts have one.
    check(Strings.fold("画中画").equals("画中画")&&Strings.words("隐藏剪辑").equals(Arrays.asList("隐藏剪辑")),"Chinese search words");
    check(Strings.words("7TV表情 默认10秒").equals(Arrays.asList("7tv","表情","默认","10","秒")),"mixed search words: "+Strings.words("7TV表情 默认10秒"));
  }

  /** Pause Lurk turns patches off, not the language: a chosen language still shows while paused. */
  static void stringsPaused(String json,String assets)throws Exception{
    android.content.res.AssetManager.root=Paths.get(assets);
    install(json);
    prefs().values.put(Strings.KEY,"es");
    state().values.put("paused",true);
    check(Access.pausedNow(),"paused state not read");
    check(Access.getString(Strings.KEY).isEmpty()||Access.getString(Strings.KEY).equals("0"),"the test expects a paused choice to read as nothing: "+Access.getString(Strings.KEY));
    check(Access.language().equals("es")&&Strings.translated(),"Pause Lurk changed the language");
    check(!Strings.t("Pause %s").equals("Pause %s"),"the pause row isn't translated while paused");
  }

  /** The bug report URL: the form, the app, versions, device and every switch, never what was typed into a list. */
  static void report(String json)throws Exception{
    Object r=install(json);
    String text=null;
    for(String[] e:Access.entries(r))if(e[1].equals("text")){text=e[0];Access.putString(e[0],"secretword, other");}
    String url=Access.report(false,"31.7.0","Android 16 (API 36), Google Pixel Test");
    check(url.startsWith("https://github.com/jordanwoodson/lurk-morphe-patches/issues/new?template=bug_report.yml&"),"form URL: "+url);
    check(url.length()<=7000,"report URL too long: "+url.length());
    check(!url.contains("&logs="),"a report without a crash fills in the log field");
    String crash="Crash on 2026-12-22 10:00\njava.lang.Error\n"+"  at a.b.c(SourceFile:1)\n".repeat(400);
    String crashed=Access.report(false,"31.7.0","Android 16 (API 36), Google Pixel Test",crash);
    check(crashed.length()<=7000,"report URL with a crash too long: "+crashed.length());
    String logs=java.net.URLDecoder.decode(crashed.substring(crashed.indexOf("&logs=")+6),"UTF-8");
    check(crash.startsWith(logs)&&logs.contains("java.lang.Error\n  at a.b.c")&&logs.endsWith(")"),"the crash is cut at a line: "+logs);
    Map<String,String> query=new HashMap<>();
    for(String part:url.substring(url.indexOf('?')+1).split("&")){
      String[] kv=part.split("=",2);
      check(!kv[1].contains("+")&&!kv[1].contains(" "),"unencoded "+kv[0]);
      query.put(kv[0],java.net.URLDecoder.decode(kv[1],"UTF-8"));
    }
    String app=new org.json.JSONObject(json).getString("app");
    check(query.get("app").equals(app),"app field: "+query.get("app"));
    String lurk=new org.json.JSONObject(json).optString("version");
    check(query.get("versions").startsWith(app+" 31.7.0, Lurk v"+lurk),"versions field: "+query.get("versions"));
    check(query.get("device").equals("Android 16 (API 36), Google Pixel Test"),"device field");
    String patches=query.get("patches");
    for(String[] e:Access.entries(r)){
      if(!e[1].equals("switch"))continue;
      String list=Access.stored(e[0])?"- On: ":"- Off: ";
      String line=patches.substring(patches.indexOf(list));
      line=line.substring(0,line.indexOf('\n'));
      check((", "+line.substring(list.length())+",").contains(", "+e[0]+","),e[0]+" not listed under "+list.trim());
    }
    check(!url.contains("secretword")&&!patches.contains("secretword"),"a list's words went into the report");
    if(text!=null)check(patches.contains("Lists filled in: ")&&patches.contains(text),"filled-in list not named");
    check(patches.contains("- Pause Lurk: off"),"pause state missing");
    check(Access.reportSettings(true).startsWith("Patches selected"),"changed-only variant");
  }

  /**
   * The launcher shortcut. Android 11+: pushed to the top on every start, over the app's own conversation shortcuts.
   * Older: added once, updated when its label or the app/Lurk version changed.
   */
  // Where the screen opens: its own activity, or a dialog over the app's when the installed manifest lacks it.
  static void open()throws Exception{
    Class<?> dialog=Class.forName("io.github.jordanwoodson.extension.shared.settings.SettingsDialog");
    java.lang.reflect.Field shown=dialog.getField("shown");
    android.app.Activity activity=new android.app.Activity();
    Access.open(activity);
    check(Context.started==1&&shown.getInt(null)==0,"declared: the settings activity starts");
    android.content.pm.PackageManager.declared=false;
    Access.open(activity);
    check(Context.started==1&&shown.getInt(null)==1,"not declared (mount install): a dialog over the activity");
    Access.open(new Context());
    check(Context.started==1&&shown.getInt(null)==1,"not declared and no activity open: nothing, and no crash");
    Access.resumed(activity);
    Access.open(new Context());
    check(Context.started==1&&shown.getInt(null)==2,"not declared, from the application: over the resumed activity");
    Access.paused(activity);
    android.content.pm.PackageManager.declared=true;
    Context.refuses=true;
    Access.open(activity);
    check(shown.getInt(null)==3,"declared but Android refuses to start it: the dialog");
    Context.refuses=false;
    Access.open(null);
    System.out.println("ok  the screen opens as a dialog when the manifest has no settings activity");
  }
  static void shortcut()throws Exception{
    android.content.pm.ShortcutManager pushing=new android.content.pm.ShortcutManager();
    Context.services=type->type==android.content.pm.ShortcutManager.class?pushing:null;
    Access.context(new Context());
    install(registry(entry("block_ads","switch","true",null)));
    android.os.Build.VERSION.SDK_INT=36;
    Access.publishShortcut();
    for(int i=0;i<5;i++){
      android.content.pm.ShortcutInfo whisper=new android.content.pm.ShortcutInfo.Builder(new Context(),"whisper_"+i).build();
      pushing.pushDynamicShortcut(whisper);
    }
    check(!pushing.dynamic.get(0).getId().equals("lurk_settings"),"the conversation shortcuts are on top");
    Access.publishShortcut();
    check(pushing.pushed==7&&pushing.added==0&&pushing.updated==0,"Android 11+: pushed on every start");
    check(pushing.dynamic.get(0).getId().equals("lurk_settings")&&pushing.dynamic.get(0).getRank()==0,"pushed back on top");
    check(pushing.dynamic.stream().filter(s->s.getId().equals("lurk_settings")).count()==1,"one Lurk shortcut");
    check(pushing.dynamic.get(0).getShortLabel().toString().equals("Lurk")&&pushing.dynamic.get(0).getLongLabel().toString().equals("Lurk settings"),"pushed labels");

    android.os.Build.VERSION.SDK_INT=29;
    android.content.pm.ShortcutManager manager=new android.content.pm.ShortcutManager();
    Context.services=type->type==android.content.pm.ShortcutManager.class?manager:null;
    Access.publishShortcut();
    check(manager.added==1&&manager.updated==0,"first start: added "+manager.added+" updated "+manager.updated);
    check(manager.dynamic.get(0).getShortLabel().toString().equals("Lurk")&&manager.dynamic.get(0).getLongLabel().toString().equals("Lurk settings"),"labels");
    Access.publishShortcut();
    check(manager.added==1&&manager.updated==0,"an unchanged shortcut was published again");
    manager.dynamic.get(0).longLabel="Lurk settings (old)";
    Access.publishShortcut();
    check(manager.updated==1&&manager.dynamic.get(0).getLongLabel().toString().equals("Lurk settings"),"an old label wasn't refreshed");
    android.content.pm.PackageManager.versionName="31.8.0";
    Access.publishShortcut();
    check(manager.updated==2,"an app update didn't refresh the shortcut");
    Access.publishShortcut();
    check(manager.added==1&&manager.updated==2,"refreshed again without a change");
    check(manager.pushed==0,"pushed before Android 11");
    // A root mount install keeps the original manifest, without the settings activity: a shortcut would open
    // nothing, so none is published and one an earlier version published is removed. Both Android paths.
    android.content.pm.PackageManager.declared=false;
    int lines=android.util.Log.lines.size();
    Access.publishShortcut();Access.publishShortcut();
    check(manager.removed==1&&manager.dynamic.isEmpty()&&manager.added==1&&manager.updated==2,"before Android 11: the dead shortcut stayed: "+manager.dynamic.size());
    android.os.Build.VERSION.SDK_INT=36;
    Context.services=type->type==android.content.pm.ShortcutManager.class?pushing:null;
    Access.publishShortcut();
    check(pushing.pushed==7&&pushing.removed==1&&pushing.dynamic.stream().noneMatch(s->s.getId().equals("lurk_settings")),"Android 11+: the dead shortcut stayed or was pushed again");
    check(pushing.dynamic.size()==5,"the app's own shortcuts were removed too");
    check(android.util.Log.lines.subList(lines,android.util.Log.lines.size()).stream().filter(l->l.startsWith("I/lurk: settings: the installed app doesn't declare the settings activity")).count()==1,"said once");
    android.content.pm.PackageManager.declared=true;
    Access.publishShortcut();
    check(pushing.pushed==8&&pushing.dynamic.get(0).getId().equals("lurk_settings"),"published again once the activity exists");
  }

  static String choice(String key,String def,String... values){
    StringBuilder choices=new StringBuilder();
    for(String v:values)choices.append(choices.length()==0?"":",").append("[\"").append(v).append("\",\"").append(v).append("\"]");
    return entry(key,"choice",def,null).replace("\"restart\":false","\"restart\":false,\"choices\":["+choices+"]");
  }

  /** The sleep timer follows changes made on the settings screen, which only reach it through Settings. */
  static void sleepTimer()throws Exception{
    install(registry(choice("sleep_timer","0","0","15","30","60","120")));
    Settings.changes();
    int[] pauses={0};Object player=new Object();
    io.github.jordanwoodson.extension.shared.SleepTimer.setPauseAction(()->{pauses[0]++;io.github.jordanwoodson.extension.shared.SleepTimer.onStop(player);});
    Runnable play=()->{io.github.jordanwoodson.extension.shared.SleepTimer.onPlay(player);android.os.Handler.advance(0);};
    long minute=60_000;
    // Off to 30 while something plays: it counts from the change.
    play.run();android.os.Handler.advance(10*minute);
    Access.putString("sleep_timer","30");
    android.os.Handler.advance(29*minute);check(pauses[0]==0,"paused before its time");
    android.os.Handler.advance(minute);check(pauses[0]==1,"a time chosen while playing never paused: "+pauses[0]);
    // 30, then Off, then 60: the first deadline is gone, the pause comes 60 minutes after the last change.
    play.run();android.os.Handler.advance(5*minute);
    Access.putString("sleep_timer","0");android.os.Handler.advance(5*minute);
    Access.putString("sleep_timer","60");android.os.Handler.advance(25*minute);
    check(pauses[0]==1,"the 30 minutes chosen first still paused after Off");
    android.os.Handler.advance(35*minute);check(pauses[0]==2,"60 minutes after the last change: "+pauses[0]);
    // 15 to 120: not at 15.
    Access.putString("sleep_timer","15");play.run();android.os.Handler.advance(5*minute);
    Access.putString("sleep_timer","120");android.os.Handler.advance(60*minute);
    check(pauses[0]==2,"a longer time chosen later still paused at the shorter one");
    android.os.Handler.advance(60*minute);check(pauses[0]==3,"120 minutes after the change: "+pauses[0]);
    // Turned off just before it runs out: nothing.
    play.run();android.os.Handler.advance(119*minute);
    Access.putString("sleep_timer","0");android.os.Handler.advance(10*minute);
    check(pauses[0]==3,"Off on the screen still paused");
    // Reset to defaults cancels it too, also where clearing the preferences tells listeners nothing.
    for(int sdk:new int[]{36,29}){
      android.os.Build.VERSION.SDK_INT=sdk;
      Access.putString("sleep_timer","15");play.run();android.os.Handler.advance(5*minute);
      Access.reset();android.os.Handler.advance(30*minute);
      check(pauses[0]==3,"a reset left the timer running on Android SDK "+sdk);
    }
    android.os.Build.VERSION.SDK_INT=36;
    check(android.widget.Toast.shown.size()==3&&android.widget.Toast.shown.get(0).startsWith("Sleep timer"),"one notice per pause: "+android.widget.Toast.shown);
  }

  /** Reset to defaults before Android 11: clearing the preferences notifies nobody, so Settings does. */
  static void legacyReset()throws Exception{
    android.os.Build.VERSION.SDK_INT=29;
    String lurk=Access.iconAliases()[0],original=Access.iconAliases()[1];
    android.content.pm.PackageManager.components.put(lurk,true);
    android.content.pm.PackageManager.components.put(original,false);
    android.content.pm.ShortcutManager shortcuts=new android.content.pm.ShortcutManager();
    Context.services=type->type==android.content.pm.ShortcutManager.class?shortcuts:null;
    install(registry(entry("chat_keywords","switch","true",null),entry("chat_highlight_words","text","","chat_keywords"),
      entry("debug_logging","switch","false",null),choice("app_icon","0","0","1")));
    Settings.changes();
    Access.putString("chat_highlight_words","lurk");Access.putString("app_icon","1");Access.putBoolean("debug_logging",true);
    ChatFilter.Lists before=ChatFilter.lists("me","");
    check(ChatFilter.classify("x","we lurk here",before)==ChatFilter.HIGHLIGHT,"word highlighted before the reset");
    List<String> calls=android.content.pm.PackageManager.calls;
    check(calls.equals(Arrays.asList("enable OriginalIcon","disable LurkIcon")),"original icon chosen: "+calls);
    calls.clear();
    long changes=Settings.changes();
    Access.reset();
    check(prefs().values.isEmpty(),"reset kept values");
    check(Settings.changes()>changes,"a reset on Android 10 didn't count as a change");
    ChatFilter.Lists after=ChatFilter.lists("me","");
    check(after!=before&&ChatFilter.classify("x","we lurk here",after)==ChatFilter.NONE,"the keyword lists outlived the reset");
    check(calls.equals(Arrays.asList("enable LurkIcon","disable OriginalIcon")),"the launcher entry didn't go back to Lurk's icon: "+calls);
    Logger.d("after reset");
    check(!android.util.Log.lines.contains("D/lurk: after reset"),"Debug logging outlived the reset");
    android.os.Build.VERSION.SDK_INT=36;
  }

  /**
   * A start before the first unlock after the device restarted (a push message can cause one): Android refuses
   * credential-protected preferences with an IllegalStateException until the unlock.
   */
  static void locked()throws Exception{
    java.util.function.Function<String,SharedPreferences> unlocked=Context.preferences;
    Context.preferences=name->{throw new IllegalStateException("SharedPreferences in credential encrypted storage are not available until after user (id 0) is unlocked");};
    String lurk=Access.iconAliases()[0],original=Access.iconAliases()[1];
    android.content.pm.PackageManager.components.put(lurk,false);
    android.content.pm.PackageManager.components.put(original,true);
    android.content.pm.PackageManager.states.put(original,1);android.content.pm.PackageManager.states.put(lurk,2);
    android.content.pm.ShortcutManager shortcuts=new android.content.pm.ShortcutManager();
    Context.services=type->type==android.content.pm.ShortcutManager.class?shortcuts:null;
    install(registry(entry("block_ads","switch","true",null),entry("chat_keywords","switch","false",null),
      entry("debug_logging","switch","false",null).replace("\"restart\":false","\"restart\":false,\"keep\":true"),
      choice("app_icon","0","0","1"),choice("sleep_timer","30","0","30")));
    // What the user had chosen, unreadable for now.
    prefs().values.put("block_ads",false);prefs().values.put("debug_logging",true);prefs().values.put("app_icon","1");
    state().values.put("paused",true);
    Thread.UncaughtExceptionHandler previous=Thread.getDefaultUncaughtExceptionHandler();
    List<Throwable> passedOn=new ArrayList<>();
    Thread.setDefaultUncaughtExceptionHandler((t,e)->passedOn.add(e));
    Settings.init(new Context());
    Thread.sleep(300);
    check(!Settings.ready()&&Settings.changes()==-1,"locked storage counted as readable");
    check(Settings.isEnabled("block_ads")&&!Settings.isEnabled("chat_keywords")&&Settings.getInt("sleep_timer")==30,"the defaults apply while locked");
    check(!Access.pausedNow()&&!Access.restartNeeded(),"pause state while locked");
    Logger.d("locked");
    check(!android.util.Log.lines.contains("D/lurk: locked"),"Debug logging's default while locked");
    check(android.content.pm.PackageManager.calls.isEmpty(),"the launcher entry was changed from a default: "+android.content.pm.PackageManager.calls);
    check(shortcuts.pushed==1,"the shortcut needs no stored value");
    Thread.getDefaultUncaughtExceptionHandler().uncaughtException(Thread.currentThread(),new RuntimeException("boom"));
    check(passedOn.size()==1,"a crash while locked wasn't passed on");
    // Unlocked: the stored values are read, and nothing from the locked reads was kept.
    Context.preferences=unlocked;
    check(Settings.ready()&&Settings.changes()>=0,"readable after the unlock");
    check(Access.pausedNow(),"the pause wasn't read after the unlock");
    check(!Settings.isEnabled("block_ads"),"paused after the unlock");
    Logger.d("unlocked");
    check(android.util.Log.lines.contains("D/lurk: unlocked"),"Debug logging kept the locked default");
    check(Settings.getInt("app_icon")==1&&!Access.iconStart()&&android.content.pm.PackageManager.calls.isEmpty(),"the launcher entry after the unlock");
    Thread.setDefaultUncaughtExceptionHandler(previous);
  }

  /** The first screen of a start that runs paused because Lurk paused itself says so, once. */
  static void autoPause(String kind)throws Exception{
    install(registry(entry("block_ads","switch","true",null)));
    state().values.put("paused",true);
    if(kind.equals("auto"))state().values.put("auto_paused",true);
    List<String> shown=android.widget.Toast.shown;
    android.app.Activity first=new android.app.Activity();
    if(kind.equals("settings")){
      state().values.put("auto_paused",true);
      first=new io.github.jordanwoodson.extension.shared.settings.SettingsActivity();
    }
    Access.resumed(first);
    if(kind.equals("auto")){
      check(shown.size()==1&&shown.get(0).equals("Lurk paused itself after 3 crashes. Turn it back on in Lurk settings."),"auto-pause notice: "+shown);
    }else check(shown.isEmpty(),kind+": a notice though "+(kind.equals("manual")?"the user paused Lurk":"the settings screen says it itself")+": "+shown);
    Access.resumed(new android.app.Activity());Access.paused(first);Access.resumed(first);
    check(shown.size()==(kind.equals("auto")?1:0),"said more than once per start: "+shown);
  }

  /**
   * Lurk icon's App icon choice against the app's registry: the patch declares two launcher aliases, Lurk's enabled
   * and the original disabled. Whatever happens, the chosen one is enabled before the other is disabled, so the
   * app always keeps a launcher entry, and a start leaves exactly one enabled.
   */
  static void appIcon(String json,boolean selected)throws Exception{
    install(json);
    // Settings.init starts watching the settings, which is how a change on the screen reaches App icon.
    Settings.changes();
    check(Settings.isRegistered("app_icon")==selected,"app_icon registration disagrees with the launcher aliases");
    if(!selected){
      // A user can install a build without Lurk icon over one that had it.
      prefs().edit().putString("app_icon","1").commit();
      Access.iconChanged("app_icon");
      check(!Access.iconStart()&&android.content.pm.PackageManager.calls.isEmpty(),"changed an unpatched launcher");
      return;
    }
    check(Arrays.asList(Settings.choiceValues("app_icon")).equals(Arrays.asList("0","1"))
      &&Arrays.asList(Settings.choiceLabels("app_icon")).equals(Arrays.asList("Lurk","Original")),"App icon's choices");
    check(Settings.getInt("app_icon")==0,"App icon doesn't start at Lurk's icon");
    String lurk=Access.iconAliases()[0],original=Access.iconAliases()[1];
    Map<String,Integer> states=android.content.pm.PackageManager.states;
    List<String> calls=android.content.pm.PackageManager.calls;
    android.content.pm.ShortcutManager shortcuts=new android.content.pm.ShortcutManager();
    Context.services=type->type==android.content.pm.ShortcutManager.class?shortcuts:null;
    // As patched: Lurk's entry is the launcher's.
    android.content.pm.PackageManager.components.put(lurk,true);
    android.content.pm.PackageManager.components.put(original,false);
    check(!Access.iconStart()&&calls.isEmpty(),"a start as patched changed the entries: "+calls);

    // Original, chosen on the screen: its entry first, then Lurk's off; the settings shortcut is published again.
    Access.putString("app_icon","1");
    check(calls.equals(Arrays.asList("enable OriginalIcon","disable LurkIcon")),"to the original icon: "+calls);
    check(shortcuts.pushed==1,"the settings shortcut wasn't published again with the new entry");
    calls.clear();
    check(!Access.iconStart()&&calls.isEmpty(),"the next start changed the entries again: "+calls);
    Access.putString("app_icon","0");
    check(calls.equals(Arrays.asList("enable LurkIcon","disable OriginalIcon")),"back to Lurk's icon: "+calls);
    calls.clear();

    // A start repairs any other state, for either choice.
    states.put(original,1);
    check(Access.iconStart()&&calls.equals(Arrays.asList("disable OriginalIcon")),"both enabled: "+calls);
    calls.clear();
    states.put(lurk,2);
    check(Access.iconStart()&&calls.equals(Arrays.asList("enable LurkIcon")),"neither enabled: "+calls);
    calls.clear();
    prefs().edit().putString("app_icon","1").commit();
    calls.clear();
    states.put(original,2);states.put(lurk,2);
    check(Access.iconStart()&&calls.equals(Arrays.asList("enable OriginalIcon")),"neither enabled, original chosen: "+calls);
    calls.clear();
    states.put(lurk,1);
    check(Access.iconStart()&&calls.equals(Arrays.asList("disable LurkIcon")),"both enabled, original chosen: "+calls);
    calls.clear();

    // Android refusing to enable the chosen entry leaves the enabled one alone.
    android.content.pm.PackageManager.refuse=lurk;
    int lines=android.util.Log.lines.size();
    Access.putString("app_icon","0");
    check(calls.isEmpty()&&states.get(original)==1,"the original entry was disabled though Lurk's couldn't be enabled: "+calls);
    check(android.util.Log.lines.subList(lines,android.util.Log.lines.size()).stream().anyMatch(l->l.startsWith("W/lurk: app icon:")),
      "the refusal wasn't logged");
    android.content.pm.PackageManager.refuse=null;
    check(Access.iconStart()&&calls.equals(Arrays.asList("enable LurkIcon","disable OriginalIcon")),"the next start: "+calls);
    calls.clear();

    // Other settings leave the entries alone; Reset to defaults (Android reports a cleared file as a null key) doesn't.
    Access.putString("app_icon","1");
    calls.clear();
    Access.putBoolean("debug_logging",true);
    Access.iconChanged("debug_logging");
    check(calls.isEmpty(),"another setting changed the entries: "+calls);
    Access.reset();
    calls.clear();
    states.put(lurk,2);states.put(original,1);
    Access.iconChanged(null);
    check(calls.equals(Arrays.asList("enable LurkIcon","disable OriginalIcon")),"a reset didn't go back to Lurk's icon: "+calls);
    calls.clear();

    // A root mount install keeps the original manifest: no aliases, so nothing is changed and it says so once.
    android.content.pm.PackageManager.components.clear();
    Access.putString("app_icon","1");
    check(!Access.iconStart()&&calls.isEmpty(),"changed entries a mount install doesn't have: "+calls);
    check(android.util.Log.lines.stream().filter(l->l.startsWith("W/lurk: app icon: the installed app has no Lurk launcher entries")).count()==1,
      "a mount install wasn't logged once: "+android.util.Log.lines);

    // Without Lurk icon there is no choice, and the launcher entries are never touched.
    android.content.pm.PackageManager.components.put(lurk,true);
    android.content.pm.PackageManager.components.put(original,false);
    states.put(lurk,2);states.put(original,1);
    install(registry(entry("debug_logging","switch","false",null)));
    check(!Access.iconStart()&&calls.isEmpty(),"touched the entries without Lurk icon: "+calls);
    prefs().edit().putString("app_icon","0").apply();
    Access.iconChanged("app_icon");
    check(calls.isEmpty(),"a stored App icon value changed the entries without Lurk icon: "+calls);
  }

  static void unknownIsOff(){
    for(String key:new String[]{"lurk_test_unregistered","lurk_test_choice",""}){
      check(!Settings.isRegistered(key),key+" registered");
      check(!Settings.isEnabled(key),key+" on without registration");
      check(Access.getString(key).isEmpty()&&Settings.getText(key).isEmpty(),key+" has a value without registration");
      check(Settings.getInt(key)==0,key+" has a number without registration");
    }
  }
}
'''


def registry_from_apk(apk):
    """The registry JSON the settings patch put into Settings.registryJson(), from the APK's dex files."""
    with zipfile.ZipFile(apk) as archive:
        for name in sorted(n for n in archive.namelist() if re.fullmatch(r'classes\d*\.dex', n)):
            data = archive.read(name)
            start = data.find(b'{"name":"Lurk","version":')
            if start < 0:
                continue
            raw = data[start:data.index(b'\0', start)].replace(b'\xc0\x80', b'\0')
            # Dex strings are MUTF-8: characters outside the BMP are two encoded surrogates.
            return raw.decode('utf-8', 'surrogatepass').encode('utf-16', 'surrogatepass').decode('utf-16')
    raise SystemExit(f'{apk}: no Lurk settings registry in the dex files')


def without_notes(text):
    """The registry JSON without the release notes, which change with every release and aren't settings."""
    start = text.find('"notes":')
    if start < 0:
        return text
    _, end = json.JSONDecoder().raw_decode(text, start + len('"notes":'))
    return text[:start] + text[end + 1:]


def check_layout(app, root):
    """The order and shape SettingsScreen.json() promises."""
    assert root['name'] == 'Lurk' and isinstance(root['version'], str), app
    assert root['app'] and isinstance(root['settings'], list) and root['settings'], f'{app}: no settings'
    entries = root['settings']
    keys = [entry['key'] for entry in entries]
    assert len(keys) == len(set(keys)), f'{app}: duplicate keys {sorted(k for k in keys if keys.count(k) > 1)}'
    by_key = {entry['key']: entry for entry in entries}
    top = []
    for index, entry in enumerate(entries):
        key = entry['key']
        assert re.fullmatch(r'[a-z0-9_]+', key), f'{app}: key {key!r}'
        assert entry['type'] in ('switch', 'choice', 'text'), f'{app} {key}: type'
        assert entry['title'].strip() and isinstance(entry['summary'], str), f'{app} {key}: title or summary'
        assert entry['section'] in SECTIONS, f'{app} {key}: unknown section {entry["section"]}'
        assert isinstance(entry['restart'], bool), f'{app} {key}: restart flag'
        assert isinstance(entry['default'], str), f'{app} {key}: default'
        if entry['type'] == 'switch':
            assert entry['default'] in ('true', 'false'), f'{app} {key}: switch default'
        else:
            assert 'keep' not in entry, f'{app} {key}: only a switch can be kept on while paused'
        assert entry.get('keep', False) in (True, False), f'{app} {key}: keep flag'
        if entry['type'] == 'choice':
            values = [value for _, value in entry['choices']]
            assert len(values) >= 2 and len(set(values)) == len(values), f'{app} {key}: choices'
            assert entry['default'] in values, f'{app} {key}: default {entry["default"]} is not a choice'
            assert entry.get('font') in [None, *values], f'{app} {key}: its font file value is not a choice'
        else:
            assert 'font' not in entry, f'{app} {key}: a font file on a {entry["type"]}'
            assert 'choices' not in entry, f'{app} {key}: choices on a {entry["type"]}'
        parent = entry['parent']
        if parent is None:
            top.append(entry)
            continue
        assert parent in by_key, f'{app} {key}: parent {parent} is not registered'
        assert by_key[parent]['parent'] is None, f'{app} {key}: parent {parent} has a parent itself'
        assert by_key[parent]['type'] != 'text', f'{app} {key}: parent {parent} is a text'
        assert by_key[parent]['section'] == entry['section'], f'{app} {key}: not in its parent\'s section'
        # Only the parent and its other children come before it, back to the parent.
        between = entries[keys.index(parent) + 1:index]
        assert all(other['parent'] == parent for other in between), f'{app} {key}: not right after {parent}'
    order = [(SECTIONS.index(entry['section']), entry['title']) for entry in top]
    assert order == sorted(order), f'{app}: top-level entries not in section, then title order'


def compare_dump(app, root, dump):
    lines = Path(dump).read_text(encoding='utf-8').split('\n')
    assert lines[0] == '\x1f'.join([root['name'], root['version'], root['app']]), f'{app}: header {lines[0]!r}'
    expected = []
    for entry in root['settings']:
        choices = entry.get('choices', [])
        expected.append('\x1f'.join([
            entry['key'], entry['type'], entry['title'], entry['summary'], entry['section'],
            'null' if entry['parent'] is None else entry['parent'],
            entry['default'], str(entry['restart']).lower(), str(entry.get('keep', False)).lower(), entry.get('check', 'null'),
            entry.get('font', 'null'),
            '\x1e'.join(label for label, _ in choices),
            '\x1e'.join(value for _, value in choices)]))
    actual = [line for line in lines[1:] if line]
    for want, got in zip(expected, actual):
        assert want == got, f'{app}: Java read\n  {got!r}\nPython read\n  {want!r}'
    assert len(expected) == len(actual), f'{app}: Java read {len(actual)} entries, the JSON has {len(expected)}'


def compare_checks(app, root):
    """Every text setting's check names a method the extension has. A wrong name is silent: it accepts any text."""
    for entry in root['settings']:
        if 'check' not in entry:
            continue
        name, _, method = entry['check'].partition('#')
        source = HERE.parents[1] / 'extensions/shared/src/main/java' / (name.replace('.', '/') + '.java')
        assert source.is_file(), f'{app} {entry["key"]}: no class {name}'
        assert re.search(rf'public static String {method}\(String \w+\)', source.read_text(encoding='utf-8')), \
            f'{app} {entry["key"]}: {name} has no public static String {method}(String)'


def icon_selected(apk):
    """Both activity aliases must be present together in the compiled manifest's string pool."""
    with zipfile.ZipFile(apk) as archive:
        manifest = archive.read('AndroidManifest.xml')
    def present(name):
        alias = 'io.github.jordanwoodson.extension.shared.settings.' + name
        return any(alias.encode(encoding) in manifest for encoding in ('utf-8', 'utf-16-le'))
    selected = present('LurkIcon')
    assert selected == present('OriginalIcon'), f'{apk}: incomplete launcher aliases'
    return selected


def main(argv):
    if argv[:1] == ['--update']:
        REGISTRIES.mkdir(exist_ok=True)
        for apk in argv[1:]:
            text = registry_from_apk(apk)
            root = json.loads(text)
            check_layout(root['app'], root)
            target = REGISTRIES / f'{root["app"].lower()}.json'
            target.write_text(without_notes(text) + '\n', encoding='utf-8')
            print(f'wrote {target.relative_to(HERE.parents[1])} ({len(root["settings"])} settings)')
        return
    partial = argv[:1] == ['--partial']
    if partial:
        argv = argv[1:]
        if not argv:
            raise SystemExit('--partial requires a patched APK')
    sources, apks = {}, {}
    if argv:
        for apk in argv:
            text = registry_from_apk(apk)
            sources[json.loads(text)['app'].lower()] = text
            apks[json.loads(text)['app'].lower()] = apk
    else:
        for path in sorted(REGISTRIES.glob('*.json')):
            sources[path.stem] = path.read_text(encoding='utf-8').strip()
        assert set(sources) == {'twitch', 'kick', 'rumble'}, f'stored registries: {sorted(sources)}'
    with tempfile.TemporaryDirectory(prefix='lurk-settings-') as scratch:
        scenarios, roots = [], {}
        for app, text in sources.items():
            root = json.loads(text)
            check_layout(app, root)
            roots[app] = root
            fixture = Path(scratch) / f'{app}.json'
            fixture.write_text(text, encoding='utf-8')
            icon = app not in apks or icon_selected(apks[app])
            assert partial or icon, f'{app}: expected Lurk icon in a default or full selection'
            scenarios += [f'registry|{fixture}|{Path(scratch) / (app + ".dump")}', f'defaults|{fixture}',
                          f'stored|{fixture}', f'nocontext|{fixture}', f'empty|{fixture}', f'pause|{fixture}',
                          f'restart|{fixture}', f'backup|{fixture}', f'report|{fixture}', f'appicon|{fixture}|{icon}']
            # The texts as the settings patch writes them into the app, from the APK when there is one.
            assets = Path(scratch) / f'{app}-assets'
            (assets / 'lurk').mkdir(parents=True)
            for tag, language in test_strings.languages().items():
                written = json.dumps(test_strings.app_table(language, root), ensure_ascii=False)
                if app in apks:
                    with zipfile.ZipFile(apks[app]) as archive:
                        name = f'assets/lurk/strings-{tag}.json'
                        assert name in archive.namelist(), f'{app}: the APK has no {name}'
                        packed = archive.read(name).decode('utf-8')
                    assert json.loads(packed) == json.loads(written), \
                        f'{app}: {name} in the APK differs from {tag}.json for this registry'
                    written = packed
                (assets / 'lurk' / f'strings-{tag}.json').write_text(written, encoding='utf-8')
            scenarios += [f'strings|{fixture}|{assets}', f'stringspaused|{fixture}|{assets}']
        scenarios += ['empty', 'chatfilter', 'streamfilter', 'refusedtext', 'news', 'logger', 'crash', 'trial', 'shortcut', 'open', 'sleeptimer', 'reset', 'locked',
                      'autopause|auto', 'autopause|manual', 'autopause|settings']
        run('SettingsProbe', ['settings/Settings.java', 'settings/Registry.java', 'settings/ResumedActivityTracker.java',
                              'settings/Backup.java', 'settings/Report.java', 'settings/AppIcon.java', 'Logger.java',
                              'Strings.java', 'ChatFilter.java', 'StreamFilter.java', 'SleepTimer.java'],
            PROBE, scenarios, extra=JSON_DOUBLE | ANDROID)
        for app, root in roots.items():
            compare_dump(app, root, Path(scratch) / f'{app}.dump')
            compare_checks(app, root)
            print(f'PASS {app}: {len(root["settings"])} settings, layout and Java/Python reading agree')


if __name__ == '__main__':
    main(sys.argv[1:])
