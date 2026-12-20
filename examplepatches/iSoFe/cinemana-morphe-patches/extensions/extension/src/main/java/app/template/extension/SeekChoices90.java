package app.template.extension;

import android.content.Context;
import app.template.extension.Preferences84.Option;
import java.util.*;

/** Customizes offered native values only. The native listener owns the active interval. */
public final class SeekChoices90 {
    static final int MAX=12;
    static final int DEFAULT_LOW=(1<<4)|(1<<9)|(1<<14)|(1<<19)|(1<<24)|(1<<29);
    static final int DEFAULT_HIGH=(1<<14)|(1<<29);
    private SeekChoices90(){}
    static boolean valid(int low,int high){
        int count=Integer.bitCount(low)+Integer.bitCount(high);
        return low>=0&&high>=0&&low<=0x3fffffff&&high<=0x3fffffff&&count>=1&&count<=MAX;
    }
    static List<Integer> decode(int low,int high){
        ArrayList<Integer> values=new ArrayList<>();
        if(!valid(low,high)){low=DEFAULT_LOW;high=DEFAULT_HIGH;}
        for(int i=1;i<=60;i++)if(((i<=30?low:high)&(1<<((i-1)%30)))!=0)values.add(i);
        return values;
    }
    static List<Integer> defaults(){return decode(DEFAULT_LOW,DEFAULT_HIGH);}
    static List<Integer> current(Context c){return decode(Preferences84.get(c,Option.SEEK_CHOICES_LOW),Preferences84.get(c,Option.SEEK_CHOICES_HIGH));}
    static void save(Context c,Collection<Integer> choices){
        int low=0,high=0;
        for(int i:choices){
            if(i<1||i>60)throw new IllegalArgumentException("seconds");
            if(i<=30)low|=1<<(i-1);else high|=1<<(i-31);
        }
        if(!valid(low,high))throw new IllegalArgumentException("choices");
        EnumMap<Option,Integer> prefs=new EnumMap<>(Option.class);
        prefs.put(Option.SEEK_CHOICES_LOW,low);prefs.put(Option.SEEK_CHOICES_HIGH,high);
        Preferences84.putAll(c,prefs);
    }
    static List<Integer> forNative(List<Integer> original,int active,int low,int high){
        if(!valid(low,high))return original;
        TreeSet<Integer> values=new TreeSet<>(decode(low,high));
        // Keep the current value visible until the user selects another one.
        if(active>0&&active<=60)values.add(active);
        else return original;
        return new ArrayList<>(values);
    }
    // Direct player context avoids depending on whether the appearance activity hook ran.
    public static Iterator<Integer> forPlayer(Context c,int active){
        List<Integer> original=defaults();
        try{
            if(c==null)return original.iterator();
            return forNative(original,active,Preferences84.get(c,Option.SEEK_CHOICES_LOW),
                Preferences84.get(c,Option.SEEK_CHOICES_HIGH)).iterator();
        }catch(Throwable ignored){return original.iterator();}
    }
    public static List<Integer> forNative(List<Integer> original,int active){
        try{return forNative(original,active,Appearance85.get(Option.SEEK_CHOICES_LOW),Appearance85.get(Option.SEEK_CHOICES_HIGH));}
        catch(Throwable ignored){return original;}
    }
}
