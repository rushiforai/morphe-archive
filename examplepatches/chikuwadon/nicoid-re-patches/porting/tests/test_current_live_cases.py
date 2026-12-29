"""Negative controls for the current live fixture adapter (no MPP or network)."""
import ast
from pathlib import Path
import tempfile
from types import SimpleNamespace
import unittest

from current_live_cases import runtime_sources, select_support_methods


FIXTURE=Path(__file__).resolve().parents[1]/'revisions/v2.0.1-dev.7/tests/test_runtime.py'


class AdapterContract(unittest.TestCase):
    def test_preserves_scroll_and_diagnostics(self):
        groups={key:sources for key,_,sources in runtime_sources(FIXTURE)}
        tree=ast.parse(FIXTURE.read_text(encoding='utf8'))
        old_scroll=next(ast.literal_eval(node.value) for node in ast.walk(tree)
            if isinstance(node,ast.Assign) and [t.id for t in node.targets if isinstance(t,ast.Name)]==['stubs'])
        self.assertEqual(old_scroll['ScrollCase.java'],groups['scroll']['ScrollCase.java'])
        self.assertEqual(8,groups['scroll']['ScrollCase.java'].count('check('))
        trace=groups['diag']['TraceCase.java']
        self.assertIn('mkfifo',trace)
        self.assertIn('dirty.getBoolean(null)',trace)
        self.assertIn('!result.contains("secret")&&!result.contains("private")',trace)
        frame=groups['frame']['FrameCase.java']
        self.assertNotIn('FrameUnderTest',frame)
        self.assertIn('return e.e.a.NicoliveData.frame(in);',frame)
        self.assertIn('catch(IOException expected)',frame)
        self.assertEqual(4,frame.count('actualFrame('))

    def test_missing_contract_fails_closed(self):
        with tempfile.TemporaryDirectory() as tmp:
            p=Path(tmp)/'changed.py'
            p.write_text(FIXTURE.read_text(encoding='utf8').replace('FrameUnderTest.frame(', 'wrong.frame('),encoding='utf8')
            with self.assertRaisesRegex(ValueError,'frame assertion paths changed'):
                runtime_sources(p)

    def test_missing_actual_support_method_fails_closed(self):
        obj=SimpleNamespace(parseData=lambda:None,
            data=SimpleNamespace(methods=[SimpleNamespace(id=SimpleNamespace(name=b'<clinit>'))]))
        with self.assertRaisesRegex(ValueError,'native-list support method missing'):
            select_support_methods('LocalReload244',obj)


if __name__=='__main__':
    unittest.main()
