package e.e.a;
import java.io.IOException;
import java.net.HttpURLConnection;
/** Only the disk bridge is replaced by a no-disk boundary: PageCache itself is actual DEX. */
class TabMotion241 {
 static long fixtureAge; static long cacheTime251(){return System.nanoTime()-fixtureAge;}
 static int invalidations;
 static void invalidate251(){invalidations++;}
 static byte[] fetch251(HttpURLConnection conn,String key,long generation)throws IOException{return PageCache.fetchDiskBridge251(conn);}
}
