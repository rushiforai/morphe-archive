import java.nio.file.*;
import java.util.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
/** Rebind only the effective exact helper registry, not its historical proof list. */
public final class Registry9 implements Opcodes {
 public static void main(String[] a)throws Exception{
  if(a.length!=5)throw new IllegalArgumentException("old.class new.class initial effective additions");
  var cr=new ClassReader(Files.readAllBytes(Path.of(a[0])));var c=new ClassNode();cr.accept(c,0);
  if(!c.name.equals("app/nicoid/patches/LegacyOkHttpPrune262"))throw new IllegalArgumentException("unexpected registry class");
  var expected=Files.readAllLines(Path.of(a[2]));var eff=new TreeSet<>(Files.readAllLines(Path.of(a[3])));
  var additions=Files.readAllLines(Path.of(a[4]));
  var m=c.methods.stream().filter(x->x.name.equals("<clinit>")&&x.desc.equals("()V")).findFirst().orElseThrow();
  var actual=new ArrayList<String>();var set=new TreeSet<String>();
  boolean arr=false,construct=false;MethodInsnNode gate=null;String next=null;
  for(var i:m.instructions.toArray()){
   if(!arr&&i.getOpcode()==ANEWARRAY){
    if(!(i.getPrevious() instanceof IntInsnNode k)||k.operand!=expected.size()||!((TypeInsnNode)i).desc.equals("java/lang/String"))throw new Error("wrong registry array");
    arr=true;
   }
   if(arr&&!construct&&i instanceof LdcInsnNode k&&k.cst instanceof String s)actual.add(s);
   if(construct&&i instanceof LdcInsnNode k&&k.cst instanceof String s){if(next!=null)throw new Error("unexpected registry constant");next=s;}
   if(arr&&i instanceof MethodInsnNode x){
    if(x.owner.equals("java/util/TreeSet")&&x.name.equals("<init>")&&x.desc.equals("(Ljava/util/Collection;)V")){construct=true;set.addAll(actual);}
    else if(construct&&x.owner.equals("java/util/TreeSet")&&(x.name.equals("add")||x.name.equals("remove"))&&x.desc.equals("(Ljava/lang/Object;)Z")){
     if(next==null||!(x.name.equals("add")?set.add(next):set.remove(next)))throw new Error("unexpected prior registry delta");next=null;
    }else if(construct&&x.owner.equals("java/util/Collections")&&x.name.equals("unmodifiableSet")&&x.desc.equals("(Ljava/util/Set;)Ljava/util/Set;")){gate=x;break;}
   }
  }
  if(gate==null||next!=null||actual.size()!=expected.size()||!new TreeSet<>(actual).equals(new TreeSet<>(expected))||!set.equals(eff))throw new Error("Manager/desktop effective registry mismatch");
  InsnList n=new InsnList();
  for(var d:additions){
   if(!d.startsWith("L")||!d.endsWith(";")||!set.add(d))throw new Error("illegal registry addition");
   n.add(new InsnNode(DUP));n.add(new LdcInsnNode(d));n.add(new MethodInsnNode(INVOKEVIRTUAL,"java/util/TreeSet","add","(Ljava/lang/Object;)Z",false));n.add(new InsnNode(POP));
  }
  m.instructions.insertBefore(gate,n);var out=new ClassWriter(cr,ClassWriter.COMPUTE_MAXS);c.accept(out);Files.write(Path.of(a[1]),out.toByteArray());System.out.println("Exact desktop required registry "+eff.size()+" -> "+set.size());
 }
}
