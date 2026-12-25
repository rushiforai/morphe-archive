import java.nio.file.*;import jdk.internal.org.objectweb.asm.*;
/** Neutral-stack insertion after the unique successful late Cast install, desktop equivalent of Manager smali. */
public class HookCommons8 {
 public static void main(String[] args)throws Exception{
  ClassReader cr=new ClassReader(Files.readAllBytes(Path.of(args[0])));ClassWriter cw=new ClassWriter(cr,ClassWriter.COMPUTE_MAXS);final int[] count={0};
  cr.accept(new ClassVisitor(Opcodes.ASM8,cw){public MethodVisitor visitMethod(int access,String name,String d,String s,String[] ex){MethodVisitor mv=super.visitMethod(access,name,d,s,ex);return new MethodVisitor(Opcodes.ASM8,mv){public void visitMethodInsn(int op,String owner,String n,String desc,boolean itf){
   if(op==Opcodes.INVOKESTATIC&&owner.equals("app/nicoid/patches/LateCastIntegrationKt")&&n.equals("installCastSdk")&&desc.equals("(Lapp/morphe/patcher/patch/BytecodePatchContext;Ljava/io/InputStream;)V")){
    // The two arguments are category-one references. Duplicate, call original, drop copied stream, call cleanup with copied context.
    super.visitInsn(Opcodes.DUP2);super.visitMethodInsn(op,owner,n,desc,itf);super.visitInsn(Opcodes.POP);super.visitMethodInsn(Opcodes.INVOKESTATIC,"app/nicoid/patches/LegacyCommonsClosure8","apply","(Ljava/lang/Object;)V",false);count[0]++;
   }else super.visitMethodInsn(op,owner,n,desc,itf);
  }};}},0);if(count[0]!=1)throw new IllegalStateException("expected one Cast install anchor: "+count[0]);Files.write(Path.of(args[1]),cw.toByteArray());
 }
}
