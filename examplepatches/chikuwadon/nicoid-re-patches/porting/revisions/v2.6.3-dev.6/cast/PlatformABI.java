import java.nio.file.*; import java.io.*;import java.util.*;import java.util.zip.*;import jdk.internal.org.objectweb.asm.*;
public class PlatformABI{
 public static void main(String[]a)throws Exception{try(var z=new ZipFile(a[0])){
 var q=new ArrayDeque<>(Files.readAllLines(Path.of(a[1])));var seen=new HashSet<String>();
 while(!q.isEmpty()){
 String n=q.remove();if(n==null||!seen.add(n)||(!n.startsWith("android/")&&!n.startsWith("java/")&&!n.startsWith("javax/")))continue;
 var ent=z.getEntry(n+".class"); InputStream in=ent==null?ClassLoader.getPlatformClassLoader().getResourceAsStream(n+".class"):z.getInputStream(ent);if(in==null)continue;
 try(in){new ClassReader(in.readAllBytes()).accept(new ClassVisitor(Opcodes.ASM8){
 public void visit(int v,int acc,String name,String s,String sup,String[] i){if(sup!=null){q.add(sup);System.out.println(n+"\tsuper\t"+sup);}for(String x:i){q.add(x);System.out.println(n+"\tintf\t"+x);}}
 public void visitPermittedSubclassExperimental(String ignored){}
 public void visitPermittedSubclass(String ignored){}
 public MethodVisitor visitMethod(int a,String name,String d,String s,String[] err){if((a&5)!=0)System.out.println(n+"\tmethods\t"+name+d);return null;}
 public FieldVisitor visitField(int a,String name,String d,String s,Object val){if((a&5)!=0)System.out.println(n+"\tfields\t"+name+":"+d);return null;}
 },ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);}
 }}}
}
