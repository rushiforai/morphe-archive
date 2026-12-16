package dev.vtsal.blinkitlit.extension;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** A bounded diagnostic of exception classes and code locations only.
 * No exception messages, URLs, requests, account data or response content. */
public final class HistoryFailure {
    private HistoryFailure(){}
    public static String describe(Throwable error){
        if(error==null)return "Unknown";
        StringBuilder result=new StringBuilder();
        Set<Throwable> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable current=error;
        for(int depth=0;current!=null&&depth<5&&seen.add(current);depth++){
            if(depth>0)result.append(" → ");
            result.append(safe(current.getClass().getName()));
            try{
                int count=0;
                for(StackTraceElement frame:current.getStackTrace()){
                    String cls=frame.getClassName();
                    if(!cls.startsWith("dev.vtsal.blinkitlit.")&&!cls.startsWith("com.blinkit.")&&
                       !cls.startsWith("kotlin.")&&!cls.startsWith("kotlinx.coroutines.")&&
                       !cls.startsWith("retrofit2.")&&!cls.startsWith("okhttp3.")&&!cls.startsWith("io.ktor."))continue;
                    result.append("\n  ").append(safe(cls)).append(".").append(safe(frame.getMethodName()));
                    if(++count>=3)break;
                }
                current=current instanceof InvocationTargetException?((InvocationTargetException)current).getTargetException():current.getCause();
            }catch(RuntimeException e){break;}
        }
        return result.toString();
    }
    /** APK classes3.dex HttpException.a():I is the native numeric HTTP code.
     * Only inspect the exception class and the integer, never response/body. */
    public static int httpStatus(Throwable error){
        Set<Throwable> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        for(int depth=0;error!=null&&depth<8&&seen.add(error);depth++){
            if("retrofit2.HttpException".equals(error.getClass().getName())){
                try{
                    Object code=error.getClass().getMethod("a").invoke(error);
                    if(code instanceof Integer&&(Integer)code>=100&&(Integer)code<=599)return (Integer)code;
                }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
                return 0;
            }
            error=error instanceof InvocationTargetException?((InvocationTargetException)error).getTargetException():error.getCause();
        }
        return 0;
    }
    private static String safe(String name){
        if(name==null||name.length()>180||!name.matches("[A-Za-z0-9_.$<>-]+"))return "Unknown";
        return name;
    }
}
