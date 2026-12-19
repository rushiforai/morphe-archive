package app.template.extension;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;

/** One brand palette for native and patch UI. No platform settings writes. */
final class Identity89 {
    static final int DEFAULT=-1, DYNAMIC=0x1000000;
    static final int[] COLORS={DEFAULT,0x9D7BFF,0xE53935,0x4C9BFF,0x26A69A,0xFFA726,0xEC407A,0x26C6DA};
    private Identity89(){}
    static boolean valid(int v){
        if(v==DYNAMIC)return true;
        for(int choice:COLORS)if(choice==v)return true;
        return false;
    }
    static int resolve(Context c,int choice,boolean light){
        if(choice!=DYNAMIC)return valid(choice)?choice:DEFAULT;
        if(c==null||Build.VERSION.SDK_INT<31)return DEFAULT;
        try{
            int id=c.getResources().getIdentifier(light?"system_accent1_600":"system_accent1_200","color","android");
            if(id!=0)return c.getResources().getColor(id,null)&0xffffff;
        }catch(Throwable ignored){}
        return DEFAULT;
    }
    // Use the selected hue in surfaces as well as controls, not as a full
    // saturation background. OLED base pixels remain exactly black.
    static int surface(int color,int role,int selected,boolean amoled){
        if(selected<0||role==Appearance85.INK||role==Appearance85.MUTED||
            (amoled&&role==Appearance85.BG))return color;
        float amount=role==Appearance85.SELECTED?.28f:role==Appearance85.LINE?.12f:
            role==Appearance85.BG?.045f:role==Appearance85.CHIP?.13f:.09f;
        // Neutralize blue-tinted Ocean surfaces before adding a new identity.
        int gray=Math.round(Color.red(color)*.2126f+Color.green(color)*.7152f+Color.blue(color)*.0722f);
        int neutral=Color.rgb(gray,gray,gray);
        return Theme87.withAlpha(Theme87.mix(neutral,0xff000000|selected,amount),color);
    }
    static int onColor(int color){return Color.luminance(color)>.179?Color.BLACK:Color.WHITE;}
}
