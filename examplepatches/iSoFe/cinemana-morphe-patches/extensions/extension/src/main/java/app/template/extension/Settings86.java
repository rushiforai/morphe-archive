package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import app.template.extension.Preferences84.Option;

/** Verified native settings plus a separate, bounded backup of patch preferences only. */
final class Settings86 {
    private Settings86(){}
    private static final String AUTO="key_auto_play_next_episode", QUALITY="qualityResolution";
    private static SharedPreferences nativePrefs(Context c){
        return c.getApplicationContext().getSharedPreferences(c.getPackageName()+"_preferences",Context.MODE_PRIVATE);
    }
    static boolean autoplay(Context c){try{return nativePrefs(c).getBoolean(AUTO,true);}catch(Throwable e){return true;}}
    static void autoplay(Context c,boolean on){nativePrefs(c).edit().putBoolean(AUTO,on).apply();}
    static String quality(Context c){try{return nativePrefs(c).getString(QUALITY,"240p");}catch(Throwable e){return "240p";}}
    static void quality(Context c,int height) {
        if(!validHeight(height)||height==0)throw new IllegalArgumentException();
        // y() selects by resolution only, retains its original missing-quality fallback.
        // No stream URL copied, no player or download invocation.
        String current=quality(c);
        nativePrefs(c).edit().putString(QUALITY,current!=null&&current.matches("[0-9]{3,4}")?String.valueOf(height):height+"p").apply();
    }
    static boolean validHeight(int v){return v==0||v==240||v==360||v==480||v==720||v==1080||v==2160;}
    static int downloadPreference(Context c){return Preferences84.enabled(c,Option.REMEMBER_DOWNLOAD)
        &&Preferences84.get(c,Option.LAST_DOWNLOAD)>0?Preferences84.get(c,Option.LAST_DOWNLOAD):Preferences84.get(c,Option.DOWNLOAD_QUALITY);}
    static int directDownloadPreference(Context c){
        return Preferences84.enabled(c,Option.DIRECT_DOWNLOAD)?downloadPreference(c):0;
    }
    static void rememberDownload(Context c,int height){
        try{if(validHeight(height)&&height!=0&&Preferences84.enabled(c,Option.REMEMBER_DOWNLOAD))Preferences84.put(c,Option.LAST_DOWNLOAD,height);}catch(Throwable ignored){}
    }
    private static final String HEADER="CINEMANA-MORPHE-SETTINGS/1";
    static String exportPrefs(Context c){
        StringBuilder out=new StringBuilder(HEADER);
        for(Option o:Option.values())out.append('\n').append(o.name()).append('=').append(Preferences84.get(c,o));
        return out.toString();
    }
    static void importPrefs(Context c,String raw){
        if(raw==null||raw.length()>16384)throw new IllegalArgumentException("size");
        String[] lines=raw.trim().split("\r?\n",-1);
        if(lines.length<2||lines.length>Option.values().length+1||!HEADER.equals(lines[0]))throw new IllegalArgumentException("format");
        java.util.EnumMap<Option,Integer> values=new java.util.EnumMap<>(Option.class);
        for(int i=1;i<lines.length;i++){
            String line=lines[i];int sep=line.indexOf('=');
            if(sep<1||sep==line.length()-1)throw new IllegalArgumentException("line");
            Option o=Option.valueOf(line.substring(0,sep));
            String number=line.substring(sep+1);
            if(!number.matches("-?[0-9]{1,10}"))throw new IllegalArgumentException("number");
            int n=Integer.parseInt(number);
            if(o==Option.ACCENT&&n>=0&&n<=0xffffff&&!Identity89.valid(n))n=Identity89.DEFAULT;
            if(o.valid(n)!=n||values.containsKey(o))throw new IllegalArgumentException("value");
            values.put(o,n);
        }
        if(values.containsKey(Option.SEEK_CHOICES_LOW)||values.containsKey(Option.SEEK_CHOICES_HIGH)){
            int low=values.containsKey(Option.SEEK_CHOICES_LOW)?values.get(Option.SEEK_CHOICES_LOW):Preferences84.get(c,Option.SEEK_CHOICES_LOW);
            int high=values.containsKey(Option.SEEK_CHOICES_HIGH)?values.get(Option.SEEK_CHOICES_HIGH):Preferences84.get(c,Option.SEEK_CHOICES_HIGH);
            if(!SeekChoices90.valid(low,high))throw new IllegalArgumentException("seek choices");
        }
        if(values.containsKey(Option.DOWNLOAD_WAIT_LOW)||values.containsKey(Option.DOWNLOAD_WAIT_HIGH)||values.containsKey(Option.DOWNLOAD_WAIT_SECONDS)){
            int low=values.getOrDefault(Option.DOWNLOAD_WAIT_LOW,Preferences84.get(c,Option.DOWNLOAD_WAIT_LOW));
            int high=values.getOrDefault(Option.DOWNLOAD_WAIT_HIGH,Preferences84.get(c,Option.DOWNLOAD_WAIT_HIGH));
            if(!DownloadGap102.valid(low,high))throw new IllegalArgumentException("download wait choices");
            int selected=values.getOrDefault(Option.DOWNLOAD_WAIT_SECONDS,Preferences84.get(c,Option.DOWNLOAD_WAIT_SECONDS));
            values.put(Option.DOWNLOAD_WAIT_SECONDS,DownloadGap102.selection(DownloadGap102.decode(low,high),selected));
        }
        // Validate the entire document before a single write; never import native prefs or accounts.
        Preferences84.putAll(c,values);
    }
}
