package android.net;

public class ConnectivityManager {
    public volatile boolean connected = true;
    public volatile boolean metered;

    public Network getActiveNetwork() {
        return connected ? new Network() : null;
    }

    public boolean isActiveNetworkMetered() {
        return metered;
    }
}
