package e.e.a;
import java.util.*;import java.lang.reflect.*;import java.io.*;import java.net.*;
import android.app.Activity;import android.widget.*;import org.json.*;
public class FeedFixture {
 static String account="A";static boolean reentrant;static int renders,launched=-1,checks;static ArrayList<String> urls=new ArrayList<>();static ArrayDeque<String> responses=new ArrayDeque<>();
 static Class<?> M;
 static {try{M=Class.forName("e.e.a.ModernShorts");}catch(Exception e){throw new RuntimeException(e);}}
 public static String account(){return account;}
 static Field field(Object x,String n)throws Exception{Field f=x.getClass().getDeclaredField(n);f.setAccessible(true);return f;}
 static Object get(Object x,String n){try{return field(x,n).get(x);}catch(Exception e){throw new RuntimeException(e);}}
 static void set(Object x,String n,Object v){try{field(x,n).set(x,v);}catch(Exception e){throw new RuntimeException(e);}}
 static Object create(String n,Object...args){try{for(Constructor<?> c:Class.forName("e.e.a."+n).getDeclaredConstructors())if(c.getParameterCount()==args.length){c.setAccessible(true);return c.newInstance(args);}throw new AssertionError(n);}catch(Exception e){throw new RuntimeException(e);}}
 static Object call(Class<?> c,String n,Object...args){try{for(Method m:c.getDeclaredMethods())if(m.getName().equals(n)&&m.getParameterCount()==args.length){m.setAccessible(true);return m.invoke(null,args);}throw new AssertionError(n);}catch(InvocationTargetException e){throw new RuntimeException(n,e.getCause());}catch(Exception e){throw new RuntimeException(n,e);}}
 static Object call(String n,Object...a){return call(M,n,a);}
 static List items(Object s){return (List)get(get(s,"feed"),"items");}
 public static void render(Object a,Object s,Object h){renders++;ShortsBrowser$Cards c=new ShortsBrowser$Cards();c.items=new ArrayList(items(s));if((int)get(h,"order")==5)Collections.reverse(c.items);((GridView)get(h,"grid")).adapter=c;if(reentrant)call("loadMoreHome",a,s,h);}
 public static void launch(Object a,Object s,int n){launched=n;set(s,"launching",true);set(s,"index",n);}
 public static URLConnection open(URL u,String auth){return new HttpURLConnection(u){
  public void connect(){}public void disconnect(){}public boolean usingProxy(){return false;}
  public int getResponseCode(){return 200;}public InputStream getInputStream()throws IOException{urls.add(u.toString());if(responses.isEmpty())throw new AssertionError("unexpected actual read");String body=responses.remove();if(body.equals("error"))throw new IOException();if(getUseCaches())throw new AssertionError("cached recipe");return new ByteArrayInputStream(body.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
 };}
 static void check(boolean b,String n){if(!b)throw new AssertionError(n);checks++;}
 static String rows(int start,int count)throws Exception{JSONArray a=new JSONArray();for(int i=start;i<start+count;i++)a.put(new JSONObject().put("watchId","sm"+i).put("content",new JSONObject().put("title","video"+i).put("count",new JSONObject().put("view",i).put("comment",i-start).put("like",2))));return envelope(a);}
 static String envelope(JSONArray a)throws Exception{return new JSONObject().put("meta",new JSONObject().put("status",200)).put("data",new JSONObject().put("id","recipe").put("totalCount",a.length()).put("recommendId","redacted").put("items",a)).toString();}
 static Object[] home(){Activity a=new Activity();Object s=create("ModernShorts$State"),h=create("ModernShorts$Home");set(s,"feed",create("ModernShorts$Feed"));set(s,"home",true);set(s,"homeVisible",true);set(s,"homeView",h);set(h,"grid",new GridView());set(h,"progress",new ProgressBar());set(h,"retry",new Button());set(h,"message",new TextView());return new Object[]{a,s,h};}
 static void start(Object[] h,boolean play){call("loadFeed",h[0],h[1],h[2],play);}
 static void next(){check(!NetworkTask.todo.isEmpty(),"next request scheduled");NetworkTask.todo.remove().run();}
 static void resume(Object[] h){set(h[1],"launching",false);set(h[1],"homeVisible",true);call("lambda$2",h[1],h[0],h[2]);}
 static void more(Object[] h){call("loadMoreHome",h[0],h[1],h[2]);}
 public static void main(String[] args)throws Exception{
  Object[] h=home();Object s=h[1],v=h[2];reentrant=true;
  responses.add(rows(1,23));responses.add(rows(22,23));responses.add(rows(43,23));start(h,true);next();
  check(items(s).size()==23&&launched==0&&renders>0,"first page rendered/autoplay");check(NetworkTask.todo.isEmpty(),"no speculative requests during playback");check((int)get(v,"initialPages")==3,"budget armed on first entry");
  resume(h);check(NetworkTask.todo.size()==1,"home resume prefetch without scroll");next();check(items(s).size()==44,"dedup real parser add 21");next();check(items(s).size()==65&&NetworkTask.todo.isEmpty(),"target60 ends after two follow-ups");check(urls.size()==3,"exact first plus two requests");
  check((int)get(items(s).get(0),"comments")==0&&(int)get(items(s).get(22),"comments")==22,"real parsed zero/nonzero comment");check((int)get(s,"index")==0,"stable selected index");reentrant=false;
  responses.add(rows(1,23));more(h);next();check(items(s).size()==65,"duplicate kept out");more(h);check(NetworkTask.todo.isEmpty(),"no-progress cooldown");
  android.os.SystemClock.time+=6000;responses.add("error");more(h);next();more(h);check(NetworkTask.todo.isEmpty(),"error cooldown no storm");
  Object[] e=home();responses.add(rows(1,23));responses.add(rows(1,23));responses.add(rows(1,23));responses.add(rows(1,23));start(e,false);next();next();next();next();check(items(e[1]).size()==23&&NetworkTask.todo.isEmpty(),"max3 duplicate initial followups");
  Object[] f=home();responses.add(rows(1,23));start(f,false);next();check((int)get(f[2],"initialPages")==2,"consumed only one followup");Object stale=get(f[1],"request");set(f[1],"homeVisible",false);call("cancelPrefetch277",f[1]);check((int)get(f[2],"initialPages")==3&&NetworkTask.todo.size()==1,"refund on cancel");next();check(items(f[1]).size()==23,"canceled callback ignored");
  more(f);check(NetworkTask.todo.isEmpty(),"detached no new requests");
  responses.add(rows(22,23));resume(f);next();check(items(f[1]).size()==44,"resumed follows fresh anchor");
  set(f[1],"homeVisible",false);call("cancelPrefetch277",f[1]);next();
  account="B";responses.add(rows(1000,23));resume(f);next();check(items(f[1]).size()==23&&get(items(f[1]).get(0),"id").equals("sm1000"),"account feed reset");
  set(f[1],"homeVisible",false);call("cancelPrefetch277",f[1]);next();
  Object[] r=home();set(r[2],"order",5);responses.add(rows(1,23));start(r,true);next();check(launched==22,"random autoplay uses display first");
  Object[] m=home();JSONArray a=new JSONArray().put(JSONObject.NULL).put(new JSONObject().put("watchId","invalid")).put(new JSONObject().put("watchId","sm100").put("commentCount",7)).put(new JSONObject().put("watchId","sm101").put("content",new JSONObject().put("title","missing")));responses.add(envelope(a));start(m,true);next();check(items(m[1]).size()==2,"valid neighbors retained");check((int)get(items(m[1]).get(0),"comments")==7&&(int)get(items(m[1]).get(1),"comments")==-1,"legacy, unknown preserved");
  // Real callbacks from canceled/stale task and previous account cannot commit.
  Object[] q=home();responses.add(rows(1,23));start(q,false);next();Object old=get(q[1],"request");
  int budget=(int)get(q[2],"initialPages");responses.add(rows(200,23));start(q,false);
  Object current=get(q[1],"request");check(old!=current,"manual refresh supersedes prefetch");
  final int[] delivered={0};Class<?> result=Class.forName("e.e.a.ModernShorts$Result");
  Object proxy=java.lang.reflect.Proxy.newProxyInstance(result.getClassLoader(),new Class[]{result},(o,method,params)->{delivered[0]++;return null;});
  call("lambda$28",old,q[1],proxy,new ArrayList(),null);
  check(delivered[0]==0&&get(q[1],"request")==current,"stale callback does not clear replacement owner");
  next();next();check(items(q[1]).size()==46&&get(items(q[1]).get(0),"id").equals("sm200"),"fresh first order plus retained fallback");
  set(q[1],"homeVisible",false);call("cancelPrefetch277",q[1]);next();
  Object[] mid=home();responses.add(rows(1,23));responses.add(rows(3000,23));start(mid,false);account="C";next();
  check(items(mid[1]).isEmpty()&&NetworkTask.todo.size()==1,"in-flight old identity discarded before render");
  next();check(items(mid[1]).size()==23&&get(items(mid[1]).get(0),"id").equals("sm3000"),"fresh identity populated");
  set(mid[1],"homeVisible",false);call("cancelPrefetch277",mid[1]);next();
  // Observer remains gated on real scroll; threshold anticipates the end.
  Object[] x=home();responses.add(rows(1,23));start(x,true);next();
  set(x[1],"homeVisible",true);set(x[1],"launching",false);set(x[2],"initialPages",0);
  android.widget.AbsListView.OnScrollListener obs=(android.widget.AbsListView.OnScrollListener)create("ShortsBrowser$1",x[0],x[1],x[2]);GridView gv=(GridView)get(x[2],"grid");
  obs.onScroll(gv,0,12,23);check(NetworkTask.todo.isEmpty(),"layout callback no request");obs.onScrollStateChanged(gv,1);
  obs.onScroll(gv,0,10,23);check(NetworkTask.todo.isEmpty(),"far from end no request");
  responses.add(rows(22,23));obs.onScroll(gv,0,11,23);check(NetworkTask.todo.size()==1,"12-ahead prefetch");obs.onScroll(gv,0,12,23);check(NetworkTask.todo.size()==1,"rapid scroll single inflight");next();
  // Actual dedup/filter/cap and anchor scan over enough rows to cross hard limit.
  Object[] huge=home();ArrayList many=new ArrayList();for(int i=0;i<222;i++)many.add(create("ModernShorts$Item","sm"+i,i%10==0?"blocked":"ok"));
  int accepted=(Integer)call("append",huge[0],get(huge[1],"feed"),many);
  check(accepted==199&&items(huge[1]).size()==199,"content filter unchanged");
  many.add(create("ModernShorts$Item","sm999","ok"));many.add(create("ModernShorts$Item","sm998","ok"));call("append",huge[0],get(huge[1],"feed"),many);
  check(items(huge[1]).size()==200,"existing hard cap200");Class<?> B=Class.forName("e.e.a.ShortsBrowser");
  check(call(B,"nextAnchor",huge[1],huge[2])==null,"cap stops next request");
  long r1=(Long)call(B,"randomRank","sm1",123L),r2=(Long)call(B,"randomRank","sm1",456L);
  check(r1!=r2&&r1==(Long)call(B,"randomRank","sm1",123L),"random stable within seed, varies between seeds");
  System.out.println("PASS actual DEX Shorts control flow + JSON parser: "+checks+" checks; "+urls.size()+" fake HTTP calls");
 }
}
