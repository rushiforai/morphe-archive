package app.morphe.extension.chmate;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.SystemClock;
import android.content.SharedPreferences;

/** Additional preview traffic only; explicit URL actions remain available. */
final class MobileMediaPolicy {
    static final String IMAGE="urlImageFetchPolicy",LIST="threadListFetchPolicy",WEB="webCardFetchPolicy",X="xCardFetchPolicy";
    static final int WIFI_MEDIA_AND_THUMBNAIL=4,WIFI_MEDIA_ONLY=5;

    // On Android 7.0+ the default-network callback keeps this value current, so
    // media rows never synchronously cross Binder just to ask whether Wi-Fi is
    // active. Older Android versions use a short cache as a compatibility path.
    private static final Object NETWORK_LOCK = new Object();
    private static final long LEGACY_NETWORK_CACHE_MS = 1_000L;
    private static volatile boolean wifiKnown;
    private static volatile boolean wifiConnected;
    // Some older media options mean "Wi-Fi is one of the active transports",
    // even when Android reports a simultaneous cellular transport. Keep that
    // predicate separately from wifiConnected, which intentionally requires a
    // Wi-Fi-only default route for automatic background fetches.
    private static volatile boolean wifiTransportConnected;
    private static volatile long wifiCheckedAt;
    private static volatile boolean defaultNetworkCallbackRegistered;
    private static volatile boolean networkMonitorInitialized;
    private static ConnectivityManager connectivityManager;
    private static Network defaultNetwork;
    private static volatile Network activeWifiNetwork;

    static boolean wifi(){return networkWifi(false);}

    /** Cached equivalent of NetworkCapabilities.hasTransport(TRANSPORT_WIFI). */
    static boolean wifiTransportAvailable(){return networkWifi(true);}

    private static boolean networkWifi(boolean transportOnly){
        Context context=Haiagaru.applicationContextForExtension();if(context==null)return false;
        ensureNetworkMonitor(context);
        if(defaultNetworkCallbackRegistered)return wifiKnown&&(transportOnly?wifiTransportConnected:wifiConnected);

        long now=SystemClock.elapsedRealtime();
        if(wifiKnown&&now-wifiCheckedAt<LEGACY_NETWORK_CACHE_MS)return transportOnly?wifiTransportConnected:wifiConnected;
        synchronized(NETWORK_LOCK){
            now=SystemClock.elapsedRealtime();
            if(!wifiKnown||now-wifiCheckedAt>=LEGACY_NETWORK_CACHE_MS)
                queryWifi(connectivityManagerFor(context));
            return wifiKnown&&(transportOnly?wifiTransportConnected:wifiConnected);
        }
    }

    private static void ensureNetworkMonitor(Context context){
        if(networkMonitorInitialized)return;
        synchronized(NETWORK_LOCK){
            if(networkMonitorInitialized)return;
            ConnectivityManager manager=connectivityManagerFor(context);
            if(manager==null){
                updateWifi(false);
                networkMonitorInitialized=true;
                return;
            }
            if(Build.VERSION.SDK_INT>=24){
                try{
                    manager.registerDefaultNetworkCallback(new ConnectivityManager.NetworkCallback(){
                        @Override public void onAvailable(Network network){
                            synchronized(NETWORK_LOCK){
                                defaultNetwork=network;
                                // Do not keep allowing a previous Wi-Fi route while
                                // Android is switching the default network.
                                updateWifi(false);
                            }
                        }
                        @Override public void onCapabilitiesChanged(Network network,NetworkCapabilities capabilities){
                            synchronized(NETWORK_LOCK){
                                if(defaultNetwork==null||defaultNetwork.equals(network)){
                                    defaultNetwork=network;
                                    updateWifi(capabilities);
                                }
                            }
                        }
                        @Override public void onLost(Network network){
                            synchronized(NETWORK_LOCK){
                                if(network.equals(defaultNetwork)){
                                    defaultNetwork=null;
                                    updateWifi(false);
                                }
                            }
                        }
                        @Override public void onUnavailable(){
                            synchronized(NETWORK_LOCK){defaultNetwork=null;updateWifi(false);}
                        }
                    });
                    defaultNetworkCallbackRegistered=true;
                }catch(RuntimeException ignored){
                    // Fall back to a throttled query if callback registration is
                    // unavailable (for example, on a restricted process).
                }
            }
            // One initial snapshot preserves the old immediate behavior. After
            // this, API 24+ decisions use callback state only.
            queryWifi(manager);
            networkMonitorInitialized=true;
        }
    }

