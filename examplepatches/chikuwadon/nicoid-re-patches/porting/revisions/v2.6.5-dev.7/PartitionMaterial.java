import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;

/** A pinned class-layout optimization, not class removal or a Patcher version gate. */
public final class PartitionMaterial {
 static void write(String out, Set<ClassDef> defs, Opcodes op)throws Exception {
  DexFile view=new DexFile(){public Set<? extends ClassDef> getClasses(){return defs;}public Opcodes getOpcodes(){return op;}};
  DexPool.writeTo(out,view);
 }
 static String digest(Collection<String> names)throws Exception {
  return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((String.join("\n",names)+"\n").getBytes(StandardCharsets.UTF_8)));
 }
 public static void main(String[] a)throws Exception {
  var op=Opcodes.forApi(28);
  byte[] mask=HexFormat.of().parseHex(Files.readString(Path.of(a[1])).trim());
  try(var in=new BufferedInputStream(new FileInputStream(a[0]))){
   var orig=DexBackedDexFile.fromInputStream(op,in);var all=new TreeMap<String,ClassDef>();
   for(var def:orig.getClasses()) if(all.put(def.getType(),def)!=null) throw new IllegalStateException("duplicate");
   if(all.size()!=659 || !digest(all.keySet()).equals("ca25cd55b1ee220dd6c89bcb3dd76929babd1f9338466e7452db4714f48d91a3") || mask.length!=(all.size()+7)/8) throw new IllegalStateException("parent inventory");
   var stable=new LinkedHashSet<ClassDef>();var mutable=new LinkedHashSet<ClassDef>();var stableNames=new ArrayList<String>();int n=0;
   for(var entry:all.entrySet()){
    boolean keep=(mask[n/8]&(1<<(n%8)))!=0;
    (keep?stable:mutable).add(entry.getValue());n++;
    if(keep) stableNames.add(entry.getKey());
   }
   if(stable.size()!=522 || mutable.size()!=137 || !digest(stableNames).equals("4a169da1eec06ade81459e0ed35866af11b6fdc94eaf253ab8c59f7b10fe0dbd"))throw new IllegalStateException("partition mismatch");
   write(a[2],stable,op);write(a[3],mutable,op);
   System.out.println("Stable "+stable.size()+", mutable "+mutable.size());
  }
 }
}
