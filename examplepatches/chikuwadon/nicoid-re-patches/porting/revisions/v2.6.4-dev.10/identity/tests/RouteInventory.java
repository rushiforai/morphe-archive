import java.io.*;import java.util.*;import java.util.zip.*;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
/** Enumerate concrete incoming video launch/switch dispatch edges from all applied app DEX (not runtime coverage). */
public class RouteInventory {
 public static void main(String[] argv)throws Exception {
  var targets=Map.of("VideoTabInlineController248",Set.of("open","startFromList","startFromContext","intent","feedIntent257","fromFeed257","relatedFromInfo279","relatedFromStandalone279","select","openSlot","route","nativeOpenD7"),"TabNativeD7",Set.of("open"),"TabRoutes228",Set.of("listPopupInfo253","hostIntentPopupInfo253","playlistInfo263","receive263"),"VideoExtras",Set.of("open","start","openVideo","play"));
  var out=new TreeSet<String>();int dex=0;
  try(var z=new ZipFile(argv[0])){var es=z.entries();while(es.hasMoreElements()){var e=es.nextElement();if(!e.getName().matches("classes[0-9]*\\.dex"))continue;dex++;
   try(var in=new BufferedInputStream(z.getInputStream(e))){for(var c:DexBackedDexFile.fromInputStream(Opcodes.forApi(28),in).getClasses())for(var m:c.getMethods()){
    var body=m.getImplementation();if(body==null)continue;for(var ins:body.getInstructions())if(ins instanceof ReferenceInstruction){
     var ref=((ReferenceInstruction)ins).getReference();if(!(ref instanceof MethodReference))continue;var r=(MethodReference)ref;
     String t=r.getDefiningClass();if(!t.startsWith("Le/e/a/"))continue;t=t.substring(7,t.length()-1);
     var names=targets.get(t);if(names==null||!names.contains(r.getName()))continue;
     out.add(c.getType()+"->"+m.getName()+"\t"+t+"."+r.getName()+"("+r.getParameterTypes()+")");
    }
   }}
  }}
  if(dex<1||out.size()<18)throw new IllegalStateException("insufficient scope "+dex+" "+out.size());System.out.println(dex+" DEX, "+out.size()+" distinct static incoming edges");for(var s:out)System.out.println(s);
 }
}
