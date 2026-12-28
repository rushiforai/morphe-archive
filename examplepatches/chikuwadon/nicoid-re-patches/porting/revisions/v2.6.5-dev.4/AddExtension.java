import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;

/** Add one standard extension registration to both executable MPP forms. */
public final class AddExtension {
 static final String OWNER="app/nicoid/patches/MaterialPilotExtension";
 static final String BUILDER="app/morphe/patcher/patch/BytecodePatchBuilder";
 static final String SUPPLIER="app/nicoid/patches/NicoidModPatchKt$nicoidModPatch$lambda$0$$inlined$extendWith$2";
 public static void main(String[] args)throws Exception {
  var reader=new ClassReader(Files.readAllBytes(Path.of(args[0])));
  if(!reader.getClassName().equals(OWNER))throw new IllegalStateException("class anchor");
  var writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
  final int[] count={0,0};
  reader.accept(new ClassVisitor(Opcodes.ASM8,writer){
   @Override public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[] exceptions){
    var mv=super.visitMethod(access,name,desc,sig,exceptions);
    if(!name.equals("attach")||!desc.equals("(L"+BUILDER+";)V"))return mv;
    count[0]++;
    return new MethodVisitor(Opcodes.ASM8,mv){
     @Override public void visitInsn(int op){
      if(op==Opcodes.RETURN){
       count[1]++;
       super.visitVarInsn(Opcodes.ALOAD,0);
       super.visitTypeInsn(Opcodes.NEW,SUPPLIER);
       super.visitInsn(Opcodes.DUP);
       super.visitLdcInsn(Type.getObjectType(OWNER));
       super.visitMethodInsn(Opcodes.INVOKEVIRTUAL,"java/lang/Class","getClassLoader","()Ljava/lang/ClassLoader;",false);
       super.visitLdcInsn("nicoid/helpers-stable.mpe");
       super.visitMethodInsn(Opcodes.INVOKESPECIAL,SUPPLIER,"<init>","(Ljava/lang/ClassLoader;Ljava/lang/String;)V",false);
       super.visitMethodInsn(Opcodes.INVOKEVIRTUAL,BUILDER,"extendWith","(Ljava/util/function/Supplier;)L"+BUILDER+";",false);
       super.visitInsn(Opcodes.POP);
      }
      super.visitInsn(op);
     }
    };
   }
  },0);
  if(count[0]!=1||count[1]!=1)throw new IllegalStateException("attach anchor");
  Files.write(Path.of(args[1]),writer.toByteArray());
 }
}
