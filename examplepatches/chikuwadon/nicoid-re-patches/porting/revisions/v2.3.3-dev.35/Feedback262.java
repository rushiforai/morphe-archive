package e.e.a;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.util.TypedValue;
import android.view.View;
import android.widget.CompoundButton;

/** Retain geometry when installing theme-aware pressed feedback. */
public final class Feedback262 {
    private Feedback262(){}
    static int neutralRipple258(int surface,int darkAlpha,int lightAlpha){
        int luminance=((surface>>>16)&255)*299+((surface>>>8)&255)*587+(surface&255)*114;
        return luminance<128000?(darkAlpha<<24)|0xffffff:lightAlpha<<24;
    }
    private static int ink237(View v,int alphaDark,int alphaLight){
        TypedValue value=new TypedValue();
        boolean found=v.getContext().getTheme().resolveAttribute(0x7f030197,value,true);
        int surface=found&&value.type>=TypedValue.TYPE_FIRST_COLOR_INT&&value.type<=TypedValue.TYPE_LAST_COLOR_INT
            ?value.data:((v.getResources().getConfiguration().uiMode&48)==32?0xff191b1e:0xfff5f5f5);
        return neutralRipple258(surface,alphaDark,alphaLight);
    }
    private static InsetDrawable capsule237(View v,int color){
        GradientDrawable shape=new GradientDrawable();
        shape.setColor(color);
        float density=v.getResources().getDisplayMetrics().density;
        shape.setCornerRadius(Math.max(1,Math.round(100*density)));
        int x=Math.max(1,Math.round(3*density)),y=x;
        return new InsetDrawable(shape,x,y,x,Math.max(1,Math.round(4*density)));
    }
    static boolean samePadding260(boolean relative,int l,int t,int r,int b,int currentL,int currentT,int currentR,int currentB,boolean currentRelative){
        return relative==currentRelative&&l==currentL&&t==currentT&&r==currentR&&b==currentB;
    }
    private static void restorePadding260(View v,boolean relative,int l,int t,int r,int b){
        if(samePadding260(relative,l,t,r,b,relative?v.getPaddingStart():v.getPaddingLeft(),v.getPaddingTop(),relative?v.getPaddingEnd():v.getPaddingRight(),v.getPaddingBottom(),v.isPaddingRelative()))return;
        if(relative)v.setPaddingRelative(l,t,r,b);else v.setPadding(l,t,r,b);
    }
    // Restore explicit minima only if wrapping a drawable changed them.
    private static void restoreMinimum262(View v,int w,int h){
        if(v.getMinimumWidth()!=w)v.setMinimumWidth(w);
        if(v.getMinimumHeight()!=h)v.setMinimumHeight(h);
    }
    public static void tabPress236(View v){
        boolean relative=v.isPaddingRelative();
        int l=relative?v.getPaddingStart():v.getPaddingLeft(),t=v.getPaddingTop();
        int r=relative?v.getPaddingEnd():v.getPaddingRight(),b=v.getPaddingBottom();
        int w=v.getMinimumWidth(),h=v.getMinimumHeight();
        v.setForeground(new RippleDrawable(ColorStateList.valueOf(ink237(v,36,24)),null,capsule237(v,Color.WHITE)));
        restorePadding260(v,relative,l,t,r,b);restoreMinimum262(v,w,h);
    }
    public static void follow234(View button,Drawable background){
        boolean relative=button.isPaddingRelative();
        int l=relative?button.getPaddingStart():button.getPaddingLeft(),t=button.getPaddingTop();
        int r=relative?button.getPaddingEnd():button.getPaddingRight(),b=button.getPaddingBottom();
        int w=button.getMinimumWidth(),h=button.getMinimumHeight();
        GradientDrawable mask=new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);mask.setColor(Color.WHITE);
        button.setForeground(null);button.setStateListAnimator(null);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(ink237(button,36,24)),background,mask));
        restorePadding260(button,relative,l,t,r,b);restoreMinimum262(button,w,h);
    }
    public static void like233(View v){
        if(v instanceof CompoundButton)return;
        Drawable original=v.getBackground();if(original==null||original instanceof RippleDrawable)return;
        boolean relative=v.isPaddingRelative();
        int l=relative?v.getPaddingStart():v.getPaddingLeft(),t=v.getPaddingTop();
        int r=relative?v.getPaddingEnd():v.getPaddingRight(),b=v.getPaddingBottom();
        int w=v.getMinimumWidth(),h=v.getMinimumHeight();
        GradientDrawable mask=new GradientDrawable();mask.setColor(Color.WHITE);
        mask.setCornerRadius(100*v.getResources().getDisplayMetrics().density);
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(ink237(v,36,24)),original,mask));
        restorePadding260(v,relative,l,t,r,b);restoreMinimum262(v,w,h);
    }
}
