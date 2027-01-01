package dev.cliplink.extension.android;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;

import java.security.SecureRandom;

/**
 * Advertises the phone with mDNS (DNS-SD) as {@code _clink._tcp}.
 *
 * <p>The record holds only the protocol version and the phone device ID. It holds no device
 * name and no secret. The instance name is a random 8-character string, new for each start.
 * The desktop checks the pinned certificate fingerprint, so a fake record can only cause a
 * failed connection.
 */
final class ClinkNsdRegistrar {
    static final String SERVICE_TYPE = "_clink._tcp";
    private static final String NAME_ALPHABET = "abcdefghijklmnopqrstuvwxyz234567";

    interface StateListener {
        void onAdvertiseState(boolean advertised, String detail);
    }

    private final NsdManager nsd;
    private final SecureRandom random = new SecureRandom();
    private final StateListener stateListener;
    private NsdManager.RegistrationListener current;

    ClinkNsdRegistrar(Context context, StateListener stateListener) {
        this.nsd = context.getSystemService(NsdManager.class);
        this.stateListener = stateListener;
    }

    /** Registers the service. A previous registration is removed first. */
    synchronized void register(int port, String phoneDeviceId) {
        unregister();
        if (nsd == null || port <= 0) {
            report(false, "mDNS is not available");
            return;
        }
        NsdServiceInfo info = new NsdServiceInfo();
        info.setServiceName(randomInstanceName());
        info.setServiceType(SERVICE_TYPE);
        info.setPort(port);
        info.setAttribute("v", "1");
        info.setAttribute("id", phoneDeviceId);

        NsdManager.RegistrationListener listener = new NsdManager.RegistrationListener() {
            @Override
            public void onServiceRegistered(NsdServiceInfo serviceInfo) {
                synchronized (ClinkNsdRegistrar.this) {
                    if (current != this) {
                        return;
                    }
                }
                report(true, "advertised");
            }

            @Override
            public void onRegistrationFailed(NsdServiceInfo serviceInfo, int errorCode) {
                synchronized (ClinkNsdRegistrar.this) {
                    if (current != this) {
                        return;
                    }
                }
                report(false, "register failed: " + errorCode);
            }

            @Override
            public void onServiceUnregistered(NsdServiceInfo serviceInfo) {
                // Nothing to do.
            }

            @Override
            public void onUnregistrationFailed(NsdServiceInfo serviceInfo, int errorCode) {
                // Nothing to do. The system removes the record when the process ends.
            }
        };
        try {
            current = listener;
            nsd.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener);
        } catch (RuntimeException failure) {
            current = null;
            report(false, "register error: " + failure.getClass().getSimpleName());
        }
    }

    synchronized void unregister() {
        NsdManager.RegistrationListener listener = current;
        current = null;
        if (nsd != null && listener != null) {
            try {
                nsd.unregisterService(listener);
            } catch (RuntimeException ignored) {
                // The listener was not registered. Nothing to remove.
            }
        }
    }

    private String randomInstanceName() {
        StringBuilder name = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            name.append(NAME_ALPHABET.charAt(random.nextInt(NAME_ALPHABET.length())));
        }
        return name.toString();
    }

    private void report(boolean advertised, String detail) {
        if (stateListener != null) {
            stateListener.onAdvertiseState(advertised, detail);
        }
    }
}
