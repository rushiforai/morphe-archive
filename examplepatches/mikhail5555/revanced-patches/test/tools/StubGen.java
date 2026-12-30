import org.objectweb.asm.*; import org.objectweb.asm.tree.*; import java.util.*; import java.util.zip.*; import java.io.*;
/** Generates an empty class for everything the app uses from Android itself. */
public class StubGen { static boolean and(String n){return n!=null&&(n.startsWith("android/")||n.startsWith("dalvik/")||n.startsWith("libcore/")||n.startsWith("org/json/")||n.startsWith("org/apache/http"));}
 static class C{boolean itf;String sup="java/lang/Object";Set<String> m=new TreeSet<>(),f=new TreeSet<>();}
 static Map<String,C> cs=new TreeMap<>(); static C c(String n){return cs.computeIfAbsent(n,k->new C());}
 static void t(Type t){ while(t.getSort()==Type.ARRAY)t=t.getElementType(); if(t.getSort()==Type.OBJECT&&and(t.getInternalName()))c(t.getInternalName()); }
 public static void main(String[] a)throws Exception{ Set<String> have=new HashSet<>();
  try(ZipFile z=new ZipFile(a[0])){ var es=Collections.list(z.entries()); for(var e:es)if(e.getName().endsWith(".class"))have.add(e.getName().replace(".class",""));
   for(var e:es){ if(!e.getName().endsWith(".class"))continue; ClassNode n=new ClassNode(); new ClassReader(z.getInputStream(e)).accept(n,ClassReader.SKIP_FRAMES|ClassReader.SKIP_DEBUG);
    if(and(n.superName))c(n.superName); for(String i:n.interfaces)if(and(i))c(i).itf=true; for(var f:n.fields)t(Type.getType(f.desc));
    for(MethodNode m:n.methods){ for(Type q:Type.getArgumentTypes(m.desc))t(q); t(Type.getReturnType(m.desc)); for(var i:m.instructions){
      if(i instanceof MethodInsnNode x&&and(x.owner)&&!x.owner.startsWith("[")){C k=c(x.owner);if(x.itf||x.getOpcode()==Opcodes.INVOKEINTERFACE)k.itf=true;k.m.add((x.getOpcode()==Opcodes.INVOKESTATIC?"S":"V")+x.name+x.desc);for(Type q:Type.getArgumentTypes(x.desc))t(q);t(Type.getReturnType(x.desc));}
      if(i instanceof FieldInsnNode x&&and(x.owner)){c(x.owner).f.add((x.getOpcode()==Opcodes.GETSTATIC||x.getOpcode()==Opcodes.PUTSTATIC?"S":"V")+x.name+" "+x.desc);t(Type.getType(x.desc));}
      if(i instanceof TypeInsnNode x&&!x.desc.startsWith("[")&&and(x.desc))c(x.desc); } } } }
  String[][] sup={{"android/app/Activity","android/view/ContextThemeWrapper"},{"android/view/ContextThemeWrapper","android/content/ContextWrapper"},{"android/content/ContextWrapper","android/content/Context"},{"android/app/Application","android/content/ContextWrapper"},{"android/view/ViewGroup","android/view/View"},{"android/widget/FrameLayout","android/view/ViewGroup"},{"android/widget/LinearLayout","android/view/ViewGroup"}};
  for(var s:sup){c(s[1]);c(s[0]).sup=s[1];} for(String s:cs.keySet())if(s.endsWith("Exception"))cs.get(s).sup="java/lang/RuntimeException";
  try(ZipOutputStream o=new ZipOutputStream(new FileOutputStream(a[1]))){ for(var e:cs.entrySet()){ if(have.contains(e.getKey()))continue; C k=e.getValue(); ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
    w.visit(Opcodes.V1_8,Opcodes.ACC_PUBLIC|(k.itf?Opcodes.ACC_INTERFACE|Opcodes.ACC_ABSTRACT:0),e.getKey(),null,k.itf?"java/lang/Object":k.sup,null);
    for(String f:k.f){String[] p=f.substring(1).split(" ");w.visitField(Opcodes.ACC_PUBLIC|(f.charAt(0)=='S'||k.itf?Opcodes.ACC_STATIC|(k.itf?Opcodes.ACC_FINAL:0):0),p[0],p[1],null,null).visitEnd();}
    if(!k.itf)k.m.add("V<init>()V");
    for(String m:k.m){ boolean st=m.charAt(0)=='S';int i=m.indexOf('(');String nm=m.substring(1,i),d=m.substring(i); if(nm.equals("getClass")||(k.itf&&nm.startsWith("<")))continue; if(k.itf&&!st&&Set.of("equals","hashCode","toString").contains(nm))continue;
      var v=w.visitMethod(Opcodes.ACC_PUBLIC|(st?Opcodes.ACC_STATIC:0),nm,d,null,null);v.visitCode(); if(nm.equals("<init>")){v.visitVarInsn(Opcodes.ALOAD,0);v.visitMethodInsn(Opcodes.INVOKESPECIAL,k.itf?"java/lang/Object":k.sup,"<init>","()V",false);}
      Type r=Type.getReturnType(d); switch(r.getSort()){case Type.VOID->v.visitInsn(Opcodes.RETURN);case Type.LONG->{v.visitInsn(Opcodes.LCONST_0);v.visitInsn(Opcodes.LRETURN);}case Type.FLOAT->{v.visitInsn(Opcodes.FCONST_0);v.visitInsn(Opcodes.FRETURN);}case Type.DOUBLE->{v.visitInsn(Opcodes.DCONST_0);v.visitInsn(Opcodes.DRETURN);}case Type.OBJECT,Type.ARRAY->{v.visitInsn(Opcodes.ACONST_NULL);v.visitInsn(Opcodes.ARETURN);}default->{v.visitInsn(Opcodes.ICONST_0);v.visitInsn(Opcodes.IRETURN);}}
      v.visitMaxs(0,0);v.visitEnd(); }
    w.visitEnd(); o.putNextEntry(new ZipEntry(e.getKey()+".class"));o.write(w.toByteArray()); } }
  System.out.println(cs.size()+" Android classes generated"); } }
