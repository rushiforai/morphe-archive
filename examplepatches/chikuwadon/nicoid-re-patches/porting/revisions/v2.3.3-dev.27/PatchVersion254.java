import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;
public class PatchVersion254 implements Opcodes {
    static void require(boolean ok,String reason){if(!ok)throw new IllegalStateException(reason);}
    static String sha(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
    static MethodNode policy(ClassNode c){
        var m=c.methods.stream().filter(x->x.name.equals("supportedModernPatcher")&&x.desc.equals("(Ljava/lang/String;)Z")).toList();
        require(m.size()==1&&(m.get(0).access&(ACC_PRIVATE|ACC_STATIC))==(ACC_PRIVATE|ACC_STATIC),"Unexpected policy method");return m.get(0);
    }
    static ClassNode read(byte[] b){var c=new ClassNode();new ClassReader(b).accept(c,0);return c;}
    static List<String> constants(MethodNode m){return java.util.Arrays.stream(m.instructions.toArray()).filter(n->n instanceof LdcInsnNode).map(n->String.valueOf(((LdcInsnNode)n).cst)).toList();}
    static byte[] write(ClassNode c){var w=new ClassWriter(0);c.accept(w);return w.toByteArray();}
    public static void main(String[] args)throws Exception{
        byte[] input=Files.readAllBytes(Path.of(args[0]));
        require(sha(input).equals("2da906ccc063e15bb22df1c3d0d35caa5cc697d755913f3cb6cda251e9fc45ca"),"Unreviewed JVM baseline");
        ClassNode c=read(input);var m=policy(c);
        require(constants(m).equals(List.of("2.7.0","2.8.1"))&&m.tryCatchBlocks.isEmpty(),"Unexpected old policy");
        m.instructions.clear();m.localVariables=null;
        for(String version:List.of("2.7.0","2.8.1","2.8.2")){
            m.instructions.add(new LdcInsnNode(version));m.instructions.add(new VarInsnNode(ALOAD,0));
            m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,"java/lang/String","equals","(Ljava/lang/Object;)Z",false));
            if(!version.equals("2.7.0"))m.instructions.add(new InsnNode(IOR));
        }
        m.instructions.add(new InsnNode(IRETURN));m.maxStack=3;m.maxLocals=1;
        byte[] out=write(c);ClassNode actual=read(out);
        require(constants(policy(actual)).equals(List.of("2.7.0","2.8.1","2.8.2")),"Emitted policy mismatch");
        var original=read(input);original.methods.remove(policy(original));actual.methods.remove(policy(actual));
        require(java.util.Arrays.equals(write(original),write(actual)),"Unrelated JVM methods changed");
        Files.write(Path.of(args[1]),out);System.out.println("PASS exact JVM policy "+sha(out));
    }
}
