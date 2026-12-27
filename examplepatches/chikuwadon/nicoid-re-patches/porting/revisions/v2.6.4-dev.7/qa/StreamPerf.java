import java.lang.management.*;
import java.util.zip.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
class StreamPerf {
 static long read(ZipFile z) throws Exception {
  int cnt=0; long read=0; CRC32 c=new CRC32();
  try(ZipInputStream in=new ZipInputStream(z.getInputStream(z.getEntry("nicoid/resources.zip")))){
   for(ZipEntry e; (e=in.getNextEntry())!=null; in.closeEntry()){
    cnt++; c.update(e.getName().getBytes(StandardCharsets.UTF_8));
    byte[] buf=new byte[8192];
    for(int n; (n=in.read(buf))!=-1; ){c.update(buf,0,n);read+=n;}
   }
  }
  if(cnt!=1773 || read!=3212485L) throw new IllegalStateException(cnt+" / "+read);
  return c.getValue();
 }
 public static void main(String[] args) throws Exception{
  ThreadMXBean b=ManagementFactory.getThreadMXBean(); b.setThreadCpuTimeEnabled(true);
  ZipFile[] zs={new ZipFile(args[0]),new ZipFile(args[1])};
  long expected=read(zs[0]); if(expected!=read(zs[1]))throw new RuntimeException("CRC mismatch");
  for(int i=0;i<6;i++){read(zs[i%2]);read(zs[1-i%2]);}
  System.out.println("pair,variant,wall_ns,thread_cpu_ns");
  for(int i=0;i<21;i++){for(int j=0;j<2;j++){int k=(i+j)%2;
    long t=b.getCurrentThreadCpuTime(),w=System.nanoTime(),v=read(zs[k]);
    long elapsed=System.nanoTime()-w, cpu=b.getCurrentThreadCpuTime()-t;
    if(v!=expected)throw new RuntimeException();System.out.printf("%d,%d,%d,%d%n",i,k,elapsed,cpu);
  }}zs[0].close();zs[1].close();
 }
}
