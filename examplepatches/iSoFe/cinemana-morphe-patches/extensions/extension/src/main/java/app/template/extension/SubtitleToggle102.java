package app.template.extension;

import android.view.View;
import java.lang.reflect.Method;

/** The native controller i(boolean) sets this local View's visibility immediately,
 * then saves the preference asynchronously. Prefer the real view over stale DB. */
final class SubtitleToggle102 {
    private SubtitleToggle102(){}
    static Boolean visibility(Object controller){
        try {
            for(Class<?> c=controller.getClass();c!=null;c=c.getSuperclass()){
                try{
                    Method m=c.getDeclaredMethod("getSubtitleLayout");
                    m.setAccessible(true);
                    Object value=m.invoke(controller);
                    if(!(value instanceof View))return null;
                    View view=(View)value;
                    // Native i(Z) uses only VISIBLE (0) and GONE (8).
                    int visibility=view.getVisibility();
                    if(visibility==View.VISIBLE)return true;
                    if(visibility==View.GONE)return false;
                    return null;
                }catch(NoSuchMethodException ignored){}
            }
        }catch(Throwable ignored){}
        return null;
    }
    static boolean state(Boolean actual,boolean fallback){return actual==null?fallback:actual;}
    interface Callback {void set(boolean value)throws Exception;}
    static final class Result {
        final boolean wanted,checked;
        Result(boolean wanted,boolean checked){this.wanted=wanted;this.checked=checked;}
    }
    static Result toggle(Object controller,boolean fallback,Callback callback)throws Exception{
        boolean wanted=!state(visibility(controller),fallback);
        callback.set(wanted); // exactly once, never retry from an outdated DB flag
        return new Result(wanted,state(visibility(controller),wanted));
    }
}
