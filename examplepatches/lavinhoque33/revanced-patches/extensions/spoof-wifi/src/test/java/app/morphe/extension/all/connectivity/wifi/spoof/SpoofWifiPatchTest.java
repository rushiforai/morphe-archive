/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.all.connectivity.wifi.spoof;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.ConnectivityManager.NetworkCallback;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.Build;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowNetwork;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.shadows.ShadowNetworkInfo;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = {28, 29, 34})
@SuppressWarnings("deprecation")
public class SpoofWifiPatchTest {
    private ConnectivityManager manager;
    private Network ethernet;

    /** A device online over Ethernet, which the spoof presents as Wi-Fi, while Wi-Fi itself is disconnected. */
    @Before
    public void connectEthernet() {
        manager = (ConnectivityManager) RuntimeEnvironment.getApplication()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo ethernetInfo = info(ConnectivityManager.TYPE_ETHERNET, true);
        ethernet = ShadowNetwork.newInstance(ConnectivityManager.TYPE_ETHERNET);
        shadowOf(manager).addNetwork(ethernet, ethernetInfo);
        shadowOf(manager).setActiveNetworkInfo(ethernetInfo);
        shadowOf(manager).setNetworkCapabilities(
                ethernet, capabilities(NetworkCapabilities.TRANSPORT_ETHERNET, true));
    }

    @After
    public void restoreGenericPatch() {
        SpoofWifiPatch.spoofingEnabled = true;
        SpoofWifiPatch.inAppOptionContext = null;
        SpoofWifiPatch.CONNECTIVITY_MANAGER = null;
    }

    @Test
    public void switchOnPresentsMobileDataAsWifiInsteadOfTheUnconnectedWifiNetwork() {
        Network mobile = useMobileDataBesideUnconnectedWifi();
        NetworkCapabilities capabilities = manager.getNetworkCapabilities(mobile);
        useInAppOption(true);

        assertEquals(ConnectivityManager.TYPE_WIFI, SpoofWifiPatch.getActiveNetworkInfo(manager).getType());
        assertTrue(SpoofWifiPatch.isConnected(SpoofWifiPatch.getActiveNetworkInfo(manager)));
        assertEquals(ConnectivityManager.TYPE_WIFI, SpoofWifiPatch.getNetworkInfo(manager, mobile).getType());
        assertTrue(SpoofWifiPatch.hasTransport(capabilities, NetworkCapabilities.TRANSPORT_WIFI));
        assertTrue(SpoofWifiPatch.hasCapability(capabilities, NetworkCapabilities.NET_CAPABILITY_NOT_METERED));
        assertFalse(SpoofWifiPatch.isActiveNetworkMetered(manager));
        // The connection is not validated, and the option must not claim that it is.
        assertFalse(SpoofWifiPatch.hasCapability(capabilities, NetworkCapabilities.NET_CAPABILITY_VALIDATED));
    }

    @Test
    public void switchOnLeavesNetworksOtherThanTheCurrentConnectionAlone() {
        useMobileDataBesideUnconnectedWifi();
        Network idle = ShadowNetwork.newInstance(ConnectivityManager.TYPE_MOBILE_MMS);
        NetworkCapabilities idleCapabilities = capabilities(NetworkCapabilities.TRANSPORT_CELLULAR, false);
        shadowOf(manager).addNetwork(idle, info(ConnectivityManager.TYPE_MOBILE_MMS, false));
        shadowOf(manager).setNetworkCapabilities(idle, idleCapabilities);
        useInAppOption(true);

        assertEquals(ConnectivityManager.TYPE_MOBILE_MMS, SpoofWifiPatch.getNetworkInfo(manager, idle).getType());
        assertFalse(SpoofWifiPatch.hasTransport(idleCapabilities, NetworkCapabilities.TRANSPORT_WIFI));
        assertFalse(SpoofWifiPatch.hasCapability(idleCapabilities, NetworkCapabilities.NET_CAPABILITY_NOT_METERED));
    }

    @Test
    public void switchOffLeavesMobileDataAndWifiRequestsAlone() {
        Network mobile = useMobileDataBesideUnconnectedWifi();
        NetworkCapabilities capabilities = manager.getNetworkCapabilities(mobile);
        useInAppOption(false);

        assertEquals(ConnectivityManager.TYPE_MOBILE, SpoofWifiPatch.getActiveNetworkInfo(manager).getType());
        assertFalse(SpoofWifiPatch.isConnected(disconnectedWifi()));
        assertFalse(SpoofWifiPatch.hasTransport(capabilities, NetworkCapabilities.TRANSPORT_WIFI));
        assertFalse(SpoofWifiPatch.hasCapability(capabilities, NetworkCapabilities.NET_CAPABILITY_NOT_METERED));
        assertFalse(satisfies(SpoofWifiPatch.build(wifiInternetRequest()), capabilities));
    }

    /** The system answers the request, so it also reports a connection that appears after an offline start. */
    @Test
    public void switchOnLetsTheCurrentConnectionSatisfyWifiRequests() {
        useInAppOption(true);
        NetworkRequest request = SpoofWifiPatch.build(wifiInternetRequest());

        assertTrue(satisfies(request, manager.getNetworkCapabilities(ethernet)));
        assertTrue(satisfies(request, capabilities(NetworkCapabilities.TRANSPORT_CELLULAR, true)));
        assertTrue(satisfies(request, capabilities(NetworkCapabilities.TRANSPORT_WIFI, true)));
        assertFalse(satisfies(request, capabilities(NetworkCapabilities.TRANSPORT_CELLULAR, false)));
    }

