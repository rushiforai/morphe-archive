import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import targets  # noqa: E402

PATCH = '''
import app.morphe.patcher.patch.bytecodePatch

private val manifest = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.toString() }
    }
}

val chatPatch = bytecodePatch(name = Group.CHAT.patchName, description = "a (b) {c}") {
    dependsOn(ledgerPatch)

    execute {
        // The rows, found once.
        val rows = shared { liveRows() }
        val spannable = "Landroid/text/SpannableString;"
        applyFeature(Registry.hideBadges) {
            val builder = classDefBy(find(chatLineBuilder).method.definingClass)
            bridge(Ext(BADGES, "x"), "${builder.type}->a:I")
        }
        %s
        applyFeature(Registry.pronouns) { usesSharedHooks(Registry.chatLook.id) }
    }
}
'''


class Sources(unittest.TestCase):
    def test_features_shared_parts_and_constants_pass(self):
        self.assertEqual([], targets.outside(PATCH % ""))

    def test_a_target_looked_for_outside_every_feature_fails(self):
        # Q4-2: the chat line builder was looked for between the features, so one missing target stopped the chat patch.
        found = targets.outside(PATCH % "val builder = classDefBy(find(chatLineBuilder).method.definingClass)")
        self.assertEqual([(21, "val builder = classDefBy(find(chatLineBuilder).method.definingClass)")], found)

    def test_a_shared_part_kept_with_run_catching_fails(self):
        self.assertEqual(1, len(targets.outside(PATCH % "val rows2 = runCatching { liveRows() }")))

    def test_a_statement_over_lines_is_one(self):
        found = targets.outside(PATCH % "val line = builder.methods.singleOrNull {\n            it.returnType == \"V\"\n        }")
        self.assertEqual([(21, "val line = builder.methods.singleOrNull {")], found)

    def test_a_resource_patch_and_an_import_are_not_bytecode_patches(self):
        self.assertEqual([], targets.outside(PATCH.replace("bytecodePatch(name", "resourcePatch(name") % "find(x)"))

    def test_strings_and_comments_hold_no_code(self):
        self.assertEqual('a     "   "b', targets.code_only('a/*c*/"x}{"b'))
        self.assertEqual([], targets.outside(PATCH % '// find(chatLineBuilder) outside\n        val text = "find($a)"'))

    def test_a_string_template_is_code(self):
        # Q11b-6: a template was emptied with its string, so a constant that finds a target passed.
        self.assertEqual('"  ${f(x)} "', targets.code_only('"a ${f(x)}b"'))
        found = targets.outside(PATCH % 'val type = "L${find(chatLineBuilder).method.definingClass}"')
        self.assertEqual([(21, 'val type = "L${find(chatLineBuilder).method.definingClass}"')], found)

    def test_more_after_a_feature_or_a_shared_part_fails(self):
        # Q11b-6: the rules matched a statement's start only, and a semicolon did not end a statement.
        self.assertEqual([(21, "find(chatRow)")], targets.outside(PATCH % "applyFeature(Registry.a) {}; find(chatRow)"))
        self.assertEqual(1, len(targets.outside(PATCH % "val rows2 = shared { liveRows() }.get()")))
        self.assertEqual(1, len(targets.outside(PATCH % "applyFeature(Registry.a) { }.also { find(chatRow) }")))
        self.assertEqual(1, len(targets.outside(PATCH % "applyFeatureLater(Registry.a) { find(chatRow) }")))

    def test_a_finalize_block_is_read_too(self):
        source = PATCH.replace("        applyFeature(Registry.pronouns)", "    }\n    finalize {\n        applyFeature(Registry.pronouns)") % ""
        self.assertEqual([], targets.outside(source))
        found = targets.outside(source.replace("finalize {\n", "finalize {\n        find(chatRow)\n"))
        self.assertEqual(["find(chatRow)"], [text for _, text in found])

    def test_an_execute_or_a_finalize_inside_a_feature_is_the_features(self):
        # Q11c-4: a call named execute or finalize inside a feature or a shared part was read as the patch's own block.
        inner = "applyFeature(Registry.a) {\n            executor.execute {\n                find(chatRow)\n            }\n        }"
        self.assertEqual([], targets.outside(PATCH % inner))
        inner = "val held = shared {\n            helper.finalize { find(chatRow) }\n        }"
        self.assertEqual([], targets.outside(PATCH % inner))
        inner = "applyFeature(Registry.a) {\n            execute {\n                find(chatRow)\n            }\n        }"
        self.assertEqual([], targets.outside(PATCH % inner), "a block named execute inside a feature is not the patch's")

    def test_a_shared_part_with_its_type_or_spaces_and_lines_is_one(self):
        # Q11c-4: only "val x = shared {" passed: a type argument, more spaces or a line between were refused.
        for written in ("val rows2 = shared<LiveRows> { liveRows() }", "val rows2 = shared<Pair<A, B>> { liveRows() }",
                        "val  rows2  =  shared  { liveRows() }", "val rows2 =\n            shared { liveRows() }",
                        "val rows2 = shared\n        {\n            liveRows()\n        }",
                        "val rows2: Shared<LiveRows> = shared { liveRows() }",
                        "applyFeature( Registry.a )\n        {\n            find(chatRow)\n        }"):
            self.assertEqual([], targets.outside(PATCH % written), written)
        self.assertEqual(1, len(targets.outside(PATCH % "val rows2 = shared\n        {\n            liveRows()\n        }.get()")))
        self.assertEqual(1, len(targets.outside(PATCH % "val rows2 = sharedLater<LiveRows> { liveRows() }")))

    def test_a_folder_of_sources_passes_fails_or_checks_nothing(self):
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            self.assertEqual(2, targets.sources(root))
            (root / "chat").mkdir()
            (root / "chat" / "Chat.kt").write_text(PATCH % "", encoding="utf-8")
            self.assertEqual(0, targets.sources(root))
            (root / "chat" / "Chat.kt").write_text(PATCH % "val line = find(chatLineBuilder)", encoding="utf-8")
            self.assertEqual(1, targets.sources(root))

    def test_sources_with_no_bytecode_patch_check_nothing(self):
        # Q11b-5: Kotlin files with no bytecode patch (or Morphe renaming it) passed as checked.
        with tempfile.TemporaryDirectory() as folder:
            root = pathlib.Path(folder)
            (root / "Chat.kt").write_text(PATCH.replace("bytecodePatch(name", "resourcePatch(name") % "", encoding="utf-8")
            self.assertEqual(2, targets.sources(root))


