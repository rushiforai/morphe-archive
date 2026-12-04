package e.e.a;
import java.util.Arrays;
public final class Quality272Test {
 public static void main(String[] args) {
  if(!Arrays.equals(Quality272.normalValues272(),new String[]{"6","0","5","3","4"}))throw new AssertionError("normal ABI");
  if(!Arrays.equals(Quality272.mobileValues272(),new String[]{"-1","4","0","1","2","3"}))throw new AssertionError("mobile ABI");
  int n=2;
  int[] modes={6,0,5,3,4};
  for(int i=0;i<5;i++){
   if(Quality272.menuMode270(i)!=modes[i]||Quality272.menuIndex272(modes[i])!=i)throw new AssertionError("menu mapping");
   n+=2;
  }
  if(Quality272.menuIndex272(2)!=2)throw new AssertionError("high alias");
  if(Quality272.ceiling270(5)!=720||Quality272.ceiling270(2)!=720||Quality272.ceiling270(3)!=480||Quality272.ceiling270(4)!=360||Quality272.ceiling270(6)!=Integer.MAX_VALUE)throw new AssertionError("quality ceiling");
  n+=6;
  for(int mode:modes){
   int[] wanted={mode,0,2,3,4,6};
   for(int m=-1;m<=4;m++){if(Quality272.convertMobile(m,mode)!=wanted[m+1])throw new AssertionError("inherit/mobile");n++;}
  }
  System.out.println("PASS "+n+" quality value, mode and order cases");
 }
}
