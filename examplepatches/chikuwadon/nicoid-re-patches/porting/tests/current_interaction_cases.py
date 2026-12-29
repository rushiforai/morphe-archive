"""Host tests of selected current interaction helpers using real candidate DEX.

The old full workflows remain historical tests for earlier UI contracts. Only
interactions proven here are migrated. All untouched fixtures stay available.
"""
import ast
import os
from pathlib import Path
import subprocess

OWNERS={'Dev117','Dev119','PlaylistUrlParser','VideoMenu274','AppResume253','ResumeModes272','ResumeGuard273'}
EXACT={'e/e/a/ListActions$Action'}
METHODS={
    'Dev119': {'shouldRetain'},
    'VideoMenu274': {'publish','nativeId','settingId','lambda$0','lambda$1','lambda$2','lambda$3'},
}


def select_methods(owner,c):
    if owner not in METHODS:
        return
    c.parseData()
    targets=METHODS[owner]
    c.data.methods=[m for m in c.data.methods if m.id.name.decode() in targets]
    if {m.id.name.decode() for m in c.data.methods}!=targets:
        raise ValueError('current interaction helper method missing: '+owner)


def source_dict(path, name):
    tree=ast.parse(path.read_text(encoding='utf8'))
    (node,)=(
        n for n in tree.body if isinstance(n,ast.Assign)
        and len(n.targets)==1 and isinstance(n.targets[0],ast.Name)
        and n.targets[0].id==name
    )
    return ast.literal_eval(node.value)


def put(folder,name,source):
    p=folder/name
    p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text(source,encoding='utf8')
    return p


def stub(folder,name,source):
    pkg,cls=name.rsplit('.',1)
    return put(folder,Path(*pkg.split('.'))/(cls+'.java'),'package '+pkg+';\n'+source)


def run_group(folder,cp,files,owners):
    subprocess.run(['javac','-cp',cp,'-d',folder,*files],check=True,timeout=30)
    for owner in owners:
        subprocess.run(['java','-Xverify:all','-cp',os.pathsep.join((str(folder),cp)),owner],check=True,timeout=15)


def run_interaction_cases(rev,tmp,cp):
    source=rev.parents[1]/'porting/tests'
    folder=tmp/'current-cache-url';folder.mkdir()
    files=[source/'Regression136.java',rev/'v1.10.4/PlaylistUrlParserTest.java']
    # The original Lifecycle136 truth table, but calls actual DEX.
    files.append(put(folder,'ScreenOff136.java','''
public class ScreenOff136 {
 public static void main(String[] args) {
  for(int flags=0;flags<16;flags++) {
   boolean enabled=(flags&1)!=0,interactive=(flags&2)!=0,playing=(flags&4)!=0,finishing=(flags&8)!=0;
   if(e.e.a.Dev119.shouldRetain(enabled,interactive,playing,finishing)!=(flags==5))
    throw new AssertionError("screen-off truth table "+flags);
  }
  System.out.println("PASS current screen-off truth table: 16 cases");
 }
}
'''))
    run_group(folder,cp,files,['e.e.a.Regression136','e.e.a.PlaylistUrlParserTest','ScreenOff136'])

    run_menu_cases(rev,tmp,cp)
    run_resume_cases(rev,tmp,cp)

def run_menu_cases(rev,tmp,cp):
    folder=tmp/'current-menu';folder.mkdir()
    old=rev/'v2.0.6-dev.13/tests'
    stubs=source_dict(old/'menu_test.py','SOURCES')
    # Android has always taken Context and a real listener interface. The
    # original Java-only fixtures used shortened spellings. Preserve the
    # preference and account spies, use actual projected Action instead.
    del stubs['e.e.a.ListActions']
    stubs['android.content.Context']='public class Context {}'
    stubs['android.app.Activity']=stubs['android.app.Activity'].replace('class Activity {','class Activity extends android.content.Context {')
    for n,fn in (('MenuOptions119','prefs'),('MenuEditor120','order')):
        v=stubs['e.e.a.'+n]
        stubs['e.e.a.'+n]=v.replace(fn+'(android.app.Activity a) {',fn+'(android.content.Context c) { android.app.Activity a=(android.app.Activity)c;')
    stubs['android.view.MenuItem']=stubs['android.view.MenuItem'].replace('Click listener','OnMenuItemClickListener listener').replace('interface Click { boolean click(', 'interface OnMenuItemClickListener { boolean onMenuItemClick(')
    files=[stub(folder,key,text) for key,text in stubs.items()]
    fixture=(old/'VideoMenu274Test.java').read_text(encoding='utf8')
    # Menu id=7 is now the popup action; native id=9 order=5 is the
    # Watch Later/mylist-add operation (registered 0x46e4 in MenuOptions119).
    # The removed old contextual alias is still checked by the old runner.
    old_expected='equal(VideoMenu274.nativeId(new Item(9, 2, "Popup")), 9);\n        equal(VideoMenu274.nativeId(new Item(9, 5, "Remove from mylist")), REMOVE_MYLIST);'
    if fixture.count(old_expected)!=1:raise ValueError('old menu ID fixture changed')
    fixture=fixture.replace(old_expected,
        'equal(VideoMenu274.nativeId(new Item(7, 2, "Popup")), 9);\n'
        '        equal(VideoMenu274.nativeId(new Item(9, 2, "Other")), 7);\n'
        '        equal(VideoMenu274.nativeId(new Item(9, 5, "Watch later")), 0x46e4);')
    fixture=fixture.replace('ListActions.Action','ListActions$Action').replace('Click listener','OnMenuItemClickListener listener').replace('Click next','OnMenuItemClickListener next').replace('.listener.click(','.listener.onMenuItemClick(')
    files.append(put(folder,'VideoMenu274Test.java',fixture))
    run_group(folder,cp,files,['e.e.a.VideoMenu274Test'])

