import java.util.*;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;

class VerifyNativeAutoReloadMinimum {
 public static void main(String[] args)throws Exception {
  String version=args[0];var classes=VerifySearchHistoryHooks.classes(args[1]);
  String owner=version.equals("191")?"Lo/loadThirdPartyMediatedAd;":"Ljp/syoboi/a2chMate/ui/reslist/ResListFragment;";
  String name=version.equals("191")?"c":"E";var params=version.equals("191")?List.of("J"):List.<String>of();
  Method method=null;for(var m:classes.get(owner).getMethods())
   if(m.getName().equals(name)&&m.getParameterTypes().equals(params)&&m.getReturnType().equals("V"))method=m;
  if(method==null)throw new AssertionError("timer method");
  var code=VerifySearchHistoryHooks.code(method);int found=0;
  for(int i=0;i<code.size();i++)if(code.get(i) instanceof ReferenceInstruction r
   &&r.getReference() instanceof MethodReference ref&&ref.getDefiningClass().equals("Lapp/morphe/extension/chmate/LegacyAutoReload;")
   &&ref.getName().equals("nativeMinimumMillis")){
   found++;
   if(!ref.getParameterTypes().equals(List.of("J"))||!ref.getReturnType().equals("J")
    ||code.get(i+1).getOpcode()!=Opcode.MOVE_RESULT_WIDE)throw new AssertionError("signature");
   int result=((OneRegisterInstruction)code.get(i+1)).getRegisterA();
   if(version.equals("191")){
    if(i!=0||!(code.get(i) instanceof RegisterRangeInstruction range)||range.getRegisterCount()!=2
      ||range.getStartRegister()!=method.getImplementation().getRegisterCount()-2
      ||result!=range.getStartRegister())throw new AssertionError("native parameter");
   }else{
    if(!(code.get(i) instanceof FiveRegisterInstruction range)||range.getRegisterCount()!=2
      ||range.getRegisterC()!=0||range.getRegisterD()!=1||result!=0
      ||code.get(i+2).getOpcode()!=Opcode.IPUT_WIDE
      ||!(code.get(i+2) instanceof ReferenceInstruction store)||!(store.getReference() instanceof FieldReference field)
      ||!field.getDefiningClass().equals("Lo/accessgetAndroidLevel;")||!field.getName().equals("d"))
      throw new AssertionError("native timer store");
   }
  }
  if(found!=1)throw new AssertionError("hook count "+found);
  System.out.println("PASS "+version+": native minimum hook and wide registers");
 }
}
