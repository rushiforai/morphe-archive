package e.e.a;

public final class ClockCases {
    static void check(boolean yes,String label){if(!yes)throw new AssertionError(label);}
    static void near(double got,double expected,double tolerance,String label){
        check(Math.abs(got-expected)<=tolerance,label+": "+got+" != "+expected);
    }
    public static void main(String[] args)throws Exception{
        boolean actual=args.length>0;
        java.lang.reflect.Method nano=null,relative=null;
        if(actual){
            nano=CommentMotionRules.class.getMethod("frameNanos",long.class,int.class,float.class,boolean.class,boolean.class);
            relative=CommentMotionRules.class.getMethod("relativePosition");
        }
        long initial=36_000_000L; // Seek to ten hours, not a fabricated pixel test.
        for(int hz:new int[]{25,30,60,90,120,144,165,240}){
            CommentMotionRules clock=new CommentMotionRules();
            clock.frame(initial,(int)initial,1f,true,false);
            for(int i=1;i<=hz*60;i++){
                long elapsed=(i*1_000_000_000L)/hz;
                int video=(int)(initial+elapsed/1_000_000L);
                if(actual)nano.invoke(clock, initial*1_000_000L+elapsed,video,1f,true,false);
                else clock.frame(initial+elapsed/1_000_000L,video,1f,true,false);
            }
            double error=clock.position()-(initial/10.0+6000.0);
            double rel=actual?(Float)relative.invoke(clock):Double.NaN;
            if(actual){
                near(error,0,.25,"absolute API and cumulative precision "+hz);
                near(rel,6000,.002,"relative coordinate clock "+hz);
            }
            System.out.printf(java.util.Locale.ROOT,"clock,%d,%s,error_cs=%.3f,relative_cs=%.4f%n",hz,actual?"new":"old",error,rel);
        }
        if(!actual)return;
        CommentMotionRules c=new CommentMotionRules();
        c.frame(1000,1000,1f,true,false);
        c.frame(1010,1010,1f,true,false);
        Object comment=new Object();
        float onset=c.start(comment,100f);
        near(c.position(),101,.0001,"source onset");
        c.frame(1020,1020,1f,true,false);
        near(c.start(comment,100f),onset,0,"stable active mapping");
        c.frame(1030,1030,1f,false,false);
        float paused=c.position();
        c.frame(5030,1030,1f,false,false);
        near(c.position(),paused,0,"paused clock");
        c.frame(5040,1030,1f,true,false);
        near(c.position(),paused,0,"first resume does not catch up");
        c.frame(5050,1040,1f,true,false);
        near(c.position(),paused+1,.0001,"resume");
        // A progressing source may advance, a stationary source is bounded by 100ms.
        float moving=c.position();
        c.frame(5100,1040,1f,true,false);
        c.frame(5350,1040,1f,true,false);
        near(c.position(),moving+10,.0001,"buffer stall grace capped");
        long generation=c.generation();
        c.frame(5360,30_000_000,2f,true,false);
        check(c.generation()==generation+1,"seek generation");
        near((Float)relative.invoke(c),0,0,"seek rebase");
        near(c.position(),3_000_000,0,"absolute retained");
        c.frame(5370,30_000_020,2f,true,false);
        near((Float)relative.invoke(c),1,.0001,"active motion remains 1x at 2x playback");
        c.frame(5380,30_000_040,2f,true,true);
        near((Float)relative.invoke(c),3,.0001,"opt-in speed coupling");
        System.out.println("PASS seek/pause/resume/stall/speed/anchors");
    }
}
