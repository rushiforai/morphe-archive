"""Verify that the release contract extends the approved dev lock only by version."""
from pathlib import Path
import json,unittest
HERE=Path(__file__).resolve().parent
DEV=HERE.parent/'v2.7.2-dev.1'
class Promotion(unittest.TestCase):
    def test_reviewed_scope(self):
        a=json.loads((DEV/'verification-lock.json').read_text())
        b=json.loads((HERE/'verification-lock.json').read_text())
        self.assertEqual(a['regression_parent'],b['regression_parent'])
        self.assertEqual(a['owners'].keys(),b['owners'].keys())
        for name,owner in a['owners'].items():
            self.assertEqual(owner['before'],b['owners'][name]['before'])
            if name!='Le/e/a/PatchVersion237;':
                self.assertEqual(owner,b['owners'][name])
        self.assertNotEqual(a['sha256'],b['sha256'])
        self.assertEqual((HERE/'stable.sha256').read_text(),b['sha256']+'  patches-2.7.2.mpp\n')
        self.assertEqual((HERE/'patches/PatchVersion237.patch').read_text(),
                         (DEV/'patches/PatchVersion237.patch').read_text().replace('2.7.2-dev.1','2.7.2'))
if __name__=='__main__':unittest.main()