def run_resume_cases(rev,tmp,cp):
    source=rev.parents[1]/'porting/tests'
    folder=tmp/'current-resume-intent';folder.mkdir()
    stubs=source_dict(rev/'v2.0.6-dev.11/tests/run_resume_test.py','stubs')
    # The current production helpers use the full Android method descriptors
    # and two independently persisted preference rows; the original one-row
    # fixture is insufficient.
    stubs['android.os.Handler']=stubs['android.os.Handler'].replace(
        'void post(Runnable work) { queue.add(work); }','boolean post(Runnable work) { queue.add(work); return true; }').replace(
        'void postDelayed(Runnable work, long delay) { post(work); }','boolean postDelayed(Runnable work, long delay) { return post(work); }').replace(
        'while (!queue.isEmpty()) queue.remove().run();','for(int i=0;!queue.isEmpty();i++){if(i>=100)throw new AssertionError("unbounded callback loop"); queue.remove().run();}')
    stubs['android.os.SystemClock']='public class SystemClock {public static long uptimeMillis(){return 1000L;}}'
    stubs['android.util.Log']='''public class Log {
        public static int i(String t,String s){return 0;}
        public static int w(String t,String s){return 0;}
        public static int w(String t,String s,Throwable error){throw new AssertionError(s,error);}
    }'''
    stubs['android.content.SharedPreferences']=stubs['android.content.SharedPreferences'].replace(
        'String getString(String key, String fallback);','boolean contains(String key); String getString(String key, String fallback);')
    stubs['android.preference.Preference']='''public class Preference {
        String key; int order; CharSequence title;
        public interface OnPreferenceChangeListener {boolean onPreferenceChange(Preference p,Object value);}
        public String getKey(){return key;} public void setKey(String k){key=k;}
        public int getOrder(){return order;} public void setOrder(int o){order=o;}
        public void setTitle(CharSequence t){title=t;}
    }'''
    stubs['android.preference.PreferenceGroup']='''public class PreferenceGroup extends Preference {
        final java.util.ArrayList<Preference> rows=new java.util.ArrayList<>();
        public boolean addPreference(Preference p){return !rows.contains(p)&&rows.add(p);}
        public boolean removePreference(Preference p){return rows.remove(p);}
        public int getPreferenceCount(){return rows.size();}
        public Preference getPreference(int n){return rows.get(n);}
        public Preference findPreference(CharSequence k){
          for(Preference p:rows){if(k.equals(p.getKey()))return p;
            if(p instanceof PreferenceGroup){Preference q=((PreferenceGroup)p).findPreference(k);if(q!=null)return q;}}
          return null;}
    }'''
    stubs['android.preference.PreferenceScreen']='public class PreferenceScreen extends PreferenceGroup {}'
    stubs['android.preference.PreferenceActivity']='''public class PreferenceActivity extends android.app.Activity {
        public final PreferenceScreen screen=new PreferenceScreen();
        public PreferenceScreen getPreferenceScreen(){return screen;}
        public Preference findPreference(CharSequence k){return screen.findPreference(k);}
    }'''
    stubs['android.preference.ListPreference']=stubs['android.preference.ListPreference'].replace(
        'public Change listener;','public OnPreferenceChangeListener listener; public ListPreference(android.content.Context c){}').replace(
        'setOnPreferenceChangeListener(Change next)','setOnPreferenceChangeListener(OnPreferenceChangeListener next)')
    stubs['com.sauzask.nicoid.NicoidVideoActivity']=stubs['com.sauzask.nicoid.NicoidVideoActivity'].replace(
        'AppResume253Test.Player','CurrentResumeModesCases.Player')
    stubs['e.e.a.PopupSwitch216']='public class PopupSwitch216 {public static void left(android.content.Context c){} public static void cancelPending236(){}}'
    stubs['e.e.a.DirectBackground235']='public class DirectBackground235 {static Object active; public static void prepared(Object owner){}}'
    stubs['e.e.a.MiniSession225']='public class MiniSession225 {static boolean active; public static boolean showing(){return active;}}'
    stubs['e.e.a.Dev115']=stubs['e.e.a.Dev115'].replace(
        'seamlessReturn(android.app.Service owner)', 'seamlessReturn(Object candidate)').replace(
        'calls++;','android.app.Service owner=(android.app.Service)candidate; calls++;')
    files=[stub(folder,key,source) for key,source in stubs.items()]
    files.append(source/'CurrentResumeModesCases.java')
    run_group(folder,cp,files,['e.e.a.CurrentResumeModesCases'])
