package e.e.a;
public final class ListMotion257Test {
 static void check(boolean expected,boolean layout,int count,int target,int first,int children,boolean row,int y,int padding,int top){
  if(TabMotion241.selectionMatches257(layout,count,target,first,children,row,y,padding,top)!=expected)
   throw new AssertionError("selection guard mismatch");
 }
 public static void main(String[] args){
  check(true,false,10,3,3,4,true,8,12,-4);
  check(false,true,10,3,3,4,true,8,12,-4);
  check(false,false,10,3,2,4,true,8,12,-4);
  check(false,false,10,3,3,4,true,9,12,-4);
  check(false,false,0,0,0,0,false,0,0,0);
  check(false,false,10,3,3,0,true,8,12,-4);
  check(false,false,10,3,3,4,false,8,12,-4);
  check(false,false,10,10,10,4,true,8,12,-4);
  check(false,false,10,3,3,4,true,Integer.MIN_VALUE,1,Integer.MAX_VALUE);
  System.out.println("PASS no-op selection, layout pending, offset and bounds guards");
 }
}
