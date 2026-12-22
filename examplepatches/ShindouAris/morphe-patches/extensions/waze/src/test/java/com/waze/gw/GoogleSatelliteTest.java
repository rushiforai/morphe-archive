package com.waze.gw;

import android.content.ContextWrapper;
import android.graphics.Bitmap;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;
import java.nio.charset.StandardCharsets;
import java.security.cert.Certificate;
import com.waze.gw.ViewportTiles.Tile;

/** Android process test only. The HTTPS handler intercepts all calls; no credential or network required. */
public final class GoogleSatelliteTest {
    static int sessions, bounds, images, fail;
    static byte[] jpeg;
    static boolean expired;

    static class Stub extends HttpsURLConnection {
        final ByteArrayOutputStream body=new ByteArrayOutputStream();
        Stub(URL url) {
            super(url);
            if (!"tile.googleapis.com".equals(url.getHost()) || !url.getQuery().contains("key=AIza"))
                throw new AssertionError("Unexpected destination");
        }
        public String getCipherSuite(){return "";}
        public Certificate[] getLocalCertificates(){return null;}
        public Certificate[] getServerCertificates(){return null;}
        public void connect(){}
        public void disconnect(){}
        public boolean usingProxy(){return false;}
        public OutputStream getOutputStream(){return body;}
        public int getResponseCode(){return fail==0?200:fail;}
        public int getContentLength(){return -1;}
        public String getHeaderField(String key){return "Cache-Control".equals(key)?"public, max-age=80":null;}
        public InputStream getInputStream() throws IOException {
            String path=url.getPath(), query=url.getQuery(), json;
            if (path.equals("/v1/createSession")) {
                String options=body.toString("UTF-8");
                if (!"POST".equals(getRequestMethod()) || !options.contains("\"mapType\":\"satellite\"") ||
                        !options.contains("\"highDpi\":true")) throw new AssertionError("Session payload");
                sessions++;
                long expiry=System.currentTimeMillis()/1000+(expired?20:3600);
                json="{\"session\":\"test+/=\",\"expiry\":\""+expiry+"\",\"tileWidth\":512,\"tileHeight\":512}";
            } else {
                if (!query.contains("session=test%2B%2F%3D")) throw new AssertionError("Session encoding");
                if (path.equals("/tile/v1/viewport")) {
                    if (!query.contains("north=")||!query.contains("west=")||!query.contains("zoom="))
                        throw new AssertionError("Viewport bounds");
                    bounds++;
                    json="{\"copyright\":\"Test imagery\"}";
                } else if (path.matches("/v1/2dtiles/[0-9]+/[0-9]+/[0-9]+")) {
                    images++;
                    return new ByteArrayInputStream(jpeg);
                } else throw new AssertionError("Unexpected path");
            }
            return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static void main(String[] args) throws Exception {
        URL.setURLStreamHandlerFactory(protocol->{
            if (!"https".equals(protocol)) return null; // Allow Android to resolve its own local resources.
            return new URLStreamHandler() {
                protected URLConnection openConnection(URL url){return new Stub(url);}
            };
        });
        String key="AIza"+new String(new char[35]).replace('\0','T');
        if (!GoogleSatellite.valid(key) || GoogleSatellite.valid(key+"&a=b") ||
                GoogleSatellite.valid("pk.fake.token") || GoogleSatellite.valid(null)) throw new AssertionError("Key");
        ContextWrapper context=new ContextWrapper(null) {
            @Override public String getPackageName(){return "test";}
            @Override public android.content.pm.PackageManager getPackageManager(){return null;}
        };
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        Bitmap bitmap=Bitmap.createBitmap(512,512,Bitmap.Config.ARGB_8888);
        bitmap.compress(Bitmap.CompressFormat.JPEG,90,out);
        bitmap.recycle();
        jpeg=out.toByteArray();
        GoogleSatellite source=new GoogleSatellite(context,key);
        SatelliteGrid grid=SatelliteGrid.project(new double[]{10.78,106.68,10.78,106.70,10.75,106.70,10.75,106.68},19);
        SatelliteAtlas atlas=new SatelliteAtlas();
        for (Tile t:grid.tiles) {
            SatelliteSource.Image result=source.fetch(t,512,grid);
            if (result.bitmap.getWidth()!=512 || result.lifetime!=80000) throw new AssertionError("Decode");
            result.bitmap.recycle();
            atlas.put(t,0,result.lifetime,result.credits);
        }
        if (!"Test imagery".equals(atlas.credits(grid)) || bounds!=1 || sessions!=1 || images!=grid.tiles.size())
            throw new AssertionError("Attribution or reuse");
        Tile first=grid.tiles.get(0);
        atlas.put(first,0,0,"Test");
        atlas.discardTransient(null,i->{});
        if (atlas.contains(first)) throw new AssertionError("No-store");
        expired=true;
        source=new GoogleSatellite(context,key);
        source.load(first,512).recycle();
        expired=false;
        source.load(first,512).recycle();
        if (sessions!=3) throw new AssertionError("Renewal");
        for(int status:new int[]{400,401,403,429}){
            fail=status;
            try {
                new GoogleSatellite(context,key).load(first,512);
                throw new AssertionError("Accepted HTTP "+status);
            } catch (SatelliteSource.Rejected e) {
                if (e.limited!=(status==429)) throw new AssertionError("Wrong error");
            }
        }
        System.out.println("Google Satellite OK: offline HTTP fixture, 512px, session reuse/renewal, attribution, no-store, rejection and rate limit");
        System.exit(0); // Android TLS helpers can leave non-daemon threads in app_process.
    }
}
