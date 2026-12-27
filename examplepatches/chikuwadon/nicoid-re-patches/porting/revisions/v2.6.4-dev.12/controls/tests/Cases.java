package e.e.a;
import java.util.*;
import java.util.concurrent.*;
import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.*;

// Android UI, network and unchanged rendering callbacks; actual request dispatch/merge/footer are projected.
class FollowFeed$State {
 final ArrayList items=new ArrayList(),visible=new ArrayList(); final HashSet ids=new HashSet(),cursors=new HashSet();
 final LinkedHashMap actors=new LinkedHashMap(); String cursor, message=""; int filter; boolean busy,end,failed,initialized,stopped,active=true,filtered=false;
 long now; FeedRefresh209 refresh=new FeedRefresh209(); Button more=new Button(); ProgressBar progress=new ProgressBar();
 ListView list=new ListView(); FeedLocalSearch259 search259; NetworkTask task;
 int rebuilds,visits,reveals; boolean active(){return active;}
}
class FollowFeedData$Actor {String name;FollowFeedData$Actor(String n){name=n;}String key(){return name;}}
class FollowFeedData$Item {String key;int order; FollowFeedData$Actor author;FollowFeedData$Item(int i){key="v"+i;order=i;author=new FollowFeedData$Actor("a"+i%5);}}
class FollowFeed$$ExternalSyntheticLambda14 implements Runnable {
 FollowFeed$$ExternalSyntheticLambda14(int i,String cursor,String cookie,NetworkTask n,boolean reset,FollowFeed$State s,Activity a){}
 public void run(){throw new AssertionError("real network should not run");}
}
class FollowFeed$$ExternalSyntheticLambda25 implements Comparator<FollowFeedData$Item>{
 static int allocations,comparisons; FollowFeed$$ExternalSyntheticLambda25(){allocations++;}
 public int compare(FollowFeedData$Item a,FollowFeedData$Item b){comparisons++;return Integer.compare(b.order,a.order);}
}
class FollowFeed$LoginRequired extends Exception {}
class FeedLocalSearch259 {}
class NetworkTask {static int starts;boolean cancel;void cancel(){cancel=true;}boolean cancelled(){return cancel;} void start(ExecutorService x,Runnable r){starts++;}}
class FeedFollowChooser271 {static boolean filtered(FollowFeed$State s){return s.filtered;}}
class FeedRefresh209 {boolean busy;void setRefreshing(boolean x){busy=x;}}
class RefreshMotion264 {static void statusVisibility(View v,FeedRefresh209 f,int vis){v.setVisibility(f!=null&&f.busy?8:vis);}}
class InfoActions262 {static int styled;static void footer(Button b){styled++;}}
class ListSignal264 {
 static int reveals,changes; static void reveal(View v,float alpha){if(alpha!=.92f)throw new AssertionError();reveals++;}
 static void changed(TextView b,CharSequence s){if(!s.toString().contentEquals(b.label)){b.setText(s);changes++;}}
}
class Bridge {
 static String auth="owner";
 static void rebuild(Activity a,FollowFeed$State s){if(!s.active())return;s.rebuilds++;s.visible.clear();for(Object obj:s.items){s.visits++;if(!s.filtered||((FollowFeedData$Item)obj).order%2==0)s.visible.add(obj);}}
 static void renderAuthors(Activity a,FollowFeed$State s){}
 static String text(Context c,String ja,String en,String zh){return en;}static String cookie(Activity a){return auth;}
 static void status(FollowFeed$State s,CharSequence t){s.message=t.toString();}
}
public final class Cases {
 static int n;static void ck(boolean t,String s){n++;if(!t)throw new AssertionError(s);}
 static FollowFeed$State make(int count,boolean visible){FollowFeed$State s=new FollowFeed$State();s.cursor="start";
 for(int i=count-1;i>=0;i--){FollowFeedData$Item f=new FollowFeedData$Item(i);s.items.add(f);s.ids.add(f.key);if(visible)s.visible.add(f);}return s;}
 static ArrayList items(int... ids){ArrayList l=new ArrayList();for(int i:ids)l.add(new FollowFeedData$Item(i));return l;}
 static void success(Activity a,FollowFeed$State s,NetworkTask n,ArrayList page,String cursor){FollowFeed.lambda$8(n,s,a,page,null,cursor,page.isEmpty());}
 public static void main(String[] argv){
 boolean old=argv[0].equals("before");Activity a=new Activity(); int totalRebuild=0,totalVisit=0,totalCmp=0,totalLabels=0;
 for(int rows:new int[]{1,8,55,192})for(int rep=0;rep<25;rep++){
  FollowFeed$State s=make(rows,true); int j=NetworkTask.starts,c=FollowFeed$$ExternalSyntheticLambda25.allocations,rc=FollowFeed$$ExternalSyntheticLambda25.comparisons,r=ListSignal264.reveals;
  Object first=s.visible.get(0); FollowFeed.request(a,s,false);
  ck(s.busy&&s.initialized&&s.refresh.busy&&!s.more.enabled,"busy/footer");ck(NetworkTask.starts==j+1&&s.visible.get(0)==first,"one request/retained same object");
  ck(s.rebuilds==(old?1:0)&&s.visits==(old?rows:0),"unchanged-start rebuild");totalRebuild+=s.rebuilds;totalVisit+=s.visits;
  for(int i=0;i<20;i++) FollowFeed.updateFooter(a,s); totalLabels+=s.more.writes;ck(s.more.writes==(old?21:1),"same label no duplicate writes");
  success(a,s,s.task,items(0,0),"next");int ops=FollowFeed$$ExternalSyntheticLambda25.comparisons-rc;totalCmp+=ops;
  ck(FollowFeed$$ExternalSyntheticLambda25.allocations-c==(old?1:0),"no page added sort");
  ck(s.items.size()==rows&&s.visible.size()==rows&&!s.busy&&s.more.enabled&&s.cursor.equals("next")&&!s.end,"duplicate completion");
  ck(ListSignal264.reveals==r,"no full list motion on append");
 }
 for(int m=0;m<3;m++)for(int empty=0;empty<2;empty++)for(int vis=0;vis<2;vis++){
  FollowFeed$State s=make(3,vis==1);s.filtered=(m==1);s.active=m!=2;
  FollowFeed.request(a,s,true);ck(s.busy&&s.items.isEmpty()&&s.ids.isEmpty()&&s.cursors.isEmpty()&&s.cursor==null,"explicit reset kept");
  ck(s.rebuilds==(s.active?(old?2:1):0),"one reset notification");
  int r=ListSignal264.reveals,c=FollowFeed$$ExternalSyntheticLambda25.allocations;
  ArrayList input=empty==0?items(1,4,2):items();
  success(a,s,s.task,input,empty==0?"b":"");ck(s.items.size()==input.size()&&s.end==(empty==1),"page contract");
  if(empty==0)ck(((FollowFeedData$Item)s.items.get(0)).order==4,"new page ordered");
  ck(ListSignal264.reveals-r==(!old&&s.active&&empty==0?1:0),"actual empty-to-visible only");
 }
 for(int k=0;k<5;k++){
  FollowFeed$State s=make(2,true);s.task=new NetworkTask();NetworkTask pending=s.task; if(k==0)pending.cancel();if(k==1)s.task=new NetworkTask();if(k==2)a.dead=true;if(k==3)s.stopped=true;if(k==4)s.filtered=true;
  int r=ListSignal264.reveals;success(a,s,pending,items(9),"b");ck(s.items.size()==(k==4?3:2),"stale/destroyed/stopped");ck(ListSignal264.reveals==r,"no old-owner effects");a.dead=false;
 }
 FollowFeed$State s=make(20,false);s.filtered=true;FollowFeed.request(a,s,false);ck(s.rebuilds==1,"placeholder still rebound");
 FollowFeed.lambda$10(s.task,s,a,new FollowFeed$LoginRequired()); ck(s.failed&&!s.busy&&s.more.enabled&&s.more.label.equals("Retry")&&s.message.equals("Please sign in again"),"retry state");
 s=make(4,true);Bridge.auth="";int starts=NetworkTask.starts;FollowFeed.request(a,s,true);
 ck(NetworkTask.starts==starts&&!s.busy&&s.failed&&s.items.isEmpty()&&s.visible.isEmpty(),"auth failure uses prior clearing boundary");
 s=make(5,true);s.stopped=true;FollowFeed.request(a,s,false);ck(starts==NetworkTask.starts,"stopped");Bridge.auth="owner";
 System.out.printf("%s: assertions=%d; 100 populated append starts: list rebuilds=%d row predicate visits=%d; 100 duplicate completions sort comparisons=%d; 2100 repeated footer update calls text writes=%d%n",argv[0],n,totalRebuild,totalVisit,totalCmp,totalLabels);
 }
}
