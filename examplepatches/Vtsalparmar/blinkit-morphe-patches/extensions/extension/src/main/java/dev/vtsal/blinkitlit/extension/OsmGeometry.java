package dev.vtsal.blinkitlit.extension;

import java.util.ArrayList;

public final class OsmGeometry {
    private OsmGeometry() {}
    // Both values must be present in the same explicit address payload.
    // Never mix a missing address coordinate with current device location.
    public static double[] explicitCoordinate(java.util.Map<?,?> params) {
        if(params==null || !params.containsKey("latitude") || !params.containsKey("longitude"))return null;
        double lat=parseCoordinate(params.get("latitude")),lon=parseCoordinate(params.get("longitude"));
        return valid(lat,lon)&&!(lat==0&&lon==0)?new double[]{lat,lon}:null;
    }
    private static double parseCoordinate(Object value) {
        if(value instanceof Number)return ((Number)value).doubleValue();
        if(value instanceof String){
            try{return Double.parseDouble(((String)value).trim());}catch(NumberFormatException ignored){}
        }
        return Double.NaN;
    }
    // A verified review heading explicitly selects a read-only preview.
    // If the heading is custom-rendered, a real config marker plus a
    // locked native camera and missing pin anchor allows a temporary
    // visual-only fallback. As soon as native interaction becomes
    // available, the normal interactive mode is restored.
    public static double reviewZoom(double nativeZoom) {
        if(!Double.isFinite(nativeZoom)||nativeZoom<3||nativeZoom>24)return 16;
        return Math.max(14.5,Math.min(16.5,nativeZoom-1));
    }
    public static boolean previewSurface(boolean reviewHeading,boolean editHeading,boolean configMarker,boolean nativeLocked,boolean pinAnchor) {
        return reviewHeading||(!editHeading&&configMarker&&nativeLocked&&!pinAnchor);
    }
    public static boolean reviewCanSelect(boolean heading,boolean policyKnown,boolean nativeDisabled,boolean marker,boolean config) {
        return heading&&policyKnown&&!nativeDisabled&&marker&&config;
    }
    // A page bind, programmatic camera move, layout or renderer reload is
    // not a user selection. Only a real gesture can arm one native update.
    public static final class SelectionGate {
        private boolean armed;
        public boolean begin(){if(armed)return false;armed=true;return true;}
        public boolean pending(){return armed;}
        public boolean consume(){if(!armed)return false;armed=false;return true;}
        public void cancel(){armed=false;}
    }
    // A double-tap has no drag slop or second pointer. Require both a
    // genuine Android release and a fresh MapLibre tap zoom for this target.
    public static final class TapZoomGate {
        private int target=-1,seen;
        private boolean released;
        public void release(int serial){
            if(target!=serial){target=serial;seen=0;}
            released=true;
        }
        public void reset(){target=-1;seen=0;released=false;}
        public void cancel(){released=false;}
        public boolean accept(int serial,int token,boolean editable){
            if(serial!=target||token<=seen)return false;
            seen=token;
            boolean allow=released&&editable;
            released=false;
            return allow;
        }
    }
    public static long pollDelay(boolean editor,boolean visible,boolean active,boolean tracking,long idle){
        if(editor)return !visible||active||idle<3000?180:450;
        if(!visible)return 500;
        return tracking||idle<3000?350:900;
    }
    public static boolean sameCoordinate(double lat,double lon,double otherLat,double otherLon) {
        return valid(lat,lon)&&valid(otherLat,otherLon)&&Math.abs(lat-otherLat)<1e-7&&Math.abs(wrapLongitude(lon-otherLon))<1e-7;
    }
    // Follow a live point only within the margin that keeps the entire route visible.
    public static double followCenter(double min,double max,double point,double span){
        double mid=(min+max)/2;
        if(!Double.isFinite(point)||!Double.isFinite(span)||span<=max-min)return mid;
        double desired=mid+(point-mid)*.25;
        return Math.max(max-span/2,Math.min(min+span/2,desired));
    }
    public static long recoveryDelay(int attempts){
        return 25000L * (1L << Math.max(0,Math.min(3,attempts-1)));
    }
    public static boolean valid(double lat, double lon) {
        return Double.isFinite(lat) && Double.isFinite(lon) &&
            lat >= -85.05112878 && lat <= 85.05112878 && lon >= -180 && lon <= 180;
    }
    public static double wrapLongitude(double lon) {
        return ((lon + 180) % 360 + 360) % 360 - 180;
    }
    public static double mapLibreZoom(double distance, double density, double delta) {
        if (!Double.isFinite(distance) || distance < 4 || density <= 0 || delta <= 0) return Double.NaN;
        return Math.log(distance * 360 / (density * delta * 512)) / Math.log(2);
    }
    // Standard encoded polyline (E5), bounded and fail-closed on invalid data.
    public static double[][] decodePolyline(String encoded) {
        if (encoded == null || encoded.isEmpty() || encoded.length() > 160000) return null;
        int[] at = {0};
        long lat = 0, lon = 0;
        ArrayList<double[]> result = new ArrayList<>();
        try {
            while (at[0] < encoded.length()) {
                if (result.size() >= 10000) return null;
                lat += component(encoded, at);
                lon += component(encoded, at);
                double a = lat / 100000.0, b = lon / 100000.0;
                if (!valid(a, b)) return null;
                result.add(new double[]{a,b});
            }
        } catch (IllegalArgumentException ex) { return null; }
        return result.size() < 2 ? null : result.toArray(new double[0][]);
    }
    private static long component(String s, int[] at) {
        long result = 0;
        for (int shift = 0; shift <= 30; shift += 5) {
            if (at[0] >= s.length()) throw new IllegalArgumentException();
            int c = s.charAt(at[0]++) - 63;
            if (c < 0 || c > 63) throw new IllegalArgumentException();
            result |= (long)(c & 31) << shift;
            if ((c & 32) == 0) return (result & 1) != 0 ? ~(result >> 1) : result >> 1;
        }
        throw new IllegalArgumentException();
    }
}
