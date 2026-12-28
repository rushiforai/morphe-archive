package dev.vtsal.blinkitlit.extension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Only presentation data changes. No search actions, queries or endpoints are rewritten. */
public final class HistorySearchHints {
    private static final String COMPOSE="com.blinkit.commons.compose.data.elements.SearchBarHintData";
    private static final String TEXT="com.blinkit.commons.compose.data.elements.TextData";
    private static final String LEGACY="com.blinkit.commons.ui.ui.snippets.searchBar.QdSearchBarData";
    private HistorySearchHints(){}
    public static Object compose(Object model){
        if(model==null||!COMPOSE.equals(model.getClass().getName()))return model;
        try{
            Class<?> type=model.getClass();
            Class<?> text=Class.forName(TEXT);
            Object fixed=type.getMethod("a").invoke(model);
            Object rotating=type.getMethod("b").invoke(model);
            if(!(rotating instanceof List))return model;
            List<?> entries=(List<?>)rotating;
            if(entries.size()!=2)return model;
            String prefix=fixed==null?null:(String)text.getMethod("Y").invoke(fixed);
            List<String> hints=new ArrayList<>(2);
            Object grocery=null;
            for(Object item:entries){
                if(!text.isInstance(item))return model;
                String value=(String)text.getMethod("Y").invoke(item);
                hints.add(value);
                if(value!=null&&value.trim().toLowerCase(java.util.Locale.ROOT).endsWith("grocery orders"))grocery=item;
            }
            if(!HistoryHintPolicy.matches(prefix,hints)||grocery==null)return model;
            Object fixedText=text.getMethod("F",text,String.class).invoke(null,fixed!=null?fixed:grocery,HistoryHintPolicy.GROCERY);
            // 18.49.1 only has a zero-argument constructor. Keep the
            // original search model intact if either assignment fails.
            Object replacement=type.getConstructor().newInstance();
            java.lang.reflect.Field hint=type.getDeclaredField("fixedHint");
            java.lang.reflect.Field list=type.getDeclaredField("rotatingHints");
            hint.setAccessible(true);
            list.setAccessible(true);
            hint.set(replacement,fixedText);
            list.set(replacement,Collections.emptyList());
            return replacement;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return model;}
    }
    private static boolean legacyMatches(Object model,List<?> values){
        if(model==null||!LEGACY.equals(model.getClass().getName())||values==null||values.size()!=2)return false;
        try{
            String fixed=(String)model.getClass().getMethod("o3").invoke(model);
            List<String> hints=new ArrayList<>(2);
            for(Object item:values){if(!(item instanceof String))return false;hints.add((String)item);}
            return HistoryHintPolicy.matches(fixed,hints);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return false;}
    }
    public static String legacyFixed(Object model,String original){
        if(model==null||!LEGACY.equals(model.getClass().getName()))return original;
        try{
            Object list=model.getClass().getMethod("p3").invoke(model);
            return list instanceof List&&legacyMatches(model,(List<?>)list)?HistoryHintPolicy.GROCERY:original;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return original;}
    }
    public static List<?> legacyList(Object model,List<?> original){
        return legacyMatches(model,original)?Collections.emptyList():original;
    }
}
