import java.io.*;
import java.nio.file.Path;
import java.util.*;
import java.util.zip.*;
import java.lang.management.*;
/** Host-only, warmed archive/inner-Cast inflations using JDK zip streams. */
public final class ZipInflateBench {
    static final ThreadMXBean MX=ManagementFactory.getThreadMXBean();
    static final String CAST="nicoid/cast-sdk.zip";
    static final int PAIRS=24;
    static long[] read(InputStream in,OutputStream out,byte[] buffer) throws IOException {
        CRC32 crc=new CRC32();int n;long count=0;
        while((n=in.read(buffer))!=-1) {
            crc.update(buffer,0,n); count+=n;
            if(out!=null)out.write(buffer,0,n);
        }
        return new long[]{count,crc.getValue()};
    }
    static long[] sample(Path p) throws IOException {
        byte[] buffer=new byte[65536]; long outerBytes=0,innerBytes=0,sum=0,entries=0,inner=0;
        try(ZipFile z=new ZipFile(p.toFile())) {
            Enumeration<? extends ZipEntry> e=z.entries();
            while(e.hasMoreElements()) {
                ZipEntry i=e.nextElement(); boolean cast=i.getName().equals(CAST);
                ByteArrayOutputStream castBytes=cast?new ByteArrayOutputStream((int)i.getSize()):null;
                long[] r;
                try(InputStream in=z.getInputStream(i)) {
                    r=read(in,castBytes,buffer);
                }
                if(r[0]!=i.getSize()||r[1]!=i.getCrc())throw new IllegalStateException("ZIP CRC");
                outerBytes+=r[0];entries++;
                if(!cast)sum+=r[1]; // raw nested container CRC changes, semantic inner CRCs equal
                if(cast)try(ZipInputStream sz=new ZipInputStream(new ByteArrayInputStream(castBytes.toByteArray()))) {
                    for(ZipEntry j;(j=sz.getNextEntry())!=null;) {
                        r=read(sz,null,buffer);
                        if(r[0]!=j.getSize()||r[1]!=j.getCrc())throw new IllegalStateException("nested CRC");
                        sum+=r[1];innerBytes+=r[0];inner++;
                        sz.closeEntry();
                    }
                }
            }
        }
        return new long[]{outerBytes,innerBytes,sum,entries,inner};
    }
    static long[] time(Path p) throws IOException {
        long c=MX.getCurrentThreadCpuTime(),w=System.nanoTime();
        long[] r=sample(p);
        return new long[]{System.nanoTime()-w,MX.getCurrentThreadCpuTime()-c,r[0],r[1],r[2],r[3],r[4]};
    }
    static void same(long[] a,long[] b) {
        for(int i=3;i<a.length;i++)if(a[i]!=b[i])throw new IllegalStateException("not same expanded contents");
    }
    static double median(double[] d) {
        Arrays.sort(d);int n=d.length;return (d[(n-1)/2]+d[n/2])/2;
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=2||!MX.isCurrentThreadCpuTimeSupported())throw new IllegalArgumentException("base candidate");
        if(!MX.isThreadCpuTimeEnabled())MX.setThreadCpuTimeEnabled(true);
        Path a=Path.of(args[0]),b=Path.of(args[1]);
        for(int i=0;i<4;i++){if((i&1)==0)same(time(a),time(b));else same(time(b),time(a));}
        double[] wa=new double[PAIRS],wb=new double[PAIRS],ca=new double[PAIRS],cb=new double[PAIRS],dw=new double[PAIRS],dc=new double[PAIRS];
        long[] base=null,cand=null;
        for(int i=0;i<PAIRS;i++){
            if((i&1)==0){base=time(a);cand=time(b);}else{cand=time(b);base=time(a);}
            same(base,cand);wa[i]=base[0]/1e6;wb[i]=cand[0]/1e6;ca[i]=base[1]/1e6;cb[i]=cand[1]/1e6;
            dw[i]=(wb[i]/wa[i]-1)*100;dc[i]=(cb[i]/ca[i]-1)*100;
            System.out.printf(Locale.ROOT,"%d\t%.4f\t%.4f\t%.4f\t%.4f%n",i,wa[i],wb[i],ca[i],cb[i]);
        }
        System.out.printf(Locale.ROOT,"pairs=%d wall_ms=%.3f -> %.3f paired_change=%.3f%% CPU_ms=%.3f -> %.3f paired_change=%.3f%% outer_uncompressed=%d->%d inner_uncompressed=%d entries=%d+%d%n",PAIRS,median(wa),median(wb),median(dw),median(ca),median(cb),median(dc),base[2],cand[2],base[3],base[5],base[6]);
    }
}
