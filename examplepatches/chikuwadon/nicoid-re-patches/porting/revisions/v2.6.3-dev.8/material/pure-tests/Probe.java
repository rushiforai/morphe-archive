import java.util.*;
public class Probe {
 static int n;
 static void ok(boolean a){n++;if(!a)throw new AssertionError("check "+n);}
 public static void main(String[]x){
  Random r=new Random(0x260308L);
  for(int i=0;i<50000;i++){
   int a=r.nextInt(),b=r.nextInt(),alpha=r.nextInt(256);
   ok(nicoid.re.materialprobe.isolated.androidx.core.graphics.ColorUtils.compositeColors(a,b)==androidx.core.graphics.ColorUtils.compositeColors(a,b));
   ok(nicoid.re.materialprobe.isolated.androidx.core.graphics.ColorUtils.setAlphaComponent(a,alpha)==androidx.core.graphics.ColorUtils.setAlphaComponent(a,alpha));
   double xx=(r.nextDouble()-0.5)*300,yy=(r.nextDouble()-0.5)*300,zz=(r.nextDouble()-0.5)*300;
   ok(nicoid.re.materialprobe.isolated.androidx.core.graphics.ColorUtils.XYZToColor(xx,yy,zz)==androidx.core.graphics.ColorUtils.XYZToColor(xx,yy,zz));
  }
  for(int a:new int[]{-1,256,Integer.MAX_VALUE,Integer.MIN_VALUE}){
   boolean o=false,p=false;try{nicoid.re.materialprobe.isolated.androidx.core.graphics.ColorUtils.setAlphaComponent(0,a);}catch(IllegalArgumentException e){o=true;}
   try{androidx.core.graphics.ColorUtils.setAlphaComponent(0,a);}catch(IllegalArgumentException e){p=true;}ok(o&&p);
  }
  for(int i=0;i<12000;i++){
   int len=r.nextInt(90);int[]a=new int[len];long[]b=new long[len];for(int j=0;j<len;j++){a[j]=r.nextInt(101)-50;b[j]=r.nextLong();}
   Arrays.sort(a);Arrays.sort(b);int size=r.nextInt(len+1);int key=r.nextInt(111)-55;long lk=len>0&&r.nextBoolean()?b[r.nextInt(len)]:r.nextLong();
   ok(nicoid.re.materialprobe.isolated.androidx.collection.internal.ContainerHelpersKt.binarySearch(a,size,key)==androidx.collection.internal.ContainerHelpersKt.binarySearch(a,size,key));
   ok(nicoid.re.materialprobe.isolated.androidx.collection.internal.ContainerHelpersKt.binarySearch(b,size,lk)==androidx.collection.internal.ContainerHelpersKt.binarySearch(b,size,lk));
  }
  ok(androidx.collection.internal.ContainerHelpersKt.EMPTY_INTS.length==0);
  ok(androidx.collection.internal.ContainerHelpersKt.EMPTY_OBJECTS.length==0);
  System.out.println("PASS "+n+" actual translated DEX numeric/array assertions");
 }
}
