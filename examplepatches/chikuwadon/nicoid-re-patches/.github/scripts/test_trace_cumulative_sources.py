"""The consolidated path must not silently drop historical source owners."""
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest

spec=importlib.util.spec_from_file_location("trace",Path(__file__).with_name("trace-cumulative-sources.py"))
trace=importlib.util.module_from_spec(spec)
spec.loader.exec_module(trace)

class SourceContractTest(unittest.TestCase):
    def test_real_inventory(self):
        owners=trace.ANCESTORS
        self.assertEqual([len(trace.java_sources(x)) for x in owners],[
            len(json.loads((x/'candidate.json').read_text())['families']) for x in owners])
        qa=trace.qa_sources(owners)
        required={'TlsAppliedGate265.java','UiAppliedGate265.java','FolderFirstLifecycle19.java'}
        required.update(f'Effective{n}.java' for n in range(14,20))
        self.assertTrue(required <= {x.name for x in qa})
        self.assertTrue((trace.REV/'v2.6.5-release/ReleaseParity265.java').is_file())
        self.assertEqual(len(qa),len(set(qa)))

    def test_missing_or_conflicting_sources_fail(self):
        with tempfile.TemporaryDirectory() as td:
            a,b=[Path(td)/n for n in ('a','b')]
            for owner in (a,b):
                (owner/'qa').mkdir(parents=True)
            with self.assertRaisesRegex(ValueError,'missing QA'):
                trace.qa_sources([a])
            for owner in (a,b):
                (owner/'qa'/ 'Conflict.java').touch()
            with self.assertRaisesRegex(ValueError,'duplicate QA'):
                trace.qa_sources([a,b])
            (a/'candidate.json').write_text('{"families":["Required"]}')
            with self.assertRaisesRegex(ValueError,'production Java differs'):
                trace.java_sources(a)

if __name__ == '__main__':
    unittest.main()
