import unittest
from unittest.mock import patch

from select_main_ci_artifact import select, select_artifact, select_run


SOURCE = "a" * 40


def run(**changes):
    return {"id": 101, "head_sha": SOURCE, "head_branch": "main", "event": "push",
            "status": "completed", "conclusion": "success", **changes}


def artifact(**changes):
    return {"id": 201, "name": f"patch-bundle-{SOURCE}", "expired": False,
            "workflow_run": {"id": 101, "head_sha": SOURCE}, **changes}


class MainCiArtifactTests(unittest.TestCase):
    def test_queries_unfiltered_workflow_history_then_filters_locally(self):
        repository = "owner/repo"
        runs_path = "repos/owner/repo/actions/workflows/ci.yml/runs?per_page=100"
        artifacts_path = f"repos/owner/repo/actions/runs/101/artifacts?name=patch-bundle-{SOURCE}&per_page=100"

        def response(path):
            if path == runs_path:
                # The fresh main run exists only in the complete run history;
                # the server-side filtered index below has not included it yet.
                return [{"workflow_runs": [run(id=102, head_branch="dev")]},
                        {"workflow_runs": [run()]}]
            if path == artifacts_path:
                return [{"artifacts": [artifact()]}]
            if "/runs?" in path:
                return [{"workflow_runs": []}]
            self.fail(f"Unexpected API request: {path}")

        with patch("select_main_ci_artifact.api_pages", side_effect=response) as pages:
            selected_run, selected_artifact = select(repository, SOURCE)
        self.assertEqual(101, selected_run["id"])
        self.assertEqual(201, selected_artifact["id"])
        self.assertEqual([runs_path, artifacts_path], [call.args[0] for call in pages.call_args_list])

    def test_selects_exact_successful_main_push_among_unrelated_runs(self):
        selected = select_run([run(id=102, head_branch="beta"), run(id=103, head_sha="b" * 40), run()], SOURCE)
        self.assertEqual(101, selected["id"])

    def test_wrong_sha_branch_event_failure_or_incomplete_cannot_be_fallback(self):
        for change in ({"head_sha": "b" * 40}, {"head_branch": "dev"}, {"event": "pull_request"},
                       {"conclusion": "failure"}, {"status": "in_progress"}):
            with self.subTest(change=change), self.assertRaisesRegex(ValueError, "found 0"):
                select_run([run(**change)], SOURCE)

    def test_ambiguous_successful_runs_are_rejected(self):
        with self.assertRaisesRegex(ValueError, "found 2"):
            select_run([run(), run(id=102)], SOURCE)

    def test_returns_exact_immutable_artifact_id(self):
        selected = select_artifact([artifact(id=202, name="jvm-test-results"), artifact()], SOURCE, 101)
        self.assertEqual(201, selected["id"])

    def test_wrong_name_expired_missing_and_duplicate_artifacts_are_rejected(self):
        for items in ([], [artifact(name="other")], [artifact(expired=True)], [artifact(), artifact(id=202)]):
            with self.subTest(items=items), self.assertRaisesRegex(ValueError, "exactly one"):
                select_artifact(items, SOURCE, 101)

    def test_artifact_origin_must_match_selected_run_and_commit(self):
        for origin in ({"id": 102, "head_sha": SOURCE}, {"id": 101, "head_sha": "b" * 40}):
            with self.subTest(origin=origin), self.assertRaisesRegex(ValueError, "origin"):
                select_artifact([artifact(workflow_run=origin)], SOURCE, 101)


if __name__ == "__main__":
    unittest.main()
