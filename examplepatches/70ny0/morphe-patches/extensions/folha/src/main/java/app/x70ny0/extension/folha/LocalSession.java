package app.x70ny0.extension.folha;

import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;

/** Seeds a local subscribed session in the app's session store. */
@SuppressWarnings("unused")
public final class LocalSession {
    private static final String MY_FOLHA_HTML =
        "<!doctype html><html lang=\"pt-BR\"><head><meta charset=\"utf-8\">" +
        "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">" +
        "<title>Minha Folha</title><style>" +
        "body{margin:0;background:#f4f6f8;color:#222;font-family:-apple-system,Roboto,sans-serif}" +
        ".wrap{padding:24px 20px 40px}h1{font-size:26px;margin:0 0 6px}" +
        ".sub{color:#666;margin-bottom:20px}" +
        ".card{background:#fff;border-radius:12px;padding:20px;" +
        "box-shadow:0 1px 4px rgba(0,0,0,.08);margin-bottom:16px}" +
        ".name{font-size:22px;font-weight:700;margin-bottom:4px}" +
        ".plan{display:inline-block;background:#e8f4ea;color:#176b2c;border-radius:999px;" +
        "padding:5px 12px;font-size:13px;font-weight:700}" +
        ".row{padding:14px 0;border-top:1px solid #eee;font-size:15px}" +
        ".row:first-of-type{border-top:0}.label{color:#666;font-size:13px;margin-bottom:2px}" +
        ".value{font-weight:600}.note{color:#555;font-size:14px;line-height:1.45}" +
        "</style></head><body><div class=\"wrap\">" +
        "<h1>Minha Folha</h1><div class=\"sub\">Sua conta no aplicativo</div>" +
        "<div class=\"card\"><div class=\"name\">Leitor</div>" +
        "<div style=\"color:#666;font-size:14px;margin-bottom:12px\">leitor@local</div>" +
        "<div class=\"plan\">Assinante Folha</div></div>" +
        "<div class=\"card\"><div class=\"row\"><div class=\"label\">Plano</div>" +
        "<div class=\"value\">Digital Ilimitado</div></div>" +
        "<div class=\"row\"><div class=\"label\">Situação</div>" +
        "<div class=\"value\">Ativa</div></div>" +
        "<div class=\"row\"><div class=\"label\">Benefícios</div>" +
        "<div class=\"value\">Notícias, colunas e edição digital</div></div></div>" +
        "<div class=\"card\"><div class=\"note\">Este perfil é local do dispositivo. " +
        "O acesso às notícias e à edição digital está ativo sem login.</div></div>" +
        "</div></body></html>";

    private LocalSession() {}

    private static String pageUrl(String html) {
        String encoded = Base64.encodeToString(
            html.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        return "data:text/html;charset=utf-8;base64," + encoded;
    }

    public static String myFolhaUrl() {
        return pageUrl(MY_FOLHA_HTML);
    }

    private static String localAccountUrl(String title, String note) {
        return pageUrl(MY_FOLHA_HTML
            .replace("<h1>Minha Folha</h1>", "<h1>" + title + "</h1>")
            .replace("Este perfil é local do dispositivo. " +
                "O acesso às notícias e à edição digital está ativo sem login.", note));
    }

    /** Routes Minha Folha website links to local account pages for the local profile. */
    public static String fixUrl(String url) {
        if (url == null) return null;
        try {
            android.net.Uri uri = android.net.Uri.parse(url);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host != null && host.equalsIgnoreCase("minhafolha.folha.uol.com.br")) {
                if (path != null && path.startsWith("/artigos")) {
                    return localAccountUrl("Artigos Salvos",
                        "Os artigos salvos ficam disponíveis na sua conta local.");
                }
                if (path != null && path.startsWith("/newsletters")) {
                    return localAccountUrl("Newsletters",
                        "As newsletters da sua assinatura ficam disponíveis na sua conta local.");
                }
                if (path != null && path.startsWith("/playlist")) {
                    return localAccountUrl("Minha Playlist",
                        "A sua playlist fica disponível na sua conta local.");
                }
                return myFolhaUrl();
            }
        } catch (Throwable ignored) {}
        return url;
    }

    private static HashMap<String, Object> localSession() {
        HashMap<String, Object> session = new HashMap<>();
        session.put("user_id", "local");
        session.put("first_name", "Leitor");
        session.put("last_name", "");
        session.put("fullname", "Leitor");
        session.put("full_name", "Leitor");
        session.put("display_name", "Leitor");
        session.put("email", "");
        session.put("subscriber", "yes");
        session.put("logged", "yes");
        session.put("corporate", "no");
        session.put("origin", "local");
        session.put("subscription_code", "local");
        session.put("authorization_code", "local");
        session.put("profile_image", null);
        session.put("alerts", new ArrayList<>());
        ArrayList<String> entitlements = new ArrayList<>();
        entitlements.add("folha-impresso");
        entitlements.add("folha-mais");
        session.put("entitlements", entitlements);
        return session;
    }

    private static void seed() {
        try {
            Class<?> repo = Class.forName("br.com.folha.app.repository.SessionRepository");
            Object companion;
            try {
                companion = repo.getField("Companion").get(null);
            } catch (NoSuchFieldException e) {
                companion = repo.getField("INSTANCE").get(null);
            }
            Object liveData = companion.getClass().getMethod("getSession").invoke(companion);
            HashMap<String, Object> session = localSession();
            if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
                liveData.getClass().getMethod("setValue", Object.class).invoke(liveData, session);
            } else {
                liveData.getClass().getMethod("postValue", Object.class).invoke(liveData, session);
            }
        } catch (Throwable ignored) {}
    }

    public static void install() {
        seed();
    }

    public static void load() {
        seed();
    }
}
