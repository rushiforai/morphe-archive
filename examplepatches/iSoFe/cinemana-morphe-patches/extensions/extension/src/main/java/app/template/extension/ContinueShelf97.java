package app.template.extension;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

/** Only shelf presentation and local visibility policy; not playback or download state. */
final class ContinueShelf97 {
    private ContinueShelf97(){}
    static boolean validSize(int value){return value==80||value==90||value==100||value==110||value==125;}
    static int widthDp(int usableDp,int scale){
        int s=validSize(scale)?scale:100;
        // Five cards at default tablet width, bounded on split screens and very large tablets.
        int base=Math.max(140,Math.min(280,Math.round((Math.max(320,usableDp)-48)/5f)));
        return Math.max(126,Math.round(base*s/100f));
    }
    static boolean resumeAfterRemoval(String hiddenId,long hiddenPosition,String liveId,long livePosition){
        // Repeated saves triggered by closing a player don't immediately undo a removal.
        return !hiddenId.equals(liveId)||Math.abs(livePosition-hiddenPosition)>=3000L;
    }
    static GradientDrawable shape(Context c,int color,int radius,boolean border){
        float density=c.getResources().getDisplayMetrics().density;
        GradientDrawable d=new GradientDrawable();d.setColor(color);
        d.setCornerRadius(Appearance85.radius(radius)*density);
        if(border)d.setStroke(Math.max(1,Math.round(density)),Appearance85.color(0xff30434b,Appearance85.LINE));
        return d;
    }
    static GradientDrawable card(Context c){
        return shape(c,Appearance85.color(0xff152630,Appearance85.PANEL),11,true);
    }
}
