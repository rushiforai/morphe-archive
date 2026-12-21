package vbook.ai136;
import java.io.*;import java.util.*;import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.immutable.*;
public class MergeBundleTest {
 public static void main(String[]a)throws Exception{
  Map<String,ClassDef> source=DexSupport.apk(new File(a[0]));String type="Lcom/android/tools/r8/annotations/LambdaMethod;";ClassDef annotation=source.get(type);if(annotation==null)throw new AssertionError("Missing test annotation");
  Map<String,ClassDef> map=new TreeMap<>();MergeBundle.add(map,annotation);MergeBundle.add(map,annotation);if(map.size()!=1||map.get(type)!=annotation)throw new AssertionError("Duplicate not preserved");
  ClassDef altered=new ImmutableClassDef(type,annotation.getAccessFlags()^0x10,annotation.getSuperclass(),annotation.getInterfaces(),annotation.getSourceFile(),annotation.getAnnotations(),annotation.getFields(),annotation.getMethods());
  try{MergeBundle.add(map,altered);throw new IllegalStateException("Changed annotation accepted");}catch(AssertionError expected){}
  ClassDef ordinary=source.values().stream().filter(c->c.getType().startsWith("Lvbook/")).findFirst().get();MergeBundle.add(map,ordinary);try{MergeBundle.add(map,ordinary);throw new IllegalStateException("Patch class collision accepted");}catch(AssertionError expected){}
  System.out.println("PASS identical D8 annotation deduplicated; changed annotation and ordinary patch-class collisions rejected");
 }
}
