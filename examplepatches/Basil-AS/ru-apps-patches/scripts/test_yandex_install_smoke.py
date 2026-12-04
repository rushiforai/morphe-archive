import json
import unittest
from unittest.mock import patch
import yandex_install_smoke as smoke


class YandexInstallSmokeTest(unittest.TestCase):
    def test_conflict_requires_exact_permission_owner_and_non_timeout_failure(self):
        expected = {'exit_code': 1, 'timeout': False, 'output':
                    'Failure [INSTALL_FAILED_DUPLICATE_PERMISSION: redeclare ' + smoke.PERMISSION +
                    ' already owned by ' + smoke.MUSIC + ']'}
        self.assertTrue(smoke.duplicate_permission(expected))
        for changed in [dict(expected, exit_code=0), dict(expected, timeout=True),
                        dict(expected, output=expected['output'].replace(smoke.PERMISSION, 'unrelated.permission')),
                        dict(expected, output=expected['output'].replace(smoke.MUSIC, 'unrelated.owner')),
                        dict(expected, output='Failure [INSTALL_FAILED_UPDATE_INCOMPATIBLE]')]:
            self.assertFalse(smoke.duplicate_permission(changed))

    def test_install_success_does_not_accept_missing_or_timed_out_confirmation(self):
        good = {'exit_code': 0, 'timeout': False, 'output': 'Performing Streamed Install\nSuccess\n'}
        self.assertTrue(smoke.success(good))
        self.assertFalse(smoke.success(dict(good, output='')))
        self.assertFalse(smoke.success(dict(good, timeout=True)))
        self.assertFalse(smoke.success(dict(good, exit_code=1)))

    def test_export_redacts_context_values_and_detects_actual_native_process_marker(self):
        raw = 'https://example.test/?secret=1 person@example.test token=secret android_id=abc /data/app/private/base.apk'
        safe = smoke.sanitized(raw)
        for value in ['https://', 'person@', 'secret', 'android_id=abc', '/data/app/']:
            self.assertNotIn(value, safe)
        self.assertFalse(smoke.crash_indicators('Unrelated failure mentions ' + smoke.WEATHER)['weather_named'])
        self.assertTrue(smoke.crash_indicators('Process: ' + smoke.WEATHER + ', PID: 123')['weather_named'])
        native = smoke.crash_indicators('pid: 123 >>> ' + smoke.WEATHER + ' <<<\nsignal 11 (SIGSEGV), libnative.so')
        self.assertTrue(native['weather_named'])
        self.assertEqual(native['signals'], ['SIGSEGV'])

    def test_ui_report_keeps_fixed_categories_without_exporting_account_text(self):
        xml = '<hierarchy><node package="ru.yandex.weatherplugin" text="Продолжить" />' \
              '<node package="ru.yandex.weatherplugin" text="person@example.test" content-desc="Private city" />' \
              '<node package="com.android.permissioncontroller" text="Allow location" /></hierarchy>'
        report = smoke.summarize_ui(xml)
        self.assertIn('continue_or_start', report['label_categories'])
        self.assertIn('location_permission', report['label_categories'])
        self.assertTrue(report['system_permission_nodes_present'])
        serialized = json.dumps(report)
        for value in ['person@', 'Private city', 'Продолжить', 'Allow location']:
            self.assertNotIn(value, serialized)

    def test_matching_splash_processes_do_not_establish_functional_readiness(self):
        splash = {'classification': 'process_survived_60_seconds',
                  'foreground_components': [smoke.WEATHER + '/.ui.common.activity.SplashActivity']}
        comparison = smoke.compare_launches(splash, splash)
        self.assertTrue(comparison['both_processes_survived_60_seconds'])
        self.assertTrue(comparison['same_foreground_components'])
        self.assertFalse(comparison['functional_readiness_established'])
        failed = smoke.compare_launches(splash, {'classification': 'crash_observed'})
        self.assertFalse(failed['both_processes_survived_60_seconds'])
        self.assertFalse(failed['same_foreground_components'])

    def test_failed_crash_reset_or_read_cannot_establish_a_launch_verdict(self):
        for clear_code, read_code, expected in [
            (1, 0, 'environment_or_observation_incomplete'),
            (0, 1, 'environment_or_observation_incomplete'),
            (0, 0, 'crash_observed'),
        ]:
            with self.subTest(clear_code=clear_code, read_code=read_code):
                def fake_adb(*args, **kwargs):
                    result = {'exit_code': 0, 'timeout': False, 'output': ''}
                    if args[:4] == ('shell', 'cmd', 'package', 'resolve-activity'):
                        result['output'] = smoke.WEATHER + '/.ui.common.activity.SplashActivity\n'
                    elif args == ('logcat', '-b', 'crash', '-c'):
                        result['exit_code'] = clear_code
                    elif args[:4] == ('logcat', '-b', 'crash', '-d'):
                        result.update(exit_code=read_code, output='Process: ' + smoke.WEATHER + ', PID: 123\n')
                    elif args[:2] == ('shell', 'pidof'):
                        result['output'] = '123\n'
                    return result
                with patch.object(smoke, 'adb', side_effect=fake_adb), \
                     patch.object(smoke, 'visible_ui', return_value={'classification': 'not_observed'}), \
                     patch.object(smoke.time, 'sleep'), \
                     patch.object(smoke.time, 'monotonic', side_effect=[0, 10.06, 30.11, 60.17]):
                    report = smoke.launch_weather()
                self.assertEqual(report['classification'], expected)
                self.assertEqual(report['crash_buffer']['cleared'], clear_code == 0)
                self.assertEqual(report['crash_buffer']['read_succeeded'], read_code == 0)


if __name__ == '__main__':
    unittest.main()
