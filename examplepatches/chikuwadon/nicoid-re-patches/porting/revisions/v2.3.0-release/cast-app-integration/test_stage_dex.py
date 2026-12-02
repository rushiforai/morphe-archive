import json
from pathlib import Path
import tempfile
import unittest

import stage_dex as merger


class CastDexStageTest(unittest.TestCase):
    def setUp(self):
        self.workspace = tempfile.TemporaryDirectory()
        self.addCleanup(self.workspace.cleanup)
        self.root = Path(self.workspace.name)
        self.app = self.root / 'app'
        self.donor = self.root / 'donor'
        self.ports = self.root / 'ports'
        self.output = self.root / 'output'
        self.owner = 'Lapp/Playback;'
        self.old = 'Le/d/b/b/Legacy;'
        self.sdk = 'Lcom/google/android/gms/cast/framework/CastSession;'
        self.router = 'Landroidx/mediarouter/media/MediaRouter;'
        self.put(self.app / 'classes', self.owner, f'.field private old:{self.old}')
        self.put(self.app / 'classes', self.old)
        self.put(self.app / 'classes', self.router)
        self.put(self.app / 'classes', merger.SHARED)
        for callback in merger.CALLBACKS:
            self.put(self.app / 'classes2', callback)
        self.put(self.app / 'classes2', 'Lapp/Unchanged;')
        self.put(self.donor, self.router)
        self.put(self.donor, self.sdk, f'.field private router:{self.router}')
        self.put(self.donor, merger.SHARED)
        self.put(self.ports, self.owner, f'.field private session:{self.sdk}')

    @staticmethod
    def put(path, owner, body=''):
        file = path / (owner[1:-1] + '.smali')
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text(f'.class public {owner}\n.super Ljava/lang/Object;\n{body}\n')

    def test_relocates_sdk_preserving_existing_router_and_numbering(self):
        merger.stage(self.app, self.donor, self.ports, self.output)
        plan = json.loads((self.output / 'class-plan.json').read_text())
        self.assertEqual(plan['sdk_first_dex'], 3)
        self.assertEqual(plan['sdk_classes_added'], 2)
        self.assertEqual(plan['removed_legacy_sdk'], [self.old])
        self.assertEqual(plan['unresolved_types'], {})
        self.assertFalse((self.output / 'classes1').exists())
        self.assertTrue((self.output / 'classes/androidx/mediarouter/media/MediaRouter.smali').is_file())
        cast_class, = self.output.rglob('CastSession.smali')
        self.assertIn(f'router:{merger.VENDOR}androidx/mediarouter/media/MediaRouter;', cast_class.read_text())

    def test_rejects_leftover_legacy_reference(self):
        self.put(self.ports, self.owner, f'.field private leftover:{self.old}')
        with self.assertRaisesRegex(ValueError, 'Unresolved type references'):
            merger.stage(self.app, self.donor, self.ports, self.output)

    def test_checks_shared_future_abi(self):
        self.put(self.donor, merger.SHARED, '.method public future()V\n.end method')
        with self.assertRaisesRegex(ValueError, 'Incompatible shared ListenableFuture'):
            merger.stage(self.app, self.donor, self.ports, self.output)

    def test_rejects_invalid_dex_numbers(self):
        for name in ('classes1', 'classes0', 'classes02', 'classes-1'):
            with self.subTest(name=name), self.assertRaises(ValueError):
                merger.dex_number(name)


if __name__ == '__main__':
    unittest.main()
