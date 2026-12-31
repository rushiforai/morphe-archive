package e.e.a;

import java.util.Objects;

/** Single logical playback owner. Feed actual playback-state transitions, not UI visibility or media positions. */
final class WatchTime268 {
    enum Mode { NORMAL, FULL_SCREEN, POPUP, MINI, BACKGROUND, CAST }
    static final class Slice {
        final String session, video;
        final Mode mode;
        final boolean live, first;
        final long wallStart, duration;
        Slice(String session, String video, Mode mode, boolean live, boolean first, long wallStart, long duration) {
            this.session=session; this.video=video; this.mode=mode; this.live=live; this.first=first;
            this.wallStart=wallStart; this.duration=duration;
        }
    }
    // Keep at most 64 disjoint, actually witnessed intervals per hour/run segment.
    // Never bridge gaps on overflow: a compact record is a lower bound, not invented coverage.
    static final int[] NO_RANGES=new int[0];
    static final int MAX_ENDS=128;
    static boolean plausible(long from,long to,long elapsed,int speedMilli){
        if(from<0||to<=from||to>Integer.MAX_VALUE||elapsed<=0||speedMilli<=0)return false;
        double expected=elapsed*(speedMilli/1000d);
        return Math.abs((to-from)-expected)<=Math.min(1000d,100d+expected*.05d);
    }
    static int[] union(int[] a,int start,int end){
        if(start<0||end<=start)return a;
        int i=0,j;while(i<a.length&&a[i+1]<start)i+=2;
        j=i;while(j<a.length&&a[j]<=end){start=Math.min(start,a[j]);end=Math.max(end,a[j+1]);j+=2;}
        if(j==i+2&&a[i]==start&&a[i+1]==end)return a;
        int n=a.length+2-(j-i);if(n>MAX_ENDS)return a;
        int[] out=new int[n];System.arraycopy(a,0,out,0,i);out[i]=start;out[i+1]=end;
        System.arraycopy(a,j,out,i+2,a.length-j);return out;
    }
    interface Sink { void accept(Slice slice); }
    private final Sink sink;
    private Object owner;
    private String session, video;
    private Mode mode;
    private long at, wall;
    private boolean enabled, live, playing, counted;
    WatchTime268(Sink sink, boolean enabled) { this.sink=Objects.requireNonNull(sink);this.enabled=enabled; }

    // A new logical playback, not a surface transfer. Session ID comes from the continuity owner.
    synchronized void begin(Object token, String session, String video, boolean live, Mode mode, long now, long wallNow) {
        Objects.requireNonNull(token);Objects.requireNonNull(session);Objects.requireNonNull(video);Objects.requireNonNull(mode);
        if (session.isEmpty() || video.isEmpty()) throw new IllegalArgumentException("unknown playback identity");
        if (owner != null && now < at) return;
        if (owner != null && this.session.equals(session)) {
            if (!this.video.equals(video) || this.live != live) throw new IllegalArgumentException("session identity changed");
            // The existing owner must explicitly hand off; a late begin must not steal ownership.
            return;
        }
        if (owner != null) flush(now,wallNow);
        owner=token;this.session=session;this.video=video;this.live=live;this.mode=mode;
        playing=false;counted=false;at=now;wall=wallNow;
    }

    synchronized void state(Object token, boolean playing, Mode mode, long now, long wallNow) {
        if (owner == null || owner != token || now < at) return;
        Objects.requireNonNull(mode);flush(now,wallNow);this.playing=playing;this.mode=mode;
    }

    synchronized void handoff(Object oldToken, Object newToken, Mode mode, long now, long wallNow) {
        if (owner == null || owner != oldToken || now < at) return;
        Objects.requireNonNull(newToken);Objects.requireNonNull(mode);
        flush(now,wallNow);owner=newToken;this.mode=mode;
    }

    synchronized void checkpoint(Object token, long now, long wallNow) {
        if (owner != null && owner == token && now >= at) flush(now,wallNow);
    }

    synchronized void end(Object token, long now, long wallNow) {
        if (owner == null || owner != token || now < at) return;
        flush(now,wallNow);owner=null;playing=false;session=null;video=null;mode=null;
    }

    synchronized void enabled(boolean value, long now, long wallNow) {
        if (owner != null && now < at) return;
        if (owner != null) flush(now,wallNow);
        enabled=value;
    }

    private void flush(long now, long wallNow) {
        long elapsed=now-at;
        if (enabled && playing && elapsed>0) {
            sink.accept(new Slice(session,video,mode,live,!counted,wall,elapsed));
            counted=true;
        }
        at=now;wall=wallNow;
    }
}
