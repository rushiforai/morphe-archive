import java.nio.file.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;

/** Build-only exact additive editor for desktop's existing mandatory class registry. */
public final class Registry264 implements Opcodes {
 static final String OWNER="app/nicoid/patches/LegacyOkHttpPrune262";
 static final String OLD="3aa32037ebf2ed98a6bb194e1292cb4640436fa9e7306c9257d2a139e782e4d1";
 static final String NEW="d5d5274b44f7a75bba6c3eacee30725644ad3afc737394cd7f578cc37cbbbaa7";
 static final List<String> ADD=List.of("Le/e/a/DialogEntrance264;","Le/e/a/ExpressiveControl264;","Le/e/a/ExpressiveMotion264$Track;","Le/e/a/ExpressiveMotion264;","Le/e/a/MorphCommand264;");
 static void need(boolean ok,String what){if(!ok)throw new IllegalArgumentException(what);}
 static String digest(Set<String> names)throws Exception{
  return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((String.join("\n",new TreeSet<>(names))+"\n").getBytes(StandardCharsets.UTF_8)));
 }
 public static void main(String[] args)throws Exception {
  need(args.length==2,"input.class output.class");
  ClassReader r=new ClassReader(Files.readAllBytes(Path.of(args[0])));
  ClassNode c=new ClassNode();r.accept(c,0);need(c.name.equals(OWNER),"unexpected owner");
  MethodNode m=c.methods.stream().filter(n->n.name.equals("<clinit>")&&n.desc.equals("()V")).findFirst().orElseThrow();
  Set<String> names=new TreeSet<>();boolean constructing=false,collecting=false;MethodInsnNode wrap=null;String pending=null;int array=0,delta=0;
  for(AbstractInsnNode i:m.instructions.toArray()){
   if(i.getOpcode()==ANEWARRAY&&!collecting){
    need(i.getPrevious() instanceof IntInsnNode k&&k.operand==1362&&((TypeInsnNode)i).desc.equals("java/lang/String"),"unexpected first array");
    collecting=true;
   }else if(collecting&&i instanceof LdcInsnNode k&&k.cst instanceof String s){
    need(s.startsWith("L")&&s.endsWith(";"),"unexpected registry value");
    if(!constructing){need(names.add(s),"duplicate initial class");array++;}
    else{need(pending==null,"orphan delta");pending=s;}
   }else if(collecting&&i instanceof MethodInsnNode call){
    if(call.owner.equals("java/util/TreeSet")&&call.name.equals("<init>")&&call.desc.equals("(Ljava/util/Collection;)V")){
     need(!constructing&&array==1362,"unexpected constructor");constructing=true;
    }else if(constructing&&call.owner.equals("java/util/TreeSet")&&call.desc.equals("(Ljava/lang/Object;)Z")){
     need(pending!=null&&(call.name.equals("add")?names.add(pending):call.name.equals("remove")?names.remove(pending):false),"unexpected existing delta");
     pending=null;delta++;
    }else if(constructing&&call.owner.equals("java/util/Collections")&&call.name.equals("unmodifiableSet")&&call.desc.equals("(Ljava/util/Set;)Ljava/util/Set;")){
     AbstractInsnNode next=call.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
     need(next instanceof FieldInsnNode f&&f.getOpcode()==PUTSTATIC&&f.owner.equals(OWNER)&&f.name.equals("ADDED221")&&f.desc.equals("Ljava/util/Set;"),"unexpected registry field");
     need(pending==null&&delta==81&&names.size()==1347&&digest(names).equals(OLD),"old exact registry");wrap=call;break;
    }
   }
  }
  need(wrap!=null,"missing immutable registry anchor");
  InsnList append=new InsnList();
  for(String n:ADD){
   need(names.add(n),"unexpected duplicate extension");
   append.add(new InsnNode(DUP));append.add(new LdcInsnNode(n));append.add(new MethodInsnNode(INVOKEVIRTUAL,"java/util/TreeSet","add","(Ljava/lang/Object;)Z",false));append.add(new InsnNode(POP));
  }
  need(names.size()==1352&&digest(names).equals(NEW),"new exact registry");
  m.instructions.insertBefore(wrap,append);
  ClassWriter writer=new ClassWriter(r,0);c.accept(writer);Files.write(Path.of(args[1]),writer.toByteArray());
  System.out.println("Desktop mandatory registry 1347 -> 1352, "+NEW);
 }
}
