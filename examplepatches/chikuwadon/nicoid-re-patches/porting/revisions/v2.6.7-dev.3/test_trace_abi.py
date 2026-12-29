"""Guard the checked-in public signature projection without fetching artifacts."""
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import trace_abi as projection


class ProjectionTests(unittest.TestCase):
    def test_actual_seed_has_only_signatures(self):
        seed = projection.read_seed()
        self.assertGreater(len(seed), 0)
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)/'projection'
            projection.stage(root)
            self.assertEqual(
                {p.relative_to(root).as_posix() for p in root.rglob('*.smali')},
                {owner+'.smali' for owner in seed},
            )
            for owner, lines in seed.items():
                self.assertEqual((root/(owner+'.smali')).read_text(), '\n'.join(lines)+'\n')

    def test_duplicate_key_or_wrong_type_fails(self):
        with tempfile.TemporaryDirectory() as temp:
            lock = Path(temp)/'lock.json'
            lock.write_text('{"e/e/a/Foo":[".class public Le/e/a/Foo;"],"e/e/a/Foo":[]}')
            with patch.object(projection, 'LOCK', lock):
                with self.assertRaisesRegex(ValueError, 'duplicate'):
                    projection.read_seed()
                lock.write_text('{"e/e/a/Foo":[42]}')
                with self.assertRaisesRegex(ValueError, 'invalid'):
                    projection.read_seed()

    def test_independent_actual_donor_and_owner_drift(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            abi, donor = root/'abi', root/'donor'
            for d in (abi,donor):
                (d/'e/e/a').mkdir(parents=True)
            path=abi/'e/e/a/Foo.smali'
            path.write_text('.class public Le/e/a/Foo;\n.super Ljava/lang/Object;\n'
                            '.method public x()V\n.end method\n')
            body=donor/'e/e/a/Use.smali'
            body.write_text('.class public Le/e/a/Use;\n.super Ljava/lang/Object;\n'
                            '.method public use(Le/e/a/Foo;)V\n'
                            'invoke-virtual {p1}, Le/e/a/Foo;->x()V\n.end method\n')
            lock=root/'seed.json'
            lock.write_text(json.dumps(projection._load_seed_tool().derive(abi,donor)))
            with patch.object(projection, 'LOCK', lock):
                projection.verify_seed(abi,donor)
                path.write_text(path.read_text().replace('x()V','x()I'))
                with self.assertRaisesRegex(ValueError,'does not match'):
                    projection.verify_seed(abi,donor)


if __name__ == '__main__':
    unittest.main()
