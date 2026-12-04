package e.e.a;
public final class Scroll249Test {
    static void eq(int want,int got){if(want!=got)throw new AssertionError(want+" != "+got);}
    public static void main(String[] args){
        // Reproduce reported 68th-row startup and the observed 34/66/98 counts.
        eq(-1,TabMotion241.nextPage249(1,68,0,0));
        eq(32,TabMotion241.nextPage249(34,68,0,0));
        eq(-1,TabMotion241.nextPage249(34,68,34,1));
        eq(64,TabMotion241.nextPage249(66,68,34,1));
        eq(-1,TabMotion241.nextPage249(66,68,66,2));
        eq(-1,TabMotion241.nextPage249(98,68,66,2));
        eq(-1,TabMotion241.nextPage249(34,12,0,0));
        eq(-1,TabMotion241.nextPage249(33,68,34,1));
        eq(-1,TabMotion241.nextPage249(512,600,480,16));
        eq(-1,TabMotion241.nextPage249(0,68,0,0));
        eq(32,TabMotion241.nextPage249(34,34,0,0));
        if(TabMotion241.verticalIntent249(0,0,8)||TabMotion241.verticalIntent249(30,4,8)||
           TabMotion241.verticalIntent249(2,8,8)||!TabMotion241.verticalIntent249(2,-20,8))
            throw new AssertionError("touch intent");
        System.out.println("PASS observed deep-page sequence, shallow target, stalled count, cap and touch intent");
    }
}
