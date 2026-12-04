package e.e.a;
import java.lang.reflect.Method;
import java.util.Arrays;
public final class Batch268Test {
 public static void main(String[] args)throws Exception{
  String[] supported={"play","pause","prev","next","popup","repeaton","repeatoff","commenton","commentoff","commentpost","info","fullscreen","fullscreenoff","fullscreenon","exitfullscreen","close"};
  Method m=Icon268.class.getDeclaredMethod("supported",String.class);m.setAccessible(true);
  String[] cases=Arrays.copyOf(supported,supported.length+8);
  cases[16]=null;cases[17]="";cases[18]="PLAY";cases[19]="brightness";cases[20]="volume";cases[21]="fullscreen ";cases[22]="comment";cases[23]="unknown";
  for(String n:cases)if(!Boolean.valueOf(Arrays.asList(supported).contains(n)).equals(m.invoke(null,(Object)n)))throw new AssertionError(n);
  int count=0;
  for(int loaded:new int[]{0,1,2,34,66,98})for(int target:new int[]{0,1,33,34,55,66,99})for(int prior:new int[]{-1,0,34,66,98})for(int step:new int[]{0,15,16}){
    int old=loaded<2||target<loaded||loaded<=prior||step>=16?-1:Math.max(0,loaded-2);
    if(Page268.nextPage249(loaded,target,prior,step)!=old)throw new AssertionError("page decision");
    count++;
  }
  System.out.println("PASS "+cases.length+" icon membership and "+count+" paging decision cases");
 }
}
