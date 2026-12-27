package app.morphe.extension.chmate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Keep refreshes from losing the keywords for the active native sort mode. */
public final class HomeRefreshKeywords {
    private static final Map<Object,Map<Integer,List<?>>> LATEST=new WeakHashMap<>();
    private HomeRefreshKeywords(){}

    // Native sort calls can omit keywords or recursively sort another mode.
    // Only the settings flow is authoritative about removing keywords.
    public static synchronized void observe(Object sorter,int mode,List<?> keywords){
        if(sorter==null||keywords==null)return;
        LATEST.computeIfAbsent(sorter,k->new HashMap<>()).put(mode,new ArrayList<>(keywords));
    }

    public static synchronized void update(Object sorter,int mode,List<?> keywords){
        if(sorter==null)return;
        if(keywords==null){
            Map<Integer,List<?>> modes=LATEST.get(sorter);
            if(modes!=null){modes.remove(mode);if(modes.isEmpty())LATEST.remove(sorter);}
        }else observe(sorter,mode,keywords);
    }

    public static synchronized List<?> refresh(Object sorter,int mode){
        Map<Integer,List<?>> modes=LATEST.get(sorter);
        List<?> saved=modes==null?null:modes.get(mode);
        return saved==null?null:new ArrayList<>(saved);
    }
}
