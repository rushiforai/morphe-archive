import unittest
from startup250 import *
class Startup(unittest.TestCase):
    def test_initial(self):
        src="call "+METER+"->getInitialBitrateEstimateForNetworkType(I)J"
        self.assertIn("cachedInitial250",initial(src))
        with self.assertRaises(ValueError):initial(src+src)
    def test_transfer(self):
        src=".registers 14\n    invoke-direct/range {v4 .. v9}, "+METER+"->maybeNotifyBandwidthSample(IJJ)V"
        self.assertIn("invoke-direct {p0, v5}",transfer(src))
        with self.assertRaises(ValueError):transfer(src.replace("v4","v3"))
    def test_threshold(self):
        src="Le/e/a/FlatUi191;->headroom235(IIIJF)Z\n0x1e8480"
        self.assertIn("0x7a120",threshold(src))
        with self.assertRaises(ValueError):threshold(src+src)
    def test_retry(self):
        src=".registers 9\n->page249(\n    const-wide/16 v1, 0x4b"
        self.assertIn("retry250",retry(src))
        with self.assertRaises(ValueError):retry(src.replace("0x4b","0x32"))
    def test_packed_switch_aliases(self):
        src="""    :pswitch_0
    return v0
    :pswitch_1
    return v1
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_0
        :pswitch_0
        :pswitch_1
    .end packed-switch
"""
        renamed=src.replace(":pswitch_0",":case_a").replace(":pswitch_1",":case_b")
        expected=normalized_switch_labels(src)
        self.assertEqual(expected,normalized_switch_labels(renamed))
        self.assertIn("        :stable_label_0\n        :stable_label_0\n        :stable_label_1",expected)
        self.assertNotEqual(expected,normalized_switch_labels(src.replace("        :pswitch_1","        :pswitch_0")))
        self.assertNotEqual(expected,normalized_switch_labels(src.replace(".packed-switch 0x0",".packed-switch 0x1")))
        with self.assertRaises(ValueError):normalized_switch_labels(src.replace(":pswitch_1\n    return",":pswitch_0\n    return"))
        with self.assertRaises(ValueError):normalized_switch_labels(src.replace("        :pswitch_1","        :missing"))
        with self.assertRaises(ValueError):normalized_switch_labels(src.replace(".end packed-switch",""))
if __name__=="__main__":unittest.main()
