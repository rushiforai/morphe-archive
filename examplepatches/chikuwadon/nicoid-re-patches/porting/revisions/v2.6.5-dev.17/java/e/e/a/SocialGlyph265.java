package e.e.a;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Uses only the shared finite IconMotion265 clock; the button retains its original bounds. */
final class SocialGlyph265 {
    static final int LIKE = 25, FOLLOW = 26;
    private SocialGlyph265() {}
    private static float mix(float a,float b,float t){return a+(b-a)*t;}
    private static int color(int a,int b,float t) {
        return (Math.round(mix((a>>>24)&255,(b>>>24)&255,t))<<24)
                |(Math.round(mix((a>>>16)&255,(b>>>16)&255,t))<<16)
                |(Math.round(mix((a>>>8)&255,(b>>>8)&255,t))<<8)
                | Math.round(mix(a&255,b&255,t));
    }
    private static float fraction(View v,int role,boolean state){
        return v==null?(state?1f:0f): Math.max(0f,Math.min(1f,IconMotion265.fraction(v,role,state?1:0)));
    }
    static void heart(View v,Context ctx,Canvas c,Paint p,Path path,boolean liked,int units,boolean dim) {
        float f=fraction(v,LIKE,liked), center=units*.5f;
        int a=dim&&v!=null&&!v.isEnabled()?130:255;
        float e=v==null?1f:IconMotion265.emphasis(v,LIKE);
        // The stock 24-unit heart nearly fills its original slot; bound the
        // new larger overshoot using the real path plus 1.6-unit stroke.
        // The 48-unit detail glyph retains its full shared scale.
        if(units==24)e=Math.min(e,1.16f);
        int tint=color(PanelUi.ink(ctx),UiDialogs.accent(ctx),f);
        c.save();c.scale(e,e,center,center);
        p.setColor(tint);p.setStrokeWidth(units==48?1.5f:1.6f);
        if(f>0f){p.setStyle(Paint.Style.FILL);p.setAlpha(Math.round(a*f));c.drawPath(path,p);}
        if(f<1f){p.setStyle(Paint.Style.STROKE);p.setAlpha(Math.round(a*(1f-f)));c.drawPath(path,p);}
        c.restore();
    }
    static void detailHeart(View v,Canvas c,Paint p,Path path,boolean state) {
        float s=Math.min(v.getWidth(),v.getHeight())/48f;
        if(s<=0f)return;
        c.save();c.translate((v.getWidth()-48*s)*.5f,(v.getHeight()-48*s)*.5f);c.scale(s,s);
        heart(v,v.getContext(),c,p,path,state,48,true);c.restore();
    }
    static void follow(View v,Canvas c,Paint p,boolean state,boolean shortStyle) {
        float s=Math.min(v.getWidth(),v.getHeight())/64f;
        if(s<=0f)return;
        float f=fraction(v,FOLLOW,state), e=IconMotion265.emphasis(v,FOLLOW);
        Context ctx=v.getContext();
        p.setColor(color(Revision196.followTint(ctx,false,shortStyle),Revision196.followTint(ctx,true,shortStyle),f));
        p.setAlpha(v.isEnabled()?255:130);p.setStrokeWidth(2f);p.setStrokeCap(Paint.Cap.ROUND);p.setStyle(Paint.Style.STROKE);
        c.save();c.translate((v.getWidth()-48*s)*.5f,(v.getHeight()-48*s)*.5f);c.scale(s,s);
        c.scale(e,e,24,24);
        c.drawCircle(20,15,5,p);c.drawArc(10,23,30,39,180,180,false,p);
        c.drawLine(32,mix(26,27,f),mix(40,35,f),mix(26,30,f),p);
        c.drawLine(mix(36,35,f),mix(22,30,f),mix(36,41,f),mix(30,23,f),p);
        c.restore();
    }
}
