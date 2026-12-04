package e.e.a;
import android.app.Activity;
import android.os.Build;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/** API 33+ registration scoped to the independent WebView login Activity.
 * Reflective API boundary avoids loading android.window types on API 28-32
 * and preserves the exact audited extension class inventory. */
public final class Login267 extends Activity implements InvocationHandler {
    private Object[] backRegistration267;
    @Override protected void onStart(){
        super.onStart();
        if(Build.VERSION.SDK_INT<33||backRegistration267!=null)return;
        try{
            Class<?> callback=Class.forName("android.window.OnBackInvokedCallback");
            Class<?> dispatcherType=Class.forName("android.window.OnBackInvokedDispatcher");
            Object dispatcher=Activity.class.getMethod("getOnBackInvokedDispatcher").invoke(this);
            if(dispatcher==null)return;
            Object proxy=Proxy.newProxyInstance(getClassLoader(),new Class<?>[]{callback},this);
            Method unregister=dispatcherType.getMethod("unregisterOnBackInvokedCallback",callback);
            Object[] registration=new Object[]{dispatcher,proxy,unregister};
            dispatcherType.getMethod("registerOnBackInvokedCallback",int.class,callback).invoke(dispatcher,0,proxy);
            backRegistration267=registration;
        }catch(ReflectiveOperationException|RuntimeException error){
            android.util.Log.w("nicoid-back267","Login Back callback unavailable",error);
        }
    }
    @Override protected void onStop(){
        Object[] registration=backRegistration267;
        backRegistration267=null;
        try{
            if(registration!=null)((Method)registration[2]).invoke(registration[0],registration[1]);
        }catch(ReflectiveOperationException|RuntimeException error){
            android.util.Log.w("nicoid-back267","Login Back callback cleanup failed",error);
        }finally{super.onStop();}
    }
    @Override public Object invoke(Object proxy,Method method,Object[] args){
        String name=method.getName();
        if("onBackInvoked".equals(name)&&method.getParameterTypes().length==0){
            Object[] registration=backRegistration267;
            if(registration!=null&&registration[1]==proxy&&!isFinishing()&&!isDestroyed())onBackPressed();
            return null;
        }
        if("hashCode".equals(name))return Integer.valueOf(System.identityHashCode(proxy));
        if("equals".equals(name))return Boolean.valueOf(args!=null&&args.length==1&&args[0]==proxy);
        if("toString".equals(name))return "nicoid login Back callback";
        return null;
    }
}
