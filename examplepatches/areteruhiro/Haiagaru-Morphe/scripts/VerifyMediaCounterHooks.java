import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.util.*;
import java.util.zip.*;

/** Check the rewritten counter call and its operands; other patches also edit this method. */
public final class VerifyMediaCounterHooks {
 static Map<String,ClassDef> load(String path)throws Exception {
  var result=new HashMap<String,ClassDef>();
  try(var zip=new ZipFile(path)){for(var e:Collections.list(zip.entries()))if(e.getName().matches("classes[0-9]*\\.dex"))
   try(var in=new java.io.BufferedInputStream(zip.getInputStream(e))){for(var c:DexBackedDexFile.fromInputStream(Opcodes.getDefault(),in).getClasses())
    if(Set.of("Ljp/syoboi/a2chMate/activity/ImagesViewer2Activity;","Lo/VN10;").contains(c.getType()))result.put(c.getType(),c);}}
  return result;
 }
 static boolean call(Instruction i,String owner,String name){return i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference m
  && m.getDefiningClass().equals(owner)&&m.getName().equals(name);}
 public static void main(String[] args)throws Exception {
  var before=load(args[0]);int hooks=0;
  for(var c:load(args[1]).values())for(var m:c.getMethods())if(m.getImplementation()!=null){
   var code=new ArrayList<Instruction>();m.getImplementation().getInstructions().forEach(code::add);
   for(var instruction:code)if(call(instruction,"Lapp/morphe/extension/chmate/MediaViewerNavigation;","setNativeCounter")){
    Method original=null;for(var old:before.get(c.getType()).getMethods())if(old.getName().equals(m.getName())&&old.getParameterTypes().equals(m.getParameterTypes()))original=old;
    if(original==null||original.getImplementation().getRegisterCount()!=m.getImplementation().getRegisterCount())throw new AssertionError("Counter registers");
    Instruction nativeCall=null;for(var i:original.getImplementation().getInstructions())if(call(i,"Landroid/widget/TextView;","setText")
      && ((MethodReference)((ReferenceInstruction)i).getReference()).getParameterTypes().equals(List.of("Ljava/lang/CharSequence;"))){nativeCall=i;break;}
    if(nativeCall==null||nativeCall.getOpcode()!=Opcode.INVOKE_VIRTUAL||instruction.getOpcode()!=Opcode.INVOKE_STATIC)throw new AssertionError("Counter call");
    var a=(FiveRegisterInstruction)nativeCall;var b=(FiveRegisterInstruction)instruction;
    if(a.getRegisterCount()!=2||b.getRegisterCount()!=2||a.getRegisterC()!=b.getRegisterC()||a.getRegisterD()!=b.getRegisterD())throw new AssertionError("Counter operands");
    hooks++;
   }
  }
  if(hooks!=1)throw new AssertionError("Expected one counter hook: "+hooks);
  System.out.println("PASS native counter operands and register contract");
 }
}
