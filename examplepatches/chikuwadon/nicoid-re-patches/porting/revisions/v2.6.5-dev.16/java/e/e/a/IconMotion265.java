package e.e.a;

import android.animation.ValueAnimator;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Animatable;
import android.os.Build;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.SparseArray;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.IdentityHashMap;

/** Shared finite glyph motion. All state, IO and click decisions stay in existing owners. */
public final class IconMotion265 extends Drawable implements Drawable.Callback {
    public static final int PRESS=0, STATE=1, SUCCESS=2, OPEN=3, CLOSE=4;
    public static final int CACHE=1,SPEED=2,BACKGROUND=3,POPUP=4,MYLIST=5,WATCHLATER=6,PLAYLIST=7,SHARE=8,COPY=9,EXTERNAL=10,SAVE=11,SEND=12,SAVE_ARROW=14,QUALITY=15,CAST=16,AMBIENT=17,COMMENTS=18,LOOP=19,FULLSCREEN=20,COMMAND=22,VOLUME=23,MUTE=24,LIKE=25,FOLLOW=26,PREVIOUS=27,NEXT=28,INFO=29,CLOSE_ICON=30,SEEK_BACK=31,SEEK_NEXT=32,TAG=33;
    // The values hold only weak owner/drawable references. No View is retained by the map.
    private static final WeakHashMap<View,SparseArray<Track>> owners=new WeakHashMap<>();
    private static final WeakHashMap<View,Integer> mainRole=new WeakHashMap<>();
    private static final View.OnAttachStateChangeListener ATTACH=new View.OnAttachStateChangeListener(){
        public void onViewAttachedToWindow(View v){MenuOutcome265.commandReattach(v);}
        public void onViewDetachedFromWindow(View v){stop(v);}
    };
    private final Track track;
    private Drawable base;
    private int ownedAlpha=-1; private boolean filterSet,tintSet,modeSet;
    private ColorFilter filter; private ColorStateList tint; private PorterDuff.Mode tintMode;
    private Paint check;private IdentityHashMap<Runnable,Runnable> scheduled;
    private IconMotion265(Track track,Drawable glyph){this.track=track;replace(glyph,true);}
    private static Track track(View v,int role,boolean make){
        if(v==null||role<1||role>TAG)return null;
        SparseArray<Track> per=owners.get(v);
        if(per==null){if(!make)return null;per=new SparseArray<>(2);owners.put(v,per);v.addOnAttachStateChangeListener(ATTACH);}
        Track t=per.get(role);if(t==null&&make){t=new Track(v,role);per.put(role,t);}return t;
    }
    public static Drawable wrap(View owner,Drawable glyph,int role){
        if(owner==null||glyph==null||glyph instanceof Animatable)return glyph;
        if(glyph instanceof IconMotion265){IconMotion265 old=(IconMotion265)glyph;
            if(old.track.owner.get()==owner&&old.track.role==role)return old;
            // Do not move a live Drawable between two distinct Views.
            Drawable.ConstantState cs=old.base.getConstantState();if(cs==null)return glyph;glyph=cs.newDrawable();
        }
        if(role!=SAVE_ARROW){Integer previousRole=mainRole.put(owner,role);
            if(previousRole!=null&&previousRole!=role){SparseArray<Track> per=owners.get(owner);if(per!=null){Track stale=per.get(previousRole);if(stale!=null){stale.stop();stale.stopDelegate();per.remove(previousRole);}Track aux=per.get(SAVE_ARROW);if(aux!=null){aux.stop();aux.stopDelegate();per.remove(SAVE_ARROW);}}}}
        Track t=track(owner,role,true);if(t==null)return glyph;IconMotion265 previous=t.wrapper==null?null:t.wrapper.get();
        if(previous!=null){previous.replace(glyph,false);return previous;}
        IconMotion265 now=new IconMotion265(t,glyph);t.wrapper=new WeakReference<>(now);return now;
    }
    private void replace(Drawable glyph,boolean initial){
        if(base==glyph)return;
        if(base!=null){base.setVisible(false,false);if(base instanceof Animatable)((Animatable)base).stop();base.setCallback(null);}
        clearScheduled();
        Rect r=initial?glyph.getBounds():getBounds();
        int l=r.left,t=r.top,rr=r.right,b=r.bottom;
        base=glyph;base.setCallback(this);
        if(initial){setBounds(l,t,rr,b);setLevel(glyph.getLevel());setState(glyph.getState());}
        else {base.setBounds(l,t,rr,b);base.setLevel(getLevel());base.setState(getState());}
        if(ownedAlpha>=0)base.setAlpha(ownedAlpha);if(filterSet)base.setColorFilter(filter);
        if(tintSet&&Build.VERSION.SDK_INT>=21)base.setTintList(tint);if(modeSet&&Build.VERSION.SDK_INT>=21)base.setTintMode(tintMode);
        if(Build.VERSION.SDK_INT>=23)base.setLayoutDirection(getLayoutDirection());
        base.setVisible(isVisible(),false);invalidateSelf();
    }
    static int boundRole(View v){Integer role=mainRole.get(v);return role==null?0:role;}
    public static void pressed(View owner,int role,boolean down){Track t=track(owner,role,true);if(t==null)return;boolean next=down&&owner.isEnabled();if(next&&!t.pressed)t.start(PRESS,t.pressDirection());t.pressed=next;}
    public static void acceptedSend(View owner){if(owner!=null&&owner.isEnabled()){Track t=track(owner,SEND,true);if(t!=null)t.start(OPEN,1);}}
    public static void pulse(View owner,int role,int event){Track t=track(owner,role,true);if(t!=null)t.start(event,1);}
    public static void state(View owner,int role,int value){Track t=track(owner,role,true);if(t==null)return;
        if(!t.hasState){t.hasState=true;t.state=value;t.from=value;return;}
        int old=t.state;if(old==value)return;
        t.from=t.active&&t.event==STATE?t.from+(old-t.from)*t.frame:old;
        t.state=value;t.start(STATE,value>old?1:-1);
    }
    public static void baseline(View owner,int role,int value){Track t=track(owner,role,true);if(t==null)return;
        t.stop();t.hasState=true;t.state=value;t.from=value;
    }
    public static float fraction(View owner,int role,int actual){Track t=track(owner,role,false);
        if(t==null||!t.hasState||t.state!=actual||!t.active||t.event!=STATE)return actual;
        return t.from+(t.state-t.from)*t.frame;
    }
    public static float motionFrame(View owner,int role){Track t=track(owner,role,false);return t==null||!t.active?1f:t.frame;}
    public static int direction(View owner,int role){Track t=track(owner,role,false);return t==null?1:t.direction;}
    public static float emphasis(View owner,int role){Track t=track(owner,role,false);if(t==null||!t.active)return 1f;
        return 1f+.10f*4*t.frame*(1-t.frame);
    }
    /** Real menu owners update selected/confirmed text themselves; debounce no-op refreshes. */
    public static void menuState(TextView v,int role){
        Track t=track(v,role,true);if(t==null)return;
        if(role==AMBIENT||role==COMMENTS||role==LOOP||role==CAST){state(v,role,v.isSelected()?1:0);return;}
        if(role==SPEED||role==QUALITY){CharSequence text=v.getText();if(t.text==null){t.text=text==null?"":text.toString();return;}
            if(!TextUtils.equals(t.text,text)){t.text=text==null?"":text.toString();t.start(STATE,1);}}
    }
    public static void stop(View owner){SparseArray<Track> per=owners.get(owner);if(per==null)return;
        for(int i=0;i<per.size();i++){Track t=per.valueAt(i);t.stop();t.stopDelegate();t.hasState=t.role==COMMAND;t.state=0;t.from=0;t.text=null;t.pressed=false;}
    }
    public static int begin(Canvas c,View owner,int role,float cx,float cy,float size){
        Track t=track(owner,role,false);if(t==null)return -1;
        return transform(c,t,cx,cy,size);
    }
    public static void end(Canvas c,int saved){if(saved>=0)c.restoreToCount(saved);}
    static long length(int role,int event){
        if(role==TAG||event==PRESS)return 105;
        if(event==SUCCESS)return 270;
        switch(role){
            case LOOP:return 340;case AMBIENT:case COMMENTS:case CAST:return 265;
            case LIKE:case FOLLOW:return 300;
            case QUALITY:case VOLUME:case MUTE:return 205;
            case SEND:case COMMAND:return 240;
            default:return 225;
        }
    }
    static int transform(Canvas c,Track t,float x,float y,float size){
        if(t.role==COMMAND&&t.hasState){
            float z=t.active?t.from+(t.state-t.from)*t.frame:t.state;if(z==0)return -1;
            int save=c.save();c.rotate(180*z,x,y);return save;
        }
        if(!t.active)return -1;
        float f=t.frame,u=4*f*(1-f),d=t.direction,dx=0,dy=0,sx=1,sy=1,r=0;
        switch(t.role){
            case SPEED:r=12*d*u;sx=1+.035f*u;break;
            case QUALITY:sx=1+.085f*u;sy=1-.075f*u;break;
            case CAST:sx=1+.12f*u;sy=1+.06f*u;break;
            case AMBIENT:sx=1+.14f*d*u;sy=1-.065f*u;break;
            case COMMENTS:sx=1+.12f*u;sy=1-.12f*u;break;
            case LOOP:r=34*d*u;break;
            case FULLSCREEN:sx=1+.12f*d*u;sy=1-.055f*u;break;
            case BACKGROUND:sx=1+.10f*u;sy=1-.09f*u;break;
            case POPUP:dx=size*.085f*d*u;dy=size*.085f*d*u;sx=sy=1-.15f*u;break;
            case CACHE:dy=size*.12f*u;break;
            case SAVE:dy=size*.08f*u;sy=1-.09f*u;break;
            case SAVE_ARROW:dx=size*.13f*u;break;
            case MYLIST:sx=1+.08f*u;sy=1+.13f*u;break;
            case WATCHLATER:r=35*u;break;
            case PLAYLIST:dx=size*.10f*u;sx=1+.08f*u;break;
            case SHARE:sx=1+.13f*u;sy=1-.065f*u;break;
            case COPY:dx=size*.07f*u;dy=-size*.06f*u;break;
            case EXTERNAL:case SEND:dx=size*.11f*u;dy=-size*.11f*u;break;
            case VOLUME:sx=1+.12f*d*u;break;case MUTE:sx=1-.10f*u;break;
            case LIKE:sx=1+.16f*u;sy=1+.12f*u;break;
            case FOLLOW:sx=1+.10f*u;sy=1-.08f*u;break;
            case PREVIOUS:case SEEK_BACK:dx=-size*.12f*u;break;
            case NEXT:case SEEK_NEXT:dx=size*.12f*u;break;
            case CLOSE_ICON:r=14*u;break;
            default:sx=sy=1+.08f*u;break;
        }
        if(t.event==PRESS){dx*=.55f;dy*=.55f;r*=.55f;sx=1+(sx-1)*.6f;sy=1+(sy-1)*.6f;}
        // Keep generic/transformed icons inside their fixed draw envelope.
        float cos=1,sin=0;if(r!=0){double radians=Math.toRadians(r);cos=(float)Math.abs(Math.cos(radians));sin=(float)Math.abs(Math.sin(radians));}
        if(size>0){float safe=Math.min(1,Math.min((1-2*Math.abs(dx)/size)/(cos*sx+sin*sy),(1-2*Math.abs(dy)/size)/(sin*sx+cos*sy)));sx*=safe;sy*=safe;}
        int save=c.save();c.translate(dx,dy);if(r!=0)c.rotate(r,x,y);if(sx!=1||sy!=1)c.scale(sx,sy,x,y);return save;
    }
    static final class Track implements ValueAnimator.AnimatorUpdateListener {
        final WeakReference<View> owner;final int role;final Rect visibleRect=new Rect();WeakReference<IconMotion265> wrapper;
        ValueAnimator animation;boolean active,pressed,hasState;int state,event,direction=1;float frame,from;int tone;String text;
        Track(View v,int role){owner=new WeakReference<>(v);this.role=role;if(role==COMMAND){hasState=true;state=0;}}
        int pressDirection(){return role==POPUP&&hasState&&state==1?-1:1;}
        void start(int event,int direction){
            View v=owner.get();if(v==null||(role==TAG&&event==SUCCESS))return;
            if(animation!=null&&animation.isStarted())animation.cancel();
            this.event=event;this.direction=direction;
            long ms=(v.isEnabled()||(event==SUCCESS&&role==SEND))&&ExpressiveMotion264.startEnabled(v)&&v.getGlobalVisibleRect(visibleRect)?length(role,event):0;
            if(ms<=0){active=false;frame=1;v.invalidate();return;}
            if(animation==null){animation=ValueAnimator.ofFloat(0,1);animation.addUpdateListener(this);animation.setInterpolator(ExpressiveMotion264.fastEffects());
                animation.addListener(new AnimatorListenerAdapter(){@Override public void onAnimationEnd(Animator a){active=false;frame=1;View current=owner.get();if(current!=null)current.invalidate();}});}
            if(event==SUCCESS)tone=UiDialogs.actionTextAccent(v.getContext());
            frame=0;active=true;animation.setDuration(ms);animation.start();
        }
        void stopDelegate(){IconMotion265 glyph=wrapper==null?null:wrapper.get();if(glyph!=null){glyph.clearScheduled();if(glyph.base instanceof Animatable)((Animatable)glyph.base).stop();}}
        void stop(){if(animation!=null&&animation.isStarted())animation.cancel();active=false;frame=1;View v=owner.get();if(v!=null)v.invalidate();}
        public void onAnimationUpdate(ValueAnimator a){View v=owner.get();
            if(v==null||(!v.isEnabled()&&!((event==SUCCESS||event==OPEN)&&role==SEND)&&!(event==PRESS&&(role==LIKE||role==FOLLOW)))||!ExpressiveMotion264.visible(v)||!v.getGlobalVisibleRect(visibleRect)){stop();return;}
            frame=Math.max(0,Math.min(1,a.getAnimatedFraction()));v.invalidate();}
    }
    @Override public void draw(Canvas c){if(base==null)return;Rect r=getBounds();
        int clip=c.save();c.clipRect(r.left,r.top,r.right,r.bottom);
        float size=Math.min(r.width(),r.height()),x=r.exactCenterX(),y=r.exactCenterY();
        boolean success=track.active&&track.event==SUCCESS&&checkRole(track.role)&&track.frame>=.22f&&track.frame<.82f;
        if(!success&&track.active&&MenuGlyphSegments265.draw(c,base,track.role,track.frame,track.direction,track.event)){c.restoreToCount(clip);return;}
        int saved=transform(c,track,x,y,size);
        if(track.active&&track.event==SUCCESS&&checkRole(track.role)&&track.frame>=.22f&&track.frame<.82f){
            if(check==null){check=new Paint(Paint.ANTI_ALIAS_FLAG);check.setStrokeCap(Paint.Cap.ROUND);check.setStrokeJoin(Paint.Join.ROUND);}
            check.setColor(track.tone);check.setAlpha(ownedAlpha>=0?ownedAlpha:base.getAlpha());check.setColorFilter(filterSet?filter:base.getColorFilter());
            check.setStrokeWidth(size*.095f);check.setStyle(Paint.Style.STROKE);
            c.drawLine(x-size*.27f,y,x-size*.07f,y+size*.20f,check);c.drawLine(x-size*.07f,y+size*.20f,x+size*.29f,y-size*.22f,check);
        }else base.draw(c);
        end(c,saved);c.restoreToCount(clip);
    }
    static boolean checkRole(int r){return r==CACHE||r==SAVE||r==MYLIST||r==WATCHLATER||r==PLAYLIST||r==COPY||r==SEND;}
    @Override protected void onBoundsChange(Rect b){if(base!=null)base.setBounds(b);}
    @Override public boolean isStateful(){return true;}
    @Override protected boolean onStateChange(int[] s){boolean enabled=false,down=false;
        for(int v:s){if(v==android.R.attr.state_enabled)enabled=true;if(v==android.R.attr.state_pressed)down=true;}
        boolean pressed=enabled&&down;if(pressed&&!track.pressed&&track.role!=COMMAND)track.start(PRESS,track.pressDirection());track.pressed=pressed;
        return base!=null&&base.setState(s);
    }
    @Override protected boolean onLevelChange(int level){return base!=null&&base.setLevel(level);}
    @Override public boolean onLayoutDirectionChanged(int direction){return Build.VERSION.SDK_INT>=23&&base!=null&&base.setLayoutDirection(direction);}
    @Override public int getIntrinsicWidth(){return base.getIntrinsicWidth();}
    @Override public int getIntrinsicHeight(){return base.getIntrinsicHeight();}
    @Override public int getOpacity(){return base.getOpacity();}
    @Override public void setAlpha(int alpha){ownedAlpha=alpha;if(base!=null)base.setAlpha(alpha);}
    @Override public int getAlpha(){return ownedAlpha>=0?ownedAlpha:base.getAlpha();}
    @Override public void setColorFilter(ColorFilter f){filterSet=true;filter=f;if(base!=null)base.setColorFilter(f);}
    @Override public ColorFilter getColorFilter(){return base.getColorFilter();}
    @Override public void setTint(int color){setTintList(ColorStateList.valueOf(color));}
    @Override public void setTintList(ColorStateList colors){tintSet=true;tint=colors;if(base!=null&&Build.VERSION.SDK_INT>=21)base.setTintList(colors);}
    @Override public void setTintMode(PorterDuff.Mode mode){modeSet=true;tintMode=mode;if(base!=null&&Build.VERSION.SDK_INT>=21)base.setTintMode(mode);}
    @Override public boolean setVisible(boolean visible,boolean restart){if(!visible){track.stop();track.stopDelegate();}return super.setVisible(visible,restart)|(base!=null&&base.setVisible(visible,restart));}
    @Override public void jumpToCurrentState(){track.stop();if(base!=null)base.jumpToCurrentState();}
    @Override public void invalidateDrawable(Drawable who){if(who==base)invalidateSelf();}
    private void clearScheduled(){if(scheduled!=null){for(Runnable r:scheduled.values())unscheduleSelf(r);scheduled.clear();}}
    @Override public void scheduleDrawable(Drawable who,Runnable what,long when){
        if(who!=base||what==null)return;if(scheduled==null)scheduled=new IdentityHashMap<>();
        Runnable old=scheduled.remove(what);if(old!=null)unscheduleSelf(old);
        Runnable task=()->{if(scheduled!=null)scheduled.remove(what);if(who==base)what.run();};
        scheduled.put(what,task);scheduleSelf(task,when);
    }
    @Override public void unscheduleDrawable(Drawable who,Runnable what){if(scheduled!=null){Runnable task=scheduled.remove(what);if(task!=null)unscheduleSelf(task);}}
}
