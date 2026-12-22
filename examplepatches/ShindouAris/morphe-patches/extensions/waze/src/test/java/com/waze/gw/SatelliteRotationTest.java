package com.waze.gw;

import java.util.*;
import com.waze.gw.ViewportTiles.Tile;

public final class SatelliteRotationTest {
    // Rotate in Web Mercator at a constant map scale, then convert to Waze's microdegrees.
    static double[] camera(int angle,double width,double height,double cx) {
        double c=Math.cos(Math.toRadians(angle)), s=Math.sin(Math.toRadians(angle));
        double[] ll=new double[8];
        for (int i=0;i<4;i++) {
            double dx=(i==0 || i==3?-.5:.5)*width, dy=(i<2?-.5:.5)*height;
            double x=cx+dx*c-dy*s, y=30777.4+dx*s+dy*c;
            double lat=Math.toDegrees(Math.atan(Math.sinh(Math.PI*(1-2*y/65536))));
            double lon=ViewportTiles.wrapLongitude(x*360/65536-180);
            ll[i*2]=Math.rint(lat*1e6)/1e6;
            ll[i*2+1]=Math.rint(lon*1e6)/1e6;
        }
        return ll;
    }

    static void rotate(double width,double height,double cx) {
        SatelliteGrid previous=null;
        SatelliteAtlas atlas=new SatelliteAtlas();
        Set<Tile> seen=new HashSet<>();
        for(int pass=0;pass<2;pass++) {
            int uploads=0;
            for (int i=0;i<=360;i++) {
                double[] ll=camera(pass==0?i:360-i,width,height,cx);
                SatelliteGrid g=SatelliteGrid.project(ll,19,previous);
                if (g==null || g.zoom!=16) throw new AssertionError("Zoom changed at "+i);
                int ready=atlas.prepare(g,i+pass*360,slot->{throw new AssertionError("Unexpected eviction");});
                int hits=0;
                for (Tile t:g.tiles) {
                    if (atlas.contains(t)) hits++;
                    else {
                        if (!seen.add(t)) throw new AssertionError("Repeated load");
                        atlas.put(t,i+pass*360);
                        uploads++;
                    }
                }
                if (hits!=ready) throw new AssertionError("Stale visibility");
                previous=g;
            }
            if (pass==1 && uploads!=0) throw new AssertionError("Reload on reverse rotation");
            System.out.println(width+" x "+height+" pass "+(pass+1)+" uploads "+uploads);
        }
    }

    public static void main(String[] args) {
        rotate(2.45,5.70,52186.37);
        rotate(5.70,2.45,52186.37);
        rotate(4.1,4.1,65535.98);
        SatelliteAtlas atlas=new SatelliteAtlas();
        SatelliteGrid g=SatelliteGrid.project(camera(0,2.45,5.70,52186.37),19);
        SatelliteGrid shifted=SatelliteGrid.project(camera(0,2.45,5.70,52194.37),19,g);
        for (Tile t:g.tiles) atlas.put(t,0);
        List<Integer> erased=new ArrayList<>();
        if (atlas.prepare(shifted,1,erased::add)!=0 || erased.size()!=g.tiles.size())
            throw new AssertionError("Reused wrong coordinates");
        for (Tile t:g.tiles) atlas.put(t,0);
        if (atlas.prepare(g,3600000,erased::add)!=0 || erased.size()!=2*g.tiles.size())
            throw new AssertionError("Expired tile reused");
        for (Tile t:g.tiles) atlas.put(t,0);
        atlas.clear(erased::add);
        if (atlas.prepare(g,1,erased::add)!=0 || erased.size()!=3*g.tiles.size())
            throw new AssertionError("Provider reset did not clear atlas");
        SatelliteGrid wider=SatelliteGrid.project(camera(10,2.6,6.6,52186.37),19,g);
        SatelliteGrid jitter=SatelliteGrid.project(camera(11,2.6,6.4,52186.37),19,wider);
        if (wider.zoom!=15 || jitter.zoom!=15 ||
                SatelliteGrid.project(camera(12,2.45,5.70,52186.37),19,jitter).zoom!=16)
            throw new AssertionError("Zoom hysteresis");
    }
}