    @Test
    public void switchOnKeepsTheOtherRequirementsOfARequest() {
        useInAppOption(true);
        NetworkCapabilities metered = capabilities(NetworkCapabilities.TRANSPORT_CELLULAR, true);
        NetworkRequest.Builder unmetered = wifiInternetRequest()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
        // Casting asks for the local Wi-Fi network, not for internet access.
        NetworkRequest.Builder local = new NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI);
        NetworkRequest.Builder particularNetwork = wifiInternetRequest().setNetworkSpecifier("network");

        assertFalse(satisfies(SpoofWifiPatch.build(unmetered), metered));
        assertFalse(satisfies(SpoofWifiPatch.build(local), metered));
        assertEquals(particularNetwork.build(), SpoofWifiPatch.build(particularNetwork));
    }

    @Test
    public void switchOnRegistrationHearsOfMobileDataUntilUnregistered() {
        Network mobile = useMobileDataBesideUnconnectedWifi();
        useInAppOption(true);

        assertEquals(List.of("available " + mobile, "lost " + mobile), eventsOfAWifiRegistration(mobile));
    }

    @Test
    public void switchOffRegistrationHearsNothingOfMobileData() {
        Network mobile = useMobileDataBesideUnconnectedWifi();
        useInAppOption(false);

        assertEquals(List.of(), eventsOfAWifiRegistration(mobile));
    }

    /**
     * Registers as the app does, then lets mobile data come and go, then unregisters and lets it come again.
     * Robolectric does not match requests, so the platform's matcher decides whether the system would call back.
     */
    private List<String> eventsOfAWifiRegistration(Network mobile) {
        List<String> events = new ArrayList<>();
        NetworkCallback callback = new NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                events.add("available " + network);
            }

            @Override
            public void onLost(Network network) {
                events.add("lost " + network);
            }
        };
        NetworkRequest request = SpoofWifiPatch.build(wifiInternetRequest());
        boolean matches = satisfies(request, manager.getNetworkCapabilities(mobile));

        manager.registerNetworkCallback(request, callback);
        shadowOf(manager).setNetworkCallbacksEnabled(true);
        if (matches) {
            shadowOf(manager).setDefaultNetworkActive(true);
            shadowOf(manager).setDefaultNetworkActive(false);
        }
        manager.unregisterNetworkCallback(callback);
        shadowOf(manager).setDefaultNetworkActive(true);

        return events;
    }

    private static boolean satisfies(NetworkRequest request, NetworkCapabilities network) {
        // NetworkRequest.canBeSatisfiedBy is only public on Android 11+, so call the matcher behind it.
        NetworkCapabilities requested = ReflectionHelpers.getField(request, "networkCapabilities");
        return ReflectionHelpers.callInstanceMethod(requested, "satisfiedByNetworkCapabilities",
                ReflectionHelpers.ClassParameter.from(NetworkCapabilities.class, network));
    }

    @Test
    public void switchOnKeepsADeviceWithoutConnectionOffline() {
        useInAppOption(true);
        shadowOf(manager).setActiveNetworkInfo(null);

        assertFalse(SpoofWifiPatch.isConnected(disconnectedWifi()));
        assertSame(null, SpoofWifiPatch.getActiveNetworkInfo(manager));
    }

    @Test
    public void genericPatchStillSpoofsWithoutAConnection() {
        shadowOf(manager).setActiveNetworkInfo(null);

        assertTrue(SpoofWifiPatch.isConnected(disconnectedWifi()));
        assertFalse(SpoofWifiPatch.isActiveNetworkMetered(manager));
    }

    private Network useMobileDataBesideUnconnectedWifi() {
        Network wifi = ShadowNetwork.newInstance(ConnectivityManager.TYPE_WIFI);
        shadowOf(manager).addNetwork(wifi, disconnectedWifi());
        shadowOf(manager).setNetworkCapabilities(wifi, capabilities(NetworkCapabilities.TRANSPORT_WIFI, false));

        Network mobile = ShadowNetwork.newInstance(ConnectivityManager.TYPE_MOBILE);
        NetworkInfo mobileInfo = info(ConnectivityManager.TYPE_MOBILE, true);
        shadowOf(manager).addNetwork(mobile, mobileInfo);
        shadowOf(manager).setNetworkCapabilities(mobile, capabilities(NetworkCapabilities.TRANSPORT_CELLULAR, true));
        shadowOf(manager).setActiveNetworkInfo(mobileInfo);
        return mobile;
    }

    // Hidden NetworkCapabilities.NET_CAPABILITY_NOT_VCN_MANAGED, which real networks report and requests require.
    private static final int NOT_VCN_MANAGED = 28;

    private static NetworkCapabilities capabilities(int transport, boolean internet) {
        NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        ShadowNetworkCapabilities shadow = Shadow.extract(capabilities);
        shadow.addTransportType(transport);
        if (internet) {
            shadow.addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            shadow.addCapability(NOT_VCN_MANAGED);
        }
        return capabilities;
    }

    private static void useInAppOption(boolean enabled) {
        SpoofWifiPatch.spoofingEnabled = enabled;
        SpoofWifiPatch.inAppOptionContext = RuntimeEnvironment.getApplication();
    }

    private static NetworkRequest.Builder wifiInternetRequest() {
        return new NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private static NetworkInfo disconnectedWifi() {
        return info(ConnectivityManager.TYPE_WIFI, false);
    }

    private static NetworkInfo info(int type, boolean connected) {
        return ShadowNetworkInfo.newInstance(
                connected ? NetworkInfo.DetailedState.CONNECTED : NetworkInfo.DetailedState.DISCONNECTED,
                type, 0, true,
                connected ? NetworkInfo.State.CONNECTED : NetworkInfo.State.DISCONNECTED);
    }
}
