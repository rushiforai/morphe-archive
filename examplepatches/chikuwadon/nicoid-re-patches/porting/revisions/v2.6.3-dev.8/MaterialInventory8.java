/*
 * Build-time-only inventory correction. Uses the existing class's exact
 * approved registry, preserving its original base count/hash algorithm.
 * Same set delta is applied to the Manager DEX by rebind_material.py.
 */
import java.nio.file.*;
import java.util.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
public final class MaterialInventory8 implements Opcodes {
 public static void main(String[] a)throws Exception {
  if(a.length!=4) throw new IllegalArgumentException("input.class output.class registry.before delta");
  ClassReader cr=new ClassReader(Files.readAllBytes(Path.of(a[0])));
  ClassNode c=new ClassNode();cr.accept(c,0);
  if(!c.name.equals("app/nicoid/patches/LegacyOkHttpPrune262"))throw new Error("wrong class");
  List<String> expected=Files.readAllLines(Path.of(a[2]));
  if(expected.size()!=1362||new HashSet<>(expected).size()!=expected.size())throw new Error("wrong registry");
  List<String> d=Files.readAllLines(Path.of(a[3]));
  List<String> actual=new ArrayList<>();
  MethodNode m=c.methods.stream().filter(x->x.name.equals("<clinit>")&&x.desc.equals("()V")).findFirst().orElseThrow();
  boolean array=false,construct=false;MethodInsnNode gate=null;
  for(AbstractInsnNode i:m.instructions.toArray()){
   if(!array&&i.getOpcode()==ANEWARRAY){
    if(!(i.getPrevious() instanceof IntInsnNode k)||k.operand!=expected.size()||!((TypeInsnNode)i).desc.equals("java/lang/String"))throw new Error("wrong array");
    array=true;
   }
   if(array&&!construct&&i instanceof LdcInsnNode k&&k.cst instanceof String s)actual.add(s);
   if(array&&i instanceof MethodInsnNode x){
    if(x.owner.equals("java/util/TreeSet")&&x.name.equals("<init>")&&x.desc.equals("(Ljava/util/Collection;)V")){construct=true;}
    if(construct&&x.getOpcode()==INVOKESTATIC&&x.owner.equals("java/util/Collections")&&x.name.equals("unmodifiableSet")&&x.desc.equals("(Ljava/util/Set;)Ljava/util/Set;")){gate=x;break;}
   }
  }
  // DEX R8 may sort registry insertion differently; exact set equality is required.
  LinkedHashSet<String> current=new LinkedHashSet<>(actual);
  if(gate==null||actual.size()!=expected.size()||!current.equals(new LinkedHashSet<>(expected)))throw new Error("desktop/Manager original registry mismatch "+actual.size());
  InsnList inserted=new InsnList();
  Set<String> touched=new HashSet<>();
  for(String row:d){
   char kind=row.charAt(0);String s=row.substring(1);
   if(!s.startsWith("L")||!s.endsWith(";")||!touched.add(s))throw new Error("bad exact class delta");
   boolean valid=kind=='+'?current.add(s):kind=='-'?current.remove(s):false;
   if(!valid)throw new Error("class registry drift "+row);
   inserted.add(new InsnNode(DUP));inserted.add(new LdcInsnNode(s));
   inserted.add(new MethodInsnNode(INVOKEVIRTUAL,"java/util/TreeSet",kind=='+'?"add":"remove","(Ljava/lang/Object;)Z",false));inserted.add(new InsnNode(POP));
  }
  if(!d.isEmpty())m.instructions.insertBefore(gate,inserted);
  ClassWriter out=new ClassWriter(cr,0);c.accept(out);Files.write(Path.of(a[1]),out.toByteArray());
  System.out.println("Desktop exact registry "+expected.size()+" -> "+current.size()+", "+d.size()+" changes");
 }
}
