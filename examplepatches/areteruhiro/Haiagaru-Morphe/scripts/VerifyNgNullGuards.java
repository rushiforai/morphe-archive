import java.io.*;
import java.util.*;
import java.util.zip.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
/** Verify the actual patched DEX guards, original iterator targets and registers. */
public final class VerifyNgNullGuards {
 public static void main(String[] args) throws Exception {
  for(String apk:args) try(ZipFile zip=new ZipFile(apk)) {
   int checked=0;
   for(var entry:Collections.list(zip.entries())) if(entry.getName().matches("classes[0-9]*\\.dex")) {
    var dex=DexBackedDexFile.fromInputStream(Opcodes.getDefault(),new BufferedInputStream(zip.getInputStream(entry)));
    for(var cls:dex.getClasses()) if(cls.getType().equals("Ljp/syoboi/a2chMate/ng/NGWord;"))
     for(var method:cls.getMethods()) if(method.getImplementation()!=null) {
      var code=new ArrayList<Instruction>();method.getImplementation().getInstructions().forEach(code::add);
      int[] address=new int[code.size()];for(int i=1;i<code.size();i++)address[i]=address[i-1]+code.get(i-1).getCodeUnits();
      for(int i=2;i<code.size();i++) if(code.get(i).getOpcode()==Opcode.CHECK_CAST && code.get(i) instanceof ReferenceInstruction cast && cast.getReference().toString().equals("Ljp/syoboi/a2chMate/ng/NGWord$Item;") && code.get(i-2) instanceof ReferenceInstruction call && call.getReference() instanceof MethodReference ref && ref.getDefiningClass().equals("Ljava/util/Iterator;") && ref.getName().equals("next")) {
       Instruction guard=code.get(i+1);
       if(guard.getOpcode()!=Opcode.IF_EQZ || ((OneRegisterInstruction)guard).getRegisterA()!=((OneRegisterInstruction)code.get(i)).getRegisterA())throw new AssertionError("Missing null guard: "+method);
       int target=address[i+1]+((OffsetInstruction)guard).getCodeOffset(),j=Arrays.binarySearch(address,target);
       if(j<0 || !(code.get(j) instanceof ReferenceInstruction back) || !(back.getReference() instanceof MethodReference check) || !check.getDefiningClass().equals("Ljava/util/Iterator;") || !check.getName().equals("hasNext"))throw new AssertionError("Invalid loop target: "+method);
       checked++;
      }
     }
   }
   if(checked<1)throw new AssertionError("NG iterator coverage missing "+apk+" / "+checked);
   System.out.println("PASS "+apk+" / "+checked+" guarded native NG loops");
  }
 }
}

