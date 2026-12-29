package e.e.a;

import android.view.*;
import android.os.Handler;
import android.content.Context;
import android.preference.PreferenceManager;

public final class FrameCases {
    static void check(boolean v,String label){if(!v)throw new AssertionError(label);}
    static int draws;
    public static class ChormecastSenderService extends Context {}
    public static void main(String[] args){
        for(int hz:new int[]{60,90,120,144,165,240}){
            TextureView v=new TextureView(new Context());
            v.display.rate=hz;
            PreferenceManager.value="0";PreferenceManager.cast=true;
            check(CommentMotion.fps(v)==0,"texture vsync");
            check(CommentDisplay.hint==0,"no forced display rate");
            check(CommentMotion.period(v)>0,"safe legacy period");
            View legacy=new View(new Context());
            legacy.display.rate=hz;
            check(CommentMotion.fps(legacy)==hz,"positive legacy display approximation");
            legacy.display=null;check(CommentMotion.fps(legacy)==60,"no display fallback");
            TextureView cast=new TextureView(new ChormecastSenderService());
            check(CommentMotion.fps(cast)==30,"cast reduction");
            PreferenceManager.cast=false;check(CommentMotion.fps(cast)==0,"uncapped cast preference");
            for(String value:new String[]{"25","30","60","90","120","junk","-1"}){
                PreferenceManager.value=value;
                int expected="junk".equals(value)?60:Math.max(1,Integer.parseInt(value));
                check(CommentMotion.fps(v)==expected,"saved fixed fps "+value);
            }
            PreferenceManager.value=null;
            check(CommentMotion.fps(v)==60,"default retained");
            draws=0;
            CommentFrames.start(v,()->draws++,0);
            Handler.drain();
            for(int i=1;i<=hz*2;i++){
                Choreographer.tick(i*1_000_000_000L/hz);
                check(Choreographer.pending()==1,"one callback only");
            }
            check(draws==hz*2,"unlimited one draw per vsync "+hz);
            v.visible=false;
            Choreographer.tick(3_000_000_000L);
            check(draws==hz*2,"hidden no draws");
            v.visible=true;
            Choreographer.tick(4_000_000_000L);
            check(draws==hz*2+1,"no catch-up draws");
            v.attached=false;
            Choreographer.tick(4_010_000_000L);
            check(Choreographer.pending()==0,"detached callback removed");
            v.attached=true;draws=0;
            CommentFrames.start(v,()->draws++,60);
            Handler.drain();
            for(int i=1;i<=hz*10;i++)Choreographer.tick((5+i)*1_000_000_000L/hz);
            check(draws>=590&&draws<=610,"fixed 60fps existing pacing "+hz+" draws="+draws);
            CommentFrames.stop(v);
            check(Choreographer.pending()==0,"stop clears callbacks");
            System.out.println("PASS vsync/fixed/Cast/idle/cancel "+hz+"Hz");
        }
    }
}
