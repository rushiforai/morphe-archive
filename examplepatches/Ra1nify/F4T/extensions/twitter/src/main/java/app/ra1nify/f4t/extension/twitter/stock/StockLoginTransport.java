package app.ra1nify.f4t.extension.twitter.stock;

import app.ra1nify.f4t.extension.twitter.backend.HarpyLoginTransport;

/** Stock implementation of the logged-out OCF login transport facade. */
public final class StockLoginTransport implements HarpyLoginTransport.Impl {

    public StockLoginTransport() {
    }

    @Override
    public Object resolveCallFactory() {
        return StockLoginAuth.resolveCallFactory();
    }

    @Override
    public boolean seedHostGuestToken(Object callFactory, String guestToken) {
        return StockLoginAuth.seedHostGuestToken(callFactory, guestToken);
    }

    @Override
    public boolean clearHostGuestToken(Object callFactory) {
        return StockLoginAuth.clearHostGuestToken(callFactory);
    }

    @Override
    public void runBackground(Runnable task) {
        StockHttpJsonEngine.runBackground(task);
    }

    @Override
    public HarpyLoginTransport.HttpResult postLoginJson(Object callFactory, String url,
                                                        String jsonBody, String att,
                                                        String guestToken) {
        return convert(StockHttpJsonEngine.executeLoginJsonPost(
                callFactory, url, jsonBody, att, guestToken));
    }

    @Override
    public HarpyLoginTransport.HttpResult activateGuest(Object callFactory, String url) {
        return convert(StockHttpJsonEngine.executeLoginGuestActivate(callFactory, url));
    }

    @Override
    public String acquireHostAttestationToken(Object callFactory) {
        return StockLoginAuth.acquireHostAttestationToken(callFactory);
    }

    @Override
    public boolean ensureOAuth2BearerGrant(Object callFactory) {
        return StockLoginAuth.ensureOAuth2BearerGrant(callFactory);
    }

    @Override
    public void primeHardwareAttestation(Object callFactory) {
        StockLoginAuth.primeHardwareAttestation(callFactory);
    }

    private static HarpyLoginTransport.HttpResult convert(
            StockHttpJsonEngine.HttpJsonResult res) {
        if (res == null) {
            return new HarpyLoginTransport.HttpResult(0, false, null, "empty response", null);
        }
        return new HarpyLoginTransport.HttpResult(
                res.code, res.ok, res.json, res.error, res.att);
    }
}
