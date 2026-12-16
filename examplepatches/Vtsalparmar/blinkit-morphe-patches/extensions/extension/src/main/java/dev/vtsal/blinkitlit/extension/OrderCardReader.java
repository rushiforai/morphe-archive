package dev.vtsal.blinkitlit.extension;

import java.lang.reflect.Field;
import java.util.*;

/** Read the native, widgetized order-history card boundary. The exact classes
 * and fields below are present in the Lit 18.43.0 APK. No actions are invoked.
 * Never descend into the product thumbnail/price containers. */
final class OrderCardReader {
    static final String WRAPPER="com.blinkit.commonwidgetized.core.models.snippet.CwBaseSnippetModel";
    static final String VERTICAL="com.blinkit.quickdelivery.ui.snippets.data.VerticalRvContainerData";
    private static final String CRYSTAL="com.blinkit.commons.ui.ui.snippets.type2.CrystalSnippetDataType2";
    private static final String CRYSTAL_ALT="com.zomato.ui.lib.organisms.snippets.crystal.type2.CrystalSnippetDataType2";
    private static final String HEADER="com.blinkit.commons.ui.ui.snippets.typeheader.BImageTextSnippetHeaderType";
    private static final String TEXT="com.zomato.ui.atomiclib.data.text.TextData";
    private static final String TAG="com.zomato.ui.atomiclib.data.TagData";
    private static final String MARKDOWN="com.blinkit.commons.core.models.MarkdownTextData";
    private static final String ACTION="com.zomato.ui.atomiclib.data.action.ActionItemData";
    private static final String DEEPLINK="com.blinkit.commons.ui.base.action.blinkitaction.models.BlinkitDeeplinkActionData";
    private static final String DEEPLINK_ALT="com.zomato.ui.lib.data.action.DeeplinkActionData";
    private static final String TRACKING="com.blinkit.analytics.consumer.models.common.TrackingData";
    private OrderCardReader(){}
    private static boolean is(Object obj,String type){return obj!=null&&type.equals(obj.getClass().getName());}
    private static Object get(Object obj,String name){
        if(obj==null)return null;
        try{Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError e){return null;}
    }
    static boolean orderContainer(Object obj){
        return is(obj,WRAPPER)&&"order_history_container_vr".equals(get(obj,"type"))&&is(get(obj,"data"),VERTICAL);
    }
    static boolean potential(Object obj){return is(obj,VERTICAL)||is(obj,CRYSTAL)||is(obj,CRYSTAL_ALT);}
    static final class Result{
        final SpendingLedger.Row row;final boolean claimed;final String shape;final Set<String> fields;
        Result(SpendingLedger.Row row,boolean claimed,String shape,Set<String> fields){this.row=row;this.claimed=claimed;this.shape=shape;this.fields=fields;}
    }
    static Result read(Object obj){
        boolean scoped=orderContainer(obj);
        if(!scoped&&!potential(obj))return new Result(null,false,"Not an order card",Collections.emptySet());
        OrderCardPolicy.Evidence e=new OrderCardPolicy.Evidence();
        Collector c=new Collector(e,scoped);
        c.visit(obj,0);
        // Fallback for a direct card with the exact verified order-details
        // deeplink. A generic card without that identity is never counted.
        boolean claimed=scoped||e.hasId();
        return new Result(claimed?e.row():null,claimed,(scoped?"Order container":"Card boundary")+" · "+e.shape(),claimed?c.fields:Collections.emptySet());
    }
    private static final class Collector{
        final OrderCardPolicy.Evidence e;final boolean scoped;
        final Set<Object> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        int nodes;
        final Set<String> fields=new TreeSet<>();
        Collector(OrderCardPolicy.Evidence evidence,boolean scoped){e=evidence;this.scoped=scoped;}
        void visit(Object obj,int depth){
            if(obj==null)return;
            if(depth>8||nodes>=256){e.reject();return;}
            if(!seen.add(obj))return;nodes++;
            if(obj instanceof List){
                for(Object child:(List<?>)obj){if(nodes>=256){e.reject();break;}visit(child,depth+1);}return;
            }
            if(is(obj,WRAPPER)){
                if(scoped)tracking(get(obj,"tracking"));
                visit(get(obj,"data"),depth+1);return;
            }
            if(is(obj,VERTICAL)){
                action(get(obj,"clickAction"));actions(get(obj,"secondaryClickActions"));
                visit(get(obj,"items"),depth+1);return;
            }
            if(is(obj,CRYSTAL)||is(obj,CRYSTAL_ALT)){
                action(get(obj,"clickAction"));
                text(get(obj,"title"),"Crystal.title");text(get(obj,"subtitle"),"Crystal.subtitle");text(get(obj,"subtitle2"),"Crystal.subtitle2");tag(get(obj,"titleTag"),"Crystal.titleTag");
                return;
            }
            if(is(obj,HEADER)){
                action(get(obj,"clickAction"));actions(get(obj,"secondaryClickActions"));
                for(String n:new String[]{"titleData","subtitleData","leftUnderlinedSubtitleData"})text(get(obj,n),"Header."+n);
                tag(get(obj,"tagData"),"Header.tagData");tag(get(obj,"rightTagData"),"Header.rightTagData");
                markdown(get(obj,"rightClickableText"),"Header.rightClickableText");markdown(get(obj,"clickableTittleSuffix"),"Header.clickableTitleSuffix");
            }
        }
        void evidence(Object v,String label){
            if(!(v instanceof String)||((String)v).trim().isEmpty())return;
            e.text(v);
            if(fields.size()<16)fields.add("Field "+label+": "+OrderCardPolicy.template(v));
        }
        void text(Object t,String label){
            if(!is(t,TEXT))return;
            Object body=get(t,"text"),prefix=get(t,"prefixText"),suffix=get(t,"suffixText");
            evidence(body,label+".text");evidence(prefix,label+".prefix");evidence(suffix,label+".suffix");
            if(body instanceof String&&(prefix instanceof String||suffix instanceof String))
                evidence((prefix instanceof String?prefix+" ":"")+body+(suffix instanceof String?" "+suffix:""),label+".joined");
            Object tail=get(t,"tailText");
            if(is(tail,TEXT+"$TailTextData"))evidence(get(tail,"text"),label+".tail");
            Object accessibility=get(t,"contentDescription");
            if(is(accessibility,"com.zomato.ui.atomiclib.snippets.AccessibilityVoiceOverData"))
                evidence(get(accessibility,"accessibilityTextToRead"),label+".accessibility");
            action(get(t,"clickAction"));
        }
        void tag(Object t,String label){
            if(is(t,TAG)){text(get(t,"tagText"),label+".tagText");text(get(t,"subtitle"),label+".subtitle");action(get(t,"clickAction"));}
        }
        void markdown(Object t,String label){if(is(t,MARKDOWN)){text(get(t,"textData"),label);action(get(t,"clickAction"));}}
        void actions(Object list){
            if(list instanceof List){int count=0;for(Object a:(List<?>)list){if(++count>32){e.reject();break;}action(a);}}
        }
        void action(Object obj){
            if(!is(obj,ACTION))return;
            Object data=get(obj,"actionData");
            if(is(data,DEEPLINK))e.action(get(data,"deeplink"));
            else if(is(data,DEEPLINK_ALT))e.action(get(data,"url"));
            else if(data instanceof Map){
                Map<?,?> map=(Map<?,?>)data;
                e.action(map.get("deeplink"));e.action(map.get("url"));
            }else if(data instanceof String)e.action(data);
        }
        void tracking(Object t){
            // Exact explicit order_id from the scoped wrapper only. Never
            // read product IDs, cart IDs, arbitrary tracking keys or amounts.
            if(!is(t,TRACKING))return;
            Object obj=get(t,"commonAttributes");
            if(obj instanceof Map){
                Map<?,?> m=(Map<?,?>)obj;
                e.id(m.get("order_id"));e.id(m.get("orderId"));
                if(SpendingLedger.identity(m.get("order_id"))!=null||SpendingLedger.identity(m.get("orderId"))!=null){
                    for(String key:new String[]{"checkout_time","checkoutTime","order_date","orderDate"}){
                        Object v=m.get(key);if(v instanceof String){e.explicitDate(v);if(fields.size()<16)fields.add("Field metadata."+key+": "+OrderCardPolicy.template(v));}
                    }
                    for(String key:new String[]{"order_status","orderStatus"}){
                        Object v=m.get(key);if(v instanceof String){e.explicitStatus(v);if(fields.size()<16)fields.add("Field metadata."+key+": "+OrderCardPolicy.template(v));}
                    }
                }
            }
        }
    }
}
