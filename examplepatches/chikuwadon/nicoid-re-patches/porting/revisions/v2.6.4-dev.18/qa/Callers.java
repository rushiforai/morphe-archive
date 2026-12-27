import java.io.*;import java.util.*;import java.util.zip.*;
import com.android.tools.smali.dexlib2.Opcodes;import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.iface.instruction.*;import com.android.tools.smali.dexlib2.iface.reference.*;
public class Callers {
 public static void main(String[] args)throws Exception {int types=0,methods=0,edges=0,suspect=0;boolean old=args[1].equals("before");
  try(ZipFile z=new ZipFile(args[0])){for(ZipEntry e:Collections.list(z.entries())){if(!e.getName().matches("classes[0-9]*\\.dex"))continue;
   var dex=DexBackedDexFile.fromInputStream(Opcodes.getDefault(),new BufferedInputStream(z.getInputStream(e)));
   for(ClassDef c:dex.getClasses()){types++;for(Method m:c.getMethods()){if(m.getImplementation()==null)continue;methods++;
    boolean reflect=false,owner=false,member=false; for(Instruction i:m.getImplementation().getInstructions()){
     if(!(i instanceof ReferenceInstruction ri))continue;var ref=ri.getReference();
     if(ref instanceof TypeReference tr && tr.getType().equals("Le/e/a/PageCache;"))owner=true;
     if(ref instanceof StringReference sr){String s=sr.getString();if(s.equals("e.e.a.PageCache")||s.equals("Le/e/a/PageCache;"))owner=true;if(s.equals("fetch")||s.equals("saveFetched317"))member=true;}
     if(ref instanceof MethodReference r){String n=r.getName();if(r.getDefiningClass().equals("Ljava/lang/Class;")&&(n.equals("getDeclaredMethod")||n.equals("getMethod")))reflect=true;
      if(r.getDefiningClass().equals("Le/e/a/PageCache;")&&(n.equals("fetch")||n.equals("saveFetched317"))){
      System.out.println(c.getType()+"->"+m.getName()+" : "+n);edges++;
      if(!old||!c.getType().equals("Le/e/a/PageCache;")||!(n.equals("fetch")&&m.getName().equals("fetchDiskBridge251")||n.equals("saveFetched317")&&m.getName().equals("input")))throw new AssertionError("unexpected consumer");}}
    }if(owner&&member&&reflect)suspect++;}}}}
  System.out.printf("types=%d implemented methods=%d private target callsites=%d literal same-method reflective references=%d%n",types,methods,edges,suspect);
  if(edges!=(old?2:0)||suspect!=0)throw new AssertionError();
 }
}
