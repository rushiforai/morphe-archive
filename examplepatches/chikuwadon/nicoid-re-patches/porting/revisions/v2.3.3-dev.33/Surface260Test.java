package e.e.a;
public final class Surface260Test {
 static void check(boolean want,boolean relative,int l,int t,int r,int b,boolean mode){
  if(Surface260.samePadding260(relative,8,4,12,6,l,t,r,b,mode)!=want)throw new AssertionError("padding guard");
 }
 public static void main(String[] args){
  check(true,true,8,4,12,6,true);check(true,false,8,4,12,6,false);
  check(false,true,8,4,12,6,false);check(false,false,8,4,12,6,true);
  check(false,true,12,4,8,6,true);check(false,true,8,0,12,6,true);
  check(false,false,8,4,13,6,false);check(false,false,8,4,12,7,false);
  System.out.println("PASS eight padding geometry and direction cases");
 }
}
