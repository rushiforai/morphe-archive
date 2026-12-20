package app.template.extension;

/** Pure presentation only: no native playback or download metadata is changed. */
final class ContinueLabel99 {
    private ContinueLabel99(){}
    static String format(boolean ar,boolean tv,String season,String episode,long mins){
        String remaining=ar?"متبقي "+mins+"د":mins+"m left";
        if(!tv)return remaining;
        return (ar?"م"+season+" ح"+episode:"S"+season+" E"+episode)+" · "+remaining;
    }
    /** Keep the preferred font when it fits; shrink only to fit measured width. */
    static float fitPx(float preferred,float available,float required){
        if(required<=available||required<=0)return preferred;
        return Math.min(preferred,Math.max(1f,preferred*Math.max(1f,available-1f)/required));
    }
}
