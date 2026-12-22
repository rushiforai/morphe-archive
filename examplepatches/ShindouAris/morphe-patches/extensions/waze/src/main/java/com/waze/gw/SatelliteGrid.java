package com.waze.gw;

import java.util.ArrayList;
import java.util.List;
import com.waze.gw.ViewportTiles.Tile;

/** A screen quad in Web Mercator tile units. Keep the unwrapped origin in doubles. */
final class SatelliteGrid {
    static final int SIDE = 8;
    static final int STANDARD = 256, HD = 512;
    static final int SLOTS = SIDE * SIDE;

    // Change image density without changing the geographic footprint or request count.
    static int tilePixels(int maxTexture,boolean memoryConstrained) {
        return !memoryConstrained && maxTexture>=SIDE*HD ? HD : STANDARD;
    }

    static int slot(Tile tile) {
        return (tile.y % SIDE)*SIDE + tile.x % SIDE;
    }
    final int left, top, right, bottom, zoom;
    final float[] corners = new float[8];
    final List<Tile> tiles = new ArrayList<>();
    final double latitude, longitude;

    static SatelliteGrid project(double[] ll, int maxZoom) {
        return project(ll,maxZoom,null);
    }

    static SatelliteGrid project(double[] ll, int maxZoom, SatelliteGrid previous) {
        if (ll.length != 8 || maxZoom < 1 || maxZoom > 22) return null;
        double[] world = new double[8];
        double west=2, east=-2, north=1, south=0;
        for (int i=0; i<8; i+=2) {
            double lat=ll[i], lon=ll[i+1];
            if (!Double.isFinite(lat) || !Double.isFinite(lon) ||
                    Math.abs(lat)>85.05112878 || Math.abs(lon)>180) return null;
            double x=(ll[1]+180+ViewportTiles.wrapLongitude(lon-ll[1]))/360;
            double y=ViewportTiles.mercatorY(lat);
            west=Math.min(west,x); east=Math.max(east,x);
            north=Math.min(north,y); south=Math.max(south,y);
            world[i]=x; world[i+1]=y;
        }
        if (east-west<1e-10 || south-north<1e-10 || east-west>=0.5) return null;
        // Reject self-intersections and degenerate camera events during a resize.
        for (int i=0; i<8; i+=2) {
            int j=(i+2)%8, k=(i+4)%8;
            if ((world[j]-world[i])*(world[k+1]-world[i+1]) <=
                    (world[j+1]-world[i+1])*(world[k]-world[i])) return null;
        }
        // A rotating viewport changes its bounding box, but not its diameter or area.
        // Leave one atlas cell for rounding and some headroom when zooming back in.
        double diameter=0, area=0;
        for (int i=0;i<8;i+=2) {
            for (int j=0;j<i;j+=2)
                diameter=Math.max(diameter,Math.hypot(world[i]-world[j],world[i+1]-world[j+1]));
            int j=(i+2)%8;
            area+=((world[i]-west)*(world[j+1]-north)-(world[j]-west)*(world[i+1]-north))*.5;
        }
        for (int z=maxZoom; z>=3; --z) {
            int n=1<<z;
            double limit=previous!=null && z>previous.zoom ? .94 : 1;
            if (diameter*n>(SIDE-1)*limit || area*n*n>18*limit*limit) continue;
            int x=(int)Math.floor(west*n), y=Math.max(0,(int)Math.floor(north*n));
            int right=(int)Math.ceil(east*n), bottom=Math.min(n,(int)Math.ceil(south*n));
            if (right-x>SIDE || bottom-y>SIDE) continue;
            SatelliteGrid grid=new SatelliteGrid(world,x,y,z,right,bottom);
            if (grid.tiles.size()<=36) return grid;
        }
        return null;
    }

    private SatelliteGrid(double[] world,int x,int y,int z,int right,int bottom) {
        left=x; top=y; this.right=right; this.bottom=bottom; zoom=z;
        int n=1<<z;
        double cx=0, cy=0;
        for (int i=0;i<8;i+=2) {
            corners[i]=(float)(world[i]*n-x);
            corners[i+1]=(float)(world[i+1]*n-y);
            cx+=world[i]/4; cy+=world[i+1]/4;
        }
        longitude=ViewportTiles.wrapLongitude(cx*360-180);
        latitude=Math.toDegrees(Math.atan(Math.sinh(Math.PI*(1-2*cy))));
        for (int row=y;row<bottom;row++) for (int col=x;col<right;col++) {
            if (intersects(col-x,row-y)) tiles.add(new Tile(z,Math.floorMod(col,n),row));
        }
        tiles.sort((a,b)->Double.compare(distance(a),distance(b)));
    }

    private double distance(Tile t) {
        double dx=ViewportTiles.wrapLongitude((t.x+.5)/(1<<zoom)*360-180-longitude);
        double dy=t.y+.5-top-(corners[1]+corners[3]+corners[5]+corners[7])*.25;
        return Math.hypot(dx*(1<<zoom)/360,dy);
    }

    private boolean intersects(int x, int y) {
        for (int i=0;i<8;i+=2) {
            int j=(i+2)%8;
            double dx=corners[j]-corners[i], dy=corners[j+1]-corners[i+1];
            if (dx*(y+(dx>0?1:0)-corners[i+1])-dy*(x+(dy<0?1:0)-corners[i])<=0) return false;
        }
        return true;
    }
}
