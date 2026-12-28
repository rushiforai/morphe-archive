package e.e.a;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.http.SslCertificate;
import android.net.http.SslError;
import android.os.Build;
import android.os.SystemClock;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import java.net.URI;
import java.security.MessageDigest;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.TimeZone;
import java.util.WeakHashMap;

/** Correlates framework events without changing any WebView trust or request policy. */
public final class WebTls265 {
    static final int MAIN=1,SUB=2,UNKNOWN=3,STALE=4;
    private static final int LIMIT=48, EVENT_LIMIT=8;
    private static final long WINDOW=120000L;
    private static final WeakHashMap<WebView,State> states=new WeakHashMap<>();
    private WebTls265(){}
    private static synchronized State tracked(WebView view,boolean create){
        if(view==null)return null;State s=states.get(view);
        if(s==null&&create){s=new State();states.put(view,s);}return s;
    }
    static synchronized void close(WebView view){State s=states.remove(view);if(s!=null)s.close();}
    static void expect(WebView v,String url){State s=tracked(v,true);if(s==null)return;
        if(s.isCommitted()&&fragmentOnly(v.getUrl(),url))return;
        s.expect(url);
    }
    static boolean awaiting(WebView v){State s=tracked(v,false);return s!=null&&s.awaiting();}
    private static boolean fragmentOnly(String before,String after){URI a=MyPageWebPolicy299.strict(before),b=MyPageWebPolicy299.strict(after);if(a==null||b==null)return false;
        String ka=uriKey(a),kb=uriKey(b);return ka!=null&&ka.equals(kb)&&!java.util.Objects.equals(a.getRawFragment(),b.getRawFragment());}
    static boolean started(WebView v,String url){State s=tracked(v,true);return s==null||s.started(url);}
    static void request(WebView v,URI u,boolean main){State s=tracked(v,false);if(s!=null)s.requestUri(u,main);}
    static boolean currentError(WebView v,WebResourceRequest r){
        State s=tracked(v,false);if(s==null||r==null||!r.isForMainFrame())return true;
        return s.mainError(r.getUrl()==null?null:r.getUrl().toString());
    }
    static boolean candidate(WebView v,String raw){State s=tracked(v,false);return s!=null&&s.candidate(raw);}
    static boolean commit(WebView v,String raw){State s=tracked(v,false);return s!=null&&s.commit(raw);}
    static void note(WebView v,boolean main,int kind,int code){State s=tracked(v,false);if(s!=null)s.note(main,kind,code);}
    static boolean fatal(int role){return role==MAIN||role==UNKNOWN;}
    static int cert(WebView v,SslError err){
        State s=tracked(v,false);String raw=err==null?null:err.getUrl();
        int role=s==null?UNKNOWN:s.ssl(raw);
        // The caller has already cancelled the request. SSL callbacks contain
        // no frame or navigation ID; record correlation, never an asserted TLS success.
        if(s!=null&&role!=STALE){int primary=err==null?-1:err.getPrimaryError();int mask=0;
            if(err!=null)for(int i=0;i<6;i++)if(err.hasError(i))mask|=1<<i;
            s.event(role,primary,mask,publicHost(raw),certificate(err),SystemClock.elapsedRealtime());}
        return role;
    }
    private static String hex(byte[] b){StringBuilder s=new StringBuilder(b.length*2);for(byte v:b){int x=v&255;s.append("0123456789abcdef".charAt(x>>>4)).append("0123456789abcdef".charAt(x&15));}return s.toString();}
    private static String hash(byte[] b){try{return hex(MessageDigest.getInstance("SHA-256").digest(b));}catch(Exception e){return null;}}
    // Same normalization as the effective sameDocument263: strict HTTPS host,
    // raw path (empty is '/'), exact query, no fragment. The key is never reported.
    static String key(String raw){return uriKey(MyPageWebPolicy299.strict(raw));}
    private static String uriKey(URI u){if(u==null)return null;
        String h=MyPageWebPolicy299.host(u),path=u.getRawPath(),query=u.getRawQuery();
        if(h==null)return null;if(path==null||path.isEmpty())path="/";
        String s=h.toLowerCase(Locale.ROOT)+"\n"+path+"\n"+(query==null?"-":"+"+query);
        try{return hash(s.getBytes("UTF-8"));}catch(java.io.UnsupportedEncodingException e){return null;}
    }
    private static String publicHost(String raw){URI u=MyPageWebPolicy299.strict(raw);String h=u==null?null:MyPageWebPolicy299.host(u);
        if(h==null)return "[invalid address]";
        // Only known public service identifiers, never arbitrary hostname/subdomain data.
        if(h.equals("blog.nicovideo.jp")||h.equals("koken.nicovideo.jp")||h.equals("inform.nicovideo.jp")||h.equals("account.nicovideo.jp"))return h;
        if(h.endsWith(".nicovideo.jp"))return "[official origin]";
        return "[external origin]";
    }
    private static String reason(int error){switch(error){case 0:return "NOTYETVALID";case 1:return "EXPIRED";case 2:return "IDMISMATCH";case 3:return "UNTRUSTED";case 4:return "DATE_INVALID";case 5:return "INVALID";default:return "UNKNOWN";}}
    private static String role(int r){switch(r){case MAIN:return "MAIN-correlated";case SUB:return "SUB-correlated";case STALE:return "STALE";default:return "FRAME?";}}
    private static String date(Date d){if(d==null)return "unknown";SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'",Locale.ROOT);f.setTimeZone(TimeZone.getTimeZone("UTC"));return f.format(d);}
    private static String issuer(SslCertificate c){String o=c.getIssuedBy()==null?null:c.getIssuedBy().getOName();
        // An issuer DN is untrusted and might contain a user's name/device ID.
        if("Amazon".equals(o)||"DigiCert Inc".equals(o)||"GlobalSign nv-sa".equals(o)||"Google Trust Services".equals(o)||"Let's Encrypt".equals(o)||"Sectigo Limited".equals(o)||"Internet Security Research Group".equals(o)||"SECOM Trust Systems CO.,LTD.".equals(o)||"Cybertrust Japan Co., Ltd.".equals(o))return o;
        return "other/unknown (name redacted)";}
    private static String certificate(SslError e){
        try{SslCertificate c=e==null?null:e.getCertificate();if(c==null)return "leaf unavailable; chain unavailable";
            String leaf="unknown", issuerPin="unknown";
            // Public API added in API29. Reflection only bridges the compiler's API28 jar.
            if(Build.VERSION.SDK_INT>=29){try{Object x=SslCertificate.class.getMethod("getX509Certificate").invoke(c);if(x instanceof X509Certificate){X509Certificate cert=(X509Certificate)x;String k=hash(cert.getEncoded());if(k!=null)leaf=k;k=hash(cert.getIssuerX500Principal().getEncoded());if(k!=null)issuerPin=k;}}catch(Exception|LinkageError unavailable){}}
            return "leaf issuer: "+issuer(c)+"; issuer-id SHA-256: "+issuerPin+"\nvalid: "+date(c.getValidNotBeforeDate())+" / "+date(c.getValidNotAfterDate())+"\nleaf SHA-256: "+leaf+"; chain unavailable";
        }catch(RuntimeException|LinkageError failure){return "leaf unavailable; chain unavailable";}
    }
    private static String provider(){if(Build.VERSION.SDK_INT<26)return "unknown";try{android.content.pm.PackageInfo p=WebView.getCurrentWebViewPackage();String n=p==null?null:p.packageName;if("com.android.webview".equals(n)||"com.google.android.webview".equals(n)||"com.google.android.webview.beta".equals(n)||"com.google.android.webview.dev".equals(n)||"com.android.chrome".equals(n))return n;return "other/unknown";}catch(RuntimeException|LinkageError e){return "unknown";}}
    static String details(WebView view,boolean detailed){State s=tracked(view,false);String release=Build.VERSION.RELEASE;String os=release!=null&&release.length()<=16&&release.matches("[0-9]+(?:[.][0-9]+)*")?release:"unknown";
        return "\nAndroid "+os+"; WebView provider "+provider()+(s==null?"\nDocument/TLS correlation: unavailable\nRequired API: unverified":s.report(detailed,SystemClock.elapsedRealtime()));}
    /** Common dialog theme and scroll region; text and copy contain only the app's
     * fixed status vocabulary, bounded probe templates, and sanitized TLS evidence. */
    static void showDiagnostic(Activity owner,AlertDialog.Builder builder,String text){
        Context c=builder.getContext();LinearLayout panel=new LinearLayout(c);panel.setOrientation(LinearLayout.VERTICAL);UiDialogs.insetContent(panel);
        ScrollView scroll=new ScrollView(c);scroll.setFillViewport(false);TextView detail=PanelUi.text(c,text,14);detail.setTextIsSelectable(true);scroll.addView(detail,new ScrollView.LayoutParams(-1,-2));
        int max=Math.min(PanelUi.dp(c,360),Math.max(PanelUi.dp(c,96),c.getResources().getDisplayMetrics().heightPixels*40/100));
        panel.addView(scroll,new LinearLayout.LayoutParams(-1,max));
        Button copy=PanelUi.button(c,PanelUi.tr(c,"コピー","Copy","複製"));UiDialogs.actionButton(copy,false);copy.setMinHeight(PanelUi.dp(c,48));
        LinearLayout.LayoutParams btn=new LinearLayout.LayoutParams(-2,-2);btn.gravity=Gravity.END;panel.addView(copy,btn);
        copy.setOnClickListener(v->{if(owner.isFinishing()||owner.isDestroyed())return;ClipboardManager clipboard=(ClipboardManager)c.getSystemService(Context.CLIPBOARD_SERVICE);if(clipboard!=null){clipboard.setPrimaryClip(ClipData.newPlainText("nicoid WebView diagnostics",text));FeedbackHud219.makeText(owner,PanelUi.tr(c,"診断情報をコピーしました","Diagnostics copied","已複製診斷資料"),Toast.LENGTH_SHORT).show();}});
        builder.setMessage((CharSequence)null).setView(panel);UiDialogs.show(builder.create());
    }
    static final class Record {long epoch;int mask;Record(long e,int m){epoch=e;mask=m;}}
    static final class Event {long epoch,at;boolean post;int role,primary,mask;String host,cert;Event(long g,long t,boolean p,int r,int e,int m,String h,String c){epoch=g;at=t;post=p;role=r;primary=e;mask=m;host=h;cert=c;}}
    /** Pure state model. All operations synchronized: intercept is off the UI thread.
     * No View, raw URL, credential or response content lives in this model. */
    static final class State {
        private final LinkedHashMap<String,Record> seen=new LinkedHashMap<>();
        private final ArrayDeque<Event> events=new ArrayDeque<>();
        private long generation;
        private String expected;
        private boolean hasStarted,committed,failed,closed;
        private int policy,resourceHttp,resourceNetwork;
        private int lastHttp,lastNetwork;
        private void advance(String k){generation++;expected=k;hasStarted=committed=failed=false;policy=resourceHttp=resourceNetwork=lastHttp=lastNetwork=0;}
        private boolean old(String k){Record r=k==null?null:seen.get(k);return r!=null&&r.epoch!=generation;}
        private boolean same(String k){return k!=null&&k.equals(expected);}
        private void mark(String k,int flag){if(k==null||closed)return;Record r=seen.get(k);if(r==null||r.epoch!=generation){seen.remove(k);seen.put(k,new Record(generation,flag));}else r.mask|=flag;
            while(seen.size()>LIMIT)seen.remove(seen.keySet().iterator().next());}
        synchronized void expect(String raw){String k=key(raw);if(closed||k==null)return;if(!same(k)||committed||failed){advance(k);}mark(k,1);}
        synchronized boolean started(String raw){String k=key(raw);if(closed)return false;if(k==null)return true; // existing strict navigation refusal still owns invalid URLs
            if(!same(k)){if(old(k)&&!committed)return false;advance(k);}else if(committed){advance(k);}hasStarted=true;mark(k,1);return true;}
        synchronized void request(String raw,boolean main){requestUri(MyPageWebPolicy299.strict(raw),main);}
        synchronized void requestUri(URI uri,boolean main){String k=uriKey(uri);if(closed||k==null)return;
            // Frame metadata belongs to this observed request, not to a later
            // SSL callback. Repeated resources in a new page are not stale.
            mark(k,main?1:2);}
        synchronized boolean isCommitted(){return !closed&&!failed&&committed;}
        synchronized boolean awaiting(){return !closed&&!failed&&!committed&&expected!=null;}
        synchronized boolean candidate(String raw){return !closed&&!failed&&hasStarted&&same(key(raw));}
        synchronized boolean commit(String raw){if(!candidate(raw))return false;committed=true;return true;}
        synchronized int classify(String raw){if(closed)return STALE;String k=key(raw);if(k==null)return UNKNOWN;
            Record r=seen.get(k);if(same(k)){if(committed||(r!=null&&r.epoch==generation&&(r.mask&2)!=0))return UNKNOWN;return MAIN;}
            if(r==null)return UNKNOWN;if(r.epoch!=generation)return committed?STALE:UNKNOWN;
            if(r.mask==1)return MAIN;if(r.mask==2)return SUB;return UNKNOWN;}
        synchronized int ssl(String raw){int r=classify(raw);if(fatal(r))failed=true;return r;}
        synchronized boolean mainError(String raw){if(closed)return false;String k=key(raw);if(k!=null&&!same(k)&&old(k)&&committed)return false;failed=true;return true;}
        synchronized void note(boolean main,int kind,int code){if(closed)return;if(kind==1){if(policy<999)policy++;}else if(!main&&kind==2){if(resourceHttp<999)resourceHttp++;lastHttp=code>=100&&code<=599?code:0;}else if(!main&&kind==3){if(resourceNetwork<999)resourceNetwork++;lastNetwork=code>=-99&&code<=0?code:0;}}
        synchronized void event(int r,int p,int mask,String host,String cert,long now){if(closed)return;while(!events.isEmpty()&&(now-events.peekFirst().at>WINDOW||events.size()>=EVENT_LIMIT))events.removeFirst();events.addLast(new Event(generation,now,committed,r,p>=0&&p<=5?p:-1,mask&63,host,cert));}
        synchronized String report(boolean detail,long now){while(!events.isEmpty()&&now-events.peekFirst().at>WINDOW)events.removeFirst();
            StringBuilder b=new StringBuilder("\n\nDocument/TLS correlation: ").append(failed?"refused":committed?"document committed":"pending/unverified").append("; generation ").append(generation).append("\nAndroid API ").append(Build.VERSION.SDK_INT).append("\nRequired API: unverified; resource HTTP failures ").append(resourceHttp).append(" (last ").append(lastHttp).append(") / network failures ").append(resourceNetwork).append(" (last ").append(lastNetwork).append(") / policy blocks ").append(policy);
            for(Event e:events){b.append("\n#").append(e.epoch).append(e.post?" POST ":" PRE ").append(role(e.role)).append(' ').append(e.host).append("; SSL primary ").append(reason(e.primary)).append(" (").append(e.primary).append("); reasons:");if(e.mask==0)b.append(" none/unknown");else for(int i=0;i<6;i++)if((e.mask&(1<<i))!=0)b.append(' ').append(reason(i));if(detail)b.append('\n').append(e.cert);}
            b.append("\nSSL frame/chain certainty: WebView does not provide frame ID or full chain. All certificate errors cancelled.");return b.toString();}
        synchronized void close(){closed=true;expected=null;seen.clear();events.clear();}
    }
}
