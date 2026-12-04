package e.e.a;
public final class Motion233Test {
    static void eq(int x,int y){if(x!=y)throw new AssertionError(x+" != "+y);}
    public static void main(String[] args){
        eq(Motion233.duration233(0,180),0);eq(Motion233.duration233(-1,180),0);
        eq(Motion233.duration233(Float.NaN,180),0);eq(Motion233.duration233(Float.POSITIVE_INFINITY,180),0);
        eq(Motion233.duration233(.5f,180),90);eq(Motion233.duration233(1,180),180);
        eq(Motion233.duration233(2,180),360);eq(Motion233.duration233(100,180),1800);
        System.out.println("PASS motion duration scale, disabled animations and bounded duration");
    }
}
