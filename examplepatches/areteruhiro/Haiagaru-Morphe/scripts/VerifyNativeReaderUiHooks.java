import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.zip.*;

/** Verify the native reader hooks independently of other patches in the same methods. */
public final class VerifyNativeReaderUiHooks {
 public static void main(String[] args)throws Exception {
  String version=args[2];String owner=switch(version){case "191"->"Lo/getLabel;";case "226"->"Lo/OpenJSSEPlatformCompanion;";default->"Lo/getImageView;";};
  int cache=0,prepare=0,patrol=0;
  try(var zip=new ZipFile(args[1])){for(var entry:Collections.list(zip.entries()))if(entry.getName().matches("classes[0-9]*\\.dex")){
   byte[] data;try(var in=zip.getInputStream(entry)){data=in.readAllBytes();}
   for(var cls:new DexBackedDexFile(Opcodes.getDefault(),ByteBuffer.wrap(data)).getClasses()){
    if(cls.getType().startsWith("Lapp/morphe/extension/"))continue;
    for(var method:cls.getMethods())if(method.getImplementation()!=null){
     var code=new ArrayList<Instruction>();method.getImplementation().getInstructions().forEach(code::add);
     for(int i=0;i<code.size();i++)if(code.get(i) instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference call){
      String target=call.getDefiningClass(),name=call.getName();
      if(target.equals("Lapp/morphe/extension/chmate/NativeSubjectCache;")&&name.equals("result")){
       if(!cls.getType().equals(owner)||method.getImplementation().getRegisterCount()<3||i<2||i+2>=code.size()
        ||code.get(i-2).getOpcode()!=Opcode.CHECK_CAST||code.get(i-1).getOpcode()!=Opcode.IGET
        ||code.get(i+1).getOpcode()!=Opcode.MOVE_RESULT_OBJECT||code.get(i+2).getOpcode()!=Opcode.CHECK_CAST)
        throw new AssertionError("Invalid subject cache sequence");
       cache++;
      }
      if(target.equals("Lapp/morphe/extension/chmate/PostingMenuPlacement;")&&name.equals("prepare"))prepare++;
      if(target.equals("Lapp/morphe/extension/chmate/PatrolErrorDetails;")&&Set.of("record","recordInfo").contains(name))patrol++;
     }
    }
   }
  }}
  if(cache!=1||prepare!=(version.equals("191")?0:1)||patrol<1)throw new AssertionError("Reader hooks: "+cache+"/"+prepare+"/"+patrol);
  System.out.println("PASS "+version+" subject cache sequence, posting placement and patrol error hooks");
 }
}
