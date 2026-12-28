import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.io.*;import java.util.*;

/** Bytecode evidence on actual migrated Cast classes after late replacement. Does not simulate Google's device. */
public final class CastFlow265 {
 static void need(boolean ok,String why){if(!ok)throw new IllegalStateException(why);}
 static final String S="Lcom/sauzask/nicoid/NicoidChormecastSenderService", Q="Le/e/a/CastQueue265;->";
 static final Map<String,String> expected=Map.of(
     "sender.a(Z)Z","prepareMove","sender.e()V","loading","sender.onDestroy()V","stopped",
     "sender.onCastDisconnected()V","stopped","listener.<init>("+S+";)V","listener",
     "listener.onReceiverMessage(Ljava/lang/String;)V","accepts,ended,status,described");
 public static void main(String[] a)throws Exception{
   var z=DexFileFactory.loadDexContainer(new File(a[0]),Opcodes.forApi(28));int count=0,checks=0;Set<String> found=new HashSet<>();
   for(String entry:z.getDexEntryNames())for(ClassDef c:z.getEntry(entry).getDexFile().getClasses()){
    String group=c.getType().equals(S+";")?"sender":c.getType().equals(S+"$a;")?"listener":null;if(group==null)continue;
    for(Method m:c.getMethods())if(m.getImplementation()!=null){
     String name=group+"."+m.toString().split("->",2)[1];List<Instruction> is=new ArrayList<>();List<Integer> pos=new ArrayList<>();int off=0;
     List<String> calls=new ArrayList<>();int send=-1,loaded=-1;
     for(Instruction i:m.getImplementation().getInstructions()){
       int ix=is.size();is.add(i);pos.add(off);off+=i.getCodeUnits();
       if(!(i instanceof ReferenceInstruction r)||!(r.getReference() instanceof MethodReference mr))continue;
       String ref=mr.toString();if(ref.equals("Lapp/nicoid/castmigration/NicoidCastServiceConnection;->trySend(Ljava/lang/String;Ljava/lang/String;)Z")){need(send<0,"duplicate transport in "+name);send=ix;}
       if(ref.startsWith(Q)){calls.add(mr.getName());count++;if(mr.getName().equals("loading"))loaded=ix;}
     }
     if(!calls.isEmpty()||expected.containsKey(name)){
       need(expected.containsKey(name)&&expected.get(name).equals(String.join(",",calls)),"unexpected/missing actual hooks "+name+" "+calls);
       need(found.add(name),"duplicate native method "+name);
     }
     if(loaded>=0){
       need(send>=0&&loaded>send+2&&is.get(send+1).getOpcode()==Opcode.MOVE_RESULT&&is.get(send+2).getOpcode()==Opcode.IF_EQZ,"no transport acceptance branch");
       OneRegisterInstruction tested=(OneRegisterInstruction)is.get(send+2);
       need(((OneRegisterInstruction)is.get(send+1)).getRegisterA()==tested.getRegisterA(),"test not applied to send outcome");
       int fail=pos.indexOf(pos.get(send+2)+((OffsetInstruction)tested).getCodeOffset());
       need(fail>loaded&&is.get(fail).getOpcode()==Opcode.RETURN_VOID,"failed send may publish load");
       for(int j=send+3;j<loaded;j++)need(!(is.get(j) instanceof OffsetInstruction),"unguarded path between success and loading");
       checks++;
     }
    }
   }
   need(found.equals(expected.keySet())&&count==9&&checks==1,"missing effective receiver edges: "+found+"/"+count);
   System.out.println("PASS: 9 effective Cast lifecycle/receiver queue calls in 6 native methods and real send-failure return branch");
 }
}
