import java.lang.reflect.*;
import java.util.*;
public final class LegacyProfilesTest {
    static Object verify(Method method,Map<String,Integer> old,Map<String,Integer> newer,Map<String,Integer> observed) throws Exception {
        return method.invoke(null,old,newer,observed);
    }
    static void reject(Method method,Map<String,Integer> old,Map<String,Integer> newer,Map<String,Integer> observed) throws Exception {
        try {
            verify(method,old,newer,observed);
            throw new AssertionError("Accepted invalid profile: "+observed);
        } catch(InvocationTargetException failure) {
            if(!(failure.getCause() instanceof IllegalStateException))throw failure;
        }
    }
    public static void main(String[] args) throws Exception {
        Class<?> type=Class.forName("app.nicoid.patches.LegacyGoogleServicesKt");
        Method method=type.getDeclaredMethod("legacySdkReferenceProfile",Map.class,Map.class,Map.class);
        Map<String,Integer> old=new LinkedHashMap<>(),newer=new LinkedHashMap<>();
        int[] x={58,5,2,2,5,57,23,11,7,91,2,26,5};
        int[] y={98,5,2,2,6,97,89,11,10,146,2,36,25};
        for(int i=0;i<x.length;i++){old.put("signature"+i,x[i]);newer.put("signature"+i,y[i]);}
        if(!"reviewed".equals(verify(method,old,newer,old)))throw new AssertionError("old profile");
        if(!"2.8.1-observed".equals(verify(method,old,newer,newer)))throw new AssertionError("new profile");
        Map<String,Integer> mixed=new LinkedHashMap<>(old);mixed.put("signature0",98);reject(method,old,newer,mixed);
        Map<String,Integer> missing=new LinkedHashMap<>(newer);missing.remove("signature0");reject(method,old,newer,missing);
        Map<String,Integer> extra=new LinkedHashMap<>(newer);extra.put("unknown",1);reject(method,old,newer,extra);
        Map<String,Integer> incorrect=new LinkedHashMap<>(newer);incorrect.put("signature0",99);reject(method,old,newer,incorrect);
        System.out.println("PASS both exact legacy reference profiles; reject mixed, missing, extra, incorrect counts");
    }
}
