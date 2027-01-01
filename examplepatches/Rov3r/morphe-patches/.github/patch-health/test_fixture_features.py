import json
from pathlib import Path
import unittest
from unittest.mock import patch

import fixture_features as f
import fixture_report as r
import health


def records(version="508", supported=True, status="passed"):
    return [{"version": version, "supported": supported, "feature": feature, "status": status}
            for feature in f.CHECKS]


def raw(expected, status="passed"):
    return "\n".join(f"INSTRUMENTATION_RESULT: {key}={status}" for key in expected) + "\nINSTRUMENTATION_CODE: -1\n"


class FixtureTests(unittest.TestCase):
    def test_complete_and_incomplete_instrumentation(self):
        self.assertEqual(f.parse(raw(f.FULL), f.FULL), dict.fromkeys(f.FULL, "passed"))
        for malformed in (raw(f.FULL[:-1]), raw(f.FULL).replace("CODE: -1", "CODE: 0"),
                          raw(f.FULL) + f"INSTRUMENTATION_RESULT: {f.FULL[0]}=passed\n",
                          raw(f.FULL).replace("passed", "unknown")):
            with self.assertRaises(health.Blocked):
                f.parse(malformed, f.FULL)

    def test_attempts_only_repeated_match_is_confirmed(self):
        first = dict.fromkeys(f.FULL, "passed")
        second = first.copy()
        first[f.FULL[0]] = "failed"
        first[f.FULL[1]] = second[f.FULL[1]] = "failed"
        with patch.object(f.health, "run", return_value=(0, "Success")) as adb:
            with patch.object(f, "instrument", side_effect=[first, second]):
                result = f.run_attempts(Path("app"), Path("probe"), health.PACKAGE)
        self.assertEqual(result[f.FULL[0]], "blocked")
        self.assertEqual(result[f.FULL[1]], "failed")
        self.assertEqual(adb.call_args_list[-1].args[0], ["adb", "uninstall", health.PACKAGE])

    def test_install_failure_does_not_create_feature_failure(self):
        with patch.object(f.health, "run", return_value=(1, "")):
            with patch.object(f, "instrument") as instrument:
                self.assertEqual(f.run_attempts(Path("app"), Path("probe"), health.PACKAGE),
                                 f.blocked(f.FULL))
                instrument.assert_not_called()

    def test_subset_repatch_uses_exact_selection_and_two_failures(self):
        entry = {"version": "508", "supported": True}
        with patch.object(f.health, "patch_once", side_effect=[("patch", None), ("patch", None)]) as apply:
            self.assertEqual(f.check_subset(Path("."), Path("."), entry, Path("bundle"),
                                          Path("probe"), Path("key")), {"selection_isolation": "failed"})
        self.assertEqual(apply.call_count, 2)
        self.assertEqual(apply.call_args.args[-2:], (("Copy media link",), frozenset({"copy_link_button"})))

    def test_fixture_report_strict_complete_versions(self):
        good = records() + records("509", False)
        self.assertEqual(r.validate(json.dumps(good)), good)
        for bad in (good[:-1], good + [good[0]], records()[:-1] + [
            {"version": "508", "supported": False, "feature": f.CHECKS[-1], "status": "passed"}]):
            with self.assertRaises(ValueError):
                r.validate(json.dumps(bad))

    @patch.dict("os.environ", {"GITHUB_SHA": "a" * 40, "GITHUB_RUN_ID": "123"})
    def test_report_only_supported_confirmed_and_deduplicates(self):
        data = records() + records("509", False, "failed")
        data[0]["status"] = "failed"
        data[1]["status"] = "blocked"
        with patch.dict("os.environ", {"FIXTURE_FEATURE_RESULTS": json.dumps(data)}):
            with patch.object(r, "gh", side_effect=["[[]]", ""]) as gh:
                r.report()
                self.assertEqual(gh.call_count, 2)
                body = json.loads(gh.call_args.kwargs["input_text"])["body"]
                self.assertIn(f"patch-fixture-feature:vsco:508:{f.CHECKS[0]}:failed", body)
                self.assertNotIn("509", body)
            with patch.object(r, "gh", return_value=json.dumps([[{"body":
                f"<!-- patch-fixture-feature:vsco:508:{f.CHECKS[0]}:failed -->"}]])) as gh:
                r.report()
                gh.assert_called_once()


if __name__ == "__main__":
    unittest.main()
