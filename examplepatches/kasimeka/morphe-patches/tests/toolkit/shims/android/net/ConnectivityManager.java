package android.net;

public class ConnectivityManager {
    public static volatile boolean mockConnected = true;
    public static volatile boolean mockMetered = false;

    public Network getActiveNetwork() {
        return mockConnected ? new Network() : null;
    }

    public NetworkCapabilities getNetworkCapabilities(Network network) {
        return network != null ? new NetworkCapabilities(mockConnected) : null;
    }

    public NetworkInfo getActiveNetworkInfo() {
        return new NetworkInfo(mockConnected);
    }

    public boolean isActiveNetworkMetered() {
        return mockMetered;
    }
}
