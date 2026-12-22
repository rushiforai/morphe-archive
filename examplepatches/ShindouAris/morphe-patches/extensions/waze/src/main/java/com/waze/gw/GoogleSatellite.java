package com.waze.gw;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONObject;
import org.json.JSONException;
import com.waze.gw.ViewportTiles.Tile;

/** Google Map Tiles API. Only the current session and viewport metadata live in memory. */
final class GoogleSatellite implements SatelliteSource {
    private final String key, packageName, cert;
    private Session session;
    private Area area;

    GoogleSatellite(Context context,String key) {
        if (!valid(key)) throw new IllegalArgumentException("Google API key");
        this.key=key;
        packageName=context.getPackageName();
        cert=certificate(context);
    }

    private static String certificate(Context context) {
        try {
            Signature[] signers=context.getPackageManager().getPackageInfo(
                    context.getPackageName(),PackageManager.GET_SIGNING_CERTIFICATES)
                    .signingInfo.getApkContentsSigners();
            byte[] digest=MessageDigest.getInstance("SHA-1").digest(signers[0].toByteArray());
            StringBuilder hex=new StringBuilder();
            for (byte b:digest) hex.append(String.format(Locale.ROOT,"%02X",b&255));
            return hex.toString();
        } catch (Exception unavailable) { return null; }
    }

    static boolean valid(String value) {
        return value!=null && value.matches("AIza[A-Za-z0-9_-]{35}");
    }

    public int maxZoom() { return 19; }

    private static final class Reply {
        final byte[] bytes;
        final long lifetime;
        Reply(byte[] bytes,long lifetime) { this.bytes=bytes; this.lifetime=lifetime; }
        JSONObject json() throws JSONException {
            return new JSONObject(new String(bytes,StandardCharsets.UTF_8));
        }
    }

    private Reply request(String path,String body,int limit) throws IOException {
        URL url=new URL("https://tile.googleapis.com"+path+(path.contains("?")?"&":"?")+"key="+key);
        HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
        c.setInstanceFollowRedirects(false);
        c.setUseCaches(false);
        c.setConnectTimeout(5000);
        c.setReadTimeout(7000);
        if (cert!=null) {
            c.setRequestProperty("X-Android-Package",packageName);
            c.setRequestProperty("X-Android-Cert",cert);
        }
        try {
            if (body!=null) {
                byte[] payload=body.getBytes(StandardCharsets.UTF_8);
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type","application/json");
                c.setFixedLengthStreamingMode(payload.length);
                try (OutputStream out=c.getOutputStream()) { out.write(payload); }
            }
            int status=c.getResponseCode();
            if (status==401 || status==403 || status==429 || (status==400 && body!=null))
                throw new Rejected(status==429);
            if (status!=200 || c.getContentLength()>limit) throw new IOException();
            ByteArrayOutputStream result=new ByteArrayOutputStream(8192);
            try (InputStream input=c.getInputStream()) {
                byte[] buf=new byte[8192];
                for (int count;(count=input.read(buf))!=-1;) {
                    if (result.size()+count>limit) throw new IOException();
                    result.write(buf,0,count);
                }
            }
            return new Reply(result.toByteArray(),MapboxSatellite.cacheMillis(
                    c.getHeaderField("Cache-Control"),c.getHeaderFieldInt("Age",0)));
        } finally { c.disconnect(); }
    }

    private static final class Session {
        final String query;
        final int requested, actual;
        final long expires;

        Session(JSONObject json,int pixels) throws JSONException,IOException {
            String token=json.getString("session");
            requested=pixels;
            actual=json.getInt("tileWidth");
            expires=json.getLong("expiry");
            if (token.isEmpty() || token.length()>4096 || expires<=System.currentTimeMillis()/1000 ||
                    (actual!=256 && actual!=512) || actual!=json.getInt("tileHeight")) throw new IOException();
            query="?session="+Uri.encode(token);
        }
    }

    private synchronized Session session(int pixels) throws IOException,JSONException {
        if (session==null || session.requested!=pixels || session.expires<=System.currentTimeMillis()/1000+60) {
            String options="{\"mapType\":\"satellite\",\"language\":\"vi-VN\",\"region\":\"VN\",\"imageFormat\":\"jpeg\""
                    +(pixels==512?",\"scale\":\"scaleFactor2x\",\"highDpi\":true":"")+"}";
            session=new Session(request("/v1/createSession",options,32768).json(),pixels);
            area=null;
        }
        return session;
    }

    private static double latitude(int y,int n) {
        return Math.toDegrees(Math.atan(Math.sinh(Math.PI*(1-2.0*y/n))));
    }

    private static final class Area {
        final SatelliteGrid grid;
        final String credits;
        Area(SatelliteGrid grid,String credits) { this.grid=grid; this.credits=credits; }
        boolean includes(Tile tile) {
            int dx=Math.floorMod(tile.x-grid.left,1<<grid.zoom);
            return tile.zoom==grid.zoom && dx<grid.right-grid.left &&
                    tile.y>=grid.top && tile.y<grid.bottom;
        }
    }

    private String attribution(Session s,SatelliteGrid g,int left,int right) throws IOException,JSONException {
        int n=1<<g.zoom;
        String path="/tile/v1/viewport"+s.query+"&zoom="+g.zoom+
                "&north="+latitude(g.top,n)+"&south="+latitude(g.bottom,n)+
                "&west="+(360.0*left/n-180)+"&east="+(360.0*right/n-180);
        String value=request(path,null,262144).json().getString("copyright").trim();
        if (value.isEmpty()) throw new IOException();
        return value;
    }

    private synchronized String credits(Session s,SatelliteGrid grid,Tile tile) throws IOException,JSONException {
        if (s!=session) throw new IOException();
        if (area!=null && area.includes(tile)) return area.credits;
        int n=1<<grid.zoom, west=Math.floorMod(grid.left,n), east=west+grid.right-grid.left;
        String value=attribution(s,grid,west,Math.min(east,n));
        if (east>n) {
            String other=attribution(s,grid,0,east-n);
            if (!value.equals(other)) value+="\n"+other;
        }
        area=new Area(grid,value);
        return value;
    }

    // A connection test requests one world tile without sending the phone's location.
    public Bitmap load(Tile tile,int pixels) throws IOException {
        return fetch(tile,pixels,null).bitmap;
    }

    public Image fetch(Tile tile,int pixels,SatelliteGrid grid) throws IOException {
        try {
            Session s=session(pixels);
            String attribution=grid==null?null:credits(s,grid,tile);
            Reply photo=request("/v1/2dtiles/"+tile.zoom+"/"+tile.x+"/"+tile.y+s.query,null,1048576);
            BitmapFactory.Options opts=new BitmapFactory.Options();
            opts.inJustDecodeBounds=true;
            BitmapFactory.decodeByteArray(photo.bytes,0,photo.bytes.length,opts);
            if (opts.outWidth!=s.actual || opts.outHeight!=s.actual || !"image/jpeg".equals(opts.outMimeType))
                throw new IOException();
            opts.inJustDecodeBounds=false;
            opts.inPreferredConfig=Bitmap.Config.ARGB_8888;
            Bitmap image=BitmapFactory.decodeByteArray(photo.bytes,0,photo.bytes.length,opts);
            if (image==null) throw new IOException();
            if (s.actual!=pixels) {
                Bitmap resized=Bitmap.createScaledBitmap(image,pixels,pixels,true);
                if (resized!=image) image.recycle();
                image=resized;
            }
            return new Image(image,attribution,photo.lifetime);
        } catch (JSONException invalid) { throw new IOException(); }
    }
}
