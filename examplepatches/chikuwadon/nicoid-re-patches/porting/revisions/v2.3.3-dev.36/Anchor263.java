package e.e.a;

import java.lang.reflect.Method;
import java.util.ArrayList;

/** Retain the nearest URL match, reusing only successful method lookup within one scan. */
public final class Anchor263 {
    private Anchor263(){}
    // Compile-only mirror of the original retained method.
    static int boundedRow246(int count,int position){
        return count<=0?-1:Math.max(0,Math.min(position,count-1));
    }
    public static int findRow246(ArrayList<?> rows,String anchor,int position){
        int count=rows==null?0:rows.size();
        int base=boundedRow246(count,position);
        if(base<0||anchor==null||anchor.isEmpty())return base;
        Class<?> cachedClass=null;
        Method accessor=null;
        try {
            int left=base,right=base+1;
            while(left>=0||right<count){
                int index=(left>=0&&(right>=count||base-left<=right-base))?left--:right++;
                Object row=rows.get(index);
                if(row==null)continue;
                try {
                    Class<?> type=row.getClass();
                    if(type!=cachedClass||accessor==null){
                        accessor=null;
                        cachedClass=null;
                        Method found=type.getMethod("a",String.class);
                        accessor=found;cachedClass=type;
                    }
                    Object value=accessor.invoke(row,"videourl");
                    if(value!=null&&anchor.equals(value.toString()))return index;
                }catch(Exception ignored){}
            }
        }catch(RuntimeException ignored){}
        return base;
    }
}
