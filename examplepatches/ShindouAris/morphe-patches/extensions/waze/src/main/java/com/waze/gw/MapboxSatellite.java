package com.waze.gw;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.SystemClock;
import android.util.LruCache;
import java.util.Locale;
import java.io.*;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import com.waze.gw.ViewportTiles.Tile;

final class MapboxSatellite implements SatelliteSource {
    private final String token;
    private static final ThreadLocal<SatelliteDetail> detail=new ThreadLocal<>();
    private static final class Photo {
        final byte[] bytes;
        final long until;
        Photo(byte[] bytes,long until) { this.bytes=bytes; this.until=until; }
    }
    // Briefly retain compressed responses across Surface recreation and zoom changes.
    // The connection test creates its own provider and always goes to the network.
    private final LruCache<String,Photo> recent=new LruCache<String,Photo>(6*1024*1024) {
        @Override protected int sizeOf(String path,Photo photo) { return photo.bytes.length; }
    };
    static long cacheMillis(String control,long ageSeconds) {
        if (control==null || ageSeconds<0) return 0;
        long maxAge=0;
        for (String directive:control.toLowerCase(Locale.ROOT).split(",")) {
            String part=directive.trim();
            if (part.startsWith("no-cache") || part.startsWith("no-store")) return 0;
            if (part.startsWith("max-age=")) {
                try { maxAge=Long.parseLong(part.substring(8).trim()); }
                catch (NumberFormatException e) { return 0; }
            }
        }
        return maxAge>ageSeconds ? Math.min(120,maxAge-ageSeconds)*1000L : 0;
    }

    MapboxSatellite(String token) {
        if (!valid(token)) throw new IllegalArgumentException("Expected a public token");
        this.token=token;
    }

    static boolean valid(String value) {
        return value!=null && value.length()<=2048 && value.matches("pk\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+");
    }

    public int maxZoom() { return 19; }

    static String tilePath(Tile tile,int pixels) {
        if (pixels!=SatelliteGrid.STANDARD && pixels!=SatelliteGrid.HD)
            throw new IllegalArgumentException("Unsupported tile size");
        return "/v4/mapbox.satellite/"+tile.zoom+"/"+tile.x+"/"+tile.y
                +(pixels==SatelliteGrid.HD?"@2x":"")+".jpg90";
    }

    public Bitmap load(Tile tile,int pixels) throws IOException {
        String path=tilePath(tile,pixels);
        Photo photo=recent.get(path);
        if (photo!=null && SystemClock.elapsedRealtime()<photo.until) return decode(photo.bytes,pixels);
        URL url=new URL("https://api.mapbox.com"+path+"?access_token="+token);
        int maxBytes=pixels*pixels*4;
        HttpsURLConnection request=(HttpsURLConnection)url.openConnection();
        request.setInstanceFollowRedirects(false);
        request.setUseCaches(false);
        request.setConnectTimeout(5000);
        request.setReadTimeout(7000);
        try {
            int code=request.getResponseCode();
            if (code==401 || code==403 || code==429) throw new Rejected(code==429);
            if (code!=200 || request.getContentLength()>maxBytes) throw new IOException();
            ByteArrayOutputStream bytes=new ByteArrayOutputStream(32768);
            try (InputStream in=request.getInputStream()) {
                byte[] chunk=new byte[8192];
                for (int n;(n=in.read(chunk))!=-1;) {
                    if (bytes.size()+n>maxBytes) throw new IOException();
                    bytes.write(chunk,0,n);
                }
            }
            byte[] data=bytes.toByteArray();
            Bitmap result=decode(data,pixels);
            long ttl=cacheMillis(request.getHeaderField("Cache-Control"),request.getHeaderFieldInt("Age",0));
            if (ttl>0) recent.put(path,new Photo(data,SystemClock.elapsedRealtime()+ttl));
            return result;
        } finally { request.disconnect(); }
    }

    private static Bitmap decode(byte[] data,int pixels) throws IOException {
        BitmapFactory.Options o=new BitmapFactory.Options();
        o.inJustDecodeBounds=true;
        BitmapFactory.decodeByteArray(data,0,data.length,o);
        if (o.outWidth!=pixels || o.outHeight!=pixels || !"image/jpeg".equals(o.outMimeType))
            throw new IOException();
        o.inJustDecodeBounds=false;
        o.inPreferredConfig=Bitmap.Config.ARGB_8888;
        o.inMutable=true;
        Bitmap result=BitmapFactory.decodeByteArray(data,0,data.length,o);
        if (result==null) throw new IOException();
        // The cache stores the original JPEG, never an already sharpened image.
        if (result.isMutable()) {
            SatelliteDetail filter=detail.get();
            if (filter==null || filter.pixels.length!=pixels*pixels) {
                filter=new SatelliteDetail(pixels);
                detail.set(filter);
            }
            result.getPixels(filter.pixels,0,pixels,0,0,pixels,pixels);
            filter.sharpen();
            result.setPixels(filter.pixels,0,pixels,0,0,pixels,pixels);
        }
        return result;
    }
}
