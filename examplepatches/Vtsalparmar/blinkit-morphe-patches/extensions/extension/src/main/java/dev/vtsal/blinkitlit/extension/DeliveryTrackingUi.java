package dev.vtsal.blinkitlit.extension;

import android.content.Context;
import android.content.ContextWrapper;
import android.view.View;
import java.lang.reflect.Field;
import java.util.List;

/** Scoped to the stock active delivery screen; never edits order/payment data. */
public final class DeliveryTrackingUi {
    private static final String ACTIVITY="com.blinkit.quickdelivery.quickDeliveryCrystalPage.view.CrystalActivity";
    private static final String V2="com.blinkit.commons.ui.ui.snippets.crystalMapSnippetV2.CrystalMapSnippetV2Data";
    private static final String RESPONSE="com.blinkit.commons.ui.base.data.CrystalResponseV2";
    private static final String CW_ACTIVITY="com.blinkit.quickdelivery.quickDeliveryCrystalPage.view.cwtrackorder.CwTrackOrderActivity";
    private DeliveryTrackingUi(){}
    static boolean isTracking(View view){return trackingScreen(view,false);}
    private static boolean trackingScreen(View view,boolean includeCw){
        Context c=view.getContext();
        for(int i=0;c!=null&&i<16;i++){
            if(ACTIVITY.equals(c.getClass().getName())||includeCw&&CW_ACTIVITY.equals(c.getClass().getName()))return true;
            if(!(c instanceof ContextWrapper))break;
            Context next=((ContextWrapper)c).getBaseContext();if(next==c)break;c=next;
        }
        return false;
    }
    private static Field field(Object o,String name) throws ReflectiveOperationException{
        for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{
            Field f=c.getDeclaredField(name);f.setAccessible(true);return f;
        }catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(name);
    }
    private static Object get(Object o,String name){
        if(o==null)return null;
        try{return field(o,name).get(o);}catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return null;}
    }
    public static void cleanMapSnippet(Object holder,Object model){
        if(!(holder instanceof View)||model==null||!V2.equals(model.getClass().getName()))return;
        TrackingCardLayout.watch((View)holder);
        if(!trackingScreen((View)holder,true)||get(model,"mapData")==null)return;
        // Let the stock motion layout own initial height, expansion and scrolling.
        // setData handles an absent pager and clears recycled carousel views.
        try{
            Object pager=get(model,"bCarouselData");
            if(DeliveryPromotionPolicy.promoPager(pager))
                field(model,"bCarouselData").set(model,null);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    public static Object filterObserver(Object observer,Object value){
        if(value==null||observer==null)return value;
        // The injected call is only in CrystalFragmentV3's scoped observer.
        try{
            if(RESPONSE.equals(value.getClass().getName())){
                DeliveryPromotionPolicy.filterBanners(value);
                for(String name:new String[]{"items","headerItems"}){
                    Object rows=get(value,name);
                    if(rows instanceof List){
                        List<?> filtered="headerItems".equals(name)?DeliveryPromotionPolicy.filterHeader((List<?>)rows):DeliveryPromotionPolicy.filter((List<?>)rows);
                        if(filtered!=rows)field(value,name).set(value,filtered);
                    }
                }
            }else if("com.blinkit.commonwidgetized.ui.models.page.response.CwPageResponse".equals(value.getClass().getName())){
                DeliveryPromotionPolicy.filterTrackingPage(value);
            }else if(value instanceof List){
                return DeliveryPromotionPolicy.filter((List<?>)value);
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        return value;
    }
}
