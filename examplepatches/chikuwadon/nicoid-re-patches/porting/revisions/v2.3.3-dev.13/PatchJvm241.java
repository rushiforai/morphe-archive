import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;

/** Bounded edits of the exact reviewed JVM classes, without replacing unrelated methods. */
public class PatchJvm241 implements Opcodes {
    static final String LEGACY="app/nicoid/patches/LegacyOkHttpPrune262";
    static final String CAST="app/nicoid/patches/LateCastIntegrationKt";
    static final String ADDED="Le/e/a/TabMotion241;";
    static final String OLD=", expected=11424, sdk=", NEW=", expected=11425, sdk=";
    static void require(boolean ok,String reason) { if(!ok) throw new IllegalStateException(reason); }
    static String sha(byte[] data) throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)); }
    static MethodNode method(ClassNode c,String name,String desc) {
        var found=c.methods.stream().filter(m->m.name.equals(name)&&m.desc.equals(desc)).toList();
        require(found.size()==1,"Unexpected method: "+c.name+"."+name);return found.get(0);
    }
    static AbstractInsnNode previous(AbstractInsnNode n) {
        do { n=n.getPrevious(); } while(n!=null&&n.getOpcode()<0); return n;
    }
    static boolean call(AbstractInsnNode n,int op,String owner,String name,String desc) {
        return n instanceof MethodInsnNode m&&m.getOpcode()==op&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);
    }
    static int ints(MethodNode m,int value,boolean replace) {
        int count=0;for(var i:m.instructions.toArray())if(i instanceof IntInsnNode n&&n.getOpcode()==SIPUSH&&n.operand==value){count++;if(replace)n.operand=11425;}return count;
    }
    static int strings(MethodNode m,String value,boolean replace) {
        int count=0;for(var i:m.instructions.toArray())if(i instanceof LdcInsnNode n&&value.equals(n.cst)){count++;if(replace)n.cst=NEW;}return count;
    }
    static ClassNode read(byte[] bytes){var node=new ClassNode();new ClassReader(bytes).accept(node,0);return node;}
    static MethodNode guard(ClassNode c){return method(c,"requireAuditedCastInventory","(Ljava/lang/Object;)V");}
    static MethodNode install(ClassNode c){return method(c,"installCastSdk","(Lapp/morphe/patcher/patch/BytecodePatchContext;Ljava/io/InputStream;)V");}
    static void verify(ClassNode c,boolean legacy) {
        if(legacy){var init=method(c,"<clinit>","()V");var g=guard(c);
            require(strings(init,ADDED,false)==1,"Missing explicit JVM motion inventory");
            require(ints(g,11424,false)==0&&ints(g,11425,false)==1&&ints(g,527,false)==1&&ints(g,11414,false)==1,"JVM prune guard mismatch");
            require(strings(g,OLD,false)==0&&strings(g,NEW,false)==1,"JVM diagnostic mismatch");
        }else{var m=install(c);require(ints(m,11424,false)==0&&ints(m,11425,false)==2&&ints(m,527,false)==1,"JVM Cast guard mismatch");}
    }
    static byte[] patch(byte[] input,boolean legacy) throws Exception {
        String expected=legacy?"cc7c661f4d3fb8c903b3befac35baeb54a95cbef8ec25bf2b6092a85fc1d1686":"aa209e97216b7caed38206d919ba0c67e00197a11fb6f4822b02e4e995547c86";
        require(sha(input).equals(expected),"Unreviewed JVM class input");var c=read(input);
        require(c.name.equals(legacy?LEGACY:CAST),"Unexpected JVM class name");
        if(legacy){var init=method(c,"<clinit>","()V");int matches=0;
            require(strings(init,ADDED,false)==0,"Already registered");
            for(var i:init.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==PUTSTATIC&&f.owner.equals(LEGACY)&&f.name.equals("ADDED221")&&f.desc.equals("Ljava/util/Set;")){
                var wrap=previous(i);require(call(wrap,INVOKESTATIC,"java/util/Collections","unmodifiableSet","(Ljava/util/Set;)Ljava/util/Set;"),"Unexpected registry wrapper");
                require(call(previous(wrap),INVOKESPECIAL,"java/util/TreeSet","<init>","(Ljava/util/Collection;)V"),"Unexpected registry constructor");
                var extra=new InsnList();extra.add(new InsnNode(DUP));extra.add(new LdcInsnNode(ADDED));extra.add(new MethodInsnNode(INVOKEVIRTUAL,"java/util/TreeSet","add","(Ljava/lang/Object;)Z",false));extra.add(new InsnNode(POP));init.instructions.insertBefore(wrap,extra);matches++;
            }
            require(matches==1,"Unexpected registry assignment count");init.maxStack=Math.max(init.maxStack,3);
            var g=guard(c);require(ints(g,11424,true)==1&&strings(g,OLD,true)==1,"Unexpected original JVM guard");
        }else{require(ints(install(c),11424,true)==2,"Unexpected original JVM Cast guards");}
        verify(c,legacy);var writer=new ClassWriter(0);c.accept(writer);byte[] result=writer.toByteArray();verify(read(result),legacy);return result;
    }
    public static void main(String[] args)throws Exception{
        require(args.length==4,"Usage: PatchJvm241 legacy-input cast-input legacy-output cast-output");
        for(int i=0;i<2;i++){byte[] out=patch(Files.readAllBytes(Path.of(args[i])),i==0);Files.write(Path.of(args[i+2]),out);System.out.println("PASS JVM audit "+(i==0?LEGACY:CAST)+" "+sha(out));}
    }
}
