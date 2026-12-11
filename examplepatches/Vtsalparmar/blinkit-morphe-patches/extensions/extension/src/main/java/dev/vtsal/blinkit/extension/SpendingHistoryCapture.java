package dev.vtsal.blinkit.extension;

import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.security.MessageDigest;
import java.util.*;

/** Observe only successful responses of the existing native order history VM.
 * No new HTTP requests, logs of order contents, disk persistence or analytics.
 * A per-process salted account digest isolates the in-memory ledger. */
public final class SpendingHistoryCapture {
    private static final String COMPOSE="com.blinkit.commonwidgetized.compose.screens.viewmodel.ComposeCwViewModel";
    private static final String LEGACY="com.blinkit.commonwidgetized.ui.ui.viewmodel.CwViewModel";
    private static final String TYPED="com.blinkit.quickdelivery.ui.widgets.orderhistory.BType87Data";
    private static final String PAGE_V2="com.blinkit.commonwidgetized.compose.models.page.response.CwPageResponseV2";
    private static final String PAGE_V1="com.blinkit.commonwidgetized.ui.models.page.response.CwPageResponse";
    private static final SpendingLedger LEDGER=new SpendingLedger();
    private static final byte[] SALT=new byte[32];
    static{new java.security.SecureRandom().nextBytes(SALT);}
    private static byte[] account;
    private static WeakReference<Object> owner=new WeakReference<>(null);
    private static int pages,recognized,unsupported;
    private static boolean lastPage;
    private static String diagnostic="Open native order history to load data";
    private static final TreeSet<String> shapes=new TreeSet<>();
    private SpendingHistoryCapture(){}
    private static Object field(Object obj,String name){
        if(obj==null)return null;
        try{Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError e){return null;}
    }
    private static Object call(Object obj,String name)throws ReflectiveOperationException{return obj.getClass().getMethod(name).invoke(obj);}
    private static boolean accountCurrent(){
        try{
            Object prefs=Class.forName("com.google.android.gms.common.signatureverification.b").getMethod("I").invoke(null);
            Object raw=prefs.getClass().getMethod("d",String.class,String.class).invoke(prefs,"cell","");
            if(!(raw instanceof String)||((String)raw).isEmpty()){clear();account=null;return false;}
            MessageDigest md=MessageDigest.getInstance("SHA-256");md.update(SALT);
            byte[] digest=md.digest(((String)raw).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            if(!Arrays.equals(digest,account)){clear();account=digest;}
            return true;
        }catch(Exception|LinkageError e){clear();account=null;return false;}
    }
    public static synchronized void reset(){clear();account=null;}
    private static void clear(){sourceKind=0;LEDGER.clear();owner=new WeakReference<>(null);pages=recognized=unsupported=0;lastPage=false;shapes.clear();diagnostic="Open native order history to load data";}
    private static boolean route(Object params)throws ReflectiveOperationException{
        if(params==null)return false;
        Object u=call(params,"getUrl");
        if(!(u instanceof String))return false;
        return HistorySyncPolicy.route((String)u);
    }
    private static boolean active(){return RuntimePreferences.showDashboard()&&accountCurrent();}
    public static synchronized List<SpendingLedger.Row> rows(){return active()?LEDGER.delivered():Collections.emptyList();}
    public static synchronized String status(){
        if(!RuntimePreferences.showDashboard())return "Disabled";
        if(!accountCurrent())return "Sign in to load order history";
        return diagnostic;
    }
    public static synchronized String details(){
        if(!active())return "Order history unavailable";
        return diagnostic+"\nPages observed: "+pages+"\nRecognized rows: "+recognized+"\nUnparsed candidate rows: "+unsupported+
            "\nLast page marker observed: "+(lastPage?"yes":"no")+
            "\nFull coverage and net refunds not verified.\nObserved model types / redacted field formats:\n"+String.join("\n",shapes);
    }
    public static synchronized void receive(Object vm,Object page,Object request){
        if(vm==null||page==null||!(request instanceof Enum)||!RuntimePreferences.showDashboard())return;
        try{
            String v=vm.getClass().getName(),p=page.getClass().getName();
            boolean compose=COMPOSE.equals(v);
            if(!(compose&&PAGE_V2.equals(p))&&!(!compose&&LEGACY.equals(v)&&PAGE_V1.equals(p)))return;
            // Y0/t1 are the VM's base params, unlike e1/w1 pagination overrides.
            if(!route(field(vm,compose?"Y0":"t1")))return;
            if(!accountCurrent())return;
            String mode=((Enum<?>)request).name();
            boolean next="PAGINATED".equals(mode);
            if(!next&&!"DEFAULT".equals(mode)&&!"REFRESH".equals(mode))return;
            if(Boolean.FALSE.equals(call(page,"jx")))return;
            Object response=call(page,compose?"b":"d");
            if(response==null)return;
            Object items=call(response,compose?"d":"q");
            if(!(items instanceof List))return;
            if(next&&owner.get()!=vm)return; // never append unanchored pages
            if(!next){clear();owner=new WeakReference<>(vm);}
            ParsedPage parsed=parsePage(page);if(parsed==null)return;
            int source=parsed.kind;
            if(next&&source!=0&&sourceKind!=0&&source!=sourceKind){diagnostic="Order data format changed; reload history";LEDGER.clear();owner=new WeakReference<>(null);sourceKind=0;return;}
            if(!next)sourceKind=source;
            else if(sourceKind==0)sourceKind=source;
            LEDGER.merge(parsed.rows);pages++;recognized+=parsed.rows.size();unsupported+=parsed.unknown;
            Object pagination=parsed.pagination;
            lastPage=pagination==null||(field(pagination,"nextApiParams")==null&&field(pagination,"nextUrl")==null);
            shapes.addAll(parsed.shapes);while(shapes.size()>48)shapes.pollLast();
            int count=LEDGER.delivered().size();
            diagnostic=count>0?count+" delivered orders read · partial history":
                "History received; no supported delivered order rows";
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){
            // Never interfere with the native response, even if a schema changes.
        }
    }
    private static int sourceKind;
    /** The automatic path shares exactly the same conservative parser.
     * Return no raw content to diagnostics or cache. */
    static final class ParsedPage {
        final List<SpendingLedger.Row> rows;
        final int kind,unknown;
        final Set<String> shapes;
        final Object pagination;
        ParsedPage(List<SpendingLedger.Row> r,int k,int u,Set<String> s,Object p){rows=r;kind=k;unknown=u;shapes=s;pagination=p;}
    }
    static ParsedPage parsePage(Object page)throws ReflectiveOperationException{
        if(page==null)return null;
        String p=page.getClass().getName();
        boolean compose=PAGE_V2.equals(p);
        if(!compose&&!PAGE_V1.equals(p))return null;
        if(Boolean.FALSE.equals(call(page,"jx")))return null;
        Object response=call(page,compose?"b":"d");
        Object items=response==null?null:call(response,compose?"d":"q");
        if(!(items instanceof List))return null;
        Scan scan=new Scan();scan.visit(items,0);
        int source=!scan.typed.isEmpty()?1:!scan.cards.isEmpty()?3:!scan.maps.isEmpty()?2:0;
        List<SpendingLedger.Row> input=source==1?scan.typed:source==3?scan.cards:scan.maps;
        // Do not combine possibly distinct order identity namespaces.
        int formats=(scan.typed.isEmpty()?0:1)+(scan.cards.isEmpty()?0:1)+(scan.maps.isEmpty()?0:1);
        if(formats>1)scan.unknown++;
        Map<String,SpendingLedger.Row> unique=new LinkedHashMap<>();
        Set<String> conflicts=new HashSet<>();
        for(SpendingLedger.Row row:input){
            SpendingLedger.Row old=unique.put(row.id,row);
            if(old!=null&&(!Objects.equals(old.monthDay,row.monthDay)||!Objects.equals(old.date,row.date)||!sameAmount(old.amount,row.amount)))conflicts.add(row.id);
        }
        for(String id:conflicts)unique.remove(id);
        return new ParsedPage(new ArrayList<>(unique.values()),source,scan.unknown+conflicts.size(),scan.shapes,call(page,"S4"));
    }
    private static boolean sameAmount(java.math.BigDecimal a,java.math.BigDecimal b){
        return a==null?b==null:b!=null&&a.compareTo(b)==0;
    }
    private static final class Scan{
        final List<SpendingLedger.Row> typed=new ArrayList<>(),maps=new ArrayList<>(),cards=new ArrayList<>();
        final Set<Object> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        final TreeSet<String> shapes=new TreeSet<>();
        int unknown,nodes;
        private Object first(Map<?,?> m,String a,String b){return m.containsKey(a)?m.get(a):m.get(b);}
        void visit(Object o,int depth){
            if(o==null||depth>12||nodes>=12000||o instanceof CharSequence||o instanceof Number||o instanceof Boolean||o instanceof Enum)return;
            if(!seen.add(o))return;nodes++;
            if(o instanceof List){
                for(Object child:(List<?>)o){if(nodes>=12000)break;visit(child,depth+1);}return;
            }
            if(o instanceof Map){
                Map<?,?> m=(Map<?,?>)o;
                Object id=first(m,"order_id","orderId"),date=first(m,"checkout_time","checkoutTime"),amount=first(m,"order_amount","orderAmount"),status=first(m,"order_status","orderStatus");
                if(status==null)status=m.get("status");
                if(status instanceof Map)status=((Map<?,?>)status).get("status");
                // Only explicit fields on the same order record. Never pair
                // arbitrary money text with a separate date or status.
                if(id!=null&&date!=null&&amount!=null){
                    SpendingLedger.Row r=SpendingLedger.parse(id,date,amount,status);
                    if(r!=null)maps.add(r);else unknown++;
                    shapes.add("Structured order map: id/date/amount present");
                }
                // Map keys may contain arbitrary user data. Never log or display keys.
                for(Object key:new String[]{"data","children","items","components","snippets","orders","order","common_attributes","widget_meta","commonAttributes","widgetMeta"})
                    if(m.containsKey(key))visit(m.get(key),depth+1);
                return;
            }
            String cls=o.getClass().getName();
            if(OrderCardReader.orderContainer(o)||OrderCardReader.potential(o)){
                OrderCardReader.Result card=OrderCardReader.read(o);
                shapes.add(card.shape);
                shapes.addAll(card.fields);
                if(card.claimed){
                    if(card.row!=null)cards.add(card.row);else unknown++;
                    // Do not visit nested prices/other records after claiming
                    // this order-card boundary, even if it was ambiguous.
                    return;
                }
            }
            if(TYPED.equals(cls)){
                Object status=field(o,"status");
                SpendingLedger.Row r=SpendingLedger.parse(field(o,"id"),field(o,"checkoutTime"),field(o,"orderAmount"),field(status,"b"));
                if(r!=null)typed.add(r);else unknown++;
                shapes.add("BType87Data");return;
            }
            if(!cls.startsWith("com.blinkit.")&&!cls.startsWith("com.zomato.ui."))return;
            if(depth<=5&&shapes.size()<24)shapes.add(o.getClass().getSimpleName());
            // Bounded traversal of structural model fields only, not action
            // payloads, account objects, arbitrary strings or raw HTTP bodies.
            for(String n:new String[]{"data","children","items","components","snippets","orders","order","tracking","commonAttributes","widgetMeta","content","container","childComponents","childSnippets","snippetItems","curatedSnippetItems","stateMap"})
                visit(field(o,n),depth+1);
        }
    }
}
