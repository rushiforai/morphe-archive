package e.e.a;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.WeakHashMap;

/** Shared icon geometry. The drawable, rather than the hit target, receives motion. */
public final class ControlChrome270 {
    private ControlChrome270(){}
    static int dp(Context c,int n){return PanelUi.dp(c,n);}
    static int neutral(Context c,int alpha){return (PressFeedback.neutral(c)&0xffffff)|(alpha<<24);}
    static Drawable circle(Context c){
        GradientDrawable mask=new GradientDrawable();mask.setShape(GradientDrawable.OVAL);mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(neutral(c,0x41)),null,mask);
    }
    static int role(String symbol){
        switch(symbol){
            case "⌕":return IconMotion265.SEARCH;case "⋮":return IconMotion265.OVERFLOW;
            case "sort":return IconMotion265.SORT;case "up":case "down":return IconMotion265.EXPAND;
            case "×":return IconMotion265.CLOSE_ICON;case "✓":return IconMotion265.SELECT;
            case "−":return IconMotion265.REMOVE;case "trash":return IconMotion265.DELETE;
            case "bookmark":return IconMotion265.BOOKMARK;case "video":return IconMotion265.INFO;
            case "▶":return IconMotion265.NEXT;case "+":case "＋":return IconMotion265.ADD;
            case "back":return IconMotion265.PREVIOUS;case "ranking":case "random":return IconMotion265.SORT;
            case "niconico":case "home":return IconMotion265.INFO;case "refresh":return IconMotion265.LOOP;
            default:return IconMotion265.TAG;
        }
    }
    /** Explicit roles only. Keep the real owner's existing hit area, listeners and surfaces. */
    public static boolean bindImage(ImageView owner,int role){
        if(owner==null||role<=0||role>IconMotion265.DELETE)return false;
        Drawable base=owner.getDrawable();
        if(base==null||base instanceof Animatable||base instanceof RippleDrawable)return false;
        IconMotion265 bound=IconMotion265.adopt(owner,base,role);if(bound==null)return false;
        if(bound!=base){owner.setImageDrawable(bound);base.setCallback(bound);}return true;
    }
    public static boolean bindStart(TextView owner,int role){
        if(owner==null||owner instanceof CompoundButton||role<=0||role>IconMotion265.DELETE)return false;
        Drawable[] all=owner.getCompoundDrawablesRelative();Drawable base=all[0];
        if(base==null||base instanceof Animatable||base instanceof RippleDrawable)return false;
        IconMotion265 bound=IconMotion265.adopt(owner,base,role);if(bound==null)return false;
        if(bound!=base){owner.setCompoundDrawablesRelative(bound,all[1],all[2],all[3]);base.setCallback(bound);}return true;
    }
    static void iconButton(Button b,String symbol) {
        b.setText("");b.setPadding(0,0,0,0);b.setGravity(Gravity.CENTER);
        b.setBackground(circle(b.getContext()));b.setForeground(null);
        b.setMinWidth(dp(b.getContext(),48));b.setMinimumWidth(dp(b.getContext(),48));
        b.setMinHeight(dp(b.getContext(),48));b.setMinimumHeight(dp(b.getContext(),48));
        glyph(b,symbol);
    }
    static void tonalIcon(Button b,String symbol){
        Context c=b.getContext();GradientDrawable fill=new GradientDrawable();fill.setShape(GradientDrawable.OVAL);
        fill.setColor(NgWidgets269.blend(UiDialogs.surface(c),UiDialogs.accent(c),.16f));
        GradientDrawable mask=new GradientDrawable();mask.setShape(GradientDrawable.OVAL);mask.setColor(Color.WHITE);
        b.setBackground(new InsetDrawable(new RippleDrawable(ColorStateList.valueOf(neutral(c,0x41)),fill,mask),dp(c,4)));
        Glyph icon=new Glyph(c,symbol);icon.p.setColor(UiDialogs.accent(c));Drawable animated=IconMotion265.wrap(b,icon,role(symbol));
        animated.setBounds(0,0,dp(c,24),dp(c,24));b.setForegroundGravity(Gravity.CENTER);b.setForeground(animated);
    }
    static void glyph(Button b,String symbol){
        b.setText(""); int d=dp(b.getContext(),24);
        Drawable glyph=IconMotion265.wrap(b,new Glyph(b.getContext(),symbol),role(symbol));
        // wrap() can return the same live foreground when a ListView cell is rebound.
        // Resetting its bounds then would move it to (0,0) without invalidating
        // View's cached foreground gravity. Preserve the laid-out bounds on reuse.
        b.setForegroundGravity(Gravity.CENTER);
        if(b.getForeground()!=glyph){
            glyph.setBounds(0,0,d,d);
            b.setForeground(glyph);
        }
    }
    public static boolean nativeIcon(View v){
        if(!(v instanceof ImageButton))return false;
        ImageButton b=(ImageButton)v;
        Drawable image=b.getDrawable();
        if(image==null)return false;
        // Preserve existing animated artwork and playback/custom background ownership.
        if(image instanceof IconMotion265)return ((IconMotion265)image).genericBoundTo(b)&&b.getBackground() instanceof RippleDrawable;
        if(image instanceof Animatable||image instanceof RippleDrawable||b.getForeground()!=null||"nicoid-live-bottom-refresh".equals(b.getTag()))return false;
        if(b.getBackground() instanceof RippleDrawable){
            RippleDrawable ripple=(RippleDrawable)b.getBackground();
            if(ripple.getNumberOfLayers()>1)return false;
        } else if(b.getBackground()!=null&&(!(b.getBackground() instanceof ColorDrawable)||Color.alpha(((ColorDrawable)b.getBackground()).getColor())!=0))return false;
        IconMotion265 bound=IconMotion265.adopt(b,image,IconMotion265.TAG);if(bound==null)return false;
        if(!(b.getBackground() instanceof RippleDrawable))b.setBackground(circle(b.getContext()));
        b.setImageDrawable(bound);image.setCallback((Drawable.Callback)bound);
        return true;
    }
    static final class Glyph extends Drawable{
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final String symbol;final int px;final Path path;
        Glyph(Context c,String symbol){this.symbol=symbol;px=dp(c,24);p.setColor(PanelUi.ink(c));p.setStrokeWidth(2);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            switch(symbol){
                case "bookmark":path=new Path();path.moveTo(6,3);path.lineTo(18,3);path.lineTo(18,21);path.lineTo(12,16);path.lineTo(6,21);path.close();break;
                case "video":path=new Path();path.moveTo(10,9);path.lineTo(15,12);path.lineTo(10,15);path.close();break;
                case "▶":path=new Path();path.moveTo(7,4);path.lineTo(20,12);path.lineTo(7,20);path.close();break;
                default:path=null;
            }
        }
        public int getIntrinsicWidth(){return px;}public int getIntrinsicHeight(){return px;}
        void line(Canvas c,float x,float y,float a,float b){c.drawLine(x,y,a,b,p);}
        public void draw(Canvas c){drawParts(c,0,"up".equals(symbol)?1:0);}
        /** Draw the same resting artwork and ink. Motion affects only the relevant strokes. */
        void drawParts(Canvas c,float u,float open){Rect b=getBounds();float scale=Math.min(b.width(),b.height())/24f;if(scale<=0)return;
            int save=c.save();c.translate(b.exactCenterX()-12*scale,b.exactCenterY()-12*scale);c.scale(scale,scale);p.setStyle(Paint.Style.STROKE);
            switch(symbol){
                case "⌕":c.drawCircle(10-1.35f*u,10-1.35f*u,6+1.45f*u,p);line(c,14.5f-.32f*u,14.5f-.32f*u,20+2.65f*u,20+2.65f*u);break;
                case "⋮":p.setStyle(Paint.Style.FILL);for(int i=-1;i<=1;i++){float x=(i==0?4.0f:-2.4f)*u;c.drawCircle(12+x,12+i*(7+1.7f*u),1.7f+.26f*u,p);}break;
                case "sort":line(c,3,6,Math.min(23,21-4.6f*u),6);line(c,Math.max(1.15f,3+4.4f*u),12,15+4.4f*u,12);line(c,3,18,9+5.8f*u,18);break;
                case "back":{if(getLayoutDirection()==View.LAYOUT_DIRECTION_RTL)c.scale(-1,1,12,12);float x=6-3.2f*u;
                    line(c,x,12,19-u,12);line(c,x,12,12-3.0f*u,6+1.75f*u);line(c,x,12,12-3.0f*u,18-1.75f*u);break;}
                case "home":{float y=3-1.5f*u,x=3-1.2f*u;
                    line(c,x,11,12,y);line(c,12,y,24-x,11);
                    line(c,6,10,6,21);line(c,6,21,10-u,21);line(c,10-u,21,10-u,15-u);
                    line(c,10-u,15-u,14+u,15-u);line(c,14+u,15-u,14+u,21);line(c,14+u,21,18,21);line(c,18,21,18,10);break;}
                case "ranking":c.drawRoundRect(3,14-4.0f*u,7,21,1,1,p);
                    c.drawRoundRect(10,5+2.5f*u,14,21,1,1,p);c.drawRoundRect(17,10-3.2f*u,21,21,1,1,p);break;
                case "niconico":{c.drawRoundRect(3,7,21,20,2,2,p);
                    line(c,8-2.65f*u,3+1.25f*u,12,7);line(c,12,7,16+2.65f*u,3+1.25f*u);
                    line(c,7,12-1.7f*u,7,14+1.7f*u);line(c,17,12-1.7f*u,17,14+1.7f*u);
                    line(c,9,16,12,18+1.55f*u);line(c,12,18+1.55f*u,15,16);line(c,6,20,6-1.8f*u,22);line(c,18,20,18+1.8f*u,22);break;}
                case "refresh":{int q=c.save();float a=100*u;
                    double rad=Math.toRadians(a);float co=(float)Math.cos(rad),si=(float)Math.sin(rad);
                    // Bound the arrow's three actual stroke endpoints, not its
                    // square box; at zero the source geometry remains unchanged.
                    float arm=2+1.8f*u;
                    float extent=Math.max(Math.max(Math.abs(8*co+9*si),Math.abs(8*si-9*co)),
                        Math.max(Math.max(Math.abs(8*co+3*si),Math.abs(8*si-3*co)),Math.max(Math.abs(arm*co+3*si),Math.abs(arm*si-3*co))));
                    float safe=Math.min(1,11/Math.max(1,extent));c.scale(safe,safe,12,12);c.rotate(a,12,12);c.drawArc(4,4,20,20,45+12*u,290-12*u,false,p);
                    line(c,20,3,20,9);line(c,20,9,14+1.8f*u,9);c.restoreToCount(q);break;}
                case "random":{if(getLayoutDirection()==View.LAYOUT_DIRECTION_RTL)c.scale(-1,1,12,12);
                    line(c,3,6,7+3.4f*u,6);line(c,7+3.4f*u,6,16-3.4f*u,18);line(c,16-3.4f*u,18,21,18);
                    line(c,3,18,7+3.4f*u,18);line(c,7+3.4f*u,18,16-3.4f*u,6);line(c,16-3.4f*u,6,21,6);
                    line(c,17,2,21,6);line(c,21,6,17,10);line(c,17,14,21,18);line(c,21,18,17,22);break;}
                case "up":case "down":{float sign=1-2*open;float y=12-sign*(3+3.0f*u);
                    line(c,6,y,12,12+sign*(3+3.0f*u));line(c,12,12+sign*(3+3.0f*u),18,y);break;}
                case "×":c.rotate(32*u,12,12);line(c,6,6,18,18);line(c,18,6,6,18);break;
                case "✓":line(c,4,12,9,17+2.15f*u);line(c,9,17+2.15f*u,20+1.8f*u,6-2.6f*u);break;
                case "−":line(c,5-3.0f*u,12,19+3.0f*u,12);break;
                case "trash":{int lid=c.save();c.rotate(-16*u,5,6);line(c,4,6,20,6);line(c,9,3,15,3);c.restoreToCount(lid);
                    c.drawRoundRect(6,6,18,21,1.5f,1.5f,p);line(c,10,10,10,17);line(c,14,10,14,17);break;}
                case "bookmark":c.translate(0,-1.75f*u);c.scale(1-.16f*u,1-.055f*u,12,12);c.drawPath(path,p);break;
                case "video":c.drawRoundRect(3,5,21,19,3,3,p);c.translate(3.2f*u,0);c.drawPath(path,p);break;
                case "▶":p.setStyle(Paint.Style.FILL);c.translate(2.8f*u,0);c.scale(1+.085f*u,1-.21f*u,12,12);c.drawPath(path,p);break;
                case "":break;
                default:c.rotate(30*u,12,12);line(c,5,12,19,12);line(c,12,5,12,19);break;
            }
            c.restoreToCount(save);
        }
        public void setAlpha(int a){p.setAlpha(a);}public void setColorFilter(ColorFilter f){p.setColorFilter(f);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    // Only install on anchors whose long-click is still available. Do not intercept a pre-existing action.
    private static final WeakHashMap<View,Tip> TIPS=new WeakHashMap<>();
    public static void tooltip(View v,CharSequence text){
        if(v==null)return;
        Tip t=TIPS.get(v);
        if(t==null&&v.isLongClickable()){v.setTooltipText(text);return;}
        v.setTooltipText(null);
        if(text==null||text.length()==0){if(t!=null){t.dismiss();TIPS.remove(v);v.removeOnAttachStateChangeListener(t);v.setOnLongClickListener(null);v.setLongClickable(false);}return;}
        if(t==null){t=new Tip();TIPS.put(v,t);v.setOnLongClickListener(t);v.addOnAttachStateChangeListener(t);}
        t.text=text;
    }
    private static final class Tip implements View.OnLongClickListener,View.OnAttachStateChangeListener{
        CharSequence text;PopupWindow popup;
        void dismiss(){if(popup!=null){popup.dismiss();popup=null;}}
        public boolean onLongClick(View anchor){
            dismiss();if(!anchor.isAttachedToWindow()||!anchor.isShown())return false;
            Context c=anchor.getContext();TextView label=new TextView(c);label.setText(text);label.setTextSize(12);label.setTextColor(PanelUi.ink(c));label.setPadding(dp(c,12),dp(c,8),dp(c,12),dp(c,8));label.setBackground(PanelUi.round(c,UiDialogs.surface(c),8));
            Rect visible=new Rect();anchor.getWindowVisibleDisplayFrame(visible);
            label.measure(View.MeasureSpec.makeMeasureSpec(Math.max(1,visible.width()-dp(c,16)),View.MeasureSpec.AT_MOST),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
            int w=label.getMeasuredWidth(),h=label.getMeasuredHeight();int[] loc=new int[2];anchor.getLocationOnScreen(loc);
            int x=Math.max(visible.left,Math.min(visible.right-w,loc[0]+(anchor.getWidth()-w)/2));
            int y=loc[1]+anchor.getHeight()+dp(c,4);if(y+h>visible.bottom)y=Math.max(visible.top,loc[1]-h-dp(c,4));
            popup=new PopupWindow(label,w,h,false);popup.setTouchable(false);popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));popup.setClippingEnabled(true);
            try{popup.showAtLocation(anchor,Gravity.TOP|Gravity.LEFT,x,y);PopupWindow shown=popup;anchor.postDelayed(()->{if(popup==shown)dismiss();},2000);return true;}catch(RuntimeException e){dismiss();return false;}
        }
        public void onViewAttachedToWindow(View v){}
        public void onViewDetachedFromWindow(View v){dismiss();}
    }
}
