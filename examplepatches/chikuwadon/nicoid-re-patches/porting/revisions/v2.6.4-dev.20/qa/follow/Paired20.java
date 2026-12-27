import java.net.*;import java.lang.reflect.*;import java.io.*;import java.util.*;
public class Paired20 {
 public static void main(String[] args)throws Exception{
 Method[] m=new Method[2];for(int i=0;i<2;i++){URLClassLoader cl=new URLClassLoader(new URL[]{new File(args[i]).toURI().toURL()});m[i]=cl.loadClass("e.e.a.FollowTraces20").getMethod("bench",int.class,int.class,int.class);}
 int[][] cond={{0,1000,22000},{0,10000,14000},{1,10000,14000},{2,1000,30}};
 String[] names={"ordered warm 1k","ordered warm 10k","unsorted warm 10k","rebuild 1k"};
 for(int k=0;k<cond.length;k++){int mode=cond[k][0],size=cond[k][1],repeats=cond[k][2];long[][] ts=new long[2][31];double[] d=new double[31];
 for(int i=-12;i<31;i++){for(int j=0;j<2;j++){int lane=(j+(i&1))&1;long n=(long)m[lane].invoke(null,mode,size,repeats);if(i>=0)ts[lane][i]=n;}if(i>=0)d[i]=(double)ts[1][i]/ts[0][i]-1.0;}
 for(long[] x:ts)Arrays.sort(x);Arrays.sort(d);
 System.out.printf(Locale.ROOT,"%s: baseline %.1f ns/tick; candidate %.1f ns/tick; median paired %.1f%% (IQR %.1f to %.1f%%; 31 alternated pairs, fixed CPU, JVM thread CPU)%n",names[k],(double)ts[0][15]/repeats,(double)ts[1][15]/repeats,d[15]*100,d[7]*100,d[23]*100);
 }
 }
}
