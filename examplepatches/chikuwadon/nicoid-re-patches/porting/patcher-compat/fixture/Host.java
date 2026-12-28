import java.io.*;
import java.lang.reflect.Constructor;
import java.util.*;
import app.morphe.patcher.*;
import app.morphe.patcher.patch.*;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;

/** Exercise the real desktop Jar loader, dependency executor, compiler and APK writer. */
public final class Host {
  // PatcherConfig desktop additions changed constructor arity. Preserve host defaults (including verifier).
  private static PatcherConfig config(File apk,File dir) throws Exception {
    for(Constructor<?> c:PatcherConfig.class.getConstructors()){
      Class<?>[] t=c.getParameterTypes();
      if(t.length<4 || t[0]!=File.class || t[1]!=File.class ||
         !t[t.length-1].getName().equals("kotlin.jvm.internal.DefaultConstructorMarker") ||
         t[t.length-2]!=int.class)continue;
      Object[] a=new Object[t.length];a[0]=apk;a[1]=dir;a[t.length-2]=-4;
      for(int j=2;j<t.length-2;j++){if(t[j]==boolean.class)a[j]=false;if(t[j]==int.class)a[j]=0;}
      return (PatcherConfig)c.newInstance(a);
    }
    throw new IllegalStateException("PatcherConfig unsupported");
  }
  public static void main(String[] args)throws Exception {
    File bundle=new File(args[0]), input=new File(args[1]), tmp=new File(args[2]), output=new File(args[3]);
    if(tmp.exists()||output.exists())throw new IllegalArgumentException("fresh destination required");
    PatchLoader.Jar patches=PatchKt.loadPatchesFromJar(Collections.singleton(bundle));
    if(patches.size()!=1)throw new IllegalStateException("expected one discoverable patch; got "+patches.size());
    for(Patch e:patches){if(!args[4].equals(e.getName()))throw new IllegalStateException("unexpected patch: "+e.getName());}
    try(Patcher p=new Patcher(config(input,tmp))){
      p.plusAssign(patches);
      BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE,(scope,continuation)->p.invoke(patch->Unit.INSTANCE).collect((r,cont)->{
        if(r.getException()!=null)throw new RuntimeException(r.getException());return Unit.INSTANCE;
      },continuation));
      p.writeApk(output);
    }
  }
}
