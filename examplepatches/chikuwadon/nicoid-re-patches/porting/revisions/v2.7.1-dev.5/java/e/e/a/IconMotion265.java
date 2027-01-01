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
    // TAG remains the neutral fallback; a press never implies that an action succeeded.
    public static final int SEARCH=34,OVERFLOW=35,SORT=36,EXPAND=37,SELECT=38,BOOKMARK=39,ADD=40,REMOVE=41,DELETE=42;
    // The values hold only weak owner/drawable references. No View is retained by the map.
    private static final WeakHashMap<View,SparseArray<Track>> owners=new WeakHashMap<>();
    private static final WeakHashMap<View,Integer> mainRole=new WeakHashMap<>();
    private static final View.OnAttachStateChangeListener ATTACH=new View.OnAttachStateChangeListener(){
        public void onViewAttachedToWindow(View v){MenuOutcome265.commandReattach(v);}
        public void onViewDetachedFromWindow(View v){stop(v);}
    };
    private Track track;
    private boolean genericBinding;
    private Drawable base;
    private int ownedAlpha=-1; private boolean filterSet,tintSet,modeSet;
    private ColorFilter filter; private ColorStateList tint; private PorterDuff.Mode tintMode;
    private Paint check;private IdentityHashMap<Runnable,Runnable> scheduled;
    private IconMotion265(Track track,Drawable glyph){this.track=track;replace(glyph,true);}
    private static Track track(View v,int role,boolean make){
        if(v==null||role<1||role>DELETE)return null;
        SparseArray<Track> per=owners.get(v);
        if(per==null){if(!make)return null;per=new SparseArray<>(2);owners.put(v,per);v.addOnAttachStateChangeListener(ATTACH);}
        Track t=per.get(role);if(t==null&&make){t=new Track(v,role);per.put(role,t);}return t;
    }
    public static Drawable wrap(View owner,Drawable glyph,int role){
        if(owner==null||glyph==null||glyph instanceof Animatable||role<1||role>DELETE)return glyph;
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
    /** Claim only an unowned glyph or one installed by this generic binder. A menu/tag/
     * player wrapper is never retargeted. Rebinding a recycled generic owner cancels
     * the old track without changing drawable callbacks or replacing the hit target. */
    boolean genericBoundTo(View v){return genericBinding&&track.owner.get()==v;}
    static IconMotion265 adopt(View owner,Drawable art,int role){
        if(owner==null||art==null||role<1||role>DELETE||art instanceof Animatable)return null;
        int current=boundRole(owner);Track before=track(owner,current,false);
        IconMotion265 prior=before==null||before.wrapper==null?null:before.wrapper.get();
        if(art instanceof IconMotion265){
            IconMotion265 self=(IconMotion265)art;
            if(self!=prior||!self.genericBinding)return null;
            if(current!=role){
                before.stop();before.stopDelegate();
                owners.get(owner).remove(current);mainRole.put(owner,role);
                self.track=track(owner,role,true);self.track.wrapper=new WeakReference<>(self);
                self.track.pressed=owner.isPressed();
            }
            return self;
        }
        if(before!=null && (prior==null||!prior.genericBinding))return null;
        // The owner assigned a new native image since its last binding. Never carry
        // its previous item's active animation or committed state into the new image.
        if(prior!=null&&prior.base!=art){before.stop();before.stopDelegate();before.hasState=false;before.pressed=false;}
        Drawable result=wrap(owner,art,role);
        if(!(result instanceof IconMotion265))return null;
        IconMotion265 wrapped=(IconMotion265)result;wrapped.genericBinding=true;return wrapped;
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
    public static void pressed(View owner,int role,boolean down){Track t=track(owner,role,down&&owner!=null&&owner.isEnabled());if(t==null)return;boolean next=down&&owner.isEnabled();if(next&&!t.pressed)t.start(PRESS,t.pressDirection(),t.general());t.pressed=next;}
    public static void acceptedSend(View owner){if(owner!=null&&owner.isEnabled()){Track t=track(owner,SEND,true);if(t!=null)t.start(OPEN,1);}}
    public static void pulse(View owner,int role,int event){Track t=track(owner,role,true);if(t!=null)t.start(event,1);
        // Keyboard/TalkBack dispatch reaches pulse without a Drawable press state. Animate
        // only the existing auxiliary chevron bound to the same actual SAVE row.
        if(role==SAVE&&event==PRESS&&boundRole(owner)==SAVE){Track aux=track(owner,SAVE_ARROW,false);if(aux!=null)aux.start(PRESS,1);}
    }
    public static void state(View owner,int role,int value){Track t=track(owner,role,true);if(t==null)return;
        if(!t.hasState){t.hasState=true;t.state=value;t.from=value;return;}
        int old=t.state;if(old==value)return;
        t.from=t.active&&t.event==STATE?t.from+(old-t.from)*ease(t.frame):old;
        t.state=value;t.start(STATE,value>old?1:-1);
    }
    public static void baseline(View owner,int role,int value){Track t=track(owner,role,true);if(t==null)return;
        t.stop();t.hasState=true;t.state=value;t.from=value;
    }
    public static float fraction(View owner,int role,int actual){Track t=track(owner,role,false);
        if(t==null||!t.hasState||t.state!=actual||!t.active||t.event!=STATE)return actual;
        return t.from+(t.state-t.from)*ease(t.frame);
    }
    public static float motionFrame(View owner,int role){Track t=track(owner,role,false);return t==null||!t.active?1f:t.frame;}
    public static int direction(View owner,int role){Track t=track(owner,role,false);return t==null?1:t.direction;}
    /** Raw clock and bounded paint-only profiles, shared by menu/native glyphs. */
    public static int motionEvent(View owner,int role){Track t=track(owner,role,false);return t==null||!t.active?-1:t.event;}
    public static float strength(View owner,int role){Track t=track(owner,role,false);return t==null?0:t.strength();}
    public static float displacement(View owner,int role){Track t=track(owner,role,false);return t==null?0:t.displacement();}
    public static float rotation(View owner,int role){Track t=track(owner,role,false);return t==null?0:t.rotation();}
    /** Same staggered Cast waves on menu and overlay; re-target from visible values. */
    public static float castWave(View owner,int role,int channel){
        Track t=track(owner,role,false);return t==null||role!=CAST?0:t.castWave(channel);
    }
    static float castWaveAt(float frame,int event,int channel){
        switch(channel){
            case 0:return gain(event)*wave(frame,0,.38f);
            case 1:return gain(event)*wave(frame,.16f,.48f);
            case 2:return gain(event)*wave(frame,0,.18f);
            default:return 0;
        }
    }
    static float ease(float f){f=Math.max(0,Math.min(1,f));return f*f*(3-2*f);}
    public static float wave(float f,float delay,float crest){
        if(f<=delay||f>=1)return 0;
        float x=(f-delay)/(1-delay);
        return x<=crest?ease(x/crest):1-ease((x-crest)/(1-crest));
    }
    /** Damped compression, visible overshoot, small rebound. Endpoints are exact rest. */
    static float profile(int role,float f){
        if(f<=0||f>=1)return 0;
        final float dip=.18f,peak=.44f,rebound=.73f;
        float compression=role==COMMENTS||role==POPUP||role==BACKGROUND?.65f:.60f;
        float back=role==COMMENTS||role==BACKGROUND?.25f:.18f;
        if(f<=dip)return -compression*ease(f/dip);
        if(f<=peak)return -compression+(1+compression)*ease((f-dip)/(peak-dip));
        if(f<=rebound)return 1-(1+back)*ease((f-peak)/(rebound-peak));
        return -back*(1-ease((f-rebound)/(1-rebound)));
    }
    /** The full-strength menu cadence is the reference. A short, clear initial
     * push and early bounce also make the smaller non-menu artwork readable.
     * Do not change the dedicated menu/overlay profile or state interpolation. */
    static float generalProfile(float f){
        if(f<=0||f>=1)return 0;
        final float dip=.14f,crest=.40f,rebound=.74f;
        if(f<=dip)return -.74f*ease(f/dip);
        if(f<=crest)return -.74f+1.74f*ease((f-dip)/(crest-dip));
        if(f<=rebound)return 1-1.25f*ease((f-crest)/(rebound-crest));
        return -.25f*(1-ease((f-rebound)/(1-rebound)));
    }
    static float gain(int event){return event==PRESS?.85f:1f;}
    static float loopMotion(float f,int event){return (event==PRESS?72f:96f)*wave(f,0,.45f)-10f*wave(f,.68f,.45f);}
    public static float emphasis(View owner,int role){return 1f+(role==LIKE?.25f:role==FOLLOW?.23f:.18f)*strength(owner,role);}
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
        return transform(c,t,cx,cy,size,1,1);
    }
    /** Native glyphs know their actual extent including stroke. Unknown drawables still
     * use a full-box envelope, so no transform can bleed beyond existing bounds. */
    public static int beginInset(Canvas c,View owner,int role,float cx,float cy,float size,float envelopeX,float envelopeY){
        Track t=track(owner,role,false);if(t==null)return -1;
        return transform(c,t,cx,cy,size,Math.max(.05f,Math.min(1,envelopeX)),Math.max(.05f,Math.min(1,envelopeY)));
    }
    public static void end(Canvas c,int saved){if(saved>=0)c.restoreToCount(saved);}
    static long length(int role,int event){
        if(role==TAG)return 180;
        if(event==SUCCESS)return 340;
        if(event==PRESS)switch(role){
            case LOOP:case AMBIENT:case COMMENTS:case CAST:return 310;
            case SPEED:case FULLSCREEN:case BACKGROUND:case POPUP:case QUALITY:return 285;
            case LIKE:case FOLLOW:return 300;
            default:return 250;
        }
        switch(role){
            case LOOP:return 430;case AMBIENT:return 410;case COMMENTS:case CAST:return 390;
            case LIKE:case FOLLOW:return 410;
            case SPEED:case QUALITY:return 370;
            case FULLSCREEN:case BACKGROUND:case POPUP:return 350;
            case VOLUME:case MUTE:return 320;
            case SEND:case COMMAND:return 330;
            default:return 320;
        }
    }
    static int transform(Canvas c,Track t,float x,float y,float size,float ex,float ey){
        if(t.role==COMMAND&&t.hasState){
            float z=t.active?t.from+(t.state-t.from)*ease(t.frame):t.state;if(z==0)return -1;
            int save=c.save();c.rotate(180*z,x,y);return save;
        }
        if(!t.active)return -1;
        float u=t.strength(),q=t.displacement(),dx=0,dy=0,sx=1,sy=1,r=0;
        switch(t.role){
            case SPEED:r=28*q;sx=1+.12f*u;break;
            case QUALITY:sx=1+.24f*u;sy=1+.20f*u;break;
            case CAST:sx=1+.22f*u;sy=1+.13f*u;break;
            case AMBIENT:sx=1+.26f*q;sy=1+.22f*q;break;
            case COMMENTS:sx=1+.28f*u;sy=1+.23f*u;break;
            case LOOP:r=t.rotation();break;
            case FULLSCREEN:sx=1+.26f*q;sy=1+.26f*q;break;
            case BACKGROUND:sx=1+.26f*u;sy=1+.22f*u;break;
            case POPUP:dx=size*.115f*q;dy=size*.115f*q;sx=sy=1+.23f*u;break;
            case CACHE:dy=size*.17f*u;break;
            case SAVE:dy=size*.14f*u;sy=1-.18f*u;break;
            case SAVE_ARROW:dx=size*.18f*u;break;
            case MYLIST:sx=1+.17f*u;sy=1-.19f*u;break;
            case WATCHLATER:r=62*u;break;
            case PLAYLIST:dx=size*.16f*u;sx=1+.14f*u;break;
            case SHARE:sx=1+.24f*u;sy=1-.17f*u;break;
            case COPY:dx=size*.12f*u;dy=-size*.09f*u;break;
            case EXTERNAL:case SEND:dx=size*.19f*u;dy=-size*.19f*u;break;
            case VOLUME:sx=1+.22f*q;sy=1+.12f*u;break;case MUTE:sx=1-.23f*u;break;
            case LIKE:sx=1+.28f*u;sy=1+.24f*u;break;
            case FOLLOW:sx=1+.24f*u;sy=1-.16f*u;break;
            case PREVIOUS:case SEEK_BACK:dx=-size*.17f*u;break;
            case NEXT:case SEEK_NEXT:dx=size*.17f*u;break;
            case CLOSE_ICON:r=27*u;break;
            case SEARCH:dx=size*.08f*u;dy=size*.06f*u;sx=sy=1+.14f*u;break;
            case OVERFLOW:sy=1+.25f*u;sx=1-.09f*u;break;
            case SORT:dx=size*.12f*u;sy=1+.12f*u;break;
            case EXPAND:dy=size*.13f*q;break;
            case SELECT:sx=1+.16f*q;sy=1-.16f*q;break;
            case BOOKMARK:case DELETE:dy=-size*.13f*u;break;
            case ADD:r=16*u;break;
            case REMOVE:sx=1+.20f*u;sy=1-.11f*u;break;
            default:sx=1+.20f*u;sy=1-.14f*u;break;
        }
        float cos=1,sin=0;if(r!=0){double radians=Math.toRadians(r);cos=(float)Math.abs(Math.cos(radians));sin=(float)Math.abs(Math.sin(radians));}
        if(size>0){float safe=Math.min(1,Math.min((1-2*Math.abs(dx)/size)/(cos*sx*ex+sin*sy*ey),(1-2*Math.abs(dy)/size)/(sin*sx*ex+cos*sy*ey)));sx*=safe;sy*=safe;}
        int save=c.save();c.translate(dx,dy);if(r!=0)c.rotate(r,x,y);if(sx!=1||sy!=1)c.scale(sx,sy,x,y);return save;
    }
    /** Unknown native art stays completely within its reserved drawable box.
     * The press compresses the glyph, then the crest moves it in its action's
     * direction. The clip is never expanded into the hit target or background. */
    private static int generalTransform(Canvas c,Track t,float x,float y,float size){
        if(!t.active||size<=0)return -1;
        float u=t.strength();if(u==0)return -1;
        float push=Math.max(0,-u),crest=Math.max(0,u);
        float sx=1-.43f*push,sy=sx,dx=0,dy=0,r=0;
        switch(t.role){
            case SEARCH:dx=size*.075f*u;dy=size*.04f*u;r=18*crest-8*push;break;
            case SORT:dx=size*.14f*u;sy*=1-.23f*crest;break;
            case EXPAND:dy=size*.15f*u;sy*=1-.24f*crest;break;
            case SELECT:sx*=1-.31f*crest;sy*=1-.09f*crest;break;
            case BOOKMARK:case DELETE:dy=-size*.16f*u;break;
            case ADD:case CLOSE_ICON:r=33*u;break;
            case REMOVE:sx*=1-.12f*crest;sy*=1-.30f*crest;break;
            case PREVIOUS:case SEEK_BACK:dx=-size*.16f*u;break;
            case NEXT:case SEEK_NEXT:dx=size*.16f*u;break;
            case SHARE:case COPY:case SEND:case EXTERNAL:dx=size*.12f*u;dy=-size*.12f*u;break;
            case LOOP:case WATCHLATER:r=48*u;break;
            case CACHE:case SAVE:dy=size*.16f*u;break;
            case LIKE:case FOLLOW:sy*=1-.27f*crest;r=10*u;break;
            case AMBIENT:case COMMENTS:case CAST:case FULLSCREEN:sx*=1-.27f*crest;break;
            default:sy*=1-.31f*crest;r=11*u;break;
        }
        // Use the safe extent on BOTH axes; no assumptions about transparent margins.
        float co=1,si=0;if(r!=0){double rad=Math.toRadians(r);co=(float)Math.abs(Math.cos(rad));si=(float)Math.abs(Math.sin(rad));}
        float safe=Math.min(1,Math.min((1-2*Math.abs(dx)/size)/(co*sx+si*sy),(1-2*Math.abs(dy)/size)/(si*sx+co*sy)));
        int saved=c.save();c.translate(dx,dy);if(r!=0)c.rotate(r,x,y);c.scale(sx*safe,sy*safe,x,y);return saved;
    }
    /** Native vertical overflow is a three-dot glyph. Reuse its tinted artwork
     * rather than draw a substitute; each band moves laterally and returns.
     * Only the explicit OVERFLOW role takes this path, not generic native art. */
    private boolean drawOverflow(Canvas c,Rect b,float u){
        if(track.role!=OVERFLOW||!genericBinding||b.isEmpty()||u==0)return false;
        float step=b.height()/3f,dx=b.width()/24f,mid=b.exactCenterX();
        for(int i=0;i<3;i++){
            float top=b.top+step*i,bottom=i==2?b.bottom:top+step;
            int sc=c.save();
            c.translate(dx*(i==1?4.0f:-2.4f)*u,0);
            float cy=(top+bottom)*.5f;
            float sy=1+Math.min(0,u)*.34f, sx=1+Math.min(0,u)*.32f;
            c.scale(sx,sy,mid,cy);
            c.clipRect((float)b.left,top,(float)b.right,bottom);
            base.draw(c);c.restoreToCount(sc);
        }
        return true;
    }
    static final class Track implements ValueAnimator.AnimatorUpdateListener {
        final WeakReference<View> owner;final int role;final Rect visibleRect=new Rect();WeakReference<IconMotion265> wrapper;
        ValueAnimator animation;boolean active,pressed,hasState;int state,event,direction=1;float frame,from,priorPulse,priorDisplacement,priorRotation,priorInner,priorOuter,priorCompression;int tone;String text;
        Track(View v,int role){owner=new WeakReference<>(v);this.role=role;if(role==COMMAND){hasState=true;state=0;}}
        int pressDirection(){return role==POPUP&&hasState&&state==1?-1:1;}
        float blend(float prior,float next){return prior+(next-prior)*ease(Math.min(1,frame/.18f));}
        boolean general(){IconMotion265 glyph=wrapper==null?null:wrapper.get();return glyph!=null&&(role>=TAG||glyph.genericBinding||glyph.base instanceof ControlChrome270.Glyph);}
        float targetPulse(){return general()?generalProfile(frame):profile(role,frame)*gain(event);}
        float strength(){return active?blend(priorPulse,targetPulse()):0;}
        float displacement(){return active?blend(priorDisplacement,targetPulse()*direction):0;}
        float rotation(){return active?blend(priorRotation,loopMotion(frame,event)*direction):0;}
        float castWave(int channel){
            if(!active||role!=CAST)return 0;
            float prior=channel==0?priorInner:channel==1?priorOuter:channel==2?priorCompression:0;
            return blend(prior,castWaveAt(frame,event,channel));
        }
        void start(int event,int direction){start(event,direction,false);}
        void start(int event,int direction,boolean pressEdge){
            View v=owner.get();if(v==null||(role==TAG&&event==SUCCESS))return;
            // Drawable press and performClick often report the same tap. Do not restart
            // an active visual effect, especially a confirmed state/result, for that edge.
            if(event==PRESS&&active&&(!pressEdge||this.event!=PRESS))return;
            priorPulse=strength();priorDisplacement=displacement();priorRotation=rotation();
            if(role==CAST){priorInner=castWave(0);priorOuter=castWave(1);priorCompression=castWave(2);}
            if(animation!=null&&animation.isStarted())animation.cancel();
            this.event=event;this.direction=direction;
            long ms=(v.isEnabled()||(event==SUCCESS&&role==SEND))&&ExpressiveMotion264.startEnabled(v)&&v.getGlobalVisibleRect(visibleRect)?length(role,event):0;
            if(ms>0&&event==PRESS&&general())ms=310;
            if(ms<=0){active=false;frame=1;v.invalidate();return;}
            if(animation==null){animation=ValueAnimator.ofFloat(0,1);animation.addUpdateListener(this);animation.setInterpolator(null);
                animation.addListener(new AnimatorListenerAdapter(){@Override public void onAnimationEnd(Animator a){active=false;frame=1;View current=owner.get();if(current!=null)current.invalidate();}});}
            if(event==SUCCESS)tone=UiDialogs.actionTextAccent(v.getContext());
            frame=0;active=true;animation.setDuration(ms);animation.start();
        }
        void stopDelegate(){IconMotion265 glyph=wrapper==null?null:wrapper.get();if(glyph!=null){glyph.clearScheduled();if(glyph.base instanceof Animatable)((Animatable)glyph.base).stop();}}
        void stop(){if(animation!=null&&animation.isStarted())animation.cancel();active=false;frame=1;View v=owner.get();if(v!=null)v.invalidate();}
        public void onAnimationUpdate(ValueAnimator a){View v=owner.get();
            if(v==null||!ValueAnimator.areAnimatorsEnabled()||(!v.isEnabled()&&!((event==SUCCESS||event==OPEN)&&role==SEND)&&!(event==PRESS&&(role==LIKE||role==FOLLOW)))||!ExpressiveMotion264.visible(v)||!v.getGlobalVisibleRect(visibleRect)){stop();return;}
            frame=Math.max(0,Math.min(1,a.getAnimatedFraction()));v.invalidate();}
    }
    @Override public void draw(Canvas c){if(base==null)return;Rect r=getBounds();
        int clip=c.save();c.clipRect(r.left,r.top,r.right,r.bottom);
        float size=Math.min(r.width(),r.height()),x=r.exactCenterX(),y=r.exactCenterY();
        boolean success=track.active&&track.event==SUCCESS&&checkRole(track.role)&&track.frame>=.22f&&track.frame<.82f;
        if(track.active&&base instanceof ControlChrome270.Glyph){
            ControlChrome270.Glyph glyph=(ControlChrome270.Glyph)base;
            float open="up".equals(glyph.symbol)?1f:0f;
            if(track.role==EXPAND&&track.hasState&&track.event==STATE)
                open=track.from+(track.state-track.from)*ease(track.frame);
            glyph.drawParts(c,track.strength(),open);c.restoreToCount(clip);return;
        }
        if(!success&&track.active&&MenuGlyphSegments265.draw(c,base,track.role,track.frame,track.direction,track.event,track.strength(),track.displacement(),track.rotation(),track.castWave(0),track.castWave(1),track.castWave(2))){c.restoreToCount(clip);return;}
        if(!success&&track.active&&drawOverflow(c,r,track.strength())){c.restoreToCount(clip);return;}
        int saved=track.general()&&!success?generalTransform(c,track,x,y,size):transform(c,track,x,y,size,1,1);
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
        boolean pressed=enabled&&down;if(pressed&&!track.pressed&&track.role!=COMMAND)track.start(PRESS,track.pressDirection(),track.general());track.pressed=pressed;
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
