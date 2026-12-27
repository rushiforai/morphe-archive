package e.e.a;
import java.lang.reflect.*;
import java.lang.ref.*;
/** Real DEX method bodies for route selection, persistent descriptor/history checks,
 * opener recording and removal. Fake request/restore sinks, active-view status and Android owner. */
public class RouteProbe {
 static SavedTabs227 d;static VideoTabInlineController248 c;static boolean old;static int num,wrong;
 static Method open,origin,current;
 static void ok(boolean v){if(!v)throw new AssertionError("Case "+num);num++;}
 static void improvement(boolean v){if(!v)wrong++;if(!old)ok(v);else num++;}
 static SavedTabs227$Tab tab(String id,String item,int page){SavedTabs227$Tab t=new SavedTabs227$Tab();t.id=id;t.item=item;t.kind=3;t.type=0;t.folder=-1;t.url="";t.screen="video";t.videoHistory248=new VideoTabHistory248(id);t.videoHistory248.open(item,item,page);return t;}
 static void req(boolean fresh,String id,int page,int pos,boolean full)throws Exception{c.target=null;c.operation=0;ok((Boolean)open.invoke(c,fresh,id,id,page,pos,full));}
 static void setup(){d=new SavedTabs227(); MultiTabs227.store=d;c=new VideoTabInlineController248();c.host=new MultiTabs227$Host();c.host.currentId=d.selected="rank";c.owner=new android.app.Activity();TabRoutes228.foreground=new WeakReference(c.owner);SavedTabs227$Tab a=tab("rank","sm1",0);a.screen="ranking";d.tabs.add(a);}
 public static void main(String[]args)throws Exception{
 old=args[0].equals("old");open=VideoTabInlineController248.class.getDeclaredMethod("openSlot",boolean.class,String.class,String.class,int.class,int.class,boolean.class);open.setAccessible(true);origin=VideoTabInlineController248.class.getDeclaredMethod("recordVideoOpener257",VideoTabInlineController248$Request.class);origin.setAccessible(true);current=VideoTabInlineController248.class.getDeclaredMethod("current",VideoTabInlineController248$Request.class);current.setAccessible(true);
 for(String screen:new String[]{"ranking","search","mylist","playlist","history","related","feed"}){
 setup();((SavedTabs227$Tab)d.tabs.get(0)).screen=screen;
 SavedTabs227$Tab a=tab("ta","sm100",1),b=tab("tb","sm200",0),pb=tab("tp","sm100",0);
 d.tabs.add(a);d.tabs.add(b);d.tabs.add(pb);c.lastVideoId=b.id;
 req(false,"sm301",0,0,false);improvement(c.target==null&&c.operation==1);
 req(false,"sm302",1,0,false);improvement(c.target==null&&c.operation==1);
 req(false,"sm100",1,0,false);improvement(c.target==a&&c.operation==2);
 req(false,"sm100",0,0,false);improvement(c.target==pb&&c.operation==2);
 req(false,"sm100",2,0,false);improvement(c.target==null&&c.operation==1);
 req(false,"sm100",0,1500,false);improvement(c.target==pb&&c.operation==1);
 req(false,"sm100",0,0,true);improvement(c.target==pb&&c.operation==1);
 req(true,"sm200",0,0,false);ok(c.target==null&&c.operation==1);
 // A stale mounted flag or retained active player must never outrank the selected logical list.
 c.active=b;c.mounted=true;req(false,"sm301",0,0,false);improvement(c.target==null&&c.operation==1);
 c.host.currentId=d.selected=b.id;req(false,"sm311",1,0,false);ok(c.target==b&&c.operation==1);
 req(true,"sm200",0,0,false);ok(c.target==null&&c.operation==1);
 c.mounted=false;c.active=null;c.host.currentId=d.selected="rank";
 ok(a.videoHistory248.size()==1&&b.videoHistory248.size()==1&&pb.videoHistory248.size()==1);
 // History or label equality alone does not grant tab ownership.
 b.videoHistory248.open("sm250","title",0);b.item="sm250";req(false,"sm200",0,0,false);improvement(c.target==null&&c.operation==1);
 // Prefer exact logical IDs; two explicit independent opens of one video are allowed.
 SavedTabs227$Tab dupe=tab("copy","sm100",1);d.tabs.add(dupe);
 improvement(MultiTabs227.match(a)==a);improvement(MultiTabs227.match(dupe)==dupe);improvement(MultiTabs227.match(pb)==pb);
 SavedTabs227$Tab query=tab("new-request","sm990",1);improvement(MultiTabs227.match(query)==null);
 SavedTabs227$Tab mismatch=tab("bad","sm100",1);mismatch.item="sm777";d.tabs.add(mismatch);req(false,"sm777",1,0,false);improvement(c.target==null);
 // More than 12 tabs; cache policy is not used to allocate logical identities.
 for(int i=0;i<30;i++)d.tabs.add(tab("t"+i,"sm"+(400+i),i%3));
 for(int i=0;i<30;i++){req(false,"sm"+(400+i),i%3,0,false);improvement(c.target==d.find("t"+i)&&c.operation==2);}
 // Process-style cold logical state: real history encode/decode with two video IDs/pages,
 // independent of mounted or parked views. Production validity and saved position retained.
 SavedTabs227$Tab p=VideoTabPersistence248.create("sm333","one",0);
 String savedId=p.id;p.position=1234;org.json.JSONObject record=p.json();
 SavedTabs227$Tab restored=new SavedTabs227$Tab(new org.json.JSONObject(record.toString()));d.tabs.add(restored);
 ok(restored.position==1234&&VideoTabPersistence248.valid(restored)&&restored.videoHistory248.current().page==0);
 req(false,"sm333",0,0,false);improvement(c.target==restored&&c.operation==2);
 req(false,"sm333",1,0,false);improvement(c.target==null&&c.operation==1);
 // A fresh logical ID and persisted history are independent of the warm-view LRU.
 SavedTabs227$Tab other=VideoTabPersistence248.create("sm333","other",0); ok(!savedId.equals(other.id));
 // Repeated mixed choices must not mutate any previously opened history or make a cold target eligible.
 for(int i=0;i<16;i++){req(false,"sm"+(400+i),i%3,0,false);improvement(c.target==d.find("t"+i)&&c.operation==2);}
 // Unmodified metadata/scroll remains on original objects during lookup.
 a.top=77;a.position=18299;req(false,"sm100",1,0,false);ok(a.top==77&&a.position==18299);
 // Close selected child restores its creator; missing creator falls back.
 VideoTabInlineController248$Request r=new VideoTabInlineController248$Request();r.data=d;r.tab=query;r.create=true;origin.invoke(c,r);improvement("rank".equals(query.opener257));d.tabs.add(query);d.selected=query.id;d.closeSelection257(query.id,true);improvement("rank".equals(d.selected)&&d.find(query.id)==null);
 query.opener257="closed";d.tabs.add(query);d.selected=query.id;d.closeSelection257(query.id,true);ok(d.find(d.selected)!=null&&d.find(query.id)==null);
 // Real asynchronous commit guard: stale generation/data/target cannot be reused.
 r.tab=restored;r.create=false;r.data=d;c.pending=r;c.host.generation=r.generation=77;
 ok((Boolean)current.invoke(c,r));c.host.generation++;ok(!(Boolean)current.invoke(c,r));r.generation++;
 c.pending=new VideoTabInlineController248$Request();ok(!(Boolean)current.invoke(c,r));c.pending=r;
 d.remove(restored.id);ok(!(Boolean)current.invoke(c,r));d.tabs.add(restored);
 MultiTabs227.store=new SavedTabs227();ok(!(Boolean)current.invoke(c,r));MultiTabs227.store=d;
 r.tab=query;r.create=true;
 while(d.tabs.size()<63)d.tabs.add(tab("capacity"+d.tabs.size(),"sm9999",0));
 ok((Boolean)current.invoke(c,r));d.tabs.add(tab("cap","sm9999",0));
 ok(!(Boolean)current.invoke(c,r));r.tab=a;r.create=false;ok((Boolean)current.invoke(c,r));
 // Foreground/selected mismatch must not invent a return target.
 c.active=null;c.host.currentId="other";r.create=true;r.tab=query;query.opener257=null;origin.invoke(c,r);ok(query.opener257==null);
 }
 if(old&&wrong==0)throw new AssertionError("baseline insensitive");
 System.out.println("identity routing "+(old?"baseline":"candidate")+": "+num+" checks, "+wrong+" expected-contract failures; recorded request/restore, no network or physical Surface");
 }
}
