// Build-time only. Extend the audited *required* class inventory, preserving code outside its initializer.
import java.nio.file.*;
import java.util.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
public class Inventory262 implements Opcodes {
 public static void main(String[] a)throws Exception {
  ClassReader cr=new ClassReader(Files.readAllBytes(Path.of(a[0])));ClassNode c=new ClassNode();cr.accept(c,0);
  List<String> names=Files.readAllLines(Path.of(a[2]));if(names.size()!=new TreeSet<>(names).size()||names.isEmpty())throw new Error("Invalid extension set");
  MethodNode m=c.methods.stream().filter(x->x.name.equals("<clinit>")).findFirst().get();int n=0x2e3;boolean array=false,stored=false;String last=null;int cnt=0;
  for(AbstractInsnNode i:m.instructions.toArray()){
   if(!array && i.getOpcode()==ANEWARRAY){if(!(i.getPrevious() instanceof IntInsnNode k)||k.operand!=n||!((TypeInsnNode)i).desc.equals("java/lang/String"))throw new Error("base array mismatch");k.operand+=names.size();array=true;}
   if(array&&!stored&&i instanceof LdcInsnNode k&&k.cst instanceof String s){last=s;cnt++;}
   if(array&&!stored&&i instanceof MethodInsnNode x && x.owner.equals("java/util/Arrays")&&x.name.equals("asList")){if(cnt!=n||!"Le/e/a/PlayerPanel311;".equals(last))throw new Error("wrong inventory "+cnt+" "+last);InsnList more=new InsnList();for(String s:names){if(!s.startsWith("Le/e/a/")||!s.endsWith(";"))throw new Error("not an app helper");more.add(new InsnNode(DUP));more.add(new IntInsnNode(SIPUSH,n++));more.add(new LdcInsnNode(s));more.add(new InsnNode(AASTORE));}m.instructions.insertBefore(i,more);stored=true;break;}
  }
  if(!stored)throw new Error();ClassWriter out=new ClassWriter(cr,0);c.accept(out);Files.write(Path.of(a[1]),out.toByteArray());
 }
}
