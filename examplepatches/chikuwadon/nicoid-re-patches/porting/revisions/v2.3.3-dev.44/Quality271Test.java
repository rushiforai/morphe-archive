package e.e.a;
import java.util.Arrays;
public class Quality271Test {
 public static void main(String[] args) {
  int n=0;
  int[][] cases={{720,100,360,500,720,1},{1080,500,720,100,720,0},{360,100,720,100,480,1},{720,100,1080,500,480,1},{720,200,720,100,720,1},{720,100,720,200,720,0},{720,100,0,-1,720,1},{0,100,720,100,720,0}};
  for(int[] c:cases){if(Quality271.better271(c[0],c[1],c[2],c[3],c[4])!=(c[5]==1))throw new AssertionError("rank");n++;}
  CharSequence[] normal={"0","2","3","4"};
  if(!Arrays.equals(Quality271.insert271(normal,0,"5"),new CharSequence[]{"5","0","2","3","4"}))throw new AssertionError("normal");n++;
  CharSequence[] mobile={"4","-1","0","1","2","3"};
  if(!Arrays.equals(Quality271.insert271(Quality271.remove271(mobile,0),1,"4"),new CharSequence[]{"-1","4","0","1","2","3"}))throw new AssertionError("mobile");n++;
  System.out.println("PASS "+n+" quality selection/order cases");
 }
}
