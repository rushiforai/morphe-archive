package app.morphe.extension.chmate;

/** Keep Chromium initialization off cancellable patrol workers. */
public final class WebCookieAccess {
    private static volatile android.webkit.CookieManager ready;
    public static android.webkit.CookieManager get(){
        android.webkit.CookieManager cached=ready;if(cached!=null)return cached;
        if(android.os.Looper.myLooper()==android.os.Looper.getMainLooper())return ready=android.webkit.CookieManager.getInstance();
        java.util.concurrent.FutureTask<android.webkit.CookieManager> task=new java.util.concurrent.FutureTask<>(()->{
            android.webkit.CookieManager value=ready;if(value==null)ready=value=android.webkit.CookieManager.getInstance();return value;
        });
        new android.os.Handler(android.os.Looper.getMainLooper()).post(task);
        boolean interrupted=false;
        try{for(;;)try{return task.get();}catch(InterruptedException stop){interrupted=true;}}
        catch(java.util.concurrent.ExecutionException error){throw new IllegalStateException("Web cookie initialization failed",error.getCause());}
        finally{if(interrupted)Thread.currentThread().interrupt();}
    }
    private WebCookieAccess(){}
}
