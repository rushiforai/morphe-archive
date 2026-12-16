package dev.vtsal.blinkitlit.extension;
import java.net.URI;
import java.util.HashSet;
import java.util.Set;

/** Restrict all extra requests to the native read-only history route.
 * Never follow arbitrary redirects, action/deeplink payloads or other APIs. */
public final class HistorySyncPolicy {
    public static final int MAX_PAGES=200;
    public static final int MAX_ROWS=20000;
    public static boolean reuseTail(boolean explicit,int pages,int unknown,long timestamp,long now){
        return !explicit&&pages>1&&unknown==0&&timestamp>0&&now>=timestamp&&now-timestamp<86400000L;
    }
    private final Set<String> seen=new HashSet<>();
    public static boolean route(String raw){
        if(raw==null||raw.length()>8192)return false;
        try{
            URI u=new URI(raw);
            if(u.getFragment()!=null||u.getUserInfo()!=null)return false;
            String path=u.getRawPath();
            if("grofers".equals(u.getScheme())){
                return "widgetized".equals(u.getRawAuthority())&&"/order_history".equals(path);
            }
            if(u.getScheme()!=null||u.getRawAuthority()!=null)return false;
            return "v1/layout/order_history".equals(path)||"/v1/layout/order_history".equals(path)||
                   "v2/layout/order_history".equals(path)||"/v2/layout/order_history".equals(path);
        }catch(Exception e){return false;}
    }
    // Native ApiParams synthetic constructor (mask 0xf6/0xfe) defaults
    // requestMethod to null. Repository o.y handles it in its stock default
    // branch; Pagination.f also constructs null-method ApiParams from nextUrl.
    // Preserve this native default, not an invented GET or POST override.
    public static String routeKind(String raw){
        if(!route(raw))return "Unsupported";
        if(raw.startsWith("grofers://"))return "Widgetized deeplink";
        return raw.startsWith("/v2/")||raw.startsWith("v2/")?"V2 history layout":"V1 history layout";
    }
    public static boolean method(String method){return method==null||"GET".equals(method)||"POST".equals(method);}
    public static String rejection(String url,String method){
        if(!route(url))return "History path unsupported";
        if(!method(method))return "History request method unsupported";
        return null;
    }
    public boolean accept(String fingerprint){return fingerprint!=null&&seen.size()<MAX_PAGES&&seen.add(fingerprint);}
}
