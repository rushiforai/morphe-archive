package e.e.a;
public final class Startup235Test {
    static void eq(long got,long expected){if(got!=expected)throw new AssertionError(got+" != "+expected);}
    static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args){
        eq(Startup235.estimate235(970000,262144,160,36000000f),11141120L);
        eq(Startup235.estimate235(970000,262143,160,36000000f),970000);
        eq(Startup235.estimate235(970000,262144,99,36000000f),970000);
        eq(Startup235.estimate235(970000,524288,160,36000000f),970000);
        eq(Startup235.estimate235(970000,262144,2000,36000000f),970000);
        eq(Startup235.estimate235(970000,262144,160,1000000f),970000);
        eq(Startup235.estimate235(4300000,262144,160,36000000f),4300000);
        eq(Startup235.estimate235(970000,500000,100,90000000f),20000000);
        eq(Startup235.estimate235(970000,262144,160,Float.NaN),970000);
        eq(Startup235.estimate235(970000,262144,160,Float.POSITIVE_INFINITY),970000);
        check(Startup235.headroom235(144,720,3810093,25000000,1f));
        check(!Startup235.headroom235(144,720,3810093,7620185,1f));
        check(Startup235.headroom235(144,720,3810093,7620186,1f));
        check(!Startup235.headroom235(360,720,3810093,25000000,1f));
        check(!Startup235.headroom235(144,240,400000,25000000,1f));
        check(!Startup235.headroom235(144,720,3810093,25000000,1.5f));
        check(!Startup235.headroom235(-1,720,3810093,25000000,1f));
        check(!Startup235.headroom235(144,720,-1,25000000,1f));
        System.out.println("PASS 18 startup bandwidth and upgrade policy checks");
    }
}
