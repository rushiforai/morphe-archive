import java.io.*;import java.util.*;import org.jf.dexlib2.*;import org.jf.dexlib2.iface.*;import org.jf.dexlib2.iface.instruction.*;import org.jf.dexlib2.iface.reference.*;
/** Simulate guarded native entry prefixes. Android APIs/helper return values are models, not runtime UI tests. */
public final class VerifyFolderFirstLifecycle223 {
 static int checks;
 static void check(boolean ok,String msg){checks++;if(!ok)throw new AssertionError(msg);}
 static String execute(Method m,boolean initialized,boolean command,boolean intent){
  List<Instruction> code=new ArrayList<>();Map<Integer,Integer> offsets=new HashMap<>();int pos=0;for(Instruction i:m.getImplementation().getInstructions()){offsets.put(pos,code.size());code.add(i);pos+=i.getCodeUnits();}
  Object[] regs=new Object[m.getImplementation().getRegisterCount()];Arrays.fill(regs,new Object());boolean result=false,superCalled=false,stopped=false;int pc=0,at=0;String name=m.getName();boolean worker=name.equals("onStartCommand");
  if(worker&&!intent)regs[regs.length-3]=null;
  for(int steps=0;steps<100;steps++){
   Instruction i=code.get(pc);Opcode op=i.getOpcode();int next=at+i.getCodeUnits();
   if(op==Opcode.NOP){}
   else if(op==Opcode.IGET_OBJECT){FieldReference f=(FieldReference)((ReferenceInstruction)i).getReference();check(Arrays.asList("A","F","v").contains(f.getName()),"unexpected field "+f.getName());regs[((OneRegisterInstruction)i).getRegisterA()]=initialized?new Object():null;}
   else if(op==Opcode.CONST_4||op==Opcode.CONST_16||op==Opcode.CONST)regs[((OneRegisterInstruction)i).getRegisterA()]=((NarrowLiteralInstruction)i).getNarrowLiteral();
   else if(op==Opcode.MOVE_RESULT)regs[((OneRegisterInstruction)i).getRegisterA()]=result?1:0;
   else if(op==Opcode.IF_EQZ||op==Opcode.IF_NEZ){Object r=regs[((OneRegisterInstruction)i).getRegisterA()];boolean truth=r!=null&&(!(r instanceof Number)||((Number)r).intValue()!=0);if(op==Opcode.IF_NEZ?truth:!truth)next=at+((OffsetInstruction)i).getCodeOffset();}
   else if(op==Opcode.RETURN_VOID){check(superCalled,"missing super "+name);return "blocked";}
   else if(op==Opcode.RETURN){Object r=regs[((OneRegisterInstruction)i).getRegisterA()];if(worker){check(Integer.valueOf(2).equals(r),"worker non-sticky");if(command)check(!superCalled&&!stopped,"command handled before normal worker");else {check(superCalled,"worker super");check(stopped==!initialized,"stopSelf when unready");}}else check(Integer.valueOf(0).equals(r),"unready menu returns false");return "blocked";}
   else if(i instanceof ReferenceInstruction&&((ReferenceInstruction)i).getReference() instanceof MethodReference){MethodReference f=(MethodReference)((ReferenceInstruction)i).getReference();String owner=f.getDefiningClass(),target=f.getName();
    if(op==Opcode.INVOKE_SUPER||op==Opcode.INVOKE_SUPER_RANGE)superCalled=true;
    else if(owner.equals("Le/e/a/CacheFolders;")&&target.equals("page"))result=initialized;
    else if(owner.equals("Le/e/a/DownloadWorker115;")&&target.equals("command"))result=command;
    else if(owner.equals("Le/e/a/DownloadWorker115;")&&target.equals("ready"))result=initialized;
    else if(target.equals("stopSelf"))stopped=true;
    else if(owner.equals("Le/e/a/FeedbackFixes;")&&target.equals("prepareTheme")||owner.equals("Le/e/a/CacheControl110;")&&target.equals("started")||owner.equals("Le/e/a/TabRecovery244;")&&target.equals("menu")){}
    else if(target.equals("setTheme")||target.equals("getString")||owner.equals("Le/e/a/y0;")&&target.equals("a")||owner.equals("Ld/b/k/a;")&&target.equals("b")){check(initialized,"unready reached protected setup "+name);if(!name.equals("onCreateOptionsMenu"))check(superCalled,"missing super before setup "+name);return "setup";}
    else if(owner.equals("Le/e/a/v0;")&&target.equals("a")&&f.getParameterTypes().isEmpty()){check(initialized,"unready entered native setup");return "setup";}
    else throw new AssertionError("unexpected call "+owner+"->"+target);
   }else throw new AssertionError("unexpected opcode "+op);
   Integer idx=offsets.get(next);if(idx==null)throw new AssertionError("bad entry branch");pc=idx;at=next;
  }throw new AssertionError("entry did not settle");
 }
 public static void main(String[] args)throws Exception{
  MultiDexContainer<? extends DexFile> zip=DexFileFactory.loadDexContainer(new File(args[0]),Opcodes.getDefault());Map<String,ClassDef> types=new HashMap<>();for(String n:zip.getDexEntryNames())for(ClassDef c:zip.getEntry(n).getDexFile().getClasses())types.put(c.getType(),c);int paths=0;
  for(String owner:new String[]{"Lcom/sauzask/nicoid/NicoidCacheManagerActivity;","Lcom/sauzask/nicoid/NicoidDownloadCache;","Lcom/sauzask/nicoid/NicoidActivity;"})for(Method m:types.get(owner).getMethods())if((owner.contains("Manager")&&Arrays.asList("onCreate","onPause","onCreateOptionsMenu").contains(m.getName()))||owner.contains("Download")&&m.getName().equals("onStartCommand")||owner.equals("Lcom/sauzask/nicoid/NicoidActivity;")&&m.getName().equals("onPostCreate")){
   check("blocked".equals(execute(m,false,false,true)),"unready blocked");check("setup".equals(execute(m,true,false,true)),"ready setup");paths+=2;
   if(m.getName().equals("onStartCommand")){check("blocked".equals(execute(m,false,true,true)),"handled command");check("blocked".equals(execute(m,true,false,false)),"null intent");paths+=2;}
  }
  check(paths==12,"entry coverage");int routes=0,readyRoutes=0;for(Method m:types.get("Lcom/sauzask/nicoid/NicoidTopActivity$b;").getMethods())if(m.getName().equals("onItemClick"))for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction&&((ReferenceInstruction)i).getReference() instanceof MethodReference){MethodReference f=(MethodReference)((ReferenceInstruction)i).getReference();if(f.getName().equals("startActivity")){check(f.getDefiningClass().equals("Le/e/a/CacheFolders;"),"drawer bypass");routes++;}}
  for(Method m:types.get("Le/e/a/DownloadWorker115;").getMethods())if(m.getName().equals("ready"))for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction&&((ReferenceInstruction)i).getReference() instanceof MethodReference){MethodReference f=(MethodReference)((ReferenceInstruction)i).getReference();if(f.getDefiningClass().equals("Le/e/a/CacheFolders;")&&f.getName().equals("workerReady"))readyRoutes++;}
  check(routes==1&&readyRoutes==1,"drawer and worker delegation");System.out.println("PASS folder-first: "+paths+" modeled entry paths, "+checks+" checks; drawer and worker guards");
 }
}
