package com.waze.gw;

import java.util.HashSet;
import java.util.Set;
import java.util.Random;

public final class SatelliteGridTest {
    private static SatelliteGrid check(double... corners) {
        SatelliteGrid grid=SatelliteGrid.project(corners,19);
        if(grid==null || grid.tiles.isEmpty() || grid.tiles.size()>36)
            throw new AssertionError("Bad camera projection");
        Set<Integer> slots=new HashSet<>();
        int n=1<<grid.zoom;
        for (ViewportTiles.Tile t:grid.tiles) {
            if(t.x<0 || t.y<0 || t.x>=n || t.y>=n ||
                    !slots.add(SatelliteGrid.slot(t))) throw new AssertionError("Tile outside atlas");
        }
        for(float v:grid.corners) if (v<-.0001 || v>8.0001)
            throw new AssertionError("Corner outside atlas");
        return grid;
    }

    public static void main(String[] args) {
        if (SatelliteGrid.tilePixels(4096,false)!=512 || SatelliteGrid.tilePixels(8192,false)!=512 ||
                SatelliteGrid.tilePixels(4095,false)!=256 || SatelliteGrid.tilePixels(8192,true)!=256)
            throw new AssertionError("Incorrect texture budget");
        for (int pixels:new int[]{256,512}) {
            Set<Integer> used=new HashSet<>();
            int side=SatelliteGrid.SIDE;
            for(int y=0;y<side;y++) for(int x=0;x<side;x++) {
                int slot=SatelliteGrid.slot(new ViewportTiles.Tile(5,(31+x)%32,9+y));
                if(!used.add(slot) || slot<0 || slot>=SatelliteGrid.SLOTS ||
                        (slot%side+1)*pixels>side*pixels || (slot/side+1)*pixels>side*pixels)
                    throw new AssertionError("Invalid atlas address at "+pixels);
            }
        }
        check(10.78,106.68,10.78,106.70,10.75,106.70,10.75,106.68);
        check(10.78,106.66,10.78,106.72,10.75,106.70,10.75,106.68);
        SatelliteGrid seam=check(10,179.99,10,-179.99,9.99,-179.99,9.99,179.99);
        if (Math.abs(seam.longitude)<179.99) throw new AssertionError("Dateline");
        for (double[] invalid:new double[][]{
                new double[8], {Double.NaN,0,0,0,0,1,0,0}, {88,0,88,1,87,1,87,0},
                {1,0,0,1,1,1,0,0}, {1,0,1,1,2,1,2,0}}) {
            if (SatelliteGrid.project(invalid,19)!=null) throw new AssertionError("Invalid viewport");
        }
        Random random=new Random(30);
        for(int i=0;i<2500;i++) {
            double lat=random.nextDouble()*150-75, lon=random.nextDouble()*350-175;
            double theta=random.nextDouble()*2*Math.PI;
            double r=.00001*Math.pow(10,random.nextDouble()*5);
            double[] c=new double[8];
            for(int j=0;j<4;j++) {
                double a=theta+j*Math.PI/2;
                c[j*2]=lat-r*Math.sin(a);
                c[j*2+1]=lon+r*Math.cos(a);
            }
            check(c);
        }
        System.out.println("Satellite grid OK: tilted, rotated, dateline, invalid, and 2500 random cameras");
    }
}
