package e.e.a;

import java.util.HashMap;
import java.util.Map;
public final class BackupFpsCases {
    public static void main(String[] args)throws Exception{
        for(String fps:new String[]{"25","30","60","90","120","0"}){
            Map<String,Object> values=new HashMap<>();
            values.put("comment_fps",fps);
            Map<?,?> restored=SettingsBackupData.decode(SettingsBackupData.encode(values));
            if(!fps.equals(restored.get("comment_fps")))throw new AssertionError("FPS roundtrip: "+fps+" -> "+restored);
        }
        System.out.println("PASS actual backup encode/decode of all five fixed values and unrestricted mode");
    }
}
