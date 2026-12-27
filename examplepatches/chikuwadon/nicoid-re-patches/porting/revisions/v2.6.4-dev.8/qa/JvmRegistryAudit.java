import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;

/** Reverse exactly the newly reviewed insertions and compare complete canonical class bytes.
 * This is an independent audit, not the generator. */
final class JvmRegistryAudit implements Opcodes {
 static ClassNode get(Path p)throws Exception{
  var c=new ClassNode();new ClassReader(Files.readAllBytes(p)).accept(c,0);
  if(!c.name.equals("app/nicoid/patches/LegacyOkHttpPrune262"))throw new IllegalArgumentException("unexpected JVM registry owner");return c;
 }
 static byte[] code(ClassNode c) {
  var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
 }
 static void need(boolean ok){if(!ok)throw new IllegalArgumentException("unexpected JVM registry delta");}
 public static void main(String[] a)throws Exception{
  need(a.length==3);
  var old=get(Path.of(a[0]));var candidate=get(Path.of(a[1]));
  Set<String> expected=new TreeSet<>(Files.readAllLines(Path.of(a[2]))),found=new TreeSet<>();
  var initial=candidate.methods.stream().filter(m->m.name.equals("<clinit>")&&m.desc.equals("()V")).findFirst().orElseThrow();
  var gate=Arrays.stream(initial.instructions.toArray()).filter(n->n instanceof MethodInsnNode m && m.getOpcode()==INVOKESTATIC && m.owner.equals("java/util/Collections") && m.name.equals("unmodifiableSet") && m.desc.equals("(Ljava/util/Set;)Ljava/util/Set;")).findFirst().orElseThrow();
  for(int n=0;n<expected.size();n++){
   var pop=gate.getPrevious();var add=pop.getPrevious();var constant=add.getPrevious();var dup=constant.getPrevious();
   need(pop.getOpcode()==POP && add instanceof MethodInsnNode && constant instanceof LdcInsnNode && dup.getOpcode()==DUP);
   var m=(MethodInsnNode)add;var v=((LdcInsnNode)constant).cst;
   need(m.getOpcode()==INVOKEVIRTUAL && m.owner.equals("java/util/TreeSet")&&m.name.equals("add")&&m.desc.equals("(Ljava/lang/Object;)Z"));
   need(v instanceof String && expected.contains(v)&&found.add((String)v));
   for(var i:List.of(pop,add,constant,dup))initial.instructions.remove(i);
  }
  need(found.equals(expected)&&Arrays.equals(code(old),code(candidate)));
  System.out.println("PASS: exact JVM registry insertion reversed; all fields, old instructions, attributes and methods canonical-identical");
 }
}
