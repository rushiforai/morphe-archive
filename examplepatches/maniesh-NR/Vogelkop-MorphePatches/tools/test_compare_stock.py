import unittest
from compare_stock import compare, COUNTS, EXACT, HOSTS


class StockTest(unittest.TestCase):
    def setUp(self):
        self.row = dict.fromkeys(COUNTS, 0)
        self.row.update(sha256="a"*64, resource_errors=[], dex_count=2,
                        native_abis=["arm64-v8a"], abp_assets=3,
                        exact_string_pool_hits=dict.fromkeys(EXACT, 1),
                        tracker_string_pool_hits=dict.fromkeys(HOSTS, 0))

    def test_static_only(self):
        result = compare(self.row, dict(self.row, abp_assets=1, gx_top_sites_files=2))
        self.assertEqual(result["lost"], [])
        self.assertEqual(result["added"], ["gx_top_sites_files"])
        self.assertEqual(result["runtime"], "untested")

    def test_loss(self):
        hits = dict(self.row["exact_string_pool_hits"])
        hits[EXACT[0]] = 0
        new = dict(self.row, exact_string_pool_hits=hits, native_abis=[], abp_assets=0)
        self.assertEqual(set(compare(self.row, new)["lost"]), {EXACT[0], "abi/arm64-v8a", "abp_assets"})

    def test_invalid(self):
        for change in (dict(dex_count=0), dict(resource_errors=["bad"]), dict(abp_assets=True),
                       dict(sha256="bad"), dict(tracker_string_pool_hits={}), dict(native_abis=None)):
            with self.assertRaises(ValueError):
                compare(self.row, dict(self.row, **change))


if __name__ == "__main__":
    unittest.main()
