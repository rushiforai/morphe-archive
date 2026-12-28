import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
/** Expose only the already audited private in-bundle helpers to our detached plan, retaining bodies verbatim. */
public class LaneBridge {
 public static void main(String[] a)throws Exception{
  String name="app/nicoid/patches/LegacyOkHttpPrune262", sig="(Ljava/lang/Object;)V";
  Set<String> open=new HashSet<>(Arrays.asList("baseCount","baseHash","namesHash","auditLegacyNetwork","pruneIo","pruneMutations","pruneAds","pruneGoogle91","pruneResidual111","isCastInventory"));
  ClassNode cn=new ClassNode();new ClassReader(Files.readAllBytes(Paths.get(a[0]))).accept(cn,0);
  int rename=0;for(MethodNode m:cn.methods){
    if(open.remove(m.name)){if((m.access&Opcodes.ACC_PRIVATE)==0)throw new Exception(m.name);m.access&=~Opcodes.ACC_PRIVATE;}
    if(m.name.equals("runAudited")&&m.desc.equals(sig)){m.name="legacyRunAudited";rename++;}
  }
  if(!open.isEmpty()||rename!=1)throw new Exception("unexpected baseline ABI "+open);
  MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"runAudited",sig,null,new String[]{"java/lang/Exception"});
  m.visitCode();m.visitVarInsn(Opcodes.ALOAD,0);m.visitMethodInsn(Opcodes.INVOKESTATIC,"app/nicoid/patches/PublicPrune265","runAudited",sig,false);m.visitInsn(Opcodes.RETURN);m.visitMaxs(1,1);m.visitEnd();cn.methods.add(m);
  ClassWriter out=new ClassWriter(0);cn.accept(out);Files.write(Paths.get(a[1]),out.toByteArray());
 }
}
