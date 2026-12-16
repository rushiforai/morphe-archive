package dev.vtsal.blinkitlit.extension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Only presentation data changes. No search actions, queries or endpoints are rewritten. */
public final class HistorySearchHints {
    private static final String LEGACY="com.blinkit.commons.ui.ui.snippets.searchBar.QdSearchBarData";
    private HistorySearchHints(){}
    private static boolean legacyMatches(Object model,List<?> values){
        if(model==null||!LEGACY.equals(model.getClass().getName())||values==null||values.size()!=2)return false;
        try{
            String fixed=(String)model.getClass().getMethod("i3").invoke(model);
            List<String> hints=new ArrayList<>(2);
            for(Object item:values){if(!(item instanceof String))return false;hints.add((String)item);}
            return HistoryHintPolicy.matches(fixed,hints);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return false;}
    }
    public static String legacyFixed(Object model,String original){
        if(model==null||!LEGACY.equals(model.getClass().getName()))return original;
        try{
            Object list=model.getClass().getMethod("j3").invoke(model);
            return list instanceof List&&legacyMatches(model,(List<?>)list)?HistoryHintPolicy.GROCERY:original;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return original;}
    }
    public static List<?> legacyList(Object model,List<?> original){
        return legacyMatches(model,original)?Collections.emptyList():original;
    }
}
