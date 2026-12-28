package e.e.a;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Existing playback controls feed shared visual tracks; no transport/listener changes. */
final class PlayerOverlayMotion265 {
    private static final Path SPEAKER=new Path();
    static{
        SPEAKER.moveTo(3,9);SPEAKER.lineTo(7,9);SPEAKER.lineTo(12,5);
        SPEAKER.lineTo(12,19);SPEAKER.lineTo(7,15);SPEAKER.lineTo(3,15);SPEAKER.lineTo(3,9);
    }
    private PlayerOverlayMotion265(){}
    static int role(String name){
        if(name==null)return 0;
        switch(name){
            case "repeaton":case "repeatoff":return 19;
            case "commenton":case "commentoff":return 18;
            case "fullscreen":case "fullscreenoff":case "fullscreenon":case "exitfullscreen":return 20;
            case "popup":return 4;
            case "headphones":case "background":return 3;
            case "volume":case "muted":case "mute":return 23;
            case "cast":return 16;
            case "prev":return 27;
            case "next":return 28;
            case "info":return 29;
            case "close":return 30;
            case "commentpost":return 12;
            default:return 0;  // original play/pause morph, all other non-player assets
        }
    }
    static int value(String name){
        if("repeaton".equals(name)||"commenton".equals(name)||"fullscreenon".equals(name)
                ||"exitfullscreen".equals(name)||"muted".equals(name)||"mute".equals(name))return 1;
        return 0;
    }
    static void legacyFeedback(View owner,String name){
        // Existing generic 100ms whole-view alpha flash is not stacked with
        // either the common role animation or existing play/pause morph.
        if(role(name)==0&&!PlaybackIconShadow265.playback(name))FlatUi191.iconState235(owner,name);
        else if(owner!=null&&name!=null&&!name.equals(owner.getTag(0x7e023335)))
            owner.setTag(0x7e023335,name); // original FlatUi.playerBackground236 reads this exact tag
    }
    static void sync(View owner,String name){
        PlaybackIconShadow265.bind(owner,name);
        int role=role(name);
        if(role!=0&&role!=16)IconMotion265.state(owner,role,value(name));
    }
    static boolean hasRole(PlayerIcons.Icon icon){return role(icon.name)!=0;}
    static boolean drawableState(PlayerIcons.Icon icon,int[] states){
        View owner=icon.iconOwner();
        int role=role(icon.name);
        if(owner!=null&&role!=0){
            boolean down=false;for(int state:states)if(state==android.R.attr.state_pressed){down=true;break;}
            press(owner,role,down);
        }
        return false;
    }
    private static void press(View owner,int role,boolean down){
        IconMotion265.pressed(owner,role,down);
    }
    private static float scale(float pulse,float shrink,float grow){
        return 1f+pulse*(pulse<0?shrink:grow);
    }
    static boolean drawSpecial(Canvas c,PlayerIcons.Icon icon){
        int role=role(icon.name);
        if(role!=16&&role!=4&&role!=23)return false;
        View owner=icon.iconOwner();
        float f=IconMotion265.motionFrame(owner,role);
        if(f>=1f)return false;
        // The shared signed spring has an early press compression, obvious
        // overshoot, then a damped rebound. It never changes the native View's
        // dimensions, playback/control actions or draw envelope.
        float u=IconMotion265.strength(owner,role);
        float directed=IconMotion265.displacement(owner,role);
        Paint p=icon.paint;
        int layer=c.save();
        try{
            if(role==16){
                // Exact pinned CastGlyph282 at rest, independently expanding wave
                // segments. The outer frame has little right margin; expand the
                // waves instead of forcing an oversized global transform.
                c.scale(scale(u,.29f,.05f),scale(u,.29f,.13f),12,12);
                c.drawLine(3,5,22,5,p);c.drawLine(22,5,22,19,p);
                c.drawLine(22,19,15,19,p);c.drawLine(3,5,3,8,p);
                float innerWave=IconMotion265.castWave(owner,role,0);
                float outerWave=IconMotion265.castWave(owner,role,1);
                int save=c.save();
                c.scale(1+.34f*outerWave,1+.34f*outerWave,3,19);
                c.drawArc(-7,9,13,29,270,90,false,p);c.restoreToCount(save);
                save=c.save();
                c.scale(1+.28f*innerWave,1+.28f*innerWave,3,19);
                c.drawArc(-3,13,9,25,270,90,false,p);c.restoreToCount(save);
                p.setStyle(Paint.Style.FILL);c.drawCircle(3,19,1.2f,p);return true;
            }
            if(role==4){
                // Reference popup compresses to ~78% then expands to ~120%;
                // the inner window also moves independently in the shared direction.
                float frame=scale(u,.34f,.20f);
                c.scale(frame,frame,12,12);
                c.drawRoundRect(3,4,21,20,2,2,p);
                p.setStyle(Paint.Style.FILL);int save=c.save();
                c.translate(1.7f*directed,1.5f*directed);
                float inner=1-.22f*Math.max(0,u)+.12f*Math.min(0,u);
                c.scale(inner,inner,15.5f,15);
                c.drawRoundRect(12,12,19,18,1,1,p);c.restoreToCount(save);return true;
            }
            // Native speaker outline remains recognizable. The shared confirmed
            // mute fraction changes wave/cross geometry continuously; the spring
            // is visual-only, does not drive actual volume, and bounds stay fixed.
            c.scale(scale(u,.29f,.02f),scale(u,.29f,.23f),12,12);
            c.drawPath(SPEAKER,p);
            int actual=value(icon.name);
            float mute=IconMotion265.fraction(owner,23,actual);
            float wave=1f-mute;
            if(wave>.001f){
                int save=c.save();
                c.scale(1+.17f*u*wave,1+.13f*u*wave,12,12);
                float sweep=110f*wave;
                c.drawArc(9,6,21,18,-sweep*.5f,sweep,false,p);
                c.drawArc(12,9,18,15,-sweep*.5f,sweep,false,p);c.restoreToCount(save);
            }
            if(mute>.001f){
                float half=3f*mute*(1+.13f*u);
                c.drawLine(19-half,12-half,19+half,12+half,p);
                c.drawLine(19+half,12-half,19-half,12+half,p);
            }
            return true;
        }finally{c.restoreToCount(layer);}
    }
    static void beginIcon(Canvas canvas,PlayerIcons.Icon icon){
        int role=role(icon.name);if(role==0)return;
        // PlayerIcons already saved the Canvas and translated/scaled into its 24-unit
        // glyph box. Its own restoreToCount restores the optional inner transform too.
        // Verified from PlayerIcons$Icon native COORDS/path endpoints, centered
        // at 12. Each full-envelope ratio includes the original 1.8 stroke.
        // Use the real inset, not the whole-box clamp which nullified overshoot.
        float ex=1f,ey=1f;
        switch(role){
            case 3: ex=.75f;ey=.83f;break;  // headphones x4..20, y3..20
            case 18:
                ex="commentoff".equals(icon.name)?.91f:.75f;
                ey="commentoff".equals(icon.name)?.91f:.83f;break;
            case 19: case 20: case 29: ex=ey=.83f;break;
            case 27: case 28: ex=.70f;ey=.62f;break; // native filled triangles/bars and 0.42 stroke
            case 30: ex=ey=.70f;break;
            case 12: ex=.75f;ey=.83f;break;
        }
        IconMotion265.beginInset(canvas,icon.iconOwner(),role,12,12,24,ex,ey);
    }
    static void ambientState(View owner,boolean on){IconMotion265.state(owner,17,on?1:0);}
    static void ambientPressed(View owner){press(owner,17,owner.isPressed());}
    static void ambientDraw(Canvas c,Paint p,int w,int h,int color,View owner,int accent){
        float f=IconMotion265.motionFrame(owner,17);
        if(f>=1){AmbientGlyph221.draw(c,p,w,h,color);return;}
        float tone=IconMotion265.fraction(owner,17,owner.isSelected()?1:0);
        color=blendWhite(accent,tone);
        float size=Math.min(w,h),r=size*.31f;if(r<=0)return;
        float x=w*.5f,y=h*.5f,u=IconMotion265.strength(owner,17);
        float directed=IconMotion265.displacement(owner,17);
        float stroke=Math.max(1,.14f*r);
        p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(stroke);
        // Native ambient glyph nearly fills its small square horizontally, unlike
        // the menu's sun. Do not clip an oversize glyph to imitate the mockup.
        // Visible elastic changes come from the frame proportions and independent
        // horizontal/vertical ray lengths, using exactly the native rest shape.
        float rx=r*scale(u,.32f,.08f),ry=.63f*r*scale(u,.32f,.22f);
        float radius=.18f*r*scale(u,.26f,.10f);
        c.drawRoundRect(x-rx,y-ry,x+rx,y+ry,radius,radius,p);
        float limit=Math.max(0,size*.5f-stroke*.5f-.5f);
        float outer=Math.min(limit,1.51f*r*scale(u,.32f,.12f));
        float inner=Math.min(outer,Math.max(rx+.06f*r,(1.22f-.13f*directed-.08f*Math.max(0,u))*r*scale(u,.25f,0f)));
        c.drawLine(x-inner,y,x-outer,y,p);c.drawLine(x+inner,y,x+outer,y,p);
        float vout=Math.min(limit,1.12f*r*scale(u,.32f,.25f));
        float vin=Math.min(vout,Math.max(ry+.06f*r,(.85f-.14f*directed-.09f*Math.max(0,u))*r*scale(u,.25f,.10f)));
        c.drawLine(x,y-vin,x,y-vout,p);c.drawLine(x,y+vin,x,y+vout,p);
    }
    private static int blendWhite(int accent,float tone){
        int a=Math.round(255+(((accent>>>24)&255)-255)*tone),r=Math.round(255+(((accent>>>16)&255)-255)*tone),
            g=Math.round(255+(((accent>>>8)&255)-255)*tone),b=Math.round(255+((accent&255)-255)*tone);
        return (a<<24)|(r<<16)|(g<<8)|b;
    }
    static void closeView(View owner){IconMotion265.stop(owner);}
    static void popupGlyph(View owner,String name,PlayerIcons.Icon icon){
        icon.owner=new java.lang.ref.WeakReference<>(owner);
        sync(owner,name);
    }
    static void castState(View root,boolean connected){
        View button=root.findViewWithTag("nicoid-player-cast");
        if(button!=null)IconMotion265.state(button,16,connected?1:0);
    }
    static Drawable castDisconnect(View owner,Drawable glyph){
        IconMotion265.state(owner,16,1);
        return IconMotion265.wrap(owner,glyph,16);
    }
    static Drawable popupReturn(View owner,Drawable glyph){
        IconMotion265.state(owner,4,1);
        return IconMotion265.wrap(owner,glyph,4);
    }
    static Drawable miniGlyph(View owner,Drawable glyph){
        // Standalone mini chrome controls are theme-accent affordances, not glyphs
        // over video. Keep their sizes and the existing playGlyph() type contract.
        if(!(glyph instanceof MiniGlyph))return glyph;
        MiniGlyph mini=(MiniGlyph)glyph;int ink=UiDialogs.accent(owner.getContext()),role=0;
        if(mini.matches("popup",ink))role=4;
        else if(mini.matches("background",ink))role=3;
        else if(mini.matches("close",ink))role=30;
        if(role==0)return glyph;
        IconMotion265.state(owner,role,0);
        return IconMotion265.wrap(owner,glyph,role);
    }
}
