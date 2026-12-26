import importlib.util
import hashlib
import io
import json
import re
import struct
import sys
import tempfile
import textwrap
import unittest
import zipfile
from pathlib import Path
from unittest import mock


MODULE_PATH = Path(__file__).with_name("sync_upstream.py")
SPEC = importlib.util.spec_from_file_location("sync_upstream", MODULE_PATH)
assert SPEC is not None and SPEC.loader is not None
sync_upstream = importlib.util.module_from_spec(SPEC)
sys.modules[SPEC.name] = sync_upstream
SPEC.loader.exec_module(sync_upstream)


DUAL_STREAM_ACCESSORS = (
    "        public boolean usesSabr() {\n"
    "            return client.requireSABR;\n"
    "        }\n"
    "\n"
    "        public String clientUserAgent() {\n"
    "            return client.userAgent;\n"
    "        }\n"
)
sign_in_ours = "                             ClientType client) {\n" + DUAL_STREAM_ACCESSORS
SIGN_IN_RECORD = "                             ClientType client, boolean signedIn) {\n"
SIGN_IN_CONFLICT = "<<<<<<< HEAD\n" + sign_in_ours + "=======\n" + SIGN_IN_RECORD + ">>>>>>> v2.4.0-dev.12\n"

LEGACY_PREFERRED_CLIENT = "        ClientType preferredClient = clients[0];\n"
PREFERRED_CLIENT = (
    "        // The preferred client is not in the client order if it is skipped.\n"
    "        ClientType preferredClient = SpoofVideoStreamsPatch.getPreferredClient();\n"
)
PREFERRED_CLIENT_CONFLICT = "<<<<<<< HEAD\n" + LEGACY_PREFERRED_CLIENT + "=======\n" + PREFERRED_CLIENT + ">>>>>>> v2.4.0-dev.11\n"


