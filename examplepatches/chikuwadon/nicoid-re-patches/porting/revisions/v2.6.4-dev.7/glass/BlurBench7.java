package e.e.a;
import java.lang.management.*;
import java.util.*;

// Compare the actual baseline/candidate DEX-projected methods in the same VM.
// Only integer arrays are tested. This excludes capture, allocation, UI rendering and Android.
public final class BlurBench7 {
    static final ThreadMXBean cpu=ManagementFactory.getThreadMXBean();
    static volatile long sink;
    static long sample(boolean after,int w,int h,int r,int[] src,int[] a,int[] b,int reps) {
        long t=cpu.getCurrentThreadCpuTime();
        for(int i=0;i<reps;i++){
            System.arraycopy(src,0,a,0,a.length);
            if(after) PageGlass257.blur(a,b,w,h,r); else BaseGlass257.blur(a,b,w,h,r);
            sink+=a[(i*13)%a.length];
        }
        return (cpu.getCurrentThreadCpuTime()-t)/reps;
    }
    public static void main(String[] x){
        if(!cpu.isCurrentThreadCpuTimeSupported())throw new RuntimeException("thread CPU unavailable");
        System.out.println("pair,width,height,radius,pattern,base_ns,after_ns");
        Random rand=new Random(26407);
        for(int[] wh:new int[][]{{144,13},{144,48},{64,16}}) for(int r:new int[]{1,3,8}) for(int pattern=0;pattern<3;pattern++){
            int w=wh[0],h=wh[1],n=w*h;
            int[] src=new int[n],a=new int[n],b=new int[n];
            for(int i=0;i<n;i++)src[i]=pattern==0?rand.nextInt():pattern==1?(i/w/4%2==0?0xff202021:0xffccccca):0xff636c70;
            int reps=Math.max(30,320000/n);
            for(int k=0;k<6;k++) {sample((k&1)==0,w,h,r,src,a,b,reps);sample((k&1)!=0,w,h,r,src,a,b,reps);}
            for(int k=0;k<15;k++) {
                long before,after;
                if((k&1)==0){before=sample(false,w,h,r,src,a,b,reps);after=sample(true,w,h,r,src,a,b,reps);}
                else{after=sample(true,w,h,r,src,a,b,reps);before=sample(false,w,h,r,src,a,b,reps);}
                System.out.printf(Locale.ROOT,"%d,%d,%d,%d,%d,%d,%d%n",k,w,h,r,pattern,before,after);
            }
        }
    }
}
