package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import static app.voidhack.extension.applemusic.recommendations.RecommendationEngine.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class RecommendationEngineTest {
    private static final String SEED = "11111111-2222-3333-4444-555555555555";
    private static final String MEMBERS = "{relations:["
            + "{type:'discogs',url:{resource:'https://www.discogs.com/artist/3840-Seed'}},"
            + "{type:'member of band',artist:{id:'bbbbbbbb-2222-3333-4444-555555555555',name:'Member'}},"
            + "{type:'member of band',artist:{id:'bbbbbbbb-2222-3333-4444-555555555555',name:'Member'}},"
            + "{type:'artist rename',artist:{id:'dddddddd-2222-3333-4444-555555555555',name:'Former name'}}"
            + "],genres:[{name:'j-pop',count:10},{name:'synthpop',count:2}]}";

    private static JSONObject search(String url) throws JSONException {
        if (url.contains("query=artist%3A")) {
            return new JSONObject("{artists:[{id:'aaaaaaaa-2222-3333-4444-555555555555',name:'Seed Festival'},"
                    + "{id:'" + SEED + "',name:'Seed',aliases:[{name:'シード'}],tags:[{name:'j-pop',count:10}]}]}");
        }
        if (url.contains("/artist/" + SEED + "?")) return new JSONObject(MEMBERS);
        if (url.contains("query=tag%3A")) {
            return new JSONObject("{artists:[{name:'Seed',id:'" + SEED + "',tags:[{name:'j-pop',count:5}]},"
                    + "{name:'Weak',id:'eeeeeeee-2222-3333-4444-555555555555',tags:[{name:'j-pop',count:0}]},"
                    + "{name:'Pop',id:'ffffffff-2222-3333-4444-555555555555',tags:[{name:'j-pop',count:8}]},"
                    + "{name:'Synth',id:'cccccccc-2222-3333-4444-555555555555',"
                    + "tags:[{name:'synthpop',count:3},{name:'j-pop',count:3}]}]}");
        }
        throw new AssertionError(url);
    }

    @Test public void combinesCreditsWithoutDuplicatingMembersOrSeedAliases() throws Exception {
        List<Result> results = find("シード", true, url -> {
            if (!url.startsWith("https://api.discogs.com/artists/3840/releases?")) return search(url);
            return new JSONObject("{releases:["
                    + "{artist:'Seed (2)',role:'Producer',id:21,type:'master',title:'Own'},"
                    + "{artist:'シード',role:'Remix',id:22,type:'release',title:'Own'},"
                    + "{artist:'Various',role:'Appearance',id:23,type:'release',title:'Compilation'},"
                    + "{artist:'ＭＥＭＢＥＲ (3)',role:'Remix',id:24,type:'master',title:'Mix'},"
                    + "{artist:'Other',role:'Producer',id:25,type:'release',title:'Solo'}]}");
        }).items;
        assertEquals(4, results.size());
        Result first = results.get(0);
        assertEquals("Member", first.artist);
        assertEquals("MusicBrainz + Discogs", first.source);
        assertEquals("Remix", first.reason);
        assertEquals("Mix", first.album);
        assertEquals("https://www.discogs.com/master/24", first.url);
        assertEquals("Discogs", results.get(1).source);
        assertEquals("https://www.discogs.com/release/25", results.get(1).url);
        assertEquals("Synth", results.get(2).artist);
        assertEquals("j-pop, synthpop", results.get(2).reason);
        assertEquals("Pop", results.get(3).artist);
    }

    @Test public void keepsRelationshipsWhenTagSearchFailsWithDiscogsDisabled() throws Exception {
        List<Result> results = find("Seed", false, url -> {
            if (url.contains("query=tag%3A")) throw new IOException("Busy");
            return search(url);
        }).items;
        assertEquals(1, results.size());
        Result member = results.get(0);
        assertEquals("Member", member.artist);
        assertEquals("MusicBrainz", member.source);
        assertEquals("member of band", member.reason);
        assertEquals("", member.album);
        assertEquals("https://musicbrainz.org/artist/bbbbbbbb-2222-3333-4444-555555555555", member.url);
    }

    @Test public void usesSearchTagsWhenArtistLookupIsUnavailable() throws Exception {
        List<Result> results = find("Seed", false, url -> {
            if (url.contains("/artist/" + SEED)) throw new IOException("Busy");
            return search(url);
        }).items;
        assertEquals(2, results.size());
        assertEquals("Pop", results.get(0).artist);
        assertEquals("j-pop", results.get(0).reason);
    }

    @Test public void discogsFailurePreservesMusicBrainzResults() throws Exception {
        Response response = find("Seed", true, url -> {
            if (url.startsWith("https://api.discogs.com/")) throw new IOException("401");
            return search(url);
        });
        assertTrue(response.discogsFailed);
        assertEquals(3, response.items.size());
    }

    @Test public void cancellationPropagates() {
        assertThrows(InterruptedException.class, () -> find("Seed", true, url -> {
            if (url.startsWith("https://api.discogs.com/")) throw new InterruptedException();
            return search(url);
        }));
    }

    private static HttpURLConnection request(String address) throws IOException {
        return new HttpURLConnection(new URL(address)) {
            @Override public void connect() { throw new AssertionError("Unexpected network access"); }
            @Override public void disconnect() {}
            @Override public boolean usingProxy() { return false; }
        };
    }

    @Test public void sendsAuthorizationOnlyToDiscogsAndDisablesRedirects() throws Exception {
        RecommendationHttp http = new RecommendationHttp("test");
        HttpURLConnection discogs = request("https://api.discogs.com/artists/1/releases");
        http.configure(discogs);
        assertEquals("Discogs token=test", discogs.getRequestProperty("Authorization"));
        assertFalse(discogs.getInstanceFollowRedirects());
        HttpURLConnection mb = request("https://musicbrainz.org/ws/2/artist");
        http.configure(mb);
        assertNull(mb.getRequestProperty("Authorization"));
        HttpURLConnection apple = request("https://itunes.apple.com/search?term=Artist");
        http.configure(apple);
        assertNull(apple.getRequestProperty("Authorization"));
    }

    @Test public void rejectsHeaderInjectionAndLookalikeOriginsBeforeNetworking() {
        assertThrows(DiscogsException.class, () -> recommend("Seed", "test\r\nExtra: value"));
        RecommendationHttp http = new RecommendationHttp("test");
        assertThrows(IOException.class, () -> http.configure(request("https://api.discogs.com.invalid/artists/1")));
        assertThrows(IOException.class, () -> http.configure(request("https://api.discogs.com@invalid/artists/1")));
        assertThrows(IOException.class, () -> http.configure(request("http://api.discogs.com/artists/1")));
        assertThrows(IOException.class, () -> new RecommendationHttp("").configure(request("https://api.discogs.com/")));
    }
}
