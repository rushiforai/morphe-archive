import json
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

import android_smoke as smoke


def result(code=0, output='', timeout=False):
    return {'exit_code': code, 'timeout': timeout, 'output': output}


class AndroidSmokeTest(unittest.TestCase):
    def test_pid_query_requires_numeric_pid_and_successful_command(self):
        self.assertTrue(smoke.process_sample(result(output='123 456\n'))['process_present'])
        absent = smoke.process_sample(result(1))
        self.assertTrue(absent['probe_succeeded'])
        self.assertFalse(absent['process_present'])
        for failed in [result(1, 'error: device offline'), result(output='error: closed'),
                       result(124, '123', True), result(output='0'), result(output='')]:
            with self.subTest(failed=failed):
                sample = smoke.process_sample(failed)
                self.assertFalse(sample['probe_succeeded'])
                self.assertFalse(sample['process_present'])

    def test_adb_timeout_preserves_partial_output_without_calling_it_a_process(self):
        with patch.object(smoke, 'adb', side_effect=subprocess.TimeoutExpired(['adb'], 1, output=b'123')):
            observed = smoke.observe_adb('shell', 'pidof', smoke.PACKAGE)
        self.assertTrue(observed['timeout'])
        self.assertEqual(observed['output'], '123')
        self.assertFalse(smoke.process_sample(observed)['process_present'])

    def test_foreign_verify_error_is_not_an_app_crash(self):
        indicators = smoke.crash_indicators('Process: com.example.other\njava.lang.VerifyError: broken', '')
        self.assertFalse(indicators['app_crash'])
        for marker in ['Process: ', 'Cmdline: ', '>>> ']:
            with self.subTest(marker=marker):
                self.assertTrue(smoke.crash_indicators(marker + smoke.PACKAGE + '\n', '')['app_crash'])
        self.assertFalse(smoke.crash_indicators('Process: ' + smoke.PACKAGE + '.other\n', '')['app_crash'])

    def test_events_are_attributed_to_exact_package_or_its_subprocess(self):
        own = smoke.crash_indicators('', f'I/am_anr( 42): [0,123,{smoke.PACKAGE},reason]\n')
        self.assertTrue(own['app_anr'])
        foreign = smoke.crash_indicators('', f'I/am_anr( 42): [0,123,{smoke.PACKAGE}.other,reason]\n')
        self.assertFalse(foreign['app_anr'])
        child = smoke.crash_indicators('', f'I/am_crash ( 42): [0,123,{smoke.PACKAGE}:remote,reason]\n')
        self.assertTrue(child['app_crash'])
        mentioned = smoke.crash_indicators('', f'I/am_anr( 42): [0,123,com.example.other,waiting for {smoke.PACKAGE}]\n')
        self.assertFalse(mentioned['app_anr'])
        child_death = smoke.crash_indicators('', f'I/am_proc_died( 42): [0,123,{smoke.PACKAGE}:remote,reason]\n')
        self.assertFalse(child_death['app_process_died'])

    def launch(self, *, pid_results=None, start_output='Status: ok\n', crash='', events='',
               crash_clear_code=0, cleanup_output='', start_exit_code=0, start_timeout=False,
               system_server_results=None):
        pid_results = iter(pid_results or [(0, '123\n')] * 6)
        system_server_results = iter(system_server_results or [(0, '42\n')] * 4)
        calls = []

        def fake_adb(*args, **kwargs):
            calls.append(args)
            code, output = 0, ''
            if args[:4] == ('shell', 'pm', 'list', 'packages'):
                output = cleanup_output
            elif args[0] in {'install', 'install-multiple', 'uninstall'}:
                output = 'Success\n'
            elif args[:4] == ('shell', 'cmd', 'package', 'resolve-activity'):
                output = smoke.PACKAGE + '/.MainActivity\n'
            elif args[:3] == ('shell', 'am', 'start'):
                if start_timeout:
                    raise subprocess.TimeoutExpired(args, 120, output=start_output)
                code, output = start_exit_code, start_output
            elif args[:3] == ('shell', 'pidof', 'system_server'):
                code, output = next(system_server_results)
            elif args[:2] == ('shell', 'pidof'):
                code, output = next(pid_results)
            elif args[:3] == ('shell', 'dumpsys', 'activity'):
                output = 'topResumedActivity ' + smoke.PACKAGE + '/.MainActivity\n'
            elif args[:4] == ('logcat', '-b', 'crash', '-c'):
                code = crash_clear_code
            elif args[:4] == ('logcat', '-b', 'crash', '-d'):
                output = crash
            elif args[:4] == ('logcat', '-b', 'events', '-d'):
                output = events
            return subprocess.CompletedProcess(args, code, output)

        with tempfile.TemporaryDirectory() as directory:
            apk = Path(directory) / 'fixture.apk'
            apk.write_bytes(b'local test input; APK parsing is outside this observation test')
            with patch.object(smoke, 'adb', side_effect=fake_adb), patch.object(smoke.time, 'sleep'):
                report = smoke.launch_case('fixture', [apk])
        return report, calls

    def test_two_valid_launch_observations_do_not_claim_functional_success(self):
        report, calls = self.launch()
        self.assertEqual(report['classification'], 'process_survived')
        self.assertEqual(len(report['checks']), 2)
        self.assertFalse(report['functional_tested'])
        self.assertEqual(calls.count(('logcat', '-b', 'crash', '-c')), 2)
        self.assertEqual(calls.count(('logcat', '-b', 'events', '-c')), 2)

    def test_nonempty_adb_error_does_not_pass_launch(self):
        report, _ = self.launch(pid_results=[(1, 'error: device offline')] * 6)
        self.assertEqual(report['classification'], 'measurement_incomplete')

    def test_am_start_exit_zero_with_error_does_not_pass_launch(self):
        report, _ = self.launch(start_output='Error: Activity class does not exist.\n')
        self.assertEqual(report['classification'], 'launch_failed')

    def test_start_timeout_or_offline_is_incomplete_even_when_later_probes_recover(self):
        for failure in [dict(start_timeout=True, start_output='Status: ok\n'),
                        dict(start_exit_code=1, start_output='error: device offline\n'),
                        dict(start_output='error: device offline\n'), dict(start_output='')]:
            with self.subTest(failure=failure):
                report, _ = self.launch(**failure)
                self.assertEqual(report['classification'], 'measurement_incomplete')
                for check in report['checks']:
                    self.assertFalse(check['launch_observation_complete'])
                    self.assertTrue(all(sample['process_present'] for sample in check['samples']))

    def test_system_server_restart_invalidates_otherwise_healthy_observation(self):
        report, _ = self.launch(system_server_results=[(0, '42'), (0, '99'), (0, '99'), (0, '99')])
        self.assertEqual(report['classification'], 'measurement_incomplete')
        self.assertFalse(report['checks'][0]['system_server_unchanged'])

    def test_failed_system_server_probe_invalidates_otherwise_healthy_observation(self):
        for failure in [(1, 'error: device offline'), (1, ''), (0, 'error: closed')]:
            with self.subTest(failure=failure):
                report, _ = self.launch(system_server_results=[(0, '42'), failure, (0, '42'), (0, '42')])
                self.assertEqual(report['classification'], 'measurement_incomplete')
                self.assertFalse(report['checks'][0]['system_server_unchanged'])

    def test_failed_crash_buffer_clear_cannot_attribute_stale_crash(self):
        report, _ = self.launch(crash='Process: ' + smoke.PACKAGE, crash_clear_code=1)
        self.assertEqual(report['classification'], 'measurement_incomplete')

    def test_live_process_with_anr_does_not_pass_launch(self):
        report, _ = self.launch(events=f'I/am_anr( 42): [0,123,{smoke.PACKAGE},reason]\n')
        self.assertEqual(report['classification'], 'anr')

    def test_process_restart_and_death_do_not_pass_launch(self):
        report, _ = self.launch(pid_results=[(0, '123'), (0, '456'), (0, '456')] * 2)
        self.assertEqual(report['classification'], 'process_restarted')
        report, _ = self.launch(events=f'I/am_proc_died( 42): [0,123,{smoke.PACKAGE},reason]\n')
        self.assertEqual(report['classification'], 'process_restarted')
        report, _ = self.launch(pid_results=[(0, '123'), (1, ''), (1, '')] * 2)
        self.assertEqual(report['classification'], 'process_exited')

    def test_failed_cleanup_prevents_installation(self):
        report, calls = self.launch(cleanup_output='package:' + smoke.PACKAGE + '\n')
        self.assertEqual(report['classification'], 'measurement_incomplete')
        self.assertFalse(any(args[0] in {'install', 'install-multiple'} for args in calls))

    def test_real_device_is_rejected_before_case_can_uninstall_apps(self):
        with tempfile.TemporaryDirectory() as directory:
            report_path = Path(directory)
            (report_path / 'preparation.json').write_text(json.dumps({}))

            def real_device(*args, **kwargs):
                output = 'physical-serial\n' if args[0] == 'get-serialno' else 'qcom\n'
                return subprocess.CompletedProcess(args, 0, output)

            with patch.object(smoke, 'REPORT', report_path), patch.object(smoke, 'adb', side_effect=real_device), \
                    patch.object(smoke, 'launch_case') as launch:
                with self.assertRaisesRegex(ValueError, 'outside an Android emulator'):
                    smoke.run()
                launch.assert_not_called()
        smoke.require_emulator('emulator-5554', 'ranchu')

    def test_diagnostic_completion_does_not_convert_observed_crash_to_runtime_success(self):
        with tempfile.TemporaryDirectory() as directory:
            report_path = Path(directory)
            (report_path / 'preparation.json').write_text(json.dumps({}))

            def emulator(*args, **kwargs):
                output = 'emulator-5554\n' if args[0] == 'get-serialno' else 'ranchu\n'
                return subprocess.CompletedProcess(args, 0, output)

            for state, expected_exit in [('crash', 0), ('measurement_incomplete', 1)]:
                with self.subTest(state=state):
                    with patch.object(smoke, 'REPORT', report_path), patch.object(smoke, 'adb', side_effect=emulator), \
                            patch.object(smoke, 'launch_case', side_effect=lambda name, files: {'name': name, 'classification': state}), \
                            patch('builtins.print'):
                        self.assertEqual(smoke.run(), expected_exit)
                    report = json.loads((report_path / 'launches.json').read_text())
                    self.assertTrue(report['diagnostic_completion_is_not_runtime_success'])
                    self.assertFalse(report['functional_tested'])


if __name__ == '__main__':
    unittest.main()
