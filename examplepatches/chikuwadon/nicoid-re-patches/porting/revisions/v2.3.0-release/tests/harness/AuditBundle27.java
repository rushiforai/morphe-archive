import java.io.*;
import java.util.*;
import app.morphe.patcher.*;
import app.morphe.patcher.dex.*;
import app.morphe.patcher.patch.*;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;
public class AuditBundle27 {
 public static class CheckedVerifier implements DexVerifier {
  private int dirs=0;
  public void verifyDexFile(File f){try{
   byte[] b=java.nio.file.Files.readAllBytes(f.toPath());java.nio.ByteBuffer h=java.nio.ByteBuffer.wrap(b).order(java.nio.ByteOrder.LITTLE_ENDIAN);
   if(b.length<112||h.getInt(32)!=b.length)throw new AssertionError("DEX length");
   java.security.MessageDigest d=java.security.MessageDigest.getInstance("SHA-1");d.update(b,32,b.length-32);if(!Arrays.equals(d.digest(),Arrays.copyOfRange(b,12,32)))throw new AssertionError("DEX signature");
   java.util.zip.Adler32 a=new java.util.zip.Adler32();a.update(b,12,b.length-12);if((int)a.getValue()!=h.getInt(8))throw new AssertionError("DEX checksum");
  }catch(Exception e){throw new RuntimeException(e);}}
  public void verifyDexDirectory(File f){File[] dex=f.listFiles(x->x.isFile()&&x.getName().matches("classes([0-9]+)?[.]dex"));if(dex==null||dex.length==0)throw new AssertionError("DEX directory count");for(File x:dex)verifyDexFile(x);dirs++;System.out.println("CheckedVerifier verified "+dex.length+" DEX files");}
  public void verifyApkFile(File f){System.out.println("CheckedVerifier APK callback "+f.getName());}
 }
 public static void main(String[] a) throws Exception {
  File bundle=new File(a[0]).getCanonicalFile(),apk=new File(a[1]).getCanonicalFile(),work=new File(a[2]).getCanonicalFile(),out=new File(a[3]).getCanonicalFile();
  if(work.exists()||out.exists())throw new IllegalArgumentException("existing output");
  PatchLoader.Jar patches=PatchKt.loadPatchesFromJar(Collections.singleton(bundle));
  if(patches.size()!=1)throw new IllegalStateException("unexpected patch count "+patches.size());
  for(Patch p:patches){
   PatchBundleInfo info=p.getBundle$morphe_patcher();System.out.println("Loaded bundle: "+info);
   if(info==null||!System.getProperty("audit.version", "2.2.1-dev.20").equals(info.getVersion())||!System.getProperty("audit.minPatcher", "2.5.0").equals(info.getPatcherVersion()))throw new IllegalStateException("unexpected bundle metadata");
  }
  PatcherConfig c=new PatcherConfig(apk,work,Collections.emptySet(),(a.length>4&&a[4].equals("verify")?new CheckedVerifier():NoOpDexVerifier.INSTANCE),null,null,false,null,Collections.emptyMap());
  try(Patcher p=new Patcher(c)){
   p.plusAssign(patches);
   long start=System.nanoTime();
   BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE,(scope,continuation)->p.invoke(patch->Unit.INSTANCE).collect((result,cont)->{
    System.out.println("Patch result "+result.getPatch()+" exception="+result.getException());if(result.getException()!=null)throw new RuntimeException(result.getException());return Unit.INSTANCE;
   },continuation));
   long compilation=System.nanoTime();
   p.writeApk(out);
   System.out.printf(Locale.ROOT,"Phase patch_ms=%.3f compile_package_ms=%.3f%n",(compilation-start)/1e6,(System.nanoTime()-compilation)/1e6);
   System.out.println("Output "+out.length());
  }
 }
}
