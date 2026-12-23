package app.template.extension.downloads;

public class DownloadPolicyTest {
    public static void main(String[] args) {
        for (String url : new String[] {
            "https://u:p@example.org/file.zip", "https://example.org/file.zip?q=1",
            "https://example.org/file.zip#secret", "https://example.org/../file.zip",
            "file:///tmp/file.zip", "content://example.org/file.zip", "blob:https://example.org",
            "https://127.0.0.1/file.zip", "http://localhost/file.zip",
            "https://example.org:9090/file.zip", "https://example.org/a%0d%0a.zip", null
        }) if (DownloadPolicy.origin(url) != null) throw new AssertionError(url);
        if (!"https://example.org".equals(DownloadPolicy.origin("https://EXAMPLE.ORG/file.zip"))
                || !"http://cdn.example.org".equals(DownloadPolicy.origin("http://cdn.example.org/a/b.pdf"))
                || DownloadPolicy.title("../unsafe") != null || DownloadPolicy.title("ok.pdf") == null
                || DownloadPolicy.supported("unrelated.app") || !DownloadPolicy.supported("com.dv.adm")
                || !DownloadPolicy.supported("idm.internet.download.manager")) throw new AssertionError();
        System.out.println("PASS download policy");
    }
}
