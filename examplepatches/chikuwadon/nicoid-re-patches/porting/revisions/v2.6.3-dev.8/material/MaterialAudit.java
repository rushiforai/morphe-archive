import java.io.*;import java.util.*;import java.nio.file.*;import java.util.zip.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
/** Actual APK before -> overlay Material DEX; same SDK and all caller types. */
public class MaterialAudit {
 static Map<String,ClassDef> defs(byte[]b)throws Exception {
  Map<String,ClassDef>m=new TreeMap<>();var d=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new ByteArrayInputStream(b));for(var c:d.getClasses())if(m.put(c.getType(),c)!=null)throw new AssertionError("duplicate "+c.getType());return m;
 }
 public static void main(String[]args)throws Exception {
  var base=ClosureAudit.apk(args[0]);Map<String,ClassDef>old;
  try(var z=new ZipFile(args[1])){old=defs(z.getInputStream(z.getEntry("nicoid/material-slider.mpe")).readAllBytes());}
  for(String n:old.keySet())if(!base.containsKey(n))throw new AssertionError("old Material type absent from applied dev7 "+n);
  Path out=Path.of(args[3]);Files.createDirectories(out);
  ClosureAudit.run(base,Set.of(),out.resolve("old.tsv"));
  var nr=defs(Files.readAllBytes(Path.of(args[2])));
  var removed=new TreeSet<String>(old.keySet());removed.removeAll(nr.keySet());var added=new TreeSet<String>(nr.keySet());added.removeAll(old.keySet());
  base.keySet().removeAll(old.keySet());
  for(var e:nr.entrySet())if(base.put(e.getKey(),e.getValue())!=null)throw new AssertionError("collision "+e.getKey());
  old.clear();nr.clear();System.gc();
  ClosureAudit.run(base,removed,out.resolve("candidate.tsv"));
  var oldErrors=new TreeSet<String>(Files.readAllLines(out.resolve("old.tsv")));var nextErrors=new TreeSet<String>(Files.readAllLines(out.resolve("candidate.tsv")));
  var addedErr=new TreeSet<String>(nextErrors);addedErr.removeAll(oldErrors);var resolved=new TreeSet<String>(oldErrors);resolved.removeAll(nextErrors);
  Files.write(out.resolve("new.tsv"),addedErr);Files.write(out.resolve("resolved.tsv"),resolved);System.out.println("removed="+removed.size()+" added="+added.size()+" new linkage residual="+addedErr.size()+" resolved="+resolved.size());if(!addedErr.isEmpty())throw new AssertionError("unresolved candidate linkage");
 }
}
