package e.e.a;
import java.util.Arrays;
import java.util.Random;
public final class BlurParity7 {
 static int count, pixels; static final Random rnd=new Random(0x406b69c414acL);
 static long guard;
 static void check(int w, int h, int r, int pattern) {
   // Only model real caller contracts: positive dimensions, nonaliased reusable buffers.
   int n=w*h, guardCount=7; int[] input=new int[n+guardCount]; int[] scratch=new int[n+guardCount];
   for(int i=0;i<n;i++){
     int x=i%w,y=i/w;
     switch(pattern){
      case 0:input[i]=0;break;
      case 1:input[i]=-1;break;
      case 2:input[i]=0x103143e5;break; // arbitrary alpha interpreted as in actual caller
      case 3:input[i]=(x+y)%2==0?0x7fffffff:0x00000000;break;
      case 4:input[i]=x==0||y==0||x==w-1||y==h-1?0x007eff01:0xfe0513fe;break;
      case 5:input[i]=((i*37+17)&255)<<24|(x*17%256)<<16|(y*29%256)<<8|((x+7*y)%256);break;
      case 6:input[i]= (x==w/2&&y==h/2)?0x00ffffff:0x00000000;break;
      default:input[i]=rnd.nextInt();
     }
   }
   for(int i=n;i<input.length;i++) input[i]=0x12345678^i;
   for(int i=0;i<scratch.length;i++)scratch[i]=0x87654321^i;
   int[] expectA=input.clone(), expectB=scratch.clone();
   for(int pass=0;pass<2;pass++){
     int[] src=pass==0?expectA:expectB, dst=pass==0?expectB:expectA;
     for(int y=0;y<h;y++) for(int x=0;x<w;x++){
       int R=0,G=0,B=0;
       for(int offset=-r;offset<=r;offset++){
         int j=pass==0?y*w+Math.min(w-1,Math.max(0,x+offset)):x+w*Math.min(h-1,Math.max(0,y+offset));
         int c=src[j];R+=c>>>16&255;G+=c>>>8&255;B+=c&255;
       }
       int d=2*r+1;
       dst[x+y*w]=0xff000000 | (R/d)<<16 | (G/d)<<8 | B/d;
     }
   }
   PageGlass257.blur(input,scratch,w,h,r);
   if(!Arrays.equals(input,expectA)||!Arrays.equals(scratch,expectB))
      throw new AssertionError("pixel/guard mismatch "+w+"x"+h+" r="+r+" p="+pattern);
   count++;pixels+=2*n;guard+=2*guardCount;
 }
 static int exhaustive() {
   int cases=0;
   for(int r=0;r<=8;r++) {
     int d=2*r+1,max=255*d;
     for(int sum=0;sum<=max;sum++){
       int[] a=new int[d],b=new int[d];
       int sr=sum, sg=max-sum, sb=(sum*17+31)%(max+1), origB=sb;
       for(int i=0;i<d;i++){
          int R=Math.min(sr,255),G=Math.min(sg,255),B=Math.min(sb,255);
          a[i]=(R<<16)|(G<<8)|B; sr-=R;sg-=G;sb-=B;
       }
       int expected=0xff000000|((sum/d)<<16)|(((max-sum)/d)<<8)|(origB/d);
       PageGlass257.blur(a,b,d,1,r);
       if(a[r]!=expected||b[r]!=expected) throw new AssertionError("sum r="+r+" sum="+sum);
       ++cases;
     }
   }return cases;
 }
 public static void main(String[] ignored) {
   int all=exhaustive();
   System.out.println("PASS all "+all+" reachable channel sums across r=0..8 on actual kernel");
   for(int r:new int[]{0,1,2,3,4,5,6,7,8,9,15,16,31,32,63})
     for(int[] hw:new int[][]{{1,1},{1,23},{23,1},{2,3},{3,2},{7,7},{13,17},{144,13},{144,48}})
       for(int p=0;p<10;p++)check(hw[0],hw[1],r,p);
   for(int i=0;i<1000;i++)check(1+rnd.nextInt(55),1+rnd.nextInt(35),rnd.nextInt(22),3+rnd.nextInt(12));
   System.out.println("PASS independent two-pass clamped box pixel oracle: "+count+" images; "+pixels+" pixel comparisons (horizontal intermediate and vertical final); "+guard+" tail guard checks");
 }
}
