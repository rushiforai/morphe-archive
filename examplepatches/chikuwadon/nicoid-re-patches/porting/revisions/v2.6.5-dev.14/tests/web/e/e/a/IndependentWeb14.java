package e.e.a;
import java.net.URI;
import java.util.*;
import java.lang.reflect.Proxy;
/** Actual new policy method execution; fixture route primitives, no network or real credentials. */
final class IndependentWeb14 {
 static int checks,failed;
 static void check(boolean expected,boolean got,String name){checks++;if(expected!=got){failed++;System.out.println("FAIL "+name+" expected="+expected+" got="+got);}}
 static URI u(String s){try{return s==null?null:new URI(s);}catch(Exception e){return null;}}
 static final URI C=u("https://koken.nicovideo.jp/campaign/1"), I=u("https://blog.nicovideo.jp/niconews/"),
    P=u("https://account.nicovideo.jp/my/profile"), E=u("https://cdn.example.net/video"),N=u("https://nvapi.nicovideo.jp/v1/resource");
 static Map<String,String> h(String... pairs){Map<String,String> m=new LinkedHashMap<>();for(int n=0;n<pairs.length;n+=2)m.put(pairs[n],pairs[n+1]);return m;}
 static void mainTest(boolean a,URI i,URI t,String method,String s){check(a,WebResourcePolicy265.main(i,t,method),s);}
 static void res(boolean a,URI i,URI t,String method,Map<?,?> headers,String s){check(a,WebResourcePolicy265.resource(i,t,method,headers),s);}
 public static void main(String[] args){
  for(String m:new String[]{"GET","HEAD","POST","OPTIONS","PATCH","PUT","DELETE"}) {
   check(true,WebResourcePolicy265.method(m),"valid "+m);
   mainTest(true,C,N,m,"official navigation "+m);
   res(true,C,E,m,Collections.emptyMap(),"ordinary HTTPS "+m);
   res(true,C,N,m,h("Authorization","fixture"),"official auth "+m);
  }
  for(String m:new String[]{null,"","CONNECT","connect","TRACE","TrAcE","TRACK","GET\r","POST\n"," G ET","GET; bad"}) {
   check(false,WebResourcePolicy265.method(m),"unsafe HTTP verb");
   res(false,C,E,m,null,"deny unsafe request method");
  }
  mainTest(true,P,P,"GET","approved profile main");
  res(true,P,u("https://account.nicovideo.jp/my/profile/avatar"),"POST",null,"approved profile own resource");
  mainTest(false,P,u("https://account.nicovideo.jp/login"),"GET","profile main not replaced with login");
  mainTest(false,u("https://account.nicovideo.jp/login"),P,"GET","login initial forbidden");
  res(false,P,u("https://account.nicovideo.jp/login"),"POST",null,"profile login resource denied");
  res(false,P,u("https://account.nicovideo.jp/%6cogin"),"POST",null,"encoded login denied");
  res(false,P,u("https://account.nicovideo.jp/foo/../login"),"POST",null,"normalized login denied");
  res(false,C,u("https://account.nicovideo.jp/my/profile"),"GET",null,"campaign cannot read profile");
  mainTest(false,C,u("https://nicovideo.jp.evil.com/a"),"GET","lookalike suffix main forbidden");
  mainTest(false,I,u("https://evilnicovideo.jp/a"),"GET","missing suffix boundary forbidden");
  mainTest(false,C,E,"GET","third party main forbidden");
  for(String url:new String[]{"file:///data/local/tmp/private","content://private/data","javascript:1","http://cdn.example.net/","https://127.0.0.1/","https://[::1]/","https://localhost/","https://foo.internal/","https://foo.local/","https://cdn.example.net:8443/","https://cdn.example.net:0443/","https://cdn.example.net./","https://user@cdn.example.net/","https://cdn.example.net:/","https://cdn.example.net\\foo"})res(false,C,u(url),"GET",null,"invalid or local URL");
  res(false,E,E,"GET",null,"unapproved initial even public URL");
  res(true,C,u("https://cdn.example.net:443/"),"GET",null,"canonical 443");
  res(true,C,u("https://cdn.example.net/challenge?token=opaque"),"POST",h("Origin","null","Cookie","challenge=fixture; PREF=demo"),"challenge ordinary origin/cookies");
  res(true,C,u("https://cdn.example.net/path?token=a%26user_session%3Dfixture"),"GET",null,"signed value with encoded separator not session parameter");
  res(false,C,u("https://cdn.example.net/path?%75ser_session=fixture"),"GET",null,"encoded protected query name denied");
  res(false,C,u("https://cdn.example.net/path?user_session_secure=fixture"),"GET",null,"protected query name denied");
  for(String name:new String[]{"Authorization","aUtHoRiZaTiOn","Proxy-Authorization","USER_SESSION","X-User-Session-Secure","X-Niconico-Session-Token"}){
    res(false,C,E,"GET",h(name,"fixture"),"external credential header "+name);
    res(false,C,E,"OPTIONS",h("Access-Control-Request-Headers","accept, "+name),"external preflight credential "+name);
  }
  for(String name:new String[]{"X-API-Key","X-Session-Token","X-Access-Token","X-Auth-Token"}) {
   res(true,C,E,"GET",h(name,"third party fixture"),"ordinary third-party specific auth convention "+name);
   res(true,C,E,"OPTIONS",h("Access-Control-Request-Headers","accept,"+name),"third-party preflight "+name);
  }
  android.webkit.WebResourceRequest plain=(android.webkit.WebResourceRequest)Proxy.newProxyInstance(IndependentWeb14.class.getClassLoader(),new Class<?>[]{android.webkit.WebResourceRequest.class},(o,m,args2)->{
   if(m.getName().equals("getRequestHeaders"))return h("Authorization","fixture");return null;
  });
  check(false,WebResourcePolicy265.resourceRequest(C,E,"GET",plain),"real resourceRequest header boundary");
  check(true,WebResourcePolicy265.resourceRequest(C,N,"POST",plain),"first-party native resourceRequest");
  check(false,WebResourcePolicy265.resourceRequest(C,E,"GET",null),"null request refused");
  check(true,WebResourcePolicy265.observedBlock(C,E,false,"GET")==6,"observed header block diagnostic distinction");
  check(true,WebResourcePolicy265.observedBlock(C,E,false,"CONNECT")==4,"observed method block diagnostic distinction");
  check(true,WebResourcePolicy265.observedBlock(C,u("http://cdn.example.net/"),false,"GET")==1,"observed URL block diagnostic distinction");
  mainTest(false,P,u("https://account.nicovideo.jp/my/profile/../login"),"GET","profile traversal cannot navigate login");
  res(false,P,u("https://account.nicovideo.jp//spa//login/index.html"),"POST",null,"normalized duplicated-slash login denied");
  res(false,C,E,"POST",h("Cookie","foo=bar; USER_SESSION_SECURE=fixture"),"protected cookie semicolon boundary");
  res(true,C,E,"POST",h("Cookie","foo=user_session=fixture; unrelated=ok"),"session text in ordinary cookie value");
  res(false,C,E,"GET",h("bad name","fixture"),"malformed header name");
  res(false,C,E,"GET",h("X-Test","ok\r\nAuthorization: fixture"),"malformed header value");
  res(true,C,E,"OPTIONS",h("Access-Control-Request-Headers","content-type, x-client-info","Access-Control-Request-Method","PATCH","Origin","https://koken.nicovideo.jp"),"ordinary preflight");
  res(false,C,E,"OPTIONS",h("Access-Control-Request-Method","TRACE"),"unsafe preflight method");
  res(false,C,u("https://evilnicovideo.jp/a"),"GET",h("Authorization","fixture"),"pseudo-suffix resource external");
  res(false,C,E,"GET",h("Cookie","ordinary=ok;user_session=fixture"),"protected external cookie");
  System.out.println("Actual production resource policy independent checks="+checks+" failures="+failed);
  if(failed!=0)throw new AssertionError(failed+" failed");
 }
}
