package hoodles.morphe.extension.shared.requests;

import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Stub mínimo da classe Requester para permitir compilação do módulo microg.
 * Implementações reais devem ser providas pelo módulo extensions/openprime/shared.
 */
public final class Requester {
    private Requester() {
    }

    public static HttpURLConnection getConnectionFromRoute(
            String baseUrl, Route route, String manufacturer) {
        try {
            URL url = route.toUrl(baseUrl);
            if (url == null) {
                return null;
            }
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(route.method.name());
            return connection;
        } catch (Exception e) {
            return null;
        }
    }
}
