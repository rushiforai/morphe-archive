import importlib.util, pathlib, unittest

spec = importlib.util.spec_from_file_location("road_levels", pathlib.Path(__file__).with_name("build.py"))
levels = importlib.util.module_from_spec(spec)
spec.loader.exec_module(levels)

UP, STREET = {"highway": "trunk", "bridge": "yes", "layer": "1", "name": "市民大道高架道路"}, {"highway": "primary", "name": "市民大道"}
FREEWAY = {"highway": "motorway", "name": "中山高速公路"}


class Levels(unittest.TestCase):
    def where(self, address, *near, limit=None): return levels.where({"address": address, "limit": limit}, [(h, t) for h, t in near])

    def test_by_the_address(self):
        both = (90, UP), (272, STREET)
        self.assertEqual("up", self.where("市民大道高架京站百貨前", *both))
        self.assertEqual("down", self.where("中環路2段台65線高架下", *both))
        self.assertEqual("up", self.where("市民高架道下光復南路", *both, limit=80))
        self.assertIsNone(self.where("清水區臨港路與港埠路口", *both, limit=70))
        self.assertEqual("up", self.where("環東大道南京東路6段368巷口上方", *both))
        self.assertEqual("down", self.where("中山區市民大道與林森北路口", *both))
        self.assertEqual("up", self.where("台64線快速公路9.5公里（往西）", *both))
        self.assertEqual("down", self.where("國道一號南向13.7公里", (0, UP), (180, FREEWAY)))
        self.assertIsNone(self.where("市民大道交流道匝道", *both))

    def test_only_where_both_run_the_same_way(self):
        self.assertIsNone(self.where("中山區林森北路", (90, UP), (0, STREET)))
        self.assertIsNone(self.where("中山區林森北路", (90, STREET)))
        self.assertIsNone(self.where("中山北路", (90, {"highway": "primary", "bridge": "yes", "name": "中山橋"}), (90, STREET)))

    def test_what_is_beside_a_place(self):
        point = {"lat": 25.0, "lng": 121.5, "dir": {"to": [90]}}
        ways = [(1, UP, [(25.0001, 121.499), (25.0001, 121.501)], []), (2, STREET, [(24.999, 121.5), (25.001, 121.5)], []), (3, STREET, [(25.001, 121.499), (25.001, 121.501)], [])]
        self.assertEqual([UP], [t for _, t in levels.roads([point], ways)[0]])


if __name__ == "__main__":
    unittest.main()
