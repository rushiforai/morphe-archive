package dev.vtsal.blinkit.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.lang.reflect.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

/** User-enabled foreground startup sync. Uses Blinkit's own route resolver, repository,
 * network/authentication and native Kotlin coroutine runner. No independent HTTP client,
 * credentials export, navigation automation, or actions on order/payment state. */
public final class NativeHistorySync{
    private static final String ROUTE="grofers://widgetized/order_history?requires_login=true";
    private static final String COMPOSE="com.blinkit.commonwidgetized.compose.screens.activity.ComposeCwActivity$ComposeCwActivityModel";
    private static final String LEGACY="com.blinkit.commonwidgetized.ui.ui.view.activity.CwActivity$CwModel";
    private static final String PARAM="com.blinkit.commons.core.models.ApiParams";
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ExecutorService IO=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"CommunityHistorySync");t.setDaemon(true);return t;});
    private static final Set<Runnable> listeners=new HashSet<>();
    private static Application app;
    private static SharedPreferences watched;
    private static int started;
    private static long generation,lastStart,accountEpoch;
    private static boolean running,installed,foreground,homeResumed;
    private static final String HOME="com.blinkit.home.HomeActivity";
    private static byte[] visibleAccount;
    private static HistoryCache.Saved snapshot;
    private static String message="Automatic history sync pending";
    private static int pages,unknown;
    private static String requestStage="Not started", methodKind="Not inspected", responseKind="None", failure="None";
    private static String modelKind="None", pathKind="Not inspected";
    private static int httpStatus;
    private static final TreeSet<String> shapes=new TreeSet<>();
    private static Run current;
    private static final Runnable START=()->start(false);
    private static final SharedPreferences.OnSharedPreferenceChangeListener ACCOUNT_LISTENER=(p,k)->{
        if(k==null||"cell".equals(k)){
            if(Looper.myLooper()==Looper.getMainLooper())accountChanged();
            else MAIN.post(NativeHistorySync::accountChanged);
        }
    };
    private static void accountChanged(){
        invalidate(true);
        notifyUI();
        if(foreground&&homeResumed&&RuntimePreferences.showDashboard())MAIN.postDelayed(START,1000);
    }
    static long accountEpoch(){return accountEpoch;}
    static Object snapshotIdentity(){return snapshot;}
    private NativeHistorySync(){}
    public static void install(Application a){
        RuntimePreferences.install(a);if(installed)return;installed=true;app=a;
        a.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
            @Override public void onActivityCreated(Activity a,Bundle b){}
            @Override public void onActivityStarted(Activity a){
                if(++started==1){foreground=true;}
            }
            @Override public void onActivityResumed(Activity a){
                homeResumed=HOME.equals(a.getClass().getName());
                if(homeResumed&&RuntimePreferences.showDashboard()&&!running){
                    // Let the first Home frames render before automatic history network work.
                    MAIN.removeCallbacks(START);MAIN.postDelayed(START,3500);
                }else if(!homeResumed){
                    MAIN.removeCallbacks(START);
                    if(running){stop("Sync paused · return to Home to refresh");lastStart=0;}
                }
            }
            @Override public void onActivityPaused(Activity a){
                if(HOME.equals(a.getClass().getName())){
                    homeResumed=false;MAIN.removeCallbacks(START);
                    if(running){stop("Sync paused · return to Home to refresh");lastStart=0;}
                }
            }
            @Override public void onActivityStopped(Activity a){
                started=Math.max(0,started-1);
                if(started==0){foreground=false;homeResumed=false;lastStart=0;MAIN.removeCallbacks(START);if(running)stop("Sync paused · reopen Blinkit to refresh");}
            }
            @Override public void onActivitySaveInstanceState(Activity a,Bundle b){}
            @Override public void onActivityDestroyed(Activity a){}
        });
    }
    public static void preferenceChanged(boolean on){
        MAIN.post(()->{
            if(!on){invalidate(true);message="Disabled";notifyUI();}
            else if(foreground&&homeResumed){lastStart=0;MAIN.removeCallbacks(START);MAIN.postDelayed(START,700);}
        });
    }
    public static void request(){MAIN.post(()->start(true));}
    static void onInsightsOpened(){
        account(true); // Watch logout even before the first scheduled scan.
        if(foreground&&homeResumed&&RuntimePreferences.showDashboard()&&!running&&snapshot==null){
            MAIN.removeCallbacks(START);MAIN.postDelayed(START,100);
        }
    }
    static void addListener(Runnable listener){listeners.add(listener);}
    static void removeListener(Runnable listener){listeners.remove(listener);}
    private static void notifyUI(){for(Runnable r:new ArrayList<>(listeners))try{r.run();}catch(RuntimeException ignored){}}
    private static Class<?> type(String n)throws ClassNotFoundException{return Class.forName(n);}
    private static Object call(Object o,String n)throws ReflectiveOperationException{return o.getClass().getMethod(n).invoke(o);}
    private static Object field(Object o,String n)throws ReflectiveOperationException{
        Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);
    }
    private static byte[] account(boolean observe){
        try{
            Object pref=type("okhttp3.internal.platform.android.g").getMethod("A").invoke(null);
            if(observe){
                Object nativePrefs=field(pref,"a");
                if(nativePrefs instanceof SharedPreferences&&watched!=nativePrefs){
                    if(watched!=null)watched.unregisterOnSharedPreferenceChangeListener(ACCOUNT_LISTENER);
                    watched=(SharedPreferences)nativePrefs;watched.registerOnSharedPreferenceChangeListener(ACCOUNT_LISTENER);
                }
            }
            Object raw=pref.getClass().getMethod("d",String.class,String.class).invoke(pref,"cell","");
            if(!(raw instanceof String)||((String)raw).trim().isEmpty())return null;
            return MessageDigest.getInstance("SHA-256").digest(((String)raw).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }catch(Exception|LinkageError e){return null;}
    }
    private static boolean same(byte[] a,byte[] b){return a!=null&&b!=null&&MessageDigest.isEqual(a,b);}
    private static boolean valid(Run r){return r!=null&&r==current&&r.generation==generation&&running&&foreground&&homeResumed&&RuntimePreferences.showDashboard()&&same(r.account,account(false));}
    private static void invalidate(boolean erase){
        cancelCurrent();generation++;current=null;running=false;snapshot=null;visibleAccount=null;pages=unknown=0;shapes.clear();lastStart=0;
        MAIN.removeCallbacks(START);
        accountEpoch++;
        SpendingHistoryCapture.reset();
        if(erase&&app!=null)IO.execute(()->HistoryCache.clear(app));
        message="Automatic history sync pending";
    }
    private static void cancelCurrent(){
        Run r=current;
        if(r!=null){
            if(r.timeout!=null)MAIN.removeCallbacks(r.timeout);
            if(r.task!=null&&!r.task.isDone())r.task.cancel(true);
        }
    }
    private static void stop(String why){
        cancelCurrent();generation++;running=false;current=null;message=why;notifyUI();
    }
    static List<SpendingLedger.Row> rows(){
        if(!RuntimePreferences.showDashboard()||!same(visibleAccount,account(false))||snapshot==null)return Collections.emptyList();
        return new ArrayList<>(snapshot.rows);
    }
    static boolean hasSnapshot(){return !rows().isEmpty();}
    static boolean scannedWithoutUnparsed(){
        return RuntimePreferences.showDashboard()&&snapshot!=null&&snapshot.timestamp>0&&snapshot.pages>0&&snapshot.unknown==0&&same(visibleAccount,account(false));
    }
    static java.time.LocalDate snapshotDate(){
        if(snapshot!=null&&snapshot.timestamp>0&&same(visibleAccount,account(false)))
            return java.time.Instant.ofEpochMilli(snapshot.timestamp).atZone(SpendingLedger.ZONE).toLocalDate();
        return java.time.LocalDate.now(SpendingLedger.ZONE);
    }
    static String status(){
        if(!RuntimePreferences.showDashboard())return "Disabled";
        if(account(false)==null)return "Sign in to sync orders";
        if(!same(visibleAccount,account(false)))return "Automatic history sync pending";
        return message;
    }
    static String details(){
        if(!RuntimePreferences.showDashboard()||!same(visibleAccount,account(false)))return status();
        return "Blinkit 0.1.0 · "+status()+"\nOrder Again cart: "+LocalCartStrip.diagnostic()+"\nCart glow: "+CartPillGlow.diagnostic()+"\nInsights navigation: "+InsightsNavigation.diagnostic()+"\nRequest stage: "+requestStage+"\nNative model: "+modelKind+"\nRoute type: "+pathKind+"\nRequest method: "+methodKind+"\nHTTP status: "+(httpStatus==0?"Unavailable":String.valueOf(httpStatus))+"\nResponse type: "+responseKind+"\nFailure: "+failure+"\nPages received this run: "+pages+"\nUnparsed candidates: "+unknown+
            "\nCached orders: "+rows().size()+"\nOrders missing year: "+SpendingLedger.missingYears(rows())+"\nYear inference: newest-first sequence, anchored to scan date\nUnresolved order years: "+SpendingLedger.missingYears(SpendingLedger.estimateDates(rows(),snapshotDate()))+"\nSnapshot: "+(snapshot==null?"none":new java.text.SimpleDateFormat("dd MMM, HH:mm",Locale.ENGLISH).format(new Date(snapshot.timestamp)))+
            "\nTotals use delivered order values from available history.\nModel types / redacted field formats:\n"+String.join("\n",shapes);
    }
    private static void start(boolean explicit){
        if(app==null||!foreground||!homeResumed||!RuntimePreferences.showDashboard()||running)return;
        byte[] id=account(true);
        if(id==null){invalidate(true);message="Sign in to sync orders";notifyUI();return;}
        if(visibleAccount!=null&&!same(id,visibleAccount))invalidate(true);
        visibleAccount=id;
        long now=SystemClock.elapsedRealtime();
        // One fresh pass per foreground opening, coalesce rapid re-entry; explicit retry bypasses cooldown.
        if(!explicit&&lastStart!=0&&now-lastStart<30000)return;
        lastStart=now;running=true;pages=unknown=0;shapes.clear();requestStage="Resolve native history";methodKind="Not inspected";responseKind="None";failure="None";httpStatus=0;modelKind="None";pathKind="Not inspected";message="Syncing order history…";
        Run run=new Run(++generation,id);current=run;notifyUI();
        IO.execute(()->{
            HistoryCache.Saved cached=HistoryCache.read(app,id);
            MAIN.post(()->{
                if(!valid(run))return;
                if(cached!=null && HistorySyncPolicy.reuseTail(explicit,cached.pages,cached.unknown,cached.timestamp,System.currentTimeMillis()))
                    run.baseline=cached;
                if(snapshot==null&&cached!=null){snapshot=cached;message="Saved orders · refreshing…";notifyUI();}
                try{
                    Object model=type("com.blinkit.consumerapp.deeplink.modelfetcher.a").getMethod("b",String.class,Map.class,Map.class).invoke(null,ROUTE,null,null);
                    if(model==null)throw new IllegalStateException();
                    String name=model.getClass().getName();
                    Object params=call(model,"n");
                    if(COMPOSE.equals(name)){
                        modelKind="Compose";run.repo=type("com.blinkit.commonwidgetized.compose.repository.helper.d").getConstructor().newInstance();
                    }else if(LEGACY.equals(name)){
                        modelKind="Legacy";run.legacy=true;
                        Class<?> transformer=type("com.zomato.android.locationkit.fetcher.ssid.a");
                        Object t=transformer.getConstructor(byte.class).newInstance((byte)14);
                        run.repo=type("com.blinkit.commonwidgetized.ui.ui.repository.helper.b").getConstructor(Class.class,transformer)
                            .newInstance(type("com.blinkit.commonwidgetized.ui.repository.api.a"),t);
                    }else{stop("Native history model unsupported · open history");return;}
                    fetch(run,params);
                }catch(Exception|LinkageError e){recordFailure(e);stop("Native history unavailable · retry sync");}
            });
        });
    }
    private static final class Run{
        final long generation;final byte[] account;final HistorySyncPolicy guard=new HistorySyncPolicy();
        final SpendingLedger ledger=new SpendingLedger();final Set<String> ids=new HashSet<>();
        Object repo;int kind,unknown,pages;boolean legacy;
        HistoryCache.Saved baseline;
        Future<?> task;Runnable timeout;
        volatile String workerStage="Not started";
        Run(long g,byte[] a){generation=g;account=a.clone();}
    }
    private static Object identityProxy(Class<?> iface,InvocationHandler h){
        return Proxy.newProxyInstance(iface.getClassLoader(),new Class<?>[]{iface},(p,m,a)->{
            switch(m.getName()){
                case "hashCode":return System.identityHashCode(p);
                case "equals":return a!=null&&a.length==1&&a[0]==p;
                case "toString":return "CommunityHistoryContinuation";
                default:return h.invoke(p,m,a);
            }
        });
    }
    private static void fetch(Run run,Object params){
        if(!valid(run)){if(run==current)stop("Sync paused");return;}
        try{
            if(params==null||!PARAM.equals(params.getClass().getName())){stop("Unsupported history page");return;}
            requestStage=run.pages==0?"Validate first page":"Validate next page";
            Object initialUrl=call(params,"getUrl");
            if(!(initialUrl instanceof String)||!HistorySyncPolicy.route((String)initialUrl)){stop("History path unsupported");return;}
            // Exact stock VM rg() preparation. Both VMs call static helpers/e.h;
            // legacy CwViewModel additionally calls ui/utils/e.e, converting the
            // widgetized deeplink into the stock layout route. No fabricated
            // parameters, headers, credentials or alternate endpoint.
            requestStage="Prepare stock history parameters";
            Object prepared=type("com.blinkit.quickdelivery.common.helpers.e").getMethod("h",type(PARAM)).invoke(null,params);
            if(run.legacy&&prepared!=null)
                prepared=type("com.blinkit.commonwidgetized.ui.utils.e").getMethod("e",type(PARAM)).invoke(null,prepared);
            if(prepared==null||!PARAM.equals(prepared.getClass().getName())){stop("Native history parameters unavailable");return;}
            final Object nativeParams=prepared;
            Object url=call(nativeParams,"getUrl"),verb=call(nativeParams,"v");
            pathKind=HistorySyncPolicy.routeKind(url instanceof String?(String)url:null);
            // Native resolver's 0xf6 mask and Pagination.f's 0xfe mask both
            // default requestMethod to null. It is a valid stock default.
            if(verb!=null&&!(verb instanceof Enum)){methodKind="Unexpected type";stop("History request method type unsupported");return;}
            String method=verb==null?null:((Enum<?>)verb).name();
            methodKind=method==null?"Native default (null)":HistorySyncPolicy.method(method)?method:"Unsupported";
            String rejection=HistorySyncPolicy.rejection(url instanceof String?(String)url:null,method);
            if(rejection!=null){stop(rejection);return;}
            requestStage="Prepare native repository request";
            // No raw URL, cursor, parameters or server content retained in diagnostics.
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(nativeParams.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            if(!run.guard.accept(android.util.Base64.encodeToString(digest,android.util.Base64.NO_WRAP))){
                stop("History sync stopped at page safety limit or repeated cursor");return;
            }
            // APK classes4.dex: a0.C(Function2) delegates to a0.D with
            // EmptyCoroutineContext. E installs its event loop, creates a
            // native blocking coroutine/Job, starts the suspend function and
            // waits for completion. Run this exclusively on the IO executor.
            // Unlike the Alpha 8 manual resume bridge, the runtime owns the
            // context, interception and cancellation of this suspend call.
            Class<?> function=type("kotlin.jvm.functions.Function2");
            Class<?> impl=type("kotlin.coroutines.jvm.internal.ContinuationImpl");
            // Stock BaseApiVMImpl suspend operation calls repository interface i().
            // Its o.x implementation runs F()/z() to prepare native request body
            // before reaching y(). Alpha 9 skipped this entire preparation.
            Method request=type("com.blinkit.commonwidgetized.core.repository.m").getMethod("i",type(PARAM),type("com.blinkit.commons.core.models.CacheParams"),boolean.class,type("kotlin.coroutines.d"));
            Method runner=type("kotlinx.coroutines.a0").getMethod("D",function);
            Object operation=identityProxy(function,(p,m,args)->{
                run.workerStage="Native coroutine invoked";
                if(!"F".equals(m.getName())||args==null||args.length!=2||!impl.isInstance(args[1]))throw new IllegalStateException();
                run.workerStage="Stock repository i";
                // No cache parameters: perform the ordinary fresh history read.
                try{return request.invoke(run.repo,nativeParams,null,false,args[1]);}
                catch(InvocationTargetException e){throw e.getCause();}
            });
            requestStage="Await native coroutine";
            java.util.concurrent.atomic.AtomicBoolean done=new java.util.concurrent.atomic.AtomicBoolean();
            Runnable timeout=()->{
                if(done.compareAndSet(false,true)&&valid(run)){
                    requestStage=run.workerStage;
                    failure="Timeout";
                    stop("History request timed out · retry sync");
                }
            };
            run.timeout=timeout;MAIN.postDelayed(timeout,30000);
            run.task=IO.submit(()->{
                try{
                    run.workerStage="Start native runBlocking";
                    Object result=runner.invoke(null,operation);
                    run.workerStage="Parse native response";
                    if(done.get())return;
                    SpendingHistoryCapture.ParsedPage parsed=SpendingHistoryCapture.parsePage(result);
                    if(done.compareAndSet(false,true))MAIN.post(()->{
                        MAIN.removeCallbacks(timeout);
                        if(run==current){run.task=null;run.timeout=null;}
                        if(valid(run))received(run,result,parsed);
                        else if(run==current)stop("Sync paused");
                    });
                }catch(Exception|LinkageError e){
                    if(done.compareAndSet(false,true))MAIN.post(()->{
                        MAIN.removeCallbacks(timeout);
                        if(run==current){run.task=null;run.timeout=null;}
                        if(valid(run)){
                            requestStage=run.workerStage;
                            recordFailure(e);
                            stop(failureMessage());
                        }else if(run==current)stop("Sync paused");
                    });
                }
            });
        }catch(Exception|LinkageError e){recordFailure(e);stop("Native history request unavailable · retry sync");}
    }
    private static void recordFailure(Throwable error){
        failure=HistoryFailure.describe(error);
        httpStatus=HistoryFailure.httpStatus(error);
    }
    private static String failureMessage(){
        if(httpStatus==401||httpStatus==403)return "History request declined (HTTP "+httpStatus+") · open native history";
        if(httpStatus==429)return "History rate limited (HTTP 429) · try later";
        if(httpStatus!=0)return "History request failed (HTTP "+httpStatus+") · tap sync details";
        return "Native history request failed · tap sync details";
    }

    private static void received(Run run,Object result,SpendingHistoryCapture.ParsedPage page){
        if(!valid(run))return;
        try{
            requestStage="Parse native response";
            // Only fixed native type labels; never print result.toString(),
            // raw URLs, exception messages, order payloads or credentials.
            String cls=result==null?"":result.getClass().getName();
            responseKind=cls.equals("com.blinkit.commonwidgetized.compose.models.page.response.CwPageResponseV2")?"Compose page":
                cls.equals("com.blinkit.commonwidgetized.ui.models.page.response.CwPageResponse")?"Legacy page":
                cls.startsWith("kotlin.Result")?"Kotlin failure":result==null?"Null":"Unsupported type";
            if("kotlin.Result$Failure".equals(cls)){
                Object error=field(result,"exception");
                if(error instanceof Throwable)recordFailure((Throwable)error);
                stop(failureMessage());return;
            }
            if(page==null){stop("History response unsupported or unsuccessful · "+responseKind);return;}
            if(page.kind!=0&&run.kind!=0&&page.kind!=run.kind){stop("History data format changed during sync");return;}
            if(run.kind==0)run.kind=page.kind;
            for(SpendingLedger.Row row:page.rows)run.ids.add(row.id);
            if(run.ids.size()>HistorySyncPolicy.MAX_ROWS){stop("History row safety limit reached");return;}
            run.ledger.merge(page.rows);run.pages++;run.unknown+=page.unknown;
            pages=run.pages;unknown=run.unknown;shapes.addAll(page.shapes);while(shapes.size()>48)shapes.pollLast();
            // Render a first page promptly. Subsequent page progress can
            // update the status without rebuilding every dashboard card.
            if(snapshot==null){
                List<SpendingLedger.Row> first=run.ledger.delivered();
                if(!first.isEmpty())snapshot=new HistoryCache.Saved(first,0,pages,unknown,run.kind);
            }
            Object next=page.pagination;
            boolean end=next==null;
            if(!end){
                Object nextParams=field(next,"nextApiParams"),nextUrl=field(next,"nextUrl");
                end=nextParams==null&&(nextUrl==null||"".equals(nextUrl));
            }
            if(!end&&run.baseline!=null&&run.kind!=0&&run.kind==run.baseline.kind&&unknown==0){
                List<SpendingLedger.Row> merged=run.ledger.refreshedPrefix(run.baseline.rows,HistorySyncPolicy.MAX_ROWS);
                if(merged!=null){
                    snapshot=new HistoryCache.Saved(merged,System.currentTimeMillis(),pages,0,run.kind);
                    requestStage="Matched recent full scan";
                    stop("Recent orders refreshed · older orders cached");return;
                }
            }
            if(end){
                List<SpendingLedger.Row> loaded=run.ledger.delivered();
                if(loaded.isEmpty()){
                    // An unrecognized/empty payload must not overwrite valid previous data
                    // or masquerade as a certified zero lifetime spend.
                    if(snapshot!=null&&snapshot.timestamp==0)snapshot=null;
                    requestStage="Native pagination reached end";
                    stop("History scanned · no supported delivered orders");return;
                }
                HistoryCache.Saved saved=new HistoryCache.Saved(loaded,System.currentTimeMillis(),pages,unknown,run.kind);
                snapshot=saved;byte[] id=run.account.clone();
                // Recheck account and feature before writing; encrypted AAD prevents
                // cross-account reads even if the account changes during the write.
                IO.execute(()->{if(RuntimePreferences.showDashboard()&&same(id,account(false)))HistoryCache.write(app,id,saved);});
                requestStage="Native pagination reached end";
                stop("History scanned · "+loaded.size()+" delivered orders");return;
            }
            message="Syncing · "+pages+" pages";notifyUI();
            Object nextParams=call(next,"f");
            // Native next-page params only; no generated offsets or parallel flood.
            MAIN.postDelayed(()->{if(valid(run))fetch(run,nextParams);},350);
        }catch(Exception|LinkageError e){recordFailure(e);stop("History parsing stopped · retry sync");}
    }
}
