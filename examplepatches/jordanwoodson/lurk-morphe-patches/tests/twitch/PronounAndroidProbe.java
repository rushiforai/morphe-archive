import android.content.*;
import java.lang.reflect.*;
import java.util.*;

/** Same completion-order assertions on ART, with real JsonReader/Canvas/PNG and isolated settings/HTTP. */
public final class PronounAndroidProbe {
 public static void main(String[] args){try{
  ProbeFonts.install();
  Map<String,Object> prefs=new java.util.concurrent.ConcurrentHashMap<>();
  SharedPreferences preferences=(SharedPreferences)Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(),new Class[]{SharedPreferences.class},(p,m,a)->{
   if(m.getName().equals("getBoolean")||m.getName().equals("getString"))return prefs.getOrDefault((String)a[0],a[1]);throw new UnsupportedOperationException(m.getName());});
  Context context=new ContextWrapper(null){@Override public SharedPreferences getSharedPreferences(String name,int mode){return preferences;}};
  Field f=Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings").getDeclaredField("context");f.setAccessible(true);f.set(null,context);
  PronounCompletionProbe.enabled=value->prefs.put("badges_pronouns",value);
  PronounCompletionProbe.response=names->names?"{\"hehim\":{\"subject\":\"He\",\"object\":\"Him\"}}":"{\"pronoun_id\":\"hehim\"}";
  PronounCompletionProbe.main(args);
 }catch(Throwable t){t.printStackTrace(System.out);System.exit(1);}}
}
