import java.io.*;import java.nio.file.*;import java.util.*;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
/** Low-memory exact class overlay, retaining all unmodified ClassDefs from the input DEX. */
public class OverlayDex9 {
 static Map<String,ClassDef> load(Path p,Opcodes op)throws Exception{
  var r=new TreeMap<String,ClassDef>();
  try(var stream=new BufferedInputStream(Files.newInputStream(p))){
   for(var c:DexBackedDexFile.fromInputStream(op,stream).getClasses())
    if(r.put(c.getType(),c)!=null)throw new IllegalArgumentException("duplicate "+c.getType());
  }
  return r;
 }
 public static void main(String[] args)throws Exception{
  if(args.length!=5)throw new IllegalArgumentException("api old.dex donor.dex exact-plan.tsv out.dex");
  Opcodes op=Opcodes.forApi(Integer.parseInt(args[0]));var old=load(Path.of(args[1]),op);var donor=load(Path.of(args[2]),op);
  var plan=new TreeMap<String,String>();int add=0;
  for(var row:Files.readAllLines(Path.of(args[3]))){
   String[] a=row.split("\t");if(a.length!=2||plan.put(a[0],a[1])!=null)throw new IllegalArgumentException("invalid plan");
  }
  if(!plan.keySet().equals(donor.keySet()))throw new IllegalArgumentException("donor exact type inventory mismatch");
  int original=old.size();
  for(var e:donor.entrySet()){
   String n=e.getKey(),kind=plan.get(n);boolean present=old.containsKey(n);
   if(kind.equals("replace")){if(!present)throw new IllegalArgumentException("missing replacement "+n);}
   else if(kind.equals("add")){if(present)throw new IllegalArgumentException("addition collision "+n);add++;}
   else throw new IllegalArgumentException("unknown operation");
   old.put(n,e.getValue());
  }
  if(old.size()!=original+add)throw new IllegalStateException("class count");
  // Give the writer the actual backed ClassDefs, not a second fully copied
  // ImmutableDexFile. For deterministic order, use the sorted exact type map.
  Set<ClassDef> defs=new LinkedHashSet<>(old.values());
  DexFile view=new DexFile(){public Set<? extends ClassDef> getClasses(){return defs;}public Opcodes getOpcodes(){return op;}};
  DexPool.writeTo(args[4],view);
  System.out.println("DEX "+original+" -> "+defs.size()+" classes; "+plan.size()+" reviewed donor definitions; "+add+" additions");
 }
}
