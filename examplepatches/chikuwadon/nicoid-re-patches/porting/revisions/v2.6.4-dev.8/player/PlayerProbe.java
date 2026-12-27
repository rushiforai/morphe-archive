package e.e.a;
import android.animation.ValueAnimator;
import android.view.View;
import android.graphics.*;
import android.graphics.drawable.*;
public final class PlayerProbe {
    static int count; static void ok(boolean b){count++;if(!b)throw new AssertionError("#"+count);}
    static void eq(float a,float b){ok(Math.abs(a-b)<.0002f);}
    public static void main(String[] args) throws Exception {
        for(boolean wrapped:new boolean[]{true,false}){
            View view=new View();PlayerIcons.Icon old=new PlayerIcons.Icon("play");
            Drawable prev=wrapped?new LayerDrawable(old):old;prev.cb=view;
            PlayerIcons.Icon next=new PlayerIcons.Icon("pause");
            Drawable fresh=wrapped?new LayerDrawable(next):next;fresh.cb=view;
            PlayerMotion308.bind(view,prev,next);PlayerMotion308 m=next.motion308;
            ok(m!=null&&m.isStarted());eq(m.value,0);
            for(int i=1;i<20;i++){
                float t=i/20f;m.tick(t);eq(m.value,t);
                Canvas c=new Canvas();ok(m.glyphFrame(c,new Paint(1),-1,135));ok(c.count==2);
            }
            PlayerIcons.Icon back=new PlayerIcons.Icon("play");back.cb=view;
            PlayerMotion308.bind(view,fresh,back);ok(back.motion308==m&&next.motion308==null);eq(m.value,.95f);
            m.tick(.5f);eq(m.value,.475f);view.enable=false;m.tick(.6f);
            ok(!m.isStarted());eq(m.value,0);ok(!m.glyphFrame(new Canvas(),new Paint(1),-1,255));
            view.enable=true;view.low=true;PlayerIcons.Icon no=new PlayerIcons.Icon("pause");no.cb=view;
            PlayerMotion308.bind(view,back,no);ok(!m.isStarted());eq(m.value,1);
            view.low=false;PlayerIcons.Icon absent=new PlayerIcons.Icon("play");absent.cb=view;
            PlayerMotion308.bind(view,null,absent);ok(absent.motion308==null);
            PlayerIcons.Icon other=new PlayerIcons.Icon("next");PlayerMotion308.bind(view,absent,other);ok(other.motion308==null);
        }
        int en=0x101009e,press=0x10100a7,focus=0x101009c;
        for(int max:new int[]{16,21,32}) {
            View v=new View();RoundSeek308 s=new RoundSeek308(12,max,0xff539768); s.cb=v;s.rect.w=s.rect.h=max;
            ok(s.getIntrinsicWidth()==max&&s.getIntrinsicHeight()==max);Canvas c=new Canvas();s.draw(c);eq(c.r,6);ok(c.alpha==255);
            for(int state:new int[]{press,focus}){
                ok(s.onStateChange(new int[]{en,state}));ValueAnimator anim=ValueAnimator.latest;
                for(int i=0;i<=20;i++){float t=i/20f;anim.tick(t);s.rect.x=i*10;s.draw(c);eq(c.r,(12+(max-12)*t)/2);eq(c.x,i*10+max*.5f);}
                ok(s.onStateChange(new int[]{en}));ValueAnimator.latest.tick(.4f);s.draw(c);eq(c.r,(max+.4f*(12-max))*.5f);
                s.jumpToCurrentState();s.draw(c);eq(c.r,6);
            }
            ok(s.onStateChange(new int[]{press}));int n=c.count;s.draw(c);ok(n==c.count);
            ok(s.onStateChange(new int[]{en,press}));s.setVisible(false,false);ok(!ValueAnimator.latest.isStarted());
            s.setVisible(true,false);v.enable=false;s.onStateChange(new int[]{en});s.draw(c);eq(c.r,6);
            s.setAlpha(50);s.draw(c);ok(c.alpha==50);
        }
        Class<?> mg=Class.forName("e.e.a.VideoMiniPlayer$Gestures");
        java.lang.reflect.Method show=mg.getDeclaredMethod("revealChrome308",View.class),clear=mg.getDeclaredMethod("clearReveal308",View.class);
        show.setAccessible(true);clear.setAccessible(true);
        View chrome=new View();show.invoke(null,chrome);
        android.view.animation.AlphaAnimation own=(android.view.animation.AlphaAnimation)chrome.animation;
        eq(own.from,.84f);eq(own.to,1);eq(own.duration,160);ok(chrome.tag==own);
        show.invoke(null,chrome);ok(chrome.animation==own);
        clear.invoke(null,chrome);ok(chrome.animation==null&&chrome.tag==null);
        chrome.low=true;show.invoke(null,chrome);ok(chrome.animation==null);chrome.low=false;
        chrome.animation=new android.view.animation.Animation();show.invoke(null,chrome);ok(chrome.tag==null);clear.invoke(null,chrome);ok(chrome.animation!=null);
        chrome.animation.ended=true;chrome.duration=80;show.invoke(null,chrome);eq(chrome.animation.duration,80);
        android.view.animation.Animation unrelated=new android.view.animation.Animation();chrome.animation=unrelated;
        clear.invoke(null,chrome);ok(chrome.animation==unrelated&&chrome.tag==null);
        System.out.println("compiled player-motion DEX: "+count+" assertions passed");
    }
}
