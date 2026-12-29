package santodan.patches;

import java.nio.file.*;
import java.net.URLClassLoader;
import java.util.*;
import javax.tools.ToolProvider;

/** Host execution of the production adapter/subscription against the reviewed 1.1.10 ABI. */
public final class VerifyMonetCatalog1110Runtime {
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[1]);Files.createDirectories(root);Path directory=Files.createTempDirectory(root,"catalog-1110-");
        Map<String,String> files=new LinkedHashMap<>();
        files.put("android/net/Uri.java","package android.net; public class Uri {public final String value; public Uri(String s){value=s;} public static Uri parse(String s){return new Uri(s);} }");
        files.put("android/util/Log.java","package android.util; public class Log {public static int w(String t,String m,Throwable e){return 0;} public static int i(String t,String m){return 0;} }");
        files.put("android/database/Cursor.java","package android.database; public interface Cursor extends AutoCloseable {boolean moveToNext();String getString(int i);long getLong(int i);void close();}");
        files.put("android/database/ContentObserver.java","package android.database; public class ContentObserver {public ContentObserver(android.os.Handler h){} public void onChange(boolean s){} public void onChange(boolean s,android.net.Uri u){onChange(s);} }");
        files.put("android/os/Looper.java","package android.os; public class Looper {public static Looper getMainLooper(){return new Looper();} }");
        files.put("android/os/HandlerThread.java","package android.os; public class HandlerThread {public HandlerThread(String n){} public void start(){} public Looper getLooper(){return new Looper();} public boolean quitSafely(){return true;} }");
        files.put("android/os/Handler.java","package android.os; import java.util.*; public class Handler {public static final List<Runnable> pending=new ArrayList<>();final List<Runnable> own=new ArrayList<>();public Handler(Looper l){} public boolean post(Runnable r){own.add(r);pending.add(r);return true;} public boolean postDelayed(Runnable r,long d){return post(r);}public void removeCallbacks(Runnable r){pending.removeIf(x->x==r);own.removeIf(x->x==r);}public void removeCallbacksAndMessages(Object t){pending.removeAll(own);own.clear();}public static void drain(){int n=0;while(!pending.isEmpty()){if(++n>50)throw new AssertionError(\"Unbounded worker\");pending.remove(0).run();}}}");
        files.put("android/content/Context.java","package android.content; public class Context {public final ContentResolver resolver=new ContentResolver();public ContentResolver getContentResolver(){return resolver;}public Context getApplicationContext(){return this;} }");
        files.put("android/content/ContentResolver.java","package android.content; import java.util.*;import android.database.*;import android.net.Uri; public class ContentResolver {public List<String[]> rows=new ArrayList<>();public boolean fail,nullRead;public int queries;public List<ContentObserver> observers=new ArrayList<>();public void registerContentObserver(Uri u,boolean d,ContentObserver o){observers.add(o);}public void unregisterContentObserver(ContentObserver o){observers.removeIf(x->x==o);}public void change(){for(ContentObserver o:List.copyOf(observers))o.onChange(false);}public Cursor query(Uri u,String[] c,String s,String[] a,String o){queries++;if(fail)throw new SecurityException(\"fixture\");if(nullRead)return null;return new Cursor(){int index=-1;public boolean moveToNext(){return ++index<rows.size();}public String getString(int i){return rows.get(index)[i];}public long getLong(int i){return Long.parseLong(getString(i));}public void close(){}};}}");
        files.put("a/zh7.java","package a;import java.util.*;public class zh7 {public String b,g;public long c;public List f=List.of();public zh7(String owner,long channel,String key){b=owner;c=channel;g=key;} }");
        files.put("a/r31.java","package a;import java.util.*;public class r31 {public String b,y,l;public long k;public r31(String owner,String key,long channel,String name){b=owner;y=key;k=channel;l=name;}public boolean equals(Object other){if(!(other instanceof r31))return false;r31 v=(r31)other;return Objects.equals(b,v.b)&&Objects.equals(y,v.y)&&k==v.k&&Objects.equals(l,v.l);}public int hashCode(){return Objects.hash(b,y,k,l);} }");
        files.put("a/l03.java","package a;public class l03 {public l03(android.content.Context c){} }");
        files.put("a/ja7.java","package a;import java.util.*;public class ja7 {public final ArrayList a;public ja7(List values){a=new ArrayList(values);} }");
        files.put("a/fi7.java","package a;import java.util.*;public class fi7 {public static final Map<Long,List<zh7>> channels=new HashMap<>();public static boolean fail;public static int reads,lastLimit;public static ja7 m(android.content.Context c,android.net.Uri u,int limit,Long id){reads++;lastLimit=limit;return fail?null:new ja7(channels.getOrDefault(id,List.of()));}public static r31 n(zh7 raw,l03 labels,List artwork,long offset,Map metadata){if(!metadata.containsKey(raw.c))throw new AssertionError(\"Missing native channel metadata\");return new r31(raw.b,raw.g,raw.c,(String)metadata.get(raw.c));} }");
        files.put("a/g06.java","package a;public class g06 {public final String a,b;public final int c;public final boolean d;public g06(int count,String owner,String title,boolean enabled){a=owner;b=title;c=count;d=enabled;} }");
        files.put("a/ym0.java","package a;import java.util.*;public class ym0 {public static List s(List items,LinkedHashMap apps,Set disabled,Locale locale){Map<String,Integer> counts=new LinkedHashMap<>();for(Object o:items){r31 v=(r31)o;counts.merge(v.b,1,Integer::sum);}List<g06> result=new ArrayList<>();counts.forEach((owner,count)->result.add(new g06(count,owner,owner,!disabled.contains(owner))));return result;} }");
        files.put("a/b61.java","package a;import java.util.*;public class b61 {public List<String> g,E=List.of();public a61 v=a61.RECOMMENDATIONS;public b61(String source){g=List.of(source);}public String e(){return v==a61.SEERR||v==a61.TRAKT||v==a61.ADDON||g.isEmpty()?null:software.santodan.extension.monetchannels.MonetCatalogChannels.owner(g.get(0));} }");
        files.put("a/xy1.java","package a;public interface xy1 {} ");
        files.put("a/u82.java","package a;public interface u82 {Object o(Object a,Object b,Object c,Object continuation);} ");
        files.put("a/k39.java","package a;import java.util.*;public class k39 implements xy1 {public Object value=List.of();public int writes;public final List<Runnable> listeners=new ArrayList<>();public Object getValue(){return value;}public void j(Object value){if(Objects.equals(this.value,value))return;this.value=value;writes++;for(Runnable r:List.copyOf(listeners))r.run();} }");
        files.put("a/es5.java","package a;public class es5 {public static k39 A(Object value){k39 state=new k39();state.value=value;return state;} }");
        files.put("a/pe.java","package a;public class pe extends k39 {public pe(k39 a,k39 b,k39 c,u82 f){Runnable update=()->j(f.o(a.getValue(),b.getValue(),c.getValue(),null));a.listeners.add(update);b.listeners.add(update);c.listeners.add(update);value=f.o(a.getValue(),b.getValue(),c.getValue(),null);} }");
        files.put("a/g40.java","package a;public class g40 {public static pe y(xy1 a,xy1 b,xy1 c,u82 f){return new pe((k39)a,(k39)b,(k39)c,f);} }");
        files.put("a/zz4.java","package a;public class zz4 {public final k39 A=new k39();} ");
        files.put("a/t82.java","package a;public interface t82 {Object f(Object value,Object composer,Object flags);} ");
        files.put("a/e82.java","package a;public interface e82 {Object a(Object value);} ");
        files.put("a/s82.java","package a;public interface s82 {Object j(Object a,Object b);} ");
        files.put("a/c82.java","package a;public interface c82 {Object c();} ");
        files.put("a/r92.java","package a;public class r92 {} ");
        files.put("a/a61.java","package a;public enum a61 {CONTINUE_WATCHING,RECOMMENDATIONS,BOTH,SEERR,TRAKT,ADDON} ");
        files.put("a/yr5.java","package a;public interface yr5 {Object a();} ");
        files.put("a/xr5.java","package a;public class xr5 implements yr5 {public final a61 a;public xr5(a61 mode){a=mode;}public Object a(){return a;}public boolean equals(Object v){return v instanceof xr5&&((xr5)v).a==a;}public int hashCode(){return a.hashCode();} }");
        files.put("a/go5.java","package a;public class go5 {public String a,b;public long c;public go5(String key,String title,long id){a=key;b=title;c=id;} }");
        files.put("a/wr5.java","package a;public class wr5 implements yr5 {public final go5 a;public wr5(go5 channel){a=channel;}public Object a(){return a.a;} }");
        files.put("a/kr3.java","package a;public class kr3 {public Object lastPackages,lastChannel=new Object();public String lastRow;public final s82 P=(row,value)->{lastRow=(String)row;lastPackages=value;return null;};public final s82 H=(row,value)->{lastRow=(String)row;lastChannel=value;return null;};} ");
        files.put("a/c34.java","package a;public class c34 implements e82 {public final kr3 l=new kr3();public String m=\"row\";public Object selected;public Object a(Object choice){if(!(choice instanceof yr5))throw new AssertionError(\"Synthetic ID reached native callback\");selected=choice;if(choice instanceof wr5)l.H.j(m,((wr5)choice).a);return this;} }");
        files.put("a/eu4.java","package a;import java.util.*;public class eu4 {public static List choices;public static Object selected;public static t82 label,secondary;public static e82 first,second,callback;public static Set checked,disabled;public static int defaults;public static void t1(String title,List o,Object s,t82 l,boolean enabled,t82 sec,e82 a,Set c,Set d,e82 b,e82 select,c82 dismiss,r92 composer,int f,int f1,int def){choices=o;selected=s;label=l;secondary=sec;first=a;second=b;checked=c;disabled=d;callback=select;defaults=def;} }");
        files.put("a/cw8.java","package a;public class cw8 {public static String owner;public static Object filter;public static boolean D(r31 item,String selected,go5 spec){owner=selected;filter=spec;return java.util.Objects.equals(item.b,selected)&&(spec==null||item.k==spec.c);} }");
        files.put("Fixture.java",Files.readString(Path.of(args[2])));
        List<String> inputs=new ArrayList<>();
        for(var e:files.entrySet()) {Path file=directory.resolve(e.getKey());Files.createDirectories(file.getParent());Files.writeString(file,e.getValue());inputs.add(file.toString());}
        try(var paths=Files.walk(Path.of(args[0]).getParent())) {paths.filter(p->p.toString().endsWith(".java")).forEach(p->inputs.add(p.toString()));}
        inputs.addAll(List.of("--release","11","-d",directory.toString()));
        if(ToolProvider.getSystemJavaCompiler().run(null,null,null,inputs.toArray(new String[0]))!=0)throw new AssertionError("Catalog 1.1.10 fixture compilation failed");
        try(var loader=new URLClassLoader(new java.net.URL[]{directory.toUri().toURL()},null)) {loader.loadClass("Fixture").getMethod("run").invoke(null);}
        System.out.println("PASS: 1.1.10 production catalog runtime; Seerr/Trakt/add-on rows keep native selection; restricted profiles judge the real app; native channel-choice deduplication/filtering; saved-ID/callback persistence; revision refresh with empty Recommendations; provider failure/recovery; lifecycle cancellation");
    }
}
