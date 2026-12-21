package vbook.ai139;
import java.io.*;
import java.util.*;
import app.morphe.patcher.*;
import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import kotlin.Unit;
public final class NativeAiPatch {
 private static InputStream resource(String n){InputStream i=NativeAiPatch.class.getResourceAsStream("/ai139/"+n);if(i==null)throw new IllegalStateException("Missing AI18 payload: "+n);return i;}
 private static Properties guards(){try(InputStream i=resource("guards.properties")){Properties p=new Properties();p.load(i);if(p.size()==0)throw new IllegalStateException("Empty guard manifest");return p;}catch(IOException e){throw new IllegalStateException(e);}}
 private static List<ClassDef> payload(){try(InputStream i=resource("methods.dex")){return new ArrayList<ClassDef>(DexBackedDexFile.fromInputStream(null,new BufferedInputStream(i)).getClasses());}catch(IOException e){throw new IllegalStateException(e);}}
 private static void check(BytecodePatchContext c){try{
  PackageMetadata p=c.getPackageMetadata();if(!"com.vbook.android".equals(p.getPackageName())||!"1.4.0".equals(p.getVersionName())||!"44".equals(p.getVersionCode()))throw new IllegalStateException("AI18 requires stock com.vbook.android 1.4.0 (44)");
  try(InputStream h=resource("helpers.dex")){for(ClassDef helper:DexBackedDexFile.fromInputStream(null,new BufferedInputStream(h)).getClasses())if(c.classDefByOrNull(helper.getType())!=null)throw new IllegalStateException("Helper already exists: "+helper.getType());} Properties g=guards();int n=0;for(ClassDef cl:payload()){ClassDef orig=c.classDefByOrNull(cl.getType());if(orig==null)throw new IllegalStateException("Missing target "+cl.getType());Map<String,Method> ms=DexSupport.methods(orig);for(Method m:cl.getMethods()){String k=DexSupport.key(m);Method old=ms.get(k);String h=g.getProperty(k);if(h==null||(h.equals("absent")?old!=null||!DexSupport.compat(m):old==null||!h.equals(DexSupport.hash(old))))throw new IllegalStateException("Stock method mismatch: "+k);n++;}}if(n!=g.size())throw new IllegalStateException("Guard/payload count mismatch");
 }catch(Exception e){throw new IllegalStateException("AI18 guard rejected input",e);}}
 private static String sha(byte[] bytes)throws Exception {StringBuilder out=new StringBuilder();for(byte v:java.security.MessageDigest.getInstance("SHA-256").digest(bytes))out.append(String.format(java.util.Locale.ROOT,"%02x",v&255));return out.toString();}
 private static RawResourcePatch crypto(){
  RawResourcePatchBuilder b=new RawResourcePatchBuilder(null,"Use verified compatible source decoder for vBook 1.4.0 ARM64",false);
  b.execute(c->{try{
   PackageMetadata p=c.getPackageMetadata();if(!"com.vbook.android".equals(p.getPackageName())||!"1.4.0".equals(p.getVersionName())||!"44".equals(p.getVersionCode()))throw new IllegalStateException("Crypto compatibility requires stock 1.4.0 ARM64 (44)");
   java.nio.file.Path file=c.get("lib/arm64-v8a/libscript.so",true).toPath();
   if(!sha(java.nio.file.Files.readAllBytes(file)).equals("1cdf371ab0dbe0292663141399270923d28c911d43bbd5c7ef2d3a1c43fde959"))throw new IllegalStateException("Unexpected stock crypto library");
   try(InputStream in=resource("crypto-v132-arm64.so")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] block=new byte[8192];int n;while((n=in.read(block))!=-1)out.write(block,0,n);byte[] bytes=out.toByteArray();if(!sha(bytes).equals("ba6668868b1900b2d615aa26d3430894c5e555dbf116896c0be899c42e7e78bb"))throw new IllegalStateException("Invalid compatible crypto payload");java.nio.file.Path compat=file.resolveSibling("libvbcrypto_compat.so");if(java.nio.file.Files.exists(compat))throw new IllegalStateException("Compatibility library already exists");java.nio.file.Files.write(compat,bytes);}
   return Unit.INSTANCE;
  }catch(Exception e){throw new IllegalStateException("Crypto guard rejected input",e);}});return b.build$morphe_patcher();
 }
 private static BytecodePatch create(){
  BytecodePatchBuilder guard=new BytecodePatchBuilder(null,"Validate stock native AI hook methods before changes",false);guard.execute(c->{check(c);return Unit.INSTANCE;});
  BytecodePatchBuilder b=new BytecodePatchBuilder("Native reader AI (vBook 1.4.0)","Reader AI, bounded TTS prefetch, local Premium state and compatible source decoder. Stock vBook 1.4.0 (44), ARM64 only. Server entitlements unchanged.",false);
  b.compatibleWith(new Compatibility("com.vbook.android","vBook",null,ApkFileType.APK,(Integer)null,null,Collections.singletonList(new AppTarget("1.4.0",Collections.singletonMap(SupportedAbi.ARM64_V8A,44),false,null,"Stock ARM64")),FormFactor.MOBILE));
  b.dependsOn(guard.build$morphe_patcher(),crypto());b.extendWith(()->resource("helpers.dex"));
  b.execute(c->{for(ClassDef cl:payload()){MutableClass dst=c.mutableClassDefBy(cl.getType());for(Method m:cl.getMethods()){String key=DexSupport.key(m);boolean direct=(m.getAccessFlags()&0xa)!=0||m.getName().startsWith("<");Set<MutableMethod> set=direct?dst.getDirectMethods():dst.getVirtualMethods();if(!set.removeIf(old->DexSupport.key(old).equals(key))&&!DexSupport.compat(m))throw new IllegalStateException("Target disappeared "+key);set.add(new MutableMethod(m));}}return Unit.INSTANCE;});return b.build$morphe_patcher();
 }
 public static final BytecodePatch nativeReaderAiPatch=create();
 public static BytecodePatch getNativeReaderAiPatch(){return nativeReaderAiPatch;}
}
