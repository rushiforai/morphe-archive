package app.prism.integration.twitter.api;

import java.net.URI;
import java.util.UUID;

/** Credentials returned by pairing, bound to the Prism origin that issued them. */
public final class PrismConnection {
    public static final String DEFAULT_NAME = "Prism for NewX";
    private final String name;
    private final URI origin;
    private final UUID connectionId;
    private final String token;

    private PrismConnection(URI origin, UUID connectionId, String token, String name) {
        this.name = name;
        this.origin = origin;
        this.connectionId = connectionId;
        this.token = token;
    }

    static PrismConnection verified(URI origin, String id, String token) {
        UUID connectionId = UUID.fromString(id);
        if (!connectionId.toString().equals(id) || !PrismHttp.validToken(token)
                || !token.startsWith("prismext." + id + ".")) {
            throw new IllegalArgumentException("The Prism token and connection ID do not match.");
        }
        return new PrismConnection(origin, connectionId, token, DEFAULT_NAME);
    }

    public static String normalizeName(String value) {
        return value.replaceAll("[\\p{Cc}\\p{Cf}\\p{Z}]+", " ").trim();
    }

    public static boolean validName(String name) {
        return !name.isEmpty() && name.codePointCount(0, name.length()) <= 60;
    }

    PrismConnection withName(String value) {
        String normalized = normalizeName(value);
        if (!validName(normalized)) throw new IllegalArgumentException("Invalid Prism device name.");
        return new PrismConnection(origin, connectionId, token, normalized);
    }

    public String name() {
        return name;
    }

    public URI origin() {
        return origin;
    }

    public UUID connectionId() {
        return connectionId;
    }

    public String token() {
        return token;
    }
}
