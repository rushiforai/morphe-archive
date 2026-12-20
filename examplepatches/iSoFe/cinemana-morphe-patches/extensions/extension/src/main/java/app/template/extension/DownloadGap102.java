package app.template.extension;

import android.content.Context;
import java.util.*;
import app.template.extension.Preferences84.Option;

/** Local delay preferences, independent of the native downloads and seek settings. */
final class DownloadGap102 {
    static final int DEFAULT_LOW=(1<<2)|(1<<4)|(1<<9)|(1<<14)|(1<<29), DEFAULT_HIGH=0;
    static final int DEFAULT_SELECTED=5, MASK=0x3fffffff;
    private DownloadGap102(){}
    static boolean valid(int low,int high){return low>=0&&high>=0&&low<=MASK&&high<=MASK&&(low|high)!=0;}
    static List<Integer> decode(int low,int high){
        if(!valid(low,high)){low=DEFAULT_LOW;high=DEFAULT_HIGH;}
        List<Integer> out=new ArrayList<>();
        for(int i=1;i<=60;i++)if(((i<=30?low:high)&(1<<((i-1)%30)))!=0)out.add(i);
        return out;
    }
    static int[] encode(Collection<Integer> choices){
        int low=0,high=0;
        for(int sec:choices){
            if(sec<1||sec>60)throw new IllegalArgumentException("seconds");
            if(sec<=30)low|=1<<(sec-1);else high|=1<<(sec-31);
        }
        if(!valid(low,high))throw new IllegalArgumentException("empty choices");
        return new int[]{low,high};
    }
    static int selection(List<Integer> choices,int selected){
        return choices.contains(selected)?selected:choices.get(0);
    }
    static long delayMs(boolean enabled,int selected){return enabled?1000L*selected:0L;}
    static long deadline(long start,long delay){return start<0?0:start+delay;}
    static List<Integer> defaults(){return decode(DEFAULT_LOW,DEFAULT_HIGH);}
    static List<Integer> choices(Context c){return decode(Preferences84.get(c,Option.DOWNLOAD_WAIT_LOW),Preferences84.get(c,Option.DOWNLOAD_WAIT_HIGH));}
    static int selected(Context c){return selection(choices(c),Preferences84.get(c,Option.DOWNLOAD_WAIT_SECONDS));}
    static boolean enabled(Context c){return Preferences84.enabled(c,Option.DOWNLOAD_WAIT_ENABLED);}
    static long delayMs(Context c){return delayMs(enabled(c),selected(c));}
    static void select(Context c,int seconds){
        if(!choices(c).contains(seconds))throw new IllegalArgumentException("unlisted delay");
        Preferences84.put(c,Option.DOWNLOAD_WAIT_SECONDS,seconds);
    }
    static void save(Context c,Collection<Integer> choices,int selected){
        int[] mask=encode(choices);
        EnumMap<Option,Integer> values=new EnumMap<>(Option.class);
        values.put(Option.DOWNLOAD_WAIT_LOW,mask[0]);
        values.put(Option.DOWNLOAD_WAIT_HIGH,mask[1]);
        values.put(Option.DOWNLOAD_WAIT_SECONDS,selection(decode(mask[0],mask[1]),selected));
        Preferences84.putAll(c,values);
    }
}
