import java.io.*;import java.lang.management.ManagementFactory;import java.lang.reflect.Method;import java.nio.file.*;import java.util.*;import java.util.zip.*;
import com.android.tools.smali.dexlib2.Opcodes;import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;import com.android.tools.smali.dexlib2.iface.ClassDef;
/** Host, same-input narrow benchmark of Commons outside-reference audit (not total patch time or Android FPS). */
public final class CommonsBench265 {
 static final String CLS="app.nicoid.patches.LegacyCommonsClosure8",ENTRY=CLS.replace('.','/')+".class";
 static class Isolated extends ClassLoader{
  byte[] b;Isolated(byte[] b){super(CommonsBench265.class.getClassLoader());this.b=b;} Class<?> endpoint(){return defineClass(CLS,b,0,b.length);}
 }
 static Method scan(byte[] c)throws Exception{Method m=new Isolated(c).endpoint().getDeclaredMethod("outside",ClassDef.class,Set.class);m.setAccessible(true);return m;}
 static String[] run(Method m,List<ClassDef>d)throws Exception{
  com.sun.management.ThreadMXBean t=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();long i=Thread.currentThread().getId();long cpu=t.getCurrentThreadCpuTime(),bytes=t.getThreadAllocatedBytes(i),time=System.nanoTime();
  Set<String>s=new TreeSet<>();for(ClassDef c:d)m.invoke(null,c,s);if(s.size()!=19)throw new AssertionError("exact caller count: "+s.size());
  return new String[]{Long.toString((System.nanoTime()-time)/1000),Long.toString((t.getCurrentThreadCpuTime()-cpu)/1000),Long.toString(t.getThreadAllocatedBytes(i)-bytes),s.toString()};
 }
 public static void main(String[]a)throws Exception{
  Method old,newer;try(ZipFile z=new ZipFile(a[0])){old=scan(z.getInputStream(z.getEntry(ENTRY)).readAllBytes());}newer=scan(Files.readAllBytes(Paths.get(a[1])));
  List<ClassDef>d=new ArrayList<>();try(ZipFile apk=new ZipFile(a[2])){for(ZipEntry e:Collections.list(apk.entries()))if(e.getName().matches("classes[0-9]*\\.dex")){
    DexBackedDexFile dx=DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(apk.getInputStream(e)));
    for(ClassDef c:dx.getClasses()) if(!c.getType().startsWith("Lorg/apache/commons/lang3/"))d.add(c);
  }}System.out.println("owners "+d.size()+"; microseconds; allocated bytes on benchmark thread");
  for(int n=0;n<6;n++){Method[] order=n%2==0?new Method[]{old,newer}:new Method[]{newer,old}; String ref=null;for(Method m:order){String[]r=run(m,d);if(ref!=null&&!ref.equals(r[3]))throw new AssertionError("caller identity changed");ref=r[3];System.out.println(n+" "+(m==old?"old":"new")+" "+r[0]+" "+r[1]+" "+r[2]);}}
 }
}
