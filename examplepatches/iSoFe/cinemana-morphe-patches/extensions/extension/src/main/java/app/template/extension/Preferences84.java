package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;

/** Separate local preferences. Never touches Cinemana data or native preferences. */
final class Preferences84 {
    private static final String FILE = "morphe_settings84";
    enum Option {
        VOLUME(1,0,1), BRIGHTNESS(1,0,1), BOOST(1,0,1), AUTO_BRIGHTNESS(1,0,1),
        VOLUME_SENSITIVITY(80,40,120), BRIGHTNESS_SENSITIVITY(80,40,120),
        EDGE(28,16,48), HOLD(200,125,300), SEASON_QUALITY(1080,240,2160),
        LOGO_LANGUAGE(0,0,1), HOME_CONTINUE(1,0,1),
        THEME(0,0,5), ACCENT(-1,-1,Identity89.DYNAMIC), PLAYER_ACCENT(-1,-1,0xffffff), FONT(100,90,115),
        RADIUS(100,75,125), POSTER(100,85,115), GRID(5,4,6),
        NAV_OPACITY(230,160,255), NAV_SIZE(100,95,115), BANNER(100,90,115),
        STORY(3,0,5), EPISODE(100,85,115), ANIMATION(100,0,100),
        SHOW_QUALITY(1,0,1), SHOW_SUBTITLES(1,0,1), SHOW_SPEED(1,0,1), SHOW_LOCK(1,0,1),
        MODERN_PLAYER(1,0,1), MODERN_QUALITY(1,0,1),
        HOLD_ENABLED(1,0,1), SWAP_SIDES(0,0,1), DOWNLOAD_QUALITY(0,0,2160), REMEMBER_DOWNLOAD(0,0,1), LAST_DOWNLOAD(0,0,2160),
        SHOW_BACKDROP(1,0,1), SHOW_LOGO(1,0,1), SHOW_STILLS(1,0,1), FLOATING_NAV(1,0,1),
        SEEK_CHOICES_LOW(SeekChoices90.DEFAULT_LOW,0,0x3fffffff), SEEK_CHOICES_HIGH(SeekChoices90.DEFAULT_HIGH,0,0x3fffffff),
        CONTINUE_SIZE(100,80,125), DIRECT_DOWNLOAD(0,0,1), DOWNLOAD_SUBTITLE_LANGUAGE(0,0,2), SUBTITLE_NOTIFICATIONS(1,0,1),
        DOWNLOAD_WAIT_ENABLED(1,0,1), DOWNLOAD_WAIT_SECONDS(DownloadGap102.DEFAULT_SELECTED,1,60),
        DOWNLOAD_WAIT_LOW(DownloadGap102.DEFAULT_LOW,0,DownloadGap102.MASK),
        DOWNLOAD_WAIT_HIGH(DownloadGap102.DEFAULT_HIGH,0,DownloadGap102.MASK);
        final int defaultValue,min,max;
        Option(int d,int lo,int hi){defaultValue=d;min=lo;max=hi;}
        int valid(int value){
            if(this==ACCENT&&!Identity89.valid(value))return defaultValue;
            if(value<min||value>max)return defaultValue;
            if((this==VOLUME_SENSITIVITY||this==BRIGHTNESS_SENSITIVITY)&&value!=60&&value!=80&&value!=100)return defaultValue;
            if(this==EDGE&&value!=16&&value!=28&&value!=40)return defaultValue;
            if(this==HOLD&&value!=125&&value!=150&&value!=175&&value!=200&&value!=250&&value!=300)return defaultValue;
            if(this==SEASON_QUALITY && value!=240&&value!=360&&value!=480&&value!=720&&value!=1080&&value!=2160)return defaultValue;
            if((this==DOWNLOAD_QUALITY||this==LAST_DOWNLOAD)&&value!=0&&value!=240&&value!=360&&value!=480&&value!=720&&value!=1080&&value!=2160)return defaultValue;
            if(this==STORY&&value!=0&&value!=2&&value!=3&&value!=5)return defaultValue;
            if(this==FONT&&value!=90&&value!=100&&value!=110&&value!=115)return defaultValue;
            if(this==RADIUS&&value!=75&&value!=100&&value!=125)return defaultValue;
            if((this==POSTER||this==EPISODE)&&value!=85&&value!=100&&value!=115)return defaultValue;
            if(this==CONTINUE_SIZE&&!ContinueShelf97.validSize(value))return defaultValue;
            if(this==NAV_OPACITY&&value!=160&&value!=200&&value!=230&&value!=255)return defaultValue;
            if(this==NAV_SIZE&&value!=95&&value!=100&&value!=115)return defaultValue;
            if(this==BANNER&&value!=90&&value!=100&&value!=115)return defaultValue;
            if(this==ANIMATION&&value!=0&&value!=70&&value!=100)return defaultValue;
            return value;
        }
    }
    private Preferences84(){}
    private static SharedPreferences prefs(Context c){return c.getApplicationContext().getSharedPreferences(FILE,Context.MODE_PRIVATE);}
    static int get(Context c,Option o){
        try{return o.valid(prefs(c).getInt(o.name(),o.defaultValue));}catch(Throwable ignored){return o.defaultValue;}
    }
    static boolean enabled(Context c,Option o){return get(c,o)==1;}
    static void put(Context c,Option o,int value){prefs(c).edit().putInt(o.name(),o.valid(value)).apply();}
    static void putAll(Context c,java.util.Map<Option,Integer> values){
        SharedPreferences.Editor e=prefs(c).edit();
        for(java.util.Map.Entry<Option,Integer> entry:values.entrySet())e.putInt(entry.getKey().name(),entry.getKey().valid(entry.getValue()));
        e.apply();
    }
    static void resetSection(Context c,Option... options){
        SharedPreferences.Editor e=prefs(c).edit();for(Option o:options)e.putInt(o.name(),o.defaultValue);e.apply();
    }
    static void reset(Context c){prefs(c).edit().clear().apply();}
}
