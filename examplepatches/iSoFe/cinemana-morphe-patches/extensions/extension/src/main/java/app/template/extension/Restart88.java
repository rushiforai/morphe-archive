package app.template.extension;

import android.content.Context;
import android.content.Intent;
import app.template.extension.Preferences84.Option;
import java.util.EnumMap;

/** Restart the UI task only; never terminate the process, service, or download queue. */
final class Restart88 {
    private static final Option[] KEYS={
        Option.THEME,Option.ACCENT,Option.FONT,Option.RADIUS,Option.POSTER,Option.GRID,
        Option.NAV_OPACITY,Option.NAV_SIZE,Option.BANNER,Option.STORY,Option.EPISODE,
        Option.ANIMATION,Option.FLOATING_NAV,Option.SHOW_QUALITY,
        Option.SHOW_SUBTITLES,Option.SHOW_SPEED,Option.SHOW_LOCK,Option.MODERN_PLAYER,
        Option.MODERN_QUALITY,Option.LOGO_LANGUAGE,Option.SHOW_BACKDROP,Option.SHOW_LOGO,
        Option.SHOW_STILLS,Option.HOME_CONTINUE,Option.CONTINUE_SIZE
    };
    private static EnumMap<Option,Integer> initial;
    private static boolean offered,partiallyApplied;
    private Restart88(){}
    private static EnumMap<Option,Integer> snapshot(Context c){
        EnumMap<Option,Integer> values=new EnumMap<>(Option.class);
        for(Option o:KEYS)values.put(o,Preferences84.get(c,o));
        return values;
    }
    static void capture(Context c){if(initial==null)initial=snapshot(c);}
    static void onAttach(Context c){
        if(initial==null)capture(c);
        else if(!initial.equals(snapshot(c)))partiallyApplied=true;
    }
    static boolean pending(Context c){
        capture(c);boolean changed=partiallyApplied||!initial.equals(snapshot(c));if(!changed)offered=false;return changed;
    }
    static void offer(Context c,boolean ar,Runnable refresh){
        if(pending(c)&&!offered){offered=true;prompt(c,ar,refresh);}
    }
    static void prompt(Context c,boolean ar,Runnable refresh){
        new SettingsDialog88.Builder(c).setTitle(ar?"إعادة تشغيل الواجهة":"Restart interface")
            .setMessage(ar?"يحتاج هذا التغيير إعادة فتح واجهة سينمانا. لن يتم إيقاف عملية التطبيق أو حذف التنزيلات. يمكنك التأجيل."
                :"Restart the Cinemana interface to apply these changes. The app process and download queue are not terminated. You can defer.")
            .setNegativeButton(ar?"لاحقاً":"Later",(d,w)->{})
            .setPositiveButton(ar?"إعادة التشغيل":"Restart",(d,w)->{
                try{
                    Intent launch=c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
                    if(launch==null||launch.getComponent()==null||!c.getPackageName().equals(launch.getComponent().getPackageName()))
                        throw new IllegalStateException("launch unavailable");
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    Theme87.apply(c.getApplicationContext());
                    c.startActivity(launch);
                    initial=snapshot(c);offered=false;partiallyApplied=false;
                    CrashLog.note("Stage88 UI task restarted");
                }catch(Throwable e){
                    CrashLog.note("Stage88 restart unavailable "+e.getClass().getSimpleName());
                    android.widget.Toast.makeText(c,ar?"أغلق الواجهة وافتح سينمانا مجدداً":"Close and reopen Cinemana",android.widget.Toast.LENGTH_LONG).show();
                }
            }).show();
    }
}
