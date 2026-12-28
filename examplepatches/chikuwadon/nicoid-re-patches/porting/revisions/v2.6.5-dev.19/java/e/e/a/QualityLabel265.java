package e.e.a;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.text.Layout;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.CharacterStyle;
import android.text.style.UpdateAppearance;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

/**
 * Through-fade of the confirmed app-displayed numeric quality only. Native values, text,
 * content descriptions, compound drawables, layout, actions and playback requests are not
 * delayed or replaced. Old glyphs are transient non-accessible paint, not another TextView.
 */
public final class QualityLabel265 {
    private static final WeakHashMap<Button,Track> tracks=new WeakHashMap<>();
    private static Field fragmentId,popupId;
    private QualityLabel265(){}
    private static boolean main(){return Looper.myLooper()==Looper.getMainLooper();}
    private static String video(Object owner){
        if(owner==null)return null;
        try{
            Class<?> type=owner.getClass();String name=type.getName();Field field;
            if("com.sauzask.nicoid.NicoidVideoFragment".equals(name)){
                field=fragmentId;if(field==null||field.getDeclaringClass()!=type)fragmentId=field=type.getField("b0");
            }else if("com.sauzask.nicoid.NicoidPopupViewService".equals(name)){
                field=popupId;if(field==null||field.getDeclaringClass()!=type)popupId=field=type.getField("f");
            }else return null;
            Object value=field.get(owner);return value instanceof String?(String)value:null;
        }catch(ReflectiveOperationException|RuntimeException e){return null;}
    }
    private static boolean numeric(CharSequence text,int start){
        if(text==null||start<0)return false;
        int n=text.length()-start;if(n!=4&&n!=5)return false;
        for(int i=start;i<text.length()-1;i++)if(text.charAt(i)<'0'||text.charAt(i)>'9')return false;
        char p=text.charAt(text.length()-1);return p=='p'||p=='P';
    }
    private static int menuStart(String text,String title){
        if(text==null||title==null||!text.startsWith(title)||text.length()<=title.length()||text.charAt(title.length())!=' ')return -1;
        return title.length()+1;
    }
    private static Track track(Button button){
        Track t=tracks.get(button);
        if(t==null){t=new Track(button);tracks.put(button,t);button.addOnAttachStateChangeListener(t);}
        return t;
    }
    public static void menu(Button button,String text,Object owner,String title,boolean callable){
        if(!main()){button.setText(text);button.setContentDescription(text);return;}
        Track t=track(button);int start=menuStart(text,title);
        t.update(button,text,owner,start,callable&&numeric(text,start));
        if(!TextUtils.equals(button.getContentDescription(),text))button.setContentDescription(text);
    }
    public static void top(Button button,String text,Object owner,int role){
        if(role!=0||!"modern-quality".equals(button.getTag())||!main()){button.setText(text);return;}
        Track t=track(button);
        CharSequence description=button.getContentDescription();
        if(t.descriptionPrefix==null||!TextUtils.equals(description,t.lastDescription)){
            String base=description==null?"":description.toString();
            CharSequence prior=button.getText();
            if(numeric(prior,0)&&base.endsWith(" "+prior))base=base.substring(0,base.length()-prior.length()-1);
            t.descriptionPrefix=base;
        }
        t.update(button,text,owner,0,numeric(text,0));
        // Preserve the existing localized description prefix; current value is immediately
        // available to TalkBack instead of relying on invisible old overlay glyphs.
        String current=t.descriptionPrefix.length()==0?text:t.descriptionPrefix+" "+text;
        if(!TextUtils.equals(description,current))button.setContentDescription(current);
        t.lastDescription=current;
    }
    public static void popup(Button button,String text,Object owner){
        if(!main()){button.setText(text);return;}
        track(button).update(button,text,owner,0,numeric(text,0));
        // ModernEnhancements keeps its existing independent "quality: ..." description.
    }
    /** Called solely on the original generation-checked native rollback branches. */
    public static void failed(Object owner){
        if(!main()||owner==null)return;
        for(Track t:tracks.values())if(t.owner!=null&&t.owner.get()==owner){t.finish();t.suppress=true;}
    }
    private static float ease(float f){f=Math.max(0,Math.min(1,f));return f*f*(3-2*f);}
    private static int availableWidth(Button b,Layout l){
        return Math.min(l.getWidth(),b.getWidth()-b.getCompoundPaddingLeft()-b.getCompoundPaddingRight());
    }
    private static Layout layout(Button b,String text,int start,FadeSpan span){
        if(b.getScrollX()!=0||b.getScrollY()!=0)return null;
        Layout l=b.getLayout();if(l==null||l.getLineCount()!=1||l.getEllipsisCount(0)!=0||l.getParagraphDirection(0)!=1)return null;
        CharSequence actual=l.getText();
        if(actual==null||actual.length()!=text.length()||!numeric(actual,start))return null;
        // All-caps p/P is the only allowed display transformation in the numeric suffix.
        for(int i=start;i<text.length()-1;i++)if(actual.charAt(i)!=text.charAt(i)||l.isRtlCharAt(i))return null;
        if(l.isRtlCharAt(text.length()-1))return null;
        if(span!=null&&(!(actual instanceof Spanned)||((Spanned)actual).getSpanStart(span)!=start||((Spanned)actual).getSpanEnd(span)!=actual.length()))return null;
        float a=l.getPrimaryHorizontal(start),z=l.getPrimaryHorizontal(actual.length());
        int limit=availableWidth(b,l);return limit>0&&a>=0&&z>a&&z<=limit+.5f?l:null;
    }
    private static int scaledAlpha(int color,float opacity){return (Math.round((color>>>24)*opacity)<<24)|(color&0xffffff);}
    private static final class FadeSpan extends CharacterStyle implements UpdateAppearance{
        float opacity;
        final float radius,dx,dy;final int shadow;
        FadeSpan(Button b){radius=b.getShadowRadius();dx=b.getShadowDx();dy=b.getShadowDy();shadow=b.getShadowColor();}
        @Override public void updateDrawState(TextPaint p){
            if(opacity>=1)return;
            p.setAlpha(Math.round(p.getAlpha()*opacity));
            // Paint shadow color is independent of glyph alpha on some Android renderers.
            // Never leave a second shadow glyph while its actual text is invisible.
            if(radius>0){if(opacity<=0)p.clearShadowLayer();else p.setShadowLayer(radius,dx,dy,scaledAlpha(shadow,opacity));}
        }
    }
    private static final class Snapshot {
        String old;final TextPaint paint;final int alpha,width,height,color,left,right,top,shadow;final float size,radius,dx,dy;
        final Typeface typeface;final float oldWidth;
        Snapshot(Button b,Layout l,int start){
            CharSequence x=l.getText();old=x.subSequence(start,x.length()).toString();
            paint=new TextPaint(b.getPaint());color=b.getCurrentTextColor();paint.setColor(color);alpha=paint.getAlpha();
            width=b.getWidth();height=b.getHeight();left=b.getCompoundPaddingLeft();right=b.getCompoundPaddingRight();top=b.getTotalPaddingTop();
            size=paint.getTextSize();typeface=paint.getTypeface();oldWidth=paint.measureText(old);
            radius=b.getShadowRadius();dx=b.getShadowDx();dy=b.getShadowDy();shadow=b.getShadowColor();
        }
        boolean sameMetrics(Button b){return width==b.getWidth()&&height==b.getHeight()&&
                left==b.getCompoundPaddingLeft()&&right==b.getCompoundPaddingRight()&&top==b.getTotalPaddingTop()&&color==b.getCurrentTextColor()&&
                size==b.getTextSize()&&typeface==b.getTypeface()&&radius==b.getShadowRadius()&&dx==b.getShadowDx()&&dy==b.getShadowDy()&&shadow==b.getShadowColor();}
    }
    private static final class Track extends AnimatorListenerAdapter implements ValueAnimator.AnimatorUpdateListener,View.OnAttachStateChangeListener, AccessibilityManager.TouchExplorationStateChangeListener {
        final WeakReference<Button> button;final Rect visible=new Rect();
        WeakReference<Object> owner;String video,current,descriptionPrefix,lastDescription;
        int start;boolean confirmed,suppress,active,finishing;
        FadeSpan span;Snapshot old;OldPaint overlay;ValueAnimator animator;
        float oldAlpha;AccessibilityManager accessibility;
        Track(Button button){this.button=new WeakReference<>(button);}
        void update(Button b,String next,Object source,int offset,boolean value){
            String id=QualityLabel265.video(source);
            boolean same=owner!=null&&owner.get()==source&&id!=null&&id.length()>0&&id.equals(video);
            boolean changed=!TextUtils.equals(b.getText(),next),blocked=suppress;
            suppress=false;
            if(!changed&&same&&value&&!blocked){return;}
            boolean eligible=changed&&same&&confirmed&&value&&!blocked&&!active&&b.isAttachedToWindow()&&b.isEnabled()&&
                    TextUtils.equals(b.getText(),current)&&start==offset&&current!=null&&current.regionMatches(0,next,0,offset)&&ExpressiveMotion264.startEnabled(b)&&b.getGlobalVisibleRect(visible);
            Snapshot snapshot=null;
            if(eligible)try{
                Layout l=layout(b,current,start,null);
                if(l!=null&&b.getWidth()>0&&b.getHeight()>0)snapshot=new Snapshot(b,l,start);
            }catch(RuntimeException ignored){snapshot=null;}
            finish();
            owner=new WeakReference<>(source);video=id;current=next;start=offset;confirmed=value&&id!=null&&id.length()>0;
            if(!changed)return;
            if(snapshot==null){b.setText(next);return;}
            // This is the actual new string and its accessibility-visible text, not old/new
            // duplicate Views. CharacterStyle only affects paint, never glyph metrics.
            FadeSpan fade=new FadeSpan(b);
            SpannableString text=new SpannableString(next);
            text.setSpan(fade,offset,next.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            try{
                b.setText(text);
                // Fail immediately if the installed or transformed text drops the span.
                CharSequence transformed=b.getTransformationMethod()==null?b.getText():b.getTransformationMethod().getTransformation(b.getText(),b);
                if(!(transformed instanceof Spanned)||((Spanned)transformed).getSpanStart(fade)!=offset||
                        ((Spanned)transformed).getSpanEnd(fade)!=transformed.length()){
                    fade.opacity=1;b.invalidate();return;
                }
            }catch(RuntimeException e){fade.opacity=1;b.setText(next);return;}
            span=fade;old=snapshot;oldAlpha=1;active=true;
            OldPaint layer=new OldPaint(this);overlay=layer;layer.setBounds(0,0,snapshot.width,snapshot.height);
            try{
                b.getOverlay().add(layer);
                Object manager=b.getContext().getSystemService("accessibility");
                if(manager instanceof AccessibilityManager){
                    accessibility=(AccessibilityManager)manager;
                    if(accessibility.isTouchExplorationEnabled()||!accessibility.addTouchExplorationStateChangeListener(this)){finish();return;}
                }
                if(animator==null){animator=ValueAnimator.ofFloat(0,1);animator.setInterpolator(null);animator.addListener(this);animator.addUpdateListener(this);}
                animator.setDuration(210);animator.start();
            }catch(RuntimeException e){finish();}
        }
        boolean valid(Button b){
            return active&&b!=null&&b.isAttachedToWindow()&&b.isEnabled()&&ExpressiveMotion264.visible(b)&&
                    ExpressiveMotion264.systemEnabled()&&b.getGlobalVisibleRect(visible)&&owner!=null&&
                    video!=null&&video.equals(QualityLabel265.video(owner.get()))&&TextUtils.equals(b.getText(),current)&&
                    (old==null||old.sameMetrics(b));
        }
        @Override public void onAnimationUpdate(ValueAnimator a){
            Button b=button.get();if(!valid(b)){finish();return;}
            float f=a.getAnimatedFraction();
            // Fade old suffix out in 71 ms, then fade current suffix in 139 ms.
            oldAlpha=1-ease(f/.34f);span.opacity=ease((f-.34f)/.66f);
            if(oldAlpha<=0&&old!=null){old.old=null;}
            b.invalidate();if(overlay!=null)overlay.invalidateSelf();
        }
        @Override public void onAnimationEnd(Animator a){finish();}
        void finish(){
            if(finishing)return;finishing=true;active=false;
            FadeSpan fade=span;span=null;if(fade!=null)fade.opacity=1;
            AccessibilityManager manager=accessibility;accessibility=null;
            if(manager!=null)try{manager.removeTouchExplorationStateChangeListener(this);}catch(RuntimeException ignored){}
            OldPaint layer=overlay;overlay=null;old=null;oldAlpha=0;
            if(animator!=null&&animator.isStarted())animator.cancel();
            Button b=button.get();if(b!=null){
                if(layer!=null)b.getOverlay().remove(layer);
                CharSequence text=b.getText();if(fade!=null&&text instanceof Spannable&&((Spannable)text).getSpanStart(fade)>=0)((Spannable)text).removeSpan(fade);
                if(layer!=null)b.invalidate();
            }
            finishing=false;
        }
        void abortFromDraw(){
            // Do not mutate the overlay's drawable collection from inside its iteration.
            active=false;if(span!=null)span.opacity=1;old=null;oldAlpha=0;
            Button b=button.get();OldPaint layer=overlay;
            if(b!=null){b.invalidate();b.post(()->{if(overlay==layer)finish();});}
        }
        @Override public void onTouchExplorationStateChanged(boolean enabled){
            if(!enabled)return;
            if(main()){finish();return;}
            Button b=button.get();OldPaint layer=overlay;
            if(b!=null)b.post(()->{if(overlay==layer)finish();});
        }
        @Override public void onViewAttachedToWindow(View v){finish();confirmed=false;owner=null;video=null;current=null;suppress=false;}
        @Override public void onViewDetachedFromWindow(View v){finish();confirmed=false;owner=null;video=null;current=null;suppress=false;}
    }
    private static final class OldPaint extends Drawable {
        final Track t;OldPaint(Track t){this.t=t;}
        @Override public void draw(Canvas canvas){
            Button b=t.button.get();Snapshot old=t.old;
            if(!t.active||b==null)return;
            if(!t.valid(b)){t.abortFromDraw();return;}
            // Verify even during fade-in that the platform propagated the non-metric span
            // through its transformation method. Otherwise settle immediately, not double text.
            Layout l=layout(b,t.current,t.start,t.span);
            if(l==null){t.abortFromDraw();return;}
            if(old==null||old.old==null||t.oldAlpha<=0)return;
            float a=l.getPrimaryHorizontal(t.start),z=l.getPrimaryHorizontal(l.getText().length());
            float x=t.start==0?(a+z-old.oldWidth)*.5f:a;
            if(x<0||x+old.oldWidth>availableWidth(b,l)+.5f){t.abortFromDraw();return;}
            old.paint.setAlpha(Math.round(old.alpha*t.oldAlpha));
            if(old.radius>0)old.paint.setShadowLayer(old.radius,old.dx,old.dy,scaledAlpha(old.shadow,t.oldAlpha));
            canvas.drawText(old.old,b.getCompoundPaddingLeft()+x,b.getTotalPaddingTop()+l.getLineBaseline(0),old.paint);
        }
        @Override public void setAlpha(int alpha){}
        @Override public void setColorFilter(ColorFilter filter){}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
