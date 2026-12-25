import importlib.util
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('plan_release', ROOT / 'tools' / 'plan_release.py')
planner = importlib.util.module_from_spec(spec)
spec.loader.exec_module(planner)


class VersionTests(unittest.TestCase):
    def test_fix_and_perf(self):
        for msg in ('fix: repair search', 'perf(player): improve loading'):
            self.assertEqual(planner.decide((0, 1, 1), [msg])[0], (0, 1, 2))

    def test_feature(self):
        self.assertEqual(planner.decide((0, 1, 1), ['feat(tv): add a patch'])[0], (0, 2, 0))

    def test_breaking_header_and_footer(self):
        for msg in ('feat!: remove old option', 'refactor(tv)!: change API',
                    'fix: change API\n\nBREAKING CHANGE: incompatible'):
            self.assertEqual(planner.decide((0, 1, 1), [msg])[0], (1, 0, 0))

    def test_highest_level_wins(self):
        self.assertEqual(planner.decide((1, 2, 3), ['fix: a', 'feat: b'])[0], (1, 3, 0))

    def test_other_commits_get_fallback(self):
        for msg in ('docs: update readme', 'chore: cleanup', 'Merge branch dev into main'):
            self.assertEqual(planner.decide((0, 1, 1), [msg])[0], (0, 1, 2))

    def test_empty_range_is_not_a_release(self):
        self.assertIsNone(planner.decide((0, 1, 1), [])[0])

    def test_only_valid_conventional_prefix(self):
        self.assertEqual(planner.severity('feature: something'), 0)
        self.assertEqual(planner.severity('feat without colon'), 0)


class GitIntegrationTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.previous = os.getcwd()
        os.chdir(self.tmp.name)
        self.run_git('init', '-q')
        self.run_git('config', 'user.name', 'Test User')
        self.run_git('config', 'user.email', 'test@example.invalid')
        Path('test.txt').write_text('start', encoding='utf-8')
        self.run_git('add', 'test.txt')
        self.run_git('commit', '-q', '-m', 'initial')
        self.run_git('tag', 'v0.1.1')

    def tearDown(self):
        os.chdir(self.previous)
        self.tmp.cleanup()

    def run_git(self, *args):
        return subprocess.run(['git', *args], check=True, stdout=subprocess.PIPE,
                              stderr=subprocess.PIPE, text=True)

    def commit(self, msg):
        self.run_git('commit', '-q', '--allow-empty', '-m', msg)

    def test_empty_history_and_fix(self):
        self.assertIsNone(planner.make_plan('HEAD')['next_version'])
        self.commit('fix: repair search')
        plan = planner.make_plan('HEAD')
        self.assertEqual((plan['base_tag'], plan['next_version'], plan['commits_since_tag']),
                         ('v0.1.1', '0.1.2', 1))
        self.assertFalse(plan['tag_already_exists'])

    def test_unreachable_higher_tag_not_base_and_conflict_detected(self):
        self.run_git('switch', '-q', '-c', 'other')
        self.commit('feat: other')
        self.run_git('tag', 'v0.2.0')
        self.run_git('switch', '-q', '--detach', 'v0.1.1')
        self.commit('feat: my feature')
        plan = planner.make_plan('HEAD')
        self.assertEqual(plan['base_tag'], 'v0.1.1')
        self.assertEqual(plan['next_tag'], 'v0.2.0')
        self.assertTrue(plan['tag_already_exists'])

    def test_ignores_prerelease_tags(self):
        self.run_git('tag', 'v9.0.0-dev.1')
        self.commit('docs: update')
        self.assertEqual(planner.make_plan('HEAD')['base_tag'], 'v0.1.1')

    def test_no_tags_fails_closed(self):
        self.run_git('tag', '-d', 'v0.1.1')
        with self.assertRaises(ValueError):
            planner.make_plan('HEAD')


if __name__ == '__main__':
    unittest.main()
