import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;

/** QA reader for an actual MPP or APK; outputs DEX callsites, not proof of branch reachability. */
class DexEdges265 {
 public static void main(String[] args) throws Exception {
    Pattern caller=Pattern.compile(args[1]),callee=Pattern.compile(args[2]);
    int dexCount=0,n=0;
    try(ZipFile z=new ZipFile(args[0])){
     Enumeration<? extends ZipEntry> es=z.entries();
     while(es.hasMoreElements()){
      ZipEntry e=es.nextElement(); if(!e.getName().matches("classes[0-9]*\\.dex|nicoid/[^/]+\\.(?:mpe|dex)"))continue;
      try(BufferedInputStream in=new BufferedInputStream(z.getInputStream(e))){
       in.mark(8);int h=in.read();in.reset();if(h!=100)continue;
       DexBackedDexFile d=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),in);dexCount++;
       for(ClassDef c:d.getClasses())for(Method m:c.getMethods()){
        MethodImplementation impl=m.getImplementation();String from=m.toString();
        if(impl==null||!caller.matcher(from).find())continue;
        int pc=0;
        for(Instruction i:impl.getInstructions()){
          if(i instanceof ReferenceInstruction){Reference r=((ReferenceInstruction)i).getReference();
           if(r instanceof MethodReference && callee.matcher(r.toString()).find()){
            System.out.println(e.getName()+"\t"+from+"\t"+pc+"\t"+i.getOpcode().name+"\t"+r);n++;}
          }pc+=i.getCodeUnits();
        }
       }
      }
     }
    }
    System.err.println("dexMembers="+dexCount+" matchedDirectCallsites="+n);
 }
}
