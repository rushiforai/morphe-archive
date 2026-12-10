package hoodles.morphe.extension.shared.requests;

import java.net.URL;

/**
 * Stub mínimo da classe Route para permitir compilação do módulo microg.
 * Implementações reais devem ser providas pelo módulo extensions/openprime/shared.
 */
public class Route {
    public enum Method {
        GET,
        POST,
        PUT,
        DELETE,
    }

    public final Method method;
    public final String path;

    public Route(Method method, String path) {
        this.method = method;
        this.path = path;
    }

    public URL toUrl(String baseUrl) {
        try {
            return new URL(baseUrl + path);
        } catch (Exception e) {
            return null;
        }
    }
}
