import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.zip.*;

/** Check current action boundaries in the fully patched APK. Older checks compare against
 * intermediate patched APKs and cannot use a stock APK as their reference. */
public final class VerifyParityActionHooks {
 static final Map<String,ClassDef> classes=new HashMap<>();
 static final String P="Lapp/morphe/extension/chmate/";
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 static Method method(String owner,String name){ClassDef c=classes.get(owner);check(c!=null,"missing class "+owner);
  for(var m:c.getMethods())if(m.getName().equals(name)&&m.getImplementation()!=null)return m;throw new AssertionError(owner+name);}
 static List<Instruction> code(Method m){var out=new ArrayList<Instruction>();m.getImplementation().getInstructions().forEach(out::add);return out;}
 static boolean call(Instruction i,String owner,String name){return i instanceof ReferenceInstruction r&&r.getReference() instanceof MethodReference m
  &&m.getDefiningClass().equals(owner)&&m.getName().equals(name);}
 static long count(Method m,String owner,String name){return code(m).stream().filter(i->call(i,owner,name)).count();}
 static boolean literal(Method m,String value){return code(m).stream().anyMatch(i->i instanceof ReferenceInstruction r&&r.getReference() instanceof StringReference s&&s.getString().equals(value));}
 public static void main(String[] args)throws Exception{
  String v=args[0];try(var zip=new ZipFile(args[1])){for(var entry:Collections.list(zip.entries()))if(entry.getName().matches("classes[0-9]*\\.dex")){
   byte[] bytes;try(var in=zip.getInputStream(entry)){bytes=in.readAllBytes();}
   for(var cls:new DexBackedDexFile(Opcodes.getDefault(),ByteBuffer.wrap(bytes)).getClasses())classes.put(cls.getType(),cls);
  }}
  String scheduler=v.equals("191")?"Lo/mdExternalSyntheticLambda0;":v.equals("226")?"Lo/settings;":"Lo/TTRewardVideoActivity8;";
  Method targets=method(scheduler,"haiagaruRefreshTargets");check(literal(targets,"haiagaruRefreshTargets")&&literal(targets,"haiagaru-refresh-targets"),"target work identity");
  for(String suffix:List.of("Threads","Boards")){
   Method m=method(scheduler,"haiagaruRefreshOpen"+suffix);
   check(literal(m,"haiagaru-open-"+suffix.toLowerCase(Locale.ROOT))&&count(m,P+"OpenTabsRefresh;","writeScope")==1,"open work scope "+suffix);
   check(count(m,P+"RefreshTargets;","enqueue")==0,"recursive target refresh");
  }
  String worker="Ljp/syoboi/a2chMate/autocheck/AutoCheckWork;";Method run=method(worker,"doWork");
  check(count(run,P+"RefreshTargets;","download")==1&&count(run,P+"RefreshTargets;","filter")==1,"registered patrol scope");
  Method group=null;for(var m:classes.get(worker).getMethods())if(countSafe(m,P+"OpenTabsRefresh;","downloadGroup"))group=m;
  check(group!=null&&count(group,P+"OpenTabsRefresh;","downloadRows")==1,"open tabs patrol scope");
  Method bridge=method(P+"OpenTabsRefresh;","nativeRefresh");int commands=0;
  for(var i:code(bridge))if(i instanceof ReferenceInstruction r&&r.getReference() instanceof MethodReference m){
   check(m.getParameterTypes().equals(List.of("I","Ljava/lang/Object;"))&&m.getReturnType().equals("Z"),"native refresh signature");commands++;
  }
  check(commands==2,"native board/thread dispatch");
  String editor=v.equals("191")?"Lo/p9ExternalSyntheticLambda6;":"Ljp/syoboi/a2chMate/feature/resedit/ResEditFragment;";
  String submit=v.equals("191")?"b":v.equals("226")?"n":"a";
  Method wrapper=null;for(var m:classes.get(editor).getMethods())if(m.getName().equals(submit)&&m.getImplementation()!=null&&count(m,P+"PostingIpWarning;","intercept")==1)wrapper=m;
  Method delegate=method(editor,"haiagaruIpOriginal"),confirmed=method(editor,"haiagaruIpConfirmed");
  check(wrapper!=null&&code(delegate).size()>8&&count(wrapper,P+"PostingIpWarning;","intercept")==1&&count(wrapper,editor,"haiagaruIpOriginal")==1
    &&count(wrapper,P+"BackgroundPostingUi;","beforeNativeSubmit")==1&&count(wrapper,P+"BackgroundPostingUi;","afterNativeSubmit")==1
    &&count(confirmed,editor,"haiagaruIpOriginal")==1,"posting warning and continuation");
  if(!v.equals("242")){
   String home=v.equals("191")?"Lo/r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk;":"Ljp/syoboi/a2chMate/fragment/HomeFragment;";
   Method click=null;for(var m:classes.get(home).getMethods())if(m.getName().equals("a")&&m.getParameterTypes().equals(List.of("I"))&&m.getReturnType().equals("V"))click=m;
   check(click!=null&&count(click,P+"HomeTabSort;","legacyTabIncrement")==1&&count(click,P+"HomeTabSort;","legacyTabToggle")==1,"legacy tab reselection boundary");
  }
  System.out.println("PASS "+v+" scoped patrol, open tab dispatch and posting guard boundaries");
 }
 static boolean countSafe(Method m,String owner,String name){return m.getImplementation()!=null&&count(m,owner,name)>0;}
}
