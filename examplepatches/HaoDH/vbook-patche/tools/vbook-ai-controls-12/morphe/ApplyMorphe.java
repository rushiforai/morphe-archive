package vbook.ai133;
import java.io.*;import java.util.*;
import app.morphe.patcher.*;import app.morphe.patcher.patch.*;import app.morphe.patcher.dex.*;
import kotlin.Unit;import kotlinx.coroutines.*;import kotlinx.coroutines.flow.*;
public final class ApplyMorphe {
 public static void main(String[] a)throws Exception {
  if(a.length!=4)throw new IllegalArgumentException("patch.mpp stock.apk workdir output.apk");
  PatchLoader loader=new PatchLoader.Jar(Collections.singleton(new File(a[0])));System.out.println("Loaded patches: "+loader.size());Patch selected=null;for(Patch candidate:loader)if("Native reader AI (vBook 1.3.3)".equals(candidate.getName())){if(selected!=null)throw new IllegalStateException("Duplicate AI patch");selected=candidate;}if(selected==null)throw new IllegalStateException("Missing native reader AI patch");
  PatcherConfig config=new PatcherConfig(new File(a[1]),new File(a[2]),Collections.emptySet(),BytecodeMode.FULL,NoOpDexVerifier.INSTANCE,null,null,true,(task,done,total)->{},Collections.emptyMap());
  try(Patcher patcher=new Patcher(config)){
   patcher.plusAssign(Collections.singleton(selected));
   java.util.List<PatchResult> results=(java.util.List<PatchResult>)BuildersKt.runBlocking(kotlin.coroutines.EmptyCoroutineContext.INSTANCE,(scope,cont)->FlowKt.toList(patcher.invoke(p->{System.out.println("Applying "+p.getName());return Unit.INSTANCE;}),new ArrayList<PatchResult>(),(kotlin.coroutines.Continuation)cont));
   for(PatchResult r:results){if(r.getException()!=null)throw new IllegalStateException("Patch failed: "+r.getPatch().getName(),r.getException());}
   patcher.writeApk(new File(a[3]));System.out.println("Morphe wrote "+a[3]);
  }
 }
}
