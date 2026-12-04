package e.e.a;
public final class Feedback258Test {
 static void check(int color,int expected){if(Feedback258.neutralRipple258(color,36,24)!=expected)throw new AssertionError(Integer.toHexString(color));}
 public static void main(String[] args){
  check(0xff191b20,0x24ffffff);check(0xff222428,0x24ffffff);check(0xff000000,0x24ffffff);
  check(0xfffafafa,0x18000000);check(0xffffffff,0x18000000);check(0xff7f7f7f,0x24ffffff);check(0xff808080,0x18000000);
  System.out.println("PASS common neutral pressed palette: dark, AMOLED, light, threshold");
 }
}
