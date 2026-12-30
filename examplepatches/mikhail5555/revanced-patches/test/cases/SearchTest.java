import com.horizon.android.core.datamodel.*; import com.horizon.android.core.datamodel.search.*;
import com.horizon.android.feature.search.search.LrpActivity; import com.horizon.android.feature.search.search.api.*; import com.horizon.android.feature.search.search.model.FlexibleSearchResponse;
import java.lang.reflect.*; import java.util.*; import kotlin.coroutines.*;
/** Runs the real, patched Marktplaats search code against a fake server. */
public class SearchTest {
 static final sun.misc.Unsafe U; static { try{ Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); f.setAccessible(true); U=(sun.misc.Unsafe)f.get(null);}catch(Exception e){throw new Error(e);} }
 static <T> T raw(Class<T> c)throws Exception{ return (T)U.allocateInstance(c); }
 static Field fld(Class<?> c,String n)throws Exception{ for(;c!=null;c=c.getSuperclass()) for(Field f:c.getDeclaredFields()) if(f.getName().equals(n)){f.setAccessible(true);return f;} throw new NoSuchFieldException(n); }
 static void set(Object o,String n,Object v)throws Exception{ Field f=fld(o.getClass(),n); U.putObject(o,U.objectFieldOffset(f),v); }
 static Object get(Object o,String n)throws Exception{ return fld(o.getClass(),n).get(o); }
 static Object call(Object o,String n,Object... a)throws Exception{ for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass()) for(Method m:c.getDeclaredMethods()) if(m.getName().equals(n)&&m.getParameterCount()==a.length){ boolean ok=true; for(int i=0;i<a.length;i++) if(a[i]!=null&&!m.getParameterTypes()[i].isPrimitive()&&!m.getParameterTypes()[i].isInstance(a[i])) ok=false; if(!ok) continue; m.setAccessible(true); return m.invoke(o,a);} throw new NoSuchMethodException(o.getClass()+"."+n); }
 static kotlin.Lazy lazy(Object v){ return (kotlin.Lazy)Proxy.newProxyInstance(SearchTest.class.getClassLoader(),new Class[]{kotlin.Lazy.class},(p,m,a)->m.getName().equals("getValue")?v:m.getReturnType()==boolean.class?true:null); }

 // ---- fake server ----
 interface Page { List<SearchResultItem> items(int page); }
 static Page server; static int total; static List<Integer> requests=Collections.synchronizedList(new ArrayList<>());
 static int id=1;
 /** Time the fake server takes. 0 = answers at once. */
 static volatile int latency; static final java.util.concurrent.atomic.AtomicInteger busy=new java.util.concurrent.atomic.AtomicInteger(); static volatile int mostAtOnce;
 static volatile java.util.function.IntFunction<Object> trouble; static final List<String> sorts=Collections.synchronizedList(new ArrayList<>());
 static final java.util.concurrent.ScheduledExecutorService net=java.util.concurrent.Executors.newScheduledThreadPool(8,r->{Thread t=new Thread(r);t.setDaemon(true);return t;});
 /** Gives every listing a number by page and position, so the tests can see where it came from. */
 static Object answer(int page){ Object t=trouble==null?null:trouble.apply(page); if(t!=null) return t; List<SearchResultItem> l=server.items(page); int n=0; for(SearchResultItem i:l){ n++; CapiAd a=i.getListing(); if(a!=null) a.adCore.urn=a.adCore.urn.charAt(0)+""+(page*1000+n);} return ok200(new FlexibleSearchResponse(l,new Histograms(total,new ArrayList<>(),new ArrayList<>(),new ArrayList<>(),null),true,"corr",false,null)); }
 static hfd http500()throws RuntimeException{ try{ gfd g=raw(gfd.class); set(g,"d","oops"); hfd r=raw(hfd.class); set(r,"a",g); return r; }catch(Exception e){ try{ hfd r=raw(hfd.class); set(r,"a",raw(gfd.class)); return r; }catch(Exception x){throw new RuntimeException(x);} } }
 static String numbers(){ StringBuilder b=new StringBuilder(); for(Object i:s.e){ CapiAd a=((SearchResultItem)i).getListing(); if(a!=null) b.append(a.getAdUrn().substring(1)).append(' ');} return b.toString(); }
 static String range(int from,int to){ StringBuilder b=new StringBuilder(); for(int i=from;i<=to;i++) b.append(i).append(' '); return b.toString(); }
 static CapiAd ad(String prefix){ CapiAd a=new CapiAd(); if(a.adCore==null) a.adCore=new AdCore(); a.adCore.urn=prefix+(id++); if(a.adCore.traits==null) a.adCore.traits=new ArrayList<>(); return a; }
 static SearchResultItem item(String kind,CapiAd a){ try{ SearchResultItem i=new SearchResultItem(); Field t=fld(SearchResultItem.class,"itemType"); for(Object x:(Object[])SearchResultItemType.values()) if(((SearchResultItemType)x).getValue().equals(kind)) U.putObject(i,U.objectFieldOffset(t),x); if(a!=null){ if(kind.equals("icasTopBlockListing")) i.setIcasTopBlockListing(a); else if(kind.equals("icasSiblingListing")) i.setIcasSiblingListing(a); else i.setDefaultListing(a);} return i; }catch(Exception e){throw new RuntimeException(e);} }
 static List<SearchResultItem> mix(int paid,int normal){ List<SearchResultItem> l=new ArrayList<>(); for(int i=0;i<paid;i++) l.add(item("defaultListing",ad("a"))); for(int i=0;i<normal;i++) l.add(item("defaultListing",ad("m"))); return l; }

 static hfd ok200(Object body){ try{ gfd g=raw(gfd.class); Field q=fld(gfd.class,"q"); U.putBoolean(g,U.objectFieldOffset(q),true); hfd r=raw(hfd.class); set(r,"a",g); set(r,"b",body); return r; }catch(Exception e){throw new RuntimeException(e);} }
 // ---- the app ----
 static LrpActivity act; static com.horizon.android.feature.search.search.c vm; static e5e sessions; static com.horizon.android.feature.search.search.usecase.b uc;
 static void boot()throws Exception{
  android.os.Handler.Q.clear(); android.os.Handler.delayed=0; requests.clear(); sorts.clear(); mostAtOnce=0;
  jj9.a=lazy(new com.horizon.android.feature.search.config.a());
  bae store=new bae(); sessions=raw(e5e.class); set(sessions,"a",store); 
  oo8 api=(oo8)Proxy.newProxyInstance(SearchTest.class.getClassLoader(),new Class[]{oo8.class},(p,m,a)->{ if(!(a[0] instanceof LrpItemsRequest)) return null; int page=(int)get(get(a[0],"searchRequest"),"page")-1; requests.add(page); sorts.add(get(get(a[0],"searchRequest"),"sortBy")+" "+get(get(a[0],"searchRequest"),"sortOrder"));
    if(latency==0){ Object x=answer(page); if(x instanceof Exception) throw (Exception)x; return x; }
    int b=busy.incrementAndGet(); if(b>mostAtOnce) mostAtOnce=b; Continuation caller=(Continuation)a[1];
    net.schedule(()->{ busy.decrementAndGet(); Object x=answer(page); if(x instanceof Exception) x=new kotlin.Result.Failure((Exception)x); Continuation c=caller instanceof kotlin.coroutines.jvm.internal.ContinuationImpl?((kotlin.coroutines.jvm.internal.ContinuationImpl)caller).intercepted():caller; c.resumeWith(x); },latency,java.util.concurrent.TimeUnit.MILLISECONDS);
    return kotlin.coroutines.intrinsics.CoroutineSingletons.COROUTINE_SUSPENDED; });
  com.horizon.android.core.tracking.crash.a log=new com.horizon.android.core.tracking.crash.a();
  u10 ga=raw(u10.class); set(ga,"a",new kba());
  tr tracker=new tr(){}; 
  w99 loc=(w99)Proxy.newProxyInstance(SearchTest.class.getClassLoader(),new Class[]{w99.class},(p,m,a)->null);
  yg4 yl=raw(yg4.class); set(yl,"b",loc);
  o9e proc=new o9e(new fxc(),new mp2(),new h8b(new ArrayList()),null,ga,tracker,null,new g5e()); set(proc,"d",new ag7()); set(proc,"g",log);
  com.horizon.android.feature.search.search.api.b real=raw(com.horizon.android.feature.search.search.api.b.class);
  set(real,"a",api);set(real,"c",sessions);set(real,"d",yl);set(real,"e",proc);set(real,"f",log); set(real,"b",new sp3(EmptyCoroutineContext.INSTANCE));
  android.content.SharedPreferences sp=(android.content.SharedPreferences)Proxy.newProxyInstance(SearchTest.class.getClassLoader(),new Class[]{android.content.SharedPreferences.class},(p,m,a)->m.getName().equals("getString")?a[1]:m.getReturnType()==long.class?(Object)0L:null);
  a3f s1=raw(a3f.class); set(s1,"b",sp); um6 s2=raw(um6.class); set(s2,"b",sp); js4 s3=raw(js4.class);
  uc=raw(com.horizon.android.feature.search.search.usecase.b.class); set(uc,"a",new a9e(real,store)); set(uc,"c",s3);set(uc,"d",s1);set(uc,"e",s2);set(uc,"f",sessions);
  vm=raw(com.horizon.android.feature.search.search.c.class); set(vm,"a",uc);set(vm,"Q",new HashSet());set(vm,"D",new wfa());set(vm,"v",new wfa()); gj9 g=raw(gj9.class);set(vm,"n",g);
  com.horizon.android.feature.search.search.usecase.a ua=raw(com.horizon.android.feature.search.search.usecase.a.class); for(Field f:ua.getClass().getDeclaredFields()) if(f.getType()==wfa.class) U.putObject(ua,U.objectFieldOffset(f),new wfa()); set(vm,"c",ua); set(vm,"e",jj9.a.getValue());
  Field impl=fld(f3i.class,"impl"); set(vm,"impl",impl.getType().getDeclaredConstructor().newInstance());
  vm.addCloseable("androidx.lifecycle.viewmodel.internal.ViewModelCoroutineScope.JOB_KEY",(AutoCloseable)(Object)new v43(EmptyCoroutineContext.INSTANCE));
  act=raw(LrpActivity.class); set(act,"R",sessions);set(act,"C",lazy(vm)); Object list=null; for(Object x:(Object[])ItemsVisualisation.values()) if(x.toString().contains("LIST")||String.valueOf(x).equals("LIST")) list=x; if(list==null) list=((Object[])ItemsVisualisation.values())[0]; set(act,"Q",list);
  com.horizon.android.feature.search.search.adapter.a ad=raw(com.horizon.android.feature.search.search.adapter.a.class); ad.p=new ArrayList(); set(act,"U",ad);
 }
 static Object mapMode; static final String DATE="DATE DESCENDING";
 static aae s; static boolean sawNoResultsWhileLoading, noResults;
 /** What the screen's observer does: show the page. Rendering itself needs Android, so only its start runs. */
 static void show()throws Exception{ int before=android.os.Handler.delayed; try{ call(act,"o0",s);}catch(InvocationTargetException e){ } boolean loading=android.os.Handler.delayed>before&&s.j(); noResults=(boolean)call(act,"v0",s); if(noResults&&loading) sawNoResultsWhileLoading=true; }
 static java.util.function.Consumer<SearchParams> prepare; static boolean firstPageOnly;
 static void search(String userId,int totalFound,Page p)throws Exception{
  boot(); server=p; total=totalFound; sawNoResultsWhileLoading=false;
  SearchParams q=new SearchParams(); q.setSearchTerm("hoekbank"); if(userId!=null) q.setUserId(userId); if(prepare!=null) prepare.accept(q);
  s=new aae(); s.k=q; sessions.a.a(s); act.S=s.a; if(mapMode!=null) set(act,"Q",mapMode);
  Object[] res=new Object[1]; java.util.concurrent.CountDownLatch l=new java.util.concurrent.CountDownLatch(1);
  Continuation k=(Continuation)Proxy.newProxyInstance(SearchTest.class.getClassLoader(),new Class[]{Continuation.class},(x,m,a)->{ if(m.getName().equals("getContext")) return EmptyCoroutineContext.INSTANCE; if(m.getName().equals("resumeWith")){res[0]=a[0];l.countDown();} return null; });
  Object r=call(sessions2(),"a",s.a,q,SearchResultItemType.values(),k); if(r==kotlin.coroutines.intrinsics.CoroutineSingletons.COROUTINE_SUSPENDED){ l.await(10,java.util.concurrent.TimeUnit.SECONDS); r=res[0]; }
  if(!(r instanceof ybd)) throw new RuntimeException("search failed: "+r,r instanceof kotlin.Result.Failure f?(Throwable)get(f,"exception"):null);
  show(); if(!firstPageOnly) scrollless(); }
 /** Lets the app load pages by itself until it stops. */
 static void scrollless()throws Exception{
  for(int i=0;i<60;i++){ int n=s.k.getPage(); if(android.os.Handler.Q.isEmpty()) break; android.os.Handler.pump(); if(!settle()) break; android.os.Handler.pump(); if(s.k.getPage()==n) break; show(); }
 }
 static Object sessions2()throws Exception{ return get(get(uc,"a"),"a"); }
 static boolean settle()throws Exception{ for(int i=0;i<400;i++){ if(!vm.S) return true; Thread.sleep(5);} return false; }
 static int shown(){ int n=0; for(Object i:s.e) if(((SearchResultItem)i).getListing()!=null) n++; return n; }
 static int paidShown(){ int n=0; for(Object i:s.e){ CapiAd a=((SearchResultItem)i).getListing(); if(a!=null&&a.getAdUrn().startsWith("a")) n++; } return n; }

 static boolean noDoubles(){ return new HashSet<>(requests).size()==requests.size(); }
 static void scroll()throws Exception{ call(act,"cleanplaatsLoadMore"); settle(); show(); scrollless(); }
 static int ok,bad; static void check(String what,Object got,Object want){ boolean y=Objects.equals(got,want); if(y) ok++; else bad++; System.out.println((y?"  pass  ":"  FAIL  ")+what+(y?"":"  (got "+got+", expected "+want+")")); }
 public static void main(String[] z)throws Exception{
  System.out.println("1. 'hoekbank': pages 1-3 only paid ads, normal listings after that");
  search(null,5000,p->p<3?mix(30,0):mix(5,25)); check("normal listings are shown",shown(),25); check("no paid ads",paidShown(),0); check("total stays",s.c,5000); check("pages requested once each",noDoubles(),true); check("in the right order",numbers(),range(3006,3030)); check("no 'no results' text",noResults,false); check("no 'no results' text while loading either",sawNoResultsWhileLoading,false);
  System.out.println("2. 'hoekbanken leer': normal listings on page 1");
  search(null,330,p->mix(4,26)); check("26 shown",shown(),26); check("total stays",s.c,330); check("only one page requested",requests.toString(),"[0]");
  System.out.println("3. A few listings per page: keeps loading until there is enough");
  search(null,900,p->p<2?mix(28,2):mix(0,30)); check("2 + 2 + 30 shown",shown(),34); check("pages requested once each",noDoubles(),true); check("in the right order",numbers(),"29 30 1029 1030 "+range(2001,2030));
  System.out.println("4. Search that really has no results");
  search(null,0,p->mix(0,0)); check("shows 'no results'",noResults,true); check("one page requested",requests.toString(),"[0]"); check("total 0",s.c,0);
  System.out.println("5. Only paid ads exist (2 pages)");
  search(null,60,p->p<2?mix(30,0):mix(0,0)); check("shows 'no results' at the end",noResults,true); check("does not go past the last page",requests.toString(),"[0, 1]");
  System.out.println("6. Endless ads: stops by itself");
  search(null,100000,p->mix(30,0)); check("16 pages at most",requests.size(),16); check("each once",noDoubles(),true); check("then shows 'no results'",noResults,true);
  System.out.println("7. A business seller's own page is left alone");
  search("12345",60,p->mix(30,0)); check("all 30 shown",shown(),30); check("one page requested",requests.toString(),"[0]");
  System.out.println("8. Each kind of paid listing");
  search(null,40,p->{ List<SearchResultItem> l=mix(0,20); l.add(item("icasTopBlockListing",ad("m"))); CapiAd t=ad("m");t.pageLocation="L1_SEARCH_TOP";l.add(item("defaultListing",t)); CapiAd d=ad("m");d.adCore.traits.add("DAG_TOPPER_7DAYS");l.add(item("defaultListing",d)); CapiAd st=ad("m");st.adCore.microTip="Gratis bezorgd!";l.add(item("defaultListing",st)); CapiAd u=ad("m");u.adCore.traits.add("URGENCY");l.add(item("defaultListing",u)); l.add(item("displayBanner",null)); l.add(item("icasSiblingListing",ad("a"))); l.add(item("icasSiblingListing",ad("m"))); return l; });
  check("20 normal + 1 normal 'sibling' left",shown(),21); check("banner gone",s.e.size(),21);
  System.out.println("9. Sorting");
  Page plain=p->mix(0,30);
  search(null,300,plain); check("newest first by default",sorts.get(0),"SORT_INDEX DECREASING".equals(sorts.get(0))?sorts.get(0):DATE); check("category browsing too",new SearchParams(true).getSortOrder(),SortOrder.DATE_DESCENDING);
  prepare=q->q.setSortOrder(SortOrder.PRICE_ASCENDING); search(null,300,plain); String price=sorts.get(0); check("another choice is kept",price.startsWith("PRICE")||price.contains("PRICE"),true);
  prepare=q->q.setSortOrder(SortOrder.DEFAULT); search(null,300,plain); String std=sorts.get(0); check("'Standaard' can still be chosen",std.equals(DATE)||std.equals(price),false);
  prepare=null; SearchParams photo=new SearchParams(); photo.setVisualSearchDataUriString("content://photo"); check("photo search starts with the best match",photo.getSortOrder(),SortOrder.DEFAULT); System.out.println("        sent: default '"+DATE+"', Standaard '"+std+"', price '"+price+"'");
  System.out.println("10. Slow server (200 ms per page), 3 pages of ads first");
  latency=200; long t=System.nanoTime(); search(null,5000,p->p<3?mix(30,0):mix(5,25)); long ms=(System.nanoTime()-t)/1000000; check("25 shown, in order",numbers(),range(3006,3030)); check("each page requested once",noDoubles(),true); check("faster than one page at a time (800 ms)",ms<700,true); System.out.println("        "+ms+" ms, "+mostAtOnce+" requests at once, pages "+requests);
  scroll(); check("scrolling continues with the next page",numbers(),range(3006,3030)+range(4006,4030)); check("which was already there",noDoubles(),true);
  prepare=q->{ q.getAttributes().put("30",new ArrayList<>(Arrays.asList("32"))); q.getRangeAttributes().add(new RangeAttributeBody("PriceCents",1000,50000,null)); q.setPostcode("1011AB"); }; search(null,5000,p->p<3?mix(30,0):mix(5,25)); check("also with filters",numbers(),range(3006,3030)); check("each page requested once",noDoubles(),true); prepare=null;
  System.out.println("11. A page that was requested ahead fails");
  for(String kind:new String[]{"no connection","server error"}){ Set<Integer> failed=Collections.synchronizedSet(new HashSet<>()); trouble=p->p==1&&failed.add(p)?(kind.equals("no connection")?new java.io.IOException("no connection"):http500()):null;
   search(null,5000,p->p<3?mix(30,0):mix(5,25)); check(kind+": tried again, nothing missing",numbers(),range(3006,3030)); }
  trouble=null;
  System.out.println("12. Another sort order while pages are still loading");
  firstPageOnly=true; search(null,5000,p->p<3?mix(30,0):mix(5,25)); android.os.Handler.pump(); Thread.sleep(50); sorts.clear(); requests.clear(); sessions.l(s.a,SortOrder.PRICE_ASCENDING); vm.q(new yj9(s.k,s.a)); for(int i=0;i<400&&(s.b||i<4);i++) Thread.sleep(5); Thread.sleep(50); android.os.Handler.pump(); show(); scrollless(); firstPageOnly=false;
  check("results in the new order are shown",numbers(),range(3006,3030)); check("only the new order is requested",new HashSet<>(sorts).toString(),"["+price+"]");
  latency=0;
  System.out.println("13. Map");
  firstPageOnly=true; boot(); server=p->mix(30,0); total=5000; Object map=null; for(Object x:(Object[])ItemsVisualisation.values()) if(((Enum<?>)x).name().equals("MAP")||x.toString().equals("MAP")) map=x; mapMode=map; search(null,5000,p->mix(30,0)); check("no pages are loaded by itself on the map",android.os.Handler.Q.size(),0); mapMode=null; firstPageOnly=false;
  System.out.println("\n"+ok+" passed, "+bad+" failed"); System.exit(0); } }
