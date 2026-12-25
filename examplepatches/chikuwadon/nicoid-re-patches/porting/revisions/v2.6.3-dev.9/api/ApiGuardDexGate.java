import java.io.*;
import java.nio.file.*;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.formatter.DexFormatter;

/** Runs the reviewed actual DEX guard/read instruction slices with old/new SDK
 * doubles. No claim of ART execution; branch offsets and referenced methods
 * are read from the assembled real DEX, not copied into a stand-alone model. */
public class ApiGuardDexGate {
 static final String SDK="Landroid/os/Build$VERSION;->SDK_INT:I";
 static final DexFormatter F=DexFormatter.INSTANCE;
 static int assertions,scenarios;
 static void ok(boolean b,String why){assertions++;if(!b)throw new AssertionError(why);}
 static class Code{
  Method m; List<Instruction> ins=new ArrayList<>();List<Integer> addr=new ArrayList<>();Map<Integer,Integer> pos=new HashMap<>();
  Code(Method m){this.m=m;int pc=0;for(var i:m.getImplementation().getInstructions()){addr.add(pc);pos.put(pc,ins.size());ins.add(i);pc+=i.getCodeUnits();}}
  String target(Instruction ins){if(ins instanceof ReferenceInstruction r){if(r.getReference() instanceof MethodReference mr)return F.getMethodDescriptor(mr);if(r.getReference() instanceof FieldReference fr)return F.getFieldDescriptor(fr);}return "";}
  int find(String tail){for(int i=0;i<ins.size();i++)if(target(ins.get(i)).endsWith(tail))return i;throw new AssertionError(tail);}
  int precedingSDK(int call){for(int i=call-1;i>=Math.max(0,call-7);i--)if(target(ins.get(i)).equals(SDK))return i;return call;}
  boolean catchAll(int at){int a=addr.get(at);for(var t:m.getImplementation().getTryBlocks())if(t.getStartCodeAddress()<=a&&a<t.getStartCodeAddress()+t.getCodeUnitCount())for(var h:t.getExceptionHandlers())if(h.getExceptionType()==null)return true;return false;}
  int jump(int pc,Instruction i){return pos.get(addr.get(pc)+((OffsetInstruction)i).getCodeOffset());}
  List<String> selectedCalls(){List<String> a=new ArrayList<>();for(var i:ins){String t=target(i);if(t.contains("->seekTo(")||t.contains("->getSampleTime()")||t.contains("->getSampleFlags()")||t.contains("->advance()")||t.contains("->selectTrack(")||t.contains("->writeSampleData(")||t.contains("->release()")||t.contains("->stop()")||t.contains("->delete()"))a.add(t);}return a;}
  List<String> exceptionalHandlers(){List<String> a=new ArrayList<>();for(var t:m.getImplementation().getTryBlocks())for(var h:t.getExceptionHandlers())a.add(h.getExceptionType()==null?"catchall":h.getExceptionType());return a;}
 }
 static Code method(DexFile dex,String name,String nm){for(var c:dex.getClasses())if(c.getType().equals("Le/e/a/"+name+";"))for(var m:c.getMethods())if(m.getName().equals(nm))return new Code(m);throw new AssertionError(name);}
 record Result(String outcome,int sampleCalls,int readCalls,int headingCalls,boolean catchall,boolean caughtByFinally){}
 static Result execute(Code code,int sdk,long sampleSize,int returned,int capacity,boolean nativeThrow,boolean heading,boolean mp3){
  String wanted=heading?"->setAccessibilityHeading(Z)V":"->getSampleSize()J";
  int site=code.find(wanted),pc=code.precedingSDK(site);
  long[] r=new long[40];if(!mp3)r[8]=capacity;else r[16]=1; // previous audio sample count, exposes old silent partial success
  long pending=0;
  int samples=0,reads=0,headings=0;boolean caught=false,thrownInTry=false;
  int limit=pc+80;
  for(int steps=0;steps<100;steps++){
   if(pc<0||pc>=code.ins.size())throw new AssertionError("branch target "+pc);
   Instruction i=code.ins.get(pc);String op=i.getOpcode().name,t=code.target(i);int next=pc+1;
   if(op.equals("sget")&&t.equals(SDK))r[((OneRegisterInstruction)i).getRegisterA()]=sdk;
   else if(op.startsWith("const")&&i instanceof WideLiteralInstruction lit && i instanceof OneRegisterInstruction a)r[a.getRegisterA()]=lit.getWideLiteral();
   else if(op.startsWith("move-result")&&i instanceof OneRegisterInstruction a)r[a.getRegisterA()]=pending;
   else if((op.startsWith("move")&&!op.equals("move-exception")||op.equals("int-to-long"))&&i instanceof TwoRegisterInstruction a)r[a.getRegisterA()]=r[a.getRegisterB()];
   else if(op.equals("cmp-long")){var a=(ThreeRegisterInstruction)i;r[a.getRegisterA()]=Long.compare(r[a.getRegisterB()],r[a.getRegisterC()]);}
   else if(op.startsWith("if-")){
    boolean pass=false;
    if(i instanceof TwoRegisterInstruction a){
     long x=r[a.getRegisterA()],y=r[a.getRegisterB()];
     pass=switch(op){case "if-lt"->x<y;case "if-gt"->x>y;case "if-ge"->x>=y;case "if-le"->x<=y;case "if-eq"->x==y;case "if-ne"->x!=y;default->throw new AssertionError(op);};
    }else if(i instanceof OneRegisterInstruction a){
     long x=r[a.getRegisterA()];pass=switch(op){case "if-ltz"->x<0;case "if-gtz"->x>0;case "if-gez"->x>=0;case "if-eqz"->x==0;case "if-nez"->x!=0;case "if-lez"->x<=0;default->throw new AssertionError(op);};
    }
    if(pass)next=code.jump(pc,i);
    if(heading && op.equals("if-lt")){
      ok(next==site || next==site+1,"heading branch precise successor");
      if(next==site+1)return new Result("heading-skip",samples,reads,headings,false,false);
    }
   }else if(op.startsWith("goto"))next=code.jump(pc,i);
   else if(t.endsWith("->setAccessibilityHeading(Z)V")){
    if(sdk<28)return new Result("missing-api",samples,reads,headings,false,false);
    headings++;return new Result("heading-native",samples,reads,headings,false,false);
   }else if(t.endsWith("->getSampleSize()J")){
    samples++;if(sdk<28)return new Result("missing-api",samples,reads,headings,code.catchAll(pc),false);
    pending=sampleSize;
   }else if(t.endsWith("->readSampleData(Ljava/nio/ByteBuffer;I)I")){
    reads++;if(nativeThrow)return new Result("native-reject",samples,reads,headings,code.catchAll(pc),code.catchAll(pc));pending=returned;
   }else if(t.endsWith("->capacity()I"))pending=capacity;
   else if(t.endsWith("->getSampleTime()J"))return new Result("continue",samples,reads,headings,false,false);
   else if(t.endsWith("Landroid/media/MediaMuxer;->stop()V"))return new Result("old-stop",samples,reads,headings,false,false);
   else if(op.equals("throw"))return new Result("io-reject",samples,reads,headings,code.catchAll(pc),code.catchAll(pc));
   else if(op.equals("iget-object")||op.equals("new-instance")||op.equals("const-string")||op.equals("const-string/jumbo")||op.equals("invoke-direct")||op.equals("nop")){}
   else if(op.startsWith("return"))return new Result("unexpected-return",samples,reads,headings,false,false);
   else throw new AssertionError("unhandled actual opcode "+op+" "+t+" pc="+pc);
   pc=next;
  }
  throw new AssertionError("slice did not terminate");
 }
 static void expect(Result a,String out,int pre,int read,int heading,String label){
  scenarios++;ok(a.outcome.equals(out),label+" outcome "+a);
  ok(a.sampleCalls==pre,label+" preflight calls");ok(a.readCalls==read,label+" read calls");ok(a.headingCalls==heading,label+" heading calls");
  if(out.equals("io-reject")||out.equals("native-reject"))ok(a.catchall&&a.caughtByFinally,label+" existing catchall finally covers throw/read");
 }
 public static void main(String[] a)throws Exception{
  DexFile before=DexFileFactory.loadDexFile(new File(a[0]),Opcodes.forApi(26)),after=DexFileFactory.loadDexFile(new File(a[1]),Opcodes.forApi(26));
  for(String name:List.of("DownloadUi115","PlayerActions281$OpenPicker")){
   String m=name.equals("DownloadUi115")?"show":"onClick";Code o=method(before,name,m),p=method(after,name,m);
   ok(o.m.getImplementation().getRegisterCount()==p.m.getImplementation().getRegisterCount(),"unchanged register allocation");
   for(int sdk:new int[]{26,27,28,37}){
    expect(execute(o,sdk,0,0,0,false,true,false),sdk<28?"missing-api":"heading-native",0,0,sdk<28?0:1,name+" old "+sdk);
    expect(execute(p,sdk,0,0,0,false,true,false),sdk<28?"heading-skip":"heading-native",0,0,sdk<28?0:1,name+" new "+sdk);
   }
  }
  for(boolean mp3:new boolean[]{false,true}){
   String name=mp3?"Mp3Audio214":"Mp4Transfer115",method=mp3?"muxPlatform":"platformMux";
   Code o=method(before,name,method),p=method(after,name,method);
   ok(o.m.getImplementation().getRegisterCount()==p.m.getImplementation().getRegisterCount(),name+" registers");
   ok(o.selectedCalls().equals(p.selectedCalls()),name+" seek/timestamp/flags/advance/write/release/stop/delete unchanged");
   ok(o.exceptionalHandlers().equals(p.exceptionalHandlers()),name+" original try handler types unchanged");
   for(int sdk:new int[]{26,27}){
    expect(execute(o,sdk,10,10,64,false,false,mp3),"missing-api",1,0,0,name+" old "+sdk);
    expect(execute(p,sdk,10,10,64,false,false,mp3),"continue",0,1,0,name+" oldSDK valid");
    expect(execute(p,sdk,64,64,64,false,false,mp3),"continue",0,1,0,name+" oldSDK exact capacity");
    expect(execute(p,sdk,65,65,64,false,false,mp3),"io-reject",0,1,0,name+" oldSDK bogus returned size");
    expect(execute(p,sdk,-1,-1,64,false,false,mp3),"io-reject",0,1,0,name+" oldSDK unexpected EOS");
    expect(execute(p,sdk,100,0,64,true,false,mp3),"native-reject",0,1,0,name+" AOSP insufficient-buffer exception");
   }
   for(int sdk:new int[]{28,37}){
    expect(execute(p,sdk,10,10,64,false,false,mp3),"continue",1,1,0,name+" native preflight valid");
    expect(execute(p,sdk,65,65,64,false,false,mp3),"io-reject",1,0,0,name+" native preflight too large");
    expect(execute(p,sdk,12,65,64,false,false,mp3),"io-reject",1,1,0,name+" inconsistent returned size");
    expect(execute(p,sdk,-1,-1,64,false,false,mp3),"io-reject",1,1,0,name+" unexpected EOS");
   }
   expect(execute(o,28,8,-1,64,false,false,mp3),mp3?"old-stop":"io-reject",1,1,0,name+" old inconsistent read negative");
   expect(execute(o,28,8,65,64,false,false,mp3),"continue",1,1,0,name+" old inconsistent returned overflow");
  }
  System.out.println("PASS actual DEX instruction slice doubles "+scenarios+" scenarios / "+assertions+" assertions; old failures reproduced, API28+ retained, bounds/finally and media operation references verified");
 }
}
