import com.horizon.android.core.datamodel.*; import com.horizon.android.core.datamodel.search.*; import com.horizon.android.feature.search.search.model.FlexibleSearchResponse;
import java.io.*; import java.lang.reflect.Field; import java.util.*; import org.objectweb.asm.*;
/**
 * Tests what each switch of the filter hides, with the app's own classes. The switches are set here in the
 * same way as the patches do it: by replacing what hideTopAds() and so on return.
 */
public class FilterTest {
 static final String FILTER="app.cleanplaats.extension.ListingFilter";
 /** A copy of the extension with these switches. */
 static Class<?> filter(Map<String,Object> switches)throws Exception{ return new ClassLoader(FilterTest.class.getClassLoader()){
   protected Class<?> loadClass(String n,boolean r)throws ClassNotFoundException{ if(!n.startsWith("app.cleanplaats.")) return super.loadClass(n,r); Class<?> c=findLoadedClass(n); if(c!=null) return c;
    try(InputStream in=getResourceAsStream(n.replace('.','/')+".class")){ ClassWriter w=new ClassWriter(0); new ClassReader(in).accept(new ClassVisitor(Opcodes.ASM9,w){ public MethodVisitor visitMethod(int a,String m,String d,String s,String[] e){ MethodVisitor v=super.visitMethod(a,m,d,s,e); Object x=n.equals(FILTER)&&d.startsWith("()")?switches.get(m):null; if(x==null) return v;
        v.visitCode(); if(x instanceof Boolean){v.visitInsn((Boolean)x?Opcodes.ICONST_1:Opcodes.ICONST_0);v.visitInsn(Opcodes.IRETURN);}else{v.visitLdcInsn(x);v.visitInsn(Opcodes.ARETURN);} v.visitMaxs(1,0); v.visitEnd(); return null; } },0); byte[] b=w.toByteArray(); return defineClass(n,b,0,b.length); }catch(IOException e){throw new ClassNotFoundException(n,e);} } }.loadClass(FILTER); }
 static final String[] ALL={"hideTopAds","hideDagtoppers","hideBusinessAds","hideStickers","hideReserved","hideBanners"};
 static Map<String,Object> on(String... names){ Map<String,Object> m=new HashMap<>(); for(String s:ALL) m.put(s,false); m.put("blockedWords",""); m.put("blockedSellers",""); for(String s:names) m.put(s,true); return m; }
 static Map<String,Object> with(Map<String,Object> m,String k,Object v){ m.put(k,v); return m; }

 // One listing of each kind. The name is only used in the results.
 static final Map<Object,String> names=new IdentityHashMap<>(); static final List<SearchResultItem> all=new ArrayList<>();
 static CapiAd add(String name,String type,String prefix)throws Exception{ CapiAd a=prefix==null?null:SearchTest.ad(prefix); if(a!=null) a.adCore.title="Fiets"; SearchResultItem i=SearchTest.item(type,a); names.put(i,name); all.add(i); return a; }
 static void listings()throws Exception{ String L="defaultListing";
  add("normal",L,"m"); add("banner","displayBanner",null); add("nativeAd","srpHeaderNativeAd",null); CapiAd top=add("topAd","icasTopBlockListing","m"); CapiAd copy=add("topAdCopy",L,"m"); copy.adCore.urn=top.adCore.urn;
  add("dagtopper",L,"m").adCore.traits.add("DAG_TOPPER_7DAYS"); add("business",L,"a"); add("sticker",L,"m").adCore.microTip="Nieuw!"; add("emptySticker",L,"m").adCore.microTip=" "; add("urgent",L,"m").adCore.traits.add("URGENCY");
  reserve(add("reserved",L,"m")); add("wordInTitle",L,"m").adCore.title="GEZOCHT: fiets"; add("wordInText",L,"m").adCore.description="Rem is defect";
  SellerInformation s=SearchTest.raw(SellerInformation.class); s.name="Foo BV "; add("seller",L,"m").sellerInformation=s; }
 static void reserve(CapiAd a)throws Exception{ Object flags=SearchTest.get(a,"flags"); if(flags==null){ flags=SearchTest.raw(SearchTest.fld(CapiAd.class,"flags").getType()); SearchTest.set(a,"flags",flags); }
  for(Field f:flags.getClass().getDeclaredFields()) if(f.getName().equals("reserved")){ long o=SearchTest.U.objectFieldOffset(f); if(f.getType()==boolean.class) SearchTest.U.putBoolean(flags,o,true); else SearchTest.U.putObject(flags,o,true); }
  if(!a.isReserved()) throw new IllegalStateException("could not mark the listing as reserved"); }
 /** The names of what the filter hides. */
 static String hidden(Map<String,Object> switches,boolean sellerPage)throws Exception{ SearchParams p=new SearchParams(); if(sellerPage) p.setUserId("123");
  FlexibleSearchResponse r=(FlexibleSearchResponse)filter(switches).getMethod("filterSearch",FlexibleSearchResponse.class,SearchParams.class).invoke(null,new FlexibleSearchResponse(new ArrayList<>(all),null,null,null,null,null),p);
  List<String> gone=new ArrayList<>(); for(SearchResultItem i:all) if(!r.getItems().contains(i)) gone.add(names.get(i)); return String.join(" ",gone); }
 static FeedItem feed(String urn,String title)throws Exception{ FeedItem f=new FeedItem(); SearchTest.set(f,"urn",urn); SearchTest.set(f,"title",title); return f; }
 static int feedLeft(Map<String,Object> switches,FeedItem... items)throws Exception{ return ((List<?>)filter(switches).getMethod("filterFeed",List.class).invoke(null,Arrays.asList(items))).size(); }

 public static void main(String[] z)throws Exception{ listings();
  SearchTest.check("everything off hides nothing",hidden(on(),false),"");
  SearchTest.check("Hide Topadvertenties",hidden(on("hideTopAds"),false),"topAd topAdCopy");
  SearchTest.check("Hide Dagtoppers",hidden(on("hideDagtoppers"),false),"dagtopper");
  SearchTest.check("Hide business ads",hidden(on("hideBusinessAds"),false),"business");
  SearchTest.check("Hide listings with opvalstickers",hidden(on("hideStickers"),false),"sticker urgent");
  SearchTest.check("Hide banners",hidden(on("hideBanners"),false),"banner nativeAd");
  SearchTest.check("Hide reserved listings",hidden(on("hideReserved"),false),"reserved");
  SearchTest.check("Blocked words, in title or text",hidden(with(on(),"blockedWords"," gezocht, ,defect"),false),"wordInTitle wordInText");
  SearchTest.check("Blocked sellers",hidden(with(on(),"blockedSellers","foo bv"),false),"seller");
  SearchTest.check("part of a seller name is not enough",hidden(with(on(),"blockedSellers","foo"),false),"");
  SearchTest.check("on a seller's page only banners are hidden",hidden(with(on(ALL),"blockedWords","fiets"),true),"banner nativeAd");
  SearchTest.check("homepage: business ads hidden",feedLeft(on("hideBusinessAds"),feed("a1","x"),feed("m1","y")),1);
  SearchTest.check("homepage: blocked words hidden",feedLeft(with(on(),"blockedWords","gezocht"),feed("m1","Gezocht"),feed("m2","y")),1);
  SearchTest.check("homepage: never empty",feedLeft(on("hideBusinessAds"),feed("a1","x")),1);
  System.out.println("\n"+SearchTest.ok+" passed, "+SearchTest.bad+" failed"); System.exit(SearchTest.bad); } }
