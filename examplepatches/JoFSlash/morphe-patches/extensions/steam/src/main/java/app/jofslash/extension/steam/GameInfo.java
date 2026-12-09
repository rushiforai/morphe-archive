package app.jofslash.extension.steam;

import android.util.Log;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Looks games up on other sites. The store's content security policy doesn't let its pages do that, so the
 * app does it, without Steam's cookies: the other site gets the app id and nothing about the account.
 */
@SuppressWarnings("unused")
public final class GameInfo {
    private static final String PRICE_API = "https://api.isthereanydeal.com";
    private static final int MAX_BYTES = 256 * 1024;

    private static final ExecutorService THREADS = Executors.newFixedThreadPool(2);
    private static final Map<String, String[][]> FOUND = new ConcurrentHashMap<>();

    private interface Lookup {
        String[][] get() throws Exception;
    }

    private GameInfo() {
    }

    public static void protonRating(WebView view, String url) {
        String id = gameId(url);
        if (id == null) return;
        show(view, id, "proton", "ProtonDB", () -> {
            String link = "https://www.protondb.com/app/" + id;
            try {
                JSONObject game = new JSONObject(
                        request("https://www.protondb.com/api/v1/reports/summaries/" + id + ".json", null));
                String tier = game.getString("tier");
                return new String[][]{{tier.substring(0, 1).toUpperCase(Locale.ROOT) + tier.substring(1)
                        + " (" + game.optInt("total") + " reports)", link, color(tier)}};
            } catch (FileNotFoundException e) {
                return new String[][]{{"No reports", link}};
            }
        });
    }

    public static void lowestPrice(WebView view, String url) {
        String id = gameId(url);
        if (id == null || priceKey().isEmpty()) return;
        show(view, id, "price", "Lowest price", () -> {
            JSONObject found = new JSONObject(
                    request(PRICE_API + "/games/lookup/v1?key=" + priceKey() + "&appid=" + id, null));
            if (!found.optBoolean("found")) return null;
            JSONObject game = found.getJSONObject("game");
            JSONArray prices = new JSONArray(request(
                    PRICE_API + "/games/historylow/v1?key=" + priceKey() + "&country=" + priceCountry(),
                    new JSONArray().put(game.getString("id")).toString()));
            JSONObject low = prices.length() == 0 ? null : prices.getJSONObject(0).optJSONObject("low");
            if (low == null) return null;
            JSONObject price = low.getJSONObject("price");
            String date = low.optString("timestamp");
            return new String[][]{{price.getString("amount") + " " + price.getString("currency")
                    + " (" + low.getJSONObject("shop").getString("name")
                    + (date.length() >= 10 ? ", " + date.substring(0, 10) : "") + ")",
                    "https://isthereanydeal.com/game/" + game.optString("slug") + "/info/"}};
        });
    }

    // The Lowest price patch replaces these strings.
    // Methods and not constants, which the compiler would merge into other strings.
    private static String priceKey() {
        return "JOFSLASH_STEAM_PRICE_KEY";
    }

    private static String priceCountry() {
        return "JOFSLASH_STEAM_PRICE_COUNTRY";
    }

    private static String gameId(String url) {
        try {
            return Pages.gameId(url);
        } catch (Throwable t) {
            Pages.error("Game info", t);
            return null;
        }
    }

    private static void show(WebView view, String id, String row, String label, Lookup lookup) {
        String key = row + id;
        String[][] known = FOUND.get(key);
        if (known != null) {
            Pages.row(view, id, row, label, known);
            return;
        }
        THREADS.execute(() -> {
            try {
                String[][] found = lookup.get();
                if (found == null) return;
                FOUND.put(key, found);
                view.post(() -> {
                    try {
                        // The page may be another one by now.
                        if (id.equals(Pages.gameId(view.getUrl()))) Pages.row(view, id, row, label, found);
                    } catch (Throwable t) {
                        Pages.error(label, t);
                    }
                });
            } catch (Throwable t) {
                // Only the kind of error: its message can hold the address, with the API key in it.
                Log.w(Pages.TAG, label + ": " + t.getClass().getSimpleName());
            }
        });
    }

    private static String color(String tier) {
        switch (tier) {
            case "platinum": case "native": return "#b4c7dc";
            case "gold": return "#cfb53b";
            case "silver": return "#a6a6a6";
            case "bronze": return "#cd7f32";
            case "borked": return "#ff5c5c";
            default: return "#67c1f5";
        }
    }

    private static String request(String address, String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)");
            connection.setRequestProperty("Accept", "application/json");
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            }
            int code = connection.getResponseCode();
            if (code == 404) throw new FileNotFoundException();
            if (code != 200) throw new IOException("HTTP " + code);
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) != -1; ) {
                    out.write(buffer, 0, n);
                    if (out.size() > MAX_BYTES) throw new IOException("Too long");
                }
                return out.toString("UTF-8");
            }
        } finally {
            connection.disconnect();
        }
    }
}
