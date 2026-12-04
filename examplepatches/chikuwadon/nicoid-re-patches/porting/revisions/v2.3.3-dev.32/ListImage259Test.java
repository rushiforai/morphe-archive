package e.e.a;
public final class ListImage259Test {
 public static void main(String[] args){
  for(int bits=0;bits<64;bits++){
   boolean actual=ListImage259.reuseStock259((bits&1)!=0,(bits&2)!=0,(bits&4)!=0,(bits&8)!=0,(bits&16)!=0,(bits&32)!=0);
   if(actual!=(bits==31))throw new AssertionError("Unsafe reuse decision "+bits);
  }
  System.out.println("PASS all 64 thumbnail reuse guard combinations");
 }
}
