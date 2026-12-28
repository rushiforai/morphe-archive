package e.e.a;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

/** Minimal app-owned boundary for an authorized service WebView.
 * Chromium owns ordinary HTTPS resource transport, redirects, methods, cookies,
 * CORS and CSP. This class never opens a connection or supplies credentials.
 */
final class WebResourcePolicy265 {
    private static final int ALLOW=0,URL=1,HOST=2,METHOD=4,CREDENTIAL=6;
    private WebResourcePolicy265(){}
    // publicWeb already rejects IP literals, local/reserved TLDs, malformed
    // names, non-HTTPS, userinfo and alternate ports. Retain exact authority too.
    private static boolean safe(URI u){
        if(!MyPageBrowse266.publicWeb(u))return false;
        String h=MyPageWebPolicy299.host(u),a=u.getRawAuthority();
        return h!=null&&a!=null&&(a.equalsIgnoreCase(h)||(u.getPort()==443&&a.equalsIgnoreCase(h+":443")));
    }
    private static boolean start(URI u){return safe(u)&&(MyPageBrowse266.service(u)||(MyPageWebPolicy299.profile(u)&&path(cleanPath(u),"/my/profile")));}
    private static boolean firstParty(String h){return "nicovideo.jp".equals(h)||(h!=null&&h.endsWith(".nicovideo.jp"));}
    private static boolean account(URI u){return "account.nicovideo.jp".equals(MyPageWebPolicy299.host(u));}
    private static boolean path(String raw,String prefix){return raw!=null&&(raw.equals(prefix)||raw.startsWith(prefix+"/"));}
    private static String cleanPath(URI u){
        String p=u.getPath();if(p==null)return "/";
        for(int i=0;i<p.length();i++){char c=p.charAt(i);if(c=='\\'||c<32||c==127)return null;}
        try{String normalized=new URI(null,null,p.replaceAll("/{2,}","/"),null).normalize().getPath();return normalized==null||normalized.contains("/../")||normalized.endsWith("/..")?null:normalized;}catch(URISyntaxException e){return null;}
    }
    private static boolean accountResource(URI initial,URI target){
        if(!MyPageWebPolicy299.profile(initial))return false;
        // A native login is never replaced by an arbitrary embedded login.
        String p=cleanPath(target);
        return p!=null&&!MyPageWebPolicy299.loginPage(target)&&!path(p,"/login")&&!path(p,"/spa/login");
    }
    private static boolean token(String v){if(v==null||v.isEmpty()||v.length()>128)return false;
        for(int i=0;i<v.length();i++){
            char c=v.charAt(i);
            if(!(c>='0'&&c<='9'||c>='A'&&c<='Z'||c>='a'&&c<='z'||"!#$%&'*+-.^_`|~".indexOf(c)>=0))return false;
        }return true;
    }
    static boolean method(String m){return token(m)&&!"CONNECT".equalsIgnoreCase(m)&&!"TRACE".equalsIgnoreCase(m)&&!"TRACK".equalsIgnoreCase(m);}
    private static boolean protectedName(String name){
        return "user_session".equalsIgnoreCase(name)||"user_session_secure".equalsIgnoreCase(name);
    }
    private static boolean credentialHeader(String name){
        return "Authorization".equalsIgnoreCase(name)||"Proxy-Authorization".equalsIgnoreCase(name)||
                "User-Session".equalsIgnoreCase(name)||"User-Session-Secure".equalsIgnoreCase(name)||
                "X-User-Session".equalsIgnoreCase(name)||"X-User-Session-Secure".equalsIgnoreCase(name)||
                "X-Niconico-Session".equalsIgnoreCase(name)||"X-Niconico-Session-Token".equalsIgnoreCase(name)||
                "X-Niconico-User-Session".equalsIgnoreCase(name)||"X-Niconico-Auth-Token".equalsIgnoreCase(name)||
                "X-Niconico-Token".equalsIgnoreCase(name)||protectedName(name);
    }
    // Compare only protected cookie/query NAMES, never copy values or reject
    // generic CDN 'token' query parameters and ordinary third-party cookies.
    private static boolean sessionPair(String s){
        if(s==null||s.isEmpty())return false;int n=s.length(),p=0;
        while(p<n){int end=p;while(end<n&&s.charAt(end)!=';'&&s.charAt(end)!=',')end++;
            int a=p,b=end;while(a<b&&(s.charAt(a)==' '||s.charAt(a)=='\t'))a++;
            int eq=a;while(eq<b&&s.charAt(eq)!='=')eq++;
            int keyEnd=eq;while(keyEnd>a&&(s.charAt(keyEnd-1)==' '||s.charAt(keyEnd-1)=='\t'))keyEnd--;
            if(eq<b&&((keyEnd-a==12&&s.regionMatches(true,a,"user_session",0,12))||(keyEnd-a==19&&s.regionMatches(true,a,"user_session_secure",0,19))))return true;
            p=end+1;
        }return false;
    }
    private static boolean protectedQuery(URI uri){
        // Split raw parameter pairs first. Decode only bounded key names; an
        // encoded separator in a signed value is not another parameter.
        String q=uri.getRawQuery();if(q==null)return false;int p=0,n=q.length();
        while(p<n){int end=p;while(end<n&&q.charAt(end)!='&'&&q.charAt(end)!=';')end++;
            int eq=p;while(eq<end&&q.charAt(eq)!='=')eq++;
            int len=eq-p;
            if(eq<end&&len>0&&len<=57){
                String k=q.substring(p,eq);
                if(k.indexOf('%')>=0)try{k=java.net.URLDecoder.decode(k,"UTF-8");}catch(java.io.UnsupportedEncodingException|IllegalArgumentException invalid){return true;}
                if(protectedName(k))return true;
            }
            p=end+1;
        }return false;
    }
    private static boolean control(String value){for(int i=0;i<value.length();i++){char c=value.charAt(i);if(c<32&&c!='\t'||c==127)return true;}return false;}
    private static int externalHeaders(Map<?,?> headers){
        // WebResourceRequest may omit some stack-generated headers. Do not
        // treat this as proof of zero credentials: CookieManager's actual
        // host-only Secure HttpOnly scope remains the primary protection.
        if(headers==null)return ALLOW;
        for(Map.Entry<?,?> e:headers.entrySet()){
            Object k=e.getKey(),v=e.getValue();if(!(k instanceof String)||!(v instanceof String))return CREDENTIAL;
            String name=(String)k,value=(String)v;
            if(!token(name)||control(value)||credentialHeader(name))return CREDENTIAL;
            if("Cookie".equalsIgnoreCase(name)&&sessionPair(value))return CREDENTIAL;
            if("Access-Control-Request-Method".equalsIgnoreCase(name)&&!method(value.trim()))return METHOD;
            if("Access-Control-Request-Headers".equalsIgnoreCase(name)){
                for(String item:value.split(",",-1)){
                    String requested=item.trim();if(!token(requested)||credentialHeader(requested))return CREDENTIAL;
                    // Fetch disallows script-supplied Cookie. Do not preflight
                    // an explicit cross-origin Cookie header as a custom header.
                    if("Cookie".equalsIgnoreCase(requested))return CREDENTIAL;
                }
            }
        }return ALLOW;
    }
    private static int decide(URI initial,URI target,boolean main,String verb,Map<?,?> headers){
        if(!start(initial))return HOST;
        if(!safe(target))return URL;
        if(!method(verb))return METHOD;
        if(main){
            if(!MyPageBrowse266.navigation(initial,target))return HOST;
            // Profile remains an expressly approved account surface only.
            if(account(target)&&!path(cleanPath(target),"/my/profile"))return HOST;
            return ALLOW;
        }
        if(account(target)&&!accountResource(initial,target))return HOST;
        // A public DNS origin can load ordinary resources/fetches, not become
        // a trust target for an explicitly transferred Niconico credential.
        if(!firstParty(MyPageWebPolicy299.host(target))){
            if(protectedQuery(target))return CREDENTIAL;
            try{return externalHeaders(headers);}catch(RuntimeException malformed){return CREDENTIAL;}
        }
        return ALLOW;
    }
    static boolean main(URI initial,URI target,String method){return decide(initial,target,true,method,null)==ALLOW;}
    static boolean resource(URI initial,URI target,String method,Map<?,?> headers){return decide(initial,target,false,method,headers)==ALLOW;}
    static boolean resourceRequest(URI initial,URI target,String method,android.webkit.WebResourceRequest request){
        if(request==null)return false;
        // Android may allocate/copy a request header map. First-party
        // requests don't need foreign-credential inspection.
        try{return resource(initial,target,method,firstParty(MyPageWebPolicy299.host(target))?null:request.getRequestHeaders());}catch(RuntimeException e){return false;}
    }
    static boolean network(URI initial,URI target,boolean main,String method){return decide(initial,target,main,method,null)==ALLOW;}
    // Called only for an actual rejected request. If URL/method/scope alone
    // permits it, the real request's header boundary is what differed. The
    // report contains neither headers nor their values.
    static int observedBlock(URI initial,URI target,boolean main,String method){
        int code=decide(initial,target,main,method==null?"GET":method,null);
        return code==ALLOW?(main?HOST:CREDENTIAL):code;
    }
}
