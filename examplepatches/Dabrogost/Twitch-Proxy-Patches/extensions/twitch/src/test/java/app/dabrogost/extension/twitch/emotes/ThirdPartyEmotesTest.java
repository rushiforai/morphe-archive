package app.dabrogost.extension.twitch.emotes;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ThirdPartyEmotesTest {

    @Test
    public void parsesSevenTvBttvAndFfzPayloads() {
        String sevenTvJson = "{"
                + "\"emote_set\":{\"emotes\":["
                + "{\"id\":\"60ae958e229664e8667aea38\",\"name\":\"catJAM\",\"flags\":0,"
                + "\"data\":{\"animated\":true,\"flags\":0,\"owner\":{\"display_name\":\"7TVAuthor\"},"
                + "\"host\":{\"url\":\"//cdn.7tv.app/emote/60ae958e229664e8667aea38\","
                + "\"files\":["
                + "{\"name\":\"1x.gif\",\"format\":\"GIF\",\"width\":32,\"height\":32},"
                + "{\"name\":\"2x.gif\",\"format\":\"GIF\",\"width\":64,\"height\":64},"
                + "{\"name\":\"2x.png\",\"format\":\"PNG\",\"width\":64,\"height\":64}"
                + "]}}},"
                + "{\"id\":\"603cac391cd55c0014d989be\",\"name\":\"RainTime\",\"flags\":256,"
                + "\"data\":{\"animated\":true,\"flags\":256,\"host\":{\"url\":\"//cdn.7tv.app/emote/603cac391cd55c0014d989be\","
                + "\"files\":[{\"name\":\"2x.gif\",\"format\":\"GIF\",\"width\":64,\"height\":64}]}}}"
                + "]}}";

        List<ThirdPartyEmote> stv = ThirdPartyEmoteStore.parseSevenTvUser(sevenTvJson);
        assertEquals(2, stv.size());
        assertEquals("catJAM", stv.get(0).code);
        assertTrue(stv.get(0).animated);
        assertFalse(stv.get(0).zeroWidth);
        assertEquals("7TVAuthor", stv.get(0).author);
        assertEquals("https://cdn.7tv.app/emote/60ae958e229664e8667aea38/2x.gif", stv.get(0).urlFor(2, true));
        assertEquals("https://cdn.7tv.app/emote/60ae958e229664e8667aea38/2x.png", stv.get(0).urlFor(2, false));
        assertTrue(stv.get(1).zeroWidth);

        String bttvUserJson = "{"
                + "\"channelEmotes\":[{\"id\":\"5e76d338d6581c3724c0f0b2\",\"code\":\"KEKW\",\"imageType\":\"png\",\"animated\":false,\"user\":{\"displayName\":\"BttvAuthor\"}}],"
                + "\"sharedEmotes\":[{\"id\":\"5e76d399d6581c3724c0f0b8\",\"code\":\"cvHazmat\",\"imageType\":\"png\",\"animated\":false}]"
                + "}";
        List<ThirdPartyEmote> bttv = ThirdPartyEmoteStore.parseBttvUser(bttvUserJson);
        assertEquals(2, bttv.size());
        assertEquals("KEKW", bttv.get(0).code);
        assertFalse(bttv.get(0).zeroWidth);
        assertEquals("BttvAuthor", bttv.get(0).author);
        assertEquals("cvHazmat", bttv.get(1).code);
        assertTrue(bttv.get(1).zeroWidth);

        String ffzRoomJson = "{"
                + "\"sets\":{\"42\":{\"emoticons\":["
                + "{\"id\":25927,\"name\":\"CatBag\",\"width\":32,\"height\":32,\"modifier\":false,\"modifier_flags\":0,"
                + "\"owner\":{\"display_name\":\"FfzAuthor\"},"
                + "\"urls\":{\"1\":\"//cdn.frankerfacez.com/emote/25927/1\",\"2\":\"//cdn.frankerfacez.com/emote/25927/2\"},"
                + "\"animated\":{\"2\":\"//cdn.frankerfacez.com/emote/25927/animated/2.webp\"}}"
                + "]}}}";
        List<ThirdPartyEmote> ffz = ThirdPartyEmoteStore.parseFfzRoom(ffzRoomJson);
        assertEquals(1, ffz.size());
        assertEquals("CatBag", ffz.get(0).code);
        assertTrue(ffz.get(0).animated);
        assertEquals("FfzAuthor", ffz.get(0).author);
        assertEquals("https://cdn.frankerfacez.com/emote/25927/2", ffz.get(0).urlFor(2, false));
        assertEquals("https://cdn.frankerfacez.com/emote/25927/animated/2.webp", ffz.get(0).urlFor(2, true));
    }

    @Test
    public void rewritesIrcPrivmsgWithEmojiCodePointsAndZeroWidthOverlays() {
        ThirdPartyEmote catJam = new ThirdPartyEmote(
                ThirdPartyEmote.Provider.SEVENTV, ThirdPartyEmote.Scope.CHANNEL,
                "60ae958e", "catJAM", true, false, "Author1", 64, 64,
                null, "https://cdn.7tv.app/emote/60ae958e/2x.gif", null,
                null, "https://cdn.7tv.app/emote/60ae958e/2x.png", null);
        ThirdPartyEmote rainTime = new ThirdPartyEmote(
                ThirdPartyEmote.Provider.SEVENTV, ThirdPartyEmote.Scope.GLOBAL,
                "603cac39", "RainTime", true, true, "Author2", 64, 64,
                null, "https://cdn.7tv.app/emote/603cac39/2x.gif", null,
                null, "https://cdn.7tv.app/emote/603cac39/2x.png", null);

        Map<String, ThirdPartyEmote> map = new LinkedHashMap<>();
        map.put(catJam.code, catJam);
        map.put(rainTime.code, rainTime);

        // Supplementary emoji 😀 counts as 1 codepoint (index 0), space is 1, "catJAM" is 2-7,
        // space is 8, "RainTime" is 9-16 -> merged composite spans 2-16!
        String line = "@color=#FFF;emotes=;room-id=12345 :u!u@u.tmi.twitch.tv PRIVMSG #test :😀 catJAM RainTime";
        String withZw = EmoteMessageRewriter.rewriteSingleIrcLine(line, map, true);
        assertTrue(withZw.contains("emotes=mzw_m3p_7tv_60ae958e~m3p_7tv_603cac39:2-16;"));

        // With zeroWidth disabled, both emotes render separately.
        String withoutZw = EmoteMessageRewriter.rewriteSingleIrcLine(line, map, false);
        assertTrue(withoutZw.contains("emotes=m3p_7tv_60ae958e:2-7/m3p_7tv_603cac39:9-16;"));

        // Native Twitch emote Kappa (25:0-4) followed by zero-width RainTime (6-13) merges onto native base!
        String nativeWithZw = "@emotes=25:0-4;room-id=12345 :u!u@u.tmi.twitch.tv PRIVMSG #test :Kappa RainTime";
        String mergedNative = EmoteMessageRewriter.rewriteSingleIrcLine(nativeWithZw, map, true);
        assertTrue(mergedNative.contains("emotes=mzw_tw_25~m3p_7tv_603cac39:0-13;"));
    }

    @Test
    public void rewritesChatHistoryAndSynthesizesEmoteCardPreview() throws Exception {
        ThirdPartyEmote kekw = new ThirdPartyEmote(
                ThirdPartyEmote.Provider.BTTV, ThirdPartyEmote.Scope.CHANNEL,
                "5e76d338", "KEKW", false, false, "BttvAuthor", 56, 56,
                null, null, null,
                null, "https://cdn.betterttv.net/emote/5e76d338/2x.png", null);
        ThirdPartyEmote hazmat = new ThirdPartyEmote(
                ThirdPartyEmote.Provider.BTTV, ThirdPartyEmote.Scope.GLOBAL,
                "5e76d399", "cvHazmat", false, true, null, 56, 56,
                null, null, null,
                null, "https://cdn.betterttv.net/emote/5e76d399/2x.png", null);
        ThirdPartyEmoteStore.indexEmotes(Arrays.asList(kekw, hazmat));

        Map<String, ThirdPartyEmote> map = new LinkedHashMap<>();
        map.put(kekw.code, kekw);
        map.put(hazmat.code, hazmat);

        JSONObject historyData = new JSONObject("{"
                + "\"channel\":{\"id\":\"123\",\"recentChatMessages\":[{"
                + "\"id\":\"m1\",\"content\":{\"text\":\"hi KEKW cvHazmat lol\","
                + "\"fragments\":[{\"text\":\"hi KEKW cvHazmat lol\",\"content\":null}]}"
                + "}]}}");
        assertTrue(EmoteMessageRewriter.rewriteChatHistory(historyData, map, true));
        JSONArray frags = historyData.getJSONObject("channel")
                .getJSONArray("recentChatMessages").getJSONObject(0)
                .getJSONObject("content").getJSONArray("fragments");
        assertEquals(3, frags.length());
        assertEquals("hi ", frags.getJSONObject(0).getString("text"));
        JSONObject emoteContent = frags.getJSONObject(1).getJSONObject("content");
        assertEquals("Emote", emoteContent.getString("__typename"));
        assertEquals("mzw_m3p_bttv_5e76d338~m3p_bttv_5e76d399", emoteContent.getString("emoteID"));
        assertEquals(" lol", frags.getJSONObject(2).getString("text"));

        // EmoteCard tap-to-preview synthesis
        ThirdPartyEmoteConfig.Snapshot cfg = new ThirdPartyEmoteConfig.Snapshot(
                true, true, true, true, true, true, true, true, true);
        String cardReq = "{\"operationName\":\"EmoteCard\",\"variables\":{\"emoteID\":\"m3p_bttv_5e76d338\"}}";
        String cardResp = EmoteMessageRewriter.trySynthesizeEmoteCardResponse(cardReq, cfg);
        assertNotNull(cardResp);
        JSONObject emoteCard = new JSONObject(cardResp).getJSONObject("data").getJSONObject("emote");
        assertEquals("m3p_bttv_5e76d338", emoteCard.getString("id"));
        assertEquals("KEKW" + EmoteCardLabelOverlay.SYNTHETIC_TOKEN_MARKER, emoteCard.getString("token"));
        assertEquals("GLOBALS", emoteCard.getString("type"));
        assertEquals("BTTV Channel \u00B7 BttvAuthor", emoteCard.getJSONObject("owner").getString("displayName"));
        assertEquals("BTTV Channel \u00B7 BttvAuthor",
                EmoteCardLabelOverlay.lookupSubtitleForMarkedToken(emoteCard.getString("token")));
        // Real Twitch global emotes do not carry the marker and stay untouched
        assertNull(EmoteCardLabelOverlay.lookupSubtitleForMarkedToken("KEKW"));
        assertNull(EmoteCardLabelOverlay.lookupSubtitleForMarkedToken("Kappa"));

        // Disabled preview toggle returns null
        ThirdPartyEmoteConfig.Snapshot noPreview = new ThirdPartyEmoteConfig.Snapshot(
                true, true, true, true, true, true, true, true, false);
        assertNull(EmoteMessageRewriter.trySynthesizeEmoteCardResponse(cardReq, noPreview));
    }

    @Test
    public void parsesSyntheticUrlsAndRoundTripsAnimatedGifComposition() {
        EmoteImageCache.ParsedEmoteUrl parsed = EmoteImageCache.parseSyntheticEmoteUrl(
                "https://static-cdn.jtvnw.net/emoticons/v2/m3p_7tv_60ae958e/default/dark/2.0");
        assertNotNull(parsed);
        assertEquals("m3p_7tv_60ae958e", parsed.emoteId);
        assertTrue(parsed.wantAnimated);
        assertEquals("dark", parsed.theme);
        assertEquals(2, parsed.scale);

        EmoteImageCache.ParsedEmoteUrl staticParsed = EmoteImageCache.parseSyntheticEmoteUrl(
                "https://static-cdn.jtvnw.net/emoticons/v2/mzw_tw_25~m3p_7tv_603cac39/static/light/3.0");
        assertNotNull(staticParsed);
        assertFalse(staticParsed.wantAnimated);
        assertEquals(3, staticParsed.scale);

        assertNull(EmoteImageCache.parseSyntheticEmoteUrl(
                "https://static-cdn.jtvnw.net/emoticons/v2/25/default/dark/2.0"));

        // Pure-Java GIF89a encode -> decode + zero-width frame composition test
        int w = 8, h = 8;
        int[] baseRed = new int[w * h];
        int[] baseBlue = new int[w * h];
        int[] overlayGreen = new int[4 * 4];
        Arrays.fill(baseRed, 0xFFFF0000);
        Arrays.fill(baseBlue, 0xFF0000FF);
        Arrays.fill(overlayGreen, 0xFF00FF00);

        GifCompositor.Frame f1 = new GifCompositor.Frame(baseRed, w, h, 60);
        GifCompositor.Frame f2 = new GifCompositor.Frame(baseBlue, w, h, 60);
        GifCompositor.Frame ov = new GifCompositor.Frame(overlayGreen, 4, 4, 60);

        int[] composed1 = GifCompositor.compositeSingleFrame(w, h, f1, Collections.singletonList(ov));
        assertEquals(0xFFFF0000, composed1[0]);           // corner keeps base red
        assertEquals(0xFF00FF00, composed1[4 * w + 4]);   // center gets overlay green

        byte[] encoded = GifCompositor.encodeGif(
                Arrays.asList(new GifCompositor.Frame(composed1, w, h, 60), f2), w, h);
        assertNotNull(encoded);
        assertTrue(GifCompositor.isGif(encoded));

        GifCompositor.DecodedImage decoded = GifCompositor.decodeGif(encoded, 10);
        assertNotNull(decoded);
        assertEquals(2, decoded.frames.size());
        assertEquals(w, decoded.width);
        assertEquals(h, decoded.height);
        assertEquals(0xFF00FF00, decoded.frames.get(0).argb[4 * w + 4]);
    }

    @Test
    public void matchesEmotesAdjacentToInvisibleDuplicateBypassChars() {
        ThirdPartyEmote peepo = new ThirdPartyEmote(
                ThirdPartyEmote.Provider.SEVENTV,
                ThirdPartyEmote.Scope.CHANNEL,
                "60ae958e",
                "peepoGiggles",
                true,
                false,
                "Author",
                64,
                64,
                null, null, null, null, null, null
        );
        Map<String, ThirdPartyEmote> map = Collections.singletonMap("peepoGiggles", peepo);

        // Chatterino/7TV invisible characters (U+034F and U+E0000) directly after emote
        String tagSpace = new String(Character.toChars(0xE0000));
        String line = "@emotes=;room-id=123 :user!user@user.tmi.twitch.tv PRIVMSG #chan :peepoGiggles\u034f " + "peepoGiggles" + tagSpace;
        String rewritten = EmoteMessageRewriter.rewriteSingleIrcLine(line, map, true);

        // "peepoGiggles" is 0-11, U+034F is cp 12, space is cp 13, second "peepoGiggles" is 14-25
        assertTrue(rewritten.contains("emotes=m3p_7tv_60ae958e:0-11,14-25;"));
    }

    @Test
    public void sevenTvAnimatedEmotePrefersGifUrlEvenWhenFilesListOnlyWebp() {
        String sevenTvJson = "{\"emote_set\":{\"emotes\":[{"
                + "\"id\":\"01HC2F2VC80009NC1Q0NCNFE63\","
                + "\"name\":\"mhm\","
                + "\"flags\":0,"
                + "\"data\":{"
                + "\"animated\":true,"
                + "\"flags\":0,"
                + "\"host\":{\"url\":\"//cdn.7tv.app/emote/01HC2F2VC80009NC1Q0NCNFE63\","
                + "\"files\":[{\"name\":\"1x.webp\",\"format\":\"WEBP\",\"width\":32,\"height\":32},"
                + "{\"name\":\"2x.webp\",\"format\":\"WEBP\",\"width\":64,\"height\":64}]}"
                + "}}]}}";
        List<ThirdPartyEmote> parsed = ThirdPartyEmoteStore.parseSevenTvUser(sevenTvJson);
        assertEquals(1, parsed.size());
        ThirdPartyEmote mhm = parsed.get(0);
        assertTrue(mhm.animated);
        assertEquals("https://cdn.7tv.app/emote/01HC2F2VC80009NC1Q0NCNFE63/2x.gif", mhm.urlFor(2, true));
        assertEquals("https://cdn.7tv.app/emote/01HC2F2VC80009NC1Q0NCNFE63/2x.webp", mhm.urlFor(2, false));
    }
}
