package app.template.extension;

import android.content.Context;
import android.os.LocaleList;
import java.util.ArrayList;
import java.util.Locale;

/** Read the pinned APK language preference; preserve native locale ordering. */
final class Language88 {
    private Language88(){}
    static String saved(Context c){
        try{
            String code=c.getSharedPreferences(c.getPackageName()+"_preferences",Context.MODE_PRIVATE)
                .getString("key_app_language","ar");
            return "ar".equals(code)||"en".equals(code)?code:"";
        }catch(Throwable e){return "";}
    }
    static String first(LocaleList list){return list==null||list.isEmpty()?"":list.get(0).getLanguage();}
    static boolean needsRepair(LocaleList list,String desired){
        return ("ar".equals(desired)||"en".equals(desired))&&!desired.equals(first(list));
    }
    static LocaleList locales(LocaleList original,String desired){
        if(!needsRepair(original,desired))return original;
        ArrayList<Locale> result=new ArrayList<>();
        // Reuse the original locale object if present (region/script).
        Locale primary=Locale.forLanguageTag(desired);
        for(int i=0;i<original.size();i++)if(desired.equals(original.get(i).getLanguage())){primary=original.get(i);break;}
        result.add(primary);
        for(int i=0;i<original.size();i++)if(!result.contains(original.get(i)))result.add(original.get(i));
        return new LocaleList(result.toArray(new Locale[0]));
    }
}
