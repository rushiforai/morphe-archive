import java.io.*;
import java.util.*;
import app.morphe.patcher.*;
import app.morphe.patcher.dex.*;
import app.morphe.patcher.patch.*;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;
public class AuditBundle26 {
 public static void main(String[] a) throws Exception {
  File bundle=new File(a[0]).getCanonicalFile(),apk=new File(a[1]).getCanonicalFile(),work=new File(a[2]).getCanonicalFile(),out=new File(a[3]).getCanonicalFile();
  if(work.exists()||out.exists())throw new IllegalArgumentException("existing output");
  PatchLoader.Jar patches=PatchKt.loadPatchesFromJar(Collections.singleton(bundle));
  if(patches.size()!=1)throw new IllegalStateException("unexpected patch count "+patches.size());
  for(Patch p:patches){
   PatchBundleInfo info=p.getBundle$morphe_patcher();System.out.println("Loaded bundle: "+info);
   if(info==null||!System.getProperty("audit.version", "2.2.1-dev.20").equals(info.getVersion())||!System.getProperty("audit.minPatcher", "2.5.0").equals(info.getPatcherVersion()))throw new IllegalStateException("unexpected bundle metadata");
  }
  PatcherConfig c=new PatcherConfig(apk,work,Collections.emptySet(),BytecodeMode.valueOf(a[4]),NoOpDexVerifier.INSTANCE,null,null,false,null,Collections.emptyMap());
  try(Patcher p=new Patcher(c)){
   p.plusAssign(patches);
   BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE,(scope,continuation)->p.invoke(patch->Unit.INSTANCE).collect((result,cont)->{
    System.out.println("Patch result "+result.getPatch()+" exception="+result.getException());if(result.getException()!=null)throw new RuntimeException(result.getException());return Unit.INSTANCE;
   },continuation));
   if(c.getBytecodeMode$morphe_patcher()!=BytecodeMode.STRIP_SAFE)throw new IllegalStateException("not STRIP_SAFE");
   p.writeApk(out);System.out.println("Output "+out.length());
  }
 }
}
