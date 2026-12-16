package dev.vtsal.blinkitlit.extension;

import android.app.Activity;
import java.util.Map;

/** Reuse the native authenticated model and fragment factory; never launch an activity. */
public final class OrderHistoryNavigation {
    private static final String CONTROLLER="com.blinkit.consumerapp.ui.bottomnavbar.f";
    private static final String TAB="com.blinkit.quickdelivery.config.models.PrimaryConfigData$BottomNavBarData$TabData";
    private static final String ROUTE="grofers://widgetized/order_history?requires_login=true";
    private static final String CW_MODEL="com.blinkit.commonwidgetized.ui.ui.view.activity.CwActivity$CwModel";
    private static final String COMPOSE_MODEL="com.blinkit.commonwidgetized.compose.screens.activity.ComposeCwActivity$ComposeCwActivityModel";
    private static final String CW_FRAGMENT="com.blinkit.commonwidgetized.ui.ui.view.fragment.CwFragment";
    private static final String COMPOSE_FRAGMENT="com.blinkit.commonwidgetized.compose.screens.fragment.ComposeCwFragment";
    private static volatile String diagnostic="Not attempted in this app session";
    public static String status(){return diagnostic;}
    private static void report(String stage){
        diagnostic=stage;
        android.util.Log.i("BlinkitCommunityOrders",stage);
    }
    private static Object fallback(Object stock,String reason){
        report("Stock fallback: "+reason);return stock;
    }
    private static boolean expectedHistory(Object url){
        // The stock widgetized resolver may retain the complete deeplink in
        // ApiParams.url; its request layer performs the native URL conversion.
        return ROUTE.equals(url) || "/v1/layout/order_history".equals(url) ||
            "/v2/layout/order_history".equals(url) || "v1/layout/order_history".equals(url) ||
            "v2/layout/order_history".equals(url);
    }
    private OrderHistoryNavigation(){}
    private static boolean orderAgain(Object tab)throws ReflectiveOperationException{
        for(String method:new String[]{"v2","y2"}){
            Object state=tab.getClass().getMethod(method).invoke(tab);
            if(state==null)continue;
            Object title=state.getClass().getMethod("getTitle").invoke(state);
            if(title==null)continue;
            Object value=title.getClass().getMethod("c3").invoke(title);
            if(value instanceof String && "Order Again".equalsIgnoreCase(((String)value).trim()))return true;
        }
        return false;
    }
    public static Object embedded(Object controller,Object tab,Object stock){
        if(stock==null||controller==null||tab==null||
            !CONTROLLER.equals(controller.getClass().getName())||!TAB.equals(tab.getClass().getName()))return stock;
        String stage="tab identification";
        try{
            if(!orderAgain(tab))return stock;
            report("Order Again matched");
            stage="host";
            Object host=controller.getClass().getMethod("a").invoke(controller);
            if(!(host instanceof Activity))return fallback(stock,"host unavailable");
            Activity a=(Activity)host;
            if(a.isFinishing()||a.isDestroyed()||!"com.blinkit.home.HomeActivity".equals(a.getClass().getName()))return fallback(stock,"host incompatible");
            stage="account check";
            // Same existing account-presence predicate used by the login-required
            // model resolver. Never read, store, expose or modify the account value.
            Object signedIn=Class.forName("com.blinkit.commons.ui.ui.snippets.bImagePreviewSnippet.b")
                .getMethod("c",String.class,String.class).invoke(null,"cell","");
            if(!(signedIn instanceof Integer)||((Integer)signedIn)<=0)return fallback(stock,"native sign-in required");
            stage="native model resolver";
            Object model=Class.forName("com.blinkit.consumerapp.deeplink.modelfetcher.a")
                .getMethod("b",String.class,Map.class,Map.class).invoke(null,ROUTE,null,null);
            if(model==null)return fallback(stock,"native model unavailable");
            String kind=model.getClass().getName();
            if(!CW_MODEL.equals(kind)&&!COMPOSE_MODEL.equals(kind))return fallback(stock,"model type not supported");
            stage="history URL validation";
            // Reject any unexpected model or layout, including a login model.
            Object params=model.getClass().getMethod("o").invoke(model);
            if(params==null)return fallback(stock,"model has no request parameters");
            Object url=params.getClass().getMethod("getUrl").invoke(params);
            if(!expectedHistory(url))return fallback(stock,"history URL not recognized");
            stage="native fragment factory";
            Class<?> transition=Class.forName("com.blinkit.commons.core.models.ScreenTransitionData");
            Object fragment=model.getClass().getMethod("I3",Boolean.class,transition).invoke(model,Boolean.FALSE,null);
            if(fragment==null)return fallback(stock,"native fragment unavailable");
            String name=fragment.getClass().getName();
            if(!CW_FRAGMENT.equals(name)&&!COMPOSE_FRAGMENT.equals(name))return fallback(stock,"fragment type not supported");
            if(!Class.forName("androidx.fragment.app.Fragment").isInstance(fragment))return fallback(stock,"not a native Fragment");
            EmbeddedHistoryInsets.mark(fragment);
            LocalCartStrip.attachHistoryController(a,controller);
            report("Native history fragment created: "+(ROUTE.equals(url)?"widgetized route":"layout route"));
            return fragment;
        }catch(ReflectiveOperationException | RuntimeException | LinkageError ignored){return fallback(stock,stage+" failed");}
    }
}
