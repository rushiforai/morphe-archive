package app.dabrogost.extension.twitch.proxy;

import java.net.ProxySelector;
import java.util.List;

/**
 * Installs split-tunnel proxy routing, application/network GQL interceptors, and connection-pool
 * tracking onto every OkHttpClient built by Twitch, React Native, and Amazon IVS PlayerCore.
 */
public final class OkHttpHooks {
    private OkHttpHooks() {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static ProxySelector installOnBuilder(
            ProxySelector existingSelector,
            List interceptors,
            List networkInterceptors,
            Object connectionPoolWrapper
    ) {
        Object realPool = OkHttpBridge.unwrapRealConnectionPool(connectionPoolWrapper);
        if (realPool != null) {
            ProxyConfig.registerConnectionPool(realPool);
        }

        if (interceptors != null) {
            interceptors.remove(MorpheGqlAppInterceptor.INSTANCE);
            interceptors.add(MorpheGqlAppInterceptor.INSTANCE);
        }

        if (networkInterceptors != null) {
            networkInterceptors.remove(MorpheAuthStripNetworkInterceptor.INSTANCE);
            networkInterceptors.add(MorpheAuthStripNetworkInterceptor.INSTANCE);
        }

        return SplitTunnelProxySelector.wrap(existingSelector);
    }
}
