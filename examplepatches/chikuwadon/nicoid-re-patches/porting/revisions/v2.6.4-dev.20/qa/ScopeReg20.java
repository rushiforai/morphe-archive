import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import com.android.tools.smali.dexlib2.analysis.*;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
/** Host Dexlib2 dataflow plus invocation/field/wide register checks, not ART. */
public class ScopeReg20 {
 static final String THUMB="Le/e/a/SharedThumbnail319;", CTRL="Le/e/a/VideoTabInlineController248;",
   INFO="Lcom/sauzask/nicoid/NicoidVideoInfoFragment;", HANDLER="Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;",
   FOLLOW="Le/e/a/CommentListExtras$Follow;", VER="Le/e/a/PatchVersion237;";
 static final Set<String> full=Set.of(THUMB,HANDLER);
 static final Map<String,Set<String>> scoped=Map.of(CTRL,Set.of("queueRequest248","cancel","thumbnailOwner319"),INFO,Set.of("a"),FOLLOW,Set.of("run"),VER,Set.of("display","value"));
 static ZipFile android;
 static Map<String,ClassDef> defs=new HashMap<>();
 static List<ClassProvider> providers=new ArrayList<>();
 static Map<String,List<String>> externalAncestors=new HashMap<>();
 static Set<String> unknown=new TreeSet<>(); static int calls=0,fields=0,returns=0,wide=0;
 static boolean active(Method m) {
  String c=m.getDefiningClass();if(full.contains(c))return true;
  if(!scoped.containsKey(c))return false;
  if(c.equals(INFO))return m.getName().equals("a")&&m.getParameterTypes().toString().equals("[Landroid/widget/ImageView;]")&&m.getReturnType().equals("V");
  return scoped.get(c).contains(m.getName());
 }
 static void ok(boolean a,String m){if(!a)throw new AssertionError(m);}
 static void load(File a,boolean primary)throws Exception{
  List<byte[]> datas=new ArrayList<>();
  if(a.getName().endsWith(".dex"))datas.add(Files.readAllBytes(a.toPath()));
  else try(var z=new ZipFile(a)){
   for(var e:Collections.list(z.entries()))if(e.getName().matches("classes[0-9]*\\.dex"))datas.add(z.getInputStream(e).readAllBytes());
  }
  for(var bytes:datas){var d=new DexBackedDexFile(null,bytes);providers.add(new DexClassProvider(d));for(var c:d.getClasses())defs.putIfAbsent(c.getType(),c);}
 }
 static String className(Object[] cp,int i){return "L"+cp[(int)cp[i]]+";";}
 static List<String> externalParents(String t) throws Exception{
  if(t.startsWith("["))return List.of("Ljava/lang/Object;","Ljava/io/Serializable;","Ljava/lang/Cloneable;");
  if(externalAncestors.containsKey(t))return externalAncestors.get(t);
  List<String> out=new ArrayList<>();boolean found=false;
  if(t.startsWith("Ljava/")||t.startsWith("Ljavax/")){
   try{
    var c=Class.forName(t.substring(1,t.length()-1).replace('/','.'),false,ClassLoader.getPlatformClassLoader());
    var p=c.getSuperclass();if(p!=null)out.add("L"+p.getName().replace('.','/')+";");
    for(var q:c.getInterfaces())out.add("L"+q.getName().replace('.','/')+";");
    found=true;
   }catch(ClassNotFoundException|LinkageError x){}
  }
  if(!found){
   var entry=android.getEntry(t.substring(1,t.length()-1)+".class");
   if(entry!=null)try(var d=new DataInputStream(android.getInputStream(entry))){
    ok(d.readInt()==0xcafebabe,"class header");
    d.readUnsignedShort();d.readUnsignedShort();
    Object[] cp=new Object[d.readUnsignedShort()];
    for(int i=1;i<cp.length;i++){
     int k=d.readUnsignedByte();
     switch(k){
      case 1:cp[i]=d.readUTF();break;
      case 7:cp[i]=d.readUnsignedShort();break;
      case 3:case 4:case 9:case 10:case 11:case 12:case 17:case 18:d.skipNBytes(4);break;
      case 5:case 6:d.skipNBytes(8);i++;break;
      case 8:case 16:case 19:case 20:d.skipNBytes(2);break;
      case 15:d.skipNBytes(3);break;
      default:throw new IOException("CP tag "+k);
     }
    }
    d.readUnsignedShort();d.readUnsignedShort();int s=d.readUnsignedShort();if(s!=0)out.add(className(cp,s));
    int n=d.readUnsignedShort();for(int i=0;i<n;i++)out.add(className(cp,d.readUnsignedShort()));found=true;
   }
  }
  if(!found)unknown.add("external hierarchy "+t);
  externalAncestors.put(t,out);return out;
 }
 static boolean assign(String from,String to,Set<String> seen)throws Exception{
  if(from.equals(to)||to.equals("Ljava/lang/Object;")&&from.startsWith("L")||to.equals("Ljava/lang/Object;")&&from.startsWith("["))return true;
  if(from.startsWith("[")&&to.startsWith("[")){
   String a=from.substring(1),b=to.substring(1);
   if(!a.startsWith("L")&&!a.startsWith("[")||!b.startsWith("L")&&!b.startsWith("["))return a.equals(b);
   return assign(a,b,seen);
  }
  if(!seen.add(from))return false;
  List<String> p=new ArrayList<>();var c=defs.get(from);
  if(c!=null){if(c.getSuperclass()!=null)p.add(c.getSuperclass());p.addAll(c.getInterfaces());}
  else p.addAll(externalParents(from));
  for(String a:p)if(assign(a,to,seen))return true;
  return false;
 }
 static String typ(AnalyzedInstruction a,int r){return a.getPreInstructionRegisterType(r).toString();}
 static String name(String s){return s.substring(1,s.indexOf(',')>=0?s.indexOf(','):s.indexOf(')'));}
 static int check(AnalyzedInstruction a,int r,String t,boolean init,String msg)throws Exception{
  String st=typ(a,r),k=name(st);
  if(t.startsWith("L")||t.startsWith("[")){
   if(k.equals("Null"))return 1;
   ok(k.equals("Reference")||init&&(k.equals("UninitRef")||k.equals("UninitThis")),msg+" v"+r+" expected "+t+" got "+st);
   String from=st.substring(st.lastIndexOf(',')+1,st.length()-1);
   // DEX method analysis lacks the complete Android SDK hierarchy; independent check.
   ok(assign(from,t,new HashSet<>()),msg+" v"+r+" reference "+from+" not assignable to "+t);
   return 1;
  }
  if(t.equals("J")||t.equals("D")){
   boolean exact=t.equals("J")?k.equals("LongLo"):k.equals("DoubleLo");
   String hi=typ(a,r+1);boolean exactHi=t.equals("J")?hi.equals("(LongHi)"):hi.equals("(DoubleHi)");
   // const-wide bit patterns may represent long or double in DEX. No misuse of hi halves.
   if(t.equals("D")&&k.equals("LongLo")&&hi.equals("(LongHi)")){wide++;return 2;}
   ok(exact&&exactHi,msg+" v"+r+" expected wide "+t+" got "+st+hi);wide++;return 2;
  }
  ok(Set.of("Null","One","Boolean","Byte","PosByte","Short","PosShort","Char","Integer","Float").contains(k),msg+" v"+r+" expected narrow "+t+" got "+st);
  return 1;
 }
 static int[] regs(Instruction i){
  if(i instanceof RegisterRangeInstruction r){int[] t=new int[r.getRegisterCount()];for(int k=0;k<t.length;k++)t[k]=r.getStartRegister()+k;return t;}
  if(i instanceof FiveRegisterInstruction f)return Arrays.copyOf(new int[]{f.getRegisterC(),f.getRegisterD(),f.getRegisterE(),f.getRegisterF(),f.getRegisterG()},f.getRegisterCount());
  throw new AssertionError("unknown invoke register format "+i);
 }
 static void checkArgs(Method m,MethodAnalyzer analyzer,AnalyzedInstruction a)throws Exception{
  var i=a.getInstruction();String op=i.getOpcode().name(),msg=m.getDefiningClass()+"."+m.getName()+"@"+Integer.toHexString(analyzer.getInstructionAddress(a))+" "+op;
  if(i instanceof ReferenceInstruction x&&x.getReference() instanceof MethodReference ref&&op.startsWith("INVOKE")){
   int[] arg=regs(i);int k=0;
   if(!op.startsWith("INVOKE_STATIC")){
    ok(arg.length>0,msg+" omitted receiver");
    k+=check(a,arg[k],ref.getDefiningClass(),ref.getName().equals("<init>"),msg);
   }
   for(CharSequence p:ref.getParameterTypes()){
    ok(k<arg.length,msg+" truncated args");int r=arg[k],n=check(a,r,p.toString(),false,msg);
    if(n==2)ok(k+1<arg.length&&arg[k+1]==r+1,msg+" wide argument not consecutive");
    k+=n;
   }
   ok(k==arg.length,msg+" argument count");calls++;
  }
  if(i instanceof ReferenceInstruction x&&x.getReference() instanceof FieldReference ref&&(op.startsWith("IGET")||op.startsWith("IPUT")||op.startsWith("SGET")||op.startsWith("SPUT"))){
   if(i instanceof TwoRegisterInstruction r)check(a,r.getRegisterB(),ref.getDefiningClass(),false,msg);
   if(op.startsWith("IPUT")||op.startsWith("SPUT"))check(a,((OneRegisterInstruction)i).getRegisterA(),ref.getType(),false,msg);
   fields++;
  }
  if(Set.of("RETURN","RETURN_WIDE","RETURN_OBJECT").contains(op)){
   check(a,((OneRegisterInstruction)i).getRegisterA(),m.getReturnType(),false,msg);returns++;
  }
 }
 public static void main(String[] args)throws Exception{
  android=new ZipFile(args[0]);for(int k=1;k<args.length;k++)load(new File(args[k]),k==1);
  ClassPath cp=new ClassPath(providers);
  int count=0;Set<String> seen=new TreeSet<>();
  for(String c:List.of(THUMB,CTRL,INFO,HANDLER,FOLLOW,VER)){
   var type=defs.get(c);ok(type!=null,"missing "+c);
   int methods=0;
   for(var m:type.getMethods()){
    if(!active(m)||m.getImplementation()==null)continue;
    count++;methods++;
    var analyzer=new MethodAnalyzer(cp,m,null,false);
    ok(analyzer.getAnalysisException()==null,c+"."+m.getName()+": "+analyzer.getAnalysisException());
    for(var a:analyzer.getAnalyzedInstructions())checkArgs(m,analyzer,a);
    seen.add(c+"."+m.getName());
   }
   System.out.println(c+" analyzed "+methods);
   if(!c.equals(VER))ok(methods>0,"no scoped method "+c);
  }
  System.out.println("scoped methods="+count+" invokes="+calls+" field-sites="+fields+" returns="+returns+" wide-pairs="+wide+" unresolved external ancestry="+unknown);
 }
}
