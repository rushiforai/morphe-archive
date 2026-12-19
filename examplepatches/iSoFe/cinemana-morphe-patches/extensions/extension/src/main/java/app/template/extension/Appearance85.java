package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.view.View;
import app.template.extension.Preferences84.Option;

/** Local appearance preferences. No global configuration or native preference writes. */
public final class Appearance85 {
    static final int BG=0,PANEL=1,INK=2,MUTED=3,LINE=4,CHIP=5,SELECTED=6;
    private static volatile Context app;
    private Appearance85(){}
    public static Context wrap(Activity activity,Context base){
        try{
            if(base==null||!"com.shabakaty.cinemana".equals(base.getPackageName()))return base;
            Context application=base.getApplicationContext();
            if(application!=null)app=application;
            if(application!=null)Restart88.onAttach(base);
            // Keep the native AppCompat delegate context. A color theme is NOT a
            // configuration change: the resource table supplies both day/night colors.
            // Native language preference is read only, never changed by the patch.
            Configuration nativeConfig=base.getResources().getConfiguration();
            android.os.LocaleList originalLocales=nativeConfig.getLocales();
            String desired=Language88.saved(base);
            int percent=Preferences84.get(base,Option.FONT);
            boolean repair=Language88.needsRepair(originalLocales,desired);
            Context result=base;
            if(percent!=100||repair){
                Configuration override=new Configuration();
                override.fontScale=nativeConfig.fontScale*percent/100f;
                android.os.LocaleList locales=Language88.locales(originalLocales,desired);
                override.setLocales(locales);
                if(!locales.isEmpty())override.setLayoutDirection(locales.get(0));
                // Do not set uiMode or any unrelated config field.
                android.view.ContextThemeWrapper wrapped=new android.view.ContextThemeWrapper(base,0);
                wrapped.applyOverrideConfiguration(override);
                if(!wrapped.getResources().getConfiguration().getLocales().equals(locales))
                    throw new IllegalStateException("locale context mismatch");
                result=wrapped;
            }
            if(application!=null)Theme87.apply(application);
            Theme87.apply(result);
            // Log language codes only, not account data or any content.
            CrashLog.note("Stage88 context language="+Language88.first(result.getResources().getConfiguration().getLocales())
                +" expected="+desired+" font="+percent+" repaired="+repair);
            return result;
        }catch(Throwable e){CrashLog.note("Stage88 context fallback "+e.getClass().getSimpleName());return base;}
    }
    static int get(Option o){Context c=app;return c==null?o.defaultValue:Preferences84.get(c,o);}
    static boolean identityActive(){return get(Option.ACCENT)!=Identity89.DEFAULT||get(Option.THEME)!=Theme87.ORIGINAL;}
    static int resolvedAccent(int theme,int stored){
        return Identity89.resolve(app,stored,Theme87.isLight(app,theme));
    }
    static int color(int original,int role){
        return preview(get(Option.THEME),original,role);
    }
    static int preview(int theme,int original,int role){
        return Theme87.surface(theme,original,role,resolvedAccent(theme,get(Option.ACCENT)));
    }
    static int accent(int original){
        int theme=get(Option.THEME),saved=resolvedAccent(theme,get(Option.ACCENT));
        int color=Theme87.accent(theme,saved,original);
        if(saved>=0&&Theme87.resolve(theme)==Theme87.ORIGINAL)
            color=Theme87.readable(color,Theme87.surface(theme,Theme87.isLight(app,theme)?0xffffffff:0xff13252f,PANEL,saved));
        return color;
    }
    static int playerAccent(int original){
        int saved=Identity89.resolve(app,get(Option.ACCENT),false);
        int base=saved<0?Theme87.defaultAccent(get(Option.THEME),0xffc4161c):0xff000000|saved;
        return Theme87.readable(base,0xff15151c);
    }
    static int onAccent(int original,int base){
        return Identity89.onColor(playerAccent(base));
    }
    static int scale(int value,Option o){int pct=get(o);return pct==100?value:Math.round(value*pct/100f);}
    static float radius(float value){int pct=get(Option.RADIUS);return pct==100?value:value*pct/100f;}
    static long duration(long millis){int pct=get(Option.ANIMATION);return pct==100?millis:Math.round(millis*pct/100.0);}
    static int navHeight(){return scale(56,Option.NAV_SIZE);}
    static int navColor(){return Theme87.withAlpha(color(0xff192a35,PANEL),get(Option.NAV_OPACITY)<<24);}
    static void optional(View v,Option o){
        if(get(o)!=0)return;
        v.setAlpha(0f);v.setVisibility(View.INVISIBLE);v.setClickable(false);v.setFocusable(false);
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
}
