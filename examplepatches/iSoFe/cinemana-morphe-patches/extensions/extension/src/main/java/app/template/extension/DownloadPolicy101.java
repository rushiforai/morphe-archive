package app.template.extension;

import java.util.Locale;

/** Pure download UI and selection policy. Does not start, stop or mark a transfer complete. */
final class DownloadPolicy101 {
    private DownloadPolicy101(){}
    static final int ALL=0, ARABIC=1, ENGLISH=2;
    static int language(String type,String name){
        int known=language(type);
        return known==0?language(name):known;
    }
    private static int language(String value){
        if(value==null)return 0;
        String s=value.trim().toLowerCase(Locale.ROOT).replace('_','-');
        if(s.equals("ar")||s.startsWith("ar-")||s.equals("ara")||s.equals("arabic")||s.equals("العربية")||s.equals("عربي"))return ARABIC;
        if(s.equals("en")||s.startsWith("en-")||s.equals("eng")||s.equals("english")||s.equals("الإنجليزية")||s.equals("انكليزي"))return ENGLISH;
        return 0;
    }
    static boolean allow(int mode,String type,String name){
        return mode==ALL||language(type,name)==mode;
    }
    enum Phase {ACTIVE, PREPARING, WAITING, PAUSED, VERIFYING}
    static Phase phase(String state,long bytes,long total,boolean paused){
        if(paused||"PAUSED".equals(state)||"ERROR".equals(state)||"WARN".equals(state))return Phase.PAUSED;
        if("PENDING".equals(state)||"WAITING".equals(state))return Phase.WAITING;
        if("PROGRESS".equals(state)){
            return bytes>0||total>0?Phase.ACTIVE:Phase.WAITING;
        }
        if("RETRY".equals(state))return Phase.ACTIVE;
        if("STARTED".equals(state)||"CHECKING".equals(state)||"PREPARING".equals(state)||"REGISTERING".equals(state))return Phase.PREPARING;
        return Phase.VERIFYING;
    }
    static int rank(Phase p){
        switch(p){case ACTIVE:return 0;case PREPARING:return 1;case WAITING:return 2;case VERIFYING:return 3;default:return 4;}
    }
    /** Native positive statuses are reserved slots even before a byte moves. */
    static boolean reserved(String status){
        return !"COMPLETED".equals(status)&&!"PAUSED".equals(status)&&!"ERROR".equals(status)&&!"WARN".equals(status);
    }
    static String liveState(String db,int engine){
        if("COMPLETED".equals(db))return db;
        switch(engine){case 1:case 10:case 11:return "PENDING";case 2:case 6:return "STARTED";case 3:return "PROGRESS";case 5:return "RETRY";case -2:return "PAUSED";default:return db;}
    }
    static boolean subtitlePath(String value){
        if(value==null)return false;
        String s=value.toLowerCase(Locale.ROOT).split("[?#]",2)[0];
        return s.endsWith(".vtt")||s.endsWith(".srt");
    }
}
