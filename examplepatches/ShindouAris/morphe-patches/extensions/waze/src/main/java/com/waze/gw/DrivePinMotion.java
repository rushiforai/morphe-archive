package com.waze.gw;

/** Positions stay geographic while the viewport rotates or changes zoom. */
final class DrivePinMotion {
    private static final double METRES=111320;
    private static final double MAX_SPEED=42; // metres per second
    private static final double MAX_RECOVERY_SPEED=50;
    static final int MAX_POINTS=96;
    // A short path, in metres from the displayed point. The last real fix stays separate.
    private final double[] ys=new double[MAX_POINTS+2],xs=new double[MAX_POINTS+2],at=new double[MAX_POINTS+2];
    private int count;
    private double lat,lon,lastSpeed,north,east,pace,limit;
    private double boostSeconds,boostSpeed;
    private long lastSample;

    private static double distance(double y,double x,double yy,double xx) {
        return METRES*Math.hypot(yy-y,ViewportTiles.wrapLongitude(xx-x)*Math.cos(Math.toRadians(y)));
    }

    private void append(double y,double x) {
        int i=count-1;
        double metres=distance(ys[i],xs[i],y,x);
        if (metres<.01) return;
        at[count]=at[i]+metres;
        ys[count]=y;
        xs[count++]=x;
    }

    void update(double y,double x,long now) { update(y,x,now,null); }

    void update(double y,double x,long now,double[] ahead) {
        long elapsed=now-lastSample;
        if (count!=0 && (elapsed<=0 || (elapsed<800 && y==lat && x==lon))) return;
        double dy=y-lat,dx=ViewportTiles.wrapLongitude(x-lon);
        double n=dy*METRES,e=dx*METRES*Math.cos(Math.toRadians(lat));
        double metres=Math.hypot(n,e);
        boolean reset=count==0 || elapsed>15000 || metres>555;
        double sy=reset?y:latitude(now),sx=reset?x:longitude(now);
        lastSample=now;
        lat=y; lon=x;
        ys[0]=sy; xs[0]=sx; count=1;
        pace=limit=boostSeconds=boostSpeed=0;
        if (reset) {
            lastSpeed=north=east=0;
            return;
        }

        double seconds=elapsed/1000.;
        double speed=Math.min(MAX_SPEED,metres/seconds);
        double gap=distance(sy,sx,y,x);
        if (metres<3 || speed<.8 || elapsed<800 || metres/seconds>55) {
            // A stop or an unreliable interval gives no basis for predicting another leg.
            // Reconcile any previous prediction at a bounded speed.
            if (gap>=2) append(y,x);
            pace=Math.min(MAX_SPEED,Math.max(lastSpeed,Math.min(12,gap/2)));
            limit=at[count-1];
            lastSpeed=north=east=0;
            return;
        }

        double alignment=(n*north+e*east)/metres;
        north=n/metres; east=e/metres;
        // Smooth small timing variations, but react to braking and turns immediately.
        boolean steady=alignment>.85 && Math.abs(speed-lastSpeed)<.30*lastSpeed;
        if (steady) speed=.7*speed+.3*lastSpeed;
        double horizon=Math.min(11,seconds);
        double lead=Math.min(300,speed*horizon*.90);
        boolean routed=ahead!=null && ahead.length>=2 && distance(y,x,ahead[0],ahead[1])<=25;
        // If the last projection is already ahead of this fix, don't double back to it.
        double behind=(y-sy)*METRES*north+ViewportTiles.wrapLongitude(x-sx)*METRES*Math.cos(Math.toRadians(y))*east;
        if (behind>=0) append(y,x);
        if (routed) {
            double py=y,px=x,remaining=lead;
            for (int i=0;i+1<ahead.length && i<2*MAX_POINTS && remaining>0;i+=2) {
                double yy=ahead[i],xx=ahead[i+1];
                double leg=distance(py,px,yy,xx);
                if (leg<.01) continue;
                double f=Math.min(1,remaining/leg);
                double ty=py+(yy-py)*f,tx=ViewportTiles.wrapLongitude(px+ViewportTiles.wrapLongitude(xx-px)*f);
                if (behind>=0 || leg>=remaining) append(ty,tx);
                remaining-=leg;
                py=yy; px=xx;
            }
            if (count==1) append(py,px);
        } else {
            // With no route, shorten the forecast after a turn or a change of speed.
            lead=Math.min(200,lead*(steady?.9:lastSpeed==0?.6:.25));
            append(y+dy*lead/metres,ViewportTiles.wrapLongitude(x+dx*lead/metres));
        }
        // Only close a real forward gap. Taper the extra speed to zero at the
        // confirmed fix, then follow the predicted section at the measured pace.
        double length=at[count-1];
        pace=Math.min(speed,length/horizon);
        double spare=length-pace*horizon;
        if (behind>Math.max(8,2*speed) && spare>Math.max(3,.05*metres)) {
            double peak=Math.min(MAX_RECOVERY_SPEED,2*speed);
            // Reserve enough road for the remainder of the interval. Otherwise
            // each packet would produce another burst followed by a standstill.
            double bonus=Math.min(spare,gap*(peak-pace)/(peak+pace));
            boostSeconds=(gap-bonus)/pace;
            boostSpeed=2*bonus/boostSeconds;
        }
        limit=Math.min(length,travel(horizon));
        lastSpeed=speed;
    }

