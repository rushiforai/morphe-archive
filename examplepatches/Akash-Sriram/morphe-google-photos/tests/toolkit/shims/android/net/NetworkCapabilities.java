package android.net;

public class NetworkCapabilities {
    public static final int NET_CAPABILITY_INTERNET = 12;

    private final boolean internet;

    public NetworkCapabilities(boolean internet) {
        this.internet = internet;
    }

    public boolean hasCapability(int capability) {
        return capability == NET_CAPABILITY_INTERNET && internet;
    }
}
