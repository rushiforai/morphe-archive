import java.io.*;
import java.util.*;
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.analysis.*;
import com.android.tools.smali.dexlib2.analysis.reflection.ReflectionClassDef;
/** Analyze control flow, not just the presence of a hook, before checking injected arguments. */
public final class CheckBridgeTypes265 {
 static boolean assignable(ClassPath cp,RegisterType actual,String expected){
  if(actual.category==RegisterType.NULL)return true;
  if(actual.category!=RegisterType.REFERENCE||actual.type==null)return false;
  if(expected.equals("Ljava/lang/Object;"))return true;
  String type=actual.type.getType();if(type.equals(expected))return true;
  Set<String> seen=new HashSet<>();while(type!=null&&seen.add(type)){if(type.equals(expected))return true;ClassDef c=cp.getClassDef(type);if(c.getInterfaces().contains(expected))return true;type=c.getSuperclass();}return false;
 }
 public static void main(String[] args)throws Exception {
  MultiDexContainer<? extends DexFile> files=DexFileFactory.loadDexContainer(new File(args[0]),Opcodes.getDefault());List<ClassProvider> providers=new ArrayList<>();List<ClassDef> classes=new ArrayList<>();for(String name:files.getDexEntryNames()){DexFile dex=files.getEntry(name).getDexFile();providers.add(new DexClassProvider(dex));classes.addAll(dex.getClasses());}
  providers.add(type->{try{return new ReflectionClassDef(Class.forName(type.substring(1,type.length()-1).replace('/','.'),false,CheckBridgeTypes265.class.getClassLoader()));}catch(Throwable missing){return null;}});
  ClassPath cp=new ClassPath(providers); java.util.regex.Pattern target=java.util.regex.Pattern.compile(args[1]),caller=java.util.regex.Pattern.compile(args[2]);int calls=0;
  for(ClassDef c:classes){if(!caller.matcher(c.getType()).find())continue;
   for(Method m:c.getMethods()){if(m.getImplementation()==null)continue;boolean relevant=false;for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction){Reference r=((ReferenceInstruction)i).getReference();if(r instanceof MethodReference&&target.matcher(((MethodReference)r).getDefiningClass()).find())relevant=true;}if(!relevant)continue;
    MethodAnalyzer analyzer=new MethodAnalyzer(cp,m,null,false);if(analyzer.getAnalysisException()!=null)throw new AssertionError(c.getType()+"->"+m.getName()+": "+analyzer.getAnalysisException());
    for(AnalyzedInstruction ai:analyzer.getAnalyzedInstructions()){Instruction i=ai.getInstruction();if(!(i instanceof ReferenceInstruction))continue;Reference r=((ReferenceInstruction)i).getReference();if(!(r instanceof MethodReference))continue;MethodReference ref=(MethodReference)r;if(!target.matcher(ref.getDefiningClass()).find())continue;
     int[] regs;if(i instanceof FiveRegisterInstruction){FiveRegisterInstruction v=(FiveRegisterInstruction)i;regs=new int[]{v.getRegisterC(),v.getRegisterD(),v.getRegisterE(),v.getRegisterF(),v.getRegisterG()};}else if(i instanceof RegisterRangeInstruction){RegisterRangeInstruction v=(RegisterRangeInstruction)i;regs=new int[v.getRegisterCount()];for(int n=0;n<regs.length;n++)regs[n]=v.getStartRegister()+n;}else throw new AssertionError("Unsupported call");
     int n=i.getOpcode()==com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC||i.getOpcode()==com.android.tools.smali.dexlib2.Opcode.INVOKE_STATIC_RANGE?0:1;for(CharSequence p:ref.getParameterTypes()){String expected=p.toString();if(expected.startsWith("L")||expected.startsWith("[")){RegisterType actual=ai.getPreInstructionRegisterType(regs[n]);if(!assignable(cp,actual,expected))throw new AssertionError(c.getType()+"->"+m.getName()+" @"+analyzer.getInstructionAddress(ai)+" "+ref.getName()+" argument "+n+": "+actual+" is not "+expected);}n+=expected.equals("J")||expected.equals("D")?2:1;}
     calls++;
    }
   }
  }
  if(calls<1)throw new AssertionError("Missing native hooks");System.out.println("Injected arguments: "+calls+" calls checked across native control flow");
 }
}
