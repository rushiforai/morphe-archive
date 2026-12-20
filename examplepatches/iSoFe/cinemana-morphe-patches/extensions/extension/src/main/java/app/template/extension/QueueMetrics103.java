package app.template.extension;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Read-only estimate from successive native byte counts and monotonic timestamps. */
final class QueueMetrics103 {
    static final class Reading {
        final double bytesPerSecond;
        final long etaSeconds;
        Reading(double speed,long eta){bytesPerSecond=speed;etaSeconds=eta;}
    }
    static final Reading UNKNOWN=new Reading(-1,-1);
    private static final class Sample {
        final long at,bytes;
        Sample(long at,long bytes){this.at=at;this.bytes=bytes;}
    }
    private static final class Track {
        int task; long total;
        final ArrayDeque<Sample> samples=new ArrayDeque<>();
        Track(int task,long total){this.task=task;this.total=total;}
    }
    private final Map<String,Track> tracks=new HashMap<>();
    void retain(Set<String> ids){tracks.keySet().retainAll(ids);}
    void clear(){tracks.clear();}
    Reading read(String id,int task,long at,long bytes,long total,boolean active,boolean fresh){
        if(!fresh||!active||task==0||at<0||bytes<0||(total>0&&bytes>=total)){
            tracks.remove(id);return UNKNOWN;
        }
        Track t=tracks.get(id);
        Sample last=t==null?null:t.samples.peekLast();
        if(t==null||t.task!=task||(t.total>0&&total>0&&t.total!=total)||
                (last!=null&&(bytes<last.bytes||at<last.at||at-last.at>6000))){
            t=new Track(task,total);tracks.put(id,t);last=null;
        }
        if(total>0)t.total=total;
        if(last==null||at>last.at)t.samples.addLast(new Sample(at,bytes));
        while(t.samples.size()>2&&at-t.samples.peekFirst().at>8000)t.samples.removeFirst();
        Sample first=t.samples.peekFirst(),end=t.samples.peekLast();
        if(end.at-first.at<1000)return UNKNOWN;
        Sample previous=end;
        for(Sample sample:t.samples)if(sample.bytes==end.bytes){previous=sample;break;}
        double speed=end.at-previous.at>=4000?0:(end.bytes-first.bytes)*1000.0/(end.at-first.at);
        if(!Double.isFinite(speed)||speed<0)return UNKNOWN;
        long eta=-1;
        if(speed>0&&total>bytes){
            double seconds=Math.ceil((total-bytes)/speed);
            if(seconds<Long.MAX_VALUE)eta=Math.max(1,(long)seconds);
        }
        return new Reading(speed,eta);
    }
}
