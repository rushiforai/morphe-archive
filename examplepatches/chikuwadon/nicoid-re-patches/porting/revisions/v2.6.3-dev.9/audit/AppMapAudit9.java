import java.io.*;import java.util.*;import java.util.zip.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.formatter.DexFormatter;
/** Conservative static field and collection call inventory; references alone are not leaks. */
public final class AppMapAudit9 {
 static final DexFormatter F=DexFormatter.INSTANCE;
 static boolean product(String c){
  return (c.startsWith("Le/e/a/")&&!c.startsWith("Le/e/a/vendor/")&&!c.matches("(?i).*?(bike.?run|bicycle|cycle.?run).*"))||c.startsWith("Lcom/sauzask/nicoid/");
 }
 static boolean maptype(String s){return s.matches("Ljava/util/(?:WeakHashMap|HashMap|LinkedHashMap|IdentityHashMap|Map|HashSet|Set|ArrayList|List|LinkedHashSet);")||s.matches("Landroid/util/(?:ArrayMap|SparseArray|LruCache);");}
 static boolean call(MethodReference r){String n=r.getName();return maptype(r.getDefiningClass())&&Set.of("put","putAll","putIfAbsent","remove","clear","add","addAll","size","get","containsKey","getOrDefault").contains(n);}
 public static void main(String[] args)throws Exception{
  SortedSet<String> rows=new TreeSet<>();int cc=0,maps=0;
  try(ZipFile z=new ZipFile(args[0])){
   for(var e:Collections.list(z.entries()))if(e.getName().matches("classes[0-9]*\\.dex")){
    var d=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(z.getInputStream(e)));
    for(ClassDef c:d.getClasses())if(product(c.getType())){
     cc++;Set<String> owned=new TreeSet<>();
     for(Field f:c.getStaticFields())if(maptype(f.getType())){owned.add(F.getFieldDescriptor(f));rows.add("field\t"+c.getType()+"\t"+F.getFieldDescriptor(f)+"\t");maps++;}
     for(com.android.tools.smali.dexlib2.iface.Method m:c.getMethods())if(m.getImplementation()!=null){
      Set<String> used=new TreeSet<>(),calls=new TreeSet<>();
      for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction){
       Reference r=((ReferenceInstruction)i).getReference();
       if(r instanceof FieldReference f&&owned.contains(F.getFieldDescriptor(f)))used.add(F.getFieldDescriptor(f));
       if(r instanceof MethodReference meth&&call(meth))calls.add(F.getMethodDescriptor(meth));
      }
      if(!used.isEmpty())for(String f:used)rows.add("use\t"+c.getType()+"\t"+F.getMethodDescriptor(m)+"\t"+f+" | "+String.join(";",calls));
     }
    }
   }
  }
  System.out.println("kind\ttype\tmember\tstatic_field_and_collection_ops");
  rows.forEach(System.out::println);
  System.err.println("actual product classes "+cc+" static collection fields "+maps+" rows "+rows.size());
 }
}
