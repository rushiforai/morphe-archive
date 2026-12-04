import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import jdk.internal.org.objectweb.asm.*;
import jdk.internal.org.objectweb.asm.tree.*;

public class MergePolicy255 implements Opcodes {
    static final String OWNER="app/nicoid/patches/LegacyOkHttpPrune262";
    static final Set<String> METHODS=Set.of("supportedModernPatcher(Ljava/lang/String;)Z","compilerFingerprint255(Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/String;");
    static void require(boolean b,String m){if(!b)throw new IllegalStateException(m);}
    static String key(MethodNode m){return m.name+m.desc;}
    static ClassNode read(byte[] b){var c=new ClassNode();new ClassReader(b).accept(c,0);return c;}
    static byte[] write(ClassNode c){var w=new ClassWriter(0);c.accept(w);return w.toByteArray();}
    static void removePolicy(ClassNode c){c.methods.removeIf(m->METHODS.contains(key(m)));}
    public static void main(String[] args)throws Exception{
        byte[] input=Files.readAllBytes(Path.of(args[0]));
        require(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input)).equals("b96894e2498a485edfa824072f8325e4c613a6e305e6f382823f281ccaaa7d74"),"Wrong dev.27 JVM input");
        var base=read(input);var donor=read(Files.readAllBytes(Path.of(args[1])));
        require(base.name.equals(OWNER)&&donor.name.equals(OWNER)&&donor.fields.isEmpty(),"Wrong donor owner/fields");
        var methods=donor.methods.stream().filter(m->METHODS.contains(key(m))).toList();
        require(methods.size()==2&&donor.methods.size()==3&&base.methods.stream().filter(m->METHODS.contains(key(m))).count()==1,"Unexpected policy method inventory");
        for(var method:methods)require((method.access&(ACC_PRIVATE|ACC_STATIC))==(ACC_PRIVATE|ACC_STATIC),"Wrong policy access");
        removePolicy(base);base.methods.addAll(methods);
        byte[] out=write(base);var actual=read(out);var original=read(input);
        require(actual.methods.stream().filter(m->METHODS.contains(key(m))).count()==2,"Missing emitted policy");
        removePolicy(actual);removePolicy(original);
        require(Arrays.equals(write(actual),write(original)),"Unrelated JVM members changed");
        Files.write(Path.of(args[2]),out);System.out.println("PASS bounded JVM policy merge");
    }
}
