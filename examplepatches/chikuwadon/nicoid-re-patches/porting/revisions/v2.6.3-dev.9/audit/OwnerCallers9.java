import java.io.*;import java.util.*;import java.util.zip.*;
import com.android.tools.smali.dexlib2.*;import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.iface.instruction.*;import com.android.tools.smali.dexlib2.iface.reference.*;import com.android.tools.smali.dexlib2.formatter.DexFormatter;
/** Direct external callers and exact-name reflective strings for reviewed state owners. */
public class OwnerCallers9 {
 static final DexFormatter F=DexFormatter.INSTANCE;
 static String[] names={"DrawerFront208","DrawerFront209","DrawerFront210","DrawerFront211","FullscreenViewport204","FullscreenViewport205","FullscreenViewport209","FollowFeed","PortraitTimeline213","PopupFrame233","PlayerGestures","ModernShorts","ModernEnhancements","CommentGraph215"};
 public static void main(String[] a)throws Exception{
  TreeMap<String,TreeSet<String>> rows=new TreeMap<>();for(String n:names)rows.put(n,new TreeSet<>());
  try(ZipFile z=new ZipFile(a[0])){for(var e:Collections.list(z.entries()))if(e.getName().matches("classes[0-9]*\\.dex")){
   var d=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(z.getInputStream(e)));
   for(ClassDef c:d.getClasses())for(com.android.tools.smali.dexlib2.iface.Method m:c.getMethods())if(m.getImplementation()!=null)
    for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction){
     Reference r=((ReferenceInstruction)i).getReference();String key=null,kind="";if(r instanceof MethodReference x){key=x.getDefiningClass();kind=F.getMethodDescriptor(x);}
     else if(r instanceof StringReference x){key=x.getString();kind="literal:"+key;}
     if(key==null)continue;
     for(String n:names){String type="Le/e/a/"+n;if(!c.getType().equals(type+";")&&!c.getType().startsWith(type+"$")&&(key.equals(type+";")||key.startsWith(type+"$")||key.equals("e.e.a."+n)))rows.get(n).add(F.getMethodDescriptor(m)+"\t"+i.getOpcode().name+"\t"+kind);}
    }
  }}
  System.out.println("owner\tcaller\topcode\ttarget");
  for(var e:rows.entrySet()){System.err.println(e.getKey()+" "+e.getValue().size());for(String s:e.getValue())System.out.println(e.getKey()+"\t"+s);}
 }
}
