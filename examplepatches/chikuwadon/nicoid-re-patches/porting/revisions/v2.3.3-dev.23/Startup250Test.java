package e.e.a;
public final class Startup250Test {
 static void eq(long a,long b){if(a!=b)throw new AssertionError(a+" != "+b);}
 static void ok(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  eq(12000000L,TabMotion241.sample250(1246851,45,221662384L));
  eq(0,TabMotion241.sample250(741,7,4300000));
  eq(262144,TabMotion241.sample250(65536,1000,900000));
  eq(0,TabMotion241.sample250(65536,1,900000));
  ok(TabMotion241.headroom250(360,720,3879930,135456000,1f));
  ok(!TabMotion241.headroom250(720,360,1000000,100000000,1f));
  ok(!TabMotion241.headroom250(360,720,3879930,7000000,1f));
  ok(!TabMotion241.headroom250(360,720,3879930,100000000,2f));
  ok(TabMotion241.fresh250(5,5,12000,10000,22000,20000));
  ok(!TabMotion241.fresh250(5,6,12000,10000,22000,20000));
  ok(!TabMotion241.fresh250(5,5,140000,10000,150000,20000));
  ok(!TabMotion241.fresh250(5,5,1000,10000,22000,20000));
  ok(!TabMotion241.fresh250(5,5,12000,10000,42000,20000));
  System.out.println("PASS measured startup policy, network/expiry guards and quality headroom");
 }
}