    private double travel(double seconds) {
        if (boostSeconds==0) return seconds*pace;
        double t=Math.min(seconds,boostSeconds);
        return seconds*pace+boostSpeed*t*(1-.5*t/boostSeconds);
    }

    private double sample(long now,boolean longitude) {
        double travelled=Math.min(limit,travel(Math.max(0,now-lastSample)*.001));
        double[] values=longitude?xs:ys;
        if (travelled<=0) return values[0];
        int i=java.util.Arrays.binarySearch(at,0,count,travelled);
        if (i>=0) return values[i];
        i=-i-1;
        if (i>=count) return values[count-1];
        double f=(travelled-at[i-1])/(at[i]-at[i-1]);
        double delta=values[i]-values[i-1];
        return values[i-1]+f*(longitude?ViewportTiles.wrapLongitude(delta):delta);
    }
    double latitude(long now) { return sample(now,false); }
    double longitude(long now) { return ViewportTiles.wrapLongitude(sample(now,true)); }
    boolean moving(long now) { return travel((now-lastSample)*.001)+1e-7<limit; }

    static final class Camera {
        private final double originLon,originY;
        private final double a,b,d,e,g,h;
        private Camera(double[] ll,double[] x,double[] y,double u,double v) {
            originLon=ll[1]; originY=ViewportTiles.mercatorY(ll[0]);
            // Inverse of the projective transform from the unit square to the map quad.
            double m=x[1]*(1+u), n=x[3]*(1+v), p=y[1]*(1+u), q=y[3]*(1+v);
            double det=m*q-n*p;
            a=q/det; b=-n/det; d=-p/det; e=m/det;
            g=-u*a-v*d; h=-u*b-v*e;
        }

        static Camera from(double[] ll) {
            if (ll==null || ll.length!=8) return null;
            double[] x=new double[4], y=new double[4];
            for (int i=0;i<4;i++) {
                if (!(Math.abs(ll[2*i])<=85.05112878 && Math.abs(ll[2*i+1])<=180)) return null;
                x[i]=ViewportTiles.wrapLongitude(ll[2*i+1]-ll[1])/360;
                y[i]=ViewportTiles.mercatorY(ll[2*i])-ViewportTiles.mercatorY(ll[0]);
            }
            for (int i=0;i<4;i++) {
                int j=(i+1)%4, k=(i+2)%4;
                if ((x[j]-x[i])*(y[k]-y[i])-(y[j]-y[i])*(x[k]-x[i])<=1e-18) return null;
            }
            double dx=x[1]-x[2], dy=y[1]-y[2], ex=x[3]-x[2], ey=y[3]-y[2];
            double sx=-dx-x[3], sy=-dy-y[3], det=dx*ey-ex*dy;
            return new Camera(ll,x,y,(sx*ey-ex*sy)/det,(dx*sy-sx*dy)/det);
        }

        // Intersect the ray from the usable center with the safe frame. Retain
        // its direction even when a tilted camera puts the point behind the horizon.
        boolean place(double lat,double lon,int w,int height,float left,float top,
                      float right,float bottom,float[] out) {
            if (right<=left || bottom<=top || w<=0 || height<=0) return false;
            double x=ViewportTiles.wrapLongitude(lon-originLon)/360;
            double y=ViewportTiles.mercatorY(lat)-originY;
            double z=g*x+h*y+1;
            double cx=(left+right)*.5, cy=(top+bottom)*.5;
            double dx=(a*x+b*y)*w-cx*z, dy=(d*x+e*y)*height-cy*z;
            double edge=Math.max(Math.abs(dx)/(right-cx),Math.abs(dy)/(bottom-cy));
            double scale=Math.max(z,edge);
            if (!(scale>0) || !Double.isFinite(scale)) return false;
            out[0]=(float)(cx+dx/scale);
            out[1]=(float)(cy+dy/scale);
            out[2]=edge>z?(float)Math.atan2(dy,dx):Float.NaN;
            return true;
        }
    }
}