RECORD = {"release": "1.0.0", "features": {
    "chat.hide_badges": ["chat.line_builder"],
    "chat.pronouns": ["chat.line_builder", "chat.span_group", "chat.user"],
    "chat.timestamps": ["chat.span_group"],
    "chat.timestamps.sent_time": ["chat.row"],
}}
# A run that finds what the record's features found.
SAME = {feature: list(found) for feature, found in RECORD["features"].items() if feature != "chat.timestamps.sent_time"}


class Releases(unittest.TestCase):
    def test_the_same_targets_and_new_features_pass(self):
        found = {"chat.hide_badges": ["chat.line_builder"], "chat.pronouns": ["chat.user"], "chat.timestamps": ["chat.span_group"],
                 "chat.new": ["chat.anything"]}
        self.assertEqual([], targets.compare(found, RECORD))

    def test_a_shared_part_that_brings_a_new_target_fails(self):
        # Q11b-1: the times took the line builder's shared part (builder, sender), which 1.0.0's times never needed.
        found = {**SAME, "chat.timestamps": ["chat.span_group", "chat.line_builder", "chat.user"]}
        problems = targets.compare(found, RECORD)
        self.assertEqual(1, len(problems))
        self.assertIn("chat.timestamps, released in 1.0.0, now also looks for chat.line_builder, chat.user", problems[0])

    def test_a_released_feature_missing_from_the_run_fails(self):
        # Q11b-5: a renamed feature looked new, and the released one was never compared again.
        found = {"chat.hide_badges": ["chat.line_builder"], "chat.pronouns": ["chat.user"], "chat.times": ["chat.span_group", "chat.user"]}
        problems = targets.compare(found, RECORD)
        self.assertEqual(["chat.timestamps, released in 1.0.0, is not in this run: rename it in the record with the feature"], problems)

    def test_a_record_with_targets_outside_its_features_fails(self):
        # Q11b-5: such a record let any released feature take those targets.
        record = {"release": "1.0.0", "features": {"chat.pronouns": ["chat.user"], targets.OUTSIDE: ["chat.span_group"]}}
        problems = targets.compare({"chat.pronouns": ["chat.user", "chat.span_group"]}, record)
        self.assertEqual(2, len(problems))
        self.assertIn("chat.span_group", problems[0])
        self.assertIn("chat.pronouns, released in 1.0.0, now also looks for chat.span_group", problems[1])

    def test_a_new_target_in_a_released_feature_fails(self):
        found = {**SAME, "chat.hide_badges": ["chat.line_builder", "chat.emote_token"]}
        problems = targets.compare(found, RECORD)
        self.assertEqual(1, len(problems))
        self.assertIn("chat.hide_badges, released in 1.0.0, now also looks for chat.emote_token", problems[0])

    def test_a_part_the_feature_works_without_may_take_one(self):
        self.assertEqual([], targets.compare({**SAME, "chat.hide_badges.extra": ["chat.emote_token"]}, RECORD))

    def test_a_released_part_may_take_a_new_target(self):
        # Q11c-5: a part works without its targets, so one it took after the release leaves no released feature out; only
        # a new part ("chat.hide_badges.extra") passed, a recorded one ("chat.timestamps.sent_time") failed.
        found = {**SAME, "chat.timestamps.sent_time": ["chat.row", "chat.live_message"]}
        self.assertEqual([], targets.compare(found, RECORD))
        found = {**SAME, "chat.timestamps": ["chat.span_group", "chat.live_message"]}
        self.assertEqual(1, len(targets.compare(found, RECORD)), "the feature itself still may not")

    def test_a_run_or_a_record_with_nothing_in_it_checks_nothing(self):
        # Q11b-5: an empty run or record passed as checked.
        with tempfile.TemporaryDirectory() as folder:
            kept = (targets.newest_record, targets.found_in_run)
            try:
                record = pathlib.Path(folder) / "1.0.0.json"
                targets.newest_record = lambda: record
                record.write_text('{"release": "1.0.0", "features": {"chat.look": []}}', encoding="utf-8")
                targets.found_in_run = lambda apkm, out: {}
                self.assertEqual(2, targets.check("twitch.apkm", folder))
                self.assertEqual(2, targets.record("1.1.0", "twitch.apkm", folder))
                targets.found_in_run = lambda apkm, out: {"chat.look": []}
                self.assertEqual(0, targets.check("twitch.apkm", folder))
                record.write_text('{"release": "1.0.0", "features": {}}', encoding="utf-8")
                self.assertEqual(2, targets.check("twitch.apkm", folder))
            finally:
                targets.newest_record, targets.found_in_run = kept

    def test_a_target_looked_for_outside_every_feature_fails(self):
        problems = targets.compare({**SAME, targets.OUTSIDE: ["chat.line_builder"]}, RECORD)
        self.assertEqual(["chat.line_builder is looked for outside every feature"], problems)

    def test_the_newest_record_is_the_highest_version(self):
        with tempfile.TemporaryDirectory() as folder:
            for name in ("1.0.0", "1.10.0", "1.9.0"):
                (pathlib.Path(folder) / f"{name}.json").write_text("{}", encoding="utf-8")
            self.assertEqual("1.10.0", targets.newest_record(pathlib.Path(folder)).stem)
            self.assertIsNone(targets.newest_record(pathlib.Path(folder) / "none"))

    def test_the_kept_records_read(self):
        record = targets.newest_record()
        self.assertIsNotNone(record, "gates/targets holds the record of the last release")
        data = __import__("json").loads(record.read_text(encoding="utf-8"))
        self.assertEqual(record.stem, data["release"])
        self.assertTrue(data["features"])
        self.assertNotIn(targets.OUTSIDE, data["features"], "each target is counted for the features that used it")

    def test_1_0_0s_times_looked_for_their_span_group_only(self):
        data = __import__("json").loads((targets.RECORDS / "1.0.0.json").read_text(encoding="utf-8"))
        self.assertEqual(["chat.span_group"], data["features"]["chat.timestamps"])


if __name__ == "__main__":
    unittest.main()
