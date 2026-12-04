package e.e.a;
public final class Feedback262Test {
 public static void main(String[] args){
  int cases=0;
  for(boolean relative:new boolean[]{false,true})for(boolean mode:new boolean[]{false,true})
   for(int bit=0;bit<16;bit++){
    boolean want=relative==mode&&bit==0;
    if(Feedback262.samePadding260(relative,8,4,12,6,8+(bit&1),4+((bit>>1)&1),12+((bit>>2)&1),6+((bit>>3)&1),mode)!=want)
     throw new AssertionError("padding combination "+bit);
    cases++;
   }
  if(Feedback262.neutralRipple258(0xff000000,36,24)!=0x24ffffff ||
     Feedback262.neutralRipple258(0xff191b1e,36,24)!=0x24ffffff ||
     Feedback262.neutralRipple258(0xfff5f5f5,36,24)!=0x18000000)throw new AssertionError("palette");
  System.out.println("PASS "+cases+" padding combinations and three palette cases");
 }
}
