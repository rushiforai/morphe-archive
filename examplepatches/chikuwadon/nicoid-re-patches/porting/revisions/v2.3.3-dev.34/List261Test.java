package e.e.a;
public final class List261Test {
 public static void main(String[] args){
  int cases=0;
  for(int action:new int[]{0,1,2,3,5,6,8,9,10,-1}){
   for(boolean pending:new boolean[]{false,true})for(boolean tracking:new boolean[]{false,true}){
    boolean want=pending&&(action==0||action==8||(tracking&&(action==1||action==2||action==3)));
    if(List261.touchNeedsScan261(action,pending,tracking)!=want)throw new AssertionError("touch scan "+action);
    cases++;
   }
  }
  System.out.println("PASS "+cases+" touch scan gating cases");
 }
}
