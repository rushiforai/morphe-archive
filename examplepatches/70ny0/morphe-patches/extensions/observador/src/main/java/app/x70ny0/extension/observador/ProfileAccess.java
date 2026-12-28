package app.x70ny0.extension.observador;

import android.util.Log;
import java.io.IOException;
import java.util.Locale;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Answers the cashier SKU feature lookup with the local premium plan, so the subscription
 * state resolves to the full feature set without a server purchase.
 */
@SuppressWarnings("unused")
public final class ProfileAccess {
    private static final String SKU_PATH = "/api/public/app-sku-info/";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private ProfileAccess() {}

    private static String bodyFor(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        boolean standard = lower.contains("standard");
        boolean low = lower.contains("lowcost");
        boolean premium = !standard && !low;
        boolean removePub = premium;
        boolean lessPub = !low;
        boolean canComment = !low;
        boolean exclusiveNewsletters = !low;
        boolean exclusiveOpinion = !low;
        boolean exclusivePodcasts = !low;
        int maxOffer = premium ? 6 : (standard ? 3 : 0);
        String productId = premium ? "prod_QpSv4QV7stJDZy"
            : (standard ? "prod_PbTXudg61LQkAy" : "prod_QpSnDtSH8rXrzC");
        String sku = premium ? "android_premium_monthly"
            : (standard ? "android_standard_monthly" : "android_lowcost_monthly");
        return "{\"skuFeatures\":{\"canComment\":" + canComment
            + ",\"exclusiveArticles\":true"
            + ",\"exclusiveNewsletters\":" + exclusiveNewsletters
            + ",\"exclusiveOpinion\":" + exclusiveOpinion
            + ",\"exclusivePodcasts\":" + exclusivePodcasts
            + ",\"lessPub\":" + lessPub
            + ",\"maxOfferArticles\":" + maxOffer
            + ",\"removePub\":" + removePub
            + "},\"productId\":\"" + productId + "\",\"recurrence\":\"month\","
            + "\"currentPlanSku\":\"" + sku + "\"}";
    }

    public static OkHttpClient wrap(OkHttpClient client) {
        try {
            return client.newBuilder().addInterceptor(new ProfileInterceptor()).build();
        } catch (Throwable t) {
            Log.e("x70ny0", "profile wrap failed", t);
            return client;
        }
    }

    private static final class ProfileInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            try {
                Response saved = LocalSave.intercept(chain);
                if (saved != null) return saved;
                String url = String.valueOf(request.url());
                java.net.URI uri = new java.net.URI(url);
                String host = uri.getHost();
                String path = uri.getPath();
                if (host != null && host.equalsIgnoreCase("cashier.observador.pt")
                    && path != null && path.contains(SKU_PATH)) {
                    return new Response.Builder()
                        .request(request)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .header("Content-Type", "application/json; charset=utf-8")
                        .body(ResponseBody.create(bodyFor(url), JSON))
                        .build();
                }
            } catch (Throwable t) {
                Log.e("x70ny0", "profile sku check failed", t);
            }
            return chain.proceed(request);
        }
    }
}
