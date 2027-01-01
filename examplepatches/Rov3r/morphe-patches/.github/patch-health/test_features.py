import json
import unittest
from unittest.mock import patch

import features
import feature_report
from health import Blocked


def records(status="passed"):
    return [{"feature": feature, "status": status} for feature in features.FEATURES]


def output(status="passed"):
    return "\n".join(f"INSTRUMENTATION_RESULT: {feature}={status}"
                     for feature in features.FEATURES) + "\nINSTRUMENTATION_CODE: -1\n"


class FeatureTests(unittest.TestCase):
    def test_complete_instrumentation(self):
        self.assertEqual(features.parse(output()),
                         dict.fromkeys(features.FEATURES, "passed"))

    def test_partial_invalid_or_crashed_probe_blocked(self):
        for invalid in (output().replace("CODE: -1", "CODE: 0"),
                        output().replace("filename-template=passed", "filename-template=unknown"),
                        output().replace("INSTRUMENTATION_RESULT: filename-template=passed\n", ""),
                        output() + "INSTRUMENTATION_RESULT: filename-template=passed\n"):
            with self.subTest(invalid=invalid), self.assertRaises(Blocked):
                features.parse(invalid)

    def test_repeated_failure_and_nonreproducible_failure(self):
        first = dict.fromkeys(features.FEATURES, "passed")
        second = first.copy()
        first["filename-template"] = second["filename-template"] = "failed"
        first["detail-actions"] = "failed"
        results = {item["feature"]: item["status"] for item in features.combine(first, second)}
        self.assertEqual(results["filename-template"], "failed")
        self.assertEqual(results["detail-actions"], "blocked")
        self.assertEqual(results["hls-playlist"], "passed")

    def test_validate_rejects_unknown_and_duplicate(self):
        for bad in (records()[:-1], records()[:-1] + [records()[0]],
                    records()[:-1] + [{"feature": "new", "status": "failed"}],
                    records()[:-1] + [{"feature": features.FEATURES[-1], "status": "unexpected"}]):
            with self.assertRaises(ValueError):
                feature_report.validate(json.dumps(bad))

    @patch.dict("os.environ", {"GITHUB_SHA": "a" * 40, "GITHUB_RUN_ID": "123"})
    def test_feature_issue_only_confirmed_failure_no_duplicate(self):
        values = records()
        values[0]["status"] = "failed"
        values[1]["status"] = "blocked"
        with patch.dict("os.environ", {"FEATURE_RESULTS": json.dumps(values)}):
            with patch.object(feature_report, "gh", side_effect=["[[]]", ""]) as gh:
                feature_report.report_features()
                self.assertEqual(gh.call_count, 2)
                body = json.loads(gh.call_args.kwargs["input_text"])["body"]
                self.assertIn("patch-feature:vsco:filename-template:failed", body)
                self.assertNotIn("detail-actions", body)
            existing = [[{"body": "<!-- patch-feature:vsco:filename-template:failed -->"}]]
            with patch.object(feature_report, "gh", return_value=json.dumps(existing)) as gh:
                feature_report.report_features()
                gh.assert_called_once()

    def test_no_issue_when_blocked_or_passed(self):
        for status in ("passed", "blocked"):
            with patch.dict("os.environ", {"FEATURE_RESULTS": json.dumps(records(status))}):
                with patch.object(feature_report, "gh") as gh:
                    feature_report.report_features()
                    gh.assert_not_called()


if __name__ == "__main__":
    unittest.main()
