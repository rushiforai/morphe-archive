package e.e.a;
import android.content.Context;
import android.content.res.TypedArray;
import android.view.View;
import android.widget.LinearLayout;

public final class TagDepth269 {
    private TagDepth269(){}
    static void noShadow(View v){} // retained original
    static void tagDepth(View v){
        Context c=v.getContext();
        int style=c.getResources().getIdentifier("NicoidFlatTag","style",c.getPackageName());
        TypedArray a=c.obtainStyledAttributes(style,new int[]{android.R.attr.elevation,android.R.attr.translationZ});
        float e,z;
        try{e=a.getDimension(0,0);z=a.getDimension(1,0);}finally{a.recycle();}
        // Preserve the existing final depth policy, avoiding identical writes.
        if(v.getElevation()!=e)v.setElevation(e);
        if(v.getTranslationZ()!=z)v.setTranslationZ(z);
        if(v.getStateListAnimator()!=null)v.setStateListAnimator(null);
        noShadow(v);
    }
}
