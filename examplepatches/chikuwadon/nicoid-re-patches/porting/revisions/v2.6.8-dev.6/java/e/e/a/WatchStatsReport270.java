package e.e.a;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.*;

/** Single pass over the local snapshot per period; switching a tab never samples the playback engine. */
final class WatchStatsReport270 {
    static final String UNKNOWN="\u0000",OTHER="\u0001";
    final long from,to;
    long ms,prior,previousFrom,previousTo,maxSession,covered,eligible;
    int days,streak,longest,rewatches;long maxRun;final Map<String,Long> runTime=new HashMap<>(),runHist=new TreeMap<>();
    final Map<Long,Long> daily=new TreeMap<>();
    final long[][] heat=new long[7][24];
    final Set<String> sessions=new HashSet<>();
    final Map<String,Long> watched=new HashMap<>(),counts=new HashMap<>(),repeat=new HashMap<>(),sessionTime=new HashMap<>(),speed=new HashMap<>(),quality=new HashMap<>(),source=new HashMap<>(),length=new HashMap<>(),mode=new HashMap<>(),type=new HashMap<>(),genre=new HashMap<>(),creator=new HashMap<>(),channel=new HashMap<>(),firstRepeat=new HashMap<>(),sessionHist=new TreeMap<>(),speedWeighted=new TreeMap<>(),speedTime=new TreeMap<>();
    final Map<String,String> titles=new HashMap<>(),owners=new HashMap<>(),thumbs=new HashMap<>(),avatars=new HashMap<>(),creatorNames=new HashMap<>(),channelNames=new HashMap<>();
    final Map<String,Set<String>> byVideo=new HashMap<>();
    final String peak;
    static void add(Map<String,Long> m,String k,long v){m.put(k,m.getOrDefault(k,0L)+v);}
    static String named(String s){return s==null||s.trim().isEmpty()?UNKNOWN:s;}
    static String identity(String id,String name){return !named(id).equals(UNKNOWN)?"id:"+id:!named(name).equals(UNKNOWN)?"name:"+name:UNKNOWN;}
    static long day(String s){try{return LocalDate.parse(s).toEpochDay();}catch(RuntimeException ignored){return Long.MIN_VALUE;}}
    static String iso(long d){return LocalDate.ofEpochDay(d).toString();}
    static int lengthBin(long d){return d<60000?0:d<300000?1:d<900000?2:d<1800000?3:d<3600000?4:5;}
    static final class Video {long dur=-1;boolean conflict,observed;final ArrayList<int[]> spans=new ArrayList<>();}
    WatchStatsReport270(List<WatchStats268.Entry> rows,String a,String b){
        this(rows,a,b,Long.MIN_VALUE,Long.MIN_VALUE);
    }
    WatchStatsReport270(List<WatchStats268.Entry> rows,String a,String b,long pFrom,long pTo){
        from=a.startsWith("0000-")?Long.MIN_VALUE:day(a);to=day(b);
        if(pFrom!=Long.MIN_VALUE){previousFrom=pFrom;previousTo=pTo;}else if(from!=Long.MIN_VALUE&&from<=to){previousTo=from-1;previousFrom=from-(to-from+1);}else{previousFrom=previousTo=Long.MIN_VALUE;}
        Map<String,String> first=new HashMap<>(); Map<String,Long> firstDate=new HashMap<>();
        Map<String,Long> dates=new HashMap<>();Map<String,Video> coverage=new HashMap<>();
        for(WatchStats268.Entry e:rows){if(e.ms<=0)continue;long d=dates.computeIfAbsent(e.day,WatchStatsReport270::day);if(d==Long.MIN_VALUE)continue;
            long t=(d*24+e.hour)*3600000L+(e.firstMs>0?Math.floorMod(e.firstMs,3600000L):0L);
            if(!firstDate.containsKey(e.video)||t<firstDate.get(e.video)){firstDate.put(e.video,t);first.put(e.video,e.session);}
            if(d>=previousFrom&&d<=previousTo)prior+=e.ms;
            if(d<from||d>to)continue;
            ms+=e.ms; daily.put(d,daily.getOrDefault(d,0L)+e.ms);
            if(e.hour>=0&&e.hour<24)heat[dow(d)][e.hour]+=e.ms;
            sessions.add(e.session); byVideo.computeIfAbsent(e.video,k->new HashSet<>()).add(e.session);
            add(watched,e.video,e.ms);add(sessionTime,e.session,e.ms);if(!named(e.run).equals(UNKNOWN))add(runTime,e.run,e.ms);add(mode,named(e.mode),e.ms);add(type,e.live?"live":"video",e.ms);
            add(genre,named(e.genre),e.ms);String owner=identity(e.creatorId,e.creator),ch=identity(e.channelId,e.channel);
            add(creator,owner,e.ms);add(channel,ch,e.ms);
            if(!named(e.creator).equals(UNKNOWN)){owners.put(e.video,e.creator);creatorNames.put(owner,e.creator);}
            if(!named(e.channel).equals(UNKNOWN))channelNames.put(ch,e.channel);
            if(!named(e.avatar).equals(UNKNOWN))avatars.put(owner,e.avatar);
            if(!named(e.title).equals(UNKNOWN))titles.put(e.video,e.title);
            if(!named(e.thumb).equals(UNKNOWN))thumbs.put(e.video,e.thumb);
            add(speed,e.speedMilli>0?String.valueOf(e.speedMilli):UNKNOWN,e.ms);
            add(quality,e.height>0?String.valueOf(e.height):UNKNOWN,e.ms);
            add(source,named(e.source),e.ms);add(length,e.live?"live":e.durationMs>0?String.valueOf(lengthBin(e.durationMs)):UNKNOWN,e.ms);
            if(e.speedMilli>0){add(speedWeighted,e.day,e.ms*e.speedMilli);add(speedTime,e.day,e.ms);}
            if(!e.live&&e.durationMs>0){
                Video v=coverage.computeIfAbsent(e.video,k->new Video());if(e.coverageLimited||(v.dur>0&&v.dur!=e.durationMs))v.conflict=true;v.dur=e.durationMs;
                for(int i=0;e.playedRanges!=null&&i+1<e.playedRanges.length;i+=2){int l=Math.max(0,e.playedRanges[i]),r=(int)Math.min(e.durationMs,e.playedRanges[i+1]);if(r>l)v.spans.add(new int[]{l,r});}
            }
        }
        for(Map.Entry<String,Set<String>> e:byVideo.entrySet()){
            String v=e.getKey();int n=e.getValue().size();counts.put(v,(long)n);
            int r=n-(e.getValue().contains(first.get(v))?1:0);if(r>0)repeat.put(v,(long)r);rewatches+=r;
        }
        for(WatchStats268.Entry e:rows)if(e.ms>0&&dates.containsKey(e.day)&&dates.get(e.day)>=from&&dates.get(e.day)<=to)
            add(firstRepeat,e.session.equals(first.get(e.video))?"first":"repeat",e.ms);
        for(long t:sessionTime.values()){maxSession=Math.max(maxSession,t);add(sessionHist,String.valueOf(lengthBin(t)),1);}
        for(long t:runTime.values()){maxRun=Math.max(maxRun,t);add(runHist,String.valueOf(lengthBin(t)),1);}
        long last=Long.MIN_VALUE,best=-1,bestDay=0;int run=0;for(Map.Entry<Long,Long> e:daily.entrySet()){long d=e.getKey();run=d-1==last?run+1:1;longest=Math.max(longest,run);last=d;if(e.getValue()>best){best=e.getValue();bestDay=d;}}days=daily.size();peak=days==0?"":iso(bestDay);streak=days!=0&&last==to?run:0;
        for(Video v:coverage.values()){if(v.conflict||v.spans.isEmpty())continue;v.spans.sort((x,y)->Integer.compare(x[0],y[0]));int end=0;long sum=0;for(int[] r:v.spans){if(r[1]>end){sum+=r[1]-Math.max(end,r[0]);end=r[1];}}covered+=sum;eligible+=v.dur;}
    }
    static int dow(long d){return (int)(((d+3)%7+7)%7);}
    static long bucket(long d,int unit){LocalDate t=LocalDate.ofEpochDay(d);switch(unit){case 1:t=t.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));break;case 2:t=t.withDayOfMonth(1);break;case 3:t=t.withDayOfYear(1);break;}return t.toEpochDay();}
    Map<String,Long> axis(int requested,long start,long end,boolean cumulative){
        TreeMap<Long,Long> raw=new TreeMap<>();if(start==Long.MIN_VALUE)start=daily.isEmpty()?end:daily.keySet().iterator().next();
        if(start>end||end==Long.MIN_VALUE)return Collections.emptyMap();int unit=requested;
        while(unit<3&&(end-start)/(unit==0?1:unit==1?7:30)>110)unit++;
        long k=bucket(start,unit),last=bucket(end,unit);
        for(int i=0;i<112&&k<=last;i++){raw.put(k,null);LocalDate t=LocalDate.ofEpochDay(k);k=(unit==0?t.plusDays(1):unit==1?t.plusWeeks(1):unit==2?t.plusMonths(1):t.plusYears(Math.max(1,(LocalDate.ofEpochDay(last).getYear()-LocalDate.ofEpochDay(bucket(start,unit)).getYear())/100+1))).toEpochDay();}
        for(Map.Entry<Long,Long> e:daily.entrySet())if(e.getKey()>=start&&e.getKey()<=end){Long group=raw.floorKey(bucket(e.getKey(),unit));if(group!=null){Long prev=raw.get(group);raw.put(group,(prev==null?0L:prev)+e.getValue());}}
        Map<String,Long> out=new LinkedHashMap<>();long sum=0;for(Map.Entry<Long,Long> e:raw.entrySet()){String s=iso(e.getKey());Long n=e.getValue();if(n!=null)sum+=n;out.put(unit==3?s.substring(0,4):unit==2?s.substring(0,7):s,cumulative?Long.valueOf(sum):n);}return out;
    }
    static List<String> sorted(Map<String,Long> data){List<String> keys=new ArrayList<>(data.keySet());Collections.sort(keys,(a,b)->{int n=Long.compare(data.get(b),data.get(a));return n!=0?n:a.compareTo(b);});return keys;}
}
