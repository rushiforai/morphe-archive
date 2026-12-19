package widgetify.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.widget.TextView;

/** Size the native action drawables at the original assignment, preserving absolute/relative semantics. */
public final class DialogIcons {
    private DialogIcons() {}
    private static int dp(Context c,int size){return Math.round(size*c.getResources().getDisplayMetrics().density);}
    private static Drawable resize(Context c,Drawable original,ColorStateList tint){
        if(original==null)return null;
        Drawable.ConstantState state=original.getConstantState();
        Drawable d=state==null?original.mutate():state.newDrawable(c.getResources()).mutate();
        Rect bounds=original.getBounds();int width=bounds.width(),height=bounds.height();
        if(width<=0||height<=0){width=original.getIntrinsicWidth();height=original.getIntrinsicHeight();}
        int size=Math.max(1,dp(c,20));if(width<=0||height<=0){width=size;height=size;}
        float scale=(float)size/Math.max(width,height);
        d.setBounds(0,0,Math.max(1,Math.round(width*scale)),Math.max(1,Math.round(height*scale)));
        if(tint!=null)d.setTintList(tint);
        return d;
    }
    public static void setAbsolute(TextView view,Drawable left,Drawable top,Drawable right,Drawable bottom){
        try{
            Context c=view.getContext();
            view.setCompoundDrawables(resize(c,left,null),resize(c,top,null),resize(c,right,null),resize(c,bottom,null));
        }catch(RuntimeException e){view.setCompoundDrawables(left,top,right,bottom);}
    }
    public static void restyle(TextView view,ColorStateList tint){
        Context c=view.getContext();
        Drawable[] relative=view.getCompoundDrawablesRelative();
        // AppCompat calls setCompoundDrawables (absolute). Its relative horizontal slots can be null.
        boolean useRelative=relative[0]!=null||relative[2]!=null;
        Drawable[] originals=useRelative?relative:view.getCompoundDrawables();
        if(originals[0]==null&&originals[1]==null&&originals[2]==null&&originals[3]==null)return;
        Drawable[] icons=new Drawable[4];for(int i=0;i<4;i++)icons[i]=resize(c,originals[i],tint);
        if(useRelative)view.setCompoundDrawablesRelative(icons[0],icons[1],icons[2],icons[3]);
        else view.setCompoundDrawables(icons[0],icons[1],icons[2],icons[3]);
        view.setCompoundDrawablePadding(dp(c,6));
    }
}
