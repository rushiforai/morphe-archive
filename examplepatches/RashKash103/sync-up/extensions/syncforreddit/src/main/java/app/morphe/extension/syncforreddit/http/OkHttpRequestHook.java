package app.morphe.extension.syncforreddit.http;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.requests.BaseOkHttpRequestHook;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.RedirectGfycatPatch;
import app.morphe.extension.syncforreddit.http.comments.FixMoreCommentsPatch;
import app.morphe.extension.syncforreddit.http.comments.PlayCommentVideoPatch;
import app.morphe.extension.syncforreddit.http.instagram.InstagramPatch;
import app.morphe.extension.syncforreddit.http.imgur.FixImgurProxyPatch;
import app.morphe.extension.syncforreddit.http.posts.FixPostLookupPatch;
import app.morphe.extension.syncforreddit.http.submit.InsertPicturePatch;
import app.morphe.extension.syncforreddit.http.submit.SubmitPicturePatch;
import app.morphe.extension.syncforreddit.http.posts.SuperscriptBracketsPatch;
import app.morphe.extension.syncforreddit.http.posts.TappableLinksPatch;
import app.morphe.extension.syncforreddit.http.posts.WebsitePreviewImagePatch;
import app.morphe.extension.syncforreddit.redirects.imgur.ImgurUnblock;
import app.morphe.extension.syncforreddit.ui.banner.SubredditBannerPatch;
import app.morphe.extension.syncforreddit.ui.comments.CommentMediaSizes;
import app.morphe.extension.syncforreddit.http.profile.ArchivedProfilePatch;
import app.morphe.extension.syncforreddit.http.imgur.RecoverThumbnailsPatch;
import app.morphe.extension.syncforreddit.http.imgur.UndeleteImgurPatch;
import app.morphe.extension.syncforreddit.http.undelete.UndeleteRedditPatch;
import app.morphe.extension.syncforreddit.mirror.MirrorTls;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;

/**
 * Sync bundles a modified Volley whose BasicNetwork issues okhttp3 calls directly, so a single
 * interceptor placed on the client it uses sees every Reddit API request.
 *
 * <p>Each interceptor here belongs to a patch of its own and passes requests straight through
 * unless that patch was included, so registering them all is harmless.
 *
 * @noinspection unused
 */
public class OkHttpRequestHook extends BaseOkHttpRequestHook {
    // Held at its own type: the getters below are protected, and Java only allows a subclass
    // to reach those through a reference of its own type, not through the base class field.
    private static final OkHttpRequestHook HOOK = new OkHttpRequestHook();

    // Keyed by source client, because this is installed at more than one site and Sync's
    // Volley and Glide each have a client of their own. A single slot would rebuild the
    // derived client on every call as the two sites took turns.
    private static final Map<OkHttpClient, OkHttpClient> instrumented = new IdentityHashMap<>();
    private static final Map<OkHttpClient, OkHttpClient> drawing = new IdentityHashMap<>();

    /**
     * What each instrumented client was made from. Sync hands its clients out through getters
     * that are themselves hooked, so by the time one reaches the drawing side it has been
     * instrumented already, and adding the mark to that would put it on last again.
     */
    private static final Map<OkHttpClient, OkHttpClient> madeFrom = new IdentityHashMap<>();

    private OkHttpRequestHook() {}

    /**
     * Adds what the hook listens with, in the order it listens in.
     */
    /**
     * Gives a client the interceptors and, where a mirrored site wants one, the means to offer
     * its client certificate.
     *
     * <p><b>The certificate is why this is here and not only on our own connections.</b> Sync
     * hands Glide a client of its own, so every picture and every profile picture on an
     * instance behind mutual TLS failed the handshake while the words of the post arrived
     * perfectly — which reads as the instance half-working. The factory offers it to the
     * reader's own instance and to nothing else, so a client that also talks to Reddit gives
     * nothing away.
     */
    private static void addInterceptors(OkHttpClient.Builder builder) {
        init();
        for (Interceptor interceptor : HOOK.getInterceptors()) {
            builder.addInterceptor(interceptor);
        }
        for (Interceptor interceptor : HOOK.getNetworkInterceptors()) {
            builder.addNetworkInterceptor(interceptor);
        }
        // **After the interceptors, not before.** Each mirrored site registers itself as its
        // own class is first loaded, and it is building the interceptors that loads them -- so
        // asked any earlier the register is empty, no site is found to have a certificate, and
        // the client is built without one. Measured: not one line logged and every picture
        // still refused.
        MirrorTls.offerOn(builder);
        MirrorTls.offerEverywhere();
        // Added last, so it runs last of the application interceptors and therefore sees the
        // request as it will go out: one that another of ours rewrote to the instance is
        // stamped too, whichever of them made it.
        builder.addInterceptor(MirrorTls.theirPassword());
        MirrorTls.answerChallenges();
    }

    public static void init() {
        if (INSTANCE == null) {
            INSTANCE = HOOK;
        }
    }

    /**
     * Derives a client carrying the interceptors. Called with the client Volley makes every
     * call with, so the result is cached rather than rebuilt per request.
     */
    /**
     * The header naming a request as one made to draw a picture. Some addresses are asked for by
     * both the part of Sync that plays something and the part that draws it, and what suits one
     * is of no use to the other, so the client Sync draws through says so.
     */
    public static final String IMAGE_REQUEST = "X-Sync-Up-Image";

