package dev.vtsal.blinkitlit.extension;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Remove only a positively identified standalone tracking promotion. */
public final class DeliveryPromotionPolicy {
    private DeliveryPromotionPolicy(){}
    private static String normalize(String s){
        return s.toLowerCase(Locale.ROOT).replaceAll("[*_<>&!]", " ").replaceAll("\\s+"," ").trim();
    }
    static boolean voucher(String s){
        String n=normalize(s);
        return n.equals("your free zomato voucher is unlocked")||n.equals("free zomato voucher is unlocked")||
            n.equals("your free zomato voucher is unlocked!");
    }
    static boolean essential(String s){
        String n=normalize(s);
        return n.contains("delivery partner")||n.contains("delivery instructions")||n.contains("arriving in")||
            n.contains("packing your order")||n.contains("order is on the way")||n.contains("share current location")||
            n.contains("order details")||n.contains("contact support")||n.contains("order delivered")||
            n.contains("payment")||n.contains("order cancelled")||n.contains("refund")||n.contains("forgot to add something")||n.contains("add more items")||
            n.contains("track your order")||n.contains("track order")||n.contains("order status")||
            n.contains("delivery address")||n.contains("cancel order")||n.contains("cancel your order")||
            n.contains("view invoice")||n.contains("order summary")||n.contains("delivery otp")||
            n.contains("delivery pin")||n.contains("help with your order")||n.contains("call rider")||n.contains("contact us");
    }
    private static final class Match {
        boolean voucher,essential;int remaining=180;
        final IdentityHashMap<Object,Boolean> seen=new IdentityHashMap<>();
        void read(Object o,int depth){
            if(o==null||o instanceof Number||o instanceof Boolean||o instanceof Enum||depth>7||remaining--<=0)return;
            if(o instanceof String){String s=(String)o;voucher|=voucher(s);essential|=essential(s);return;}
            if(seen.put(o,true)!=null)return;
            if(o instanceof List){for(Object child:(List<?>)o)read(child,depth+1);return;}
            if(o instanceof Map){for(Object child:((Map<?,?>)o).values())read(child,depth+1);return;}
            String name=o.getClass().getName();
            if(name.endsWith(".MapData")||name.contains("CrystalMapSnippet")){essential=true;return;}
            if(!(name.startsWith("com.blinkit.commons.")||name.startsWith("com.zomato.ui.")||
                 name.startsWith("com.blinkit.quickdelivery.")||name.startsWith("com.blinkit.commonwidgetized.")))return;
            for(Class<?> c=o.getClass();c!=null&&c!=Object.class;c=c.getSuperclass()){
                for(Field f:c.getDeclaredFields()){
                    if(Modifier.isStatic(f.getModifiers())||f.isSynthetic())continue;
                    String key=f.getName().toLowerCase(Locale.ROOT);
                    if(key.contains("action")||key.contains("tracking")||key.contains("analytics")||
                        (key.contains("image")&&!key.equals("mediaimage"))||key.contains("color")||key.contains("icon")||key.contains("url"))continue;
                    try{f.setAccessible(true);Object value=f.get(o);
                        if(value instanceof String&&!key.matches(".*(text|title|subtitle|label|description|message|heading|tag).*"))continue;
                        read(value,depth+1);
                    }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
                }
            }
        }
    }
    // These exact models are used by Blinkit's standalone tracking masthead.
    // Do not target generic banners, a whole RecyclerView, or map/status rows.
    private static final String PAGER="com.blinkit.commons.ui.ui.customviews.qdzviewpagerv2.BViewPagerData";
    private static final String MONET="com.blinkit.commons.ui.ui.crystal.monetCarousel.CrystalCarouselData";
    private static final String MEDIA_CARD="com.blinkit.commons.ui.ui.snippets.type68.BVImageTextSnippetType68Data";
    private static final String MONET_CARD="com.blinkit.commons.ui.ui.crystal.monetCarousel.BV2ImageTextSnippetType68Data";
    private static final String LIB_MEDIA_CARD="com.zomato.ui.lib.organisms.snippets.imagetext.v2type68.V2ImageTextSnippetType68Data";
    private static final String CW_ROW="com.blinkit.commonwidgetized.core.models.snippet.CwBaseSnippetModel";
    private static final String CW_STICKY="com.blinkit.commonwidgetized.core.models.page.response.pagelevel.sticky.snippet.CwStickySnippetModel";
    private static final String CW_VM="com.blinkit.quickdelivery.quickDeliveryCrystalPage.view.cwtrackorder.viewmodel.CwTrackOrderViewModel";
    private static final String CW_PAGE="com.blinkit.commonwidgetized.ui.models.page.response.CwPageResponse";
    private static final String CW_RESPONSE="com.blinkit.commonwidgetized.ui.models.response.CwResponse";
    private static boolean type(Object o,String name){return o!=null&&name.equals(o.getClass().getName());}
    private static Field field(Object o,String name) throws ReflectiveOperationException{
        for(Class<?> c=o.getClass();c!=null&&c!=Object.class;c=c.getSuperclass()){
            try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f;}
            catch(NoSuchFieldException ignored){}
        }
        throw new NoSuchFieldException(name);
    }
    private static Object get(Object o,String name){
        if(o==null)return null;
        try{return field(o,name).get(o);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return null;}
    }
    private static Object unwrap(Object o){
        if(type(o,CW_STICKY))o=get(o,"snippet");
        if(type(o,CW_ROW))o=get(o,"data");
        return o;
    }
    private static boolean label(String s){
        String n=normalize(s);
        return n.equals("ad")||n.equals("sponsored")||n.equals("advertisement")||
            n.equals("paid promotion")||n.equals("promoted");
    }
    private static boolean badge(Object o,int depth){
        if(o==null||depth>5)return false;
        if(o instanceof String)return label((String)o);
        if(o instanceof Map){for(Object child:((Map<?,?>)o).values())if(badge(child,depth+1))return true;return false;}
        if(o instanceof List){for(Object child:(List<?>)o)if(badge(child,depth+1))return true;return false;}
        if(!(o.getClass().getName().startsWith("com.blinkit.")||o.getClass().getName().startsWith("com.zomato.ui.")))return false;
        for(String f:new String[]{"tagText","tag","text","title","subtitle","label","topLeftTag","bottomTag","bottomRight","topRight","tagData","textData"})
            if(badge(get(o,f),depth+1))return true;
        return false;
    }
    private static boolean mediaCard(Object o){
        return (type(o,MEDIA_CARD)||type(o,MONET_CARD)||type(o,LIB_MEDIA_CARD))&&get(o,"mediaContent")!=null;
    }
    private static boolean adBadge(Object o){
        for(String f:new String[]{"tag","overlayBadgesData","topRightContainer","topLeftTag","bottomTag"})
            if(badge(get(o,f),0))return true;
        return get(o,"snippetGoogleAdData")!=null;
    }
    private static boolean adCta(Object o){
        return promoButton(get(o,"bottomOverlayButton"))||
            promoButton(get(get(get(o,"mediaContent"),"mediaData"),"bottomOverlayButton"));
    }
    private static boolean promoButton(Object button){
        Object text=get(button,"text");
        if(!(text instanceof String))return false;
        String n=normalize((String)text);
        return n.equals("scratch now")||n.equals("apply now")||n.equals("shop now")||n.equals("buy now")||
            n.equals("know more")||n.equals("learn more")||n.equals("explore now")||
            n.equals("view offer")||n.equals("claim now")||n.equals("visit website")||
            n.equals("install now")||n.equals("download now")||n.equals("play now")||
            n.equals("get offer")||n.equals("claim offer")||n.equals("grab offer")||n.equals("discover now");
    }
    private static boolean essentialCard(Object o){
        Match m=new Match();m.read(o,0);
        return m.essential||m.remaining<=0||get(o,"rightToggleButton")!=null||
            get(o,"ratingSnippetItemData") instanceof List&&!((List<?>)get(o,"ratingSnippetItemData")).isEmpty();
    }
    private static boolean passive(Object o){
        // An unknown actionable page may contain an order control. Keep it.
        if(get(o,"clickAction")!=null||get(o,"bottomOverlayButton")!=null||
           get(o,"secondaryClickAction")!=null||get(o,"rightToggleButton")!=null)return false;
        Object actions=get(o,"secondaryClickActions");
        if(actions instanceof List&&!((List<?>)actions).isEmpty())return false;
        Object media=get(get(o,"mediaContent"),"mediaData");
        return get(media,"clickAction")==null&&get(media,"bottomOverlayButton")==null;
    }
    // Only called for a tracking response or its map holder. Never strip
    // unrecognised media, operational banners or a mixed order-control list.
    static boolean promoPager(Object pager){
        return type(pager,PAGER)&&adRow(pager,true);
    }
    static void filterBanners(Object response){
        Object banner=get(response,"bannerData");
        if(type(banner,"com.blinkit.commons.ui.base.data.BannerData"))
            filterListField(banner,"bannerList",true);
    }
    private static boolean adRow(Object raw,boolean header){
        Object o=unwrap(raw);
        if(header&&type(o,"com.zomato.ui.lib.organisms.snippets.crystal.headerbannertype1.CrystalHeaderBannerDataType1"))
            return !essentialCard(o)&&promoButton(get(o,"buttonData"));
        if(mediaCard(o))return !essentialCard(o)&&(adBadge(o)||adCta(o));
        if(!type(o,PAGER)&&!type(o,MONET))return false;
        Object required=get(o,"mandatoryItemIds");
        if(required instanceof List&&!((List<?>)required).isEmpty())return false;
        Object form=get(o,"formId");
        if(form!=null&&(!(form instanceof String)||!((String)form).trim().isEmpty()))return false;
        Object list=get(o,"items");
        if(!(list instanceof List)||((List<?>)list).isEmpty()||((List<?>)list).size()>60)return false;
        boolean dedicated=type(o,MONET),positive=false,unknown=false,allPassive=true;
        boolean groupBadge=badge(get(o,"overlayBadgeData"),0);
        // The dedicated monetization type is sufficient evidence, but never
        // delete a mixed carousel containing any non-media/essential card.
        for(Object item:(List<?>)list){
            Object card=unwrap(item);
            if(!mediaCard(card)||essentialCard(card))return false;
            if(adBadge(card)||adCta(card))positive=true;
            else {unknown=true;allPassive&=passive(card);}
        }
        Match m=new Match();
        // Inspect the dedicated heading separately from possibly many slides.
        m.read(get(o,"heading"),0);
        if(m.essential||m.remaining<=0)return false;
        if(dedicated||groupBadge)return true;
        // Generic pagers require positive ad evidence. For a tracking header
        // only, allow other inert media-only slides within that same ad pager.
        // Unknown interactive or mixed carousels are left exactly as supplied.
        return positive&&(!unknown||(header&&allPassive));
    }
    public static List<?> filter(List<?> source){return filter(source,false,false);}
    public static List<?> filterHeader(List<?> source){return filter(source,true,false);}
    private static List<?> filter(List<?> source,boolean header,boolean firstHeader){
        if(source==null||source.isEmpty())return source;
        ArrayList<Object> copy=null;
        for(int i=0;i<source.size();i++){
            Object row=source.get(i);
            boolean remove=false;
            try{
                // Retain the previous standalone voucher rule. No global ad
                // or URL matching is done on other order-related models.
                Match m=new Match();m.read(row,0);
                Object content=unwrap(row);
                remove=!type(content,PAGER)&&!type(content,MONET)&&!mediaCard(content)&&
                    m.voucher&&!m.essential&&m.remaining>0;
                if(!remove)remove=adRow(row,header||(firstHeader&&i==0));
            }catch(RuntimeException|LinkageError ignored){}
            if(remove){
                if(copy==null)copy=new ArrayList<>(source.subList(0,i));
            }else if(copy!=null)copy.add(row);
        }
        return copy==null?source:copy;
    }
    private static void filterListField(Object owner,String name,boolean header){
        if(owner==null)return;
        Object value=get(owner,name);
        if(!(value instanceof List))return;
        List<?> original=(List<?>)value;
        List<?> filtered=filter(original,header,"snippets".equals(name));
        if(filtered==original)return;
        try{field(owner,name).set(owner,filtered);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    // Called before stock CW response processing, never on unrelated pages.
    public static void filterCwPage(Object vm,Object page){
        if(type(vm,CW_VM))filterTrackingPage(page);
    }
    // Also used by the legacy CrystalFragmentV3 response observer, which
    // receives CW responses as well as CrystalResponseV2.
    static void filterTrackingPage(Object page){
        if(!type(page,CW_PAGE))return;
        Object response=get(page,"response");
        if(!type(response,CW_RESPONSE))return;
        filterListField(response,"snippets",false);
        Object sticky=get(get(response,"pageLevelComponents"),"sticky");
        filterListField(sticky,"stickyHeaderSnippets",true);
        // Do not touch toolbar, footer, actions, refresh, payment, order or
        // map models. The stock list renderer handles the removed rows.
    }
}
