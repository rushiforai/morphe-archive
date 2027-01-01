package app.voidhack.extension.applemusic.recommendations;

import app.voidhack.extension.applemusic.shared.PublicCatalogHttp;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.HttpURLConnection;

final class RecommendationHttp {
    private final PublicCatalogHttp client;

    RecommendationHttp(String discogsToken) {
        client = new PublicCatalogHttp(discogsToken);
    }

    void configure(HttpURLConnection connection) throws IOException, InterruptedException {
        client.configure(connection);
    }

    JSONObject get(String address) throws IOException, JSONException, InterruptedException {
        return client.get(address);
    }
}