    /**
     * As {@link #install}, for the client Sync hands whatever draws its pictures.
     */
    public static synchronized OkHttpClient installForImages(OkHttpClient client) {
        if (client == null) {
            return null;
        }

        OkHttpClient existing = drawing.get(client);
        if (existing != null) {
            return existing;
        }

        // The mark has to go on before anything reads it, and an interceptor added to a client
        // that already has them runs after all of them, so this is built from the plain client.
        OkHttpClient plain = madeFrom.get(client);
        if (plain == null) {
            plain = client;
        }

        OkHttpClient.Builder builder = plain.newBuilder();
        builder.addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                .header(IMAGE_REQUEST, "1")
                .build()));
        addInterceptors(builder);

        OkHttpClient derived = builder.build();
        drawing.put(plain, derived);
        drawing.put(client, derived);
        drawing.put(derived, derived);
        // Whatever else asks about this one has it accounted for.
        instrumented.put(client, derived);
        instrumented.put(derived, derived);
        return derived;
    }

    public static synchronized OkHttpClient install(OkHttpClient client) {
        if (client == null) {
            // Sync hands out its clients through getters that read a field, and a field can be
            // read before it has been filled in.
            return null;
        }
        init();

        OkHttpClient existing = instrumented.get(client);
        if (existing != null) {
            return existing;
        }

        OkHttpClient.Builder builder = client.newBuilder();
        addInterceptors(builder);

        OkHttpClient derived = builder.build();
        instrumented.put(client, derived);
        // The derived client is handed back to callers, so it can come back in as the source.
        instrumented.put(derived, derived);
        madeFrom.put(derived, client);
        return derived;
    }

    @Override
    protected List<Interceptor> getInterceptors() {
        List<Interceptor> interceptors = new ArrayList<>();
        // Outermost, so it is waiting for exactly as long as Sync is. It only counts, and only
        // in debug mode, for the documentation's screenshots to know when a screen is loaded.
        interceptors.add(new LoadingState());
        // First, so that it is the outermost and answers without anything below it running. A
        // mirrored post is not Reddit's and never reaches Reddit, so there is nothing for the
        // undelete to look for in it and nothing for the rest to correct — and the first
        // interceptor added is the one that gets to short-circuit the chain.
        interceptors.add(new InstagramPatch());
        // Beside the Instagram mirror and for the same reason: a mirrored post is not
        // Reddit's and never reaches it, so nothing below has anything to say about one.
        interceptors.add(new app.morphe.extension.syncforreddit.http.x.XPatch());
        // Answers a request Reddit no longer serves outright, so it goes before anything that
        // would read Reddit's answer.
        interceptors.add(new app.morphe.extension.syncforreddit.http.random.RandomSubredditPatch());
        interceptors.add(new app.morphe.extension.syncforreddit.ui.mature.MatureNotice());
        interceptors.add(new app.morphe.extension.syncforreddit.ui.video.GifVideos());
        // Answers the list of a subreddit's flairs outright where Reddit refuses it.
        interceptors.add(new app.morphe.extension.syncforreddit.http.posts.FlairListPatch());
        // Outside everything that reads a comment's answer, so each of them, and Sync, is
        // handed the shape Sync reads.
        interceptors.add(new app.morphe.extension.syncforreddit.http.comments.PostedCommentPatch());
        interceptors.add(new UndeleteRedditPatch());
        interceptors.add(new PlayCommentVideoPatch());
        interceptors.add(new TappableLinksPatch());
        // Below the one that writes bare addresses as links: both rewrite the same words, and
        // this one takes a backslash off a bracket rather than adding any, so neither can make
        // work for the other whichever order they run in.
        interceptors.add(new SuperscriptBracketsPatch());
        // Fills in what a crosspost of a gallery leaves out; touches nothing the others rewrite.
        interceptors.add(new app.morphe.extension.syncforreddit.http.posts.CrosspostGalleriesPatch());
        interceptors.add(new app.morphe.extension.syncforreddit.ui.previews.GalleryCounts());
        // Felt as a vote, a save, or something sent leaves; it changes nothing it passes on.
        interceptors.add(new app.morphe.extension.syncforreddit.ui.haptics.HapticsInterceptor());
        interceptors.add(new ArchivedProfilePatch());
        // Ahead of the undelete: both of these answer by reissuing the request against an
        // ordinary Imgur address, and a request reissued from here carries on down the chain
        // rather than starting again at the top. An image linked in a comment goes through the
        // proxy, which is why one has never been recovered.
        interceptors.add(new FixImgurProxyPatch());
        // Below the proxy fix, which is what turns Sync's own dead proxy addresses into
        // ordinary Imgur ones: a request it reissues carries on down the chain from there, so
        // this is where an Imgur address is finally what it appears to be. Above the undelete,
        // so that where no route answers the original request still reaches the archive.
        interceptors.add(new ImgurUnblock());
        interceptors.add(new RecoverThumbnailsPatch());
        interceptors.add(new app.morphe.extension.syncforreddit.http.imgbb.ImgbbFullSizePatch());
        interceptors.add(new UndeleteImgurPatch());
        interceptors.add(RedirectGfycatPatch.get());
        interceptors.add(new WebsitePreviewImagePatch());
        interceptors.add(new SubredditBannerPatch());
        interceptors.add(new CommentMediaSizes());
        // Last, so that the listing it builds is seen by everything above that reads one,
        // exactly as the response it stands in for would have been.
        interceptors.add(new FixPostLookupPatch());
        interceptors.add(new app.morphe.extension.syncforreddit.http.posts.OtherDiscussionsPatch());
        interceptors.add(new FixMoreCommentsPatch());
        interceptors.add(new SubmitPicturePatch());
        interceptors.add(new InsertPicturePatch());
        return interceptors;
    }

    @Override
    protected List<Interceptor> getNetworkInterceptors() {
        return new ArrayList<>();
    }
}
