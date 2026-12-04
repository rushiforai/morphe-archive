import unittest
from pathlib import Path
import tempfile
import warnings
import zipfile

import yandex_startup_smoke as smoke


def history(*pairs):
    return [{'name': name, 'startup_outcome': outcome} for name, outcome in pairs]


class YandexStartupSmokeTest(unittest.TestCase):
    def test_signing_control_preserves_sdk_meta_inf_and_rejects_duplicate_names(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            files = {'AndroidManifest.xml': b'manifest', 'resources.arsc': b'resources',
                     'classes.dex': b'dex', 'META-INF/services/example.Factory': b'factory',
                     'META-INF/example.kotlin_module': b'kotlin'}

            def write(name, entries, signature):
                target = root / name
                with zipfile.ZipFile(target, 'w') as archive:
                    for path, content in entries.items():
                        archive.writestr(path, content)
                    archive.writestr('META-INF/CERT.SF', signature)
                return target

            original = write('original.apk', files, b'original signature')
            resigned = write('resigned.apk', files, b'new signature')
            self.assertEqual(smoke.strict_resigning_payload(original), smoke.strict_resigning_payload(resigned))
            self.assertEqual(smoke.strict_resigning_payload(original)['sdk_meta_inf_entries'], 2)
            damaged = write('damaged.apk', {k: v for k, v in files.items() if not k.endswith('example.Factory')}, b'new signature')
            self.assertNotEqual(smoke.strict_resigning_payload(original), smoke.strict_resigning_payload(damaged))
            with warnings.catch_warnings():
                warnings.simplefilter('ignore', UserWarning)
                with zipfile.ZipFile(resigned, 'a') as archive:
                    archive.writestr('META-INF/example.kotlin_module', b'duplicate')
            with self.assertRaisesRegex(ValueError, 'Duplicate ZIP'):
                smoke.strict_resigning_payload(resigned)

    def test_original_must_reach_container_before_any_attribution(self):
        for outcome in smoke.BLOCKED | smoke.INCOMPLETE:
            decision = smoke.next_step(history(('original_no_music', outcome)))
            self.assertIsNone(decision['next_case'])
            self.assertEqual(decision['classification'], 'original_baseline_inconclusive')

    def test_signature_and_rebuild_controls_stop_before_unrelated_patch_subsets(self):
        original = history(('original_no_music', 'container_reached'))
        resigned_failure = original + history(('resigned_no_music', 'splash_persisted'))
        self.assertEqual(smoke.next_step(resigned_failure)['classification'], 'resigning_alone_blocks_startup')
        permission_failure = original + history(('resigned_no_music', 'container_reached'),
                                                ('permission_with_music', 'splash_persisted'))
        self.assertEqual(smoke.next_step(permission_failure)['next_case'], 'rebuild_no_music')
        rebuilt = permission_failure + history(('rebuild_no_music', 'container_reached'))
        self.assertEqual(smoke.next_step(rebuilt)['classification'], 'permission_coexistence_or_resource_rebuild_blocks_startup')
        failed_rebuild = permission_failure + history(('rebuild_no_music', 'splash_persisted'))
        self.assertEqual(smoke.next_step(failed_rebuild)['classification'], 'morphe_noop_rebuild_control_blocks_startup')

    def test_analytics_attribution_requires_successful_candidate_and_full_profile_control(self):
        cases = history(('original_no_music', 'container_reached'), ('resigned_no_music', 'container_reached'),
                        ('permission_with_music', 'container_reached'),
                        ('without_analytics_with_music', 'container_reached'))
        self.assertEqual(smoke.next_step(cases)['next_case'], 'full_profile_with_music')
        self.assertEqual(smoke.next_step(cases + history(('full_profile_with_music', 'splash_persisted')))['classification'],
                         'analytics_patch_inclusion_blocks_startup')
        self.assertEqual(smoke.next_step(cases + history(('full_profile_with_music', 'container_reached')))['classification'],
                         'previous_full_profile_blocker_not_reproduced')
        self.assertEqual(smoke.next_step(cases + history(('full_profile_with_music', 'measurement_incomplete')))['classification'],
                         'environment_or_measurement_inconclusive')

    def test_nonanalytics_subsets_separate_single_group_and_combination_failures(self):
        cases = history(('original_no_music', 'container_reached'), ('resigned_no_music', 'container_reached'),
                        ('permission_with_music', 'container_reached'),
                        ('without_analytics_with_music', 'splash_persisted'))
        expected = {
            (True, False): 'ads_patch_subset_blocks_startup',
            (False, True): 'vpn_patch_subset_blocks_startup',
            (True, True): 'both_isolated_subsets_block_startup',
            (False, False): 'nonanalytics_combination_blocks_startup',
        }
        for (ads_blocked, vpn_blocked), classification in expected.items():
            branch = cases + history(('ads_with_music', 'splash_persisted' if ads_blocked else 'container_reached'),
                                     ('vpn_with_music', 'splash_persisted' if vpn_blocked else 'container_reached'))
            self.assertEqual(smoke.next_step(branch)['classification'], classification)

    def test_live_splash_or_unusable_crash_buffer_is_not_successful_startup(self):
        good = {'classification': 'process_survived_60_seconds', 'foreground_components': [smoke.CONTAINER],
                'crash_buffer': {'cleared': True, 'read_succeeded': True}}
        self.assertEqual(smoke.startup_outcome(good), 'container_reached')
        self.assertEqual(smoke.startup_outcome(dict(good, foreground_components=[smoke.SPLASH])), 'splash_persisted')
        self.assertEqual(smoke.startup_outcome(dict(good, foreground_components=[])), 'measurement_incomplete')
        for field in ['cleared', 'read_succeeded']:
            self.assertEqual(smoke.startup_outcome(dict(good, crash_buffer=dict(good['crash_buffer'], **{field: False}))),
                             'measurement_incomplete')

    def test_every_adaptive_path_is_bounded_and_never_repeats_a_case(self):
        def visit(cases):
            decision = smoke.next_step(cases)
            if decision['next_case'] is None:
                self.assertLessEqual(len(cases), 6)
                return
            self.assertNotIn(decision['next_case'], {case['name'] for case in cases})
            self.assertLess(len(cases), 6)
            for outcome in ['container_reached', 'splash_persisted', 'measurement_incomplete']:
                visit(cases + history((decision['next_case'], outcome)))
        visit([])


if __name__ == '__main__':
    unittest.main()
