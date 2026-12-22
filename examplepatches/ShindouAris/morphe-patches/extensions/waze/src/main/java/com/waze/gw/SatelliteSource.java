package com.waze.gw;

import android.graphics.Bitmap;
import java.io.IOException;
import com.waze.gw.ViewportTiles.Tile;

/** Sources return one north-up, square XYZ image at the requested pixel density. */
interface SatelliteSource {
    int maxZoom();
    Bitmap load(Tile tile,int pixels) throws IOException;
    default Image fetch(Tile tile,int pixels,SatelliteGrid viewport) throws IOException {
        return new Image(load(tile,pixels),null,3600000L);
    }

    final class Image {
        final Bitmap bitmap;
        final String credits;
        final long lifetime;
        Image(Bitmap bitmap,String credits,long lifetime) {
            this.bitmap=bitmap;
            this.credits=credits;
            this.lifetime=lifetime;
        }
    }
    final class Rejected extends IOException {
        final boolean limited;
        Rejected(boolean limited) { this.limited=limited; }
    }
}
