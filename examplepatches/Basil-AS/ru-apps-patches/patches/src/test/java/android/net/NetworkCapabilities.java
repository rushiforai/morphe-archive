package android.net;

import java.util.HashMap;
import java.util.Map;

/**
 * Owned JVM test double for the two platform methods used by VpnMask. This source
 * belongs only to patches' test source set and must never be merged into an APK.
 * It tests delegation and policy semantics, not an Android framework implementation.
 */
public final class NetworkCapabilities {
    public static final int TRANSPORT_VPN = 4;
    public static final int NET_CAPABILITY_NOT_VPN = 15;

    public final Map<Integer, Boolean> transports = new HashMap<>();
    public final Map<Integer, Boolean> capabilities = new HashMap<>();
    public int transportCalls;
    public int capabilityCalls;
    public int lastTransport;
    public int lastCapability;
    public RuntimeException transportFailure;
    public RuntimeException capabilityFailure;

    public boolean hasTransport(int transport) {
        transportCalls++;
        lastTransport = transport;
        if (transportFailure != null) {
            throw transportFailure;
        }
        return transports.getOrDefault(transport, false);
    }

    public boolean hasCapability(int capability) {
        capabilityCalls++;
        lastCapability = capability;
        if (capabilityFailure != null) {
            throw capabilityFailure;
        }
        return capabilities.getOrDefault(capability, false);
    }
}
