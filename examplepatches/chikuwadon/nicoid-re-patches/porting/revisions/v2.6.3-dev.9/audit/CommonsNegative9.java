import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.zip.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.value.EncodedValue;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.value.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import app.nicoid.patches.LegacyCommonsClosure8;
/** Actual baseline class definitions, explicit Patcher capability doubles.
 * Verify fail-closed gates and rollback of the existing production class. */
public class CommonsNegative9 {
 static final String ROOT="Lorg/apache/commons/lang3/StringEscapeUtils;",OLD_PREFIX="Lorg/apache/commons/lang3/",VEND_PREFIX="Le/e/a/vendor/lang3/",EXTRA="Lqa/UnknownLegacyReference;";
 static final String REMOVED=OLD_PREFIX+"ArrayUtils;";
 static int checks; static void need(boolean v,String label){checks++;if(!v)throw new AssertionError(label);}
 public static class Wrapper {
  ClassDef value;boolean failAfterSet;Wrapper(ClassDef c){value=c;}
  public ClassDef getClassDef(){return value;}
  public void setClassDef(ClassDef c){value=c;if(failAfterSet){failAfterSet=false;throw new IllegalStateException("fixture partial set failure");}}
 }
 public static class FailMap extends LinkedHashMap<String,Wrapper> {
  int failRemove=-1;int calls;
  @Override public Wrapper remove(Object key){
   Wrapper old=super.remove(key);
   if(failRemove>0&&++calls==failRemove){failRemove=-1;throw new IllegalStateException("fixture partial map removal");}
   return old;
  }
 }
 public static class PatchClasses {
  public final FailMap map=new FailMap();
  public Map<String,Wrapper> getClassMap$morphe_patcher(){return map;}
 }
 public static class Context {
  final PatchClasses p=new PatchClasses();
  public PatchClasses getPatchClasses$morphe_patcher(){return p;}
 }
 @SuppressWarnings("unchecked")static Set<String> productSet(String name)throws Exception{
  var f=LegacyCommonsClosure8.class.getDeclaredField(name);f.setAccessible(true);return (Set<String>)f.get(null);
 }
 static Map<String,ClassDef> load(String apk)throws Exception{
  Set<String> wanted=new HashSet<>();wanted.addAll(productSet("OLD"));wanted.addAll(productSet("VEND"));
  for(String c:productSet("CALLS"))wanted.add(c.substring(0,c.indexOf("->")));
  Map<String,ClassDef> r=new LinkedHashMap<>();
  try(ZipFile z=new ZipFile(apk)) {
   for(var e:Collections.list(z.entries()))if(e.getName().matches("classes[0-9]*\\.dex")){
    DexBackedDexFile dex=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(z.getInputStream(e)));
    for(ClassDef c:dex.getClasses())if(wanted.contains(c.getType()))need(r.put(c.getType(),c)==null,"duplicate actual class");
   }
  }
  need(r.keySet().equals(wanted),"missing actual fixture definitions");
  return r;
 }
 static Context fresh(Map<String,ClassDef> defs){Context c=new Context();defs.forEach((k,v)->c.p.map.put(k,new Wrapper(v)));return c;}
 static Map<String,ClassDef> snapshot(Context c){Map<String,ClassDef> r=new HashMap<>();c.p.map.forEach((k,v)->r.put(k,v.value));return r;}
 static void unchanged(Context c,Map<String,ClassDef> before,String label){
  var now=snapshot(c);
  need(now.size()==before.size(),label+" count");
  need(now.keySet().equals(before.keySet()),label+" names");
  for(var e:before.entrySet())need(now.get(e.getKey())==e.getValue(),label+" original object identity "+e.getKey());
  System.out.println("PASS "+label+" exact original class definitions");
 }
 static void reject(Context c,String label){var snap=snapshot(c);LegacyCommonsClosure8.apply(c);unchanged(c,snap,label);}
 static ClassDef extra(String superclass,EncodedValue value){
  var fields=value==null?List.<ImmutableField>of():List.of(new ImmutableField(EXTRA,"ref","Ljava/lang/String;",0x19,value,List.of(),Set.of()));
  return new ImmutableClassDef(EXTRA,1,superclass,List.of(),"NegativeFixture",List.of(),fields,List.of());
 }
 public static void main(String[] args)throws Exception{
  var base=load(args[0]);int count=base.size();System.out.println("Actual baseline DEX subset "+count+" root/caller/closure classes. Full app gate verified separately.");
  Context normal=fresh(base);LegacyCommonsClosure8.apply(normal);
  need(normal.p.map.size()==count-44,"normal 44 removal");need(normal.p.map.containsKey(ROOT),"required root");
  System.out.println("PASS normal actual subset removal 44");
  Context missing=fresh(base);missing.p.map.remove(REMOVED);reject(missing,"unexpected old inventory");
  Context missingVendor=fresh(base);missingVendor.p.map.remove(productSet("VEND").iterator().next());reject(missingVendor,"unexpected vendor inventory");
  Context missingCaller=fresh(base);String c=productSet("CALLS").iterator().next();missingCaller.p.map.remove(c.substring(0,c.indexOf("->")));reject(missingCaller,"unexpected actual caller inventory");
  Context ref=fresh(base);ref.p.map.put(EXTRA,new Wrapper(extra(REMOVED,null)));reject(ref,"unknown external superclass");
  Context stringRef=fresh(base);stringRef.p.map.put(EXTRA,new Wrapper(extra("Ljava/lang/Object;",new ImmutableStringEncodedValue("org.apache.commons.lang3.ArrayUtils"))));reject(stringRef,"unknown encoded reflective class name");
  Context noMember=fresh(base);ClassDef old=noMember.p.map.get(ROOT).value;
  noMember.p.map.get(ROOT).value=new ImmutableClassDef(old.getType(),old.getAccessFlags(),old.getSuperclass(),old.getInterfaces(),old.getSourceFile(),List.of(),old.getFields(),old.getMethods());reject(noMember,"unexpected MemberClasses annotation");
  Context failSet=fresh(base);failSet.p.map.get(ROOT).failAfterSet=true;reject(failSet,"rollback after root set mutation");
  Context failRemove=fresh(base);failRemove.p.map.failRemove=8;reject(failRemove,"rollback after eight class removals");
  // Runtime encoded method-handle descriptor must not hide a retired owner.
  var handle=new ImmutableMethodHandleReference(MethodHandleType.INVOKE_STATIC,new ImmutableMethodReference(REMOVED,"test",List.of(),"V"));
  Context hidden=fresh(base);hidden.p.map.put(EXTRA,new Wrapper(extra("Ljava/lang/Object;",new ImmutableMethodHandleEncodedValue(handle))));reject(hidden,"unknown encoded method handle");
  System.out.println("PASS all nine production closure negative/rollback gates; assertions="+checks);
 }
}
