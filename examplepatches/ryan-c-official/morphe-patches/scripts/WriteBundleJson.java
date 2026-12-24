/**
 * Writes patches-bundle.json in the shape Morphe Manager's ReleaseAsset parses.
 *
 * The manager reads this file from the repo root on `main` to learn which release of
 * the source to fetch, so it must stay valid JSON with exactly these keys.
 *
 * Usage: java -cp morphe-desktop-all.jar WriteBundleJson.java \
 *          <out.json> <download_url> <page_url> <version> <public_key> <created_at> <description>
 */
import java.nio.file.Files;
import java.nio.file.Path;

public class WriteBundleJson {
    public static void main(String[] args) throws Exception {
        if (args.length != 7) {
            System.err.println("usage: WriteBundleJson <out> <download_url> <page_url> <version> <public_key> <created_at> <description>");
            System.exit(2);
        }
        String out = args[0];
        String downloadUrl = args[1];
        String pageUrl = args[2];
        String version = args[3];
        String publicKey = args[4];
        String createdAt = args[5];
        String description = args[6];

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"created_at\": ").append(quote(createdAt)).append(",\n");
        json.append("  \"description\": ").append(quote(description)).append(",\n");
        json.append("  \"download_url\": ").append(quote(downloadUrl)).append(",\n");
        json.append("  \"signature_download_url\": \"\",\n");
        json.append("  \"version\": ").append(quote(version)).append(",\n");
        json.append("  \"page_url\": ").append(quote(pageUrl)).append(",\n");
        json.append("  \"public_key\": ").append(quote(publicKey)).append("\n");
        json.append("}\n");

        Files.writeString(Path.of(out), json.toString());
    }

    /** JSON string literal, escaped per RFC 8259. */
    private static String quote(String value) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }
}
