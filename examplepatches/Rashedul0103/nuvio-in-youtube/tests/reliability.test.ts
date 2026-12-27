import { test } from 'node:test';
import * as assert from 'node:assert/strict';

import { readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';

import { ANDROID_SOURCE_FILES, ANDROID_SOURCES_SNAPSHOT } from '../src/lib/androidSourcesSnapshot';
import { generateMorpheRepoFiles } from '../src/lib/morpheRepoGenerator';
import { addonSupportsResource, normalizeManifestUrl } from '../src/lib/stremioClient';
import { DEFAULT_PATCH_CONFIG } from '../src/lib/storage';

test('generated Morphe patch uses the lifecycle-backed launcher hook', () => {
  const files = generateMorpheRepoFiles({
    ...DEFAULT_PATCH_CONFIG,
    patchGroup: 'app.tubestream',
    placement: 'logo-slot',
    youtubeTargetVersion: '21.35.448',
  });

  const fingerprints = files.find(file => file.path.endsWith('/Fingerprints.kt'));
  const patch = files.find(file => file.path.endsWith('/StremioPatch.kt'));

  assert.ok(fingerprints, 'Fingerprints.kt should be generated');
  assert.ok(patch, 'StremioPatch.kt should be generated');
  assert.match(fingerprints.content, /MainActivityTargets/);
  assert.match(fingerprints.content, /WatchWhileActivity/);
  assert.doesNotMatch(fingerprints.content, /youtube_logo|toolbar_logo|TopBarLogoFingerprint/);
  assert.match(patch.content, /onHostActivityResume/);
  assert.match(patch.content, /invoke-static\/range \{p0 \.\. p0\}/);
  assert.match(patch.content, /Could not locate a supported YouTube lifecycle method/);
  assert.doesNotMatch(patch.content, /TopBarLogoFingerprint|TopBarMenuFingerprint|YouMenuEntryFingerprint/);
});

test('generated Android manifest is present for Gradle manifest processing', () => {
  const files = generateMorpheRepoFiles(DEFAULT_PATCH_CONFIG);
  const manifest = files.find(file => file.path === 'extensions/stremio/src/main/AndroidManifest.xml');
  assert.ok(manifest);
  assert.match(manifest.content, /<manifest\s*\/>/);
});

test('manifest URL normalization accepts Stremio links and appends manifest.json', () => {
  assert.equal(
    normalizeManifestUrl('stremio://example.com/addon'),
    'https://example.com/addon/manifest.json'
  );
  assert.equal(
    normalizeManifestUrl('https://example.com/addon/manifest.json'),
    'https://example.com/addon/manifest.json'
  );
});

test('addon resource matching respects resource type and id prefixes', () => {
  const manifest = {
    id: 'test.addon',
    version: '1.0.0',
    name: 'Test Addon',
    types: ['movie', 'series'],
    resources: [
      { name: 'stream', types: ['movie'], idPrefixes: ['tt'] },
      'catalog',
    ],
  };

  assert.equal(addonSupportsResource(manifest, 'stream', 'movie', 'tt123'), true);
  assert.equal(addonSupportsResource(manifest, 'stream', 'series', 'tt123'), false);
  assert.equal(addonSupportsResource(manifest, 'stream', 'movie', 'kitsu:123'), false);
  assert.equal(addonSupportsResource(manifest, 'catalog', 'series'), true);
});

test('generated Android templates keep redirect guards and truthful subtitle controls', () => {
  const files = generateMorpheRepoFiles(DEFAULT_PATCH_CONFIG);
  const client = files.find(file => file.path.endsWith('/StremioClient.java'));
  const poster = files.find(file => file.path.endsWith('/PosterLoader.java'));
  const player = files.find(file => file.path.endsWith('/YouTubeStyledPlayerActivity.java'));

  assert.ok(client, 'StremioClient.java should be generated');
  assert.ok(poster, 'PosterLoader.java should be generated');
  assert.ok(player, 'YouTubeStyledPlayerActivity.java should be generated');
  assert.match(client.content, /isSafeRedirectTarget/);
  assert.match(client.content, /Blocked HTTPS-to-HTTP addon redirect/);
  assert.match(poster.content, /setInstanceFollowRedirects\(false\)/);
  assert.match(poster.content, /isSafeRedirectTarget/);
  assert.match(player.content, /private String formatMs\(long ms\)/);
  assert.match(player.content, /subtitleDelayMs/);
  assert.match(player.content, /Sync delay/);
  assert.match(player.content, /openSubtitleDelayMenu/);
  assert.match(player.content, /shiftSubtitleTimestamps/);
});

test('Android sources snapshot matches morphe-patch Java files byte-for-byte', () => {
  const sourceDir = join(
    process.cwd(),
    'morphe-patch/extensions/stremio/src/main/java/app/tubestream/extension/stremio'
  );
  const diskFiles = readdirSync(sourceDir).filter((f) => f.endsWith('.java')).sort();
  assert.deepEqual([...ANDROID_SOURCE_FILES], diskFiles);
  for (const name of diskFiles) {
    const diskContent = readFileSync(join(sourceDir, name), 'utf8').replace(/\r\n/g, '\n');
    const snapContent = ANDROID_SOURCES_SNAPSHOT[name as keyof typeof ANDROID_SOURCES_SNAPSHOT];
    assert.equal(snapContent, diskContent, `${name} snapshot drifted from morphe-patch source`);
  }
});


test('generated standalone ExoPlayer matches the optimized SurfaceView player', () => {
  const files = generateMorpheRepoFiles({
    ...DEFAULT_PATCH_CONFIG,
    playerMode: 'v1-standalone',
    patchGroup: 'app.tubestream',
  });
  const player = files.find(file => file.path.endsWith('/YouTubeStyledPlayerActivity.java'));

  assert.ok(player, 'YouTubeStyledPlayerActivity.java should be generated');
  assert.match(player.content, /new SurfaceView\(this\)/);
  assert.match(player.content, /DefaultLoadControl/);
  assert.match(player.content, /int bufferForPlaybackMs = 1_500;/);
  assert.match(player.content, /int bufferAfterRebufferMs = 3_000;/);
  assert.match(player.content, /setBufferDurationsMs\(minBufferMs, maxBufferMs, bufferForPlaybackMs, bufferAfterRebufferMs\)/);
  assert.match(player.content, /targetBufferBytes = \(lowRamDevice \? 48 : 96\) \* 1024 \* 1024;/);
  assert.match(player.content, /\.setTargetBufferBytes\(targetBufferBytes\)/);
  assert.match(player.content, /setHandleAudioBecomingNoisy\(true\)/);
  assert.match(player.content, /syncUiTicker\(\)/);
  assert.match(player.content, /main\.postDelayed\(this, 15_000L\)/);
  assert.match(player.content, /buildCenterControls\(\)/);
  assert.doesNotMatch(player.content, /androidx\.media3\.ui\.PlayerView/);
  assert.doesNotMatch(player.content, /playerView\.setPlayer\(player\)/);

  const gradle = files.find(file => file.path === 'extensions/stremio/build.gradle.kts');
  const versions = files.find(file => file.path === 'gradle/libs.versions.toml');
  assert.ok(gradle, 'Android extension Gradle file should be generated');
  assert.ok(versions, 'Gradle version catalog should be generated');
  assert.doesNotMatch(gradle.content, /media3\.ui/);
  assert.doesNotMatch(versions.content, /media3-ui/);
});

test('generated Android sources include configurable Instant Play rules and fallback', () => {
  const files = generateMorpheRepoFiles(DEFAULT_PATCH_CONFIG);
  const store = files.find(file => file.path.endsWith('/LibraryStore.java'));
  const activity = files.find(file => file.path.endsWith('/StremioActivity.java'));

  assert.ok(store, 'LibraryStore.java should be generated');
  assert.ok(activity, 'StremioActivity.java should be generated');
  assert.match(store.content, /getInstantPlayEnabled\(\)/);
  assert.match(store.content, /getInstantPlayScope\(\)/);
  assert.match(store.content, /getInstantPlayQualities\(\)/);
  assert.match(store.content, /getInstantPlayMinQuality\(\)/);
  assert.match(store.content, /getInstantPlayMaxSizeGbDouble\(\)/);
  assert.match(store.content, /getInstantPlayMaxSizeGb\(\)/);
  assert.match(store.content, /getInstantPlayAddons\(\)/);
  assert.match(store.content, /getInstantPlayAddon\(\)/);
  assert.match(store.content, /getInstantPlayWifiOnly\(\)/);
  assert.match(store.content, /"instantPlayQualities"/);
  assert.match(store.content, /"instantPlayAddons"/);
  assert.match(store.content, /"instantPlayEnabled"/);
  assert.match(activity.content, /Instant Play \(Skip Details\)/);
  assert.match(activity.content, /Applicable qualities/);
  assert.match(activity.content, /showCustomMaxSizeDialog\(/);
  assert.match(activity.content, /sortInstantPlayCandidates\(/);
  assert.match(activity.content, /matchesInstantPlayRules\(/);
  assert.match(activity.content, /shouldInstantPlay\(/);
  assert.match(activity.content, /fallbackToDetailsFromInstantPlay\(/);
  assert.match(activity.content, /isOnUnmeteredNetwork\(/);
});