class SyncUpstreamTests(unittest.TestCase):
    def test_dev2412_streaming_keeps_sign_in_and_dual_accessors(self):
        before, after = "    public record StreamData(\n", "    }\n"
        self.assertEqual(
            sync_upstream.merge_streaming_data_request_dev2412(before + SIGN_IN_CONFLICT + after),
            before + SIGN_IN_RECORD + DUAL_STREAM_ACCESSORS + after,
        )
        for invalid in (SIGN_IN_CONFLICT.replace("signedIn", "unknown"), SIGN_IN_CONFLICT + "<<<<<<< extra\n"):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev2412(invalid)

    def test_stable240_streaming_combines_both_reviewed_hunks(self):
        middle = "    }\n    // Complete the Base64 response before decoding.\n"
        unchanged = "        if (directStreamsOnly || isDownload) return null;\n"
        source = SIGN_IN_CONFLICT + middle + unchanged + PREFERRED_CLIENT_CONFLICT
        self.assertEqual(
            sync_upstream.merge_streaming_data_request_stable240(source),
            SIGN_IN_RECORD + DUAL_STREAM_ACCESSORS + middle + unchanged + PREFERRED_CLIENT,
        )
        for invalid in (
            SIGN_IN_CONFLICT,
            PREFERRED_CLIENT_CONFLICT + SIGN_IN_CONFLICT,
            source.replace("signedIn", "unknown"),
            source.replace("getPreferredClient()", "getOtherClient()"),
            source + PREFERRED_CLIENT_CONFLICT,
            source + "<<<<<<< extra\n",
        ):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_stable240(invalid)

    def test_dev2508_streaming_keeps_direct_audio_out_of_the_final_retry(self):
        fixture = MODULE_PATH.parent / "fixtures" / "StreamingDataRequest-dev2508-conflicts.txt"
        # Prefix conflict markers in the fixture so git diff --check accepts it.
        source = "".join(line.removeprefix("|") for line in fixture.read_text(encoding="utf-8").splitlines(keepends=True))
        after = "        if (isDownload) {\n"
        merged = sync_upstream.merge_streaming_data_request_dev2508(source + after)
        self.assertIn("ClientType[] clients = clientOrder;", merged)
        self.assertIn("String signedOutLoginRequiredVisitorId = null;", merged)
        self.assertIn(
            '        if (directStreamsOnly) {\n'
            '            Logger.printInfo(() -> "No direct stream client succeeded");\n'
            '            return null;\n'
            '        }\n\n'
            '        // Every client failed',
            merged,
        )
        self.assertIn("PreferredClientCheck.onStreamsFetched(videoId, false, clientType);", merged)
        self.assertTrue(merged.endswith(after))
        for invalid in (
            source.replace("clients = clientOrder", "clients = unknown"),
            source.replace("if (directStreamsOnly)", "if (unknown)"),
            source + source,
            source + "<<<<<<< extra\n",
        ):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev2508(invalid)

    def test_dev2602_playback_counter_excludes_direct_audio_and_downloads(self):
        source = (
            "        if (!isDownload) playbackFetchesInProgress.incrementAndGet();\n"
            "        this.future = Utils.submitOnBackgroundThread(() -> {\n"
            "<<<<<<< HEAD\n"
            "            if (!isDownload && !directStreamsOnly) passFetchGate(videoId);\n"
            "            return fetch(resolveVideoIdToFetch(videoId), playerHeaders,\n"
            "                    includeVideoDetails, clientOrder, isDownload, directStreamsOnly);\n"
            "=======\n"
            "            try {\n"
            "                if (!isDownload) passFetchGate(videoId);\n"
            "                return fetch(resolveVideoIdToFetch(videoId), playerHeaders, includeVideoDetails,\n"
            "                        clientOrder, isDownload);\n"
            "            } finally {\n"
            "                if (!isDownload) playbackFetchesInProgress.decrementAndGet();\n"
            "            }\n"
            ">>>>>>> v2.6.0-dev.2\n"
            "        });\n"
        )
        merge = sync_upstream.merge_streaming_data_request_dev2602
        self.assertEqual(
            merge(source),
            "        final boolean isPlaybackFetch = !isDownload && !directStreamsOnly;\n"
            "        if (isPlaybackFetch) playbackFetchesInProgress.incrementAndGet();\n"
            "        this.future = Utils.submitOnBackgroundThread(() -> {\n"
            "            try {\n"
            "                if (isPlaybackFetch) passFetchGate(videoId);\n"
            "                return fetch(resolveVideoIdToFetch(videoId), playerHeaders, includeVideoDetails,\n"
            "                        clientOrder, isDownload, directStreamsOnly);\n"
            "            } finally {\n"
            "                if (isPlaybackFetch) playbackFetchesInProgress.decrementAndGet();\n"
            "            }\n"
            "        });\n",
        )
        for invalid in (
            source.replace("incrementAndGet", "getAndIncrement"),
            source.replace("decrementAndGet", "getAndDecrement"),
            source.replace("directStreamsOnly);", "false);"),
            source + source,
        ):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                merge(invalid)

    def test_dev2703_streaming_keeps_direct_stream_parameters_without_resolver(self):
        ours = (
            "                if (isPlaybackFetch) passFetchGate(videoId);\n"
            "                return fetch(resolveVideoIdToFetch(videoId), playerHeaders, includeVideoDetails,\n"
            "                        clientOrder, isDownload, directStreamsOnly);\n"
        )
        theirs = (
            "                if (!isDownload) passFetchGate(videoId);\n"
            "                return fetch(videoId, playerHeaders, includeVideoDetails,\n"
            "                        clientOrder, isDownload);\n"
        )
        conflict = "<<<<<<< HEAD\n" + ours + "=======\n" + theirs + ">>>>>>> v2.7.0-dev.3\n"
        before = "        this.future = Utils.submitOnBackgroundThread(() -> {\n            try {\n"
        after = "            } finally {\n"
        merge = sync_upstream.merge_streaming_data_request_dev2703
        self.assertEqual(
            merge(before + conflict + after),
            before
            + "                if (isPlaybackFetch) passFetchGate(videoId);\n"
            + "                return fetch(videoId, playerHeaders, includeVideoDetails,\n"
            + "                        clientOrder, isDownload, directStreamsOnly);\n"
            + after,
        )
        for invalid in (
            conflict.replace("isPlaybackFetch", "needsPlayback"),
            conflict + conflict,
        ):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                merge(invalid)

    def test_dev2602_patch_build_keeps_both_imports_and_metadata(self):
        dual_import = "import java.util.Properties\n"
        zopfli_imports = (
            "import com.googlecode.pngtastic.core.processing.zopfli.Options as ZopfliOptions\n"
            "import com.googlecode.pngtastic.core.processing.zopfli.Zopfli\n"
        )
        conflict = "<<<<<<< HEAD\n" + dual_import + "=======\n" + zopfli_imports + ">>>>>>> v2.6.0-dev.2\n"
        after = (
            'val dualVoTIdentity = providers.fileContents(layout.projectDirectory.file("dual-vot.properties"))\n'
            'val zopfliIterations = providers.gradleProperty("zopfliIterations").map(String::toInt)\n'
        )
        merge = sync_upstream.merge_dev2602_patch_build
        self.assertEqual(merge(conflict + after), dual_import + zopfli_imports + after)
        for invalid in (
            conflict.replace("java.util.Properties", "java.util.Map"),
            conflict.replace("ZopfliOptions", "OtherOptions"),
            conflict + conflict,
        ):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                merge(invalid)

    def test_reviewed_resolvers_reject_unknown_blob_at_each_stage(self):
        for path, expected, resolve in (
            (sync_upstream.STREAMING_DATA_REQUEST_PATH,
             sync_upstream.STREAMING_DATA_REQUEST_STABLE240_CONFLICT_BLOBS,
             sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_PATH,
             sync_upstream.STREAMING_DATA_REQUEST_DEV2602_CONFLICT_BLOBS,
             sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_PATH,
             sync_upstream.STREAMING_DATA_REQUEST_DEV2703_CONFLICT_BLOBS,
             sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_PATH,
             sync_upstream.STREAMING_DATA_REQUEST_STABLE270_CONFLICT_BLOBS,
             sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.DEV148_SETTINGS_PATH, sync_upstream.STABLE240_SETTINGS_CONFLICT_BLOBS,
             sync_upstream.resolve_dev2411_settings_conflict),
            (sync_upstream.DEV247_PATCH_BUILD_PATH, sync_upstream.STABLE240_PATCH_BUILD_CONFLICT_BLOBS,
             sync_upstream.resolve_patch_build_conflict),
            (sync_upstream.DEV247_PATCH_BUILD_PATH, sync_upstream.DEV2602_PATCH_BUILD_CONFLICT_BLOBS,
             sync_upstream.resolve_patch_build_conflict),
            (sync_upstream.DUAL_YANDEX_ARRAYS_PATH, sync_upstream.STABLE240_ARRAYS_CONFLICT_BLOBS,
             sync_upstream.resolve_dual_yandex_arrays_conflict),
        ):
            for stage in range(3):
                blobs = list(expected)
                blobs[stage] = "0" * 40
                with (
                    self.subTest(path=path, stage=stage + 1),
                    mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                    mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                    mock.patch.object(sync_upstream, "run") as run,
                ):
                    resolve()
                    run.assert_not_called()

    def test_dev2412_overlay_accounts_for_native_mute_and_keeps_dual_api(self):
        ours = (
            "            final float xOffset = (int) (source.getX()\n"
            "                    - (buttonNumber * (spacingPercentage * source.getWidth())));\n"
        )
        theirs = (
            "            final float buttonSpacing = spacingPercentage * source.getWidth();\n"
            "            // The buttons after the mute button continue from its left, and a button in the place\n"
            "            // of the hidden fullscreen button stays there.\n"
            "            final float xOffset = muteButton != null && buttonNumber > 0\n"
            "                    ? (int) (muteButton.getX() - buttonNumber * buttonSpacing)\n"
            "                    : (int) (source.getX() - buttonNumber * buttonSpacing);\n"
            "\n"
        )
        conflict = "<<<<<<< HEAD\n" + ours + "=======\n" + theirs + ">>>>>>> v2.4.0-dev.12\n"
        before = "            View muteButton = getShownMuteButton();\n"
        after = "    public static <T extends ImageView> T addButton(View sourceButton,\n"
        path = sync_upstream.DEV2412_PLAYER_OVERLAY_PATH
        blobs = sync_upstream.DEV2412_PLAYER_OVERLAY_CONFLICT_BLOBS
        with (mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
              mock.patch.object(sync_upstream, "ROOT") as root,
              mock.patch.object(sync_upstream, "run") as run):
            destination = root.__truediv__.return_value
            destination.read_text.return_value = before + conflict + after
            sync_upstream.resolve_dev2412_player_overlay_conflict()
            destination.write_text.assert_called_once_with(
                before + theirs + after, encoding="utf-8", newline=""
            )
            run.assert_called_once_with("git", "add", "--", path)

            destination.read_text.return_value = conflict.replace("buttonNumber > 0", "buttonNumber >= 0")
            with mock.patch.object(sync_upstream, "output_of", side_effect=blobs):
                with self.assertRaises(sync_upstream.SyncError):
                    sync_upstream.resolve_dev2412_player_overlay_conflict()

    def test_dev2411_streaming_prefers_configured_client_only_for_playback_failure(self):
        prefix = "        if (directStreamsOnly) return null;\n        if (isDownload) return null;\n"
        suffix = "        if (!preferredClient.supportsOAuth2) {\n"
        self.assertEqual(
            sync_upstream.merge_streaming_data_request_dev2411(prefix + PREFERRED_CLIENT_CONFLICT + suffix),
            prefix + PREFERRED_CLIENT + suffix,
        )
        for invalid in (PREFERRED_CLIENT_CONFLICT.replace(LEGACY_PREFERRED_CLIENT, "changed\n"), PREFERRED_CLIENT_CONFLICT + PREFERRED_CLIENT_CONFLICT):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev2411(invalid)

    def test_dev2411_settings_keep_ghost_mode_and_dual_yandex(self):
        fixture = MODULE_PATH.parent / "fixtures/Settings-dev2411-conflict.txt"
        conflict = textwrap.dedent(fixture.read_text(encoding="utf-8"))
        ours, theirs = re.fullmatch(
            r"(?ms)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n", conflict
        ).groups()
        self.assertIn("DUAL_VOT_YANDEX_ENABLED", ours)
        self.assertIn("GHOST_PLAY_HISTORY_LIMIT", theirs)
        prefix, suffix = "before\n", "after\n"
        path = sync_upstream.DEV148_SETTINGS_PATH
        blobs = sync_upstream.DEV2411_SETTINGS_CONFLICT_BLOBS
        with (mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
              mock.patch.object(sync_upstream, "ROOT") as root,
              mock.patch.object(sync_upstream, "run") as run):
            destination = root.__truediv__.return_value
            destination.read_text.return_value = prefix + conflict + suffix
            sync_upstream.resolve_dev2411_settings_conflict()
            destination.write_text.assert_called_once_with(
                prefix + ours + "\n" + theirs + suffix, encoding="utf-8", newline=""
            )
            run.assert_called_once_with("git", "add", "--", path)

            destination.read_text.return_value = conflict.replace(" // Ghost mode", " // Unknown")
            with mock.patch.object(sync_upstream, "output_of", side_effect=blobs):
                with self.assertRaises(sync_upstream.SyncError):
                    sync_upstream.resolve_dev2411_settings_conflict()

    def test_dev2509_settings_keep_yandex_with_the_relocated_morphe_settings(self):
        fixture = MODULE_PATH.parent / "fixtures/Settings-dev2509-conflict.txt"
        conflict = textwrap.dedent(fixture.read_text(encoding="utf-8"))
        ours, theirs = re.fullmatch(
            r"(?ms)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n", conflict
        ).groups()
        dual = ours[ours.index("    // Dual VoT - Yandex engine."):ours.index("\n    // Ghost mode")]
        self.assertIn("DUAL_VOT_YANDEX_ENABLED", dual)
        self.assertIn("DUAL_VOT_YANDEX_OAUTH_TOKEN", dual)
        self.assertIn("PLAYER_OVERLAY_OPACITY", theirs)
        prefix = "class Settings {\n"
        moved = "    // Ghost mode (General)\n\n    // Voice over translation (Video)\n"
        anchor = (
            '    public static final BooleanSetting VOT_HIDE_EXPORT_WARNING = '
            'new BooleanSetting("morphe_vot_hide_export_warning", FALSE, false, false);\n'
        )
        suffix = "\n    // Migration\n}\n"
        source = prefix + conflict + moved + anchor + suffix
        path = sync_upstream.DEV148_SETTINGS_PATH
        mute = '    public static final BooleanSetting MUTE_VIDEO_BUTTON = '
        do_not_remember_loop = (
            '    public static final BooleanSetting DO_NOT_REMEMBER_LOOP_VIDEO = '
            'new BooleanSetting("morphe_do_not_remember_loop_video", FALSE, parent(LOOP_VIDEO_BUTTON));\n'
        )
        updated_source = source.replace(mute, do_not_remember_loop + mute)
        updated_theirs = theirs.replace(mute, do_not_remember_loop + mute)
        for blobs, conflicted, overlay_settings in (
            (sync_upstream.DEV2509_SETTINGS_CONFLICT_BLOBS, source, theirs),
            (sync_upstream.DEV2510_SETTINGS_CONFLICT_BLOBS, updated_source, updated_theirs),
            (sync_upstream.STABLE250_SETTINGS_CONFLICT_BLOBS, updated_source, updated_theirs),
        ):
            with (self.subTest(upstream_blob=blobs[2]),
                  mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                  mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                  mock.patch.object(sync_upstream, "ROOT") as root,
                  mock.patch.object(sync_upstream, "run") as run):
                destination = root.__truediv__.return_value
                destination.read_text.return_value = conflicted
                sync_upstream.resolve_dev2509_settings_conflict()
                destination.write_text.assert_called_once_with(
                    prefix + overlay_settings + moved + anchor + "\n" + dual + suffix,
                    encoding="utf-8", newline="",
                )
                run.assert_called_once_with("git", "add", "--", path)

        dev9_sides = sync_upstream.DEV2509_SETTINGS_CONFLICT_SIDES[
            sync_upstream.DEV2509_SETTINGS_CONFLICT_BLOBS
        ]
        for invalid in (
            source.replace("PLAYER_OVERLAY_OPACITY", "UNKNOWN_OVERLAY_OPACITY"),
            source.replace(anchor, ""),
            source.replace(anchor, anchor * 2),
            source + conflict,
            updated_source,
        ):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_dev2509_settings_conflict(invalid, dev9_sides)

    def test_yandex_oauth_dialog_migration_requires_both_reviewed_blobs(self):
        new_dialog = "423ff86e619085f567f21556a1cbc947500ae347"
        old_preference = "c22d2b486d1674dbffe856bd410d5c521719543a"
        patch = ".github/scripts/migrations/yandex-oauth-custom-dialog-builder.patch"
        for blobs, should_apply in (
            ((new_dialog, old_preference), True),
            (("0" * 40, old_preference), False),
            ((new_dialog, "0" * 40), False),
        ):
            with (self.subTest(blobs=blobs),
                  mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                  mock.patch.object(sync_upstream, "run") as run):
                sync_upstream.migrate_yandex_oauth_dialogs()
                if should_apply:
                    run.assert_called_once_with("git", "apply", "--index", patch)
                else:
                    run.assert_not_called()

    def test_yandex_slide_dialog_migrates_only_reviewed_api_and_caller(self):
        dialog = "31abd057dd26a44ac9082fe311876faab28cb30e"
        caller = "cadf25e58138409ed61f9884091f10931ce5dd8b"
        source = (
            "import static app.morphe.extension.youtube.videoplayer.LegacyPlayerControlButton.fadeInDuration;\n"
            "SheetBottomDialog.createSlideDialog(context, mainLayout, fadeInDuration);\n"
            "dialog.show();\n"
        )
        for blobs, should_migrate in (
            ((dialog, caller), True),
            (("0" * 40,), False),
            ((dialog, "0" * 40), False),
        ):
            with (self.subTest(blobs=blobs),
                  mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                  mock.patch.object(sync_upstream, "run") as run,
                  mock.patch.object(sync_upstream, "ROOT") as root):
                path = root.__truediv__.return_value
                path.read_text.return_value = source
                sync_upstream.migrate_yandex_slide_dialog()
                if should_migrate:
                    path.write_text.assert_called_once_with(
                        "SheetBottomDialog.createSlideDialog(context, mainLayout);\ndialog.show();\n",
                        encoding="utf-8", newline="",
                    )
                    self.assertEqual(run.call_args.args[:3], ("git", "add", "--"))
                else:
                    path.write_text.assert_not_called()
                    run.assert_not_called()

    def test_potoken_reset_migration_restores_dual_cache_reset(self):
        removed_blob = "c664ab0a1f4595d02fb13c992a075501ed9aa53b"
        anchor = (
            "    private static final Map<String, PoTokenResult> poTokenResults = Collections.synchronizedMap(\n"
            "            Utils.createSizeRestrictedMap(MAX_CACHED_PO_TOKENS));\n"
            "\n"
            "    private PoTokenManager() {\n"
            "    }\n"
        )
        source = anchor + "\n    /**\n"
        expected = (
            anchor
            + "\n    public static void reset() {\n"
            + "        poTokenResults.clear();\n"
            + "    }\n"
            + "\n    /**\n"
        )
        for blob, should_migrate in (
            (removed_blob, True),
            ("0" * 40, False),
        ):
            with (self.subTest(blob=blob),
                  mock.patch.object(sync_upstream, "output_of", return_value=blob),
                  mock.patch.object(sync_upstream, "run") as run,
                  mock.patch.object(sync_upstream, "ROOT") as root):
                path = root.__truediv__.return_value
                path.read_text.return_value = source
                sync_upstream.migrate_potoken_reset()
                if should_migrate:
                    path.write_text.assert_called_once_with(
                        expected, encoding="utf-8", newline=""
                    )
                    run.assert_called_once_with(
                        "git", "add", "--", sync_upstream.POTOKEN_MANAGER_PATH
                    )
                else:
                    path.write_text.assert_not_called()
                    run.assert_not_called()
        for invalid in (source.replace(anchor, ""), expected):
            with (self.subTest(invalid=invalid),
                  mock.patch.object(sync_upstream, "output_of", return_value=removed_blob),
                  mock.patch.object(sync_upstream, "run"),
                  mock.patch.object(sync_upstream, "ROOT") as root,
                  self.assertRaises(sync_upstream.SyncError)):
                root.__truediv__.return_value.read_text.return_value = invalid
                sync_upstream.migrate_potoken_reset()

    def test_dev237_streaming_keeps_dual_clients_without_obsolete_web_skip(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev237-conflicts.txt").read_text(
            encoding="utf-8"
        )
        prefix, suffix = "unchanged Dual direct fetch\n", "unchanged upstream web retry\n"
        merged = sync_upstream.merge_streaming_data_request_dev237(prefix + conflict + suffix)
        self.assertEqual(merged, prefix
                         + "        for (ClientType clientType : clients) {\n"
                         + "            if (skipClient(clientType)) {\n"
                         + suffix)
        ours, theirs = re.findall(
            r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n", conflict, re.DOTALL
        )[0]
        for invalid in ("", conflict + conflict, conflict + "<<<<<<< extra\n",
                        conflict.replace(ours, ours + "changed ours\n"),
                        conflict.replace(theirs, theirs + "changed theirs\n")):
            with self.subTest(invalid=invalid[:60]), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev237(invalid)

    def test_dev237_resolver_rejects_unknown_blob_at_every_stage(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev237-conflicts.txt").read_text(
            encoding="utf-8"
        )
        path = sync_upstream.STREAMING_DATA_REQUEST_PATH
        destination, root = mock.Mock(), mock.Mock()
        destination.read_text.return_value = conflict
        root.__truediv__ = mock.Mock(return_value=destination)
        blobs = sync_upstream.STREAMING_DATA_REQUEST_DEV237_CONFLICT_BLOBS
        with (mock.patch.object(sync_upstream, "ROOT", root),
              mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
              mock.patch.object(sync_upstream, "run") as run):
            sync_upstream.resolve_streaming_data_request_conflict()
            destination.write_text.assert_called_once_with(
                sync_upstream.merge_streaming_data_request_dev237(conflict), encoding="utf-8", newline="")
            run.assert_called_once_with("git", "add", "--", path)
        for stage in range(3):
            unknown = list(blobs)
            unknown[stage] = "unknown"
            destination.reset_mock()
            with (self.subTest(stage=stage + 1),
                  mock.patch.object(sync_upstream, "ROOT", root),
                  mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                  mock.patch.object(sync_upstream, "output_of", side_effect=unknown),
                  mock.patch.object(sync_upstream, "run") as run):
                sync_upstream.resolve_streaming_data_request_conflict()
                destination.write_text.assert_not_called()
                run.assert_not_called()

    def test_dev234_streaming_keeps_dual_clients_and_web_fallback(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev234-conflicts.txt").read_text(
            encoding="utf-8"
        )
        prefix, suffix = "unchanged Dual direct fetch\n", "unchanged upstream web session\n"
        merged = sync_upstream.merge_streaming_data_request_dev234(prefix + conflict + suffix)
        self.assertEqual(merged, prefix
                         + "        for (ClientType clientType : clients) {\n"
                         + "            if (skipClient(clientType) || skipWebClient(clientType, videoId)) {\n"
                         + suffix)
        ours, theirs = re.findall(
            r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n", conflict, re.DOTALL
        )[0]
        for invalid in ("", conflict + conflict, conflict + "<<<<<<< extra\n",
                        conflict.replace(ours, ours + "changed ours\n"),
                        conflict.replace(theirs, theirs + "changed theirs\n")):
            with self.subTest(invalid=invalid[:60]), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev234(invalid)

    def test_dev234_and_dev235_resolver_reject_unknown_blob_at_every_stage(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev234-conflicts.txt").read_text(
            encoding="utf-8"
        )
        path = sync_upstream.STREAMING_DATA_REQUEST_PATH
        for blobs in (sync_upstream.STREAMING_DATA_REQUEST_DEV234_CONFLICT_BLOBS,
                      sync_upstream.STREAMING_DATA_REQUEST_DEV235_CONFLICT_BLOBS):
            destination, root = mock.Mock(), mock.Mock()
            destination.read_text.return_value = conflict
            root.__truediv__ = mock.Mock(return_value=destination)
            with (self.subTest(blobs=blobs),
                  mock.patch.object(sync_upstream, "ROOT", root),
                  mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                  mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                  mock.patch.object(sync_upstream, "run") as run):
                sync_upstream.resolve_streaming_data_request_conflict()
                destination.write_text.assert_called_once_with(
                    sync_upstream.merge_streaming_data_request_dev234(conflict), encoding="utf-8", newline="")
                run.assert_called_once_with("git", "add", "--", path)
            for stage in range(3):
                unknown = list(blobs)
                unknown[stage] = "unknown"
                destination.reset_mock()
                with (self.subTest(blobs=blobs, stage=stage + 1),
                      mock.patch.object(sync_upstream, "ROOT", root),
                      mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                      mock.patch.object(sync_upstream, "output_of", side_effect=unknown),
                      mock.patch.object(sync_upstream, "run") as run):
                    sync_upstream.resolve_streaming_data_request_conflict()
                    destination.write_text.assert_not_called()
                    run.assert_not_called()

    def test_dev230_streaming_keeps_playback_gate_and_independent_direct_audio(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev230-conflicts.txt").read_text(
            encoding="utf-8"
        )
        prefix, suffix = "unchanged Dual API\n", "unchanged upstream lifecycle\n"
        merged = sync_upstream.merge_streaming_data_request_dev230(prefix + conflict + suffix)
        ours, theirs = re.findall(
            r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n", conflict, re.DOTALL
        )[0]
        gate = theirs[:theirs.index("    private StreamingDataRequest(")]
        self.assertIn(gate, merged)  # Includes volatile setter and exception handling.
        self.assertTrue(merged.startswith(prefix + gate))
        self.assertTrue(merged.endswith(suffix))
        self.assertIn("boolean directStreamsOnly", merged)
        self.assertIn("if (!isDownload && !directStreamsOnly) passFetchGate(videoId);", merged)
        self.assertLess(merged.index("passFetchGate(videoId);"), merged.index("return fetch("))
        self.assertIn("includeVideoDetails, clientOrder, isDownload, directStreamsOnly);", merged)
        self.assertNotIn("<<<<<<<", merged)
        for invalid in ("", conflict + conflict, conflict + "<<<<<<< extra\n",
                        conflict.replace(ours, ours + "changed ours\n"),
                        conflict.replace(theirs, theirs + "changed theirs\n")):
            with self.subTest(invalid=invalid[:60]), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev230(invalid)

    def test_dev230_and_stable230_resolvers_reject_unknown_blob_at_every_stage(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev230-conflicts.txt").read_text(
            encoding="utf-8"
        )
        path = sync_upstream.STREAMING_DATA_REQUEST_PATH
        for blobs in (sync_upstream.STREAMING_DATA_REQUEST_DEV230_CONFLICT_BLOBS,
                      sync_upstream.STREAMING_DATA_REQUEST_STABLE230_CONFLICT_BLOBS):
            destination, root = mock.Mock(), mock.Mock()
            destination.read_text.return_value = conflict
            root.__truediv__ = mock.Mock(return_value=destination)
            with (self.subTest(blobs=blobs),
                  mock.patch.object(sync_upstream, "ROOT", root),
                  mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                  mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                  mock.patch.object(sync_upstream, "run") as run):
                sync_upstream.resolve_streaming_data_request_conflict()
                destination.write_text.assert_called_once_with(
                    sync_upstream.merge_streaming_data_request_dev230(conflict), encoding="utf-8", newline="")
                run.assert_called_once_with("git", "add", "--", path)
            for stage in range(3):
                unknown = list(blobs)
                unknown[stage] = "unknown"
                destination.reset_mock()
                with (self.subTest(blobs=blobs, stage=stage + 1),
                      mock.patch.object(sync_upstream, "ROOT", root),
                      mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                      mock.patch.object(sync_upstream, "output_of", side_effect=unknown),
                      mock.patch.object(sync_upstream, "run") as run):
                    sync_upstream.resolve_streaming_data_request_conflict()
                    destination.write_text.assert_not_called()
                    run.assert_not_called()

    def test_morphe2505_arrays_keep_casting_and_yandex_choices(self):
        def array(name, value):
            return f'    <string-array name="{name}"><item>{value}</item></string-array>\n'

        casting = "".join((
            array("morphe_cast_ad_free_codecs_entries", "@string/morphe_cast_ad_free_codecs_entry_av1"),
            array("morphe_cast_ad_free_codecs_entry_values", "AV1"),
            array("morphe_cast_ad_free_quality_entries", "2160p (4K)"),
            array("morphe_cast_ad_free_quality_entry_values", "P2160"),
        ))
        yandex = "".join(
            array(f"dualvot_yandex_{name}", value)
            for name, value in (
                ("target_language_entries", "Russian"),
                ("target_language_entry_values", "ru"),
                ("source_language_entries", "Auto"),
                ("source_language_entry_values", "auto"),
                ("timer_position_entries", "Inside"),
                ("timer_position_entry_values", "inside"),
            )
        )
        prefix, end = "<resources>\n", "</resources>\n"
        path = sync_upstream.DUAL_YANDEX_ARRAYS_PATH
        blobs = sync_upstream.DEV2505_ARRAYS_CONFLICT_BLOBS
        commit = sync_upstream.DEV2505_ARRAYS_UPSTREAM_COMMIT
        with (mock.patch.object(sync_upstream, "ROOT") as root,
              mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of", side_effect=(*blobs, commit)),
              mock.patch.object(sync_upstream, "run") as run):
            run.side_effect = [mock.Mock(stdout=prefix + block + end) for block in ("", yandex, casting)] + [mock.Mock()]
            sync_upstream.resolve_dual_yandex_arrays_conflict()
            root.__truediv__.return_value.write_text.assert_called_once_with(
                prefix + casting + yandex + end, encoding="utf-8", newline=""
            )
            self.assertEqual(run.call_args_list, [
                mock.call("git", "show", f":{stage}:{path}", capture=True) for stage in (1, 2, 3)
            ] + [mock.call("git", "add", "--", path)])

    def test_morphe2505_arrays_reject_other_tags_with_same_blobs(self):
        path = sync_upstream.DUAL_YANDEX_ARRAYS_PATH
        with (mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of",
                                side_effect=(*sync_upstream.DEV2505_ARRAYS_CONFLICT_BLOBS, "other-commit")),
              mock.patch.object(sync_upstream, "run") as run):
            sync_upstream.resolve_dual_yandex_arrays_conflict()
            run.assert_not_called()

    def test_morphe220_arrays_keep_seekbar_scaling_and_all_dual_choices(self):
        names = ('target_language_entries', 'target_language_entry_values',
                 'source_language_entries', 'source_language_entry_values',
                 'timer_position_entries', 'timer_position_entry_values')
        base = '<resources>\n    <string-array name="existing"><item>old</item></string-array>\n</resources>\n'
        dual = ''.join(f'    <string-array name="dualvot_yandex_{name}"><item>{name}</item></string-array>\n'
                       for name in names)
        seekbar = (
            '    <string-array name="morphe_custom_seekbar_thumb_scale_type_entries">\n'
            '        <item>@string/morphe_custom_seekbar_thumb_scale_type_entry_fit_seekbar</item>\n'
            '        <item>@string/morphe_custom_seekbar_thumb_scale_type_entry_original</item>\n'
            '    </string-array>\n'
            '    <string-array name="morphe_custom_seekbar_thumb_scale_type_entry_values" translatable="false">\n'
            '        <item>FIT_SEEKBAR</item><item>ORIGINAL</item>\n'
            '    </string-array>\n'
        )
        ours = base.replace('</resources>', dual + '</resources>')
        theirs = base.replace('<item>old</item>', '<item>upstream update</item>').replace(
            '</resources>', seekbar + '</resources>')
        expected = theirs.replace('</resources>', dual + '</resources>')
        self.assertEqual(sync_upstream.merge_yandex_arrays_with_upstream_changes(base, ours, theirs), expected)
        path = sync_upstream.DUAL_YANDEX_ARRAYS_PATH
        destination = mock.Mock()
        root = mock.Mock()
        root.__truediv__ = mock.Mock(return_value=destination)
        for blobs in (sync_upstream.DEV220_ARRAYS_CONFLICT_BLOBS,
                      sync_upstream.STABLE220_ARRAYS_CONFLICT_BLOBS,
                      sync_upstream.DEV2411_ARRAYS_CONFLICT_BLOBS,
                      sync_upstream.STABLE240_ARRAYS_CONFLICT_BLOBS,
                      sync_upstream.STABLE250_ARRAYS_CONFLICT_BLOBS):
            destination.reset_mock()
            with (self.subTest(blobs=blobs),
                  mock.patch.object(sync_upstream, 'ROOT', root),
                  mock.patch.object(sync_upstream, 'unresolved_paths', return_value=[path]),
                  mock.patch.object(sync_upstream, 'output_of', side_effect=blobs),
                  mock.patch.object(sync_upstream, 'run') as run):
                run.side_effect = [mock.Mock(stdout=source) for source in (base, ours, theirs)] + [mock.Mock()]
                sync_upstream.resolve_dual_yandex_arrays_conflict()
                destination.write_text.assert_called_once_with(expected, encoding='utf-8', newline='')
                self.assertEqual(run.call_args_list, [
                    mock.call('git', 'show', f':{stage}:{path}', capture=True) for stage in (1, 2, 3)
                ] + [mock.call('git', 'add', '--', path)])
        for invalid in (ours.replace('existing', 'changed'),
                        ours.replace('timer_position_entry_values', 'unknown')):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_yandex_arrays_with_upstream_changes(base, invalid, theirs)
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_yandex_arrays_with_upstream_changes(base, ours, ours)

    def test_stable210_dev_strings_keep_git_merge_and_reject_unknown_inputs(self):
        for path, (blobs, digest) in sync_upstream.STABLE210_DEV_STRING_CONFLICTS.items():
            locale = path.split("/")[-3]
            conflict = (MODULE_PATH.parent / f"fixtures/strings-stable210-dev-{locale}.txt").read_text(
                encoding="utf-8"
            )
            # Adjacent automatic merges must survive; never take a whole file side.
            source = "unchanged Dual translations\n" + conflict + "merged upstream translations\n"
            theirs = re.search(r"(?m)^=======\n(.*?)^>>>>>>> ", conflict, re.DOTALL)[1]
            merged = sync_upstream.merge_stable210_dev_strings(source, digest)
            self.assertEqual(merged, "unchanged Dual translations\n" + theirs + "merged upstream translations\n")
            for invalid in (source.replace("=======\n", "changed ours\n=======\n"),
                            source.replace(theirs, theirs + "changed theirs\n"),
                            source + conflict, source + "<<<<<<< extra\n", ""):
                with self.subTest(path=path), self.assertRaises(sync_upstream.SyncError):
                    sync_upstream.merge_stable210_dev_strings(invalid, digest)
            destination = mock.Mock()
            destination.read_text.return_value = source
            root = mock.Mock()
            root.__truediv__ = mock.Mock(return_value=destination)
            with (mock.patch.object(sync_upstream, "ROOT", root),
                  mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                  mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                  mock.patch.object(sync_upstream, "run") as run):
                sync_upstream.resolve_dual_yandex_string_conflicts()
                destination.write_text.assert_called_once_with(merged, encoding="utf-8", newline="")
                run.assert_called_once_with("git", "add", "--", path)
            for stage in range(3):
                unknown = list(blobs)
                unknown[stage] = "unknown"
                with (mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                      mock.patch.object(sync_upstream, "output_of", side_effect=unknown),
                      mock.patch.object(sync_upstream, "run") as run,
                      mock.patch.object(sync_upstream, "merge_dual_yandex_strings",
                                        side_effect=sync_upstream.SyncError("unreviewed source")),
                      mock.patch.object(sync_upstream, "merge_stable210_dev_strings") as merge,
                      self.assertRaises(sync_upstream.SyncError)):
                    sync_upstream.resolve_dual_yandex_string_conflicts()
                merge.assert_not_called()
                self.assertFalse(any(call.args[:2] == ("git", "add") for call in run.call_args_list))

    def test_stable210_streaming_matches_verified_dev_and_rejects_changed_sides(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-stable210-conflicts.txt").read_text(
            encoding="utf-8"
        )
        merged = sync_upstream.merge_streaming_data_request_stable210(conflict)
        # Exact source already published in v2.1.0-dev.11-dualvot.8.5.4;
        # upstream stable has the same streaming source as dev.11.
        self.assertEqual(hashlib.sha256(merged.encode()).hexdigest(),
                         "aa67af93c3113a37b4e8c617810fb2f59ffc0fccbfeacfc6f716fc9e6b322b78")
        self.assertIn("public static StreamingDataRequest fetchDirectStreamRequest(", merged)
        self.assertIn("DIRECT_STREAM_CLIENT_ORDER, false, true);", merged)
        self.assertIn("public static StreamingDataRequest getOrFetchRequest(", merged)
        self.assertIn("!isDownload && !directStreamsOnly", merged)
        sides = re.findall(r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n",
                           conflict, re.DOTALL | re.MULTILINE)
        for ours, theirs in sides:
            for side in (ours, theirs):
                # The empty documentation side is checked by changing its separator.
                invalid = (conflict.replace(side, side + "unreviewed change\n", 1) if side
                           else conflict.replace("=======\n", "unreviewed change\n=======\n", 1))
                with self.subTest(side=side[:60]), self.assertRaises(sync_upstream.SyncError):
                    sync_upstream.merge_streaming_data_request_stable210(invalid)
        for invalid in ("", conflict + conflict, conflict + "<<<<<<< extra\n"):
            with self.subTest(invalid=invalid[:60]), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_stable210(invalid)

    def test_stable210_resolver_dispatches_exact_blobs(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-stable210-conflicts.txt").read_text(
            encoding="utf-8"
        )
        path = sync_upstream.STREAMING_DATA_REQUEST_PATH
        destination = mock.Mock()
        destination.read_text.return_value = conflict
        root = mock.Mock()
        root.__truediv__ = mock.Mock(return_value=destination)
        with (mock.patch.object(sync_upstream, "ROOT", root),
              mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of",
                                side_effect=sync_upstream.STREAMING_DATA_REQUEST_STABLE210_CONFLICT_BLOBS),
              mock.patch.object(sync_upstream, "run") as run):
            sync_upstream.resolve_streaming_data_request_conflict()
            destination.write_text.assert_called_once_with(
                sync_upstream.merge_streaming_data_request_stable210(conflict), encoding="utf-8", newline="")
            run.assert_called_once_with("git", "add", "--", path)

    def test_dev2110_streaming_keeps_reuse_and_uncached_dual_api(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev2110-conflicts.txt").read_text(
            encoding="utf-8"
        )
        merged = sync_upstream.merge_streaming_data_request_dev2110(conflict)
        self.assertIn("clientOrder, false, false));", merged)
        self.assertIn("clientOrderToUse, false, false);", merged)
        self.assertIn("clientOrder, true, false);", merged)
        self.assertIn("includeVideoDetails, clientOrder, isDownload, directStreamsOnly));", merged)
        direct = merged[merged.index("    public static StreamingDataRequest fetchDirectStreamRequest("):
                        merged.index("    public static void fetchRequestIfNeeded(")]
        self.assertIn("boolean isInline,", direct)  # Existing Yandex caller stays compatible.
        self.assertIn("new StreamingDataRequest(videoId, fetchHeaders, false,", direct)
        self.assertIn("DIRECT_STREAM_CLIENT_ORDER, false, true);", direct)
        self.assertNotIn("cache.", direct)
        self.assertEqual(merged.count("boolean isInline"), 1)
        self.assertNotIn("<<<<<<<", merged)
        # Retain all new lifecycle code, including account/reload/age invalidation.
        sides = re.findall(r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n",
                           conflict, re.DOTALL | re.MULTILINE)
        self.assertIn(sides[3][1].replace("clientOrderToUse, false);",
                                        "clientOrderToUse, false, false);"), merged)
        for ours, theirs in sides:
            for side in (ours, theirs):
                with self.subTest(side=side[:60]), self.assertRaises(sync_upstream.SyncError):
                    sync_upstream.merge_streaming_data_request_dev2110(
                        conflict.replace(side, side + "unreviewed change\n", 1))
        for invalid in ("", conflict + conflict, conflict + "<<<<<<< extra\n"):
            with self.subTest(invalid=invalid[:60]), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev2110(invalid)

    def test_dev2110_resolver_dispatches_only_exact_blobs(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev2110-conflicts.txt").read_text(
            encoding="utf-8"
        )
        path = sync_upstream.STREAMING_DATA_REQUEST_PATH
        destination = mock.Mock()
        destination.read_text.return_value = conflict
        root = mock.Mock()
        root.__truediv__ = mock.Mock(return_value=destination)
        with (mock.patch.object(sync_upstream, "ROOT", root),
              mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of",
                                side_effect=sync_upstream.STREAMING_DATA_REQUEST_DEV2110_CONFLICT_BLOBS),
              mock.patch.object(sync_upstream, "run") as run):
            sync_upstream.resolve_streaming_data_request_conflict()
            destination.write_text.assert_called_once_with(
                sync_upstream.merge_streaming_data_request_dev2110(conflict), encoding="utf-8", newline="")
            run.assert_called_once_with("git", "add", "--", path)

    def test_dev217_streaming_keeps_player_client_and_dual_audio_contract(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev217-conflicts.txt").read_text(
            encoding="utf-8"
        )
        merged = sync_upstream.merge_streaming_data_request_dev217(conflict)
        self.assertIn("ClientType client) {", merged)
        self.assertIn("public boolean usesSabr() {\n            return client.requireSABR;", merged)
        self.assertIn("public String clientUserAgent() {\n            return client.userAgent;", merged)
        self.assertIn("new StreamData(streamingDataBuffer, playerConfigBuffer, hasAndroidMedia, clientType)", merged)
        self.assertIn("if (!isDownload && !directStreamsOnly)", merged)
        self.assertNotIn("lastSpoofedClientType = clientType", merged)
        self.assertNotIn("<<<<<<<", merged)
        # Each changed side, extra/missing conflict, or leftover marker must fail.
        for invalid in (conflict.replace("boolean usesSabr,", "boolean changed,"),
                        conflict.replace("ClientType client)", "ClientType changed)"),
                        conflict.replace("clientType.userAgent);", "null);"),
                        conflict.replace("hasAndroidMedia, clientType);", "hasAndroidMedia, null);"),
                        conflict.replace("!isDownload && !directStreamsOnly", "!isDownload"),
                        conflict.replace("if (!isDownload)", "if (true)"),
                        conflict + conflict, "", conflict + "<<<<<<< extra\n"):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev217(invalid)

    def test_dev217_resolver_dispatches_only_exact_blobs(self):
        conflict = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-dev217-conflicts.txt").read_text(
            encoding="utf-8"
        )
        path = sync_upstream.STREAMING_DATA_REQUEST_PATH
        destination = mock.Mock()
        destination.read_text.return_value = conflict
        root = mock.Mock()
        root.__truediv__ = mock.Mock(return_value=destination)
        with (mock.patch.object(sync_upstream, "ROOT", root),
              mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of",
                                side_effect=sync_upstream.STREAMING_DATA_REQUEST_DEV217_CONFLICT_BLOBS),
              mock.patch.object(sync_upstream, "run") as run):
            sync_upstream.resolve_streaming_data_request_conflict()
            destination.write_text.assert_called_once_with(
                sync_upstream.merge_streaming_data_request_dev217(conflict), encoding="utf-8", newline="")
            run.assert_called_once_with("git", "add", "--", path)

    def test_dev210_pip_arrays_keep_all_yandex_languages(self):
        names = ('target_language_entries', 'target_language_entry_values',
                 'source_language_entries', 'source_language_entry_values',
                 'timer_position_entries', 'timer_position_entry_values')
        base = '<resources>\n    <string-array name="existing"><item>old</item></string-array>\n</resources>\n'
        dual = ''.join(f'    <string-array name="dualvot_yandex_{name}"><item>{name}</item></string-array>\n'
                       for name in names)
        pip = ('    <string-array name="morphe_pip_action_entries"><item>Play/pause</item></string-array>\n'
               '    <string-array name="morphe_pip_action_entry_values"><item>PLAY_PAUSE</item></string-array>\n')
        ours = base.replace('</resources>', dual + '</resources>')
        theirs = base.replace('</resources>', pip + '</resources>')
        merged = sync_upstream.merge_yandex_arrays_with_upstream_changes(base, ours, theirs)
        self.assertEqual(merged, theirs.replace('</resources>', dual + '</resources>'))
        for invalid in (ours.replace('existing', 'changed'),
                        ours.replace('timer_position_entry_values', 'unknown')):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_yandex_arrays_with_upstream_changes(base, invalid, theirs)

    def test_dev210_streaming_keeps_reuse_and_uncached_direct_method(self):
        conflict = (
            '<<<<<<< HEAD\n'
            '        // Always fetch, even if there is an existing request for the same video.\n'
            '        cache.put(videoId, new StreamingDataRequest(videoId, isInline, fetchHeaders, false,\n'
            '                clientOrderToUse, false, false));\n'
            '    }\n'
            '\n'
            '    /**\n'
            '     * Starts an uncached player request restricted to clients that return ordinary DASH URLs.\n'
            '     * The caller owns the returned request. This does not change spoof playback state, its cache,\n'
            '     * or the client shown in Stats for nerds.\n'
            '     */\n'
            '    @NonNull\n'
            '    public static StreamingDataRequest fetchDirectStreamRequest(\n'
            '            String videoId,\n'
            '            boolean isInline,\n'
            '            Map<String, String> fetchHeaders\n'
            '    ) {\n'
            '        return new StreamingDataRequest(videoId, isInline, fetchHeaders, false,\n'
            '                DIRECT_STREAM_CLIENT_ORDER, false, true);\n'
            '=======\n'
            '        ClientType[] clientOrder = clientOrderToUse;\n'
            '        synchronized (cache) {\n'
            '            // The app can ask for the same video again while the first fetch is still running.\n'
            '            // A fetch that is done is never reused, because its streams can be expired or missing.\n'
            '            StreamingDataRequest existing = cache.get(videoId);\n'
            '            if (existing != null && existing.isFetchInProgress(isInline, fetchHeaders, clientOrder)) {\n'
            '                Logger.printDebug(() -> "Using the fetch in progress for: " + videoId);\n'
            '                return;\n'
            '            }\n'
            '            cache.put(videoId, new StreamingDataRequest(videoId, isInline, fetchHeaders, false,\n'
            '                    clientOrder, false));\n'
            '        }\n'
            '    }\n'
            '\n'
            '    private boolean isFetchInProgress(boolean isInline, Map<String, String> playerHeaders,\n'
            '                                      ClientType[] clientOrder) {\n'
            '        return !future.isDone()\n'
            '                && this.isInline == isInline\n'
            '                && this.clientOrder == clientOrder\n'
            '                && Objects.equals(authorization, playerHeaders.get(AUTHORIZATION_HEADER));\n'
            '>>>>>>> v2.1.0-dev.4\n'
            '    }\n'
            '<<<<<<< HEAD\n'
            '=======\n'
            '     * <p>\n'
            '     * The clients are given by the caller instead of taken from the playback order, which stays at\n'
            '     * the enum default while spoofing is off and then begins with a SABR client that has no urls.\n'
            '     *\n'
            '     * @param preferredClient Tried first, unless it is a SABR client.\n'
            '>>>>>>> v2.1.0-dev.4\n'
        )
        merged = sync_upstream.merge_streaming_data_request_dev210(conflict)
        self.assertIn('synchronized (cache)', merged)
        self.assertIn('!future.isDone()', merged)
        self.assertIn('Objects.equals(authorization, playerHeaders.get(AUTHORIZATION_HEADER))', merged)
        self.assertIn('clientOrder, false, false));', merged)
        self.assertIn('DIRECT_STREAM_CLIENT_ORDER, false, true);', merged)
        self.assertIn('@param preferredClient', merged)
        direct = merged[merged.index('    /**\n     * Starts an uncached player request'):]
        self.assertNotIn('cache.', direct)
        self.assertLess(merged.index('private boolean isFetchInProgress'), merged.index('fetchDirectStreamRequest'))
        self.assertNotIn('<<<<<<<', merged)
        self.assertEqual(merged.count('{') + 1, merged.count('}'))
        for invalid in (conflict + conflict, conflict.replace('clientOrder, false));', 'unknown'),
                        conflict.replace('@param preferredClient', '@param changed'),
                        conflict + '<<<<<<< extra\n'):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_dev210(invalid)

    def test_dev247_patch_build_keeps_dual_metadata_and_upstream_build_changes(self):
        dual_metadata = (
            '        description = "Morphe patches with Google/other and Yandex voice-over translation"\n'
            '        source = "https://github.com/sashade8-ship-it/dual-vot-patches.git"\n'
            '        author = "sashade8-ship-it"\n'
            '        contact = "https://github.com/sashade8-ship-it"\n'
            '        website = "https://github.com/sashade8-ship-it/dual-vot-patches"\n'
        )
        upstream_metadata = (
            '        description = "Patches for Morphe"\n'
            '        source = "git@github.com:MorpheApp/morphe-patches.git"\n'
            '        author = "MorpheApp"\n'
            '        contact = "na"\n'
            '        website = "https://morphe.software"\n'
        )
        comment = '        // Pull request builds pass -PpatchesName to tell test builds apart from releases.\n'
        prefix = '    alias(libs.plugins.animalsniffer)\n'
        suffix = '        dependsOn("animalsnifferMain")\n'
        conflict = (
            '<<<<<<< HEAD\n'
            '        name = "Dual VoT Patches"\n'
            + dual_metadata
            + '=======\n'
            + comment
            + '        name = providers.gradleProperty("patchesName").getOrElse("Morphe Patches")\n'
            + upstream_metadata
            + '>>>>>>> refs/tags/v2.4.0-dev.7\n'
        )
        self.assertEqual(
            sync_upstream.merge_dev247_patch_build(prefix + conflict + suffix),
            prefix + comment
            + '        name = providers.gradleProperty("patchesName").getOrElse("Dual VoT Patches")\n'
            + dual_metadata + suffix,
        )
        for invalid in (conflict.replace("patchesName", "otherProperty"), conflict + conflict):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_dev247_patch_build(invalid)

    def test_dev247_patch_build_resolver_rejects_unknown_blob_at_every_stage(self):
        for stage in range(3):
            blobs = list(sync_upstream.DEV247_PATCH_BUILD_CONFLICT_BLOBS)
            blobs[stage] = "0" * 40
            with (
                self.subTest(stage=stage + 1),
                mock.patch.object(sync_upstream, "unresolved_paths", return_value=[sync_upstream.DEV247_PATCH_BUILD_PATH]),
                mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                mock.patch.object(sync_upstream, "run") as run,
            ):
                sync_upstream.resolve_patch_build_conflict()
                run.assert_not_called()

    def test_dev210_test_dependencies_keep_alias_and_test_only_kotlin(self):
        conflict = (
            '<<<<<<< HEAD\n'
            '    testImplementation("org.json:json:20240303")\n'
            '    // Legacy event fixtures only; never package Kotlin into the Java-only extension.\n'
            '    testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.0")\n'
            '=======\n'
            '    testImplementation(libs.json)\n'
            '>>>>>>> v2.1.0-dev.4\n'
        )
        merged = sync_upstream.merge_dev210_test_dependencies(conflict)
        self.assertIn('testImplementation(libs.json)', merged)
        self.assertIn('testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.0")', merged)
        self.assertNotIn('org.json:json:', merged)
        for invalid in (conflict + conflict, conflict.replace('libs.json', 'libs.unknown')):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_dev210_test_dependencies(invalid)

    def test_dev210_unknown_inputs_remain_unresolved(self):
        cases = (
            (sync_upstream.STREAMING_DATA_REQUEST_DEV2508_CONFLICT_BLOBS,
             sync_upstream.STREAMING_DATA_REQUEST_PATH, sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.DEV2505_ARRAYS_CONFLICT_BLOBS,
             sync_upstream.DUAL_YANDEX_ARRAYS_PATH, sync_upstream.resolve_dual_yandex_arrays_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_DEV2412_CONFLICT_BLOBS,
             sync_upstream.STREAMING_DATA_REQUEST_PATH, sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.DEV2412_PLAYER_OVERLAY_CONFLICT_BLOBS,
             sync_upstream.DEV2412_PLAYER_OVERLAY_PATH, sync_upstream.resolve_dev2412_player_overlay_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_DEV2411_CONFLICT_BLOBS,
             sync_upstream.STREAMING_DATA_REQUEST_PATH, sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.DEV2509_SETTINGS_CONFLICT_BLOBS,
             sync_upstream.DEV148_SETTINGS_PATH, sync_upstream.resolve_dev2509_settings_conflict),
            (sync_upstream.DEV2510_SETTINGS_CONFLICT_BLOBS,
             sync_upstream.DEV148_SETTINGS_PATH, sync_upstream.resolve_dev2509_settings_conflict),
            (sync_upstream.STABLE250_SETTINGS_CONFLICT_BLOBS,
             sync_upstream.DEV148_SETTINGS_PATH, sync_upstream.resolve_dev2509_settings_conflict),
            (sync_upstream.STABLE250_ARRAYS_CONFLICT_BLOBS,
             sync_upstream.DUAL_YANDEX_ARRAYS_PATH, sync_upstream.resolve_dual_yandex_arrays_conflict),
            (sync_upstream.DEV2411_SETTINGS_CONFLICT_BLOBS,
             sync_upstream.DEV148_SETTINGS_PATH, sync_upstream.resolve_dev2411_settings_conflict),
            (sync_upstream.DEV2411_ARRAYS_CONFLICT_BLOBS,
             sync_upstream.DUAL_YANDEX_ARRAYS_PATH, sync_upstream.resolve_dual_yandex_arrays_conflict),
            (sync_upstream.STABLE220_ARRAYS_CONFLICT_BLOBS,
             sync_upstream.DUAL_YANDEX_ARRAYS_PATH, sync_upstream.resolve_dual_yandex_arrays_conflict),
            (sync_upstream.DEV220_ARRAYS_CONFLICT_BLOBS,
             sync_upstream.DUAL_YANDEX_ARRAYS_PATH, sync_upstream.resolve_dual_yandex_arrays_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_STABLE210_CONFLICT_BLOBS,
             sync_upstream.STREAMING_DATA_REQUEST_PATH, sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.STABLE210_ARRAYS_CONFLICT_BLOBS,
             sync_upstream.DUAL_YANDEX_ARRAYS_PATH, sync_upstream.resolve_dual_yandex_arrays_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_DEV2110_CONFLICT_BLOBS,
             sync_upstream.STREAMING_DATA_REQUEST_PATH, sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_DEV217_CONFLICT_BLOBS,
             sync_upstream.STREAMING_DATA_REQUEST_PATH, sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.STREAMING_DATA_REQUEST_DEV210_CONFLICT_BLOBS,
             sync_upstream.STREAMING_DATA_REQUEST_PATH, sync_upstream.resolve_streaming_data_request_conflict),
            (sync_upstream.DEV210_TEST_DEPENDENCY_BLOBS,
             'extensions/youtube/build.gradle.kts', sync_upstream.resolve_stable200_test_dependencies),
            (sync_upstream.DEV2601_TEST_DEPENDENCY_BLOBS,
             'extensions/youtube/build.gradle.kts', sync_upstream.resolve_stable200_test_dependencies),
            (sync_upstream.DEV210_ARRAYS_CONFLICT_BLOBS,
             sync_upstream.DUAL_YANDEX_ARRAYS_PATH, sync_upstream.resolve_dual_yandex_arrays_conflict),
        )
        for known, path, resolver in cases:
            for stage in range(3):
                blobs = list(known)
                blobs[stage] = 'unknown'
                with (self.subTest(path=path, stage=stage),
                      mock.patch.object(sync_upstream, 'unresolved_paths', return_value=[path]),
                      mock.patch.object(sync_upstream, 'output_of', side_effect=blobs),
                      mock.patch.object(sync_upstream, 'run') as run):
                    resolver()
                    run.assert_not_called()

    def test_dev2601_keeps_test_only_fixture_and_new_upstream_configuration(self):
        fixture = (
            '    // Legacy event fixtures only; never package Kotlin into the Java-only extension.\n'
            '    testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.0")\n'
        )
        conflict = (
            '<<<<<<< HEAD\n' + fixture +
            '    testImplementation(libs.morphe.extensions.library)\n'
            '    testImplementation(project(":extensions:shared:library"))\n'
            '    testImplementation(project(":extensions:shared-youtube:library"))\n'
            '=======\n'
            '>>>>>>> v2.6.0-dev.1\n'
        )
        before = '    implementation(libs.libass.jni)\n'
        after = '    providedByOtherExtensions(libs.protobuf.javalite)\n'
        merge = sync_upstream.merge_dev2601_test_dependencies
        self.assertEqual(merge(before + conflict + after), before + fixture + after)
        for invalid in (conflict.replace('2.4.0', 'unknown'), conflict + conflict,
                        conflict.replace('=======\n', '=======\nnew upstream line\n')):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                merge(invalid)

    def test_dev2601_isolation_transition_requires_reviewed_inputs_and_relocated_file(self):
        for path, (known, relocated) in sync_upstream.DEV2601_ISOLATION_CONFLICTS.items():
            cases = (
                (known, (0, 0), True),
                (("unknown", known[1], known[2]), (), False),
                ((known[0], "unknown", known[2]), (), False),
                ((known[0], known[1], "unknown"), (), False),
                (known, (1,), False),
                (known, (0, 1), False),
            )
            for blobs, codes, accepted in cases:
                with (
                    self.subTest(path=path, blobs=blobs, codes=codes),
                    mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                    mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                    mock.patch.object(sync_upstream, "run",
                                      side_effect=[mock.Mock(returncode=code) for code in codes]) as run,
                    mock.patch.object(sync_upstream, "restore_path_from") as restore,
                ):
                    sync_upstream.resolve_dev2601_isolation_transition()
                    if accepted:
                        run.assert_any_call("git", "cat-file", "-e", f"MERGE_HEAD:{relocated}", check=False)
                        restore.assert_called_once_with(sync_upstream.DEV2601_ISOLATION_UPSTREAM, path)
                    else:
                        restore.assert_not_called()

    def test_stable200_test_dependencies_keep_both_test_only_libraries(self):
        ours = (
            '    // Legacy event fixtures only; never package Kotlin into the Java-only extension.\n'
            '    testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.0")\n'
        )
        theirs = '    testImplementation(libs.morphe.extensions.library)\n'
        conflict = "<<<<<<< HEAD\n" + ours + "=======\n" + theirs + ">>>>>>> origin/main\n"
        self.assertEqual(sync_upstream.merge_stable200_test_dependencies(
            "before\n" + conflict + "after\n"), "before\n" + ours + theirs + "after\n")
        for invalid in (conflict.replace("2.4.0", "unknown"), conflict + conflict,
                        conflict + "<<<<<<< extra\n"):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_stable200_test_dependencies(invalid)

    def test_stable200_test_dependency_unknown_blobs_remain_unresolved(self):
        for stage in range(3):
            blobs = list(sync_upstream.STABLE200_TEST_DEPENDENCY_BLOBS)
            blobs[stage] = "unknown"
            with (
                self.subTest(stage=stage),
                mock.patch.object(sync_upstream, "unresolved_paths", return_value=["extensions/youtube/build.gradle.kts"]),
                mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                mock.patch.object(sync_upstream, "run") as run,
            ):
                sync_upstream.resolve_stable200_test_dependencies()
                run.assert_not_called()

    def test_stable200_keeps_offline_guard_auth_and_direct_streams(self):
        conflict = (
            '<<<<<<< HEAD\n'
            '        return new StreamingDataRequest(videoId, false, lastPlayerHeaders, true,\n'
            '                clientOrder, true, false);\n'
            '=======\n'
            '        // The auth hook keeps the headers even if spoofing is off, but it is not used by all apps.\n'
            '        Map<String, String> headers = AuthUtils.getAuthorization().isEmpty()\n'
            '                ? lastPlayerHeaders\n'
            '                : AuthUtils.getRequestHeader();\n'
            '        return new StreamingDataRequest(videoId, false, headers, true, clientOrder, true);\n'
            '>>>>>>> v2.0.0\n'
            '<<<<<<< HEAD\n'
            '    private static StreamData fetch(\n'
            '            String videoId,\n'
            '            boolean isInline,\n'
            '            Map<String, String> playerHeaders,\n'
            '            boolean includeVideoDetails,\n'
            '            ClientType[] clientOrder,\n'
            '            boolean isDownload,\n'
            '            boolean directStreamsOnly\n'
            '    ) {\n'
            '=======\n'
            '    private static StreamData fetch(String videoId, boolean isInline, Map<String, String> playerHeaders,\n'
            '                                    boolean includeVideoDetails, ClientType[] clientOrder, boolean isDownload) {\n'
            '        if (!Utils.isNetworkConnected()) {\n'
            '            Logger.printDebug(() -> "Network not connected, skipping stream fetch for: " + videoId);\n'
            '            return null;\n'
            '        }\n'
            '\n'
            '>>>>>>> v2.0.0\n'
        )
        merged = sync_upstream.merge_streaming_data_request_stable200(conflict)
        self.assertIn("AuthUtils.getRequestHeader()", merged)
        self.assertIn("clientOrder, true, false);", merged)
        self.assertIn("boolean directStreamsOnly", merged)
        self.assertIn("if (!Utils.isNetworkConnected())", merged)
        self.assertIn("return null;", merged)
        self.assertNotIn("<<<<<<<", merged)
        self.assertEqual(sync_upstream.merge_streaming_data_request_stable200(
            conflict.replace(">>>>>>> v2.0.0", ">>>>>>> refs/tags/v2.0.0")), merged)
        for invalid in (conflict.replace("skipping stream fetch", "changed"),
                        conflict + conflict):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_streaming_data_request_stable200(invalid)

    def test_stable200_unknown_streaming_blobs_remain_unresolved(self):
        for stage in range(3):
            blobs = list(sync_upstream.STREAMING_DATA_REQUEST_STABLE200_CONFLICT_BLOBS)
            blobs[stage] = "unknown"
            with (
                self.subTest(stage=stage),
                mock.patch.object(sync_upstream, "unresolved_paths", return_value=[sync_upstream.STREAMING_DATA_REQUEST_PATH]),
                mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                mock.patch.object(sync_upstream, "run") as run,
            ):
                sync_upstream.resolve_streaming_data_request_conflict()
                run.assert_not_called()

    def test_dev1498_vot_sheet_keeps_upstream_titles_and_dual_fine_sliders(self):
        end = "    private static int secondaryColor("
        slider = (
            "    private static LinearLayout makeSliderRow(IntegerSetting setting) {\n"
            "        int dragStep = setting == Settings.VOT_MAX_SPEECH_RATE ? 1 : 5;\n"
            "        makeValueStepButton(() -> applyValue.accept(setting.get() - 1));\n"
            "        return makeValueStepButton(() -> applyValue.accept(setting.get() + 1));\n"
            "    }\n\n"
        )
        ours = slider + end + "int fg) { return fg; }\n"
        theirs = (
            "import android.content.Context;\n"
            "import android.widget.ScrollView;\n"
            "import java.util.List;\n"
            "import app.morphe.extension.shared.Utils;\n"
            "import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;\n"
            "SheetBottomDialog.createTitle(context, title, fg);\n"
            + "SheetBottomDialog.createSliderRow(context, setting);\n" * 3
            + end + "int fg) { return fg; }\n"
        )
        result = sync_upstream.merge_dev1498_vot_sheet(ours, theirs)
        self.assertIn(slider, result)
        self.assertIn("SheetBottomDialog.createTitle(context, title, fg);", result)
        self.assertEqual(result.count("makeSliderRow(context, setting);"), 3)
        self.assertIn("import java.util.function.IntConsumer;", result)
        self.assertNotIn("private interface IntConsumer", result)
        self.assertIn("setting.get() + 1", result)
        self.assertIn("Settings.VOT_MAX_SPEECH_RATE ? 1 : 5", result)
        for invalid in (theirs.replace("createSliderRow", "changed"), theirs + end):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_dev1498_vot_sheet(ours, invalid)

    def test_dev1498_vot_sheet_unknown_blobs_remain_unresolved(self):
        for stage in range(3):
            blobs = list(sync_upstream.DEV1498_VOT_SHEET_CONFLICT_BLOBS)
            blobs[stage] = "unknown"
            with (
                self.subTest(stage=stage),
                mock.patch.object(sync_upstream, "unresolved_paths", return_value=[sync_upstream.VOT_BOTTOM_SHEET_PATH]),
                mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                mock.patch.object(sync_upstream, "run") as run,
            ):
                sync_upstream.resolve_dev1498_vot_sheet_conflict()
                run.assert_not_called()

    @staticmethod
    def event_dex_fixture(descriptor):
        # Minimal DEX header/tables containing one type and one reflective string.
        strings = [descriptor, b"kotlin.Unit"]
        dex = bytearray(112 + 4 * len(strings) + 4)
        dex[:8] = b"dex\n035\0"
        struct.pack_into("<4I", dex, 56, len(strings), 112, 1, 120)
        struct.pack_into("<I", dex, 120, 0)
        for index, value in enumerate(strings):
            struct.pack_into("<I", dex, 112 + 4 * index, len(dex))
            dex.extend(bytes([len(value)]) + value + b"\0")
        return bytes(dex)

    def test_java_only_extension_rejects_crash_types_in_raw_and_nested_dex(self):
        for descriptor in (b"Ljava/util/function/Consumer;", b"Lkotlin/Unit;", b"Lkotlin/jvm/functions/Function1;"):
            dex = self.event_dex_fixture(descriptor)
            zipped = io.BytesIO()
            with zipfile.ZipFile(zipped, "w") as archive:
                archive.writestr("classes.dex", dex)
            for extension in (dex, zipped.getvalue()):
                with self.subTest(descriptor=descriptor, zipped=extension is not dex):
                    if descriptor.startswith(b"Lkotlin/"):
                        with self.assertRaisesRegex(sync_upstream.SyncError, "links missing Kotlin type"):
                            sync_upstream.validate_java_only_player_events(extension)
                    else:
                        sync_upstream.validate_java_only_player_events(extension)

    def test_java_only_extension_rejects_missing_or_malformed_dex(self):
        empty_zip = io.BytesIO()
        with zipfile.ZipFile(empty_zip, "w"):
            pass
        for extension in (b"not dex", b"dex\n035\0", empty_zip.getvalue(), self.event_dex_fixture(b"Lkotlin/Unit;")[:-1]):
            with self.subTest(extension=extension[:8]), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.validate_java_only_player_events(extension)

    def test_prepare_build_runs_kotlin_free_event_compatibility_tests(self):
        with mock.patch.object(sync_upstream, "run") as run, mock.patch.object(sync_upstream, "gradle_environment", return_value={}):
            sync_upstream.build_and_generate("owner/repo", "dev")
        controller, isolation, jvm, android, readme = (call.args for call in run.call_args_list)
        self.assertEqual(controller, (sys.executable, ".github/scripts/test_sync_upstream.py"))
        self.assertEqual(isolation, (sys.executable, ".github/scripts/test_dual_vot_isolation.py"))
        self.assertEqual(jvm[1:], ("-p", "tools/dual-vot-player-tests", "test", "--no-daemon"))
        self.assertIn(":patches:buildAndroid", android)
        self.assertIn("generatePatchesList", android)
        self.assertIn(".github/scripts/generate_patches_readme.py", readme)

    def test_stable148_settings_keep_both_insertions_and_other_merged_changes(self):
        dual = (
            "    // Dual VoT - Yandex engine. Keep every key independent from the official\n"
            '    public static final BooleanSetting DUAL_VOT_YANDEX_ENABLED = enabled;\n'
            '    public static final StringSetting DUAL_VOT_YANDEX_OAUTH_TOKEN = token;\n'
        )
        series = (
            "    // Series tracking. Consent is account-bound and excluded from settings import/export.\n"
            '    public static final BooleanSetting SERIES_TRACKER_NAVIGATION_BUTTON = button;\n'
            '    public static final IntegerSetting SERIES_TRACKER_COMPLETION_SECONDS = seconds;\n'
        )
        conflict = "<<<<<<< HEAD\n" + dual + "=======\n" + series + ">>>>>>> v1.48.0\n"
        before, after = "new upstream settings\n", "Dual volume sliders and upstream video delay\n"
        result = sync_upstream.merge_stable148_settings_conflict(before + conflict + after, dual, series)
        self.assertEqual(result, before + dual + "\n" + series + after)
        for invalid in (conflict + conflict, conflict + "<<<<<<< extra\n", conflict.replace("= token", "= changed")):
            with self.subTest(invalid=invalid), self.assertRaises(sync_upstream.SyncError):
                sync_upstream.merge_stable148_settings_conflict(invalid, dual, series)

    def test_stable148_settings_unknown_blobs_remain_unresolved(self):
        for stage in range(3):
            blobs = list(sync_upstream.STABLE148_SETTINGS_CONFLICT_BLOBS)
            blobs[stage] = "unknown"
            with (
                self.subTest(stage=stage),
                mock.patch.object(sync_upstream, "unresolved_paths", return_value=[sync_upstream.DEV148_SETTINGS_PATH]),
                mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                mock.patch.object(sync_upstream, "run") as run,
            ):
                sync_upstream.resolve_stable148_settings_conflict()
                run.assert_not_called()

    def test_youtube_junit_conflict_accepts_only_verified_blobs(self):
        path = "extensions/youtube/build.gradle.kts"
        known = (
            "dd3e9be7c0e4daf6445c595c6db854c45abb38ab",
            "74a7e52d1138e3fbc43b152f80811f59ac2718be",
            "26b9505eb5571ffcaff0551d44e2292a8a2291e6",
        )
        for changed_stage in (None, 0, 1, 2):
            blobs = list(known)
            if changed_stage is not None:
                blobs[changed_stage] = "unknown"
            with (
                self.subTest(changed_stage=changed_stage),
                mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
                mock.patch.object(sync_upstream, "output_of", side_effect=blobs),
                mock.patch.object(sync_upstream, "run") as run,
            ):
                sync_upstream.resolve_youtube_junit_conflict()
                if changed_stage is None:
                    self.assertEqual(run.call_args_list, [
                        mock.call("git", "checkout", "--theirs", "--", path),
                        mock.call("git", "add", "--", path),
                    ])
                else:
                    run.assert_not_called()

    def test_youtube_junit_resolver_ignores_unrelated_conflicts(self):
        with (
            mock.patch.object(sync_upstream, "unresolved_paths", return_value=["other.gradle.kts"]),
            mock.patch.object(sync_upstream, "output_of") as output,
            mock.patch.object(sync_upstream, "run") as run,
        ):
            sync_upstream.resolve_youtube_junit_conflict()
            output.assert_not_called()
            run.assert_not_called()

    def test_dev20_arrays_keep_yandex_and_custom_icon_choices(self):
        from xml.etree import ElementTree

        base = '<resources>\n    <string-array name="existing"/>\n</resources>\n'
        dual_names = (
            "dualvot_yandex_target_language_entries",
            "dualvot_yandex_target_language_entry_values",
            "dualvot_yandex_source_language_entries",
            "dualvot_yandex_source_language_entry_values",
            "dualvot_yandex_timer_position_entries",
            "dualvot_yandex_timer_position_entry_values",
        )
        dual = "".join(f'    <string-array name="{name}"/>\n' for name in dual_names)
        ours = base.replace("</resources>", dual + "</resources>")
        theirs = base.replace(
            '<string-array name="existing"/>',
            '<string-array name="custom_icon"/>\n    <string-array name="existing"/>',
        )
        merged = sync_upstream.merge_yandex_arrays_with_upstream_changes(base, ours, theirs)
        names = [element.attrib["name"] for element in ElementTree.fromstring(merged)]
        self.assertEqual(names, ["custom_icon", "existing", *dual_names])
        self.assertEqual(
            sync_upstream.DEV20_ARRAYS_CONFLICT_BLOBS,
            (
                "983528dfbaa32da29dacc9b104cc95ce27ddbf79",
                "2b7a395c084bc706419ec62d923157f1b27d75d6",
                "c723637ecf766a547fd2aff56bcbd9c60f0671f3",
            ),
        )
        self.assertEqual(
            sync_upstream.STABLE145_ARRAYS_CONFLICT_BLOBS,
            (
                "311894915ee96634ec074a8dc2e3689cc62da532",
                "e7421a0b11afa4af4679221eed6cc83da862804e",
                "5da4445db139cc9b711a72b27b2c0efde8183c50",
            ),
        )
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_yandex_arrays_with_upstream_changes(
                base, ours.replace("existing", "changed"), theirs
            )

    def test_dev16_arrays_keep_yandex_and_new_icon_choices(self):
        from xml.etree import ElementTree

        base = "<resources>\n    <string-array name=\"base\"><item>old</item></string-array>\n"
        dual_names = (
            "dualvot_yandex_target_language_entries",
            "dualvot_yandex_target_language_entry_values",
            "dualvot_yandex_source_language_entries",
            "dualvot_yandex_source_language_entry_values",
            "dualvot_yandex_timer_position_entries",
            "dualvot_yandex_timer_position_entry_values",
        )
        icon_names = (
            "morphe_player_icon_style_entries",
            "morphe_player_icon_style_entry_values",
            "morphe_shorts_icon_style_entries",
            "morphe_shorts_icon_style_entry_values",
        )
        arrays = lambda names: "".join(
            f'    <string-array name="{name}"><item>value</item></string-array>\n'
            for name in names
        )
        base += "</resources>\n"
        ours = base.replace("</resources>", arrays(dual_names) + "</resources>")
        theirs = base.replace("</resources>", arrays(icon_names) + "</resources>")

        merged = sync_upstream.merge_dual_yandex_arrays(base, ours, theirs)
        names = [element.attrib["name"] for element in ElementTree.fromstring(merged)]
        self.assertEqual(names, ["base", *icon_names, *dual_names])
        self.assertEqual(
            sync_upstream.DEV16_ARRAYS_CONFLICT_BLOBS,
            (
                "388e6e06134c92b55ca65dff94a2346a508dd6c6",
                "edb341c8024a71da1629fb2b200d97a5af44c9f2",
                "983528dfbaa32da29dacc9b104cc95ce27ddbf79",
            ),
        )
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_dual_yandex_arrays(
                base, ours.replace("old", "changed"), theirs
            )

    def test_dev26013_player_layout_requires_every_reviewed_blob(self):
        conflicts = sync_upstream.DEV26013_PLAYER_CONFLICTS
        indexed = [
            (path, stage, blob)
            for path, blobs in conflicts.items()
            for stage, blob in enumerate(blobs, start=1)
        ] + [
            (path, 0, blob)
            for path, blob in sync_upstream.DEV26013_PLAYER_CLEAN_BLOBS.items()
        ]

        def index_output(entries):
            return "\n".join(f"100644 {blob} {stage}\t{path}" for path, stage, blob in entries)

        with (mock.patch.object(sync_upstream, "unresolved_paths", return_value=list(conflicts)),
              mock.patch.object(sync_upstream, "output_of") as output,
              mock.patch.object(sync_upstream, "restore_path_from") as restore,
              mock.patch.object(sync_upstream, "run") as git):
            for position, (path, stage, blob) in enumerate(indexed):
                with self.subTest(path=path, stage=stage):
                    changed = indexed.copy()
                    changed[position] = (path, stage, "0" * len(blob))
                    output.return_value = index_output(changed)
                    sync_upstream.resolve_dev26013_player_layout()
                    restore.assert_not_called()
                    git.assert_not_called()

            output.return_value = index_output(indexed)
            sync_upstream.resolve_dev26013_player_layout()
            self.assertEqual(
                restore.call_args_list, [mock.call("MERGE_HEAD", path) for path in conflicts]
            )
            git.assert_called_once_with(
                "git", "apply", "--index", ".github/scripts/migrations/dev26013-player-buttons.patch"
            )

    def test_stable260_player_layout_reuses_dev_migration_with_stable_icons(self):
        conflicts = sync_upstream.STABLE260_PLAYER_CONFLICTS
        indexed = [
            (path, stage, blob)
            for path, blobs in conflicts.items()
            for stage, blob in enumerate(blobs, start=1)
        ] + [
            (path, 0, blob)
            for path, blob in sync_upstream.STABLE260_PLAYER_CLEAN_BLOBS.items()
        ]

        def index_output(entries):
            return "\n".join(f"100644 {blob} {stage}\t{path}" for path, stage, blob in entries)

        with (mock.patch.object(sync_upstream, "unresolved_paths", return_value=list(conflicts)),
              mock.patch.object(sync_upstream, "output_of") as output,
              mock.patch.object(sync_upstream, "restore_path_from") as restore,
              mock.patch.object(sync_upstream, "use_yandex_shared_slide_duration") as slide,
              mock.patch.object(sync_upstream, "run") as git):
            for position, (path, stage, blob) in enumerate(indexed):
                with self.subTest(path=path, stage=stage):
                    changed = indexed.copy()
                    changed[position] = (path, stage, "0" * len(blob))
                    output.return_value = index_output(changed)
                    sync_upstream.resolve_dev26013_player_layout()
                    restore.assert_not_called()
                    slide.assert_not_called()
                    git.assert_not_called()

            output.return_value = index_output(indexed)
            sync_upstream.resolve_dev26013_player_layout()
            self.assertEqual(restore.call_args_list,
                             [mock.call("MERGE_HEAD", path) for path in conflicts])
            slide.assert_called_once_with(sync_upstream._YANDEX_SHEET_PATH)
            self.assertEqual(git.call_args_list, [
                mock.call("git", "apply", "--index", f"--exclude={sync_upstream._PLAYER_BUTTON_PATH}",
                          ".github/scripts/migrations/dev26013-player-buttons.patch"),
                mock.call("git", "apply", "--index", ".github/scripts/migrations/stable260-player-button.patch"),
            ])

    def test_stable260_shared_player_button_requires_exact_inputs(self):
        expected = sync_upstream.STABLE260_SHARED_PLAYER_BUTTON_BLOBS
        path = sync_upstream._PLAYER_BUTTON_PATH
        with (mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
              mock.patch.object(sync_upstream, "output_of") as output,
              mock.patch.object(sync_upstream, "restore_path_from") as restore):
            for stage in range(len(expected)):
                with self.subTest(stage=stage):
                    changed = list(expected)
                    changed[stage] = "unknown"
                    output.side_effect = changed
                    sync_upstream.resolve_stable260_shared_player_button()
                    restore.assert_not_called()
            output.side_effect = expected
            sync_upstream.resolve_stable260_shared_player_button()
            restore.assert_called_once_with("MERGE_HEAD", path)

    def test_dev_preview_uses_stable_tree_for_shared_upstream_tag(self):
        for stable_version, branch in (("2.6.0", "main"), ("2.5.0", "dev")):
            with (self.subTest(branch=branch),
                  mock.patch.object(sync_upstream, "configure_git_identity"),
                  mock.patch.object(sync_upstream, "ensure_upstream_remote"),
                  mock.patch.object(sync_upstream, "output_of", return_value="controller"),
                  mock.patch.object(sync_upstream, "checkout_channel") as checkout,
                  mock.patch.object(sync_upstream, "run") as git):
                def version(ref):
                    checkout.assert_called_once_with("dev")
                    return {"upstream/dev": "2.6.0", "upstream/main": stable_version}[ref]

                git.return_value.returncode = 1  # Stop before building.
                with (mock.patch.object(sync_upstream, "bundle_version_from_git", side_effect=version),
                      self.assertRaisesRegex(sync_upstream.SyncError, "Upstream release tag")):
                    sync_upstream.preview("dev", Path("."), "owner/repo")

                calls = []
                if branch == "main":
                    calls.append(mock.call("git", "checkout", "-B", "main", "origin/main"))
                calls.append(mock.call("git", "show-ref", "--verify", "--quiet",
                                       "refs/tags/v2.6.0", check=False))
                self.assertEqual(git.call_args_list, calls)

    def test_player_overlay_conflicts_fail_closed(self):
        player_overlay_path = (
            "extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer/"
            "PlayerOverlayButton.java"
        )
        self.assertNotIn(player_overlay_path, sync_upstream.ADDON_COMPATIBILITY_CONFLICTS)

    def test_player_overlay_keeps_dual_api_and_upstream_spacing_fix(self):
        root = MODULE_PATH.parents[2]
        source = (
            root
            / "extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer"
            / "PlayerOverlayButton.java"
        ).read_text(encoding="utf-8")

        self.assertIn("public static <T extends ImageView> T addButton", source)
        self.assertIn("static float getButtonWidthPercentage", source)
        if "PlayerButtonsLayout.CURRENT.isTop(id)" in source:
            self.assertIn("return isEnabled == null || isEnabled.getAsBoolean();", source)
            self.assertIn("PlayerTopButtons.addFromBottom", source)
            self.assertIn("layout.indexOf(button) < layout.indexOf(other)", source)
            self.assertIn("available / (extraButtons * width)", source)
            self.assertIn("controller.sourceRef.get() == source && controller.isEnabled()", source)
            button = root / next(
                path for path in sync_upstream.DEV26013_PLAYER_CLEAN_BLOBS
                if path.endswith("/YandexVoiceOverTranslationButton.java")
            )
            yandex = button.read_text(encoding="utf-8")
            self.assertIn("PlayerButton.YANDEX_VOICE_OVER_TRANSLATION", yandex)
            self.assertIn("new YandexCountdownButton(", yandex)
            self.assertIn("VoiceOverTranslationCoordinator.toggleYandex()", yandex)
            sheet = (root / sync_upstream.VOT_BOTTOM_SHEET_PATH).read_text(encoding="utf-8")
            self.assertIn("SheetBottomDialog.createMainLayout(context,", sheet)
            self.assertIn("setting.get() - 1", sheet)
            self.assertIn("setting.get() + 1", sheet)
            self.assertIn("Settings.VOT_MAX_SPEECH_RATE ? 1 : 5", sheet)
            yandex_sheet = root / next(
                path for path in sync_upstream.DEV26013_PLAYER_CLEAN_BLOBS
                if path.endswith("/YandexVotBottomSheet.java")
            )
            sheet = yandex_sheet.read_text(encoding="utf-8")
            self.assertIn("SheetBottomDialog.createMainLayout(context);", sheet)
            self.assertIn("SheetBottomDialog.addScrollableContent(mainLayout, contentLayout);", sheet)
            return
        self.assertIn(
            "return isEnabled == null || isEnabled.isButtonCurrentlyEnabled();",
            source,
        )
        spacing_count = "final int effectiveCustomButtons = Math.max(0, getNumberOfEnabledButtons"
        spacing_index = "final int buttonNumber = getEnabledButtonIndex"
        if "private static int getNumberOfEnabledButtons(View source)" in source:
            # Morphe 2.6.0-dev.6 isolates fullscreen-button sources across layouts.
            self.assertRegex(
                source,
                r"private static int getNumberOfEnabledButtons\(View source\) \{\s*"
                r"return \(int\) buttonControllers\.stream\(\)\.filter\(controller ->\s*"
                r"controller\.sourceRef\.get\(\) == source && controller\.isEnabled\(\)\)\.count\(\);",
            )
            self.assertRegex(
                source,
                r"private int getEnabledButtonIndex\(View source\) \{\s*int count = 0;\s*"
                r"for \(PlayerOverlayButtonController controller : buttonControllers\) \{\s*"
                r"if \(controller == this\) \{\s*return count;\s*\}\s*"
                r"if \(controller\.sourceRef\.get\(\) == source && controller\.isEnabled\(\)\) \{\s*count\+\+;",
            )
            self.assertIn(spacing_count + "(source)", source)
            self.assertIn(spacing_count + "(controlsViewGroup)", source)
            fullscreen_offset = " + (HIDE_FULLSCREEN_BUTTON_ENABLED ? 0 : 1)"
            if "MUTE_BUTTON_SLOT" in source or "updateMuteButtonPosition" in source:
                self.assertIn("private static final int MUTE_BUTTON_SLOT = 1;", source)
                self.assertRegex(
                    source,
                    r"int buttonNumber = getEnabledButtonIndex\(source\)"
                    + re.escape(fullscreen_offset) + r";\s*(?://[^\n]*\n\s*)*"
                    r"if \(muteButton != null && buttonNumber >= MUTE_BUTTON_SLOT\) \{\s*"
                    r"buttonNumber\+\+;\s*\}\s*"
                    r"final float xOffset = \(int\) \(source\.getX\(\) - "
                    r"buttonNumber \* spacingPercentage \* source\.getWidth\(\)\);",
                )
                self.assertRegex(
                    source,
                    r"if \(muteButton != null\) \{\s*"
                    r"updateMuteButtonPosition\(controlsViewGroup, muteButton, spacingPercentage\);",
                )
                self.assertIn(
                    "getNumberOfEnabledButtons(source) > 0 && source.getWidth() > 0", source
                )
                self.assertIn(
                    "source.getX() - MUTE_BUTTON_SLOT * spacingPercentage * source.getWidth()", source
                )
                self.assertIn("muteButton.setTranslationX(translationX);", source)
            else:
                self.assertIn(spacing_index + "(source)" + fullscreen_offset + ";", source)
            self.assertNotIn("getNumberOfEnabledButtons()", source)
            self.assertNotIn("getEnabledButtonIndex()", source)
        else:
            self.assertIn(
                "return (int) buttonControllers.stream().filter("
                "PlayerOverlayButtonController::isEnabled).count();",
                source,
            )
            self.assertEqual(source.count(spacing_count + "()"), 2)
            self.assertIn(spacing_index + "()", source)

        self.assertNotIn(
            "final int effectiveCustomButtons = Math.max(0, buttonControllers.size()",
            source,
        )
        self.assertIn(
            "getButtonWidthPercentage(effectiveCustomButtons, source)", source
        )
        self.assertIn(
            "chapterTitleContainer.updateMargin(source.getWidth(), effectiveCustomButtons, spacingPercentage)",
            source,
        )
        self.assertIn(
            "getButtonWidthPercentage(effectiveCustomButtons, controlsViewGroup)", source
        )
        self.assertIn(
            "chapterTitleContainer.updateMargin(buttonWidth, effectiveCustomButtons, spacingPercentage)",
            source,
        )
        if "PlayerIcons.styleText(textOverlay);" in source:
            icons = (
                root
                / "extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer/PlayerIcons.java"
            ).read_text(encoding="utf-8")
            self.assertIn("public static void styleText(TextView text)", icons)
            self.assertIn("setTextSize(TypedValue.COMPLEX_UNIT_PX, Dim.dp(14))", icons)
        else:
            self.assertIn("setTextSize(TypedValue.COMPLEX_UNIT_PX, Dim.dp(14))", source)

    def test_dev3_volume_hook_keeps_dual_coordinator(self):
        root = MODULE_PATH.parents[2]
        patch = (
            root
            / "patches/src/main/kotlin/app/morphe/patches/youtube/video/voiceovertranslation"
            / "VoiceOverTranslationPatch.kt"
        ).read_text(encoding="utf-8")
        self.assertIn("VoiceOverTranslationCoordinator;", patch)
        self.assertIn("playerVolumeHookPatch", patch)
        self.assertNotIn("votOriginalVolumeBytecodePatch", patch)
        self.assertIn('onCreateHook(EXTENSION_CLASS, "initialize")', patch)
        self.assertIn('"$EXTENSION_CLASS->onVideoIdChanged(Ljava/lang/String;)V"', patch)
        self.assertIn('videoTimeHook(EXTENSION_CLASS, "onVideoTimeChanged")', patch)

        for relative_path in (
            "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/"
            "voiceovertranslation/VoiceOverTranslationPatch.java",
            "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/"
            "voiceovertranslation/VoiceOverTranslationCoordinator.java",
            "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/"
            "voiceovertranslation/yandex/YandexVoiceOverTranslationPatch.java",
        ):
            source = (root / relative_path).read_text(encoding="utf-8")
            self.assertIn("PlayerVolumePatch", source)
            self.assertNotIn("VotOriginalVolumePatch", source)

    def test_merges_direct_streams_with_upstream_download_requests(self):
        # Pin the historical input: current runtime source evolves after each sync.
        source = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-before-downloads.java").read_text(
            encoding="utf-8"
        )

        merged = sync_upstream.merge_streaming_data_request_download_support(source)

        self.assertIn("fetchDirectStreamRequest", merged)
        self.assertIn("fetchRequestForDownload", merged)
        self.assertIn("DIRECT_STREAM_CLIENT_ORDER", merged)
        if "private static List<ClientType> buildClientOrder" in merged:
            self.assertIn("DIRECT_STREAM_CLIENT_ORDER, false, true", merged)
            self.assertIn("clientOrderToUse, false, false", merged)
            self.assertIn("clientOrder, true, false", merged)
        else:
            self.assertIn(
                "new StreamingDataRequest(videoId, false, lastPlayerHeaders, false, true)",
                merged,
            )
        self.assertIn(
            "getPlayerResponseConnectionFromRoute(clientType, includeVideoDetails)",
            merged,
        )
        self.assertEqual(merged.count("showErrorToast, includeVideoDetails"), 2)
        self.assertNotIn(
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, true);",
            merged,
        )

    def test_merges_explicit_download_clients_with_direct_stream_requests(self):
        # Pin the historical input: current runtime source evolves after each sync.
        source = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-before-downloads.java").read_text(
            encoding="utf-8"
        )
        source_with_downloads = (
            sync_upstream.merge_streaming_data_request_download_support(source)
        )

        merged = sync_upstream.merge_streaming_data_request_client_order(
            source_with_downloads
        )

        self.assertIn("private static List<ClientType> buildClientOrder", merged)
        self.assertIn("fetchDirectStreamRequest", merged)
        self.assertIn("DIRECT_STREAM_CLIENT_ORDER, false, true", merged)
        self.assertIn("clientOrderToUse, false, false", merged)
        self.assertIn("clientOrder, true, false", merged)
        self.assertIn("boolean isDownload,", merged)
        self.assertIn("boolean directStreamsOnly", merged)
        self.assertIn("No direct stream client succeeded", merged)
        self.assertIn("No client could resolve the download", merged)
        self.assertIn("ClientType preferredClient = clients[0]", merged)
        self.assertNotIn(
            "ClientType[] clients = directStreamsOnly\n"
            "                ? DIRECT_STREAM_CLIENT_ORDER\n"
            "                : clientOrderToUse;",
            merged,
        )

    def test_merges_cumulative_stable_download_changes(self):
        # Pin the historical input: current runtime source evolves after each sync.
        source = (MODULE_PATH.parent / "fixtures/StreamingDataRequest-before-downloads.java").read_text(
            encoding="utf-8"
        )

        merged = sync_upstream.merge_streaming_data_request_stable_client_order(
            source
        )

        self.assertIn("private static List<ClientType> buildClientOrder", merged)
        self.assertIn("fetchDirectStreamRequest", merged)
        self.assertIn("DIRECT_STREAM_CLIENT_ORDER, false, true", merged)
        self.assertIn("clientOrderToUse, false, false", merged)
        self.assertIn("clientOrder, true, false", merged)
        self.assertIn("boolean isDownload,", merged)
        self.assertIn("boolean directStreamsOnly", merged)
        self.assertIn("No direct stream client succeeded", merged)
        self.assertIn("No client could resolve the download", merged)
        self.assertEqual(
            sync_upstream.STREAMING_DATA_REQUEST_STABLE_CLIENT_ORDER_CONFLICT_BLOBS,
            (
                "2d468bc3ba3464b15b72dde8eadc35eeaced8811",
                "997cfd829f487b438b4190409c5e8059c09a89eb",
                "e3b9f5eebb00b69212c17ac4bc213fc1d9fa4c7b",
            ),
        )

    def test_rejects_changed_streaming_conflict_shape(self):
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_streaming_data_request_download_support(
                "class StreamingDataRequest {}"
            )
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_streaming_data_request_client_order(
                "class StreamingDataRequest {}"
            )

    def test_dev10_download_auth_preserves_direct_stream_flag(self):
        conflict = (
            "import app.morphe.extension.shared.innertube.utils.AuthUtils;\n"
            "<<<<<<< HEAD\n"
            "        return new StreamingDataRequest(videoId, false, lastPlayerHeaders, true,\n"
            "                clientOrder, true, false);\n=======\n"
            "        // The auth hook keeps the headers even if spoofing is off, but it is not used by all apps.\n"
            "        Map<String, String> headers = AuthUtils.getAuthorization().isEmpty()\n"
            "                ? lastPlayerHeaders\n                : AuthUtils.getRequestHeader();\n"
            "        return new StreamingDataRequest(videoId, false, headers, true, clientOrder, true);\n"
            ">>>>>>> refs/tags/v1.49.0-dev.10\n"
        )
        merged = sync_upstream.merge_streaming_data_request_dev10(conflict)
        self.assertIn("AuthUtils.getRequestHeader()", merged)
        self.assertIn("headers, true,\n                clientOrder, true, false", merged)
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_streaming_data_request_dev10(conflict.replace("true, false", "false, false"))
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_streaming_data_request_dev10(conflict + "<<<<<<< another\n")

    def test_known_dev148_settings_merge_preserves_both_engines(self):
        # Keep the reviewed Dual fields and sliders independent of later Settings.java layouts.
        fixture = MODULE_PATH.parent / "fixtures/Settings-dev148-dual-excerpt.txt"
        ours = fixture.read_text(encoding="utf-8")
        # A deterministic synthetic upstream projection exercises the same
        # identity/volume changes as Morphe dev.8.
        dual = sync_upstream._single_settings_block(
            ours,
            "    // Dual VoT - Yandex engine. Keep every key independent from the official",
            "    public static final StringSetting DUAL_VOT_YANDEX_OAUTH_TOKEN = ",
        )
        series = (
            "    // Series tracking. Consent is account-bound and excluded from settings import/export.\n"
            '    public static final BooleanSetting SERIES_TRACKER = new BooleanSetting("morphe_series_tracker", FALSE, true);\n'
            '    public static final IntegerSetting SERIES_TRACKER_COMPLETION_SECONDS = new IntegerSetting("morphe_series_tracker_completion_seconds", 30, parent(SERIES_TRACKER));\n'
        )
        theirs = ours.replace(dual, series, 1)
        for name in ("VOT_ORIGINAL_AUDIO_VOLUME", "VOT_TRANSLATION_VOLUME"):
            theirs = theirs.replace(
                f'SeekBarConfig({name},\n                0, 100, 5, "%"));',
                f'SeekBarConfig({name},\n                0, 100, 10, "%"));',
                1,
            )
        dual_controls = sync_upstream._single_settings_block(
            theirs,
            "        SeekBarPreference.register(new SeekBarConfig(DUAL_VOT_YANDEX_ORIGINAL_AUDIO_VOLUME,",
            '                1, 6, 1, "dp"));',
        )
        theirs = theirs.replace(dual_controls, "", 1)
        merged = sync_upstream.merge_dev148_series_tracker_settings(ours, theirs)
        self.assertIn(dual, merged)
        self.assertIn(series, merged)
        self.assertEqual(merged.count("SERIES_TRACKER_COMPLETION_SECONDS"), 1)
        self.assertIn("public static final BooleanSetting DUAL_VOT_YANDEX_ENABLED =", merged)

        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_dev148_series_tracker_settings(
                ours, theirs.replace("morphe_hide_general_ads", "morphe_hide_general_ads_changed", 1)
            )
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_dev148_series_tracker_settings(
                ours, theirs.replace('0, 100, 10, "%"));', '0, 100, 12, "%"));', 1)
            )

    def test_dev148_unknown_blobs_must_fail_closed(self):
        path = sync_upstream.DEV148_SETTINGS_PATH
        with (
            mock.patch.object(sync_upstream, "unresolved_paths", return_value=[path]),
            mock.patch.object(sync_upstream, "output_of", side_effect=("unknown-base", "unknown-upstream")),
            mock.patch.object(sync_upstream, "run") as git_run,
        ):
            sync_upstream.resolve_dev148_settings_conflict()
            git_run.assert_not_called()

    def test_dispatcher_has_staggered_two_hour_schedules(self):
        workflow = (
            MODULE_PATH.parents[1] / "workflows" / "upstream_sync.yml"
        ).read_text(encoding="utf-8")
        self.assertIn("cron: '23 */2 * * *'", workflow)
        self.assertIn("cron: '53 */2 * * *'", workflow)
        self.assertNotIn("cron: '23 */6 * * *'", workflow)
        self.assertIn(
            "group: dual-vot-upstream-sync-${{ github.event.schedule || 'manual' }}",
            workflow,
        )

    def test_about_update_check_uses_dual_vot_metadata(self):
        root = MODULE_PATH.parents[2]
        source = (
            root
            / "extensions/shared/library/src/main/java/app/morphe/extension/shared/"
            "settings/preference/about/AboutRoutes.java"
        ).read_text(encoding="utf-8")

        self.assertIn(
            "/sashade8-ship-it/dual-vot-patches/refs/heads/dev/patches-bundle.json",
            source,
        )
        self.assertIn(
            "/sashade8-ship-it/dual-vot-patches/refs/heads/main/patches-bundle.json",
            source,
        )
        self.assertNotIn(
            "/MorpheApp/morphe-patches/refs/heads/",
            source,
        )

    def test_dev_merge_keeps_metadata_but_refreshes_controller_from_main(self):
        calls = []

        def fake_run(*args, **_kwargs):
            returncode = 1 if args[1:3] == ("merge-base", "--is-ancestor") else 0
            return mock.Mock(returncode=returncode)

        with (
            mock.patch.object(sync_upstream, "output_of", side_effect=("before", "after")),
            mock.patch.object(sync_upstream, "run", side_effect=fake_run),
            mock.patch.object(sync_upstream, "restore_path_from", side_effect=lambda ref, path: calls.append((ref, path))),
            mock.patch.object(sync_upstream, "unresolved_paths", return_value=[]),
            mock.patch.object(sync_upstream, "resolve_dual_yandex_string_conflicts"),
            mock.patch.object(sync_upstream, "resolve_stable260_shared_player_button") as player_button,
            mock.patch.object(sync_upstream, "resolve_addon_compatibility_conflicts"),
        ):
            self.assertTrue(
                sync_upstream.merge_ref(
                    "origin/main",
                    project_preference="ours",
                    label="stable branch",
                    controller_preference="theirs",
                )
            )

        player_button.assert_called_once_with()
        self.assertIn(("HEAD", "README.md"), calls)
        for path in sync_upstream.CONTROLLER_PATHS:
            self.assertIn(("MERGE_HEAD", path), calls)

    def test_merges_only_dual_yandex_strings_into_upstream_resource(self):
        base = (
            '<resources>\n'
            '    <string name="morphe_vot_screen_title">Voice over translation</string>\n'
            '    <string name="morphe_vot_screen_summary">Old summary</string>\n'
            '    <string name="morphe_vot_enabled_title">Voice over translation</string>\n'
            '    <string name="upstream">old</string>\n'
            '</resources>\n'
        )
        ours = (
            '<resources>\n'
            '    <string name="morphe_vot_screen_title">Google and other translations</string>\n'
            '    <string name="morphe_vot_screen_summary">Dual summary</string>\n'
            '    <string name="morphe_vot_enabled_title">Enable Google and other translations</string>\n'
            '    <string name="upstream">old</string>\n\n'
            '    <string name="dualvot_yandex_enabled">Enabled</string>\n'
            '</resources>\n'
        )
        theirs = base.replace('name="upstream">old', 'name="upstream">new')

        self.assertEqual(
            sync_upstream.merge_dual_yandex_strings(base, ours, theirs),
            '<resources>\n'
            '    <string name="morphe_vot_screen_title">Google and other translations</string>\n'
            '    <string name="morphe_vot_screen_summary">Dual summary</string>\n'
            '    <string name="morphe_vot_enabled_title">Enable Google and other translations</string>\n'
            '    <string name="upstream">new</string>\n'
            '    <string name="dualvot_yandex_enabled">Enabled</string>\n'
            '</resources>\n',
        )

    def test_retains_known_title_removed_by_morphe_dev4(self):
        from xml.etree import ElementTree

        for newline in ("\n", "\r\n"):
            with self.subTest(newline=repr(newline)):
                base = newline.join((
                    '<resources>',
                    '    <string name="morphe_vot_screen_title">Official title</string>',
                    '    <string name="morphe_vot_screen_summary">Official summary</string>',
                    '    <string name="morphe_vot_enabled_title">Old title</string>',
                    '    <string name="upstream">old</string>',
                    '</resources>', '',
                ))
                ours = base.replace('>Old title<', '>Dual title<').replace(
                    '</resources>',
                    '    <string name="dualvot_yandex_enabled">Enabled</string>'
                    + newline + '</resources>',
                )
                theirs = base.replace(
                    '    <string name="morphe_vot_enabled_title">Old title</string>' + newline,
                    '',
                ).replace('name="upstream">old', 'name="upstream">new')
                merged = sync_upstream.merge_dual_yandex_strings(base, ours, theirs)
                elements = list(ElementTree.fromstring(merged))
                names = [element.attrib["name"] for element in elements]
                values = {element.attrib["name"]: element.text for element in elements}
                self.assertEqual(names.count("morphe_vot_enabled_title"), 1)
                self.assertEqual(values["morphe_vot_enabled_title"], "Dual title")
                self.assertEqual(values["upstream"], "new")
                self.assertEqual(values["dualvot_yandex_enabled"], "Enabled")
                if newline == "\r\n":
                    self.assertNotIn("\n", merged.replace("\r\n", ""))
                # Later merges must also retain the local compatibility label.
                self.assertEqual(
                    sync_upstream.merge_dual_yandex_strings(theirs, merged, theirs), merged
                )

    def test_rejects_removal_of_other_dual_owned_morphe_labels(self):
        lines = {
            name: f'    <string name="{name}">Label</string>\n'
            for name in sorted(sync_upstream.DUAL_OWNED_MORPHE_STRING_NAMES)
        }
        base = '<resources>\n' + ''.join(lines.values()) + '</resources>\n'
        ours = base.replace(
            '</resources>',
            '    <string name="dualvot_yandex_enabled">Enabled</string>\n</resources>',
        )
        for name in ("morphe_vot_screen_title", "morphe_vot_screen_summary"):
            with self.subTest(name=name), self.assertRaisesRegex(
                sync_upstream.SyncError, "Upstream removed Dual-owned Morphe strings: " + name
            ):
                sync_upstream.merge_dual_yandex_strings(base, ours, base.replace(lines[name], ''))

    def test_rejects_non_dual_local_resource_change(self):
        base = (
            '<resources>\n'
            '    <string name="morphe_vot_screen_title">Voice over translation</string>\n'
            '    <string name="morphe_vot_screen_summary">Old summary</string>\n'
            '    <string name="morphe_vot_enabled_title">Voice over translation</string>\n'
            '    <string name="upstream">old</string>\n'
            '</resources>\n'
        )
        ours = (
            base.replace('name="upstream">old', 'name="upstream">local edit').replace(
                '</resources>',
                '    <string name="dualvot_yandex_enabled">Enabled</string>\n</resources>',
            )
        )

        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_dual_yandex_strings(base, ours, base)

    def test_repairs_known_legacy_resource_encoding_corruption(self):
        base = (
            '<resources>\n'
            '    <string name="morphe_vot_screen_title">Voice over translation</string>\n'
            '    <string name="morphe_vot_screen_summary">Old summary</string>\n'
            '    <string name="morphe_vot_enabled_title">Voice over translation</string>\n'
            '    <string name="bullet">• Item at 360°</string>\n'
            '    <string name="quoted">Hide \\\'More videos\\\' button → Loading…</string>\n'
            '</resources>\n'
        )
        ours = (
            base.replace('• Item at 360°', 'вЂў Item at 360В°')
            .replace(r"\'More videos\'", "'More videos'")
            .replace('→', 'в†’')
            .replace('…', 'вЂ¦')
            .replace(
                '</resources>',
                '    <string name="dualvot_yandex_enabled">WaitingвЂ¦</string>\n</resources>',
            )
        )
        theirs = base.replace('Loading…', 'Updated upstream text')

        merged = sync_upstream.merge_dual_yandex_strings(base, ours, theirs)

        self.assertIn('>• Item at 360°<', merged)
        self.assertIn(r"Hide \'More videos\' button → Updated upstream text", merged)
        self.assertIn('name="dualvot_yandex_enabled">Waiting…', merged)
        self.assertNotIn('вЂў', merged)
        self.assertNotIn('В°', merged)
        self.assertNotIn('вЂ¦', merged)
        self.assertNotIn('в†’', merged)

    def test_rejects_dual_yandex_string_already_defined_upstream(self):
        base = (
            '<resources>\n'
            '    <string name="morphe_vot_screen_title">Voice over translation</string>\n'
            '    <string name="morphe_vot_screen_summary">Old summary</string>\n'
            '    <string name="morphe_vot_enabled_title">Voice over translation</string>\n'
            '</resources>\n'
        )
        ours = base.replace(
            '</resources>',
            '    <string name="dualvot_yandex_enabled">Enabled</string>\n'
            '</resources>',
        )

        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.merge_dual_yandex_strings(base, ours, ours)

    def test_channel_workflow_runs_current_controller_from_main(self):
        workflow = (
            MODULE_PATH.parents[1] / "workflows" / "upstream_sync_channel.yml"
        ).read_text(encoding="utf-8")
        self.assertEqual(workflow.count("ref: main"), 1)
        self.assertIn("controller-sha: ${{ steps.controller.outputs.commit }}", workflow)
        self.assertIn("ref: ${{ needs.prepare.outputs.controller-sha }}", workflow)
        self.assertIn("artifact-ids: ${{ needs.prepare.outputs.artifact-id }}", workflow)
        self.assertIn("dual-vot-upstream-publish-${{ inputs.channel }}", workflow)
        self.assertNotIn(
            "ref: ${{ inputs.channel == 'stable' && 'main' || 'dev' }}",
            workflow,
        )

    def test_dispatcher_forwards_secrets_to_channel_workflows(self):
        workflow = (
            MODULE_PATH.parents[1] / "workflows" / "upstream_sync.yml"
        ).read_text(encoding="utf-8")
        # The controller lives on main and forwards the publication credential.
        # A published dev bundle may retain the upstream dispatcher instead.
        self.assertIn(workflow.count("secrets: inherit"), (0, 2))

    def test_dispatcher_aligns_dev_after_stable_update(self):
        workflows = MODULE_PATH.parents[1] / "workflows"
        channel = (workflows / "upstream_sync_channel.yml").read_text(encoding="utf-8")
        dispatcher = (workflows / "upstream_sync.yml").read_text(encoding="utf-8")
        # Only a successful publish, not the whole channel workflow result (its
        # report job can fail after publishing), starts the dev catch-up.
        self.assertIn(
            "    outputs:\n"
            "      published:\n"
            "        description: Whether the channel published its prepared update\n"
            "        value: ${{ jobs.publish.outputs.published }}\n",
            channel,
        )
        publish = channel.split("\n  publish:\n", 1)[1].split("\n  report:\n", 1)[0]
        self.assertIn("      published: ${{ steps.publish.outcome == 'success' }}", publish)
        self.assertIn("        id: publish\n", publish)
        dev_job = dispatcher.split("\n  dev:\n", 1)[1]
        condition = " ".join(
            dev_job.split("    if: >-", 1)[1].split("    permissions:", 1)[0].split()
        )
        self.assertIn(
            "inputs.channel == 'stable' && needs.stable.outputs.published == 'true'",
            condition,
        )
        self.assertNotIn("needs.stable.result == 'success'", condition)

    def test_publisher_supports_controller_or_published_bundle_credentials(self):
        workflow = (
            MODULE_PATH.parents[1] / "workflows" / "upstream_sync_channel.yml"
        ).read_text(encoding="utf-8")
        if "UPSTREAM_SYNC_TOKEN" in workflow:
            self.assertIn("token: ${{ secrets.UPSTREAM_SYNC_TOKEN }}", workflow)
            self.assertIn("GH_TOKEN: ${{ secrets.UPSTREAM_SYNC_TOKEN }}", workflow)
        else:
            self.assertIn("GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}", workflow)

    def test_extracts_official_base_from_dual_version(self):
        self.assertEqual(
            sync_upstream.upstream_base("1.37.0-dualvot.3"),
            "1.37.0",
        )
        self.assertEqual(
            sync_upstream.upstream_base("1.38.0-dev.2-dualvot.1"),
            "1.38.0-dev.2",
        )

    def test_extracts_dual_revision_independently_of_morphe_base(self):
        self.assertEqual(
            sync_upstream.dualvot_revision("1.37.0-dualvot.7"),
            (7,),
        )
        self.assertEqual(
            sync_upstream.dualvot_revision("1.37.1-dev.1-dualvot.7-preview"),
            (7,),
        )
        self.assertEqual(
            sync_upstream.dualvot_revision("1.38.0-dev.1-dualvot.8.1"),
            (8, 1),
        )
        self.assertEqual(
            sync_upstream.format_dualvot_revision((8, 1)),
            "8.1",
        )

    def test_rejects_version_without_dual_revision(self):
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.dualvot_revision("1.37.1-dev.1")

    def test_accepts_stable_and_prerelease_versions(self):
        for version in ("1.38.0", "1.38.0-dev.2", "1.38.0-dev.2-dualvot.1"):
            sync_upstream.validate_version(version)

    def test_rejects_version_that_could_become_a_command_argument(self):
        with self.assertRaises(sync_upstream.SyncError):
            sync_upstream.validate_version("1.38.0;echo-danger")

    def test_accepts_manager_local_datetime_without_timezone(self):
        sync_upstream.validate_manager_local_datetime("2026-07-28T10:49:38")

    def test_rejects_manager_datetime_with_timezone(self):
        for timestamp in (
            "2026-07-28T12:49:38+02:00",
            "2026-07-28T10:49:38Z",
        ):
            with self.subTest(timestamp=timestamp):
                with self.assertRaises(sync_upstream.SyncError):
                    sync_upstream.validate_manager_local_datetime(timestamp)

    def test_extracts_only_dual_changelog_sections(self):
        changelog = """## 1.38.0-dualvot.1 (2026-07-27)

Dual update.

## 1.38.0 (2026-07-27)

Upstream update.

## 1.37.0-dualvot.3 (2026-07-26)

Older Dual update.
"""
        self.assertEqual(
            sync_upstream.extract_dual_sections(changelog),
            [
                "## 1.38.0-dualvot.1 (2026-07-27)\n\nDual update.",
                "## 1.37.0-dualvot.3 (2026-07-26)\n\nOlder Dual update.",
            ],
        )

    def test_unfolds_wrapped_manifest_values(self):
        manifest = (
            "Manifest-Version: 1.0\r\n"
            "Name: Dual VoT Patches\r\n"
            "Description: Google and Yandex voice-over tran\r\n"
            " slation\r\n"
            "Version: 1.38.0-dualvot.1\r\n"
        )
        parsed = sync_upstream.parse_manifest(manifest)
        self.assertEqual(parsed["Name"], "Dual VoT Patches")
        self.assertEqual(parsed["Description"], "Google and Yandex voice-over translation")
        self.assertEqual(parsed["Version"], "1.38.0-dualvot.1")

    def test_plan_rejects_retargeting_and_foreign_paths(self):
        version = "2.6.0-dev.1-dualvot.8.5.4"
        plan = dict(channel="dev", branch="dev", upstream_version="2.6.0-dev.1",
                    version=version, commit="1" * 40, release=True, tag=f"v{version}",
                    artifact_name=f"patches-{version}.mpp", artifact_sha256="2" * 64,
                    release_title=None, release_notes=None)
        with tempfile.TemporaryDirectory() as temp:
            directory = Path(temp)
            (directory / "plan.json").write_text(json.dumps(plan), encoding="utf-8")
            self.assertEqual(sync_upstream.load_plan(directory).version, version)
            for change in (dict(branch="main"), dict(tag="v0.0.0"),
                           dict(artifact_name="../secret"), dict(artifact_sha256="bad"),
                           dict(release=False), dict(release="false"), dict(commit=2),
                           dict(upstream_version="2.5.0")):
                with self.subTest(change=change):
                    (directory / "plan.json").write_text(json.dumps(plan | change), encoding="utf-8")
                    with self.assertRaises(sync_upstream.SyncError):
                        sync_upstream.load_plan(directory)

    def test_dev_defers_an_unpublished_shared_stable_base(self):
        with (
            tempfile.TemporaryDirectory() as temp,
            mock.patch.object(sync_upstream, "configure_git_identity"),
            mock.patch.object(sync_upstream, "ensure_upstream_remote"),
            mock.patch.object(sync_upstream, "checkout_channel"),
            mock.patch.object(sync_upstream, "run", return_value=mock.Mock(returncode=0)),
            mock.patch.object(sync_upstream, "bundle_version_from_git",
                              side_effect=["2.6.0", "2.5.0-dualvot.8.5.4", "2.5.0-dualvot.8.5.4", "2.6.0"]),
            mock.patch.object(sync_upstream, "write_github_output") as output,
            mock.patch.object(sync_upstream, "merge_ref") as merge,
        ):
            sync_upstream.prepare("dev", Path(temp), "owner/repo")
            self.assertEqual(output.call_args_list, [mock.call("updated", "false"), mock.call("deferred", "true")])
            merge.assert_not_called()

    def test_failed_publish_preserves_release_when_ref_state_is_unknown(self):
        version = "2.6.0-dev.1-dualvot.8.5.4"
        package = b"fixture"
        plan = sync_upstream.ReleasePlan(
            "dev", "dev", "2.6.0-dev.1", version, "1" * 40, True, f"v{version}",
            f"patches-{version}.mpp", hashlib.sha256(package).hexdigest(), None, None,
        )
        for fetch_code, contains_code, expected_cleanup, expected_success in (
            (1, 0, False, False), (0, 0, False, True), (0, 1, True, False), (0, 128, False, False)
        ):
            def execute(*args, **kwargs):
                if args[:2] == ("git", "push") and args[-1].endswith(":refs/heads/dev"):
                    raise sync_upstream.SyncError("lost push response")
                if args[:3] == ("git", "fetch", "--no-tags") and kwargs.get("check") is False:
                    return mock.Mock(returncode=fetch_code)
                if args[:3] == ("git", "merge-base", "--is-ancestor") and args[3].endswith("/candidate"):
                    return mock.Mock(returncode=contains_code)
                if args[:3] in (("gh", "release", "view"), ("git", "ls-remote", "--exit-code")):
                    return mock.Mock(returncode=1)
                return mock.Mock(returncode=0)

            with (
                self.subTest(fetch=fetch_code, ancestry=contains_code),
                tempfile.TemporaryDirectory() as temp,
                mock.patch.object(sync_upstream, "configure_git_identity"),
                mock.patch.object(sync_upstream, "load_plan", return_value=plan),
                mock.patch.object(sync_upstream, "output_of", return_value=plan.commit),
                mock.patch.object(sync_upstream, "run", side_effect=execute),
                mock.patch.object(sync_upstream, "cleanup_release") as cleanup,
            ):
                directory = Path(temp)
                (directory / plan.artifact_name).write_bytes(package)
                if expected_success:
                    sync_upstream.publish(directory, "owner/repo")
                else:
                    with self.assertRaisesRegex(sync_upstream.SyncError, "lost push response"):
                        sync_upstream.publish(directory, "owner/repo")
                self.assertEqual(cleanup.called, expected_cleanup)

    def test_publish_configures_git_identity_before_loading_plan(self):
        events = []

        def configure_identity():
            events.append("identity")

        def fail_to_load_plan(_):
            events.append("plan")
            raise sync_upstream.SyncError("stop after identity check")

        with (
            mock.patch.object(
                sync_upstream,
                "configure_git_identity",
                side_effect=configure_identity,
            ),
            mock.patch.object(
                sync_upstream,
                "load_plan",
                side_effect=fail_to_load_plan,
            ),
        ):
            with self.assertRaises(sync_upstream.SyncError):
                sync_upstream.publish(Path("unused"), "owner/repository")

        self.assertEqual(events, ["identity", "plan"])


if __name__ == "__main__":
    unittest.main()
