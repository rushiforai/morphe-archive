package app.template.extension;

import java.util.List;
import java.util.function.ToIntFunction;

/** Auto selection only when the exact requested height has one candidate. */
final class DirectQuality100 {
    private DirectQuality100(){}
    static <T> T unique(List<T> choices,int preferred,ToIntFunction<T> height){
        if(preferred<=0)return null;
        T found=null;
        for(T item:choices)if(item!=null&&height.applyAsInt(item)==preferred){
            if(found!=null)return null;
            found=item;
        }
        return found;
    }
}
