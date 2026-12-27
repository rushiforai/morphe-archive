import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;

/** Reverse exactly the newly reviewed insertions and compare complete canonical class bytes.
 * This is an independent audit, not the generator. */
final class JvmRegistryAudit14 implements Opcodes {
 static ClassNode get(Path p)throws Exception{
  var c=new ClassNode();new ClassReader(Files.readAllBytes(p)).accept(c,0);
  if(!c.name.equals("app/nicoid/patches/LegacyOkHttpPrune262"))throw new IllegalArgumentException("unexpected JVM registry owner");return c;
 }
 static byte[] code(ClassNode c) {
  var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
 }
 static void need(boolean ok){if(!ok)throw new IllegalArgumentException("unexpected JVM registry delta");}
 public static void main(String[] a)throws Exception{
  need(a.length==4);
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
  // Reverse independently reviewed exact semantic fingerprint constants.
  // A fingerprint is SHA-256 only; never remove a check or approve arbitrary input.
  for (String row : Files.readAllLines(Path.of(a[3]))) {
   var f=row.split("\t");
   need(f.length==4 && Set.of("standalone","method-prefixed").contains(f[0]) && f[2].matches("[a-f0-9]{64}") && f[3].matches("[a-f0-9]{64}") && !f[2].equals(f[3]));
   String[] prefixes=f[0].equals("method-prefixed")?new String[]{f[1]+"\t",f[1]+"\\t"}:new String[]{""};
   String chosen=null;
   for(String prefix:prefixes){
    String oldValue=prefix+f[2],newValue=prefix+f[3];int oldCount=0,newCount=0;
    for(MethodNode m:old.methods)for(AbstractInsnNode n:m.instructions.toArray())
     if(n instanceof LdcInsnNode l&&oldValue.equals(l.cst))oldCount++;
    for(MethodNode m:candidate.methods)for(AbstractInsnNode n:m.instructions.toArray())
     if(n instanceof LdcInsnNode l&&newValue.equals(l.cst))newCount++;
    if(oldCount==1&&newCount==1){need(chosen==null);chosen=prefix;}
   }
   need(chosen!=null);String oldValue=chosen+f[2],newValue=chosen+f[3];
   for(MethodNode m:candidate.methods)for(AbstractInsnNode n:m.instructions.toArray())
    if(n instanceof LdcInsnNode l&&newValue.equals(l.cst))l.cst=oldValue;
  }
  need(found.equals(expected)&&Arrays.equals(code(old),code(candidate)));
  System.out.println("PASS: exact JVM registry insertion reversed; all fields, old instructions, attributes and methods canonical-identical");
 }
}
