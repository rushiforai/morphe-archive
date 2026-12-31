package e.e.a;
import java.util.*;
import static e.e.a.WatchTime268.Mode.*;
final class WatchTime268Test {
    static void check(boolean b, String label) { if (!b) throw new AssertionError(label); }
    public static void main(String[] argv) {
        List<WatchTime268.Slice> slices=new ArrayList<>();
        WatchTime268 t=new WatchTime268(slices::add,true);
        Object a=new Object(),b=new Object(),c=new Object();
        t.begin(a,"session1","sm1",false,NORMAL,0,10000);
        t.state(a,true,NORMAL,100,10100); // initial buffering excluded
        t.handoff(a,b,POPUP,1100,11100);
        t.end(a,1500,11500); // retired surface cannot end current playback
        t.state(b,false,POPUP,2100,12100); // pause / seek / buffering excluded
        t.state(b,true,BACKGROUND,4000,14000);
        t.checkpoint(b,4500,14500);
        t.enabled(false,5000,15000);
        t.checkpoint(b,6000,16000);
        t.enabled(true,7000,17000);
        t.end(b,7500,17500);
        t.begin(c,"session2","lv1",true,FULL_SCREEN,8000,18000);
        t.state(c,true,FULL_SCREEN,8100,18100);
        t.end(c,9100,19100);
        long total=0;int first=0;
        for (WatchTime268.Slice s:slices) {total+=s.duration;if(s.first)first++;}
        check(total==4500,"playing milliseconds only: "+total);
        check(first==2,"view counted once per logical session");
        check(slices.get(0).mode==NORMAL&&slices.get(1).mode==POPUP,"mode attribution");
        check(slices.get(slices.size()-1).live,"live classification");
        int[] ranges=WatchTime268.NO_RANGES;
        for(int i=0;i<128;i+=2)ranges=WatchTime268.union(ranges,i*10,i*10+5);
        check(ranges.length==128,"bounded coverage");
        int[] capped=WatchTime268.union(ranges,5000,5010);check(capped==ranges,"never pool unwatched gaps on cap");
        int[] bridge=WatchTime268.union(ranges,0,1270);check(Arrays.equals(bridge,new int[]{0,1270}),"union witnessed overlap");
        check(Arrays.equals(WatchTime268.union(bridge,1270,1350),new int[]{0,1350}),"adjacent");
        check(!WatchTime268.plausible(0,1800000,1000,1000),"seek across 30 minutes not watched");
        check(!WatchTime268.plausible(9900,5,1000,1000),"loop/reset is not coverage");
        check(WatchTime268.plausible(70000,90000,10000,2000),"2x actual media position, not 2x wall time");
        check(!WatchTime268.plausible(0,20000,10000,0),"unknown speed not measured");
        System.out.println("PASS watch clock, pause/buffer exclusion, handoff, retired owner, opt-out and view-count tests");
    }
}
