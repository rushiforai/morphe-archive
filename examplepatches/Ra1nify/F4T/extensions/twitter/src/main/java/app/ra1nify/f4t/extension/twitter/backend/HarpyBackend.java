package app.ra1nify.f4t.extension.twitter.backend;

/**
 * Central facade through which the Harpy UI shell accesses all Twitter/X data services.
 * The UI shell never imports or reflects host classes directly.
 */
public final class HarpyBackend {

    public interface Provider {
        boolean isReady();

        BackendServices.TimelineService timelines();

        BackendServices.TweetService tweets();

        BackendServices.UserService users();

        BackendServices.SearchService search();

        BackendServices.ListService lists();

        BackendServices.CommunityService communities();

        BackendServices.ComposeService compose();

        BackendServices.ArticleService articles();

        BackendServices.MediaService media();

        BackendServices.AccountSettingsService accountSettings();

        BackendServices.DmService dm();
    }

    private static volatile Provider instance;

    private HarpyBackend() {
    }

    public static void install(Provider provider) {
        instance = provider;
    }

    public static Provider get() {
        return instance;
    }

    public static boolean isInstalled() {
        return instance != null;
    }

    public static boolean isReady() {
        return instance != null && instance.isReady();
    }
}
