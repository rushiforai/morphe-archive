package com.waze.gw;

public final class SatelliteTokenTest {
    public static void main(String[] args) {
        ViewportTiles.Tile tile=new ViewportTiles.Tile(12,3030,1721);
        if (!MapboxSatellite.tilePath(tile,512).equals("/v4/mapbox.satellite/12/3030/1721@2x.jpg90") ||
                !MapboxSatellite.tilePath(tile,256).equals("/v4/mapbox.satellite/12/3030/1721.jpg90"))
            throw new AssertionError("Wrong Mapbox image path");
        try {
            MapboxSatellite.tilePath(tile,1024);
            throw new AssertionError("Unsupported size accepted");
        } catch (IllegalArgumentException expected) { }
        if (MapboxSatellite.cacheMillis("public, max-age=300",0)!=120000 ||
                MapboxSatellite.cacheMillis("max-age=10, s-maxage=300",7)!=3000 ||
                MapboxSatellite.cacheMillis("max-age=10",11)!=0 ||
                MapboxSatellite.cacheMillis("no-cache,max-age=300",0)!=0 ||
                MapboxSatellite.cacheMillis("max-age=300, No-Store",0)!=0 ||
                MapboxSatellite.cacheMillis("max-age=oops",0)!=0 ||
                MapboxSatellite.cacheMillis(null,0)!=0) throw new AssertionError("Unexpected cache lifetime");
        // Examples have no corresponding account. No request leaves the host.
        String publicToken="pk.e30.test_signature";
        if (!MapboxSatellite.valid(publicToken)) throw new AssertionError("Public token rejected");
        for (String value:new String[]{null,"","pk.", "sk.e30.test_signature","tk.e30.test_signature",
                publicToken+"?key=bad",publicToken+"\n","https://example.org","pk.a.b.c",
                "pk."+"a".repeat(2050)+".sig"}) {
            if (MapboxSatellite.valid(value)) throw new AssertionError("Bad token accepted");
        }
        System.out.println("Token validation OK");
    }
}
