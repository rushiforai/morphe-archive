import java.util.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;

class VerifyRefreshTriggerHooks {
 static Method find(Map<String,ClassDef> classes,String owner,String name,List<String> params) {
  for(var m:classes.get(owner).getMethods())
   if(m.getName().equals(name)&&m.getParameterTypes().equals(params))return m;
  throw new AssertionError(owner+name);
 }
 static void same(Method original,Method applied,boolean selectedCopy) {
  if(original.getImplementation().getRegisterCount()!=applied.getImplementation().getRegisterCount())
   throw new AssertionError("registers");
  var expected=VerifySearchHistoryHooks.code(original).stream().map(VerifySearchHistoryHooks::key).toList();
  var actual=new ArrayList<>(VerifySearchHistoryHooks.code(applied).stream().map(VerifySearchHistoryHooks::key).toList());
  if(selectedCopy)expected=expected.stream().map(s->s.startsWith("CONST_STRING ")
    ?s.replace("reloadRatedOnly","haiagaruRefreshTargets").replace("autocheck","haiagaru-refresh-targets"):s).toList();
  if(!expected.equals(actual)){
   var differences=new ArrayList<String>();
   for(int i=0;i<Math.min(expected.size(),actual.size());i++)if(!expected.get(i).equals(actual.get(i)))
    differences.add(i+": "+expected.get(i)+" / "+actual.get(i));
   throw new AssertionError("native instructions "+applied+" sizes "+expected.size()+"/"+actual.size()+" "+differences);
  }
 }
 public static void main(String[] args)throws Exception {
  String v=args[0],owner=v.equals("191")?"Lo/mdExternalSyntheticLambda0;":v.equals("226")?"Lo/settings;":"Lo/TTRewardVideoActivity8;";
  String name=v.equals("226")?"b":"c";var p=List.of("Landroid/content/Context;","Z");
  var before=VerifySearchHistoryHooks.classes(args[1]);var after=VerifySearchHistoryHooks.classes(args[2]);
  same(find(before,owner,name,p),find(after,owner,name,p),false);
  same(find(before,owner,name,p),find(after,owner,"haiagaruRefreshTargets",p),true);
  if(v.equals("191")){
   // Other patches also modify this dispatcher; verify the scoped entry hook.
   var method=find(after,"Lo/pa;","e",List.of("I","Ljava/lang/Object;"));
   var first=method.getImplementation().getInstructions().iterator().next();
   if(!(first instanceof ReferenceInstruction r)||!r.getReference().toString().contains("RefreshTargets;->refresh")
     ||!(first instanceof RegisterRangeInstruction range)
     ||range.getStartRegister()!=method.getImplementation().getRegisterCount()-3||range.getRegisterCount()!=2)
    throw new AssertionError("dispatcher hook operands");
  }
  System.out.println("PASS "+v+": native scheduler retained; selected copy changes only its two identifiers");
 }
}
