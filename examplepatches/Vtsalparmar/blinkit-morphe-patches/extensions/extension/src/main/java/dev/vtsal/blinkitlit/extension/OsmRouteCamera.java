package dev.vtsal.blinkitlit.extension;

import org.json.JSONArray;
import org.json.JSONObject;

/** Per-session bounds for passive maps. Never used to select an address. */
final class OsmRouteCamera {
    private String route;
    private int limit;
    private Bounds cached;
    private double origin,maxDistance;

    private static final class Bounds {
        double minX=Double.POSITIVE_INFINITY,maxX=Double.NEGATIVE_INFINITY;
        double minY=Double.POSITIVE_INFINITY,maxY=Double.NEGATIVE_INFINITY;
        Bounds(){}
        Bounds(Bounds other){
            minX=other.minX;maxX=other.maxX;minY=other.minY;maxY=other.maxY;
        }
        void include(JSONArray point,double ref) throws Exception {
            double lon=point.getDouble(0),lat=point.getDouble(1);
            if(!OsmGeometry.valid(lat,lon)||(lat==0&&lon==0))return;
            double x=(ref+OsmGeometry.wrapLongitude(lon-ref))/360.0;
            double y=Math.log(Math.tan(Math.PI/4+Math.toRadians(lat)/2))/(2*Math.PI);
            minX=Math.min(minX,x);maxX=Math.max(maxX,x);
            minY=Math.min(minY,y);maxY=Math.max(maxY,y);
        }
    }

    JSONObject fit(JSONObject features,int width,int height,double density) throws Exception {
        JSONArray markers=features.optJSONArray("markers"),lines=features.optJSONArray("lines");
        if(markers==null || lines==null)return null;

        JSONArray riders=features.optJSONArray("riders");
        boolean tracking=riders!=null&&riders.length()>0;
        JSONArray points=new JSONArray();
        for(int i=0;i<markers.length();i++)points.put(markers.getJSONArray(i));
        if(tracking)for(int i=0;i<riders.length();i++)points.put(riders.getJSONArray(i));
        int budget=Math.max(0,10000-points.length());
        if(points.length()==0 && lines.length()==0)return null;
        double ref=points.length()>0?points.getJSONArray(0).getDouble(0):lines.getJSONArray(0).getJSONArray(0).getDouble(0);
        // India is far from the antimeridian. Reuse the same longitude
        // interval while the reference cannot change any wrapped values.
        String key=lines.toString();
        if(cached==null || limit!=budget || !key.equals(route) ||
            Math.abs(ref-origin)+maxDistance>=180) {
            Bounds fresh=new Bounds();
            int remaining=budget;
            double distance=0;
            for(int i=0;i<lines.length()&&remaining>0;i++){
                JSONArray line=lines.getJSONArray(i);
                for(int j=0;j<line.length()&&remaining>0;j++,remaining--){
                    JSONArray point=line.getJSONArray(j);
                    fresh.include(point,ref);
                    distance=Math.max(distance,Math.abs(point.getDouble(0)-ref));
                }
            }
            cached=fresh;route=key;limit=budget;origin=ref;maxDistance=distance;
        }
        Bounds bounds=new Bounds(cached);
        for(int i=0;i<points.length();i++)bounds.include(points.getJSONArray(i),ref);
        double minX=bounds.minX,maxX=bounds.maxX,minY=bounds.minY,maxY=bounds.maxY;
        if(!Double.isFinite(minX)||maxX-minX>.5)return null;

        double w=Math.max(80,width/density-80),h=Math.max(80,height/density-80);
        double spanX=maxX-minX,spanY=maxY-minY;
        double zoom=Math.min(17,Math.min(Math.log(w/(512*Math.max(1e-9,spanX)))/Math.log(2),
            Math.log(h/(512*Math.max(1e-9,spanY)))/Math.log(2)));
        double centerX=(minX+maxX)/2,centerY=(minY+maxY)/2;
        if(tracking&&riders.length()==1){
            JSONArray live=riders.getJSONArray(0);
            double rx=(ref+OsmGeometry.wrapLongitude(live.getDouble(0)-ref))/360.0;
            double ry=Math.log(Math.tan(Math.PI/4+Math.toRadians(live.getDouble(1))/2))/(2*Math.PI);
            zoom=Math.max(0,zoom-.3);
            centerX=OsmGeometry.followCenter(minX,maxX,rx,w/(512*Math.pow(2,zoom)));
            centerY=OsmGeometry.followCenter(minY,maxY,ry,h/(512*Math.pow(2,zoom)));
        }
        double lon=OsmGeometry.wrapLongitude(centerX*360);
        double lat=Math.toDegrees(2*Math.atan(Math.exp(centerY*2*Math.PI))-Math.PI/2);
        if(!OsmGeometry.valid(lat,lon)||(lat==0&&lon==0)||!Double.isFinite(zoom)||zoom<0)return null;
        JSONObject camera=new JSONObject().put("center",new JSONArray().put(lon).put(lat)).put("zoom",zoom)
            .put("bearing",0).put("x",.5).put("y",.5)
            .put("width",width).put("height",height);
        return camera;
    }
}
