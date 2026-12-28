import java.nio.file.*;
import jdk.internal.org.objectweb.asm.*;
/** Retarget exactly three static invokes in the effective release, preserving all unrelated compiled overlays. */
public class RewireCast {
 public static void main(String[] args)throws Exception{
   ClassReader cr=new ClassReader(Files.readAllBytes(Paths.get(args[0])));
   ClassWriter cw=new ClassWriter(cr,0);int[] n={0,0,0};
   cr.accept(new ClassVisitor(Opcodes.ASM8,cw){
     public MethodVisitor visitMethod(int f,String m,String d,String s,String[] e){
       MethodVisitor target=super.visitMethod(f,m,d,s,e);
       if(!m.equals("<clinit>")&&!m.equals("nicoidModPatch$lambda$0$0"))return target;
       return new MethodVisitor(Opcodes.ASM8,target){
        public void visitMethodInsn(int op,String owner,String k,String sig,boolean itf){
         if(op==Opcodes.INVOKESTATIC){
           int x=-1;String next=null;
           if(m.equals("<clinit>")&&owner.equals("app/morphe/patcher/patch/PatchKt")&&k.equals("bytecodePatch")){x=0;next="declare";}
           else if(owner.equals("app/nicoid/patches/LateCastIntegrationKt")&&k.equals("installCastSdk")){x=1;next="install";}
           else if(owner.equals("app/nicoid/patches/LegacyCommonsClosure8")&&k.equals("apply")){x=2;next="finishLegacy";}
           if(x>=0){n[x]++;owner="app/nicoid/patches/CastRoute265";k=next;}
         }
         super.visitMethodInsn(op,owner,k,sig,itf);
        }
       };
     }
   },0);
   for(int c:n)if(c!=1)throw new IllegalStateException("Unexpected Cast anchors: "+java.util.Arrays.toString(n));
   Files.write(Paths.get(args[1]),cw.toByteArray());
 }
}
