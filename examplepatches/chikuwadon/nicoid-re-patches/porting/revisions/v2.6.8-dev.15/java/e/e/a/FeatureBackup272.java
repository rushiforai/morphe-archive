package e.e.a;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Strict dynamic local-library backup types; never modifies the process-wide setting allowlist. */
final class FeatureBackup272 {
    static final Object LOCK=new Object();
    private static final String SERIES_SAVED="nicoid_series_saved_268";
    private static final String SERIES_MARKS="nicoid_series_marks_268";
    private FeatureBackup272(){}
    static boolean known(Map<?,?> types,String key)throws IOException{
        if(key!=null&&key.startsWith(Bookmarks268.PREFIX)){
            if(!Bookmarks268.isBackupKey(key))throw new IOException("Invalid bookmark key");
            return true;
        }
        return types.containsKey(key);
    }
    static String type(Map<?,?> types,String key)throws IOException{
        if(key!=null&&key.startsWith(Bookmarks268.PREFIX)){
            if(!Bookmarks268.isBackupKey(key))throw new IOException("Invalid bookmark key");
            return "string";
        }
        Object value=types.get(key);return value instanceof String?(String)value:null;
    }
    static Map<?,?> exportTypes(Map<?,?> entries,Map<?,?> types)throws IOException{
        Map<Object,Object> copy=null;
        for(Map.Entry<?,?> entry:entries.entrySet()){
            if(!(entry.getKey() instanceof String))continue;
            String key=(String)entry.getKey();
            if(key.startsWith(Bookmarks268.PREFIX)){
                // Validate before the canonical export normalizer can otherwise discard bad values.
                Bookmarks268.validateBackup(key,entry.getValue());
                if(copy==null)copy=new HashMap<Object,Object>(types);
                copy.put(key,"string");
            }else if(SERIES_SAVED.equals(key)||SERIES_MARKS.equals(key))
                SeriesProgress268.validateBackup(key,entry.getValue());
        }
        return copy==null?types:copy;
    }
    static void validate(String key,Object value)throws IOException{
        LocalNgStore268.validateBackup(key,value);
        if(key!=null&&key.startsWith(Bookmarks268.PREFIX))Bookmarks268.validateBackup(key,value);
        if(SERIES_SAVED.equals(key)||SERIES_MARKS.equals(key))SeriesProgress268.validateBackup(key,value);
    }
}
