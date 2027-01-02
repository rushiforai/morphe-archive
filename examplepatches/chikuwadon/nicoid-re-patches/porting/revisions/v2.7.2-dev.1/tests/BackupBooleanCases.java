package e.e.a;

import android.content.SharedPreferences;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.*;
import org.json.JSONObject;

/** Run against the projected actual MPP owners, not the reference Java snapshot. */
public final class BackupBooleanCases {
    static final String KEY="tab_switch_keep_playing";
    static int checks;
    static void check(boolean b,String message) {
        checks++;
        if(!b) throw new AssertionError(message);
    }
    static SharedPreferences prefs(Map<String,Object> values) {
        return (SharedPreferences) Proxy.newProxyInstance(
            BackupBooleanCases.class.getClassLoader(),
            new Class<?>[]{SharedPreferences.class},
            (p,m,a)-> {
                if ("getAll".equals(m.getName())) return values;
                throw new UnsupportedOperationException(m.getName());
            });
    }
    static JSONObject file(String key,String type,Object value) throws Exception {
        return new JSONObject().put("format","nicoid-re-settings").put("version",1)
            .put("settings",new JSONObject().put(key,new JSONObject().put("type",type).put("value",value)));
    }
    static Map<?,?> read(JSONObject file) throws Exception {
        PlaylistBackup213.prepareImport(file);
        Map<?,?> values=SettingsBackupData.decode(file);
        PlaylistBackup213.validate(values);
        return values;
    }
    public static void main(String[] argv) throws Exception {
        for(boolean value:new boolean[]{false,true}) {
            Map<String,Object> prefs = new HashMap<>();
            prefs.put(KEY,value);
            SettingsBackup.known(prefs(prefs));
            check("boolean".equals(SettingsBackupData.TYPES.get(KEY)),"Boolean registry");
            check(Boolean.valueOf(value).equals(read(file(KEY,"boolean",value)).get(KEY)),"Boolean import");
            JSONObject encoded=SettingsBackupData.encode(prefs);
            check(Boolean.valueOf(value).equals(read(encoded).get(KEY)),"Boolean export/import");
        }
        SettingsBackup.known(prefs(Collections.emptyMap()));
        check(Boolean.FALSE.equals(read(file(KEY,"boolean",false)).get(KEY)),"Fresh destination");
        check(Boolean.TRUE.equals(read(file(KEY,"string","true")).get(KEY)),"Legacy boolean conversion");
        for(Object invalid:new Object[]{"invalid",17}) {
            try {
                read(file(KEY,"boolean",invalid));
                throw new AssertionError("Malformed boolean accepted");
            } catch(IOException expected) { checks++; }
        }
        JSONObject guarded=file(KEY,"boolean",true);
        guarded.getJSONObject("settings").put("auth_token",new JSONObject().put("type","string").put("value","fixture"));
        check(read(guarded).size()==1,"Sensitive key exclusion");
        System.out.println("PASS "+checks+" actual backup boolean checks");
    }
}
