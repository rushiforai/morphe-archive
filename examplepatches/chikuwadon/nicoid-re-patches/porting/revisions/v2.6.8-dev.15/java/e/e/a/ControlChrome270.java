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
        Glyph icon=new Glyph(c,symbol);icon.p.setColor(UiDialogs.accent(c));Drawable animated=IconMotion265.wrap(b,icon,IconMotion265.TAG);
        animated.setBounds(0,0,dp(c,24),dp(c,24));b.setForegroundGravity(Gravity.CENTER);b.setForeground(animated);
    }
    static void glyph(Button b,String symbol){
        b.setText(""); int d=dp(b.getContext(),24);
        Drawable glyph=IconMotion265.wrap(b,new Glyph(b.getContext(),symbol),IconMotion265.TAG);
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
        if(image instanceof IconMotion265)return IconMotion265.boundRole(b)==IconMotion265.TAG&&b.getBackground() instanceof RippleDrawable;
        if(image instanceof Animatable)return false;
        if(b.getBackground() instanceof RippleDrawable){
            RippleDrawable ripple=(RippleDrawable)b.getBackground();
            if(ripple.getNumberOfLayers()>1)return false;
        } else if(b.getBackground()!=null&&(!(b.getBackground() instanceof ColorDrawable)||Color.alpha(((ColorDrawable)b.getBackground()).getColor())!=0))return false;
        b.setBackground(circle(b.getContext()));
        b.setForeground(null);
        b.setImageDrawable(IconMotion265.wrap(b,image,IconMotion265.TAG));
        return true;
    }
    static final class Glyph extends Drawable{
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final String symbol;final int px;
        Glyph(Context c,String symbol){this.symbol=symbol;px=dp(c,24);p.setColor(PanelUi.ink(c));p.setStrokeWidth(2);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
        public int getIntrinsicWidth(){return px;}public int getIntrinsicHeight(){return px;}
        void line(Canvas c,float x,float y,float a,float b){c.drawLine(x,y,a,b,p);}
        public void draw(Canvas c){Rect b=getBounds();float scale=Math.min(b.width(),b.height())/24f;if(scale<=0)return;
            c.save();c.translate(b.exactCenterX()-12*scale,b.exactCenterY()-12*scale);c.scale(scale,scale);p.setStyle(Paint.Style.STROKE);
            switch(symbol){
                case "⌕":c.drawCircle(10,10,6,p);line(c,14.5f,14.5f,20,20);break;
                case "⋮":p.setStyle(Paint.Style.FILL);for(int y=5;y<=19;y+=7)c.drawCircle(12,y,1.7f,p);break;
                case "sort":line(c,3,6,21,6);line(c,3,12,15,12);line(c,3,18,9,18);break;
                case "down":line(c,6,9,12,15);line(c,12,15,18,9);break;
                case "×":line(c,6,6,18,18);line(c,18,6,6,18);break;
                case "✓":line(c,4,12,9,17);line(c,9,17,20,6);break;
                case "−":line(c,5,12,19,12);break;
                case "trash":line(c,4,6,20,6);line(c,9,3,15,3);c.drawRoundRect(6,6,18,21,1.5f,1.5f,p);line(c,10,10,10,17);line(c,14,10,14,17);break;
                case "bookmark":Path mark=new Path();mark.moveTo(6,3);mark.lineTo(18,3);mark.lineTo(18,21);mark.lineTo(12,16);mark.lineTo(6,21);mark.close();c.drawPath(mark,p);break;
                case "video":c.drawRoundRect(3,5,21,19,3,3,p);Path play=new Path();play.moveTo(10,9);play.lineTo(15,12);play.lineTo(10,15);play.close();c.drawPath(play,p);break;
                case "up":line(c,6,15,12,9);line(c,12,9,18,15);break;
                case "▶":p.setStyle(Paint.Style.FILL);Path path=new Path();path.moveTo(7,4);path.lineTo(20,12);path.lineTo(7,20);path.close();c.drawPath(path,p);break;
                case "":break;
                default:line(c,5,12,19,12);line(c,12,5,12,19);break;
            }
            c.restore();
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