    private static ConnectivityManager connectivityManagerFor(Context context){
        ConnectivityManager manager=connectivityManager;
        if(manager!=null)return manager;
        try{
            manager=(ConnectivityManager)context.getSystemService(Context.CONNECTIVITY_SERVICE);
            connectivityManager=manager;
        }catch(RuntimeException ignored){}
        return manager;
    }

    private static void queryWifi(ConnectivityManager manager){
        if(manager==null){updateWifi(false);return;}
        try{
            if(Build.VERSION.SDK_INT>=23){
                Network network=manager.getActiveNetwork();
                NetworkCapabilities capabilities=network==null?null:manager.getNetworkCapabilities(network);
                defaultNetwork=network;
                updateWifi(capabilities);
                return;
            }
            NetworkInfo info=manager.getActiveNetworkInfo();
            boolean connected=info!=null&&info.isConnected()&&info.getType()==ConnectivityManager.TYPE_WIFI;
            defaultNetwork=null;
            updateWifi(connected,connected);
        }catch(RuntimeException ignored){updateWifi(false);}
    }

    private static void updateWifi(boolean connected){
        updateWifi(connected,connected);
    }

    private static void updateWifi(NetworkCapabilities capabilities){
        boolean hasWifi=capabilities!=null&&capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        updateWifi(hasWifi&&!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR),hasWifi);
    }

    private static void updateWifi(boolean connected,boolean hasWifiTransport){
        wifiConnected=connected;
        wifiTransportConnected=hasWifiTransport;
        activeWifiNetwork=connected?defaultNetwork:null;
        wifiCheckedAt=SystemClock.elapsedRealtime();
        wifiKnown=true;
    }

    static Network activeWifiNetwork(){return wifi()&&Build.VERSION.SDK_INT>=23?activeWifiNetwork:null;}
    static int configured(String key){
        Context c=Haiagaru.applicationContextForExtension();if(c==null)return IMAGE.equals(key)?3:2;
        SharedPreferences p=c.getSharedPreferences(WacchoiSearchOptions.PREFS,0);
        int value=p.getInt(key,IMAGE.equals(key)?3:2);
        if(IMAGE.equals(key)&&!p.contains(key)&&p.contains("urlImageFetchEnabled")&&!p.getBoolean("urlImageFetchEnabled",true))return 1;
        return value>=0&&value<=(IMAGE.equals(key)?3:2)?value:(IMAGE.equals(key)?3:2);
    }
    static boolean manualMediaOnly(){return FeatureSwitches.enabled(MediaCacheMaintenance.MANUAL_FETCH,false);}
    static boolean allowed(String key){if(manualMediaOnly())return false;int mode=configured(key);return mode==0||IMAGE.equals(key)&&mode==3||mode==2&&wifi();}
    static int videoConfigured(){Context c=Haiagaru.applicationContextForExtension();if(c==null)return 4;SharedPreferences p=c.getSharedPreferences(WacchoiSearchOptions.PREFS,0);return p.getInt("urlVideoFetchMode",p.getInt("mediaAutoFetchMode",2)==3?3:4);}
    static int gifConfigured(){Context c=Haiagaru.applicationContextForExtension();return c==null?6:c.getSharedPreferences(WacchoiSearchOptions.PREFS,0).getInt(GifAutoFetchPolicy.KEY,6);}
    static boolean manualVideoOnly(){if(manualMediaOnly())return true;int mode=videoConfigured();return (mode==4||mode==5)&&!wifi();}
    static int videoMode(int configured,boolean wifi){
        if(configured==WIFI_MEDIA_AND_THUMBNAIL)return wifi?1:3;
        if(configured==WIFI_MEDIA_ONLY)return wifi?2:3;
        return configured>=0&&configured<=3?configured:3;
    }
    static int gifMode(int configured,boolean wifi,boolean images){
        if(configured==6)return 2; // Native GIF attachment; no Haiagaru poster download.
        if(configured==WIFI_MEDIA_AND_THUMBNAIL)return wifi?0:3;
        if(configured==WIFI_MEDIA_ONLY)return wifi?2:3;
        return GifAutoFetchPolicy.mode(configured,images);
    }
    static long fileLimit(long existing) {
        Context c=Haiagaru.applicationContextForExtension();
        int mb=c==null?0:c.getSharedPreferences(WacchoiSearchOptions.PREFS,0).getInt("previewFileLimitMb",0);
        return mb<=0?existing:Math.min(existing,Math.min(1024,mb)*1024L*1024L);
    }
    private MobileMediaPolicy(){}
}
