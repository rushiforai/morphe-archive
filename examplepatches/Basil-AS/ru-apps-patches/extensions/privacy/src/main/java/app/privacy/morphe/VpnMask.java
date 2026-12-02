package app.privacy.morphe;

import android.net.NetworkCapabilities;
import java.util.Locale;
import java.util.Map;

/**
 * Filters two explicit Android VPN status queries without changing network
 * configuration. Invoke the original method first to preserve null-receiver and
 * platform exception behavior. Every unrelated argument retains its actual result.
 */
public final class VpnMask {
    private VpnMask() {
    }

    public static boolean hasTransport(NetworkCapabilities capabilities, int transport) {
        boolean actual = capabilities.hasTransport(transport);
        return transport == NetworkCapabilities.TRANSPORT_VPN ? false : actual;
    }

    public static boolean hasCapability(NetworkCapabilities capabilities, int capability) {
        boolean actual = capabilities.hasCapability(capability);
        return capability == NetworkCapabilities.NET_CAPABILITY_NOT_VPN ? true : actual;
    }

    /**
     * Only the value of an exact VPN flag key is filtered, and only when its runtime
     * type is Boolean. Schema metadata, strings, numbers, nulls and arbitrary objects
     * retain their value and identity. The real map controls its return value and
     * exception behavior; no writes to another key or to the original source occur.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Object putVpnFlag(Map map, Object key, Object value) {
        return map.put(key, isVpnTelemetryKey(key) && value instanceof Boolean
                ? Boolean.FALSE : value);
    }

    private static boolean isVpnTelemetryKey(Object key) {
        if (!(key instanceof String)) {
            return false;
        }
        switch (((String) key).toLowerCase(Locale.ROOT)) {
            case "vpn":
            case "is_vpn":
            case "is_vpn_on":
            case "isvpnconnected":
            case "vpn_enabled":
            case "vpn_connected":
            case "setvpn":
            case "isvpnon":
            case "isvpn":
            case "has_vpn":
            case "hasvpn":
            case "vpnconnected":
            case "isvpnenabled":
            case "is_vpn_enabled":
            case "is_system_vpn_detected":
            case "is_default_network_vpn":
            case "vpn_active":
            case "network_check_vpn_detected":
            case "vpn_status":
            case "vpnstate":
            case "vpnconnectionstate":
                return true;
            default:
                return false;
        }
    }
}
