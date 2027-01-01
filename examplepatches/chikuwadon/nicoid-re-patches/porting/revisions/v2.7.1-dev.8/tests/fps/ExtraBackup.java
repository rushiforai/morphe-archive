package e.e.a;
import java.util.*;
import java.io.*;
import org.json.*;
public final class ExtraBackup{
 static Map<?,?> decode(JSONObject j)throws IOException{return SettingsBackupData.decode(j);}
 public static void main(String[] ignored)throws Exception{
  Map<String,Object> a=new HashMap<>();a.put("comment_fps","60");int n=0;
  for(Object val:new Object[]{"25","30","60","90","120","0","","-1","00","15","999","junk",Integer.valueOf(60),JSONObject.NULL}){
   JSONObject doc=SettingsBackupData.encode(a);doc.getJSONObject("settings").getJSONObject("comment_fps").put("value",val);
   boolean valid=Arrays.asList("25","30","60","90","120","0").contains(val);
   try{Map<?,?> m=decode(doc);if(!valid||!val.equals(m.get("comment_fps")))throw new AssertionError("unexpected accepted value "+val);}
   catch(IOException expected){if(valid)throw expected;}
   n++;
  }
  JSONObject missing=SettingsBackupData.encode(a);missing.getJSONObject("settings").remove("comment_fps");
  if(decode(missing).containsKey("comment_fps"))throw new AssertionError("absent key synthesized");
  JSONObject typed=SettingsBackupData.encode(a);typed.getJSONObject("settings").getJSONObject("comment_fps").put("type","int").put("value",60);
  try{decode(typed);throw new AssertionError("accepted wrong type");}catch(IOException expected){}
  System.out.println("PASS actual settings backup 6 supported / 8 malformed / absent / foreign type, n="+(n+2));
 }
}
