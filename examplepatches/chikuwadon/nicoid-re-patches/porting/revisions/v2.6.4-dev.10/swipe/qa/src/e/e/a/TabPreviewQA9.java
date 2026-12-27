package e.e.a;
import android.app.Activity;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.view.*;
import android.widget.ListView;
import java.util.*;
public final class TabPreviewQA9 {
 static int checks; static void ok(boolean o,String m){checks++;if(!o)throw new AssertionError(m);}
 static final MultiTabs227.Host host=new MultiTabs227.Host();static final Map<String,View> keep=new HashMap<>();
 static SavedTabs227.Tab tab(String id){var t=new SavedTabs227.Tab();t.id=id;t.url="route-"+id;MultiTabs227.model.tabs.put(id,t);return t;}
 static ListView view(){ListView l=new ListView();l.children.add(new View());return l;}
 static Bitmap put(SavedTabs227.Tab t,View v){host.currentId=t.id;host.body=v;keep.put(t.id,v);return TabPreview309.capture(host,v);}
 static Bitmap get(SavedTabs227.Tab t){return TabPreview309.get(host,t,view());}
 static void fresh(){TabPreview309.clear();MultiTabs227.model.tabs.clear();keep.clear();host.a=new Activity();TabPreview309.observe(host.a);PageCache.epoch++;SystemClock.now=10000;}
 static void budget(){
   long mb=1048576;
   ok(TabWarmBudget309.limit(true,false,200*mb)==2,"low RAM cap");
   ok(TabWarmBudget309.limit(false,true,200*mb)==2,"pressure cap");
   ok(TabWarmBudget309.limit(false,false,23*mb)==2&&TabWarmBudget309.limit(false,false,24*mb)==3&&TabWarmBudget309.limit(false,false,48*mb)==4&&TabWarmBudget309.limit(false,false,80*mb)==6,"heap thresholds");
   var cache=new LinkedHashMap<String,VideoTabInlineController248.Parked>(16,.75f,true);
   cache.put("info-A",new VideoTabInlineController248.Parked(1));cache.put("video-held",new VideoTabInlineController248.Parked(0));cache.put("info-B",new VideoTabInlineController248.Parked(1));cache.put("video-other",new VideoTabInlineController248.Parked(0));
   ok("video-other".equals(TabWarmBudget309.victimAt(cache,null,0,6,"video-held")),"held engine protected; player limit separate");
   ok(TabWarmBudget309.victimAt(cache,null,1,6,"video-held")==null,"info page doesn't evict when enough slots");
   cache.get("info-A");
   ok("info-B".equals(TabWarmBudget309.victimAt(cache,null,1,3,"video-held")),"low-memory oldest eligible LRU");
   cache.remove("video-other");
   ok("info-B".equals(TabWarmBudget309.victimAt(cache,null,1,2,"video-held")),"mounted page pressure not held playback");
   cache.clear();cache.put("video-held",new VideoTabInlineController248.Parked(0));
   var active=tab("active");active.videoHistory248=new VideoTabHistory248();active.videoHistory248.e=new VideoTabHistory248.Entry(0);
   ok(TabWarmBudget309.victimAt(cache,active,0,2,"video-held")==null,"never evict protected player");
 }
 public static void main(String[] a){budget();
  fresh();ListView v=view();var t=tab("a");
  Bitmap first=put(t,v);ok(first!=null,"initial capture");
  ok(put(t,v)==first,"same page no unnecessary generation");
  v.first=2;ok(put(t,v)!=first,"scroll invalidates preview");
  t.url="new route";ok(get(t)==null,"same id changed route refused");
  put(t,v);t.item="new item";ok(get(t)==null,"item changed");
  put(t,v);PageCache.epoch++;ok(get(t)==null,"refresh epoch");
  put(t,v);PreferenceManager.change("login_mail");ok(get(t)==null,"account epoch");TabPreview309.observe(host.a);
  put(t,v);TabPreview309.observe(host.a);SystemClock.now+=120000;ok(get(t)==null,"exact expiry");
  put(t,v);Activity owner=host.a;host.a=new Activity();TabPreview309.observe(host.a);host.a.task=2;
  ok(get(t)==null,"foreign task rejected");host.a=owner;
  put(t,v);Activity alternate=new Activity();host.a=alternate;TabPreview309.observe(host.a);owner.w.a.flags=8192;
  ok(get(t)==null,"source secure after capture");owner.w.a.flags=0;host.a=owner;
  View wrong=view();wrong.width=101;ok(TabPreview309.get(host,t,wrong)==null,"geometry invalidates");
  put(t,v);host.a.dead=true;ok(get(t)==null,"destroyed owner refused");host.a.dead=false;
  v.width=100;v.layout=true;ok(put(t,v)==null,"never capture unstable geometry");v.layout=false;
  v.shown=false;ok(put(t,v)==null,"never capture hidden page");v.shown=true;
  v.children.add(new SurfaceView());ok(put(t,v)==null,"no SurfaceView snapshot");v.children.remove(1);
  v.children.add(new android.webkit.WebView());ok(put(t,v)==null,"no WebView snapshot");v.children.remove(1);
  host.a.w.a.flags=8192;ok(put(t,v)==null,"secure capture refused");host.a.w.a.flags=0;
  t.screen="video";ok(put(t,v)==null,"video excluded");t.screen="list";
  fresh();ArrayList<SavedTabs227.Tab> tabs=new ArrayList<>();
  for(int i=0;i<12;i++){var x=tab(""+i);tabs.add(x);ok(put(x,view())!=null,"warm preview "+i);}
  ok(get(tabs.get(0))!=null,"hit oldest to promote");
  var x=tab("12");put(x,view());ok(get(tabs.get(1))==null&&get(tabs.get(0))!=null,"12-entry access-order eviction");
  TabPreview309.destroy(host);ok(get(x)==null&&TabPreview235.CACHE.data.isEmpty(),"destroy releases ownership");
  System.out.println("Independent actual-DEX preview route/LRU/geometry/account/security checks="+checks);
 }
}
