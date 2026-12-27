package e.e.a;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.graphics.drawable.LayerDrawable;

/** A transient drawing clock only: never owns playback, positions, input callbacks or a Surface. */
final class PlayerMotion308 extends ValueAnimator implements ValueAnimator.AnimatorUpdateListener {
    private Drawable target;
    private float from, goal;
    float value;
    private Path path;
    PlayerMotion308(Drawable d, float initial) {
        target=d; from=goal=value=initial;
        setFloatValues(0f,1f);
        setInterpolator(ExpressiveMotion264.fastEffects());
        setDuration(185);
        addUpdateListener(this);
    }
    static float mix(float a,float b,float t){return a+(b-a)*t;}
    void settle(float f){
        if(isStarted())cancel();
        from=goal=value=f;
        target.invalidateSelf();
    }
    void to(float f, boolean animate){
        if(!animate){settle(f);return;}
        if(f==goal)return;
        if(isStarted())cancel();
        from=value;goal=f;
        if(from!=goal)start();
    }
    @Override public void onAnimationUpdate(ValueAnimator a){
        Drawable.Callback cb=target.getCallback();
        // A stock Button owns the glyph through ControlRipple; ImageView/SeekBar own it directly.
        if(cb instanceof Drawable)cb=((Drawable)cb).getCallback();
        if(!(cb instanceof View)||!target.isVisible()||!ExpressiveMotion264.enabled((View)cb)){
            settle(goal);return;
        }
        value=mix(from,goal,a.getAnimatedFraction());
        target.invalidateSelf();
    }
    static boolean glyph(String s){return "play".equals(s)||"pause".equals(s);}
    // Called immediately after setImageDrawable. Android's drawable callback is weak.
    static void bind(View v,Drawable old,PlayerIcons.Icon fresh){
        if(!glyph(fresh.name))return;
        if(old instanceof LayerDrawable){
            LayerDrawable layers=(LayerDrawable)old;
            old=layers.getNumberOfLayers()==0?null:layers.getDrawable(0);
        }
        if(!(old instanceof PlayerIcons.Icon))return;
        PlayerIcons.Icon prior=(PlayerIcons.Icon)old;
        if(!glyph(prior.name))return;
        float start="pause".equals(prior.name)?1:0, goal="pause".equals(fresh.name)?1:0;
        PlayerMotion308 m=prior.motion308;
        if(m==null&&start==goal)return; // initial, poll/rebind, normal backgrounds
        if(m!=null){prior.motion308=null;m.target=fresh;fresh.motion308=m;}
        if(!ExpressiveMotion264.startEnabled(v)){
            if(m!=null)m.settle(goal);
            return;
        }
        if(m==null){m=new PlayerMotion308(fresh,start);fresh.motion308=m;}
        m.to(goal,true);
    }
    // During transitions only. Exact endpoints keep the original play triangle/pause bars and ink.
    boolean glyphFrame(Canvas canvas,Paint p,int ink,int alpha){
        final float t=value;
        if(t==goal)return false;
        if(path==null)path=new Path();
        path.rewind();
        float x=13-3*t,y=7.5f-4.5f*t;
        path.moveTo(6,3);path.lineTo(x,y);path.lineTo(x,24-y);path.lineTo(6,21);path.close();
        x=13+t;
        path.moveTo(x,y);path.lineTo(20-2*t,12-9*t);path.lineTo(20-2*t,12+9*t);
        path.lineTo(x,24-y);path.close();
        if(t==0){path.rewind();path.moveTo(6,3);path.lineTo(20,12);path.lineTo(6,21);path.close();}
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.42f);p.setColor(0xaa000000);
        p.setAlpha((170*alpha+127)/255);canvas.drawPath(path,p);
        p.setColor(ink);p.setAlpha(alpha);p.setStyle(Paint.Style.FILL);canvas.drawPath(path,p);
        return true;
    }
}
