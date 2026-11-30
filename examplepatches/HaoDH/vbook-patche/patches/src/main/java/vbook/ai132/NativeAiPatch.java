package vbook.ai132;
import java.io.*;
import java.util.*;
import app.morphe.patcher.*;
import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.proxy.mutableTypes.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import kotlin.Unit;
public final class NativeAiPatch {
 private static InputStream resource(String n){InputStream i=NativeAiPatch.class.getResourceAsStream("/ai132/"+n);if(i==null)throw new IllegalStateException("Missing AI7 payload: "+n);return i;}
 private static Properties guards(){try(InputStream i=resource("guards.properties")){Properties p=new Properties();p.load(i);if(p.size()==0)throw new IllegalStateException("Empty guard manifest");return p;}catch(IOException e){throw new IllegalStateException(e);}}
 private static List<ClassDef> payload(){try(InputStream i=resource("methods.dex")){return new ArrayList<ClassDef>(DexBackedDexFile.fromInputStream(null,new BufferedInputStream(i)).getClasses());}catch(IOException e){throw new IllegalStateException(e);}}
 private static void check(BytecodePatchContext c){try{
  PackageMetadata p=c.getPackageMetadata();if(!"com.vbook.android".equals(p.getPackageName())||!"1.3.2".equals(p.getVersionName())||!"34".equals(p.getVersionCode()))throw new IllegalStateException("AI7 requires stock com.vbook.android 1.3.2 (34)");
  try(InputStream h=resource("helpers.dex")){for(ClassDef helper:DexBackedDexFile.fromInputStream(null,new BufferedInputStream(h)).getClasses())if(c.classDefByOrNull(helper.getType())!=null)throw new IllegalStateException("Helper already exists: "+helper.getType());} Properties g=guards();int n=0;for(ClassDef cl:payload()){ClassDef orig=c.classDefByOrNull(cl.getType());if(orig==null)throw new IllegalStateException("Missing target "+cl.getType());Map<String,Method> ms=DexSupport.methods(orig);for(Method m:cl.getMethods()){String k=DexSupport.key(m);Method old=ms.get(k);String h=g.getProperty(k);if(old==null||h==null||!h.equals(DexSupport.hash(old)))throw new IllegalStateException("Stock method mismatch: "+k);n++;}}if(n!=g.size())throw new IllegalStateException("Guard/payload count mismatch");
 }catch(Exception e){throw new IllegalStateException("AI7 guard rejected input",e);}}
 private static BytecodePatch create(){
  BytecodePatchBuilder guard=new BytecodePatchBuilder(null,"Validate stock native AI hook methods before changes",false);guard.execute(c->{check(c);return Unit.INSTANCE;});
  BytecodePatchBuilder b=new BytecodePatchBuilder("Native reader AI (vBook 1.3.2)","Reader AI actions and user-configured providers. Stock vBook 1.3.2 (34), ARM64 only.",false);
  b.compatibleWith(new Compatibility("com.vbook.android","vBook",null,ApkFileType.APK,(Integer)null,null,Collections.singletonList(new AppTarget("1.3.2",Collections.singletonMap(SupportedAbi.ARM64_V8A,34),false,null,"Stock ARM64")),FormFactor.MOBILE));
  b.dependsOn(guard.build$morphe_patcher());b.extendWith(()->resource("helpers.dex"));
  b.execute(c->{for(ClassDef cl:payload()){MutableClass dst=c.mutableClassDefBy(cl.getType());for(Method m:cl.getMethods()){String key=DexSupport.key(m);boolean direct=(m.getAccessFlags()&0xa)!=0||m.getName().startsWith("<");Set<MutableMethod> set=direct?dst.getDirectMethods():dst.getVirtualMethods();if(!set.removeIf(old->DexSupport.key(old).equals(key)))throw new IllegalStateException("Target disappeared "+key);set.add(new MutableMethod(m));}}return Unit.INSTANCE;});return b.build$morphe_patcher();
 }
 public static final BytecodePatch nativeReaderAiPatch=create();
 public static BytecodePatch getNativeReaderAiPatch(){return nativeReaderAiPatch;}
}
