package app.voidhack.extension.applemusic.replay;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ReplayBundleRewriterTest {

    @Test
    public void targetBundleUrlMatching() {
        assertTrue(ReplayBundleRewriter.isTargetBundleUrl(
                "https://replay.music.apple.com/assets/index-CgBckpMK.js"));
        assertTrue(ReplayBundleRewriter.isTargetBundleUrl(
                "https://beta-replay.music.apple.com/assets/index-Abc_123-Z.js?v=1"));
        assertFalse(ReplayBundleRewriter.isTargetBundleUrl(
                "https://replay.music.apple.com/assets/HighlightsPlayer2026Mobile-PeW8IFbL.js"));
        assertFalse(ReplayBundleRewriter.isTargetBundleUrl(
                "https://replay.music.apple.com/assets/index-B0vreDWB.css"));
        assertFalse(ReplayBundleRewriter.isTargetBundleUrl(
                "https://music.apple.com/assets/index-CgBckpMK.js"));
        assertFalse(ReplayBundleRewriter.isTargetBundleUrl(
                "https://evil.example.com/assets/index-CgBckpMK.js"));
        assertFalse(ReplayBundleRewriter.isTargetBundleUrl(null));
        assertFalse(ReplayBundleRewriter.isTargetBundleUrl(""));
    }

    @Test
    public void replayAssetUrlAndSanitization() {
        assertTrue(ReplayBundleRewriter.isReplayAssetUrl(
                "https://replay.music.apple.com/api/replay-assets/2025/IntroRev.json"));
        assertTrue(ReplayBundleRewriter.isReplayAssetUrl(
                "https://replay.music.apple.com/api/replay-assets/2024/Recap.json"));
        assertTrue(ReplayBundleRewriter.isReplayAssetUrl(
                "https://replay.music.apple.com/api/replay-assets/2023/Summary.json"));
        assertFalse(ReplayBundleRewriter.isReplayAssetUrl(
                "https://replay.music.apple.com/assets/index-CgBckpMK.js"));

        assertEquals(
                "https://amp-api.music.apple.com/v1/me/music-summaries/year-2026?l=ja-JP&token=<redacted>&auth_key=<redacted>",
                ReplayBundleRewriter.sanitizeUrlForLog(
                        "https://amp-api.music.apple.com/v1/me/music-summaries/year-2026?l=ja-JP&token=secret123&auth_key=abc"));
    }

    @Test
    public void normalizeStyleYearDefaultsUnknownValues() {
        assertEquals(ReplayBundleRewriter.STYLE_ORIGINAL, ReplayBundleRewriter.normalizeStyleYear(0));
        assertEquals(ReplayBundleRewriter.STYLE_2023, ReplayBundleRewriter.normalizeStyleYear(2023));
        assertEquals(ReplayBundleRewriter.STYLE_2024, ReplayBundleRewriter.normalizeStyleYear(2024));
        assertEquals(ReplayBundleRewriter.STYLE_2025, ReplayBundleRewriter.normalizeStyleYear(2025));
        assertEquals(ReplayBundleRewriter.STYLE_2025, ReplayBundleRewriter.normalizeStyleYear(2026));
        assertEquals(ReplayBundleRewriter.STYLE_2025, ReplayBundleRewriter.normalizeStyleYear(-1));
        assertEquals(ReplayBundleRewriter.STYLE_2025, ReplayBundleRewriter.normalizeStyleYear(1999));
    }

    @Test
    public void rewritesSyntheticBundleWithDollarIdentifiers() {
        String synthetic =
                "const $c={2023:$a,2024:$b,2025:$d};async function $t($y,$e){const $n=$y<=2023?2023:$y;"
                        + "$c[2026]={minutes:\"IntroSummary\",summary:\"Recap\"};const $o=$c[$n];return $o}"
                        + "async function $DCe($c,$u){const $f=$c>=2024?$A:$B,$p=$u?.artworkPrefixes??{};return [$f,$p]}"
                        + "async function $kO($t,$n,$o,$r,$a,$d){"
                        + "$t.attributes.year===2026&&($g=$a[0]??null,$p=null,$m=null);"
                        + "const $S=$P===2025&&($n?.length===0||$o?.length===0)?{summary:\"Summary_Alt\"}:{};"
                        + "$P===2026&&([$W,$ne]=$ZF($r?.[0]?.genreArtworkItems,$r?.[1]?.genreArtworkItems));"
                        + "const $V=$o1($P),$O=$P>=2024&&$nH($d.currentLocale)===\"rtl\","
                        + "$Y=$P===2026?$dt(async()=>{const{preloadSharedAssets:$W}=await import(\"./shared.js\");return $W}):Promise.resolve();"
                        + "if($P===2026){const $W=$o[0]?.subheading;$x=$W}"
                        + "function $Ce(){return $P===2026?$a[0]?.month:$p?.startMonth??$m?.month}"
                        + "const $arr=[...$P===2026?[$Pg($n[0],$V)]:[]];"
                        + "return $arr}"
                        + "const $zI={2023:$MR,2024:$cL,2025:$cH};async function $uH($t){{const{config:$e}=await $dt(async()=>{const{config:$n}=await import(\"./config-XYZ123.js\");return{config:$n}},__vite__mapDeps([1]));$zI[2026]=$e}return $zI[$t]??$MR}"
                        + "class $Hy{static async generateHighlightsSlides($e,$n,$o,$r){const $s=$uH($n);let $a=null,$l=null;$n===2026&&($a=this.loadCoverModule2026(),$l=this.loadModules2026()),$s.catch(()=>{});"
                        + "const $v=await $kO(),$h=await $s,$S=$tM($v,$o,$h);if($l&&$y){const{ShareSlide2026:$w}=await $l;return[$y,...$S,$w]}return $S}}"
                        + "function $NBe($n,$Pe,$k){$n(6,$Pe=!($k>=2026))}"
                        + "function $cTe($t,$n,$H,$h,$Oe){"
                        + "$t.d&&$n(21,$h=$H<2024);"
                        + "$t.m&&$H<2024&&$g&&($Oe.setPageData($Oe.getHighlightsDetailsPage($H)));"
                        + "const $s={canShareVideo:$H>=2024};"
                        + "const $c1=\"highlights-wrapper year--\"+$t[10]+\" svelte-4wni1l\";"
                        + "const $c2=\"highlights-wrapper year--\"+$t[10]+\" svelte-4wni1l\";"
                        + "return [$s,$c1,$c2]}"
                        + "function $TDe($L,$be){let $s=$L(\"div\"),$a=$be(\"2025\");let $d=$L(\"div\"),$u=$be(\"2025\");let $p=$L(\"div\"),$m=$be(\"2025\");return [$s,$a,$d,$u,$p,$m]}"
                        + "function $NNe($L){let $m=$L(\"div\"),$m.textContent=\"2024\";return $m}"
                        + "function $fLe($b,$n){$b($n,\"d\",\"M169 124foo bar h128v32zm276 4c-17 0 baz-46 11\")}"
                        + "const $ns=\"Apple Music Replay’25\";const $Ys=\"Apple Music Replay’24\";"
                        + "function $Ca(){return $xo($da)===2022?\"Apple Music Replay'22\":\"Apple Music Replay'23\"}"
                        + "class $O1{getValue($e){return this.translationMap.get($e)||null}}"
                        + "function $dates($m,$t){return [new Date(2025,$m),new Date(2025,$m),new Date(2025,$m),new Date(2025,$m),"
                        + "new Date(2024,$m),new Date(2024,$m),new Date(2024,$m),new Date(2024,$m),"
                        + "$t.listeningStreaks?.[0].lengthInDays,$t.listeningStreaks?.[0].lengthInDays]}";

        ReplayBundleRewriter.RewriteResult result = ReplayBundleRewriter.rewrite(synthetic);
        assertTrue("Expected rewrite to apply: " + result.summary(), result.applied);
        assertTrue(result.failedRules().isEmpty());
        assertTrue(result.output.contains("const __vhResolveStyle="));
        assertTrue(result.output.contains("[VoidhackReplay25] Patched Replay bundle active"));
        assertTrue(result.output.contains("const __vhS=__vhResolveStyle($y),$n=__vhS<=2023?2023:__vhS;"));
        assertTrue(result.output.contains("const $f=__vhResolveStyle($c)>=2024?$A:$B"));
        assertTrue(result.output.contains("globalThis.__vhReplayYear=$t.attributes.year"));
        assertTrue(result.output.contains("__vhResolveStyle($P)===2025&&($n?.length===0||$o?.length===0)?{summary:\"Summary_Alt\"}"));
        assertTrue(result.output.contains("const $V=$o1(__vhResolveStyle($P)),$O=__vhResolveStyle($P)>=2024&&"));
        assertTrue(result.output.contains("if(__vhS===2026){const{config:$e}=await"));
        assertTrue(result.output.contains("return $zI[__vhS]??$MR}"));
        assertTrue(result.output.contains("__vhS===2026&&($a=this.loadCoverModule2026(),$l=this.loadModules2026()),"));
        assertTrue(result.output.contains("$Pe=(globalThis.__vhReplayYear=$k,!(__vhResolveStyle($k)>=2026))"));
        assertTrue(result.output.contains("$n(21,$h=__vhResolveStyle($H)<2024)"));
        assertTrue(result.output.contains("&&__vhResolveStyle($H)<2024&&$g&&"));
        assertTrue(result.output.contains("canShareVideo:__vhResolveStyle($H)>=2024"));
        assertTrue(result.output.contains("(__vhResolveStyle($t[10]))"));
        assertTrue(result.output.contains("$m.textContent=String(globalThis.__vhReplayYear||2024)"));
        assertTrue(result.output.contains(ReplayBundleRewriter.REPLAY_26_SIX_GLYPH_PATH));
        assertTrue(result.output.contains("startsWith(\"AMWeb.Replay.25.\")"));
        assertTrue(result.output.contains("Apple Music Replay’\"+String(__y).slice(-2)"));
        assertTrue(result.output.contains("Apple Music Replay'\"+String($xo($da)||globalThis.__vhReplayYear||2023).slice(-2)"));
        assertFalse(result.output.contains("listeningStreaks?.[0].lengthInDays"));
        assertTrue(result.output.contains("listeningStreaks?.[0]?.lengthInDays"));
    }

    @Test
    public void fallsBackCleanlyWhenRequiredRulesMissing() {
        String broken = "console.log('unrelated bundle');";
        ReplayBundleRewriter.RewriteResult result = ReplayBundleRewriter.rewrite(broken);
        assertFalse(result.applied);
        assertEquals(broken, result.output);
        assertFalse(result.failedRules().isEmpty());
    }

    @Test
    public void rewritesLiveDownloadedBundleWhenPresent() throws Exception {
        File[] candidates = new File[]{
                new File(".local/replay-analysis/index.js"),
                new File("../.local/replay-analysis/index.js"),
        };
        File liveBundle = null;
        for (File candidate : candidates) {
            if (candidate.isFile()) {
                liveBundle = candidate;
                break;
            }
        }
        if (liveBundle == null) {
            return;
        }
        String original = new String(Files.readAllBytes(liveBundle.toPath()), StandardCharsets.UTF_8);
        ReplayBundleRewriter.RewriteResult result = ReplayBundleRewriter.rewrite(original);
        assertTrue("Live Replay bundle rewrite failed: " + result.summary(), result.applied);
        assertTrue(result.failedRules().isEmpty());
        assertTrue(result.output.contains("const __vhResolveStyle="));
        assertTrue(result.output.contains("if(__vhS===2026){const{config:"));
        assertTrue(result.output.contains("__vhS===2026&&("));
        assertTrue(result.output.contains("this.loadCoverModule2026()"));
        assertTrue(result.output.contains("canShareVideo:__vhResolveStyle("));
        assertTrue(result.output.contains(ReplayBundleRewriter.REPLAY_26_SIX_GLYPH_PATH));
        assertFalse(result.output.contains("listeningStreaks?.[0].lengthInDays"));
    }
}
