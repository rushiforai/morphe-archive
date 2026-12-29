package e.e.a;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.preference.ListPreference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceManager;
import com.sauzask.nicoid.NicoidVideoActivity;
import java.util.*;
import java.lang.ref.WeakReference;

/** Current actual DEX settings + retained playback routing. Boundary doubles
 * expose Android preferences, lifecycle, decoder handoff and display mode. */
public final class CurrentResumeModesCases {
    static final String LEGACY="nicoid_app_resume_playback",BG="nicoid_app_resume_background",
        POP="nicoid_app_resume_popup",MODE="app_switch_playback",FULL="nicoid_fullscreen262",
        FLAG="nicoid_fullscreen_resume262",SPLIT="nicoid_app_resume_split_272";
    static int checks;
    static void check(boolean ok,String label){checks++;if(!ok)throw new AssertionError(label);}
    static void eq(Object a,Object b,String label){check(Objects.equals(a,b),label+": "+a+" != "+b);}
    public static final class Player {
        public long getDuration(){return 120000;}
        public boolean isPlaying(){return true;}
    }
    public static final class PlaybackService extends Service {
        public static boolean p0;
        public final Player e=new Player();
    }
    public static final class DirectState{
        public final Service service;
        DirectState(Service owner){service=owner;}
    }
    static final class Preferences implements SharedPreferences{
        final Map<String,Object> values=new HashMap<>();
        final List<OnSharedPreferenceChangeListener> listeners=new ArrayList<>();
        int writes;
        public boolean contains(String k){return values.containsKey(k);}
        public String getString(String k,String f){return (String)values.getOrDefault(k,f);}
        public boolean getBoolean(String k,boolean f){return (Boolean)values.getOrDefault(k,f);}
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l){listeners.add(l);}
        public Editor edit(){return new Editor(){
            final Map<String,Object> updates=new HashMap<>();
            public Editor putString(String k,String v){updates.put(k,v);return this;}
            public Editor putBoolean(String k,boolean v){updates.put(k,v);return this;}
            public void apply(){
                writes++;Set<String> changed=new HashSet<>();
                for(Map.Entry<String,Object> pair:updates.entrySet())
                    if(!Objects.equals(values.put(pair.getKey(),pair.getValue()),pair.getValue()))changed.add(pair.getKey());
                for(String key:changed)for(OnSharedPreferenceChangeListener l:new ArrayList<>(listeners))
                    l.onSharedPreferenceChanged(Preferences.this,key);
            }};}
    }
    static PreferenceActivity activity(Preferences data){
        PreferenceManager.stored=data;
        PreferenceActivity a=new PreferenceActivity();
        ListPreference old=new ListPreference(a);old.setKey(LEGACY);old.setOrder(10);
        old.labels=new CharSequence[]{"broken"};old.codes=new CharSequence[]{"normal",FULL};
        a.screen.addPreference(old);
        return a;
    }
    static ListPreference row(PreferenceActivity a,String key){return (ListPreference)a.findPreference(key);}
    static void choose(ListPreference p,String value){
        check(!p.listener.onPreferenceChange(p,value),"manual persistence");Handler.drain();}
    static void resume(PreferenceActivity a){
        AppResume253.left(a);check(AppResume253.resumed(a),"consume foreground");
        check(!AppResume253.resumed(a),"consume once");Handler.drain();
    }
    static void migration(){
        for(String mode:new String[]{"background","popup","none"})
        for(String legacy:new String[]{"background","normal",FULL,"invalid"})
        for(boolean fullscreen:new boolean[]{false,true}){
            Preferences p=new Preferences();p.values.put(MODE,mode);p.values.put(LEGACY,legacy);p.values.put(FLAG,fullscreen);
            PreferenceActivity a=activity(p);
            AppResume253.install(a);Handler.drain();
            String want=FULL.equals(legacy)||("normal".equals(legacy)&&fullscreen)?FULL:
                ("normal".equals(legacy)?"normal":"background");
            eq(p.getString(BG,""),"popup".equals(mode)?"background":want,"migrate background");
            eq(p.getString(POP,""),"popup".equals(mode)?want:"background","migrate popup");
            check(p.getBoolean(SPLIT,false),"migration marker");
            ListPreference bg=row(a,LEGACY),pop=row(a,POP);
            check(bg.enabled&&pop.enabled&&bg.labels.length==3&&pop.labels.length==3&&
                bg.codes.length==3&&pop.codes.length==3&&!bg.persistent&&!pop.persistent,"paired current settings");
            eq(Arrays.asList(bg.codes),Arrays.asList("background","normal",FULL),"stable background values");
            eq(Arrays.asList(pop.codes),Arrays.asList("background","normal",FULL),"stable popup values");
            eq(a.screen.getPreferenceCount(),2,"one new row");
            eq(pop.getOrder(),bg.getOrder()+1,"adjacent row");
            int writes=p.writes;AppResume253.install(a);Handler.drain();
            eq(p.writes,writes,"migration not repeated");eq(p.listeners.size(),1,"one observer");
        }
        Preferences p=new Preferences();p.values.put(BG,FULL);p.values.put(POP,"normal");
        PreferenceActivity a=activity(p);AppResume253.install(a);
        eq(p.getString(BG,""),FULL,"preserve existing per-mode background");
        eq(p.getString(POP,""),"normal","preserve existing per-mode popup");
        check(row(a,LEGACY).summary.toString().startsWith("全画面再生に戻る"),"Japanese selected summary");
        for(String[] lang:new String[][]{{"en","Return to fullscreen playback"},{"zh","返回全螢幕播放"},{"ja","全画面再生に戻る"}}){
            PanelUi.language=lang[0];p.edit().putString("app_lang",lang[0]).apply();Handler.drain();
            eq(row(a,LEGACY).labels[2],lang[1],"localized value");
            check(row(a,LEGACY).summary.toString().startsWith(lang[1]),"localized summary");
        }
    }
    static void routing(){
        Preferences p=new Preferences();p.values.put(MODE,"background");
        PreferenceActivity a=activity(p);AppResume253.install(a);Handler.drain();
        PlaybackService owner=new PlaybackService();
        PlaybackReturn.active=new WeakReference<>(owner);
        DirectBackground235.active=null;MiniSession225.active=false;
        check(ResumeModes272.shouldArm("background")&&ResumeModes272.shouldArm("popup"),"keep arm behavior");
        check(ResumeModes272.shouldArm("normal"),"real active service available");
        for(boolean background:new boolean[]{true,false}){
            PlaybackService.p0=background;
            p.edit().putString(MODE,background?"background":"popup").apply();Handler.drain();
            ListPreference active=row(a,background?LEGACY:POP),other=row(a,background?POP:LEGACY);
            choose(other,"background");
            choose(active,FULL);
            eq(p.getString(background?BG:POP,""),FULL,"selected fullscreen persisted");
            eq(p.getString(background?POP:BG,""),"background","other mode retained");
            if(background){
                eq(p.getString(LEGACY,""),"normal","legacy compatibility normal");
                check(p.getBoolean(FLAG,false),"legacy fullscreen flag");
            }else check(!p.getBoolean(FLAG,true),"popup selection does not alter background flag");
            eq(ResumeModes272.selection(p),FULL,"actual service choice");
            Dev115.calls=0;Dev115.rejectFirst=true;resume(a);
            eq(Dev115.calls,2,"retry after rejected handoff");
            check(Dev115.returned.getBooleanExtra("isFullScreen",false)&&
                  Dev115.returned.getBooleanExtra("isLandscape",false)&&
                  Dev115.returned.getBooleanExtra("nicoid_fullscreen_handoff208",false)&&
                  !Dev115.returned.getBooleanExtra("nicoid_portrait_restore",true),"fullscreen intent");
            check(!Dev115.unrelated.getBooleanExtra("isFullScreen",false),"other owner untouched");
            Intent manual=new Intent();AppResume253.prepareReturn(owner,manual);
            check(!manual.getBooleanExtra("isFullScreen",false),"manual return untouched");
            NicoidVideoActivity existing=new NicoidVideoActivity();
            PlayerGestures219.fullscreen=false;AppResume253.left(existing);
            check(AppResume253.resumed(existing)&&PlayerGestures219.fullscreen,"existing player reused fullscreen");
            eq(Dev115.calls,2,"no duplicate player");
            Dev115.rejectFirst=false;choose(active,"normal");resume(a);
            check(!Dev115.returned.getBooleanExtra("isFullScreen",false)&&
                  Dev115.returned.getBooleanExtra("nicoid_portrait_restore",false),"normal orientation");
            int before=Dev115.calls;choose(active,"background");resume(a);
            eq(Dev115.calls,before,"keep mode no handoff");
        }
        // Current guard refuses stale owners after the delayed callback.
        PlaybackService.p0=true;choose(row(a,LEGACY),FULL);p.edit().putString(MODE,"background").apply();Handler.drain();
        AppResume253.left(a);check(AppResume253.resumed(a),"arm guarded restore");
        PlaybackReturn.active=new WeakReference<>(new PlaybackService());
        int count=Dev115.calls;Handler.drain();eq(Dev115.calls,count,"owner replaced no stale launch");
        PlaybackReturn.active=new WeakReference<>(null);
        check(!ResumeModes272.shouldArm("normal"),"no retained session no auto-return");
        MiniSession225.active=true;check(ResumeModes272.shouldArm("normal"),"in-app mini owner arm");
        MiniSession225.active=false;DirectBackground235.active=new DirectState(owner);
        PlaybackService.p0=false;eq(ResumeModes272.selection(p),FULL,"direct mini uses background choice");
        DirectBackground235.active=null;
        p.edit().putString(MODE,"none").apply();Handler.drain();
        AppResume253.left(a);check(!AppResume253.resumed(a),"disabled switch no foreground restore");
        Handler.drain();eq(Dev115.calls,count,"disabled switch no launch");
        // Unlike the old single dependent row, independent settings stay enabled.
        check(row(a,LEGACY).enabled&&row(a,POP).enabled,"independent settings remain editable");
    }
    public static void main(String[] args){
        migration();routing();System.out.println("PASS current resume migration/UI/localization/retry/ownership/foreground: "+checks+" checks");
    }
}
