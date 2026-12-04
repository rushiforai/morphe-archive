package e.e.a;
public final class Scroll247Test {
    static void expect(boolean want,int count,int first,int children,boolean attached,boolean pending,boolean row){
        if(want!=TabMotion241.captureReady247(count,first,children,attached,pending,row))
            throw new AssertionError("capture readiness mismatch");
    }
    public static void main(String[] args){
        expect(true,30,0,5,true,false,true);
        expect(true,30,20,5,true,false,true);
        expect(false,0,0,0,true,false,false);
        expect(false,30,0,0,true,false,false);
        expect(false,30,0,5,true,true,true);
        expect(false,30,12,5,false,false,true);
        expect(false,30,30,5,true,false,true);
        expect(false,30,-1,5,true,false,true);
        expect(false,30,0,5,true,false,false);
        System.out.println("PASS rendered tab snapshot readiness checks");
    }
}
