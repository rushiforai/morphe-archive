package app.nicoid.patches;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import java.util.*;
import java.nio.file.*;
public final class CastClosureProbe {
  public static void main(String[] args)throws Exception {
    DexBackedDexFile d=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new java.io.ByteArrayInputStream(Files.readAllBytes(Paths.get(args[0]))));
    Map<String,ClassDef> all=new HashMap<>();for(ClassDef c:d.getClasses())all.put(c.getType(),c);
    Set<String> del=new HashSet<>(Arrays.asList("Llegacy/X;","Lold/Replace;","Lold/Hidden;"));
    Map<String,ClassDef> next=new HashMap<>();for(String n:Arrays.asList("Lold/Hidden;","Lold/Replace;","Lold/Parent;","Ljava/lang/Object;"))next.put(n,Objects.requireNonNull(all.get(n)));
    int ok=0,bad=0;
    for(ClassDef c:d.getClasses()){String name=c.getType();
      if(!name.startsWith("Lcase/"))continue;
      boolean expected=name.startsWith("Lcase/Good");CastClosure265 scanner=new CastClosure265(del,next.keySet(),new CastMembers265(del,next));
      try{scanner.invoke(c);if(!expected)throw new AssertionError("accepted stale "+name);ok++;}
      catch(IllegalStateException e){if(expected||!e.getMessage().startsWith("Cast migration:"))throw e;bad++;}
    }
    if(ok!=4||bad!=18)throw new AssertionError("incomplete fixture: "+ok+"/"+bad);
    System.out.println("PASS parsed real DEX: "+ok+" safe + "+bad+" independent stale type/member failures");
  }
}
