import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import java.lang.management.ManagementFactory;

/** Execute actual parent/candidate class bytes against exact resources and
 * negative cases. No Android rendering claims. */
public final class TestMaterial {
    static final String OWNER="app.nicoid.patches.MaterialPilotExtension";
    static final String ENTRY="app/nicoid/patches/MaterialPilotExtension.class";
    static final String OLD="nicoid/material-slider.mpe", STABLE="nicoid/material-stable.mpe";
    static class Loader extends ClassLoader {
        byte[] clazz, data; String resource; int behavior; int opened,closed;
        Loader(byte[] c,byte[] d,String r,int b){super(TestMaterial.class.getClassLoader());clazz=c;data=d;resource=r;behavior=b;}
        @Override protected Class<?> loadClass(String name,boolean resolve) throws ClassNotFoundException{
            if(!name.equals(OWNER))return super.loadClass(name,resolve);
            Class<?> k=findLoadedClass(name);if(k==null)k=defineClass(name,clazz,0,clazz.length);
            if(resolve)resolveClass(k);return k;
        }
        @Override public InputStream getResourceAsStream(String name){
            if(!name.equals(resource))return null;
            opened++;
            if(data==null)return null;
            return new InputStream(){
                int pos,calls;
                public int read()throws IOException{if(behavior==2&&pos>128)throw new IOException("injected");return pos>=data.length?-1:data[pos++]&255;}
                public int read(byte[] b,int off,int len)throws IOException{
                    if(behavior==2&&pos>128)throw new IOException("injected");
                    if(pos>=data.length)return -1;
                    if(behavior==3&&calls++%5==0)return 0;
                    int n=Math.min(Math.min(len,behavior==1||behavior==3?37:8192),data.length-pos);
                    System.arraycopy(data,pos,b,off,n);pos+=n;return n;
                }
                public void close(){closed++;}
            };
        }
    }
    static Object instance(Loader l,Boolean part)throws Exception{
        Class<?> k=Class.forName(OWNER,true,l);
        var c=part==null?k.getDeclaredConstructor():k.getDeclaredConstructor(boolean.class);
        c.setAccessible(true);return part==null?c.newInstance():c.newInstance(part);
    }
    static void test(byte[] clazz,byte[] data,String resource,int behavior,boolean pass,Boolean part)throws Exception{
        Loader l=new Loader(clazz,data,resource,behavior);Object o=instance(l,part);
        var getter=o.getClass().getMethod("get");
        try{
            try(InputStream result=(InputStream)getter.invoke(o)){
                if(!pass||!Arrays.equals(data,result.readAllBytes()))throw new AssertionError("unexpected success or bytes");
            }
        }catch(InvocationTargetException e){
            if(pass||!(e.getCause() instanceof IllegalStateException))throw e;
        }
        if(l.opened!=1||l.closed!=(data==null?0:1))throw new AssertionError("resource ownership");
    }
    static void scenarios(byte[] clazz,byte[] valid,String resource,Boolean part)throws Exception{
        byte[] changed=valid.clone();changed[128]^=1;
        test(clazz,valid,resource,0,true,part);test(clazz,valid,resource,1,true,part);
        test(clazz,changed,resource,0,false,part);
        test(clazz,Arrays.copyOf(valid,valid.length-1),resource,0,false,part);
        test(clazz,Arrays.copyOf(valid,valid.length+1),resource,0,false,part);
        test(clazz,null,resource,0,false,part);test(clazz,valid,resource,2,false,part);
        if(part!=null)test(clazz,valid,resource,3,true,part);
    }
    static long measure(com.sun.management.ThreadMXBean bean,Object... owners)throws Exception{
        var methods=new Method[owners.length];for(int i=0;i<owners.length;i++)methods[i]=owners[i].getClass().getMethod("get");
        long id=Thread.currentThread().getId(),before=bean.getThreadAllocatedBytes(id);
        for(int i=0;i<owners.length;i++)try(InputStream r=(InputStream)methods[i].invoke(owners[i])){if(r.read()<0)throw new AssertionError("empty");}
        return bean.getThreadAllocatedBytes(id)-before;
    }
    static long median(long[] a){Arrays.sort(a);return a[a.length/2];}
    public static void main(String[] args)throws Exception{
        try(ZipFile zip=new ZipFile(args[0])){
            byte[] old=zip.getInputStream(zip.getEntry(ENTRY)).readAllBytes();
            byte[] valid=zip.getInputStream(zip.getEntry(OLD)).readAllBytes();
            scenarios(old,valid,OLD,null);
            if(args.length==1){System.out.println("PASS: baseline integrity cases");return;}
            byte[] next=Files.readAllBytes(Path.of(args[1]));
            byte[] mutable=Files.readAllBytes(Path.of(args[2])),stable=Files.readAllBytes(Path.of(args[3]));
            scenarios(next,mutable,OLD,false);scenarios(next,stable,STABLE,true);
            test(next,stable,OLD,0,false,false);test(next,mutable,STABLE,0,false,true);
            System.out.println("PASS: parent plus both exact partition streams; short, zero-progress, altered, truncated, oversized, missing, read-error, swapped; all streams closed");
            var mx=ManagementFactory.getThreadMXBean();
            if(mx instanceof com.sun.management.ThreadMXBean){
                var bean=(com.sun.management.ThreadMXBean)mx;
                if(bean.isThreadAllocatedMemorySupported()){
                    bean.setThreadAllocatedMemoryEnabled(true);
                    Object a=instance(new Loader(old,valid,OLD,0),null);
                    Object b=instance(new Loader(next,mutable,OLD,0),false),c=instance(new Loader(next,stable,STABLE,0),true);
                    for(int i=0;i<5;i++){measure(bean,a);measure(bean,b,c);}
                    long[] x=new long[7],y=new long[7];
                    for(int i=0;i<x.length;i++)if(i%2==0){x[i]=measure(bean,a);y[i]=measure(bean,b,c);}else{y[i]=measure(bean,b,c);x[i]=measure(bean,a);}
                    System.out.println("MATERIAL_GATE_THREAD_ALLOCATED_BYTES median parent="+median(x)+" split="+median(y));
                }
            }
        }
    }
}
