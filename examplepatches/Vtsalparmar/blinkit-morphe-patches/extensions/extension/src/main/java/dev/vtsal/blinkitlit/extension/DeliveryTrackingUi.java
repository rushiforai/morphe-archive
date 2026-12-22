package dev.vtsal.blinkitlit.extension;

import android.content.Context;
import android.content.ContextWrapper;
import android.view.View;
import android.view.ViewGroup;
import java.lang.reflect.Field;
import java.util.List;
import java.util.WeakHashMap;

/** Scoped to the stock active delivery screen; never edits order/payment data. */
public final class DeliveryTrackingUi {
    private static final String ACTIVITY="com.blinkit.quickdelivery.quickDeliveryCrystalPage.view.CrystalActivity";
    private static final String V2="com.blinkit.commons.ui.ui.snippets.crystalMapSnippetV2.CrystalMapSnippetV2Data";
    private static final String RESPONSE="com.blinkit.commons.ui.base.data.CrystalResponseV2";
    private static final String APPBAR="com.google.android.material.appbar.AppBarLayout";
    private static final WeakHashMap<View,Boolean> OPENED=new WeakHashMap<>();
    private DeliveryTrackingUi(){}
    static boolean isTracking(View view){
        Context c=view.getContext();
        for(int i=0;c!=null&&i<16;i++){
            if(ACTIVITY.equals(c.getClass().getName()))return true;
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
    private static boolean nonempty(Object o){return o instanceof List&&!((List<?>)o).isEmpty();}
    private static boolean activeMap(Object map){
        return map!=null&&"com.blinkit.commons.ui.base.data.MapData".equals(map.getClass().getName())&&
            (nonempty(get(map,"markers"))||nonempty(get(map,"expandedMarkers"))||nonempty(get(map,"paths")));
    }
    private static View findBar(View v,int depth){
        if(v==null||depth>15)return null;
        if(APPBAR.equals(v.getClass().getName()))return v;
        if(v instanceof ViewGroup){
            ViewGroup group=(ViewGroup)v;
            for(int i=0;i<group.getChildCount();i++){View hit=findBar(group.getChildAt(i),depth+1);if(hit!=null)return hit;}
        }
        return null;
    }
    public static void cleanMapSnippet(Object holder,Object model){
        if(!(holder instanceof View)||model==null||!V2.equals(model.getClass().getName()))return;
        View v=(View)holder;
        if(!isTracking(v)||!activeMap(get(model,"mapData")))return;
        try{
            // This native model's three optional media-only slots host the
            // fullscreen promotional carousel. Preserve map/status/header/footer.
            boolean promo=get(model,"bCarouselData")!=null||get(model,"mediaCarousel")!=null||get(model,"mediaContent")!=null;
            if(promo){
                field(model,"bCarouselData").set(model,null);
                field(model,"mediaCarousel").set(model,null);
                field(model,"mediaContent").set(model,null);
            }
            if(!OPENED.containsKey(v)){
                field(holder,"d").setFloat(holder,1f);
                field(model,"expanded").set(model,Boolean.TRUE);
                OPENED.put(v,Boolean.TRUE);
            }
            if(promo)v.post(()->{
                if(!v.isAttachedToWindow()||!isTracking(v))return;
                View bar=findBar(v.getRootView(),0);
                if(bar==null||OPENED.containsKey(bar))return;
                try{
                    bar.getClass().getMethod("setExpanded",boolean.class).invoke(bar,false);
                    OPENED.put(bar,Boolean.TRUE);
                }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            });
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    public static Object filterObserver(Object observer,Object value){
        if(value==null||observer==null)return value;
        // The injected call is only in CrystalFragmentV3's scoped observer.
        try{
            if(RESPONSE.equals(value.getClass().getName())){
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
