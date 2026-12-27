import tempfile
import unittest
from pathlib import Path

from device_metrics import frame_durations, patch_metrics, summarize


class MetricsTests(unittest.TestCase):
    def test_manager_log(self):
        template = '''[INFO] Source: name="nicoid Re Patches" version="2.4.2-dev.6"
[INFO] legacy dependency audit: certified DEX, skipped 1, scanned 2, 735 ms
[INFO] removed 4066 obsolete advertising classes, audit 2689 ms
[INFO] removed 82 residual dependency classes, full reference audit 1048 ms
[INFO] Patched apk saved (patch=8.088s compile=4.744s write=2ms)
[INFO] Heap after patching: average=315MB max=718MB
[INFO] Patching succeeded: elapsed=13154ms'''
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            logs = [root / name for name in ("first.log", "second.log")]
            for path in logs:
                path.write_text(template)
            report = patch_metrics(logs)
            self.assertEqual(report["metrics"]["patch_ms"]["median"], 8088)
            self.assertEqual(report["metrics"]["ads_audit_ms"]["median"], 2689)
            self.assertEqual(report["metrics"]["heap_max_mb"]["samples"], 2)
            logs[1].write_text(template.replace("dev.6", "dev.5"))
            with self.assertRaises(ValueError):
                patch_metrics(logs)

    def test_frame_parsing_skips_incomplete_and_unmeasured_frames(self):
        log = """---PROFILEDATA---
Flags,IntendedVsync,FrameCompleted
0,1000000,21000000
1,1000000,80000000
0,1000000,9223372036854775807
0,1000000,11000000
---PROFILEDATA---
"""
        self.assertEqual(summarize(list(frame_durations(log))), {
            "samples": 2, "median": 15, "p95": 20, "max": 20,
        })



class StrictMetricsTests(unittest.TestCase):
    def test_cli_comparability_and_streaming(self):
        import json
        import subprocess
        import sys
        import hashlib
        from device_metrics import ENVIRONMENT_FIELDS
        with tempfile.TemporaryDirectory() as directory:
            root=Path(directory)
            log=root/'run'; base=root/'base'; env=root/'env'
            fields={k:'fixed' for k in ENVIRONMENT_FIELDS['patch']}
            fields['stock_apk_sha256']='f'*64
            env.write_text(json.dumps(fields))
            cli=[sys.executable,str(Path(__file__).with_name('device_metrics.py'))]
            def call(flags, mode):
                return subprocess.run(cli+flags+['patch']+mode,capture_output=True,text=True)
            data=(b'x'*32764+b'\nSource:\r\n  version="candidate"\r\n'
                  b'(patch=1.250s\n compile=2s\nPatching succeeded:\n elapsed=3350ms\n'
                  b'Heap after patching:\n max=128MB')
            log.write_bytes(data)
            row=call(['--environment',str(env),'--output',str(base)],['--diagnostics',str(log)])
            self.assertEqual(row.returncode,0,row.stderr)
            report=json.loads(row.stdout)
            self.assertEqual(report['input_sha256'],[hashlib.sha256(data).hexdigest()])
            self.assertEqual(report['diagnostics'][0]['sha256'],report['input_sha256'][0])
            self.assertEqual(report['metrics']['patch_ms']['median'],1250)
            self.assertEqual(report['units']['heap_max_mb'],'MB')
            flags=['--environment',str(env),'--baseline',str(base),'--max-regression-percent','5']
            self.assertEqual(call(flags,[str(log)]).returncode,0)
            log.write_bytes(data.replace(b'3350ms',b'4500ms'))
            after=call(flags,[str(log)])
            self.assertEqual(after.returncode,1)
            self.assertEqual(json.loads(after.stdout)['regressions'],['total_ms'])
            candidates=[{k:v for k,v in report.items() if k!='format_version'},dict(report,format_version=999),
                        dict(report,trials=2),dict(report,environment=None),dict(report,units={}),
                        dict(report,metrics={}),dict(report,input_sha256=[])]
            for bad in candidates:
                base.write_text(json.dumps(bad))
                fail=call(flags,[str(log)])
                self.assertNotEqual(fail.returncode,0)
                self.assertFalse(fail.stdout)
            for bad in (data+b'\n(patch=3s',data.replace(b'128MB',b'128KB'),data+b'\nPatching failed',
                        data.replace(b'1.250s',b'x'),data+b'\nSource: version="B"',data+b'\n'+b'x'*65537,
                        data.replace(b'elapsed=3350ms',b'missing')):
                log.write_bytes(bad)
                for mode in ([str(log)],['--diagnostics',str(log)]):
                    self.assertNotEqual(call([],mode).returncode,0)
            log.write_bytes(data)
            self.assertNotEqual(call([],[str(log),str(log)]).returncode,0)

    def test_optional_coverage_and_zero(self):
        from device_metrics import compare, stamp_report, ENVIRONMENT_FIELDS
        from copy import deepcopy
        with tempfile.TemporaryDirectory() as directory:
            p=Path(directory)/'a'; q=Path(directory)/'b'
            data='Source: version="A"\n(patch=1s compile=1s\nPatching succeeded: elapsed=2ms\nHeap after patching: max=1MB\n'
            p.write_text(data); q.write_text(data+'full reference audit 2 ms\n')
            with self.assertRaisesRegex(ValueError,'coverage'):
                patch_metrics([p,q])
            env={k:'fixed' for k in ENVIRONMENT_FIELDS['patch']}
            env['stock_apk_sha256']='f'*64
            new=stamp_report(patch_metrics([p]),1,env);old=deepcopy(new)
            old['metrics']['patch_ms'].update(median=0,p95=0,max=0)
            self.assertEqual(compare(old,new,5),['patch_ms'])
            self.assertIsNone(new['change_percent']['patch_ms'])
            self.assertEqual(new['absolute_change']['patch_ms'],1000)



if __name__ == "__main__":
    unittest.main()
