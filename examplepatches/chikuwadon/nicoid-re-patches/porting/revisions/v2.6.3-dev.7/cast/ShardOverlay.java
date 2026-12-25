import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.writer.pool.DexPool;
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile;
import java.nio.file.*;
import java.util.*;
import java.io.*;
public class ShardOverlay {
 static final Opcodes OP=Opcodes.forApi(28);
 static Map<String,ClassDef> load(Path p) throws Exception {
   var out=new TreeMap<String,ClassDef>();
   for(var c:DexBackedDexFile.fromInputStream(OP,new ByteArrayInputStream(Files.readAllBytes(p))).getClasses()) {
     if(out.put(c.getType(),c)!=null) throw new IllegalArgumentException("duplicate: "+c.getType()); }
   return out;
 }
 public static void main(String[] args) throws Exception {
   Path p=Path.of(args[0]); var donor=load(p.resolve("donor.dex"));
   var plan=new TreeMap<String,Integer>(); for(String line:Files.readAllLines(p.resolve("plan.tsv"))) {
     String[] kv=line.split("\t"); if(plan.put(kv[0],Integer.parseInt(kv[1]))!=null)throw new IllegalArgumentException("duplicate plan"); }
   if(!plan.keySet().equals(donor.keySet()))throw new IllegalArgumentException("donor plan");
   for(int i=1;i<=3;i++){
     var old=load(p.resolve("sdk-"+i+".dex"));int n=0; int removed=0; for(String name:Files.readAllLines(p.resolve("delete.tsv"))) { if(old.remove(name)!=null) removed++; }
     for(var e:donor.entrySet()){
       if(old.containsKey(e.getKey()) && plan.get(e.getKey())!=i)throw new IllegalArgumentException("collision "+e.getKey());
       if(plan.get(e.getKey())==i){old.put(e.getKey(),e.getValue());n++;}}
     if(n!=0||removed!=0)DexPool.writeTo(p.resolve("new-"+i+".dex").toString(),new ImmutableDexFile(OP,old.values()));
     System.out.println("sdk-"+i+" -> "+old.size()+" classes, "+n+" donor declarations, "+removed+" removed");
   }
 }
}
