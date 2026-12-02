package app.privacy.morphe;

import android.net.NetworkCapabilities;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VpnMaskTest {
    private static final String[] VPN_KEYS = {
            "vpn", "is_vpn", "is_vpn_on", "isvpnconnected", "vpn_enabled", "vpn_connected",
            "setvpn", "isvpnon", "isvpn", "has_vpn", "hasvpn", "vpnconnected", "isvpnenabled",
            "is_vpn_enabled", "is_system_vpn_detected", "is_default_network_vpn", "vpn_active",
            "network_check_vpn_detected", "vpn_status", "vpnstate", "vpnconnectionstate"
    };

    @Test
    void masksVpnTransportForEitherActualValueAndDelegatesOnce() {
        for (boolean actual : new boolean[]{false, true}) {
            NetworkCapabilities network = new NetworkCapabilities();
            network.transports.put(4, actual);
            assertFalse(VpnMask.hasTransport(network, 4));
            assertEquals(1, network.transportCalls);
            assertEquals(4, network.lastTransport);
            assertEquals(0, network.capabilityCalls);
        }
    }

    @Test
    void preservesEveryOtherTransportIncludingUnknownRuntimeArguments() {
        for (int transport = -1; transport <= 64; transport++) {
            if (transport == 4) continue;
            for (boolean actual : new boolean[]{false, true}) {
                NetworkCapabilities network = new NetworkCapabilities();
                network.transports.put(transport, actual);
                assertEquals(actual, VpnMask.hasTransport(network, transport),
                        "Unrelated transport changed: " + transport);
                assertEquals(1, network.transportCalls);
                assertEquals(transport, network.lastTransport);
            }
        }
    }

    @Test
    void reportsNotVpnForEitherActualValueAndDelegatesOnce() {
        for (boolean actual : new boolean[]{false, true}) {
            NetworkCapabilities network = new NetworkCapabilities();
            network.capabilities.put(15, actual);
            assertTrue(VpnMask.hasCapability(network, 15));
            assertEquals(1, network.capabilityCalls);
            assertEquals(15, network.lastCapability);
            assertEquals(0, network.transportCalls);
        }
    }

    @Test
    void preservesInternetValidatedAndOtherCapabilities() {
        for (int capability = -1; capability <= 64; capability++) {
            if (capability == 15) continue;
            for (boolean actual : new boolean[]{false, true}) {
                NetworkCapabilities network = new NetworkCapabilities();
                network.capabilities.put(capability, actual);
                assertEquals(actual, VpnMask.hasCapability(network, capability),
                        "Unrelated capability changed: " + capability);
                assertEquals(1, network.capabilityCalls);
                assertEquals(capability, network.lastCapability);
            }
        }
    }

    @Test
    void preservesNullReceiverFailureForVpnAndOrdinaryQueries() {
        assertThrows(NullPointerException.class, () -> VpnMask.hasTransport(null, 4));
        assertThrows(NullPointerException.class, () -> VpnMask.hasTransport(null, 1));
        assertThrows(NullPointerException.class, () -> VpnMask.hasCapability(null, 15));
        assertThrows(NullPointerException.class, () -> VpnMask.hasCapability(null, 12));
    }

    @Test
    void propagatesOriginalExceptionsWithoutReplacingThem() {
        NetworkCapabilities network = new NetworkCapabilities();
        IllegalArgumentException transportFailure = new IllegalArgumentException("transport");
        IllegalStateException capabilityFailure = new IllegalStateException("capability");
        network.transportFailure = transportFailure;
        network.capabilityFailure = capabilityFailure;
        for (int argument : new int[]{4, 1, -1}) {
            assertSame(transportFailure, assertThrows(IllegalArgumentException.class,
                    () -> VpnMask.hasTransport(network, argument)));
        }
        for (int argument : new int[]{15, 12, -1}) {
            assertSame(capabilityFailure, assertThrows(IllegalStateException.class,
                    () -> VpnMask.hasCapability(network, argument)));
        }
        assertEquals(3, network.transportCalls);
        assertEquals(3, network.capabilityCalls);
    }

    @Test
    void doesNotMutateOrCacheNetworkState() {
        NetworkCapabilities network = new NetworkCapabilities();
        network.transports.put(4, true);
        network.capabilities.put(15, false);
        assertFalse(VpnMask.hasTransport(network, 4));
        assertTrue(VpnMask.hasCapability(network, 15));
        assertTrue(network.transports.get(4));
        assertFalse(network.capabilities.get(15));

        assertFalse(VpnMask.hasTransport(network, 1));
        network.transports.put(1, true);
        assertTrue(VpnMask.hasTransport(network, 1));
        assertFalse(VpnMask.hasCapability(network, 12));
        network.capabilities.put(12, true);
        assertTrue(VpnMask.hasCapability(network, 12));
        assertEquals(3, network.transportCalls);
        assertEquals(3, network.capabilityCalls);
    }

    @Test
    void masksOnlyBooleanValuesOfExactVpnFlagKeys() {
        for (String key : VPN_KEYS) {
            for (String spelling : new String[]{key, key.toUpperCase(Locale.ROOT)}) {
                for (boolean value : new boolean[]{true, false}) {
                    Map<Object, Object> map = new HashMap<>();
                    VpnMask.putVpnFlag(map, spelling, value);
                    assertEquals(Collections.singletonMap(spelling, false), map);
                }
            }
        }
    }

    @Test
    void preservesStringsNumbersNullAndSchemaObjectsAtVpnKeys() {
        Object schemaColumn = new Object();
        Object[] values = {null, "true", "false", "VPN", 1, 0, schemaColumn};
        for (String key : VPN_KEYS) {
            for (Object value : values) {
                Map<Object, Object> map = new HashMap<>();
                VpnMask.putVpnFlag(map, key, value);
                assertTrue(map.containsKey(key));
                assertSame(value, map.get(key));
                assertEquals(1, map.size());
            }
        }
    }

    @Test
    void preservesUnrelatedAndNonStringKeys() {
        for (Object key : new Object[]{null, "", "vpn2", "my_vpn", " vpn", "VPN ",
                "is_wifi", "İSVPN", new StringBuilder("vpn"), 4, new Object()}) {
            Map<Object, Object> map = new HashMap<>();
            VpnMask.putVpnFlag(map, key, Boolean.TRUE);
            assertSame(Boolean.TRUE, map.get(key));
            assertEquals(1, map.size());
        }
    }

    @Test
    void preservesMapPutPreviousValueAndOtherEntries() {
        Map<Object, Object> map = new HashMap<>();
        Object previous = new Object();
        map.put("vpn", previous);
        map.put("wifi", true);
        assertSame(previous, VpnMask.putVpnFlag(map, "vpn", true));
        assertEquals(false, map.get("vpn"));
        assertEquals(true, map.get("wifi"));
        assertEquals(2, map.size());
        assertSame(null, VpnMask.putVpnFlag(map, "is_vpn", true));
    }

    @Test
    void preservesNullAndReadOnlyMapFailures() {
        assertThrows(NullPointerException.class, () -> VpnMask.putVpnFlag(null, "vpn", true));
        assertThrows(NullPointerException.class, () -> VpnMask.putVpnFlag(null, "other", null));
        Map<Object, Object> readOnly = Collections.unmodifiableMap(new HashMap<>());
        assertThrows(UnsupportedOperationException.class,
                () -> VpnMask.putVpnFlag(readOnly, "vpn", true));
        assertThrows(UnsupportedOperationException.class,
                () -> VpnMask.putVpnFlag(readOnly, "other", true));
        assertTrue(readOnly.isEmpty());
    }

    @Test
    void delegatesOneWriteWithTheOriginalKeyAndPreservesCustomFailure() {
        class ObservedMap extends HashMap<Object, Object> {
            int calls;
            Object observedKey;
            RuntimeException failure;

            @Override
            public Object put(Object key, Object value) {
                calls++;
                observedKey = key;
                if (failure != null) throw failure;
                return super.put(key, value);
            }
        }
        ObservedMap map = new ObservedMap();
        String key = new String("vpn");
        VpnMask.putVpnFlag(map, key, true);
        assertEquals(1, map.calls);
        assertSame(key, map.observedKey);
        assertSame(Boolean.FALSE, map.get(key));
        IllegalStateException failure = new IllegalStateException("write failed");
        map.failure = failure;
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> VpnMask.putVpnFlag(map, key, true)));
        assertEquals(2, map.calls);
    }
}
