package e.e.a;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.view.View;
import android.widget.ListView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import java.util.ArrayList;
import java.util.Random;
public class Cases {
 static int checks;
 static void check(boolean c,String m){checks++;if(!c)throw new AssertionError(m);}
 static SwipeRefreshLayout setup(){SwipeRefreshLayout s=new SwipeRefreshLayout();RefreshMotion264.install(s);check(s.C==s.v.getDrawable(),"same stock ring owner");return s;}
 public static void main(String[] args){
  SwipeRefreshLayout s=setup();RefreshMotion264 g=(RefreshMotion264)s.C;
  int allocations=ValueAnimator.creates;
  RefreshMotion264.install(s);
  check(s.C==g&&ValueAnimator.creates==allocations,"idempotent installation");
  Random random=new Random(741);
  int crossed=0;
  for(int i=0;i<800;i++){
   RefreshMotion264.beforeTouch(s);
   int h=s.haptic,requests=s.requests,cancels=s.cancels;boolean hit=false;
   for(int j=0;j<20;j++){
    float x=random.nextInt(25)/20f;
    if(i%3==0)x*=.7f;
    hit|=x>=1f;
    g.setArrowEnabled(true);g.setArrowScale(x);
    if(j%8==0){Canvas c=new Canvas();g.draw(c);check(c.shape==1&&c.lines==3&&c.depth==0,"direct pull shape");}
   }
   check(s.haptic-h==(hit?1:0),"cross latch "+i);
   if(hit)crossed++;
   s.q=true;s.r=7;
   ExpressiveMotion264.scale=i%2==0?.5f:1f;
   RefreshMotion264.afterTouch(s);
   check(!s.q&&s.r==-1&&s.cancels==cancels+1&&s.requests==requests,"cancel no request");
   check(s.N.ms==(i%2==0?90:180),"system-scaled return");
   RefreshMotion264.afterTouch(s);
   check(s.cancels==cancels+1,"cancel idempotence");
  }
  g.setArrowEnabled(true);s.getContext().am.explore=true;
  int h=s.haptic;g.setArrowScale(1f);g.setArrowScale(.8f);g.setArrowScale(1f);
  check(s.haptic==h,"no accessibility haptic");
  RefreshMotion264.afterTouch(s);s.getContext().am.explore=false;
  g.setArrowEnabled(true);g.setArrowScale(1f);int resetting=s.reset;
  RefreshMotion264.beforeTouch(s);check(s.reset==resetting+1,"abandoned pull reset at next down");
  ExpressiveMotion264.scale=0f;g.setArrowEnabled(true);g.setArrowScale(.6f);RefreshMotion264.afterTouch(s);
  check(s.N.ms==0,"reduced motion cancel");
  ExpressiveMotion264.scale=1f;
  s.refreshing=true;
  g.start();
  check(!g.isRunning(),"draw-lazy");
  Canvas c=new Canvas();g.draw(c);
  check(g.isRunning()&&c.shape==1&&c.dots==1&&c.lines==0,"actual busy shape");
  ValueAnimator driver=(ValueAnimator)g.d;
  for(int i=0;i<=1000;i++){driver.tick(i/1000f);Canvas d=new Canvas();g.draw(d);check(d.shape==1&&d.dots==1&&d.depth==0&&d.rotation>=0&&d.rotation<=90f,"finite continuous shape");}
  g.setVisible(false,false);check(!g.isRunning(),"hide cancels");
  int starts=ValueAnimator.starts;g.draw(new Canvas());check(ValueAnimator.starts==starts,"hidden no restart");
  g.setVisible(true,true);g.draw(new Canvas());check(g.isRunning(),"visible resumes");
  s.v.shown=false;driver.tick(.6f);check(!g.isRunning(),"ancestor hidden");
  s.v.shown=true;g.draw(new Canvas());check(g.isRunning(),"visible redraw resumes");
  s.refreshing=false;driver.tick(.1f);check(!g.isRunning(),"completion freezes");
  starts=ValueAnimator.starts;g.draw(new Canvas());check(ValueAnimator.starts==starts,"no restart after completion");
  g.stop();
  for(int i=0;i<100;i++){s.refreshing=true;g.start();g.draw(new Canvas());check(g.isRunning(),"repeated run");s.refreshing=false;g.stop();check(!g.isRunning(),"stop cleanup");}
  check(ValueAnimator.creates==allocations,"reuse stock animation driver, no new animator per request");
  ExpressiveMotion264.saver=true;s.refreshing=true;g.start();g.draw(new Canvas());check(!g.isRunning(),"battery saver static");g.stop();ExpressiveMotion264.saver=false;
  ExpressiveMotion264.scale=0;g.start();g.draw(new Canvas());check(!g.isRunning(),"reduced motion static");g.stop();ExpressiveMotion264.scale=1;
  g.start();g.draw(new Canvas());check(g.isRunning(),"normal animates");s.v.allow=false;driver.tick(.5f);check(!g.isRunning(),"mid-flight policy freeze");g.stop();
  s.v.allow=true;s.refreshing=true;s.v.visibility=0;
  FeedRefresh209 wrapper=new FeedRefresh209(); wrapper.swipe=s; View header=new View();
  for(int i=0;i<500;i++){RefreshMotion264.statusVisibility(header,wrapper,View.VISIBLE);check(header.visibility==View.GONE,"one spinner");}
  check(header.writes==1,"500 duplicate busy writes -> 1");int first=header.writes;
  s.v.visibility=8;RefreshMotion264.statusVisibility(header,wrapper,View.VISIBLE);check(header.visibility==View.VISIBLE,"hidden top fallback");
  RefreshMotion264.statusVisibility(header,null,View.VISIBLE);check(header.writes==first+1,"unchanged header");
  RefreshMotion264.statusVisibility(header,wrapper,View.GONE);check(header.visibility==View.GONE,"stop both");
  for(int old=0;old<3;old++)for(int now=0;now<3;now++)for(int success=0;success<2;success++){
    Refresh192$Session session=new Refresh192$Session();session.old=new ArrayList();session.list=new ListView();ArrayList data=new ArrayList();
    for(int i=0;i<old;i++)session.old.add(i);for(int i=0;i<now;i++)data.add(i);
    ListSignal264.firstContent(session,data,success==1);check(session.list.starts==((old==0&&now>0&&success==1)?1:0),"empty only");
    check(session.old.size()==old&&data.size()==now,"data preservation");
  }
  System.out.printf("PASS %d actual helper-method assertions; %d threshold-crossing gestures/800; 500 duplicate busy updates -> 1 effective visibility write; 100 loading cycles reused existing animator; geometry 1001 phases finite%n",checks,crossed);
 }
}
