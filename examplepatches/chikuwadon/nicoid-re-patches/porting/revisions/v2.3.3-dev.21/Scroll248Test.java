package e.e.a;
public final class Scroll248Test {
    public static void main(String[] args) {
        if(!TabMotion241.targetReached248(16,-20,16,-19)||
           TabMotion241.targetReached248(16,-20,0,0)||
           TabMotion241.targetReached248(16,-20,16,0)||
           TabMotion241.targetReached248(16,Integer.MIN_VALUE,16,Integer.MAX_VALUE))
            throw new AssertionError("unresolved target capture");
        System.out.println("PASS native tab target verification and overflow checks");
    }
}
