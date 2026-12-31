package e.e.a;
import java.util.*;
/** Executes against the actual production snapshot type. Fixtures are test-only. */
public final class WatchStatsReport270Test{
 static int n;
 static void eq(Object a,Object b){n++;if(!Objects.equals(a,b))throw new AssertionError("Expected "+b+" got "+a+" at check "+n);}
 static WatchStats268.Entry e(String sess,String video,String day,int h,long ms){return new WatchStats268.Entry(sess,video,day,h,"NORMAL",video.startsWith("lv"),"","",ms);}
 static long total(Map<String,Long> m){long sum=0;for(Long n:m.values())if(n!=null)sum+=n;return sum;}
 public static void main(String[] args){
 WatchStats268.Entry prev=e("s0","sm1","2026-12-19",23,1000),one=e("s1","sm1","2026-12-20",23,6384),two=e("s1","sm1","2026-12-21",0,5616),live=e("s2","lv2","2026-12-21",0,8000);
 one.creator="A";one.creatorId="123";one.genre="Music";one.speedMilli=1250;one.source="cache";one.title="Test";one.durationMs=two.durationMs=10000;one.playedRanges=new int[]{0,4000,6000,7000};two.playedRanges=new int[]{2000,6000};one.run=two.run="run1";two.mode="POPUP";live.run="run2";
 List<WatchStats268.Entry> rows=Arrays.asList(prev,one,two,live);
 WatchStatsReport270 r=new WatchStatsReport270(rows,"2026-12-20","2026-12-21");
 eq(r.ms,20000L);eq(r.days,2);eq(r.sessions.size(),2);eq(r.watched.size(),2);eq(r.maxSession,12000L);eq(r.maxRun,12000L);eq(r.rewatches,1);eq(r.prior,1000L);eq(r.longest,2);eq(r.streak,2);eq(r.peak,"2026-12-21");eq(r.covered,7000L);eq(r.eligible,10000L);
 eq(r.creator.get("id:123"),6384L);eq(r.creator.get(WatchStatsReport270.UNKNOWN),13616L);eq(r.genre.get(WatchStatsReport270.UNKNOWN),13616L);eq(r.counts.get("sm1"),1L);eq(r.repeat.get("sm1"),1L);eq(r.firstRepeat.get("repeat"),12000L);
 for(Map<String,Long> m:Arrays.asList(r.creator,r.genre,r.type,r.length,r.speed,r.mode,r.quality,r.channel,r.source,r.firstRepeat))eq(total(m),r.ms);
 eq(total(r.axis(0,r.from-1,r.to,false)),r.ms);eq(r.axis(0,r.from-1,r.to,false).get("2026-12-19"),null);
 eq(r.axis(0,r.from,r.to,true).get("2026-12-21"),r.ms);eq(total(r.axis(0,WatchStatsReport270.day("1900-01-01"),r.to,false)),r.ms);eq(r.axis(0,WatchStatsReport270.day("1900-01-01"),r.to,false).size()<=112,true);
 eq(r.heat[6][23],6384L);eq(r.heat[0][0],13616L);eq(total(r.sessionHist),2L);eq(total(r.runHist),2L);eq(r.speedWeighted.get("2026-12-20")/r.speedTime.get("2026-12-20"),1250L);
 one.coverageLimited=true;eq(new WatchStatsReport270(rows,"2026-12-20","2026-12-21").eligible,0L);
 WatchStatsReport270 all=new WatchStatsReport270(rows,"0000-01-01","2026-12-23");eq(all.prior,0L);eq(all.streak,0);eq(all.longest,3);
 WatchStatsReport270 empty=new WatchStatsReport270(rows,"2020-01-01","2020-01-01");eq(empty.days,0);eq(empty.ms,0L);eq(empty.axis(0,empty.from,empty.to,false).size(),1);
 List<WatchStats268.Entry> high=new ArrayList<>();for(int i=0;i<4096;i++){WatchStats268.Entry item=e("s"+i,"sm"+(i%270),"2026-12-"+String.format(Locale.ROOT,"%02d",i%28+1),i%24,1000L+i);high.add(item);}
 long[] times=new long[9];for(int i=0;i<11;i++){long t=System.nanoTime();WatchStatsReport270 sample=new WatchStatsReport270(high,"0000-01-01","2026-12-29");if(i>1)times[i-2]=(System.nanoTime()-t)/1000;eq(sample.sessions.size(),4096);}
 Arrays.sort(times);System.out.println("PASS "+n+" production rollup checks; same-process 4096-bucket JVM median "+times[4]+" us, not device latency");
 }
}
